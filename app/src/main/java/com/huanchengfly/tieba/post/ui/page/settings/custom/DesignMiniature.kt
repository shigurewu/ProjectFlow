package com.huanchengfly.tieba.post.ui.page.settings.custom

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.material.LocalContentColor
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.huanchengfly.tieba.post.ui.page.main.NavItemIcon
import com.huanchengfly.tieba.post.ui.designsystem.pixel.pixelBarSurface
import com.huanchengfly.tieba.post.ui.designsystem.pixel.pixelBarIndicator
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.kyant.shapes.RoundedRectangle as ContinuousRoundedRectangle

@Composable
internal fun DesignMiniature(glass: Boolean, floating: Boolean) {
    val c = MaterialTheme.colorScheme
    val frame = if (glass) ContinuousRoundedRectangle(14.dp) else RoundedCornerShape(12.dp)
    Box(Modifier.fillMaxWidth().height(132.dp).clip(frame).background(c.surface)) {
        if (glass) GlassSample() else PixelSample()
        CompositionLocalProvider(LocalFlowDesign provides if (glass) FlowDesign.Glass else FlowDesign.Pixel) {
            MiniatureNavigation(glass, glass && floating, Modifier.align(Alignment.BottomCenter))
        }
    }
}

@Composable
private fun PixelSample() {
    val c = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().padding(7.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth().height(22.dp).background(c.surfaceContainerHigh, CircleShape)
            .padding(horizontal = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Search, null, Modifier.size(13.dp), tint = c.onSurfaceVariant)
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.size(12.dp).background(c.primary, CircleShape))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            listOf(c.primary, c.secondaryContainer, c.secondaryContainer).forEach {
                Spacer(Modifier.weight(1f).height(11.dp).background(it, CircleShape))
            }
        }
        Column(Modifier.fillMaxWidth().background(c.surfaceContainer, RoundedCornerShape(9.dp))
            .padding(6.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Spacer(Modifier.fillMaxWidth(.62f).height(5.dp).background(c.onSurface, CircleShape))
            Box(Modifier.fillMaxWidth().height(25.dp).background(c.primaryContainer, RoundedCornerShape(5.dp))) {
                Spacer(Modifier.padding(5.dp).size(8.dp).background(c.onPrimaryContainer, CircleShape))
                Spacer(Modifier.align(Alignment.BottomEnd).fillMaxWidth(.62f).height(14.dp)
                    .background(c.primary, RoundedCornerShape(topStart = 16.dp, bottomEnd = 5.dp)))
            }
        }
    }
}

@Composable
private fun GlassSample() {
    val c = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween) {
            Spacer(Modifier.fillMaxWidth(.49f).height(10.dp).background(c.onSurface, CircleShape))
            Icon(Icons.Rounded.Search, null, Modifier.size(21.dp).background(c.surfaceContainer, CircleShape)
                .border(1.dp, c.outlineVariant, CircleShape).padding(4.dp), tint = c.onSurface)
        }
        Column(Modifier.fillMaxWidth().background(c.surfaceContainer, ContinuousRoundedRectangle(11.dp))) {
            listOf(c.primary, c.tertiary, c.secondary).forEachIndexed { index, tint ->
                Row(Modifier.fillMaxWidth().padding(6.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Spacer(Modifier.size(18.dp).background(tint, ContinuousRoundedRectangle(5.dp)))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Spacer(Modifier.fillMaxWidth(if (index == 1) .78f else .53f).height(4.dp)
                            .background(c.onSurface, CircleShape))
                        Spacer(Modifier.fillMaxWidth(.89f).height(3.dp).background(c.outlineVariant, CircleShape))
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniatureNavigation(glass: Boolean, floating: Boolean, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val indicator = if (glass) null else colors.pixelBarIndicator
    val shell = if (floating) CircleShape else androidx.compose.ui.graphics.RectangleShape
    Row(modifier.fillMaxWidth().clearAndSetSemantics { }
        .padding(if (floating) 6.dp else 0.dp)
        .background(if (glass) colors.surfaceContainer.copy(alpha = if (floating) .68f else 1f) else colors.pixelBarSurface, shell)
        .padding(3.dp)) {
        rememberPreviewTabs().forEachIndexed { index, tab ->
            val selected = index == 0
            val tint = if (selected) indicator?.foreground ?: colors.primary else colors.onSurfaceVariant
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                val fill = if (!selected || (glass && !floating)) {
                    androidx.compose.ui.graphics.Color.Transparent
                } else {
                    indicator?.background ?: colors.primary.copy(alpha = .13f)
                }
                Column(Modifier.size(28.dp, if (glass) 22.dp else 24.dp)
                    .background(fill, if (glass) CircleShape else RoundedCornerShape(7.dp)),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center) {
                    CompositionLocalProvider(LocalContentColor provides tint) {
                        NavItemIcon(tab, selected, 14.dp)
                    }
                    if (!glass) Spacer(Modifier.padding(top = 2.dp).size(10.dp, 2.dp)
                        .background(tint, CircleShape))
                }
            }
        }
    }
}
