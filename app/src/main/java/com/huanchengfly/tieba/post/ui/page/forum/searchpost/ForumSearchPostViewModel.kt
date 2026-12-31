package com.huanchengfly.tieba.post.ui.page.forum.searchpost

import com.huanchengfly.tieba.post.utils.AccountUtil
import com.huanchengfly.tieba.post.utils.localDataOwner
import com.huanchengfly.tieba.post.App
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.utils.DatabaseUtil
import com.huanchengfly.tieba.post.api.TiebaApi
import com.huanchengfly.tieba.post.api.models.SearchThreadBean
import com.huanchengfly.tieba.post.api.retrofit.exception.getErrorMessage
import com.huanchengfly.tieba.post.arch.BaseViewModel
import com.huanchengfly.tieba.post.arch.CommonUiEvent
import com.huanchengfly.tieba.post.arch.ImmutableHolder
import com.huanchengfly.tieba.post.arch.PartialChange
import com.huanchengfly.tieba.post.arch.PartialChangeProducer
import com.huanchengfly.tieba.post.arch.UiEvent
import com.huanchengfly.tieba.post.arch.UiIntent
import com.huanchengfly.tieba.post.arch.UiState
import com.huanchengfly.tieba.post.arch.wrapImmutable
import com.huanchengfly.tieba.post.models.database.SearchPostHistory
import com.huanchengfly.tieba.post.ui.page.mergePage
import com.huanchengfly.tieba.post.ui.page.pageSessions
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.flatMapConcat
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import javax.inject.Inject

@HiltViewModel
class ForumSearchPostViewModel @Inject constructor() :
    BaseViewModel<ForumSearchPostUiIntent, ForumSearchPostPartialChange, ForumSearchPostUiState, UiEvent>() {
    override fun createInitialState(): ForumSearchPostUiState = ForumSearchPostUiState()

    override fun createPartialChangeProducer(): PartialChangeProducer<ForumSearchPostUiIntent, ForumSearchPostPartialChange, ForumSearchPostUiState> =
        ForumSearchPostPartialChangeProducer(localDataOwner(AccountUtil.currentAccount?.uid)) { uiState.value }

    override fun dispatchEvent(partialChange: ForumSearchPostPartialChange): UiEvent? =
        when (partialChange) {
            is ForumSearchPostPartialChange.DeleteHistory.Failure -> CommonUiEvent.Toast(
                App.INSTANCE.getString(
                    R.string.toast_delete_failure,
                    partialChange.error.getErrorMessage()
                )
            )

            is ForumSearchPostPartialChange.ClearHistory.Success -> CommonUiEvent.Toast(
                App.INSTANCE.getString(R.string.toast_clear_success)
            )

            is ForumSearchPostPartialChange.ClearHistory.Failure -> CommonUiEvent.Toast(
                App.INSTANCE.getString(
                    R.string.toast_clear_failure,
                    partialChange.error.getErrorMessage()
                )
            )

            else -> null
        }

    private class ForumSearchPostPartialChangeProducer(
        private val owner: String,
        private val state: () -> ForumSearchPostUiState,
    ) :
        PartialChangeProducer<ForumSearchPostUiIntent, ForumSearchPostPartialChange, ForumSearchPostUiState> {
        @OptIn(ExperimentalCoroutinesApi::class)
        override fun toPartialChangeFlow(intentFlow: Flow<ForumSearchPostUiIntent>): Flow<ForumSearchPostPartialChange> =
            merge(
                intentFlow.filterIsInstance<ForumSearchPostUiIntent.Init>()
                    .flatMapConcat { produceInitPartialChange() },
                intentFlow.filterIsInstance<ForumSearchPostUiIntent.Refresh>()
                    .filter { it.keyword.isNotBlank() }
                    .map { it.copy(keyword = it.keyword.trim()) }
                    .pageSessions(
                        appends = intentFlow.filterIsInstance<ForumSearchPostUiIntent.LoadMore>(),
                        refresh = { it.producePartialChange() },
                        canAppend = { state().accepts(it.keyword, it.sortType, it.filterType, it.page + 1, it.generation) },
                        append = { it.producePartialChange() },
                    ),
                intentFlow.filterIsInstance<ForumSearchPostUiIntent.DeleteHistory>()
                    .flatMapConcat { it.producePartialChange() },
                intentFlow.filterIsInstance<ForumSearchPostUiIntent.ClearHistory>()
                    .flatMapConcat { produceClearHistoryPartialChange() },
            )

        private fun produceInitPartialChange(): Flow<ForumSearchPostPartialChange.Init> =
            flow<ForumSearchPostPartialChange.Init> {
                val searchHistories = DatabaseUtil.getAllSearchPostHistories(owner)
                emit(ForumSearchPostPartialChange.Init.Success(searchHistories))
            }.catch {
                emit(ForumSearchPostPartialChange.Init.Failure(it))
            }

        @OptIn(ExperimentalCoroutinesApi::class)
        private fun ForumSearchPostUiIntent.Refresh.producePartialChange(): Flow<ForumSearchPostPartialChange.Refresh> =
            flowOf(keyword)
                .onEach {
                    DatabaseUtil.saveSearchPostHistory(owner, it, forumName)
                }
                .flatMapConcat {
                    TiebaApi.getInstance()
                        .searchPostFlow(it, forumName, forumId, sortType, filterType)
                }
                .map<SearchThreadBean, ForumSearchPostPartialChange.Refresh> {
                    val postList = it.data.postList.toImmutableList()
                    ForumSearchPostPartialChange.Refresh.Success(
                        keyword = keyword,
                        data = postList,
                        hasMore = it.data.hasMore == 1,
                        sortType = sortType,
                        filterType = filterType,
                    )
                }
                .onStart {
                    emit(
                        ForumSearchPostPartialChange.Refresh.Start(
                            keyword,
                            forumName,
                            sortType,
                            filterType
                        )
                    )
                }
                .catch { emit(ForumSearchPostPartialChange.Refresh.Failure(it)) }
                .flowOn(Dispatchers.IO)

        private fun ForumSearchPostUiIntent.LoadMore.producePartialChange(): Flow<ForumSearchPostPartialChange.LoadMore> =
            TiebaApi.getInstance()
                .searchPostFlow(keyword, forumName, forumId, sortType, filterType, page + 1)
                .map<SearchThreadBean, ForumSearchPostPartialChange.LoadMore> {
                    val postList = it.data.postList.toImmutableList()
                    ForumSearchPostPartialChange.LoadMore.Success(
                        keyword = keyword,
                        data = postList,
                        hasMore = it.data.hasMore == 1,
                        page = page + 1,
                        generation = generation,
                        sortType = sortType,
                        filterType = filterType,
                    )
                }
                .onStart { emit(ForumSearchPostPartialChange.LoadMore.Start(generation, page + 1)) }
                .catch { emit(ForumSearchPostPartialChange.LoadMore.Failure(it, generation, page + 1)) }

        private fun ForumSearchPostUiIntent.DeleteHistory.producePartialChange(): Flow<ForumSearchPostPartialChange.DeleteHistory> =
            flow<ForumSearchPostPartialChange.DeleteHistory> {
                DatabaseUtil.deleteSearchPostHistory(owner, id)
                emit(ForumSearchPostPartialChange.DeleteHistory.Success(id))
            }.catch {
                emit(ForumSearchPostPartialChange.DeleteHistory.Failure(it))
            }

        private fun produceClearHistoryPartialChange(): Flow<ForumSearchPostPartialChange.ClearHistory> =
            flow<ForumSearchPostPartialChange.ClearHistory> {
                DatabaseUtil.clearSearchPostHistory(owner)
                emit(ForumSearchPostPartialChange.ClearHistory.Success)
            }.catch {
                emit(ForumSearchPostPartialChange.ClearHistory.Failure(it))
            }
    }
}

