package com.huanchengfly.tieba.post.ui.page.main.explore

import androidx.compose.runtime.Composable
import com.huanchengfly.tieba.post.api.models.protos.Agree
import com.huanchengfly.tieba.post.api.models.protos.ThreadInfo
import com.huanchengfly.tieba.post.api.models.protos.updateAgreeStatus
import com.huanchengfly.tieba.post.utils.AccountUtil.LocalAccount
import com.huanchengfly.tieba.post.utils.localDataOwner
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.launch

// All discovery tabs share the same navigation entry and therefore the same ViewModelStore.
internal fun feedKey(tab: String, uid: String?) = "explore:$tab:${localDataOwner(uid)}"

@Composable
internal fun feedViewModelKey(tab: String) = feedKey(tab, LocalAccount.current?.uid)

/** Different endpoints omit different ID fields. Both navigation and list keys need a valid ID. */
internal fun ThreadInfo.asFeedThread(): ThreadInfo? = when {
    id <= 0 && threadId <= 0 -> null
    id <= 0 -> copy(id = threadId)
    threadId <= 0 -> copy(threadId = id)
    else -> this
}

/** The optimistic update and the server confirmation must not count the same vote twice. */
internal fun ThreadInfo.withFeedVote(hasAgree: Int): ThreadInfo {
    val source = if (agree != null) this else copy(
        agree = Agree(agreeNum = agreeNum.toLong(), diffAgreeNum = agreeNum.toLong())
    )
    return source.updateAgreeStatus(hasAgree)
}

/** Refresh supersedes a pending page. Do not queue duplicate pulls or a page from the old list. */
internal fun <T, R> Flow<T>.feedPageChanges(
    refresh: T,
    request: (T) -> Flow<R>,
): Flow<R> = channelFlow {
    var pending: Job? = null
    var refreshing = false
    collect { intent ->
        if (pending?.isActive == true) {
            if (refreshing || intent != refresh) return@collect
            pending?.cancelAndJoin()
        }
        refreshing = intent == refresh
        pending = launch(start = CoroutineStart.UNDISPATCHED) {
            request(intent).collect { send(it) }
        }
    }
}
