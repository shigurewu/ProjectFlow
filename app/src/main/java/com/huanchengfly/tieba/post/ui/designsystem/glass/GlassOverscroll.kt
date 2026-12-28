package com.huanchengfly.tieba.post.ui.designsystem.glass

import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateTo
import androidx.compose.animation.core.spring
import androidx.compose.foundation.OverscrollEffect
import androidx.compose.foundation.OverscrollFactory
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.unit.Velocity
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sign

internal object GlassOverscroll : OverscrollFactory {
    override fun createOverscrollEffect(): OverscrollEffect = ElasticEdge()
    override fun equals(other: Any?) = this === other
    override fun hashCode() = 31
}

private class ElasticEdge : OverscrollEffect {
    override val node = EdgeNode()
    private var pull by mutableStateOf(Offset.Zero)
    private var rebound: Job? = null
    override val isInProgress get() = pull != Offset.Zero || rebound?.isActive == true

    inner class EdgeNode : Modifier.Node(), DrawModifierNode {
        override fun ContentDrawScope.draw() {
            fun displacement(distance: Float, extent: Float): Float {
                val limit = extent * 0.28f
                return if (limit <= 0f) 0f else limit * distance / (limit / 0.55f + abs(distance))
            }
            if (pull == Offset.Zero) return drawContent()
            clipRect {
                translate(displacement(pull.x, size.width), displacement(pull.y, size.height)) {
                    this@draw.drawContent()
                }
            }
        }

        override fun onDetach() = resetEdge()
    }

    override fun applyToScroll(
        delta: Offset,
        source: NestedScrollSource,
        performScroll: (Offset) -> Offset,
    ): Offset {
        if (source != NestedScrollSource.UserInput || !node.isAttached) return performScroll(delta)
        rebound?.cancel()
        fun retract(distance: Float, step: Float) =
            if (distance * step < 0f) step.sign * minOf(abs(distance), abs(step)) else 0f
        val unwind = Offset(retract(pull.x, delta.x), retract(pull.y, delta.y))
        val available = delta - unwind
        val consumed = performScroll(available)
        val rest = available - consumed
        // Ignore fractional rounding noise from integer-based list layouts.
        val stretch = Offset(
            if (abs(rest.x) > 0.5f) rest.x else 0f,
            if (abs(rest.y) > 0.5f) rest.y else 0f,
        )
        pull += unwind + stretch
        return unwind + consumed + stretch
    }

    override suspend fun applyToFling(velocity: Velocity, performFling: suspend (Velocity) -> Velocity) {
        rebound?.cancel()
        val forward = Velocity(
            if (pull.x == 0f) velocity.x else 0f,
            if (pull.y == 0f) velocity.y else 0f,
        )
        val remaining = velocity - performFling(forward)
        if (!node.isAttached) return
        val kick = Offset(remaining.x, remaining.y) * 0.32f
        if (pull == Offset.Zero && kick.getDistance() < 1f) return
        rebound = node.coroutineScope.launch {
            AnimationState(Offset.VectorConverter, pull, initialVelocityVector = Offset.VectorConverter.convertToVector(kick))
                .animateTo(Offset.Zero, spring(dampingRatio = 0.86f, stiffness = 230f)) {
                    pull = value
                }
            pull = Offset.Zero
        }
    }

    private fun resetEdge() {
        rebound?.cancel()
        rebound = null
        pull = Offset.Zero
    }
}
