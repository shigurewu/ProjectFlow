package com.huanchengfly.tieba.post.ui.page.forum

import com.huanchengfly.tieba.post.ui.widgets.compose.MenuLabel

import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.FlowGlassShapes
import androidx.compose.foundation.background

import com.huanchengfly.tieba.post.utils.localDataOwner
import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ButtonDefaults
import com.huanchengfly.tieba.post.ui.widgets.compose.PlatformMenuItem
import androidx.compose.material.ExperimentalMaterialApi
import com.huanchengfly.tieba.post.ui.page.main.PixelShortcut
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.LinearProgressIndicator
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Tab
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VerticalAlignTop
import androidx.compose.material.rememberScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import com.huanchengfly.tieba.post.ui.theme.flow.rememberFlowPagerMotion
import androidx.compose.ui.draw.alpha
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastForEach
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import com.eygraber.compose.placeholder.PlaceholderHighlight
import com.eygraber.compose.placeholder.material.shimmer
import com.eygraber.compose.placeholder.material.placeholder
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.api.models.protos.frsPage.ForumInfo
import com.huanchengfly.tieba.post.arch.GlobalEvent
import com.huanchengfly.tieba.post.arch.ImmutableHolder
import com.huanchengfly.tieba.post.arch.collectPartialAsState
import com.huanchengfly.tieba.post.arch.emitGlobalEvent
import com.huanchengfly.tieba.post.arch.emitGlobalEventSuspend
import com.huanchengfly.tieba.post.arch.onEvent
import com.huanchengfly.tieba.post.arch.onGlobalEvent
import com.huanchengfly.tieba.post.arch.pageViewModel
import com.huanchengfly.tieba.post.dataStore
import com.huanchengfly.tieba.post.getInt
import com.huanchengfly.tieba.post.models.ForumHistoryExtra
import com.huanchengfly.tieba.post.models.database.History
import com.huanchengfly.tieba.post.toastShort
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.page.LocalNavigator
import com.huanchengfly.tieba.post.ui.page.ProvideThreadNavigator
import com.huanchengfly.tieba.post.ui.page.destinations.ForumDetailPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.ForumSearchPostPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.ReplyPageDestination
import com.huanchengfly.tieba.post.ui.page.forum.generaltablist.GeneralTabListPage
import com.huanchengfly.tieba.post.ui.page.forum.generaltablist.GeneralTabListUiEvent
import com.huanchengfly.tieba.post.ui.page.forum.threadlist.ForumThreadListPage
import com.huanchengfly.tieba.post.ui.page.forum.threadlist.ForumThreadListType
import com.huanchengfly.tieba.post.ui.page.forum.threadlist.ForumThreadListUiEvent
import com.huanchengfly.tieba.post.ui.widgets.compose.Avatar
import com.huanchengfly.tieba.post.ui.widgets.compose.AvatarPlaceholder
import com.huanchengfly.tieba.post.ui.widgets.compose.BackNavigationIcon
import com.huanchengfly.tieba.post.ui.widgets.compose.Button
import com.huanchengfly.tieba.post.ui.widgets.compose.ClickMenu
import com.huanchengfly.tieba.post.ui.widgets.compose.ConfirmDialog
import com.huanchengfly.tieba.post.ui.widgets.compose.FeedCardPlaceholder
import com.huanchengfly.tieba.post.ui.widgets.compose.LazyLoad
import com.huanchengfly.tieba.post.ui.widgets.compose.LazyLoadHorizontalPager
import com.huanchengfly.tieba.post.ui.widgets.compose.MenuScope
import com.huanchengfly.tieba.post.ui.widgets.compose.MyScaffold
import com.huanchengfly.tieba.post.ui.widgets.compose.PagerTabIndicator
import com.huanchengfly.tieba.post.ui.widgets.compose.PullToRefreshLayout
import com.huanchengfly.tieba.post.ui.widgets.compose.ScrollableTabRow
import com.huanchengfly.tieba.post.ui.widgets.compose.Sizes
import com.huanchengfly.tieba.post.ui.widgets.compose.TabClickMenu
import com.huanchengfly.tieba.post.ui.widgets.compose.Toolbar
import com.huanchengfly.tieba.post.ui.widgets.compose.debounceClickable
import com.huanchengfly.tieba.post.ui.widgets.compose.picker.ListSinglePicker
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberDialogState
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberMenuState
import com.huanchengfly.tieba.post.ui.widgets.compose.states.StateScreen
import com.huanchengfly.tieba.post.utils.AccountUtil.LocalAccount
import com.huanchengfly.tieba.post.utils.HistoryUtil
import com.huanchengfly.tieba.post.utils.StringUtil.getShortNumString
import com.huanchengfly.tieba.post.utils.TiebaUtil
import com.huanchengfly.tieba.post.utils.appPreferences
import com.huanchengfly.tieba.post.utils.requestPinShortcut
import com.ramcosta.composedestinations.annotation.DeepLink
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlin.math.absoluteValue
import kotlin.math.max
import kotlin.math.min


