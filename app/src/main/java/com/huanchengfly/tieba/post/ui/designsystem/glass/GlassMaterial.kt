package com.huanchengfly.tieba.post.ui.designsystem.glass

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.ui.theme.flow.supportsGlassRuntime
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.highlight.HighlightStyle
import com.kyant.backdrop.isRuntimeShaderSupported
import com.kyant.backdrop.shadow.Shadow

internal fun supportsGlassSampling() =
    supportsGlassRuntime(Build.VERSION.SDK_INT) { isRuntimeShaderSupported() }

private fun glint(dark: Boolean, angle: Float) = Highlight(
    width = .5.dp,
    blurRadius = .35.dp,
    alpha = if (dark) .74f else .9f,
    style = HighlightStyle.Default(
        color = Color.White.copy(alpha = .72f),
        blendMode = BlendMode.SrcOver,
        angle = angle,
        falloff = 3.5f,
    ),
)

internal fun Modifier.glassMaterial(
    layer: GlassLayer,
    backdrop: Backdrop?,
    shape: Shape,
    surface: Color,
    outline: Color,
    strength: Float,
    exportedBackdrop: LayerBackdrop? = null,
    lightAngle: () -> Float = { 45f },
): Modifier {
    val dark = surface.red + surface.green + surface.blue < 1.5f
    val optics = layer.optics(strength, dark)
    // The header includes the status inset. Only its lower edge meets content.
    val header = layer == GlassLayer.Header
    val base = if (header) drawWithContent {
        drawContent()
        val y = size.height - .5f
        drawLine(outline.copy(alpha = .5f), Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
    } else this
    if (optics == null || backdrop == null || !supportsGlassSampling()) {
        val fill = base.background(surface.copy(alpha = 0.96f), shape)
        return if (header) fill else fill.border(0.5.dp, outline, shape)
    }
    val tint = layer.surfaceTint(surface, optics)
    return base.drawBackdrop(
        backdrop = backdrop,
        exportedBackdrop = exportedBackdrop,
        shape = { shape },
        shadow = if (layer == GlassLayer.Controls) {
            { Shadow(radius = 8.dp, color = Color.Black.copy(alpha = if (dark) .28f else .12f)) }
        } else null,
        highlight = if (header) null else ({ glint(dark, lightAngle()) }),
        effects = {
            // Backdrop probes the effect once on attach, before the first measure.
            if (!size.isSpecified || size.minDimension <= 0f) return@drawBackdrop
            if (layer != GlassLayer.Menu) vibrancy()
            blur(optics.blur.toPx())
            // Also used for the small circular buttons in the image viewer.
            // Keep the refraction band away from the centre of every shape.
            val radius = size.minDimension * .5f
            lens(
                refractionHeight = minOf(optics.bevel.toPx(), radius * .9f),
                refractionAmount = minOf(optics.displacement.toPx(), radius),
                depthEffect = layer == GlassLayer.Dock || layer == GlassLayer.Controls,
            )
        },
        onDrawSurface = { drawRect(tint) },
    )
}

internal fun GlassLayer.surfaceTint(surface: Color, optics: GlassOptics): Brush {
    val body = surface.copy(alpha = optics.bodyAlpha)
    val edge = surface.copy(alpha = optics.edgeAlpha)
    return when (this) {
        // A vertical gradient cuts straight across the rounded ends on bright photos.
        GlassLayer.Controls, GlassLayer.Dock -> SolidColor(body)
        GlassLayer.Header -> Brush.verticalGradient(0f to surface, .7f to body, 1f to edge)
        GlassLayer.Menu -> Brush.verticalGradient(0f to edge, .05f to body, .95f to body, 1f to edge)
    }
}
