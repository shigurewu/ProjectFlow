package com.huanchengfly.tieba.post.ui.widgets.compose

import com.huanchengfly.tieba.post.ui.designsystem.glass.GlassSearchSurface
import com.huanchengfly.tieba.post.ui.theme.flow.GlassSymbols
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.unit.sp
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import com.huanchengfly.tieba.post.ui.theme.flow.FlowSpacing
import com.huanchengfly.tieba.post.ui.theme.flow.feedStyle
import com.huanchengfly.tieba.post.ui.theme.flow.FlowGlassShapes
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Icon
import androidx.compose.material.LocalContentColor
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.api.models.SearchThreadBean
import com.huanchengfly.tieba.post.ui.common.PbContentText
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.utils.DateTimeUtils
import com.huanchengfly.tieba.post.utils.StringUtil
import com.huanchengfly.tieba.post.utils.StringUtil.buildAnnotatedStringWithUser
import com.huanchengfly.tieba.post.utils.appPreferences
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList

@Composable
fun QuotePostCard(
    quotePostInfo: SearchThreadBean.PostInfo,
    mainPost: SearchThreadBean.MainPost,
    onMainPostClick: (SearchThreadBean.MainPost) -> Unit,
    modifier: Modifier = Modifier,
    medias: ImmutableList<SearchThreadBean.MediaInfo> = persistentListOf(),
    keyword: String? = null,
) {
    val quoteContentString = remember(quotePostInfo) {
        buildAnnotatedStringWithUser(
            quotePostInfo.user.userId,
            quotePostInfo.user.userName ?: "",
            quotePostInfo.user.showNickname,
            quotePostInfo.content
        )
    }
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(FlowSpacing.medium)
    ) {
        HighlightText(
            text = quoteContentString,
            style = MaterialTheme.typography.body2.merge(feedStyle.summary),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            highlightKeywords = (keyword?.split(" ") ?: emptyList()).toImmutableList()
        )
        MainPostCard(
            mainPost = mainPost,
            modifier = Modifier.quotedPost(instant = true) { onMainPostClick(mainPost) },
            medias = medias,
            keyword = keyword
        )
    }
}

