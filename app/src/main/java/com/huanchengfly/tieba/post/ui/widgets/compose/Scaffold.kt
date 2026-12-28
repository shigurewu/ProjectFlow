package com.huanchengfly.tieba.post.ui.widgets.compose

import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import com.huanchengfly.tieba.post.ui.designsystem.glass.GlassLayer
import com.huanchengfly.tieba.post.ui.designsystem.glass.glassMaterial
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.ui.theme.flow.*
import com.huanchengfly.tieba.post.ui.page.main.LocalMainBottomInsets
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material.DismissValue
import androidx.compose.material.DrawerDefaults
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.FabPosition
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Scaffold
import androidx.compose.material.ScaffoldState
import androidx.compose.material.SnackbarHost
import androidx.compose.material.SnackbarHostState
import androidx.compose.material.SwipeToDismiss
import androidx.compose.material.contentColorFor
import androidx.compose.material.rememberDismissState
import androidx.compose.material.rememberScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp

@OptIn(ExperimentalMaterialApi::class)
@Composable
private fun SwipeToDismissSnackbarHost(hostState: SnackbarHostState) {
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val dock = LocalMainBottomInsets.current
    Box(Modifier.fillMaxWidth().padding(bottom = dock).then(if (dock > 0.dp) Modifier else Modifier.navigationBarsPadding()).imePadding(),
        contentAlignment = Alignment.BottomCenter) {
        if (glass) {
            GlassNoticeHost(hostState)
        } else {
            SnackbarHost(hostState = hostState) { data ->
                DismissibleNotice(data) {
                    androidx.compose.material3.Snackbar(
                        modifier = Modifier.padding(FlowSpacing.postPadding),
                        shape = FlowShapes.control,
                        action = data.actionLabel?.let { label ->
                            @Composable {
                                androidx.compose.material3.TextButton(onClick = data::performAction) {
                                    androidx.compose.material3.Text(label, color = androidx.compose.material3.MaterialTheme.colorScheme.inversePrimary)
                                }
                            }
                        },
                    ) { androidx.compose.material3.Text(data.message) }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
private fun DismissibleNotice(data: androidx.compose.material.SnackbarData, content: @Composable () -> Unit) {
    androidx.compose.runtime.key(data) {
        val dismiss = rememberDismissState(confirmStateChange = { value ->
            if (value != DismissValue.Default) data.dismiss()
            true
        })
        SwipeToDismiss(state = dismiss, background = {}) { content() }
    }
}

@Composable
private fun GlassNoticeHost(host: SnackbarHostState) {
    val current = host.currentSnackbarData
    val accessibility = LocalAccessibilityManager.current
    LaunchedEffect(current) {
        val notice = current ?: return@LaunchedEffect
        val timeout = when (notice.duration) {
            androidx.compose.material.SnackbarDuration.Indefinite -> return@LaunchedEffect
            androidx.compose.material.SnackbarDuration.Long -> 10000L
            else -> 4000L
        }
        kotlinx.coroutines.delay(accessibility?.calculateRecommendedTimeoutMillis(
            timeout, containsText = true, containsControls = notice.actionLabel != null
        ) ?: timeout)
        notice.dismiss()
    }
    AnimatedContent(current, contentAlignment = Alignment.BottomCenter, transitionSpec = {
        (slideInVertically(spring(.88f, 440f)) { it } + fadeIn(tween(160))) togetherWith
            (slideOutVertically(tween(170)) { it } + fadeOut(tween(140)))
    }, label = "glassNotice") { notice ->
        if (notice != null) key(notice) {
            val colors = androidx.compose.material3.MaterialTheme.colorScheme
            Box(Modifier.fillMaxWidth().padding(FlowSpacing.postPadding), contentAlignment = Alignment.Center) {
                Row(Modifier.widthIn(max = 480.dp).glassNoticeDrag(notice)
                    .clip(FlowGlassShapes.group)
                    // The host is outside the page capture layer. Avoid sampling itself.
                    .glassMaterial(GlassLayer.Menu, null, FlowGlassShapes.group,
                        colors.surfaceContainerHigh, colors.outlineVariant, 0f)
                    .semantics {
                        liveRegion = LiveRegionMode.Polite
                        dismiss { notice.dismiss(); true }
                    }.heightIn(min = FlowSpacing.touch).padding(horizontal = FlowSpacing.gutter),
                    horizontalArrangement = Arrangement.spacedBy(FlowSpacing.postPadding),
                    verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.material3.Text(notice.message,
                        modifier = Modifier.weight(1f, fill = false).padding(vertical = FlowSpacing.postPadding),
                        color = colors.onSurface, style = androidx.compose.material3.MaterialTheme.typography.bodyMedium)
                    notice.actionLabel?.let { label ->
                        Box(Modifier.widthIn(max = 144.dp).heightIn(min = FlowSpacing.touch)
                            .clickable(role = Role.Button, onClick = notice::performAction),
                            contentAlignment = Alignment.Center) {
                            androidx.compose.material3.Text(label, color = colors.primary,
                                style = androidx.compose.material3.MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Modifier.glassNoticeDrag(notice: androidx.compose.material.SnackbarData): Modifier {
    var offset by remember(notice) { mutableFloatStateOf(0f) }
    var dragging by remember(notice) { mutableStateOf(false) }
    val position by animateFloatAsState(offset,
        animationSpec = if (dragging) androidx.compose.animation.core.snap() else spring(.84f, 480f),
        label = "noticeReturn")
    return pointerInput(notice) {
        val velocity = VelocityTracker()
        detectVerticalDragGestures(
            onDragStart = {
                velocity.resetTracking()
                offset = position
                dragging = true
            },
            onDragCancel = { dragging = false; offset = 0f },
            onDragEnd = {
                dragging = false
                if (offset >= size.height * .4f ||
                    (offset > viewConfiguration.touchSlop && velocity.calculateVelocity().y > 780.dp.toPx())
                ) notice.dismiss() else offset = 0f
            }
        ) { change, delta ->
            change.consume()
            offset = (offset + delta).coerceIn(0f, size.height.toFloat())
            velocity.addPosition(change.uptimeMillis, androidx.compose.ui.geometry.Offset(0f, offset))
        }
    }.graphicsLayer {
        translationY = position
        alpha = 1f - .45f * (position / size.height.coerceAtLeast(1f)).coerceIn(0f, 1f)
    }
}

val LocalSnackbarHostState = compositionLocalOf<SnackbarHostState> { error("no scaffold here!") }

@Composable
fun MyScaffold(
    modifier: Modifier = Modifier,
    scaffoldState: ScaffoldState = rememberScaffoldState(),
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    snackbarHost: @Composable (SnackbarHostState) -> Unit = { SwipeToDismissSnackbarHost(it) },
    floatingActionButton: @Composable () -> Unit = {},
    floatingActionButtonPosition: FabPosition = FabPosition.End,
    isFloatingActionButtonDocked: Boolean = false,
    drawerContent: @Composable (ColumnScope.() -> Unit)? = null,
    drawerGesturesEnabled: Boolean = true,
    drawerShape: Shape = MaterialTheme.shapes.large,
    drawerElevation: Dp = DrawerDefaults.Elevation,
    drawerBackgroundColor: Color = MaterialTheme.colors.surface,
    drawerContentColor: Color = contentColorFor(drawerBackgroundColor),
    drawerScrimColor: Color = DrawerDefaults.scrimColor,
    backgroundColor: Color = MaterialTheme.colors.background,
    contentColor: Color = contentColorFor(backgroundColor),
    content: @Composable (PaddingValues) -> Unit
) {
    CompositionLocalProvider(LocalSnackbarHostState provides scaffoldState.snackbarHostState) {
        Scaffold(
            modifier,
            scaffoldState,
            topBar,
            bottomBar,
            snackbarHost,
            floatingActionButton,
            floatingActionButtonPosition,
            isFloatingActionButtonDocked,
            drawerContent,
            drawerGesturesEnabled,
            drawerShape,
            drawerElevation,
            drawerBackgroundColor,
            drawerContentColor,
            drawerScrimColor,
            backgroundColor,
            contentColor,
            content
        )
    }
}