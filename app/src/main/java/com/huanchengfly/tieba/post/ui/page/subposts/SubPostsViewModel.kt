package com.huanchengfly.tieba.post.ui.page.subposts

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.huanchengfly.tieba.post.App
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.arch.CommonUiEvent
import com.huanchengfly.tieba.post.arch.GlobalEvent
import com.huanchengfly.tieba.post.arch.emitGlobalEventSuspend
import com.huanchengfly.tieba.post.arch.exhaustMap
import com.huanchengfly.tieba.post.api.TiebaApi
import com.huanchengfly.tieba.post.api.models.AgreeBean
import com.huanchengfly.tieba.post.api.models.CommonResponse
import com.huanchengfly.tieba.post.api.models.protos.Anti
import com.huanchengfly.tieba.post.api.models.protos.Post
import com.huanchengfly.tieba.post.api.models.protos.SimpleForum
import com.huanchengfly.tieba.post.api.models.protos.SubPostList
import com.huanchengfly.tieba.post.api.models.protos.ThreadInfo
import com.huanchengfly.tieba.post.api.models.protos.User
import com.huanchengfly.tieba.post.api.models.protos.contentRenders
import com.huanchengfly.tieba.post.api.models.protos.pbFloor.PbFloorResponse
import com.huanchengfly.tieba.post.api.models.protos.renders
import com.huanchengfly.tieba.post.api.models.protos.replyContent
import com.huanchengfly.tieba.post.api.models.protos.updateAgreeStatus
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
import com.huanchengfly.tieba.post.ui.common.PbContentRender
import com.huanchengfly.tieba.post.ui.page.thread.ThreadUiState
import com.huanchengfly.tieba.post.utils.BlockManager.shouldBlock
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flatMapConcat
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.onStart
import javax.inject.Inject

