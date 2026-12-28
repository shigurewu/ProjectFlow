package com.huanchengfly.tieba.post.ui.widgets.compose.dock

import org.junit.Assert.assertEquals
import org.junit.Test

class DockSlotTest {
    @Test fun centersAndBoundaries() {
        for (n in 3..5) for (i in 0 until n) {
            val width = n * 100f + 8f
            val center = 54f + 100f * i
            assertEquals(i.toFloat(), dockSlot(center, width, 4f, n, true, 0), 0f)
            assertEquals(i.toFloat(), dockSlot(width - center, width, 4f, n, false, 0), 0f)
            if (i < n - 1) assertEquals(i + .5f, dockSlot(center + 50f, width, 4f, n, true, 0), 0f)
        }
    }

    @Test fun overshootAndResize() {
        assertEquals(0f, dockSlot(-90f, 408f, 4f, 4, true, 2), 0f)
        assertEquals(3f, dockSlot(490f, 408f, 4f, 4, true, 2), 0f)
        assertEquals(2f, dockSlot(50f, 0f, 4f, 4, true, 2), 0f)
        assertEquals(0f, dockSlot(50f, 100f, 4f, 1, true, 2), 0f)
    }
}
