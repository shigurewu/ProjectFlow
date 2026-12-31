package com.huanchengfly.tieba.post.ui.page.history.list

import com.huanchengfly.tieba.post.utils.AccountUtil
import com.huanchengfly.tieba.post.utils.localDataOwner
import androidx.compose.runtime.Stable
import com.huanchengfly.tieba.post.api.retrofit.exception.getErrorMessage
import com.huanchengfly.tieba.post.arch.BaseViewModel
import com.huanchengfly.tieba.post.arch.PartialChange
import com.huanchengfly.tieba.post.arch.PartialChangeProducer
import com.huanchengfly.tieba.post.arch.UiEvent
import com.huanchengfly.tieba.post.arch.UiIntent
import com.huanchengfly.tieba.post.arch.UiState
import com.huanchengfly.tieba.post.models.database.History
import com.huanchengfly.tieba.post.utils.DatabaseUtil
import com.huanchengfly.tieba.post.utils.DateTimeUtils
import com.huanchengfly.tieba.post.utils.HistoryUtil
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.flatMapConcat
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.merge
import javax.inject.Inject

abstract class HistoryListViewModel :
    BaseViewModel<HistoryListUiIntent, HistoryListPartialChange, HistoryListUiState, HistoryListUiEvent>() {
    override fun createInitialState(): HistoryListUiState = HistoryListUiState()

    override fun dispatchEvent(partialChange: HistoryListPartialChange): UiEvent? {
        return when (partialChange) {
            is HistoryListPartialChange.Delete.Success -> HistoryListUiEvent.Delete.Success
            is HistoryListPartialChange.Delete.Failure -> HistoryListUiEvent.Delete.Failure(
                partialChange.error.getErrorMessage()
            )

            else -> null
        }
    }
}

@Stable
@HiltViewModel
class ThreadHistoryListViewModel @Inject constructor() : HistoryListViewModel() {
    override fun createPartialChangeProducer(): PartialChangeProducer<HistoryListUiIntent, HistoryListPartialChange, HistoryListUiState> =
        HistoryListPartialChangeProducer(HistoryUtil.TYPE_THREAD, localDataOwner(AccountUtil.currentAccount?.uid))
}

@Stable
@HiltViewModel
class ForumHistoryListViewModel @Inject constructor() : HistoryListViewModel() {
    override fun createPartialChangeProducer(): PartialChangeProducer<HistoryListUiIntent, HistoryListPartialChange, HistoryListUiState> =
        HistoryListPartialChangeProducer(HistoryUtil.TYPE_FORUM, localDataOwner(AccountUtil.currentAccount?.uid))
}

private class HistoryListPartialChangeProducer(val type: Int, private val owner: String) :
    PartialChangeProducer<HistoryListUiIntent, HistoryListPartialChange, HistoryListUiState> {
    @OptIn(ExperimentalCoroutinesApi::class)
    override fun toPartialChangeFlow(intentFlow: Flow<HistoryListUiIntent>): Flow<HistoryListPartialChange> =
        merge(
            intentFlow.filterIsInstance<HistoryListUiIntent.Read>()
                .historyChanges(observeWindow = { HistoryUtil.observeWindow(owner, type, it) }),
            intentFlow.filterIsInstance<HistoryListUiIntent.Delete>()
                .flatMapConcat { it.producePartialChange() },
        )

    private fun HistoryListUiIntent.Delete.producePartialChange() =
        flow<HistoryListPartialChange.Delete> {
            DatabaseUtil.deleteHistoryById(owner, id)
            emit(HistoryListPartialChange.Delete.Success(id))
        }
            .catch { emit(HistoryListPartialChange.Delete.Failure(it)) }
}

/**
 * Observe a bounded prefix of the ordered Room result. After a deletion the next
 * row fills the gap automatically, even for tabs temporarily out of composition.
 * Replace the snapshot as a whole so an old offset can never skip or repeat rows.
 */
@OptIn(ExperimentalCoroutinesApi::class)
internal fun Flow<HistoryListUiIntent.Read>.historyChanges(
    observeWindow: (limit: Int) -> Flow<List<History>>,
    isToday: (Long) -> Boolean = { DateTimeUtils.isToday(it) },
): Flow<HistoryListPartialChange> = flatMapLatest { read ->
    flow<HistoryListPartialChange> {
        if (read == HistoryListUiIntent.DeleteAll) emit(HistoryListPartialChange.DeleteAll)
        val limit = (read.page + 1) * HistoryUtil.PAGE_SIZE
        emit(HistoryListPartialChange.Loading(read.page))
        observeWindow(limit).collect { entries ->
            val (today, before) = entries.take(limit).partition { isToday(it.timestamp) }
            emit(HistoryListPartialChange.Snapshot(today, before, entries.size > limit, read.page))
        }
    }.catch { emit(HistoryListPartialChange.Failure(it, read.page)) }
}

sealed interface HistoryListUiIntent : UiIntent {
    sealed interface Read : HistoryListUiIntent { val page: Int }
    object Refresh : Read { override val page = 0 }
    data class LoadMore(override val page: Int) : Read
    object DeleteAll : Read { override val page = 0 }
    data class Delete(val id: Long) : HistoryListUiIntent
}

sealed interface HistoryListPartialChange : PartialChange<HistoryListUiState> {
    object DeleteAll : HistoryListPartialChange {
        override fun reduce(oldState: HistoryListUiState) = HistoryListUiState()
    }

    data class Loading(val page: Int) : HistoryListPartialChange {
        override fun reduce(oldState: HistoryListUiState) = oldState.copy(
            isLoadingMore = true,
            currentPage = page,
            error = null,
        )
    }

    data class Snapshot(
        val today: List<History>,
        val before: List<History>,
        val hasMore: Boolean,
        val page: Int,
    ) : HistoryListPartialChange {
        override fun reduce(oldState: HistoryListUiState) = if (page != oldState.currentPage) oldState else oldState.copy(
            isLoadingMore = false,
            todayHistoryData = today,
            beforeHistoryData = before,
            currentPage = page,
            hasMore = hasMore,
            error = null,
        )
    }

    data class Failure(val error: Throwable, val page: Int) : HistoryListPartialChange {
        override fun reduce(oldState: HistoryListUiState) = if (page != oldState.currentPage) oldState else oldState.copy(
            isLoadingMore = false,
            currentPage = page,
            error = error,
        )
    }

    sealed class Delete : HistoryListPartialChange {
        // The Room observer publishes the post-delete snapshot for every active tab.
        override fun reduce(oldState: HistoryListUiState) = oldState
        data class Success(val id: Long) : Delete()
        data class Failure(val error: Throwable) : Delete()
    }
}

data class HistoryListUiState(
    val isLoadingMore: Boolean = false,
    val hasMore: Boolean = false,
    val currentPage: Int = 0,
    val todayHistoryData: List<History> = emptyList(),
    val beforeHistoryData: List<History> = emptyList(),
    val error: Throwable? = null,
) : UiState

sealed interface HistoryListUiEvent : UiEvent {
    sealed interface Delete : HistoryListUiEvent {
        object Success : Delete

        data class Failure(
            val errorMsg: String
        ) : Delete
    }

    object DeleteAll : HistoryListUiEvent
}
