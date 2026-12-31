package com.huanchengfly.tieba.post.ui.page.main.explore.personalized

import androidx.compose.animation.AnimatedVisibility
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.ui.platform.LocalContext
import androidx.datastore.preferences.core.booleanPreferencesKey
import com.huanchengfly.tieba.post.dataStore
import com.huanchengfly.tieba.post.readablePreferences
import com.huanchengfly.tieba.post.valueOrDefault
import com.huanchengfly.tieba.post.utils.AccountUtil.LocalAccount
import com.huanchengfly.tieba.post.ui.page.main.explore.feedViewModelKey
import com.huanchengfly.tieba.post.ui.page.main.home.HomeUiIntent
import com.huanchengfly.tieba.post.ui.page.main.home.HomeViewModel
import kotlinx.coroutines.flow.map
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import com.huanchengfly.tieba.post.ui.page.main.explore.BindExploreRefresh
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberGlassPullRefreshState
import com.huanchengfly.tieba.post.ui.widgets.compose.ExploreRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.api.models.protos.ThreadInfo
import com.huanchengfly.tieba.post.api.models.protos.User
import com.huanchengfly.tieba.post.api.models.protos.personalized.DislikeReason
import com.huanchengfly.tieba.post.arch.CommonUiEvent.ScrollToTop.bindScrollToTopEvent
import com.huanchengfly.tieba.post.arch.ImmutableHolder
import androidx.compose.runtime.collectAsState
import com.huanchengfly.tieba.post.arch.onEvent
import com.huanchengfly.tieba.post.arch.pageViewModel
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.page.main.LocalMainBottomInsets
import com.huanchengfly.tieba.post.ui.models.ThreadItemData
import com.huanchengfly.tieba.post.ui.page.LocalNavigator
import com.huanchengfly.tieba.post.ui.page.destinations.ForumPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.ThreadPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.UserProfilePageDestination
import com.huanchengfly.tieba.post.ui.widgets.compose.BlockTip
import com.huanchengfly.tieba.post.ui.widgets.compose.BlockableContent
import com.huanchengfly.tieba.post.ui.widgets.compose.Container
import com.huanchengfly.tieba.post.ui.widgets.compose.ErrorScreen
import com.huanchengfly.tieba.post.ui.widgets.compose.sharedThreadBounds
import com.huanchengfly.tieba.post.ui.widgets.compose.FeedCard
import com.huanchengfly.tieba.post.ui.widgets.compose.feedCardListSpacing
import com.huanchengfly.tieba.post.ui.widgets.compose.LazyLoad
import com.huanchengfly.tieba.post.ui.widgets.compose.LoadMoreLayout
import com.huanchengfly.tieba.post.ui.widgets.compose.MyLazyColumn
import com.huanchengfly.tieba.post.ui.widgets.compose.states.StateScreen
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(androidx.compose.material.ExperimentalMaterialApi::class)
@Composable
fun PersonalizedPage(
    homeViewModel: HomeViewModel,
    viewModel: PersonalizedViewModel = pageViewModel(key = feedViewModelKey("personalized"))
) {
    LazyLoad(loaded = viewModel.initialized) {
        viewModel.initialize(listOf(PersonalizedUiIntent.Refresh))
    }
    val navigator = LocalNavigator.current
    val state by viewModel.uiState.collectAsState()
    // Use the account's Home state as the only source of follows. This also updates
    // an already displayed feed after an unfollow, without another network request.
    val store = LocalContext.current.dataStore
    val followedOnly by remember(store) {
        val key = booleanPreferencesKey("showFollowedOnly")
        store.readablePreferences().map { it.valueOrDefault(key, false) }
    }.collectAsState(initial = null)
    val home = if (followedOnly == true && LocalAccount.current != null) {
        homeViewModel.uiState.collectAsState().value
    } else null
    val allowed = remember(home?.forums) {
        home?.forums?.mapNotNullTo(hashSetOf()) { it.forumId.toLongOrNull() }
    }
    val ui = remember(state, allowed) { state.forForums(allowed) }
    val error = home?.error ?: ui.error?.get()
    val loadingFollows = home != null && (!home.hasLoaded || home.isLoading)
    val pullRefreshState = rememberGlassPullRefreshState(
        refreshCompleted = ui.refreshCompleted,
        refreshing = ui.isRefreshing,
        onRefresh = { viewModel.send(PersonalizedUiIntent.Refresh) }
    )
    val lazyListState = rememberLazyListState()
    viewModel.bindScrollToTopEvent(lazyListState = lazyListState)
    var refreshCount by remember {
        mutableIntStateOf(0)
    }
    var showRefreshTip by remember {
        mutableStateOf(false)
    }

    BindExploreRefresh("personalized", pullRefreshState, lazyListState)
    val pulling by remember(pullRefreshState) {
        derivedStateOf { pullRefreshState.isDragging }
    }
    LaunchedEffect(pulling) {
        if (pulling) showRefreshTip = false
    }
    viewModel.onEvent<PersonalizedUiEvent.RefreshSuccess> {
        refreshCount = if (allowed == null) it.forumIds.size else it.forumIds.count { id -> id in allowed }
        showRefreshTip = true
    }

    if (showRefreshTip) {
        // 以刷新轮次为 key：仅在每次刷新成功时回顶一次。
        // 若以 data 为 key，提示窗内「加载更多」也会重启本 Effect，把浏览到半途的用户拽回顶部。
        LaunchedEffect(ui.refreshCompleted) {
            launch {
                delay(20)
                lazyListState.scrollToItem(0, 0)
            }
            delay(2000)
            showRefreshTip = false
        }
    }
    StateScreen(
        modifier = Modifier.fillMaxSize(),
        isEmpty = followedOnly == null || ui.data.isEmpty(),
        isError = error != null,
        isLoading = followedOnly == null || loadingFollows || ui.isRefreshing,
        onReload = {
            if (home?.error != null) homeViewModel.send(HomeUiIntent.Refresh)
            viewModel.send(PersonalizedUiIntent.Refresh)
        },
        errorScreen = { ErrorScreen(error = error) }
    ) {
        ExploreRefreshBox(pullRefreshState) {
            val glass = LocalFlowDesign.current == FlowDesign.Glass
            Column {
                LoadMoreLayout(
                    isLoading = ui.isLoadingMore,
                    enableLoadMore = !ui.isRefreshing,
                    onLoadMore = {
                        if (!ui.isRefreshing) viewModel.send(PersonalizedUiIntent.LoadMore(ui.currentPage + 1))
                    },
                    loadEnd = false,
                    lazyListState = lazyListState,
                    isEmpty = ui.data.isEmpty(),
                    // 真悬浮底栏胶囊浮于内容之上,加载提示胶囊需停在呼吸位上(经典贴底模式为 0)
                    indicatorBottomInset = LocalMainBottomInsets.current,
                ) {
                    FeedList(
                        state = lazyListState,
                        dataProvider = { ui.data },
                        refreshPositionProvider = { ui.refreshPosition },
                        hiddenThreadIdsProvider = { ui.hiddenThreadIds },
                        onItemClick = {
                            navigator.navigate(
                                ThreadPageDestination(
                                    it.id,
                                    it.forumId,
                                    threadInfo = it
                                )
                            )
                        },
                        onItemReplyClick = {
                            navigator.navigate(
                                ThreadPageDestination(
                                    it.id,
                                    it.forumId,
                                    scrollToReply = true,
                                    resumeFromFeed = true,
                                )
                            )
                        },
                        onAgree = {
                            viewModel.send(
                                PersonalizedUiIntent.Agree(
                                    it.threadId,
                                    it.firstPostId,
                                    it.agree?.hasAgree ?: 0
                                )
                            )
                        },
                        onDislike = { item, clickTime, reasons ->
                            viewModel.send(
                                PersonalizedUiIntent.Dislike(
                                    item.forumInfo?.id ?: 0,
                                    item.threadId,
                                    reasons,
                                    clickTime
                                )
                            )
                        },
                        // 「上次阅读到此处」的刷新入口：与底栏按钮、手动下拉共用同一套圆圈动画
                        onRefresh = {
                            pullRefreshState.requestRefresh {
                                lazyListState.animateScrollToItem(0)
                            }
                        },
                        onOpenForum = { navigator.navigate(ForumPageDestination(it)) },
                        onClickUser = { navigator.navigate(UserProfilePageDestination(it.id)) }
                    )
                }
            }

            AnimatedVisibility(
                visible = showRefreshTip,
                enter = fadeIn(tween(200, easing = LinearOutSlowInEasing)) +
                        slideInVertically(tween(250, easing = FastOutSlowInEasing)) { -it / 2 },
                exit = fadeOut(tween(150, easing = FastOutLinearInEasing)) +
                        slideOutVertically(tween(200, easing = FastOutSlowInEasing)) { -it / 2 },
                modifier = Modifier.align(Alignment.TopCenter)
            ) {
                RefreshTip(refreshCount = refreshCount, glass = glass)
            }
        }
    }
}

