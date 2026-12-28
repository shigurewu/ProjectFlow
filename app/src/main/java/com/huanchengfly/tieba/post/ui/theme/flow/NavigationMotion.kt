package com.huanchengfly.tieba.post.ui.theme.flow

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.ui.unit.IntOffset

internal val LocalPageFade = androidx.compose.runtime.compositionLocalOf { false }

/** Both surfaces run on the host clock, so cancelling back reverses the same pair. */
internal interface NavigationMotion {
    fun push(direction: Int, fromRoot: Boolean): ContentTransform
    fun pop(direction: Int, toRoot: Boolean): ContentTransform
}

internal object GlassNavigationMotion : NavigationMotion {
    fun backgroundOffset(width: Int, direction: Int) = -direction * width / 3
    fun foregroundOffset(width: Int, direction: Int) = direction * width
    private val slide = spring<IntOffset>(dampingRatio = .94f, stiffness = 340f)

    override fun push(direction: Int, fromRoot: Boolean) =
        slideInHorizontally(slide) { foregroundOffset(it, direction) } togetherWith
            (slideOutHorizontally(slide) { backgroundOffset(it, direction) } +
                fadeOut(spring(1f, 340f), targetAlpha = .72f))

    override fun pop(direction: Int, toRoot: Boolean) =
        (slideInHorizontally(slide) { backgroundOffset(it, direction) } +
            fadeIn(spring(1f, 340f), initialAlpha = .72f)) togetherWith
            slideOutHorizontally(slide) { foregroundOffset(it, direction) }
}

internal object PixelNavigationMotion : NavigationMotion {
    private val slide = spring<IntOffset>(dampingRatio = .91f, stiffness = 410f)

    override fun push(direction: Int, fromRoot: Boolean): ContentTransform {
        return slideInHorizontally(slide) { direction * it } togetherWith
            slideOutHorizontally(slide) { -direction * it }
    }

    override fun pop(direction: Int, toRoot: Boolean): ContentTransform {
        return push(-direction, toRoot)
    }
}

internal fun navigationTransform(
    glass: Boolean, fade: Boolean, rtl: Boolean, popping: Boolean, thread: Boolean, root: Boolean
): ContentTransform {
    if (fade) return pageFadeIn(glass) togetherWith pageFadeOut(glass)
    // The thread owns its opaque reveal. Keep the previous page painted behind it.
    if (thread && !glass) {
        return if (popping) fadeIn(threadTransform(), initialAlpha = .84f) togetherWith ExitTransition.None
        else EnterTransition.None togetherWith fadeOut(threadTransform(), targetAlpha = .84f)
    }
    val motion = if (glass) GlassNavigationMotion else PixelNavigationMotion
    val direction = if (rtl) -1 else 1
    return if (popping) motion.pop(direction, root) else motion.push(direction, root)
}
