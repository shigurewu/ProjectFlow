package com.huanchengfly.tieba.post.ui.page.chat

import androidx.compose.foundation.layout.height
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import com.huanchengfly.tieba.post.ui.theme.flow.platformFling

import android.os.SystemClock
import androidx.compose.material.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Folder

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Text
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.foundation.layout.PaddingValues
import androidx.datastore.preferences.core.booleanPreferencesKey
import com.huanchengfly.tieba.post.dataStore
import com.huanchengfly.tieba.post.collectPreferenceAsState
import com.huanchengfly.tieba.post.rememberPreferenceAsState
import com.huanchengfly.tieba.post.utils.DatabaseUtil
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.produceState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.huanchengfly.tieba.post.api.TiebaApi
import com.huanchengfly.tieba.post.ui.page.destinations.ConversationsPageDestination
import com.huanchengfly.tieba.post.ui.widgets.compose.EmoticonText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.panpf.sketch.compose.AsyncImage
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.models.database.ImSession
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.page.LocalNavigator
import com.huanchengfly.tieba.post.ui.page.destinations.ChatPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.LoginPageDestination
import com.huanchengfly.tieba.post.ui.widgets.compose.Button
import com.huanchengfly.tieba.post.ui.widgets.compose.EmptyIllustration
import com.huanchengfly.tieba.post.ui.widgets.compose.EmptyState
import com.huanchengfly.tieba.post.utils.AccountUtil
import com.huanchengfly.tieba.post.utils.StringUtil.getAvatarUrl
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

internal data class ChatGrouping(val groups: ChatSessionGroups?, val failed: Boolean)

private data class ChatFollowing(val ids: Set<Long>, val loadedAt: Long)
private val chatFollowingCache = mutableMapOf<String, ChatFollowing>()
private const val FOLLOWING_TTL_MS = 5 * 60_000L

@Composable
internal fun rememberChatGrouping(sessions: List<ImSession>, uid: String, retry: Int): ChatGrouping = key(uid) {
    var followFailed by remember { mutableStateOf(false) }
    val following by produceState(initialValue = chatFollowingCache[uid]?.ids, uid, retry) {
        followFailed = false
        if (uid.isBlank()) return@produceState
        val cached = chatFollowingCache[uid]
        value = cached?.ids
        if (retry == 0 && cached != null && SystemClock.elapsedRealtime() - cached.loadedAt < FOLLOWING_TTL_MS) {
            return@produceState
        }
        try {
            val ids = loadChatFollowIds(
                isCurrentOwner = { AccountUtil.currentAccount?.uid == uid },
                fetchPage = { TiebaApi.getInstance().followListFlow(it).first() },
            )
            chatFollowingCache[uid] = ChatFollowing(ids, SystemClock.elapsedRealtime())
            value = ids
        } catch (e: CancellationException) { throw e }
        catch (_: Exception) { followFailed = true }
    }
    val groups = remember(sessions, following) {
        following?.let { groupChatSessions(sessions, it, uid) }
    }
    ChatGrouping(groups, followFailed)
}

