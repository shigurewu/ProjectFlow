package com.huanchengfly.tieba.post.ui.page.threadstore

import androidx.compose.runtime.Stable
import com.huanchengfly.tieba.post.api.TiebaApi
import com.huanchengfly.tieba.post.api.models.CommonResponse
import com.huanchengfly.tieba.post.api.models.ThreadStoreBean
import com.huanchengfly.tieba.post.api.retrofit.exception.getErrorCode
import com.huanchengfly.tieba.post.api.retrofit.exception.getErrorMessage
import com.huanchengfly.tieba.post.arch.BaseViewModel
import com.huanchengfly.tieba.post.arch.ImmutableHolder
import com.huanchengfly.tieba.post.arch.PartialChange
import com.huanchengfly.tieba.post.arch.PartialChangeProducer
import com.huanchengfly.tieba.post.arch.UiEvent
import com.huanchengfly.tieba.post.arch.UiIntent
import com.huanchengfly.tieba.post.arch.UiState
import com.huanchengfly.tieba.post.arch.wrapImmutable
import com.huanchengfly.tieba.post.ui.page.mergePage
import com.huanchengfly.tieba.post.ui.page.pageSessions
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.flatMapConcat
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.onStart
import javax.inject.Inject

private const val FAVORITES_PAGE_SIZE = 20

@Stable
@HiltViewModel
class ThreadStoreViewModel @Inject constructor() :
    BaseViewModel<ThreadStoreUiIntent, ThreadStorePartialChange, ThreadStoreUiState, ThreadStoreUiEvent>() {
    override fun createInitialState(): ThreadStoreUiState = ThreadStoreUiState()

    override fun createPartialChangeProducer(): PartialChangeProducer<ThreadStoreUiIntent, ThreadStorePartialChange, ThreadStoreUiState> =
        ThreadStorePartialChangeProducer { uiState.value }

    override fun dispatchEvent(partialChange: ThreadStorePartialChange): UiEvent? {
        return when (partialChange) {
            is ThreadStorePartialChange.Delete.Success -> ThreadStoreUiEvent.Delete.Success
            is ThreadStorePartialChange.Delete.Failure -> ThreadStoreUiEvent.Delete.Failure(
                partialChange.error.getErrorCode(),
                partialChange.error.getErrorMessage()
            )

            else -> null
        }
    }

    private class ThreadStorePartialChangeProducer(private val state: () -> ThreadStoreUiState) :
        PartialChangeProducer<ThreadStoreUiIntent, ThreadStorePartialChange, ThreadStoreUiState> {
        @OptIn(ExperimentalCoroutinesApi::class)
        override fun toPartialChangeFlow(intentFlow: Flow<ThreadStoreUiIntent>): Flow<ThreadStorePartialChange> =
            merge(
                intentFlow.filterIsInstance<ThreadStoreUiIntent.Refresh>()
                    .pageSessions(
                        appends = intentFlow.filterIsInstance<ThreadStoreUiIntent.LoadMore>(),
                        refresh = { produceRefreshPartialChange() },
                        canAppend = { state().accepts(it.page, it.generation) },
                        append = { it.producePartialChange() },
                    ),
                intentFlow.filterIsInstance<ThreadStoreUiIntent.Delete>()
                    .flatMapConcat { it.producePartialChange() },
            )

        private fun produceRefreshPartialChange() =
            TiebaApi.getInstance()
                .threadStoreFlow(pageSize = FAVORITES_PAGE_SIZE)
                .map {
                    if (it.storeThread != null) ThreadStorePartialChange.Refresh.Success(
                        it.storeThread,
                        it.storeThread.isNotEmpty()
                    )
                    else ThreadStorePartialChange.Refresh.Failure(NullPointerException("未知错误"))
                }
                .onStart { emit(ThreadStorePartialChange.Refresh.Start) }
                .catch { emit(ThreadStorePartialChange.Refresh.Failure(it)) }

        private fun ThreadStoreUiIntent.LoadMore.producePartialChange() =
            TiebaApi.getInstance()
                .threadStoreFlow(page, FAVORITES_PAGE_SIZE)
                .map {
                    if (it.storeThread != null) ThreadStorePartialChange.LoadMore.Success(
                        it.storeThread,
                        it.storeThread.isNotEmpty(),
                        page,
                        generation,
                    )
                    else ThreadStorePartialChange.LoadMore.Failure(NullPointerException("未知错误"), generation, page)
                }
                .onStart { emit(ThreadStorePartialChange.LoadMore.Start(page, generation)) }
                .catch { emit(ThreadStorePartialChange.LoadMore.Failure(it, generation, page)) }

        private fun ThreadStoreUiIntent.Delete.producePartialChange() =
            TiebaApi.getInstance()
                .removeStoreFlow(threadId)
                .map<CommonResponse, ThreadStorePartialChange.Delete> {
                    ThreadStorePartialChange.Delete.Success(threadId)
                }
                .catch { emit(ThreadStorePartialChange.Delete.Failure(it)) }
    }
}

