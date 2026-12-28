// Adapted from Kyant0/AndroidLiquidGlass — https://github.com/Kyant0/AndroidLiquidGlass (Apache 2.0).
// Mirrored from compose-miuix-ui example and KernelSU.

package com.huanchengfly.tieba.post.ui.widgets.compose.dock

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

internal class InteractiveHighlight(
    private val animationScope: CoroutineScope,
    private val dark: Boolean,
) {
    private val pressProgressAnimationSpec = spring(1f, 600f, 0.001f)
    private val pressProgressAnimation = Animatable(0f, 0.001f)
    private var point by mutableStateOf(Offset.Zero)

    val modifier: Modifier = Modifier.drawWithCache {
        val radius = (size.minDimension * 1.2f).coerceAtLeast(1f)
        val spot = Brush.radialGradient(
            colors = listOf(dockPressLight(dark), Color.White.copy(alpha = 0f)),
            center = Offset.Zero,
            radius = radius,
        )
        onDrawBehind {
            val progress = pressProgressAnimation.value.coerceIn(0f, 1f)
            if (progress > 0f) {
                translate(point.x.coerceIn(0f, size.width), point.y.coerceIn(0f, size.height)) {
                    drawCircle(spot, radius, Offset.Zero, alpha = progress)
                }
            }
        }
    }

    val gestureModifier: Modifier = Modifier.pointerInput(this@InteractiveHighlight) {
        inspectDragGestures(
            onDragStart = { down ->
                point = down.position
                animateLight(1f)
            },
            onDragEnd = { animateLight(0f) },
            onDragCancel = { animateLight(0f) },
        ) { change, _ -> point = change.position }
    }

    private fun animateLight(target: Float) {
        animationScope.launch { pressProgressAnimation.animateTo(target, pressProgressAnimationSpec) }
    }
}

internal fun dockPressLight(dark: Boolean) = Color.White.copy(alpha = if (dark) .03f else .11f)
