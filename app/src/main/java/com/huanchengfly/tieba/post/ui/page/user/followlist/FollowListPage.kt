package com.huanchengfly.tieba.post.ui.page.user.followlist

import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign
import com.huanchengfly.tieba.post.ui.widgets.compose.GlassDirectoryRow
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import com.huanchengfly.tieba.post.ui.widgets.compose.PlatformDropdownMenu
import com.huanchengfly.tieba.post.ui.widgets.compose.PlatformMenuItem
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.huanchengfly.tieba.post.ui.widgets.compose.PlatformInlineAction
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.api.models.FollowListBean
import com.huanchengfly.tieba.post.arch.collectPartialAsState
import com.huanchengfly.tieba.post.arch.getOrNull
import com.huanchengfly.tieba.post.arch.pageViewModel
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.page.destinations.UserProfilePageDestination
import com.huanchengfly.tieba.post.ui.widgets.compose.Avatar
import com.huanchengfly.tieba.post.ui.widgets.compose.FlowRefreshBox
import com.huanchengfly.tieba.post.ui.widgets.compose.BackNavigationIcon
import com.huanchengfly.tieba.post.ui.widgets.compose.ErrorScreen
import com.huanchengfly.tieba.post.ui.widgets.compose.LazyLoad
import com.huanchengfly.tieba.post.ui.widgets.compose.LoadMoreLayout
import com.huanchengfly.tieba.post.ui.widgets.compose.MyLazyColumn
import com.huanchengfly.tieba.post.ui.widgets.compose.MyScaffold
import com.huanchengfly.tieba.post.ui.widgets.compose.Sizes
import com.huanchengfly.tieba.post.ui.widgets.compose.TitleCentredToolbar
import com.huanchengfly.tieba.post.ui.widgets.compose.states.StateScreen
import com.huanchengfly.tieba.post.utils.AccountUtil
import com.huanchengfly.tieba.post.utils.StringUtil
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import kotlinx.collections.immutable.persistentListOf

private enum class FollowListFilter { All, Mutual }

