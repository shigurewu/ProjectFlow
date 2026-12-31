package com.huanchengfly.tieba.post.ui.page.subposts

import com.huanchengfly.tieba.post.ui.widgets.compose.MenuLabel

import androidx.compose.ui.unit.sp
import com.huanchengfly.tieba.post.ui.common.TextContentRender
import com.huanchengfly.tieba.post.ui.page.thread.ReplyFrame
import com.huanchengfly.tieba.post.ui.theme.flow.FlowSpacing
import com.huanchengfly.tieba.post.ui.theme.flow.FlowPostType
import com.huanchengfly.tieba.post.ui.widgets.compose.BackNavigationIcon
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign
import com.kyant.backdrop.backdrops.layerBackdrop
import com.huanchengfly.tieba.post.ui.widgets.compose.glassSamplingStrength
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowListLayout
import androidx.compose.animation.core.CubicBezierEasing
import com.huanchengfly.tieba.post.ui.widgets.compose.PlatformMenuItem
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.compose.ui.util.fastForEach
import com.huanchengfly.tieba.post.App
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.api.models.protos.SubPostList
import com.huanchengfly.tieba.post.api.models.protos.User
import com.huanchengfly.tieba.post.api.models.protos.bawuType
import com.huanchengfly.tieba.post.arch.ImmutableHolder
import com.huanchengfly.tieba.post.arch.GlobalEvent
import com.huanchengfly.tieba.post.arch.onGlobalEvent
import com.huanchengfly.tieba.post.arch.pageViewModel
import com.huanchengfly.tieba.post.arch.wrapImmutable
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.common.theme.compose.threadBottomBar
import com.huanchengfly.tieba.post.ui.common.PicContentRender
import com.huanchengfly.tieba.post.ui.page.LocalNavigator
import com.huanchengfly.tieba.post.ui.page.ProvideNavigator
import com.huanchengfly.tieba.post.ui.page.destinations.CopyTextDialogPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.ThreadPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.UserProfilePageDestination
import com.huanchengfly.tieba.post.ui.page.reply.ReplyArgs
import com.huanchengfly.tieba.post.ui.page.reply.ReplyDialog
import com.huanchengfly.tieba.post.ui.page.thread.PostAgreeBtn
import com.huanchengfly.tieba.post.ui.page.thread.PostCard
import com.huanchengfly.tieba.post.ui.page.thread.UserNameText
import com.huanchengfly.tieba.post.ui.widgets.compose.Avatar
import com.huanchengfly.tieba.post.ui.widgets.compose.BlockTip
import com.huanchengfly.tieba.post.ui.widgets.compose.BlockableContent
import com.huanchengfly.tieba.post.ui.widgets.compose.ConfirmDialog
import com.huanchengfly.tieba.post.ui.widgets.compose.LoadMoreLayout
import com.huanchengfly.tieba.post.ui.widgets.compose.LongClickMenu
import com.huanchengfly.tieba.post.ui.widgets.compose.MyLazyColumn
import com.huanchengfly.tieba.post.ui.widgets.compose.MyScaffold
import com.huanchengfly.tieba.post.ui.widgets.compose.Sizes
import com.huanchengfly.tieba.post.ui.widgets.compose.TitleCentredToolbar
import com.huanchengfly.tieba.post.ui.widgets.compose.UserHeader
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberDialogState
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberMenuState
import com.huanchengfly.tieba.post.ui.widgets.compose.states.StateScreen
import com.huanchengfly.tieba.post.utils.AccountUtil.LocalAccount
import com.huanchengfly.tieba.post.utils.DateTimeUtils
import com.huanchengfly.tieba.post.utils.StringUtil
import com.huanchengfly.tieba.post.utils.TiebaUtil
import com.huanchengfly.tieba.post.utils.appPreferences
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import com.ramcosta.composedestinations.spec.DestinationStyleBottomSheet
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

internal class ReplyHeaderDrag(private val threshold: Float) {
    private var distance = 0f
    fun reset() { distance = 0f }
    fun dragBy(delta: Float) { distance += delta }
    fun finish(): Boolean {
        val dismiss = distance >= threshold
        reset()
        return dismiss
    }
}

