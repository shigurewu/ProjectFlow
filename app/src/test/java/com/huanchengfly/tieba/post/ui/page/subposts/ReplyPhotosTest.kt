package com.huanchengfly.tieba.post.ui.page.subposts

import com.huanchengfly.tieba.post.api.models.protos.PbContent
import com.huanchengfly.tieba.post.api.models.protos.SubPostList
import com.huanchengfly.tieba.post.api.models.protos.mediaDimensions
import com.huanchengfly.tieba.post.api.models.protos.replyContent
import com.huanchengfly.tieba.post.ui.common.MemeContentRender
import com.huanchengfly.tieba.post.ui.common.PicContentRender
import com.huanchengfly.tieba.post.ui.common.TextContentRender
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class ReplyPhotosTest {
    private val photo = PicContentRender("small", "large", true, 100, 40, 30, "abc")

    @Test fun twoCdnPhotosSurviveTheWirePreviewWithoutExtraTextRows() {
        val first = PbContent(type = 3, bsize = "560,660", cdnSrc = "https://example.org/a.jpg")
        val second = PbContent(type = 3, bsize = "500,500", cdnSrc = "https://example.org/b.jpg")
        val preview = SubPostList(content = listOf(
            PbContent(text = " : "), first, PbContent(text = " "), second,
        ))
        val decoded = SubPostList.ADAPTER.decode(SubPostList.ADAPTER.encode(preview))
        val photos = decoded.content.replyContent()
        assertEquals(listOf(first, second), photos)
        assertEquals(listOf(560 to 660, 500 to 500), photos.map { it.mediaDimensions() })
    }

    @Test fun replyFormattingKeepsUserTextMentionsAndEmoticons() {
        val parts = listOf(
            PbContent(text = "回复 "), PbContent(type = 4, text = "someone"),
            PbContent(text = " : "), PbContent(type = 2, text = "smile"),
            PbContent(text = "[图片]"), PbContent(type = 3, originSrc = "https://example.org/c.jpg"),
        )
        assertEquals(parts, parts.replyContent())
        assertEquals(parts, (listOf(PbContent(text = " : ")) + parts).replyContent())
    }

    @Test fun secondCdnPhotoOpensAtItsOwnIndexWithoutAnOriginalUrl() {
        val renders = listOf("a", "b").map {
            photo.copy(picUrl = "https://example.org/$it.jpg", originUrl = "", picId = it)
        }
        val second = renders.withReplyPhotos(42L)[1] as PicContentRender
        val gallery = second.photoViewData!!
        assertEquals(1, gallery.index)
        assertEquals(listOf("a", "b"), gallery.picItems.map { it.picId })
        assertEquals("https://example.org/b.jpg", gallery.picItems[gallery.index].originUrl)
        assertEquals(false, gallery.picItems[gallery.index].showOriginBtn)
    }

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
