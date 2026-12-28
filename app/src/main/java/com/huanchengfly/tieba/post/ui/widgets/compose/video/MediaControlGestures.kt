package com.huanchengfly.tieba.post.ui.widgets.compose.video

import android.os.Parcelable
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.graphics.Color
import com.huanchengfly.tieba.post.ui.theme.flow.*
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import com.huanchengfly.tieba.post.ui.widgets.compose.video.util.getDurationString
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.parcelize.Parcelize
import java.util.Objects
import kotlin.math.abs

@Composable
fun MediaControlGestures(
    modifier: Modifier = Modifier
) {
    val controller = LocalVideoPlayerController.current

    val controlsEnabled by controller.collect { controlsEnabled }
    val gesturesEnabled by controller.collect { gesturesEnabled }
    val controlsVisible by controller.collect { controlsVisible }
    val quickSeekDirection by controller.collect { quickSeekAction.direction }
    val draggingProgress by controller.collect { draggingProgress }

    if (controlsEnabled && !controlsVisible && gesturesEnabled) {
        Box(
            modifier = modifier
                .draggingProgressOverlay(draggingProgress)
                .quickSeekAnimation(quickSeekDirection) {
                    controller.setQuickSeekAction(QuickSeekAction.none())
                }) {
            GestureBox()
        }
    }

}

@Composable
fun GestureBox(modifier: Modifier = Modifier) {
    val controller = LocalVideoPlayerController.current

    val glass = LocalFlowDesign.current == FlowDesign.Glass

    Box(modifier = Modifier
        .fillMaxSize()
        .pointerInput(controller, glass) {
            var distance = 0f
            var duration = 0L
            var start = 0L
            var target = 0L
            fun finish(commit: Boolean) {
                if (duration > 0L) {
                    if (commit) controller.seekTo(target)
                    controller.setDraggingProgress(null)
                }
                duration = 0L
            }
            try {
                detectMediaPlayerGesture(
                    onDoubleTap = { doubleTapPosition ->
                        when {
                            doubleTapPosition.x < size.width * 0.4f -> {
                                controller.quickSeekRewind()
                            }

                            doubleTapPosition.x > size.width * 0.6f -> {
                                controller.quickSeekForward()
                            }
                        }
                    },
                    onTap = {
                        controller.showControls()
                    },
                    onDragStart = {
                        duration = controller.currentState { it.duration }
                        if (duration > 0L) {
                            start = controller.currentState { it.currentPosition }.coerceIn(0L, duration)
                            target = start
                            distance = 0f
                        }
                    },
                    onDragEnd = { finish(true) },
                    onDragCancel = { finish(false) },
                    onDrag = { delta ->
                        if (duration > 0L) {
                            distance += delta
                            target = scrubTarget(start, duration, distance, size.width, glass)
                            controller.setDraggingProgress(DraggingProgress(target.toFloat(), (target - start).toFloat()))
                        }
                    }
                )
            } finally {
                finish(false)
            }
        }
        .then(modifier)
    )
}

suspend fun PointerInputScope.detectMediaPlayerGesture(
    onTap: (Offset) -> Unit,
    onDoubleTap: (Offset) -> Unit,
    onDragStart: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
    onDrag: (Float) -> Unit
) {
    coroutineScope {
        launch {
            detectHorizontalDragGestures(
                onDragStart = onDragStart,
                onDragEnd = onDragEnd,
                onDragCancel = onDragCancel,
                onHorizontalDrag = { change, dragAmount ->
                    onDrag(dragAmount)
                    if (change.positionChange() != Offset.Zero) change.consume()
                },
            )
        }

        launch {
            detectTapGestures(
                onTap = onTap,
                onDoubleTap = onDoubleTap
            )
        }
    }
}

fun Modifier.quickSeekAnimation(
    quickSeekDirection: QuickSeekDirection,
    onAnimationEnd: () -> Unit
) = composed {
    val alphaRewind = remember { Animatable(0f) }
    val alphaForward = remember { Animatable(0f) }

    LaunchedEffect(quickSeekDirection) {
        when (quickSeekDirection) {
            QuickSeekDirection.Rewind -> alphaRewind
            QuickSeekDirection.Forward -> alphaForward
            else -> null
        }?.let { animatable ->
            animatable.animateTo(1f)
            animatable.animateTo(0f)
            onAnimationEnd()
        }
    }

    Row(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {
            ShadowedIcon(
                Icons.Filled.FastRewind,
                modifier = Modifier
                    .alpha(alphaRewind.value)
                    .align(Alignment.Center)
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {
            ShadowedIcon(
                Icons.Filled.FastForward,
                modifier = Modifier
                    .alpha(alphaForward.value)
                    .align(Alignment.Center)
            )
        }
    }

    this
}

fun Modifier.draggingProgressOverlay(draggingProgress: DraggingProgress?) = composed {
    if (draggingProgress != null) {
        val glass = LocalFlowDesign.current == FlowDesign.Glass
        val palette = androidx.compose.material3.MaterialTheme.colorScheme
        Box(modifier = Modifier.fillMaxSize()) {
            Text(
                draggingProgress.progressText,
                color = if (glass) Color.White else palette.onPrimaryContainer,
                style = if (glass) androidx.compose.material3.MaterialTheme.typography.titleMedium
                    else androidx.compose.material3.MaterialTheme.typography.titleLarge,
                modifier = Modifier.align(Alignment.Center)
                    .background(if (glass) Color.Black.copy(alpha = 0.68f) else palette.primaryContainer,
                        if (glass) FlowShapes.pill else FlowShapes.item)
                    .padding(horizontal = FlowSpacing.gutter, vertical = FlowSpacing.medium)
            )
        }
    }
    this
}

@Parcelize
data class DraggingProgress(
    val finalTime: Float,
    val diffTime: Float
) : Parcelable {
    val progressText: String
        get() = "${getDurationString(finalTime.toLong(), false)} " +
                "[${if (diffTime < 0) "-" else "+"}${
                    getDurationString(
                        abs(diffTime.toLong()),
                        false
                    )
                }]"
}

enum class QuickSeekDirection {
    None,
    Rewind,
    Forward
}

@Parcelize
data class QuickSeekAction(
    val direction: QuickSeekDirection
) : Parcelable {
    // Each action is unique
    override fun equals(other: Any?): Boolean {
        return false
    }

    override fun hashCode(): Int {
        return Objects.hash(direction)
    }

    companion object {
        fun none() = QuickSeekAction(QuickSeekDirection.None)
        fun forward() = QuickSeekAction(QuickSeekDirection.Forward)
        fun rewind() = QuickSeekAction(QuickSeekDirection.Rewind)
    }
}
