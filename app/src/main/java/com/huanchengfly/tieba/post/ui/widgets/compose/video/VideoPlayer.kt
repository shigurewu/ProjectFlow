package com.huanchengfly.tieba.post.ui.widgets.compose.video

import androidx.compose.ui.draw.drawWithContent
import com.huanchengfly.tieba.post.ui.theme.flow.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.CloseFullscreen
import com.huanchengfly.tieba.post.ui.theme.flow.FlowPostType
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.LocalContentColor
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.github.panpf.sketch.compose.AsyncImage
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.ui.widgets.compose.video.util.getDurationString

internal val LocalVideoPlayerController =
    compositionLocalOf<DefaultVideoPlayerController> { error("VideoPlayerController is not initialized") }

@Composable
fun rememberVideoPlayerController(
    source: VideoPlayerSource? = null,
    thumbnailUrl: String? = null,
    fullScreenModeChangedListener: OnFullScreenModeChangedListener? = null,
    playWhenReady: Boolean = false,
): VideoPlayerController {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    return rememberSaveable(
        context, coroutineScope, source, thumbnailUrl,
        saver = object : Saver<DefaultVideoPlayerController, VideoPlayerState> {
            override fun restore(value: VideoPlayerState): DefaultVideoPlayerController {
                return DefaultVideoPlayerController(
                    context = context,
                    initialState = value.copy(isPlaying = playWhenReady),
                    coroutineScope = coroutineScope,
                    fullScreenModeChangedListener = fullScreenModeChangedListener
                ).apply {
                    source?.let { setSource(it) }
                }
            }

            override fun SaverScope.save(value: DefaultVideoPlayerController): VideoPlayerState {
                return value.currentState { it }
            }
        },
        init = {
            DefaultVideoPlayerController(
                context = context,
                initialState = VideoPlayerState(
                    thumbnailUrl = thumbnailUrl,
                    isPlaying = playWhenReady
                ),
                coroutineScope = coroutineScope,
                fullScreenModeChangedListener = fullScreenModeChangedListener
            ).apply {
                source?.let { setSource(it) }
            }
        }
    )
}

@Composable
fun VideoPlayer(
    videoPlayerController: VideoPlayerController,
    modifier: Modifier = Modifier,
    controlsEnabled: Boolean = true,
    gesturesEnabled: Boolean = true,
    backgroundColor: Color = Color.Black,
    previewDurationSeconds: Int = 0,
) {
    require(videoPlayerController is DefaultVideoPlayerController) {
        "Use [rememberVideoPlayerController] to create an instance of [VideoPlayerController]"
    }

    SideEffect {
        videoPlayerController.videoPlayerBackgroundColor = backgroundColor.toArgb()
        videoPlayerController.enableControls(controlsEnabled)
        videoPlayerController.enableGestures(gesturesEnabled)
    }

    CompositionLocalProvider(
        LocalContentColor provides Color.White,
        LocalVideoPlayerController provides videoPlayerController
    ) {
        val startedPlay by videoPlayerController.collect { startedPlay || playbackState != PlaybackState.IDLE }
        val aspectRatio by videoPlayerController.collect { videoSize.first / videoSize.second }
        val supportFullScreen =
            remember(videoPlayerController) { videoPlayerController.supportFullScreen() }

        if (supportFullScreen) {
            val isFullScreen by videoPlayerController.collect { isFullScreen }

            BackHandler(enabled = isFullScreen) {
                Log.i("VideoPlayer", "handleBackPress")
                videoPlayerController.toggleFullScreen()
            }
        }

        Box(
            modifier = Modifier
                .background(color = backgroundColor)
                .fillMaxSize()
                .then(modifier)
        ) {
            if (startedPlay) {
                PlayerSurface(
                    modifier = Modifier
                        .aspectRatio(aspectRatio.takeUnless { !it.isFinite() || it <= 0f } ?: 2f)
                        .align(Alignment.Center)
                ) {
                    videoPlayerController.playerViewAvailable(it)
                }

                MediaController()
            } else {
                val dimThumbnail = ExtendedTheme.colors.isNightMode
                val thumbnailUrl by videoPlayerController.collect { thumbnailUrl }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .align(Alignment.Center),
                    contentAlignment = Alignment.Center
                ) {
                    if (thumbnailUrl != null) {
                        AsyncImage(
                            imageUri = thumbnailUrl,
                            contentDescription = stringResource(id = R.string.desc_video),
                            modifier = Modifier.fillMaxSize().drawWithContent {
                                drawContent()
                                if (dimThumbnail) drawRect(Color.Black.copy(alpha = 0.10f))
                            },
                            contentScale = ContentScale.Crop
                        )
                    }

                    if (previewDurationSeconds > 0) {
                        val minutes = previewDurationSeconds / 60
                        val seconds = (previewDurationSeconds % 60).toString().padStart(2, '0')
                        androidx.compose.material3.Text(
                            text = "$minutes:$seconds",
                            fontSize = FlowPostType.metadata,
                            color = Color.White,
                            modifier = Modifier.align(Alignment.BottomEnd).padding(FlowSpacing.small)
                                .background(Color.Black.copy(alpha = 0.68f),
                                    if (LocalFlowDesign.current == FlowDesign.Glass) CircleShape else FlowShapes.control)
                                .padding(horizontal = FlowSpacing.medium, vertical = FlowSpacing.small),
                        )
                    }
                    PlaybackButton(Modifier, Icons.Rounded.PlayArrow, R.string.btn_play) { videoPlayerController.play() }
                }
            }
        }
    }
}

