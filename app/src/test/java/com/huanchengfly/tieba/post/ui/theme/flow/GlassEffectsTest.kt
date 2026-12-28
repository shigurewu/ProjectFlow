package com.huanchengfly.tieba.post.ui.theme.flow

import org.junit.Assert.*
import org.junit.Test

class GlassEffectsTest {
    @Test fun legacyAndroidNeverProbesShaders() {
        for (api in 23..32) {
            assertFalse(supportsGlassRuntime(api) { error("Unexpected shader probe on API $api") })
        }
    }

    @Test fun android13StillRequiresWorkingShaders() {
        assertFalse(supportsGlassRuntime(33) { false })
        assertTrue(supportsGlassRuntime(33) { true })
        assertTrue(supportsGlassRuntime(35) { true })
    }

    @Test fun samplingRequiresAllConditions() {
        val effect = GlassEffect.resolve(true, .7f)
        assertTrue(effect.canSample(true, true, true))
        assertFalse(effect.canSample(false, true, true))
        assertFalse(effect.canSample(true, false, true))
        assertFalse(effect.canSample(true, true, false))
        assertFalse(effect.copy(enabled = false).canSample(true, true, true))
        val zero = GlassEffect.resolve(true, 0f)
        assertTrue(zero.enabled)
        assertFalse(zero.canSample(true, true, true))
    }

    @Test fun dockAndControlsAreIndependent() {
        val keys = GlassRegion.entries.flatMap { listOf(it.enabledKey, it.strengthKey) }
        assertEquals(4, keys.distinct().size)
        assertFalse(keys.contains("flow_glass_enabled"))
        assertFalse(keys.contains("flow_glass_strength"))
    }

    @Test fun clampInvalidSettings() {
        assertEquals(0.6f, GlassEffect.resolve(true, Float.NaN).strength, 0f)
        assertEquals(0f, GlassEffect.resolve(true, -1f).strength, 0f)
        assertEquals(1f, GlassEffect.resolve(true, 3f).strength, 0f)
        assertFalse(GlassEffect.resolve(false, .8f).enabled)
    }
}
