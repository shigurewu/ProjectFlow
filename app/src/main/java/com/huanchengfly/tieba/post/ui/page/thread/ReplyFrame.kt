package com.huanchengfly.tieba.post.ui.page.thread

import androidx.compose.foundation.background
import com.huanchengfly.tieba.post.ui.theme.flow.FlowSpacing
import com.huanchengfly.tieba.post.ui.theme.flow.FlowShapes
import com.huanchengfly.tieba.post.ui.theme.flow.FlowPostType
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.ProvideTextStyle
import androidx.compose.material.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.FlowListLayout
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowListLayout
import com.huanchengfly.tieba.post.ui.widgets.compose.Card

@Composable
internal fun ReplyFrame(
    readingSurface: Boolean, nestedReply: Boolean = false,
    immersive: Boolean,
    header: @Composable ColumnScope.() -> Unit,
    portrait: @Composable () -> Unit,
    name: @Composable () -> Unit,
    metadata: String,
    onProfile: () -> Unit,
    reaction: @Composable () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    when {
        readingSurface -> Card(readingSurface = true, header = header, content = content)
        LocalFlowDesign.current == FlowDesign.Pixel ->
            PixelReply(nestedReply, immersive, portrait, name, metadata, onProfile, reaction, content)
        else -> GlassReply(immersive, portrait, name, metadata, onProfile, reaction, content)
    }
}

@Composable
private fun PixelReply(nestedReply: Boolean,
    immersive: Boolean,
    portrait: @Composable () -> Unit,
    name: @Composable () -> Unit,
    metadata: String,
    onProfile: () -> Unit,
    reaction: @Composable () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val compact = LocalFlowListLayout.current == FlowListLayout.Compact
    Row(Modifier.fillMaxWidth()
        .padding(horizontal = FlowSpacing.replyGutter,
            vertical = if (compact) FlowSpacing.replyOuterPadding else FlowSpacing.small)
        .clip(FlowShapes.item).background(if (nestedReply) colors.surface else colors.surfaceContainer)
        .padding(horizontal = FlowSpacing.postPadding,
            vertical = if (nestedReply) FlowSpacing.medium else if (compact) FlowSpacing.replyCardPadding else FlowSpacing.gutter),
        horizontalArrangement = Arrangement.spacedBy(FlowSpacing.medium)) {
        if (!immersive) {
            Box(Modifier.size(FlowSpacing.replyAvatar).clip(CircleShape).clickable(onClick = onProfile)) {
                portrait()
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(FlowSpacing.small)) {
            if (!immersive) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f).clickable(onClick = onProfile)) {
                        ProvideTextStyle(MaterialTheme.typography.titleSmall.copy(
                            color = colors.onSurface, fontSize = FlowPostType.forum,
                            fontWeight = FontWeight.SemiBold), name)
                        Text(metadata, style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant, maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                    }
                    reaction()
                }
            }
            content()
        }
    }
}

@Composable
private fun GlassReply(
    immersive: Boolean,
    portrait: @Composable () -> Unit,
    name: @Composable () -> Unit,
    metadata: String,
    onProfile: () -> Unit,
    reaction: @Composable () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = ExtendedTheme.colors
    val compact = LocalFlowListLayout.current == FlowListLayout.Compact
    val inset = if (compact) 16.dp else 20.dp
    val vertical = if (compact) 9.dp else 14.dp
    Column(Modifier.fillMaxWidth().background(palette.background).padding(horizontal = inset)) {
        Row(Modifier.fillMaxWidth().padding(vertical = vertical),
            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (!immersive) {
                Box(Modifier.size(34.dp).clip(CircleShape).clickable(onClick = onProfile),
                    contentAlignment = Alignment.Center) { portrait() }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (!immersive) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.weight(1f).clickable(onClick = onProfile)) {
                            ProvideTextStyle(MaterialTheme.typography.titleSmall.copy(
                                color = palette.text, fontSize = 15.sp, lineHeight = 20.sp,
                                fontWeight = FontWeight.SemiBold), name)
                        }
                        reaction()
                    }
                }
                content()
                if (!immersive) {
                    Text(metadata, color = palette.textSecondary,
                        fontSize = 12.sp, lineHeight = 16.sp)
                }
            }
        }
        Box(Modifier.fillMaxWidth().padding(start = if (immersive) 0.dp else 44.dp)
            .height(0.5.dp).background(palette.divider))
    }
}
