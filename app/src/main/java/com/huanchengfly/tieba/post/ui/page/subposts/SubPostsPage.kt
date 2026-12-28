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
import android.util.Log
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import com.huanchengfly.tieba.post.ui.theme.flow.FlowGlassShapes
import com.huanchengfly.tieba.post.ui.theme.flow.FlowShapes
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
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
import com.huanchengfly.tieba.post.arch.collectPartialAsState
import com.huanchengfly.tieba.post.arch.onEvent
import com.huanchengfly.tieba.post.arch.pageViewModel
import com.huanchengfly.tieba.post.arch.wrapImmutable
import com.huanchengfly.tieba.post.models.PhotoViewData
import com.huanchengfly.tieba.post.models.PicItem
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
import com.huanchengfly.tieba.post.ui.widgets.compose.NetworkImage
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
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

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

    LaunchedEffect(viewModel, forumId, threadId, postId, subPostId, loadFromSubPost) {
        if (viewModel.initialized) return@LaunchedEffect
        viewModel.send(
            SubPostsUiIntent.Load(
                forumId,
                threadId,
                postId,
                subPostId.takeIf { loadFromSubPost } ?: 0L
            )
        )
    }

    val isRefreshing by viewModel.uiState.collectPartialAsState(
        prop1 = SubPostsUiState::isRefreshing,
        initial = false
    )
    val isLoading by viewModel.uiState.collectPartialAsState(
        prop1 = SubPostsUiState::isLoading,
        initial = false
    )
    val anti by viewModel.uiState.collectPartialAsState(
        prop1 = SubPostsUiState::anti,
        initial = null
    )
    val forum by viewModel.uiState.collectPartialAsState(
        prop1 = SubPostsUiState::forum,
        initial = null
    )
    val thread by viewModel.uiState.collectPartialAsState(
        prop1 = SubPostsUiState::thread,
        initial = null
    )
    val post by viewModel.uiState.collectPartialAsState(
        prop1 = SubPostsUiState::post,
        initial = null
    )
    val postContentRenders by viewModel.uiState.collectPartialAsState(
        prop1 = SubPostsUiState::postContentRenders,
        initial = persistentListOf()
    )
    val subPosts by viewModel.uiState.collectPartialAsState(
        prop1 = SubPostsUiState::subPosts,
        initial = persistentListOf()
    )
    val currentPage by viewModel.uiState.collectPartialAsState(
        prop1 = SubPostsUiState::currentPage,
        initial = 1
    )
    val totalCount by viewModel.uiState.collectPartialAsState(
        prop1 = SubPostsUiState::totalCount,
        initial = 0
    )
    val hasMore by viewModel.uiState.collectPartialAsState(
        prop1 = SubPostsUiState::hasMore,
        initial = true
    )

    val lazyListState = rememberLazyListState()
    var highlightSubPostId by remember { mutableStateOf(0L) }
    var hasCentered by remember { mutableStateOf(false) }

    // ── 高亮：与滚动解耦，只要数据里出现目标回复就亮，2.5s 后自动清除 ──
    LaunchedEffect(subPosts, subPostId) {
        if (subPostId == 0L) return@LaunchedEffect
        if (subPosts.none { it.id == subPostId }) return@LaunchedEffect
        Log.e(
            "SubPostsLocate",
            "[定位排查 1] 接收到的 targetReplyId=$subPostId，数据条数=${subPosts.size}，列表已就绪，开始高亮"
        )
        highlightSubPostId = subPostId
        delay(4400)
        highlightSubPostId = 0L
    }

    val firstSearchPage = remember(subPostId) { currentPage }
    var lastRequestedPage by remember(subPostId) { mutableStateOf(0) }
    LaunchedEffect(subPosts, subPostId, currentPage, isRefreshing, isLoading, hasMore) {
        if (hasCentered || subPostId == 0L) return@LaunchedEffect
        val index = subPosts.indexOfFirst { it.id == subPostId }
        if (index >= 0) {
            val headerHeight = lazyListState.layoutInfo.visibleItemsInfo
                .firstOrNull { it.key == "SubPostsHeader" }?.size ?: 0
            lazyListState.requestScrollToItem(index + 2, scrollOffset = -headerHeight)
            hasCentered = true
        } else if (subPosts.isNotEmpty() && !isRefreshing && !isLoading && hasMore &&
            currentPage < firstSearchPage + 2 && lastRequestedPage < currentPage + 1) {
            lastRequestedPage = currentPage + 1
            viewModel.send(SubPostsUiIntent.LoadMore(
                forumId = forumId, threadId = threadId, postId = postId,
                subPostId = subPostId, page = currentPage + 1,
            ))
        }
    }

    val confirmDeleteDialogState = rememberDialogState()
    var deleteSubPost by remember { mutableStateOf<ImmutableHolder<SubPostList>?>(null) }
    ConfirmDialog(
        dialogState = confirmDeleteDialogState,
        onConfirm = {
            if (deleteSubPost == null) {
                val isSelfPost =
                    if (post?.get { author_id } == 0L) post?.get { author?.id } == account?.uid?.toLongOrNull() else post?.get { author_id } == account?.uid?.toLongOrNull()
                viewModel.send(
                    SubPostsUiIntent.DeletePost(
                        forumId = forum?.get { id } ?: forumId,
                        forumName = forum?.get { name }.orEmpty(),
                        threadId = threadId,
                        postId = post?.get { id } ?: postId,
                        deleteMyPost = isSelfPost,
                        tbs = anti?.get { tbs } ?: account?.tbs,
                    )
                )
            } else {
                val isSelfSubPost =
                    if (deleteSubPost!!.get { author_id } == 0L) deleteSubPost!!.get { author?.id } == account?.uid?.toLongOrNull() else
                        deleteSubPost!!.get { author_id } == account?.uid?.toLongOrNull()
                viewModel.send(
                    SubPostsUiIntent.DeletePost(
                        forumId = forum?.get { id } ?: forumId,
                        forumName = forum?.get { name }.orEmpty(),
                        threadId = threadId,
                        postId = post?.get { id } ?: postId,
                        subPostId = deleteSubPost!!.get { id },
                        deleteMyPost = isSelfSubPost,
                        tbs = anti?.get { tbs } ?: account?.tbs,
                    )
                )
            }
        }
    ) {
        Text(
            text = stringResource(
                id = R.string.message_confirm_delete,
                if (deleteSubPost == null && post != null) stringResource(
                    id = R.string.tip_post_floor,
                    post!!.get { floor })
                else stringResource(id = R.string.this_reply)
            )
        )
    }

    val replyDialogState = rememberDialogState()
    var currentReplyArgs by remember { mutableStateOf<ReplyArgs?>(null) }
    if (currentReplyArgs != null) {
        ReplyDialog(args = currentReplyArgs!!, state = replyDialogState)
    }