@Stable
@HiltViewModel
class SubPostsViewModel @Inject constructor() :
    BaseViewModel<SubPostsUiIntent, SubPostsPartialChange, SubPostsUiState, SubPostsUiEvent>() {
    override fun createInitialState() = SubPostsUiState()

    override fun createPartialChangeProducer() = SubPostsPartialChangeProducer

    override fun dispatchEvent(partialChange: SubPostsPartialChange): UiEvent? =
        when (partialChange) {
            is SubPostsPartialChange.DeletePost.Failure -> CommonUiEvent.Toast(
                App.INSTANCE.getString(R.string.toast_delete_failure, partialChange.errorMessage)
            )
            else -> null
        }

    object SubPostsPartialChangeProducer :
        PartialChangeProducer<SubPostsUiIntent, SubPostsPartialChange, SubPostsUiState> {
        @OptIn(ExperimentalCoroutinesApi::class)
        override fun toPartialChangeFlow(intentFlow: Flow<SubPostsUiIntent>): Flow<SubPostsPartialChange> =
            merge(
                intentFlow.filterIsInstance<SubPostsUiIntent.Load>()
                    .flatMapLatest { it.producePartialChange() },
                intentFlow.pageRequests()
                    .flatMapLatest { it.producePartialChange() },
                intentFlow.filterIsInstance<SubPostsUiIntent.Agree>()
                    .flatMapConcat { it.producePartialChange() },
                intentFlow.filterIsInstance<SubPostsUiIntent.DeletePost>()
                    .exhaustMap { it.producePartialChange() },
            )

        private fun SubPostsUiIntent.Load.producePartialChange(): Flow<SubPostsPartialChange.Load> =
            TiebaApi.getInstance()
                .pbFloorFlow(threadId, postId, forumId, page, subPostId)
                .map<PbFloorResponse, SubPostsPartialChange.Load> { response ->
                    val data = checkNotNull(response.data_)
                    val post = checkNotNull(data.post)
                    val page = checkNotNull(data.page)
                    val forum = checkNotNull(data.forum)
                    val thread = checkNotNull(data.thread)
                    val subPosts = data.subpost_list.map { SubPostItemData(it) }.toImmutableList()
                    SubPostsPartialChange.Load.Success(
                        data.anti?.wrapImmutable(),
                        forum.wrapImmutable(),
                        thread.wrapImmutable(),
                        post.wrapImmutable(),
                        post.contentRenders,
                        subPosts,
                        page.current_page < page.total_page,
                        page.current_page,
                        page.total_page,
                        page.total_count
                    )
                }
                .onStart {
                    emit(if (preview != null) SubPostsPartialChange.Load.Preview(preview)
                        else SubPostsPartialChange.Load.Start)
                }
                .catch { emit(SubPostsPartialChange.Load.Failure(it)) }

        private fun SubPostsUiIntent.LoadMore.producePartialChange(): Flow<SubPostsPartialChange.LoadMore> =
            TiebaApi.getInstance()
                .pbFloorFlow(threadId, postId, forumId, page, 0L)
                .map<PbFloorResponse, SubPostsPartialChange.LoadMore> { response ->
                    val data = checkNotNull(response.data_)
                    val page = checkNotNull(data.page)
                    check(page.current_page == this.page) { "Unexpected reply page" }
                    val returnedPostId = data.post?.id ?: 0L
                    check(returnedPostId == 0L || returnedPostId == postId) { "Unexpected parent post" }
                    val subPosts = data.subpost_list.map { SubPostItemData(it) }.toImmutableList()
                    SubPostsPartialChange.LoadMore.Success(
                        this,
                        subPosts,
                        page.current_page < page.total_page,
                        page.total_page,
                        page.total_count,
                        data.anti?.wrapImmutable(),
                    )
                }
                .onStart { emit(SubPostsPartialChange.LoadMore.Start(this@producePartialChange)) }
                .catch { emit(SubPostsPartialChange.LoadMore.Failure(this@producePartialChange, it)) }

        private fun SubPostsUiIntent.Agree.producePartialChange(): Flow<SubPostsPartialChange.Agree> =
            TiebaApi.getInstance()
                .opAgreeFlow(
                    threadId.toString(),
                    (subPostId ?: postId).toString(),
                    if (agree) 0 else 1,
                    objType = if (subPostId == null) 1 else 2
                )
                .map<AgreeBean, SubPostsPartialChange.Agree> {
                    SubPostsPartialChange.Agree.Success(subPostId, agree)
                }
                .onStart { emit(SubPostsPartialChange.Agree.Start(subPostId, agree)) }
                .catch { emit(SubPostsPartialChange.Agree.Failure(subPostId, !agree, it)) }

        fun SubPostsUiIntent.DeletePost.producePartialChange(): Flow<SubPostsPartialChange.DeletePost> =
            TiebaApi.getInstance()
                .delPostFlow(
                    forumId,
                    forumName,
                    threadId,
                    subPostId ?: postId,
                    tbs,
                    false,
                    deleteMyPost
                )
                .map<CommonResponse, SubPostsPartialChange.DeletePost> {
                    emitGlobalEventSuspend(GlobalEvent.PostDeleted(threadId, postId, subPostId))
                    SubPostsPartialChange.DeletePost.Success(postId, subPostId)
                }
                .catch {
                    emit(
                        SubPostsPartialChange.DeletePost.Failure(
                            it.getErrorCode(),
                            it.getErrorMessage()
                        )
                    )
                }
    }

}

// The locator and the footer can ask for the same page before Start reaches the UI.
// A refresh, deletion or failed request advances the generation, allowing a fresh request.
internal fun Flow<SubPostsUiIntent>.pageRequests(): Flow<SubPostsUiIntent.LoadMore> =
    filterIsInstance<SubPostsUiIntent.LoadMore>().distinctUntilChanged()

sealed interface SubPostsUiIntent : UiIntent {
    data class Load(
        val forumId: Long,
        val threadId: Long,
        val postId: Long,
        val subPostId: Long = 0L,
        val page: Int = 1,
        val preview: SubPostsUiState? = null,
    ) : SubPostsUiIntent

