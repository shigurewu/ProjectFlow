package com.huanchengfly.tieba.post.ui.widgets.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.ui.theme.flow.*

@Composable
internal fun BrowserTitle(title: String, host: String, loading: Boolean, progress: Float) {
    val colors = MaterialTheme.colorScheme
    if (LocalFlowDesign.current == FlowDesign.Glass) {
        Box(Modifier.fillMaxWidth().clip(FlowGlassShapes.item)
            .background(colors.surfaceContainerHigh.copy(alpha = .86f)),
            contentAlignment = Alignment.Center) {
            Column(Modifier.padding(horizontal = FlowSpacing.postPadding, vertical = FlowSpacing.small),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Text(title, color = colors.onSurface, style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                HostLabel(host)
            }
            if (loading) {
                val fraction = progress.coerceIn(0f, 1f)
                Spacer(Modifier.align(Alignment.BottomStart).height(2.dp).fillMaxWidth(fraction)
                    .background(colors.primary, CircleShape)
                    .semantics { progressBarRangeInfo = ProgressBarRangeInfo(fraction, 0f..1f) })
            }
        }
    } else {
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium, color = colors.onSurface,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            HostLabel(host)
        }
    }
}

@Composable
private fun HostLabel(host: String) {
    if (host.isNotBlank()) Text(host, style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.StartEllipsis)
}

@Composable
internal fun BrowserMenuIcon() {
    Box(Modifier.size(FlowSpacing.touch), contentAlignment = Alignment.Center) {
        Icon(if (LocalFlowDesign.current == FlowDesign.Glass) Icons.Rounded.MoreHoriz else Icons.Rounded.MoreVert,
            stringResource(R.string.btn_more), tint = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
internal fun BrowserProgress(loading: Boolean, progress: Float) {
    if (LocalFlowDesign.current == FlowDesign.Pixel) {
        Box(Modifier.fillMaxWidth().height(FlowSpacing.small).background(MaterialTheme.colorScheme.surface)) {
            if (loading) androidx.compose.material3.LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
        }
    }
}
