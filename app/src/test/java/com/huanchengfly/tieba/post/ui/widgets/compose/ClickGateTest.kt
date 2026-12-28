package com.huanchengfly.tieba.post.ui.widgets.compose

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ClickGateTest {
    @Test fun quietPeriodRestartsOnRepeatedTap() {
        val gate = ClickGate()
        assertTrue(gate.accept(0L, 500L))
        assertFalse(gate.accept(499L, 500L))
        assertFalse(gate.accept(500L, 500L))
        assertTrue(gate.accept(1000L, 500L))
    }

    @Test fun independentControlsAndDisabledDelay() {
        val first = ClickGate()
        val second = ClickGate()
        assertTrue(first.accept(25L, 500L))
        assertTrue(second.accept(25L, 500L))
        assertTrue(first.accept(25L, 0L))
    }
}
