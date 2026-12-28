package com.huanchengfly.tieba.post.ui.page.thread

internal fun pollFraction(votes: Long, total: Long): Float =
    if (total <= 0L) 0f else votes.coerceIn(0L, total).toFloat() / total
