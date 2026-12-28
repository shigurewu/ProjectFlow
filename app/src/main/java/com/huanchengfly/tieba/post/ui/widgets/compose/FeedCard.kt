package com.huanchengfly.tieba.post.ui.widgets.compose

import android.content.pm.ActivityInfo
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.LocalContentColor
import androidx.compose.material.MaterialTheme
import androidx.compose.material.ProvideTextStyle
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.OndemandVideo
import androidx.compose.material.icons.rounded.Photo
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.runtime.Composable
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastForEach
import com.huanchengfly.tieba.post.App
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.api.models.ThreadBean
import com.huanchengfly.tieba.post.api.models.protos.Media
import com.huanchengfly.tieba.post.api.models.protos.OriginThreadInfo
import com.huanchengfly.tieba.post.api.models.protos.PostInfoList
import com.huanchengfly.tieba.post.api.models.protos.SimpleForum
import com.huanchengfly.tieba.post.api.models.protos.ThreadInfo
import com.huanchengfly.tieba.post.api.models.protos.User
import com.huanchengfly.tieba.post.api.models.protos.VideoInfo
import com.huanchengfly.tieba.post.api.models.protos.abstractText
import com.huanchengfly.tieba.post.api.models.protos.renders
import com.huanchengfly.tieba.post.arch.ImmutableHolder
import com.huanchengfly.tieba.post.arch.wrapImmutable
import com.huanchengfly.tieba.post.findActivity
import com.huanchengfly.tieba.post.goToActivity
import com.huanchengfly.tieba.post.repository.rememberForumAvatar
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.page.photoview.PhotoViewActivity
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.FlowGlassShapes
import com.huanchengfly.tieba.post.ui.theme.flow.FlowPostType
import com.huanchengfly.tieba.post.ui.theme.flow.FlowShapes
import com.huanchengfly.tieba.post.ui.theme.flow.FlowSpacing
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowListLayout
import com.huanchengfly.tieba.post.ui.theme.flow.feedStyle
import com.huanchengfly.tieba.post.ui.utils.getPhotoViewData
import com.huanchengfly.tieba.post.ui.widgets.compose.video.DefaultVideoPlayerController
import com.huanchengfly.tieba.post.ui.widgets.compose.video.OnFullScreenModeChangedListener
import com.huanchengfly.tieba.post.ui.widgets.compose.video.VideoPlayerController
import com.huanchengfly.tieba.post.ui.widgets.compose.video.VideoPlayerSource
import com.huanchengfly.tieba.post.ui.widgets.compose.video.rememberVideoPlayerController
import com.huanchengfly.tieba.post.utils.DateTimeUtils
import com.huanchengfly.tieba.post.utils.EmoticonUtil.emoticonString
import com.huanchengfly.tieba.post.utils.ImageUtil
import com.huanchengfly.tieba.post.utils.StringUtil.getShortNumString
import com.huanchengfly.tieba.post.utils.StringUtil
import com.huanchengfly.tieba.post.utils.appPreferences
import com.stoyanvuchev.systemuibarstweaker.rememberSystemUIBarsTweaker
import kotlin.math.min
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList

private val ImmutableHolder<Media>.url: String
    get() = ImageUtil.getUrl(
        App.INSTANCE,
        true,
        get { originPic },
        get { bigPic },
        get { dynamicPic },
        get { srcPic }
    )

@Composable
private fun UserHeader(
    userProvider: () -> ImmutableHolder<User>,
    timeProvider: () -> Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    val context = LocalContext.current
    val user = remember(userProvider) { userProvider() }
    val time = remember(timeProvider) { timeProvider() }
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    UserHeader(
        desc = feedSubtitle(glass, time, ""),
        avatar = {
            Avatar(
                data = user.get { StringUtil.getAvatarUrl(portrait) },
                size = FlowSpacing.postAvatar,
                contentDescription = stringResource(id = R.string.user_portrait)
            )
        },
        name = {
            Text(
                text = StringUtil.getUsernameAnnotatedString(
                    context = LocalContext.current,
                    username = user.get { name },
                    nickname = user.get { nameShow },
                    color = LocalContentColor.current
                ).let { name -> buildAnnotatedString {
                    append(name)
                    if (!glass) withStyle(SpanStyle(color = ExtendedTheme.colors.textSecondary, fontWeight = FontWeight.Normal, fontSize = FlowPostType.metadata)) {
                        append(" · ")
                        append(DateTimeUtils.getRelativeTimeString(context, time.toString()))
                    }
                } },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = ExtendedTheme.colors.text
            )
        },
        onClick = onClick,
        content = content,
        modifier = modifier
    )
}

@Composable
fun UserHeader(
    nameProvider: () -> String,
    nameShowProvider: () -> String,
    portraitProvider: () -> String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    timeProvider: (() -> Int)? = null,
    content: @Composable RowScope.() -> Unit = {},
) {
    val context = LocalContext.current
    val name = remember(nameProvider) { nameProvider() }
    val nameShow = remember(nameShowProvider) { nameShowProvider() }
    val portrait = remember(portraitProvider) { portraitProvider() }
    val time = remember(timeProvider) { timeProvider?.invoke() }
    UserHeader(
        avatar = {
            Avatar(
                data = StringUtil.getAvatarUrl(portrait),
                size = Sizes.Small,
                contentDescription = stringResource(id = R.string.user_portrait)
            )
        },
        name = {
            Text(
                text = StringUtil.getUsernameAnnotatedString(
                    context = LocalContext.current,
                    username = name,
                    nickname = nameShow,
                    color = LocalContentColor.current
                ),
                color = ExtendedTheme.colors.text
            )
        },
        onClick = onClick,
        desc = (@Composable {
            Text(
                text = DateTimeUtils.getRelativeTimeString(
                    context,
                    time.toString()
                )
            )
        }).takeIf { time != null },
        content = content,
        modifier = modifier
    )
}