sealed interface ThreadStoreUiIntent : UiIntent {
    object Refresh : ThreadStoreUiIntent

    data class LoadMore(val page: Int, val generation: Long) : ThreadStoreUiIntent

    data class Delete(val threadId: String) : ThreadStoreUiIntent
}

sealed interface ThreadStorePartialChange : PartialChange<ThreadStoreUiState> {
    sealed class Refresh : ThreadStorePartialChange {
        override fun reduce(oldState: ThreadStoreUiState): ThreadStoreUiState = when (this) {
            is Failure -> oldState.copy(isRefreshing = false, error = wrapImmutable(error))
            Start -> oldState.copy(
                isRefreshing = true, isLoadingMore = false, error = null, appendError = null,
                generation = oldState.generation + 1, removed = emptySet(),
            )
            is Success -> {
                val rows = data.filterNot { it.threadId in oldState.removed }.associateBy { it.threadId }.values.toList()
                oldState.copy(
                    isRefreshing = false, isLoadingMore = false, data = rows,
                    currentPage = if (oldState.removed.isEmpty()) 0 else rows.size / FAVORITES_PAGE_SIZE - 1,
                    hasMore = hasMore && rows.isNotEmpty(), error = null, appendError = null,
                )
            }
        }

        object Start : Refresh()

        data class Success(
            val data: List<ThreadStoreBean.ThreadStoreInfo>,
            val hasMore: Boolean
        ) : Refresh()

        data class Failure(
            val error: Throwable
        ) : Refresh()
    }

    sealed class LoadMore : ThreadStorePartialChange {
        override fun reduce(oldState: ThreadStoreUiState): ThreadStoreUiState = when (this) {
            is Failure -> if (!oldState.accepts(page, generation)) oldState else oldState.copy(
                isLoadingMore = false, appendError = error,
            )
            is Start -> if (!oldState.accepts(page, generation)) oldState else oldState.copy(
                isLoadingMore = true, appendError = null, error = null,
            )
            is Success -> {
                if (!oldState.accepts(currentPage, generation)) oldState
                else {
                    val rows = oldState.data.mergePage(data.filterNot { it.threadId in oldState.removed }) { it.threadId }
                    oldState.copy(
                        isLoadingMore = false,
                        data = rows,
                        currentPage = currentPage,
                        hasMore = hasMore && rows.size > oldState.data.size,
                        appendError = null,
                    )
                }
            }
        }

        data class Start(val page: Int, val generation: Long) : LoadMore()

        data class Success(
            val data: List<ThreadStoreBean.ThreadStoreInfo>,
            val hasMore: Boolean,
            val currentPage: Int,
            val generation: Long = 0,
        ) : LoadMore()

        data class Failure(val error: Throwable, val generation: Long, val page: Int) : LoadMore()
    }

    sealed class Delete : ThreadStorePartialChange {
        override fun reduce(oldState: ThreadStoreUiState): ThreadStoreUiState = when (this) {
            is Failure -> oldState
            is Success -> {
                val remaining = oldState.data.filterNot { it.threadId == threadId }
                // The server uses page * 20 as an offset. Reload the partial page
                // after deletion so the row that just crossed its boundary isn't skipped.
                oldState.copy(
                    data = remaining,
                    currentPage = minOf(oldState.currentPage, remaining.size / FAVORITES_PAGE_SIZE - 1),
                    generation = oldState.generation + 1,
                    isLoadingMore = false,
                    appendError = null,
                    removed = oldState.removed + threadId,
                )
            }
        }

        data class Success(
            val threadId: String
        ) : Delete()

        data class Failure(
            val error: Throwable
        ) : Delete()
    }
}

data class ThreadStoreUiState(
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val hasMore: Boolean = false,
    val currentPage: Int = 0,
    val data: List<ThreadStoreBean.ThreadStoreInfo> = emptyList(),
    val error: ImmutableHolder<Throwable>? = null,
    val appendError: Throwable? = null,
    val generation: Long = 0,
    val removed: Set<String> = emptySet(),
) : UiState {
    internal fun accepts(page: Int, generation: Long) =
        hasMore && !isRefreshing && page == currentPage + 1 && generation == this.generation
}

sealed interface ThreadStoreUiEvent : UiEvent {
    sealed interface Delete : ThreadStoreUiEvent {
        object Success : Delete

        data class Failure(
            val errorCode: Int,
            val errorMsg: String
        ) : Delete
    }
}
