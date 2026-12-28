package com.huanchengfly.tieba.post.ui.page.chat

import com.huanchengfly.tieba.post.models.database.ImMessage
import java.util.TimeZone

internal data class MessageLayout(val joinsPrevious: Boolean, val joinsNext: Boolean, val showTime: Boolean)

internal fun messageLayout(messages: List<ImMessage>, index: Int, zone: TimeZone): MessageLayout {
    val item = messages[index]
    val previous = messages.getOrNull(index - 1)
    val next = messages.getOrNull(index + 1)
    fun day(seconds: Long) = (seconds + zone.getOffset(seconds * 1000L) / 1000L) / 86400L
    fun near(a: ImMessage, b: ImMessage) =
        a.createTime > 0 && b.createTime - a.createTime in 0L..300L &&
            day(a.createTime) == day(b.createTime)
    fun sameSender(a: ImMessage, b: ImMessage) =
        a.isMine == b.isMine && a.fromUid == b.fromUid && a.peerUid == b.peerUid
    val adjacent = previous != null && near(previous, item)
    return MessageLayout(
        previous != null && adjacent && sameSender(previous, item),
        next != null && sameSender(item, next) && near(item, next),
        item.createTime > 0 && !adjacent,
    )
}