sealed interface ForumSearchPostUiIntent : UiIntent {
    data object Init : ForumSearchPostUiIntent

    data class Refresh(
        val keyword: String,
        val forumName: String,
        val forumId: Long,
        val sortType: Int,
        val filterType: Int,
    ) : ForumSearchPostUiIntent

    data class LoadMore(
        val keyword: String,
        val forumName: String,
        val forumId: Long,
        val page: Int,
        val sortType: Int,
        val filterType: Int,
        val generation: Long,
    ) : ForumSearchPostUiIntent

    data class DeleteHistory(val id: Long) : ForumSearchPostUiIntent

    data object ClearHistory : ForumSearchPostUiIntent
}

sealed interface ForumSearchPostPartialChange : PartialChange<ForumSearchPostUiState> {
    sealed class Init : ForumSearchPostPartialChange {
        override fun reduce(oldState: ForumSearchPostUiState): ForumSearchPostUiState =
            when (this) {
                is Success -> oldState.copy(
                    searchHistories = searchHistories.toImmutableList()
                )

                is Failure -> oldState
            }

        data class Success(
            val searchHistories: List<SearchPostHistory>,
        ) : Init()

        data class Failure(
            val error: Throwable,
        ) : Init()
    }

    sealed class Refresh : ForumSearchPostPartialChange {
        override fun reduce(oldState: ForumSearchPostUiState): ForumSearchPostUiState =
            when (this) {
                is Start -> {
                    val newSearchHistories = (oldState.searchHistories
                        .filterNot { it.content == keyword } + SearchPostHistory(
                        content = keyword,
                        forumName = forumName
                    ))
                        .sortedByDescending { it.timestamp }
                    val sameQuery = oldState.keyword == keyword && oldState.sortType == sortType &&
                        oldState.filterType == filterType
                    oldState.copy(
                        generation = oldState.generation + 1,
                        isRefreshing = true,
                        isLoadingMore = false,
                        error = null,
                        appendError = null,
                        data = if (sameQuery) oldState.data else persistentListOf(),
                        currentPage = 1,
                        hasMore = false,
                        searchHistories = newSearchHistories.toImmutableList(),
                        keyword = keyword,
                        sortType = sortType,
                        filterType = filterType,
                    )
                }

                is Success -> oldState.copy(
                    isRefreshing = false,
                    isLoadingMore = false,
                    error = null,
                    currentPage = 1,
                    hasMore = hasMore && data.isNotEmpty(),
                    keyword = keyword,
                    data = data.distinctBy { it.resultKey() }.toImmutableList(),
                    appendError = null,
                    sortType = sortType,
                    filterType = filterType,
                )

                is Failure -> oldState.copy(
                    isRefreshing = false,
                    isLoadingMore = false,
                    error = error.wrapImmutable()
                )
            }