    data class LoadMore(
        val forumId: Long,
        val threadId: Long,
        val postId: Long,
        val page: Int,
        val generation: Int,
    ) : SubPostsUiIntent

    data class Agree(
        val forumId: Long,
        val threadId: Long,
        val postId: Long,
        val subPostId: Long? = null,
        val agree: Boolean
    ) : SubPostsUiIntent

    data class DeletePost(
        val forumId: Long,
        val forumName: String,
        val threadId: Long,
        val postId: Long,
        val subPostId: Long? = null,
        val deleteMyPost: Boolean,
        val tbs: String? = null
    ) : SubPostsUiIntent
}

sealed interface SubPostsPartialChange : PartialChange<SubPostsUiState> {
    sealed class Load : SubPostsPartialChange {
        override fun reduce(oldState: SubPostsUiState): SubPostsUiState =
            when (this) {
                is Preview -> Start.reduce(if (oldState.generation == 0) snapshot else oldState)
                is Start -> oldState.copy(
                    isRefreshing = true, isLoading = false,
                    loadFailed = false, moreFailed = false,
                    generation = oldState.generation + 1,
                )

                is Success -> oldState.copy(
                    isRefreshing = false,
                    anti = anti ?: oldState.anti,
                    hasMore = hasMore,
                    firstPage = currentPage,
                    currentPage = currentPage,
                    totalPage = totalPage,
                    totalCount = totalCount,
                    forum = forum,
                    thread = thread,
                    post = post.withParentLocation(oldState.post),
                    postContentRenders = postContentRenders,
                    previewOnly = false,
                    subPosts = oldState.mergeReplies(subPosts, append = false, hasMore = hasMore),
                )

                is Failure -> oldState.copy(
                    isRefreshing = false, loadFailed = true,
                )
            }

        data object Start : Load()
        class Preview(val snapshot: SubPostsUiState) : Load()

        data class Success(
            val anti: ImmutableHolder<Anti>?,
            val forum: ImmutableHolder<SimpleForum>,
            val thread: ImmutableHolder<ThreadInfo>,
            val post: ImmutableHolder<Post>,
            val postContentRenders: ImmutableList<PbContentRender>,
            val subPosts: ImmutableList<SubPostItemData>,
            val hasMore: Boolean,
            val currentPage: Int,
            val totalPage: Int,
            val totalCount: Int,
        ) : Load()

        data class Failure(val throwable: Throwable) : Load()
    }

    sealed class LoadMore(val request: SubPostsUiIntent.LoadMore) : SubPostsPartialChange {
        override fun reduce(oldState: SubPostsUiState): SubPostsUiState {
            // A refresh or deletion may invalidate a page while it is in flight.
            if (oldState.generation != request.generation || oldState.currentPage + 1 != request.page ||
                oldState.isRefreshing || oldState.parentDeleted) return oldState
            return when (this) {
                is Start -> oldState.copy(isLoading = true, moreFailed = false)
                is Success -> oldState.copy(
                    isLoading = false,
                    moreFailed = false,
                    hasMore = hasMore,
                    anti = anti ?: oldState.anti,
                    currentPage = request.page,
                    totalPage = totalPage,
                    totalCount = totalCount,
                    subPosts = oldState.mergeReplies(subPosts, append = true, hasMore = hasMore),
                )
                is Failure -> oldState.copy(
                    isLoading = false, moreFailed = true, generation = oldState.generation + 1,
                )
            }
        }

        class Start(request: SubPostsUiIntent.LoadMore) : LoadMore(request)
        class Success(
            request: SubPostsUiIntent.LoadMore,
            val subPosts: ImmutableList<SubPostItemData>,
            val hasMore: Boolean,
            val totalPage: Int,
            val totalCount: Int,
            val anti: ImmutableHolder<Anti>? = null,
        ) : LoadMore(request)
        class Failure(request: SubPostsUiIntent.LoadMore, val throwable: Throwable) : LoadMore(request)
    }

