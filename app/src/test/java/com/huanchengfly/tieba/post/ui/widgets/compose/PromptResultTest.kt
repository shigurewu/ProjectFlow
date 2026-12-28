package com.huanchengfly.tieba.post.ui.widgets.compose

import org.junit.Assert.assertEquals
import org.junit.Test

class PromptResultTest {
    private val events = mutableListOf<String>()
    private val result: PromptResult = PromptResult(
        { events += "remove"; detach() },
        { events += "cancel:$it" },
        { events += "confirm:$it" }
    )
    private fun detach() = result.detached()

    @Test fun confirmSurvivesSynchronousDetachAndDoubleTap() {
        result.confirm(true)
        result.confirm(false)
        result.cancel(false)
        assertEquals(listOf("remove", "confirm:true"), events)
    }

    @Test fun explicitDenialPreservesChoice() {
        result.cancel(true)
        result.confirm(true)
        assertEquals(listOf("remove", "cancel:true"), events)
    }

    @Test fun hostLossCannotPersistOrGrantPermission() {
        result.detached()
        result.detached()
        result.confirm(true)
        assertEquals(listOf("cancel:false"), events)
    }

    @Test fun programmaticDismissIsSilent() {
        result.dismiss()
        result.cancel(false)
        assertEquals(listOf("remove"), events)
    }
}
