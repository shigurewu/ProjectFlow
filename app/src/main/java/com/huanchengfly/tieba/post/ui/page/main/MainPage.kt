package com.huanchengfly.tieba.post.ui.page.main


import androidx.compose.foundation.layout.consumeWindowInsets
import com.huanchengfly.tieba.post.ui.page.main.home.HomeUiState
import kotlinx.collections.immutable.persistentListOf
import com.huanchengfly.tieba.post.ui.theme.flow.FlowSpacing
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign
import androidx.compose.material.icons.rounded.Add
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import com.huanchengfly.tieba.post.ui.page.destinations.ReplyPageDestination
import androidx.compose.animation.AnimatedVisibilityScope
import com.huanchengfly.tieba.post.ui.widgets.compose.LocalThreadVisibility

import com.huanchengfly.tieba.post.utils.localDataOwner
import androidx.compose.runtime.key
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.EaseInCubic
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.size
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.ui.Alignment
import androidx.compose.foundation.background
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import com.huanchengfly.tieba.post.ui.widgets.compose.DockShellHeight
import com.huanchengfly.tieba.post.ui.widgets.compose.DockBottomMargin
import com.huanchengfly.tieba.post.ui.widgets.compose.FloatingDock
import com.huanchengfly.tieba.post.ui.widgets.compose.bottomBarPlacement
import androidx.navigation.NavBackStackEntry
import androidx.compose.animation.slideOutHorizontally
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.ui.widgets.compose.RefreshCircleIcon
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import com.huanchengfly.tieba.post.LocalMainTabRequest
import com.huanchengfly.tieba.post.LocalNotificationCountFlow
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.arch.BaseComposeActivity.Companion.LocalWindowSizeClass
import com.huanchengfly.tieba.post.arch.GlobalEvent
import com.huanchengfly.tieba.post.arch.collectPartialAsState
import com.huanchengfly.tieba.post.arch.emitGlobalEvent
import com.huanchengfly.tieba.post.arch.pageViewModel
import com.huanchengfly.tieba.post.dataStore
import com.huanchengfly.tieba.post.collectPreferenceAsState
import com.huanchengfly.tieba.post.rememberPreferenceAsState
import com.huanchengfly.tieba.post.ui.theme.flow.bottomBarEnter
import com.huanchengfly.tieba.post.ui.theme.flow.bottomBarExit
import com.huanchengfly.tieba.post.ui.theme.flow.dockSpace
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.page.ProvideNavigator
import com.huanchengfly.tieba.post.ui.page.main.explore.ExplorePage
import com.huanchengfly.tieba.post.ui.page.main.home.HomePage
import com.huanchengfly.tieba.post.ui.page.main.home.HomeUiIntent
import com.huanchengfly.tieba.post.ui.page.main.home.HomeViewModel
import com.huanchengfly.tieba.post.ui.page.main.notifications.NotificationsHubPage
import com.huanchengfly.tieba.post.ui.page.main.user.UserPage
import com.huanchengfly.tieba.post.ui.widgets.compose.MyScaffold
import com.huanchengfly.tieba.post.utils.appPreferences
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootNavGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.launch
import com.huanchengfly.tieba.post.utils.AccountUtil
import com.huanchengfly.tieba.post.ui.page.chat.rememberImSessions
import com.huanchengfly.tieba.post.utils.AccountUtil.LocalAccount


