package com.huanchengfly.tieba.post.ui.page.main

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.ui.common.windowsizeclass.WindowSizeClass
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import org.junit.Assert.*
import org.junit.Test

class MainNavigationLayoutTest {
    private fun window(width: Int, height: Int) =
        WindowSizeClass.calculateFromSize(DpSize(width.dp, height.dp))

    @Test fun pixelAlwaysUsesAttachedBar() {
        for (width in listOf(320, 599, 600, 839, 840, 1280)) for (floating in listOf(false, true)) {
            assertEquals(MainNavigationLayout.Attached,
                MainNavigationLayout.resolve(FlowDesign.Pixel, window(width, 380), floating))
        }
    }

    @Test fun glassRespectsNarrowWindowChoiceAndWidthBoundaries() {
        for (floating in listOf(false, true)) {
            fun resolve(width: Int) = MainNavigationLayout.resolve(FlowDesign.Glass, window(width, 900), floating)
            assertEquals(if (floating) MainNavigationLayout.Floating else MainNavigationLayout.Attached, resolve(599))
            assertEquals(MainNavigationLayout.Rail, resolve(600))
            assertEquals(MainNavigationLayout.Rail, resolve(839))
            assertEquals(MainNavigationLayout.Sidebar, resolve(840))
        }
    }

    @Test fun shortWindowsPlaceItemsAtTop() {
        assertFalse(centerSidebar(window(800, 479)))
        assertTrue(centerSidebar(window(800, 480)))
    }
}
