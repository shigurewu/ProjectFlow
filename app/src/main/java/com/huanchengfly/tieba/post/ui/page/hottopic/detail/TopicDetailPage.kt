package com.huanchengfly.tieba.post.ui.page.hottopic.detail

import com.huanchengfly.tieba.post.ui.theme.flow.platformFling

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.core.tween
import com.huanchengfly.tieba.post.ui.common.anim.MotionTokens
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.Text
import androidx.compose.material.rememberScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.api.models.TopicInfoBean
import com.huanchengfly.tieba.post.api.models.protos.hasAgree
import com.huanchengfly.tieba.post.arch.CommonUiEvent.ScrollToTop.bindScrollToTopEvent
import com.huanchengfly.tieba.post.arch.collectPartialAsState
import com.huanchengfly.tieba.post.arch.pageViewModel
import com.huanchengfly.tieba.post.arch.wrapImmutable
import com.huanchengfly.tieba.post.ui.page.LocalNavigator
import com.huanchengfly.tieba.post.ui.page.ProvideThreadNavigator
import com.huanchengfly.tieba.post.ui.page.destinations.ForumPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.ThreadPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.UserProfilePageDestination
import com.huanchengfly.tieba.post.ui.widgets.compose.NetworkImage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.material3.MaterialTheme as M3
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.FlowShapes
import com.huanchengfly.tieba.post.ui.theme.flow.FlowGlassShapes
import com.huanchengfly.tieba.post.ui.theme.flow.FlowSpacing
import com.huanchengfly.tieba.post.ui.widgets.compose.BackNavigationIcon
import com.huanchengfly.tieba.post.ui.widgets.compose.Container
import com.huanchengfly.tieba.post.ui.widgets.compose.FeedCard
import com.huanchengfly.tieba.post.ui.widgets.compose.sharedThreadBounds
import com.huanchengfly.tieba.post.ui.widgets.compose.LazyLoad
import com.huanchengfly.tieba.post.ui.widgets.compose.DefaultIndicator
import com.huanchengfly.tieba.post.ui.widgets.compose.LoadMoreLayout
import com.huanchengfly.tieba.post.ui.widgets.compose.MyLazyColumn
import com.huanchengfly.tieba.post.ui.widgets.compose.MyScaffold
import com.huanchengfly.tieba.post.ui.widgets.compose.PullToRefreshLayout
import com.huanchengfly.tieba.post.ui.widgets.compose.Sizes
import com.huanchengfly.tieba.post.ui.widgets.compose.Toolbar
import com.huanchengfly.tieba.post.ui.widgets.compose.states.StateScreen
import com.huanchengfly.tieba.post.utils.StringUtil.getShortNumString
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.delay
import kotlin.math.absoluteValue
import kotlin.math.max
import kotlin.math.min
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import com.huanchengfly.tieba.post.api.models.RelateForumBean
import com.huanchengfly.tieba.post.ui.widgets.compose.ForumInfoChip
import com.huanchengfly.tieba.post.ui.widgets.compose.feedCardListSpacing


