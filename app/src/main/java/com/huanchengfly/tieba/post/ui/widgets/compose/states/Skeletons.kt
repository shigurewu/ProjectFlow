package com.huanchengfly.tieba.post.ui.widgets.compose.states

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.panpf.sketch.compose.AsyncImage
import com.github.panpf.sketch.request.Depth
import com.github.panpf.sketch.request.DisplayRequest
import com.github.panpf.sketch.stateimage.MemoryCacheStateImage
import com.huanchengfly.tieba.post.api.models.protos.ThreadInfo
import com.huanchengfly.tieba.post.ui.page.thread.ReplyFrame
import com.huanchengfly.tieba.post.ui.page.thread.ReplyRow
import com.huanchengfly.tieba.post.ui.theme.flow.*
import com.huanchengfly.tieba.post.ui.widgets.compose.ThreadPart
import com.huanchengfly.tieba.post.ui.widgets.compose.ThreadPhotoPreviews
import com.huanchengfly.tieba.post.ui.widgets.compose.threadDetailPart
import com.huanchengfly.tieba.post.ui.widgets.compose.Card

// Animate the group rather than starting an animation for every line and avatar.
@Composable
private fun Modifier.loadingGroup(): Modifier {
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val opacity by rememberInfiniteTransition(label = "loading").animateFloat(
        initialValue = if (glass) .55f else .66f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(if (glass) 900 else 700, easing = if (glass) FastOutSlowInEasing else LinearOutSlowInEasing),
            RepeatMode.Reverse
        ), label = "loadingOpacity"
    )
    return clearAndSetSemantics {}.graphicsLayer { alpha = opacity }
}

@Composable
private fun Block(modifier: Modifier, image: Boolean = false) {
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val colors = MaterialTheme.colorScheme
    val shape = when {
        !image -> CircleShape
        glass -> FlowGlassShapes.item
        else -> FlowShapes.postMedia
    }
    Box(modifier.background(if (glass) colors.onSurface.copy(alpha = .10f)
        else colors.onSurfaceVariant.copy(alpha = .14f), shape))
}

@Composable
private fun Line(fraction: Float, height: Dp = 12.dp) =
    Block(Modifier.fillMaxWidth(fraction).height(height))

@Composable
private fun Author(avatar: Dp, subtitle: Boolean) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(FlowSpacing.postPadding)) {
        Block(Modifier.size(avatar))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(FlowSpacing.small)) {
            Line(if (subtitle) .34f else .54f, 13.dp)
            if (subtitle) Line(.43f, 10.dp)
        }
    }
}

@Composable
internal fun FeedSkeleton() {
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    Card(
        header = { Author(FlowSpacing.postAvatar, glass) },
        content = {
            Spacer(Modifier.height(FlowSpacing.small))
            Line(.72f, if (glass) 17.dp else 19.dp)
            Spacer(Modifier.height(FlowSpacing.small))
            Line(.95f)
            Line(.57f)
        },
        action = {
            Row(Modifier.fillMaxWidth().height(FlowSpacing.touch),
                horizontalArrangement = Arrangement.SpaceAround, verticalAlignment = Alignment.CenterVertically) {
                repeat(3) { Block(Modifier.size(42.dp, 13.dp)) }
            }
        },
        modifier = Modifier.loadingGroup()
    )
}

@Composable
private fun ReplyBody(textLines: Int, withImage: Boolean) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(FlowSpacing.medium)) {
        repeat(textLines) { Line(if (it == textLines - 1) .64f else .94f) }
        if (withImage) Block(Modifier.fillMaxWidth(.68f).height(86.dp), image = true)
    }
}

