package com.huanchengfly.tieba.post.ui.widgets.compose

import com.huanchengfly.tieba.post.ui.page.main.NavItemIcon
import androidx.compose.foundation.selection.selectable
import com.huanchengfly.tieba.post.ui.widgets.compose.dock.dockSlot
import com.huanchengfly.tieba.post.ui.widgets.compose.dock.dockIndicator
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import com.huanchengfly.tieba.post.ui.theme.flow.FlowSpacing
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.BadgedBox
import com.huanchengfly.tieba.post.ui.page.main.NavigationBadge
import androidx.compose.material.LocalContentColor
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.FloatState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedColors
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.page.main.NavigationItem
import com.huanchengfly.tieba.post.ui.widgets.compose.dock.DampedDragAnimation
import com.huanchengfly.tieba.post.ui.widgets.compose.dock.InteractiveHighlight
import kotlinx.collections.immutable.ImmutableList
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.huanchengfly.tieba.post.ui.designsystem.glass.GlassLayer
import com.huanchengfly.tieba.post.ui.designsystem.glass.glassMaterial
import kotlin.math.roundToInt

internal val DockShellHeight = 52.dp
private val DockContentInset = 3.dp

internal val DockBottomMargin = 8.dp

@Composable
private fun rememberLightAngle(enabled: Boolean): FloatState {
    val context = androidx.compose.ui.platform.LocalContext.current
    val angle = remember(enabled) { mutableFloatStateOf(45f) }
    androidx.compose.runtime.DisposableEffect(context, enabled) {
        val manager = context.getSystemService(android.content.Context.SENSOR_SERVICE) as? android.hardware.SensorManager
        val sensor = if (enabled) manager?.getDefaultSensor(android.hardware.Sensor.TYPE_GRAVITY) else null
        val listener = object : android.hardware.SensorEventListener {
            override fun onAccuracyChanged(sensor: android.hardware.Sensor?, accuracy: Int) = Unit
            override fun onSensorChanged(event: android.hardware.SensorEvent) {
                // Limit the glint to the curved ends even when the device lies flat.
                val roll = event.values[0] / android.hardware.SensorManager.GRAVITY_EARTH
                if (!roll.isFinite()) return
                val target = 45f - 10f * roll.coerceIn(-1f, 1f)
                val delta = target - angle.floatValue
                if (kotlin.math.abs(delta) > .4f) angle.floatValue += delta * .25f
            }
        }
        if (sensor != null) manager?.registerListener(listener, sensor, android.hardware.SensorManager.SENSOR_DELAY_UI)
        onDispose { manager?.unregisterListener(listener) }
    }
    return angle
}

@Composable
fun FloatingDock(
    currentPosition: Int,
    onSelect: (Int) -> Unit,
    navigationItems: ImmutableList<NavigationItem>,
    backdrop: Backdrop?,
    modifier: Modifier = Modifier,
    themeColors: ExtendedColors = ExtendedTheme.colors,
    glassStrength: Float,
    navigationHand: String = "default",
) {
    if (navigationItems.isEmpty()) return
    // Keep gesture state only while the ordered destinations are identical.
    key(navigationItems.map { it.id }) {
        FloatingDockImpl(
            currentPosition = currentPosition.coerceIn(0, navigationItems.lastIndex),
            onSelect = onSelect,
            navigationItems = navigationItems,
            backdrop = backdrop,
            modifier = modifier,
            themeColors = themeColors,
            sampleGlass = backdrop != null && glassStrength.isFinite() && glassStrength > 0f &&
                com.huanchengfly.tieba.post.ui.designsystem.glass.supportsGlassSampling(),
            navigationHand = navigationHand,
            glassStrength = glassStrength.coerceIn(0f, 1f),
        )
    }
}

