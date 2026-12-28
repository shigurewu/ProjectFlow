package com.huanchengfly.tieba.post.ui.widgets.compose

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Comment
import androidx.compose.material.icons.rounded.Share
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.FlowShapes
import com.huanchengfly.tieba.post.ui.theme.flow.FlowSpacing
import com.huanchengfly.tieba.post.ui.theme.flow.GlassSymbols
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowFeedback
import com.huanchengfly.tieba.post.ui.theme.flow.feedStyle
import com.huanchengfly.tieba.post.utils.StringUtil.getShortNumString
import com.huanchengfly.tieba.post.utils.TiebaUtil
import kotlin.math.min

@Composable
internal fun FeedActions(
    threadId: String,
    title: String?,
    shares: String,
    replies: String,
    likes: String,
    liked: Boolean,
    onReply: () -> Unit,
    onLike: (() -> Unit)?,
) {
    val context = LocalContext.current
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val feedback = LocalFlowFeedback.current
    val haptic = LocalHapticFeedback.current
    val likeInteraction = remember { MutableInteractionSource() }
    val likeColor by animateColorAsState(
        targetValue = if (liked) ExtendedTheme.colors.primary else ExtendedTheme.colors.textSecondary,
        animationSpec = spring(dampingRatio = 1f, stiffness = 1600f),
        label = "agreeBtnContentColor",
    )
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        val cell = Modifier.weight(1f)
        ActionCell(cell, onClick = {
            TiebaUtil.shareText(context, "https://tieba.baidu.com/p/" + threadId, title)
        }) {
            Icon(
                if (glass) GlassSymbols.share() else Icons.Rounded.Share,
                stringResource(R.string.desc_share), Modifier.size(feedStyle.actionIcon),
            )
            ActionLabel(shares, R.string.title_share)
        }
        ActionCell(cell, onClick = onReply) {
            Icon(
                if (glass) GlassSymbols.comment() else Icons.AutoMirrored.Outlined.Comment,
                stringResource(R.string.desc_comment), Modifier.size(feedStyle.actionIcon),
            )
            ActionLabel(replies, R.string.title_reply)
        }
        // Search results supply a count but no mutation API.
        ActionCell(cell, likeInteraction, onLike?.let { like ->
            {
                if (feedback) haptic.performHapticFeedback(
                    if (!liked && !glass) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
                )
                like()
            }
        }) {
            AgreeHeart(
                hasAgree = liked, tint = likeColor, iconSize = feedStyle.actionIcon,
                interactionSource = likeInteraction,
            )
            Spacer(Modifier.width(feedStyle.actionGap))
            RollingCount(actionText(likes, R.string.title_agree), likeColor,
                style = MaterialTheme.typography.caption.merge(feedStyle.count))
        }
    }
}

@Composable
private fun actionText(count: String, fallback: Int): String =
    if (count.isEmpty() || count == "0") stringResource(fallback)
    else count.toLongOrNull()?.getShortNumString() ?: count

@Composable
private fun ActionLabel(count: String, fallback: Int) {
    Spacer(Modifier.width(feedStyle.actionGap))
    Text(actionText(count, fallback), style = MaterialTheme.typography.caption.merge(feedStyle.count))
}

@Composable
private fun ActionCell(
    modifier: Modifier,
    interaction: MutableInteractionSource? = null,
    onClick: (() -> Unit)?,
    content: @Composable () -> Unit,
) {
    val shape = if (LocalFlowDesign.current == FlowDesign.Glass) CircleShape else FlowShapes.control
    val input = if (onClick == null) Modifier else Modifier.clip(shape).debounceClickable(
        interactionSource = interaction, indication = LocalIndication.current, onClick = onClick,
    )
    Row(
        modifier.then(input).widthIn(min = FlowSpacing.touch).heightIn(min = FlowSpacing.touch),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        ProvideContentColor(color = ExtendedTheme.colors.textSecondary) { content() }
    }
}
