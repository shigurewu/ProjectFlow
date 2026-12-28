package com.huanchengfly.tieba.post.ui.page.main


import androidx.compose.ui.draw.drawBehind
import com.huanchengfly.tieba.post.ui.designsystem.pixel.pixelBarIndicator
import com.huanchengfly.tieba.post.ui.designsystem.pixel.pixelBarSurface
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign

import com.huanchengfly.tieba.post.ui.theme.flow.FlowSpacing
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import com.huanchengfly.tieba.post.ui.common.anim.MotionTokens
import com.huanchengfly.tieba.post.ui.designsystem.pixel.PixelTab
import com.huanchengfly.tieba.post.ui.designsystem.pixel.PixelTabShape
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.semantics.Role
import androidx.compose.animation.animateColorAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.Icon
import androidx.compose.material.LocalContentColor
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastForEachIndexed
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedColors
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import kotlinx.collections.immutable.ImmutableList

// Extra space occupied by the floating dock. Attached bars use Scaffold padding.
val LocalMainBottomInsets = staticCompositionLocalOf { 0.dp }

@Composable
fun BottomNavigation(
    currentPosition: Int,
    onSelect: (Int) -> Unit,
    navigationItems: ImmutableList<NavigationItem>,
    themeColors: ExtendedColors = ExtendedTheme.colors,
    navigationHand: String = "default",
) {
    if (LocalFlowDesign.current == FlowDesign.Pixel) {
        PixelBottomBar(currentPosition, navigationItems, onSelect, navigationHand)
    } else {
        GlassAttachedBar(currentPosition, navigationItems, onSelect, themeColors, navigationHand)
    }
}

