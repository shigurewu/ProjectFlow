package com.huanchengfly.tieba.post.ui.widgets.compose

import com.huanchengfly.tieba.post.ui.theme.flow.FlowSpacing
import com.huanchengfly.tieba.post.ui.common.anim.MotionTokens
import com.huanchengfly.tieba.post.ui.designsystem.pixel.PixelTab
import com.huanchengfly.tieba.post.ui.designsystem.pixel.PixelTabShape
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.graphics.graphicsLayer
import com.huanchengfly.tieba.post.ui.theme.flow.FlowGlassShapes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.ui.theme.flow.FlowShapes
import com.huanchengfly.tieba.post.ui.designsystem.pixel.pixelSegmentIndicator
import com.huanchengfly.tieba.post.ui.designsystem.pixel.pixelSegmentTrack

internal data class FlowSegment(val label: String, val icon: ImageVector? = null)

@Composable
internal fun FlowSegmentedPill(
    first: FlowSegment,
    second: FlowSegment,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    verticalInset: androidx.compose.ui.unit.Dp = 0.dp,
    pagerPosition: (() -> Float)? = null,
) {
    FlowSegmentedPill(listOf(first, second), selectedIndex, onSelect, modifier, verticalInset, pagerPosition)
}

@Composable
internal fun FlowSegmentedPill(
    segments: List<FlowSegment>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    verticalInset: androidx.compose.ui.unit.Dp = 0.dp,
    pagerPosition: (() -> Float)? = null,
) {
    require(segments.isNotEmpty())
    val colors = MaterialTheme.colorScheme
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    if (glass) {
        GlassSegments(segments, selectedIndex, onSelect, modifier, verticalInset, pagerPosition)
        return
    }
    val gap = FlowSpacing.segmentInset
    val indicator = remember(colors) { colors.pixelSegmentIndicator }
    val thumb = remember(verticalInset) { PixelTabShape(verticalInset + gap) }
    val offset by animateFloatAsState(
        selectedIndex.coerceIn(0, segments.lastIndex).toFloat(),
        MotionTokens.pixelIndicator(),
        label = "segmentPosition",
    )
    Row(
        modifier.width(IntrinsicSize.Max)
            .clip(FlowShapes.pill)
            .drawBehind {
                val inset = gap.toPx()
                val y = verticalInset.toPx()
                val width = ((size.width - inset * 2) / segments.size).coerceAtLeast(0f)
                val height = (size.height - y * 2).coerceAtLeast(0f)
                val position = (pagerPosition?.invoke() ?: offset).coerceIn(0f, segments.lastIndex.toFloat())
                val index = if (layoutDirection == LayoutDirection.Ltr) position else segments.lastIndex - position
                drawRoundRect(
                    colors.pixelSegmentTrack,
                    topLeft = Offset(0f, y),
                    size = Size(size.width, height),
                    cornerRadius = CornerRadius(height / 2),
                )
                if (selectedIndex >= 0) {
                    val bounds = thumb.bounds(Size(width, size.height), this)
                    drawRoundRect(
                        indicator.background,
                        topLeft = Offset(inset + index * width, bounds.top),
                        size = Size(bounds.width, bounds.height),
                        cornerRadius = bounds.topLeftCornerRadius,
                    )
                }
            }
            .selectableGroup()
            .padding(horizontal = gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        segments.forEachIndexed { index, segment ->
            val selected = index == selectedIndex
            val contentColor by animateColorAsState(
                if (!selected) colors.onSurfaceVariant else indicator.foreground,
                tween(MotionTokens.DurationControl, easing = MotionTokens.EasingEnter),
                label = "segmentColor",
            )
            PixelTab(selected, { onSelect(index) }, thumb, Modifier.weight(1f).heightIn(min = FlowSpacing.touch)) {
                Row(
                    Modifier.padding(horizontal = FlowSpacing.medium, vertical = verticalInset + gap),
                    horizontalArrangement = Arrangement.spacedBy(FlowSpacing.small, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    segment.icon?.let { Icon(it, null, Modifier.size(16.dp), tint = contentColor) }
                    Text(segment.label, color = contentColor, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                }
            }
        }
    }
}

// Glass raises the selected segment above the rail in both appearances.
internal fun ColorScheme.glassSegmentFill() =
    if (onSurface.luminance() > surface.luminance()) lerp(surfaceContainerHigh, onSurface, .18f)
    else surfaceContainer

@Composable
internal fun GlassSegments(
    segments: List<FlowSegment>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier,
    inset: androidx.compose.ui.unit.Dp,
    pagerPosition: (() -> Float)? = null,
    filter: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    val track = if (filter) FlowShapes.pill else FlowGlassShapes.control
    val thumb = if (filter) FlowShapes.pill else FlowGlassShapes.segment
    val gap = FlowSpacing.segmentInset
    val thumbColor = colors.glassSegmentFill()
    val direction = if (androidx.compose.ui.platform.LocalLayoutDirection.current == LayoutDirection.Ltr) 1f else -1f
    val animated by animateFloatAsState(selected.coerceIn(0, segments.lastIndex).toFloat(),
        androidx.compose.animation.core.spring(.86f, 490f), label = "glassSegment")
    Box(modifier.width(IntrinsicSize.Max).selectableGroup()) {
        Box(Modifier.matchParentSize().padding(vertical = inset)
            .clip(track).background(colors.surfaceContainerHigh)
            .padding(gap)) {
            if (selected >= 0) Box(Modifier.fillMaxHeight().fillMaxWidth(1f / segments.size)
                .graphicsLayer {
                    val position = (pagerPosition?.invoke() ?: animated).coerceIn(0f, segments.lastIndex.toFloat())
                    translationX = size.width * position * direction
                }.shadow(2.dp, thumb).background(thumbColor, thumb))
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = gap)) {
            segments.forEachIndexed { index, segment ->
                val active = selected == index
                val tint = if (active) colors.onSurface else colors.onSurfaceVariant
                val interaction = remember { MutableInteractionSource() }
                Box(Modifier.weight(1f).heightIn(min = FlowSpacing.touch)
                    .selectable(active, interactionSource = interaction, indication = null,
                        role = if (filter) Role.RadioButton else Role.Tab,
                        onClick = { onSelect(index) }), contentAlignment = Alignment.Center) {
                    // Keep the full touch target while clipping feedback to the inner surface.
                    Row(Modifier.fillMaxWidth().padding(vertical = inset + gap)
                        .heightIn(min = (FlowSpacing.touch - (inset + gap) * 2).coerceAtLeast(0.dp))
                        .clip(thumb).indication(interaction, LocalIndication.current)
                        .padding(horizontal = if (filter) gap else FlowSpacing.small),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(FlowSpacing.small, Alignment.CenterHorizontally)) {
                        segment.icon?.let { Icon(it, null, Modifier.size(16.dp), tint = tint) }
                        Text(segment.label, color = tint,
                            style = if (filter) MaterialTheme.typography.bodySmall else MaterialTheme.typography.labelLarge,
                            fontWeight = if (active) androidx.compose.ui.text.font.FontWeight.SemiBold
                                else androidx.compose.ui.text.font.FontWeight.Normal,
                            maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}
