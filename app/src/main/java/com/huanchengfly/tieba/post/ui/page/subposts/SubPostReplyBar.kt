package com.huanchengfly.tieba.post.ui.page.subposts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.GlassSymbols
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign
import com.huanchengfly.tieba.post.ui.widgets.compose.debounceClickable
import com.huanchengfly.tieba.post.ui.widgets.compose.replyGlassSurface
import com.kyant.backdrop.Backdrop

@Composable
internal fun SubPostReplyBar(
    backdrop: Backdrop?,
    lifted: Boolean,
    avatar: @Composable () -> Unit,
    onReply: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val prompt = stringResource(R.string.tip_reply_thread)
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val safeBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        .coerceAtLeast(if (lifted) 16.dp else 0.dp)
    if (glass) {
        Row(
            Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 6.dp, bottom = safeBottom + 6.dp)
                .replyGlassSurface(backdrop, CircleShape)
                .debounceClickable(onClick = onReply).heightIn(min = 52.dp)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            avatar()
            Text(prompt, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge, color = colors.onSurface)
            Icon(GlassSymbols.compose(), null, Modifier.size(22.dp), tint = colors.primary)
        }
    } else {
        Row(
            Modifier.fillMaxWidth().background(colors.surfaceContainer)
                .padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = safeBottom + 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            avatar()
            Row(Modifier.weight(1f).clip(CircleShape).background(colors.surfaceContainerHighest)
                .debounceClickable(onClick = onReply).heightIn(min = 48.dp)
                .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Edit, null, Modifier.size(20.dp), tint = colors.onSurfaceVariant)
                Text(prompt, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
            }
        }
    }
}
