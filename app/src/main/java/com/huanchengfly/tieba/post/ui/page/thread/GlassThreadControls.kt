package com.huanchengfly.tieba.post.ui.page.thread

import com.huanchengfly.tieba.post.ui.theme.flow.GlassSymbols

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.huanchengfly.tieba.post.ui.theme.flow.platformFling
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import com.huanchengfly.tieba.post.ui.theme.flow.FlowGlassShapes
import com.huanchengfly.tieba.post.ui.theme.flow.FlowSpacing
import com.huanchengfly.tieba.post.ui.widgets.compose.FlowSegment
import com.huanchengfly.tieba.post.ui.widgets.compose.GlassSegments
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.ui.widgets.compose.AgreeHeart
import com.huanchengfly.tieba.post.ui.widgets.compose.replyGlassSurface
import com.huanchengfly.tieba.post.utils.StringUtil.getShortNumString
import com.kyant.backdrop.Backdrop

@Composable
internal fun GlassThreadBar(
    backdrop: Backdrop?, modifier: Modifier,
    onReply: () -> Unit, onComments: () -> Unit, onLike: () -> Unit, onSave: () -> Unit,
    liked: Boolean, likes: Long, saved: Boolean, comments: Long,
) {
    val colors = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current
    Row(modifier.fillMaxWidth()
        .navigationBarsPadding().padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Row(Modifier.weight(1f).padding(vertical = 2.dp).heightIn(min = 44.dp).replyGlassSurface(backdrop, CircleShape)
            .clickable(role = Role.Button, onClick = onReply)
            .padding(horizontal = 6.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)) {
            Icon(GlassSymbols.compose(), null, Modifier.size(19.dp), tint = colors.onSurface)
            Text(stringResource(R.string.tip_reply_thread), color = colors.onSurface, fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Row(Modifier.weight(1f).padding(vertical = 2.dp).heightIn(min = 44.dp).replyGlassSurface(backdrop, CircleShape)
            .padding(horizontal = 3.dp), verticalAlignment = Alignment.CenterVertically) {
            GlassAction(likes, colors.onSurface, {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onLike()
            }) {
                AgreeHeart(hasAgree = liked, tint = colors.onSurface, iconSize = 20.dp)
            }
            GlassAction(comments, colors.onSurface, onComments) {
                Icon(GlassSymbols.comment(), stringResource(R.string.title_reply),
                    Modifier.size(19.dp), tint = colors.onSurface)
            }
            GlassAction(null, colors.onSurface, onSave) {
                Icon(GlassSymbols.star(saved),
                    stringResource(if (saved) R.string.title_collected else R.string.title_collect_on),
                    Modifier.size(22.dp), tint = colors.onSurface)
            }
        }
    }
}

@Composable
private fun RowScope.GlassAction(count: Long?, tint: Color, click: () -> Unit, icon: @Composable () -> Unit) {
    Column(Modifier.weight(1f).heightIn(min = 40.dp).clip(CircleShape)
        .clickable(role = Role.Button, onClick = click),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        icon()
        if (count != null) Text(count.getShortNumString(), color = tint, fontSize = 12.sp,
            lineHeight = 15.sp, maxLines = 1, fontWeight = FontWeight.Medium)
    }
}

@Composable
internal fun GlassThreadFilters(count: String, author: Boolean, sort: Int, filter: (Boolean, Int) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        GlassPair(Modifier.weight(1.5f), stringResource(R.string.title_thread_header, count),
            stringResource(R.string.title_see_lz), author) { filter(it, sort) }
        GlassPair(Modifier.weight(1f), stringResource(R.string.title_asc),
            stringResource(R.string.title_desc), sort == 1) { filter(author, if (it) 1 else 0) }
    }
}

@Composable
private fun GlassPair(modifier: Modifier, left: String, right: String, second: Boolean, change: (Boolean) -> Unit) {
    val selected = if (second) 1 else 0
    GlassSegments(
        segments = listOf(FlowSegment(left), FlowSegment(right)),
        selected = selected,
        onSelect = { if (it != selected) change(it == 1) },
        modifier = modifier,
        inset = (FlowSpacing.touch - FlowSpacing.segmentHeight) / 2,
        filter = true,
    )
}

internal data class GlassMenuAction(
    val icon: ImageVector,
    val label: Int,
    val click: () -> Unit,
    val checked: Boolean? = null,
    val destructive: Boolean = false
)

@Composable
internal fun GlassThreadMenu(modifier: Modifier, onDismiss: () -> Unit, reading: List<GlassMenuAction>, actions: List<GlassMenuAction>) {
    val colors = MaterialTheme.colorScheme
    Column(modifier.padding(horizontal = 16.dp)) {
        Box(Modifier.fillMaxWidth().padding(top = 8.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.size(38.dp, 5.dp).background(colors.onSurfaceVariant.copy(alpha = 0.42f), CircleShape))
        }
        Box(Modifier.fillMaxWidth().heightIn(min = 52.dp), contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.btn_more), Modifier.padding(horizontal = 48.dp),
                fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = colors.onSurface)
            Box(Modifier.align(Alignment.CenterEnd).size(48.dp).clip(CircleShape)
                .clickable(role = Role.Button, onClick = onDismiss), contentAlignment = Alignment.Center) {
                Icon(GlassSymbols.close(), stringResource(R.string.btn_close),
                    Modifier.size(32.dp).background(colors.surfaceContainerHighest, CircleShape).padding(6.dp),
                    tint = colors.onSurfaceVariant)
            }
        }
        Column(Modifier.weight(1f, fill = false)
            .verticalScroll(rememberScrollState(), flingBehavior = platformFling())
            .padding(top = 4.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            val groups = listOf(reading, actions.filterNot { it.destructive }, actions.filter { it.destructive })
            groups.filter { it.isNotEmpty() }.forEach { group ->
                Column(Modifier.fillMaxWidth().clip(FlowGlassShapes.group).background(colors.surfaceContainerHigh)) {
                    group.forEachIndexed { index, action ->
                        val tint = when {
                            action.destructive -> colors.error
                            action.checked == true -> colors.onSurface
                            else -> colors.onSurface
                        }
                        if (index > 0) Box(Modifier.fillMaxWidth().padding(start = 52.dp)
                            .height(0.5.dp).background(colors.outlineVariant))
                        Row(Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            .semantics { action.checked?.let { selected = it } }
                            .clickable(role = Role.Button, onClick = action.click)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Icon(action.icon, null, Modifier.size(22.dp), tint = tint)
                            Text(stringResource(action.label), Modifier.weight(1f), color = tint, fontSize = 16.sp, lineHeight = 22.sp)
                            if (action.checked == true) Icon(GlassSymbols.check(), null, Modifier.size(21.dp), tint = tint)
                        }
                    }
                }
            }
        }
    }
}