private fun Modifier.replyHeaderDismiss(onDismiss: () -> Unit) = pointerInput(Unit) {
    val drag = ReplyHeaderDrag(64.dp.toPx())
    detectVerticalDragGestures(
        onDragStart = { drag.reset() },
        onDragCancel = { drag.reset() },
        onDragEnd = { if (drag.finish()) onDismiss() },
        onVerticalDrag = { _, delta -> drag.dragBy(delta) },
    )
}

@Destination
@Composable
fun SubPostsPage(
    navigator: DestinationsNavigator,
    threadId: Long,
    forumId: Long = 0L,
    postId: Long = 0L,
    subPostId: Long = 0L,
    loadFromSubPost: Boolean = false,
    viewModel: SubPostsViewModel = pageViewModel()
) {
    ProvideNavigator(navigator) {
        SubPostsContent(
            viewModel = viewModel,
            forumId = forumId,
            threadId = threadId,
            postId = postId,
            subPostId = subPostId,
            loadFromSubPost = loadFromSubPost,
            onNavigateUp = { navigator.navigateUp() }
        )
    }
}

@Destination(
    style = DestinationStyleBottomSheet::class
)
@Composable
fun SubPostsSheetPage(
    navigator: DestinationsNavigator,
    threadId: Long,
    forumId: Long = 0L,
    postId: Long = 0L,
    subPostId: Long = 0L,
    loadFromSubPost: Boolean = false,
    viewModel: SubPostsViewModel = pageViewModel()
) {
    ProvideNavigator(navigator) {
        SubPostsContent(
            viewModel = viewModel,
            forumId = forumId,
            threadId = threadId,
            postId = postId,
            subPostId = subPostId,
            loadFromSubPost = loadFromSubPost,
            isSheet = true,
            onNavigateUp = { navigator.navigateUp() }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterialApi::class)
@Composable
internal fun SubPostsContent(
    viewModel: SubPostsViewModel,
    forumId: Long,
    threadId: Long,
    postId: Long,
    subPostId: Long = 0L,
    loadFromSubPost: Boolean = false,
    isSheet: Boolean = false,
    onNavigateUp: () -> Unit = {},
) {
    val navigator = LocalNavigator.current
    val account = LocalAccount.current

    val state by viewModel.uiState.collectAsState()
    val forum = state.forum
    val thread = state.thread
    val post = state.post
    val anti = state.anti
    val subPosts = state.subPosts
    val resolvedForumId = forum?.get { id }?.takeIf { it > 0 } ?: forumId
    val resolvedPostId = post?.get { id }?.takeIf { it > 0 } ?: postId
    var targetId by rememberSaveable(subPostId) { mutableStateOf(subPostId) }
    var lookupId by rememberSaveable(subPostId) { mutableStateOf(if (loadFromSubPost) subPostId else 0L) }

    fun refresh() {
        viewModel.send(SubPostsUiIntent.Load(resolvedForumId, threadId, resolvedPostId, lookupId))
    }

    fun loadNext(retry: Boolean = false) {
        viewModel.uiState.value.nextPage(threadId, forumId, postId, retry)?.let(viewModel::send)
    }

    LaunchedEffect(viewModel) {
        if (!viewModel.initialized) {
            viewModel.initialized = true
            refresh()
        }
    }
    LaunchedEffect(state.parentDeleted) {
        if (state.parentDeleted) onNavigateUp()
    }
    onGlobalEvent<GlobalEvent.ReplySuccess>(
        filter = { it.threadId == threadId && it.postId == resolvedPostId && resolvedPostId != 0L }
    ) { event ->
        lookupId = event.newSubPostId ?: 0L
        targetId = lookupId
        refresh()
    }

    val lazyListState = rememberLazyListState()
    var headerHeight by remember { mutableStateOf(0) }
    var highlightSubPostId by remember { mutableStateOf(0L) }
    var locatedId by rememberSaveable { mutableStateOf(0L) }

    // Wait for the pinned header's real height. Recomposition or an extra page must
    // not restart the highlight or move the reader back to an already visited reply.
    LaunchedEffect(targetId, state, headerHeight) {
        if (targetId == 0L || locatedId == targetId || state.isRefreshing || state.loadFailed) return@LaunchedEffect
        val index = subPosts.indexOfFirst { it.id == targetId }
        if (index >= 0 && headerHeight == 0) {
            // A tall parent can keep the pinned header outside the composition.
            lazyListState.requestScrollToItem(index + 2)
        } else if (index >= 0) {
            lazyListState.requestScrollToItem(index + 2, scrollOffset = -headerHeight)
            locatedId = targetId
            highlightSubPostId = targetId
        } else if (state.currentPage < state.firstPage + 2 && post != null) {
            loadNext()
        }
    }
    LaunchedEffect(highlightSubPostId) {
        if (highlightSubPostId != 0L) {
            delay(4400)
            highlightSubPostId = 0L
        }
    }

    fun canDelete(authorId: Long, fallbackId: Long?): Boolean {
        val uid = account?.uid?.toLongOrNull()?.takeIf { it > 0 } ?: return false
        return uid == (authorId.takeIf { it > 0 } ?: fallbackId) || uid == thread?.get { author?.id }
    }

    val confirmDeleteDialogState = rememberDialogState()
    var deleteSubPost by remember { mutableStateOf<ImmutableHolder<SubPostList>?>(null) }
    ConfirmDialog(
        dialogState = confirmDeleteDialogState,
        onConfirm = confirm@{
            val uid = account?.uid?.toLongOrNull()?.takeIf { it > 0L } ?: return@confirm
            val child = deleteSubPost?.get()
            val ownerId = if (child == null) {
                post?.get { author_id.takeIf { it > 0L } ?: author?.id }
            } else {
                child.author_id.takeIf { it > 0L } ?: child.author?.id
            }
            if (uid != ownerId && uid != thread?.get { author?.id }) return@confirm
            viewModel.send(
                SubPostsUiIntent.DeletePost(
                    forumId = resolvedForumId,
                    forumName = forum?.get { name }.orEmpty(),
                    threadId = threadId,
                    postId = resolvedPostId,
                    subPostId = child?.id,
                    deleteMyPost = uid == ownerId,
                    tbs = anti?.get { tbs }?.takeIf { it.isNotBlank() } ?: account.tbs,
                )
            )
        }
    ) {
        Text(
            text = stringResource(
                id = R.string.message_confirm_delete,
                if (deleteSubPost == null && post != null) stringResource(
                    id = R.string.tip_post_floor,
                    post.get { floor })
                else stringResource(id = R.string.this_reply)
            )
        )
    }

    val replyDialogState = rememberDialogState()
    var currentReplyArgs by remember { mutableStateOf<ReplyArgs?>(null) }
    if (currentReplyArgs != null) {
        ReplyDialog(args = currentReplyArgs!!, state = replyDialogState)
    }

    fun showReplyDialog(args: ReplyArgs) {
        currentReplyArgs = args
        replyDialogState.show()
    }

    val glassDesign = LocalFlowDesign.current == FlowDesign.Glass
    val colors = androidx.compose.material3.MaterialTheme.colorScheme
    val replyBackground = colors.surface
    val hasReplyBar = post != null && account != null && !LocalContext.current.appPreferences.hideReply
    val replyBackdrop = if (hasReplyBar && glassSamplingStrength() > 0f) rememberLayerBackdrop { drawRect(replyBackground); drawContent() } else null
    MyScaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TitleCentredToolbar(
                modifier = if (isSheet) Modifier.replyHeaderDismiss(onNavigateUp) else Modifier,
                title = {
                    Text(text = post?.let {
                        stringResource(
                            id = R.string.title_sub_posts,
                            it.get { floor })
                    } ?: stringResource(id = R.string.title_sub_posts_default),
                        fontWeight = FontWeight.SemiBold, maxLines = 1)
                },
                navigationIcon = {
                    if (!isSheet) BackNavigationIcon(onBackPressed = onNavigateUp)
                    else IconButton(onClick = onNavigateUp) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(id = R.string.btn_close)
                        )
                    }
                },
                actions = {
                    if (!isSheet) {
                        IconButton(onClick = {
                            navigator.navigate(
                                ThreadPageDestination(
                                    forumId = resolvedForumId,
                                    threadId = threadId,
                                    postId = resolvedPostId
                                )
                            )
                        }) {
                            Icon(
                                imageVector = Icons.Rounded.OpenInBrowser,
                                contentDescription = stringResource(id = R.string.btn_open_origin_thread)
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (hasReplyBar) {
                SubPostReplyBar(
                    backdrop = replyBackdrop,
                    lifted = LocalContext.current.appPreferences.liftUpBottomBar,
                    avatar = {
                        Avatar(data = StringUtil.getAvatarUrl(account.portrait),
                            size = Sizes.Tiny, contentDescription = account.name)
                    },
                    onReply = {
                        val fid = resolvedForumId
                        if (fid != 0L) {
                            showReplyDialog(
                                ReplyArgs(
                                    forumId = fid,
                                    forumName = forum?.get { name }.orEmpty(),
                                    threadId = threadId,
                                    postId = resolvedPostId,
                                )
                            )
                        }
                    }
                )
            }
        }
    ) { paddingValues ->
        if (post == null) {
            StateScreen(
                modifier = Modifier.fillMaxSize().padding(paddingValues),
                isEmpty = true,
                isError = state.loadFailed,
                isLoading = !state.loadFailed,
                onReload = { refresh() },
                loadingScreen = { Text(stringResource(R.string.text_loading), color = ExtendedTheme.colors.textSecondary) }
            ) {}
            return@MyScaffold
        }
        val bottomSpace = when {
            !hasReplyBar -> WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            glassDesign -> paddingValues.calculateBottomPadding()
            else -> 0.dp // Pixel already consumes the bar in the viewport.
        }
        LoadMoreLayout(
            modifier = if (glassDesign) {
                Modifier.padding(top = paddingValues.calculateTopPadding())
                    .then(if (replyBackdrop != null) Modifier.layerBackdrop(replyBackdrop) else Modifier)
            } else Modifier.padding(paddingValues),
            indicatorBottomInset = bottomSpace + 8.dp,
            isLoading = state.isLoading,
            enableLoadMore = !state.isRefreshing && !state.moreFailed && !state.loadFailed,
            onLoadMore = { loadNext() },
            loadEnd = !state.hasMore,
            lazyListState = lazyListState,
            isEmpty = subPosts.isEmpty() && !state.hasMore,
        ) {
            MyLazyColumn(
                state = lazyListState,
                contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = bottomSpace),
            ) {
                item(key = "Post$resolvedPostId") {
                    PostCard(
                        postHolder = post,
                        contentRenders = state.postContentRenders,
                        canDelete = { canDelete(it.author_id, it.author?.id) },
                        showSubPosts = false,
                        onUserClick = {
                            navigator.navigate(UserProfilePageDestination(it.id))
                        },
                        onAgree = {
                            val hasAgreed = post.get { agree?.hasAgree == 1 }
                            viewModel.send(
                                SubPostsUiIntent.Agree(
                                    resolvedForumId,
                                    threadId,
                                    resolvedPostId,
                                    agree = !hasAgreed
                                )
                            )
                        },
                        onReplyClick = {
                            val fid = resolvedForumId
                            if (fid != 0L) {
                                showReplyDialog(
                                    ReplyArgs(
                                        forumId = fid,
                                        forumName = forum?.get { name } ?: "",
                                        threadId = threadId,
                                        postId = resolvedPostId,
                                        replyUserId = it.author?.id ?: it.author_id,
                                        replyUserName = it.author?.nameShow.takeIf { name -> !name.isNullOrEmpty() }
                                            ?: it.author?.name,
                                        replyUserPortrait = it.author?.portrait,
                                    )
                                )
                            }
                        },
                        onMenuCopyClick = {
                            navigator.navigate(
                                CopyTextDialogPageDestination(it)
                            )
                        },
                    ) {
                        deleteSubPost = null
                        confirmDeleteDialogState.show()
                    }
                }
                stickyHeader(key = "SubPostsHeader") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ExtendedTheme.colors.background)
                            .onSizeChanged { headerHeight = it.height }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = stringResource(
                                id = R.string.title_sub_posts_header,
                                state.totalCount
                            ),
                            style = MaterialTheme.typography.subtitle1
                        )
                        if (state.loadFailed) androidx.compose.material3.TextButton(onClick = { refresh() }) {
                            Text(stringResource(R.string.btn_reload))
                        }
                    }
                }
                itemsIndexed(
                    items = subPosts,
                    key = { _, subPost -> subPost.id }
                ) { _, item ->
                    SubPostItem(
                        item = item,
                        highlighted = item.id == highlightSubPostId,
                        canDelete = { canDelete(it.author_id, it.author?.id) },
                        threadAuthorId = thread?.get { author?.id },
                        onUserClick = {
                            navigator.navigate(UserProfilePageDestination(it.id))
                        },
                        onAgree = {
                            val hasAgreed = it.agree?.hasAgree == 1
                            viewModel.send(
                                SubPostsUiIntent.Agree(
                                    resolvedForumId,
                                    threadId,
                                    resolvedPostId,
                                    subPostId = it.id,
                                    agree = !hasAgreed
                                )
                            )
                        },
                        onReplyClick = {
                            val fid = resolvedForumId
                            if (fid != 0L) {
                                showReplyDialog(
                                    ReplyArgs(
                                        forumId = fid,
                                        forumName = forum?.get { name } ?: "",
                                        threadId = threadId,
                                        postId = resolvedPostId,
                                        subPostId = it.id,
                                        replyUserId = it.author?.id ?: it.author_id,
                                        replyUserName = it.author?.nameShow.takeIf { name -> !name.isNullOrEmpty() }
                                            ?: it.author?.name,
                                        replyUserPortrait = it.author?.portrait,
                                    )
                                )
                            }
                        },
                        onMenuCopyClick = {
                            navigator.navigate(
                                CopyTextDialogPageDestination(it)
                            )
                        },
                        onMenuDeleteClick = {
                            deleteSubPost = it.wrapImmutable()
                            confirmDeleteDialogState.show()
                        },
                    )
                }
                if (subPosts.isEmpty() && !state.hasMore && !state.loadFailed) {
                    item(key = "EmptySubPosts") {
                        Text(
                            text = stringResource(R.string.tip_empty),
                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            color = ExtendedTheme.colors.textSecondary,
                        )
                    }
                }
                if (state.moreFailed) {
                    item(key = "RetrySubPosts") {
                        androidx.compose.material3.TextButton(
                            onClick = { loadNext(retry = true) },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(stringResource(R.string.tip_load_failed_retry)) }
                    }
                }
            }
        }
    }
}

