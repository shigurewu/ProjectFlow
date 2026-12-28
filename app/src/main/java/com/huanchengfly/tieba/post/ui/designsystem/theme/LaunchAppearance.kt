package com.huanchengfly.tieba.post.ui.designsystem.theme

import android.content.SharedPreferences
import com.huanchengfly.tieba.post.R

internal enum class LaunchAppearance(val style: Int, val canvas: Int) {
    PixelAuto(R.style.Theme_Splash, R.color.colorSplashBg),
    GlassAuto(R.style.Theme_Splash_Glass, R.color.glass_launch_canvas),
    PixelLight(R.style.Theme_Splash_PixelLight, R.color.launch_pixel_light),
    PixelDark(R.style.Theme_Splash_PixelDark, R.color.launch_pixel_dark),
    GlassLight(R.style.Theme_Splash_GlassLight, R.color.launch_glass_light),
    GlassDark(R.style.Theme_Splash_GlassDark, R.color.launch_glass_dark);

    companion object {
        fun resolve(glass: Boolean, followSystem: Boolean, dark: Boolean) = when {
            followSystem -> if (glass) GlassAuto else PixelAuto
            dark -> if (glass) GlassDark else PixelDark
            else -> if (glass) GlassLight else PixelLight
        }

        fun cached(prefs: SharedPreferences) = resolve(
            prefs.getBoolean("glass", false),
            prefs.getBoolean("followSystem", true),
            prefs.getBoolean("dark", false),
        )
    }
}