@Composable
private fun NavigationWrapper(
    currentPosition: Int,
    onSelect: (Int) -> Unit,
    navigationItems: ImmutableList<NavigationItem>,
    layout: MainNavigationLayout,
    centered: Boolean,
    content: @Composable () -> Unit,
) {
    Row(modifier = Modifier.fillMaxSize()) {
        if (layout.side) {
            GlassSidebar(
                currentPosition = currentPosition,
                onSelect = onSelect,
                navigationItems = navigationItems,
                centered = centered, wide = layout == MainNavigationLayout.Sidebar
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {
            content()
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@RootNavGraph(start = true)
@Destination
@Composable
fun MainPage(
    navigator: DestinationsNavigator,
    animatedVisibilityScope: AnimatedVisibilityScope,
    navBackStackEntry: NavBackStackEntry,
    viewModel: MainViewModel = pageViewModel<MainUiIntent, MainViewModel>(emptyList()),
) {
    val windowSizeClass = LocalWindowSizeClass.current
    val account = LocalAccount.current

    val messageCount by viewModel.uiState.collectPartialAsState(
        prop1 = MainUiState::messageCount,
        initial = 0
    )

    val privateMessageCount = rememberImSessions().sumOf { it.unreadCount }

    val notificationCountFlow = LocalNotificationCountFlow.current
    LaunchedEffect(notificationCountFlow, viewModel) {
        notificationCountFlow.collect {
            viewModel.send(MainUiIntent.NewMessage.Receive(it))
        }
    }

    val hideExplore by LocalContext.current.dataStore.collectPreferenceAsState(
        key = booleanPreferencesKey("hideExplore"),
        defaultValue = LocalContext.current.appPreferences.hideExplore
    )
    val hideNotificationDot by LocalContext.current.dataStore.collectPreferenceAsState(
        key = booleanPreferencesKey("hideNotificationDot"),
        defaultValue = false
    )
    val defaultStart by rememberPreferenceAsState(
        key = intPreferencesKey("defaultStart"),
        defaultValue = LocalContext.current.appPreferences.defaultStart
    )
    var selectedTab by rememberSaveable {
        mutableStateOf(when (defaultStart) {
            1 -> if (hideExplore) "home" else "explore"
            2 -> MAIN_TAB_ID_NOTIFICATION
            3 -> "user"
            else -> "home"
        })
    }

    val homeOwner = localDataOwner(account?.uid)
    val homeViewModel = pageViewModel<HomeUiIntent, HomeViewModel>(
        initialIntent = if (account != null) listOf(HomeUiIntent.Refresh, HomeUiIntent.RefreshHistory) else emptyList(),
        key = "home_$homeOwner",
    )

    var showForumPicker by remember(account?.uid) { mutableStateOf(false) }
    val forums by homeViewModel.uiState.collectPartialAsState(HomeUiState::forums, persistentListOf())
    if (showForumPicker) {
        PostForumPicker(forums, onDismiss = { showForumPicker = false }) { id, name ->
            showForumPicker = false
            navigator.navigate(ReplyPageDestination(forumId = id, forumName = name, threadId = 0L))
        }
    }
    val coroutineScope = rememberCoroutineScope()
    val themeColors = ExtendedTheme.colors
    val unread = if (hideNotificationDot) 0 else messageCount + privateMessageCount
    val showRefresh = !MainTabUiState.exploreAtTop && MainTabUiState.currentTabId == "explore"
    val navigationItems = remember(hideExplore, unread, showRefresh) {
        MainTabs.items(hideExplore, unread, showRefresh)
    }
    val routes = remember(hideExplore) { MainRoute.visible(hideExplore) }
    val selectedIndex = routes.indexOfFirst { it.id == selectedTab }
    val safeCurrentPosition = if (selectedIndex >= 0) selectedIndex else routes.indexOf(MainRoute.Spaces)
    val visibleTab = routes[safeCurrentPosition].id
    val rtl = androidx.compose.ui.platform.LocalLayoutDirection.current == androidx.compose.ui.unit.LayoutDirection.Rtl
    val glassDesign = LocalFlowDesign.current == FlowDesign.Glass
    val headerCompose = !glassDesign || themeColors.isNightMode
    var reselectSignal by remember { mutableStateOf(TabReselectSignal()) }

    fun navigateTo(target: String, source: TabSource) {
        val action = resolveTabAction(routes, selectedTab, target, source) ?: return
        selectedTab = action.route.id
        if (action.reselect) {
            reselectSignal = TabReselectSignal(action.route.id, reselectSignal.tick + 1)
            MainTabUiState.reselectTick++
        }
        if (action.clearInbox) viewModel.send(MainUiIntent.NewMessage.Clear)
    }
    val onSelect: (Int) -> Unit = { index ->
        routes.getOrNull(index)?.let { navigateTo(it.id, TabSource.Control) }
    }
    val mainTabRequest = LocalMainTabRequest.current
    val openRequest by androidx.compose.runtime.rememberUpdatedState<(String) -> Unit> {
        navigateTo(it, TabSource.Shortcut)
    }
    LaunchedEffect(mainTabRequest) {
        mainTabRequest.tabId.collect { tabId ->
            if (tabId != null) {
                openRequest(tabId)
                mainTabRequest.consume()
            }
        }
    }
    val saveableStateHolder = rememberSaveableStateHolder()
    val glassAutoHide by LocalContext.current.dataStore.collectPreferenceAsState(booleanPreferencesKey(FlowDesign.Glass.hideBarKey), true)
    val pixelAutoHide by LocalContext.current.dataStore.collectPreferenceAsState(booleanPreferencesKey(FlowDesign.Pixel.hideBarKey), false)
    val glassFloating by LocalContext.current.dataStore.collectPreferenceAsState(booleanPreferencesKey("floatingBottomNav"), true)
    val pixelFloating by LocalContext.current.dataStore.collectPreferenceAsState(booleanPreferencesKey(com.huanchengfly.tieba.post.ui.theme.flow.PixelFloatingNavigationKey), false)
    val legacyRightHandMode by LocalContext.current.dataStore.collectPreferenceAsState(booleanPreferencesKey(com.huanchengfly.tieba.post.ui.theme.flow.RightHandNavigationKey), false)
    val savedNavigationHand by LocalContext.current.dataStore.collectPreferenceAsState(
        androidx.datastore.preferences.core.stringPreferencesKey(com.huanchengfly.tieba.post.ui.theme.flow.NavigationHandKey), "",
    )
    val navigationHand = savedNavigationHand.ifEmpty { if (legacyRightHandMode) "right" else "default" }
    val autoHideBottomBar = if (glassDesign) glassAutoHide else pixelAutoHide
    val fadePages = com.huanchengfly.tieba.post.ui.theme.flow.LocalPageFade.current
    val layout = MainNavigationLayout.resolve(LocalFlowDesign.current, windowSizeClass, glassFloating, pixelFloating)
    val glassStrength = com.huanchengfly.tieba.post.ui.widgets.compose.glassSamplingStrength(dock = true)
    val floating = layout == MainNavigationLayout.Floating
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val backdropColor = themeColors.background
    val backdrop = if (floating && glassStrength > 0f) rememberLayerBackdrop { drawRect(backdropColor); drawContent() } else null
    val dockAutoHide = !layout.side && autoHideBottomBar
    var dockHiddenByScroll by remember(safeCurrentPosition, dockAutoHide, floating) { mutableStateOf(false) }
    val showDock = !dockAutoHide || !dockHiddenByScroll
    val floatingDockSpace = if (floating) dockSpace(
        showDock, (if (glassDesign) DockShellHeight else FlowSpacing.navBar) + DockBottomMargin, glassDesign
    ) else 0.dp
    val hideThreshold = with(LocalDensity.current) { 28.dp.toPx() }
    val dockAutoHideConnection = remember(safeCurrentPosition, hideThreshold, dockAutoHide, floating) {
        object : NestedScrollConnection {
            private var distance = 0f

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                val delta = consumed.y
                if (source != NestedScrollSource.UserInput || delta == 0f) return Offset.Zero
                if (distance * delta < 0f) distance = 0f
                distance = (distance + delta).coerceIn(-hideThreshold, hideThreshold)
                if (distance <= -hideThreshold) dockHiddenByScroll = true
                if (delta > 0f) dockHiddenByScroll = false
                return Offset.Zero
            }
        }
    }
    // 切换底部标签时唤出底栏，避免新列表带着隐藏状态出现
    LaunchedEffect(visibleTab, selectedTab) {
        if (selectedIndex < 0 && routes.none { it.id == selectedTab }) selectedTab = visibleTab
        MainTabUiState.currentTabId = visibleTab
    }
    ProvideNavigator(navigator = navigator) {
        CompositionLocalProvider(
            LocalTabReselect provides reselectSignal,
            LocalThreadVisibility provides animatedVisibilityScope,
        ) {
        NavigationWrapper(
            currentPosition = safeCurrentPosition,
            onSelect = onSelect,
            navigationItems = navigationItems,
            layout = layout,
            centered = centerSidebar(windowSizeClass)
        ) {
            CompositionLocalProvider(
                LocalMainBottomInsets provides if (floating) bottomInset + floatingDockSpace else 0.dp
            ) {
                val barPlacement = animatedVisibilityScope.bottomBarPlacement()
                MyScaffold(
                    backgroundColor = Color.Transparent,
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        if (layout == MainNavigationLayout.Attached) Box(barPlacement) {
                        AnimatedVisibility(
                            visible = showDock,
                            enter = bottomBarEnter(glassDesign, false),
                            exit = bottomBarExit(glassDesign, false),
                        ) {
                            BottomNavigation(
                                currentPosition = safeCurrentPosition,
                                onSelect = onSelect,
                                navigationItems = navigationItems,
                                themeColors = themeColors,
                                navigationHand = navigationHand,
                            )
                        }
                        }
                    }
                ) { paddingValues ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .then(
                                if (dockAutoHide) {
                                    Modifier.nestedScroll(dockAutoHideConnection)
                                } else Modifier
                            )
                    ) {
                        AnimatedContent(
                            targetState = visibleTab,
                            transitionSpec = {
                                com.huanchengfly.tieba.post.ui.theme.flow.mainPageTransform(
                                    glassDesign, fadePages, navigationItems.indexOfFirst { it.id == targetState } >
                                        navigationItems.indexOfFirst { it.id == initialState }, rtl
                                )
                            },
                            label = "mainPageContent",
                            modifier = Modifier.fillMaxSize().clipToBounds().then(if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier),
                        ) { page ->
                            val route = routes.firstOrNull { it.id == page } ?: return@AnimatedContent
                            Box(
                                modifier = Modifier.fillMaxSize()
                                    .background(backdropColor)
                                    .padding(paddingValues),
                            ) {
                                saveableStateHolder.SaveableStateProvider(page) {
                                    when (route) {
                                        MainRoute.Discover -> ExplorePage(
                                            onCompose = if (headerCompose && account != null && forums.isNotEmpty())
                                                ({ showForumPicker = true }) else null
                                        )
                                        MainRoute.Spaces -> key(homeOwner) {
                                            HomePage(viewModel = homeViewModel, canOpenExplore = !hideExplore) {
                                                navigateTo(MainRoute.Discover.id, TabSource.Internal)
                                            }
                                        }
                                        MainRoute.Inbox -> NotificationsHubPage()
                                        MainRoute.Profile -> UserPage()
                                    }
                                }
                            }
                        }
                        if (floating) AnimatedVisibility(
                            visible = showDock,
                            modifier = Modifier.align(when (navigationHand) { "left" -> Alignment.BottomStart; "right" -> Alignment.BottomEnd; else -> Alignment.BottomCenter }).then(barPlacement).padding(bottom = bottomInset + DockBottomMargin),
                            enter = bottomBarEnter(glassDesign, true),
                            exit = bottomBarExit(glassDesign, true),
                        ) {
                            if (!glassDesign) {
                                PixelFloatingBottomBar(safeCurrentPosition, navigationItems, navigationHand, onSelect)
                            } else FloatingDock(
                                currentPosition = safeCurrentPosition,
                                onSelect = onSelect,
                                navigationItems = navigationItems,
                                navigationHand = navigationHand,
                                backdrop = backdrop,
                                glassStrength = glassStrength,
                            )
                        }
                        if (!headerCompose && navigationItems[safeCurrentPosition].id == "explore" && account != null && forums.isNotEmpty()) {
                            PostLauncher(
                                glass = glassDesign,
                                onClick = { showForumPicker = true },
                                modifier = Modifier.align(Alignment.BottomEnd).padding(paddingValues)
                                    .consumeWindowInsets(paddingValues).navigationBarsPadding()
                                    .padding(bottom = floatingDockSpace)
                                    .padding(FlowSpacing.gutter)
                            )
                        }
                    }
                }
            }
        }
        }
    }
    BackHandler(enabled = safeCurrentPosition != 0) {
        navigateTo(routes.first().id, TabSource.Internal)
    }
}










// Both the settings preview and live navigation use this presentation model.
internal object MainTabs {
    private val discover = NavigationItem(
        id = MainRoute.Discover.id,
        stateIcon = { selected -> if (selected) Icons.Rounded.Explore else Icons.Outlined.Explore },
        title = { stringResource(id = R.string.flow_discover) },
    )
    private val spaces = NavigationItem(
        id = MainRoute.Spaces.id,
        stateIcon = { selected -> if (selected) Icons.Rounded.Groups else Icons.Outlined.Groups },
        title = { stringResource(id = R.string.flow_spaces) },
    )
    private val inbox = NavigationItem(
        id = MainRoute.Inbox.id,
        stateIcon = { selected -> if (selected) Icons.Rounded.Forum else Icons.Outlined.Forum },
        title = { stringResource(id = R.string.flow_inbox) },
    )
    private val profile = NavigationItem(
        id = MainRoute.Profile.id,
        stateIcon = { selected -> if (selected) Icons.Rounded.Person else Icons.Outlined.Person },
        title = { stringResource(id = R.string.title_user) },
    )

    fun items(hideExplore: Boolean, unread: Int = 0, showRefresh: Boolean = false) =
        MainRoute.visible(hideExplore).map { route ->
            when (route) {
                MainRoute.Discover -> if (showRefresh) discover.copy(
                    altIcon = { RefreshCircleIcon(spinSignal = MainTabUiState.reselectTick) }
                ) else discover
                MainRoute.Spaces -> spaces
                MainRoute.Inbox -> inbox.copy(unreadCount = unread)
                MainRoute.Profile -> profile
            }
        }.toImmutableList()
}
