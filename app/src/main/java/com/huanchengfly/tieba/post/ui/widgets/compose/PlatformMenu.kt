package com.huanchengfly.tieba.post.ui.widgets.compose

import com.huanchengfly.tieba.post.ui.theme.flow.GlassSymbols

import com.huanchengfly.tieba.post.R
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.automirrored.outlined.Reply
import androidx.compose.ui.res.stringResource
import androidx.compose.animation.*
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.semantics.popup
import androidx.compose.ui.semantics.semantics
import com.kyant.backdrop.Backdrop
import com.huanchengfly.tieba.post.ui.designsystem.glass.GlassLayer
import com.huanchengfly.tieba.post.ui.designsystem.glass.glassMaterial
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.huanchengfly.tieba.post.ui.theme.flow.*

private class GlassMenuPosition(
    private val inset: Int,
    private val gap: Int,
    private val origin: MutableState<TransformOrigin>
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect, windowSize: IntSize, layoutDirection: LayoutDirection,
        popupContentSize: IntSize
    ): IntOffset {
        val w = popupContentSize.width
        val h = popupContentSize.height
        val xStart = if (layoutDirection == LayoutDirection.Ltr) anchorBounds.left else anchorBounds.right - w
        val x = xStart.coerceIn(inset, maxOf(inset, windowSize.width - w - inset))
        val below = windowSize.height - anchorBounds.bottom - inset - gap
        val above = anchorBounds.top - inset - gap
        val down = below >= h || below >= above
        val yStart = if (down) anchorBounds.bottom + gap else anchorBounds.top - gap - h
        val y = yStart.coerceIn(inset, maxOf(inset, windowSize.height - h - inset))
        origin.value = TransformOrigin(
            ((anchorBounds.center.x - x).toFloat() / w.coerceAtLeast(1)).coerceIn(0f, 1f),
            if (down) 0f else 1f
        )
        return IntOffset(x, y)
    }
}

@Composable
internal fun PlatformDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    shape: Shape = FlowShapes.item,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = androidx.compose.material3.MaterialTheme.colorScheme
    if (LocalFlowDesign.current == FlowDesign.Pixel) {
        androidx.compose.material3.DropdownMenu(
            expanded = expanded, onDismissRequest = onDismissRequest,
            shape = shape, containerColor = palette.surfaceContainerHigh,
            shadowElevation = 0.dp, tonalElevation = 0.dp,
            modifier = Modifier.widthIn(min = 168.dp)
        ) {
            ProvideContentColor(palette.onSurface) { content() }
        }
        return
    }
    val state = remember { MutableTransitionState(false) }
    state.targetState = expanded
    if (!expanded && state.isIdle && !state.currentState) return
    val density = LocalDensity.current
    val pivot = remember { mutableStateOf(TransformOrigin.Center) }
    val position = remember(density) {
        with(density) { GlassMenuPosition(12.dp.roundToPx(), 6.dp.roundToPx(), pivot) }
    }
    val host = LocalMenuOverlay.current?.takeIf { it.view === LocalView.current }
    val panel: @Composable (Backdrop?, Float) -> Unit = { backdrop, strength ->
        AnimatedVisibility(
            visibleState = state,
            enter = fadeIn(tween(110)) + scaleIn(spring(0.86f, 580f), 0.83f, pivot.value),
            exit = fadeOut(tween(125)) + scaleOut(tween(125), 0.94f, pivot.value)
        ) {
            val outline = FlowGlassShapes.panel
            val material = Modifier.glassMaterial(
                GlassLayer.Menu, backdrop, outline, palette.surfaceContainer, palette.outlineVariant, strength,
            )
            Column(
                Modifier.then(if (backdrop == null) Modifier.padding(12.dp) else Modifier)
                    .width(252.dp).clip(outline)
                    .then(material)
                    .verticalScroll(rememberScrollState(), flingBehavior = platformFling())
                    .padding(6.dp),
            ) {
                ProvideContentColor(palette.onSurface) { content() }
            }
        }
    }
    if (host == null) {
        Popup(popupPositionProvider = position,
            onDismissRequest = { if (expanded) onDismissRequest() },
            properties = PopupProperties(focusable = true)) { panel(null, 0f) }
    } else {
        val anchor = remember { mutableStateOf<IntRect?>(null) }
        Box(Modifier.size(0.dp).onGloballyPositioned { node ->
            val parent = node.parentLayoutCoordinates ?: return@onGloballyPositioned
            anchor.value = IntRect(parent.positionInWindow().round(), parent.size)
        })
        val locals by rememberUpdatedState(currentCompositionLocalContext)
        val dismiss by rememberUpdatedState({ if (expanded) onDismissRequest() })
        val latest by rememberUpdatedState(panel)
        DisposableEffect(host, position) {
            val entry = MenuOverlay.Entry(anchor, position, { dismiss() }) { backdrop, strength ->
                CompositionLocalProvider(locals) {
                    CompositionLocalProvider(LocalMenuOverlay provides null) {
                        Box(Modifier.semantics { popup() }) { latest(backdrop, strength) }
                    }
                }
            }
            host.entry?.dismiss?.invoke()
            host.entry = entry
            onDispose { if (host.entry === entry) host.entry = null }
        }
    }
}

