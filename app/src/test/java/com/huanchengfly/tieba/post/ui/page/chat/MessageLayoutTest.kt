package com.huanchengfly.tieba.post.ui.page.chat

import com.huanchengfly.tieba.post.models.database.ImMessage
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Test

class MessageLayoutTest {
    private val zone = TimeZone.getTimeZone("GMT+08:00")
    private fun message(seconds: Long, mine: Boolean = false) =
        ImMessage(createTime = seconds, isMine = mine, fromUid = if (mine) 2 else 1)

    @Test fun consecutiveBubblesShareOneAvatar() {
        val items = listOf(message(1), message(301), message(302))
        assertEquals(MessageLayout(false, true, true), messageLayout(items, 0, zone))
        assertEquals(MessageLayout(true, true, false), messageLayout(items, 1, zone))
        assertEquals(MessageLayout(true, false, false), messageLayout(items, 2, zone))
    }

    @Test fun senderChangeSplitsGroupWithoutRepeatingTime() {
        val items = listOf(message(20), message(21, true))
        assertEquals(MessageLayout(false, false, false), messageLayout(items, 1, zone))
    }

    @Test fun localMidnightAndLongPauseStartTimeSections() {
        for (items in listOf(listOf(message(57599), message(57600)), listOf(message(1), message(302)))) {
            assertEquals(MessageLayout(false, false, true), messageLayout(items, 1, zone))
        }
    }

    @Test fun unknownTimeNeverShowsEpochOrConnects() {
        val items = listOf(message(0), message(20))
        assertEquals(MessageLayout(false, false, false), messageLayout(items, 0, zone))
        assertEquals(MessageLayout(false, false, true), messageLayout(items, 1, zone))
    }
}
