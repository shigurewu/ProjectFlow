package com.huanchengfly.tieba.post.ui.page.thread

import org.junit.Test
import org.junit.Assert.assertEquals

class PollFractionTest {
    @Test fun emptyOrInconsistentTotalsStayInBounds() {
        assertEquals(0f, pollFraction(0, 0), 0f)
        assertEquals(0f, pollFraction(8, -1), 0f)
        assertEquals(0f, pollFraction(-2, 7), 0f)
        assertEquals(1f, pollFraction(9, 7), 0f)
        assertEquals(.25f, pollFraction(2, 8), 0f)
    }
}
