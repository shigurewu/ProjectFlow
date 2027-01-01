package com.huanchengfly.tieba.post.ui.widgets.compose

import android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
import android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LOCKED
import android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
import android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
import org.junit.Assert.assertEquals
import org.junit.Test

class VideoOrientationTest {
    private var host = SCREEN_ORIENTATION_UNSPECIFIED
    private val requests = mutableListOf<Int>()
    private val orientation = VideoOrientation({ host }) {
        requests.add(it)
        host = it
    }

    @Test
    fun exitingLandscapeReturnsToSystemRotationPolicy() {
        orientation.matchVideo(portrait = false)
        assertEquals(SCREEN_ORIENTATION_LANDSCAPE, host)
        orientation.restore()
        assertEquals(SCREEN_ORIENTATION_UNSPECIFIED, host)
    }

    @Test
    fun repeatedUpdatesAndCleanupRestorePortraitOnlyOnce() {
        host = SCREEN_ORIENTATION_PORTRAIT
        repeat(3) { orientation.matchVideo(portrait = false) }
        repeat(2) { orientation.restore() }
        assertEquals(listOf(SCREEN_ORIENTATION_LANDSCAPE, SCREEN_ORIENTATION_PORTRAIT), requests)
    }

    @Test
    fun matchingPortraitNeedsNoRotation() {
        host = SCREEN_ORIENTATION_PORTRAIT
        orientation.matchVideo(portrait = true)
        orientation.restore()
        assertEquals(emptyList<Int>(), requests)
    }

    @Test
    fun updatedVideoDimensionsDoNotOverwriteOriginalPolicy() {
        orientation.matchVideo(portrait = false)
        orientation.matchVideo(portrait = true)
        assertEquals(SCREEN_ORIENTATION_PORTRAIT, host)
        orientation.restore()
        assertEquals(SCREEN_ORIENTATION_UNSPECIFIED, host)
    }

    @Test
    fun lateUpdatesAndDisposalRespectAnotherScreenTakingOver() {
        orientation.matchVideo(portrait = false)
        host = SCREEN_ORIENTATION_LOCKED
        orientation.matchVideo(portrait = true)
        orientation.restore()
        assertEquals(SCREEN_ORIENTATION_LOCKED, host)
    }
}
