package com.huanchengfly.tieba.post.ui.widgets.compose

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign
import kotlin.math.roundToInt

@Composable
internal fun PlatformSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    customTrack: Boolean = false,
    onValueChangeFinished: (() -> Unit)? = null,
) {
    if (LocalFlowDesign.current == FlowDesign.Pixel) {
        val defaults = androidx.compose.material3.SliderDefaults
        androidx.compose.material3.Slider(
            value = value, onValueChange = onValueChange, modifier = modifier,
            valueRange = valueRange, steps = steps, onValueChangeFinished = onValueChangeFinished,
            colors = if (customTrack) defaults.colors(
                activeTrackColor = Color.Transparent, inactiveTrackColor = Color.Transparent
            ) else defaults.colors()
        )
        return
    }

    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val thumbWidth = 32.dp
    val thumbPx = with(LocalDensity.current) { thumbWidth.toPx() }
    val span = valueRange.endInclusive - valueRange.start
    val current by rememberUpdatedState(value.coerceIn(valueRange))
    val update by rememberUpdatedState(onValueChange)
    val finish by rememberUpdatedState(onValueChangeFinished)
    var width by remember { mutableIntStateOf(0) }
    var dragging by remember { mutableStateOf(false) }
    var raw by remember { mutableFloatStateOf(0f) }
    val travel = (width - thumbPx).coerceAtLeast(1f)
    fun publish(target: Float): Boolean {
        val fraction = ((target - valueRange.start) / span).coerceIn(0f, 1f)
        val snapped = if (steps == 0) fraction else (fraction * (steps + 1)).roundToInt() / (steps + 1f)
        val next = (valueRange.start + snapped * span).coerceIn(valueRange)
        if (next == current) return false
        update(next)
        return true
    }
    fun valueAt(x: Float): Float {
        val fraction = ((x - thumbPx / 2) / travel).coerceIn(0f, 1f)
        return valueRange.start + span * if (rtl) 1f - fraction else fraction
    }
    val drag = rememberDraggableState { delta ->
        raw = (raw + span * delta / travel).coerceIn(valueRange)
        publish(raw)
    }
    val scale by animateFloatAsState(if (dragging) 1.12f else 1f, spring(0.78f, 600f), label = "glassThumb")
    val fraction = (current - valueRange.start) / span
    val colors = MaterialTheme.colorScheme
    Box(
        modifier.fillMaxWidth().height(48.dp).onSizeChanged { width = it.width }
            .semantics {
                setProgress { target ->
                    publish(target).also { if (it) finish?.invoke() }
                }
            }.progressSemantics(current, valueRange, steps)
            .onKeyEvent {
                if (it.type != KeyEventType.KeyDown) return@onKeyEvent false
                val direction = when (it.key) {
                    Key.DirectionRight -> if (rtl) -1 else 1
                    Key.DirectionLeft -> if (rtl) 1 else -1
                    Key.DirectionUp -> 1
                    Key.DirectionDown -> -1
                    else -> return@onKeyEvent false
                }
                if (publish(current + direction * span / (if (steps == 0) 100 else steps + 1))) finish?.invoke()
                true
            }
            .focusable()
            .pointerInput(width, rtl, valueRange, steps, thumbPx) {
                detectTapGestures { if (publish(valueAt(it.x))) finish?.invoke() }
            }
            .draggable(drag, Orientation.Horizontal, reverseDirection = rtl,
                onDragStarted = { start ->
                    dragging = true
                    val center = thumbPx / 2 + travel * (if (rtl) 1f - fraction else fraction)
                    raw = if (kotlin.math.abs(start.x - center) <= thumbPx / 2) current else valueAt(start.x)
                    publish(raw)
                },
                onDragStopped = { dragging = false; finish?.invoke() }),
        contentAlignment = Alignment.CenterStart
    ) {
        if (!customTrack) {
            Box(Modifier.fillMaxWidth().height(6.dp).background(colors.surfaceContainerHighest, CircleShape))
            Box(Modifier.fillMaxWidth(fraction).height(6.dp).background(colors.primary, CircleShape))
        }
        Box(Modifier.offset { androidx.compose.ui.unit.IntOffset((fraction * travel).roundToInt(), 0) }
            .size(thumbWidth, 23.dp).scale(scale).shadow(3.dp, CircleShape).background(Color.White, CircleShape))
    }
}
