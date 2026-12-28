package com.huanchengfly.tieba.post

import org.junit.Assert.assertEquals
import org.junit.Test

class TextScaleTest {
    @Test
    fun invalidSavedScaleFallsBackToDefault() {
        for (scale in listOf(Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY, -1f, 0f, 3f)) {
            assertEquals(1f, safeTextScale(scale), 0f)
        }
    }

    @Test
    fun validSavedScaleIsPreserved() {
        for (scale in listOf(0.7f, 0.85f, 1f, 1.5f, 2f)) {
            assertEquals(scale, safeTextScale(scale), 0f)
        }
    }
}
