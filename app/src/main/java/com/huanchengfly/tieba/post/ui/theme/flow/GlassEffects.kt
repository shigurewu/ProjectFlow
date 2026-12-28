package com.huanchengfly.tieba.post.ui.theme.flow

// Keep the shader probe lazy: older Android releases must never invoke it.
internal inline fun supportsGlassRuntime(api: Int, probe: () -> Boolean): Boolean =
    api >= 33 && probe()

internal enum class GlassRegion(val enabledKey: String, val strengthKey: String) {
    Dock("glass_dock_enabled", "glass_dock_strength"),
    Interface("glass_interface_enabled", "glass_interface_strength")
}

internal data class GlassEffect(val enabled: Boolean, val strength: Float) {
    fun canSample(glass: Boolean, accelerated: Boolean, shader: Boolean) =
        glass && enabled && strength > 0f && accelerated && shader

    companion object {
        fun resolve(enabled: Boolean, strength: Float) =
            GlassEffect(enabled, if (strength.isFinite()) strength.coerceIn(0f, 1f) else 0.6f)
    }
}

internal data class GlassEffects(val dock: GlassEffect, val controls: GlassEffect)
