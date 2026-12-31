package com.huanchengfly.tieba.post.ui.page

import androidx.compose.material.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.res.stringResource
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.ui.widgets.compose.LocalSnackbarHostState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow

/**
 * Both inputs come from the same hot intent stream. A refresh replaces the entire
 * session (including a pending append); only one append may run in a session.
 */
@OptIn(ExperimentalCoroutinesApi::class)
internal fun <R, A, Change> Flow<R>.pageSessions(
    appends: Flow<A>,
    refresh: (R) -> Flow<Change>,
    canAppend: (A) -> Boolean,
    append: (A) -> Flow<Change>,
): Flow<Change> = flatMapLatest { request ->
    flow {
        emitAll(refresh(request))
        appends.collect { next ->
            if (canAppend(next)) emitAll(append(next))
        }
    }
}

/** Keep the position of each item but use the latest copy, including reading progress. */
internal inline fun <T, K> List<T>.mergePage(page: List<T>, key: (T) -> K): List<T> {
    val merged = LinkedHashMap<K, T>(size + page.size)
    for (entry in this) merged[key(entry)] = entry
    for (entry in page) merged[key(entry)] = entry
    return merged.values.toList()
}

/** Keep already loaded rows visible and retry the failed request in place. */
@Composable
internal fun PageRetryNotice(failure: Throwable?, onRetry: () -> Unit) {
    val host = LocalSnackbarHostState.current
    val message = stringResource(R.string.text_load_failed)
    val retry = stringResource(R.string.button_retry)
    val currentRetry by rememberUpdatedState(onRetry)
    LaunchedEffect(host, failure) {
        if (failure != null && host.showSnackbar(message, retry) == SnackbarResult.ActionPerformed) {
            currentRetry()
        }
    }
}
