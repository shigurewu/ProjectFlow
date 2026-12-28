package com.huanchengfly.tieba.post.ui.designsystem.pixel

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance

internal data class PixelFill(val background: Color, val foreground: Color)

private val ColorScheme.darkSurface get() = surface.luminance() < onSurface.luminance()

// Keep transient controls, reading surfaces and persistent bars on separate steps.
internal val ColorScheme.pixelSegmentTrack get() = surfaceContainerLow
internal val ColorScheme.pixelBarSurface get() = surfaceContainerHigh

internal val ColorScheme.pixelBarIndicator: PixelFill
    get() = indicator(secondaryContainer, onSecondaryContainer, if (darkSurface) .13f else .36f)

internal val ColorScheme.pixelSegmentIndicator: PixelFill
    get() = if (darkSurface) PixelFill(secondaryContainer, onSecondaryContainer)
    else indicator(primaryContainer, onPrimaryContainer, .20f)

internal val ColorScheme.pixelReplyAction: PixelFill
    get() = if (darkSurface) PixelFill(primaryContainer, onPrimaryContainer)
    else PixelFill(primary, onPrimary)

internal enum class PixelAccent { Primary, Tertiary, Neutral }

internal fun ColorScheme.pixelAccent(accent: PixelAccent): PixelFill = when (accent) {
    PixelAccent.Primary -> PixelFill(primaryContainer, onPrimaryContainer)
    PixelAccent.Tertiary -> PixelFill(tertiaryContainer, onTertiaryContainer)
    // Some wallpaper palettes give primary and secondary identical container colours.
    PixelAccent.Neutral -> PixelFill(surfaceContainerHighest, onSurfaceVariant)
}

internal fun ColorScheme.pixelInboxIcon(unread: Boolean): PixelFill =
    pixelAccent(if (unread) PixelAccent.Primary else PixelAccent.Neutral)

private fun ColorScheme.indicator(container: Color, label: Color, tint: Float): PixelFill {
    // Standard Monet pairs can put the indicator and its track just two tone
    // steps apart. Keep the original pair if tinting would compromise legibility.
    val fill = lerp(container, primary, tint)
    val luminance = fill.luminance()
    fun readable(color: Color): Boolean {
        val text = color.luminance()
        return (maxOf(text, luminance) + .05f) / (minOf(text, luminance) + .05f) >= 4.5f
    }
    return when {
        readable(label) -> PixelFill(fill, label)
        readable(onSurface) -> PixelFill(fill, onSurface)
        else -> PixelFill(container, label)
    }
}
