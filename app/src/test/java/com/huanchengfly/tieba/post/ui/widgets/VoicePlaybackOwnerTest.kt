package com.huanchengfly.tieba.post.ui.widgets

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class VoicePlaybackOwnerTest {
    private data class Row(val source: String)

    @Test fun disposingAnUnrelatedRowEvenWithTheSameSourceDoesNotStopPlayback() {
        val stopped = mutableListOf<Row>()
        val playback = VoicePlaybackOwner<Row> { stopped.add(it) }
        val playing = Row("same")
        playback.claim(playing)
        playback.release(Row("same"))
        assertTrue(stopped.isEmpty())
        playback.release(playing)
        playback.release()
        assertEquals(1, stopped.size)
        assertSame(playing, stopped.single())
    }

    @Test fun switchingStopsThePreviousRowAndDisposingItLaterKeepsTheNewOne() {
        val stopped = mutableListOf<Row>()
        val playback = VoicePlaybackOwner<Row> { stopped.add(it) }
        val a = Row("a")
        val b = Row("b")
        playback.claim(a)
        playback.claim(a)
        playback.claim(b)
        playback.release(a)
        assertEquals(listOf(a), stopped)
        playback.release()
        assertEquals(listOf(a, b), stopped)
    }
}
