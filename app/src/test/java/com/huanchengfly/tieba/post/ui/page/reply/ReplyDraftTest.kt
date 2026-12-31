package com.huanchengfly.tieba.post.ui.page.reply

import com.huanchengfly.tieba.post.api.models.PicInfo
import com.huanchengfly.tieba.post.api.models.PicInfoItem
import com.huanchengfly.tieba.post.api.models.UploadPictureResultBean
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReplyDraftTest {
    private val target = ReplyArgs(
        forumId = 1, forumName = "测试", threadId = 2, postId = 3, subPostId = 4,
        replyUserId = 5, replyUserName = "楼主", replyUserPortrait = "portrait"
    )
    private val size = PicInfoItem("320", "180", "jpg", "url")
    private val upload = UploadPictureResultBean(
        errorCode = "0", errorMsg = "", chunkNo = "1", picId = "abc",
        picInfo = PicInfo(size, size, size)
    )

    @Test fun uploadUsesSubmittedBodyAndSameDirectedReplyAsPlainText() {
        val original = ReplyDraft(text = "提交的内容")
        val plain = ReplySubmission("me", target, original)
        var editor = original.copy(imageUris = listOf("content://1", "content://2"))
        val sending = ReplySubmission("me", target, editor)
        editor = editor.copy(text = "上传期间继续输入", imageUris = emptyList())
        val prefix = "回复 #(reply, portrait, 楼主) :提交的内容"
        assertEquals(prefix, plain.content(emptyList()))
        assertEquals(
            "$prefix\n#(pic,abc,320,180)\n#(pic,def,320,180)",
            sending.content(listOf(upload, upload.copy(picId = "def")))
        )
        assertNotEquals(sending.draft.encode(), editor.encode())
    }

    @Test fun missingUploadOrInvalidPictureIdNeverFallsBackToPlainText() {
        val request = ReplySubmission("me", target, ReplyDraft("hello", imageUris = listOf("content://1")))
        assertTrue(runCatching { request.content(emptyList()) }.isFailure)
        assertTrue(runCatching { request.content(listOf(upload.copy(picId = null))) }.isFailure)
    }

    @Test fun ordinaryPostsHaveNoDirectedPrefixOrNullPlaceholders() {
        val post = ReplySubmission("me", target.copy(subPostId = 0), ReplyDraft("text"))
        assertEquals("text", post.content(emptyList()))
        assertEquals("text", post.copy(args = target.copy(replyUserName = null)).content(emptyList()))
    }

    @Test fun oldDraftsStayPlainAndDoNotInterpretUserJson() {
        val text = """{"imageUris":["content://1"],"title":"hello"}"""
        assertEquals(ReplyDraft(text), ReplyDraft.decode(text))
        assertEquals(text, ReplyDraft(text).encode())
        val escaped = ReplyDraft("\u001eProjectFlow:reply:1\nhello")
        assertEquals(escaped, ReplyDraft.decode(escaped.encode()))
    }

    @Test fun privateFlagTitleAndAttachmentsSurviveReopening() {
        val saved = ReplyDraft(
            text = "第一行\n第二行#(微笑)", title = "测试标题", privateThread = false,
            imageUris = listOf("content://media/1", "content://media/2"), originalImages = true
        )
        assertEquals(saved, ReplyDraft.decode(saved.encode()))
        assertEquals("", ReplyDraft().encode())
        assertEquals(ReplyDraft(), ReplyDraft.decode(""))
        val titleOnly = ReplyDraft(title = "还没输入正文")
        assertFalse(titleOnly.canSend)
        assertEquals(titleOnly, ReplyDraft.decode(titleOnly.encode()))
        assertTrue(ReplyDraft(imageUris = listOf("content://media/1")).canSend)
    }

    @Test fun replyDraftsAreIsolatedAcrossAccountsAndTargets() {
        val key = target.draftKey("first")
        assertNotEquals(key, target.draftKey("other"))
        assertNotEquals(key, target.copy(subPostId = 88).draftKey("first"))
        assertNotEquals(key, target.copy(postId = 44).draftKey("first"))
    }
}
