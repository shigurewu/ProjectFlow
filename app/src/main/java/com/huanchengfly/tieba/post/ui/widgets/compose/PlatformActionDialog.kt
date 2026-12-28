package com.huanchengfly.tieba.post.ui.widgets.compose

import com.huanchengfly.tieba.post.ui.theme.flow.platformFling

import androidx.compose.foundation.background
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.FlowGlassShapes
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign
import com.huanchengfly.tieba.post.ui.widgets.compose.dialogs.DirectionState

@Composable
internal fun PlatformActionDialog(
    title: String,
    onDismissRequest: () -> Unit,
    action: String? = null,
    enabled: Boolean = true,
    destructive: Boolean = false,
    onAction: () -> Unit = {},
    scrollContent: Boolean = true,
    cancelable: Boolean = true,
    cancelText: String? = null,
    showCancel: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val cancel = cancelText ?: stringResource(android.R.string.cancel)
    val bodyScroll = if (scrollContent) Modifier.verticalScroll(rememberScrollState(), flingBehavior = platformFling()) else Modifier
    if (LocalFlowDesign.current == FlowDesign.Pixel) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = onDismissRequest,
            properties = androidx.compose.ui.window.DialogProperties(
                dismissOnBackPress = cancelable, dismissOnClickOutside = cancelable
            ),
            title = if (title.isBlank()) null else ({ Text(title) }),
            text = { Column(bodyScroll) { content() } },
            confirmButton = {
                if (action == null) {
                    androidx.compose.material3.TextButton(onClick = onDismissRequest) { Text(cancel) }
                } else {
                    androidx.compose.material3.TextButton(onClick = onAction, enabled = enabled) {
                        if (destructive && enabled) Text(action, color = colors.error) else Text(action)
                    }
                }
            },
            dismissButton = if (showCancel && action != null) {
                { androidx.compose.material3.TextButton(onClick = onDismissRequest) { Text(cancel) } }
            } else null,
        )
        return
    }
    val state = remember { DialogState().apply { show() } }
    BaseDialog(dialogState = state, direction = DirectionState.CENTER, cancelable = cancelable,
        cancelableOnTouchOutside = cancelable, onDismiss = onDismissRequest) {
        Column(
            Modifier.padding(horizontal = 20.dp).widthIn(max = 336.dp).fillMaxWidth()
                .background(colors.surfaceContainer, FlowGlassShapes.panel)
                .border(0.5.dp, colors.outlineVariant, FlowGlassShapes.panel).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (title.isNotBlank()) Text(title, fontSize = 17.sp, fontWeight = FontWeight.SemiBold,
                color = colors.onSurface, textAlign = TextAlign.Center)
            Column(Modifier.weight(1f, fill = false).then(bodyScroll),
                horizontalAlignment = Alignment.CenterHorizontally) {
                androidx.compose.material3.ProvideTextStyle(MaterialTheme.typography.bodyMedium.copy(
                    color = colors.onSurface, textAlign = TextAlign.Center
                )) { content() }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (showCancel || action == null) GlassDialogAction(cancel, Modifier.weight(1f)) { state.show = false }
                if (action != null) GlassDialogAction(action, Modifier.weight(1f), enabled, true, destructive, onAction)
            }
        }
    }
}

@Composable
private fun GlassDialogAction(
    label: String, modifier: Modifier, enabled: Boolean = true, primary: Boolean = false,
    destructive: Boolean = false, onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val fill = when {
        !enabled || !primary -> colors.surfaceContainerHighest
        destructive -> colors.error
        else -> colors.primary
    }
    val tint = when {
        !enabled -> colors.onSurface.copy(alpha = 0.4f)
        !primary -> colors.onSurface
        destructive -> colors.onError
        else -> colors.onPrimary
    }
    Box(modifier.clip(CircleShape).background(fill).clickable(enabled = enabled, role = Role.Button, onClick = onClick)
        .heightIn(min = 48.dp).padding(horizontal = 8.dp), contentAlignment = Alignment.Center) {
        Text(label, fontSize = 16.sp, color = tint, fontWeight = FontWeight.Medium)
    }
}

@Composable
internal fun PlatformOption(label: String, selected: Boolean, onClick: (() -> Unit)? = null) {
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val colors = MaterialTheme.colorScheme
    val action = if (onClick == null) Modifier else Modifier.selectable(selected, role = Role.RadioButton, onClick = onClick)
    Row(Modifier.fillMaxWidth().then(action).heightIn(min = if (onClick == null) 32.dp else 48.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        if (!glass) androidx.compose.material3.RadioButton(selected, onClick = null)
        Text(label, Modifier.weight(1f), textAlign = TextAlign.Start, color = colors.onSurface,
            fontSize = if (onClick == null) 14.sp else 16.sp)
        if (glass && selected) androidx.compose.material3.Icon(Icons.Rounded.Check, null,
            Modifier.size(20.dp), tint = colors.primary)
    }
}
