package com.huanchengfly.tieba.post.ui.theme.flow

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.LocalOverscrollFactory
import com.huanchengfly.tieba.post.ui.designsystem.glass.GlassOverscroll
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material.ripple.RippleAlpha
import androidx.compose.ui.graphics.luminance
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.Interaction
import kotlinx.coroutines.flow.mapNotNull
import androidx.compose.animation.core.tween
import androidx.compose.runtime.*
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.node.DrawModifierNode
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@OptIn(androidx.compose.material.ExperimentalMaterialApi::class)
@Composable
internal fun PlatformFeedback(haptics: Boolean, content: @Composable () -> Unit) {
    val enabled = LocalFlowFeedback.current
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    // Long-lived gesture handlers keep the same delegate across profile changes.
    val system = LocalHapticFeedback.current
    val allowHaptics = rememberUpdatedState(haptics)
    val feedback = remember(system) {
        object : HapticFeedback {
            override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
                if (allowHaptics.value) system.performHapticFeedback(hapticFeedbackType)
            }
        }
    }
    val scheme = androidx.compose.material3.MaterialTheme.colorScheme
    val accent = scheme.primary
    val darkSurface = scheme.surface.luminance() < 0.5f
    // Provide these inside both Material themes, so legacy fields and BasicTextField agree.
    val selection = remember(accent, glass, darkSurface) {
        val opacity = when {
            glass && darkSurface -> 0.32f
            glass -> 0.18f
            darkSurface -> 0.28f
            else -> 0.24f
        }
        TextSelectionColors(handleColor = accent, backgroundColor = accent.copy(alpha = opacity))
    }
    val pixelRipple = remember(accent) {
        androidx.compose.material.RippleConfiguration(accent, RippleAlpha(0.10f, 0.10f, 0.10f, 0.10f))
    }
    val indication = when {
        !enabled -> SilentPress
        glass -> GlassPress
        else -> androidx.compose.material3.ripple(color = accent)
    }
    CompositionLocalProvider(
        LocalOverscrollFactory provides if (glass) GlassOverscroll else LocalOverscrollFactory.current,
        LocalHapticFeedback provides feedback,
        LocalIndication provides indication,
        LocalTextSelectionColors provides selection,
        androidx.compose.material.LocalRippleConfiguration provides
            if (enabled && !glass) pixelRipple else null,
        content = content
    )
}

private data object SilentPress : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource) = object : Modifier.Node() {}
}

private data object GlassPress : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource) = PressNode(interactionSource)
}

internal enum class GlassPressPhase { Down, Release, Cancel }

internal class GlassPressTracker {
    private val active = mutableSetOf<PressInteraction.Press>()

    fun update(event: Interaction): GlassPressPhase? = when (event) {
        is PressInteraction.Press ->
            if (active.add(event) && active.size == 1) GlassPressPhase.Down else null
        is PressInteraction.Release ->
            if (active.remove(event.press) && active.isEmpty()) GlassPressPhase.Release else null
        is PressInteraction.Cancel ->
            if (active.remove(event.press) && active.isEmpty()) GlassPressPhase.Cancel else null
        else -> null
    }
}

private class PressNode(private val source: InteractionSource) : Modifier.Node(), DrawModifierNode {
    private val compression = Animatable(0f)
    override fun onAttach() {
        coroutineScope.launch {
            compression.snapTo(0f)
            val tracker = GlassPressTracker()
            source.interactions.mapNotNull(tracker::update).collectLatest { phase ->
                when (phase) {
                    GlassPressPhase.Down -> compression.animateTo(1f, spring(1f, 950f))
                    GlassPressPhase.Cancel -> compression.animateTo(0f, spring(1f, 950f))
                    GlassPressPhase.Release -> {
                        // Scrollable parents can deliver both tap events in one frame.
                        if (compression.value < .42f) compression.animateTo(.42f, tween(44))
                        compression.animateTo(0f, spring(.78f, 520f))
                    }
                }
            }
        }
    }
    override fun ContentDrawScope.draw() {
        val amount = minOf(0.045f, 3f * density / size.maxDimension.coerceAtLeast(1f))
        scale(1f - amount * compression.value) {
            this@draw.drawContent()
            if (compression.value > 0f) drawRect(
                androidx.compose.ui.graphics.Color.White,
                alpha = .09f * compression.value.coerceIn(0f, 1f)
            )
        }
    }
}
