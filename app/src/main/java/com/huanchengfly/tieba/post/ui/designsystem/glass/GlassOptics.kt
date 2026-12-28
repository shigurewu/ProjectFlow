package com.huanchengfly.tieba.post.ui.designsystem.glass

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

internal enum class GlassLayer { Header, Dock, Controls, Menu }

// Capsules use a uniform tint. Their bevel comes from the lens and glint.
internal data class GlassOptics(
    val blur: Dp,
    val bevel: Dp,
    val displacement: Dp,
    val bodyAlpha: Float,
    val edgeAlpha: Float = bodyAlpha,
)

internal fun GlassLayer.optics(strength: Float, dark: Boolean): GlassOptics? {
    if (!strength.isFinite() || strength <= 0f) return null
    val a = strength.coerceAtMost(1f)
    val center = if (dark) .64f else .61f
    val fade = 1f - a
    return when (this) {
        GlassLayer.Dock -> GlassOptics(
            blur = (2f + 3f * fade).dp,
            bevel = (14f + 8f * a).dp,
            displacement = (25f * a).dp,
            bodyAlpha = center + .06f * fade,
        )
        GlassLayer.Controls -> GlassOptics(
            blur = (2f + 2f * fade).dp,
            bevel = (10f + 6f * a).dp,
            displacement = (22f * a).dp,
            bodyAlpha = center + .08f * fade,
        )
        GlassLayer.Header -> GlassOptics(
            blur = (4f + 3f * fade).dp,
            bevel = 12.dp,
            displacement = (12f * a).dp,
            bodyAlpha = .74f + .12f * fade,
            edgeAlpha = .34f + .30f * fade,
        )
        GlassLayer.Menu -> GlassOptics(
            blur = (5f + 4f * fade).dp,
            bevel = 14.dp,
            displacement = (16f * a).dp,
            bodyAlpha = .72f + .10f * fade,
            edgeAlpha = .36f + .26f * fade,
        )
    }
}
