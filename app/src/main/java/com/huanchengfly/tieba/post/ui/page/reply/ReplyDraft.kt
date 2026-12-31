package com.huanchengfly.tieba.post.ui.page.reply

import com.huanchengfly.tieba.post.api.models.UploadPictureResultBean
import com.huanchengfly.tieba.post.utils.replyDraftKey
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

data class ReplyArgs(
    val forumId: Long,
    val forumName: String,
    val threadId: Long,
    val postId: Long? = null,
    val subPostId: Long? = null,
    val replyUserId: Long? = null,
    val replyUserName: String? = null,
    val replyUserPortrait: String? = null,
    val tbs: String? = null,
) {
    val isTopicThread get() = forumId != 0L && threadId == 0L

    fun draftKey(owner: String?) = replyDraftKey(owner, forumId, threadId, postId, subPostId)
}

/** The same immutable value is used for persistence, uploading and building the final request. */
@Serializable
internal data class ReplyDraft(
    val text: String = "",
    val title: String = "",
    val privateThread: Boolean = true,
    val imageUris: List<String> = emptyList(),
    val originalImages: Boolean = false,
) {
    val canSend get() = text.isNotEmpty() || imageUris.isNotEmpty()
    val hasContent get() = canSend || title.isNotEmpty()

    fun encode(): String = when {
        !hasContent -> ""
        title.isEmpty() && imageUris.isEmpty() && privateThread && !originalImages &&
            !text.startsWith(PREFIX) -> text
        else -> PREFIX + Json.encodeToString(this)
    }

    companion object {
        // Preserve existing plain-text drafts without interpreting user-written JSON as attachments.
        private const val PREFIX = "\u001eProjectFlow:reply:1\n"

        fun decode(content: String): ReplyDraft = if (content.startsWith(PREFIX)) {
            Json.decodeFromString<ReplyDraft>(content.removePrefix(PREFIX))
        } else ReplyDraft(text = content)
    }
}

internal data class ReplySubmission(
    val ownerUid: String?,
    val args: ReplyArgs,
    val draft: ReplyDraft,
) {
    fun content(uploaded: List<UploadPictureResultBean>): String = buildString {
        check(uploaded.size == draft.imageUris.size) { "图片尚未全部上传" }
        if (args.subPostId != null && args.subPostId != 0L &&
            args.replyUserPortrait != null && args.replyUserName != null) {
            append("回复 #(reply, ${args.replyUserPortrait}, ${args.replyUserName}) :")
        }
        append(draft.text)
        for (image in uploaded) {
            val id = image.picId
            check(!id.isNullOrBlank() && id != "0") { image.errorMsg.ifBlank { "图片上传失败" } }
            val size = image.picInfo?.originPic
            append("\n#(pic,$id,${size?.width ?: 0},${size?.height ?: 0})")
        }
    }
}
