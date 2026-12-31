package com.huanchengfly.tieba.post.ui.page.reply

import android.database.SQLException
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.huanchengfly.tieba.post.App
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.api.models.UploadPictureResultBean
import com.huanchengfly.tieba.post.api.retrofit.exception.TiebaUnknownException
import com.huanchengfly.tieba.post.api.retrofit.exception.getErrorCode
import com.huanchengfly.tieba.post.api.retrofit.exception.getErrorMessage
import com.huanchengfly.tieba.post.components.ImageUploader
import com.huanchengfly.tieba.post.repository.AddPostRepository
import com.huanchengfly.tieba.post.utils.AccountUtil
import com.huanchengfly.tieba.post.utils.DatabaseUtil
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import java.io.File
import javax.inject.Inject

internal enum class ReplyPanelType { NONE, EMOJI, IMAGE }

internal data class ReplyResult(val message: String, val closeEditor: String? = null)

@HiltViewModel
class ReplyViewModel @Inject constructor() : ViewModel() {
    internal var draft by mutableStateOf(ReplyDraft())
        private set
    internal var sending by mutableStateOf(false)
        private set
    internal var result by mutableStateOf<ReplyResult?>(null)
        private set
    private var revision = 0L

    /** Hydrate on opening without overwriting input entered while Room was busy. */
    internal suspend fun restore(key: String) {
        if (sending || result != null) return
        val initialRevision = revision
        val loaded = try {
            DatabaseUtil.getDraft(key)?.let { ReplyDraft.decode(it.content) } ?: ReplyDraft()
        } catch (_: SQLException) {
            null
        } catch (_: SerializationException) {
            null
        }
        if (revision != initialRevision || sending) return
        if (loaded != null) draft = loaded
        else result = ReplyResult(App.INSTANCE.getString(R.string.message_reply_draft_load_failed))
    }

    internal fun edit(key: String, change: ReplyDraft.() -> ReplyDraft) {
        val updated = draft.change()
        if (updated == draft) return
        revision++
        draft = updated
        DatabaseUtil.updateDraft(key, updated.encode())
    }

    internal fun consumeResult() {
        result = null
    }

    /** Upload and post in a single operation. Rotation must not drop or repeat the send step. */
    internal fun submit(ownerUid: String?, args: ReplyArgs, editorId: String) {
        if (sending || result != null || !draft.canSend || ownerUid != AccountUtil.currentAccount?.uid) return
        val request = ReplySubmission(ownerUid, args, draft)
        val submittedRevision = revision
        sending = true
        viewModelScope.launch {
            val app = App.INSTANCE
            var uploading = request.draft.imageUris.isNotEmpty()
            try {
                val content = withContext(Dispatchers.IO) { request.uploadAndFormat() }
                uploading = false
                val exp = withContext(Dispatchers.IO) { request.post(content) }
                val unchanged = revision == submittedRevision
                if (unchanged) {
                    DatabaseUtil.clearSentDraft(args.draftKey(ownerUid), request.draft.encode())
                    draft = ReplyDraft()
                    revision++
                }
                result = ReplyResult(
                    if (exp.isEmpty()) app.getString(R.string.toast_add_thread_success_default)
                    else app.getString(R.string.toast_reply_success, exp),
                    closeEditor = editorId.takeIf { unchanged }
                )
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (error: Exception) {
                result = ReplyResult(
                    if (uploading) app.getString(R.string.toast_upload_image_failed, error.getErrorMessage())
                    else app.getString(R.string.toast_reply_failed, error.getErrorCode(), error.getErrorMessage())
                )
            } finally {
                sending = false
            }
        }
    }
}

private fun ReplySubmission.checkOwner() {
    check(ownerUid == AccountUtil.currentAccount?.uid) { "账号已切换，请返回原账号继续发送" }
}

private suspend fun ReplySubmission.uploadAndFormat(): String {
    if (draft.imageUris.isEmpty()) return content(emptyList())
    val uploader = ImageUploader(args.forumName)
    val uploaded = draft.imageUris.map { source ->
        checkOwner()
        uploader.uploadSelectedImage(source, draft.originalImages)
    }
    return content(uploaded)
}

private suspend fun ImageUploader.uploadSelectedImage(source: String, original: Boolean): UploadPictureResultBean {
    // Picker providers need not expose a filesystem path. Keep only one temporary copy at a time.
    val app = App.INSTANCE
    val temp = File.createTempFile("reply-", ".tmp", app.cacheDir)
    try {
        val input = app.contentResolver.openInputStream(source.toUri()) ?: error("无法读取图片，请重新选择")
        input.use { stream -> temp.outputStream().use { stream.copyTo(it) } }
        return uploadSinglePicture(temp.absolutePath, original)
    } finally {
        temp.delete()
    }
}

private suspend fun ReplySubmission.post(content: String): String {
    checkOwner()
    if (args.isTopicThread) {
        val data = AddPostRepository.addThread(
            content, args.forumId, args.forumName,
            title = draft.title,
            isHide = if (draft.privateThread) 1 else 0,
            isTitle = if (draft.title.isBlank()) 1 else 0,
        ).first().data_ ?: throw TiebaUnknownException
        return data.exp?.inc.orEmpty()
    }
    val data = AddPostRepository.addPost(
        content, args.forumId, args.forumName, args.threadId,
        tbs = args.tbs ?: AccountUtil.currentAccount?.tbs.orEmpty(),
        postId = args.postId,
        subPostId = args.subPostId,
        replyUserId = args.replyUserId,
    ).first().data_ ?: throw TiebaUnknownException
    return data.exp?.inc.orEmpty()
}
