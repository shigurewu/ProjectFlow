package com.huanchengfly.tieba.post.ui.page.main.home

import com.huanchengfly.tieba.post.ui.theme.flow.platformFling

import com.huanchengfly.tieba.post.ui.widgets.compose.MenuLabel

import com.huanchengfly.tieba.post.utils.localDataOwner
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import com.huanchengfly.tieba.post.ui.widgets.compose.PlatformMenuItem
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.ui.text.style.TextOverflow
import com.huanchengfly.tieba.post.ui.theme.flow.FlowSpacing
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.FlowGlassShapes
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.Center
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.google.accompanist.drawablepainter.rememberDrawablePainter
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.arch.GlobalEvent
import com.huanchengfly.tieba.post.arch.collectPartialAsState
import com.huanchengfly.tieba.post.arch.onGlobalEvent
import com.huanchengfly.tieba.post.arch.pageViewModel
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.page.LocalNavigator
import com.huanchengfly.tieba.post.ui.page.destinations.ForumPageDestination
import com.huanchengfly.tieba.post.ui.page.main.LocalMainBottomInsets
import com.huanchengfly.tieba.post.ui.page.main.OnTabReselected
import com.huanchengfly.tieba.post.ui.page.destinations.LoginPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.SearchPageDestination
import com.huanchengfly.tieba.post.ui.widgets.compose.ActionItem
import com.huanchengfly.tieba.post.ui.widgets.compose.EmptyIllustration
import com.huanchengfly.tieba.post.ui.widgets.compose.EmptyState
import com.huanchengfly.tieba.post.ui.widgets.compose.FlowRefreshBox
import com.huanchengfly.tieba.post.ui.widgets.compose.Avatar
import com.huanchengfly.tieba.post.ui.widgets.compose.Button
import com.huanchengfly.tieba.post.ui.widgets.compose.Chip
import com.huanchengfly.tieba.post.ui.widgets.compose.ConfirmDialog
import com.huanchengfly.tieba.post.ui.widgets.compose.ErrorScreen
import com.huanchengfly.tieba.post.ui.widgets.compose.LongClickMenu
import com.huanchengfly.tieba.post.ui.widgets.compose.MenuState
import com.huanchengfly.tieba.post.ui.widgets.compose.MyLazyVerticalGrid
import com.huanchengfly.tieba.post.ui.widgets.compose.MyScaffold
import com.huanchengfly.tieba.post.ui.widgets.compose.TextButton
import com.huanchengfly.tieba.post.ui.widgets.compose.TipScreen
import com.huanchengfly.tieba.post.ui.widgets.compose.Toolbar
import com.huanchengfly.tieba.post.ui.widgets.compose.accountNavIconIfCompact
import com.huanchengfly.tieba.post.ui.widgets.compose.debounceClickable
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberDialogState
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberMenuState
import com.huanchengfly.tieba.post.ui.widgets.compose.states.StateScreen
import com.huanchengfly.tieba.post.utils.AccountUtil
import com.huanchengfly.tieba.post.utils.AccountUtil.LocalAccount
import com.huanchengfly.tieba.post.utils.ImageUtil
import com.huanchengfly.tieba.post.utils.StringUtil.getShortNumString
import com.huanchengfly.tieba.post.utils.TiebaUtil
import com.huanchengfly.tieba.post.utils.appPreferences
import kotlinx.collections.immutable.persistentListOf

private fun getGridCells(
    context: Context,
    listSingle: Boolean = context.appPreferences.listSingle
): GridCells {
    return if (listSingle) {
        GridCells.Fixed(1)
    } else {
        GridCells.Adaptive(156.dp)
    }
}

@Preview("SearchBoxPreview")
@Composable
fun SearchBoxPreview() {
    SearchBox(
        backgroundColor = Color(0xFFF8F8F8),
        contentColor = Color(0xFFBFBFBF),
        onClick = {}
    )
}

