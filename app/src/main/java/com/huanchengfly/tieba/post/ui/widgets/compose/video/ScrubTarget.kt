package com.huanchengfly.tieba.post.ui.widgets.compose.video

internal fun scrubTarget(start: Long, duration: Long, delta: Float, width: Int, glass: Boolean): Long {
    if (duration <= 0L) return 0L
    val origin = start.coerceIn(0L, duration)
    if (width <= 0 || !delta.isFinite()) return origin
    // Keep long clips controllable. Glass uses a shorter range for fine adjustments.
    val span = minOf(duration, if (glass) 30_000L else 60_000L)
    return (origin + delta.toDouble() / width * span).coerceIn(0.0, duration.toDouble()).toLong()
}
