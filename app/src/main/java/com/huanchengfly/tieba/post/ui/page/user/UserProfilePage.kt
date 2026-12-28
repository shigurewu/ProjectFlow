package com.huanchengfly.tieba.post.ui.page.user

import androidx.compose.ui.graphics.graphicsLayer

import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.text.style.TextAlign
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.platformFling
import androidx.compose.foundation.layout.widthIn

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import com.huanchengfly.tieba.post.ui.widgets.compose.PlatformMenuItem
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.Icon
import androidx.compose.material.LocalContentColor
import androidx.compose.material.MaterialTheme
import androidx.compose.material.ProvideTextStyle
import androidx.compose.material.Tab
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.NoAccounts
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastForEachIndexed
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.api.models.PermissionListBean
import com.huanchengfly.tieba.post.api.models.protos.User
import com.huanchengfly.tieba.post.arch.BaseComposeActivity.Companion.LocalWindowSizeClass
import com.huanchengfly.tieba.post.arch.GlobalEvent
import com.huanchengfly.tieba.post.arch.ImmutableHolder
import com.huanchengfly.tieba.post.arch.collectPartialAsState
import com.huanchengfly.tieba.post.arch.emitGlobalEvent
import com.huanchengfly.tieba.post.arch.getOrNull
import com.huanchengfly.tieba.post.arch.onEvent
import com.huanchengfly.tieba.post.arch.pageViewModel
import com.huanchengfly.tieba.post.goToActivity
import com.huanchengfly.tieba.post.models.PhotoViewData
import com.huanchengfly.tieba.post.models.PicItem
import com.huanchengfly.tieba.post.models.database.Block
import com.huanchengfly.tieba.post.toastShort
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.common.theme.compose.TiebaLiteTheme
import com.huanchengfly.tieba.post.ui.common.windowsizeclass.WindowWidthSizeClass
import com.huanchengfly.tieba.post.ui.page.ProvideThreadNavigator
import com.huanchengfly.tieba.post.ui.page.user.edit.EditProfileActivity
import com.huanchengfly.tieba.post.ui.page.user.likeforum.UserLikeForumPage
import com.huanchengfly.tieba.post.ui.page.user.post.UserPostPage
import com.huanchengfly.tieba.post.ui.widgets.compose.Avatar
import com.huanchengfly.tieba.post.ui.widgets.compose.BackNavigationIcon
import com.huanchengfly.tieba.post.ui.widgets.compose.Chip
import com.huanchengfly.tieba.post.ui.widgets.compose.ClickMenu
import com.huanchengfly.tieba.post.ui.widgets.compose.ConfirmDialog
import com.huanchengfly.tieba.post.ui.widgets.compose.DialogState
import com.huanchengfly.tieba.post.ui.widgets.compose.ErrorScreen
import com.huanchengfly.tieba.post.ui.widgets.compose.LazyLoad
import com.huanchengfly.tieba.post.ui.widgets.compose.LazyLoadHorizontalPager
import com.huanchengfly.tieba.post.ui.widgets.compose.MyScaffold
import com.huanchengfly.tieba.post.ui.widgets.compose.NetworkImage
import com.huanchengfly.tieba.post.ui.widgets.compose.PagerTabIndicator
import com.huanchengfly.tieba.post.ui.widgets.compose.ProvideContentColor
import com.huanchengfly.tieba.post.ui.widgets.compose.PullToRefreshLayout
import com.huanchengfly.tieba.post.ui.widgets.compose.ScrollableTabRow
import com.huanchengfly.tieba.post.ui.widgets.compose.Sizes
import com.huanchengfly.tieba.post.ui.widgets.compose.Switch
import com.huanchengfly.tieba.post.ui.widgets.compose.Toolbar
import com.huanchengfly.tieba.post.ui.widgets.compose.UserHeader
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberDialogState
import com.huanchengfly.tieba.post.ui.widgets.compose.states.StateScreen
import com.huanchengfly.tieba.post.utils.AccountUtil.LocalAccount
import com.huanchengfly.tieba.post.utils.BlockManager
import com.huanchengfly.tieba.post.utils.StringUtil
import com.huanchengfly.tieba.post.utils.StringUtil.getShortNumString
import com.huanchengfly.tieba.post.utils.TiebaUtil
import com.huanchengfly.tieba.post.ui.page.LocalNavigator
import com.huanchengfly.tieba.post.ui.page.destinations.ChatPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.FollowListPageDestination
import com.huanchengfly.tieba.post.ui.page.settings.components.SettingRow
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue
import kotlin.math.max
import kotlin.math.min

