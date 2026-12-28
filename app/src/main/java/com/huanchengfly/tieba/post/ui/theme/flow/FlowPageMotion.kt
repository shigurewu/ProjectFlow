package com.huanchengfly.tieba.post.ui.theme.flow

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.ui.common.anim.MotionTokens

private val pixelCurve = MotionTokens.EasingEnter
private val glassCurve = CubicBezierEasing(.25f, .1f, .25f, 1f)

internal fun pageFadeIn(glass: Boolean) =
    if (glass) fadeIn(tween(170, delayMillis = 120, easing = glassCurve))
    else fadeIn(tween(165, delayMillis = 120, easing = pixelCurve))

internal fun pageFadeOut(glass: Boolean) =
    if (glass) fadeOut(tween(120, easing = glassCurve))
    else fadeOut(tween(120, easing = pixelCurve))

internal fun mainPageTransform(glass: Boolean, fade: Boolean, forward: Boolean, rtl: Boolean): ContentTransform {
    if (fade) return pageFadeIn(glass) togetherWith pageFadeOut(glass)
    val direction = if (forward != rtl) 1 else -1
    val slide: FiniteAnimationSpec<IntOffset> = if (glass) spring(.94f, 340f)
        else spring(.91f, 410f)
    return slideInHorizontally(slide) { direction * it } togetherWith
        slideOutHorizontally(slide) { -direction * it }
}

internal fun bottomBarEnter(glass: Boolean, floating: Boolean): EnterTransition = when {
    floating && glass -> slideInVertically(spring(.86f, 460f)) { it } + fadeIn(tween(180, easing = glassCurve))
    floating -> slideInVertically(MotionTokens.pixelBar(true)) { it } +
        fadeIn(tween(MotionTokens.DurationControl, easing = pixelCurve))
    glass -> expandVertically(spring(.96f, 470f), expandFrom = androidx.compose.ui.Alignment.Bottom)
    else -> expandVertically(MotionTokens.pixelBar(true), expandFrom = androidx.compose.ui.Alignment.Bottom) +
        fadeIn(tween(MotionTokens.DurationFast, easing = pixelCurve))
}

internal fun bottomBarExit(glass: Boolean, floating: Boolean): ExitTransition = when {
    floating && glass -> slideOutVertically(tween(210, easing = glassCurve)) { it } + fadeOut(tween(180, easing = glassCurve))
    floating -> slideOutVertically(MotionTokens.pixelBar(false)) { it } +
        fadeOut(tween(MotionTokens.DurationExit, easing = pixelCurve))
    glass -> shrinkVertically(tween(210, easing = glassCurve), shrinkTowards = androidx.compose.ui.Alignment.Bottom)
    else -> shrinkVertically(MotionTokens.pixelBar(false), shrinkTowards = androidx.compose.ui.Alignment.Bottom) +
        fadeOut(tween(MotionTokens.DurationExit, easing = pixelCurve))
}

@androidx.compose.runtime.Composable
internal fun dockSpace(visible: Boolean, height: androidx.compose.ui.unit.Dp, glass: Boolean): androidx.compose.ui.unit.Dp =
    animateDpAsState(
        targetValue = if (visible) height else 0.dp,
        animationSpec = when {
            !glass -> MotionTokens.pixelBar(visible)
            visible -> spring(.86f, 460f)
            else -> tween(210, easing = glassCurve)
        },
        label = "dock clearance"
    ).value.coerceIn(0.dp, height)

/** One reversible spring drives the reveal and the content, including gesture seeks. */
internal fun threadTransform() = spring(
    dampingRatio = .82f, stiffness = 225f, visibilityThreshold = .008f,
)

// Return ownership to the real card before the last few pixels of spring settling.
// Content only appears on a fully opaque surface, in either direction.
private const val cardHandoff = .055f
internal fun threadSurfaceAlpha(t: Float) = (t / cardHandoff).coerceIn(0f, 1f)
internal fun threadContentAlpha(t: Float) = ((t - cardHandoff) / .14f).coerceIn(0f, 1f)

internal const val elementArrival = .86f
internal const val inlineHandoff = .98f

// Show secondary rows only once the moving title has cleared the author's name.
// Keep the display list recording at the minimum alpha while its elements are lifted.
internal fun threadBodyAlpha(t: Float) =
    ((t - elementArrival) / (inlineHandoff - elementArrival)).coerceIn(.003f, 1f)

internal fun elementFrame(source: Rect, target: Rect, size: Size, progress: Float): Rect {
    val initial = Rect(source.left * size.width, source.top * size.height,
        source.right * size.width, source.bottom * size.height)
    // Keep the two images registered while the card hands off to the opaque window.
    val t = ((progress - cardHandoff) / (elementArrival - cardHandoff)).coerceIn(0f, 1f)
    return lerp(initial, target, t)
}

internal fun threadFrame(source: Rect, size: Size, progress: Float): Rect {
    val card = Rect(
        source.left * size.width, source.top * size.height,
        source.right * size.width, source.bottom * size.height,
    )
    val window = Rect(0f, 0f, size.width, size.height)
    return lerp(card, window, progress.coerceIn(0f, 1f))
}
