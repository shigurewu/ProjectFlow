package com.huanchengfly.tieba.post.ui.page.chat

import com.huanchengfly.tieba.post.im.visibleImMessages
import com.huanchengfly.tieba.post.models.database.ImMessage
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList

internal const val CHAT_PAGE_SIZE = 30
private val timelineOrder = compareBy<ImMessage> { it.createTime }.thenBy { it.msgId }

/** Chronological window. The cursor is the oldest raw row, including hidden legacy duplicates. */
internal data class ChatTimeline(
    val messages: PersistentList<ImMessage> = persistentListOf(),
    val oldest: ImMessage? = null,
    val hasOlder: Boolean = false,
) {
    /** Room reads newest-first, with one extra row to detect another page. */
    fun prepend(page: List<ImMessage>): ChatTimeline {
        val rows = page.take(CHAT_PAGE_SIZE)
        if (rows.isEmpty()) return copy(hasOlder = false)
        // Older pages use a strict composite cursor. Only imported history can duplicate
        // an ID under a different protocol, so skip scanning prior live-only pages.
        val merged = messages.addAll(0, rows.asReversed())
        val visible = if (rows.any { it.msgId < 0 }) visibleImMessages(merged).toPersistentList() else merged
        return ChatTimeline(visible, rows.last(), page.size > CHAT_PAGE_SIZE)
    }

    /** Room row ids advance even on backfills. Do not materialize unloaded history on import. */
    fun inserted(rows: List<ImMessage>): ChatTimeline {
        if (rows.isEmpty()) return this
        val first = oldest ?: return ChatTimeline().prepend(rows.sortedWith(timelineOrder).asReversed())
        val last = messages.lastOrNull()
        if (last != null && last.msgId > 0 && rows.first().msgId > 0 &&
            timelineOrder.compare(last, rows.first()) < 0 &&
            rows.indices.all { it == 0 || (rows[it].msgId > 0 && timelineOrder.compare(rows[it - 1], rows[it]) < 0) }) {
            return copy(messages = messages.addAll(rows))
        }
        val inWindow = rows.filter { timelineOrder.compare(it, first) >= 0 }
        val more = hasOlder || inWindow.size < rows.size
        if (inWindow.isEmpty()) return copy(hasOlder = more)
        // Late pages, a concurrent local prepend and imported history can overlap.
        val merged = (messages + inWindow).distinctBy { it.msgId }.sortedWith(timelineOrder)
        return copy(messages = visibleImMessages(merged).toPersistentList(), hasOlder = more)
    }
}

internal fun visibleIncomingId(visible: List<ImMessage>): Long? =
    visible.asSequence().filter { !it.isMine && it.msgId > 0 }.maxOfOrNull { it.msgId }
