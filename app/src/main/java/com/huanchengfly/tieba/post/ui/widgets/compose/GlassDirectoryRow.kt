package com.huanchengfly.tieba.post.ui.widgets.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import com.huanchengfly.tieba.post.ui.theme.flow.FlowGlassShapes
import com.huanchengfly.tieba.post.ui.theme.flow.GlassSymbols
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedColors
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme

@Composable
internal fun GlassDirectoryRow(
    portrait: String?,
    title: AnnotatedString,
    description: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    forum: Boolean = false,
    statistics: String? = null,
    divider: Boolean = true,
    action: (@Composable () -> Unit)? = null,
) {
    val colors = ExtendedTheme.colors
    Row(modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Avatar(data = portrait, size = 44.dp, contentDescription = null,
            shape = if (forum) FlowGlassShapes.control else CircleShape)
        Column(Modifier.weight(1f)) {
            Row(Modifier.fillMaxWidth().heightIn(min = 68.dp).padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(title, color = colors.text, fontSize = 17.sp, lineHeight = 22.sp,
                        fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (!statistics.isNullOrBlank()) Text(statistics, color = colors.textSecondary,
                        fontSize = 13.sp, lineHeight = 17.sp)
                    if (!description.isNullOrBlank()) Text(description, color = colors.textSecondary,
                        fontSize = 14.sp, lineHeight = 19.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                if (action != null) action() else Icon(GlassSymbols.next(),
                    null, Modifier.size(19.dp), tint = colors.textSecondary)
            }
            if (divider) Box(Modifier.fillMaxWidth().height(0.5.dp).background(colors.divider))
        }
    }
}