@Composable
private fun BoxScope.RefreshTip(refreshCount: Int, glass: Boolean) {
    val colors = androidx.compose.material3.MaterialTheme.colorScheme
    val top = if (glass) com.huanchengfly.tieba.post.ui.page.main.explore.exploreListPadding(0.dp).calculateTopPadding() else 72.dp
    Box(
        modifier = Modifier
            .padding(top = top)
            .shadow(2.dp, RoundedCornerShape(100))
            .clip(RoundedCornerShape(100))
            .background(
                color = if (glass) colors.surfaceContainerHigh else ExtendedTheme.colors.primary,
                shape = RoundedCornerShape(100)
            )
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .align(Alignment.TopCenter)
    ) {
        Text(
            text = stringResource(id = R.string.toast_feed_refresh, refreshCount),
            color = if (glass) colors.onSurface else ExtendedTheme.colors.onAccent
        )
    }
}

@Composable
private fun FeedList(
    state: LazyListState,
    dataProvider: () -> ImmutableList<ThreadItemData>,
    refreshPositionProvider: () -> Int,
    hiddenThreadIdsProvider: () -> ImmutableList<Long>,
    onItemClick: (ThreadInfo) -> Unit,
    onItemReplyClick: (ThreadInfo) -> Unit,
    onAgree: (ThreadInfo) -> Unit,
    onDislike: (ThreadInfo, Long, ImmutableList<ImmutableHolder<DislikeReason>>) -> Unit,
    onRefresh: () -> Unit,
    onOpenForum: (forumName: String) -> Unit = {},
    onClickUser: (User) -> Unit = {},
) {
    val data = dataProvider()
    val refreshPosition = refreshPositionProvider()
    val hiddenThreadIds = hiddenThreadIdsProvider()

    MyLazyColumn(
        state = state,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(feedCardListSpacing()),
        contentPadding = com.huanchengfly.tieba.post.ui.page.main.explore.exploreListPadding(LocalMainBottomInsets.current),
        modifier = Modifier.fillMaxWidth(),
    ) {
        itemsIndexed(
            items = data,
            key = { _, (item) -> "${item.get { id }}" },
            contentType = { _, (item) ->
                when {
                    item.get { videoInfo } != null -> "Video"
                    item.get { media }.size == 1 -> "SingleMedia"
                    item.get { media }.size > 1 -> "MultiMedia"
                    else -> "PlainText"
                }
            }
        ) { index, (item, blocked, personalized, hidden) ->
            val isHidden =
                remember(
                    hiddenThreadIds,
                    item,
                    hidden
                ) { hiddenThreadIds.contains(item.get { threadId }) || hidden }
            val isRefreshPosition =
                remember(index, refreshPosition) { index + 1 == refreshPosition }
            Container {
                AnimatedVisibility(
                    visible = !isHidden,
                    enter = EnterTransition.None,
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column {
                        BlockableContent(
                            blocked = blocked,
                            blockedTip = { BlockTip(text = { Text(text = stringResource(id = R.string.tip_blocked_thread)) }) },
                            modifier = Modifier
                                .fillMaxWidth()
                        ) {
                            Column {
                                FeedCard(
                                    item = item,
                                    modifier = Modifier.sharedThreadBounds(item.get { id }),
                                    discoverySurface = true,
                                    onClick = onItemClick,
                                    onClickReply = onItemReplyClick,
                                    onAgree = onAgree,
                                    onClickForum = remember {
                                        {
                                            onOpenForum(it.name)
                                        }
                                    },
                                    onClickUser = onClickUser,
                                ) {
                                    if (personalized != null) {
                                        Dislike(
                                            personalized = personalized,
                                            onDislike = { clickTime, reasons ->
                                                onDislike(item.get(), clickTime, reasons)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        if (isRefreshPosition) {
                            RefreshTip(onRefresh)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RefreshTip(onRefresh: () -> Unit) {
    val colors = androidx.compose.material3.MaterialTheme.colorScheme
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    Box(
        modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 4.dp, start = 12.dp, end = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        androidx.compose.material3.Surface(
            onClick = onRefresh,
            shape = if (glass) com.huanchengfly.tieba.post.ui.theme.flow.FlowGlassShapes.control else com.huanchengfly.tieba.post.ui.theme.flow.FlowShapes.pill,
            color = if (glass) colors.surfaceContainerLow else colors.primaryContainer,
            contentColor = if (glass) colors.onSurfaceVariant else colors.onPrimaryContainer,
            border = if (glass) androidx.compose.foundation.BorderStroke(0.5.dp, colors.outlineVariant) else null,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.heightIn(min = 48.dp).padding(horizontal = 14.dp, vertical = 6.dp),
            ) {
                androidx.compose.material3.Icon(Icons.Rounded.Refresh, null, Modifier.size(18.dp))
                androidx.compose.material3.Text(
                    stringResource(R.string.tip_refresh),
                    style = androidx.compose.material3.MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}