private val LoadDistance = 70.dp

/**
 * `FrsTabInfo.tab_type` 的取值，来自服务端 `nav_tab_info.tab`。
 *
 * 这两个数字是贴吧接口的既有约定，不是本地魔数：
 * - [TAB_TYPE_HOT] = 13：热门分区。**不是每个吧都有**（抗压背锅吧/孙笑川吧有，李毅吧/原神吧没有，
 *   后者的首个 tab 是 `tab_type = 14` 的「最新」），所以只能按「有没有」判断，不能假定存在。
 * - [TAB_TYPE_GENERAL] = 15：通用自定义分区，配合 `is_general_tab == 1` 才是可渲染的普通页。
 */
private const val TAB_TYPE_HOT = 13
private const val TAB_TYPE_GENERAL = 15

fun getSortType(
    context: Context,
    forumName: String,
): Int {
    val defaultSortType = context.appPreferences.defaultSortType?.toIntOrNull() ?: 0
    return context.dataStore.getInt("${forumName}_sort_type", defaultSortType)
}

suspend fun setSortType(
    context: Context,
    forumName: String,
    sortType: Int,
) {
    context.dataStore.edit {
        it[intPreferencesKey("${forumName}_sort_type")] = sortType
    }
}

fun getLastTabIndex(context: Context, forumName: String): Int =
    context.dataStore.getInt("${forumName}_tab_index", -1)

suspend fun setLastTabIndex(context: Context, forumName: String, tabIndex: Int) {
    context.dataStore.edit {
        it[intPreferencesKey("${forumName}_tab_index")] = tabIndex
    }
}