@Composable
fun PostSkeletonCard(textLines: Int = 2, withImage: Boolean = false, modifier: Modifier = Modifier) {
    if (LocalFlowDesign.current == FlowDesign.Glass) {
        Row(modifier.fillMaxWidth().loadingGroup().padding(horizontal = FlowSpacing.gutter, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Block(Modifier.size(34.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(FlowSpacing.medium)) {
                Line(.38f, 14.dp)
                ReplyBody(textLines, withImage)
                Line(.46f, 10.dp)
            }
        }
    } else {
        Card(modifier = modifier.loadingGroup().padding(vertical = FlowSpacing.replyOuterPadding),
            nestedSurface = true, header = { Author(FlowSpacing.replyAvatar, true) },
            content = {
                Box(Modifier.padding(start = FlowSpacing.replyAvatar + FlowSpacing.postPadding)) {
                    ReplyBody(textLines, withImage)
                }
            })
    }
}

@Composable
internal fun ThreadPageSkeleton(
    modifier: Modifier = Modifier,
    preview: ThreadPhotoPreviews.Preview? = null,
    source: ThreadInfo? = null,
) {
    val title = source?.title?.takeIf { source.isNoTitle != 1 && it.isNotBlank() }
    val photoRatio = preview?.ratio
    val key = preview?.cacheKey
    val uri = source?.media?.firstOrNull()?.srcPic
    Column(modifier.fillMaxWidth().padding(top = FlowSpacing.medium)) {
        Card(modifier = Modifier.clearAndSetSemantics {}, readingSurface = true,
            header = {
                if (title == null) Line(.61f, 20.dp)
                else androidx.compose.material3.Text(
                    title, modifier = Modifier.threadDetailPart(ThreadPart.Title),
                    fontSize = FlowPostType.title, lineHeight = FlowPostType.title * 1.35f,
                    fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            },
            content = {
                Column(Modifier.loadingGroup()) {
                    Spacer(Modifier.height(FlowSpacing.medium))
                    Author(FlowSpacing.postAvatar, true)
                    ReplyBody(if (source == null) 3 else source.richAbstract.size.coerceIn(1, 2), false)
                }
                if (photoRatio != null) {
                    val shape = if (LocalFlowDesign.current == FlowDesign.Glass) FlowGlassShapes.item else FlowShapes.postMedia
                    Box(Modifier.fillMaxWidth().aspectRatio(photoRatio)
                        .threadDetailPart(ThreadPart.Photo).clip(shape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                        contentAlignment = Alignment.Center) {
                        androidx.compose.material3.CircularProgressIndicator(
                            modifier = Modifier.size(24.dp), strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (key != null && !uri.isNullOrBlank()) {
                            // Reuse the feed result without starting a second download during navigation.
                            val context = LocalContext.current
                            val request = remember(context, uri, key) {
                                DisplayRequest(context, uri) {
                                    val cached = MemoryCacheStateImage(key, null)
                                    depth(Depth.MEMORY)
                                    placeholder(cached)
                                    error(cached) {}
                                }
                            }
                            AsyncImage(request = request, contentDescription = null,
                                contentScale = ContentScale.Crop, modifier = Modifier.matchParentSize())
                        }
                    }
                }
            })
        repeat(2) { PostSkeletonCard() }
    }
}

@Composable
internal fun ReplyLoadingRow(original: Boolean = false) {
    val avatar: @Composable () -> Unit = { Block(Modifier.fillMaxSize()) }
    val name: @Composable () -> Unit = { Line(.42f, 12.dp) }
    val reaction: @Composable () -> Unit = {
        Box(Modifier.size(48.dp, 32.dp), contentAlignment = Alignment.Center) {
            Block(Modifier.size(30.dp, 10.dp))
        }
    }
    val body: @Composable ColumnScope.() -> Unit = {
        Line(.90f)
        if (original) Line(.62f)
        Spacer(Modifier.height(2.dp))
        Line(.26f, 9.dp)
    }
    Box(Modifier.fillMaxWidth().loadingGroup()) {
        if (original) {
            ReplyFrame(
                readingSurface = false, originalReply = true, immersive = false, header = {},
                portrait = avatar, name = name, metadata = "", onProfile = {},
                reaction = reaction, content = body,
            )
        } else {
            ReplyRow(
                nestedReply = true, immersive = false, portrait = avatar, name = name,
                metadata = "", onProfile = {}, reaction = reaction, content = body,
            )
        }
    }
}
