package com.huanchengfly.tieba.post.ui.page.chat

import com.huanchengfly.tieba.post.im.HISTORY_GROUP_ID
import com.huanchengfly.tieba.post.models.database.ImMessage
import org.junit.Assert.*
import org.junit.Test

class ChatTimelineTest {
    private fun message(id: Long, time: Long = id) = ImMessage(
        id = id, uid = "100", peerUid = 7, msgId = id, fromUid = 7, createTime = time,
        groupId = 1, content = "text $id",
    )

    @Test fun firstAndOlderPagesAreBoundedWithATieBreakerForEqualTimes() {
        val rows = (65L downTo 1L).map { message(it, time = 42) }
        val first = ChatTimeline().prepend(rows.take(31))
        assertEquals((36L..65L).toList(), first.messages.map { it.msgId })
        assertEquals(36L, first.oldest?.msgId)
        assertTrue(first.hasOlder)
        val second = first.prepend(rows.drop(30).take(31))
        assertEquals((6L..65L).toList(), second.messages.map { it.msgId })
        assertTrue(second.hasOlder)
        val full = second.prepend(rows.drop(60))
        assertEquals((1L..65L).toList(), full.messages.map { it.msgId })
        assertFalse(full.hasOlder)
        assertEquals(30, first.messages.size)
    }

    @Test fun olderImportsOnlySetThePagingFlagUntilTheUserScrollsUp() {
        val original = ChatTimeline().prepend(listOf(message(51), message(50)))
        val after = original.inserted((1L..30L).map { message(it) })
        assertSame(original.messages, after.messages)
        assertTrue(after.hasOlder)
        val newest = after.inserted(listOf(message(52)))
        assertEquals(listOf(50L, 51L, 52L), newest.messages.map { it.msgId })
        assertTrue(newest.hasOlder)
    }

    @Test fun lateInsertedRowsRemainSortedWithoutDuplicates() {
        val initial = ChatTimeline().prepend(listOf(message(5), message(3)))
        val changed = initial.inserted(listOf(message(6), message(4), message(3)))
        assertEquals((3L..6L).toList(), changed.messages.map { it.msgId })
        assertFalse(changed.hasOlder)
    }

    @Test fun crossProtocolDuplicatesDoNotMoveTheRawPagingCursor() {
        val live = message(10)
        val old = live.copy(groupId = HISTORY_GROUP_ID, msgId = Long.MIN_VALUE + live.msgId)
        val page = ChatTimeline().prepend(listOf(live)).prepend(listOf(old))
        assertEquals(listOf(live), page.messages)
        assertEquals(old, page.oldest)
        assertEquals(listOf(live), ChatTimeline().prepend(listOf(old)).inserted(listOf(live)).messages)
    }

    @Test fun readReceiptsOnlyUseVisibleIncomingLiveMessages() {
        val outgoing = message(100).copy(isMine = true)
        val historical = message(99).copy(msgId = -1, groupId = HISTORY_GROUP_ID)
        assertNull(visibleIncomingId(listOf(outgoing, historical)))
        assertEquals(80L, visibleIncomingId(listOf(message(77), outgoing, message(80), historical)))
    }
}
