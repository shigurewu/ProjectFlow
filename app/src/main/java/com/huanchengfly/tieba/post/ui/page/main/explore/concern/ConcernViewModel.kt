package com.huanchengfly.tieba.post.ui.page.main.explore.concern

import androidx.compose.runtime.Stable
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import com.huanchengfly.tieba.post.api.models.protos.ThreadInfo
import com.huanchengfly.tieba.post.dataStore
import com.huanchengfly.tieba.post.readablePreferences
import com.huanchengfly.tieba.post.ui.page.main.explore.feedKey
import com.huanchengfly.tieba.post.ui.page.main.explore.feedPageChanges
import com.huanchengfly.tieba.post.utils.AccountUtil
import java.io.IOException
import com.huanchengfly.tieba.post.App
import com.huanchengfly.tieba.post.api.TiebaApi
import com.huanchengfly.tieba.post.api.models.AgreeBean
import com.huanchengfly.tieba.post.ui.page.main.explore.asFeedThread
import com.huanchengfly.tieba.post.ui.page.main.explore.withFeedVote
import com.huanchengfly.tieba.post.api.models.protos.userLike.ConcernData
import com.huanchengfly.tieba.post.api.models.protos.userLike.UserLikeResponse
import com.huanchengfly.tieba.post.api.retrofit.exception.getErrorMessage
import com.huanchengfly.tieba.post.arch.BaseViewModel
import com.huanchengfly.tieba.post.arch.CommonUiEvent
import com.huanchengfly.tieba.post.arch.PartialChange
import com.huanchengfly.tieba.post.arch.PartialChangeProducer
import com.huanchengfly.tieba.post.arch.UiEvent
import com.huanchengfly.tieba.post.arch.UiIntent
import com.huanchengfly.tieba.post.arch.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.flatMapConcat
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.onStart
import javax.inject.Inject

@Stable
@HiltViewModel
class ConcernViewModel @Inject constructor() :
    BaseViewModel<ConcernUiIntent, ConcernPartialChange, ConcernUiState, ConcernUiEvent>() {
    override fun createInitialState(): ConcernUiState = ConcernUiState()

    override fun createPartialChangeProducer(): PartialChangeProducer<ConcernUiIntent, ConcernPartialChange, ConcernUiState> =
        ExplorePartialChangeProducer(AccountUtil.currentAccount?.uid)

    override fun dispatchEvent(partialChange: ConcernPartialChange): UiEvent? =
        when (partialChange) {
            is ConcernPartialChange.Refresh.Failure -> CommonUiEvent.Toast(partialChange.error.getErrorMessage())
            is ConcernPartialChange.LoadMore.Failure -> CommonUiEvent.Toast(partialChange.error.getErrorMessage())
            else -> null
        }

    private class ExplorePartialChangeProducer(private val uid: String?) : PartialChangeProducer<ConcernUiIntent, ConcernPartialChange, ConcernUiState> {
        private val requestTime = longPreferencesKey(feedKey("concern:lastRequestUnix", uid))

        @OptIn(ExperimentalCoroutinesApi::class)
        override fun toPartialChangeFlow(intentFlow: Flow<ConcernUiIntent>): Flow<ConcernPartialChange> =
            merge(
                intentFlow.filterIsInstance<ConcernUiIntent.Fetch>().feedPageChanges(ConcernUiIntent.Refresh) {
                    when (it) {
                        ConcernUiIntent.Refresh -> produceRefreshPartialChange()
                        is ConcernUiIntent.LoadMore -> it.producePartialChange()
                    }
                },
                intentFlow.filterIsInstance<ConcernUiIntent.Agree>().flatMapConcat { it.producePartialChange() },
            )

        private fun fetch(pageTag: String, loadType: Int): Flow<UserLikeResponse> = flow {
            val store = App.INSTANCE.dataStore
            val lastRequest = store.readablePreferences().first()[requestTime] ?: 0L
            check(AccountUtil.currentAccount?.uid == uid) { "账号已切换，请刷新" }
            val response = TiebaApi.getInstance().userLikeFlow(pageTag, lastRequest, loadType).first()
            check(AccountUtil.currentAccount?.uid == uid) { "账号已切换，请刷新" }
            if (loadType == 1) {
                val time = response.data_?.requestUnix ?: 0L
                if (time > 0L) try {
                    store.edit { it[requestTime] = time }
                } catch (_: IOException) {
                    // A failed cursor write must not discard an otherwise valid response.
                }
            }
            emit(response)
        }

        private fun produceRefreshPartialChange(): Flow<ConcernPartialChange.Refresh> =
            fetch("", 1)
                .map<UserLikeResponse, ConcernPartialChange.Refresh> {
                    ConcernPartialChange.Refresh.Success(
                        data = it.toData(),
                        hasMore = it.data_?.hasMore == 1,
                        nextPageTag = it.data_?.pageTag ?: ""
                    )
                }
                .onStart { emit(ConcernPartialChange.Refresh.Start) }
                .catch { emit(ConcernPartialChange.Refresh.Failure(it)) }

        private fun ConcernUiIntent.LoadMore.producePartialChange(): Flow<ConcernPartialChange.LoadMore> =
            fetch(pageTag, 2)
                .map<UserLikeResponse, ConcernPartialChange.LoadMore> {
                    ConcernPartialChange.LoadMore.Success(
                        data = it.toData(),
                        hasMore = it.data_?.hasMore == 1,
                        nextPageTag = it.data_?.pageTag ?: ""
                    )
                }
                .onStart { emit(ConcernPartialChange.LoadMore.Start) }
                .catch { emit(ConcernPartialChange.LoadMore.Failure(error = it)) }

        private fun ConcernUiIntent.Agree.producePartialChange(): Flow<ConcernPartialChange.Agree> =
            TiebaApi.getInstance().opAgreeFlow(
                threadId.toString(), postId.toString(), hasAgree, objType = 3
            ).map<AgreeBean, ConcernPartialChange.Agree> { ConcernPartialChange.Agree.Success(threadId, hasAgree xor 1) }
                .catch { emit(ConcernPartialChange.Agree.Failure(threadId, hasAgree, it)) }
                .onStart { emit(ConcernPartialChange.Agree.Start(threadId, hasAgree xor 1)) }

        private fun UserLikeResponse.toData(): List<ConcernData> {
            return data_?.threadInfo ?: emptyList()
        }
    }
}

