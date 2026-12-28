package com.huanchengfly.tieba.post.ui.widgets.compose.video

import org.junit.Assert.assertEquals
import org.junit.Test

class ScrubTargetTest {
    @Test fun longClipSensitivity() {
        assertEquals(90_000L, scrubTarget(60_000, 180_000, 500f, 1000, false))
        assertEquals(75_000L, scrubTarget(60_000, 180_000, 500f, 1000, true))
    }
    @Test fun shortClipsAndEdges() {
        for (glass in listOf(true, false)) {
            assertEquals(5_000L, scrubTarget(10_000, 20_000, -250f, 1000, glass))
            assertEquals(0L, scrubTarget(100, 20_000, -1800f, 1000, glass))
            assertEquals(20_000L, scrubTarget(100, 20_000, 1800f, 1000, glass))
        }
    }
    @Test fun unknownSizeOrDuration() {
        assertEquals(0L, scrubTarget(100, -1, 40f, 100, true))
        assertEquals(100L, scrubTarget(100, 500, 40f, 0, false))
        assertEquals(100L, scrubTarget(100, 500, Float.NaN, 100, true))
    }
}