private fun getDescText(
    time: Long?,
    ipAddress: String?
): String {
    val texts = listOfNotNull(
        time?.let(DateTimeUtils::compactReplyTime),
        ipAddress?.takeIf { it.isNotBlank() }?.let { App.INSTANCE.getString(R.string.text_ip_location, it) }
    )
    if (texts.isEmpty()) return ""
    return texts.joinToString(" · ")
}

@Composable
private fun SubPostItem(
    item: SubPostItemData,
    highlighted: Boolean = false,
    threadAuthorId: Long? = null,
    canDelete: (SubPostList) -> Boolean = { false },
    onUserClick: (User) -> Unit = {},
    onAgree: (SubPostList) -> Unit = {},
    onReplyClick: (SubPostList) -> Unit = {},
    onMenuCopyClick: ((String) -> Unit)? = null,
    onMenuDeleteClick: ((SubPostList) -> Unit)? = null,
) {
    val (subPost, contentRenders, blocked) = item
    val context = LocalContext.current
    val navigator = LocalNavigator.current
    val account = LocalAccount.current
    val coroutineScope = rememberCoroutineScope()
    val author = remember(subPost) { subPost.get { author }?.wrapImmutable() }
    val hasAgreed = remember(subPost) {
        subPost.get { agree?.hasAgree == 1 }
    }
    val agreeNum = remember(subPost) {
        subPost.get { agree?.diffAgreeNum ?: 0L }
    }
    val replyParts = remember(contentRenders, item.id) {
        contentRenders.withReplyPhotos(item.id)
    }
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val menuState = rememberMenuState()
    Box(Modifier.fillMaxWidth().padding(vertical = if (glass) 0.dp else FlowSpacing.replyOuterPadding)) {
        BlockableContent(
            blocked = blocked,
            blockedTip = { BlockTip(text = { Text(text = stringResource(id = R.string.tip_blocked_sub_post)) }) },
            modifier = Modifier.fillMaxWidth()
        ) {
        LongClickMenu(
            menuState = menuState,
            indication = null,
            menuContent = {
                if (onMenuCopyClick != null) {
                    PlatformMenuItem(
                        onClick = {
                            onMenuCopyClick(contentRenders.joinToString("\n") { it.toString() })
                            menuState.expanded = false
                        }
                    ) {
                        MenuLabel(R.string.menu_copy)
                    }
                }
                if (account != null) {
                    if (!context.appPreferences.hideReply) {
                        PlatformMenuItem(
                            onClick = {
                                onReplyClick(subPost.get())
                                menuState.expanded = false
                            }
                        ) {
                            MenuLabel(R.string.btn_reply)
                        }
                    }
                    PlatformMenuItem(
                        onClick = {
                            coroutineScope.launch {
                                TiebaUtil.reportPost(
                                    context,
                                    navigator,
                                    subPost.get { id }.toString()
                                )
                            }
                            menuState.expanded = false
                        }
                    ) {
                        MenuLabel(R.string.title_report)
                    }
                }
                if (canDelete(subPost.get()) && onMenuDeleteClick != null) {
                    PlatformMenuItem(
                        onClick = {
                            onMenuDeleteClick(subPost.get())
                            menuState.expanded = false
                        }
                    ) {
                        MenuLabel(R.string.title_delete)
                    }
                }
            },
            onClick = { onReplyClick(subPost.get()) }.takeUnless { context.appPreferences.hideReply || account == null }
        ) {
            val avatar: @Composable () -> Unit = {
                author?.let { user ->
                    Avatar(data = StringUtil.getAvatarUrl(user.get { portrait }),
                        size = if (glass) 34.dp else FlowSpacing.replyAvatar,
                        contentDescription = stringResource(R.string.user_portrait))
                }
            }
            val username: @Composable () -> Unit = {
                author?.let { user ->
                    UserNameText(
                        userName = StringUtil.getUsernameAnnotatedString(
                            LocalContext.current, user.get { name }, user.get { nameShow }),
                        userLevel = user.get { level_id },
                        isLz = user.get { id } == threadAuthorId,
                        bawuType = user.get { bawuType }
                    )
                }
            }
            val metadata = getDescText(subPost.get { time }.toLong(), author?.get { ip_address })
            val profile = { author?.let { onUserClick(it.get()) }; Unit }
            val reaction: @Composable () -> Unit = {
                PostAgreeBtn(hasAgreed, agreeNum, { onAgree(subPost.get()) })
            }
            ReplyFrame(
                readingSurface = false, nestedReply = true, immersive = author == null,
                portrait = avatar, name = username, metadata = metadata, onProfile = profile,
                reaction = reaction,
                header = {
                    if (author != null) UserHeader(
                        avatar = avatar, name = username, desc = { Text(metadata) },
                        avatarSpacing = FlowSpacing.postPadding, onClick = profile
                    ) { reaction() }
                }
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    replyParts.fastForEach { render ->
                        if (render is PicContentRender) {
                            ReplyPhotoThumbnail(render, compact = false)
                        } else if (render is TextContentRender) {
                            render.copy(fontSize = if (glass) 15.sp else FlowPostType.body,
                                lineHeight = if (glass) 21.sp else FlowPostType.bodyLine,
                                color = ExtendedTheme.colors.text).Render()
                        } else {
                            render.Render()
                        }
                    }
                }
            }
        }
        }

        // 绝对定位遮罩层：盖在整条回复最上层，不受子元素背景/裁剪影响
        if (highlighted) {
            HighlightOverlay(modifier = Modifier.matchParentSize())
        }
    }
}

@Composable
private fun HighlightOverlay(modifier: Modifier = Modifier) {
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val colors = androidx.compose.material3.MaterialTheme.colorScheme
    val highlight = remember(glass) { Animatable(0f) }
    LaunchedEffect(glass) {
        val curve = if (glass) CubicBezierEasing(.25f, .1f, .25f, 1f) else CubicBezierEasing(.2f, 0f, 0f, 1f)
        highlight.animateTo(1f, tween(if (glass) 180 else 150, easing = curve))
        delay(2600)
        highlight.animateTo(0f, tween(1000, easing = curve))
    }
    val bounds = if (glass) Modifier else Modifier
        .padding(horizontal = FlowSpacing.replyGutter, vertical = FlowSpacing.replyOuterPadding)
        .clip(LocalFlowListLayout.current.cardShape)
    Box(modifier.zIndex(1f).then(bounds)
        .graphicsLayer { alpha = highlight.value }
        .background(colors.primary.copy(alpha = if (glass) .10f else .14f)))
}