@Composable
fun BoxScope.MediaController() {
    val videoPlayerController = LocalVideoPlayerController.current

    MediaControlButtons(
        modifier = Modifier.matchParentSize()
    )

    val controlsVisible by videoPlayerController.collect { controlsVisible }
    val isFullScreen by videoPlayerController.collect { isFullScreen }

    val glass = LocalFlowDesign.current == FlowDesign.Glass
    if (controlsVisible) {
        if (glass) {
            Row(Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .padding(FlowSpacing.medium)
                .background(Color.Black.copy(alpha = 0.64f), FlowGlassShapes.group)
                .padding(start = FlowSpacing.postPadding, end = FlowSpacing.small),
                verticalAlignment = Alignment.CenterVertically) {
                PositionAndDuration()
                Box(Modifier.weight(1f).padding(horizontal = FlowSpacing.postPadding)) {
                    ProgressIndicator(Modifier.fillMaxWidth())
                }
                if (videoPlayerController.supportFullScreen()) FullScreenButton()
            }
        } else {
            Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .background(androidx.compose.ui.graphics.Brush.verticalGradient(
                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.74f))))
                .padding(horizontal = FlowSpacing.gutter)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PositionAndDuration()
                    Spacer(Modifier.weight(1f))
                    if (videoPlayerController.supportFullScreen()) FullScreenButton()
                }
                ProgressIndicator(Modifier.fillMaxWidth())
            }
        }
    } else if (!isFullScreen || !glass) {
        Box(Modifier.align(Alignment.BottomCenter).offset(y = 10.dp)) {
            ProgressIndicator(Modifier.fillMaxWidth())
        }
    }

    MediaControlGestures(modifier = Modifier.matchParentSize())
}

@Composable
fun PositionAndDuration(
    modifier: Modifier = Modifier
) {
    val controller = LocalVideoPlayerController.current

    val positionText by controller.collect {
        getDurationString(currentPosition, false)
    }
    val durationText by controller.collect {
        getDurationString(duration, false)
    }

    Text(
        "$positionText / $durationText",
        color = Color.White, fontSize = FlowPostType.metadata, maxLines = 1,
        modifier = modifier
    )
}

@Composable
private fun FullScreenButton() {
    val videoPlayerController = LocalVideoPlayerController.current
    val isFullScreen by videoPlayerController.collect { isFullScreen }
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val icon = when {
        glass && isFullScreen -> Icons.Rounded.CloseFullscreen
        glass -> Icons.Rounded.OpenInFull
        isFullScreen -> Icons.Rounded.FullscreenExit
        else -> Icons.Rounded.Fullscreen
    }
    IconButton(onClick = { videoPlayerController.toggleFullScreen() }, modifier = Modifier.size(FlowSpacing.touch)) {
        Icon(icon, stringResource(if (isFullScreen) R.string.video_exit_full else R.string.btn_full_screen),
            tint = Color.White)
    }
}
