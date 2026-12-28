package com.huanchengfly.tieba.post.ui.designsystem.theme

import android.app.WallpaperManager
import android.os.Build
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import com.huanchengfly.tieba.post.ui.common.theme.compose.flowDisplayScheme
import com.huanchengfly.tieba.post.ui.common.theme.compose.glassColorScheme
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.materialkolor.ktx.animateColorScheme

internal object ThemeController {
    // SystemUI may apply the resource overlay after this activity regains focus.
    // Read the wallpaper palette directly. No wallpaper pixels or storage permissions.
    @Composable
    fun wallpaperSeed(): Color? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null
        val context = LocalContext.current.applicationContext
        val manager = remember(context) { WallpaperManager.getInstance(context) }
        val color = remember(manager) { mutableStateOf<Color?>(null) }
        val revision = remember(manager) { androidx.compose.runtime.mutableIntStateOf(0) }
        DisposableEffect(manager) {
            val listener = WallpaperManager.OnColorsChangedListener { palette, which ->
                if (which and WallpaperManager.FLAG_SYSTEM != 0) {
                    revision.intValue++
                    color.value = palette?.primaryColor?.toArgb()?.let { Color(it) }
                }
            }
            manager.addOnColorsChangedListener(listener, android.os.Handler(android.os.Looper.getMainLooper()))
            onDispose { manager.removeOnColorsChangedListener(listener) }
        }
        val focused = androidx.compose.ui.platform.LocalWindowInfo.current.isWindowFocused
        LaunchedEffect(manager, focused) {
            if (!focused && color.value != null) return@LaunchedEffect
            val before = revision.intValue
            val argb = withContext(Dispatchers.IO) {
                try {
                    manager.getWallpaperColors(WallpaperManager.FLAG_SYSTEM)?.primaryColor?.toArgb()
                } catch (_: SecurityException) { null }
            }
            if (before == revision.intValue) color.value = argb?.let { Color(it) }
        }
        return color.value
    }

    @Composable
    fun colors(
        design: FlowDesign,
        dark: Boolean,
        amoled: Boolean,
        dynamic: Boolean,
        seed: Color,
        variant: String,
    ): ColorScheme {
        val context = LocalContext.current
        val system = if (dynamic && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val window = androidx.compose.ui.platform.LocalWindowInfo.current
            val wallpaperEvent = remember(context) { androidx.compose.runtime.mutableIntStateOf(0) }
            val generation = remember(context) { androidx.compose.runtime.mutableIntStateOf(0) }
            androidx.compose.runtime.DisposableEffect(context) {
                val manager = android.app.WallpaperManager.getInstance(context)
                val listener = android.app.WallpaperManager.OnColorsChangedListener { _, which ->
                    if (which and android.app.WallpaperManager.FLAG_SYSTEM != 0) wallpaperEvent.intValue++
                }
                manager.addOnColorsChangedListener(listener, android.os.Handler(android.os.Looper.getMainLooper()))
                onDispose { manager.removeOnColorsChangedListener(listener) }
            }
            // Wallpaper callbacks can precede SystemUI applying the resource overlay.
            // Re-sample on focus, then once after the overlay has settled.
            androidx.compose.runtime.LaunchedEffect(window.isWindowFocused, wallpaperEvent.intValue) {
                if (window.isWindowFocused) {
                    generation.intValue++
                    kotlinx.coroutines.delay(750)
                    generation.intValue++
                }
            }
            remember(context, LocalConfiguration.current, dark, generation.intValue) {
                if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }
        } else null
        val target = remember(design, dark, amoled, system, seed, variant) {
            when (design) {
                FlowDesign.Pixel -> flowDisplayScheme(seed, variant, dark, amoled, system)
                FlowDesign.Glass -> glassColorScheme(seed, variant, dark, amoled, system)
            }
        }
        // Changing platform or luminance must not interpolate through low-contrast colors.
        return key(design, dark, amoled) {
            when (design) {
                FlowDesign.Pixel -> animateColorScheme(target)
                FlowDesign.Glass -> target
            }
        }
    }
}
