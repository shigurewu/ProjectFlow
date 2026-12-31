package com.huanchengfly.tieba.post.ui.page.history.list

import com.huanchengfly.tieba.post.ui.widgets.compose.MenuLabel

import com.huanchengfly.tieba.post.ui.widgets.compose.GlassLibraryRow
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign
import com.huanchengfly.tieba.post.ui.widgets.compose.fluxListCard

import com.huanchengfly.tieba.post.utils.AccountUtil.LocalAccount
import com.huanchengfly.tieba.post.utils.localDataOwner
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import com.huanchengfly.tieba.post.ui.widgets.compose.GroupedListHeading
import com.huanchengfly.tieba.post.ui.widgets.compose.EmptyState
import com.huanchengfly.tieba.post.ui.widgets.compose.EmptyIllustration
import com.huanchengfly.tieba.post.ui.theme.flow.FlowSpacing
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import com.huanchengfly.tieba.post.ui.widgets.compose.PlatformMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.arch.onEvent
import com.huanchengfly.tieba.post.arch.onGlobalEvent
import com.huanchengfly.tieba.post.arch.pageViewModel
import com.huanchengfly.tieba.post.fromJson
import com.huanchengfly.tieba.post.models.ThreadHistoryInfoBean
import com.huanchengfly.tieba.post.models.database.History
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.page.LocalNavigator
import com.huanchengfly.tieba.post.ui.page.destinations.ForumPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.ThreadPageDestination
import com.huanchengfly.tieba.post.ui.page.thread.ThreadPageFrom
import com.huanchengfly.tieba.post.ui.widgets.compose.Avatar
import com.huanchengfly.tieba.post.ui.widgets.compose.LazyLoad
import com.huanchengfly.tieba.post.ui.widgets.compose.LoadMoreLayout
import com.huanchengfly.tieba.post.ui.widgets.compose.LocalSnackbarHostState
import com.huanchengfly.tieba.post.ui.widgets.compose.LongClickMenu
import com.huanchengfly.tieba.post.ui.widgets.compose.MyLazyColumn
import com.huanchengfly.tieba.post.ui.widgets.compose.PlatformInlineAction
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberMenuState
import com.huanchengfly.tieba.post.utils.DateTimeUtils
import com.huanchengfly.tieba.post.utils.HistoryUtil

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HistoryListPage(
    type: Int,
    viewModel: HistoryListViewModel = if (type == HistoryUtil.TYPE_THREAD) pageViewModel<ThreadHistoryListViewModel>(key = "thread_history_" + localDataOwner(LocalAccount.current?.uid)) else pageViewModel<ForumHistoryListViewModel>(key = "forum_history_" + localDataOwner(LocalAccount.current?.uid))
) {
    LazyLoad(loaded = viewModel.initialized) {
        viewModel.initialize(listOf(HistoryListUiIntent.Refresh))
    }
    onGlobalEvent<HistoryListUiEvent.DeleteAll> {
        viewModel.send(HistoryListUiIntent.DeleteAll)
    }
    val ui by viewModel.uiState.collectAsState()
    val todayHistoryData = ui.todayHistoryData
    val beforeHistoryData = ui.beforeHistoryData
    val resources = LocalResources.current
    val navigator = LocalNavigator.current
    val snackbarHostState = LocalSnackbarHostState.current
    viewModel.onEvent<HistoryListUiEvent.Delete.Failure> {
        snackbarHostState.showSnackbar(
            resources.getString(
                R.string.delete_history_failure,
                it.errorMsg
            )
        )
    }
    viewModel.onEvent<HistoryListUiEvent.Delete.Success> {
        snackbarHostState.showSnackbar(resources.getString(R.string.delete_history_success))
    }
    val lazyListState = rememberLazyListState()
    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        LoadMoreLayout(
            isLoading = ui.isLoadingMore,
            enableLoadMore = !ui.isLoadingMore && ui.error == null,
            onLoadMore = {
                if (ui.hasMore && !ui.isLoadingMore && ui.error == null) {
                    viewModel.send(HistoryListUiIntent.LoadMore(ui.currentPage + 1))
                }
            },
            loadEnd = !ui.hasMore && ui.error == null,
            lazyListState = lazyListState,
            isEmpty = todayHistoryData.isEmpty() && beforeHistoryData.isEmpty()
        ) {
            MyLazyColumn(
                modifier = Modifier
                    .fillMaxSize(),
                state = lazyListState
            ) {
                if (ui.error == null && !ui.hasMore && !ui.isLoadingMore && todayHistoryData.isEmpty() && beforeHistoryData.isEmpty()) {
                    item("history_empty") {
                        EmptyState(
                            title = stringResource(R.string.tip_no_history),
                            modifier = Modifier.fillParentMaxSize(),
                            illustration = EmptyIllustration.Box,
                            scrollable = false,
                        )
                    }
                }
                listOf(
                    R.string.title_history_today to todayHistoryData,
                    R.string.title_history_before to beforeHistoryData,
                ).forEach { (label, entries) ->
                    if (entries.isEmpty()) return@forEach
                    stickyHeader(key = "history-section-$label") {
                        GroupedListHeading(stringResource(label))
                    }
                    itemsIndexed(entries, key = { _, history -> history.id }) { index, info ->
                        HistoryItem(
                            info,
                            first = index == 0,
                            last = index == entries.lastIndex,
                            onDelete = {
                                viewModel.send(HistoryListUiIntent.Delete(it.id))
                            },
                            onClick = {
                                when (it.type) {
                                    HistoryUtil.TYPE_FORUM -> {
                                        navigator.navigate(ForumPageDestination(it.data))
                                    }

                                    HistoryUtil.TYPE_THREAD -> {
                                        val extra =
                                            if (it.extras != null) it.extras.fromJson<ThreadHistoryInfoBean>() else null
                                        navigator.navigate(
                                            ThreadPageDestination(
                                                it.data.toLong(),
                                                postId = extra?.pid?.toLongOrNull() ?: 0L,
                                                seeLz = extra?.isSeeLz ?: false,
                                                from = ThreadPageFrom.FROM_HISTORY
                                            )
                                        )
                                    }
                                }
                            }
                        )
                    }
                }
                if (ui.error != null) item("history_retry") {
                    Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                        PlatformInlineAction(onClick = { viewModel.send(HistoryListUiIntent.LoadMore(ui.currentPage)) }) {
                            Text(stringResource(R.string.button_retry))
                        }
                    }
                }
            }
        }
    }
}


