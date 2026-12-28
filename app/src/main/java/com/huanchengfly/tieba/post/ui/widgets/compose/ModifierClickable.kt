package com.huanchengfly.tieba.post.ui.widgets.compose

import android.os.SystemClock
import androidx.compose.foundation.Indication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.semantics.Role


@Composable
fun Modifier.debounceClickable(
    delayMillis: Long = 500L,
    onClick: () -> Unit,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication?,
    enabled: Boolean = true,
    role: Role? = null,
): Modifier = composed {
    val gate = remember { ClickGate() }
    clickable(
        enabled = enabled,
        role = role,
        interactionSource = interactionSource ?: remember { MutableInteractionSource() },
        indication = indication,
    ) {
        if (gate.accept(SystemClock.uptimeMillis(), delayMillis)) onClick()
    }
}

@Composable
fun Modifier.debounceClickable(
    delayMillis: Long = 500L,
    onClick: () -> Unit,
    enabled: Boolean = true,
    role: Role? = null,
): Modifier = composed {
    val gate = remember { ClickGate() }
    clickable(enabled = enabled, role = role) {
        if (gate.accept(SystemClock.uptimeMillis(), delayMillis)) onClick()
    }
}

// Keep the quiet period independent of composition and wall-clock adjustments.
internal class ClickGate {
    private var previous: Long? = null

    fun accept(now: Long, delay: Long): Boolean {
        val last = previous
        previous = now
        return last == null || now - last >= delay
    }
}