@Composable
private fun ForumHeaderPlaceholder(
    forumName: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AvatarPlaceholder(size = Sizes.Large)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.title_forum, forumName),
                    style = androidx.compose.material3.MaterialTheme.typography.headlineSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (LocalAccount.current != null) {
                Box(
                    modifier = Modifier
                        .clip(com.huanchengfly.tieba.post.ui.theme.flow.FlowShapes.pill)
                        .placeholder(
                            visible = true,
                            color = MaterialTheme.colors.onSurface.copy(alpha = 0.08f),
                            highlight = PlaceholderHighlight.shimmer(),
                        )
                        .padding(horizontal = 18.dp, vertical = 6.dp)
                ) {
                    Text(text = stringResource(id = R.string.button_sign_in), fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun ForumHeader(
    forumInfoImmutableHolder: ImmutableHolder<ForumInfo>,
    onOpenForumInfo: () -> Unit,
    onBtnClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (forum) = forumInfoImmutableHolder
    val colors = androidx.compose.material3.MaterialTheme.colorScheme
    val title = stringResource(R.string.title_forum, forum.name)
    val stats = listOfNotNull(
        if (forum.member_num > 0) stringResource(R.string.text_stat_follow) + " " + forum.member_num.getShortNumString() else null,
        if (forum.thread_num > 0) stringResource(R.string.text_stat_threads) + " " + forum.thread_num.getShortNumString() else null
    ).joinToString("  \u00b7  ")
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val membership: @Composable () -> Unit = {
        if (forum.is_like == 1) {
            LinearProgressIndicator(
                progress = (forum.cur_score.toFloat() / max(1f, forum.levelup_score.toFloat())).coerceIn(0f, 1f),
                modifier = Modifier.fillMaxWidth().clip(CircleShape).height(if (glass) 4.dp else 8.dp),
                color = colors.primary, backgroundColor = colors.surfaceContainerHighest
            )
            Text(stringResource(R.string.tip_forum_header_liked, forum.user_level.toString(), forum.level_name),
                fontSize = 12.sp, color = colors.onSurfaceVariant)
        }
    }
    val follow: @Composable () -> Unit = {
        if (LocalAccount.current != null) {
            val signed = forum.is_like == 1 && forum.sign_in_info?.user_info?.is_sign_in == 1
            val label = when {
                forum.is_like != 1 -> stringResource(R.string.button_follow)
                signed -> stringResource(R.string.button_signed_in, forum.sign_in_info?.user_info?.cont_sign_num ?: 0)
                else -> stringResource(R.string.button_sign_in)
            }
            if (glass) {
                Button(onClick = onBtnClick, enabled = !signed, shape = CircleShape, elevation = null,
                    colors = ButtonDefaults.buttonColors(backgroundColor = colors.primary, contentColor = colors.onPrimary),
                    contentPadding = PaddingValues(horizontal = 22.dp, vertical = 6.dp)) {
                    Text(label, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                }
            } else {
                androidx.compose.material3.FilledTonalButton(onClick = onBtnClick, enabled = !signed) {
                    androidx.compose.material3.Text(label)
                }
            }
        }
    }
    if (glass) {
        Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Column(Modifier.clip(FlowGlassShapes.panel).debounceClickable(onClick = onOpenForumInfo)
                .padding(horizontal = 12.dp), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Avatar(data = forum.avatar, size = 56.dp, contentDescription = null)
                Text(title, color = colors.onSurface, fontWeight = FontWeight.Bold,
                    fontSize = 22.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (stats.isNotEmpty()) Text(stats, fontSize = 13.sp, color = colors.onSurfaceVariant)
            }
            if (forum.is_like == 1) {
                Column(Modifier.fillMaxWidth(0.6f), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)) { membership() }
            }
            follow()
        }
    } else {
        Row(modifier.fillMaxWidth().clip(com.huanchengfly.tieba.post.ui.theme.flow.FlowShapes.panel)
            .background(colors.surfaceContainer).padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f).clip(com.huanchengfly.tieba.post.ui.theme.flow.FlowShapes.item)
                .debounceClickable(onClick = onOpenForumInfo),
                horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Avatar(data = forum.avatar, size = Sizes.Large, contentDescription = null)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(title, style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                        color = colors.onSurface, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    if (stats.isNotEmpty()) Text(stats, fontSize = 12.sp, color = colors.onSurfaceVariant)
                    membership()
                }
            }
            follow()
        }
    }
}

private fun shareForum(context: Context, forumName: String) {
    TiebaUtil.shareText(
        context,
        "https://tieba.baidu.com/f?kw=$forumName",
        context.getString(R.string.title_forum, forumName)
    )
}

private suspend fun sendToDesktop(
    context: Context,
    forum: ForumInfo,
    onSuccess: () -> Unit = {},
    onFailure: (String) -> Unit = {}
) {
    requestPinShortcut(
        context,
        "forum_${forum.id}",
        forum.avatar,
        context.getString(R.string.title_forum, forum.name),
        Intent(Intent.ACTION_VIEW).setData(Uri.parse("tblite://forum/${forum.name}")),
        onSuccess = onSuccess,
        onFailure = onFailure
    )
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterialApi::class)
@Destination(
    deepLinks = [
        DeepLink(uriPattern = "tblite://forum/{forumName}")
    ]
)
@Composable
fun ForumPage(
    animatedVisibilityScope: androidx.compose.animation.AnimatedVisibilityScope,
    forumName: String,
    viewModel: ForumViewModel = pageViewModel(),
    navigator: DestinationsNavigator
) {
    val context = LocalContext.current
    val resources = androidx.compose.ui.platform.LocalResources.current
    LazyLoad(loaded = viewModel.initialized) {
        viewModel.initialize(listOf(ForumUiIntent.Load(forumName, getSortType(context, forumName))))
    }

    val scaffoldState = rememberScaffoldState()
    val snackbarHostState = scaffoldState.snackbarHostState
    viewModel.onEvent<ForumUiEvent.SignIn.Success> {
        snackbarHostState.showSnackbar(
            message = resources.getString(
                R.string.toast_sign_success,
                "${it.signBonusPoint}",
                "${it.userSignRank}"
            )
        )
    }
    viewModel.onEvent<ForumUiEvent.SignIn.Failure> {
        snackbarHostState.showSnackbar(
            message = resources.getString(
                R.string.toast_sign_failed,
                it.errorMsg
            )
        )
    }
    viewModel.onEvent<ForumUiEvent.Like.Success> {
        snackbarHostState.showSnackbar(
            message = resources.getString(
                R.string.toast_like_success,
                it.memberSum,
            )
        )
    }
    viewModel.onEvent<ForumUiEvent.Like.Failure> {
        snackbarHostState.showSnackbar(
            message = resources.getString(
                R.string.toast_like_failed,
                it.errorMsg
            )
        )
    }
    viewModel.onEvent<ForumUiEvent.Unlike.Success> {
        snackbarHostState.showSnackbar(
            message = resources.getString(
                R.string.toast_unlike_success
            )
        )
    }
    viewModel.onEvent<ForumUiEvent.Unlike.Failure> {
        snackbarHostState.showSnackbar(
            message = resources.getString(
                R.string.toast_unlike_failed,
                it.errorMsg
            )
        )
    }

    val isLoading by viewModel.uiState.collectPartialAsState(
        prop1 = ForumUiState::isLoading,
        initial = false
    )
    val isError by viewModel.uiState.collectPartialAsState(
        prop1 = ForumUiState::isError,
        initial = false
    )
    val forumInfo by viewModel.uiState.collectPartialAsState(
        prop1 = ForumUiState::forum,
        initial = null
    )
    val tbs by viewModel.uiState.collectPartialAsState(prop1 = ForumUiState::tbs, initial = null)
    val navTabInfo by viewModel.uiState.collectPartialAsState(
        prop1 = ForumUiState::navTabInfo,
        initial = null
    )
    val builtInTabLabels = setOf(
        stringResource(R.string.tab_forum_latest),
        stringResource(R.string.tab_forum_hot),
        stringResource(R.string.tab_forum_good),
    )
    val generalTabs by remember(builtInTabLabels) {
        derivedStateOf {
            navTabInfo?.tab.orEmpty()
                .filter { it.isGeneralTab == 1 && it.tabType == TAB_TYPE_GENERAL && it.tabName.trim() !in builtInTabLabels }
                .distinctBy { it.tabName.trim() }
        }
    }

    val hasHotTab by remember {
        derivedStateOf { navTabInfo?.tab?.any { it.tabType == TAB_TYPE_HOT } ?: false }
    }
    val hotIndex = 0
    val latestIndex = if (hasHotTab) 1 else 0
    val goodIndex = latestIndex + 1
    val generalStart = goodIndex + 1
    val totalPageCount = generalStart + generalTabs.size

    val account = LocalAccount.current
    // 记忆落地方案：进吧后默认回到上次浏览的 tab，符合用户「接着上次看」的预期。
    // 首次进吧（无记忆）仍落「最新」；只有吧存在「热门」tab 时，「热门」才有资格被记住。
    // navTabInfo 与 forumInfo 同源于一次 Load.Success，pager 首次组合时记忆与 hasHotTab
    // 已是最终值，不存在先渲染再纠正的中间态。
    val initialTab by remember {
        mutableIntStateOf(
            getLastTabIndex(context, forumName).let { lastTab ->
                when {
                    lastTab == 0 -> 0
                    lastTab > 0 && lastTab < totalPageCount -> lastTab
                    else -> latestIndex
                }
            }
        )
    }
    val pagerMotion = rememberFlowPagerMotion()
    val pagerState = rememberPagerState(
        initialPage = initialTab,
        pageCount = { totalPageCount }
    )
    val hotListState = rememberLazyListState()
    val latestListState = rememberLazyListState()
    val goodListState = rememberLazyListState()

    val currentPage by remember {
        derivedStateOf {
            pagerState.currentPage
        }
    }

    // 记住上次浏览的 tab，下次进吧直接回到该 tab
    LaunchedEffect(currentPage) {
        setLastTabIndex(context, forumName, currentPage)
    }

    val currentListState = when {
        hasHotTab && currentPage == hotIndex -> hotListState
        currentPage == latestIndex -> latestListState
        currentPage == goodIndex -> goodListState
        else -> latestListState
    }

    val currentThreadListType = when {
        hasHotTab && currentPage == hotIndex -> ForumThreadListType.Hot
        currentPage == goodIndex -> ForumThreadListType.Good
        else -> ForumThreadListType.Latest
    }

    val coroutineScope = rememberCoroutineScope()

    val density = LocalDensity.current

    var heightOffset by rememberSaveable { mutableFloatStateOf(0f) }
    var tabsHeight by remember { mutableFloatStateOf(0f) }
    var headerHeight by rememberSaveable {
        mutableFloatStateOf(
            with(density) {
                (Sizes.Large + 16.dp * 2).toPx()
            }
        )
    }

    val isListAtTop by remember {
        derivedStateOf {
            currentListState.firstVisibleItemIndex == 0 && currentListState.firstVisibleItemScrollOffset == 0
        }
    }

    val isHeaderExpanded by remember {
        derivedStateOf { heightOffset == 0f }
    }

    val enablePullToRefresh by remember {
        derivedStateOf { currentPage < generalStart && isListAtTop && isHeaderExpanded }
    }

    // 落地页已由 initialTab（上次记忆）决定：热门排在 index 0，有热门时第 0 页就是热门页，
    // 没有热门时第 0 页是最新页。navTabInfo 与 forumInfo 来自同一个 Load.Success（ForumViewModel），
    // pager 首次组合时记忆与 hasHotTab 已是最终值，不需要二次校正。

    val isShowTopBarArea by remember {
        derivedStateOf {
            heightOffset.absoluteValue < headerHeight
        }
    }

    val unlikeDialogState = rememberDialogState()

    LaunchedEffect(forumInfo, account?.uid) {
        if (forumInfo != null && !context.appPreferences.incognitoMode) {
            val (forum) = forumInfo as ImmutableHolder<ForumInfo>
            HistoryUtil.saveHistory(
                History(
                    title = resources.getString(R.string.title_forum, forum.name),
                    owner = localDataOwner(account?.uid),
                    timestamp = System.currentTimeMillis(),
                    avatar = forum.avatar,
                    type = HistoryUtil.TYPE_FORUM,
                    data = forum.name,
                    extras = Json.encodeToString(ForumHistoryExtra(forum.id))
                )
            )
        }
    }

    val followedForumId = forumInfo?.takeIf { it.get { is_like } == 1 }?.get { id }
    if (account != null && followedForumId != null) {
        ConfirmDialog(
            dialogState = unlikeDialogState,
            onConfirm = {
                viewModel.send(
                    ForumUiIntent.Unlike(followedForumId, forumName, tbs ?: account.tbs)
                )
            },
            title = {
                Text(
                    text = stringResource(
                        id = R.string.title_dialog_unfollow_forum,
                        forumName
                    )
                )
            }
        )
    }

    onGlobalEvent<GlobalEvent.AddThreadSuccess>() {
        coroutineScope.launch {
            if (currentPage >= generalStart) {
                emitGlobalEvent(GeneralTabListUiEvent.BackToTop)
                emitGlobalEvent(GeneralTabListUiEvent.Refresh())
            } else {
                emitGlobalEventSuspend(
                    ForumThreadListUiEvent.BackToTop(
                        currentThreadListType
                    )
                )
                emitGlobalEventSuspend(
                    ForumThreadListUiEvent.Refresh(
                        currentThreadListType,
                        getSortType(
                            context,
                            forumName
                        )
                    )
                )
            }
        }
    }

    onGlobalEvent<ForumThreadListUiEvent.AddThread>(
        filter = { it.forumName == forumName },
    ) {
        if (account == null) {
            context.toastShort(R.string.title_not_logged_in)
        } else if (forumInfo != null) {
            navigator.navigate(
                ReplyPageDestination(
                    forumId = forumInfo!!.get { id },
                    forumName = forumName,
                    threadId = 0L,
                )
            )
        } else context.toastShort(R.string.toast_add_thread_failed)
    }

    ProvideThreadNavigator(navigator, animatedVisibilityScope) {
        StateScreen(
            modifier = Modifier.fillMaxSize(),
            isEmpty = forumInfo == null,
            isError = isError,
            isLoading = isLoading,
            onReload = {
                viewModel.send(
                    ForumUiIntent.Load(
                        forumName,
                        getSortType(context, forumName)
                    )
                )
            },
            loadingScreen = {
                LoadingPlaceholder(forumName)
            }
        ) {
            val glassForum = LocalFlowDesign.current == FlowDesign.Glass
            val shortcut = context.appPreferences.forumFabFunction
            val shortcutLabel = stringResource(when (shortcut) {
                "refresh" -> R.string.btn_refresh
                "back_to_top" -> R.string.btn_back_to_top
                else -> R.string.title_thread
            })
            val shortcutIcon = when (shortcut) {
                "refresh" -> Icons.Rounded.Refresh
                "back_to_top" -> Icons.Rounded.VerticalAlignTop
                else -> Icons.Rounded.Add
            }
            val runShortcut: () -> Unit = {
                when (shortcut) {
                    "refresh" -> {
                        coroutineScope.launch {
                            if (currentPage >= generalStart) {
                                emitGlobalEvent(GeneralTabListUiEvent.BackToTop)
                                emitGlobalEvent(GeneralTabListUiEvent.Refresh())
                            } else {
                                emitGlobalEventSuspend(
                                    ForumThreadListUiEvent.BackToTop(
                                        currentThreadListType
                                    )
                                )
                                emitGlobalEventSuspend(
                                    ForumThreadListUiEvent.Refresh(
                                        currentThreadListType,
                                        getSortType(
                                            context,
                                            forumName
                                        )
                                    )
                                )
                            }
                        }
                    }

                    "back_to_top" -> {
                        coroutineScope.launch {
                            if (currentPage >= generalStart) {
                                emitGlobalEvent(GeneralTabListUiEvent.BackToTop)
                            } else {
                                emitGlobalEvent(
                                    ForumThreadListUiEvent.BackToTop(
                                        currentThreadListType
                                    )
                                )
                            }
                        }
                    }

                    else -> {
                        coroutineScope.launch {
                            emitGlobalEvent(
                                ForumThreadListUiEvent.AddThread(forumName)
                            )
                        }
                    }
                }
            }
            MyScaffold(
                scaffoldState = scaffoldState,
                backgroundColor = Color.Transparent,
                modifier = Modifier.fillMaxSize(),
                topBar = {
                    ForumToolbar(
                        forumName = forumName,
                        showTitle = !isShowTopBarArea,
                        shortcutAction = {
                            if (glassForum && shortcut != "hide") {
                                IconButton(onClick = runShortcut) {
                                    Icon(shortcutIcon, shortcutLabel, tint = androidx.compose.material3.MaterialTheme.colorScheme.primary)
                                }
                            }
                        },
                        menuContent = {
                            PlatformMenuItem(
                                onClick = {
                                    shareForum(context, forumName)
                                    dismiss()
                                }
                            ) {
                                MenuLabel(R.string.title_share)
                            }
                            PlatformMenuItem(
                                onClick = {
                                    if (forumInfo != null) {
                                        val (forum) = forumInfo!!
                                        coroutineScope.launch {
                                            sendToDesktop(
                                                context,
                                                forum,
                                                onSuccess = {
                                                    coroutineScope.launch {
                                                        snackbarHostState.showSnackbar(
                                                            message = resources.getString(
                                                                R.string.toast_send_to_desktop_success
                                                            )
                                                        )
                                                    }
                                                },
                                                onFailure = {
                                                    coroutineScope.launch {
                                                        snackbarHostState.showSnackbar(
                                                            message = resources.getString(
                                                                R.string.toast_send_to_desktop_failed,
                                                                it
                                                            )
                                                        )
                                                    }
                                                }
                                            )
                                        }
                                    }
                                    dismiss()
                                }
                            ) {
                                MenuLabel(R.string.title_send_to_desktop)
                            }
                            if (account != null && followedForumId != null) {
                                PlatformMenuItem(
                                    onClick = {
                                        unlikeDialogState.show()
                                        dismiss()
                                    }
                                ) {
                                    MenuLabel(R.string.title_unfollow)
                                }
                            }
                        },
                        forumId = forumInfo?.get { id }
                    )
                },
                floatingActionButton = {
                    if (!glassForum && shortcut != "hide") {
                        PixelShortcut(
                            shortcutIcon, shortcutLabel, runShortcut,
                            Modifier.navigationBarsPadding()
                        )
                    }
                }
            ) { contentPadding ->
                var isFakeLoading by remember { mutableStateOf(false) }
                LaunchedEffect(isFakeLoading) {
                    if (isFakeLoading) {
                        delay(1000)
                        isFakeLoading = false
                    }
                }

                PullToRefreshLayout(
                    refreshing = isFakeLoading,
                    enabled = enablePullToRefresh,
                    onRefresh = {
                        coroutineScope.emitGlobalEvent(
                            ForumThreadListUiEvent.Refresh(
                                currentThreadListType,
                                getSortType(
                                    context,
                                    forumName
                                )
                            )
                        )
                        isFakeLoading = true
                    }
                ) {
                    val headerNestedScrollConnection = remember {
                        object : NestedScrollConnection {
                            override fun onPreScroll(
                                available: Offset,
                                source: NestedScrollSource,
                            ): Offset {
                                if (available.y < 0 || (available.y > 0 && heightOffset < -headerHeight)) {
                                    val prevHeightOffset = heightOffset
                                    heightOffset = if (available.y < 0)
                                        max(heightOffset + available.y, -headerHeight - tabsHeight)
                                    else min(heightOffset + available.y, -headerHeight)
                                    return Offset(0f, heightOffset - prevHeightOffset)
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

                    Box(
                        modifier = Modifier
                            .padding(contentPadding)
                            .nestedScroll(headerNestedScrollConnection)
                    ) {
                        Column {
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
                                            headerHeight = it.height.toFloat()
                                        }
                                ) {
                                    forumInfo?.let { holder ->
                                        ForumHeader(
                                            forumInfoImmutableHolder = holder,
                                            onOpenForumInfo = {
                                                navigator.navigate(
                                                    ForumDetailPageDestination(
                                                        forumId = holder.get { this.id },
                                                        memberCount = holder.get { member_num },
                                                        threadCount = holder.get { thread_num }
                                                    )
                                                )
                                            },
                                            onBtnClick = {
                                                val (forum) = holder
                                                when {
                                                    forum.is_like != 1 -> viewModel.send(
                                                        ForumUiIntent.Like(
                                                            forum.id,
                                                            forum.name,
                                                            tbs ?: account!!.tbs
                                                        )
                                                    )

                                                    forum.sign_in_info?.user_info?.is_sign_in != 1 -> {
                                                        viewModel.send(
                                                            ForumUiIntent.SignIn(
                                                                forum.id,
                                                                forum.name,
                                                                tbs ?: account!!.tbs
                                                            )
                                                        )
                                                    }
                                                }
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(16.dp)
                                        )
                                    }
                                }
                            }

                            val colors = androidx.compose.material3.MaterialTheme.colorScheme
                            val tabTextStyle = androidx.compose.material3.MaterialTheme.typography.labelLarge

                            Box(Modifier.height(with(density) {
                                (tabsHeight + min(0f, headerHeight + heightOffset)).coerceAtLeast(0f).toDp()
                            }).clipToBounds()) {
                            Box(Modifier.wrapContentHeight(Alignment.Bottom, unbounded = true)
                                .onSizeChanged { tabsHeight = it.height.toFloat() }) {
                            ScrollableTabRow(
                                selectedTabIndex = currentPage,
                                indicator = { tabPositions -> PagerTabIndicator(pagerState = pagerState, tabPositions = tabPositions) },
                                divider = {},
                                backgroundColor = Color.Transparent,
                                contentColor = ExtendedTheme.colors.primary,
                                edgePadding = 0.dp,
                                modifier = Modifier
                                    .padding(horizontal = 16.dp, vertical = 4.dp)
                                    .then(if (glassForum) Modifier else Modifier
                                        .clip(com.huanchengfly.tieba.post.ui.theme.flow.FlowShapes.pill)
                                        .background(colors.surfaceContainer))
                                    .wrapContentWidth(align = Alignment.Start)
                            ) {
                                var currentSortType by remember {
                                    mutableIntStateOf(
                                        getSortType(
                                            context,
                                            forumName
                                        )
                                    )
                                }
                                if (hasHotTab) {
                                    Tab(
                                        selected = currentPage == hotIndex,
                                        onClick = {
                                            coroutineScope.launch {
                                                pagerMotion.select(pagerState, hotIndex)
                                            }
                                        },
                                        selectedContentColor = colors.primary,
                                        unselectedContentColor = colors.onSurfaceVariant
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .height(48.dp)
                                                .padding(horizontal = 16.dp)
                                        ) {
                                            Text(
                                                text = stringResource(id = R.string.tab_forum_hot),
                                                style = tabTextStyle
                                            )
                                        }
                                    }
                                }
                                TabClickMenu(
                                    selected = currentPage == latestIndex,
                                    onClick = {
                                        coroutineScope.launch {
                                            pagerMotion.select(pagerState, latestIndex)
                                        }
                                    },
                                    text = {
                                        Text(
                                            text = stringResource(id = R.string.tab_forum_latest),
                                            style = tabTextStyle
                                        )
                                    },
                                    menuContent = {
                                        ListSinglePicker(
                                            itemTitles = persistentListOf(
                                                stringResource(id = R.string.title_sort_by_reply),
                                                stringResource(id = R.string.title_sort_by_send),
                                                stringResource(id = R.string.title_sort_only_followed)
                                            ),
                                            itemValues = persistentListOf(0, 1, 2),
                                            selectedPosition = currentSortType,
                                            onItemSelected = { _, _, value, changed ->
                                                if (changed) {
                                                    currentSortType = value
                                                    coroutineScope.launch {
                                                        setSortType(context, forumName, value)
                                                        emitGlobalEvent(
                                                            ForumThreadListUiEvent.Refresh(
                                                                ForumThreadListType.Latest,
                                                                value
                                                            )
                                                        )
                                                    }
                                                }
                                                dismiss()
                                            }
                                        )
                                    },
                                    selectedContentColor = colors.primary,
                                    unselectedContentColor = colors.onSurfaceVariant
                                )
                                Tab(
                                    selected = currentPage == goodIndex,
                                    onClick = {
                                        coroutineScope.launch {
                                            pagerMotion.select(pagerState, goodIndex)
                                        }
                                    },
                                    selectedContentColor = colors.primary,
                                    unselectedContentColor = colors.onSurfaceVariant
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .height(48.dp)
                                            .padding(horizontal = 16.dp)
                                    ) {
                                        Text(
                                            text = stringResource(id = R.string.tab_forum_good),
                                            style = tabTextStyle
                                        )
                                    }
                                }
                                generalTabs.forEach { tab ->
                                    val tabIndex = generalStart + generalTabs.indexOf(tab)
                                    var currentSortIndex by remember(tab.tabId) {
                                        mutableIntStateOf(0)
                                    }
                                    if (tab.sort_menu.isNotEmpty()) {
                                        TabClickMenu(
                                            selected = currentPage == tabIndex,
                                            onClick = {
                                                coroutineScope.launch {
                                                    pagerMotion.select(pagerState, tabIndex)
                                                }
                                            },
                                            text = {
                                                Text(
                                                    text = tab.tabName,
                                                    style = tabTextStyle
                                                )
                                            },
                                            menuContent = {
                                                ListSinglePicker(
                                                    itemTitles = tab.sort_menu.map { it.text }.toImmutableList(),
                                                    itemValues = tab.sort_menu.map { it.source_id }.toImmutableList(),
                                                    selectedPosition = currentSortIndex,
                                                    onItemSelected = { position, _, value, changed ->
                                                        if (changed) {
                                                            currentSortIndex = position
                                                            coroutineScope.launch {
                                                                emitGlobalEvent(GeneralTabListUiEvent.Refresh(sortType = value))
                                                            }
                                                        }
                                                        dismiss()
                                                    }
                                                )
                                            },
                                            selectedContentColor = colors.primary,
                                            unselectedContentColor = colors.onSurfaceVariant
                                        )
                                    } else {
                                        Tab(
                                            selected = currentPage == tabIndex,
                                            onClick = {
                                                coroutineScope.launch {
                                                    pagerMotion.select(pagerState, tabIndex)
                                                }
                                            },
                                            selectedContentColor = colors.primary,
                                            unselectedContentColor = colors.onSurfaceVariant
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier
                                                    .height(48.dp)
                                                    .padding(horizontal = 16.dp)
                                            ) {
                                                Text(
                                                    text = tab.tabName,
                                                    style = tabTextStyle
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            }
                            }
                            if (forumInfo != null) {
                                LazyLoadHorizontalPager(
                                    state = pagerState,
                                    modifier = Modifier.fillMaxSize().graphicsLayer { alpha = pagerMotion.alpha },
                                    key = { it },
                                    verticalAlignment = Alignment.Top,
                                    userScrollEnabled = true,
                                ) { pageIndex ->
                                    when {
                                        hasHotTab && pageIndex == hotIndex -> ForumThreadListPage(
                                            forumId = forumInfo!!.get { id },
                                            forumName = forumInfo!!.get { name },
                                            type = ForumThreadListType.Hot,
                                            lazyListState = hotListState
                                        )
                                        pageIndex == latestIndex -> ForumThreadListPage(
                                            forumId = forumInfo!!.get { id },
                                            forumName = forumInfo!!.get { name },
                                            type = ForumThreadListType.Latest,
                                            lazyListState = latestListState
                                        )
                                        pageIndex == goodIndex -> ForumThreadListPage(
                                            forumId = forumInfo!!.get { id },
                                            forumName = forumInfo!!.get { name },
                                            type = ForumThreadListType.Good,
                                            lazyListState = goodListState
                                        )
                                        else -> {
                                            val tabIndex = pageIndex - generalStart
                                            if (tabIndex in generalTabs.indices) {
                                                GeneralTabListPage(
                                                    forumId = forumInfo!!.get { id },
                                                    forumName = forumInfo!!.get { name },
                                                    navTabInfo = generalTabs[tabIndex],
                                                    viewModel = pageViewModel(key = "general_tab_$tabIndex"),
                                                )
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
    }
}

@Composable
fun LoadingPlaceholder(
    forumName: String
) {
    val context = LocalContext.current

    MyScaffold(
        backgroundColor = androidx.compose.material.MaterialTheme.colors.background,
        modifier = Modifier
            .fillMaxSize(),
        topBar = {
            ForumToolbar(
                forumName = forumName,
                showTitle = false,
                menuContent = {
                    PlatformMenuItem(
                        onClick = {
                            shareForum(context, forumName)
                            dismiss()
                        }
                    ) {
                        MenuLabel(R.string.title_share)
                    }
                }
            )
        }
    ) { contentPadding ->
        Column(
            modifier = Modifier.padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ForumHeaderPlaceholder(
                forumName = forumName,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            )
            Row(modifier = Modifier.height(48.dp)) {
                persistentListOf(
                    stringResource(id = R.string.tab_forum_latest),
                    stringResource(id = R.string.tab_forum_good),
                ).fastForEach {
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = it,
                            modifier = Modifier.placeholder(
                                visible = true,
                                color = MaterialTheme.colors.onSurface.copy(alpha = 0.08f),
                                highlight = PlaceholderHighlight.shimmer(),
                            ),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.sp,
                            style = MaterialTheme.typography.button,
                        )
                    }
                }
            }
            repeat(4) {
                FeedCardPlaceholder()
            }
        }
    }
}

@Composable
private fun BackNavigationIconPlaceholder() {
    IconButton(
        onClick = {},
        enabled = false,
        modifier = Modifier.alpha(0f)
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = null
        )
    }
}

@Composable
private fun ForumToolbar(
    forumName: String,
    showTitle: Boolean,
    shortcutAction: @Composable () -> Unit = {},
    menuContent: @Composable (MenuScope.() -> Unit)? = null,
    forumId: Long? = null,
) {
    val navigator = LocalNavigator.current
    Toolbar(
        title = {
            if (showTitle) Text(
                text = stringResource(
                    id = R.string.title_forum,
                    forumName
                ),
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
        },
        navigationIcon = {
            BackNavigationIcon(onBackPressed = {
                val navigateUp =
                    navigator.navigateUp()
            })
        },
        actions = {
            shortcutAction()
            if (forumId != null) {
                var lastClickTime by remember { mutableLongStateOf(0L) }
                IconButton(
                    onClick = {
                        val currentTime = System.currentTimeMillis()
                        val delayMillis = 500L
                        if (currentTime - lastClickTime >= delayMillis) {
                            navigator.navigate(ForumSearchPostPageDestination(forumName, forumId))
                        }
                        lastClickTime = currentTime
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = stringResource(id = R.string.btn_search_in_forum)
                    )
                }
            }
            Box {
                if (menuContent != null) {
                    val menuState = rememberMenuState()
                    ClickMenu(
                        menuContent = menuContent,
                        menuState = menuState,
                        triggerShape = CircleShape
                    ) {
                        Box(
                            modifier = Modifier.size(48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = stringResource(id = R.string.btn_more)
                            )
                        }
                    }
                }
            }
        }
    )
}

@Composable
private fun RowScope.StatCardItem(
    statNum: Int,
    statText: String
) {
    Column(
        modifier = Modifier.weight(1f),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = statNum.getShortNumString(),
            fontSize = 20.sp,
            fontFamily = FontFamily(
                Typeface.createFromAsset(
                    LocalContext.current.assets,
                    "bebas.ttf"
                )
            ),
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = statText,
            fontSize = 12.sp,
            color = ExtendedTheme.colors.textSecondary
        )
    }
}
