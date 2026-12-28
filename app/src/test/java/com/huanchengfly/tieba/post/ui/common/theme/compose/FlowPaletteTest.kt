package com.huanchengfly.tieba.post.ui.common.theme.compose

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.huanchengfly.tieba.post.ui.theme.flow.pixelHeader
import com.huanchengfly.tieba.post.ui.widgets.compose.glassSegmentFill
import org.junit.Assert.*
import org.junit.Test
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.PreferencesSerializer
import androidx.datastore.core.okio.OkioStorage
import okio.FileSystem
import okio.Path.Companion.toPath
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.Rule
import org.junit.rules.TemporaryFolder

class FlowPaletteTest {
    @get:Rule val folder = TemporaryFolder()

    @Test fun oldPreferenceSurvivesReopenAndNewChoicePersists() = runBlocking {
        val file = folder.root.resolve("theme.preferences_pb")
        suspend fun openStore(migrate: Boolean = true, block: suspend (androidx.datastore.core.DataStore<androidx.datastore.preferences.core.Preferences>) -> Unit) {
            val job = SupervisorJob()
            try {
                // File.renameTo cannot replace an existing destination on Windows.
                // Exercise real DataStore migration and protobuf persistence using atomic moves.
                val storage = OkioStorage(FileSystem.SYSTEM, PreferencesSerializer) {
                    file.absolutePath.toPath()
                }
                block(PreferenceDataStoreFactory.create(
                    storage = storage,
                    migrations = if (migrate) listOf(com.huanchengfly.tieba.post.FlowAppearanceMigration) else emptyList(),
                    scope = CoroutineScope(job + Dispatchers.IO)
                ))
            } finally {
                job.cancelAndJoin()
            }
        }
        val other = stringPreferencesKey("unrelated")
        openStore(migrate = false) { it.edit { prefs -> prefs[stringPreferencesKey("theme_scheme_variant")] = "Monochrome"; prefs[other] = "keep" } }
        openStore {
            assertEquals("Neutral", it.data.first()[flowPaletteKey])
            it.edit { prefs -> prefs[flowPaletteKey] = "Vibrant" }
        }
        openStore {
            assertEquals("Vibrant", it.data.first()[flowPaletteKey])
            assertEquals("keep", it.data.first()[other])
        }
    }
    @Test fun bothDisplayPalettesKeepTextReadable() {
        fun checkText(foreground: Color, background: Color, role: String) {
            val a = foreground.luminance()
            val b = background.luminance()
            val ratio = (maxOf(a, b) + 0.05f) / (minOf(a, b) + 0.05f)
            assertTrue("$role contrast $ratio", ratio >= 4.5f)
        }
        for (dark in listOf(false, true)) for (oled in listOf(false, true)) {
            if (oled && !dark) continue
            for (style in listOf("TonalSpot", "Neutral", "Vibrant")) {
                val seed = Color(0xFF4E9EF5)
                val pixel = flowDisplayScheme(seed, style, dark, oled, null)
                val glass = glassColorScheme(seed, style, dark, oled)
                assertNotEquals(pixel.surfaceContainer, glass.surfaceContainer)
                val selection = glass.glassSegmentFill()
                assertTrue(selection.luminance() > glass.surfaceContainerHigh.luminance())
                checkText(glass.onSurface, selection, "Glass selected segment")
                checkText(glass.onSurfaceVariant, glass.surfaceContainerHigh, "Glass segment rail")
                for ((name, scheme) in listOf("Pixel" to pixel, "Glass" to glass)) {
                    val label = "$name $style dark=$dark oled=$oled"
                    checkText(scheme.onPrimary, scheme.primary, "$label primary")
                    checkText(scheme.onSurface, scheme.surface, "$label canvas")
                    checkText(scheme.onSurface, scheme.surfaceContainer, "$label card")
                    checkText(scheme.onSurfaceVariant, scheme.surfaceContainerHighest, "$label search")
                }
            }
        }
    }

    @Test fun pixelHeaderStartsFlushAndElevatesContinuously() {
        for (dark in listOf(false, true)) {
            val colors = flowDisplayScheme(Color.Blue, "TonalSpot", dark, false, null)
            assertEquals(colors.surface, colors.pixelHeader(0f))
            assertEquals(colors.surfaceContainerHigh, colors.pixelHeader(1f))
            assertEquals(colors.surfaceContainerHigh, colors.pixelHeader(2f))
            val start = colors.surface.luminance()
            val end = colors.surfaceContainerHigh.luminance()
            val middle = colors.pixelHeader(.5f).luminance()
            assertTrue(middle > minOf(start, end) && middle < maxOf(start, end))
        }
    }

