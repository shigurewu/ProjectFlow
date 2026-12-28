package com.huanchengfly.tieba.post.ui.widgets.compose

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Icon
import androidx.compose.material.LocalContentColor
import androidx.compose.material.icons.Icons
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.GlassSymbols
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import kotlin.math.roundToInt

/**
 * 下拉刷新指示器：位置完全由 [GlassPullRefreshState.offsetPx] 决定，
 * 不做第二套 offset 动画，松手后与状态共用同一条回弹曲线。
 */
@Composable
fun GlassRefreshIndicator(
    state: GlassPullRefreshState,
    modifier: Modifier = Modifier,
) {
    if (state.offsetPx <= 0f) return
    FlowRefreshMark(state.progress, state.refreshing, modifier.offset {
        IntOffset(0, (state.offsetPx - RefreshDiameter.toPx()).roundToInt())
    })
}

/**
 * 底栏「刷新/回顶」圆圈：列表不在顶部时替换动态图标。
 * 点击时做一次轻微旋转反馈，闲置时不转。
 */
@Composable
fun RefreshCircleIcon(
    spinSignal: Int,
    modifier: Modifier = Modifier,
) {
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val rotation = remember { Animatable(0f) }
    LaunchedEffect(spinSignal) {
        if (spinSignal > 0) {
            rotation.snapTo(0f)
            rotation.animateTo(360f, if (glass) androidx.compose.animation.core.spring(0.86f, 390f)
                else tween(durationMillis = 420, easing = androidx.compose.animation.core.CubicBezierEasing(0.2f, 0f, 0f, 1f)))
            rotation.snapTo(0f)
        }
    }
    // 颜色跟随所在导航栏的内容色：浅色主题为深色描边，深色主题自动转为浅色
    val contentColor = LocalContentColor.current
    Box(
        modifier = modifier
            .size(22.dp)
            .graphicsLayer { rotationZ = rotation.value }
            .clip(CircleShape)
            .background(contentColor.copy(alpha = 0.10f))
            .border(1.dp, contentColor.copy(alpha = 0.55f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (glass) GlassSymbols.refresh() else Icons.Rounded.Refresh,
            contentDescription = "刷新",
            modifier = Modifier.size(14.dp),
            tint = contentColor
        )
    }
}