sealed interface ConcernUiIntent : UiIntent {
    sealed interface Fetch : ConcernUiIntent

    data object Refresh : Fetch

    data class LoadMore(val pageTag: String) : Fetch

    data class Agree(
        val threadId: Long,
        val postId: Long,
        val hasAgree: Int,
    ) : ConcernUiIntent
}

private fun List<ConcernData>.threads(): List<ThreadInfo> = mapNotNull { card ->
    if (card.recommendType != 1) return@mapNotNull null
    card.threadList?.asFeedThread()
}

sealed interface ConcernPartialChange : PartialChange<ConcernUiState> {
    sealed class Agree private constructor() : ConcernPartialChange {
        private fun List<ThreadInfo>.updateAgreeStatus(
            threadId: Long,
            hasAgree: Int,
        ): ImmutableList<ThreadInfo> {
            return map { if (it.threadId == threadId) it.withFeedVote(hasAgree) else it }.toImmutableList()
        }

        override fun reduce(oldState: ConcernUiState): ConcernUiState =
            when (this) {
                is Start -> {
                    oldState.copy(data = oldState.data.updateAgreeStatus(threadId, hasAgree))
                }
                is Success -> {
                    oldState.copy(data = oldState.data.updateAgreeStatus(threadId, hasAgree))
                }
                is Failure -> {
                    oldState.copy(data = oldState.data.updateAgreeStatus(threadId, hasAgree))
                }
            }

        data class Start(
            val threadId: Long,
            val hasAgree: Int
        ) : Agree()

        data class Success(
            val threadId: Long,
            val hasAgree: Int
        ) : Agree()

        data class Failure(
            val threadId: Long,
            val hasAgree: Int,
            val error: Throwable
        ) : Agree()
    }

    sealed class Refresh private constructor() : ConcernPartialChange {
        override fun reduce(oldState: ConcernUiState): ConcernUiState =
            when (this) {
                Start -> oldState.copy(isRefreshing = true, isLoadingMore = false, error = null)
                is Success -> oldState.copy(
                    isRefreshing = false,
                    refreshCompleted = oldState.refreshCompleted + 1,
                    data = data.threads().distinctBy { it.threadId }.toImmutableList(),
                    error = null,
                    hasMore = hasMore && nextPageTag.isNotBlank(),
                    nextPageTag = nextPageTag,
                )
                is Failure -> oldState.copy(isRefreshing = false, refreshCompleted = oldState.refreshCompleted + 1, error = error)
            }

        data object Start : Refresh()

        data class Success(
            val data: List<ConcernData>,
            val hasMore: Boolean,
            val nextPageTag: String,
        ) : Refresh()

        data class Failure(
            val error: Throwable,
        ) : Refresh()
    }

    sealed class LoadMore private constructor() : ConcernPartialChange {
        override fun reduce(oldState: ConcernUiState): ConcernUiState =
            when (this) {
                Start -> oldState.copy(isLoadingMore = true, error = null)
                is Success -> oldState.copy(
                    isLoadingMore = false,
                    error = null,
                    data = (oldState.data + data.threads()).distinctBy { it.threadId }.toImmutableList(),
                    hasMore = hasMore && nextPageTag.isNotBlank() && nextPageTag != oldState.nextPageTag,
                    nextPageTag = nextPageTag,
                )
                is Failure -> oldState.copy(isLoadingMore = false, error = error)
            }

        data object Start : LoadMore()

        data class Success(
            val data: List<ConcernData>,
            val hasMore: Boolean,
            val nextPageTag: String,
        ) : LoadMore()

        data class Failure(
            val error: Throwable,
        ) : LoadMore()
    }
}

data class ConcernUiState(
    val refreshCompleted: Long = 0L,
    val isRefreshing: Boolean = true,
    val isLoadingMore: Boolean = false,
    val hasMore: Boolean = true,
    val nextPageTag: String = "",
    val data: ImmutableList<ThreadInfo> = persistentListOf(),
    val error: Throwable? = null,
): UiState

sealed interface ConcernUiEvent : UiEvent
