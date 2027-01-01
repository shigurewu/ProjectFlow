package com.huanchengfly.tieba.post.ui.widgets.compose

import android.content.pm.ActivityInfo
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.huanchengfly.tieba.post.ui.widgets.compose.dialogs.getDialogWindow

// Save the host policy once, even if the video dimensions change during playback.
internal class VideoOrientation(
    private val read: () -> Int,
    private val request: (Int) -> Unit,
) {
    private var original: Int? = null
    private var applied: Int? = null

    fun matchVideo(portrait: Boolean) {
        val target = if (portrait) {
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        } else {
            ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        }
        if (applied == target) return
        val current = read()
        if (applied != null && current != applied) return
        if (original == null) original = current
        applied = target
        if (current != target) request(target)
    }

    fun restore() {
        val previous = original ?: return
        val current = read()
        // Another screen may have already requested its own orientation.
        if (current == applied && current != previous) request(previous)
        original = null
        applied = null
    }
}

@Composable
internal fun VideoFullScreen(
    portrait: Boolean,
    onDismissRequest: () -> Unit,
    content: @Composable () -> Unit,
) {
    val activity = LocalActivity.current
    if (activity != null) {
        val orientation = remember(activity) {
            VideoOrientation({ activity.requestedOrientation }, { activity.requestedOrientation = it })
        }
        DisposableEffect(orientation) {
            onDispose { orientation.restore() }
        }
        SideEffect { orientation.matchVideo(portrait) }
    }

    // The dialog owns Back and immersive bars. The host keeps its own bars and
    // navigation stack untouched, even if the list disposes the playing item.
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        val window = getDialogWindow()
        LaunchedEffect(window) {
            window?.let {
                val controller = WindowCompat.getInsetsController(it, it.decorView)
                controller.systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                controller.hide(WindowInsetsCompat.Type.systemBars())
            }
        }
        content()
    }
}
