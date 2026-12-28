package com.huanchengfly.tieba.post.ui.widgets.compose

import androidx.compose.foundation.layout.*
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CornerSize
import com.huanchengfly.tieba.post.ui.theme.flow.FlowGlassShapes
import com.huanchengfly.tieba.post.ui.theme.flow.FlowShapes
import com.huanchengfly.tieba.post.ui.theme.flow.FlowSpacing
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme

@Composable
internal fun Modifier.fluxListCard(first: Boolean, last: Boolean): Modifier {
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val inner = CornerSize(if (glass) 0.dp else FlowSpacing.small)
    val outline = if (glass) FlowGlassShapes.item else FlowShapes.group
    val shape = outline.copy(
        topStart = if (first) outline.topStart else inner,
        topEnd = if (first) outline.topEnd else inner,
        bottomStart = if (last) outline.bottomStart else inner,
        bottomEnd = if (last) outline.bottomEnd else inner,
    )
    val surface = if (glass) ExtendedTheme.colors.card else androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainer
    return fillMaxWidth().padding(
        start = FlowSpacing.postPadding,
        end = FlowSpacing.postPadding,
        top = if (glass || first) 0.dp else FlowSpacing.replyRail,
        bottom = if (last) FlowSpacing.medium else 0.dp,
    ).clip(shape).background(surface)
}

@Composable
internal fun GlassLibraryRow(
    modifier: Modifier,
    last: Boolean,
    avatar: @Composable () -> Unit,
    title: String,
    details: @Composable ColumnScope.() -> Unit,
    deleted: Boolean = false,
) {
    val colors = ExtendedTheme.colors
    Row(modifier.fillMaxWidth().padding(horizontal = FlowSpacing.postPadding),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        avatar()
        Column(Modifier.weight(1f)) {
            Row(Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(vertical = 11.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(title, fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold,
                        color = if (deleted) colors.textSecondary else colors.text)
                    details()
                }
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, Modifier.size(19.dp),
                    tint = colors.textSecondary)
            }
            if (!last) Box(Modifier.fillMaxWidth().height(0.5.dp).background(colors.divider))
        }
    }
}
@Composable
internal fun GroupedListHeading(label: String) {
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val colors = androidx.compose.material3.MaterialTheme.colorScheme
    val gap = if (glass) FlowSpacing.postPadding else FlowSpacing.medium
    Text(
        label,
        Modifier.fillMaxWidth().background(colors.background)
            .padding(start = FlowSpacing.postPadding + gap, top = gap, bottom = FlowSpacing.medium)
            .semantics { heading() },
        fontSize = if (glass) 13.sp else 14.sp,
        fontWeight = if (glass) FontWeight.Medium else FontWeight.SemiBold,
        color = if (glass) colors.onSurfaceVariant else colors.primary,
    )
}
