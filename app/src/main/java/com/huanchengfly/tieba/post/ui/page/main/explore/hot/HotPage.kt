package com.huanchengfly.tieba.post.ui.page.main.explore.hot

import com.huanchengfly.tieba.post.ui.theme.flow.platformFling
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme as M3
import com.huanchengfly.tieba.post.ui.page.hottopic.list.TopicRank
import com.huanchengfly.tieba.post.ui.page.hottopic.list.TopicTag
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.FlowShapes
import com.huanchengfly.tieba.post.ui.theme.flow.FlowSpacing
import com.kyant.shapes.RoundedRectangle as ContinuousRoundedRectangle
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import com.huanchengfly.tieba.post.ui.page.main.explore.BindExploreRefresh
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberGlassPullRefreshState
import com.huanchengfly.tieba.post.ui.widgets.compose.ExploreRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eygraber.compose.placeholder.material.placeholder
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.api.models.protos.hasAgree
import com.huanchengfly.tieba.post.arch.GlobalEvent
import androidx.compose.runtime.collectAsState
import com.huanchengfly.tieba.post.arch.onGlobalEvent
import com.huanchengfly.tieba.post.arch.pageViewModel
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.page.main.LocalTabReselect
import com.huanchengfly.tieba.post.ui.page.main.LocalMainBottomInsets
import com.huanchengfly.tieba.post.ui.common.theme.compose.pullRefreshIndicator
import com.huanchengfly.tieba.post.ui.page.LocalNavigator
import com.huanchengfly.tieba.post.ui.page.destinations.ForumPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.HotTopicListPageDestination
import com.huanchengfly.tieba.post.ui.widgets.compose.sharedThreadBounds
import com.huanchengfly.tieba.post.ui.page.destinations.ThreadPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.TopicDetailPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.UserProfilePageDestination
import com.huanchengfly.tieba.post.ui.widgets.compose.Container
import com.huanchengfly.tieba.post.ui.widgets.compose.FeedCard
import com.huanchengfly.tieba.post.ui.widgets.compose.feedCardListSpacing
import com.huanchengfly.tieba.post.ui.widgets.compose.LazyLoad
import com.huanchengfly.tieba.post.ui.widgets.compose.MyLazyColumn
import com.huanchengfly.tieba.post.ui.widgets.compose.ProvideContentColor
import com.huanchengfly.tieba.post.ui.widgets.compose.VerticalDivider
import com.huanchengfly.tieba.post.ui.widgets.compose.VerticalGrid
import com.huanchengfly.tieba.post.ui.widgets.compose.debounceClickable
import com.huanchengfly.tieba.post.ui.widgets.compose.items
import com.huanchengfly.tieba.post.ui.widgets.compose.itemsIndexed
import com.huanchengfly.tieba.post.utils.StringUtil.getShortNumString
import com.ramcosta.composedestinations.annotation.Destination