@ExperimentalMaterialApi
@Destination
@Composable
fun UserProfilePage(
    animatedVisibilityScope: androidx.compose.animation.AnimatedVisibilityScope,
    uid: Long,
    initialTab: String = "threads",
    navigator: DestinationsNavigator,
    viewModel: UserProfileViewModel = pageViewModel(),
) {
    val account = LocalAccount.current

    val isSelf = remember(account, uid) {
        account?.uid == uid.toString()
    }

    LazyLoad(loaded = viewModel.initialized) {
        viewModel.send(UserProfileUiIntent.Refresh(uid))
        viewModel.initialized = true
    }

    val isRefreshing by viewModel.uiState.collectPartialAsState(
        prop1 = UserProfileUiState::isRefreshing,
        initial = true
    )
    val error by viewModel.uiState.collectPartialAsState(
        prop1 = UserProfileUiState::error,
        initial = null
    )
    val user by viewModel.uiState.collectPartialAsState(
        prop1 = UserProfileUiState::user,
        initial = null
    )
    val disableButton by viewModel.uiState.collectPartialAsState(
        prop1 = UserProfileUiState::disableButton,
        initial = false
    )

    val isError by remember {
        derivedStateOf { error != null }
    }
    val isEmpty by remember {
        derivedStateOf { user == null }
    }
    val permissionSettingDialogDialogState = rememberDialogState()
    var dialogPermissionList by remember {
        mutableStateOf(PermissionListBean())
    }
    viewModel.onEvent<UserProfileUiEvent.ShowPermissionSettingDialog> {
        dialogPermissionList = it.permList
        permissionSettingDialogDialogState.show()
    }
    PermissionSettingDialogM2(
        dialogState = permissionSettingDialogDialogState,
        initialPermissionList = dialogPermissionList,
        onConfirm = { updatedBean ->
            viewModel.send(UserProfileUiIntent.SetUserBlack(uid, account!!.tbs, updatedBean))
        }
    )

    ProvideThreadNavigator(navigator, animatedVisibilityScope) {
        StateScreen(
            modifier = Modifier.fillMaxSize(),
            isEmpty = isEmpty,
            isError = isError,
            isLoading = isRefreshing,
            onReload = { viewModel.send(UserProfileUiIntent.Refresh(uid)) },
            errorScreen = { ErrorScreen(error = error.getOrNull()) }
        ) {
            user?.let {
                UserProfileContent(
                    user = it,
                    initialTab = initialTab,
                    showActionBtn = account != null,
                    disableButton = disableButton,
                    isSelf = isSelf,
                    onBack = { navigator.navigateUp() },
                    onFollow = {
                        viewModel.send(
                            UserProfileUiIntent.Follow(
                                it.get { portrait },
                                account!!.tbs,
                            )
                        )
                    },
                    onUnfollow = {
                        viewModel.send(
                            UserProfileUiIntent.Unfollow(
                                it.get { portrait },
                                account!!.tbs,
                            )
                        )
                    },
                    onSetUserBlack = { viewModel.send(UserProfileUiIntent.GetUserBlackInfo(uid)) },
                )
            }
        }
    }
}

@ExperimentalMaterialApi
@Preview(showBackground = true)
@Composable
fun PreviewPermissionDialog() {
    val permissionSettingDialogDialogState = rememberDialogState()
    permissionSettingDialogDialogState.show()
    TiebaLiteTheme {
        PermissionSettingDialogM2(
            dialogState = permissionSettingDialogDialogState,
            initialPermissionList = PermissionListBean(1, 1, 1),
            onDismissRequest = {},
            onConfirm = {}
        )
    }
}

