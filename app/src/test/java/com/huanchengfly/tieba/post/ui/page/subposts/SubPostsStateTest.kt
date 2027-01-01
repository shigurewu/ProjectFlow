package com.huanchengfly.tieba.post.ui.page.subposts

import com.huanchengfly.tieba.post.api.models.protos.Anti
import com.huanchengfly.tieba.post.api.models.protos.PbContent
import com.huanchengfly.tieba.post.api.models.protos.Post
import com.huanchengfly.tieba.post.api.models.protos.SimpleForum
import com.huanchengfly.tieba.post.api.models.protos.SubPost
import com.huanchengfly.tieba.post.api.models.protos.SubPostList
import com.huanchengfly.tieba.post.api.models.protos.ThreadInfo
import com.huanchengfly.tieba.post.api.models.protos.User
import com.huanchengfly.tieba.post.api.models.protos.mediaDimensions
import com.huanchengfly.tieba.post.arch.wrapImmutable
import com.huanchengfly.tieba.post.ui.page.subposts.SubPostsPartialChange.Agree
import com.huanchengfly.tieba.post.ui.page.subposts.SubPostsPartialChange.DeletePost
import com.huanchengfly.tieba.post.ui.page.subposts.SubPostsPartialChange.Load
import com.huanchengfly.tieba.post.ui.page.subposts.SubPostsPartialChange.LoadMore
import com.huanchengfly.tieba.post.ui.page.thread.PostItemData
import com.huanchengfly.tieba.post.ui.page.thread.ThreadPartialChange
import com.huanchengfly.tieba.post.ui.page.thread.ThreadUiState
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class SubPostsStateTest {
    private fun reply(id: Long) = SubPostItemData(
        SubPostList(id = id).wrapImmutable(), persistentListOf(), blocked = false
    )

    private val loaded = Load.Success(
        Anti(tbs = "first").wrapImmutable(), SimpleForum(id = 10).wrapImmutable(),
        ThreadInfo().wrapImmutable(), Post(id = 8).wrapImmutable(), persistentListOf(),
        persistentListOf(reply(100), reply(101), reply(100)), true, 1, 2, 3
    )
    private val base = loaded.reduce(Load.Start.reduce(SubPostsUiState()))
    private val page = checkNotNull(base.nextPage(9, 0, 0))
    private val success = LoadMore.Success(
        page, persistentListOf(reply(101), reply(102), reply(102)), false, 2, 3
    )

    private fun previewThread(): ThreadUiState {
        val rows = (100L..102L).map { id ->
            com.huanchengfly.tieba.post.ui.page.thread.SubPostItemData(
                SubPostList(id = id).wrapImmutable(), androidx.compose.ui.text.AnnotatedString("preview"),
                persistentListOf(), blocked = false,
            )
        }
        val parent = PostItemData(
            Post(id = 8, floor = 5, author = User(id = 4), sub_post_number = 3).wrapImmutable(),
            false, persistentListOf(), persistentListOf(rows[0], rows[1], rows[2]),
        )
        return ThreadUiState(threadInfo = ThreadInfo(id = 9).wrapImmutable(), data = persistentListOf(parent))
    }

    @Test fun fifthFloorAppearsImmediatelyWithoutIncreasingTheThreeReplyCount() {
        val preview = checkNotNull(previewThread().replyPreview(9, 8))
        val first = Load.Preview(preview).reduce(SubPostsUiState())
        assertEquals(5, first.post?.get { floor })
        assertEquals(3, first.totalCount)
        assertEquals(listOf(100L, 101L, 102L), first.subPosts.map { it.id })
        assertTrue(first.isRefreshing)
        assertNull(first.nextPage(9, 10, 8))
        assertEquals(base, loaded.reduce(first))
    }

    @Test fun repliesBeforeTheTargetKeepTheirServerOrder() {
        val preview = checkNotNull(previewThread().replyPreview(9, 8))
        val opening = Load.Preview(preview).reduce(SubPostsUiState())
        assertTrue(opening.displayReplies().isEmpty())
        val full = loaded.copy(
            subPosts = persistentListOf(reply(105), reply(100), reply(101), reply(101))
        ).reduce(opening)
        assertEquals(listOf(105L, 100L, 101L), full.displayReplies().map { it.id })
        assertEquals(2, full.displayReplies().indexOfFirst { it.id == 101L })
        assertEquals(3, full.totalCount)
        assertEquals(8L, full.post?.get { id })
    }

    @Test fun viewAllDoesNotFlashPreviewRowsInTheWrongOrder() {
        val preview = checkNotNull(previewThread().replyPreview(9, 8))
        assertTrue(preview.displayReplies().isEmpty())
        val full = loaded.copy(subPosts = persistentListOf(reply(102), reply(100))).reduce(preview)
        assertEquals(listOf(102L, 100L), full.displayReplies().map { it.id })
        val offline = Load.Failure(Exception()).reduce(preview)
        assertEquals(3, offline.displayReplies().size)
    }

    @Test fun laterTargetIsNotInsertedOnTheFirstPageOrDuplicated() {
        val preview = checkNotNull(previewThread().replyPreview(9, 8))
        val first = loaded.reduce(Load.Preview(preview).reduce(SubPostsUiState()))
        assertEquals(listOf(100L, 101L), first.displayReplies().map { it.id })
        val after = success.reduce(first)
        assertEquals(listOf(100L, 101L, 102L), after.displayReplies().map { it.id })
        assertTrue(after.displayReplies().none { it.fromPreview })
        assertNull(after.nextPage(9, 10, 8))
        val deleted = DeletePost.Success(8, 102).reduce(after)
        assertEquals(listOf(100L, 101L), success.reduce(deleted).displayReplies().map { it.id })
        val missing = loaded.copy(hasMore = false).reduce(first)
        assertEquals(listOf(100L, 101L), missing.displayReplies().map { it.id })
    }

    @Test fun openingOnTheLastPageCanWalkBackToPageOneWithoutChangingTheTail() {
        val last = loaded.copy(currentPage = 3, totalPage = 3, hasMore = false)
            .reduce(Load.Start.reduce(SubPostsUiState()))
        val older = checkNotNull(last.nextPage(9, 0, 0, previous = true))
        assertEquals(2, older.page)
        val loading = LoadMore.Start(older).reduce(last)
        assertTrue(loading.loadingPrevious)
        assertNull(loading.nextPage(9, 0, 0, previous = true))
        val twoPages = LoadMore.Success(
            older, persistentListOf(reply(98), reply(99), reply(100)), true, 3, 5
        ).reduce(loading)
        assertEquals(listOf(98L, 99L, 100L, 101L), twoPages.displayReplies().map { it.id })
        assertEquals(3, twoPages.currentPage)
        assertNull(twoPages.nextPage(9, 0, 0))
        val oldest = checkNotNull(twoPages.nextPage(9, 0, 0, previous = true))
        assertEquals(1, oldest.page)
        val full = LoadMore.Success(oldest, persistentListOf(reply(97)), true, 3, 5).reduce(twoPages)
        assertEquals(listOf(97L, 98L, 99L, 100L, 101L), full.displayReplies().map { it.id })
        assertNull(full.nextPage(9, 0, 0, previous = true))
    }

    @Test fun previousPageRetryIsIndependentAndCannotRestoreAnOldList() {
        val middle = loaded.copy(currentPage = 2, totalPage = 3).reduce(Load.Start.reduce(base))
        val previous = checkNotNull(middle.nextPage(9, 0, 0, previous = true))
        val failed = LoadMore.Failure(previous, Exception()).reduce(LoadMore.Start(previous).reduce(middle))
        assertTrue(failed.previousFailed)
        assertFalse(failed.moreFailed)
        assertNull(failed.nextPage(9, 0, 0, previous = true))
        assertEquals(3, failed.nextPage(9, 0, 0)?.page)
        val retry = checkNotNull(failed.nextPage(9, 0, 0, previous = true, retry = true))
        val result = LoadMore.Success(retry, persistentListOf(reply(99)), true, 3, 4)
        val deleted = DeletePost.Success(8, 101).reduce(LoadMore.Start(retry).reduce(failed))
        assertFalse(deleted.loadingPrevious)
        assertSame(deleted, result.reduce(deleted))
        val refreshed = loaded.reduce(Load.Start.reduce(failed))
        assertSame(refreshed, result.reduce(refreshed))
        val retried = result.reduce(LoadMore.Start(retry).reduce(failed))
        assertFalse(retried.previousFailed)
        assertEquals(3, retried.nextPage(9, 0, 0)?.page)
    }

    @Test fun parentLocationOnlyFallsBackForTheSameFloorAndAuthor() {
        val original = base.copy(post = Post(id = 8, author = User(id = 4, ip_address = "江苏")).wrapImmutable())
        fun location(id: Long, uid: Long, value: String = "") = loaded.copy(
            post = Post(id = id, author = User(id = uid, ip_address = value)).wrapImmutable()
        ).reduce(original).post?.get { author?.ip_address }
        assertEquals("江苏", location(8, 4))
        assertEquals("上海", location(8, 4, "上海"))
        assertEquals("", location(9, 4))
        assertEquals("", location(8, 5))
    }

    @Test fun previewNeverBorrowsAnUnrelatedOrBlockedParent() {
        val thread = previewThread()
        assertNull(thread.replyPreview(99, 8))
        assertNull(thread.replyPreview(9, 99))
        assertNull(thread.copy(data = persistentListOf(thread.data.single().copy(blocked = true))).replyPreview(9, 8))
        val latest = thread.copy(data = persistentListOf(), latestPosts = thread.data)
        assertEquals(8L, latest.replyPreview(9, 8)?.post?.get { id })
    }

    @Test fun missingProfileDoesNotHideTheParentOrItsReplies() {
        val thread = previewThread()
        val anonymous = thread.data.single().copy(
            post = Post(id = 8, floor = 5, author_id = 4, sub_post_number = 3).wrapImmutable(),
        )
        val preview = checkNotNull(thread.copy(data = persistentListOf(anonymous)).replyPreview(9, 8))
        assertEquals(5, preview.post?.get { floor })
        assertEquals(3, preview.subPosts.size)
    }

    @Test fun failedRefreshKeepsOriginalAndRetryReplacesPreview() {
        val preview = checkNotNull(previewThread().replyPreview(9, 8))
        val first = Load.Preview(preview).reduce(SubPostsUiState())
        val failed = Load.Failure(Exception()).reduce(first)
        assertTrue(failed.loadFailed)
        assertEquals(preview.post, failed.post)
        assertEquals(3, failed.subPosts.size)
        val retry = loaded.reduce(Load.Start.reduce(failed))
        assertEquals(listOf(100L, 101L), retry.subPosts.map { it.id })
        assertFalse(retry.loadFailed)
    }

    @Test fun resolvesIdsWhenOpenedByChildAndRetainsAnti() {
        assertEquals(10L, page.forumId)
        assertEquals(8L, page.postId)
        assertEquals(2, page.page)
        assertEquals(page, base.nextPage(9, 3, 4))
        assertEquals("first", success.reduce(base).anti?.get()?.tbs)
        assertNull(SubPostsUiState().nextPage(9, 0, 0))
    }

    @Test fun overlappingPagesKeepFirstAppearanceAndOnlyAdvanceOnce() {
        assertEquals(listOf(100L, 101L), base.subPosts.map { it.id })
        val loading = LoadMore.Start(page).reduce(base)
        assertNull(loading.nextPage(9, 0, 0))
        val after = success.reduce(loading)
        assertEquals(listOf(100L, 101L, 102L), after.subPosts.map { it.id })
        assertSame(after, success.reduce(after))
        assertNull(after.nextPage(9, 0, 0))
    }

    @Test fun locatorAndFooterShareOneRequestPerGeneration() = runBlocking {
        val refreshed = loaded.reduce(Load.Start.reduce(base))
        val next = checkNotNull(refreshed.nextPage(9, 0, 0))
        val retry = checkNotNull(LoadMore.Failure(next, Exception()).reduce(refreshed)
            .nextPage(9, 0, 0, retry = true))
        val requests = flowOf(page, page, SubPostsUiIntent.Agree(10, 9, 8, 100, true),
            page, next, next, retry, retry).pageRequests().toList()
        assertEquals(listOf(page, next, retry), requests)
    }

    @Test fun refreshDropsInflightPagesAndReplacesReplies() {
        val refreshing = Load.Start.reduce(LoadMore.Start(page).reduce(base))
        val fresh = loaded.copy(
            subPosts = persistentListOf(reply(103), reply(103)), currentPage = 3, totalPage = 4
        ).reduce(refreshing)
        assertEquals(3, fresh.firstPage)
        assertEquals(4, fresh.nextPage(9, 0, 0)?.page)
        assertEquals(listOf(103L), fresh.subPosts.map { it.id })
        assertSame(fresh, success.reduce(fresh))
        val again = loaded.reduce(refreshing)
        assertSame(again, LoadMore.Failure(page, Exception()).reduce(again))
    }

    @Test fun offlineLoadAndEmptySuccessAreDistinct() {
        val offline = Load.Failure(Exception()).reduce(Load.Start.reduce(SubPostsUiState()))
        assertTrue(offline.loadFailed)
        assertFalse(offline.isRefreshing)
        val empty = loaded.copy(subPosts = persistentListOf(), totalCount = 0, hasMore = false)
            .reduce(Load.Start.reduce(offline))
        assertFalse(empty.loadFailed)
        assertNotNull(empty.post)
        assertTrue(empty.subPosts.isEmpty())
        assertNull(empty.nextPage(9, 0, 0))
    }

    @Test fun failedAppendWaitsForManualRetryAndKeepsContent() {
        val failed = LoadMore.Failure(page, Exception()).reduce(LoadMore.Start(page).reduce(base))
        assertEquals(base.subPosts, failed.subPosts)
        assertTrue(failed.moreFailed)
        assertNull(failed.nextPage(9, 0, 0))
        val retry = checkNotNull(failed.nextPage(9, 0, 0, retry = true))
        assertEquals(page.page, retry.page)
        assertSame(failed, success.reduce(failed))
        val retried = LoadMore.Success(
            retry, persistentListOf(reply(102)), false, 2, 3, Anti(tbs = "retry").wrapImmutable()
        ).reduce(LoadMore.Start(retry).reduce(failed))
        assertFalse(retried.moreFailed)
        assertEquals("retry", retried.anti?.get()?.tbs)
        assertEquals(3, retried.subPosts.size)
    }

    @Test fun childDeletionIsIdempotentAndOldPageCannotRestoreIt() {
        val delete = DeletePost.Success(8, 101)
        val after = delete.reduce(LoadMore.Start(page).reduce(base))
        assertEquals(listOf(100L), after.subPosts.map { it.id })
        assertEquals(2, after.totalCount)
        assertSame(after, delete.reduce(after))
        assertSame(after, success.reduce(after))
        assertFalse(after.isLoading)
        val closed = DeletePost.Success(8).reduce(after)
        assertTrue(closed.parentDeleted)
        assertNull(closed.nextPage(9, 0, 0))
    }

    @Test fun threadDeletionUpdatesBothNormalAndNewReplies() {
        val child = SubPostList(id = 101)
        val inline = com.huanchengfly.tieba.post.ui.page.thread.SubPostItemData(
            child.wrapImmutable(), androidx.compose.ui.text.AnnotatedString("preview"),
            persistentListOf(), blocked = false
        )
        val parent = PostItemData(
            Post(id = 8, sub_post_number = 2, sub_post_list = SubPost(
                sub_post_list = listOf(child)
            )).wrapImmutable(), false, persistentListOf(), persistentListOf(inline)
        )
        val thread = ThreadUiState(data = persistentListOf(parent), latestPosts = persistentListOf(parent))
        val after = ThreadPartialChange.DeletePost.Success(8, 101).reduce(thread)
        assertTrue(after.data.single().subPosts.isEmpty())
        assertTrue(after.data.single().post.get().sub_post_list!!.sub_post_list.isEmpty())
        assertEquals(1, after.data.single().post.get().sub_post_number)
        assertEquals(1, after.latestPosts.single().post.get().sub_post_number)
        assertEquals(after, ThreadPartialChange.DeletePost.Success(9).reduce(after))
        val removed = ThreadPartialChange.DeletePost.Success(8).reduce(after)
        assertTrue(removed.data.isEmpty())
        assertTrue(removed.latestPosts.isEmpty())
    }

    @Test fun absentVoteCanBeLikedOnceAndRolledBack() {
        val liked = Agree.Success(100, true).reduce(Agree.Start(100, true).reduce(base))
        assertEquals(1, liked.subPosts.first().subPost.get().agree?.hasAgree)
        assertEquals(1L, liked.subPosts.first().subPost.get().agree?.diffAgreeNum)
        val rollback = Agree.Failure(100, false, Exception()).reduce(liked)
        assertEquals(0L, rollback.subPosts.first().subPost.get().agree?.diffAgreeNum)
        assertEquals(1L, Agree.Success(null, true).reduce(base).post?.get()?.agree?.agreeNum)
    }

    @Test fun mediaDimensionsPreferValidMetadata() {
        assertEquals(10 to 20, PbContent(bsize = "10,20", width = 9, height = 7).mediaDimensions())
        assertEquals(9 to 7, PbContent(bsize = "0,20", width = 9, height = 7).mediaDimensions())
        assertEquals(80 to 90, PbContent(bsize = "?", bigSize = "80,90").mediaDimensions())
        assertEquals(0 to 0, PbContent(width = 9).mediaDimensions())
    }

    @Test fun photoBoundsForPortraitWideMultiAndUnknownSizes() {
        assertEquals(ReplyPhotoSize(72f, 108f, true), replyPhotoSize(1, 5, true, false))
        assertEquals(ReplyPhotoSize(60f, 180f, true), replyPhotoSize(1, 5, false, false))
        assertEquals(ReplyPhotoSize(200f, 100f, false), replyPhotoSize(2, 1, false, false))
        assertEquals(ReplyPhotoSize(56f, 56f, false), replyPhotoSize(2, 1, true, true))
        assertEquals(ReplyPhotoSize(72f, 72f, false), replyPhotoSize(0, 0, true, false))
    }
}