@Composable
fun MainPostCard(
    mainPost: SearchThreadBean.MainPost,
    modifier: Modifier = Modifier,
    medias: ImmutableList<SearchThreadBean.MediaInfo> = persistentListOf(),
    keyword: String? = null,
) {
    val titleString = remember(mainPost) {
        buildAnnotatedStringWithUser(
            mainPost.user.userId,
            mainPost.user.userName ?: "",
            mainPost.user.showNickname,
            mainPost.title
        )
    }
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(FlowSpacing.small)
    ) {
        HighlightText(
            text = titleString,
            style = MaterialTheme.typography.subtitle2.merge(feedStyle.title),
            fontWeight = feedStyle.title.fontWeight,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            highlightKeywords = (keyword?.split(" ") ?: emptyList()).toImmutableList()
        )
        if (mainPost.content.isNotBlank()) {
            PbContentText(
                text = mainPost.content,
                style = MaterialTheme.typography.body2.merge(feedStyle.summary),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        SearchMedia(medias = medias)
    }
}

@Composable
fun SearchThreadList(
    data: ImmutableList<SearchThreadBean.ThreadInfoBean>,
    lazyListState: LazyListState,
    onItemClick: (SearchThreadBean.ThreadInfoBean) -> Unit,
    onItemUserClick: (SearchThreadBean.UserInfoBean) -> Unit,
    onItemForumClick: (SearchThreadBean.ForumInfo) -> Unit,
    modifier: Modifier = Modifier,
    onQuotePostClick: (SearchThreadBean.PostInfo) -> Unit = {},
    onMainPostClick: (SearchThreadBean.MainPost) -> Unit = {},
    hideForum: Boolean = false,
    searchKeyword: String? = null,
    header: LazyListScope.() -> Unit = {},
) {
    MyLazyColumn(
        state = lazyListState,
        modifier = modifier
    ) {
        header()
        itemsIndexed(data) { index, item ->
            if (index > 0) {
                androidx.compose.foundation.layout.Spacer(Modifier.heightIn(min = feedCardListSpacing()))
            }
            SearchThreadItem(
                item = item,
                onClick = onItemClick,
                onUserClick = onItemUserClick,
                onForumClick = onItemForumClick,
                onQuotePostClick = onQuotePostClick,
                onMainPostClick = onMainPostClick,
                hideForum = hideForum,
                searchKeyword = searchKeyword
            )
        }
    }
}

@Composable
fun SearchThreadUserHeader(
    user: SearchThreadBean.UserInfoBean,
    time: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    UserHeader(
        avatar = {
            Avatar(
                data = StringUtil.getAvatarUrl(user.portrait),
                size = Sizes.Small,
                contentDescription = null
            )
        },
        name = {
            Text(
                text = StringUtil.getUsernameAnnotatedString(
                    LocalContext.current,
                    user.userName.orEmpty(),
                    user.showNickname,
                    color = LocalContentColor.current
                )
            )
        },
        desc = {
            Text(
                text = DateTimeUtils.getRelativeTimeString(LocalContext.current, time)
            )
        },
        onClick = onClick,
        modifier = modifier
    )
}

@Composable
fun SearchThreadItem(
    item: SearchThreadBean.ThreadInfoBean,
    onClick: (SearchThreadBean.ThreadInfoBean) -> Unit,
    onUserClick: (SearchThreadBean.UserInfoBean) -> Unit,
    onForumClick: (SearchThreadBean.ForumInfo) -> Unit,
    modifier: Modifier = Modifier,
    onQuotePostClick: (SearchThreadBean.PostInfo) -> Unit = {},
    onMainPostClick: (SearchThreadBean.MainPost) -> Unit = {},
    hideForum: Boolean = false,
    searchKeyword: String? = null,
) {
    val navigator = com.huanchengfly.tieba.post.ui.page.LocalNavigator.current
    Card(
        discoverySurface = true,
        modifier = modifier,
        header = {
            SearchThreadUserHeader(
                user = item.user,
                time = item.time,
                onClick = { onUserClick(item.user) }
            )
        },
        content = {
            ThreadContent(
                title = item.title,
                abstractText = item.content,
                showTitle = item.mainPost == null && item.title.isNotBlank(),
                showAbstract = item.content.isNotBlank(),
                maxLines = 2,
                highlightKeywords = (searchKeyword?.split(" ") ?: emptyList()).toImmutableList(),
            )
            if (item.mainPost != null) {
                if (item.postInfo != null) {
                    QuotePostCard(
                        quotePostInfo = item.postInfo,
                        mainPost = item.mainPost,
                        onMainPostClick = onMainPostClick,
                        modifier = Modifier.fillMaxWidth().clickable { onQuotePostClick(item.postInfo) },
                        medias = item.media.toImmutableList(),
                        keyword = searchKeyword
                    )
                } else {
                    MainPostCard(
                        mainPost = item.mainPost,
                        modifier = Modifier.quotedPost(instant = true) { onMainPostClick(item.mainPost) },
                        medias = item.media.toImmutableList(),
                        keyword = searchKeyword
                    )
                }
            } else {
                SearchMedia(medias = item.media.toImmutableList())
            }
            if (!hideForum && item.forumName.isNotEmpty()) {
                ForumInfoChip(
                    imageUriProvider = { item.forumInfo.avatar },
                    nameProvider = { item.forumName }
                ) {
                    onForumClick(item.forumInfo)
                }
            }
        },
        action = {
            FeedActions(
                threadId = item.tid, title = item.title,
                shares = item.shareNum, replies = item.postNum, likes = item.likeNum,
                liked = false,
                onReply = {
                    item.tid.toLongOrNull()?.let { id ->
                        navigator.navigate(com.huanchengfly.tieba.post.ui.page.destinations.ThreadPageDestination(
                            threadId = id, scrollToReply = true
                        ))
                    }
                },
                onLike = null,
            )
        },
        onClick = { onClick(item) },
    )
}

@Composable
fun SearchMedia(
    medias: ImmutableList<SearchThreadBean.MediaInfo>,
    modifier: Modifier = Modifier,
) {
    if (LocalContext.current.appPreferences.hideMedia) return
    val photos = remember(medias) {
        medias.filter { it.type == "pic" }.mapNotNull { pic ->
            val url = listOfNotNull(pic.bigPic, pic.waterPic, pic.smallPic, pic.src)
                .firstOrNull { it.isNotBlank() } ?: return@mapNotNull null
            pic to url
        }.mapIndexed { index, (pic, url) ->
            com.huanchengfly.tieba.post.models.PicItem(
                picId = com.huanchengfly.tieba.post.utils.ImageUtil.getPicId(url),
                picIndex = index + 1, url = url, originUrl = url,
                showOriginBtn = false, originSize = 0,
                width = pic.width.toIntOrNull()?.coerceAtLeast(0) ?: 0,
                height = pic.height.toIntOrNull()?.coerceAtLeast(0) ?: 0,
            )
        }
    }
    val first = photos.firstOrNull() ?: return
    val ratio = if (first.height > 0) first.width.toFloat() / first.height else 0f
    androidx.compose.foundation.layout.BoxWithConstraints(modifier.fillMaxWidth()) {
        PostPhotoGrid(maxWidth, photos.size, ratio, { photos[it].url }) { index ->
            remember(photos, index) {
                com.huanchengfly.tieba.post.models.PhotoViewData(picItems = photos, index = index)
            }
        }
    }
}

@Composable
fun SearchBox(
    keyword: String,
    onKeywordChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    onKeywordSubmit: (String) -> Unit = {},
    placeholder: @Composable () -> Unit = {},
    prependIcon: @Composable () -> Unit = {},
    appendIcon: @Composable () -> Unit = {},
    focusRequester: FocusRequester = remember { FocusRequester() },
    shape: Shape = CircleShape,
    color: Color = androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerHigh,
    contentColor: Color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
    elevation: Dp = 0.dp,
    showClearWhenUnfocused: Boolean = false,
) {
    if (LocalFlowDesign.current == FlowDesign.Glass) {
        GlassSearchField(keyword, onKeywordChange, onKeywordSubmit, modifier, placeholder,
            prependIcon, appendIcon, focusRequester, showClearWhenUnfocused)
        return
    }
    val isKeywordNotEmpty = remember(keyword) { keyword.isNotEmpty() }
    var isFocused by remember { mutableStateOf(false) }
    Surface(
        modifier = modifier,
        shape = shape,
        color = color,
        contentColor = contentColor,
        border = if (ExtendedTheme.colors.isNightMode) {
            androidx.compose.foundation.BorderStroke(0.5.dp, ExtendedTheme.colors.divider)
        } else null,
        elevation = elevation
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            prependIcon()
            BaseTextField(
                value = keyword,
                onValueChange = {
                    onKeywordChange(it)
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Search,
                ),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        onKeywordSubmit(keyword)
                    }
                ),
                placeholder = placeholder,
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(1f)
                    .focusRequester(focusRequester)
                    .onFocusEvent {
                        isFocused = it.isFocused
                    }
            )
            appendIcon()
            AnimatedVisibility(visible = isKeywordNotEmpty && (isFocused || showClearWhenUnfocused)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp).clip(CircleShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = LocalIndication.current,
                                role = Role.Button
                            ) { onKeywordChange("") },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Clear,
                            contentDescription = stringResource(id = R.string.button_clear)
                        )
                    }
                }
            }
            AnimatedVisibility(visible = isKeywordNotEmpty) {
                Box(
                    modifier = Modifier
                        .size(44.dp).clip(CircleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = LocalIndication.current,
                            role = Role.Button
                        ) { onKeywordSubmit(keyword) },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = stringResource(id = R.string.button_search)
                    )
                }
            }
        }
    }
}
@Composable
private fun GlassSearchField(
    query: String, change: (String) -> Unit, submit: (String) -> Unit,
    modifier: Modifier, hint: @Composable () -> Unit, leading: @Composable () -> Unit,
    trailing: @Composable () -> Unit, focus: FocusRequester, alwaysClear: Boolean
) {
    val palette = androidx.compose.material3.MaterialTheme.colorScheme
    var focused by remember { mutableStateOf(false) }
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        ProvideContentColor(palette.onSurface) { leading() }
        GlassSearchSurface(
            modifier = Modifier.weight(1f).fillMaxHeight(),
            clearLabel = stringResource(R.string.button_clear),
            showClear = query.isNotEmpty() && (focused || alwaysClear),
            clear = { change("") }, trailing = trailing,
        ) {
            BaseTextField(
                value = query, onValueChange = change, singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { submit(query) }),
                placeholder = hint, textStyle = MaterialTheme.typography.body1.copy(
                    color = palette.onSurface, fontSize = 17.sp),
                modifier = Modifier.fillMaxWidth().fillMaxHeight()
                    .focusRequester(focus).onFocusEvent { focused = it.isFocused }
            )
        }
        AnimatedVisibility(query.isNotEmpty()) {
            Box(Modifier.padding(start = 6.dp).size(44.dp).clip(CircleShape)
                .background(palette.primary).clickable(role = Role.Button) { submit(query) },
                contentAlignment = Alignment.Center) {
                Icon(GlassSymbols.send(), stringResource(R.string.button_search),
                    Modifier.size(22.dp), tint = palette.onPrimary)
            }
        }
    }
}
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
internal fun <T> GlassRecentQueries(
    entries: List<T>, label: (T) -> String, expanded: Boolean, hasMore: Boolean,
    select: (T) -> Unit, remove: (T) -> Unit, clear: () -> Unit, expand: () -> Unit
) {
    val colors = androidx.compose.material3.MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp)) {
        Row(Modifier.fillMaxWidth().heightIn(min = 56.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.title_search_history), Modifier.weight(1f),
                fontSize = 21.sp, fontWeight = FontWeight.Bold, color = colors.onSurface)
            if (entries.isNotEmpty()) Text(stringResource(R.string.button_clear_all),
                Modifier.clip(CircleShape).clickable(role = Role.Button, onClick = clear).padding(10.dp),
                fontSize = 15.sp, color = colors.primary)
        }
        if (entries.isEmpty()) Text(stringResource(R.string.tip_empty), color = colors.onSurfaceVariant)
        if (entries.isNotEmpty()) Column(Modifier.fillMaxWidth().clip(FlowGlassShapes.item)
            .background(colors.surfaceContainer)) {
            entries.forEachIndexed { index, entry ->
                Row(Modifier.fillMaxWidth().heightIn(min = 50.dp)
                    .combinedClickable(onClick = { select(entry) }, onLongClick = { remove(entry) })
                    .padding(start = FlowSpacing.postPadding, end = FlowSpacing.small),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(GlassSymbols.recent(), null, Modifier.size(21.dp), tint = colors.onSurfaceVariant)
                    Text(label(entry), Modifier.weight(1f), fontSize = 16.sp, color = colors.onSurface,
                        maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Box(Modifier.size(44.dp).clip(CircleShape).clickable(role = Role.Button) { remove(entry) },
                        contentAlignment = Alignment.Center) {
                        Icon(GlassSymbols.close(), stringResource(R.string.title_delete), Modifier.size(18.dp),
                            tint = colors.onSurfaceVariant)
                    }
                }
                if (index != entries.lastIndex) Box(Modifier.padding(start = 45.dp).fillMaxWidth()
                    .heightIn(min = 0.5.dp).background(colors.outlineVariant))
            }
        }
        if (hasMore) Text(stringResource(if (expanded) R.string.button_expand_less_history else R.string.button_expand_more_history),
            Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = expand).padding(vertical = 14.dp),
            color = colors.primary, fontSize = 15.sp)
    }
}