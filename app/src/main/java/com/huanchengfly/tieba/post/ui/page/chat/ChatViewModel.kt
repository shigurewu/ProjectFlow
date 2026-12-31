package com.huanchengfly.tieba.post.ui.page.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.huanchengfly.tieba.post.im.ImManager
import com.huanchengfly.tieba.post.im.ImStatus
import com.huanchengfly.tieba.post.im.ImHistoryApi
import com.huanchengfly.tieba.post.im.PrivateMessaging
import com.huanchengfly.tieba.post.models.database.ImSession
import com.huanchengfly.tieba.post.utils.AccountUtil
import com.huanchengfly.tieba.post.utils.DatabaseUtil
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.IOException
import javax.inject.Inject

sealed interface ChatUiIntent {
    data class Load(val peerUid: Long) : ChatUiIntent
    data class Older(val peerUid: Long) : ChatUiIntent
    data class SyncHistory(val peerUid: Long, val peerName: String, val peerPortrait: String) : ChatUiIntent
    data class Send(val peerUid: Long, val content: String, val peerName: String, val peerPortrait: String) : ChatUiIntent
}

sealed interface ChatUiEvent {
    val ownerUid: String
    data class SendFailed(override val ownerUid: String, val message: String) : ChatUiEvent
    data class Sent(override val ownerUid: String, val content: String, val savedLocally: Boolean) : ChatUiEvent
}

internal data class ChatUiState(
    val ownerUid: String = "",
    val peerUid: Long = 0L,
    val timeline: ChatTimeline = ChatTimeline(),
    val initialized: Boolean = false,
    val loadingOlder: Boolean = false,
    val localError: String? = null,
    val session: ImSession? = null,
    val sending: Boolean = false,
    val syncingHistory: Boolean = false,
    val historyStarted: Boolean = false,
    val historyHasMore: Boolean = true,
    val historyFeedback: String = "",
) {
    val messages get() = timeline.messages
}

/** Private text never passes through the generic ViewModel's intent/state log statements. */
@HiltViewModel
class ChatViewModel @Inject constructor() : ViewModel() {
    private val state = MutableStateFlow(ChatUiState())
    internal val uiState = state.asStateFlow()
    private val events = Channel<ChatUiEvent>(Channel.BUFFERED)
    val uiEventFlow = events.receiveAsFlow()
    private var loadJob: Job? = null
    private var historyJob: Job? = null
    private var olderJob: Job? = null
    private var historyBefore = 0L
    private var loadedPeer = 0L
    private var loadGeneration = 0L
    private var lastRead = 0L
    private val timelineLock = Mutex()

    private fun active(uid: String, generation: Long) =
        generation == loadGeneration && AccountUtil.currentAccount?.uid == uid

    private fun load(uid: String, peer: Long) {
        if (loadJob?.isActive == true && peer == loadedPeer && uid == state.value.ownerUid &&
            state.value.localError == null) return
        loadJob?.cancel()
        historyJob?.cancel()
        olderJob?.cancel()
        val generation = ++loadGeneration
        loadedPeer = peer
        historyBefore = 0L
        lastRead = 0L
        state.value = ChatUiState(ownerUid = uid, peerUid = peer)
        if (uid.isBlank() || peer <= 0L) return
        loadJob = viewModelScope.launch {
            launch {
                ImManager.imStatus.collect { status ->
                    if (status == ImStatus.Ready && active(uid, generation)) {
                        try { ImManager.pullMessages() }
                        catch (e: CancellationException) { throw e }
                        catch (_: Exception) { /* Keep cached messages. */ }
                    }
                }
            }
            launch {
                try {
                    DatabaseUtil.observeImPeer(uid, peer).distinctUntilChanged().collect { session ->
                        if (active(uid, generation)) state.update { it.copy(session = session) }
                    }
                } catch (e: CancellationException) { throw e }
                catch (_: Exception) { /* Message display can use the navigation arguments. */ }
            }
            try {
                val dao = DatabaseUtil.imMessages
                var cursor = 0L
                dao.latestRowId(uid, peer).distinctUntilChanged().collect { through ->
                    timelineLock.withLock {
                        if (!active(uid, generation)) return@withLock
                        if (cursor == 0L || through < cursor) {
                            // A concurrent insert may already be in this page. The next drain
                            // deduplicates by message ID so no newly committed rows are skipped.
                            val page = dao.newest(uid, peer, CHAT_PAGE_SIZE + 1)
                            if (!active(uid, generation)) return@withLock
                            state.update { it.copy(timeline = ChatTimeline().prepend(page), initialized = true) }
                            cursor = through
                        }
                        // A single Room invalidation can represent many inserts. Drain them in order.
                        while (cursor < through) {
                            val added = dao.inserted(uid, peer, cursor, through, CHAT_PAGE_SIZE)
                            if (!active(uid, generation) || added.isEmpty()) break
                            state.update { it.copy(timeline = it.timeline.inserted(added)) }
                            cursor = added.last().id
                        }
                    }
                }
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) {
                if (active(uid, generation)) state.update { it.copy(localError = "本地消息读取失败，点击重试") }
            }
        }
    }

