package com.huanchengfly.tieba.post.ui.theme.flow

import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.ui.geometry.Offset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GlassPressTrackerTest {
    private val tracker = GlassPressTracker()
    private val first = PressInteraction.Press(Offset.Zero)
    private val second = PressInteraction.Press(Offset.Zero)

    @Test fun sameFrameTapStillReleases() {
        assertEquals(GlassPressPhase.Down, tracker.update(first))
        assertEquals(GlassPressPhase.Release, tracker.update(PressInteraction.Release(first)))
        assertNull(tracker.update(PressInteraction.Release(first)))
    }

    @Test fun scrollingCancelsWithoutTapPulse() {
        tracker.update(first)
        assertEquals(GlassPressPhase.Cancel, tracker.update(PressInteraction.Cancel(first)))
        assertNull(tracker.update(PressInteraction.Release(first)))
    }

    @Test fun onlyLastFingerEndsFeedback() {
        tracker.update(first)
        assertNull(tracker.update(second))
        assertNull(tracker.update(FocusInteraction.Focus()))
        assertNull(tracker.update(PressInteraction.Release(first)))
        assertEquals(GlassPressPhase.Release, tracker.update(PressInteraction.Release(second)))
    }
}
