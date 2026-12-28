package com.huanchengfly.tieba.post.ui.widgets.compose.video

import com.huanchengfly.tieba.post.ui.theme.flow.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp


@Composable
fun ProgressIndicator(
    modifier: Modifier = Modifier
) {
    val controller = LocalVideoPlayerController.current
    val videoPlayerUiState by controller.collect()

    with(videoPlayerUiState) {
        SeekBar(
            color = if (LocalFlowDesign.current == FlowDesign.Glass) Color.White
                else androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer,
            secondaryColor = Color.White.copy(alpha = 0.38f),
            progress = currentPosition,
            max = duration,
            enabled = controlsVisible && controlsEnabled,
            onSeek = {
                controller.showControls(autoHide = false)
                controller.previewSeekTo(it)
            },
            onSeekStopped = {
                controller.showControls(autoHide = true)
                controller.seekTo(it)
            },
            secondaryProgress = secondaryProgress,
            seekerPopup = {
                PlayerSurface(
                    modifier = Modifier
                        .height(48.dp)
                        .width(48.dp * (videoSize.first / videoSize.second).takeIf { it.isFinite() && it > 0f }?.coerceIn(0.5f, 2f).let { it ?: 1f })
                        .background(Color.DarkGray)
                ) {
                    controller.previewPlayerViewAvailable(it)
                }
            },
            modifier = modifier
        )
    }
}