@Composable
private fun PixelBottomBar(position: Int, items: ImmutableList<NavigationItem>, activate: (Int) -> Unit, navigationHand: String, floating: Boolean = false) {
    val colors = androidx.compose.material3.MaterialTheme.colorScheme
    val bar = colors.pixelBarSurface
    val indicator = remember(colors) { colors.pixelBarIndicator }
    val thumb = if (floating) PixelTabShape.Floating else PixelTabShape.Attached
    val slot by androidx.compose.animation.core.animateFloatAsState(
        position.toFloat(), MotionTokens.pixelIndicator(), label = "pixelSlot"
    )
    val trailingSlot by androidx.compose.animation.core.animateFloatAsState(
        position.toFloat(), androidx.compose.animation.core.spring(dampingRatio = .9f, stiffness = 230f),
        label = "pixelIndicatorTail"
    )
    Row(
        Modifier.fillMaxWidth().background(bar)
            .then(if (floating) Modifier else Modifier.navigationBarsPadding())
            .then(if (floating) Modifier.padding(horizontal = FlowSpacing.small)
                else navigationHandPlacement(navigationHand, items.size))
            .height(FlowSpacing.navBar).selectableGroup().drawBehind {
                if (items.isEmpty()) return@drawBehind
                val lane = size.width / items.size
                val travel = (kotlin.math.abs(slot - trailingSlot) * 3f).coerceAtMost(1f)
                val resting = thumb.bounds(androidx.compose.ui.geometry.Size(lane, size.height), this)
                val width = minOf(size.width, resting.width + lane * .24f * travel)
                val x = ((slot + .5f) * lane).coerceIn(width / 2, size.width - width / 2)
                val center = if (layoutDirection == androidx.compose.ui.unit.LayoutDirection.Ltr) x else size.width - x
                val height = resting.height * (1f - .08f * travel)
                val radius = thumb.cornerRadius(width, height, this)
                drawRoundRect(indicator.background,
                    androidx.compose.ui.geometry.Offset(center - width / 2, (size.height - height) / 2),
                    androidx.compose.ui.geometry.Size(width, height),
                    androidx.compose.ui.geometry.CornerRadius(radius, radius))
            }
    ) {
        items.fastForEachIndexed { index, item ->
            val selected = position == index
            PixelTab(selected, { activate(index) }, thumb, Modifier.weight(1f).fillMaxHeight()) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(Modifier.height(24.dp), contentAlignment = Alignment.Center) {
                        androidx.compose.material3.BadgedBox(badge = {
                            NavigationBadge(item.unreadCount)
                        }) {
                            CompositionLocalProvider(LocalContentColor provides
                                if (selected) indicator.foreground else colors.onSurfaceVariant) {
                                NavItemIcon(item, selected, 24.dp)
                            }
                        }
                    }
                    androidx.compose.material3.Text(item.title(selected),
                        color = if (selected) indicator.foreground else colors.onSurfaceVariant,
                        style = androidx.compose.material3.MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Medium, maxLines = 1)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
private fun GlassAttachedBar(position: Int, items: ImmutableList<NavigationItem>, activate: (Int) -> Unit, colors: ExtendedColors, navigationHand: String) {
    Row(
        Modifier.fillMaxWidth().background(colors.bottomBarSurface).navigationBarsPadding()
            .then(navigationHandPlacement(navigationHand, items.size))
            .height(FlowSpacing.navBar).selectableGroup(),
    ) {
        items.fastForEachIndexed { index, item ->
            val selected = position == index
            val tint by animateColorAsState(if (selected) colors.text else colors.textSecondary, label = "attachedTab")
            Column(
                Modifier.weight(1f).fillMaxHeight().selectable(selected, role = Role.Tab) { activate(index) },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
            ) {
                CompositionLocalProvider(LocalContentColor provides tint) {
                    androidx.compose.material3.BadgedBox(badge = {
                        NavigationBadge(item.unreadCount)
                    }) { NavItemIcon(item, selected, 25.dp) }
                    if (selected) Text(item.title(true), color = tint, fontSize = 11.sp,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium, maxLines = 1)
                }
            }
        }
    }
}

@Composable
internal fun NavItemIcon(
    item: NavigationItem,
    selected: Boolean,
    size: Dp,
) {
    val alt = item.altIcon
    if (alt != null) {
        Box(Modifier.size(size), contentAlignment = Alignment.Center) { alt() }
        return
    }
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val phase by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = if (glass) androidx.compose.animation.core.spring(.72f, 480f)
            else androidx.compose.animation.core.tween(220,
                easing = com.huanchengfly.tieba.post.ui.common.anim.MotionTokens.EasingEnter),
        label = "navigationIcon",
    )
    Box(Modifier.size(size).graphicsLayer {
        val progress = phase.coerceIn(0f, 1f)
        val pulse = 4f * progress * (1f - progress)
        scaleX = if (glass) 1f + pulse * .08f else 1f - pulse * .10f
        scaleY = scaleX
        if (glass) translationY = -this.size.height * pulse * .07f
    }, contentAlignment = Alignment.Center) {
        if (glass && item.id in glassTabIcons) {
            GlassTabIcon(item, selected, size)
        } else {
            Icon(item.stateIcon(selected), contentDescription = item.title(selected), modifier = Modifier.size(size))
        }
    }
}


@Immutable
data class NavigationItem(
    val id: String,
    val stateIcon: (Boolean) -> ImageVector,
    val title: @Composable (selected: Boolean) -> String,
    val unreadCount: Int = 0,
    val altIcon: (@Composable () -> Unit)? = null,
)

private fun navigationHandPlacement(hand: String, count: Int): Modifier = when (hand) {
    "left" -> Modifier.padding(start = FlowSpacing.gutter).wrapContentWidth(Alignment.Start)
        .widthIn(max = 60.dp * count).fillMaxWidth()
    "right" -> Modifier.padding(end = FlowSpacing.gutter).wrapContentWidth(Alignment.End)
        .widthIn(max = 60.dp * count).fillMaxWidth()
    else -> Modifier.padding(horizontal = 8.dp)
}

@Composable
internal fun PixelFloatingBottomBar(
    position: Int,
    items: ImmutableList<NavigationItem>,
    navigationHand: String,
    onSelect: (Int) -> Unit,
) {
    val width = if (navigationHand == "default") PixelTabShape.maxWidth else 60.dp
    androidx.compose.material3.Surface(
        modifier = Modifier.padding(horizontal = 12.dp)
            .widthIn(max = width * items.size + 12.dp).fillMaxWidth(),
        shape = androidx.compose.foundation.shape.CircleShape,
        shadowElevation = 3.dp,
    ) {
        PixelBottomBar(position, items, onSelect, "default", floating = true)
    }
}
