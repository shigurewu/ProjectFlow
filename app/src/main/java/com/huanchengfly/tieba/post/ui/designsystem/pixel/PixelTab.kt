package com.huanchengfly.tieba.post.ui.designsystem.pixel

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.selection.selectable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.ui.theme.flow.FlowSpacing

// Indicator and press feedback share one outline in the full tab's coordinates.
internal data class PixelTabShape(val inset: Dp, val attached: Boolean = false) : Shape {
    fun bounds(slot: Size, density: Density): RoundRect = with(density) {
        val width = if (attached) minOf(maxWidth.toPx(), slot.width * .94f) else slot.width
        val x = (slot.width - width) / 2f
        val y = inset.toPx().coerceIn(0f, slot.height / 2f)
        val radius = cornerRadius(width, slot.height - 2f * y, density)
        RoundRect(Rect(x, y, x + width, slot.height - y), CornerRadius(radius))
    }

    fun cornerRadius(width: Float, height: Float, density: Density): Float {
        val full = minOf(width, height) / 2f
        return if (attached) minOf(with(density) { attachedRadius.toPx() }, full) else full
    }

    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density) =
        Outline.Rounded(bounds(size, density))

    companion object {
        val maxWidth = 76.dp
        private val attachedRadius = 18.dp
        val Attached = PixelTabShape(FlowSpacing.small, attached = true)
        val Floating = PixelTabShape(FlowSpacing.small)
    }
}

@Composable
internal fun PixelTab(
    selected: Boolean,
    onClick: () -> Unit,
    shape: PixelTabShape,
    modifier: Modifier,
    content: @Composable () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    Box(modifier.selectable(selected, interactionSource = interaction, indication = null,
        role = Role.Tab, onClick = onClick), contentAlignment = Alignment.Center) {
        // Only clip the ripple. Keep the full touch target and room for scaled text.
        Spacer(Modifier.matchParentSize().clip(shape).indication(interaction, LocalIndication.current))
        content()
    }
}