@Composable
private fun FloatingDockImpl(
    currentPosition: Int,
    onSelect: (Int) -> Unit,
    navigationItems: ImmutableList<NavigationItem>,
    backdrop: Backdrop?,
    modifier: Modifier,
    themeColors: ExtendedColors,
    sampleGlass: Boolean,
    glassStrength: Float,
    navigationHand: String,
) {
    val isDark = themeColors.isNightMode
    val pillShape = remember { CircleShape }
    val accentColor = MaterialTheme.colors.onSurface
    val tabContentColor = accentColor.copy(alpha = .88f)
    val surfaceContainer = themeColors.bottomBarSurface
    val density = LocalDensity.current
    val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr
    val animationScope = rememberCoroutineScope()
    var totalWidthPx by remember { mutableFloatStateOf(0f) }
    val haptic = LocalHapticFeedback.current
    var currentIndex by remember { mutableIntStateOf(currentPosition) }
    val currentPositionUpdated by rememberUpdatedState(currentPosition)
    val onSelectUpdated by rememberUpdatedState(onSelect)

    fun select(index: Int) {
        if (index !in navigationItems.indices) return
        if (index == currentPositionUpdated) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        onSelectUpdated(index)
    }

    val dampedDragAnimation = remember(animationScope, navigationItems.size, density, isLtr) {
        var dragSlot = currentPosition.toFloat()
        fun slotAt(x: Float) = dockSlot(x, totalWidthPx, with(density) { DockContentInset.toPx() },
            navigationItems.size, isLtr, currentPositionUpdated)
        DampedDragAnimation(
            animationScope = animationScope,
            initialValue = currentPosition.toFloat(),
            valueRange = 0f..(navigationItems.size - 1).toFloat(),
            visibilityThreshold = 0.001f,
            initialScale = 1f,
            pressedScale = 78f / 56f,
            onDragStarted = { position ->
                dragSlot = slotAt(position.x)
                updateValue(dragSlot)
            },
            onDragStopped = {
                val targetIndex = dragSlot.roundToInt()
                if (currentPositionUpdated != targetIndex) {
                    currentIndex = targetIndex
                    select(targetIndex)
                }
                updateValue(targetIndex.toFloat())
            },
            onDragCancelled = {
                updateValue(currentIndex.toFloat())
            },
            onDrag = { position ->
                dragSlot = slotAt(position.x)
                updateValue(dragSlot)
            },
        )
    }

    LaunchedEffect(currentPosition) {
        if (currentIndex != currentPosition) {
            currentIndex = currentPosition
            dampedDragAnimation.animateToValue(currentPosition.toFloat())
        }
    }

    val lightAngle = rememberLightAngle(sampleGlass)
    val shell = if (sampleGlass) rememberLayerBackdrop() else null
    val interactiveHighlight = if (sampleGlass) remember(animationScope, isDark) {
        InteractiveHighlight(animationScope, isDark)
    } else null

    val tabContent: @Composable (Int, Boolean) -> Unit = { index, selected ->
        val item = navigationItems[index]
        BadgedBox(badge = { NavigationBadge(item.unreadCount) }) {
            NavItemIcon(item, selected, 24.dp)
        }
        androidx.compose.animation.AnimatedVisibility(visible = selected) {
            Text(
                text = item.title(true),
                fontSize = 11.sp,
                lineHeight = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }

    Box(
        modifier = modifier.padding(horizontal = FlowSpacing.gutter + if (navigationHand == "default") 8.dp else 0.dp)
            .widthIn(max = if (navigationHand == "left" || navigationHand == "right") 60.dp * navigationItems.size + DockContentInset * 2 else 440.dp)
            .fillMaxWidth()
            .height(DockShellHeight)
            .selectableGroup()
            .onSizeChanged { totalWidthPx = it.width.toFloat() }
            .dropShadow(
                shape = pillShape,
                shadow = Shadow(
                    radius = 14.dp,
                    offset = androidx.compose.ui.unit.DpOffset(0.dp, 5.dp),
                    color = Color.Black,
                    alpha = if (isDark) .40f else .16f,
                ),
            )
            .clip(pillShape)
            // A hit on the shell belongs to the dock even between tab targets.
            .pointerInput(Unit) {
                awaitPointerEventScope { while (true) awaitPointerEvent() }
            }
            .then(interactiveHighlight?.gestureModifier ?: Modifier)
            .then(dampedDragAnimation.modifier),
    ) {
        // Export only the shell. The moving lens must never sample itself or the icons.
        Spacer(Modifier.matchParentSize().glassMaterial(
            GlassLayer.Dock, backdrop, pillShape,
            if (sampleGlass) androidx.compose.material3.MaterialTheme.colorScheme.surface else surfaceContainer,
            tabContentColor.copy(alpha = .15f), glassStrength,
            exportedBackdrop = shell, lightAngle = { lightAngle.floatValue },
        ))
        Spacer(Modifier.matchParentSize().padding(DockContentInset)
            .dockIndicator(navigationItems.size, dampedDragAnimation, shell, accentColor, isDark, glassStrength))
        if (interactiveHighlight != null) Spacer(Modifier.matchParentSize().then(interactiveHighlight.modifier))
        Row(
            modifier = Modifier.fillMaxWidth().padding(DockContentInset),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            navigationItems.forEachIndexed { index, _ ->
                val selected = index == currentPosition
                Column(
                    modifier = Modifier
                        .selectable(
                            selected = selected,
                            role = Role.Tab,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { select(index) },
                        )
                        .defaultMinSize(minWidth = if (navigationItems.size > 4) 56.dp else 76.dp)
                        .fillMaxHeight()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(1.dp, Alignment.CenterVertically),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    val movingColor by androidx.compose.animation.animateColorAsState(
                        targetValue = if (selected) accentColor else tabContentColor,
                        label = "dockItemColor",
                    )
                    CompositionLocalProvider(LocalContentColor provides movingColor) {
                        tabContent(index, selected)
                    }
                }
            }
        }
    }
}

