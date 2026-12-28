package com.huanchengfly.tieba.post.ui.page.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.ui.theme.flow.*

@Composable
internal fun MessageInboxRow(
    title: String,
    time: String = "",
    unread: String? = null,
    avatar: @Composable (Modifier) -> Unit,
    preview: @Composable () -> Unit,
    onClick: () -> Unit,
) {
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val colors = MaterialTheme.colorScheme
    val shape = if (glass) FlowGlassShapes.item else FlowShapes.item
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 3.dp)
            .clip(shape)
            .background(if (glass) colors.surfaceContainerLowest else colors.surfaceContainer)
            .clickable(onClick = onClick)
            .heightIn(min = 66.dp).padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        avatar(Modifier.size(42.dp).clip(if (glass) FlowGlassShapes.control else CircleShape))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold, color = colors.onSurface,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (time.isNotBlank()) {
                    Text(time, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant, maxLines = 1)
                }
            }
            preview()
        }
        if (unread != null) {
            if (unread.isEmpty()) Box(Modifier.size(8.dp).background(colors.primary, CircleShape))
            else Text(unread, Modifier.background(colors.primary, CircleShape).padding(horizontal = 6.dp, vertical = 2.dp),
                style = MaterialTheme.typography.labelSmall, color = colors.onPrimary)
        }
        if (glass) Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null,
            Modifier.size(16.dp), tint = colors.onSurfaceVariant)
    }
}
