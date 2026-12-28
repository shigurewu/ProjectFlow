package com.huanchengfly.tieba.post.ui.widgets.compose.dock

/** Continuous slot coordinate, measured from the center of the first icon. */
internal fun dockSlot(x: Float, width: Float, inset: Float, count: Int, ltr: Boolean, current: Int): Float {
    if (count <= 1) return 0f
    val available = width - 2f * inset
    if (available <= 0f || !x.isFinite()) return current.coerceIn(0, count - 1).toFloat()
    val logical = if (ltr) x else width - x
    return ((logical - inset) * count / available - .5f).coerceIn(0f, count - 1f)
}
