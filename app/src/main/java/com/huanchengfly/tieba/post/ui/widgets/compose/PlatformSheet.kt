package com.huanchengfly.tieba.post.ui.widgets.compose

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.AnimationVector
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.TwoWayConverter
import androidx.compose.animation.core.VectorizedAnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import com.kyant.shapes.UnevenRoundedRectangle
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.FlowShapes
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign

internal data class PlatformSheet(
    val shape: Shape,
    val surface: Color,
    val scrim: Color,
    val motion: AnimationSpec<Float>
)

@Composable
internal fun platformOverlayScrim(): Color {
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    return MaterialTheme.colorScheme.scrim.copy(alpha = if (glass) 0.22f else 0.32f)
}

@Composable
internal fun platformSheet(replySheetActive: State<Boolean>? = null): PlatformSheet {
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val colors = MaterialTheme.colorScheme
    // Keep the navigator and anchors alive. Pick the curve when each gesture settles.
    val currentGlass = rememberUpdatedState(glass)
    val motion = remember(replySheetActive) {
        object : AnimationSpec<Float> {
            private val apple = spring<Float>(dampingRatio = 0.94f, stiffness = 390f)
            private val pixel = tween<Float>(320, easing = CubicBezierEasing(0.2f, 0f, 0f, 1f))
            private val glassReplies = spring<Float>(dampingRatio = .94f, stiffness = 720f)
            private val pixelReplies = tween<Float>(230, easing = CubicBezierEasing(.16f, .55f, .2f, 1f))

            override fun <V : AnimationVector> vectorize(
                converter: TwoWayConverter<Float, V>
            ): VectorizedAnimationSpec<V> {
                val replies = replySheetActive?.value == true
                val spec = when {
                    currentGlass.value -> if (replies) glassReplies else apple
                    else -> if (replies) pixelReplies else pixel
                }
                return spec.vectorize(converter)
            }
        }
    }
    return if (glass) PlatformSheet(
        UnevenRoundedRectangle(topStart = 34.dp, topEnd = 34.dp),
        colors.surface, platformOverlayScrim(), motion
    ) else PlatformSheet(
        FlowShapes.sheet, colors.surfaceContainerHigh, platformOverlayScrim(), motion
    )
}
