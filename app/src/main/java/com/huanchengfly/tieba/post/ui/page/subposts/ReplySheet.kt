package com.huanchengfly.tieba.post.ui.page.subposts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign
import kotlin.math.roundToInt

internal fun replyListIndex(
    replyIndex: Int,
    showParent: Boolean,
    showRetry: Boolean = false,
    showPrevious: Boolean = false,
): Int = replyIndex + (if (showParent) 1 else 0) + (if (showRetry) 1 else 0) + (if (showPrevious) 1 else 0)

// Reveal the clipped edge, keeping the parent on screen when possible.
internal fun replyScrollDelta(offset: Int, size: Int, start: Int, end: Int): Int {
    val top = offset - start
    if (top < 0) return top
    return (offset + size - end).coerceIn(0, top)
}

internal fun replySheetHeight(available: Int, statusBar: Int, clearance: Int): Int {
    val gap = maxOf((available * 0.072f).roundToInt(), statusBar + clearance)
    return (available - gap).coerceAtLeast(0)
}

// Measure the actual sheet, including its loading state. The navigator owns the
// single bottom-up transition and the scrim above the rounded top corners.
@Composable
internal fun Modifier.replySheetSize(): Modifier {
    val statusBars = WindowInsets.statusBars
    return layout { measurable, constraints ->
        val bounds = if (constraints.hasBoundedHeight) {
            val height = replySheetHeight(constraints.maxHeight, statusBars.getTop(this), 12.dp.roundToPx())
                .coerceAtLeast(constraints.minHeight)
            constraints.copy(minHeight = height, maxHeight = height)
        } else constraints
        val child = measurable.measure(bounds)
        layout(child.width, child.height) { child.placeRelative(0, 0) }
    }
}

@Composable
internal fun ReplySheetHeader(
    title: String,
    showingParent: Boolean,
    onToggleParent: (() -> Unit)?,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = ExtendedTheme.colors
    val scheme = MaterialTheme.colorScheme
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val surface = if (glass) palette.card else scheme.surfaceContainerHigh
    Box(modifier.fillMaxWidth().background(surface).heightIn(min = 48.dp).padding(horizontal = 6.dp)) {
        if (onToggleParent != null) {
            TextButton(onClick = onToggleParent, modifier = Modifier.align(Alignment.CenterStart)) {
                Text(
                    stringResource(if (showingParent) R.string.sub_posts_hide_parent else R.string.sub_posts_show_parent),
                    color = if (glass) palette.textSecondary else scheme.primary,
                    fontSize = 13.sp,
                )
            }
        }
        Text(
            text = title,
            modifier = Modifier.align(Alignment.Center).padding(horizontal = 62.dp, vertical = 10.dp),
            style = MaterialTheme.typography.titleMedium,
            color = palette.text,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        IconButton(onClick = onClose, modifier = Modifier.align(Alignment.CenterEnd)) {
            Icon(Icons.Rounded.Close, stringResource(R.string.btn_close), tint = palette.text)
        }
        HorizontalDivider(
            modifier = Modifier.align(Alignment.BottomCenter),
            thickness = 0.5.dp,
            color = palette.text.copy(alpha = if (palette.isNightMode) 0.16f else 0.1f),
        )
    }
}