/**
 * 吧名展示：接口返回的常是裸名（如 "f1"），展示时补成 "f1吧"；
 * 已经带「吧」后缀的不重复追加。
 */
private fun String.asForumDisplayName(): String =
    if (isBlank() || endsWith("吧")) this else this + "吧"

/**
 * 吧名模式卡片头部：吧头像 + 吧名 + 「关注 x · 贴子 y」（原版贴吧风格），点击进入所在吧。
 * 没有人数数据时只显示吧名；作者模式仍走 UserHeader，不受影响。
 */
@Composable
private fun ForumHeader(
    forumName: String,
    forumAvatar: String?,
    time: Int = 0,
    showForumStats: Boolean = false,
    followers: Int = 0,
    posts: Int = 0,
    region: String = "",
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit = {},
) {
    val context = LocalContext.current
    val resolvedAvatar = rememberForumAvatar(forumName, forumAvatar)
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    UserHeader(
        desc = if (!showForumStats) feedSubtitle(glass, time, region)
        else if (followers > 0 || posts > 0) {
            {
                Text(
                    listOfNotNull(
                        followers.takeIf { it > 0 }?.let { stringResource(R.string.text_stat_follow) + " " + it.toLong().getShortNumString() },
                        posts.takeIf { it > 0 }?.let { stringResource(R.string.text_stat_threads) + " " + it.toLong().getShortNumString() },
                    ).joinToString("  "),
                    fontSize = FlowPostType.metadata,
                    color = ExtendedTheme.colors.textSecondary,
                    maxLines = 1,
                )
            }
        } else null,
        avatar = {
            if (resolvedAvatar.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .size(FlowSpacing.postAvatar)
                        .clip(CircleShape)
                        .background(ExtendedTheme.colors.chip),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = ImageVector.vectorResource(id = R.drawable.ic_round_forum),
                        contentDescription = stringResource(id = R.string.forum_portrait),
                        modifier = Modifier.size(14.dp),
                        tint = ExtendedTheme.colors.onChip
                    )
                }
            } else {
                Avatar(
                    data = resolvedAvatar,
                    size = FlowSpacing.postAvatar,
                    contentDescription = stringResource(id = R.string.forum_portrait)
                )
            }
        },
        name = {
            Text(
                // 吧名统一补「吧」后缀：接口给的常是裸名（f1），原版贴吧显示为「f1吧」
                text = buildAnnotatedString {
                    append(forumName.asForumDisplayName())
                    if (!glass && !showForumStats) withStyle(SpanStyle(fontSize = FlowPostType.metadata, color = ExtendedTheme.colors.textSecondary)) {
                        if (time > 0) append(" · " + DateTimeUtils.getRelativeTimeString(context, time.toString()))
                        if (region.isNotBlank()) append(" · " + region)
                    }
                },
                fontSize = FlowPostType.forum,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = ExtendedTheme.colors.text
            )
        },
        onClick = onClick,
        content = content,
        modifier = modifier
    )
}


@Composable
fun Card(
    modifier: Modifier = Modifier,
    header: @Composable ColumnScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit = {},
    action: @Composable (ColumnScope.() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = FlowSpacing.postPadding),
    readingSurface: Boolean = false,
    nestedSurface: Boolean = false,
    discoverySurface: Boolean = false,
) {
    val cardModifier =
        if (onClick != null) Modifier.debounceClickable(onClick = onClick) else Modifier

    val colors = androidx.compose.material3.MaterialTheme.colorScheme
    if (discoverySurface && LocalDiscoveryStream.current && !nestedSurface && !readingSurface) {
        if (LocalFlowDesign.current == FlowDesign.Glass) {
            GlassStreamPost(modifier, cardModifier, header, content, action)
        } else {
            PixelStreamPost(modifier, cardModifier, header, content, action)
        }
        return
    }
    val glassGroup = LocalFlowDesign.current == FlowDesign.Glass && !readingSurface
    val surface = when {
        readingSurface -> colors.surface
        glassGroup -> ExtendedTheme.colors.card
        nestedSurface -> colors.surfaceContainerLow
        else -> colors.surfaceContainer
    }
    val gutter = when {
        nestedSurface -> FlowSpacing.replyGutter
        discoverySurface -> FlowSpacing.medium
        else -> 0.dp
    }
    val shape = if (discoverySurface && !glassGroup && !readingSurface) FlowShapes.discovery
        else LocalFlowListLayout.current.cardShape
    val groupModifier = if (glassGroup || nestedSurface || discoverySurface) {
        Modifier.padding(horizontal = gutter).clip(shape)
    } else {
        Modifier
    }
    val verticalPadding = when {
        nestedSurface -> FlowSpacing.replyCardPadding
        discoverySurface || action != null && !readingSurface -> FlowSpacing.medium
        else -> FlowSpacing.postPadding
    }
    Column(
        modifier = modifier.fillMaxWidth().heightIn(min = FlowSpacing.toolbar)
            .then(groupModifier)
            .background(surface)
            .then(cardModifier)
            .padding(top = verticalPadding, bottom = if (action == null) verticalPadding else 0.dp)
            .padding(contentPadding),
        verticalArrangement = Arrangement.spacedBy(FlowSpacing.small),
    ) {
        header()
        val bleed = if (readingSurface || nestedSurface || discoverySurface) 0.dp
            else contentPadding.calculateLeftPadding(androidx.compose.ui.platform.LocalLayoutDirection.current)
        androidx.compose.runtime.CompositionLocalProvider(LocalMediaBleed provides bleed) { content() }
        if (action != null) {
            if (glassGroup) {
                VerticalDivider(color = colors.outlineVariant.copy(alpha = 0.55f), thickness = 0.5.dp)
            }
            action()
        }
    }
}