//    onGlobalEvent<GlobalEvent.ReplySuccess>(
//        filter = { it.threadId == threadId && it.postId == postId }
//    ) { event ->
//        viewModel.send(
//            SubPostsUiIntent.Load(
//                forumId,
//                threadId,
//                postId,
//                subPostId.takeIf { loadFromSubPost } ?: 0L
//            )
//        )
//    }

    fun showReplyDialog(args: ReplyArgs) {
        currentReplyArgs = args
        replyDialogState.show()
    }

    StateScreen(
        modifier = Modifier.fillMaxSize(),
        isEmpty = subPosts.isEmpty(),
        isError = false,
        isLoading = isRefreshing,
        loadingScreen = { Text("正在加载回复…", color = ExtendedTheme.colors.textSecondary) }
    ) {
        val glassDesign = LocalFlowDesign.current == FlowDesign.Glass
        val colors = androidx.compose.material3.MaterialTheme.colorScheme
        val replyBackground = colors.surface
        val hasReplyBar = account != null && !LocalContext.current.appPreferences.hideReply
        val replyBackdrop = if (hasReplyBar && glassSamplingStrength() > 0f) rememberLayerBackdrop { drawRect(replyBackground); drawContent() } else null
        MyScaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                TitleCentredToolbar(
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
                                        forumId = forum?.get { id } ?: forumId,
                                        threadId = threadId,
                                        postId = post?.get { id } ?: postId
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
                if (hasReplyBar && account != null) {
                    SubPostReplyBar(
                        backdrop = replyBackdrop,
                        lifted = LocalContext.current.appPreferences.liftUpBottomBar,
                        avatar = {
                            Avatar(data = StringUtil.getAvatarUrl(account.portrait),
                                size = Sizes.Tiny, contentDescription = account.name)
                        },
                        onReply = {
                            val fid = forum?.get { id } ?: forumId
                            if (fid != 0L) {
                                showReplyDialog(
                                    ReplyArgs(
                                        forumId = fid,
                                        forumName = forum?.get { name }.toString(),
                                        threadId = threadId,
                                        postId = post?.get { id } ?: postId,
                                    )
                                )
                            }
                        }
                    )
                }
            }
        ) { paddingValues ->
            val bottomSpace = when {
                !hasReplyBar -> WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                glassDesign -> paddingValues.calculateBottomPadding()
                else -> 0.dp // Pixel already consumes the bar in the viewport.
            }
            LoadMoreLayout(
                modifier = if (glassDesign) {
                    Modifier.padding(top = paddingValues.calculateTopPadding()).then(if (replyBackdrop != null) Modifier.layerBackdrop(replyBackdrop) else Modifier)
                } else Modifier.padding(paddingValues),
                indicatorBottomInset = bottomSpace + 8.dp,
                isLoading = isLoading,
                onLoadMore = {
                    viewModel.send(
                        SubPostsUiIntent.LoadMore(
                            forumId,
                            threadId,
                            postId,
//                            subPostId,
                            page = currentPage + 1,
                        )
                    )
                },
                loadEnd = !hasMore,
                lazyListState = lazyListState,
                isEmpty = post == null && subPosts.isEmpty(),
            ) {
                MyLazyColumn(
                    state = lazyListState,
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = bottomSpace),
                ) {
                    item(key = "Post$postId") {
                        post?.let {
                            Column {
                                PostCard(
                                    postHolder = it,
                                    contentRenders = postContentRenders,
                                    canDelete = { it.author_id == account?.uid?.toLongOrNull() || it.author?.id == account?.uid?.toLongOrNull() || thread?.get { author?.id } ==  account?.uid?.toLongOrNull() },
                                        showSubPosts = false,
                                    onUserClick = {
                                        navigator.navigate(UserProfilePageDestination(it.id))
                                    },
                                    onAgree = {
                                        val hasAgreed = it.get { agree?.hasAgree != 0 }
                                        viewModel.send(
                                            SubPostsUiIntent.Agree(
                                                forumId,
                                                threadId,
                                                post?.get { id } ?: postId,
                                                agree = !hasAgreed
                                            )
                                        )
                                    },
                                    onReplyClick = {
                                        val fid = forum?.get { id } ?: forumId
                                        if (fid != 0L) {
                                            showReplyDialog(
                                                ReplyArgs(
                                                    forumId = fid,
                                                    forumName = forum?.get { name } ?: "",
                                                    threadId = threadId,
                                                    postId =  post?.get { id } ?: postId,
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
                        }
                    }
                    stickyHeader(key = "SubPostsHeader") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(ExtendedTheme.colors.background)
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = stringResource(
                                    id = R.string.title_sub_posts_header,
                                    totalCount
                                ),
                                style = MaterialTheme.typography.subtitle1
                            )
                        }
                    }
                    itemsIndexed(
                        items = subPosts,
                        key = { _, subPost -> subPost.id }
                    ) { _, item ->
                        SubPostItem(
                            item = item,
                            highlighted = item.id == highlightSubPostId,
                            canDelete = { it.author_id == account?.uid?.toLongOrNull() || it.author?.id == account?.uid?.toLongOrNull() || thread?.get { author?.id } ==  account?.uid?.toLongOrNull() },
                            threadAuthorId = thread?.get { author?.id },
                            onUserClick = {
                                navigator.navigate(UserProfilePageDestination(it.id))
                            },
                            onAgree = {
                                val hasAgreed = it.agree?.hasAgree != 0
                                viewModel.send(
                                    SubPostsUiIntent.Agree(
                                        forumId,
                                        threadId,
                                        post?.get { id } ?: postId,
                                        subPostId = it.id,
                                        agree = !hasAgreed
                                    )
                                )
                            },
                            onReplyClick = {
                                val fid = forum?.get { id } ?: forumId
                                if (fid != 0L) {
                                    showReplyDialog(
                                        ReplyArgs(
                                            forumId = fid,
                                            forumName = forum?.get { name } ?: "",
                                            threadId = threadId,
                                            postId = post?.get { id } ?: postId,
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
//                                TiebaUtil.copyText(context, it)
                            },
                            onMenuDeleteClick = {
                                deleteSubPost = it.wrapImmutable()
                                confirmDeleteDialogState.show()
                            },
                        )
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
    // 楼中楼图片：内容里的 render 不带 photoViewData 时，手动构造一份，
    // 否则缩略图没有点击目标，点击会冒泡到「回复」上
    val subPostPics = remember(contentRenders) {
        contentRenders.filterIsInstance<PicContentRender>()
    }
    val subPostPhotoViewData = remember(subPostPics, subPost) {
        val postId = subPost.get { id }
        PhotoViewData(
            picItems = subPostPics.mapIndexed { index, pic ->
                PicItem(
                    picId = pic.picId,
                    picIndex = index,
                    url = pic.picUrl,
                    originUrl = pic.originUrl,
                    showOriginBtn = pic.showOriginBtn,
                    originSize = pic.originSize,
                    postId = postId,
                    width = pic.width,
                    height = pic.height,
                )
            },
            index = 0
        )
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
                    contentRenders.fastForEach { render ->
                        if (render is PicContentRender) {
                            // 楼中楼图片按原图比例缩略：高度固定 120dp，宽度按比例并限制在 60~200dp
                            val ratio = if (render.width > 0 && render.height > 0) {
                                render.width.toFloat() / render.height
                            } else 1f
                            val thumbWidth = (120f * ratio).coerceIn(60f, 200f)
                            NetworkImage(
                                imageUri = render.picUrl,
                                contentDescription = stringResource(id = R.string.desc_image),
                                modifier = Modifier
                                    .height(120.dp)
                                    .width(thumbWidth.dp)
                                    .clip(if (glass) FlowGlassShapes.control else FlowShapes.control),
                                photoViewData = render.photoViewData
                                    ?: subPostPhotoViewData.copy(
                                        index = subPostPics.indexOfFirst { it === render }
                                            .coerceAtLeast(0)
                                    ),
                                contentScale = ContentScale.Crop
                            )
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
