package com.huanchengfly.tieba.post.ui.widgets.compose.video

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Icon
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.draw.clip
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.ui.theme.flow.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import com.huanchengfly.tieba.post.ui.widgets.compose.PlatformLoading
import androidx.compose.material.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Restore
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color

@Composable
fun MediaControlButtons(
    modifier: Modifier = Modifier
) {
    val controller = LocalVideoPlayerController.current

    val controlsEnabled by controller.collect { controlsEnabled }

    // Dictates the direction of appear animation.
    // If controlsVisible is true, appear animation needs to be triggered.
    val controlsVisible by controller.collect { controlsVisible }

    // When controls are not visible anymore we should remove them from UI tree
    // Controls by default should always be on screen.
    // Only when disappear animation finishes, controls can be freely cleared from the tree.
    val (controlsExistOnUITree, setControlsExistOnUITree) = remember(controlsVisible) {
        mutableStateOf(true)
    }

    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val appearAlpha = remember { Animatable(0f) }

    LaunchedEffect(controlsVisible, glass) {
        appearAlpha.animateTo(
            targetValue = if (controlsVisible) 1f else 0f,
            animationSpec = tween(
                durationMillis = if (glass) 240 else 180,
                easing = if (glass) CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f) else CubicBezierEasing(0.2f, 0f, 0f, 1f)
            )
        )
        setControlsExistOnUITree(controlsVisible)
    }

    if (controlsEnabled && controlsExistOnUITree) {
        MediaControlButtonsContent(
            modifier = Modifier
                .alpha(appearAlpha.value)
                .background(Color.Black.copy(alpha = if (glass) 0.18f else 0.36f))
                .then(modifier)
        )
    } else {
        Box(modifier = modifier) {
            Box(modifier = Modifier
                .fillMaxSize()
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) {}
            )
        }
    }
}

@Composable
private fun MediaControlButtonsContent(modifier: Modifier = Modifier) {
    val controller = LocalVideoPlayerController.current

    Box(modifier = modifier) {
        Box(modifier = Modifier
            .fillMaxSize()
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) {
                controller.hideControls()
            }
        )
        PlayPauseButton(modifier = Modifier.align(Alignment.Center))
    }
}

@Composable
fun PlayPauseButton(modifier: Modifier = Modifier) {
    val controller = LocalVideoPlayerController.current

    val isPlaying by controller.collect { isPlaying }
    val playbackState by controller.collect { playbackState }

    val (icon, label) = when {
        isPlaying -> Icons.Filled.Pause to R.string.video_pause
        playbackState == PlaybackState.ENDED -> Icons.Filled.Restore to R.string.video_replay
        else -> Icons.Filled.PlayArrow to R.string.btn_play
    }
    PlaybackButton(modifier, icon, label, !isPlaying && playbackState == PlaybackState.BUFFERING) {
        controller.togglePlaying()
    }
}

@Composable
internal fun PlaybackButton(
    modifier: Modifier, icon: ImageVector, label: Int, buffering: Boolean = false, onClick: () -> Unit
) {
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val palette = androidx.compose.material3.MaterialTheme.colorScheme
    val shape = if (glass) CircleShape else FlowShapes.item
    val tint = if (glass) Color.White else palette.onPrimaryContainer
    IconButton(onClick = onClick, modifier = modifier.size(if (glass) 60.dp else 56.dp)
        .clip(shape).background(if (glass) Color.Black.copy(alpha = 0.56f) else palette.primaryContainer)) {
        if (buffering) PlatformLoading(color = tint)
        else Icon(icon, stringResource(label), Modifier.size(32.dp), tint = tint)
    }
}
