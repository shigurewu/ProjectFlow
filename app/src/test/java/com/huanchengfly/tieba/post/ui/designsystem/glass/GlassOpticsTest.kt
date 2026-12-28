package com.huanchengfly.tieba.post.ui.designsystem.glass

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.ui.common.theme.compose.glassColorScheme
import com.huanchengfly.tieba.post.ui.widgets.compose.dock.dockIndicatorTint
import com.huanchengfly.tieba.post.ui.widgets.compose.dock.dockPressLight
import com.huanchengfly.tieba.post.ui.widgets.compose.dock.indicatorBounds
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GlassOpticsTest {
    @Test fun capsulesHaveNoHorizontalTintBandsOverPhotos() {
        for (surface in listOf(Color.Black, Color.White)) {
            for (layer in listOf(GlassLayer.Controls, GlassLayer.Dock)) {
                for (strength in listOf(.1f, .6f, 1f)) {
                    val optics = layer.optics(strength, surface == Color.Black)!!
                    assertEquals(SolidColor(surface.copy(alpha = optics.bodyAlpha)), layer.surfaceTint(surface, optics))
                }
            }
        }
    }

    @Test fun labelAreaRemainsReadableOverBrightAndDarkContent() {
        for (dark in listOf(false, true)) {
            val scheme = glassColorScheme(Color(0xFF4E9EF5), "TonalSpot", dark, false)
            val ink = scheme.onSurface
            for (image in listOf(Color.White, Color.Black)) {
                for (strength in listOf(.1f, .6f, 1f)) {
                    for (layer in listOf(GlassLayer.Controls, GlassLayer.Dock)) {
                        val alpha = layer.optics(strength, dark)!!.bodyAlpha
                        val body = scheme.surface.copy(alpha = alpha).compositeOver(image)
                        val selected = dockIndicatorTint(ink, dark).compositeOver(body)
                        val swatches = if (layer == GlassLayer.Dock) {
                            listOf(body, selected, dockPressLight(dark).compositeOver(selected))
                        } else listOf(body)
                        for (background in swatches) {
                            val a = ink.luminance()
                            val b = background.luminance()
                            val ratio = (maxOf(a, b) + .05f) / (minOf(a, b) + .05f)
                            assertTrue("$layer dark=$dark strength=$strength contrast=$ratio", ratio >= 4.5f)
                        }
                    }
                }
            }
        }
    }

    @Test fun strengthIncreasesRefractionInsteadOfFrost() {
        for (layer in GlassLayer.entries) for (dark in listOf(true, false)) {
            val low = layer.optics(.1f, dark)!!
            val normal = layer.optics(.6f, dark)!!
            val high = layer.optics(1f, dark)!!
            assertTrue(low.blur > normal.blur && normal.blur > high.blur)
            assertTrue(low.displacement < normal.displacement && normal.displacement < high.displacement)
            assertTrue(low.edgeAlpha > normal.edgeAlpha && normal.edgeAlpha > high.edgeAlpha)
            if (layer == GlassLayer.Header || layer == GlassLayer.Menu) {
                assertTrue(high.edgeAlpha < high.bodyAlpha)
            } else {
                assertEquals(high.bodyAlpha, high.edgeAlpha, 0f)
            }
            assertTrue(high.bodyAlpha in .6f..1f)
            assertTrue(high.displacement > high.blur)
            if (layer == GlassLayer.Controls || layer == GlassLayer.Dock) {
                assertTrue(normal.blur <= 4.dp)
                assertTrue(normal.displacement > normal.blur * 3)
            }
        }
    }

    @Test fun invalidOrDisabledSettingsNeverRequestALens() {
        for (layer in GlassLayer.entries) {
            for (value in listOf(0f, -1f, Float.NaN, Float.POSITIVE_INFINITY)) {
                assertNull(layer.optics(value, true))
            }
            assertEquals(layer.optics(1f, false), layer.optics(2f, false))
        }
    }

    @Test fun lensFitsTheSameInsetAtBothEndsAndStretchesBetweenSlots() {
        for (width in listOf(180, 257, 413, 1061)) for (count in 2..5) {
            val height = 46
            val start = indicatorBounds(width, height, count, 0f)
            val end = indicatorBounds(width, height, count, count - 1f)
            assertEquals(0, start.left)
            assertEquals(width, end.right)
            assertEquals(height, start.height)
            assertEquals(height, end.height)
            assertEquals(start, indicatorBounds(width, height, count, -.1f))
            assertEquals(end, indicatorBounds(width, height, count, count + .1f))
            val moving = indicatorBounds(width, height, count, .5f)
            assertTrue(moving.width > start.width && moving.height < height)
            for (i in 0..(count - 1) * 20) {
                val lens = indicatorBounds(width, height, count, i / 20f)
                assertTrue(lens.left >= 0 && lens.right <= width)
                assertEquals(height, lens.top + lens.bottom)
            }
        }
    }
}
