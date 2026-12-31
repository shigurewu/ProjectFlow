package com.huanchengfly.tieba.post.ui.page.history.list

import com.huanchengfly.tieba.post.models.database.History
import com.huanchengfly.tieba.post.utils.HistoryUtil
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.fold
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class HistoryWindowTest {
    private val records = (1L..105L).map { History(id = it, timestamp = it) }

    private suspend fun read(
        read: HistoryListUiIntent.Read,
        data: List<History>,
        previous: HistoryListUiState = HistoryListUiState(),
    ) = flowOf(read).historyChanges(
        observeWindow = { limit -> flowOf(data.take(limit + 1)) },
        isToday = { it <= 50L },
    ).fold(previous) { state, change -> change.reduce(state) }

    @Test
    fun deletionBeforeNextPageKeepsBoundaryRowAndBothSections() = runBlocking {
        val first = read(HistoryListUiIntent.Refresh, records)
        assertTrue(first.hasMore)
        assertEquals(100, first.todayHistoryData.size + first.beforeHistoryData.size)
        val after = read(HistoryListUiIntent.LoadMore(1), records.drop(1), first)
        assertEquals((2L..50L).toList(), after.todayHistoryData.map { it.id })
        assertEquals((51L..105L).toList(), after.beforeHistoryData.map { it.id })
        assertFalse(after.hasMore)
    }

    @Test
    fun emptySnapshotOnHiddenTabReplacesAllRowsAndExactPageNeedsNoExtraFetch() = runBlocking {
        val changes = flowOf<HistoryListUiIntent.Read>(HistoryListUiIntent.Refresh).historyChanges(
            observeWindow = { limit ->
                assertEquals(HistoryUtil.PAGE_SIZE, limit)
                flowOf(records.take(limit), emptyList())
            },
            isToday = { true },
        ).toList()
        val exact = changes[1].reduce(HistoryListUiState())
        assertEquals(HistoryUtil.PAGE_SIZE, exact.todayHistoryData.size)
        assertFalse(exact.hasMore)
        assertEquals(HistoryListUiState(), changes.last().reduce(exact))
    }

    @Test
    fun clearCancelsInflightReadAndResetsWindow() = runBlocking {
        var cancelled = false
        val state = flowOf<HistoryListUiIntent.Read>(
            HistoryListUiIntent.LoadMore(1), HistoryListUiIntent.DeleteAll,
        ).historyChanges(
            observeWindow = { limit ->
                if (limit == HistoryUtil.PAGE_SIZE) flowOf(emptyList())
                else flow {
                    try {
                        awaitCancellation()
                    } finally {
                        cancelled = true
                    }
                }
            },
            isToday = { true },
        ).fold(HistoryListUiState(todayHistoryData = records)) { old, change -> change.reduce(old) }
        assertTrue(cancelled)
        assertEquals(HistoryListUiState(), state)
        val late = HistoryListPartialChange.Snapshot(records.drop(100), emptyList(), false, 1)
        assertEquals(state, late.reduce(state))
    }

    @Test
    fun failedReadPreservesExistingRowsAndAllowsRetry() = runBlocking {
        val first = read(HistoryListUiIntent.Refresh, records)
        val failed = flowOf<HistoryListUiIntent.Read>(HistoryListUiIntent.LoadMore(1)).historyChanges(
            observeWindow = { flow { throw IOException("unavailable") } },
            isToday = { true },
        ).fold(first) { state, change -> change.reduce(state) }
        assertEquals(first.todayHistoryData, failed.todayHistoryData)
        assertTrue(failed.error is IOException)
        assertFalse(failed.isLoadingMore)
        val retry = read(HistoryListUiIntent.LoadMore(failed.currentPage), records, failed)
        assertNull(retry.error)
        assertEquals(records, retry.todayHistoryData + retry.beforeHistoryData)
    }
}
