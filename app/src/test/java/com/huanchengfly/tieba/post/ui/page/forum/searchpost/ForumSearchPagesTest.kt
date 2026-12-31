package com.huanchengfly.tieba.post.ui.page.forum.searchpost

import com.huanchengfly.tieba.post.api.models.SearchThreadBean
import com.huanchengfly.tieba.post.ui.page.forum.searchpost.ForumSearchPostPartialChange.LoadMore
import com.huanchengfly.tieba.post.ui.page.forum.searchpost.ForumSearchPostPartialChange.Refresh
import com.huanchengfly.tieba.post.ui.page.pageSessions
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class ForumSearchPagesTest {
    private fun hit(keyword: String, pid: String = "1", cid: String = "0") = SearchThreadBean.ThreadInfoBean(
        tid = "1", pid = pid, cid = cid, title = keyword, content = "", time = "0", modifiedTime = 0,
        postNum = "0", likeNum = "0", shareNum = "0", forumId = "1", forumName = "f",
        user = SearchThreadBean.UserInfoBean(null, null, portrait = null), type = 1,
        forumInfo = SearchThreadBean.ForumInfo("f", ""),
    )

    @Test
    fun refreshCancelsActiveAppendBeforeNewPageArrives() = runBlocking {
        var session = ""
        var cancelled = false
        val items = flowOf("A", "B").pageSessions(
            appends = flowOf(2),
            refresh = { keyword -> session = keyword; flowOf(keyword + "1") },
            canAppend = { true },
            append = { page ->
                flow {
                    if (session == "A") {
                        try { awaitCancellation() } finally { cancelled = true }
                    }
                    emit(session + page)
                }
            },
        ).toList()
        assertTrue(cancelled)
        assertEquals(listOf("A1", "B1", "B2"), items)
    }

    @Test
    fun rejectsWrongKeywordSortFilterPageAndOldSameKeywordGeneration() {
        val first = Refresh.Success("B", persistentListOf(hit("B")), true, 1, 2)
            .reduce(ForumSearchPostUiState())
        val page = LoadMore.Success("B", persistentListOf(hit("B", "2")), false, 2, 1, 2)
        assertSame(first, page.copy(keyword = "A").reduce(first))
        assertSame(first, page.copy(sortType = 2).reduce(first))
        assertSame(first, page.copy(filterType = 1).reduce(first))
        assertSame(first, page.copy(page = 3).reduce(first))
        val pending = Refresh.Start("B", "f", 1, 2).reduce(first)
        assertSame(pending, page.reduce(pending))
        val refreshed = Refresh.Success("B", persistentListOf(hit("B")), true, 1, 2).reduce(pending)
        assertSame(refreshed, page.reduce(refreshed))
        assertSame(refreshed, LoadMore.Failure(IOException(), 0, 2).reduce(refreshed))
        assertEquals(2, page.copy(generation = refreshed.generation).reduce(refreshed).currentPage)
    }

    @Test
    fun newSearchErrorDoesNotShowPriorResults() {
        val first = Refresh.Success("A", persistentListOf(hit("A")), true, 1, 2).reduce(ForumSearchPostUiState())
        val next = Refresh.Start("B", "f", 1, 2).reduce(first)
        val failed = Refresh.Failure(IOException()).reduce(next)
        assertEquals("B", failed.keyword)
        assertTrue(failed.data.isEmpty())
        assertFalse(failed.hasMore)
        assertFalse(failed.isRefreshing)
    }

    @Test
    fun retryKeepsDistinctFloorsAndSubRepliesWithinSameThread() {
        val first = Refresh.Success("B", persistentListOf(hit("B")), true, 1, 2).reduce(ForumSearchPostUiState())
        val error = LoadMore.Failure(IOException(), 0, 2).reduce(LoadMore.Start(0, 2).reduce(first))
        assertTrue(error.appendError is IOException)
        assertEquals(1, error.currentPage)
        val page = persistentListOf(hit("B"), hit("B", "1", "3"), hit("B", "2"))
        val retried = LoadMore.Success("B", page, false, 2, 1, 2).reduce(LoadMore.Start(0, 2).reduce(error))
        assertEquals(page, retried.data)
        assertNull(retried.appendError)
        assertFalse(retried.hasMore)
    }
}
