package com.huanchengfly.tieba.post.services

import com.huanchengfly.tieba.post.NotificationBadge
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UnreadCountsTest {
    @Test fun emptyOrDamagedResponsesDoNotCreateAlerts() {
        assertNull(UnreadCounts.parse(null, null))
        assertNull(UnreadCounts.parse("-1", "invalid"))
        assertEquals(UnreadCounts(0, 4), UnreadCounts.parse(null, " 4 "))
        assertEquals(UnreadCounts(0, 0), UnreadCounts.parse("0", "0"))
        assertEquals(Int.MAX_VALUE, UnreadCounts.parse("2147483647", "9")?.total)
    }

    @Test fun clearingTheBadgeDoesNotReplayItOnReentry() {
        val badge = NotificationBadge()
        badge.update("one", 7)
        assertEquals(0, badge.countFor(null))
        assertEquals(0, badge.countFor("two"))
        assertEquals(7, badge.countFor("one"))
        badge.clear()
        assertEquals(0, badge.countFor("one"))
    }
}
