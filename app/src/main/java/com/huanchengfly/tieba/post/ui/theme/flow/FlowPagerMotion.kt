package com.huanchengfly.tieba.post.ui.theme.flow

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.gestures.TargetedFlingBehavior
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.datastore.preferences.core.booleanPreferencesKey
import com.huanchengfly.tieba.post.collectPreferenceAsState
import com.huanchengfly.tieba.post.dataStore
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.NonCancellable
import androidx.compose.foundation.MutatorMutex
import kotlinx.coroutines.withContext

private val PixelTabCurve = CubicBezierEasing(0.2f, 0f, 0f, 1f)
private val GlassTabCurve = CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f)

@Composable
internal fun platformPagerFling(state: PagerState): TargetedFlingBehavior {
    if (LocalFlowDesign.current == FlowDesign.Pixel) return PagerDefaults.flingBehavior(state)
    val decay = remember { exponentialDecay<Float>(frictionMultiplier = 0.53f, absVelocityThreshold = 8f) }
    val snap = remember { spring<Float>(dampingRatio = 0.9f, stiffness = 420f) }
    return PagerDefaults.flingBehavior(
        state = state,
        decayAnimationSpec = decay,
        snapAnimationSpec = snap,
        snapPositionalThreshold = 0.38f,
    )
}

internal class FlowPagerMotion(private val fade: Boolean, private val glass: Boolean) {
    private val opacity = Animatable(1f)
    private val switch = MutatorMutex()
    val isSwitching: Boolean get() = opacity.isRunning || opacity.value < 1f
    val alpha: Float get() = opacity.value

    suspend fun select(pager: PagerState, page: Int) {
        if (page !in 0 until pager.pageCount) return
        if (!fade) {
            if (glass) pager.animateScrollToPage(page, animationSpec = spring(0.88f, 440f))
            else pager.animateScrollToPage(page, animationSpec = tween(320, easing = PixelTabCurve))
            return
        }
        switch.mutate {
            try {
                if (page != pager.currentPage) {
                    opacity.animateTo(0f, tween(if (glass) 120 else 90, easing = if (glass) GlassTabCurve else PixelTabCurve))
                    if (page !in 0 until pager.pageCount || pager.isScrollInProgress) return@mutate
                    pager.scrollToPage(page)
                }
                opacity.animateTo(1f, tween(if (glass) 190 else 160, easing = if (glass) GlassTabCurve else PixelTabCurve))
            } finally {
                withContext(NonCancellable) { opacity.snapTo(1f) }
            }
        }
    }
}

@Composable
internal fun rememberFlowPagerMotion(): FlowPagerMotion {
    val store = LocalContext.current.dataStore
    val glassFade by store.collectPreferenceAsState(booleanPreferencesKey(FlowDesign.Glass.fadeTabsKey), false)
    val pixelFade by store.collectPreferenceAsState(booleanPreferencesKey(FlowDesign.Pixel.fadeTabsKey), false)
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val fade = if (glass) glassFade else pixelFade
    return remember(fade, glass) { FlowPagerMotion(fade, glass) }
}
