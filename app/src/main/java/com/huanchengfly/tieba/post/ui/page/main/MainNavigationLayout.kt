package com.huanchengfly.tieba.post.ui.page.main

import com.huanchengfly.tieba.post.ui.common.windowsizeclass.WindowHeightSizeClass
import com.huanchengfly.tieba.post.ui.common.windowsizeclass.WindowSizeClass
import com.huanchengfly.tieba.post.ui.common.windowsizeclass.WindowWidthSizeClass
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign

internal enum class MainNavigationLayout {
    Attached, Floating, Rail, Sidebar;

    val side get() = this == Rail || this == Sidebar

    companion object {
        fun resolve(design: FlowDesign, window: WindowSizeClass, floating: Boolean, pixelFloating: Boolean = false) = when {
            design == FlowDesign.Pixel -> if (pixelFloating) Floating else Attached
            window.widthSizeClass == WindowWidthSizeClass.Expanded -> Sidebar
            window.widthSizeClass == WindowWidthSizeClass.Medium -> Rail
            floating -> Floating
            else -> Attached
        }
    }
}

internal fun centerSidebar(window: WindowSizeClass) =
    window.heightSizeClass != WindowHeightSizeClass.Compact