@ExperimentalMaterialApi
@Composable
fun PermissionSettingDialogM2(
    dialogState: DialogState,
    initialPermissionList: PermissionListBean,
    onDismissRequest: (() -> Unit)? = null,
    onConfirm: (PermissionListBean) -> Unit
) {
    var currentBean by remember(initialPermissionList) {
        mutableStateOf(initialPermissionList.copy())
    }
    ConfirmDialog(
        onConfirm = { onConfirm(currentBean) },
        dialogState = dialogState,
        onDismiss = onDismissRequest,
        title = {
            Text(
                stringResource(id = R.string.title_ban_interaction)
            )
        }
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // 1. 禁止关注
            val followChecked = currentBean.follow == 1
            SettingRow(
                icon = Icons.Outlined.Block,
                title = stringResource(id = R.string.text_ban_interaction_follow),
                onClick = {
                    val next = !followChecked
                    currentBean = currentBean.copy(follow = if (next) 1 else 0)
                },
                trailing = {
                    Switch(
                        checked = followChecked,
                        onCheckedChange = { isChecked ->
                            currentBean = currentBean.copy(follow = if (isChecked) 1 else 0)
                        }
                    )
                }
            )

            // 2. 禁止互动
            val interactChecked = currentBean.interact == 1
            SettingRow(
                icon = Icons.Outlined.Block,
                title = stringResource(id = R.string.text_ban_interaction_interact),
                summary = stringResource(id = R.string.tip_ban_interaction_interact),
                onClick = {
                    val next = !interactChecked
                    currentBean = currentBean.copy(interact = if (next) 1 else 0)
                },
                trailing = {
                    Switch(
                        checked = interactChecked,
                        onCheckedChange = { isChecked ->
                            currentBean = currentBean.copy(interact = if (isChecked) 1 else 0)
                        }
                    )
                }
            )

            // 3. 禁止私信
            val chatChecked = currentBean.chat == 1
            SettingRow(
                icon = Icons.Outlined.Block,
                title = stringResource(id = R.string.text_ban_interaction_chat),
                onClick = {
                    val next = !chatChecked
                    currentBean = currentBean.copy(chat = if (next) 1 else 0)
                },
                trailing = {
                    Switch(
                        checked = chatChecked,
                        onCheckedChange = { isChecked ->
                            currentBean = currentBean.copy(chat = if (isChecked) 1 else 0)
                        }
                    )
                }
            )
        }
    }
}

@Composable
private fun UserProfileContent(
    user: ImmutableHolder<User>,
    initialTab: String,
    showActionBtn: Boolean,
    disableButton: Boolean,
    isSelf: Boolean,
    onBack: () -> Unit,
    onFollow: () -> Unit,
    onUnfollow: () -> Unit,
    onSetUserBlack: () -> Unit,
) {
    when (LocalWindowSizeClass.current.widthSizeClass) {
        WindowWidthSizeClass.Expanded -> {
            UserProfileContentExpanded(
                user = user,
                initialTab = initialTab,
                showActionBtn = showActionBtn,
                disableButton = disableButton,
                isSelf = isSelf,
                onBack = onBack,
                onFollow = onFollow,
                onUnfollow = onUnfollow,
                onSetUserBlack = onSetUserBlack,
            )
        }

        else -> {
            UserProfileContentNormal(
                user = user,
                initialTab = initialTab,
                showActionBtn = showActionBtn,
                disableButton = disableButton,
                isSelf = isSelf,
                onBack = onBack,
                onFollow = onFollow,
                onUnfollow = onUnfollow,
                onSetUserBlack = onSetUserBlack,
            )
        }
    }
}