@Composable
private fun HistoryItem(
    info: History,
    first: Boolean,
    last: Boolean,
    modifier: Modifier = Modifier,
    onClick: (History) -> Unit = {},
    onDelete: (History) -> Unit = {},
) {
    val menuState = rememberMenuState()
    LongClickMenu(
        modifier = Modifier.fluxListCard(first, last),
        shape = androidx.compose.ui.graphics.RectangleShape,
        menuContent = {
            PlatformMenuItem(onClick = {
                onDelete(info)
                menuState.expanded = false
            }) {
                MenuLabel(R.string.title_delete)
            }
        },
        menuState = menuState,
        onClick = { onClick(info) }
    ) {
        if (LocalFlowDesign.current == FlowDesign.Glass) {
            GlassLibraryRow(
                last = last,
                modifier = modifier,
                avatar = { Avatar(data = info.avatar, size = 42.dp, contentDescription = null) },
                title = info.title,
                details = {
                    val time = DateTimeUtils.getRelativeTimeString(LocalContext.current, info.timestamp)
                    val author = info.username?.takeIf { info.type == HistoryUtil.TYPE_THREAD && it.isNotBlank() }
                    Text(listOfNotNull(author, time).joinToString(" · "), fontSize = 13.sp,
                        color = ExtendedTheme.colors.textSecondary)
                }
            )
            return@LongClickMenu
        }
        val colors = androidx.compose.material3.MaterialTheme.colorScheme
        val time = DateTimeUtils.getRelativeTimeString(LocalContext.current, info.timestamp)
        val author = info.username?.takeIf { info.type == HistoryUtil.TYPE_THREAD && it.isNotBlank() }
        Row(
            modifier.fillMaxWidth().padding(FlowSpacing.postPadding),
            horizontalArrangement = Arrangement.spacedBy(FlowSpacing.postPadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Avatar(data = info.avatar, size = FlowSpacing.control, contentDescription = null)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(FlowSpacing.small)) {
                Text(info.title, color = colors.onSurface, fontSize = 16.sp,
                    lineHeight = 21.sp, fontWeight = FontWeight.Medium)
                Text(listOfNotNull(author, time).joinToString(" \u00b7 "),
                    color = colors.onSurfaceVariant, fontSize = 12.sp, lineHeight = 16.sp)
            }
        }
    }
}
