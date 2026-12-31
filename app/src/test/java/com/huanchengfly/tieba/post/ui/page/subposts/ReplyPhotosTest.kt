package com.huanchengfly.tieba.post.ui.page.subposts

import com.huanchengfly.tieba.post.ui.common.MemeContentRender
import com.huanchengfly.tieba.post.ui.common.PicContentRender
import com.huanchengfly.tieba.post.ui.common.TextContentRender
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class ReplyPhotosTest {
    private val photo = PicContentRender("small", "large", true, 100, 40, 30, "abc")

    @Test fun mixedMediaUsesReplyLocalIndices() {
        val text = TextContentRender("hello")
        val parts = listOf(text, photo, text, MemeContentRender("meme", 32, 32, 10L), photo)
            .withReplyPhotos(92L)
        assertSame(text, parts[2])
        val photos = parts.filterIsInstance<PicContentRender>()
        assertEquals(listOf(0, 1, 2), photos.map { it.photoViewData!!.index })
        val items = photos[1].photoViewData!!.picItems
        assertEquals(listOf("small", "meme", "small"), items.map { it.url })
        assertEquals("large", items.first().originUrl)
        assertEquals(listOf(92L, 92L, 92L), items.map { it.postId })
    }

    @Test fun missingUrlsDoNotLeaveBlankSlots() {
        val parts = listOf(photo.copy(picUrl = ""), photo.copy(picUrl = "", originUrl = ""),
            photo.copy(originUrl = "")).withReplyPhotos(1)
        val items = (parts.first() as PicContentRender).photoViewData!!.picItems
        assertEquals(2, parts.size)
        assertEquals("large", items.first().url)
        assertEquals("small", items.last().originUrl)
    }
}
