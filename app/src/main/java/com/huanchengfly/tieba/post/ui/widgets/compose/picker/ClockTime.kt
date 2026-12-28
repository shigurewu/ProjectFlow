package com.huanchengfly.tieba.post.ui.widgets.compose.picker

internal data class ClockTime(val hour: Int, val minute: Int) {
    val hour12 get() = (hour + 11) % 12 + 1
    val period get() = hour / 12

    fun format(use24: Boolean): String {
        val h = if (use24) hour else hour12
        val suffix = if (use24) "" else if (period == 0) " AM" else " PM"
        return h.toString().padStart(2, '0') + ":" + minute.toString().padStart(2, '0') + suffix
    }

    companion object {
        fun parse(text: String): ClockTime {
            val parts = text.trim().uppercase().split(':', ' ').filter { it.isNotEmpty() }
            val fallback = ClockTime(9, 0)
            val hour = parts.getOrNull(0)?.toIntOrNull() ?: return fallback
            val minute = parts.getOrNull(1)?.toIntOrNull() ?: return fallback
            if (minute !in 0..59 || parts.size !in 2..3) return fallback
            if (parts.size == 2) return if (hour in 0..23) ClockTime(hour, minute) else fallback
            if (hour !in 1..12) return fallback
            return when (parts[2]) {
                "AM" -> ClockTime(hour % 12, minute)
                "PM" -> ClockTime(hour % 12 + 12, minute)
                else -> fallback
            }
        }
    }
}
