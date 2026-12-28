package com.huanchengfly.tieba.post.ui.page.thread

import com.huanchengfly.tieba.post.ui.designsystem.pixel.pixelBarSurface
import com.huanchengfly.tieba.post.ui.designsystem.pixel.pixelReplyAction

import com.huanchengfly.tieba.post.ui.theme.flow.GlassSymbols

import com.huanchengfly.tieba.post.ui.widgets.compose.MenuLabel

import com.huanchengfly.tieba.post.ui.widgets.compose.platformSheet

import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign
import com.kyant.backdrop.backdrops.layerBackdrop
import com.huanchengfly.tieba.post.ui.widgets.compose.glassSamplingStrength
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.huanchengfly.tieba.post.ui.theme.flow.platformFling
import com.kyant.backdrop.Backdrop
import com.huanchengfly.tieba.post.ui.theme.flow.FlowSpacing
import com.huanchengfly.tieba.post.ui.theme.flow.pixelHeader
import com.huanchengfly.tieba.post.ui.theme.flow.FlowPostType
import androidx.compose.animation.AnimatedVisibilityScope
import com.huanchengfly.tieba.post.ui.widgets.compose.LocalThreadMotion
import com.huanchengfly.tieba.post.ui.widgets.compose.ThreadPart
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberThreadMotion
import com.huanchengfly.tieba.post.ui.widgets.compose.threadDetailPart
import com.huanchengfly.tieba.post.ui.widgets.compose.threadWindow
import com.huanchengfly.tieba.post.ui.widgets.compose.ThreadPhotoPreviews
import androidx.compose.ui.draw.clipToBounds
import androidx.navigation.NavBackStackEntry
import androidx.compose.material.icons.rounded.Download
import com.huanchengfly.tieba.post.utils.ImageUtil
import com.huanchengfly.tieba.post.utils.DatabaseUtil
import com.huanchengfly.tieba.post.utils.replyDraftKey
import androidx.compose.foundation.layout.heightIn
import com.huanchengfly.tieba.post.utils.localDataOwner
import com.huanchengfly.tieba.post.utils.ThreadReadMarks
import com.huanchengfly.tieba.post.utils.ThreadReadMark

import android.os.Build
import android.util.Log
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import com.huanchengfly.tieba.post.ui.widgets.compose.FlowSegment
import com.huanchengfly.tieba.post.ui.widgets.compose.FlowSegmentedPill
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.foundation.layout.imePadding
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.material.icons.rounded.PhotoLibrary
import com.huanchengfly.tieba.post.repository.AddPostRepository
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.distinctUntilChanged
import androidx.compose.foundation.layout.defaultMinSize
import com.huanchengfly.tieba.post.ui.widgets.compose.PlatformLoading
import com.huanchengfly.tieba.post.ui.widgets.compose.PlatformMenuItem
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.ModalBottomSheetLayout
import androidx.compose.material.ModalBottomSheetValue
import androidx.compose.material.ProvideTextStyle
import androidx.compose.material.SnackbarDuration
import androidx.compose.material.SnackbarResult
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ChromeReaderMode
import androidx.compose.material.icons.automirrored.rounded.ChromeReaderMode
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Face6
import androidx.compose.material.icons.rounded.FaceRetouchingOff
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Forum
import android.widget.Toast
import com.huanchengfly.tieba.post.ui.widgets.compose.PlatformActionDialog
import com.huanchengfly.tieba.post.ui.widgets.compose.PlatformInlineAction
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Report
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material.rememberModalBottomSheetState
import androidx.compose.material.rememberScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.material.icons.automirrored.outlined.Comment
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextIndent
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastForEach
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.huanchengfly.tieba.post.App
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.api.TiebaApi
import com.huanchengfly.tieba.post.api.booleanToString
import com.huanchengfly.tieba.post.api.models.protos.Post
import com.huanchengfly.tieba.post.api.models.protos.SimpleForum
import com.huanchengfly.tieba.post.api.models.protos.SubPostList
import com.huanchengfly.tieba.post.api.models.protos.ThreadInfo
import com.huanchengfly.tieba.post.api.models.protos.renders
import com.huanchengfly.tieba.post.api.models.protos.User
import com.huanchengfly.tieba.post.api.models.protos.bawuType
import com.huanchengfly.tieba.post.api.models.protos.plainText
import com.huanchengfly.tieba.post.api.retrofit.exception.getErrorMessage
import com.huanchengfly.tieba.post.arch.GlobalEvent
import com.huanchengfly.tieba.post.arch.ImmutableHolder
import com.huanchengfly.tieba.post.arch.collectPartialAsState
import com.huanchengfly.tieba.post.arch.onEvent
import com.huanchengfly.tieba.post.arch.onGlobalEvent
import com.huanchengfly.tieba.post.arch.pageViewModel
import com.huanchengfly.tieba.post.arch.wrapImmutable
import com.huanchengfly.tieba.post.models.PhotoViewData
import com.huanchengfly.tieba.post.models.PicItem
import com.huanchengfly.tieba.post.models.ThreadHistoryInfoBean
import com.huanchengfly.tieba.post.models.database.History
import com.huanchengfly.tieba.post.toJson
import com.huanchengfly.tieba.post.toastShort
import com.huanchengfly.tieba.post.ui.common.PbContentRender
import com.huanchengfly.tieba.post.ui.common.TextContentRender
import com.huanchengfly.tieba.post.ui.common.PicContentRender
import com.huanchengfly.tieba.post.ui.common.PbContentText
import com.huanchengfly.tieba.post.ui.common.PicWaterfallContentRender
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.common.theme.compose.invertChipBackground
import com.huanchengfly.tieba.post.ui.common.theme.compose.invertChipContent
import com.huanchengfly.tieba.post.ui.page.LocalNavigator
import com.huanchengfly.tieba.post.ui.page.destinations.CopyTextDialogPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.ForumPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.ReplyPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.SubPostsSheetPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.ThreadPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.UserProfilePageDestination
import com.huanchengfly.tieba.post.ui.widgets.compose.ActionItem
import com.huanchengfly.tieba.post.ui.widgets.compose.AgreeHeart
import com.huanchengfly.tieba.post.ui.widgets.compose.RollingCount
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.huanchengfly.tieba.post.ui.widgets.compose.Avatar
import com.huanchengfly.tieba.post.ui.widgets.compose.FlowRefreshBox
import com.huanchengfly.tieba.post.ui.widgets.compose.BackNavigationIcon
import com.huanchengfly.tieba.post.ui.widgets.compose.BlockTip
import com.huanchengfly.tieba.post.ui.widgets.compose.BlockableContent
import com.huanchengfly.tieba.post.ui.widgets.compose.Button
import com.huanchengfly.tieba.post.ui.widgets.compose.Card
import com.huanchengfly.tieba.post.ui.widgets.compose.Chip
import com.huanchengfly.tieba.post.ui.widgets.compose.ConfirmDialog
import com.huanchengfly.tieba.post.ui.widgets.compose.EmptyIllustration
import com.huanchengfly.tieba.post.ui.widgets.compose.EmptyState
import com.huanchengfly.tieba.post.ui.widgets.compose.Container
import com.huanchengfly.tieba.post.ui.widgets.compose.ErrorScreen
import com.huanchengfly.tieba.post.ui.widgets.compose.HorizontalDivider
import com.huanchengfly.tieba.post.ui.widgets.compose.LazyLoad
import com.huanchengfly.tieba.post.ui.widgets.compose.ListMenuItem
import com.huanchengfly.tieba.post.ui.widgets.compose.DefaultIndicator
import com.huanchengfly.tieba.post.ui.widgets.compose.LoadMoreLayout
import com.huanchengfly.tieba.post.ui.widgets.compose.LongClickMenu
import com.huanchengfly.tieba.post.ui.widgets.compose.MyBackHandler
import com.huanchengfly.tieba.post.ui.widgets.compose.MyLazyColumn
import com.huanchengfly.tieba.post.ui.widgets.compose.MyScaffold
import com.huanchengfly.tieba.post.ui.widgets.compose.FontScaleDialog
import com.huanchengfly.tieba.post.ui.widgets.compose.NetworkImage
import com.huanchengfly.tieba.post.ui.widgets.compose.OriginThreadCard
import com.huanchengfly.tieba.post.ui.widgets.compose.PromptDialog
import com.huanchengfly.tieba.post.ui.widgets.compose.Sizes
import com.huanchengfly.tieba.post.ui.widgets.compose.TextWithMinWidth
import com.huanchengfly.tieba.post.ui.widgets.compose.TipScreen
import com.huanchengfly.tieba.post.ui.widgets.compose.animateCommentJump
import com.huanchengfly.tieba.post.ui.widgets.compose.scrollToReadingPosition
import com.huanchengfly.tieba.post.ui.widgets.compose.TitleCentredToolbar
import com.huanchengfly.tieba.post.ui.widgets.compose.UserHeader
import com.huanchengfly.tieba.post.ui.widgets.compose.VerticalDivider
import com.huanchengfly.tieba.post.ui.widgets.compose.VerticalGrid
import com.huanchengfly.tieba.post.ui.widgets.compose.buildChipInlineContent
import com.huanchengfly.tieba.post.ui.widgets.compose.debounceClickable
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberDialogState
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberMenuState
import com.huanchengfly.tieba.post.ui.widgets.compose.states.PostSkeletonCard
import com.huanchengfly.tieba.post.ui.widgets.compose.states.StateScreen
import com.huanchengfly.tieba.post.ui.widgets.compose.states.ThreadPageSkeleton
import com.huanchengfly.tieba.post.utils.AccountUtil.LocalAccount
import com.huanchengfly.tieba.post.utils.AccountUtil
import com.huanchengfly.tieba.post.dataStore
import com.huanchengfly.tieba.post.utils.DateTimeUtils.getRelativeTimeString
import com.huanchengfly.tieba.post.utils.HistoryUtil
import com.huanchengfly.tieba.post.utils.StringUtil
import com.huanchengfly.tieba.post.utils.StringUtil.getShortNumString
import com.huanchengfly.tieba.post.utils.StringUtil.getSignedNumString
import com.huanchengfly.tieba.post.utils.TiebaUtil
import com.huanchengfly.tieba.post.utils.Util.getIconColorByLevel
import com.huanchengfly.tieba.post.utils.appPreferences
import com.ramcosta.composedestinations.annotation.DeepLink
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlin.concurrent.thread

private fun getDescText(
    time: Long?,
    floor: Int,
    ipAddress: String?
): String {
    val texts = listOfNotNull(
        time?.let { if (floor > 1) com.huanchengfly.tieba.post.utils.DateTimeUtils.compactReplyTime(it) else getRelativeTimeString(App.INSTANCE, it) },
        if (floor > 1) App.INSTANCE.getString(R.string.tip_post_floor, floor) else null,
        if (ipAddress.isNullOrEmpty()) null else App.INSTANCE.getString(
            R.string.text_ip_location,
            ipAddress
        )
    )
    if (texts.isEmpty()) {
        return ""
    }
    return texts.joinToString(" · ")
}

@Composable
fun PostAgreeBtn(
    hasAgreed: Boolean,
    agreeNum: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hapticFeedback = LocalHapticFeedback.current
    val animatedColor by animateColorAsState(
        targetValue = if (hasAgreed) ExtendedTheme.colors.accent else ExtendedTheme.colors.textSecondary,
        label = "postAgreeBtnColor"
    )
    val interactionSource = remember { MutableInteractionSource() }
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val feedback = com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowFeedback.current
    Box(
        modifier.clip(androidx.compose.foundation.shape.CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.foundation.LocalIndication.current,
                role = androidx.compose.ui.semantics.Role.Button,
            ) {
                if (feedback) {
                    hapticFeedback.performHapticFeedback(
                        if (!glass && !hasAgreed) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
                    )
                }
                onClick()
            }
            .defaultMinSize(minWidth = FlowSpacing.touch, minHeight = 32.dp)
            .padding(horizontal = FlowSpacing.medium, vertical = FlowSpacing.small),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            AgreeHeart(
                hasAgree = hasAgreed,
                tint = animatedColor,
                iconSize = 16.dp,
                interactionSource = interactionSource
            )
            RollingCount(
                text = agreeNum.getSignedNumString(),
                color = animatedColor,
                style = MaterialTheme.typography.caption.copy(textAlign = TextAlign.Center)
            )
        }
    }
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
private fun ToggleButton(
    text: @Composable (() -> Unit),
    checked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: @Composable (() -> Unit)? = null,
    backgroundColor: Color = ExtendedTheme.colors.chip,
    contentColor: Color = ExtendedTheme.colors.text,
    selectedBackgroundColor: Color = ExtendedTheme.colors.invertChipBackground,
    selectedContentColor: Color = ExtendedTheme.colors.invertChipContent,
) {
    val animatedColor by animateColorAsState(
        if (checked) selectedContentColor else contentColor,
        label = "toggleBtnColor"
    )
    val animatedBackgroundColor by animateColorAsState(
        if (checked) selectedBackgroundColor else backgroundColor,
        label = "toggleBtnBackgroundColor"
    )

    Surface(
        onClick = onClick,
        modifier = modifier,
        enabled = true,
        shape = RoundedCornerShape(6.dp),
        color = animatedBackgroundColor,
        contentColor = animatedColor,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (icon != null) {
                    icon()
                }
                ProvideTextStyle(
                    value = MaterialTheme.typography.subtitle1.copy(
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                    )
                ) {
                    text()
                }
            }
        }
    }
}

