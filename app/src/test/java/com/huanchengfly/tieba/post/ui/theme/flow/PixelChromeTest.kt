package com.huanchengfly.tieba.post.ui.theme.flow

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.huanchengfly.tieba.post.ui.common.theme.compose.flowDisplayScheme
import com.huanchengfly.tieba.post.ui.designsystem.pixel.PixelTabShape
import com.huanchengfly.tieba.post.ui.page.settings.custom.appearanceOptionVisible
import com.huanchengfly.tieba.post.ui.page.settings.custom.appearanceSections
import org.junit.Assert.*
import org.junit.Test

class PixelChromeTest {
    @Test fun replyRippleMatchesVisiblePillWithinFullTouchTarget() {
        val shape = PixelTabShape(FlowSpacing.replyFilterInset + FlowSpacing.segmentInset)
        val density = Density(3f)
        val slot = Size(300f, with(density) { FlowSpacing.touch.toPx() })
        val bounds = shape.bounds(slot, density)
        assertEquals(48f * 3f, slot.height, .01f)
        assertEquals(26f * 3f, bounds.height, .01f)
        assertEquals(bounds.top, slot.height - bounds.bottom, .01f)
        assertEquals(bounds.height / 2, bounds.topLeftCornerRadius.x, .01f)
    }

    @Test fun dockRippleStaysCenteredInWideAndNarrowSlots() {
        for (shape in listOf(PixelTabShape.Floating, PixelTabShape.Attached)) {
            for (width in listOf(44f, 110f)) {
                val slot = Size(width, 56f)
                val density = Density(1f)
                val bounds = shape.bounds(slot, density)
                assertEquals(bounds.left, width - bounds.right, .01f)
                assertEquals(bounds.top, slot.height - bounds.bottom, .01f)
                assertTrue(bounds.width <= width)
                assertTrue(bounds.topLeftCornerRadius.x <= minOf(bounds.width, bounds.height) / 2f)
                for (dir in LayoutDirection.entries) {
                    assertEquals(bounds, shape.createOutline(slot, dir, density).roundRect)
                }
            }
        }
    }

    @Test fun toolbarAndSearchStayDistinctWhileScrolling() {
        fun contrast(a: Color, b: Color): Float {
            val x = a.luminance()
            val y = b.luminance()
            return (maxOf(x, y) + .05f) / (minOf(x, y) + .05f)
        }
        for (dark in listOf(false, true)) for (style in listOf("TonalSpot", "Neutral", "Vibrant")) {
            val scheme = flowDisplayScheme(Color(0xFF4E9EF5), style, dark, false, null)
            for (progress in listOf(0f, .5f, 1f)) {
                val background = scheme.pixelHeader(progress, if (dark) scheme.surfaceContainerHigh else scheme.surface)
                assertNotEquals(scheme.surfaceContainerHighest, background)
                assertTrue(contrast(scheme.onSurface, background) >= 4.5f)
                assertEquals(scheme.primary, scheme.pixelHeader(progress, scheme.primary))
            }
            assertTrue(contrast(scheme.onPrimary, scheme.primary) >= 4.5f)
            assertTrue(contrast(scheme.onSurfaceVariant, scheme.surfaceContainerHighest) >= 4.5f)
        }
    }

    @Test fun blackCanvasIsOptInAndNeverChangesDayMode() {
        for (dark in listOf(false, true)) {
            val seed = Color(0xFF03765C)
            val base = flowDisplayScheme(seed, "TonalSpot", dark, false, null)
            val oled = flowDisplayScheme(seed, "TonalSpot", dark, true, base)
            assertNotEquals(Color.Black, base.surface)
            assertEquals(dark, oled.surface == Color.Black)
            assertNotEquals(Color.Black, oled.surfaceContainer)
            assertEquals(base.primary, oled.primary)
            assertEquals(base.secondaryContainer, oled.secondaryContainer)
            if (!dark) assertEquals(base.surface, flowDisplayScheme(seed, "TonalSpot", false, true, null).surface)
        }
    }

    @Test fun appearanceAnchorsReflectDesignAndAndroidVersion() {
        for (glass in listOf(false, true)) for (api in listOf(23, 30, 31, 35)) {
            val keys = appearanceSections(glass, api).values.first()
            assertEquals(!glass, "dark_style" in keys)
            assertEquals(api >= 31, "monet" in keys)
            assertEquals(glass, appearanceOptionVisible("soft_dark_text", glass, api))
            assertEquals(keys.distinct(), keys)
            assertEquals(3 + (if (glass) 0 else 1) + (if (api >= 31) 1 else 0), keys.indexOf("theme_color_label"))
        }
    }

    @Test fun floatingDocksUseDistinctMotion() {
        assertNotEquals(bottomBarEnter(false, true), bottomBarEnter(true, true))
        assertNotEquals(bottomBarExit(false, true), bottomBarExit(true, true))
    }
}
