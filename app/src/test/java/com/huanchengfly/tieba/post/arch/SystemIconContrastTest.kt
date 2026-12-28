package com.huanchengfly.tieba.post.arch

import org.junit.Assert.*
import org.junit.Test

class SystemIconContrastTest {
    @Test fun chooseReadableIconsAcrossAllTones() {
        for (i in 0..1000) {
            val y = i / 1000f
            val contrast = if (preferDarkSystemIcons(y)) (y + .05f) / .05f else 1.05f / (y + .05f)
            assertTrue(contrast >= 4.5f)
        }
    }

    @Test fun crossoverAndExtremes() {
        assertFalse(preferDarkSystemIcons(0f))
        assertFalse(preferDarkSystemIcons(.17f))
        assertTrue(preferDarkSystemIcons(.18f))
        assertTrue(preferDarkSystemIcons(1f))
    }
}