object ThreadPageFrom {
    const val FROM_FORUM = "forum"

    // 收藏
    const val FROM_STORE = "store_thread"
    const val FROM_PERSONALIZED = "personalized"
    const val FROM_HISTORY = "history"
}

@Serializable
sealed interface ThreadPageExtra

@Serializable
data object ThreadPageNoExtra : ThreadPageExtra

@Serializable
data class ThreadPageFromStoreExtra(
    val maxPid: Long,
    val maxFloor: Int,
) : ThreadPageExtra

@Composable
private fun ThreadLoadMoreIndicator(
    isLoading: Boolean,
    loadMoreEnd: Boolean,
    willLoad: Boolean,
    hasMore: Boolean,
) {
    DefaultIndicator(
        isLoading = isLoading,
        loadEnd = loadMoreEnd,
        willLoad = willLoad,
        loadEndText = stringResource(R.string.text_reached_bottom),
        pullToLoadText = stringResource(if (hasMore) R.string.pull_to_load else R.string.pull_to_load_latest_posts),
        releaseToLoadText = stringResource(if (hasMore) R.string.release_to_load else R.string.release_to_load_latest_posts),
    )
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterialApi::class)
@Destination(
    deepLinks = [
        DeepLink(uriPattern = "tblite://thread/{threadId}"),
    ]
)
@Composable
fun ThreadPage(
    threadId: Long,
    navigator: DestinationsNavigator,
    animatedVisibilityScope: AnimatedVisibilityScope,
    navBackStackEntry: NavBackStackEntry,
    forumId: Long? = null,
    postId: Long = 0,
    seeLz: Boolean = false,
    sortType: Int = 0,
    from: String = "",
    extra: ThreadPageExtra? = null,
    threadInfo: ThreadInfo? = null,
    scrollToReply: Boolean = false,
    resumeFromFeed: Boolean = false,
    viewModel: ThreadViewModel = pageViewModel(),
) {
    val coroutineScope = rememberCoroutineScope()
    val currentAccountUid = LocalAccount.current?.uid.orEmpty()
    val readOwnerUid = rememberSaveable(threadId) { currentAccountUid }
    val readMarks = remember(readOwnerUid) { ThreadReadMarks(App.INSTANCE.dataStore, readOwnerUid) }
    val isReadOwnerActive = currentAccountUid == readOwnerUid
    androidx.compose.runtime.DisposableEffect(viewModel, threadId, readOwnerUid) {
        onDispose {
            if (AccountUtil.currentAccount?.uid.orEmpty() == readOwnerUid &&
                !App.INSTANCE.appPreferences.incognitoMode
            ) viewModel.cacheReadComments(readOwnerUid, threadId)
        }
    }
    var savedResumeMark by remember(threadId, readOwnerUid) { mutableStateOf<ThreadReadMark?>(null) }
    var resumePostId by remember(threadId) { mutableStateOf(0L) }
    var commentResumePostId by rememberSaveable(threadId, readOwnerUid) { mutableStateOf(0L) }
    LazyLoad(loaded = viewModel.initialized) {
        viewModel.send(
            ThreadUiIntent.Init(
                threadId,
                forumId,
                postId,
                threadInfo,
                seeLz,
                sortType
            )
        )
        coroutineScope.launch {
            if ((!scrollToReply || resumeFromFeed) && postId == 0L && !seeLz &&
                AccountUtil.currentAccount?.uid.orEmpty() == readOwnerUid &&
                !App.INSTANCE.appPreferences.incognitoMode
            ) {
                val mark = readMarks.getLatestThreadMark(threadId, sortType == ThreadSortType.SORT_TYPE_DESC)
                    ?.takeIf { it.floor >= 2 && it.postId > 0L }
                val savedPostId = mark?.postId ?: 0L
                if (AccountUtil.currentAccount?.uid.orEmpty() == readOwnerUid &&
                    !App.INSTANCE.appPreferences.incognitoMode
                ) {
                    savedResumeMark = mark
                    if (scrollToReply) resumePostId = savedPostId
                    else commentResumePostId = savedPostId
                }
            }
            viewModel.send(
                ThreadUiIntent.Load(
                    threadId,
                    page = 0,
                    postId = resumePostId.takeIf { it > 0L } ?: postId,
                    forumId = forumId,
                    seeLz = seeLz,
                    sortType = sortType,
                    from = from,
                    loadThroughResumeTarget = resumePostId > 0L,
                    resumeFloor = savedResumeMark?.floor ?: 0,
                    resumeAccount = readOwnerUid.takeUnless { App.INSTANCE.appPreferences.incognitoMode },
                )
            )
            viewModel.initialized = true
        }
    }
    val scaffoldState = rememberScaffoldState()
    val data by viewModel.uiState.collectPartialAsState(
        prop1 = ThreadUiState::data,
        initial = persistentListOf()
    )
    val author by viewModel.uiState.collectPartialAsState(
        prop1 = ThreadUiState::author,
        initial = null
    )
    val thread by viewModel.uiState.collectPartialAsState(
        prop1 = ThreadUiState::threadInfo,
        initial = null
    )
    val firstPost by viewModel.uiState.collectPartialAsState(
        prop1 = ThreadUiState::firstPost,
        initial = null
    )
    val forum by viewModel.uiState.collectPartialAsState(
        prop1 = ThreadUiState::forum,
        initial = null
    )
    val user by viewModel.uiState.collectPartialAsState(
        prop1 = ThreadUiState::user,
        initial = wrapImmutable(User())
    )
    val anti by viewModel.uiState.collectPartialAsState(
        prop1 = ThreadUiState::anti,
        initial = null
    )
    val firstPostContentRenders by viewModel.uiState.collectPartialAsState(
        prop1 = ThreadUiState::firstPostContentRenders,
        initial = persistentListOf()
    )
    val isRefreshing by viewModel.uiState.collectPartialAsState(
        prop1 = ThreadUiState::isRefreshing,
        initial = false
    )
    val isLoadingMore by viewModel.uiState.collectPartialAsState(
        prop1 = ThreadUiState::isLoadingMore,
        initial = false
    )
    val isError by viewModel.uiState.collectPartialAsState(
        prop1 = ThreadUiState::isError,
        initial = false
    )
    val error by viewModel.uiState.collectPartialAsState(
        prop1 = ThreadUiState::error,
        initial = null
    )
    val hasMore by viewModel.uiState.collectPartialAsState(
        prop1 = ThreadUiState::hasMore,
        initial = true
    )
    val nextPagePostId by viewModel.uiState.collectPartialAsState(
        prop1 = ThreadUiState::nextPagePostId,
        initial = 0L
    )
    val hasPrevious by viewModel.uiState.collectPartialAsState(
        prop1 = ThreadUiState::hasPrevious,
        initial = false
    )
    val currentPageMin by viewModel.uiState.collectPartialAsState(
        prop1 = ThreadUiState::currentPageMin,
        initial = 0
    )
    val isLoadingPrevious by viewModel.uiState.collectPartialAsState(
        prop1 = ThreadUiState::isLoadingPrevious,
        initial = false
    )
    val loadPreviousFailed by viewModel.uiState.collectPartialAsState(
        prop1 = ThreadUiState::loadPreviousFailed,
        initial = false
    )
    val currentPageMax by viewModel.uiState.collectPartialAsState(
        prop1 = ThreadUiState::currentPageMax,
        initial = 0
    )
    val totalPage by viewModel.uiState.collectPartialAsState(
        prop1 = ThreadUiState::totalPage,
        initial = 0
    )
    val isSeeLz by viewModel.uiState.collectPartialAsState(
        prop1 = ThreadUiState::seeLz,
        initial = seeLz
    )
    val curSortType by viewModel.uiState.collectPartialAsState(
        prop1 = ThreadUiState::sortType,
        initial = sortType
    )
    val isImmersiveMode by viewModel.uiState.collectPartialAsState(
        prop1 = ThreadUiState::isImmersiveMode,
        initial = false
    )
    val latestPosts by viewModel.uiState.collectPartialAsState(
        prop1 = ThreadUiState::latestPosts,
        initial = persistentListOf()
    )

    val isEmpty by remember {
        derivedStateOf { data.isEmpty() && firstPost == null }
    }
    val enablePullRefresh by remember {
        derivedStateOf {
            !hasPrevious && curSortType == ThreadSortType.SORT_TYPE_DESC
        }
    }
    val loadMoreEnd by remember {
        derivedStateOf {
            !hasMore
        }
    }
    val loadMorePreloadCount by remember {
        derivedStateOf {
            if (hasMore) {
                3
            } else {
                0
            }
        }
    }
    val isCollected = remember(thread) {
        thread?.get { collectStatus != 0 } == true
    }
    val hasThreadAgreed = remember(thread) {
        thread?.get { agree?.hasAgree == 1 } == true
    }
    val threadAgreeNum = remember(thread) {
        thread?.get { agree?.diffAgreeNum } ?: 0L
    }
    val threadTitle = remember(thread) {
        thread?.get { title } ?: ""
    }
    val curForumId = remember(forumId, forum) {
        forumId ?: forum?.get { id }
    }
    val curForumName = remember(forum) { forum?.get { name } }
    val curTbs = remember(anti) { anti?.get { tbs } }
    var waitLoadSuccessAndScrollToFirstReply by remember { mutableStateOf(scrollToReply) }
    var showFontScaleDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    // 快捷回复面板：与页面同 Window 的底部浮层，不跳转 ReplyPage

    if (showFontScaleDialog) {
        FontScaleDialog(onDismiss = { showFontScaleDialog = false })
    }

    val lazyListState = rememberLazyListState()
    var commentReturnPosition by remember(threadId, curSortType, isSeeLz) {
        mutableStateOf<Pair<String, Int>?>(null)
    }
    var commentJump by remember(threadId, curSortType, isSeeLz) { mutableStateOf<Job?>(null) }
    var jumpingToComments by remember(threadId, curSortType, isSeeLz) { mutableStateOf(false) }
    val latestRepliesFirst = curSortType == ThreadSortType.SORT_TYPE_DESC && latestPosts.isNotEmpty()
    val replyItemsStart = 3 + if (latestRepliesFirst) latestPosts.size + 1 else 0
    fun replyIndex(key: String): Int? {
        val index = data.indexOfFirst { "Post_${it.post.get { id }}" == key }
        if (index >= 0) return replyItemsStart + index
        val latestIndex = latestPosts.indexOfFirst { "LatestPost_${it.post.get { id }}" == key }
        if (latestIndex < 0) return null
        return (if (latestRepliesFirst) 2 else 4 + data.size.coerceAtLeast(1)) + latestIndex
    }
    fun loadPreviousReplies() {
        val firstReply = data.firstOrNull()?.post ?: return
        if (!hasPrevious || isLoadingPrevious || isRefreshing || currentPageMin <= 0) return
        if (currentPageMin <= 1) return
        viewModel.send(
            ThreadUiIntent.LoadPrevious(
                threadId = threadId,
                page = previousReplyRequestPage(currentPageMin, totalPage, curSortType),
                forumId = forumId,
                postId = firstReply.get { id },
                seeLz = isSeeLz,
                sortType = curSortType,
                postIds = data.map { it.post.get { id } },
                expectedPage = currentPageMin - 1,
            )
        )
    }
    val prependOnApproach by rememberUpdatedState {
        if (!loadPreviousFailed && lazyListState.firstVisibleItemIndex <= replyItemsStart + 2 &&
            lazyListState.layoutInfo.visibleItemsInfo.any { it.index in (replyItemsStart - 1)..(replyItemsStart + 2) }
        ) loadPreviousReplies()
    }
    val holdAtMissingReplies by rememberUpdatedState<(Float) -> Float> { delta ->
        if (!hasPrevious || currentPageMin <= 1 || delta <= 0f ||
            lazyListState.firstVisibleItemIndex < replyItemsStart - 1
        ) {
            0f
        } else {
            val layout = lazyListState.layoutInfo
            val firstLoadedReply = layout.visibleItemsInfo.firstOrNull { it.index == replyItemsStart }
            if (firstLoadedReply == null) {
                0f
            } else {
                val distanceToGap = (layout.viewportStartOffset - firstLoadedReply.offset).coerceAtLeast(0)
                val excess = (delta - distanceToGap).coerceAtLeast(0f)
                if (excess > 0f && !loadPreviousFailed) loadPreviousReplies()
                excess
            }
        }
    }
    val previousRepliesScroll = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset =
                Offset(0f, holdAtMissingReplies(available.y))

            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (consumed.y + available.y > 0f) {
                    prependOnApproach()
                }
                return Offset.Zero
            }
        }
    }
    val threadSheet = platformSheet()
    val bottomSheetState = rememberModalBottomSheetState(
        animationSpec = threadSheet.motion,
        initialValue = ModalBottomSheetValue.Hidden,
        skipHalfExpanded = true
    )
    val lastVisibilityPost by remember {
        derivedStateOf {
            val lastPostKey = lazyListState.layoutInfo.visibleItemsInfo.lastOrNull { info ->
                (info.key as? String)?.startsWith("Post_") == true ||
                    (info.key as? String)?.startsWith("LatestPost_") == true
            }?.key
            val key = lastPostKey as? String
            val postId = key?.substringAfter("_")?.toLongOrNull()
            when {
                key == null || postId == null -> null
                key.startsWith("Post_") -> data.firstOrNull { it.post.get { id } == postId }?.post
                else -> latestPosts.firstOrNull { it.post.get { id } == postId }?.post
            } ?: firstPost
        }
    }
    val lastVisibilityPostId by remember {
        derivedStateOf { lastVisibilityPost?.get { id } ?: 0L }
    }
    val context = LocalContext.current

    if (showPrivacyDialog) {
        ThreadPrivacyDialog(
            onDismiss = { showPrivacyDialog = false },
            onSelect = { hide ->
                showPrivacyDialog = false
                val fid = curForumId ?: forumId ?: 0L
                val pid = thread?.get { firstPostId }.takeIf { it != 0L }
                    ?: firstPost?.get { id }
                    ?: 0L
                if (fid != 0L && pid != 0L) {
                    coroutineScope.launch {
                        try {
                            TiebaApi.getInstance()
                                .setThreadPrivacyFlow(fid, threadId, pid, hide)
                                .collect {
                                    Toast.makeText(
                                        context,
                                        if (hide) "已设为仅自己可见" else "已设为公开",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                        } catch (e: Throwable) {
                            Toast.makeText(
                                context,
                                "设置失败：${e.message}",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            }
        )
    }
    val openBottomSheet = {
        coroutineScope.launch {
            bottomSheetState.show()
        }
    }
    val closeBottomSheet = {
        coroutineScope.launch {
            bottomSheetState.hide()
        }
    }

    MyBackHandler(
        enabled = bottomSheetState.isVisible,
        currentScreen = ThreadPageDestination
    ) {
        closeBottomSheet()
    }

    viewModel.onEvent<ThreadUiEvent.ScrollToLatestReply> {
        if (curSortType != ThreadSortType.SORT_TYPE_DESC) {
            lazyListState.animateScrollToItem(2 + data.size)
        } else {
            lazyListState.animateScrollToItem(1)
        }
    }
    // 定位楼层时，未加载的目标通过 postId 获取所在页。
    var waitScrollToPostId by remember { mutableStateOf(0L) }
    var animateCommentResume by remember(threadId, readOwnerUid) { mutableStateOf(false) }
    var loadedScrollIndex by remember { mutableStateOf<Int?>(null) }
    val resumeDensity = androidx.compose.ui.platform.LocalDensity.current.density
    var loadedOffsetPx by remember { mutableStateOf<Int?>(null) }
    var stableReplyKey by remember { mutableStateOf<String?>(null) }
    var stableReplyOffset by remember { mutableStateOf(0) }
    LaunchedEffect(lazyListState) {
        snapshotFlow {
            val layout = lazyListState.layoutInfo
            val first = layout.visibleItemsInfo.firstOrNull { item ->
                (item.key as? String)?.let { it.startsWith("Post_") || it.startsWith("LatestPost_") } == true
            }
            Triple(lazyListState.isScrollInProgress, first?.key as? String,
                first?.let { layout.viewportStartOffset - it.offset } ?: 0)
        }.collect { (moving, key, offset) ->
            if (moving || key == null || stableReplyKey == null) {
                stableReplyKey = key
                stableReplyOffset = offset
            }
        }
    }
    val readingConfiguration = androidx.compose.ui.platform.LocalConfiguration.current
    val readingWidth = readingConfiguration.screenWidthDp
    val readingHeight = readingConfiguration.screenHeightDp
    val readingFontScale = readingConfiguration.fontScale
    LaunchedEffect(readingWidth, readingHeight, readingFontScale, data) {
        val key = stableReplyKey ?: return@LaunchedEffect
        if (lazyListState.isScrollInProgress || isRefreshing || loadedScrollIndex != null ||
            resumePostId != 0L || waitScrollToPostId != 0L) return@LaunchedEffect
        val index = replyIndex(key) ?: return@LaunchedEffect
        lazyListState.scrollToReadingPosition(index, stableReplyOffset)
    }
    fun savedOffsetPx(postId: Long): Int? = savedResumeMark?.takeIf { it.postId == postId }
        ?.offsetDp?.takeIf { it.isFinite() }?.let { (it * resumeDensity).toInt() }
    suspend fun jumpToReply(targetPostId: Long, loadThroughResumeTarget: Boolean = false, retry: Boolean = false, animated: Boolean = false) {
        val index = replyIndex("Post_$targetPostId") ?: replyIndex("LatestPost_$targetPostId")
        if (!retry && index != null && (!loadThroughResumeTarget || !hasPrevious)) {
            lazyListState.scrollToReadingPosition(index, savedOffsetPx(targetPostId).takeIf { loadThroughResumeTarget }, animated)
            if (lazyListState.firstVisibleItemIndex == 0) lazyListState.scrollToItem(1)
        } else {
            animateCommentResume = animated || (retry && animateCommentResume)
            waitScrollToPostId = targetPostId
            viewModel.send(
                ThreadUiIntent.Load(
                    threadId = threadId,
                    page = 0,
                    postId = targetPostId,
                    forumId = forum?.get { id } ?: forumId,
                    seeLz = isSeeLz,
                    sortType = curSortType,
                    loadThroughResumeTarget = loadThroughResumeTarget,
                    resumeFloor = savedResumeMark?.floor ?: 0,
                    resumeAccount = readOwnerUid.takeUnless { context.appPreferences.incognitoMode },
                    forceResumeReload = retry,
                )
            )
        }
    }
    viewModel.onEvent<ThreadUiEvent.LoadSuccess> {
        val requestedResumeId = (resumePostId.takeIf { id -> id > 0 } ?: waitScrollToPostId)
        loadedOffsetPx = if (it.resumeUnavailable) null else savedOffsetPx(requestedResumeId)
        if (it.resumeUnavailable) {
            resumePostId = 0L
            waitScrollToPostId = 0L
            waitLoadSuccessAndScrollToFirstReply = false
            coroutineScope.launch {
                val action = scaffoldState.snackbarHostState.showSnackbar(
                    message = context.getString(if (it.targetIndex >= 0) R.string.thread_resume_nearby else R.string.message_resume_position_unavailable),
                    actionLabel = context.getString(R.string.thread_resume_retry).takeIf { _ -> it.resumeInterrupted },
                    duration = SnackbarDuration.Long,
                )
                if (action == SnackbarResult.ActionPerformed && isReadOwnerActive &&
                    AccountUtil.currentAccount?.uid.orEmpty() == readOwnerUid && !context.appPreferences.incognitoMode
                ) jumpToReply(requestedResumeId, loadThroughResumeTarget = true, retry = true)
            }
            if (it.targetIndex >= 0) loadedScrollIndex = 3 + it.targetIndex
            return@onEvent
        }
        if (resumePostId != 0L || waitScrollToPostId != 0L || postId != 0L) {
            val canScrollToTarget = resumePostId == 0L || AccountUtil.currentAccount?.uid.orEmpty() == readOwnerUid
            resumePostId = 0L
            waitScrollToPostId = 0L
            waitLoadSuccessAndScrollToFirstReply = false
            // Load replaces the list and clears latestPosts: main post, header, previous-page row.
            loadedScrollIndex = if (canScrollToTarget && it.targetIndex >= 0) 3 + it.targetIndex else 1
        } else if (it.page > 1 || waitLoadSuccessAndScrollToFirstReply) {
            waitLoadSuccessAndScrollToFirstReply = false
            loadedScrollIndex = 1
        }
    }
    LaunchedEffect(loadedScrollIndex, isRefreshing, isReadOwnerActive) {
        val index = loadedScrollIndex ?: return@LaunchedEffect
        if (!isReadOwnerActive) {
            loadedScrollIndex = null
            return@LaunchedEffect
        }
        if (isRefreshing) return@LaunchedEffect
        val target = index
        snapshotFlow { lazyListState.layoutInfo.totalItemsCount }.first { it > target }
        try {
            if (AccountUtil.currentAccount?.uid.orEmpty() == readOwnerUid) {
                if (index == 1) {
                    lazyListState.scrollToItem(1)
                } else {
                    lazyListState.scrollToReadingPosition(target, loadedOffsetPx, animated = animateCommentResume)
                    if (lazyListState.firstVisibleItemIndex == 0) lazyListState.scrollToItem(1)
                }
            }
        } finally {
            if (loadedScrollIndex == index) {
                loadedScrollIndex = null
                loadedOffsetPx = null
                animateCommentResume = false
            }
        }
    }
    val resumeAnchorKey by remember(lazyListState) {
        derivedStateOf {
            if (lazyListState.isScrollInProgress) null else lazyListState.commentPosition().returnKey
        }
    }
    val resumeAnchorPost = remember(resumeAnchorKey, data, latestPosts) {
        resumeAnchorKey?.let { key ->
            val postId = key.substringAfter("_").toLongOrNull() ?: return@let null
            if (key.startsWith("Post_")) data.firstOrNull { it.post.get { id } == postId }?.post
            else latestPosts.firstOrNull { it.post.get { id } == postId }?.post
        }
    }
    val resumeAnchorId = resumeAnchorPost?.get { id } ?: 0L
    val resumeAnchorFloor = resumeAnchorPost?.get { floor } ?: 0
    val resumeOffsetDp = if (!lazyListState.isScrollInProgress) {
        val layout = lazyListState.layoutInfo
        layout.visibleItemsInfo.firstOrNull { it.key == resumeAnchorKey }?.let {
            (layout.viewportStartOffset - it.offset) / resumeDensity
        }
    } else null
    val canSaveResume = isReadOwnerActive && !isSeeLz && !isRefreshing &&
        !lazyListState.isScrollInProgress && !waitLoadSuccessAndScrollToFirstReply &&
        resumePostId == 0L && waitScrollToPostId == 0L && loadedScrollIndex == null
    LaunchedEffect(threadId, curSortType, resumeAnchorId, resumeAnchorFloor, resumeOffsetDp, canSaveResume) {
        if (canSaveResume && threadId != 0L && resumeAnchorId > 0L && resumeAnchorFloor >= 2 &&
            AccountUtil.currentAccount?.uid.orEmpty() == readOwnerUid &&
            !App.INSTANCE.appPreferences.incognitoMode
        ) {
            readMarks.put(
                threadId,
                ThreadReadMark(
                    postId = resumeAnchorId,
                    floor = resumeAnchorFloor,
                    offsetDp = resumeOffsetDp,
                    isDesc = curSortType == ThreadSortType.SORT_TYPE_DESC,
                    timestamp = System.currentTimeMillis(),
                ),
            )
        }
    }
    viewModel.onEvent<ThreadUiEvent.AddFavoriteSuccess> {
        scaffoldState.snackbarHostState.showSnackbar(
            context.getString(R.string.message_add_favorite_success, it.floor)
        )
    }
    viewModel.onEvent<ThreadUiEvent.RemoveFavoriteSuccess> {
        scaffoldState.snackbarHostState.showSnackbar(
            context.getString(R.string.message_remove_favorite_success)
        )
    }

    onGlobalEvent<GlobalEvent.ReplySuccess>(
        filter = { it.threadId == threadId }
    ) { event ->
        viewModel.send(
            ThreadUiIntent.LoadMyLatestReply(
                threadId = threadId,
                postId = event.newPostId,
                forumId = curForumId,
                isDesc = curSortType == ThreadSortType.SORT_TYPE_DESC,
                curLatestPostFloor = if (curSortType == ThreadSortType.SORT_TYPE_DESC) {
                    data.firstOrNull()?.post?.get { floor } ?: 1
                } else {
                    data.lastOrNull()?.post?.get { floor } ?: 1
                },
                curPostIds = data.map { it.post.get { id } },
            )
        )
    }

    // 图片查看器「查看楼层」跳转（issue #17）
    onGlobalEvent<GlobalEvent.ScrollToPost>(
        filter = { it.threadId == threadId }
    ) { event ->
        // The opening post has its own list item, outside both reply collections.
        val rootId = firstPost?.get { id }?.takeIf { it > 0L } ?: thread?.get { firstPostId }
        if (event.postId == rootId) {
            commentJump?.cancel()
            lazyListState.scrollToItem(0)
        } else {
            jumpToReply(event.postId)
        }
    }

    val updateCollectMarkDialogState = rememberDialogState()
    var collectPromptHandled by remember { mutableStateOf(false) }
    var readFloorBeforeBack by remember {
        mutableIntStateOf(1)
    }
    ConfirmDialog(
        dialogState = updateCollectMarkDialogState,
        onConfirm = {
            collectPromptHandled = true
            coroutineScope.launch {
                navigator.navigateUp()
                if (lastVisibilityPostId != 0L) {
                    TiebaApi.getInstance()
                        .addStoreFlow(threadId, lastVisibilityPostId)
                        .catch {
                            context.toastShort(
                                R.string.message_update_collect_mark_failed,
                                it.getErrorMessage()
                            )
                        }
                        .collect {
                            context.toastShort(R.string.message_update_collect_mark_success)
                        }
                }
            }
        },
        onCancel = {
            collectPromptHandled = true
            navigator.navigateUp()
        },
        onDismiss = {
            if (!collectPromptHandled) {
                collectPromptHandled = true
                navigator.navigateUp()
            }
        }
    ) {
        Text(text = stringResource(R.string.message_update_collect_mark, readFloorBeforeBack))
    }
    MyBackHandler(
        enabled = isCollected && !bottomSheetState.isVisible && !updateCollectMarkDialogState.show,
        currentScreen = ThreadPageDestination
    ) {
        readFloorBeforeBack = lastVisibilityPost?.get { floor } ?: 0
        if (readFloorBeforeBack != 0) {
            updateCollectMarkDialogState.show()
        } else {
            navigator.navigateUp()
        }
    }

    val confirmDeleteDialogState = rememberDialogState()
    var deletePost by remember { mutableStateOf<ImmutableHolder<Post>?>(null) }
    ConfirmDialog(
        dialogState = confirmDeleteDialogState,
        onConfirm = {
            curForumId ?: return@ConfirmDialog
            if (deletePost == null) {
                val isSelfThread = author?.get { id } == user.get { id }
                viewModel.send(
                    ThreadUiIntent.DeleteThread(
                        forumId = curForumId,
                        forumName = curForumName.orEmpty(),
                        threadId = threadId,
                        deleteMyThread = isSelfThread,
                        tbs = curTbs
                    )
                )
            } else {
                val isSelfPost = deletePost!!.get { author_id } == user.get { id }
                viewModel.send(
                    ThreadUiIntent.DeletePost(
                        forumId = curForumId,
                        forumName = curForumName.orEmpty(),
                        threadId = threadId,
                        postId = deletePost!!.get { id },
                        deleteMyPost = isSelfPost,
                        tbs = curTbs
                    )
                )
            }
        }
    ) {
        Text(
            text = stringResource(
                id = R.string.message_confirm_delete,
                if (deletePost == null) stringResource(id = R.string.this_thread)
                else stringResource(id = R.string.tip_post_floor, deletePost!!.get { floor })
            )
        )
    }

    val jumpToPageDialogState = rememberDialogState()
    PromptDialog(
        keyboardType = androidx.compose.ui.text.input.KeyboardType.Number,
        canConfirm = { value -> value.toIntOrNull()?.let { it in 1..totalPage } == true },
        onConfirm = {
            val pageNumber = it.toIntOrNull()?.takeIf { page -> page in 1..totalPage } ?: return@PromptDialog
            viewModel.send(
                ThreadUiIntent.Load(
                    threadId = threadId,
                    forumId = forum?.get { id } ?: forumId,
                    page = pageNumber,
                    seeLz = isSeeLz,
                    sortType = curSortType
                )
            )
        },
        dialogState = jumpToPageDialogState,
        onValueChange = { newVal, _ -> "^[0-9]*$".toRegex().matches(newVal) },
        title = { Text(text = stringResource(id = R.string.title_jump_page)) },
        content = {
            Text(
                text = stringResource(
                    id = R.string.tip_jump_page,
                    currentPageMax,
                    totalPage
                )
            )
        }
    )

    LaunchedEffect(Unit) {
        if (from == ThreadPageFrom.FROM_STORE && extra is ThreadPageFromStoreExtra && extra.maxPid != postId) {
            val result = scaffoldState.snackbarHostState.showSnackbar(
                context.getString(R.string.message_store_thread_update, extra.maxFloor),
                context.getString(R.string.button_load_new),
                SnackbarDuration.Long
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.send(
                    ThreadUiIntent.Load(
                        threadId,
                        page = 0,
                        postId = extra.maxPid,
                        forumId = forumId,
                        seeLz = seeLz,
                        sortType = sortType
                    )
                )
            }
        }
    }

    // Keep live positions for explicit actions. Persist only settled positions.
    var savedHistory by remember(threadId) { mutableStateOf(false) }
    LaunchedEffect(threadId, threadTitle, author, isReadOwnerActive, lazyListState) {
        if (!isReadOwnerActive || threadTitle.isBlank()) return@LaunchedEffect
        snapshotFlow {
            if (lazyListState.isScrollInProgress) null else lastVisibilityPostId
        }.filterNotNull().distinctUntilChanged().collect { visibleId ->
            if ((!savedHistory || visibleId != 0L) && !context.appPreferences.incognitoMode &&
                AccountUtil.currentAccount?.uid.orEmpty() == readOwnerUid
            ) {
                try {
                    HistoryUtil.saveHistory(
                        History(
                            owner = localDataOwner(readOwnerUid),
                            title = threadTitle,
                            data = threadId.toString(),
                            type = HistoryUtil.TYPE_THREAD,
                            extras = ThreadHistoryInfoBean(
                                isSeeLz = isSeeLz,
                                pid = visibleId.toString(),
                                forumName = forum?.get { name },
                                floor = lastVisibilityPost?.get { floor }?.toString()
                            ).toJson(),
                            avatar = StringUtil.getAvatarUrl(author?.get { portrait }),
                            username = author?.get { nameShow }
                        )
                    )
                    savedHistory = true
                } catch (cancelled: kotlinx.coroutines.CancellationException) {
                    throw cancelled
                } catch (error: Exception) {
                    Log.w("ThreadPage", "Could not save reading history", error)
                }
            }
        }
    }

    val pullRefreshState = rememberPullRefreshState(
        refreshing = isRefreshing,
        onRefresh = {
            viewModel.send(
                ThreadUiIntent.LoadFirstPage(
                    threadId,
                    forumId,
                    isSeeLz,
                    curSortType
                )
            )
        }
    )

    @Composable
    fun PostCard(
        item: ImmutableHolder<Post>,
        contentRenders: ImmutableList<PbContentRender>,
        subPosts: ImmutableList<SubPostItemData>,
        blocked: Boolean,
    ) {
        PostCard(
            postHolder = item,
            contentRenders = contentRenders,
            subPosts = subPosts,
            threadAuthorId = author?.get { id } ?: 0L,
            blocked = blocked,
            canDelete = { it.author_id == user.get { id } },
            immersiveMode = isImmersiveMode,
            isCollected = { it.id == thread?.get { collectMarkPid.toLongOrNull() } },
            onUserClick = {
                navigator.navigate(UserProfilePageDestination(it.id))
            },
            onAgree = {
                val postHasAgreed =
                    item.get { agree?.hasAgree == 1 }
                viewModel.send(
                    ThreadUiIntent.AgreePost(
                        threadId = threadId,
                        postId = item.get { id },
                        agree = !postHasAgreed
                    )
                )
            },
            onReplyClick = {
                navigator.navigate(
                    ReplyPageDestination(
                        forumId = curForumId ?: 0,
                        forumName = forum?.get { name } ?: "",
                        threadId = threadId,
                        postId = it.id,
                        replyUserId = it.author?.id ?: it.author_id,
                        replyUserName = it.author?.nameShow.takeIf { name -> !name.isNullOrEmpty() }
                            ?: it.author?.name,
                        replyUserPortrait = it.author?.portrait,
                    )
                )
            },
            onSubPostReplyClick = { post, subPost ->
                navigator.navigate(
                    ReplyPageDestination(
                        forumId = curForumId ?: 0,
                        forumName = forum?.get { name } ?: "",
                        threadId = threadId,
                        postId = post.id,
                        subPostId = subPost.id,
                        replyUserId = subPost.author?.id ?: subPost.author_id,
                        replyUserName = subPost.author?.nameShow.takeIf { name -> !name.isNullOrEmpty() }
                            ?: subPost.author?.name,
                        replyUserPortrait = subPost.author?.portrait,
                    )
                )
            },
            onOpenSubPosts = {
                if (curForumId != null) {
                    navigator.navigate(
                        SubPostsSheetPageDestination(
                            forumId = curForumId,
                            threadId = threadId,
                            postId = item.get { id },
                            subPostId = it,
                            loadFromSubPost = false
                        )
                    )
                }
            },
            onMenuCopyClick = {
                navigator.navigate(
                    CopyTextDialogPageDestination(it)
                )
            },
            onMenuFavoriteClick = {
                val isPostCollected =
                    it.id == thread?.get { collectMarkPid.toLongOrNull() }
                val fid = forum?.get { id } ?: forumId
                val tbs = anti?.get { tbs }
                if (fid != null) {
                    if (isPostCollected) {
                        viewModel.send(
                            ThreadUiIntent.RemoveFavorite(
                                threadId = threadId,
                                forumId = fid,
                                tbs = tbs
                            )
                        )
                    } else {
                        viewModel.send(
                            ThreadUiIntent.AddFavorite(
                                threadId = threadId,
                                postId = it.id,
                                floor = it.floor
                            )
                        )
                    }
                }
            },
            onMenuDeleteClick = {
                deletePost = it.wrapImmutable()
                confirmDeleteDialogState.show()
            },
        )
    }

    fun LazyListScope.latestPosts(desc: Boolean) {
        if (latestPosts.isNotEmpty()) {
            if (!desc) {
                item("LatestPostsTip") {
                    Container {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            VerticalDivider(modifier = Modifier.weight(1f))
                            Text(
                                text = stringResource(id = R.string.below_is_latest_post),
                                color = ExtendedTheme.colors.textSecondary,
                                style = MaterialTheme.typography.caption,
                            )
                            VerticalDivider(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
            items(
                items = latestPosts,
                key = { (item) -> "LatestPost_${item.get { id }}" }
            ) { (item, blocked, renders, subPosts) ->
                Container {
                    PostCard(
                        item,
                        renders,
                        subPosts,
                        blocked
                    )
                }
            }
            if (desc) {
                item("LatestPostsTip") {
                    Container {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            VerticalDivider(modifier = Modifier.weight(1f))
                            Text(
                                text = stringResource(id = R.string.above_is_latest_post),
                                color = ExtendedTheme.colors.textSecondary,
                                style = MaterialTheme.typography.caption,
                            )
                            VerticalDivider(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }

    val resumeLoadedPages by viewModel.uiState.collectPartialAsState(prop1 = ThreadUiState::resumeLoadedPages, initial = null)
    val threadPalette = androidx.compose.material3.MaterialTheme.colorScheme
    val pageColor = threadPalette.surface
    // Paint through the status inset and the toolbar in a single pass. Scroll reads
    // belong to drawing, so dragging the article doesn't recompose the thread.
    val barColor = ExtendedTheme.colors.topBar
    val headerSurface = when {
        LocalFlowDesign.current == FlowDesign.Glass -> Modifier.background(barColor)
        else -> Modifier.drawBehind {
            val fraction = if (lazyListState.firstVisibleItemIndex > 0) 1f else
                lazyListState.firstVisibleItemScrollOffset / FlowSpacing.toolbar.toPx()
            drawRect(threadPalette.pixelHeader(fraction, barColor))
        }
    }
    // The filters immediately follow FirstPost. They stay pinned through all
    // replies, including reverse flings and jumps to a saved reading position.
    val compactHeader by remember(lazyListState) {
        derivedStateOf {
            val layout = lazyListState.layoutInfo
            layout.visibleItemsInfo.any {
                it.key == "ThreadHeader" && it.offset <= layout.viewportStartOffset
            }
        }
    }
    val toggleThreadMenu: () -> Unit = {
        if (bottomSheetState.isVisible) closeBottomSheet() else openBottomSheet()
    }
    val replyBackdrop = if (glassSamplingStrength() > 0f) rememberLayerBackdrop { drawRect(pageColor); drawContent() } else null
    val motion = rememberThreadMotion(threadId, navBackStackEntry.id, animatedVisibilityScope)
    androidx.compose.runtime.CompositionLocalProvider(LocalNavigator provides navigator, LocalThreadMotion provides motion) {
        MyScaffold(
            modifier = Modifier.threadWindow(motion).background(pageColor),
            backgroundColor = pageColor,
            scaffoldState = scaffoldState,
            topBar = {
                Column(Modifier.fillMaxWidth().then(headerSurface).statusBarsPadding()) {
                    androidx.compose.animation.AnimatedVisibility(
                        visible = !compactHeader,
                        enter = androidx.compose.animation.expandVertically(androidx.compose.animation.core.tween(200)) + androidx.compose.animation.fadeIn(),
                        exit = androidx.compose.animation.shrinkVertically(androidx.compose.animation.core.tween(200)) + androidx.compose.animation.fadeOut()
                    ) {
                        TopBar(
                            forum = forum,
                            onBack = { navigator.navigateUp() },
                            onMenuClick = toggleThreadMenu,
                            onForumClick = {
                                val forumName = forum?.get { name }
                                if (forumName != null) navigator.navigate(
                                    ForumPageDestination(
                                        forumName
                                    )
                                )
                            }
                        )
                    }
                }
            },
            bottomBar = {
                val menuVisible = bottomSheetState.currentValue != ModalBottomSheetValue.Hidden ||
                    bottomSheetState.targetValue != ModalBottomSheetValue.Hidden
                if (!menuVisible) {
                    BottomBar(
                        backdrop = replyBackdrop,
                        onClickReply = {
                            if (AccountUtil.currentAccount == null) context.toastShort(R.string.tip_login_first)
                            else navigator.navigate(
                                ReplyPageDestination(
                                    forumId = curForumId ?: 0L,
                                    forumName = forum?.get { name }.orEmpty(),
                                    threadId = threadId,
                                )
                            )
                        },
                        onJumpToComments = jump@{
                            if (lazyListState.layoutInfo.totalItemsCount <= 1) return@jump
                            val previousJump = commentJump
                            val interruptedJump = previousJump?.isActive == true
                            val goToComments = if (interruptedJump) !jumpingToComments
                            else lazyListState.commentPosition().inMainPost
                            previousJump?.cancel()
                            jumpingToComments = goToComments
                            commentJump = coroutineScope.launch {
                                if (goToComments) {
                                    val returnPosition = commentReturnPosition
                                    val targetIndex = returnPosition?.first?.let(::replyIndex)
                                    val savedPostId = commentResumePostId
                                    if (returnPosition != null && targetIndex != null) {
                                        lazyListState.animateCommentJump(
                                            targetIndex,
                                            scrollOffset = -returnPosition.second,
                                        )
                                        if (lazyListState.firstVisibleItemIndex == 0) lazyListState.scrollToItem(1)
                                    } else if (!isRefreshing && savedPostId > 0L && curSortType == sortType &&
                                        !isSeeLz && AccountUtil.currentAccount?.uid.orEmpty() == readOwnerUid &&
                                        !context.appPreferences.incognitoMode
                                    ) {
                                        jumpToReply(savedPostId, loadThroughResumeTarget = true, animated = true)
                                    } else {
                                        lazyListState.animateScrollToItem(1)
                                    }
                                    commentResumePostId = 0L
                                } else {
                                    commentResumePostId = 0L
                                    if (!interruptedJump || commentReturnPosition == null) {
                                        val layout = lazyListState.layoutInfo
                                        val header = layout.visibleItemsInfo.firstOrNull { it.key == "ThreadHeader" }
                                        val visibleTop = maxOf(
                                            layout.viewportStartOffset,
                                            header?.let { it.offset + it.size } ?: layout.viewportStartOffset,
                                        )
                                        val reply = layout.visibleItemsInfo.firstOrNull { item ->
                                            val key = item.key as? String
                                            item.size > 0 && item.offset + item.size > visibleTop &&
                                                (key?.startsWith("Post_") == true ||
                                                    key?.startsWith("LatestPost_") == true)
                                        }
                                        commentReturnPosition = reply?.let {
                                            (it.key as String) to (it.offset - layout.viewportStartOffset)
                                        }
                                    }
                                    lazyListState.animateCommentJump(0)
                                }
                            }
                        },
                        onAgree = {
                            val firstPostId =
                                thread?.get { firstPostId }.takeIf { it != 0L }
                                    ?: firstPost?.get { id }
                                    ?: 0L
                            if (firstPostId != 0L) {
                                viewModel.send(
                                    ThreadUiIntent.AgreeThread(
                                        threadId,
                                        firstPostId,
                                        !hasThreadAgreed
                                    )
                                )
                            }
                        },
                        onCollect = {
                            if (isCollected) {
                                val fid = forum?.get { id } ?: forumId
                                val tbs = anti?.get { tbs }
                                if (fid != null) {
                                    viewModel.send(
                                        ThreadUiIntent.RemoveFavorite(threadId, fid, tbs)
                                    )
                                }
                            } else {
                                val readItem = lastVisibilityPost
                                if (readItem != null) {
                                    viewModel.send(
                                        ThreadUiIntent.AddFavorite(
                                            threadId,
                                            readItem.get { id },
                                            readItem.get { floor }
                                        )
                                    )
                                }
                            }
                        },
                        hasAgreed = hasThreadAgreed,
                        agreeNum = threadAgreeNum,
                        isCollected = isCollected,
                        commentNum = (thread?.get { replyNum } ?: 0).toLong(),
                    )
                }
            },
        ) { paddingValues ->
            Box(modifier = Modifier.fillMaxSize()) {
            ModalBottomSheetLayout(
                sheetState = bottomSheetState,
                sheetShape = threadSheet.shape,
                scrimColor = threadSheet.scrim,
                sheetElevation = 0.dp,
                sheetBackgroundColor = threadSheet.surface,
                sheetContent = {
                    ThreadMenu(
                        onDismiss = { closeBottomSheet() },
                        isSeeLz = isSeeLz,
                        isCollected = isCollected,
                        hasAgreed = hasThreadAgreed,
                        onFontSizeClick = {
                            showFontScaleDialog = true
                            closeBottomSheet()
                        },
                        onPrivacyClick = {
                            showPrivacyDialog = true
                            closeBottomSheet()
                        },
                        isImmersiveMode = isImmersiveMode,
                        isDesc = curSortType == ThreadSortType.SORT_TYPE_DESC,
                        canDelete = { author?.get { id } == user.get { id } },
                        onAgreeClick = {
                            if (!bottomSheetState.isVisible) return@ThreadMenu
                            val firstPostId =
                                thread?.get { firstPostId }.takeIf { it != 0L }
                                    ?: firstPost?.get { id }
                                    ?: 0L
                            if (firstPostId != 0L) {
                                viewModel.send(
                                    ThreadUiIntent.AgreeThread(
                                        threadId,
                                        firstPostId,
                                        !hasThreadAgreed
                                    )
                                )
                            }
                            closeBottomSheet()
                        },
                        onSeeLzClick = {
                            if (!bottomSheetState.isVisible) return@ThreadMenu
                            viewModel.send(
                                ThreadUiIntent.LoadFirstPage(
                                    threadId,
                                    forumId,
                                    !isSeeLz,
                                    curSortType
                                )
                            )
                            closeBottomSheet()
                        },
                        onCollectClick = {
                            if (!bottomSheetState.isVisible) return@ThreadMenu
                            if (isCollected) {
                                val fid = forum?.get { id } ?: forumId
                                val tbs = anti?.get { tbs }
                                if (fid != null) {
                                    viewModel.send(
                                        ThreadUiIntent.RemoveFavorite(
                                            threadId,
                                            fid,
                                            tbs
                                        )
                                    )
                                }
                            } else {
                                val readItem = lastVisibilityPost
                                if (readItem != null) {
                                    viewModel.send(
                                        ThreadUiIntent.AddFavorite(
                                            threadId,
                                            readItem.get { id },
                                            readItem.get { floor }
                                        )
                                    )
                                }
                            }
                            closeBottomSheet()
                        },
                        onImmersiveModeClick = {
                            if (!bottomSheetState.isVisible) return@ThreadMenu
                            if (!isImmersiveMode && !isSeeLz) {
                                viewModel.send(
                                    ThreadUiIntent.LoadFirstPage(
                                        threadId,
                                        forumId,
                                        true,
                                        curSortType
                                    )
                                )
                            }
                            viewModel.send(ThreadUiIntent.ToggleImmersiveMode(!isImmersiveMode))
                            closeBottomSheet()
                        },
                        onDescClick = {
                            if (!bottomSheetState.isVisible) return@ThreadMenu
                            viewModel.send(
                                ThreadUiIntent.LoadFirstPage(
                                    threadId,
                                    forumId,
                                    isSeeLz,
                                    if (curSortType != ThreadSortType.SORT_TYPE_DESC) ThreadSortType.SORT_TYPE_DESC else ThreadSortType.SORT_TYPE_DEFAULT
                                )
                            )
                            closeBottomSheet()
                        },
                        onJumpPageClick = {
                            closeBottomSheet()
                            jumpToPageDialogState.show()
                        },
                        onShareClick = {
                            closeBottomSheet()
                            TiebaUtil.shareText(
                                context,
                                "https://tieba.baidu.com/p/$threadId",
                                threadTitle
                            )
                        },
                        onSavePicturesClick = {
                            val posts = data + latestPosts
                            val pictures = firstPostContentRenders + posts.flatMap { post ->
                                post.contentRenders + post.subPosts.flatMap { reply ->
                                    reply.subPost.get { content.renders }
                                }
                            }
                            ImageUtil.downloadAll(context, pictures.filterIsInstance<PicContentRender>().map { it.originUrl.ifBlank { it.picUrl } })
                            closeBottomSheet()
                        },
                        onCopyLinkClick = {
                            closeBottomSheet()
                            TiebaUtil.copyText(
                                context,
                                "https://tieba.baidu.com/p/$threadId?see_lz=${isSeeLz.booleanToString()}"
                            )
                        },
                        onReportClick = {
                            closeBottomSheet()
                            val firstPostId =
                                thread?.get { firstPostId }.takeIf { it != 0L }
                                    ?: firstPost?.get { id }
                                    ?: 0L
                            coroutineScope.launch {
                                TiebaUtil.reportPost(
                                    context,
                                    navigator,
                                    firstPostId.toString()
                                )
                            }
                        },
                        onDeleteClick = {
                            closeBottomSheet()
                            deletePost = null
                            confirmDeleteDialogState.show()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 1.dp)
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    )
                },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = paddingValues.calculateTopPadding())
                    .clipToBounds()
            ) {
                StateScreen(
                    modifier = Modifier.fillMaxSize().then(if (replyBackdrop != null) Modifier.layerBackdrop(replyBackdrop) else Modifier).padding(bottom = if (isEmpty) paddingValues.calculateBottomPadding() else 0.dp),
                    isEmpty = isEmpty,
                    isError = isError,
                    // Restoring a reading mark runs before Load.Start. No response yet is not an empty thread.
                    isLoading = isRefreshing || (thread == null && !isError),
                    loadingScreen = {
                        val pages = resumeLoadedPages
                        if (pages == null) ThreadPageSkeleton(
                            Modifier.fillMaxSize(),
                            preview = ThreadPhotoPreviews[threadId]?.takeUnless { context.appPreferences.hideMedia },
                            source = threadInfo?.takeIf { it.id == threadId },
                        ) else Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(context.getString(R.string.thread_resume_progress, pages))
                                PlatformInlineAction(onClick = {
                                    resumePostId = 0L
                                    waitScrollToPostId = 0L
                                    loadedScrollIndex = null
                                    savedResumeMark = null
                                    viewModel.send(ThreadUiIntent.Load(threadId, page = 0, forumId = forumId,
                                        seeLz = isSeeLz, sortType = curSortType))
                                }) { Text(context.getString(R.string.thread_resume_from_start)) }
                            }
                        }
                    },
                    errorScreen = {
                        error?.let {
                            val (e) = it
                            ErrorScreen(error = e)
                        }
                    },
                    onReload = {
                        viewModel.send(
                            ThreadUiIntent.Load(
                                threadId,
                                page = 0,
                                postId = resumePostId.takeIf { it > 0 } ?: waitScrollToPostId.takeIf { it > 0 } ?: postId,
                                forumId = forumId,
                                seeLz = isSeeLz,
                                sortType = curSortType,
                                loadThroughResumeTarget = resumePostId > 0 || (waitScrollToPostId > 0 && savedResumeMark?.postId == waitScrollToPostId),
                                resumeFloor = savedResumeMark?.floor ?: 0,
                                resumeAccount = readOwnerUid.takeUnless { context.appPreferences.incognitoMode },
                                forceResumeReload = true,
                            )
                        )
                    }
                ) {
                FlowRefreshBox(pullRefreshState, isRefreshing,
                    modifier = Modifier.fillMaxSize()
                        .clipToBounds()
                        .pullRefresh(state = pullRefreshState, enabled = enablePullRefresh)
                ) {
                    LoadMoreLayout(
                        isLoading = isLoadingMore,
                        onLoadMore = {
                            if (isRefreshing) return@LoadMoreLayout
                            if (hasMore) {
                                viewModel.send(
                                    ThreadUiIntent.LoadMore(
                                        threadId = threadId,
                                        page = if (curSortType == ThreadSortType.SORT_TYPE_DESC) totalPage - currentPageMax
                                        else currentPageMax + 1,
                                        forumId = forumId,
                                        postId = nextPagePostId,
                                        seeLz = isSeeLz,
                                        sortType = curSortType,
                                        postIds = data.map { it.post.get { id } }
                                    )
                                )
                            } else if (data.isNotEmpty() && curSortType != ThreadSortType.SORT_TYPE_DESC) {
                                viewModel.send(
                                    ThreadUiIntent.LoadLatestPosts(
                                        threadId = threadId,
                                        curLatestPostId = data.last().post.get { id },
                                        forumId = curForumId,
                                        seeLz = isSeeLz,
                                        sortType = curSortType
                                    )
                                )
                            }
                        },
                        loadEnd = loadMoreEnd,
                        indicator = { isLoading, loadMoreEnd, willLoad ->
                            ThreadLoadMoreIndicator(
                                isLoading,
                                loadMoreEnd,
                                willLoad,
                                hasMore
                            )
                        },
                        lazyListState = lazyListState,
                        isEmpty = data.isEmpty(),
                        preloadCount = loadMorePreloadCount,
                        indicatorBottomInset = paddingValues.calculateBottomPadding() + 8.dp,
                    ) {
                        MyLazyColumn(
                            state = lazyListState,
                            contentPadding = PaddingValues(bottom = paddingValues.calculateBottomPadding()),
                            userScrollEnabled = loadedScrollIndex == null &&
                                !(isRefreshing && (resumePostId != 0L || waitScrollToPostId != 0L)),
                            modifier = Modifier.fillMaxWidth()
                                .wrapContentWidth(Alignment.CenterHorizontally)
                                .widthIn(max = 1040.dp)
                                .fillMaxWidth()
                                .nestedScroll(previousRepliesScroll)
                        ) {
                            item(key = "FirstPost") {
                                if (firstPost != null) {
                                    Container {
                                        Column {
                                            PostCard(
                                                postHolder = firstPost!!,
                                                sharedId = threadId,
                                                contentRenders = firstPostContentRenders,
                                                canDelete = { it.author_id == user.get { id } },
                                                immersiveMode = isImmersiveMode,
                                                isCollected = {
                                                    it.id == thread?.get { collectMarkPid }
                                                        ?.toLongOrNull()
                                                },
                                                showSubPosts = false,
                                                onUserClick = {
                                                    navigator.navigate(
                                                        UserProfilePageDestination(
                                                            it.id
                                                        )
                                                    )
                                                },
                                                onReplyClick = {
                                                    navigator.navigate(
                                                        ReplyPageDestination(
                                                            forumId = curForumId ?: 0,
                                                            forumName = forum?.get { name }
                                                                .orEmpty(),
                                                            threadId = threadId,
                                                        )
                                                    )
                                                },
                                                onMenuCopyClick = {
                                                    navigator.navigate(
                                                        CopyTextDialogPageDestination(it)
                                                    )
                                                },
                                                onMenuFavoriteClick = {
                                                    viewModel.send(
                                                        ThreadUiIntent.AddFavorite(
                                                            threadId,
                                                            it.id,
                                                            it.floor
                                                        )
                                                    )
                                                },
                                            ) {
                                                deletePost = null
                                                confirmDeleteDialogState.show()
                                            }

                                            thread?.getNullableImmutable { origin_thread_info }
                                                .takeIf { thread?.get { is_share_thread } == 1 }
                                                ?.let {
                                                    OriginThreadCard(
                                                        originThreadInfo = it,
                                                        modifier = Modifier
                                                            .padding(horizontal = 16.dp)
                                                            .padding(bottom = 16.dp)
                                                            .clip(com.huanchengfly.tieba.post.ui.theme.flow.FlowShapes.control)
                                                            .background(ExtendedTheme.colors.floorCard)
                                                            .debounceClickable(onClick = {
                                                                navigator.navigate(
                                                                    ThreadPageDestination(
                                                                        threadId = it.get { tid.toLong() },
                                                                        forumId = it.get { fid },
                                                                    )
                                                                )
                                                            })
                                                            .padding(16.dp)
                                                    )
                                                }

                                            if (thread?.get { poll_info } != null) {
                                                ThreadPoll(threadId.toString(),
                                                    thread?.get { poll_info }!!,
                                                    {selectedIds ->
                                                        viewModel.send(
                                                            ThreadUiIntent.PollThread(
                                                                curForumId,
                                                                threadId,
                                                                selectedIds.joinToString(separator = ",")
                                                            )
                                                        )
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            stickyHeader(key = "ThreadHeader") {
                                Box(Modifier.fillMaxWidth().then(if (compactHeader) headerSurface else Modifier.background(pageColor))) {
                                    Container {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = androidx.compose.animation.core.animateDpAsState(
                                                    targetValue = if (compactHeader) 0.dp else FlowSpacing.replyFilterGutter,
                                                    animationSpec = androidx.compose.animation.core.tween(200),
                                                    label = "thread filter gutter"
                                                ).value),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            androidx.compose.animation.AnimatedVisibility(compactHeader) {
                                                BackNavigationIcon({ navigator.navigateUp() })
                                            }
                                            Box(Modifier.weight(1f)) {
                                                ThreadReplyFilters(
                                                    count = (thread?.get { replyNum } ?: 1).minus(1).coerceAtLeast(0).toString(),
                                                    onlyAuthor = isSeeLz,
                                                    sortType = curSortType,
                                                    onFilter = { onlyAuthor, sort ->
                                                        viewModel.send(
                                                            ThreadUiIntent.LoadFirstPage(
                                                                threadId = threadId,
                                                                forumId = forumId,
                                                                seeLz = onlyAuthor,
                                                                sortType = sort,
                                                            )
                                                        )
                                                    },
                                                )
                                            }
                                            androidx.compose.animation.AnimatedVisibility(compactHeader) {
                                                androidx.compose.material3.IconButton(onClick = toggleThreadMenu) {
                                                    Icon(threadMenuIcon(), stringResource(R.string.btn_more), tint = ExtendedTheme.colors.onTopBar)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            if (curSortType == ThreadSortType.SORT_TYPE_DESC) {
                                latestPosts(true)
                            }
                            item(key = "PreviousReplies") {
                                if (hasPrevious && (isLoadingPrevious || loadPreviousFailed)) {
                                    Container {
                                        Box(
                                            modifier = Modifier.fillMaxWidth().padding(8.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            if (isLoadingPrevious) {
                                                PlatformLoading(Modifier.size(20.dp), strokeWidth = 2.dp)
                                            } else {
                                                PlatformInlineAction(onClick = ::loadPreviousReplies) {
                                                    Text(stringResource(R.string.retry_previous_replies))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            if (isRefreshing && data.isEmpty()) {
                                // 主贴已渲染但回复未达的中间态:回复区放楼层骨架,不留空白
                                item(key = "FloorSkeletons") {
                                    Container {
                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            repeat(3) {
                                                PostSkeletonCard()
                                            }
                                        }
                                    }
                                }
                            }
                            if (!isRefreshing && data.isEmpty()) {
                                item(key = "EmptyTip") {
                                    Container {
                                        EmptyState(
                                            title = stringResource(id = R.string.title_empty),
                                            illustration = EmptyIllustration.Box,
                                            actions = {
                                                if (canReload) {
                                                    Button(onClick = { reload() }) {
                                                        Text(text = stringResource(id = R.string.btn_refresh))
                                                    }
                                                }
                                            },
                                            modifier = Modifier.fillMaxSize(),
                                            scrollable = false
                                        )
                                    }
                                }
                            } else {
                                items(
                                    items = data,
                                    key = { (item) -> "Post_${item.get { id }}" }
                                ) { (item, blocked, renders, subPosts) ->
                                    Container {
                                        PostCard(
                                            item,
                                            renders,
                                            subPosts,
                                            blocked
                                        )
                                    }
                                }
                            }
                            if (curSortType != ThreadSortType.SORT_TYPE_DESC) {
                                latestPosts(false)
                            }
                        }
                    }

                }
                }
            }
            }
        }
    }
}

private data class CommentPosition(val inMainPost: Boolean, val returnKey: String?)

private fun LazyListState.commentPosition(): CommentPosition {
    val layout = layoutInfo
    val readingLine = layout.viewportStartOffset + (layout.viewportSize.height * 0.3f).toInt()
    val visibleReplies = layout.visibleItemsInfo.filter { item ->
        val key = item.key as? String ?: return@filter false
        key.startsWith("Post_") || key.startsWith("LatestPost_")
    }
    val atReadingLine = visibleReplies.firstOrNull {
        readingLine in it.offset until (it.offset + it.size)
    }
    val inMainPost = firstVisibleItemIndex == 0 &&
        (firstVisibleItemScrollOffset == 0 || atReadingLine == null)
    val returnKey = if (inMainPost) null else (atReadingLine ?: visibleReplies.firstOrNull())?.key as? String
    return CommentPosition(inMainPost, returnKey)
}

@Composable
private fun threadMenuIcon() =
    if (LocalFlowDesign.current == FlowDesign.Glass) Icons.Rounded.MoreHoriz else Icons.Rounded.MoreVert

@Composable
private fun TopBar(
    forum: ImmutableHolder<SimpleForum>?,
    onBack: () -> Unit,
    onForumClick: () -> Unit,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TitleCentredToolbar(
        centerPixelTitle = true,
        insets = false,
        containerColor = Color.Transparent,
        title = {
            forum?.let {
                if (forum.get { name }.isNotBlank()) {
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 8.dp)
                            .clip(androidx.compose.foundation.shape.CircleShape)
                            .then(if (LocalFlowDesign.current == FlowDesign.Pixel) {
                                Modifier.background(androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainer)
                            } else Modifier)
                            .debounceClickable(onClick = onForumClick)
                            .padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Avatar(
                            data = forum.get { avatar },
                            contentDescription = it.get { name },
                            modifier = Modifier
                                .size(24.dp)
                        )

                        Text(
                            text = stringResource(id = R.string.title_forum, it.get { name }),
                            style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                            color = if (LocalFlowDesign.current == FlowDesign.Pixel)
                                androidx.compose.material3.MaterialTheme.colorScheme.onSurface
                            else ExtendedTheme.colors.onTopBar,
                            modifier = Modifier.padding(horizontal = 8.dp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        },
        navigationIcon = {
            BackNavigationIcon(onBack)
        },
        actions = {
            ActionItem(
                icon = threadMenuIcon(),
                contentDescription = stringResource(id = R.string.btn_more),
                onClick = onMenuClick
            )
        },
        modifier = modifier
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ThreadReplyFilters(count: String, onlyAuthor: Boolean, sortType: Int, onFilter: (Boolean, Int) -> Unit) {
    if (LocalFlowDesign.current == FlowDesign.Glass) {
        GlassThreadFilters(count, onlyAuthor, sortType, onFilter)
        return
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FlowSegmentedPill(
            modifier = Modifier.weight(1.48f, fill = false).widthIn(max = 192.dp).fillMaxWidth(),
            verticalInset = FlowSpacing.replyFilterInset,
            first = FlowSegment(stringResource(R.string.title_thread_header, count)),
            second = FlowSegment(stringResource(R.string.title_see_lz)),
            selectedIndex = if (onlyAuthor) 1 else 0,
            onSelect = { if ((it == 1) != onlyAuthor) onFilter(it == 1, sortType) },
        )
        Spacer(
            Modifier.padding(horizontal = FlowSpacing.small)
                .width(1.dp)
                .height(FlowSpacing.replyFilterDividerHeight)
                .background(androidx.compose.material3.MaterialTheme.colorScheme.outlineVariant)
        )
        FlowSegmentedPill(
            modifier = Modifier.weight(1f, fill = false).widthIn(max = 128.dp).fillMaxWidth(),
            verticalInset = FlowSpacing.replyFilterInset,
            first = FlowSegment(stringResource(R.string.title_asc)),
            second = FlowSegment(stringResource(R.string.title_desc)),
            selectedIndex = sortType,
            onSelect = { if (it != sortType) onFilter(onlyAuthor, it) },
        )
    }
}

@Composable
private fun BottomBar(
    backdrop: Backdrop?,
    onClickReply: () -> Unit,
    onJumpToComments: () -> Unit,
    onAgree: () -> Unit,
    onCollect: () -> Unit,
    modifier: Modifier = Modifier,
    hasAgreed: Boolean = false,
    agreeNum: Long = 0L,
    isCollected: Boolean = false,
    commentNum: Long = 0,
) {
    if (LocalFlowDesign.current == FlowDesign.Glass) {
        GlassThreadBar(backdrop, modifier, onClickReply, onJumpToComments, onAgree, onCollect,
            hasAgreed, agreeNum, isCollected, commentNum)
        return
    }
    val colors = androidx.compose.material3.MaterialTheme.colorScheme
    val replyAction = colors.pixelReplyAction
    androidx.compose.material3.Surface(
        modifier = modifier.fillMaxWidth(),
        color = colors.pixelBarSurface,
        contentColor = colors.onSurfaceVariant,
    ) {
        Row(
            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars).padding(
                start = FlowSpacing.replyGutter,
                top = 0.dp,
                end = FlowSpacing.replyGutter,
                bottom = 0.dp,
            ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val haptics = LocalHapticFeedback.current
            androidx.compose.material3.Button(
                onClick = onClickReply,
                modifier = Modifier.weight(1f).heightIn(min = 40.dp),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = replyAction.background,
                    contentColor = replyAction.foreground,
                ),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                shape = com.huanchengfly.tieba.post.ui.theme.flow.FlowShapes.pill,
            ) {
                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp), tint = replyAction.foreground)
                Spacer(Modifier.width(3.dp))
                androidx.compose.material3.Text(
                    stringResource(R.string.tip_reply_thread),
                    style = androidx.compose.material3.MaterialTheme.typography.labelMedium,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )
            }
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(FlowSpacing.small),
            ) {
                ThreadCountAction(
                    modifier = Modifier.weight(1f),
                    count = agreeNum,
                    color = if (hasAgreed) colors.primary else colors.onSurfaceVariant,
                    onClick = {
                        haptics.performHapticFeedback(if (hasAgreed) HapticFeedbackType.TextHandleMove else HapticFeedbackType.LongPress)
                        onAgree()
                    },
                ) {
                    AgreeHeart(hasAgree = hasAgreed, tint = if (hasAgreed) colors.primary else colors.onSurfaceVariant, iconSize = 22.dp)
                }
                ThreadCountAction(count = commentNum, color = colors.onSurfaceVariant, onClick = onJumpToComments, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Comment,
                        contentDescription = stringResource(R.string.title_reply),
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.size(22.dp),
                    )
                }
                androidx.compose.material3.IconButton(
                    onClick = onCollect,
                    modifier = Modifier.weight(1f).heightIn(min = FlowSpacing.touch),
                ) {
                    Icon(
                        imageVector = if (isCollected) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                        contentDescription = stringResource(if (isCollected) R.string.title_collected else R.string.title_collect_on),
                        tint = if (isCollected) colors.primary else colors.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun ThreadCountAction(count: Long, color: Color, onClick: () -> Unit, modifier: Modifier = Modifier, icon: @Composable () -> Unit) {
    androidx.compose.material3.TextButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = FlowSpacing.touch),
        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            icon()
            androidx.compose.material3.Text(
                count.getShortNumString(),
                color = color,
                style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun PostCard(
    postHolder: ImmutableHolder<Post>,
    contentRenders: ImmutableList<PbContentRender>,
    subPosts: ImmutableList<SubPostItemData> = persistentListOf(),
    threadAuthorId: Long = 0L,
    blocked: Boolean = false,
    canDelete: (Post) -> Boolean = { false },
    immersiveMode: Boolean = false,
    isCollected: (Post) -> Boolean = { false },
    showSubPosts: Boolean = true,
    onUserClick: (User) -> Unit = {},
    onAgree: () -> Unit = {},
    onReplyClick: (Post) -> Unit = {},
    onSubPostReplyClick: ((Post, SubPostList) -> Unit)? = null,
    onOpenSubPosts: (subPostId: Long) -> Unit = {},
    onMenuCopyClick: ((String) -> Unit)? = null,
    onMenuFavoriteClick: ((Post) -> Unit)? = null,
    sharedId: Long = 0L,
    onMenuDeleteClick: ((Post) -> Unit)? = null,
) {
    val context = LocalContext.current
    val navigator = LocalNavigator.current
    val account = LocalAccount.current
    val coroutineScope = rememberCoroutineScope()
    val post = remember(postHolder) { postHolder.get() }
    val glassReply = post.floor > 1 && LocalFlowDesign.current == FlowDesign.Glass
    val author = postHolder.get { author!! }
    val showTitle = remember(postHolder) {
        post.title.isNotBlank() && post.floor <= 1 && post.is_ntitle != 1
    }
    val hasAgreed = remember(postHolder) {
        post.agree?.hasAgree == 1
    }
    val agreeNum = remember(postHolder) {
        post.agree?.diffAgreeNum ?: 0L
    }
    val menuState = rememberMenuState()
    BlockableContent(
        blocked = blocked,
        blockedTip = {
            BlockTip {
                Text(
                    text = stringResource(id = R.string.tip_blocked_post, postHolder.get { floor }),
                )
            }
        },
        hideBlockedContent = context.appPreferences.hideBlockedContent || immersiveMode,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = if (post.floor <= 1) FlowSpacing.gutter else 0.dp,
                vertical = if (post.floor <= 1) FlowSpacing.medium else 0.dp)
    ) {
        LongClickMenu(
            modifier = Modifier.fillMaxWidth(),
            menuState = menuState,
            indication = null,
            onClick = {
                onReplyClick(post)
            }.takeIf { !context.appPreferences.hideReply && account != null },
            menuContent = {
                if (onMenuCopyClick != null) {
                    PlatformMenuItem(
                        onClick = {
                            val copyText =
                                if (post.floor == 1) post.title + "\n" + post.content.plainText else post.content.plainText
                            onMenuCopyClick(copyText)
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
                                onReplyClick(post)
                                menuState.expanded = false
                            }
                        ) {
                            MenuLabel(R.string.btn_reply)
                        }
                    }
                    PlatformMenuItem(
                        onClick = {
                            coroutineScope.launch {
                                TiebaUtil.reportPost(context, navigator, post.id.toString())
                            }
                            menuState.expanded = false
                        }
                    ) {
                        MenuLabel(R.string.title_report)
                    }
                    if (onMenuFavoriteClick != null) {
                        PlatformMenuItem(
                            onClick = {
                                onMenuFavoriteClick(post)
                                menuState.expanded = false
                            }
                        ) {
                            if (isCollected(post)) {
                                MenuLabel(R.string.title_collect_on)
                            } else {
                                Text(text = stringResource(id = R.string.title_collect_floor))
                            }
                        }
                    }
                    if ((canDelete(post) || threadAuthorId == account.uid.toLong()) && onMenuDeleteClick != null) {
                        PlatformMenuItem(
                            onClick = {
                                onMenuDeleteClick(post)
                                menuState.expanded = false
                            }
                        ) {
                            MenuLabel(R.string.title_delete)
                        }
                    }
                }
            }
        ) {
            ReplyFrame(
                readingSurface = post.floor <= 1,
                immersive = immersiveMode,
                portrait = {
                    Avatar(data = StringUtil.getAvatarUrl(author.portrait), size = if (glassReply) 34.dp else FlowSpacing.replyAvatar,
                        contentDescription = stringResource(R.string.user_portrait))
                },
                name = {
                    UserNameText(
                        userName = StringUtil.getUsernameAnnotatedString(LocalContext.current, author.name, author.nameShow),
                        userLevel = author.level_id, isLz = author.id == threadAuthorId, bawuType = author.bawuType
                    )
                },
                metadata = if (post.floor > 1 && !immersiveMode) getDescText(post.time.toLong(), post.floor, author.ip_address) else "",
                onProfile = { onUserClick(author) },
                reaction = { PostAgreeBtn(hasAgreed, agreeNum, onAgree) },
                header = {

                    val titleIndent = remember(post.title) {
                        if (post.title.firstOrNull()?.let { it in HangingPunctuation } == true) {
                            TextIndent(firstLine = (-0.5).em)
                        } else {
                            TextIndent.None
                        }
                    }
                    if (showTitle) {
                        Text(
                            text = post.title,
                            style = MaterialTheme.typography.subtitle1.copy(
                                textIndent = titleIndent
                            ),
                            fontSize = FlowPostType.title,
                            lineHeight = FlowPostType.title * 1.35f,
                            fontWeight = FontWeight.SemiBold,
                            color = ExtendedTheme.colors.text,
                            modifier = Modifier.padding(bottom = 12.dp)
                                .then(if (sharedId > 0L) Modifier.threadDetailPart(ThreadPart.Title) else Modifier),
                        )
                    }
                    if (!immersiveMode) {
                        UserHeader(
                            avatar = {
                                Avatar(
                                    data = StringUtil.getAvatarUrl(author.portrait),
                                    size = FlowSpacing.postAvatar,
                                    contentDescription = stringResource(id = R.string.user_portrait)
                                )
                            },
                            name = {
                                UserNameText(
                                    userName = StringUtil.getUsernameAnnotatedString(
                                        LocalContext.current,
                                        author.name,
                                        author.nameShow
                                    ),
                                    userLevel = author.level_id,
                                    isLz = author.id == threadAuthorId,
                                    bawuType = author.bawuType,
                                )
                            },
                            avatarSpacing = 10.dp,
                            desc = {
                                Text(
                                    text = getDescText(
                                        post.time.toLong(),
                                        post.floor,
                                        author.ip_address
                                    ),
                                    maxLines = 1,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                )
                            },
                            onClick = {
                                onUserClick(author)
                            }
                        ) {}
                    }
                },
                content = {
                    // 排版只作用于帖子详情的主楼（floor <= 1），信息流卡片与评论区完全不受影响。
                    // BoxWithConstraints：按容器真实宽度动态算字号，让每行稳定排下约 19 个汉字。
                    BoxWithConstraints {
                    val bodyColor = ExtendedTheme.colors.text
                    // 除以 fontScale：抵消系统字体缩放，避免用户调大字体后每行字数变少
                    val fontScale = LocalDensity.current.fontScale.coerceAtLeast(0.1f)
                    val bodyFontSize = (maxWidth.value / CharsPerLine / fontScale)
                        .coerceIn(13.5f, 16f)
                        .sp
                    val bodyLineHeight = bodyFontSize * LineHeightRatio
                    // 标题以全角左括号/引号开头时做悬挂标点：标点向左探出半字，
                    // 让第一个汉字与下方正文严格左对齐
                    val bodyRenders = remember(contentRenders, post.floor, bodyColor, bodyFontSize, glassReply) {
                        if (post.floor <= 1) {
                            contentRenders.flatMap { render ->
                                if (render is TextContentRender) {
                                    render.text.splitIntoParagraphs().map { paragraph ->
                                        render.copy(
                                            text = paragraph,
                                            fontSize = bodyFontSize,
                                            lineHeight = bodyLineHeight,
                                            lineSpacing = 0.sp,
                                            letterSpacing = 0.sp,
                                            color = bodyColor,
                                            tightLineHeight = true
                                        )
                                    }
                                } else listOf(render)
                            }
                        } else contentRenders.map { render ->
                            if (render is TextContentRender) render.copy(fontSize = if (glassReply) 16.sp else 15.sp, lineHeight = if (glassReply) 24.sp else 22.sp, color = bodyColor)
                            else render
                        }
                    }
                    Column(
                        // 段间距 12dp：每段是独立块，不是用 \n 硬换行
                        verticalArrangement = Arrangement.spacedBy(if (glassReply) 10.dp else 12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (isCollected(post)) {
                            Chip(
                                text = stringResource(id = R.string.title_collected_floor),
                                invertColor = true,
                                prefixIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            )
                        }

                        // Only fold a single text block. Mixed media and nested replies stay in order.
                        val longReply = (bodyRenders.singleOrNull() as? TextContentRender)
                            ?.takeIf { post.floor > 1 && !immersiveMode && it.text.length > 480 }
                        var expanded by rememberSaveable(post.id) { mutableStateOf(false) }
                        val visibleRenders = if (longReply != null && !expanded) {
                            val end = longReply.text.text.offsetByCodePoints(
                                0, minOf(360, longReply.text.text.codePointCount(0, longReply.text.length))
                            )
                            listOf(longReply.copy(text = longReply.text.subSequence(0, end)))
                        } else bodyRenders
                        var waterfallImages: MutableList<PicContentRender>? = null

                        val firstPhoto = visibleRenders.firstOrNull { it is PicContentRender }
                        @Composable
                        fun renderPhotos(images: List<PicContentRender>) {
                            val first = images.firstOrNull() === firstPhoto && sharedId > 0L
                            PicWaterfallContentRender(
                                images,
                                firstImageModifier = if (first) Modifier.threadDetailPart(ThreadPart.Photo) else Modifier,
                                firstImageRatio = if (first) ThreadPhotoPreviews[sharedId]?.ratio else null,
                                previewThreadId = sharedId,
                            )
                        }
                        visibleRenders.forEach { render ->
                            if (render is PicContentRender) {
                                if (waterfallImages == null) waterfallImages = mutableListOf()
                                waterfallImages!!.add(render)
                            } else {
                                waterfallImages?.let { renderPhotos(it) }
                                waterfallImages = null
                                render.Render()
                            }
                        }
                        waterfallImages?.let { renderPhotos(it) }
                        if (longReply != null) {
                            androidx.compose.material3.TextButton(onClick = { expanded = !expanded }) {
                                Text(stringResource(if (expanded) R.string.flow_collapse_reply else R.string.flow_expand_reply))
                            }
                        }
                    }
                    }

                    if (showSubPosts && post.sub_post_number > 0 && !immersiveMode) {
                        InlineReplies(Modifier.fillMaxWidth()) {
                            val hideBlocked = context.appPreferences.hideBlockedContent
                            val previewReplies = remember(subPosts, hideBlocked) {
                                subPosts.asSequence().filterNot { hideBlocked && it.blocked }.take(2).toList()
                            }
                            val singleInlineReply = post.sub_post_number == 1 && previewReplies.size == 1
                            val truncatedPreviews = remember(previewReplies) { androidx.compose.runtime.mutableStateMapOf<Long, Boolean>() }
                            previewReplies.forEach { item ->
                                androidx.compose.runtime.key(item.subPost.get { id }) {
                                    BlockableContent(
                                        blocked = item.blocked,
                                        blockedTip = {
                                            Text(
                                                text = stringResource(id = R.string.tip_blocked_sub_post),
                                                style = MaterialTheme.typography.body2.copy(
                                                    color = ExtendedTheme.colors.textDisabled,
                                                    fontSize = 13.sp,
                                                ),
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        },
                                    ) {
                                        SubPostItem(
                                            subPostList = item.subPost,
                                            subPostContent = item.subPostContent,
                                            maxLines = if (singleInlineReply) Int.MAX_VALUE else 2,
                                            onTextOverflow = { truncatedPreviews[item.subPost.get { id }] = it },
                                            modifier = Modifier.fillMaxWidth(),
                                            onReplyClick = { onSubPostReplyClick?.invoke(post, it) },
                                            onOpenSubPosts = onOpenSubPosts,
                                            onMenuCopyClick = { onMenuCopyClick?.invoke(it.content.plainText) },
                                        )
                                    }
                                }
                            }

                            if (post.sub_post_number > previewReplies.size || truncatedPreviews.values.any { it }) {
                                AllRepliesLink(post.sub_post_number) { onOpenSubPosts(0) }
                            }

                        }
                    }
                }
            )
        }
    }
}

@Composable
private fun SubPostItem(
    subPostList: ImmutableHolder<SubPostList>,
    subPostContent: AnnotatedString,
    maxLines: Int,
    onTextOverflow: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    onReplyClick: ((SubPostList) -> Unit)?,
    onOpenSubPosts: (Long) -> Unit,
    onMenuCopyClick: ((SubPostList) -> Unit)?,
) {
    val context = LocalContext.current
    val navigator = LocalNavigator.current
    val coroutineScope = rememberCoroutineScope()
    val menuState = rememberMenuState()
    LongClickMenu(
        menuState = menuState,
        menuContent = {
            if (onMenuCopyClick != null) {
                PlatformMenuItem(
                    onClick = {
                        onMenuCopyClick(subPostList.get())
                        menuState.expanded = false
                    }
                ) {
                    MenuLabel(R.string.menu_copy)
                }
            }
            if (LocalAccount.current != null) {
                if (!context.appPreferences.hideReply) {
                    PlatformMenuItem(
                        onClick = {
                            onReplyClick?.invoke(subPostList.get())
                            menuState.expanded = false
                        }
                    ) {
                        MenuLabel(R.string.title_reply)
                    }
                }
                PlatformMenuItem(
                    onClick = {
                        coroutineScope.launch {
                            TiebaUtil.reportPost(
                                context,
                                navigator,
                                subPostList.get { id }.toString()
                            )
                        }
                        menuState.expanded = false
                    }
                ) {
                    MenuLabel(R.string.title_report)
                }
            }
        },
        shape = RoundedCornerShape(0),
        indication = null,
        onClick = {
            onOpenSubPosts(subPostList.get { id })
        }
    ) {
        ProvideTextStyle(value = MaterialTheme.typography.body2.copy(color = ExtendedTheme.colors.text)) {
            val usernameColor = androidx.compose.material3.MaterialTheme.colorScheme.primary
            val themedContent = remember(subPostContent, usernameColor) {
                buildAnnotatedString {
                    append(subPostContent)
                    subPostContent.getStringAnnotations("user", 0, subPostContent.length).forEach {
                        addStyle(SpanStyle(color = usernameColor), it.start, it.end)
                    }
                }
            }
            Column {
                PbContentText(
                    text = themedContent,
                    modifier = modifier,
                    maxLines = maxLines,
                    onTextLayout = { onTextOverflow(it.hasVisualOverflow) },
                    overflow = TextOverflow.Ellipsis,
                    fontSize = 14.sp,
                    emoticonSize = 1f,
                    lineSpacing = 1.2.sp,
                    inlineContent = mapOf(
                        "Lz" to buildChipInlineContent(
                            stringResource(id = R.string.tip_lz),
                            backgroundColor = ExtendedTheme.colors.textSecondary.copy(alpha = 0.1f),
                            color = ExtendedTheme.colors.textSecondary
                        ),
                    )
                )
                val picRenders = remember(subPostList) {
                    subPostList.get { content.renders }.filterIsInstance<PicContentRender>()
                }
                // 楼中楼图片此前只是缩略图，点上去会落到整行的「展开楼中楼」；
                // 这里补一份 PhotoViewData，让缩略图自己消费点击、打开大图查看器
                val subPostPhotoViewData = remember(picRenders, subPostList) {
                    val postId = subPostList.get { id }
                    PhotoViewData(
                        picItems = picRenders.mapIndexed { index, pic ->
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
                if (picRenders.isNotEmpty()) {
                    Row(
                        modifier = Modifier.padding(top = FlowSpacing.small)
                            .clip(if (LocalFlowDesign.current == FlowDesign.Glass)
                                com.huanchengfly.tieba.post.ui.theme.flow.FlowGlassShapes.control
                            else com.huanchengfly.tieba.post.ui.theme.flow.FlowShapes.control),
                        horizontalArrangement = Arrangement.spacedBy(FlowSpacing.mediaGap)
                    ) {
                        picRenders.take(3).forEachIndexed { index, pic ->
                            NetworkImage(
                                imageUri = pic.picUrl,
                                contentDescription = stringResource(id = R.string.desc_image),
                                photoViewData = subPostPhotoViewData.copy(index = index),
                                modifier = Modifier
                                    .size(52.dp),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun UserNameText(
    userName: AnnotatedString,
    userLevel: Int,
    modifier: Modifier = Modifier,
    isLz: Boolean = false,
    bawuType: String? = null,
) {
    val levelTint = if (LocalFlowDesign.current == FlowDesign.Glass && ExtendedTheme.colors.isNightMode)
        ExtendedTheme.colors.textSecondary else Color(getIconColorByLevel("$userLevel"))
    val text = buildAnnotatedString {
        append(userName)
        append(" ")
        if (userLevel > 0) appendInlineContent("Level", alternateText = "$userLevel")
        if (!bawuType.isNullOrBlank()) {
            append(" ")
            appendInlineContent("Bawu", alternateText = bawuType)
        }
        if (isLz) {
            append(" ")
            appendInlineContent("Lz")
        }
    }
    Text(
        text = text,
        inlineContent = mapOf(
            "Level" to buildChipInlineContent(
                "18",
                color = levelTint,
                backgroundColor = levelTint.copy(alpha = 0.20f)
            ),
            "Bawu" to buildChipInlineContent(
                bawuType ?: "",
                color = ExtendedTheme.colors.accent,
                backgroundColor = ExtendedTheme.colors.accent.copy(alpha = 0.1f)
            ),
            "Lz" to buildChipInlineContent(stringResource(id = R.string.tip_lz)),
        ),
        modifier = modifier
    )
}

@Composable
private fun ThreadMenu(
    onDismiss: () -> Unit,
    isSeeLz: Boolean,
    isCollected: Boolean,
    hasAgreed: Boolean,
    onFontSizeClick: () -> Unit,
    onPrivacyClick: () -> Unit,
    isImmersiveMode: Boolean,
    isDesc: Boolean,
    canDelete: () -> Boolean,
    onSeeLzClick: () -> Unit,
    onCollectClick: () -> Unit,
    onAgreeClick: () -> Unit,
    onImmersiveModeClick: () -> Unit,
    onDescClick: () -> Unit,
    onJumpPageClick: () -> Unit,
    onShareClick: () -> Unit,
    onSavePicturesClick: () -> Unit,
    onCopyLinkClick: () -> Unit,
    onReportClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val account = LocalAccount.current
    if (LocalFlowDesign.current == FlowDesign.Glass) {
        val heart = GlassSymbols.heart(hasAgreed)
        val star = GlassSymbols.star(isCollected)
        val share = GlassSymbols.share()
        val download = GlassSymbols.download()
        val copyLink = GlassSymbols.copy()
        val report = GlassSymbols.flag()
        val privacy = GlassSymbols.lock()
        val delete = GlassSymbols.trash()
        GlassThreadMenu(
            modifier, onDismiss,
            reading = listOf(
                GlassMenuAction(GlassSymbols.textSize(), R.string.title_custom_font_size, onFontSizeClick),
                GlassMenuAction(GlassSymbols.author(), R.string.title_see_lz, onSeeLzClick, isSeeLz),
                GlassMenuAction(GlassSymbols.reader(), R.string.title_pure_read, onImmersiveModeClick, isImmersiveMode),
                GlassMenuAction(GlassSymbols.sort(), R.string.title_sort, onDescClick, isDesc),
                GlassMenuAction(GlassSymbols.jump(), R.string.title_jump_page, onJumpPageClick)
            ),
            actions = buildList {
                if (account != null) {
                    add(GlassMenuAction(heart,
                        if (hasAgreed) R.string.title_agreed else R.string.title_agree, onAgreeClick, hasAgreed))
                    add(GlassMenuAction(star,
                        if (isCollected) R.string.title_collected else R.string.title_uncollected, onCollectClick, isCollected))
                }
                add(GlassMenuAction(share, R.string.title_share, onShareClick))
                add(GlassMenuAction(download, R.string.title_save_thread_loaded_pics, onSavePicturesClick))
                add(GlassMenuAction(copyLink, R.string.title_copy_link, onCopyLinkClick))
                if (account != null) add(GlassMenuAction(report, R.string.title_report, onReportClick))
                if (canDelete()) {
                    add(GlassMenuAction(privacy, R.string.title_thread_privacy, onPrivacyClick))
                    add(GlassMenuAction(delete, R.string.title_delete, onDeleteClick, destructive = true))
                }
            }
        )
        return
    }
    Column(
        modifier = modifier.padding(vertical = 16.dp)
            .verticalScroll(rememberScrollState(), flingBehavior = platformFling()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .height(4.dp)
                .fillMaxWidth(0.25f)
                .clip(RoundedCornerShape(100))
                .background(ExtendedTheme.colors.chip)
        )
        VerticalGrid(
            column = 2,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            rowModifier = Modifier.height(IntrinsicSize.Min),
            modifier = Modifier.padding(horizontal = 16.dp),
        ) {
            item {
                ToggleButton(
                    text = {
                        TextWithMinWidth(
                            text = stringResource(id = R.string.title_custom_font_size),
                            minLength = 4
                        )
                    },
                    checked = false,
                    onClick = onFontSizeClick,
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.FormatSize,
                            contentDescription = null
                        )
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
            item {
                ToggleButton(
                    text = {
                        TextWithMinWidth(
                            text = stringResource(id = R.string.title_see_lz),
                            minLength = 4
                        )
                    },
                    checked = isSeeLz,
                    onClick = onSeeLzClick,
                    icon = {
                        Icon(
                            imageVector = if (isSeeLz) Icons.Rounded.Face6 else Icons.Rounded.FaceRetouchingOff,
                            contentDescription = null
                        )
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
            if (account != null) {
                item {
                    ToggleButton(
                        text = {
                            TextWithMinWidth(
                                text = stringResource(
                                    id = if (hasAgreed) R.string.title_agreed else R.string.title_agree
                                ),
                                minLength = 4
                            )
                        },
                        checked = hasAgreed,
                        onClick = onAgreeClick,
                        icon = {
                            Icon(
                                imageVector = if (hasAgreed) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = null
                            )
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                item {
                    ToggleButton(
                        text = {
                            TextWithMinWidth(
                                text = stringResource(
                                    id = if (isCollected) R.string.title_collected else R.string.title_uncollected
                                ),
                                minLength = 4
                            )
                        },
                        checked = isCollected,
                        onClick = onCollectClick,
                        icon = {
                            Icon(
                                imageVector = if (isCollected) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                contentDescription = null
                            )
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            item {
                ToggleButton(
                    text = {
                        TextWithMinWidth(
                            text = stringResource(
                                id = R.string.title_pure_read
                            ),
                            minLength = 4
                        )
                    },
                    checked = isImmersiveMode,
                    onClick = onImmersiveModeClick,
                    icon = {
                        Icon(
                            imageVector = if (isImmersiveMode) Icons.AutoMirrored.Rounded.ChromeReaderMode else Icons.AutoMirrored.Outlined.ChromeReaderMode,
                            contentDescription = null
                        )
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
            item {
                ToggleButton(
                    text = {
                        TextWithMinWidth(
                            text = stringResource(
                                id = R.string.title_sort
                            ),
                            minLength = 4
                        )
                    },
                    checked = isDesc,
                    onClick = onDescClick,
                    icon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Sort,
                            contentDescription = null
                        )
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        Column {
            ListMenuItem(
                icon = Icons.Rounded.RocketLaunch,
                text = stringResource(id = R.string.title_jump_page),
                iconColor = ExtendedTheme.colors.text,
                onClick = onJumpPageClick,
                modifier = Modifier.fillMaxWidth(),
            )
            ListMenuItem(
                icon = Icons.Rounded.Share,
                text = stringResource(id = R.string.title_share),
                iconColor = ExtendedTheme.colors.text,
                onClick = onShareClick,
                modifier = Modifier.fillMaxWidth(),
            )
            ListMenuItem(
                icon = Icons.Rounded.Download,
                text = stringResource(R.string.title_save_thread_loaded_pics),
                iconColor = ExtendedTheme.colors.text,
                onClick = onSavePicturesClick,
                modifier = Modifier.fillMaxWidth(),
            )
            ListMenuItem(
                icon = Icons.Rounded.ContentCopy,
                text = stringResource(id = R.string.title_copy_link),
                iconColor = ExtendedTheme.colors.text,
                onClick = onCopyLinkClick,
                modifier = Modifier.fillMaxWidth(),
            )
            if (account != null) {
                ListMenuItem(
                    icon = Icons.Rounded.Report,
                    text = stringResource(id = R.string.title_report),
                    iconColor = ExtendedTheme.colors.text,
                    onClick = onReportClick,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (canDelete()) {
                ListMenuItem(
                    icon = Icons.Rounded.Lock,
                    text = stringResource(id = R.string.title_thread_privacy),
                    iconColor = ExtendedTheme.colors.text,
                    onClick = onPrivacyClick,
                    modifier = Modifier.fillMaxWidth(),
                )
                ListMenuItem(
                    icon = Icons.Rounded.Delete,
                    text = stringResource(id = R.string.title_delete),
                    iconColor = ExtendedTheme.colors.text,
                    onClick = onDeleteClick,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}




@Composable
private fun ThreadPrivacyDialog(
    onDismiss: () -> Unit,
    onSelect: (hide: Boolean) -> Unit
) {
    PlatformActionDialog(title = stringResource(R.string.title_thread_privacy), onDismissRequest = onDismiss) {
        listOf(false to R.string.title_public, true to R.string.title_only_self_visible).forEach { (hide, label) ->
            if (LocalFlowDesign.current == FlowDesign.Glass) {
                Box(Modifier.fillMaxWidth().clickable { onSelect(hide) }.heightIn(min = 48.dp),
                    contentAlignment = Alignment.Center) {
                    androidx.compose.material3.Text(stringResource(label),
                        color = androidx.compose.material3.MaterialTheme.colorScheme.primary)
                }
            } else {
                androidx.compose.material3.TextButton(onClick = { onSelect(hide) }, modifier = Modifier.fillMaxWidth()) {
                    androidx.compose.material3.Text(stringResource(label))
                }
            }
        }
    }
}

/**
 * 按换行符把正文拆成独立段落。
 * 逐字符扫描并用 subSequence 切分，保留 AnnotatedString 上的链接/颜色等区间样式。
 */
private fun AnnotatedString.splitIntoParagraphs(): List<AnnotatedString> {
    if (isEmpty()) return emptyList()
    val result = mutableListOf<AnnotatedString>()
    var start = 0
    for (i in indices) {
        if (this[i] == '\n') {
            val segment = subSequence(start, i)
            if (segment.text.isNotBlank()) result.add(segment)
            start = i + 1
        }
    }
    if (start < length) {
        val segment = subSequence(start, length)
        if (segment.text.isNotBlank()) result.add(segment)
    }
    return result
}

/** 需要悬挂处理的全角左括号 / 引号（CJK 与常见西文括号） */
private val HangingPunctuation = setOf(
    '『', '「', '【', '（', '《', '〈', '〔', '［', '“', '‘', '{', '['
)

/** 主楼正文每行目标汉字数：按容器宽度反推字号 */
private const val CharsPerLine = 19f

/** 主楼正文行高倍数 */
private const val LineHeightRatio = 1.7f

