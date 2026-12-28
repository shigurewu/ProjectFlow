package com.huanchengfly.tieba.post.ui.page.forum

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huanchengfly.tieba.post.ui.theme.flow.*

@Composable
internal fun ForumPinnedRow(
    title: String, marker: String, onClick: () -> Unit,
    modifier: Modifier = Modifier, expanded: Boolean? = null
) {
    val colors = MaterialTheme.colorScheme
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val heading = expanded != null
    val shape = if (glass) FlowGlassShapes.item else FlowShapes.item
    Row(modifier.fillMaxWidth().padding(horizontal = if (glass) 12.dp else 8.dp)
        .clip(shape)
        .then(when {
            glass && !heading -> Modifier.background(colors.surfaceContainer)
            !glass && heading -> Modifier.background(colors.secondaryContainer)
            else -> Modifier
        })
        .clickable(onClick = onClick).heightIn(min = 48.dp).padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        if (!heading && glass) {
            Text(marker, color = colors.primary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        } else if (!heading) {
            Text(marker, Modifier.background(colors.primaryContainer, CircleShape)
                .padding(horizontal = 10.dp, vertical = 3.dp),
                color = colors.onPrimaryContainer, style = MaterialTheme.typography.labelMedium)
        }
        val ink = if (heading && !glass) colors.onSecondaryContainer else colors.onSurface
        Text(title, Modifier.weight(1f), color = ink,
            fontWeight = if (heading) FontWeight.SemiBold else FontWeight.Normal,
            fontSize = if (glass && heading) 17.sp else 15.sp,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (expanded != null) {
            Text(marker, color = if (glass) colors.onSurfaceVariant else ink, fontSize = 12.sp)
            Icon(if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = null, tint = if (glass) colors.primary else ink)
        }
    }
}