@OptIn(ExperimentalMaterialApi::class)
@Destination
@Composable
fun TopicDetailPage(
    animatedVisibilityScope: androidx.compose.animation.AnimatedVisibilityScope,
    topicId: Long,
    topicName: String,
    navigator: DestinationsNavigator,
    viewModel: TopicDetailViewModel = pageViewModel()
) {
    val pageSize = 10
    LazyLoad(loaded = viewModel.initialized) {
        viewModel.send(TopicDetailUiIntent.Refresh(topicId, topicName, pageSize))
        viewModel.initialized = true
    }
    val isRefreshing by viewModel.uiState.collectPartialAsState(
        prop1 = TopicDetailUiState::isRefreshing,
        initial = false
    )
    val isError by viewModel.uiState.collectPartialAsState(
        prop1 = TopicDetailUiState::isError,
        initial = false
    )
    val isLoadingMore by viewModel.uiState.collectPartialAsState(
        prop1 = TopicDetailUiState::isLoadingMore,
        initial = false
    )
    val currentPage by viewModel.uiState.collectPartialAsState(
        prop1 = TopicDetailUiState::currentPage,
        initial = 1
    )
    val hasMore by viewModel.uiState.collectPartialAsState(
        prop1 = TopicDetailUiState::hasMore,
        initial = true
    )
    val topicInfo by viewModel.uiState.collectPartialAsState(
        prop1 = TopicDetailUiState::topicInfo,
        initial = null
    )
    val relateForum by viewModel.uiState.collectPartialAsState(
        prop1 = TopicDetailUiState::relateForum,
        initial = persistentListOf()
    )
    val relateThread by viewModel.uiState.collectPartialAsState(
        prop1 = TopicDetailUiState::relateThread,
        initial = persistentListOf()
    )
    val scaffoldState = rememberScaffoldState()
    val lazyListState = rememberLazyListState()
    viewModel.bindScrollToTopEvent(lazyListState = lazyListState)
    val density = LocalDensity.current
    var heightOffset by rememberSaveable { mutableFloatStateOf(0f) }
    var headerHeight by rememberSaveable {
        mutableFloatStateOf(
            with(density) {
                (Sizes.Large + 16.dp * 2).toPx()
            }
        )
    }
    val isShowTopBarArea by remember {
        derivedStateOf {
            heightOffset.absoluteValue < headerHeight
        }
    }

    val loadMoreEnd by remember {
        derivedStateOf {
            !hasMore
        }
    }

    ProvideThreadNavigator(navigator, animatedVisibilityScope) {
        StateScreen(
            modifier = Modifier.fillMaxSize(),
            isEmpty = topicInfo == null,
            isLoading = isRefreshing,
            isError = isError,
            onReload = {
                viewModel.send(
                    TopicDetailUiIntent.Refresh(
                        topicId,
                        topicName,
                        pageSize
                    )
                )
            }
        ) {
            MyScaffold(
                scaffoldState = scaffoldState,
                backgroundColor = Color.Transparent,
                modifier = Modifier.fillMaxSize(),
                topBar = {
                    TopicToolbar(
                        topicName = topicName,
                        showTitle = !isShowTopBarArea,
                        topicId = topicId
                    )
                }
            ) { contentPadding ->
                var isFakeLoading by remember { mutableStateOf(false) }
                LaunchedEffect(isFakeLoading) {
                    if (isFakeLoading) {
                        delay(1000)
                        isFakeLoading = false
                    }
                }

                PullToRefreshLayout(
                    refreshing = isFakeLoading,
                    onRefresh = {
                        viewModel.send(
                            TopicDetailUiIntent.Refresh(
                                topicId,
                                topicName,
                                pageSize
                            )
                        )
                        isFakeLoading = true
                    }
                ) {
                    val headerNestedScrollConnection = remember {
                        object : NestedScrollConnection {
                            override fun onPreScroll(
                                available: Offset,
                                source: NestedScrollSource,
                            ): Offset {
                                if (available.y < 0) {
                                    val prevHeightOffset = heightOffset
                                    heightOffset = max(heightOffset + available.y, -headerHeight)
                                    if (prevHeightOffset != heightOffset) {
                                        return available.copy(x = 0f)
                                    }
                                }

                                return Offset.Zero
                            }

                            override fun onPostScroll(
                                consumed: Offset,
                                available: Offset,
                                source: NestedScrollSource,
                            ): Offset {
                                if (available.y > 0f) {
                                    // Adjust the height offset in case the consumed delta Y is less than what was
                                    // recorded as available delta Y in the pre-scroll.
                                    val prevHeightOffset = heightOffset
                                    heightOffset = min(heightOffset + available.y, 0f)
                                    if (prevHeightOffset != heightOffset) {
                                        return available.copy(x = 0f)
                                    }
                                }

                                return Offset.Zero
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .padding(contentPadding)
                            .nestedScroll(headerNestedScrollConnection)
                    ) {
                        Column {
                            val containerHeight by remember {
                                derivedStateOf {
                                    with(density) {
                                        (headerHeight + heightOffset).toDp()
                                    }
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .height(containerHeight)
                                    .clipToBounds()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .wrapContentHeight(
                                            align = Alignment.Bottom,
                                            unbounded = true
                                        )
                                        .onSizeChanged {
                                            headerHeight = it.height.toFloat()
                                        }
                                ) {
                                    topicInfo?.let {
                                        TopicHeader(
                                            topicInfo = it,
                                            relateForums = relateForum,
                                            onForumClick = { name ->
                                                navigator.navigate(ForumPageDestination(name))
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 12.dp)
                                        )
                                    }
                                }
                            }
                            LoadMoreLayout(
                                isLoading = isLoadingMore,
                                onLoadMore = {
                                    if (hasMore) viewModel.send(
                                        TopicDetailUiIntent.LoadMore(
                                            topicId,
                                            topicName,
                                            currentPage + 1,
                                            pageSize,
                                            relateThread.last().feedId
                                        )
                                    )
                                },
                                indicator = { isLoading, loadMoreEnd, willLoad ->
                                    TopicLoadMoreIndicator(
                                        isLoading,
                                        !hasMore,
                                        willLoad,
                                        hasMore
                                    )
                                },
                                lazyListState = lazyListState,
                                loadEnd = loadMoreEnd,
                            ) {
                                MyLazyColumn(
                                    state = lazyListState,
                                    verticalArrangement = Arrangement.spacedBy(feedCardListSpacing()),
                                    contentPadding = PaddingValues(vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    itemsIndexed(
                                        items = relateThread,
                                        key = { _, item -> "${item.feedId}" },
                                    ) { _, item ->
                                        Container {
                                            FeedCard(
                                                    item = wrapImmutable(item),
                                                    modifier = Modifier.sharedThreadBounds(item.threadInfo.threadId),
                                                    onClick = {
                                                        navigator.navigate(
                                                            ThreadPageDestination(
                                                                item.threadInfo.threadId,
                                                                item.threadInfo.forumId
                                                            )
                                                        )
                                                    },
                                                    onClickReply = {
                                                        navigator.navigate(
                                                            ThreadPageDestination(
                                                                item.threadInfo.threadId,
                                                                item.threadInfo.forumId,
                                                                scrollToReply = true
                                                            )
                                                        )
                                                    },
                                                    onAgree = {
                                                        viewModel.send(
                                                            TopicDetailUiIntent.Agree(
                                                                item.threadInfo.threadId,
                                                                item.threadInfo.forumId,
                                                                item.threadInfo.userAgree
                                                            )
                                                        )
                                                    },
                                                    onClickForum = {
                                                        navigator.navigate(
                                                            ForumPageDestination(item.threadInfo.forumName)
                                                        )
                                                    },
                                                    onClickUser = {
                                                        navigator.navigate(
                                                            UserProfilePageDestination(item.threadInfo.userId)
                                                        )
                                                    },
                                                )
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
}

@Composable
private fun TopicToolbar(
    topicName: String,
    showTitle: Boolean,
    topicId: Long? = null,
) {
    val navigator = LocalNavigator.current
    Toolbar(
        title = {
            val glass = LocalFlowDesign.current == FlowDesign.Glass
            val reveal = fadeIn(tween(MotionTokens.DurationControl, easing = MotionTokens.EasingEnter))
            AnimatedVisibility(
                visible = showTitle,
                enter = if (glass) reveal else reveal + slideInVertically(
                    tween(MotionTokens.DurationControl, easing = MotionTokens.EasingEnter)
                ) { it / 3 },
                exit = fadeOut(tween(MotionTokens.DurationExit)),
            ) {
                Text(stringResource(R.string.title_topic, topicName),
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                    style = if (glass) M3.typography.titleMedium else M3.typography.titleLarge,
                    fontWeight = if (glass) FontWeight.SemiBold else FontWeight.Medium)
            }
        },
        navigationIcon = {
            BackNavigationIcon(onBackPressed = {
                val navigateUp =
                    navigator.navigateUp()
            })
        }
    )
}

@Composable
private fun TopicLoadMoreIndicator(
    isLoading: Boolean,
    loadMoreEnd: Boolean,
    willLoad: Boolean,
    hasMore: Boolean,
) {
    DefaultIndicator(
        isLoading = isLoading,
        loadEnd = loadMoreEnd,
        willLoad = willLoad,
        loadEndText = stringResource(R.string.no_more),
        pullToLoadText = stringResource(if (hasMore) R.string.pull_to_load else R.string.pull_to_load_latest_posts),
        releaseToLoadText = stringResource(if (hasMore) R.string.release_to_load else R.string.release_to_load_latest_posts),
    )
}

@Composable
private fun TopicHeader(
    topicInfo: TopicInfoBean,
    relateForums: List<RelateForumBean>,
    onForumClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val c = M3.colorScheme
    Column(modifier, verticalArrangement = Arrangement.spacedBy(FlowSpacing.postPadding)) {
        if (glass) {
            GlassTopicCover(topicInfo)
        } else {
            PixelTopicCover(topicInfo)
        }
        if (topicInfo.topicDesc.isNotBlank()) {
            Text(topicInfo.topicDesc, style = if (glass) M3.typography.bodyLarge else M3.typography.bodyMedium,
                color = c.onSurfaceVariant)
        }
        if (relateForums.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState(), flingBehavior = platformFling()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                relateForums.forEach { forum ->
                    ForumInfoChip(
                        imageUriProvider = { forum.avatar },
                        nameProvider = { forum.forumName },
                        onClick = { onForumClick(forum.forumName) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PixelTopicCover(info: TopicInfoBean) {
    val c = M3.colorScheme
    Column(Modifier.fillMaxWidth().background(c.surfaceContainer, FlowShapes.group)
        .padding(FlowSpacing.postPadding), verticalArrangement = Arrangement.spacedBy(FlowSpacing.medium)) {
        Row(verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(FlowSpacing.medium)) {
            if (info.topicImage.isNotBlank()) {
                NetworkImage(imageUri = info.topicImage, contentDescription = null,
                    modifier = Modifier.size(Sizes.Large).clip(FlowShapes.item), contentScale = ContentScale.Crop)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(FlowSpacing.small)) {
                if (info.idxNum > 0) {
                    Text(stringResource(R.string.topic_index, info.idxNum), style = M3.typography.labelMedium,
                        color = c.onPrimary, modifier = Modifier.background(c.primary, FlowShapes.pill)
                            .padding(horizontal = FlowSpacing.medium, vertical = FlowSpacing.small))
                }
                Text(stringResource(R.string.hot_num, info.discussNum.getShortNumString()),
                    style = M3.typography.labelMedium, color = c.onSurfaceVariant)
            }
        }
        Text(stringResource(R.string.title_topic, info.topicName), style = M3.typography.titleLarge,
            color = c.onSurface, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun GlassTopicCover(info: TopicInfoBean) {
    val c = M3.colorScheme
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(FlowSpacing.postPadding),
        verticalAlignment = Alignment.Top) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(FlowSpacing.small)) {
            if (info.idxNum > 0) {
                Text(stringResource(R.string.topic_index, info.idxNum), color = c.primary,
                    style = M3.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            }
            Text(stringResource(R.string.title_topic, info.topicName), color = c.onSurface,
                style = M3.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(stringResource(R.string.hot_num, info.discussNum.getShortNumString()),
                color = c.onSurfaceVariant, style = M3.typography.bodySmall)
        }
        if (info.topicImage.isNotBlank()) {
            NetworkImage(imageUri = info.topicImage, contentDescription = null,
                modifier = Modifier.size(84.dp).clip(FlowGlassShapes.item), contentScale = ContentScale.Crop)
        }
    }
}
