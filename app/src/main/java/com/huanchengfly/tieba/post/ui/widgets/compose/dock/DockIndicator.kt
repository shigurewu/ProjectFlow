package com.huanchengfly.tieba.post.ui.widgets.compose.dock

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawPlainBackdrop
import com.kyant.backdrop.effects.lens
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

internal fun dockIndicatorTint(ink: Color, dark: Boolean) = ink.copy(alpha = if (dark) .13f else .10f)

// The caller already removed the shell inset. Keep both ends concentric at rest.
internal fun indicatorBounds(width: Int, height: Int, count: Int, position: Float): IntRect {
    val index = position.coerceIn(0f, count - 1f)
    val lane = width.toFloat() / count
    val stretch = abs(sin(index * PI)).toFloat()
    val center = (index + .5f) * lane
    val half = lane * (.5f + .15f * stretch)
    val top = (height * .045f * stretch).roundToInt()
    return IntRect(
        (center - half).roundToInt().coerceAtLeast(0), top,
        (center + half).roundToInt().coerceAtMost(width), height - top,
    )
}

internal fun Modifier.dockIndicator(
    count: Int,
    motion: DampedDragAnimation,
    shell: Backdrop?,
    ink: Color,
    dark: Boolean,
    strength: Float,
): Modifier {
    // Only remeasure this empty lens during the morph, never the tab labels.
    val positioned = layout { measurable, constraints ->
        val bounds = indicatorBounds(constraints.maxWidth, constraints.maxHeight, count, motion.value)
        val lens = measurable.measure(Constraints.fixed(bounds.width, bounds.height))
        layout(constraints.maxWidth, constraints.maxHeight) {
            lens.placeRelative(bounds.left, bounds.top)
        }
    }
    val tint = dockIndicatorTint(ink, dark)
    if (shell == null) return positioned.background(tint, CircleShape)
    // Refract the already filtered shell once, without another blur or white rim.
    return positioned.drawPlainBackdrop(
        backdrop = shell,
        shape = { CircleShape },
        effects = {
            // Register the motion dependency during Backdrop's pre-measure pass.
            val pressure = motion.pressProgress.coerceIn(0f, 1f)
            if (!size.isSpecified || size.minDimension <= 0f) return@drawPlainBackdrop
            val radius = size.minDimension * .5f
            lens(
                refractionHeight = minOf((6f + 5f * pressure).dp.toPx(), radius * .9f),
                refractionAmount = minOf((5f + 10f * pressure).dp.toPx() * strength, radius),
                depthEffect = true,
            )
        },
        onDrawSurface = {
            drawRect(tint, alpha = 1f - .45f * motion.pressProgress.coerceIn(0f, 1f))
        },
    )
}