@Composable
private fun UserProfileToolbar(
    user: ImmutableHolder<User>,
    isSelf: Boolean,
    showTitle: Boolean,
    onSetUserBlack: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val account = LocalAccount.current
    val navigator = LocalNavigator.current

    Toolbar(
        title = {
            AnimatedVisibility(
                visible = showTitle,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                ToolbarUserTitle(user = user)
            }
        },
        navigationIcon = {
            BackNavigationIcon(onBackPressed = onBack)
        },
        actions = {
            user.takeUnless { isSelf }?.let {
                ClickMenu(
                    menuContent = {
                        PlatformMenuItem(
                            onClick = {
                                BlockManager.addBlockAsync(
                                    Block(
                                        category = Block.CATEGORY_BLACK_LIST,
                                        type = Block.TYPE_USER,
                                        username = it.get { name }.ifEmpty { it.get { nameShow } },
                                        uid = it.get { id }.toString()
                                    )
                                ) {
                                    if (it) context.toastShort(R.string.toast_add_success)
                                }
                            }
                        ) {
                            Text(text = stringResource(id = R.string.menu_add_user_to_black_list))
                        }
                        PlatformMenuItem(
                            onClick = {
                                BlockManager.addBlockAsync(
                                    Block(
                                        category = Block.CATEGORY_WHITE_LIST,
                                        type = Block.TYPE_USER,
                                        username = it.get { name }.ifEmpty { it.get { nameShow } },
                                        uid = it.get { id }.toString()
                                    )
                                ) {
                                    if (it) context.toastShort(R.string.toast_add_success)
                                }
                            }
                        ) {
                            Text(text = stringResource(id = R.string.menu_add_user_to_white_list))
                        }
                        if (account != null) {
                            if (com.huanchengfly.tieba.post.im.PrivateMessaging.enabled) PlatformMenuItem(
                                onClick = {
                                    navigator.navigate(
                                        ChatPageDestination(
                                            peerUid = it.get { id },
                                            peerName = it.get { name }.ifEmpty { it.get { nameShow } },
                                            peerPortrait = it.get { portrait },
                                        )
                                    )
                                }
                            ) {
                                Text(text = stringResource(id = R.string.menu_send_chat))
                            }
                            PlatformMenuItem(
                                onClick = onSetUserBlack
                            ) {
                                Text(text = stringResource(id = R.string.ban_interact))
                            }
                        }
                    },
                    triggerShape = CircleShape
                ) {
                    Box(
                        modifier = Modifier.size(48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NoAccounts,
                            contentDescription = stringResource(id = R.string.btn_block)
                        )
                    }
                }
            }
        },
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun UserProfileContentNormal(
    user: ImmutableHolder<User>,
    initialTab: String,
    showActionBtn: Boolean,
    disableButton: Boolean,
    isSelf: Boolean,
    onBack: () -> Unit,
    onFollow: () -> Unit,
    onUnfollow: () -> Unit,
    onSetUserBlack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val density = LocalDensity.current

    var heightOffset by rememberSaveable { mutableFloatStateOf(0f) }
    var headerHeight by rememberSaveable {
        mutableFloatStateOf(
            with(density) {
                (96.dp + 16.dp).toPx()
            }
        )
    }

    val isShowHeaderArea by remember {
        derivedStateOf {
            heightOffset.absoluteValue < headerHeight
        }
    }

    MyScaffold(
        topBar = {
            UserProfileToolbar(
                user = user,
                isSelf = isSelf,
                showTitle = !isShowHeaderArea,
                onBack = onBack,
                onSetUserBlack = onSetUserBlack,
            )
        }
    ) { paddingValues ->
        var isFakeRefreshing by remember { mutableStateOf(false) }

        LaunchedEffect(isFakeRefreshing) {
            if (isFakeRefreshing) {
                delay(1000)
                isFakeRefreshing = false
            }
        }

        PullToRefreshLayout(
            refreshing = isFakeRefreshing,
            onRefresh = {
                coroutineScope.emitGlobalEvent(GlobalEvent.Refresh(key = "user_profile"))
                isFakeRefreshing = true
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
                                return Offset(0f, heightOffset - prevHeightOffset)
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
                                return Offset(0f, heightOffset - prevHeightOffset)
                            }
                        }

                        return Offset.Zero
                    }
                }
            }

            ProvideContentColor(color = ExtendedTheme.colors.text) {
                Column(
                    modifier = Modifier
                        .padding(paddingValues)
                        .nestedScroll(headerNestedScrollConnection)
                ) {
                    val pages = remember(isSelf) {
                        listOfNotNull(
                            UserProfilePageData(
                                id = "threads",
                                title = {
                                    stringResource(
                                        id = R.string.title_profile_threads_tab,
                                        it.get { thread_num }.getShortNumString()
                                    )
                                },
                                content = { user, fluid ->
                                    UserPostPage(
                                        authorName = user.get { nameShow.ifBlank { name } },
                                        authorPortrait = user.get { portrait },
                                        uid = user.get { id },
                                        isThread = true,
                                        fluid = fluid,
                                    )
                                }
                            ),
                            UserProfilePageData(
                                id = "posts",
                                title = {
                                    stringResource(
                                        id = R.string.title_profile_posts_tab,
                                        it.get { post_num }.getShortNumString()
                                    )
                                },
                                content = { user, fluid ->
                                    UserPostPage(
                                        authorName = user.get { nameShow.ifBlank { name } },
                                        authorPortrait = user.get { portrait },
                                        uid = user.get { id },
                                        isThread = false,
                                        fluid = fluid,
                                    )
                                }
                            ).takeIf { isSelf },
                            UserProfilePageData(
                                id = "concern_forums",
                                title = {
                                    stringResource(
                                        id = R.string.title_profile_concern_forums_tab,
                                        it.get { my_like_num }.toString()
                                    )
                                },
                                content = { user, fluid ->
                                    UserLikeForumPage(
                                        privacy = user.get { privSets?.like },
                                        viewerIsFriend = user.get { is_friend == 1 },
                                        uid = user.get { id },
                                        fluid = fluid,
                                    )
                                }
                            ),
                        ).toImmutableList()
                    }
                    val pagerMotion = com.huanchengfly.tieba.post.ui.theme.flow.rememberFlowPagerMotion()
                    val pagerState = rememberPagerState(
                        initialPage = pages.indexOfFirst { it.id == initialTab }.coerceAtLeast(0),
                    ) { pages.size }

                    val containerHeight by remember {
                        derivedStateOf {
                            with(density) {
                                (headerHeight + heightOffset).coerceAtLeast(0f).toDp()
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
                                    val collapsed = headerHeight > 0f && heightOffset <= -headerHeight
                                    headerHeight = it.height.toFloat()
                                    heightOffset = if (collapsed) -headerHeight else heightOffset.coerceIn(-headerHeight, 0f)
                                }
                        ) {
                            UserProfileDetail(
                                user = user,
                                modifier = Modifier
                                    .padding(16.dp)
                                    .padding(top = 8.dp),
                                showBtn = showActionBtn,
                                isSelf = isSelf,
                                onBtnClick = {
                                    if (disableButton || !showActionBtn) {
                                        return@UserProfileDetail
                                    }
                                    if (isSelf) {
                                        context.goToActivity<EditProfileActivity>()
                                    } else if (user.get { has_concerned } == 0) {
                                        onFollow()
                                    } else {
                                        onUnfollow()
                                    }
                                },
                                onCopyIdClick = {
                                    TiebaUtil.copyText(
                                        context,
                                        user.get { id }.toString()
                                    )
                                }
                            )
                        }
                    }

                    UserProfileTabRow(
                        pagerMotion = pagerMotion,
                        user = user,
                        pages = pages,
                        pagerState = pagerState,
//                                    modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    LazyLoadHorizontalPager(
                        state = pagerState,
                        key = { pages[it].id },
                        modifier = Modifier.fillMaxSize().graphicsLayer { alpha = pagerMotion.alpha }
                    ) {
                        pages[it].content(user, false)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun UserProfileContentExpanded(
    user: ImmutableHolder<User>,
    initialTab: String,
    showActionBtn: Boolean,
    disableButton: Boolean,
    isSelf: Boolean,
    onBack: () -> Unit,
    onFollow: () -> Unit,
    onUnfollow: () -> Unit,
    onSetUserBlack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    MyScaffold(
        topBar = {
            UserProfileToolbar(
                user = user,
                isSelf = isSelf,
                showTitle = false,
                onSetUserBlack = onSetUserBlack,
                onBack = onBack
            )
        }
    ) { paddingValues ->
        ProvideContentColor(color = ExtendedTheme.colors.text) {
            Box(
                modifier = Modifier.fillMaxSize()
            ) {
                Row(
                    modifier = Modifier
                        .padding(paddingValues)
                        .fillMaxHeight()
                        .widthIn(max = 1080.dp)
                        .fillMaxWidth(0.85f)
                        .align(Alignment.TopCenter),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    val pages = remember(isSelf) {
                        listOfNotNull(
                            UserProfilePageData(
                                id = "threads",
                                title = {
                                    stringResource(
                                        id = R.string.title_profile_threads_tab,
                                        it.get { thread_num }.getShortNumString()
                                    )
                                },
                                content = { user, expanded ->
                                    UserPostPage(
                                        authorName = user.get { nameShow.ifBlank { name } },
                                        authorPortrait = user.get { portrait },
                                        uid = user.get { id },
                                        isThread = true,
                                        fluid = expanded,
                                        enablePullRefresh = expanded,
                                    )
                                }
                            ),
                            UserProfilePageData(
                                id = "posts",
                                title = {
                                    stringResource(
                                        id = R.string.title_profile_posts_tab,
                                        it.get { post_num }.getShortNumString()
                                    )
                                },
                                content = { user, expanded ->
                                    UserPostPage(
                                        authorName = user.get { nameShow.ifBlank { name } },
                                        authorPortrait = user.get { portrait },
                                        uid = user.get { id },
                                        isThread = false,
                                        fluid = expanded,
                                        enablePullRefresh = expanded,
                                    )
                                }
                            ).takeIf { isSelf },
                            UserProfilePageData(
                                id = "concern_forums",
                                title = {
                                    stringResource(
                                        id = R.string.title_profile_concern_forums_tab,
                                        it.get { my_like_num }.toString()
                                    )
                                },
                                content = { user, expanded ->
                                    UserLikeForumPage(
                                        privacy = user.get { privSets?.like },
                                        viewerIsFriend = user.get { is_friend == 1 },
                                        uid = user.get { id },
                                        fluid = expanded,
                                        enablePullRefresh = expanded,
                                    )
                                }
                            ),
                        ).toImmutableList()
                    }
                    val pagerMotion = com.huanchengfly.tieba.post.ui.theme.flow.rememberFlowPagerMotion()
                    val pagerState = rememberPagerState(
                        initialPage = pages.indexOfFirst { it.id == initialTab }.coerceAtLeast(0),
                    ) { pages.size }

                    UserProfileDetail(
                        user = user,
                        modifier = Modifier
                            .weight(1f)
                            .align(Alignment.Top)
                            .verticalScroll(rememberScrollState(), flingBehavior = platformFling()),
                        showBtn = showActionBtn,
                        isSelf = isSelf,
                        onBtnClick = {
                            if (disableButton || !showActionBtn) {
                                return@UserProfileDetail
                            }
                            if (isSelf) {
                                context.goToActivity<EditProfileActivity>()
                            } else if (user.get { has_concerned } == 0) {
                                onFollow()
                            } else {
                                onUnfollow()
                            }
                        },
                        onCopyIdClick = {
                            TiebaUtil.copyText(
                                context,
                                user.get { id }.toString()
                            )
                        }
                    )

                    Column(
                        modifier = Modifier.weight(2f)
                    ) {
                        UserProfileTabRow(
                            pagerMotion = pagerMotion,
                            user = user,
                            pages = pages,
                            pagerState = pagerState,
                        )

                        LazyLoadHorizontalPager(
                            state = pagerState,
                            key = { pages[it].id },
                            modifier = Modifier.weight(1f).graphicsLayer { alpha = pagerMotion.alpha }
                        ) {
                            pages[it].content(user, true)
                        }
                    }
                }
            }
        }
    }
}

@Immutable
data class UserProfilePageData(
    val id: String,
    val title: @Composable (ImmutableHolder<User>) -> String,
    val content: @Composable (ImmutableHolder<User>, Boolean) -> Unit,
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun UserProfileTabRow(
    pagerMotion: com.huanchengfly.tieba.post.ui.theme.flow.FlowPagerMotion,
    user: ImmutableHolder<User>,
    pages: ImmutableList<UserProfilePageData>,
    pagerState: PagerState,
    modifier: Modifier = Modifier,
) {
    val coroutineScope = rememberCoroutineScope()

    val tabTextStyle = MaterialTheme.typography.button.copy(
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        letterSpacing = 0.sp
    )

    ScrollableTabRow(
        selectedTabIndex = pagerState.currentPage,
        indicator = { tabPositions ->
            PagerTabIndicator(
                pagerState = pagerState,
                tabPositions = tabPositions
            )
        },
        divider = {},
        backgroundColor = Color.Transparent,
        contentColor = ExtendedTheme.colors.primary,
        edgePadding = 0.dp,
        modifier = modifier.fillMaxWidth().wrapContentWidth(align = Alignment.CenterHorizontally),
    ) {
        pages.fastForEachIndexed { i, pageData ->
            Tab(
                selected = pagerState.currentPage == i,
                onClick = {
                    coroutineScope.launch {
                        pagerMotion.select(pagerState, i)
                    }
                },
                selectedContentColor = ExtendedTheme.colors.primary,
                unselectedContentColor = ExtendedTheme.colors.textSecondary,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .height(48.dp)
                        .padding(horizontal = 16.dp)
                ) {
                    Text(text = pageData.title(user), style = tabTextStyle)
                }
            }
        }
    }
}

@Composable
private fun ToolbarUserTitle(
    user: ImmutableHolder<User>,
    modifier: Modifier = Modifier,
) {
    if (LocalFlowDesign.current == FlowDesign.Glass) {
        Text(StringUtil.getUsernameAnnotatedString(LocalContext.current, user.get { name },
            user.get { nameShow }, ExtendedTheme.colors.text), modifier = modifier,
            fontWeight = FontWeight.SemiBold, fontSize = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        return
    }
    UserHeader(
        avatar = {
            Avatar(
                data = StringUtil.getAvatarUrl(user.get { portrait }),
                size = Sizes.Small,
                contentDescription = null
            )
        },
        name = {
            Text(
                text = StringUtil.getUsernameAnnotatedString(
                    LocalContext.current,
                    user.get { name },
                    user.get { nameShow },
                    LocalContentColor.current
                )
            )
        },
        modifier = modifier
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UserProfileDetail(
    user: ImmutableHolder<User>,
    modifier: Modifier = Modifier,
    showBtn: Boolean = true,
    isSelf: Boolean = false,
    onBtnClick: () -> Unit = {},
    onCopyIdClick: () -> Unit = {},
) {
    if (LocalFlowDesign.current == FlowDesign.Glass) {
        GlassProfileDetail(user, modifier, showBtn, isSelf, onBtnClick, onCopyIdClick)
        return
    }
    val navigator = LocalNavigator.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .background(ExtendedTheme.colors.card)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
//            Avatar(
//                data = StringUtil.getBigAvatarUrl(user.get { portrait }),
//                size = 96.dp,
//                contentDescription = null,
//                modifier = Modifier.padding(bottom = 16.dp)
//            )
            ProfilePortrait(user, Modifier.size(88.dp))
            Spacer(modifier = Modifier.weight(1f))
            if (showBtn) {
                val palette = androidx.compose.material3.MaterialTheme.colorScheme
                val active = user.get { has_concerned } == 0 || isSelf
                androidx.compose.material3.Button(
                    onClick = onBtnClick,
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = if (active) palette.primary else palette.secondaryContainer,
                        contentColor = if (active) palette.onPrimary else palette.onSecondaryContainer
                    ),
                    elevation = null,
                ) {
                    val tint = androidx.compose.material3.LocalContentColor.current
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (active) Icon(if (isSelf) Icons.Rounded.Edit else Icons.Rounded.Add, null,
                            Modifier.size(18.dp), tint = tint)
                        androidx.compose.material3.Text(stringResource(when {
                            isSelf -> R.string.menu_edit_info
                            active -> R.string.button_follow
                            else -> R.string.button_unfollow
                        }))
                    }
                }
            }
        }
        Text(
            text = StringUtil.getUsernameAnnotatedString(
                LocalContext.current,
                user.get { name },
                user.get { nameShow },
                LocalContentColor.current
            ),
            style = MaterialTheme.typography.h5,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            fontWeight = FontWeight.Bold
        )
        ProvideTextStyle(value = MaterialTheme.typography.body2) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.height(IntrinsicSize.Min)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.clickable {
                        navigator.navigate(FollowListPageDestination(user.get { id }))
                    }
                ) {
                    Text(
                        text = stringResource(id = R.string.text_stat_follow),
                        color = ExtendedTheme.colors.textSecondary
                    )
                    Text(
                        text = user.get { concern_num }.getShortNumString(),
                        color = ExtendedTheme.colors.text,
                        fontWeight = FontWeight.Bold
                    )
                }
                HorizontalDivider(modifier = Modifier.fillMaxHeight())
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.clickable {
                        navigator.navigate(FollowListPageDestination(uid = user.get { id }, fans = true))
                    },
                ) {
                    Text(
                        text = stringResource(id = R.string.text_stat_fans),
                        color = ExtendedTheme.colors.textSecondary
                    )
                    Text(
                        text = user.get { fans_num }.getShortNumString(),
                        color = ExtendedTheme.colors.text,
                        fontWeight = FontWeight.Bold
                    )
                }
                HorizontalDivider(modifier = Modifier.fillMaxHeight())
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = stringResource(id = R.string.text_stat_agrees),
                        color = ExtendedTheme.colors.textSecondary
                    )
                    Text(
                        text = user.get { total_agree_num }.getShortNumString(),
                        color = ExtendedTheme.colors.text,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        Text(
            text = user.get { intro }.takeIf { it.isNotEmpty() }
                ?: stringResource(id = R.string.tip_no_intro),
            style = MaterialTheme.typography.body2,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        ProfileVerification(user)
        val sexEmoji = when (user.get { sex }) {
            1 -> "♂"
            2 -> "♀"
            else -> "?"
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Chip(text = sexEmoji, invertColor = true)
            Chip(
                text = stringResource(
                    id = R.string.text_profile_user_id,
                    user.get { tieba_uid }
                ),
                appendIcon = {
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = null
                    )
                },
                onClick = onCopyIdClick
            )
            if (user.get { ip_address }.isNotEmpty()) {
                Chip(
                    text = stringResource(
                        id = R.string.text_profile_ip_location,
                        user.get { ip_address }
                    ),
                )
            }
            Chip(
                text = stringResource(
                    id = R.string.text_profile_tb_age,
                    user.get { tb_age }
                )
            )
        }
    }
}

@Composable
private fun HorizontalDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = Modifier
            .background(ExtendedTheme.colors.divider)
            .width(1.dp)
            .then(modifier)
    )
}