internal val LocalDiscoveryStream = staticCompositionLocalOf { false }

@Composable
private fun PixelStreamPost(
    modifier: Modifier, input: Modifier,
    header: @Composable ColumnScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit,
    actions: (@Composable ColumnScope.() -> Unit)?,
) {
    val colors = androidx.compose.material3.MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth().padding(horizontal = FlowSpacing.medium)
        .clip(FlowShapes.discovery).background(colors.surfaceContainer).then(input)
        .padding(horizontal = FlowSpacing.postPadding).padding(top = FlowSpacing.postPadding),
        verticalArrangement = Arrangement.spacedBy(FlowSpacing.small)) {
        header()
        content()
        if (actions != null) actions() else Spacer(Modifier.height(FlowSpacing.medium))
    }
}

@Composable
private fun GlassStreamPost(
    modifier: Modifier, input: Modifier,
    header: @Composable ColumnScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit,
    actions: (@Composable ColumnScope.() -> Unit)?,
) {
    val colors = androidx.compose.material3.MaterialTheme.colorScheme
    val card = if (ExtendedTheme.colors.isNightMode)
        Modifier.padding(horizontal = FlowSpacing.medium).clip(FlowGlassShapes.item).background(colors.surfaceContainer)
    else Modifier.background(colors.surface)
    Column(modifier.fillMaxWidth().clipToBounds().then(card).then(input)
        .padding(horizontal = FlowSpacing.gutter).padding(top = FlowSpacing.medium)) {
        header()
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val indent = if (maxWidth >= 300.dp) FlowSpacing.postAvatar + FlowSpacing.medium else 0.dp
            Column(Modifier.fillMaxWidth().padding(start = indent, top = FlowSpacing.small),
                verticalArrangement = Arrangement.spacedBy(FlowSpacing.small)) {
                content()
                if (actions != null) actions()
                androidx.compose.material3.HorizontalDivider(thickness = 0.5.dp, color = colors.outlineVariant)
            }
        }
    }
}

private val LocalMediaBleed = staticCompositionLocalOf { 0.dp }

/** 信息流卡片列表纵向间距（紧凑卡片开启时收窄）。 */
@Composable
fun feedCardListSpacing(): Dp {
    if (LocalDiscoveryStream.current && LocalFlowDesign.current == FlowDesign.Glass)
        return if (ExtendedTheme.colors.isNightMode) FlowSpacing.medium else 0.dp
    return LocalFlowListLayout.current.cardSpacing
}

@Composable
fun Badge(
    icon: ImageVector,
    text: String,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(100),
    backgroundColor: Color = Color.Black.copy(0.5f),
    contentColor: Color = Color.White,
) {
    Row(
        modifier = modifier
            .clip(shape)
            .background(backgroundColor)
            .padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(12.dp)
        )
        Text(text = text, fontSize = 12.sp, color = contentColor)
    }
}

