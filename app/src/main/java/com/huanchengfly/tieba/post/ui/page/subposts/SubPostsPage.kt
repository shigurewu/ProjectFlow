package com.huanchengfly.tieba.post.ui.page.subposts

import com.huanchengfly.tieba.post.ui.widgets.compose.MenuLabel

import androidx.compose.ui.unit.sp
import com.huanchengfly.tieba.post.ui.common.TextContentRender
import com.huanchengfly.tieba.post.ui.page.thread.ReplyRow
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
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.animation.core.CubicBezierEasing
import com.huanchengfly.tieba.post.ui.widgets.compose.PlatformMenuItem
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.compose.ui.util.fastForEach
import com.huanchengfly.tieba.post.App
import com.huanchengfly.tieba.post.LocalNavController
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.api.models.protos.SubPostList
import com.huanchengfly.tieba.post.api.models.protos.User
import com.huanchengfly.tieba.post.api.models.protos.bawuType
import com.huanchengfly.tieba.post.arch.ImmutableHolder
import com.huanchengfly.tieba.post.arch.GlobalEvent
import com.huanchengfly.tieba.post.arch.hiltViewModel
import com.huanchengfly.tieba.post.arch.onGlobalEvent
import com.huanchengfly.tieba.post.arch.pageViewModel
import com.huanchengfly.tieba.post.arch.wrapImmutable
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.common.PicContentRender
import com.huanchengfly.tieba.post.ui.page.LocalNavigator
import com.huanchengfly.tieba.post.ui.page.ProvideNavigator
import com.huanchengfly.tieba.post.ui.page.destinations.CopyTextDialogPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.ThreadPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.UserProfilePageDestination
import com.huanchengfly.tieba.post.ui.page.thread.ThreadViewModel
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
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberDialogState
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberMenuState
import com.huanchengfly.tieba.post.ui.widgets.compose.states.StateScreen
import com.huanchengfly.tieba.post.ui.widgets.compose.states.ReplyLoadingRow
import com.huanchengfly.tieba.post.utils.AccountUtil.LocalAccount
import com.huanchengfly.tieba.post.utils.DateTimeUtils
import com.huanchengfly.tieba.post.utils.StringUtil
import com.huanchengfly.tieba.post.utils.TiebaUtil
import com.huanchengfly.tieba.post.utils.appPreferences
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import com.ramcosta.composedestinations.spec.DestinationStyleBottomSheet
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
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
    val controller = LocalNavController.current
    val threadEntry = remember(viewModel) {
        controller.previousBackStackEntry?.takeIf {
            !loadFromSubPost && it.destination.route == ThreadPageDestination.route
        }
    }
    val source = threadEntry?.let { hiltViewModel<ThreadViewModel>(it) }
    val preview = remember(viewModel, threadId, postId) {
        source?.uiState?.value?.replyPreview(threadId, postId)
    }
    ProvideNavigator(navigator) {
        SubPostsContent(
            viewModel = viewModel,
            forumId = forumId,
            threadId = threadId,
            postId = postId,
            subPostId = subPostId,
            loadFromSubPost = loadFromSubPost,
            isSheet = true,
            preview = preview,
            onNavigateUp = { navigator.navigateUp() }
        )
    }
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
internal fun SubPostsContent(
    viewModel: SubPostsViewModel,
    forumId: Long,
    threadId: Long,
    postId: Long,
    subPostId: Long = 0L,
    loadFromSubPost: Boolean = false,
    isSheet: Boolean = false,
    preview: SubPostsUiState? = null,
    onNavigateUp: () -> Unit = {},
) {
    val navigator = LocalNavigator.current
    val account = LocalAccount.current

    val loaded by viewModel.uiState.collectAsState()
    val state = if (loaded.generation == 0 && preview != null) preview else loaded
    val forum = state.forum
    val thread = state.thread
    val post = state.post
    val anti = state.anti
    val subPosts = state.displayReplies()
    val loadingRows = when {
        state.loadFailed -> 0
        post == null && isSheet -> 3
        state.previewOnly -> (state.totalCount - subPosts.size).coerceIn(0, 3)
        state.isRefreshing && subPosts.isEmpty() -> 1
        else -> 0
    }
    val resolvedForumId = forum?.get { id }?.takeIf { it > 0 } ?: forumId
    val resolvedPostId = post?.get { id }?.takeIf { it > 0 } ?: postId
    var targetId by rememberSaveable(subPostId) { mutableStateOf(subPostId) }
    var lookupId by rememberSaveable(subPostId) {
        mutableStateOf(if (loadFromSubPost || isSheet) subPostId else 0L)
    }
    var previousBoundary by remember { mutableStateOf<Pair<Int, Long>?>(null) }

    fun refresh() {
        viewModel.send(SubPostsUiIntent.Load(resolvedForumId, threadId, resolvedPostId, lookupId))
    }

    fun loadPage(retry: Boolean = false, previous: Boolean = false) {
        val current = viewModel.uiState.value
        val request = current.nextPage(threadId, forumId, postId, retry, previous) ?: return
        if (previous) previousBoundary = current.subPosts.firstOrNull()?.let { request.page to it.id }
        viewModel.send(request)
    }

    LaunchedEffect(viewModel) {
        viewModel.initialize(listOf(
            SubPostsUiIntent.Load(resolvedForumId, threadId, resolvedPostId, lookupId, preview = preview)
        ))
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
    var parentExpanded by rememberSaveable(threadId, postId) { mutableStateOf(true) }
    val canToggleParent = isSheet && (subPosts.isNotEmpty() || loadingRows > 0)
    val showParent = !canToggleParent || parentExpanded
    val showPrevious = state.firstPage > 1 && !state.previewOnly
    val firstReplySlot = replyListIndex(0, showParent, state.loadFailed, showPrevious)
    var highlightSubPostId by remember { mutableStateOf(0L) }
    var locatedId by rememberSaveable { mutableStateOf(0L) }

    // LazyColumn preserves a visible reply by key. If the parent/header was at
    // the top instead, stay near the page boundary rather than skipping a page.
    LaunchedEffect(state.firstPage, state.generation) {
        val (page, boundaryId) = previousBoundary ?: return@LaunchedEffect
        previousBoundary = null
        if (page != state.firstPage || lazyListState.firstVisibleItemIndex > firstReplySlot) return@LaunchedEffect
        val index = subPosts.indexOfFirst { it.id == boundaryId }
        if (index > 0) {
            val layout = lazyListState.layoutInfo
            val viewport = layout.viewportEndOffset - layout.afterContentPadding - layout.viewportStartOffset
            lazyListState.requestScrollToItem(firstReplySlot + index, -viewport / 2)
        }
    }

    // A backward drag near the first loaded row requests history without consuming the gesture.
    val approachPrevious by rememberUpdatedState {
        if (showPrevious && !state.previousFailed && !state.loadingPrevious &&
            lazyListState.firstVisibleItemIndex <= firstReplySlot + 2) {
            loadPage(previous = true)
        }
    }
    val previousScroll = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y > 0f && source == NestedScrollSource.UserInput) approachPrevious()
                return Offset.Zero
            }
        }
    }

    LaunchedEffect(targetId, state, firstReplySlot) {
        if (targetId == 0L || locatedId == targetId || state.isRefreshing || state.previewOnly) return@LaunchedEffect
        val index = subPosts.indexOfFirst { it.id == targetId }
        if (index < 0) {
            if (state.currentPage < state.firstPage + 2) loadPage()
        } else {
            val slot = firstReplySlot + index
            val itemCount = firstReplySlot + subPosts.size +
                if (state.moreFailed) 1 else 0
            val layout = snapshotFlow { lazyListState.layoutInfo }.first { info ->
                val visible = info.visibleItemsInfo
                info.totalItemsCount == itemCount && visible.isNotEmpty() &&
                    info.viewportEndOffset - info.afterContentPadding > info.viewportStartOffset &&
                    (slot !in visible.first().index..visible.last().index ||
                        visible.any { it.index == slot && it.key == targetId })
            }
            locatedId = targetId
            highlightSubPostId = targetId
            if (lazyListState.isScrollInProgress) return@LaunchedEffect
            val row = layout.visibleItemsInfo.firstOrNull { it.key == targetId }
            if (row == null) {
                val viewport = layout.viewportEndOffset - layout.afterContentPadding - layout.viewportStartOffset
                lazyListState.requestScrollToItem(slot, -viewport / 3)
            } else {
                val delta = replyScrollDelta(
                    row.offset, row.size, layout.viewportStartOffset,
                    layout.viewportEndOffset - layout.afterContentPadding,
                )
                if (delta != 0) lazyListState.scrollBy(delta.toFloat())
            }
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
    val palette = ExtendedTheme.colors
    val replyBackground = when {
        glassDesign && palette.isNightMode -> lerp(palette.background, palette.card, .82f)
        glassDesign -> palette.background
        palette.isNightMode -> colors.surfaceContainerLow
        else -> colors.surface
    }
    val title = if (post == null) stringResource(R.string.title_sub_posts_default)
        else stringResource(R.string.title_sub_posts, post.get { floor }, state.totalCount)
    val hasReplyBar = (post != null || isSheet && resolvedPostId > 0L && !state.loadFailed) &&
        account != null && !LocalContext.current.appPreferences.hideReply
    val replyBackdrop = if (hasReplyBar && glassSamplingStrength() > 0f) rememberLayerBackdrop { drawRect(replyBackground); drawContent() } else null
    MyScaffold(
        modifier = if (isSheet) Modifier.replySheetSize().fillMaxWidth() else Modifier.fillMaxSize(),
        backgroundColor = replyBackground,
        contentColor = palette.text,
        topBar = {
            if (isSheet) {
                ReplySheetHeader(
                    title = title,
                    showingParent = showParent,
                    onToggleParent = if (!canToggleParent) null else ({
                        parentExpanded = !parentExpanded
                        lazyListState.requestScrollToItem(0)
                    }),
                    onClose = onNavigateUp,
                    modifier = Modifier.replyHeaderDismiss(onNavigateUp),
                )
            } else {
                TitleCentredToolbar(
                    title = { Text(title, fontWeight = FontWeight.SemiBold, maxLines = 1) },
                    navigationIcon = { BackNavigationIcon(onBackPressed = onNavigateUp) },
                    actions = {
                        IconButton(onClick = {
                            navigator.navigate(ThreadPageDestination(
                                forumId = resolvedForumId, threadId = threadId, postId = resolvedPostId
                            ))
                        }) {
                            Icon(Icons.Rounded.OpenInBrowser, stringResource(R.string.btn_open_origin_thread))
                        }
                    },
                )
            }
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
        if (post == null && (!isSheet || state.loadFailed)) {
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
            enableLoadMore = post != null && !state.isRefreshing && !state.moreFailed && !state.loadFailed,
            onLoadMore = { loadPage() },
            loadEnd = !state.hasMore,
            lazyListState = lazyListState,
            isEmpty = subPosts.isEmpty() && !state.hasMore,
        ) {
            MyLazyColumn(
                modifier = Modifier.nestedScroll(previousScroll),
                state = lazyListState,
                contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = bottomSpace),
            ) {
                if (showParent && post == null) item(key = "Post$resolvedPostId") {
                    ReplyLoadingRow(original = true)
                }
                if (showParent && post != null) item(key = "Post$resolvedPostId") {
                    PostCard(
                        postHolder = post,
                        contentRenders = state.postContentRenders,
                        threadAuthorId = thread?.get { author?.id } ?: 0L,
                        originalReply = true,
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
                if (state.loadFailed) item(key = "RetryRefresh") {
                    androidx.compose.material3.TextButton(
                        onClick = { refresh() }, modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.btn_reload))
                    }
                }
                if (showPrevious) item(key = "PreviousReplies") {
                    androidx.compose.material3.TextButton(
                        onClick = { loadPage(retry = true, previous = true) },
                        enabled = !state.isRefreshing && !state.loadingPrevious && !state.isLoading && !state.loadFailed,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(when {
                            state.loadingPrevious -> R.string.text_loading
                            state.previousFailed -> R.string.retry_previous_replies
                            else -> R.string.load_earlier_replies
                        }))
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
                items(loadingRows, key = { "LoadingReply$it" }) { ReplyLoadingRow() }
                if (subPosts.isEmpty() && !state.hasMore && !state.loadFailed && loadingRows == 0) {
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
                            onClick = { loadPage(retry = true) },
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
    Box(Modifier.fillMaxWidth()) {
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
                PostAgreeBtn(
                    hasAgreed, agreeNum, { onAgree(subPost.get()) },
                    showCount = !item.fromPreview || subPost.get { agree } != null,
                )
            }
            ReplyRow(
                nestedReply = true, immersive = author == null,
                portrait = avatar, name = username, metadata = metadata, onProfile = profile,
                reaction = reaction,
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
                                lineHeight = if (glass) 22.sp else FlowPostType.bodyLine,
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
    Box(modifier.zIndex(1f)
        .graphicsLayer { alpha = highlight.value }
        .background(colors.primary.copy(alpha = if (glass && ExtendedTheme.colors.isNightMode) .22f else .14f)))
}