    sealed class Agree : SubPostsPartialChange {
        abstract val subPostId: Long?
        abstract val hasAgreed: Boolean

        private fun List<SubPostItemData>.updateAgreeStatus(
            subPostId: Long,
            hasAgreed: Boolean,
        ): ImmutableList<SubPostItemData> =
            map {
                if (it.id == subPostId) {
                    it.updateAgreeStatus(if (hasAgreed) 1 else 0)
                } else {
                    it
                }
            }.toImmutableList()

        override fun reduce(oldState: SubPostsUiState): SubPostsUiState {
            val childId = subPostId
            return if (childId == null) {
                oldState.copy(post = oldState.post?.getImmutable { updateAgreeStatus(if (hasAgreed) 1 else 0) })
            } else {
                oldState.copy(subPosts = oldState.subPosts.updateAgreeStatus(childId, hasAgreed))
            }
        }

        data class Start(
            override val subPostId: Long?,
            override val hasAgreed: Boolean
        ) : Agree()

        data class Success(
            override val subPostId: Long?,
            override val hasAgreed: Boolean
        ) : Agree()

        data class Failure(
            override val subPostId: Long?,
            override val hasAgreed: Boolean,
            val throwable: Throwable,
        ) : Agree()
    }

    sealed class DeletePost : SubPostsPartialChange {
        override fun reduce(oldState: SubPostsUiState): SubPostsUiState = when (this) {
            is Success -> {
                if (subPostId == null) {
                    oldState.copy(parentDeleted = true, isLoading = false)
                } else if (oldState.subPosts.none { it.id == subPostId }) {
                    oldState
                } else {
                    val count = (oldState.totalCount - 1).coerceAtLeast(0)
                    oldState.copy(
                        generation = oldState.generation + 1,
                        isLoading = false,
                        totalCount = count,
                        hasMore = oldState.hasMore && count > 0,
                        subPosts = oldState.subPosts.filterNot { it.id == subPostId }.toImmutableList(),
                    )
                }
            }

            is Failure -> oldState
        }

        data class Success(
            val postId: Long,
            val subPostId: Long? = null,
        ) : DeletePost()

        data class Failure(
            val errorCode: Int,
            val errorMessage: String,
        ) : DeletePost()
    }
}

@Immutable
data class SubPostItemData(
    val subPost: ImmutableHolder<SubPostList>,
    val subPostContentRenders: ImmutableList<PbContentRender>,
    val blocked: Boolean = subPost.get { shouldBlock(subPostContentRenders.joinToString("\n")) },
    val fromPreview: Boolean = false,
) {
    constructor(
        subPost: SubPostList,
    ) : this(
        subPost.wrapImmutable(),
        subPost.content.replyContent().renders,
    )

    val id: Long
        get() = subPost.get { id }

    val author: ImmutableHolder<User>?
        get() = subPost.get { author }?.wrapImmutable()
}

private fun SubPostItemData.updateAgreeStatus(hasAgreed: Int): SubPostItemData =
    copy(subPost = subPost.getImmutable { updateAgreeStatus(hasAgreed) })

data class SubPostsUiState(
    val generation: Int = 0,
    val previewOnly: Boolean = false,
    val openingReplyId: Long = 0L,
    val loadFailed: Boolean = false,
    val moreFailed: Boolean = false,
    val parentDeleted: Boolean = false,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,

    val hasMore: Boolean = true,
    val firstPage: Int = 1,
    val currentPage: Int = 1,
    val totalPage: Int = 1,
    val totalCount: Int = 0,

    val anti: ImmutableHolder<Anti>? = null,
    val forum: ImmutableHolder<SimpleForum>? = null,
    val thread: ImmutableHolder<ThreadInfo>? = null,
    val post: ImmutableHolder<Post>? = null,
    val postContentRenders: ImmutableList<PbContentRender> = persistentListOf(),
    val subPosts: ImmutableList<SubPostItemData> = persistentListOf(),
) : UiState

