package com.huanchengfly.tieba.post.ui.widgets.compose

/** Main-thread only. Removing a prompt can synchronously trigger its detach listener. */
internal class PromptResult(
    private val remove: () -> Unit,
    private val onCancel: (Boolean) -> Unit,
    private val onConfirm: (Boolean) -> Unit,
) {
    private var finished = false

    fun confirm(remember: Boolean) = finish { onConfirm(remember) }
    fun cancel(remember: Boolean) = finish { onCancel(remember) }
    fun dismiss() = finish {}
    fun detached() = finish(removeHost = false) { onCancel(false) }

    private inline fun finish(removeHost: Boolean = true, deliver: () -> Unit) {
        if (finished) return
        finished = true
        if (removeHost) remove()
        deliver()
    }
}
