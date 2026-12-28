package com.huanchengfly.tieba.post.ui.theme.flow

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavController

internal fun Modifier.navigationInput(controller: NavController): Modifier = pointerInput(controller) {
    awaitEachGesture {
        // The host survives a system back with no pointer event. Read the entry only
        // after DOWN, never while waiting for the next gesture on the previous page.
        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        val gesture = NavigationGesture()
        var event = currentEvent
        while (true) {
            val entry = controller.currentBackStackEntry
            gesture.filter(entry?.id, entry?.lifecycle?.currentState, event.changes)
            if (event.changes.none { it.pressed }) break
            event = awaitPointerEvent(PointerEventPass.Initial)
        }
    }
}

/** One instance per pointer stream. Never hand a press across destinations. */
internal class NavigationGesture {
    private enum class Mode { Normal, DragOnly, Cancel }

    private var origin: String? = null
    private var mode: Mode? = null

    fun filter(entryId: String?, state: Lifecycle.State?, changes: List<PointerInputChange>) {
        if (mode == null) origin = entryId
        val next = when {
            mode == Mode.Cancel || entryId == null || entryId != origin -> Mode.Cancel
            state == Lifecycle.State.RESUMED -> mode ?: Mode.Normal
            state == Lifecycle.State.STARTED && mode != Mode.Normal -> Mode.DragOnly
            else -> Mode.Cancel
        }
        mode = next
        when (next) {
            Mode.Normal -> Unit
            Mode.DragOnly -> {
                // Click and long press require an unconsumed DOWN. The list can
                // still take touch slop, MOVE and UP, including fling velocity.
                changes.forEach { if (it.pressed && !it.previousPressed) it.consume() }
            }
            Mode.Cancel -> changes.forEach { it.consume() }
        }
    }
}
