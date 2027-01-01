package com.huanchengfly.tieba.post.api.models.protos

import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withAnnotation
import androidx.compose.ui.text.withStyle
import com.huanchengfly.tieba.post.App
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.arch.wrapImmutable
import com.huanchengfly.tieba.post.ui.common.MemeContentRender
import com.huanchengfly.tieba.post.ui.common.PbContentRender
import com.huanchengfly.tieba.post.ui.common.PicContentRender
import com.huanchengfly.tieba.post.ui.common.TextContentRender.Companion.appendText
import com.huanchengfly.tieba.post.ui.common.VideoContentRender
import com.huanchengfly.tieba.post.ui.common.VoiceContentRender
import com.huanchengfly.tieba.post.ui.common.theme.utils.ThemeUtils
import com.huanchengfly.tieba.post.ui.page.thread.SubPostItemData
import com.huanchengfly.tieba.post.ui.utils.getPhotoViewData
import com.huanchengfly.tieba.post.utils.EmoticonManager
import com.huanchengfly.tieba.post.utils.EmoticonUtil.emoticonString
import com.huanchengfly.tieba.post.utils.ImageUtil
import com.huanchengfly.tieba.post.utils.StringUtil
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList

val List<Abstract>.abstractText: String
    get() = joinToString(separator = "") {
        when (it.type) {
            0 -> it.text.replace(Regex(" {2,}"), " ")
            4 -> it.text

            else -> ""
        }
    }

@OptIn(ExperimentalTextApi::class)
val ThreadInfo.abstractText: String
    get() = richAbstract.joinToString(separator = "") {
        when (it.type) {
            0,40 -> it.text.replace(Regex(" {2,}"), " ")
            2 -> {
                EmoticonManager.registerEmoticon(it.text, it.c)
                "#(${it.c})"
            }
            else -> ""
        }
    }

val PostInfoList.abstractText: String
    get() = rich_abstract.joinToString(separator = "") {
        when (it.type) {
            0 -> it.text.replace(Regex(" {2,}"), " ")
            2 -> {
                EmoticonManager.registerEmoticon(it.text, it.c)
                "#(${it.c})"
            }

            else -> ""
        }
    }

val ThreadInfo.hasAgree: Int
    get() = agree?.hasAgree ?: 0
val ThreadInfo.hasAgreed: Boolean
    get() = hasAgree == 1
val ThreadInfo.hasAbstract: Boolean
    get() = richAbstract.any { (it.type == 0 && it.text.isNotBlank()) || it.type == 2 }

fun ThreadInfo.updateAgreeStatus(
    hasAgree: Int
) = if (agree != null) {
    if (hasAgree != agree.hasAgree) {
        if (hasAgree == 1) {
            copy(
                agreeNum = agreeNum + 1,
                agree = agree.copy(
                    agreeNum = agree.agreeNum + 1,
                    diffAgreeNum = agree.diffAgreeNum + 1,
                    hasAgree = 1
                )
            )
        } else {
            copy(
                agreeNum = agreeNum - 1,
                agree = agree.copy(
                    agreeNum = agree.agreeNum - 1,
                    diffAgreeNum = agree.diffAgreeNum - 1,
                    hasAgree = 0
                )
            )
        }
    } else {
        this
    }
} else {
    copy(
        agreeNum = if (hasAgree == 1) agreeNum + 1 else agreeNum - 1
    )
}

fun ThreadInfo.updateCollectStatus(
    newStatus: Int,
    markPostId: Long
) = if (collectStatus != newStatus) {
    this.copy(
        collectStatus = newStatus,
        collectMarkPid = markPostId.toString()
    )
} else {
    this
}

private fun Agree?.withVote(hasAgree: Int): Agree? {
    val wasLiked = this?.hasAgree == 1
    if (wasLiked == (hasAgree == 1)) return this
    val current = this ?: Agree()
    val delta = if (hasAgree == 1) 1L else -1L
    return current.copy(
        hasAgree = hasAgree,
        agreeNum = (current.agreeNum + delta).coerceAtLeast(0L),
        diffAgreeNum = current.diffAgreeNum + delta,
    )
}

fun Post.updateAgreeStatus(hasAgree: Int) = copy(agree = agree.withVote(hasAgree))

