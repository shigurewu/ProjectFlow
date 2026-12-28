@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.huanchengfly.tieba.post.ui.page.photoview

import com.huanchengfly.tieba.post.ui.theme.flow.GlassSymbols
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.ui.theme.flow.FlowSpacing
import com.huanchengfly.tieba.post.ui.widgets.compose.replyGlassSurface
import com.kyant.backdrop.Backdrop

internal class PhotoActions(
    val close: () -> Unit,
    val floor: (() -> Unit)?,
    val meme: () -> Unit,
    val share: () -> Unit,
    val save: () -> Unit,
)

@Composable
internal fun BoxScope.PixelPhotoControls(counter: String?, actions: PhotoActions) {
    val colors = MaterialTheme.colorScheme
    val entry = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        entry.animateTo(1f, tween(260, easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)))
    }
    FilledTonalIconButton(onClick = actions.close, modifier = Modifier.align(Alignment.TopStart)
        .photoSafeArea(WindowInsetsSides.Top).padding(FlowSpacing.medium)) {
        Icon(Icons.Rounded.Close, stringResource(R.string.btn_close))
    }
    Row(Modifier.align(Alignment.BottomCenter).fillMaxWidth()
        .graphicsLayer { translationY = (1f - entry.value) * size.height }
        .background(colors.surfaceContainer).photoSafeArea(WindowInsetsSides.Bottom)
        .padding(horizontal = FlowSpacing.medium)
        .heightIn(min = FlowSpacing.navBar),
        verticalAlignment = Alignment.CenterVertically) {
        actions.floor?.let { floor ->
            IconButton(onClick = floor) {
                Icon(Icons.Rounded.Layers, stringResource(R.string.title_view_floor), tint = colors.onSurface)
            }
        }
        Box(Modifier.weight(1f).padding(horizontal = FlowSpacing.medium)) {
            if (counter != null) Text(counter, style = MaterialTheme.typography.labelLarge,
                color = colors.onSurface, maxLines = 1)
        }
        IconButton(onClick = actions.meme) {
            Icon(Icons.Outlined.EmojiEmotions, stringResource(R.string.title_add_to_meme), tint = colors.onSurface)
        }
        IconButton(onClick = actions.share) {
            Icon(Icons.Rounded.Share, stringResource(R.string.title_share_pic), tint = colors.onSurface)
        }
        FilledIconButton(onClick = actions.save) {
            Icon(Icons.Rounded.Download, stringResource(R.string.title_save_current_pic))
        }
    }
}

@Composable
internal fun BoxScope.GlassPhotoControls(counter: String?, actions: PhotoActions, backdrop: Backdrop?) {
    val entry = remember { Animatable(0f) }
    LaunchedEffect(Unit) { entry.animateTo(1f, spring(0.76f, 370f)) }
    val panel = Modifier.replyGlassSurface(backdrop, CircleShape)
    Box(Modifier.align(Alignment.TopCenter).fillMaxWidth()
        .photoSafeArea(WindowInsetsSides.Top).padding(horizontal = FlowSpacing.gutter, vertical = FlowSpacing.medium)) {
        Box(Modifier.align(Alignment.CenterStart).then(panel)) {
            GlassPhotoButton(Icons.Rounded.Close, R.string.btn_close, actions.close)
        }
        if (counter != null) Text(counter, Modifier.align(Alignment.Center).then(panel)
            .padding(horizontal = 16.dp, vertical = 8.dp), fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
        actions.floor?.let { floor ->
            Box(Modifier.align(Alignment.CenterEnd).then(panel)) {
                GlassPhotoButton(Icons.Outlined.Layers, R.string.title_view_floor, floor)
            }
        }
    }
    Row(Modifier.align(Alignment.BottomCenter).fillMaxWidth().photoSafeArea(WindowInsetsSides.Bottom)
        .padding(start = FlowSpacing.gutter, end = FlowSpacing.gutter, bottom = FlowSpacing.postPadding)
        .graphicsLayer {
            translationY = (1f - entry.value) * 32.dp.toPx()
            alpha = entry.value.coerceIn(0f, 1f)
        }, horizontalArrangement = Arrangement.SpaceBetween) {
        Box(panel) { GlassPhotoButton(GlassSymbols.share(), R.string.title_share_pic, actions.share) }
        Row(panel.padding(horizontal = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            GlassPhotoButton(Icons.Outlined.EmojiEmotions, R.string.title_add_to_meme, actions.meme)
            GlassPhotoButton(GlassSymbols.download(), R.string.title_save_current_pic, actions.save)
        }
    }
}

@Composable
private fun GlassPhotoButton(icon: ImageVector, description: Int, action: () -> Unit) {
    Box(Modifier.size(FlowSpacing.touch).clip(CircleShape).clickable(role = Role.Button, onClick = action),
        contentAlignment = Alignment.Center) {
        Icon(icon, stringResource(description), tint = MaterialTheme.colorScheme.onSurface)
    }
}

// Read live bounds even in immersive mode. Union prevents counting a cutout twice.
@Composable
private fun Modifier.photoSafeArea(edge: WindowInsetsSides): Modifier =
    windowInsetsPadding(
        WindowInsets.navigationBarsIgnoringVisibility
            .union(WindowInsets.statusBarsIgnoringVisibility)
            .union(WindowInsets.displayCutout)
            .only(WindowInsetsSides.Horizontal + edge)
    )

@Composable
internal fun PhotoRetry(retry: () -> Unit) {
    val label = stringResource(R.string.button_retry)
    if (com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign.current ==
        com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign.Glass) {
        Row(Modifier.clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .clickable(role = Role.Button, onClick = retry)
            .heightIn(min = FlowSpacing.touch).padding(horizontal = FlowSpacing.gutter),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(FlowSpacing.medium)) {
            Icon(Icons.Outlined.Refresh, null, tint = MaterialTheme.colorScheme.primary)
            Text(label, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
        }
    } else {
        FilledTonalButton(onClick = retry) {
            Icon(Icons.Rounded.Refresh, null)
            Spacer(Modifier.width(FlowSpacing.medium))
            Text(label)
        }
    }
}
