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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.FlowGlassShapes
import com.huanchengfly.tieba.post.ui.theme.flow.FlowListLayout
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowListLayout
import com.huanchengfly.tieba.post.ui.widgets.compose.Card

@Composable
internal fun ReplyFrame(
    readingSurface: Boolean,
    originalReply: Boolean,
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
        originalReply -> {
            val glass = LocalFlowDesign.current == FlowDesign.Glass
            val palette = ExtendedTheme.colors
            val colors = MaterialTheme.colorScheme
            val surface = when {
                !glass -> lerp(colors.surfaceContainerHigh, colors.secondaryContainer, .45f)
                palette.isNightMode -> lerp(palette.card, palette.text, .055f)
                else -> palette.card
            }
            val accent = if (glass) palette.text else colors.primary
            Box(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)
                .clip(if (glass) FlowGlassShapes.item else FlowShapes.item).background(surface)) {
                ReplyRow(
                    nestedReply = true, immersive = false, portrait = portrait,
                    name = {
                        Row(verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(Modifier.weight(1f, fill = false)) { name() }
                            Text(
                                stringResource(R.string.sub_posts_show_parent),
                                modifier = Modifier.background(accent.copy(alpha = .11f), CircleShape)
                                    .padding(horizontal = 7.dp, vertical = 2.dp),
                                color = accent, fontSize = 11.sp, lineHeight = 14.sp,
                                fontWeight = FontWeight.SemiBold, maxLines = 1,
                            )
                        }
                    },
                    metadata = metadata, onProfile = onProfile, reaction = reaction,
                    showDivider = false, content = content,
                )
            }
        }
        readingSurface -> Card(readingSurface = true, header = header, content = content)
        LocalFlowDesign.current == FlowDesign.Pixel ->
            PixelReply(immersive, portrait, name, metadata, onProfile, reaction, content)
        else -> ReplyRow(false, immersive, portrait, name, metadata, onProfile, reaction, content = content)
    }
}

@Composable
private fun PixelReply(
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
        .clip(FlowShapes.item).background(colors.surfaceContainer)
        .padding(horizontal = FlowSpacing.postPadding,
            vertical = if (compact) FlowSpacing.replyCardPadding else FlowSpacing.gutter),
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
internal fun ReplyRow(
    nestedReply: Boolean,
    immersive: Boolean,
    portrait: @Composable () -> Unit,
    name: @Composable () -> Unit,
    metadata: String,
    onProfile: () -> Unit,
    reaction: @Composable () -> Unit,
    showDivider: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = ExtendedTheme.colors
    val compact = LocalFlowListLayout.current == FlowListLayout.Compact
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val avatarSize = if (glass) 34.dp else FlowSpacing.replyAvatar
    val gap = if (glass) 10.dp else FlowSpacing.medium
    val inset = if (nestedReply || compact) 16.dp else 20.dp
    val vertical = when {
        nestedReply || palette.isNightMode -> if (compact) 11.dp else 14.dp
        compact -> 9.dp
        else -> 14.dp
    }
    // Nested replies share the sheet surface, including its elevated dark tone.
    val surface = if (nestedReply) Modifier else Modifier.background(palette.background)
    Column(Modifier.fillMaxWidth().then(surface).padding(horizontal = inset)) {
        Row(Modifier.fillMaxWidth().padding(vertical = vertical),
            horizontalArrangement = Arrangement.spacedBy(gap)) {
            if (!immersive) {
                Box(Modifier.size(avatarSize).clip(CircleShape).clickable(onClick = onProfile),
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
                if (!immersive && metadata.isNotBlank()) {
                    Text(metadata, color = palette.textSecondary,
                        fontSize = 12.sp, lineHeight = 16.sp)
                }
            }
        }
        if (showDivider) HorizontalDivider(
            modifier = Modifier.padding(start = if (immersive) 0.dp else avatarSize + gap),
            thickness = 0.5.dp,
            color = if (nestedReply && !palette.isNightMode) palette.text.copy(alpha = .10f)
                else palette.divider,
        )
    }
}
