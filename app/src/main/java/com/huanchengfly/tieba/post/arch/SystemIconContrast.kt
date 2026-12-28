package com.huanchengfly.tieba.post.arch

// Compare WCAG contrast for black and white glyphs against the effective bar surface.
internal fun preferDarkSystemIcons(luminance: Float): Boolean {
    val light = luminance.coerceIn(0f, 1f) + 0.05f
    return light / 0.05f >= 1.05f / light
}
