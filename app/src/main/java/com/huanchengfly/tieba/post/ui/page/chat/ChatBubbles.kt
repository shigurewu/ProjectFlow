package com.huanchengfly.tieba.post.ui.page.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.panpf.sketch.compose.AsyncImage
import com.huanchengfly.tieba.post.models.database.ImMessage
import com.huanchengfly.tieba.post.ui.theme.flow.*
import com.huanchengfly.tieba.post.ui.widgets.compose.EmoticonText
import com.huanchengfly.tieba.post.utils.StringUtil.getAvatarUrl
import java.util.Date

@Composable
internal fun ChatMessageItem(
    message: ImMessage, layout: MessageLayout, peerName: String, peerPortrait: String,
) {
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val mine = message.isMine
    Column(Modifier.fillMaxWidth().padding(top = when {
        layout.showTime -> FlowSpacing.postPadding
        layout.joinsPrevious -> if (glass) 2.dp else FlowSpacing.small
        else -> FlowSpacing.medium
    })) {
        if (layout.showTime) {
            val context = LocalContext.current
            val stamp = remember(message.createTime, context) {
                val date = Date(message.createTime * 1000L)
                val time = android.text.format.DateFormat.getTimeFormat(context).format(date)
                if (android.text.format.DateUtils.isToday(date.time)) time
                else android.text.format.DateFormat.getMediumDateFormat(context).format(date) + "  " + time
            }
            val colors = MaterialTheme.colorScheme
            Box(Modifier.fillMaxWidth().padding(bottom = FlowSpacing.medium), contentAlignment = Alignment.Center) {
                Text(stamp, style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                    modifier = if (glass) Modifier else Modifier
                        .background(colors.surfaceContainer, FlowShapes.pill)
                        .padding(horizontal = FlowSpacing.postPadding, vertical = FlowSpacing.small))
            }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom,
            horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start) {
            if (!mine && peerPortrait.isNotBlank()) {
                Box(Modifier.padding(end = if (glass) 6.dp else FlowSpacing.medium)
                    .size(if (glass) 28.dp else FlowSpacing.replyAvatar)) {
                    if (!layout.joinsNext) AsyncImage(
                        imageUri = getAvatarUrl(peerPortrait), contentDescription = peerName,
                        modifier = Modifier.matchParentSize().clip(CircleShape))
                }
            }
            if (glass) GlassBubble(message, layout) else PixelBubble(message, layout)
        }
    }
}

@Composable
private fun PixelBubble(message: ImMessage, layout: MessageLayout) {
    val mine = message.isMine
    val colors = MaterialTheme.colorScheme
    val base = FlowShapes.group
    val joint = CornerSize(FlowSpacing.small)
    val shape = base.copy(
        topStart = if (!mine && layout.joinsPrevious) joint else base.topStart,
        topEnd = if (mine && layout.joinsPrevious) joint else base.topEnd,
        bottomStart = if (!mine && layout.joinsNext) joint else base.bottomStart,
        bottomEnd = if (mine && layout.joinsNext) joint else base.bottomEnd,
    )
    EmoticonText(text = message.content, fontSize = 15.sp, lineHeight = 21.sp, memeStickerSize = false,
        color = if (mine) colors.onPrimaryContainer else colors.onSurface,
        modifier = Modifier.padding(start = if (mine) 44.dp else 0.dp, end = if (mine) 0.dp else 24.dp)
            .widthIn(max = 360.dp)
            .background(if (mine) colors.primaryContainer else colors.surfaceContainerHigh, shape)
            .padding(horizontal = FlowSpacing.gutter, vertical = FlowSpacing.medium))
}

@Composable
private fun GlassBubble(message: ImMessage, layout: MessageLayout) {
    val mine = message.isMine
    val colors = MaterialTheme.colorScheme
    val base = FlowGlassShapes.item
    val tip = CornerSize(6.dp)
    val shape = if (layout.joinsNext) base else base.copy(
        bottomStart = if (mine) base.bottomStart else tip,
        bottomEnd = if (mine) tip else base.bottomEnd,
    )
    Box(Modifier.widthIn(max = 420.dp).fillMaxWidth(.82f),
        contentAlignment = if (mine) Alignment.CenterEnd else Alignment.CenterStart) {
        EmoticonText(text = message.content, fontSize = 16.sp, lineHeight = 23.sp,
            memeStickerSize = false, color = if (mine) colors.onPrimaryContainer else colors.onSurface,
            modifier = Modifier.background(if (mine) colors.primaryContainer else colors.surfaceContainerLow, shape)
                .padding(horizontal = 14.dp, vertical = 9.dp))
    }
}