@Destination
@OptIn(ExperimentalMaterialApi::class)
@Composable
fun FollowListPage(
    uid: Long = 0,
    fans: Boolean = false,
    navigator: DestinationsNavigator,
    viewModel: FollowListViewModel = pageViewModel(key = "relationships_${uid}_${fans}_${AccountUtil.LocalAccount.current?.uid}"),
) {
    val targetUid = uid.takeIf { it > 0 } ?: AccountUtil.LocalAccount.current?.uid?.toLongOrNull()
    val showActions = !fans && (uid == 0L || uid == AccountUtil.LocalAccount.current?.uid?.toLongOrNull())

    fun refresh() {
        viewModel.send(FollowListUiIntent.Refresh(if (showActions) null else targetUid, fans))
    }

    LazyLoad(loaded = viewModel.initialized) {
        refresh()
        viewModel.initialized = true
    }
    val isRefreshing by viewModel.uiState.collectPartialAsState(
        prop1 = FollowListUiState::isRefreshing,
        initial = true
    )
    val isLoadingMore by viewModel.uiState.collectPartialAsState(
        prop1 = FollowListUiState::isLoadingMore,
        initial = false
    )
    val error by viewModel.uiState.collectPartialAsState(
        prop1 = FollowListUiState::error,
        initial = null
    )
    val currentPage by viewModel.uiState.collectPartialAsState(
        prop1 = FollowListUiState::currentPage,
        initial = 1
    )
    val hasMore by viewModel.uiState.collectPartialAsState(
        prop1 = FollowListUiState::hasMore,
        initial = false
    )
    val totalFollowNum by viewModel.uiState.collectPartialAsState(
        prop1 = FollowListUiState::totalFollowNum,
        initial = 0
    )
    val hasLoaded by viewModel.uiState.collectPartialAsState(
        prop1 = FollowListUiState::hasLoaded, initial = false,
    )
    val tipsText by viewModel.uiState.collectPartialAsState(
        prop1 = FollowListUiState::tipsText,
        initial = null
    )
    val users by viewModel.uiState.collectPartialAsState(
        prop1 = FollowListUiState::users,
        initial = persistentListOf()
    )
    val unfollowedIds by viewModel.uiState.collectPartialAsState(
        prop1 = FollowListUiState::unfollowedIds,
        initial = emptySet()
    )

    var filter by rememberSaveable { mutableStateOf(FollowListFilter.All) }

    val isEmpty by remember {
        derivedStateOf { users.isEmpty() }
    }
    val isError by remember {
        derivedStateOf { error != null }
    }

    val displayUsers = remember(users, filter) {
        when (filter) {
            FollowListFilter.All -> users
            FollowListFilter.Mutual -> users.filter { it.hasConcerned == 2 }
        }
    }

    MyScaffold(
        topBar = {
            TitleCentredToolbar(
                title = {
                    Text(
                        text = stringResource(id = if (fans) R.string.title_fans_list else R.string.title_follow_list),
                        style = MaterialTheme.typography.h6,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    BackNavigationIcon(onBackPressed = { navigator.navigateUp() })
                }
            )
        }
    ) { contentPaddings ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPaddings)
        ) {
            FollowListHeader(
                filter = filter,
                onFilterChange = { filter = it },
                totalFollowNum = totalFollowNum,
                tipsText = tipsText,
                showFilter = showActions,
                fans = fans,
                countKnown = !fans || hasLoaded,
                failed = error != null,
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                StateScreen(
                    modifier = Modifier.fillMaxSize(),
                    isEmpty = isEmpty,
                    isError = isError,
                    isLoading = isRefreshing,
                    onReload = ::refresh,
                    errorScreen = {
                        if (!fans) {
                            ErrorScreen(error = error.getOrNull())
                        } else Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(stringResource(R.string.tip_fans_load_failed))
                            Text(
                                text = fansErrorDetail(error.getOrNull()),
                                color = ExtendedTheme.colors.textSecondary,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(top = 8.dp),
                            )
                            PlatformInlineAction(onClick = ::refresh) {
                                Text(stringResource(R.string.btn_reload))
                            }
                        }
                    },
                ) {
                    val pullRefreshState = rememberPullRefreshState(
                        refreshing = isRefreshing,
                        onRefresh = ::refresh
                    )
                    val lazyListState = rememberLazyListState()
                    FlowRefreshBox(pullRefreshState, isRefreshing,
                        modifier = Modifier
                            .fillMaxSize()
                            .pullRefresh(pullRefreshState)
                    ) {
                        LoadMoreLayout(
                            isLoading = isLoadingMore,
                            onLoadMore = {
                                if (hasMore) {
                                    viewModel.send(FollowListUiIntent.LoadMore(currentPage, if (showActions) null else targetUid, fans))
                                }
                            },
                            loadEnd = !hasMore,
                            lazyListState = lazyListState
                        ) {
                            FollowList(
                                data = displayUsers,
                                unfollowedIds = unfollowedIds,
                                showButton = showActions,
                                onUnfollow = { item ->
                                    val portrait = item.portrait
                                    val tbs = AccountUtil.getAccountInfo { this.tbs }
                                    if (portrait != null && tbs != null) {
                                        viewModel.send(
                                            FollowListUiIntent.Unfollow(
                                                item.id,
                                                portrait,
                                                tbs
                                            )
                                        )
                                    }
                                },
                                onFollow = { item ->
                                    val portrait = item.portrait
                                    val tbs = AccountUtil.getAccountInfo { this.tbs }
                                    if (portrait != null && tbs != null) {
                                        viewModel.send(
                                            FollowListUiIntent.Follow(
                                                item.id,
                                                portrait,
                                                tbs
                                            )
                                        )
                                    }
                                },
                                onClick = { item ->
                                    navigator.navigate(UserProfilePageDestination(item.id))
                                },
                                lazyListState = lazyListState
                            )
                        }

                    }
                }
            }
        }
    }
}

@Composable
private fun FollowListHeader(
    filter: FollowListFilter,
    onFilterChange: (FollowListFilter) -> Unit,
    totalFollowNum: Int,
    tipsText: String?,
    showFilter: Boolean = true,
    fans: Boolean = false,
    countKnown: Boolean = true,
    failed: Boolean = false,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = if (countKnown) stringResource(id = if (fans) R.string.text_fans_list_count else R.string.text_follow_list_count, totalFollowNum)
                    else if (failed) "粉丝列表未加载" else "正在加载粉丝…",
                style = MaterialTheme.typography.body2,
                color = ExtendedTheme.colors.textSecondary
            )
            if (showFilter && LocalFlowDesign.current == FlowDesign.Pixel) {
                Box {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(color = ExtendedTheme.colors.chip)
                            .clickable { expanded = true }
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = stringResource(
                                id = if (filter == FollowListFilter.All) {
                                    R.string.filter_follow_all
                                } else {
                                    R.string.filter_follow_mutual
                                }
                            ),
                            fontSize = 13.sp,
                            color = ExtendedTheme.colors.text
                        )
                        Icon(
                            imageVector = Icons.Rounded.ArrowDropDown,
                            contentDescription = null,
                            tint = ExtendedTheme.colors.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    PlatformDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        PlatformMenuItem(
                            onClick = {
                                onFilterChange(FollowListFilter.All)
                                expanded = false
                            }
                        ) {
                            Text(text = stringResource(id = R.string.filter_follow_all))
                        }
                        PlatformMenuItem(
                            onClick = {
                                onFilterChange(FollowListFilter.Mutual)
                                expanded = false
                            }
                        ) {
                            Text(text = stringResource(id = R.string.filter_follow_mutual))
                        }
                    }
                }
            }
        }
        if (showFilter && LocalFlowDesign.current == FlowDesign.Glass) {
            com.huanchengfly.tieba.post.ui.widgets.compose.FlowSegmentedPill(
                first = com.huanchengfly.tieba.post.ui.widgets.compose.FlowSegment(stringResource(R.string.filter_follow_all)),
                second = com.huanchengfly.tieba.post.ui.widgets.compose.FlowSegment(stringResource(R.string.filter_follow_mutual)),
                selectedIndex = if (filter == FollowListFilter.All) 0 else 1,
                onSelect = { onFilterChange(if (it == 0) FollowListFilter.All else FollowListFilter.Mutual) },
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), verticalInset = 5.dp
            )
        }
        tipsText?.let {
            Text(
                text = it,
                fontSize = 12.sp,
                color = ExtendedTheme.colors.textSecondary,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }
    }
}

