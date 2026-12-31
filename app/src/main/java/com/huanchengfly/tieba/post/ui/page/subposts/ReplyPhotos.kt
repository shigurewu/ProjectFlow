package com.huanchengfly.tieba.post.ui.page.subposts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.FlowGlassShapes
import com.huanchengfly.tieba.post.ui.theme.flow.FlowShapes
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign
import com.huanchengfly.tieba.post.ui.widgets.compose.NetworkImage
import com.huanchengfly.tieba.post.models.PhotoViewData
import com.huanchengfly.tieba.post.models.PicItem
import com.huanchengfly.tieba.post.ui.common.MemeContentRender
import com.huanchengfly.tieba.post.ui.common.PbContentRender
import com.huanchengfly.tieba.post.ui.common.PicContentRender

// Keep the original content order, but index the gallery by image position only.
internal fun List<PbContentRender>.withReplyPhotos(postId: Long): List<PbContentRender> {
    if (none { it is PicContentRender || it is MemeContentRender }) return this
    val items = mutableListOf<PicItem>()
    val parts = mapNotNull { part ->
        val photo = when (part) {
            is PicContentRender -> part
            is MemeContentRender -> PicContentRender(
                picUrl = part.picUrl, originUrl = part.picUrl, picId = part.picId.toString(),
                width = part.width, height = part.height, showOriginBtn = false, originSize = 0
            )
            else -> return@mapNotNull part
        }
        val url = photo.picUrl.ifBlank { photo.originUrl }
        if (url.isBlank()) return@mapNotNull null
        val origin = photo.originUrl.ifBlank { url }
        items.add(PicItem(
            picId = photo.picId, picIndex = items.size, postId = postId,
            url = url, originUrl = origin, showOriginBtn = photo.showOriginBtn && url != origin,
            originSize = photo.originSize, width = photo.width, height = photo.height
        ))
        photo.copy(picUrl = url, originUrl = origin)
    }
    var index = 0
    return parts.map { part ->
        if (part is PicContentRender) part.copy(
            photoViewData = PhotoViewData(picItems = items, index = index++)
        ) else part
    }
}

internal data class ReplyPhotoSize(val width: Float, val height: Float, val longImage: Boolean)

internal fun replyPhotoSize(width: Int, height: Int, compact: Boolean, multiple: Boolean): ReplyPhotoSize {
    val ratio = if (width > 0 && height > 0) width.toFloat() / height else 1f
    val longImage = ratio < 0.5f
    if (compact && multiple) return ReplyPhotoSize(56f, 56f, longImage)
    if (compact) return ReplyPhotoSize(72f, (72f / ratio).coerceIn(44f, 108f), longImage)
    val maxHeight = if (longImage) 180f else 120f
    val w = (maxHeight * ratio).coerceIn(60f, 200f)
    return ReplyPhotoSize(w, (w / ratio).coerceIn(48f, maxHeight), longImage)
}

@Composable
internal fun ReplyPhotoThumbnail(
    photo: PicContentRender,
    compact: Boolean,
    multiple: Boolean = false,
    remaining: Int = 0,
) {
    val size = replyPhotoSize(photo.width, photo.height, compact, multiple)
    // Avoid moving the list when an image without dimensions finally decodes.
    var decodedLong by remember(photo.picUrl) { mutableStateOf(false) }
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    Box(
        Modifier.size(size.width.dp, size.height.dp)
            .clip(if (glass) FlowGlassShapes.control else FlowShapes.control)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
    ) {
        NetworkImage(
            imageUri = photo.picUrl,
            contentDescription = stringResource(R.string.desc_image),
            photoViewData = photo.photoViewData,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit,
            showRetry = true,
            onDecodedSize = if (photo.width > 0 && photo.height > 0) null else { decoded ->
                decodedLong = decoded.height > 2f * decoded.width
            },
        )
        if (remaining > 0 || size.longImage || decodedLong) {
            Text(
                text = if (remaining > 0) "+$remaining" else "长图",
                color = Color.White,
                fontSize = 10.sp,
                lineHeight = 13.sp,
                maxLines = 1,
                modifier = Modifier.align(Alignment.BottomEnd).padding(3.dp)
                    .background(Color.Black.copy(alpha = 0.62f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 4.dp, vertical = 1.dp),
            )
        }
    }
}
