package com.huanchengfly.tieba.post.ui.widgets.compose

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.setCustomTextScale
import com.huanchengfly.tieba.post.textScaleSettingsAsState
import kotlinx.coroutines.launch

@Composable
fun FontScaleDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val settings by context.textScaleSettingsAsState()
    val scope = rememberCoroutineScope()
    var scale by remember(settings.scale) { mutableStateOf(settings.scale.coerceIn(0.85f, 1.5f)) }
    var saving by remember { mutableStateOf(false) }

    PlatformActionDialog(
        title = stringResource(R.string.title_custom_font_size),
        onDismissRequest = onDismiss,
        action = stringResource(android.R.string.ok),
        enabled = !saving,
        onAction = {
            if (!saving) {
                saving = true
                scope.launch {
                    if (context.setCustomTextScale(scale)) onDismiss()
                    saving = false
                }
            }
        },
    ) {
        Text(text = (scale * 100).toInt().toString() + "%")
        PlatformSlider(value = scale, onValueChange = { scale = it }, valueRange = 0.85f..1.5f, steps = 5)
    }
}
