package com.huanchengfly.tieba.post.ui.widgets.compose

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.PopupPositionProvider
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop

internal class MenuOverlay(val view: android.view.View) {
    var entry by mutableStateOf<Entry?>(null)
    class Entry(
        val anchor: State<IntRect?>,
        val position: PopupPositionProvider,
        val dismiss: () -> Unit,
        val panel: @Composable (Backdrop, Float) -> Unit
    )
}

internal val LocalMenuOverlay = staticCompositionLocalOf<MenuOverlay?> { null }

@Composable
internal fun GlassMenuHost(content: @Composable () -> Unit) {
    val view = LocalView.current
    val overlay = remember(view) { MenuOverlay(view) }
    val strength = glassSamplingStrength()
    val canSample = strength > 0f
    val entry = if (canSample) overlay.entry else null
    val color = androidx.compose.material3.MaterialTheme.colorScheme.surface
    val backdrop = if (entry != null) rememberLayerBackdrop { drawRect(color); drawContent() } else null
    Box(Modifier.fillMaxSize()) {
        val capture = if (backdrop == null) Modifier else Modifier.layerBackdrop(backdrop).clearAndSetSemantics {}
        Box(Modifier.fillMaxSize().then(capture)) {
            CompositionLocalProvider(LocalMenuOverlay provides if (canSample) overlay else null, content = content)
        }
        if (entry != null && backdrop != null) key(entry) {
            BackHandler { entry.dismiss() }
            Box(Modifier.fillMaxSize()) {
                Box(Modifier.matchParentSize().clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null, onClick = entry.dismiss
                ))
                var offset by remember { mutableStateOf(Offset.Zero) }
                Layout(
                    modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)
                        .onGloballyPositioned { offset = it.positionInWindow() },
                    content = { entry.panel(backdrop, strength.coerceIn(0f, 1f)) }
                ) { children, constraints ->
                    val size = IntSize(constraints.maxWidth, constraints.maxHeight)
                    val panel = children.singleOrNull()?.measure(constraints.copy(minWidth = 0, minHeight = 0))
                    layout(size.width, size.height) {
                        val anchor = entry.anchor.value
                        if (panel != null && anchor != null) {
                            val point = entry.position.calculatePosition(
                                anchor.translate(-offset.round()), size, layoutDirection, IntSize(panel.width, panel.height)
                            )
                            panel.place(point.x, point.y)
                        }
                    }
                }
            }
        }
    }
}
