package com.huanchengfly.tieba.post.ui.page.threadstore

import com.huanchengfly.tieba.post.api.models.ThreadStoreBean
import com.huanchengfly.tieba.post.ui.page.threadstore.ThreadStorePartialChange.Delete
import com.huanchengfly.tieba.post.ui.page.threadstore.ThreadStorePartialChange.LoadMore
import com.huanchengfly.tieba.post.ui.page.threadstore.ThreadStorePartialChange.Refresh
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class FavoritesPagesTest {
    private fun favorite(id: Int) = ThreadStoreBean.ThreadStoreInfo(
        threadId = id.toString(), title = "收藏 $id", forumName = "摄影",
        author = ThreadStoreBean.AuthorInfo(name = "用户"), media = emptyList(),
        isDeleted = "0", lastTime = "", type = "", status = "", maxPid = "0",
        minPid = "0", markPid = "0", markStatus = "", postNo = "0", postNoMsg = "", count = "0",
    )

    @Test
    fun overlappingPagesKeepUniqueKeysAndNewProgress() {
        val first = Refresh.Success(listOf(favorite(1), favorite(1), favorite(2)), true)
            .reduce(ThreadStoreUiState())
        val updated = favorite(2).copy(markPid = "77", postNo = "16")
        val next = LoadMore.Success(listOf(updated, favorite(3)), true, 1).reduce(first)
        assertEquals(listOf(favorite(1), updated, favorite(3)), next.data)
        val repeated = LoadMore.Success(listOf(favorite(3)), true, 2).reduce(next)
        assertFalse(repeated.hasMore)
        assertEquals(next.data, repeated.data)
    }

    @Test
    fun deletionBackfillsShiftedPageAndRejectsInflightResults() {
        val rows = (1..42).map(::favorite)
        val first = Refresh.Success(rows.take(20), true).reduce(ThreadStoreUiState())
        val second = LoadMore.Success(rows.drop(20).take(20), true, 1).reduce(first)
        val after = Delete.Success("2").reduce(LoadMore.Start(2, 0).reduce(second))
        assertFalse(after.isLoadingMore)
        val late = LoadMore.Success(rows.drop(40), false, 2, second.generation)
        assertSame(after, late.reduce(after))
        val remaining = rows.filterNot { it.threadId == "2" }
        val requested = after.currentPage + 1
        val filled = LoadMore.Success(
            remaining.drop(requested * 20).take(20), true, requested, after.generation
        ).reduce(after)
        assertEquals(remaining.take(40), filled.data)
        assertEquals("41", filled.data.last().threadId)
    }

    @Test
    fun appendFailureRetriesSamePageAndRefreshRejectsOldResponse() {
        val first = Refresh.Success(listOf(favorite(1)), true).reduce(ThreadStoreUiState())
        val failure = IOException("offline")
        val error = LoadMore.Failure(failure, 0, 1).reduce(LoadMore.Start(1, 0).reduce(first))
        assertSame(failure, error.appendError)
        assertTrue(error.accepts(1, 0))
        val retry = LoadMore.Success(listOf(favorite(2)), true, 1)
        val successful = retry.reduce(error)
        assertNull(successful.appendError)
        assertSame(successful, LoadMore.Failure(failure, 0, 1).reduce(successful))
        val refreshed = Refresh.Success(listOf(favorite(3)), true).reduce(Refresh.Start.reduce(error))
        assertSame(refreshed, retry.reduce(refreshed))
        assertSame(refreshed, LoadMore.Failure(failure, 0, 1).reduce(refreshed))
    }
}
