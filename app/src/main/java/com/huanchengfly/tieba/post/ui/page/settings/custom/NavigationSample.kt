package com.huanchengfly.tieba.post.ui.page.settings.custom

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.res.stringResource
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.arch.BaseComposeActivity.Companion.LocalWindowSizeClass
import com.huanchengfly.tieba.post.ui.page.main.GlassSidebarItems
import com.huanchengfly.tieba.post.ui.page.main.MainNavigationLayout
import com.huanchengfly.tieba.post.ui.page.main.NavigationItem
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.FlowGlassShapes
import kotlinx.collections.immutable.ImmutableList
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.booleanPreferencesKey
import com.huanchengfly.tieba.post.collectPreferenceAsState
import com.huanchengfly.tieba.post.dataStore
import com.huanchengfly.tieba.post.ui.page.main.BottomNavigation
import com.huanchengfly.tieba.post.ui.page.main.MainTabs
import com.huanchengfly.tieba.post.ui.widgets.compose.FloatingDock
import com.huanchengfly.tieba.post.ui.widgets.compose.DockBottomMargin
import com.huanchengfly.tieba.post.ui.widgets.compose.glassSamplingStrength
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop

@Composable
internal fun rememberPreviewTabs(): ImmutableList<NavigationItem> {
    val hidden by LocalContext.current.dataStore.collectPreferenceAsState(booleanPreferencesKey("hideExplore"), false)
    return remember(hidden) {
        MainTabs.items(hidden)
    }
}

@Composable
internal fun NavigationSample(floating: Boolean, draftStrength: Float?, navigationHand: String) {
    val tabs = rememberPreviewTabs()
    var selected by remember { mutableStateOf(tabs.first().id) }
    val position = tabs.indexOfFirst { it.id == selected }.coerceAtLeast(0)
    val select: (Int) -> Unit = { selected = tabs[it].id }
    val design = LocalFlowDesign.current
    val layout = MainNavigationLayout.resolve(design, LocalWindowSizeClass.current, floating, pixelFloating = floating && design == FlowDesign.Pixel)
    if (layout.side) {
        val wide = layout == MainNavigationLayout.Sidebar
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.width(if (wide) 176.dp else 76.dp)
                .clip(FlowGlassShapes.group).background(MaterialTheme.colorScheme.surfaceContainer)
                .padding(4.dp)) {
                GlassSidebarItems(position, select, tabs, wide)
            }
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.flow_navigation_compact_hint),
                    Modifier.padding(horizontal = 16.dp), style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                BottomBarSample(floating, draftStrength, position, select, tabs, navigationHand)
            }
        }
    } else {
        BottomBarSample(layout == MainNavigationLayout.Floating, draftStrength, position, select, tabs, navigationHand)
    }
}

@Composable
private fun BottomBarSample(
    floating: Boolean,
    draftStrength: Float?,
    position: Int,
    select: (Int) -> Unit,
    tabs: ImmutableList<NavigationItem>,
    navigationHand: String,
) {
    val colors = MaterialTheme.colorScheme
    Box(
        Modifier.padding(horizontal = 16.dp, vertical = 8.dp).fillMaxWidth()
            .clip(MaterialTheme.shapes.large).consumeWindowInsets(WindowInsets.navigationBars),
        contentAlignment = when (navigationHand) {
            "left" -> Alignment.BottomStart
            "right" -> Alignment.BottomEnd
            else -> Alignment.BottomCenter
        },
    ) {
        if (!floating) {
            BottomNavigation(position, select, tabs, navigationHand = navigationHand)
        } else {
            val strength = glassSamplingStrength(dock = true, preview = draftStrength)
            val backdrop = if (strength > 0f) rememberLayerBackdrop() else null
            Row(Modifier.fillMaxWidth().height(94.dp)
                .then(if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier)
                .background(colors.surfaceContainerHigh).padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(colors.primaryContainer, colors.tertiaryContainer, colors.secondaryContainer).forEach {
                    Spacer(Modifier.weight(1f).fillMaxHeight().background(it, MaterialTheme.shapes.medium))
                }
            }
            if (LocalFlowDesign.current == FlowDesign.Pixel) {
                Box(Modifier.padding(bottom = DockBottomMargin)) {
                    com.huanchengfly.tieba.post.ui.page.main.PixelFloatingBottomBar(position, tabs, navigationHand, select)
                }
            } else FloatingDock(position, select, tabs, backdrop,
                modifier = Modifier.padding(bottom = DockBottomMargin), glassStrength = strength, navigationHand = navigationHand)
        }
    }
}
