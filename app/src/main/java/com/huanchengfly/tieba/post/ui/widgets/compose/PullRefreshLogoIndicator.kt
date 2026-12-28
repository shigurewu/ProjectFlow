package com.huanchengfly.tieba.post.ui.widgets.compose


import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.PullRefreshState
import androidx.compose.material.pullrefresh.pullRefreshIndicatorTransform
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalDensity
import kotlin.math.roundToInt
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign

internal val RefreshDiameter = 40.dp

// The spinner and the list always use the same displacement. Clip the
// revealed strip so that a partial pull cannot paint over the first row.
@Composable
private fun GlassRefreshViewport(
    modifier: Modifier,
    offsetPx: () -> Float,
    progress: () -> Float,
    refreshing: Boolean,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(modifier.clipToBounds()) {
        Box(Modifier.offset { IntOffset(0, offsetPx().roundToInt()) }, content = content)
        if (offsetPx() > 0f) {
            Box(Modifier.align(Alignment.TopCenter).clipToBounds().height(
                with(LocalDensity.current) { offsetPx().toDp() }
            ), contentAlignment = Alignment.Center) {
                FlowRefreshMark(progress(), refreshing, Modifier.requiredSize(RefreshDiameter))
            }
        }
    }
}

@Composable
internal fun ExploreRefreshBox(
    state: GlassPullRefreshState,
    content: @Composable BoxScope.() -> Unit,
) {
    val modifier = Modifier.glassPullRefresh(state)
    if (LocalFlowDesign.current == FlowDesign.Glass) {
        GlassRefreshViewport(modifier, { state.offsetPx.coerceAtLeast(0f) },
            { state.progress }, state.refreshing, content)
    } else {
        Box(modifier) {
            content()
            GlassRefreshIndicator(state, Modifier.align(Alignment.TopCenter))
        }
    }
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
internal fun FlowRefreshBox(
    state: PullRefreshState,
    refreshing: Boolean,
    modifier: Modifier,
    showIndicator: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    if (LocalFlowDesign.current != FlowDesign.Glass) {
        Box(modifier) {
            content()
            if (showIndicator) PullRefreshLogoIndicator(refreshing, state, Modifier.align(Alignment.TopCenter))
        }
        return
    }
    var pulled by remember(state) { mutableStateOf(false) }
    val progress = if (showIndicator) state.progress else 0f
    SideEffect {
        if (progress > 0f) pulled = true
        else if (!refreshing) pulled = false
    }
    val active = showIndicator && refreshing && pulled
    val target = when {
        active -> 52f
        progress <= 1f -> 72f * progress
        else -> 72f + 48f * (1f - 1f / progress)
    }
    val reveal = animateFloatAsState(target,
        animationSpec = if (!active && progress > 0f) snap() else spring(.9f, 440f),
        label = "glassPullDistance")
    val density = LocalDensity.current.density
    GlassRefreshViewport(modifier, { reveal.value.coerceAtLeast(0f) * density },
        { (reveal.value / 72f).coerceIn(0f, 1f) }, active, content)
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun PullRefreshLogoIndicator(
    refreshing: Boolean,
    state: PullRefreshState,
    modifier: Modifier = Modifier,
    backgroundColor: Color = androidx.compose.material3.MaterialTheme.colorScheme.secondaryContainer,
    contentColor: Color = ExtendedTheme.colors.primary,
) {
    // Ignore initial loads. Material owns translation, overshoot and settling.
    var pulled by remember(state) { mutableStateOf(false) }
    val progress = state.progress
    SideEffect {
        if (progress > 0f) pulled = true
        else if (!refreshing) pulled = false
    }
    if (progress <= 0f && !(refreshing && pulled)) return
    FlowRefreshMark(progress, refreshing, modifier.pullRefreshIndicatorTransform(state, false),
        backgroundColor, contentColor)
}

@Composable
internal fun FlowRefreshMark(
    progress: Float,
    refreshing: Boolean,
    modifier: Modifier = Modifier,
    background: Color = androidx.compose.material3.MaterialTheme.colorScheme.secondaryContainer,
    foreground: Color = ExtendedTheme.colors.primary,
) {
    val fraction = if (refreshing) 1f else progress.coerceIn(0f, 1f)
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val surface = if (glass) Color.Transparent else background
    Box(modifier.size(RefreshDiameter).graphicsLayer {
        alpha = (fraction * 3f).coerceAtMost(1f)
        scaleX = .7f + .3f * fraction
        scaleY = scaleX
    }.background(surface, CircleShape), contentAlignment = Alignment.Center) {
        if (glass) {
            GlassPullSpinner(fraction, refreshing)
        } else if (refreshing) {
            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = foreground, strokeWidth = 3.dp)
        } else {
            CircularProgressIndicator(progress = { fraction }, modifier = Modifier.size(24.dp),
                color = foreground, strokeWidth = 3.dp, trackColor = Color.Transparent)
        }
    }
}

@Composable
private fun GlassPullSpinner(fraction: Float, refreshing: Boolean) {
    val tint = ExtendedTheme.colors.text
    val phase = if (refreshing) rememberInfiniteTransition(label = "refresh").animateFloat(
        0f, 8f, infiniteRepeatable(tween(800, easing = LinearEasing)), label = "spokes"
    ) else null
    val semantics = if (refreshing) Modifier.progressSemantics() else Modifier.progressSemantics(fraction)
    Canvas(semantics.size(22.dp)) {
        val head = phase?.value?.toInt() ?: 0
        repeat(8) { i ->
            val opacity = if (refreshing) .22f + .1f * ((i - head + 8) % 8)
                else .12f + .8f * (fraction * 8 - i).coerceIn(0f, 1f)
            rotate(i * 45f) {
                drawLine(tint, Offset(center.x, size.height * .08f), Offset(center.x, size.height * .25f),
                    strokeWidth = size.width * .115f, cap = StrokeCap.Round, alpha = opacity)
            }
        }
    }
}
