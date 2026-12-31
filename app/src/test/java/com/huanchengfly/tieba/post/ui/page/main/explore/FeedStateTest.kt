package com.huanchengfly.tieba.post.ui.page.main.explore

import com.huanchengfly.tieba.post.api.models.protos.ThreadInfo
import com.huanchengfly.tieba.post.api.models.protos.userLike.ConcernData
import com.huanchengfly.tieba.post.arch.wrapImmutable
import com.huanchengfly.tieba.post.ui.models.ThreadItemData
import com.huanchengfly.tieba.post.ui.page.main.explore.concern.ConcernPartialChange
import com.huanchengfly.tieba.post.ui.page.main.explore.concern.ConcernUiState
import com.huanchengfly.tieba.post.ui.page.main.explore.hot.HotPartialChange
import com.huanchengfly.tieba.post.ui.page.main.explore.hot.HotUiState
import com.huanchengfly.tieba.post.ui.page.main.explore.personalized.PersonalizedPartialChange
import com.huanchengfly.tieba.post.ui.page.main.explore.personalized.PersonalizedUiState
import com.huanchengfly.tieba.post.ui.page.main.explore.personalized.forForums
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class FeedStateTest {
    private fun row(id: Long, forum: Long) = ThreadItemData(
        thread = ThreadInfo(id = id, threadId = id, forumId = forum).wrapImmutable(),
        blocked = false,
        hidden = false
    )

    private fun card(id: Long) = ConcernData(recommendType = 1, threadList = ThreadInfo(id = id))

    @Test fun accountsTabsGuestsAndCursorsDoNotShareKeys() {
        val keys = listOf("concern", "personalized", "hot", "concern:lastRequestUnix")
            .flatMap { tab -> listOf(null, "1", "2").map { feedKey(tab, it) } }
        assertEquals(12, keys.distinct().size)
        assertEquals(feedKey("concern", null), feedKey("concern", ""))
    }

    @Test fun missingAndUnsupportedCardsAreSkippedOnBothPages() {
        val missing = ConcernData(recommendType = 1)
        val unsupported = card(4).copy(recommendType = 2)
        val first = ConcernPartialChange.Refresh.Success(
            listOf(card(1), missing, card(0), unsupported, card(2)), true, "page-2"
        ).reduce(ConcernUiState())
        assertEquals(listOf(1L, 2L), first.data.map { it.threadId })
        val next = ConcernPartialChange.LoadMore.Success(
            listOf(missing, card(2), card(3)), true, "page-2"
        ).reduce(first)
        assertEquals(listOf(1L, 2L, 3L), next.data.map { it.threadId })
        assertFalse(next.hasMore)
        val recovered = ConcernPartialChange.Refresh.Success(emptyList(), true, "")
            .reduce(ConcernPartialChange.Refresh.Failure(Exception("offline")).reduce(next))
        assertFalse(recovered.hasMore)
        assertNull(recovered.error)
    }

    @Test fun missingMetadataDoesNotDoubleCountOptimisticVotes() {
        val short = ThreadInfo(threadId = 5, agreeNum = 7).asFeedThread()!!
        assertEquals(5L, short.id)
        val confirmed = short.withFeedVote(1).withFeedVote(1)
        assertEquals(8, confirmed.agreeNum)
        assertEquals(1, confirmed.agree?.hasAgree)
        assertEquals(7, confirmed.withFeedVote(0).agreeNum)
    }

    @Test fun lateHotTabCannotReplaceNewSelectionOrDuplicateKeys() {
        val tabA = HotPartialChange.RefreshThreadList.Start("A").reduce(HotUiState())
        val tabB = HotPartialChange.RefreshThreadList.Start("B").reduce(tabA)
        val late = HotPartialChange.RefreshThreadList.Success("A", listOf(ThreadInfo(id = 1))).reduce(tabB)
        assertSame(tabB, late)
        val success = HotPartialChange.RefreshThreadList.Success(
            "B", listOf(ThreadInfo(id = 2), ThreadInfo(threadId = 2), ThreadInfo())
        ).reduce(late)
        assertEquals("B", success.currentTabCode)
        assertEquals(listOf(2L), success.threadList.map { it.get().id })
        val pending = HotPartialChange.RefreshThreadList.Start("C").reduce(success)
        val failed = HotPartialChange.RefreshThreadList.Failure("C", Exception("offline")).reduce(pending)
        assertEquals("B", failed.currentTabCode)
        assertNull(failed.pendingTabCode)
    }

    @Test fun successfulEmptyRetryClearsThePreviousFailure() {
        val failed = PersonalizedPartialChange.Refresh.Failure(Exception("offline")).reduce(PersonalizedUiState())
        assertNotNull(failed.error)
        val retry = PersonalizedPartialChange.Refresh.Start.reduce(failed)
        val recovered = PersonalizedPartialChange.Refresh.Success(emptyList()).reduce(retry)
        assertFalse(recovered.isRefreshing)
        assertNull(recovered.error)
        assertTrue(recovered.data.isEmpty())
        val pageFailure = PersonalizedPartialChange.LoadMore.Failure(2, Exception("timeout")).reduce(recovered)
        val pageRetry = PersonalizedPartialChange.LoadMore.Success(2, listOf(row(1, 1))).reduce(pageFailure)
        assertNull(pageRetry.error)
    }

    @Test fun followingChangesRefilterExistingRowsAndKeepReadMarkerInBounds() {
        val previous = PersonalizedPartialChange.Refresh.Success(listOf(row(1, 20))).reduce(PersonalizedUiState())
        val feed = PersonalizedPartialChange.Refresh.Success(listOf(row(2, 10), row(3, 20))).reduce(previous)
        assertSame(feed, feed.forForums(null))
        assertTrue(feed.forForums(emptySet()).data.isEmpty())
        assertEquals(listOf(2L), feed.forForums(setOf(10L)).data.map { it.thread.get().id })
        val other = feed.forForums(setOf(20L))
        assertEquals(listOf(3L, 1L), other.data.map { it.thread.get().id })
        assertEquals(1, other.refreshPosition)
    }

    @Test fun refreshCancelsOldPageAndDropsOverlappingRequests() = runBlocking {
        withTimeout(2_000) {
            val finish = CompletableDeferred<Unit>()
            val calls = mutableListOf<Int>()
            val results = flow {
                emit(2)
                emit(2)
                emit(1)
                emit(1)
                emit(3)
                finish.complete(Unit)
            }.feedPageChanges(refresh = 1) { page ->
                flow {
                    calls += page
                    if (page == 2) awaitCancellation()
                    finish.await()
                    emit(page)
                }
            }.toList()
            assertEquals(listOf(2, 1), calls)
            assertEquals(listOf(1), results)
        }
    }
}
