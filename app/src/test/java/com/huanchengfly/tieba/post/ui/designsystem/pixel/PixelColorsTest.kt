package com.huanchengfly.tieba.post.ui.designsystem.pixel

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.huanchengfly.tieba.post.ui.common.theme.compose.flowColorScheme
import com.huanchengfly.tieba.post.ui.common.theme.compose.flowDisplayScheme
import com.materialkolor.ktx.toHct
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PixelColorsTest {
    private fun ratio(a: Color, b: Color): Float {
        val x = a.luminance()
        val y = b.luminance()
        return (maxOf(x, y) + .05f) / (minOf(x, y) + .05f)
    }

    @Test fun controlsStayDistinctAndReadableAcrossPalettes() {
        val seeds = listOf(Color(0xFF4E9EF5), Color(0xFF6750A4), Color(0xFF008744), Color(0xFFC02D5E), Color.Gray)
        for (seed in seeds) for (style in listOf("TonalSpot", "Neutral", "Vibrant")) {
            for (dark in listOf(false, true)) for (oled in listOf(false, true)) {
                if (oled && !dark) continue
                val wallpaper = flowColorScheme(seed, style, dark, false)
                for (system in listOf(null, wallpaper)) {
                    val c = flowDisplayScheme(seed, style, dark, oled, system)
                    val tag = "$seed $style dark=$dark oled=$oled system=${system != null}"
                    assertEquals(tag, 3, setOf(c.surfaceContainer, c.pixelBarSurface, c.pixelSegmentTrack).size)
                    val bar = ratio(c.pixelBarSurface, c.pixelBarIndicator.background)
                    val filter = ratio(c.pixelSegmentTrack, c.pixelSegmentIndicator.background)
                    assertTrue("$tag navigation fill $bar", bar >= 1.4f)
                    assertTrue("$tag segment fill $filter", filter >= 1.25f)
                    val fills = listOf(c.pixelBarIndicator, c.pixelSegmentIndicator, c.pixelReplyAction,
                        c.pixelInboxIcon(true), c.pixelInboxIcon(false)) + PixelAccent.entries.map { c.pixelAccent(it) }
                    for (fill in fills) {
                        val contrast = ratio(fill.foreground, fill.background)
                        assertTrue("$tag $fill contrast $contrast", contrast >= 4.5f)
                    }
                    assertNotEquals(tag, c.pixelInboxIcon(false).background, c.pixelInboxIcon(true).background)
                }
            }
        }
    }

    @Test fun settingsGroupsRemainDistinctWhenMonetRepeatsAContainer() {
        val seed = Color(0xFFC02D5E)
        for (dark in listOf(false, true)) {
            val base = flowColorScheme(seed, "TonalSpot", dark, false)
            val wallpaper = base.copy(secondaryContainer = base.primaryContainer)
            val c = flowDisplayScheme(seed, "TonalSpot", dark, false, wallpaper)
            assertEquals(3, PixelAccent.entries.map { c.pixelAccent(it).background }.distinct().size)
            assertEquals(c.surfaceContainerHighest, c.pixelInboxIcon(false).background)
            assertEquals(c.primaryContainer, c.pixelInboxIcon(true).background)
        }
    }

    @Test fun blueSurfacesAreSubduedWithoutMutingTheAccentPalette() {
        val seed = Color(0xFF4E9EF5)
        for (dark in listOf(false, true)) {
            val wallpaper = flowColorScheme(seed, "TonalSpot", dark, false)
            val c = flowDisplayScheme(seed, "TonalSpot", dark, false, wallpaper)
            assertEquals(wallpaper.primary, c.primary)
            assertEquals(wallpaper.tertiaryContainer, c.tertiaryContainer)
            assertTrue(c.surfaceContainer.toHct().chroma < if (dark) 12.0 else 9.0)
            assertEquals(3, PixelAccent.entries.map { c.pixelAccent(it).background }.distinct().size)
            assertEquals(if (dark) c.primaryContainer else c.primary, c.pixelReplyAction.background)
            assertTrue(ratio(c.pixelBarSurface, c.pixelBarIndicator.background) >
                ratio(c.pixelBarSurface, c.secondaryContainer))
        }
    }
}