@Composable
fun ChatListPage(folded: Boolean = false) {
    if (!com.huanchengfly.tieba.post.im.PrivateMessaging.enabled) return
    val navigator = LocalNavigator.current
    val uid = AccountUtil.LocalAccount.current?.uid.orEmpty()
    val loggedIn = uid.isNotBlank()
    val sessions = rememberImSessions()
    var retry by remember(uid) { mutableIntStateOf(0) }
    val (groups, followFailed) = rememberChatGrouping(sessions, uid, retry)
    val visibleSessions = if (folded) groups?.folded.orEmpty() else groups?.normal ?: sessions

    Column(Modifier.fillMaxSize()) {
        if (loggedIn && groups == null) {
            ChatNotice(
                text = if (!followFailed) "正在核对关注关系…"
                    else if (folded) "关注关系加载失败，点此重试"
                    else "关注关系加载失败，暂时显示全部消息，点此重试",
                busy = !followFailed,
                retry = { retry++ },
            )
        }
        if (!folded && loggedIn) {
            val strangers = groups?.folded
            FoldedChatSessionItem(
                preview = strangers?.let { "${it.size} 个陌生人会话" }
                        ?: if (followFailed) "关系未确认，点击重试" else "正在核对关注关系，点击查看",
                lastMsgTime = strangers?.maxOfOrNull { it.lastMsgTime } ?: 0L,
                unreadCount = strangers?.sumOf { it.unreadCount } ?: 0,
            ) {
                navigator.navigate(ConversationsPageDestination(folded = true))
            }
        }
        if (visibleSessions.isEmpty()) {
            // 外层 Box 负责居中：EmptyState 内容块宽 0.9 屏宽，直接放进 pager 页会贴左
            Box(
                modifier = Modifier
                    .fillMaxWidth().weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                EmptyState(
                    title = if (folded && loggedIn && groups == null) {
                        if (followFailed) "关注关系加载失败" else "正在加载…"
                    } else if (folded && loggedIn) "暂无折叠消息" else stringResource(
                        id = if (loggedIn) R.string.chat_empty_title else R.string.title_empty_login
                    ),
                    subtitle = if (folded && loggedIn) "未关注用户的消息会收在这里" else stringResource(
                        id = if (loggedIn) R.string.chat_empty_subtitle else R.string.chat_empty_login_subtitle
                    ),
                    illustration = EmptyIllustration.Messages,
                    modifier = Modifier.fillMaxWidth(),
                    actions = {
                        if (!loggedIn) {
                            Button(
                                onClick = { navigator.navigate(LoginPageDestination) },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(text = stringResource(id = R.string.button_login))
                            }
                        }
                    },
                )
            }
        } else {
            LazyColumn(
                flingBehavior = platformFling(),
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentPadding = PaddingValues(bottom = 16.dp),
            ) {
                items(visibleSessions, key = { "${it.uid}-${it.peerUid}" }) { session ->
                    ChatSessionItem(session = session) {
                        navigator.navigate(
                            ChatPageDestination(
                                peerUid = session.peerUid,
                                peerName = session.peerName,
                                peerPortrait = session.peerPortrait,
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun ChatSessionItem(session: ImSession, onClick: () -> Unit) {
    ChatSessionRow(
        title = session.peerName.ifEmpty { "用户${session.peerUid}" },
        preview = session.lastMsgPreview,
        lastMsgTime = session.lastMsgTime,
        unreadCount = session.unreadCount,
        avatar = { modifier ->
            AsyncImage(imageUri = getAvatarUrl(session.peerPortrait), contentDescription = null, modifier = modifier)
        },
        onClick = onClick,
    )
}

@Composable
internal fun FoldedChatSessionItem(preview: String, lastMsgTime: Long, unreadCount: Int, onClick: () -> Unit) {
    ChatSessionRow("折叠消息", preview, lastMsgTime, unreadCount, avatar = { modifier ->
        Box(modifier, contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.Folder, contentDescription = null, tint = ExtendedTheme.colors.text)
        }
    }, onClick = onClick)
}

@Composable
private fun ChatSessionRow(
    title: String,
    preview: String,
    lastMsgTime: Long,
    unreadCount: Int,
    avatar: @Composable (Modifier) -> Unit,
    onClick: () -> Unit,
) {
    val hideDot by LocalContext.current.dataStore.collectPreferenceAsState(booleanPreferencesKey("hideNotificationDot"), false)
    val hapticFeedback = LocalHapticFeedback.current
    val colors = androidx.compose.material3.MaterialTheme.colorScheme
    MessageInboxRow(
        title = title,
        time = formatChatTime(lastMsgTime),
        unread = unreadCount.takeIf { !hideDot && it > 0 }?.let { if (it > 99) "99+" else it.toString() },
        avatar = avatar,
        preview = {
            EmoticonText(text = preview, memeStickerSize = false, fontSize = 14.sp,
                maxLines = 2, overflow = TextOverflow.Ellipsis, color = colors.onSurfaceVariant)
        },
        onClick = {
            hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
    )}

/** 会话时间显示：当日显示时分，跨日显示日期 */
internal fun formatChatTime(timestampSeconds: Long): String {
    if (timestampSeconds <= 0L) return ""
    val date = Date(timestampSeconds * 1000)
    val todayStart = java.util.Calendar.getInstance().apply {
        timeInMillis = System.currentTimeMillis()
        set(java.util.Calendar.HOUR_OF_DAY, 0)
        set(java.util.Calendar.MINUTE, 0)
        set(java.util.Calendar.SECOND, 0)
        set(java.util.Calendar.MILLISECOND, 0)
    }.timeInMillis
    val pattern = if (date.time >= todayStart) "HH:mm" else "yyyy-MM-dd"
    return SimpleDateFormat(pattern, Locale.getDefault()).format(date)
}

/** Recreate collection state on account changes so another account never flashes on screen. */
@Composable
internal fun rememberImSessions(): List<ImSession> {
    if (!com.huanchengfly.tieba.post.im.PrivateMessaging.enabled) return emptyList()
    val uid = AccountUtil.LocalAccount.current?.uid.orEmpty()
    return key(uid) {
        val sessions by remember(uid) { DatabaseUtil.getImSessionFlow(uid) }.collectAsState(initial = emptyList())
        sessions
    }
}

@Composable
private fun GlassConversation(
    title: String, preview: String, time: Long, unread: Int,
    avatar: @Composable (Modifier) -> Unit, onClick: () -> Unit
) {
    val colors = ExtendedTheme.colors
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically) {
        avatar(Modifier.size(52.dp).clip(CircleShape).background(colors.chip))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Column(Modifier.padding(vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(title, Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis,
                        color = colors.text, fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
                    Text(formatChatTime(time), fontSize = 13.sp, color = colors.textSecondary)
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null,
                        Modifier.size(18.dp), tint = colors.textSecondary)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) {
                        EmoticonText(text = preview, memeStickerSize = false, fontSize = 15.sp,
                            maxLines = 2, overflow = TextOverflow.Ellipsis, color = colors.textSecondary)
                    }
                    if (unread > 0) Text(if (unread > 99) "99+" else unread.toString(),
                        Modifier.background(colors.primary, CircleShape).padding(horizontal = 7.dp, vertical = 2.dp),
                        fontSize = 12.sp, color = colors.onPrimary)
                }
            }
            Box(Modifier.fillMaxWidth().height(0.5.dp).background(colors.divider))
        }
    }
}