@Composable
private fun FollowList(
    data: List<FollowListBean.FollowUserBean>,
    unfollowedIds: Set<Long>,
    showButton: Boolean = true,
    onUnfollow: (FollowListBean.FollowUserBean) -> Unit,
    onFollow: (FollowListBean.FollowUserBean) -> Unit,
    onClick: (FollowListBean.FollowUserBean) -> Unit,
    lazyListState: LazyListState = rememberLazyListState(),
) {
    MyLazyColumn(state = lazyListState) {
        items(
            items = data,
            key = { it.id }
        ) {
            val unfollowed = it.id in unfollowedIds
            FollowListItem(
                item = it,
                unfollowed = unfollowed,
                showButton = showButton,
                onButtonClick = {
                    if (unfollowed) {
                        onFollow(it)
                    } else {
                        onUnfollow(it)
                    }
                },
                onClick = { onClick(it) }
            )
        }
    }
}

@Composable
private fun FollowListItem(
    item: FollowListBean.FollowUserBean,
    unfollowed: Boolean,
    showButton: Boolean = true,
    onButtonClick: () -> Unit,
    onClick: () -> Unit,
) {
    if (LocalFlowDesign.current == FlowDesign.Glass) {
        GlassDirectoryRow(StringUtil.getAvatarUrl(item.portrait),
            StringUtil.getUsernameAnnotatedString(LocalContext.current, item.name.orEmpty(), item.nameShow),
            item.intro, onClick, action = if (!showButton) null else {
                {
                    val colors = ExtendedTheme.colors
                    val label = when {
                        unfollowed -> R.string.button_follow
                        item.hasConcerned == 2 -> R.string.filter_follow_mutual
                        else -> R.string.text_followed
                    }
                    Box(Modifier.clip(RoundedCornerShape(50)).clickable(
                        role = androidx.compose.ui.semantics.Role.Button, onClick = onButtonClick
                    ).padding(vertical = 7.dp)) {
                        Text(stringResource(label), Modifier.background(
                            if (unfollowed) colors.primary else colors.chip, RoundedCornerShape(50)
                        ).padding(horizontal = 14.dp, vertical = 8.dp),
                            fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                            color = if (unfollowed) colors.onPrimary else colors.primary)
                    }
                }
            })
        return
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Avatar(
            data = StringUtil.getAvatarUrl(item.portrait),
            size = Sizes.Small,
            contentDescription = item.name
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = StringUtil.getUsernameAnnotatedString(
                    LocalContext.current,
                    item.name.orEmpty(),
                    item.nameShow
                ),
                style = MaterialTheme.typography.subtitle1,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val subText = item.intro
            if (!subText.isNullOrBlank()) {
                Text(
                    text = subText,
                    style = MaterialTheme.typography.body2,
                    color = ExtendedTheme.colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (showButton) {
            FollowListFollowButton(
                text = when {
                    unfollowed -> stringResource(id = R.string.button_follow)
                    item.hasConcerned == 2 -> stringResource(id = R.string.filter_follow_mutual)
                    else -> stringResource(id = R.string.text_followed)
                },
                followed = !unfollowed,
                onClick = onButtonClick,
            )
        }
    }
}

@Composable
private fun FollowListFollowButton(
    text: String,
    followed: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = androidx.compose.material3.MaterialTheme.colorScheme
    androidx.compose.material3.Button(
        onClick = onClick,
        modifier = modifier.widthIn(min = 80.dp),
        elevation = null,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp),
        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
            containerColor = if (followed) palette.secondaryContainer else palette.primary,
            contentColor = if (followed) palette.onSecondaryContainer else palette.onPrimary
        )
    ) {
        androidx.compose.material3.Text(text, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