@Composable
fun SearchBox(
    modifier: Modifier = Modifier,
    backgroundColor: Color = ExtendedTheme.colors.topBarSurface,
    contentColor: Color = ExtendedTheme.colors.onTopBarSurface,
    outerPadding: Dp = 12.dp,
    compact: Boolean = false,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .padding(horizontal = 16.dp, vertical = outerPadding)
    ) {
        Surface(
            color = backgroundColor,
            contentColor = contentColor,
            shape = com.huanchengfly.tieba.post.ui.theme.flow.FlowShapes.pill,
            modifier = Modifier
                .fillMaxWidth()
                .debounceClickable(onClick = onClick)
        ) {
            Row(
                verticalAlignment = CenterVertically,
                modifier = Modifier
                    .then(if (compact) Modifier.heightIn(min = 56.dp) else Modifier)
                        .padding(horizontal = 16.dp, vertical = if (compact) 8.dp else 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    modifier = Modifier
                        .align(CenterVertically)
                        .size(if (compact) 20.dp else 24.dp),
                )
                Spacer(modifier = Modifier.width(if (compact) 10.dp else 16.dp))
                Text(
                    text = stringResource(id = R.string.hint_search),
                    modifier = Modifier.align(CenterVertically),
                    fontSize = if (compact) 14.sp else 16.sp
                )
            }
        }
    }
}

@Composable
private fun Header(
    text: String,
    modifier: Modifier = Modifier,
    invert: Boolean = false
) {
    if (LocalFlowDesign.current == FlowDesign.Glass) {
        Text(text, modifier.padding(start = FlowSpacing.postPadding),
            color = ExtendedTheme.colors.textSecondary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        return
    }
    Chip(
        text = text,
        modifier = Modifier
            .padding(start = 16.dp)
            .then(modifier),
        invertColor = invert
    )
}

@Composable
private fun ForumItemMenuContent(
    menuState: MenuState,
    isTopForum: Boolean,
    onDeleteTopForum: () -> Unit,
    onAddTopForum: () -> Unit,
    onCopyName: () -> Unit,
    onUnfollow: () -> Unit,
) {
    PlatformMenuItem(
        onClick = {
            if (isTopForum) {
                onDeleteTopForum()
            } else {
                onAddTopForum()
            }
            menuState.expanded = false
        }
    ) {
        if (isTopForum) {
            Text(text = stringResource(id = R.string.menu_top_del))
        } else {
            Text(text = stringResource(id = R.string.menu_top))
        }
    }
    PlatformMenuItem(
        onClick = {
            onCopyName()
            menuState.expanded = false
        }
    ) {
        MenuLabel(R.string.title_copy_forum_name)
    }
    PlatformMenuItem(
        onClick = {
            onUnfollow()
            menuState.expanded = false
        }
    ) {
        MenuLabel(R.string.button_unfollow)
    }
}

@Composable
private fun ForumItemContent(
    item: HomeUiState.Forum,
    listSingle: Boolean
) {
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val colors = androidx.compose.material3.MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Avatar(data = item.avatar, size = if (listSingle) 40.dp else 32.dp,
                contentDescription = null, shape = if (glass) FlowGlassShapes.control else CircleShape)
            Column(Modifier.weight(1f)) {
                Text(item.forumName, color = colors.onSurface, fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp, lineHeight = 21.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (listSingle) Text(stringResource(R.string.hot_num, item.hotNum.getShortNumString()),
                    fontSize = 13.sp, lineHeight = 18.sp, color = colors.onSurfaceVariant)
            }
            if (listSingle) ForumLevel(item, glass)
        }
        if (!listSingle) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(R.string.hot_num, item.hotNum.getShortNumString()),
                    modifier = Modifier.weight(1f), fontSize = 12.sp, lineHeight = 16.sp,
                    color = colors.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                ForumLevel(item, glass)
            }
        }
    }
}

