package com.huanchengfly.tieba.post.ui.page.thread

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.ui.theme.flow.*

@Composable
internal fun InlineReplies(modifier: Modifier, content: @Composable ColumnScope.() -> Unit) {
    val colors = MaterialTheme.colorScheme
    val quoteSurface = if (colors.surface.luminance() > .5f) {
        lerp(colors.surfaceContainerHighest, colors.primary, .08f)
    } else {
        colors.surfaceContainerLowest
    }
    if (LocalFlowDesign.current == FlowDesign.Glass) {
        Column(modifier.clip(FlowGlassShapes.item)
            .background(if (colors.surface.luminance() < .5f) colors.surfaceContainer else lerp(colors.surface, quoteSurface, .55f))
            .padding(horizontal = FlowSpacing.medium, vertical = FlowSpacing.small),
            verticalArrangement = Arrangement.spacedBy(FlowSpacing.small), content = content)
    } else {
        Column(modifier.clip(FlowSpacing.replyQuoteRadius)
            .background(quoteSurface)
            .padding(horizontal = FlowSpacing.small, vertical = FlowSpacing.replyQuoteVerticalPadding),
            verticalArrangement = Arrangement.spacedBy(FlowSpacing.small), content = content)
    }
}

@Composable
internal fun AllRepliesLink(count: Int, open: () -> Unit) {
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val colors = MaterialTheme.colorScheme
    val tint = if (glass && colors.surface.luminance() < .5f) colors.onSurface else colors.primary
    Row(Modifier.fillMaxWidth().clickable(interactionSource = null, indication = null, role = Role.Button, onClick = open)
        .padding(vertical = FlowSpacing.small),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(FlowSpacing.small)) {
        Text(stringResource(R.string.open_all_sub_posts, count),
            modifier = Modifier.weight(1f, fill = false),
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = FlowPostType.metadata, lineHeight = 16.sp, letterSpacing = 0.sp,
                fontWeight = if (glass) FontWeight.Medium else FontWeight.SemiBold
            ), color = tint)
        Icon(if (glass) GlassSymbols.next() else Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null, modifier = Modifier.size(if (glass) 12.dp else 16.dp), tint = tint)
    }
}