fun SubPostList.updateAgreeStatus(hasAgree: Int) = copy(agree = agree.withVote(hasAgree))


fun PostInfoList.updateAgreeStatus(
    hasAgree: Int,
) = if (agree != null) {
    if (hasAgree != agree.hasAgree) {
        if (hasAgree == 1) {
            copy(
                agree = agree.copy(
                    agreeNum = agree.agreeNum + 1,
                    diffAgreeNum = agree.diffAgreeNum + 1,
                    hasAgree = 1
                ),
                agree_num = agree_num + 1
            )
        } else {
            copy(
                agree = agree.copy(
                    agreeNum = agree.agreeNum - 1,
                    diffAgreeNum = agree.diffAgreeNum - 1,
                    hasAgree = 0
                ),
                agree_num = agree_num - 1
            )
        }
    } else {
        this
    }
} else {
    this
}

internal fun PbContent.mediaDimensions(): Pair<Int, Int> {
    fun String.dimensions(): Pair<Int, Int>? {
        val w = substringBefore(',').trim().toIntOrNull() ?: return null
        val h = substringAfter(',', "").substringBefore(',').trim().toIntOrNull() ?: return null
        return if (w > 0 && h > 0) w to h else null
    }
    return bsize.dimensions() ?: if (width > 0 && height > 0) width to height
        else bigSize.dimensions() ?: (0 to 0)
}

private val PbContent.picUrl: String
    get() =
        ImageUtil.getUrl(
            App.INSTANCE,
            true,
            originSrc,
            bigCdnSrc,
            bigSrc,
            dynamic_,
            cdnSrc,
            cdnSrcActive,
            src
        )

val List<PbContent>.plainText: String
    get() = renders.joinToString("\n") { it.toString() }

@OptIn(ExperimentalTextApi::class)
val List<PbContent>.renders: ImmutableList<PbContentRender>
    get() {
        val renders = mutableListOf<PbContentRender>()

        forEach {
            when (it.type) {
                0, 9, 27, 35, 40 -> {
                    renders.appendText(it.text)
                }

                1 -> {
                    val text = buildAnnotatedString {
                        appendInlineContent("link_icon", alternateText = "🔗")
                        withAnnotation(tag = "url", annotation = it.link) {
                            withStyle(
                                SpanStyle(
                                    color = Color(
                                        ThemeUtils.getColorByAttr(
                                            App.INSTANCE,
                                            R.attr.colorNewPrimary
                                        )
                                    )
                                )
                            ) {
                                append(it.text)
                            }
                        }
                    }
                    renders.appendText(text)
                }

                2 -> {
                    EmoticonManager.registerEmoticon(
                        it.text,
                        it.c
                    )
                    val emoticonText = "#(${it.c})".emoticonString
                    renders.appendText(emoticonText)
                }

                3 -> {
                    val (width, height) = it.mediaDimensions()
                    val url = it.picUrl
                    renders.add(
                        PicContentRender(
                            picUrl = url,
                            originUrl = it.originSrc,
                            showOriginBtn = it.showOriginalBtn == 1,
                            originSize = it.originSize,
                            picId = ImageUtil.getPicId(it.originSrc.ifBlank { url }),
                            width = width,
                            height = height
                        )
                    )
                }

                4 -> {
                    val text = buildAnnotatedString {
                        withAnnotation(tag = "user", annotation = "${it.uid}") {
                            withStyle(
                                SpanStyle(
                                    color = Color(
                                        ThemeUtils.getColorByAttr(
                                            App.INSTANCE,
                                            R.attr.colorNewPrimary
                                        )
                                    )
                                )
                            ) {
                                append(it.text)
                            }
                        }
                    }
                    renders.appendText(text)
                }

                5 -> {
                    if (it.src.isNotBlank()) {
                        val (width, height) = it.mediaDimensions()
                        renders.add(
                            VideoContentRender(
                                videoUrl = it.link,
                                picUrl = it.src,
                                webUrl = it.text,
                                width = width,
                                height = height
                            )
                        )
                    } else {
                        val text = buildAnnotatedString {
                            appendInlineContent("video_icon", alternateText = "🎥")
                            withAnnotation(tag = "url", annotation = it.text) {
                                withStyle(
                                    SpanStyle(
                                        color = Color(
                                            ThemeUtils.getColorByAttr(
                                                App.INSTANCE,
                                                R.attr.colorNewPrimary
                                            )
                                        )
                                    )
                                ) {
                                    append(App.INSTANCE.getString(R.string.tag_video))
                                    append(it.text)
                                }
                            }
                        }
                        renders.appendText(text)
                    }
                }

                10 -> {
                    renders.add(VoiceContentRender(it.voiceMD5, it.duringTime))
                }

                20 -> {
                    val meme = it.memeInfo
                    if (meme != null && meme.picUrl.isNotEmpty()) {
                        renders.add(
                            MemeContentRender(
                                picUrl = meme.picUrl,
                                width = meme.width,
                                height = meme.height,
                                picId = meme.picId
                            )
                        )
                    } else {
                        val (width, height) = it.mediaDimensions()
                        renders.add(
                            PicContentRender(
                                picUrl = it.src,
                                originUrl = it.src,
                                showOriginBtn = it.showOriginalBtn == 1,
                                originSize = it.originSize,
                                picId = ImageUtil.getPicId(it.src),
                                width = width,
                                height = height
                            )
                        )
                    }
                }
            }
        }

        return renders.toImmutableList()
    }