@Composable
private fun ProfilePortrait(user: ImmutableHolder<User>, modifier: Modifier) {
    Box(
        modifier = modifier
            .clip(CircleShape)
    ) {
        val imageUri = StringUtil.getBigAvatarUrl(user.get { portrait })
        NetworkImage(
            imageUri = imageUri,
            contentDescription = stringResource(id = R.string.user_portrait),
            modifier = Modifier
                .fillMaxSize()
                .focusable(),
            //构造PhotoViewData复用NetworkImage，实现头像查看和下载
            photoViewData = PhotoViewData(
                picItems = listOf(
                    PicItem(
                        picId = "0",
                        picIndex = 0,
                        url = imageUri,
                        originUrl = imageUri,
                        showOriginBtn = false,
                        originSize = 960
                    )
                ),
                index = 0,
            ),
            enablePreview = true
        )
    }
}

@Composable
private fun ProfileVerification(user: ImmutableHolder<User>) {
    user.getNullableImmutable { bazhu_grade }
        ?.takeIf { it.get { desc }.isNotBlank() }
        ?.let {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Verified,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = ExtendedTheme.colors.primary,
                )
                Text(
                    text = it.get { desc },
                    style = MaterialTheme.typography.body2,
                    color = ExtendedTheme.colors.primary,
                )
            }
        } ?: user.getNullableImmutable { new_god_data }
        ?.takeIf { it.get { status } != 0 }
        ?.let {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Verified,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = ExtendedTheme.colors.primary,
                )
                Text(
                    text = stringResource(id = R.string.text_god_verify, it.get { field_name }),
                    style = MaterialTheme.typography.body2,
                    color = ExtendedTheme.colors.primary,
                )
            }
        }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GlassProfileDetail(
    user: ImmutableHolder<User>, modifier: Modifier, showBtn: Boolean, self: Boolean,
    action: () -> Unit, copyId: () -> Unit
) {
    val palette = ExtendedTheme.colors
    val navigator = LocalNavigator.current
    val following = !self && user.get { has_concerned } != 0
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ProfilePortrait(user, Modifier.size(82.dp))
        Text(StringUtil.getUsernameAnnotatedString(LocalContext.current, user.get { name },
            user.get { nameShow }, palette.text), fontSize = 24.sp, lineHeight = 29.sp,
            fontWeight = FontWeight.Bold, maxLines = 2, textAlign = TextAlign.Center,
            overflow = TextOverflow.Ellipsis, color = palette.text)
        ProfileVerification(user)
        Text(user.get { intro }.ifBlank { stringResource(R.string.tip_no_intro) },
            fontSize = 15.sp, lineHeight = 20.sp, color = palette.textSecondary,
            textAlign = TextAlign.Center, maxLines = 3, overflow = TextOverflow.Ellipsis)
        val sex = when (user.get { sex }) { 1 -> "♂"; 2 -> "♀"; else -> "?" }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(Modifier.clip(CircleShape).clickable(onClick = copyId).padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(R.string.text_profile_user_id, user.get { tieba_uid }),
                    color = palette.primary, fontSize = 13.sp)
                Icon(Icons.Outlined.ContentCopy, null, Modifier.size(13.dp), tint = palette.primary)
            }
            Text(sex, color = palette.textSecondary, fontSize = 13.sp)
            if (user.get { ip_address }.isNotBlank()) Text(
                stringResource(R.string.text_profile_ip_location, user.get { ip_address }),
                color = palette.textSecondary, fontSize = 13.sp)
            Text(stringResource(R.string.text_profile_tb_age, user.get { tb_age }),
                color = palette.textSecondary, fontSize = 13.sp)
        }
        Row(Modifier.widthIn(max = 380.dp).fillMaxWidth()) {
            val counts = listOf(user.get { concern_num }.getShortNumString(),
                user.get { fans_num }.getShortNumString(), user.get { total_agree_num }.getShortNumString())
            listOf(R.string.text_stat_follow, R.string.text_stat_fans, R.string.text_stat_agrees).forEachIndexed { index, label ->
                val link = if (index == 2) Modifier else Modifier.clip(CircleShape).clickable {
                    navigator.navigate(FollowListPageDestination(uid = user.get { id }, fans = index == 1))
                }
                Column(Modifier.weight(1f).then(link).heightIn(min = 52.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Text(counts[index], fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = palette.text)
                    Text(stringResource(label), fontSize = 13.sp, color = palette.textSecondary)
                }
            }
        }
        if (showBtn) {
            val label = when {
                self -> R.string.menu_edit_info
                following -> R.string.button_unfollow
                else -> R.string.button_follow
            }
            Box(Modifier.widthIn(min = 132.dp).heightIn(min = 44.dp).clip(CircleShape)
                .background(if (following || self) palette.chip else palette.primary)
                .clickable(role = androidx.compose.ui.semantics.Role.Button, onClick = action)
                .padding(horizontal = 22.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
                Text(stringResource(label), fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
                    color = if (following || self) palette.primary else palette.onPrimary)
            }
        }
    }
}