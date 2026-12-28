package com.huanchengfly.tieba.post.ui.theme.flow

import org.junit.Assert.*
import org.junit.Test

class FlowDesignTest {
    @Test fun profilesNeverWriteToLegacyOrOtherStyleKeys() {
        val keys = FlowDesign.entries.flatMap {
            listOf(it.fontKey, it.layoutKey, it.feedbackKey, it.hapticsKey, it.fadePagesKey, it.fadeTabsKey, it.hideBarKey)
        }
        assertEquals(keys.size, keys.distinct().size)
        assertTrue(keys.intersect(setOf(LegacyFontKey, LegacyLayoutKey, LegacyFeedbackKey)).isEmpty())
    }

    @Test fun preserveExistingNavigationSettings() {
        assertEquals("flow_fade_pages", FlowDesign.Glass.fadePagesKey)
        assertEquals("auto_hide_bottom_bar", FlowDesign.Glass.hideBarKey)
        assertEquals("pixel_auto_hide_bottom_bar", FlowDesign.Pixel.hideBarKey)
        assertEquals("pixel_fade_tabs", FlowDesign.Pixel.fadeTabsKey)
    }

    @Test fun resolveInvalidStyleToPixel() {
        assertEquals(FlowDesign.Pixel, FlowDesign.fromPreference("unknown"))
        FlowDesign.entries.forEach { assertEquals(it, FlowDesign.fromPreference(it.name)) }
    }
}