val Post.contentRenders: ImmutableList<PbContentRender>
    get() {
        val renders = content.renders

        return renders.map {
            if (it is PicContentRender) {
                it.copy(
                    photoViewData = getPhotoViewData(
                        this,
                        it.picId,
                        it.picUrl,
                        it.originUrl,
                        it.showOriginBtn,
                        it.originSize,
                        width = it.width,
                        height = it.height,
                    )
                )
            } else it
        }.toImmutableList()
    }

val User.bawuType: String?
    get() = if (is_bawu == 1) {
        if (bawu_type == "manager") "吧主" else "小吧主"
    } else null

// pbPage adds its own author separator. Both endpoints can also insert a text
// space between two photos, which would otherwise become a blank paragraph.
internal fun List<PbContent>.replyContent(): List<PbContent> {
    if (size < 2) return this
    fun PbContent.isPhoto() = type == 3 || type == 20
    return filterIndexed { index, part ->
        when {
            part.type != 0 -> true
            index == 0 && part.text == " : " -> false
            index in 1 until lastIndex && part.text.isBlank() ->
                !(this[index - 1].isPhoto() && this[index + 1].isPhoto())
            else -> true
        }
    }
}

val Post.subPostContents: ImmutableList<AnnotatedString>
    get() = sub_post_list?.sub_post_list?.map { it.getContentText(origin_thread_info?.author?.id) }
        ?.toImmutableList()
        ?: persistentListOf()

val Post.subPosts: ImmutableList<SubPostItemData>
    get() = sub_post_list?.sub_post_list?.map {
        val parts = it.content.replyContent().renders
        SubPostItemData(
            subPost = it.wrapImmutable(),
            subPostContent = it.getContentText(origin_thread_info?.author?.id, parts),
            parts = parts,
        )
    }?.toImmutableList() ?: persistentListOf()

@OptIn(ExperimentalTextApi::class)
fun SubPostList.getContentText(
    threadAuthorId: Long? = null,
    parts: List<PbContentRender> = content.replyContent().renders,
): AnnotatedString {
    val context = App.INSTANCE
    val accentColor = Color(ThemeUtils.getColorByAttr(context, R.attr.colorNewPrimary))

    val userNameString = buildAnnotatedString {
        withAnnotation("user", "${author?.id}") {
            withStyle(
                SpanStyle(
                    color = accentColor,
                    fontWeight = FontWeight.Bold
                )
            ) {
                append(
                    StringUtil.getUsernameAnnotatedString(
                        context,
                        author?.name ?: "",
                        author?.nameShow
                    )
                )
            }
            if (threadAuthorId != null && author?.id == threadAuthorId) {
                appendInlineContent("Lz")
            }
            append(": ")
        }
    }

    // 图片改由列表项直接渲染缩略图，正文里不再拼接「[图片]」占位
    val contentStrings = parts
        .filterNot { it is PicContentRender }
        .map { it.toAnnotationString() }

    return userNameString + contentStrings.fold(AnnotatedString("")) { acc, annotatedString ->
        acc + annotatedString
    }
}