@OptIn(ExperimentalMaterialApi::class)
@Destination
@Composable
fun HotPage(
    viewModel: HotViewModel = pageViewModel()
) {
    LazyLoad(loaded = viewModel.initialized) {
        viewModel.send(HotUiIntent.Load)
        viewModel.initialized = true
    }
    val navigator = LocalNavigator.current
    val ui by viewModel.uiState.collectAsState()
    val pullRefreshState = rememberGlassPullRefreshState(
        refreshCompleted = ui.refreshCompleted,
        refreshing = ui.isRefreshing,
        onRefresh = { viewModel.send(HotUiIntent.Load) })
    val lazyListState = androidx.compose.foundation.lazy.rememberLazyListState()
    BindExploreRefresh("hot", pullRefreshState, lazyListState)
    ExploreRefreshBox(pullRefreshState) {
        MyLazyColumn(
            state = lazyListState,
            verticalArrangement = Arrangement.spacedBy(feedCardListSpacing()),
            contentPadding = com.huanchengfly.tieba.post.ui.page.main.explore.exploreListPadding(LocalMainBottomInsets.current),
            modifier = Modifier
                .fillMaxWidth(),
        ) {
            if (ui.topicList.isNotEmpty()) {
                item(key = "TopicHeader") {
                    Container {
                        Box(
                            modifier = Modifier
                                .padding(bottom = 8.dp)
                                .padding(horizontal = 16.dp)
                        ) { TopicSectionTitle(text = stringResource(id = R.string.hot_topic_rank)) }
                    }
                }
                item(key = "TopicList") {
                    Container {
                        VerticalGrid(
                            column = 2,
                            modifier = Modifier.padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            itemsIndexed(
                                items = ui.topicList,
                            ) { index, item ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(vertical = 8.dp)
                                        .debounceClickable(onClick =  {
                                            navigator.navigate(TopicDetailPageDestination(item.get { topicId }, item.get { topicName }))
                                        })
                                ) {
                                    TopicRank(index)
                                    Text(
                                        text = item.get { topicName },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    TopicTag(item.get { tag })
                                }
                            }
                            item {
                                ProvideContentColor(color = ExtendedTheme.colors.primary) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .debounceClickable( onClick =  {
                                                navigator.navigate(HotTopicListPageDestination)
                                            })
                                            .padding(vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = stringResource(id = R.string.tip_more_topic),
                                            fontWeight = FontWeight.Bold
                                        )
                                        Icon(
                                            imageVector = Icons.Rounded.KeyboardArrowRight,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                item(key = "TopicDivider") {
                    Container {
                        VerticalDivider(
                            modifier = Modifier
                                .padding(top = 16.dp, bottom = 8.dp)
                                .padding(horizontal = 16.dp),
                            thickness = 2.dp
                        )
                    }
                }
            }
            if (ui.threadList.isNotEmpty()) {
                if (ui.tabList.isNotEmpty()) {
                    item(key = "ThreadTabs") {
                        Container {
                            val glass = LocalFlowDesign.current == FlowDesign.Glass
                            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState(), flingBehavior = platformFling())
                                .padding(horizontal = FlowSpacing.gutter, vertical = FlowSpacing.medium)
                                .then(if (glass) Modifier.background(M3.colorScheme.surfaceContainerHigh,
                                    ContinuousRoundedRectangle(13.dp)).padding(3.dp) else Modifier),
                                horizontalArrangement = Arrangement.spacedBy(if (glass) 0.dp else FlowSpacing.medium)) {
                                ThreadListTab(stringResource(R.string.tab_all_hot_thread), ui.currentTabCode == "all") {
                                    viewModel.send(HotUiIntent.RefreshThreadList("all"))
                                }
                                ui.tabList.forEach { tab ->
                                    val code = tab.get { tabCode }
                                    ThreadListTab(tab.get { tabName }, ui.currentTabCode == code) {
                                        viewModel.send(HotUiIntent.RefreshThreadList(code))
                                    }
                                }
                            }
                        }
                    }
                }
                item(key = "ThreadListTip") {
                    Container(
                        modifier = Modifier
                            .padding(bottom = 8.dp)
                            .padding(horizontal = 16.dp)
                    ) {
                        Text(
                            text = stringResource(id = R.string.hot_thread_rank_rule),
                            color = ExtendedTheme.colors.textSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Normal,
                        )
                    }
                }
                if (ui.isLoadingThreadList) {
                    items(10) { ThreadListItemPlaceholder() }
                } else {
                    itemsIndexed(
                        items = ui.threadList,
                        key = { _, item -> "Thread_${item.get { threadId }}" }
                    ) { index, item ->
                        Container {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    TopicRank(index)
                                    Text(
                                        text = stringResource(R.string.hot_num, item.get { hotNum }.getShortNumString()),
                                        color = ExtendedTheme.colors.textSecondary,
                                        style = androidx.compose.material3.MaterialTheme.typography.labelMedium,
                                    )
                                }
                                FeedCard(
                                    modifier = Modifier.sharedThreadBounds(item.get { threadId }),
                                    item = item,
                                    featured = true,
                                    discoverySurface = true,
                                    onClick = {
                                        navigator.navigate(
                                            ThreadPageDestination(
                                                threadId = it.id,
                                                threadInfo = it
                                            )
                                        )
                                    },
                                    onClickReply = {
                                        navigator.navigate(
                                            ThreadPageDestination(
                                                threadId = it.id,
                                                scrollToReply = true,
                                                resumeFromFeed = true,
                                            )
                                        )
                                    },
                                    onAgree = {
                                        viewModel.send(
                                            HotUiIntent.Agree(
                                                threadId = it.threadId,
                                                postId = it.firstPostId,
                                                hasAgree = it.hasAgree
                                            )
                                        )
                                    },
                                    onClickForum = { navigator.navigate(ForumPageDestination(it.name)) },
                                    onClickUser = { navigator.navigate(UserProfilePageDestination(it.id)) },
                                )
                            }
                        }
//                        ThreadListItem(
//                            index = index,
//                            itemHolder = item,
//                            onClick = {
//                                navigator.navigate(
//                                    ThreadPageDestination(
//                                        threadId = it.id,
//                                        threadInfo = it
//                                    )
//                                )
//                            }
//                        )
                    }
                }
            }
        }

    }
}

@Composable
private fun ThreadListItemPlaceholder() {
    Row(modifier = Modifier.padding(all = 16.dp)) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text = "1",
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                color = ExtendedTheme.colors.background,
                modifier = Modifier
                    .padding(top = 3.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .wrapContentSize()
                    .placeholder(visible = true, color = MaterialTheme.colors.onSurface.copy(alpha = 0.08f))
                    .padding(vertical = 1.dp, horizontal = 4.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    text = "",
                    modifier = Modifier
                        .fillMaxWidth()
                        .placeholder(visible = true, color = MaterialTheme.colors.onSurface.copy(alpha = 0.08f))
                )
                Text(
                    text = stringResource(id = R.string.hot_num, "666"),
                    style = MaterialTheme.typography.caption,
                    color = ExtendedTheme.colors.textSecondary,
                    modifier = Modifier.placeholder(visible = true, color = MaterialTheme.colors.onSurface.copy(alpha = 0.08f))
                )
            }
        }
    }
}

@Composable
private fun ThreadListTab(
    text: String,
    selected: Boolean,
    onSelected: () -> Unit
) {
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val c = M3.colorScheme
    val textColor by animateColorAsState(when {
        !selected -> c.onSurfaceVariant
        glass -> c.onSurface
        else -> c.onPrimary
    }, label = "hotTabInk")
    val fill by animateColorAsState(when {
        glass && selected -> c.surface
        glass -> androidx.compose.ui.graphics.Color.Transparent
        selected -> c.primary
        else -> c.surfaceContainerHigh
    }, label = "hotTabFill")
    val shape = if (glass) ContinuousRoundedRectangle(10.dp) else FlowShapes.pill
    Box(Modifier.clip(shape).background(fill).debounceClickable(onClick = onSelected)
        .padding(horizontal = FlowSpacing.postPadding, vertical = FlowSpacing.medium)) {
        Text(text, color = textColor, maxLines = 1, style = M3.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
    }
}

@Composable
private fun TopicSectionTitle(text: String) {
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    Text(text, color = if (glass) M3.colorScheme.onSurface else M3.colorScheme.primary,
        style = if (glass) M3.typography.titleLarge else M3.typography.titleMedium,
        fontWeight = FontWeight.Bold)
}