internal fun SubPostsUiState.displayReplies(): ImmutableList<SubPostItemData> {
    if (!previewOnly) return subPosts
    val selected = subPosts.firstOrNull { it.id == openingReplyId && openingReplyId != 0L }
    if (loadFailed) return if (selected == null) subPosts
        else (listOf(selected) + subPosts.filterNot { it.id == openingReplyId }).toImmutableList()
    return if (selected == null) persistentListOf() else persistentListOf(selected)
}

// The floor endpoint sometimes omits the location shown on the thread.
private fun ImmutableHolder<Post>.withParentLocation(previous: ImmutableHolder<Post>?): ImmutableHolder<Post> {
    val current = get()
    val author = current.author ?: return this
    if (author.id <= 0 || author.ip_address.isNotBlank()) return this
    val old = previous?.get() ?: return this
    val oldAuthor = old.author ?: return this
    if (current.id != old.id || author.id != oldAuthor.id || oldAuthor.ip_address.isBlank()) return this
    return current.copy(author = author.copy(ip_address = oldAuthor.ip_address)).wrapImmutable()
}

// A thread preview is a selection, not page one. Keep only the tapped row
// ahead of the server-ordered replies until its own page supplies the real row.
private fun SubPostsUiState.mergeReplies(
    page: List<SubPostItemData>,
    append: Boolean,
    hasMore: Boolean,
): ImmutableList<SubPostItemData> {
    val rows = (if (append) subPosts.filterNot { it.fromPreview } + page else page)
        .distinctBy { it.id }
    if (openingReplyId == 0L) return rows.toImmutableList()
    val selected = rows.firstOrNull { it.id == openingReplyId }
        ?: subPosts.firstOrNull { hasMore && it.fromPreview && it.id == openingReplyId }
        ?: return rows.toImmutableList()
    return (listOf(selected) + rows.filterNot { it.id == openingReplyId }).toImmutableList()
}

internal fun ThreadUiState.replyPreview(threadId: Long, postId: Long, openingReplyId: Long = 0L): SubPostsUiState? {
    if (postId <= 0L || threadInfo?.get { id } != threadId) return null
    val parent = data.firstOrNull { it.post.get { id } == postId }
        ?: latestPosts.firstOrNull { it.post.get { id } == postId } ?: return null
    if (parent.blocked) return null
    val replies = parent.subPosts.distinctBy { it.id }.map {
        SubPostItemData(it.subPost, it.parts, it.blocked, fromPreview = true)
    }.toImmutableList()
    return SubPostsUiState(
        previewOnly = true,
        openingReplyId = openingReplyId,
        isRefreshing = true,
        forum = forum,
        thread = threadInfo,
        anti = anti,
        post = parent.post,
        postContentRenders = parent.contentRenders,
        totalCount = parent.post.get { sub_post_number }.coerceAtLeast(replies.size),
        subPosts = replies,
    )
}

internal fun SubPostsUiState.nextPage(
    threadId: Long,
    fallbackForumId: Long,
    fallbackPostId: Long,
    retry: Boolean = false,
): SubPostsUiIntent.LoadMore? {
    if (post == null || threadId <= 0L) return null
    if (isRefreshing || isLoading || !hasMore || parentDeleted || loadFailed || (moreFailed && !retry)) return null
    val pid = post.get { id }.takeIf { it > 0L } ?: fallbackPostId
    val fid = forum?.get { id }?.takeIf { it > 0L } ?: fallbackForumId
    if (pid <= 0L || fid <= 0L) return null
    return SubPostsUiIntent.LoadMore(fid, threadId, pid, currentPage + 1, generation)
}

sealed interface SubPostsUiEvent : UiEvent
