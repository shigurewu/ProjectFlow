package com.huanchengfly.tieba.post.ui.page.main.explore.concern

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.LazyListState
import com.huanchengfly.tieba.post.ui.widgets.compose.GlassPullRefreshState
import androidx.compose.foundation.lazy.rememberLazyListState
import com.huanchengfly.tieba.post.ui.page.main.explore.BindExploreRefresh
import com.huanchengfly.tieba.post.ui.page.main.explore.feedViewModelKey
import com.huanchengfly.tieba.post.ui.widgets.compose.ErrorScreen
import com.huanchengfly.tieba.post.ui.widgets.compose.states.StateScreen
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberGlassPullRefreshState
import com.huanchengfly.tieba.post.ui.widgets.compose.ExploreRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.api.models.protos.hasAgree
import com.huanchengfly.tieba.post.arch.CommonUiEvent.ScrollToTop.bindScrollToTopEvent
import androidx.compose.runtime.collectAsState
import com.huanchengfly.tieba.post.arch.pageViewModel
import com.huanchengfly.tieba.post.arch.wrapImmutable
import com.huanchengfly.tieba.post.ui.page.main.LocalMainBottomInsets
import com.huanchengfly.tieba.post.ui.page.LocalNavigator
import com.huanchengfly.tieba.post.ui.page.destinations.ForumPageDestination
import com.huanchengfly.tieba.post.ui.widgets.compose.sharedThreadBounds
import com.huanchengfly.tieba.post.ui.page.destinations.ThreadPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.UserProfilePageDestination
import com.huanchengfly.tieba.post.ui.widgets.compose.Container
import com.huanchengfly.tieba.post.ui.widgets.compose.FeedCard
import com.huanchengfly.tieba.post.ui.widgets.compose.feedCardListSpacing
import com.huanchengfly.tieba.post.ui.widgets.compose.LazyLoad
import com.huanchengfly.tieba.post.ui.widgets.compose.LoadMoreLayout
import com.huanchengfly.tieba.post.ui.widgets.compose.MyLazyColumn

@Composable
fun ConcernPage(
    viewModel: ConcernViewModel = pageViewModel(key = feedViewModelKey("concern"))
) {
    LazyLoad(loaded = viewModel.initialized) {
        viewModel.initialize(listOf(ConcernUiIntent.Refresh))
    }
    val ui by viewModel.uiState.collectAsState()
    val pullRefreshState = rememberGlassPullRefreshState(
        refreshCompleted = ui.refreshCompleted,
        refreshing = ui.isRefreshing,
        onRefresh = { viewModel.send(ConcernUiIntent.Refresh) })

    val lazyListState = rememberLazyListState()
    BindExploreRefresh("concern", pullRefreshState, lazyListState)
    viewModel.bindScrollToTopEvent(lazyListState = lazyListState)

    StateScreen(
        modifier = Modifier.fillMaxSize(),
        isEmpty = ui.data.isEmpty(),
        isLoading = ui.isRefreshing || ui.isLoadingMore,
        isError = ui.error != null,
        errorScreen = { ErrorScreen(error = ui.error) },
        onReload = {
            if (ui.error == null && ui.hasMore && ui.nextPageTag.isNotBlank()) {
                viewModel.send(ConcernUiIntent.LoadMore(ui.nextPageTag))
            } else {
                viewModel.send(ConcernUiIntent.Refresh)
            }
        },
    ) {
        ConcernList(ui, viewModel, lazyListState, pullRefreshState)
    }
}

@OptIn(androidx.compose.material.ExperimentalMaterialApi::class)
@Composable
private fun ConcernList(
    ui: ConcernUiState,
    viewModel: ConcernViewModel,
    lazyListState: LazyListState,
    pullRefreshState: GlassPullRefreshState,
) {
    val navigator = LocalNavigator.current
    ExploreRefreshBox(pullRefreshState) {
        LoadMoreLayout(
            isLoading = ui.isLoadingMore,
            enableLoadMore = !ui.isRefreshing,
            loadEnd = !ui.hasMore,
            onLoadMore = {
                if (ui.hasMore && !ui.isRefreshing) viewModel.send(ConcernUiIntent.LoadMore(ui.nextPageTag))
            },
            lazyListState = lazyListState,
            // 真悬浮底栏胶囊浮于内容之上,加载提示胶囊需停在呼吸位上(经典贴底模式为 0)
            indicatorBottomInset = LocalMainBottomInsets.current,
        ) {
            MyLazyColumn(
                state = lazyListState,
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(feedCardListSpacing()),
                contentPadding = com.huanchengfly.tieba.post.ui.page.main.explore.exploreListPadding(LocalMainBottomInsets.current),
                modifier = Modifier.fillMaxWidth(),
            ) {
                itemsIndexed(
                    items = ui.data,
                    key = { _, thread -> thread.threadId },
                ) { _, thread ->
                    Container {
                        Column(
                            modifier = Modifier.padding(vertical = 6.dp)
                        ) {
                            FeedCard(
                                modifier = Modifier.sharedThreadBounds(thread.threadId),
                                item = wrapImmutable(thread),
                                discoverySurface = true,
                                authorFirst = true,
                                onClick = {
                                    navigator.navigate(
                                        ThreadPageDestination(
                                            it.threadId,
                                            it.forumId,
                                            threadInfo = it
                                        )
                                    )
                                },
                                onClickReply = {
                                    navigator.navigate(
                                        ThreadPageDestination(
                                            it.threadId,
                                            it.forumId,
                                            scrollToReply = true,
                                            resumeFromFeed = true,
                                        )
                                    )
                                },
                                onAgree = {
                                    viewModel.send(
                                        ConcernUiIntent.Agree(
                                            it.threadId,
                                            it.firstPostId,
                                            it.hasAgree
                                        )
                                    )
                                },
                                onClickForum = { navigator.navigate(ForumPageDestination(it.name)) },
                                onClickUser = { navigator.navigate(UserProfilePageDestination(it.id)) },
                            )
                        }
                    }
                }
            }
        }
    }
}