@Composable
fun ThreadContent(
    modifier: Modifier = Modifier,
    title: String = "",
    abstractText: String = "",
    tabName: String = "",
    showTitle: Boolean = true,
    showAbstract: Boolean = true,
    isGood: Boolean = false,
    maxLines: Int = 3,
    highlightKeywords: ImmutableList<String> = persistentListOf(),
    featured: Boolean = false,
    transitionId: Long = 0L,
) {
    val showSummary = showAbstract && abstractText.isNotBlank() && (!showTitle || title.trim() != abstractText.trim())
    if ((!showTitle || title.isBlank()) && !showSummary) return

    val type = feedStyle
    val titleText = buildAnnotatedString {
        if (isGood) {
            withStyle(style = SpanStyle(color = ExtendedTheme.colors.accent)) {
                append(stringResource(id = R.string.tip_good))
            }
            append(" ")
        }
        if (tabName.isNotBlank()) {
            withStyle(style = SpanStyle(color = ExtendedTheme.colors.textSecondary)) {
                append(tabName)
            }
            append("  ")
        }
        withStyle(SpanStyle(fontWeight = type.title.fontWeight, color = if (featured) ExtendedTheme.colors.primary else Color.Unspecified)) {
            append(title)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(modifier),
        verticalArrangement = Arrangement.spacedBy(type.textGap)
    ) {
        if (showTitle && title.isNotBlank()) {
            HighlightText(
                text = titleText,
                modifier = Modifier.sharedThreadBounds(transitionId, ThreadPart.Title),
                color = ExtendedTheme.colors.text,
                fontSize = type.title.fontSize,
                lineHeight = type.title.lineHeight,
                overflow = TextOverflow.Ellipsis,
                maxLines = 2,
                style = MaterialTheme.typography.body1,
                highlightKeywords = highlightKeywords
            )
        }
        if (showSummary) {
            HighlightText(
                text = abstractText.emoticonString,
                color = ExtendedTheme.colors.text,
                fontSize = type.summary.fontSize,
                lineHeight = type.summary.lineHeight,
                lineSpacing = 0.sp,
                textAlign = TextAlign.Start,
                overflow = TextOverflow.Ellipsis,
                maxLines = maxLines,
                style = MaterialTheme.typography.body1,
                highlightKeywords = highlightKeywords
            )
        }
    }
}

@Composable
fun FeedCardPlaceholder() = com.huanchengfly.tieba.post.ui.widgets.compose.states.FeedSkeleton()

@Composable
fun ForumInfoChip(
    imageUriProvider: () -> String?,
    nameProvider: () -> String,
    onClick: () -> Unit,
) {
    val imageUri = imageUriProvider()
    val name = nameProvider()
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val colors = androidx.compose.material3.MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .clip(if (glass) FlowGlassShapes.control else FlowShapes.pill)
            .background(if (glass) colors.surfaceContainerLow else colors.secondaryContainer)
            .debounceClickable(onClick = onClick)
            .padding(start = if (imageUri == null) FlowSpacing.postPadding else FlowSpacing.small,
                end = FlowSpacing.postPadding, top = FlowSpacing.small, bottom = FlowSpacing.small),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        imageUri?.let {
            Avatar(
                data = imageUri,
                contentDescription = stringResource(id = R.string.forum_portrait),
                modifier = Modifier.size(feedStyle.actionIcon),
                shape = CircleShape
            )
        }
        Text(
            text = name.asForumDisplayName(),
            style = MaterialTheme.typography.body2.merge(feedStyle.count),
            color = if (glass) colors.primary else colors.onSecondaryContainer,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun MediaPlaceholder(
    icon: @Composable () -> Unit,
    text: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .clip(if (LocalFlowDesign.current == FlowDesign.Glass) FlowGlassShapes.control else FlowShapes.control)
            .background(ExtendedTheme.colors.chip)
            .clickable(
                enabled = onClick != null
            ) { onClick?.invoke() }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ProvideContentColor(color = ExtendedTheme.colors.onChip) {
            Box(
                modifier = Modifier.size(16.dp),
            ) {
                icon()
            }
            ProvideTextStyle(
                value = MaterialTheme.typography.subtitle2,
                content = text
            )
        }
    }
}

@Composable
private fun ThreadMedia(
    forumId: Long,
    forumName: String,
    threadId: Long,
    transitionId: Long = threadId,
    preferPreview: Boolean = false,
    modifier: Modifier = Modifier,
    medias: ImmutableList<ImmutableHolder<Media>> = persistentListOf(),
    videoInfo: ImmutableHolder<VideoInfo>? = null,
) {
    val context = LocalContext.current

    val mediaCount = remember(medias) {
        medias.size
    }
    val hasPhoto = remember(mediaCount) { mediaCount > 0 }
    val isSinglePhoto = remember(mediaCount) { mediaCount == 1 }

    val hideMedia = context.appPreferences.hideMedia

    val hasMedia = remember(hasPhoto, videoInfo) {
        hasPhoto || videoInfo != null
    }

    if (hasMedia) {
        val glassMedia = LocalFlowDesign.current == FlowDesign.Glass
        val mediaShape = if (glassMedia) FlowGlassShapes.item else FlowShapes.postMedia
        val showPhotoPair = mediaCount == 2 && videoInfo == null && !hideMedia
        val bleed = if (showPhotoPair) 0.dp else LocalMediaBleed.current
        BoxWithConstraints(modifier = modifier.layout { measurable, constraints ->
            val inset = bleed.roundToPx()
            val item = measurable.measure(constraints.offset(horizontal = inset * 2))
            layout(constraints.constrainWidth(item.width - inset * 2), item.height) {
                item.placeRelative(-inset, 0)
            }
        }.fillMaxWidth()) {
            if (videoInfo != null) {
                if (hideMedia) {
                    MediaPlaceholder(
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.OndemandVideo,
                                contentDescription = stringResource(id = R.string.desc_video)
                            )
                        },
                        text = {
                            Text(text = stringResource(id = R.string.desc_video))
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Box(
                        modifier = Modifier.clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        )
                    ) {
                        VideoPlayer(
                            videoUrl = videoInfo.get { videoUrl },
                            thumbnailUrl = videoInfo.get { thumbnailUrl },
                            previewDurationSeconds = videoInfo.get { videoDuration },
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .clip(mediaShape)
                        )
                    }
                }
            } else if (hasPhoto) {
                val first = medias.first().get()
                val sourceRatio = if (first.width > 0 && first.height > 0) first.width.toFloat() / first.height else 0f


                if (hideMedia) {
                    val photoViewData = remember(
                        medias, forumId, forumName, threadId
                    ) {
                        getPhotoViewData(
                            medias = medias.map { it.get() },
                            forumId = forumId,
                            forumName = forumName,
                            threadId = threadId,
                            index = 0
                        )
                    }
                    MediaPlaceholder(
                        icon = {
                            Icon(
                                imageVector = if (isSinglePhoto) Icons.Rounded.Photo else Icons.Rounded.PhotoLibrary,
                                contentDescription = stringResource(id = R.string.desc_photo)
                            )
                        },
                        text = {
                            Text(text = stringResource(id = R.string.btn_open_photos, mediaCount))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            context.goToActivity<PhotoViewActivity> {
                                putExtra(
                                    PhotoViewActivity.EXTRA_PHOTO_VIEW_DATA,
                                    photoViewData
                                )
                            }
                        }
                    )
                } else {
                    val photos = remember(medias) { medias.map { it.get() } }
                    PostPhotoGrid(maxWidth, mediaCount, sourceRatio, { index ->
                        val media = medias[index]
                        if (preferPreview) media.get { srcPic }.ifBlank { media.url } else media.url
                    }, sharedId = transitionId) { index ->
                        remember(index, photos, forumId, forumName, threadId) {
                            getPhotoViewData(photos, forumId, forumName, threadId, index)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ThreadMedia(
    item: ImmutableHolder<ThreadInfo>,
    modifier: Modifier = Modifier,
) {
    ThreadMedia(
        forumId = item.get { forumId },
        forumName = item.get { forumName },
        threadId = item.get { threadId },
        transitionId = item.get { id },
        medias = item.getImmutableList { media },
        videoInfo = item.get { videoInfo }?.wrapImmutable(),
        modifier = modifier,
    )
}

@Composable
internal fun Modifier.quotedPost(instant: Boolean = false, onClick: () -> Unit): Modifier {
    val interaction = if (instant) Modifier.clickable(onClick = onClick) else Modifier.debounceClickable(onClick = onClick)
    val colors = androidx.compose.material3.MaterialTheme.colorScheme
    if (LocalFlowDesign.current == FlowDesign.Pixel) {
        return fillMaxWidth().clip(FlowShapes.item).background(colors.surfaceContainerHighest)
            .then(interaction).padding(FlowSpacing.postPadding)
    }
    return fillMaxWidth().clip(FlowGlassShapes.control).background(colors.surfaceContainerLow)
        .drawBehind {
            val rail = FlowSpacing.replyRail.toPx()
            val x = if (layoutDirection == androidx.compose.ui.unit.LayoutDirection.Ltr) 0f else size.width - rail
            drawRect(colors.primary.copy(alpha = .65f), androidx.compose.ui.geometry.Offset(x, 0f),
                androidx.compose.ui.geometry.Size(rail, size.height))
        }
        .then(interaction)
        .padding(horizontal = FlowSpacing.postPadding, vertical = FlowSpacing.medium)
}

@Composable
fun OriginThreadCard(
    originThreadInfo: ImmutableHolder<OriginThreadInfo>,
    modifier: Modifier = Modifier,
) {
    val contentRenders = remember(originThreadInfo) { originThreadInfo.get { content.renders } }
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column {
            contentRenders.fastForEach {
                it.Render()
            }
        }
        ThreadMedia(
            forumId = originThreadInfo.get { fid },
            forumName = originThreadInfo.get { fname },
            threadId = originThreadInfo.get { tid.toLong() },
            medias = originThreadInfo.getImmutableList { media },
            videoInfo = originThreadInfo.get { video_info }?.wrapImmutable()
        )
    }
}

@Composable
private fun ThreadForumInfo(
    item: ImmutableHolder<ThreadInfo>,
    onClick: (SimpleForum) -> Unit,
) {
    val hasForumInfo = remember(item) { item.isNotNull { forumInfo } }
    if (hasForumInfo) {
        val forumInfo = remember(item) { item.getImmutable { forumInfo!! } }
        ThreadForumInfo(
            forumName = forumInfo.get { name },
            forumAvatar = forumInfo.get { avatar },
            onClick = { onClick(forumInfo.get()) }
        )
    }
}

@Composable
private fun ThreadForumInfo(
    forumName: String,
    forumAvatar: String?,
    onClick: () -> Unit,
) {
    val resolvedAvatar = rememberForumAvatar(forumName, forumAvatar)
    val hasForum = remember(forumName) { forumName.isNotBlank() }
    if (hasForum) {
        ForumInfoChip(
            imageUriProvider = { resolvedAvatar },
            nameProvider = { forumName },
            onClick = onClick
        )
    }
}


@Composable
@JvmName("FeedCardForThreadInfo")
fun FeedCard(
    item: ImmutableHolder<ThreadInfo>,
    onClick: (ThreadInfo) -> Unit,
    onAgree: (ThreadInfo) -> Unit,
    modifier: Modifier = Modifier,
    onClickReply: (ThreadInfo) -> Unit = {},
    onClickUser: (User) -> Unit = {},
    onClickForum: (SimpleForum) -> Unit = {},
    onClickOriginThread: (OriginThreadInfo) -> Unit = {},
    featured: Boolean = false,
    authorFirst: Boolean = false,
    discoverySurface: Boolean = false,
    dislikeAction: @Composable () -> Unit = {},
) {
    val imageCount = item.get { media.size }
    val showForumName = !authorFirst && (discoverySurface || LocalContext.current.appPreferences.feedCardShowForumName)
    val metadata: @Composable () -> Unit = {
            // 吧名模式：头部显示所在吧而非作者（issue #13）
            val author = remember(item) { item.getNullableImmutable { author } }
            if (showForumName) {
                val forumInfo = remember(item) { item.getNullableImmutable { forumInfo } }
                ForumHeader(
                    forumName = forumInfo?.get { name } ?: item.get { forumName },
                    forumAvatar = forumInfo?.get { avatar },
                    showForumStats = discoverySurface,
                    followers = forumInfo?.get { memberNum } ?: 0,
                    posts = forumInfo?.get { postNum } ?: 0,
                    time = item.get { lastTimeInt },
                    region = author?.get { ip_address }.orEmpty(),
                    onClick = {
                        forumInfo?.let { onClickForum(it.get()) }
                    },
                ) {
                    dislikeAction()
                }
            } else {
                author?.let {
                    UserHeader(
                        userProvider = { it },
                        timeProvider = { item.get { lastTimeInt } },
                        onClick = {
                            onClickUser(it.get())
                        },
                    ) { dislikeAction() }
                }
            }
    }
    Card(
        discoverySurface = discoverySurface,
        header = { metadata() },
        content = {
            ThreadContent(
                transitionId = item.get { id },
                title = item.get { title },
                abstractText = item.get { abstractText },
                tabName = item.get { tabName },
                showTitle = item.get { isNoTitle != 1 && title.isNotBlank() },
                showAbstract = item.get { abstractText.isNotBlank() },
                isGood = item.get { isGood == 1 },
                maxLines = if (imageCount == 0) 2 else 3,
                featured = featured,
            )

            ThreadMedia(item)

            item.getNullableImmutable { origin_thread_info }
                .takeIf { item.get { is_share_thread } == 1 }?.let {
                    OriginThreadCard(
                        originThreadInfo = it,
                        modifier = Modifier
                            .quotedPost { onClickOriginThread(it.get()) }
                    )
                }

            // 吧名模式下头部已展示所在吧，底部吧信息条隐藏
            if (!showForumName) {
                ThreadForumInfo(item = item, onClick = onClickForum)
            }
        },
        action = {
            FeedActions(
                threadId = item.get { id }.toString(),
                title = item.get { title },
                shares = item.get { shareNum }.toString(),
                replies = item.get { replyNum }.toString(),
                likes = item.get { agreeNum }.toString(),
                liked = item.get { agree?.hasAgree == 1 },
                onReply = { onClickReply(item.get()) },
                onLike = { onAgree(item.get()) },
            )
        },
        onClick = { onClick(item.get()) },
        modifier = modifier,
    )
}


@Composable
@JvmName("FeedCardForThreadBean")
fun FeedCard(
    item: ImmutableHolder<ThreadBean>,
    onClick: (ThreadBean) -> Unit,
    onAgree: (ThreadBean) -> Unit,
    modifier: Modifier = Modifier,
    onClickReply: (ThreadBean) -> Unit = {},
    onClickUser: (id: Long) -> Unit = {},
    onClickForum: (name: String) -> Unit = {},
    onClickOriginThread: (OriginThreadInfo) -> Unit = {},
    discoverySurface: Boolean = false,
) {
    val context = LocalContext.current
    val photos = remember(item) {
        item.get { threadInfo.media }.mapNotNull { image ->
            val preview = image.smallPic.ifBlank { image.bigPic.ifBlank { image.waterPic } }
            if (preview.isBlank()) return@mapNotNull null
            wrapImmutable(Media(
                srcPic = preview,
                bigPic = image.bigPic.ifBlank { image.waterPic.ifBlank { preview } },
                width = image.width.toIntOrNull()?.coerceAtLeast(0) ?: 0,
                height = image.height.toIntOrNull()?.coerceAtLeast(0) ?: 0,
                isLongPic = image.isLongPic,
            ))
        }.toImmutableList()
    }
    val showForumName = discoverySurface || context.appPreferences.feedCardShowForumName
    Card(
        discoverySurface = discoverySurface,
        header = {
            // 吧名模式：头部显示所在吧而非作者（issue #13）
            if (showForumName) {
                ForumHeader(
                    forumName = item.get { threadInfo.forumName },
                    forumAvatar = item.get { threadInfo.avatar },
                    showForumStats = discoverySurface,
                    time = item.get { threadInfo.createTime.toInt() },
                    onClick = { onClickForum(item.get { threadInfo.forumName }) },
                )
            } else {
                UserHeader(
                    nameProvider = { item.get { threadInfo.author.name }.orEmpty() },
                    nameShowProvider = { item.get { threadInfo.author.showNickName } },
                    portraitProvider = { item.get { threadInfo.author.portrait } },
                    timeProvider = { item.get { threadInfo.createTime.toInt() } },
                    onClick = {
                        onClickUser(item.get { threadInfo.userId })
                    },
                )
            }
        },
        content = {
            ThreadContent(
                transitionId = item.get { threadInfo.threadId },
                title = item.get { threadInfo.title.orEmpty() },
                abstractText = item.get { threadInfo.abstractText },
                showTitle = item.get { threadInfo.title?.isNotBlank() == true },
                showAbstract = item.get { threadInfo.abstractText.isNotBlank() },
            )

            ThreadMedia(
                forumId = item.get { threadInfo.forumId },
                forumName = item.get { threadInfo.forumName },
                threadId = item.get { threadInfo.threadId },
                medias = photos,
            )
            // 吧名模式下头部已展示所在吧，底部吧信息条隐藏
            if (!showForumName) {
                ThreadForumInfo(
                    forumName = item.get { threadInfo.forumName },
                    forumAvatar = item.get { threadInfo.avatar },
                    onClick = { onClickForum(item.get { threadInfo.forumName }) }
                )
            }
        },
        action = {
            FeedActions(
                threadId = item.get { threadInfo.id }.toString(),
                title = item.get { threadInfo.title },
                shares = item.get { threadInfo.shareNum }.toString(),
                replies = item.get { threadInfo.replyNum }.toString(),
                likes = item.get { threadInfo.agreeNum }.toString(),
                liked = item.get { threadInfo.agree.hasAgree == 1 },
                onReply = { onClickReply(item.get()) },
                onLike = { onAgree(item.get()) },
            )
        },
        onClick = { onClick(item.get()) },
        modifier = modifier,
    )
}

@Composable
fun FeedCard(
    item: ImmutableHolder<PostInfoList>,
    onClick: (PostInfoList) -> Unit,
    onAgree: (PostInfoList) -> Unit,
    modifier: Modifier = Modifier,
    onClickReply: (PostInfoList) -> Unit = {},
    onClickUser: (id: Long) -> Unit = {},
    onClickForum: (name: String) -> Unit = {},
    onClickOriginThread: (OriginThreadInfo) -> Unit = {},
    profileCard: Boolean = false,
    profileAuthorName: String = "",
    profileAuthorPortrait: String = "",
    headerAction: @Composable () -> Unit = {},
) {
    Card(
        discoverySurface = profileCard,
        header = {
            // 吧名模式：头部显示所在吧而非作者（issue #13）
            if (!profileCard && LocalContext.current.appPreferences.feedCardShowForumName) {
                ForumHeader(
                    forumName = item.get { forum_name },
                    forumAvatar = null,
                    onClick = { onClickForum(item.get { forum_name }) },
                ) { headerAction() }
            } else {
                UserHeader(
                    nameProvider = { item.get { user_name }.ifBlank { profileAuthorName } },
                    nameShowProvider = { item.get { name_show }.ifBlank { profileAuthorName } },
                    portraitProvider = { item.get { user_portrait }.ifBlank { profileAuthorPortrait } },
                    timeProvider = { item.get { create_time } },
                    onClick = {
                        onClickUser(item.get { user_id })
                    },
                ) { headerAction() }
            }
        },
        content = {
            ThreadContent(
                transitionId = item.get { thread_id },
                title = item.get { title },
                abstractText = item.get { abstractText },
                showTitle = item.get { is_ntitle != 1 && title.isNotBlank() },
                showAbstract = item.get { abstractText.isNotBlank() },
            )

            ThreadMedia(
                forumId = item.get { forum_id },
                forumName = item.get { forum_name },
                threadId = item.get { thread_id },
                medias = item.getImmutableList { media },
                preferPreview = profileCard,
                videoInfo = item.getNullableImmutable { video_info }
            )

            item.getNullableImmutable { origin_thread_info }
                .takeIf { item.get { is_share_thread } == 1 }?.let {
                    OriginThreadCard(
                        originThreadInfo = it,
                        modifier = Modifier
                            .quotedPost { onClickOriginThread(it.get()) }
                    )
                }

            // 吧名模式下头部已展示所在吧，底部吧信息条隐藏
            if (profileCard || !LocalContext.current.appPreferences.feedCardShowForumName) {
                ThreadForumInfo(
                    forumName = item.get { forum_name },
                    forumAvatar = null,
                    onClick = { onClickForum(item.get { forum_name }) }
                )
            }
        },
        action = {
            FeedActions(
                threadId = item.get { thread_id }.toString(),
                title = item.get { title },
                shares = item.get { share_num }.toString(),
                replies = item.get { reply_num }.toString(),
                likes = item.get { agree_num }.toString(),
                liked = item.get { agree?.hasAgree == 1 },
                onReply = { onClickReply(item.get()) },
                onLike = { onAgree(item.get()) },
            )
        },
        onClick = { onClick(item.get()) },
        modifier = modifier,
    )
}

@Composable
fun VideoPlayer(
    videoUrl: String,
    thumbnailUrl: String,
    modifier: Modifier = Modifier,
    title: String = "",
    previewDurationSeconds: Int = 0,
) {
    val context = LocalContext.current
    val systemUIBarsTweaker = rememberSystemUIBarsTweaker()
    // 全屏回调触发时控制器可能尚未赋值完成，经 holder 取最新引用
    val controllerHolder = remember { mutableStateOf<VideoPlayerController?>(null) }
    val videoPlayerController = rememberVideoPlayerController(
        source = VideoPlayerSource.Network(videoUrl),
        thumbnailUrl = thumbnailUrl,
        fullScreenModeChangedListener = object : OnFullScreenModeChangedListener {
            override fun onFullScreenModeChanged(isFullScreen: Boolean) {
                Log.i("VideoPlayer", "onFullScreenModeChanged $isFullScreen")
                systemUIBarsTweaker.tweakStatusBarVisibility(!isFullScreen)
                systemUIBarsTweaker.tweakNavigationBarVisibility(!isFullScreen)
                // 竖版视频全屏保持竖屏，横版视频才转横屏（issue #9）
                val videoSize = controllerHolder.value?.state?.value?.videoSize
                if (isFullScreen) {
                    context.findActivity()?.requestedOrientation =
                        if (videoSize != null && videoSize.second > videoSize.first) {
                            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                        } else {
                            ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                        }
                } else {
                    context.findActivity()?.requestedOrientation =
                        ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                }
            }
        }
    )
    LaunchedEffect(videoPlayerController) {
        controllerHolder.value = videoPlayerController
    }
    val playback = videoPlayerController as DefaultVideoPlayerController
    val fullScreen by playback.collect { isFullScreen }
    // The two windows only own their rendering surfaces. Keep playback alive across swaps.
    DisposableEffect(videoPlayerController) {
        playback.initialize()
        onDispose { videoPlayerController.release() }
    }
    val playerContent: @Composable (Modifier) -> Unit = { bounds ->
        com.huanchengfly.tieba.post.ui.widgets.compose.video.VideoPlayer(
            videoPlayerController = videoPlayerController,
            modifier = bounds,
            backgroundColor = if (fullScreen) Color.Black else Color.Transparent,
            previewDurationSeconds = previewDurationSeconds
        )
    }
    if (fullScreen) {
        Spacer(modifier)
        FullScreen { playerContent(Modifier.fillMaxSize()) }
    } else {
        playerContent(modifier)
    }
}

@Preview("FeedCardPreview")
@Composable
fun FeedCardPreview() {
    FeedCard(
        item = wrapImmutable(
            ThreadInfo(
                title = "预览",
                author = User(),
                lastTimeInt = (System.currentTimeMillis() / 1000).toInt()
            )
        ),
        onClick = {},
        onAgree = {},
        modifier = Modifier.background(ExtendedTheme.colors.card)
    )
}





@Composable
private fun feedSubtitle(glass: Boolean, time: Int, region: String): (@Composable () -> Unit)? {
    if (!glass || (time <= 0 && region.isBlank())) return null
    val context = LocalContext.current
    val caption = listOfNotNull(
        if (time > 0) DateTimeUtils.getRelativeTimeString(context, time.toString()) else null,
        region.takeIf { it.isNotBlank() }
    ).joinToString(" \u00b7 ")
    return {
        Text(caption, fontSize = FlowPostType.metadata, color = ExtendedTheme.colors.textSecondary,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
internal fun PostPhotoGrid(
    maxWidth: Dp,
    mediaCount: Int,
    sourceRatio: Float,
    url: (Int) -> String,
    sharedId: Long = 0L,
    viewer: @Composable (Int) -> com.huanchengfly.tieba.post.models.PhotoViewData,
) {
    if (mediaCount <= 0) return
    val isSinglePhoto = mediaCount == 1
    val glassMedia = LocalFlowDesign.current == FlowDesign.Glass
    val mediaShape = if (glassMedia) FlowGlassShapes.item else FlowShapes.postMedia
    val dim = if (ExtendedTheme.colors.isNightMode && !LocalContext.current.appPreferences.imageDarkenWhenNightMode) 0.10f else 0f
    var decodedRatio by androidx.compose.runtime.saveable.rememberSaveable(url(0)) { mutableStateOf(0f) }
    val firstRatio = if (sourceRatio > 0f) sourceRatio else decodedRatio
    val preview = feedPhotoPreview(sourceRatio, decodedRatio)
    val showMediaCount = min(mediaCount, 9)
    val hasMoreMedia = mediaCount > showMediaCount
    val gap = if (glassMedia) FlowSpacing.mediaGap else FlowSpacing.small
    val columns = if (showMediaCount == 4) 2 else 3
    val tileSize = (maxWidth - gap * (columns - 1)) / columns
    val previewWidth = if (isSinglePhoto) {
        // Bound tall previews without introducing a second crop or changing the full-size viewer.
        val maxPreviewHeight = (androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp.dp * .30f)
            .coerceIn(156.dp, 260.dp)
        minOf(tileSize * 2 + gap, maxPreviewHeight * preview.ratio)
    } else maxWidth

    @Composable
    fun Photo(index: Int, tileModifier: Modifier) {
        val data = viewer(index)
        val first = index == 0 && sharedId > 0L
        val picId = data.data?.takeUnless { it.originUrl.isNullOrBlank() }?.picId.orEmpty()
        val cachedTile = remember(sharedId, picId) { ThreadPhotoPreviews.cacheKey(sharedId, picId) }
        if (first) androidx.compose.runtime.LaunchedEffect(sharedId, picId, firstRatio) {
            ThreadPhotoPreviews.save(sharedId, picId, firstRatio)
        }
        NetworkImage(
            previewCacheKey = cachedTile,
            onCached = if (sharedId > 0L) ({ key ->
                if (first) ThreadPhotoPreviews.save(sharedId, picId, firstRatio, key)
                else ThreadPhotoPreviews.saveTile(sharedId, picId, key)
            }) else null,
            imageUri = url(index),
            contentDescription = stringResource(if (isSinglePhoto && preview.cropped) R.string.flow_view_full_image else R.string.desc_photo),
            modifier = tileModifier.sharedThreadBounds(if (first) sharedId else 0L, ThreadPart.Photo)
                .focusable().drawWithContent {
                drawContent()
                if (dim > 0f) drawRect(Color.Black.copy(alpha = dim))
            },
            photoViewData = data,
            contentScale = ContentScale.Crop,
            showRetry = true,
            onDecodedSize = if (isSinglePhoto && sourceRatio <= 0f) ({ size ->
                if (size.width > 0 && size.height > 0) decodedRatio = size.width.toFloat() / size.height
            }) else null,
            enablePreview = true,
        )
    }

    Box(Modifier.width(previewWidth).pixelPhotoEdge(mediaShape).clip(mediaShape)) {
        if (isSinglePhoto) {
            Photo(0, Modifier.fillMaxWidth().aspectRatio(preview.ratio))
            if (preview.cropped) {
                // The underlying image owns the full hit area and the viewer action.
                val scheme = androidx.compose.material3.MaterialTheme.colorScheme
                androidx.compose.material3.Text(
                    text = stringResource(R.string.flow_view_full_image),
                    style = androidx.compose.material3.MaterialTheme.typography.labelMedium,
                    color = if (glassMedia) Color.White else scheme.inverseOnSurface,
                    modifier = Modifier.align(Alignment.BottomEnd).padding(FlowSpacing.medium)
                        .background(
                            if (glassMedia) Color.Black.copy(alpha = .76f) else scheme.inverseSurface,
                            if (glassMedia) FlowGlassShapes.control else CircleShape
                        )
                        .padding(horizontal = FlowSpacing.medium, vertical = FlowSpacing.small),
                )
            }
        } else {
            val rows = remember(showMediaCount, glassMedia) { feedPhotoRows(showMediaCount, glassMedia) }
            Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                rows.forEach { row ->
                    val rowHeight = if (row.size == 2 && rows.size > 1 && columns == 3)
                        (previewWidth - gap) * 0.375f else (previewWidth - gap * (row.size - 1)) / row.size
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
                        row.forEach { index ->
                            Box(Modifier.weight(1f).height(rowHeight)) {
                                Photo(index, Modifier.fillMaxSize())
                                if (hasMoreMedia && index == showMediaCount - 1) {
                                    Box(
                                        Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text("+${mediaCount - showMediaCount}", color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
