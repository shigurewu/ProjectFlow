package com.huanchengfly.tieba.post.ui.widgets.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.ProvideTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign

@Composable
internal fun PlatformNavigationBar(
    title: @Composable () -> Unit,
    leading: (@Composable () -> Unit)?,
    actions: @Composable RowScope.() -> Unit,
    background: Color,
    foreground: Color,
    centerPixelTitle: Boolean = false,
) {
    ProvideContentColor(color = foreground) {
        when (LocalFlowDesign.current) {
            FlowDesign.Pixel -> PixelNavigationBar(title, leading, actions, background, foreground, centerPixelTitle)
            FlowDesign.Glass -> GlassNavigationBar(title, leading, actions, background)
        }
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun PixelNavigationBar(
    title: @Composable () -> Unit,
    leading: (@Composable () -> Unit)?,
    actions: @Composable RowScope.() -> Unit,
    background: Color,
    foreground: Color,
    centerTitle: Boolean,
) {
    if (centerTitle) {
        androidx.compose.material3.CenterAlignedTopAppBar(
            title = { ProvideTextStyle(MaterialTheme.typography.titleLarge, title) },
            navigationIcon = { leading?.invoke() },
            actions = actions,
            windowInsets = WindowInsets(0, 0, 0, 0),
            colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
                containerColor = background, titleContentColor = foreground,
                navigationIconContentColor = foreground, actionIconContentColor = foreground,
            ),
        )
        return
    }
    androidx.compose.material3.TopAppBar(
        title = { ProvideTextStyle(MaterialTheme.typography.titleLarge, title) },
        navigationIcon = { leading?.invoke() },
        actions = actions,
        windowInsets = WindowInsets(0, 0, 0, 0),
        colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
            containerColor = background, titleContentColor = foreground,
            navigationIconContentColor = foreground, actionIconContentColor = foreground
        )
    )
}

@Composable
private fun GlassNavigationBar(
    title: @Composable () -> Unit,
    leading: (@Composable () -> Unit)?,
    actions: @Composable RowScope.() -> Unit,
    background: Color,
) {
    val palette = MaterialTheme.colorScheme
    val capsule = Modifier
        .background(palette.surfaceContainerHigh.copy(alpha = 0.84f), CircleShape)
        .border(0.75.dp, Brush.verticalGradient(listOf(
            Color.White.copy(alpha = 0.32f), palette.outlineVariant.copy(alpha = 0.32f)
        )), CircleShape)
    Layout(
        modifier = Modifier.fillMaxWidth().background(background).padding(horizontal = 12.dp, vertical = 4.dp),
        content = {
            Box(capsule, contentAlignment = Alignment.Center) { leading?.invoke() }
            Row(capsule, verticalAlignment = Alignment.CenterVertically, content = actions)
            Box(contentAlignment = Alignment.Center) {
                ProvideTextStyle(MaterialTheme.typography.titleMedium.copy(
                    fontSize = 17.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold
                ), title)
            }
        }
    ) { nodes, constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val width = constraints.maxWidth
        val start = nodes[0].measure(loose)
        val end = nodes[1].measure(loose.copy(maxWidth = (width - start.width).coerceAtLeast(0)))
        val gap = 6.dp.roundToPx()
        val available = (width - start.width - end.width - 2 * gap).coerceAtLeast(0)
        val label = nodes[2].measure(loose.copy(maxWidth = available))
        val height = maxOf(48.dp.roundToPx(), start.height, end.height, label.height)
            .coerceIn(constraints.minHeight, constraints.maxHeight)
        layout(width, height) {
            start.placeRelative(0, (height - start.height) / 2)
            end.placeRelative(width - end.width, (height - end.height) / 2)
            val left = start.width + gap
            val right = maxOf(left, width - end.width - gap - label.width)
            label.placeRelative(((width - label.width) / 2).coerceIn(left, right), (height - label.height) / 2)
        }
    }
}