        data class Start(
            val keyword: String,
            val forumName: String,
            val sortType: Int,
            val filterType: Int,
        ) : Refresh()

        data class Success(
            val keyword: String,
            val data: ImmutableList<SearchThreadBean.ThreadInfoBean>,
            val hasMore: Boolean,
            val sortType: Int,
            val filterType: Int,
        ) : Refresh()

        data class Failure(
            val error: Throwable,
        ) : Refresh()
    }

    sealed class LoadMore : ForumSearchPostPartialChange {
        abstract val generation: Long
        abstract val page: Int

        override fun reduce(oldState: ForumSearchPostUiState): ForumSearchPostUiState {
            if (!oldState.canRequestPage(page, generation)) return oldState
            return when (this) {
                is Start -> oldState.copy(isLoadingMore = true, appendError = null)
                is Failure -> oldState.copy(isLoadingMore = false, appendError = error)
                is Success -> {
                    if (!oldState.accepts(keyword, sortType, filterType, page, generation)) return oldState
                    val rows = oldState.data.mergePage(data) { it.resultKey() }
                    oldState.copy(
                        isLoadingMore = false,
                        appendError = null,
                        currentPage = page,
                        hasMore = hasMore && rows.size > oldState.data.size,
                        data = rows.toImmutableList(),
                    )
                }
            }
        }

        data class Start(override val generation: Long, override val page: Int) : LoadMore()

        data class Success(
            val keyword: String,
            val data: ImmutableList<SearchThreadBean.ThreadInfoBean>,
            val hasMore: Boolean,
            override val page: Int,
            val sortType: Int,
            val filterType: Int,
            override val generation: Long = 0,
        ) : LoadMore()

        data class Failure(
            val error: Throwable,
            override val generation: Long,
            override val page: Int,
        ) : LoadMore()
    }

    sealed class DeleteHistory : ForumSearchPostPartialChange {
        override fun reduce(oldState: ForumSearchPostUiState): ForumSearchPostUiState =
            when (this) {
                is Success -> oldState.copy(
                    searchHistories = oldState.searchHistories.filterNot { it.id == id }
                        .toImmutableList()
                )

                is Failure -> oldState
            }

        data class Success(val id: Long) : DeleteHistory()

        data class Failure(
            val error: Throwable,
        ) : DeleteHistory()
    }

    sealed class ClearHistory : ForumSearchPostPartialChange {
        override fun reduce(oldState: ForumSearchPostUiState): ForumSearchPostUiState =
            when (this) {
                is Success -> oldState.copy(
                    searchHistories = persistentListOf()
                )

                is Failure -> oldState
            }

        data object Success : ClearHistory()

        data class Failure(
            val error: Throwable,
        ) : ClearHistory()
    }
}

data class ForumSearchPostUiState(
    val isRefreshing: Boolean = true,
    val isLoadingMore: Boolean = false,
    val error: ImmutableHolder<Throwable>? = null,
    val searchHistories: ImmutableList<SearchPostHistory> = persistentListOf(),
    val currentPage: Int = 1,
    val hasMore: Boolean = true,
    val keyword: String = "",
    val data: ImmutableList<SearchThreadBean.ThreadInfoBean> = persistentListOf(),
    val sortType: Int = ForumSearchPostSortType.NEWEST,
    val filterType: Int = ForumSearchPostFilterType.ALL,
    val generation: Long = 0,
    val appendError: Throwable? = null,
) : UiState {
    internal fun canRequestPage(page: Int, generation: Long): Boolean =
        hasMore && !isRefreshing && page == currentPage + 1 && generation == this.generation

    internal fun accepts(keyword: String, sort: Int, filter: Int, page: Int, generation: Long): Boolean =
        canRequestPage(page, generation) && keyword == this.keyword && sort == sortType && filter == filterType
}

// A forum search may match multiple replies and sub-replies to the same thread.
private fun SearchThreadBean.ThreadInfoBean.resultKey() = Triple(tid, pid, cid)

object ForumSearchPostSortType {
    const val NEWEST = 1
    const val RELATIVE = 2
}

object ForumSearchPostFilterType {
    const val ONLY_THREAD = 1
    const val ALL = 2
}