    private fun loadOlder(uid: String, peer: Long) {
        if (olderJob?.isActive == true || !state.value.timeline.hasOlder) return
        val generation = loadGeneration
        state.update { it.copy(loadingOlder = true, localError = null) }
        olderJob = viewModelScope.launch {
            try {
                timelineLock.withLock {
                    val first = state.value.timeline.oldest ?: return@withLock
                    val rows = DatabaseUtil.imMessages.older(uid, peer, first.createTime, first.msgId, CHAT_PAGE_SIZE + 1)
                    if (active(uid, generation)) state.update { it.copy(timeline = it.timeline.prepend(rows)) }
                }
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) {
                if (active(uid, generation)) state.update { it.copy(localError = "更早消息读取失败，点击重试") }
            } finally {
                if (generation == loadGeneration) state.update { it.copy(loadingOlder = false) }
            }
        }
    }

    /** Called from the resumed screen's coroutine. Leaving chat cancels outstanding receipts. */
    internal suspend fun readVisible(uid: String, peer: Long, messageId: Long) {
        val generation = loadGeneration
        if (uid.isBlank() || uid != state.value.ownerUid || peer != loadedPeer ||
            !active(uid, generation) || messageId <= lastRead) return
        try {
            ImManager.markRead(peer, messageId, uid)
            if (active(uid, generation)) lastRead = messageId
        } catch (e: CancellationException) { throw e }
        catch (_: Exception) { /* Allow a later visibility event to retry. */ }
    }

    fun send(intent: ChatUiIntent) {
        if (!PrivateMessaging.enabled) return
        val uid = AccountUtil.currentAccount?.uid.orEmpty()
        if (intent !is ChatUiIntent.Load && (uid.isBlank() || uid != state.value.ownerUid)) return
        when (intent) {
            is ChatUiIntent.Load -> load(uid, intent.peerUid)
            is ChatUiIntent.Older -> if (intent.peerUid == loadedPeer) loadOlder(uid, loadedPeer)
            is ChatUiIntent.SyncHistory -> {
                if (!PrivateMessaging.historyEnabled || intent.peerUid != loadedPeer ||
                    state.value.syncingHistory || !state.value.historyHasMore) return
                val generation = loadGeneration
                state.update { it.copy(syncingHistory = true, historyFeedback = "正在尝试读取服务端历史消息…") }
                historyJob = viewModelScope.launch {
                    try {
                        val page = ImHistoryApi.fetch(uid, intent.peerUid, historyBefore)
                        if (!active(uid, generation)) return@launch
                        // Historical reads do not alter session previews, unread totals or live cursors.
                        val inserted = DatabaseUtil.importImHistory(uid, intent.peerUid, page.messages,
                            intent.peerName, intent.peerPortrait)
                        if (!active(uid, generation)) return@launch
                        historyBefore = page.nextBefore
                        state.update { it.copy(historyStarted = true, historyHasMore = page.hasMore,
                            historyFeedback = "新增 $inserted 条历史记录" +
                                (if (page.unsupported > 0) "，${page.unsupported} 条非文本消息暂不支持" else "") +
                                (if (page.hasMore) "；可继续同步更早消息" else "；服务端本次未提供更多历史")) }
                    } catch (e: CancellationException) { throw e }
                    catch (e: Exception) {
                        if (active(uid, generation)) {
                            val message = if (e is IOException) e.message ?: "历史同步失败，请重试"
                                else "历史导入失败，本地消息仍可查看"
                            state.update { it.copy(historyFeedback = message) }
                        }
                    } finally {
                        if (generation == loadGeneration) state.update { it.copy(syncingHistory = false) }
                    }
                }
            }
            is ChatUiIntent.Send -> {
                if (intent.peerUid != loadedPeer || state.value.sending || intent.content.isBlank()) return
                val generation = loadGeneration
                state.update { it.copy(sending = true) }
                viewModelScope.launch {
                    try {
                        val result = ImManager.sendMessage(uid, intent.peerUid, intent.content, intent.peerName, intent.peerPortrait)
                        if (active(uid, generation)) events.send(ChatUiEvent.Sent(uid, intent.content, result.savedLocally))
                    } catch (e: CancellationException) { throw e }
                    catch (e: Exception) {
                        if (active(uid, generation)) events.send(ChatUiEvent.SendFailed(uid, e.message ?: "请稍后重试"))
                    } finally {
                        if (generation == loadGeneration) state.update { it.copy(sending = false) }
                    }
                }
            }
        }
    }
}
