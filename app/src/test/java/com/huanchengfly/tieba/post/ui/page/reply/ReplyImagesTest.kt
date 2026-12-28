package com.huanchengfly.tieba.post.ui.page.reply

import org.junit.Assert.assertEquals
import org.junit.Test

class ReplyImagesTest {
    @Test fun removeOnlyRequestedCopy() {
        assertEquals(listOf("a","b"), removeReplyImage(listOf("a","b","a"), 2))
    }
    @Test fun ignoreInvalidIndices() {
        val list = listOf("a")
        assertEquals(list, removeReplyImage(list, 1))
        assertEquals(list, removeReplyImage(list, -1))
    }
    @Test fun limitNewSelectionAndPreserveOrder() {
        val initial = List(8) { it.toString() }
        val full = appendReplyImages(initial, listOf("x", "y"))
        assertEquals(initial + "x", full)
        assertEquals(full, appendReplyImages(full, listOf("z")))
    }
}
