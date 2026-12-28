package com.huanchengfly.tieba.post.ui.page.main

import com.huanchengfly.tieba.post.ui.theme.flow.GlassSymbols

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.*
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.LocalContentColor
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.ui.theme.flow.*
import com.huanchengfly.tieba.post.ui.widgets.compose.AccountNavIcon

@Composable
internal fun GlassSidebar(
    currentPosition: Int,
    onSelect: (Int) -> Unit,
    navigationItems: List<NavigationItem>,
    centered: Boolean,
    wide: Boolean,
) {
    val colors = MaterialTheme.colorScheme
    BoxWithConstraints(Modifier.fillMaxHeight()
        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Start + WindowInsetsSides.Vertical))
        .width(if (wide) 192.dp else 88.dp)
        .padding(horizontal = FlowSpacing.medium, vertical = FlowSpacing.postPadding)
        .clip(FlowGlassShapes.panel).background(colors.surfaceContainer)) {
        Column(Modifier.fillMaxWidth()
            .verticalScroll(rememberScrollState(), flingBehavior = platformFling())
            .heightIn(min = maxHeight)
            .padding(FlowSpacing.small),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(FlowSpacing.toolbar), contentAlignment = Alignment.Center) {
                AccountNavIcon(spacer = false, size = FlowSpacing.touch)
            }
            if (centered) Spacer(Modifier.weight(1f))
            GlassSidebarItems(currentPosition, onSelect, navigationItems,
                wide, revealSelection = true, viewportHeight = this@BoxWithConstraints.maxHeight)
            if (centered) Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
internal fun GlassSidebarItems(
    currentPosition: Int,
    onSelect: (Int) -> Unit,
    navigationItems: List<NavigationItem>,
    wide: Boolean,
    revealSelection: Boolean = false,
    viewportHeight: androidx.compose.ui.unit.Dp = 0.dp,
) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().selectableGroup(), verticalArrangement = Arrangement.spacedBy(FlowSpacing.small)) {
        navigationItems.forEachIndexed { index, item ->
            key(item.id) {
                val active = index == currentPosition
                val requester = remember { BringIntoViewRequester() }
                if (active && revealSelection) {
                    LaunchedEffect(requester, wide, navigationItems.size, viewportHeight) {
                        withFrameNanos { }
                        requester.bringIntoView()
                    }
                }
                val background by animateColorAsState(
                    if (active) colors.primary.copy(alpha = .15f) else Color.Transparent,
                    spring(.9f, 480f), label = "sidebar selection")
                val tint = if (active) colors.primary else colors.onSurface
                val label = item.title(active)
                val button = Modifier.fillMaxWidth().bringIntoViewRequester(requester).clip(FlowGlassShapes.item)
                    .background(background).selectable(active, role = Role.Tab) {
                        onSelect(index)
                    }.heightIn(min = FlowSpacing.touch)
                val symbol: @Composable () -> Unit = {
                    CompositionLocalProvider(LocalContentColor provides tint,
                        androidx.compose.material3.LocalContentColor provides tint) {
                        NavItemIcon(item, active, 24.dp)
                    }
                }
                if (wide) {
                    Row(button.padding(FlowSpacing.postPadding), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(FlowSpacing.medium)) {
                        symbol()
                        Text(label, Modifier.weight(1f), color = tint, style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal)
                        NavigationBadge(item.unreadCount)
                    }
                } else {
                    Column(button.padding(vertical = FlowSpacing.medium), horizontalAlignment = Alignment.CenterHorizontally) {
                        BadgedBox(badge = { NavigationBadge(item.unreadCount) }) { symbol() }
                        Text(label, color = tint, style = MaterialTheme.typography.labelMedium,
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

@Composable
internal fun PostLauncher(glass: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val label = stringResource(R.string.btn_post)
    val colors = MaterialTheme.colorScheme
    if (glass) {
        Box(modifier.size(FlowSpacing.toolbar).clip(CircleShape).background(colors.primary)
            .border(1.dp, colors.outlineVariant, CircleShape)
            .clickable(role = Role.Button, onClick = onClick), contentAlignment = Alignment.Center) {
            Icon(GlassSymbols.compose(), label, tint = colors.onPrimary)
        }
    } else {
        PixelShortcut(Icons.Rounded.Add, label, onClick, modifier)
    }
}

@Composable
internal fun PixelShortcut(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FloatingActionButton(
        onClick = onClick,
        modifier = modifier,
        shape = FlowShapes.item,
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp)
    ) {
        Icon(icon, label)
    }
}
