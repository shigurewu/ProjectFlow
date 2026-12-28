package com.huanchengfly.tieba.post.ui.page.thread

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import com.huanchengfly.tieba.post.ui.designsystem.glass.GlassComposer
import com.kyant.backdrop.Backdrop
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.ui.theme.flow.*
import com.huanchengfly.tieba.post.ui.widgets.compose.PlatformLoading

@Composable
internal fun QuickReplyControls(
    backdrop: Backdrop?,
    modifier: Modifier, text: String, loaded: Boolean, sending: Boolean, focus: FocusRequester,
    onText: (String) -> Unit, onOpenEditor: () -> Unit, onSend: () -> Unit,
) {
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val colors = MaterialTheme.colorScheme
    val progress = remember(glass) { Animatable(0f) }
    LaunchedEffect(glass) {
        if (glass) progress.animateTo(1f, spring(0.82f, 440f))
        else progress.animateTo(1f, tween(210, easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)))
    }
    val shell = modifier.fillMaxWidth().graphicsLayer {
        translationY = (1f - progress.value) * (if (glass) 28.dp else 16.dp).toPx()
        alpha = (0.8f + progress.value * 0.2f).coerceIn(0f, 1f)
    }
    val editable = loaded && !sending
    val canSend = editable && text.isNotBlank()
    val input: @Composable (Modifier) -> Unit = { field ->
        BasicTextField(
            text, onText, modifier = field.focusRequester(focus),
            enabled = loaded, readOnly = sending, maxLines = 4,
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                fontSize = if (glass) 16.sp else 15.sp, lineHeight = 21.sp, color = colors.onSurface
            ),
            cursorBrush = SolidColor(colors.primary),
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (text.isEmpty()) Text(stringResource(R.string.tip_reply_thread),
                        color = colors.onSurfaceVariant, fontSize = if (glass) 16.sp else 15.sp)
                    inner()
                }
            }
        )
    }
    if (glass) {
        GlassComposer(
            modifier = shell.navigationBarsPadding(), backdrop = backdrop, sending = sending, canSend = canSend,
            sendLabel = stringResource(R.string.send_reply), onSend = onSend,
            leading = {
                Box(Modifier.fillMaxSize().clickable(enabled = editable, role = Role.Button, onClick = onOpenEditor),
                    contentAlignment = Alignment.Center) {
                    Icon(GlassSymbols.photos(), stringResource(R.string.desc_photo), tint = colors.primary)
                }
            },
        ) {
            input(Modifier.fillMaxWidth().padding(start = 16.dp, top = 13.dp, bottom = 13.dp))
        }
    } else {
        Row(shell.clip(FlowShapes.sheet).background(colors.surfaceContainer).navigationBarsPadding()
            .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            IconButton(onClick = onOpenEditor, enabled = editable) {
                Icon(Icons.Rounded.PhotoLibrary, stringResource(R.string.desc_photo))
            }
            input(Modifier.weight(1f).background(colors.surfaceContainerHighest, RoundedCornerShape(24.dp))
                .padding(horizontal = 14.dp, vertical = 13.dp))
            Button(onClick = onSend, enabled = canSend, contentPadding = PaddingValues(horizontal = 16.dp),
                modifier = Modifier.heightIn(min = 48.dp)) {
                if (sending) PlatformLoading(Modifier.size(20.dp), colors.onSurfaceVariant)
                else Text(stringResource(R.string.chat_btn_send_desc))
            }
        }
    }
}
