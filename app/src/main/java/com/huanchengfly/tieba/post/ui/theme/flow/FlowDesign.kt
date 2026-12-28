package com.huanchengfly.tieba.post.ui.theme.flow

internal const val FlowDesignKey = "flow_design"
internal const val RightHandNavigationKey = "right_hand_navigation"
internal const val NavigationHandKey = "navigation_hand"
internal const val PixelFloatingNavigationKey = "pixel_floating_navigation"

// These keys are read-only defaults for installations predating separate style profiles.
internal const val LegacyFontKey = "flow_font_family"
internal const val LegacyLayoutKey = "flow_comfortable_list"
internal const val LegacyFeedbackKey = "flow_interface_feedback"

internal enum class FlowDesign(
    private val prefix: String,
    val fadePagesKey: String,
    val fadeTabsKey: String,
    val hideBarKey: String
) {
    Pixel("pixel", "pixel_fade_pages", "pixel_fade_tabs", "pixel_auto_hide_bottom_bar"),
    Glass("glass", "flow_fade_pages", "flow_fade_tabs", "auto_hide_bottom_bar");

    val fontKey = prefix + "_font_family"
    val layoutKey = prefix + "_comfortable_list"
    val hapticsKey = prefix + "_haptics"
    val feedbackKey = prefix + "_interface_feedback"

    companion object {
        fun fromPreference(value: String) = entries.firstOrNull { it.name == value } ?: Pixel
    }
}
