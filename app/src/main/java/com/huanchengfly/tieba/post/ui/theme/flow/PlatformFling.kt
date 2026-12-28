package com.huanchengfly.tieba.post.ui.theme.flow

import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.animateDecay
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.ScrollScope
import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.runtime.Composable
import kotlin.math.abs

@Composable
internal fun platformFling(): FlingBehavior = when (LocalFlowDesign.current) {
    FlowDesign.Pixel -> ScrollableDefaults.flingBehavior()
    FlowDesign.Glass -> GlassFling
}

private object GlassFling : FlingBehavior {
    private val decay = exponentialDecay<Float>(frictionMultiplier = 0.53f, absVelocityThreshold = 8f)

    override suspend fun ScrollScope.performFling(initialVelocity: Float): Float {
        if (abs(initialVelocity) <= 8f) return initialVelocity
        var previous = 0f
        var remaining = 0f
        AnimationState(initialValue = 0f, initialVelocity = initialVelocity).animateDecay(decay) {
            val delta = value - previous
            previous = value
            if (abs(delta - scrollBy(delta)) > 0.5f) {
                remaining = velocity
                cancelAnimation()
            }
        }
        return remaining
    }
}
