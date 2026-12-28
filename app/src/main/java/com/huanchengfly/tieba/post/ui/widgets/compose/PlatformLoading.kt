package com.huanchengfly.tieba.post.ui.widgets.compose

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.progressSemantics
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
internal fun PlatformLoading(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    strokeWidth: Dp = 3.dp
) {
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val animation = rememberInfiniteTransition(label = "activity")
    val phase by animation.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(if (glass) 800 else 1500, easing = LinearEasing)),
        label = "phase"
    )
    val wave = remember { Path() }
    Canvas(modifier.size(if (glass) 28.dp else 40.dp).progressSemantics()) {
        val radius = size.minDimension / 2f
        if (radius <= 0f) return@Canvas
        val turn = 2.0 * PI
        if (glass) {
            val step = (phase * 8).toInt()
            repeat(8) { index ->
                val angle = turn * index / 8
                val axis = Offset(sin(angle).toFloat(), -cos(angle).toFloat())
                val age = (step - index + 8) % 8
                drawLine(color, center + axis * (radius * 0.5f), center + axis * (radius * 0.88f),
                    strokeWidth = radius * 0.21f, cap = StrokeCap.Round, alpha = 1f - age * 0.11f)
            }
        } else {
            val t = phase * turn
            val width = strokeWidth.toPx().coerceAtMost(radius * 0.35f)
            val extent = 0.54 - 0.31 * cos(t)
            wave.reset()
            for (i in 0..120) {
                val angle = t * 2 - PI / 2 + extent * turn * i / 120
                val r = (radius - width / 2) * (0.92 + 0.08 * sin(7 * angle - t * 3))
                val x = center.x + (r * cos(angle)).toFloat()
                val y = center.y + (r * sin(angle)).toFloat()
                if (i == 0) wave.moveTo(x, y) else wave.lineTo(x, y)
            }
            drawPath(wave, color, style = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}