@Composable
private fun ForumItem(
    item: HomeUiState.Forum,
    listSingle: Boolean,
    onClick: (HomeUiState.Forum) -> Unit,
    onUnfollow: (HomeUiState.Forum) -> Unit,
    onAddTopForum: (HomeUiState.Forum) -> Unit,
    onDeleteTopForum: (HomeUiState.Forum) -> Unit,
    isTopForum: Boolean = false,
) {
    val context = LocalContext.current
    val menuState = rememberMenuState()
    val colors = androidx.compose.material3.MaterialTheme.colorScheme
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val shape = if (glass) FlowGlassShapes.item else com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowListLayout.current.cardShape
    LongClickMenu(
        modifier = Modifier
            .padding(horizontal = 4.dp)
            .background(if (glass) ExtendedTheme.colors.card else colors.surfaceContainer, shape),
        shape = shape,
        menuContent = {
            ForumItemMenuContent(
                menuState = menuState,
                isTopForum = isTopForum,
                onDeleteTopForum = { onDeleteTopForum(item) },
                onAddTopForum = { onAddTopForum(item) },
                onCopyName = {
                    TiebaUtil.copyText(context, item.forumName)
                },
                onUnfollow = { onUnfollow(item) }
            )
        },
        menuState = menuState,
        onClick = {
            onClick(item)
        }
    ) {
        ForumItemContent(item = item, listSingle = listSingle)
    }
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun HomePage(
    viewModel: HomeViewModel = pageViewModel(key = "home_" + localDataOwner(LocalAccount.current?.uid)),
    canOpenExplore: Boolean = false,
    onOpenExplore: () -> Unit = {},
) {
    val account = LocalAccount.current
    val context = LocalContext.current
    val navigator = LocalNavigator.current
    val isLoading by viewModel.uiState.collectPartialAsState(
        prop1 = HomeUiState::isLoading,
        initial = false
    )
    val forums by viewModel.uiState.collectPartialAsState(
        prop1 = HomeUiState::forums,
        initial = persistentListOf()
    )
    val topForums by viewModel.uiState.collectPartialAsState(
        prop1 = HomeUiState::topForums,
        initial = persistentListOf()
    )
    val historyForums by viewModel.uiState.collectPartialAsState(
        prop1 = HomeUiState::historyForums,
        initial = persistentListOf()
    )
    val expandHistoryForum by viewModel.uiState.collectPartialAsState(
        prop1 = HomeUiState::expandHistoryForum,
        initial = true
    )
    val error by viewModel.uiState.collectPartialAsState(
        prop1 = HomeUiState::error,
        initial = null
    )
    val hasLoaded by viewModel.uiState.collectPartialAsState(
        prop1 = HomeUiState::hasLoaded,
        initial = false
    )
    val isLoggedIn = remember(account) { account != null }
    // 登录态冷启动时账号改为后台加载：未登录就绪信号必须等账号首轮加载完成，
    // 否则首帧误判未登录会让启动屏提前退场、闪现「你还未登录」
    val isEmpty by remember { derivedStateOf { forums.isEmpty() } }
    val showEmptyState by remember {
        derivedStateOf { isEmpty && (!isLoggedIn || hasLoaded) }
    }
    val hasTopForum by remember { derivedStateOf { topForums.isNotEmpty() } }
    val showHistoryForum by remember { derivedStateOf { context.appPreferences.homePageShowHistoryForum && historyForums.isNotEmpty() } }
    var listSingle by remember { mutableStateOf(context.appPreferences.listSingle) }
    val isError by remember { derivedStateOf { error != null } }
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val grid = rememberLazyGridState()
    val titleCollapsed by remember(grid) { derivedStateOf { grid.firstVisibleItemIndex > 0 } }
    val showGrid = !showEmptyState
    val gridCells by remember { derivedStateOf { getGridCells(context, listSingle) } }


    onGlobalEvent<GlobalEvent.Refresh>(
        filter = { it.key == "home" }
    ) {
        if (isLoggedIn) viewModel.send(HomeUiIntent.Refresh)
    }

    // 底栏再次点击「首页」：直接监听 tick，确保一定触发刷新
    OnTabReselected("home", isLoggedIn) {
        viewModel.send(HomeUiIntent.Refresh)
    }

    var unfollowForum by remember { mutableStateOf<HomeUiState.Forum?>(null) }
    val confirmUnfollowDialog = rememberDialogState()
    ConfirmDialog(
        dialogState = confirmUnfollowDialog,
        onConfirm = {
            unfollowForum?.let {
                viewModel.send(HomeUiIntent.Unfollow(it.forumId, it.forumName))
            }
        },
    ) {
        Text(
            text = stringResource(
                id = R.string.title_dialog_unfollow_forum,
                unfollowForum?.forumName.orEmpty()
            )
        )
    }

    LaunchedEffect(Unit) {
        if (isLoggedIn && !viewModel.initialized) {
            viewModel.send(HomeUiIntent.RefreshHistory)
            viewModel.send(HomeUiIntent.Refresh)
        }
    }

    val colors = androidx.compose.material3.MaterialTheme.colorScheme
    MyScaffold(
        backgroundColor = Color.Transparent,
        topBar = {
            Column(modifier = Modifier.background(colors.background)) {
                Toolbar(
                    title = {
                        if (!glass || (showGrid && titleCollapsed)) Text(
                            stringResource(R.string.flow_spaces),
                            style = if (glass) androidx.compose.material3.MaterialTheme.typography.titleMedium
                                else androidx.compose.material3.MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = accountNavIconIfCompact(),
                    actions = {
                        if (glass && showGrid && titleCollapsed) {
                            ActionItem(Icons.Rounded.Search, stringResource(R.string.hint_search)) {
                                navigator.navigate(SearchPageDestination)
                            }
                        }
                        ActionItem(
                            icon = ImageVector.vectorResource(id = R.drawable.ic_oksign),
                            contentDescription = stringResource(id = R.string.title_oksign)
                        ) {
                            TiebaUtil.startSign(context)
                        }
                        ActionItem(
                            icon = if (listSingle) Icons.Rounded.GridView else Icons.Outlined.ViewAgenda,
                            contentDescription = stringResource(if (listSingle) R.string.title_switch_grid else R.string.title_switch_list_single)
                        ) {
                            context.appPreferences.listSingle = !listSingle
                            listSingle = !listSingle
                        }
                    }
                )
                if (glass && !showGrid) GlassCommunityHeading { navigator.navigate(SearchPageDestination) }
                if (!glass) SearchBox(
                    outerPadding = FlowSpacing.medium,
                    modifier = Modifier.padding(bottom = FlowSpacing.small),
                    backgroundColor = colors.surfaceContainerHigh,
                    contentColor = colors.onSurfaceVariant
                ) {
                    navigator.navigate(SearchPageDestination)
                }
            }
        },
        modifier = Modifier.fillMaxSize(),
    ) { contentPaddings ->
        val pullRefreshState = rememberPullRefreshState(
            refreshing = isLoading,
            onRefresh = { if (isLoggedIn) viewModel.send(HomeUiIntent.Refresh) }
        )
        FlowRefreshBox(pullRefreshState, isLoading,
            modifier = Modifier
                .pullRefresh(pullRefreshState)
                .padding(contentPaddings)
        ) {
            Column {
                StateScreen(
                    isEmpty = showEmptyState,
                    isError = isError,
                    isLoading = isLoading,
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    onReload = {
                        if (isLoggedIn) viewModel.send(HomeUiIntent.Refresh)
                    },
                    emptyScreen = {
                        EmptyScreen(
                            loggedIn = isLoggedIn,
                            canOpenExplore = canOpenExplore,
                            onOpenExplore = onOpenExplore
                        )
                    },
                    errorScreen = {
                        error?.let { ErrorScreen(error = it) }
                    }
                ) {
                    MyLazyVerticalGrid(
                        columns = gridCells,
                        state = grid,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        contentPadding = PaddingValues(
                            start = 4.dp,
                            end = 4.dp,
                            bottom = 12.dp + LocalMainBottomInsets.current
                        ),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        if (glass && showGrid) {
                            item(key = "community-heading", span = { GridItemSpan(maxLineSpan) }) {
                                GlassCommunityHeading { navigator.navigate(SearchPageDestination) }
                            }
                        }
                        if (showHistoryForum) {
                            item(key = "HistoryForums", span = { GridItemSpan(maxLineSpan) }) {
                                val rotate by animateFloatAsState(
                                    targetValue = if (expandHistoryForum) 90f else 0f,
                                    label = "rotate"
                                )
                                Column {
                                    Row(
                                        verticalAlignment = CenterVertically,
                                        modifier = Modifier
                                            .clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null
                                            ) {
                                                viewModel.send(
                                                    HomeUiIntent.ToggleHistory(
                                                        expandHistoryForum
                                                    )
                                                )
                                            }
                                            .padding(vertical = 8.dp)
                                            .padding(end = 16.dp)
                                    ) {
                                        Header(
                                            text = stringResource(id = R.string.title_history_forum),
                                            invert = false
                                        )

                                        Spacer(modifier = Modifier.weight(1f))

                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                            contentDescription = stringResource(id = R.string.desc_show),
                                            modifier = Modifier
                                                .size(24.dp)
                                                .rotate(rotate)
                                        )
                                    }
                                    AnimatedVisibility(visible = expandHistoryForum) {
                                        LazyRow(
                                            flingBehavior = platformFling(),
                                            contentPadding = PaddingValues(bottom = 8.dp),
                                        ) {
                                            item(key = "Spacer1") {
                                                Spacer(modifier = Modifier.width(12.dp))
                                            }
                                            items(
                                                historyForums,
                                                key = { it.data }
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .padding(horizontal = 4.dp)
                                                        .height(IntrinsicSize.Min)
                                                        .clip(CircleShape)
                                                        .background(colors.surfaceContainerHigh)
                                                        .debounceClickable(onClick = {
                                                            navigator.navigate(
                                                                ForumPageDestination(
                                                                    it.data
                                                                )
                                                            )
                                                        })
                                                        .padding(4.dp),
                                                    verticalAlignment = CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Avatar(
                                                        data = it.avatar,
                                                        contentDescription = null,
                                                        size = 24.dp,
                                                        shape = CircleShape
                                                    )
                                                    Text(
                                                        text = it.title,
                                                        color = colors.onSurface,
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(end = 4.dp)
                                                    )
                                                }
                                            }
                                            item(key = "Spacer2") {
                                                Spacer(modifier = Modifier.width(12.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        if (hasTopForum) {
                            item(key = "TopForumHeader", span = { GridItemSpan(maxLineSpan) }) {
                                Column(
                                    modifier = Modifier.padding(vertical = 8.dp)
                                ) {
                                    Header(
                                        text = stringResource(id = R.string.title_top_forum),
                                        invert = true
                                    )
                                }
                            }
                            items(
                                items = topForums,
                                key = { "Top${it.forumId}" }
                            ) { item ->
                                ForumItem(
                                    item,
                                    listSingle,
                                    onClick = {
                                        navigator.navigate(ForumPageDestination(it.forumName))
                                    },
                                    onUnfollow = {
                                        unfollowForum = it
                                        confirmUnfollowDialog.show()
                                    },
                                    onAddTopForum = {
                                        viewModel.send(HomeUiIntent.TopForums.Add(it))
                                    },
                                    onDeleteTopForum = {
                                        viewModel.send(HomeUiIntent.TopForums.Delete(it.forumId))
                                    },
                                    isTopForum = true
                                )
                            }
                        }
                        if (showHistoryForum || hasTopForum) {
                            item(key = "ForumHeader", span = { GridItemSpan(maxLineSpan) }) {
                                Column(
                                    modifier = Modifier.padding(vertical = 8.dp)
                                ) {
                                    Header(text = stringResource(id = R.string.forum_list_title))
                                }
                            }
                        }
                        items(
                            items = forums,
                            key = { it.forumId }
                        ) { item ->
                            ForumItem(
                                item,
                                listSingle,
                                onClick = {
                                    navigator.navigate(ForumPageDestination(it.forumName))
                                },
                                onUnfollow = {
                                    unfollowForum = it
                                    confirmUnfollowDialog.show()
                                },
                                onAddTopForum = {
                                    viewModel.send(HomeUiIntent.TopForums.Add(it))
                                },
                                onDeleteTopForum = {
                                    viewModel.send(HomeUiIntent.TopForums.Delete(it.forumId))
                                }
                            )
                        }
                    }
                }
            }

        }
    }
}

@Composable
fun EmptyScreen(
    loggedIn: Boolean,
    canOpenExplore: Boolean,
    onOpenExplore: () -> Unit
) {
    val navigator = LocalNavigator.current
    EmptyState(
        title = stringResource(
            id = if (!loggedIn) R.string.title_empty_login else R.string.title_empty
        ),
        subtitle = if (!loggedIn) {
            stringResource(id = R.string.home_empty_login)
        } else null,
        illustration = EmptyIllustration.Astronaut,
        actions = {
            if (!loggedIn) {
                Button(
                    onClick = {
                        navigator.navigate(LoginPageDestination)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                ) {
                    Text(text = stringResource(id = R.string.button_login), color = ExtendedTheme.colors.onAccent)
                }
            }
            if (canOpenExplore) {
                TextButton(
                    onClick = onOpenExplore,
                    modifier = Modifier
                        .fillMaxWidth()
                ) {
                    Text(text = stringResource(id = R.string.button_go_to_explore), color = ExtendedTheme.colors.primary)
                }
            }
        },
    )
}

@Composable
private fun GlassCommunityHeading(search: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = FlowSpacing.gutter, vertical = FlowSpacing.medium)) {
        Text(stringResource(R.string.flow_spaces), color = ExtendedTheme.colors.text,
            fontSize = 34.sp, lineHeight = 40.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(FlowSpacing.medium))
        Box(Modifier.fillMaxWidth().heightIn(min = FlowSpacing.touch)
            .clip(FlowGlassShapes.control).clickable(role = androidx.compose.ui.semantics.Role.Button, onClick = search),
            contentAlignment = Center) {
            Row(Modifier.fillMaxWidth().background(ExtendedTheme.colors.text.copy(alpha = .075f), FlowGlassShapes.control)
                .padding(horizontal = FlowSpacing.postPadding, vertical = FlowSpacing.medium),
                horizontalArrangement = Arrangement.spacedBy(FlowSpacing.medium), verticalAlignment = CenterVertically) {
                Icon(Icons.Rounded.Search, null, Modifier.size(20.dp), tint = ExtendedTheme.colors.textSecondary)
                Text(stringResource(R.string.hint_search), color = ExtendedTheme.colors.textSecondary, fontSize = 16.sp)
            }
        }
    }
}

@Composable
private fun ForumLevel(item: HomeUiState.Forum, glass: Boolean) {
    val palette = androidx.compose.material3.MaterialTheme.colorScheme
    Row(Modifier.then(if (glass) Modifier else Modifier.background(palette.secondaryContainer, CircleShape)
        .padding(horizontal = FlowSpacing.medium, vertical = FlowSpacing.small)),
        verticalAlignment = CenterVertically, horizontalArrangement = Arrangement.spacedBy(FlowSpacing.small)) {
        Text("Lv." + item.levelId, color = if (glass) ExtendedTheme.colors.textSecondary else palette.onSecondaryContainer,
            fontSize = 12.sp, fontWeight = FontWeight.Medium)
        if (item.isSign) Icon(Icons.Rounded.Check, stringResource(R.string.tip_signed),
            Modifier.size(16.dp), tint = if (glass) ExtendedTheme.colors.primary else palette.onSecondaryContainer)
    }
}

@Composable
private fun GlassForumRow(item: HomeUiState.Forum) {
    Row(Modifier.fillMaxWidth().padding(FlowSpacing.postPadding), verticalAlignment = CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(FlowSpacing.postPadding)) {
        Avatar(data = item.avatar, size = FlowSpacing.control, contentDescription = null, shape = FlowGlassShapes.control)
        Column(Modifier.weight(1f)) {
            Text(item.forumName, fontSize = 16.sp, lineHeight = 21.sp, fontWeight = FontWeight.SemiBold,
                color = ExtendedTheme.colors.text, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(stringResource(R.string.hot_num, item.hotNum.getShortNumString()),
                color = ExtendedTheme.colors.textSecondary, fontSize = 13.sp)
        }
        ForumLevel(item, true)
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, Modifier.size(18.dp), tint = ExtendedTheme.colors.textSecondary)
    }
}

@Composable
private fun ForumTile(item: HomeUiState.Forum) {
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    Column(Modifier.fillMaxWidth().padding(FlowSpacing.postPadding),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(FlowSpacing.small)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween) {
            Avatar(data = item.avatar, size = FlowSpacing.postAvatar,
                contentDescription = null, shape = if (glass) FlowGlassShapes.control else CircleShape)
            ForumLevel(item, glass)
        }
        Text(item.forumName, color = ExtendedTheme.colors.text,
            fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 21.sp,
            maxLines = 2, overflow = TextOverflow.Ellipsis)
        Text(stringResource(R.string.hot_num, item.hotNum.getShortNumString()),
            color = ExtendedTheme.colors.textSecondary, fontSize = 13.sp, lineHeight = 18.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)

    }
}
