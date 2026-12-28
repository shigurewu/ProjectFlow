package com.huanchengfly.tieba.post.ui.widgets.compose

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalView
import com.huanchengfly.tieba.post.ui.common.theme.compose.currentGlassEffects
import com.huanchengfly.tieba.post.ui.designsystem.glass.GlassLayer
import com.huanchengfly.tieba.post.ui.designsystem.glass.glassMaterial
import com.huanchengfly.tieba.post.ui.designsystem.glass.supportsGlassSampling
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign
import com.kyant.backdrop.Backdrop

@Composable
internal fun glassSamplingStrength(dock: Boolean = false, preview: Float? = null): Float {
    val effects = currentGlassEffects
    val stored = if (dock) effects.dock else effects.controls
    val effect = if (preview == null) stored else stored.copy(strength = preview.coerceIn(0f, 1f))
    return if (effect.canSample(
            LocalFlowDesign.current == FlowDesign.Glass,
            LocalView.current.isHardwareAccelerated,
            supportsGlassSampling()
        )) effect.strength else 0f
}

@Composable
internal fun Modifier.replyGlassSurface(backdrop: Backdrop?, shape: Shape): Modifier {
    val colors = MaterialTheme.colorScheme
    val intensity = if (backdrop == null) 0f else glassSamplingStrength()
    return glassMaterial(GlassLayer.Controls, backdrop, shape, colors.surface, colors.outlineVariant, intensity)
        .clip(shape)
}