    @Test fun wallpaperChangesCanvasAndEveryContainerInDayAndNight() {
        for (dark in listOf(false, true)) {
            fun layers(seed: Color): List<Color> {
                val wallpaper = flowColorScheme(seed, "TonalSpot", dark, false)
                val result = flowDisplayScheme(Color.Gray, "TonalSpot", dark, false, wallpaper)
                assertEquals(wallpaper.primary, result.primary)
                assertEquals(result.background, result.surface)
                return listOf(result.surface, result.surfaceContainerLowest, result.surfaceContainerLow,
                    result.surfaceContainer, result.surfaceContainerHigh, result.surfaceContainerHighest)
            }
            val green = layers(Color(0xFF008744))
            val rose = layers(Color(0xFFC02D5E))
            green.zip(rose).forEach { (a, b) ->
                assertNotEquals(a, b)
                if (dark) assertTrue("weak wallpaper tint: $a / $b",
                    (a.green - a.red) - (b.green - b.red) > .07f)
            }
        }
    }

    @Test fun darkReadingContrastAndElevation() {
        for (seed in listOf(Color.Red, Color.Green, Color.Blue, Color.Yellow)) {
            val colors = flowDisplayScheme(seed, "TonalSpot", true, false, null)
            val layers = listOf(colors.surfaceContainerLowest, colors.surface, colors.surfaceContainerLow,
                colors.surfaceContainer, colors.surfaceContainerHigh, colors.surfaceContainerHighest)
            layers.zipWithNext().forEach { (a, b) -> assertTrue(a.luminance() < b.luminance()) }
            for (text in listOf(colors.onSurface, colors.onSurfaceVariant)) {
                assertTrue((text.luminance() + .05f) / (layers.last().luminance() + .05f) >= 4.5f)
            }
        }
    }

    @Test fun migratesLegacyAndUnknownValues() {
        mapOf("Vibrant" to "Vibrant", "Expressive" to "Vibrant", "Rainbow" to "Vibrant",
            "FruitSalad" to "Vibrant", "Neutral" to "Neutral", "Monochrome" to "Neutral",
            "TonalSpot" to "TonalSpot", "Fidelity" to "TonalSpot", "Content" to "TonalSpot",
            "" to "TonalSpot", "unknown" to "TonalSpot").forEach { (stored, expected) ->
            assertEquals(expected, flowPaletteStyle(stored).name)
        }
    }

    @Test fun amoledKeepsMonetAccentRoles() {
        val wallpaper = androidx.compose.material3.darkColorScheme(
            primary = Color(0xFFB6D581),
            secondaryContainer = Color(0xFF444C32),
            surfaceContainer = Color(0xFF24271D),
        )
        val seed = Color(0xFF6750A4)
        val standard = flowColorScheme(seed, "TonalSpot", dark = true, amoled = false, systemScheme = wallpaper)
        val amoled = flowColorScheme(seed, "TonalSpot", dark = true, amoled = true, systemScheme = wallpaper)

        assertSame(wallpaper, standard)
        assertEquals(Color.Black, amoled.surface)
        assertEquals(wallpaper.primary, amoled.primary)
        assertEquals(wallpaper.secondaryContainer, amoled.secondaryContainer)
        assertNotEquals(Color.Black, amoled.surfaceContainer)
    }
    @Test fun allStylesRetainReadableSurfacesAndRespondToSeed() {
        fun contrast(a: Color, b: Color): Float {
            val x = a.luminance()
            val y = b.luminance()
            return (maxOf(x, y) + 0.05f) / (minOf(x, y) + 0.05f)
        }
        for (dark in listOf(false, true)) for (amoled in if (dark) listOf(false, true) else listOf(false)) {
            val variants = listOf("TonalSpot", "Vibrant", "Neutral").map { style ->
                val a = flowColorScheme(Color(0xFF52679A), style, dark, amoled)
                val b = flowColorScheme(Color(0xFF328456), style, dark, amoled)
                assertNotEquals(a.primary, b.primary)
                assertEquals(amoled, a.surface == Color.Black)
                assertNotEquals(a.surface, a.surfaceContainer)
                assertNotEquals(a.surfaceContainer, a.surfaceContainerHigh)
                assertTrue(contrast(a.onSurface, a.surfaceContainer) >= 4.5f)
                assertTrue(contrast(a.onSecondaryContainer, a.secondaryContainer) >= 4.5f)
                a.secondaryContainer to a.surfaceContainer
            }
            assertEquals(3, variants.distinct().size)
        }
    }
}
