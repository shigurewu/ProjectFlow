package com.huanchengfly.tieba.post.ui.designsystem.theme

import org.junit.Assert.assertEquals
import org.junit.Test

class LaunchAppearanceTest {
    @Test fun autoUsesQualifiedResourcesRegardlessOfLastNightState() {
        for (dark in listOf(false, true)) {
            assertEquals(LaunchAppearance.PixelAuto, LaunchAppearance.resolve(false, true, dark))
            assertEquals(LaunchAppearance.GlassAuto, LaunchAppearance.resolve(true, true, dark))
        }
    }

    @Test fun explicitModesKeepPlatformAndBrightnessTogether() {
        assertEquals(LaunchAppearance.PixelLight, LaunchAppearance.resolve(false, false, false))
        assertEquals(LaunchAppearance.PixelDark, LaunchAppearance.resolve(false, false, true))
        assertEquals(LaunchAppearance.GlassLight, LaunchAppearance.resolve(true, false, false))
        assertEquals(LaunchAppearance.GlassDark, LaunchAppearance.resolve(true, false, true))
    }
}
