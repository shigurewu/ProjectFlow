package com.huanchengfly.tieba.post.ui.widgets.compose.picker

import org.junit.Assert.assertEquals
import org.junit.Test

class ClockTimeTest {
    @Test fun everyMinuteRoundTrips() {
        for (hour in 0..23) for (minute in 0..59) {
            val t = ClockTime(hour, minute)
            assertEquals(t, ClockTime.parse(t.format(true)))
            assertEquals(t, ClockTime.parse(t.format(false)))
        }
    }
    @Test fun noonAndMidnight() {
        assertEquals("00:01", ClockTime.parse("12:01 am").format(true))
        assertEquals("12:59", ClockTime.parse("12:59 PM").format(true))
        assertEquals("11:59 PM", ClockTime.parse("23:59").format(false))
    }
    @Test fun invalidStoredTime() {
        for (invalid in listOf("", "24:00", "1:60", "00:00 PM", "12:00 xx"))
            assertEquals("09:00", ClockTime.parse(invalid).format(true))
    }
}
