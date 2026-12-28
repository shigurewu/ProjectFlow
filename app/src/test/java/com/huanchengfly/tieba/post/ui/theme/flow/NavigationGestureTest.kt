package com.huanchengfly.tieba.post.ui.theme.flow

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.lifecycle.Lifecycle.State
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NavigationGestureTest {
    private fun change(wasDown: Boolean, down: Boolean, id: Long = 1L) = PointerInputChange(
        id = PointerId(id), uptimeMillis = 32, position = Offset(50f, 100f), pressed = down,
        previousUptimeMillis = 16, previousPosition = Offset(50f, if (wasDown) 150f else 100f),
        previousPressed = wasDown, isInitiallyConsumed = false,
    )

    private fun NavigationGesture.consumed(entry: String?, state: State?, event: PointerInputChange): Boolean {
        filter(entry, state, listOf(event))
        return event.isConsumed
    }

    @Test fun firstSwipeAfterSystemBackUsesThePageUnderTheFinger() {
        val gesture = NavigationGesture()
        // Back was dispatched without a pointer event before this DOWN.
        assertFalse(gesture.consumed("feed", State.RESUMED, change(false, true)))
        assertFalse(gesture.consumed("feed", State.RESUMED, change(true, true)))
        assertFalse(gesture.consumed("feed", State.RESUMED, change(true, false)))
    }

    @Test fun scrollingAndFlingCanStartBeforeOrAcrossTheFinalFrame() {
        for (end in listOf(State.STARTED, State.RESUMED)) {
            val gesture = NavigationGesture()
            assertTrue(gesture.consumed("feed", State.STARTED, change(false, true)))
            assertFalse(gesture.consumed("feed", State.STARTED, change(true, true)))
            assertFalse(gesture.consumed("feed", end, change(true, true)))
            assertFalse(gesture.consumed("feed", end, change(true, false)))
        }
    }

    @Test fun secondFingerCannotTurnAPendingDragIntoATapAfterResume() {
        val gesture = NavigationGesture()
        assertTrue(gesture.consumed("feed", State.STARTED, change(false, true)))
        val move = change(true, true)
        val second = change(false, true, 2L)
        gesture.filter("feed", State.RESUMED, listOf(move, second))
        assertFalse(move.isConsumed)
        assertTrue(second.isConsumed)
    }

    @Test fun changingEntriesCancelsUntilLiftEvenIfTheOriginalEntryReturns() {
        val gesture = NavigationGesture()
        assertFalse(gesture.consumed("thread", State.RESUMED, change(false, true)))
        assertTrue(gesture.consumed("feed", State.STARTED, change(true, true)))
        assertTrue(gesture.consumed("thread", State.RESUMED, change(true, false)))
        assertFalse(NavigationGesture().consumed("feed", State.RESUMED, change(false, true)))
    }

    @Test fun losingFocusOrLeavingTheBackStackCannotDeliverAClick() {
        for (state in listOf(State.STARTED, State.CREATED, State.DESTROYED, null)) {
            val gesture = NavigationGesture()
            assertFalse(gesture.consumed("thread", State.RESUMED, change(false, true)))
            assertTrue(gesture.consumed("thread", state, change(true, false)))
        }
        assertTrue(NavigationGesture().consumed(null, null, change(false, true)))
    }
}