@Composable
internal fun PlatformMenuItem(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val colors = androidx.compose.material3.MaterialTheme.colorScheme
    val textStyle = androidx.compose.material3.MaterialTheme.typography.bodyLarge
    Row(
        modifier.fillMaxWidth().clip(if (glass) FlowGlassShapes.item else FlowShapes.control)
            .clickable(enabled = enabled, onClick = onClick)
            .heightIn(min = FlowSpacing.touch)
            .padding(horizontal = if (glass) 14.dp else 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ProvideContentColor(if (enabled) colors.onSurface else colors.onSurfaceVariant) {
            androidx.compose.material.ProvideTextStyle(
                if (glass) textStyle.copy(fontSize = 17.sp, letterSpacing = 0.sp) else textStyle
            ) { content() }
        }
    }
}

@Composable
internal fun RowScope.MenuLabel(label: Int) {
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val palette = androidx.compose.material3.MaterialTheme.colorScheme
    val ink = when (label) {
        R.string.title_delete, R.string.title_unfollow, R.string.button_unfollow -> palette.error
        else -> palette.onSurface
    }
    val icon = when (label) {
        R.string.title_share -> if (glass) GlassSymbols.share() else Icons.Rounded.Share
        R.string.title_send_to_desktop -> if (glass) Icons.Outlined.Home else Icons.Rounded.Home
        R.string.title_unfollow, R.string.button_unfollow -> if (glass) Icons.Outlined.RemoveCircleOutline else Icons.Rounded.RemoveCircle
        R.string.title_delete -> if (glass) GlassSymbols.trash() else Icons.Rounded.Delete
        R.string.title_report -> if (glass) GlassSymbols.flag() else Icons.Rounded.Flag
        R.string.btn_reply, R.string.title_reply -> if (glass) Icons.AutoMirrored.Outlined.Reply else Icons.AutoMirrored.Rounded.Reply
        R.string.title_refresh -> if (glass) Icons.Outlined.Refresh else Icons.Rounded.Refresh
        R.string.title_open_in_browser -> if (glass) Icons.Outlined.Language else Icons.Rounded.Language
        R.string.title_collect_floor, R.string.title_collect_on -> if (glass) GlassSymbols.star() else Icons.Rounded.Star
        else -> if (glass) Icons.Outlined.ContentCopy else Icons.Rounded.ContentCopy
    }
    if (!glass) {
        androidx.compose.material3.Icon(icon, null, Modifier.size(20.dp), tint = ink)
        Spacer(Modifier.width(12.dp))
    }
    androidx.compose.material.Text(stringResource(label), Modifier.weight(1f), color = ink)
    if (glass) {
        Spacer(Modifier.width(12.dp))
        androidx.compose.material3.Icon(icon, null, Modifier.size(20.dp), tint = ink)
    }
}
