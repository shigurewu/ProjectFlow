package com.huanchengfly.tieba.post.ui.page.main.notifications.list
import com.huanchengfly.tieba.post.utils.AccountUtil.LocalAccount
import com.huanchengfly.tieba.post.ui.widgets.compose.EmptyState
import com.huanchengfly.tieba.post.ui.widgets.compose.EmptyIllustration
import com.huanchengfly.tieba.post.ui.widgets.compose.Button
import com.huanchengfly.tieba.post.ui.page.destinations.LoginPageDestination
import com.huanchengfly.tieba.post.services.NotifyJobService
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.LaunchedEffect
import android.content.Context
import android.app.NotificationManager
import androidx.compose.foundation.layout.fillMaxSize

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import com.huanchengfly.tieba.post.ui.theme.flow.*
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.huanchengfly.tieba.post.api.models.MessageListBean
import com.huanchengfly.tieba.post.arch.collectPartialAsState
import com.huanchengfly.tieba.post.arch.pageViewModel
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.page.LocalNavigator
import com.huanchengfly.tieba.post.ui.page.destinations.SubPostsPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.ThreadPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.UserProfilePageDestination
import com.huanchengfly.tieba.post.ui.page.main.LocalMainBottomInsets
import com.huanchengfly.tieba.post.ui.widgets.compose.Avatar
import com.huanchengfly.tieba.post.ui.widgets.compose.BlockTip
import com.huanchengfly.tieba.post.ui.widgets.compose.BlockableContent
import com.huanchengfly.tieba.post.ui.widgets.compose.Container
import com.huanchengfly.tieba.post.ui.widgets.compose.EmoticonText
import com.huanchengfly.tieba.post.ui.widgets.compose.LazyLoad
import com.huanchengfly.tieba.post.ui.widgets.compose.LoadMoreLayout
import com.huanchengfly.tieba.post.ui.widgets.compose.MyLazyColumn
import com.huanchengfly.tieba.post.ui.widgets.compose.FlowRefreshBox
import com.huanchengfly.tieba.post.ui.widgets.compose.Sizes
import com.huanchengfly.tieba.post.utils.DateTimeUtils
import com.huanchengfly.tieba.post.utils.StringUtil
import kotlinx.collections.immutable.persistentListOf

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun NotificationsListPage(
    type: NotificationsType,
    viewModel: NotificationsListViewModel = when (type) {
        NotificationsType.ReplyMe -> pageViewModel<NotificationsListUiIntent, ReplyMeListViewModel>()
        NotificationsType.AtMe -> pageViewModel<NotificationsListUiIntent, AtMeListViewModel>()
        NotificationsType.AgreeMe -> pageViewModel<NotificationsListUiIntent, AgreeMeListViewModel>()
    }
) {
    val account = LocalAccount.current
    val loggedIn = account != null
    var wasLoggedIn by remember { mutableStateOf(loggedIn) }
    LaunchedEffect(account?.uid) {
        if (loggedIn && !wasLoggedIn) viewModel.send(NotificationsListUiIntent.Refresh)
        wasLoggedIn = loggedIn
    }
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        val notifications = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notifications.cancel(NotifyJobService.ID_REPLY)
        notifications.cancel(NotifyJobService.ID_AT)
    }
    LazyLoad(loaded = viewModel.initialized) {
        if (loggedIn) viewModel.send(NotificationsListUiIntent.Refresh)
        viewModel.initialized = true
    }
    val navigator = LocalNavigator.current
    val isRefreshing by viewModel.uiState.collectPartialAsState(
        prop1 = NotificationsListUiState::isRefreshing,
        initial = false
    )
    val isLoadingMore by viewModel.uiState.collectPartialAsState(
        prop1 = NotificationsListUiState::isLoadingMore,
        initial = false
    )
    val hasMore by viewModel.uiState.collectPartialAsState(
        prop1 = NotificationsListUiState::hasMore,
        initial = true
    )
    val data by viewModel.uiState.collectPartialAsState(
        prop1 = NotificationsListUiState::data,
        initial = persistentListOf()
    )
    val currentPage by viewModel.uiState.collectPartialAsState(
        prop1 = NotificationsListUiState::currentPage,
        initial = 1
    )
    val pullRefreshState = rememberPullRefreshState(
        refreshing = isRefreshing,
        onRefresh = { viewModel.send(NotificationsListUiIntent.Refresh) }
    )
    val lazyListState = rememberLazyListState()
    FlowRefreshBox(pullRefreshState, isRefreshing, showIndicator = loggedIn && data.isNotEmpty(),
        modifier = Modifier.pullRefresh(pullRefreshState)
    ) {
        when {
            // 空态统一用外层 Box 居中：EmptyState 内容块宽 0.9 屏宽，直接放会贴左
            !loggedIn -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 160.dp),
                contentAlignment = Alignment.Center,
            ) {
                EmptyState(
                    title = stringResource(id = R.string.title_empty_login),
                    subtitle = stringResource(id = R.string.notifications_empty_login_subtitle),
                    illustration = EmptyIllustration.Notifications,
                    modifier = Modifier.fillMaxWidth(),
                    actions = {
                        Button(
                            onClick = { navigator.navigate(LoginPageDestination) },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(text = stringResource(id = R.string.button_login))
                        }
                    },
                )
            }

            data.isEmpty() && !isRefreshing -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 160.dp),
                contentAlignment = Alignment.Center,
            ) {
                EmptyState(
                    title = stringResource(id = R.string.notifications_empty_title),
                    subtitle = stringResource(id = R.string.notifications_empty_subtitle),
                    illustration = EmptyIllustration.Notifications,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            else -> LoadMoreLayout(
            isLoading = isLoadingMore,
            onLoadMore = { viewModel.send(NotificationsListUiIntent.LoadMore(currentPage + 1)) },
            loadEnd = !hasMore,
            lazyListState = lazyListState,
            // 真悬浮底栏胶囊浮于内容之上,加载提示胶囊需停在呼吸位上(经典贴底模式为 0)
            indicatorBottomInset = LocalMainBottomInsets.current,
        ) {
            MyLazyColumn(
                contentPadding = PaddingValues(
                    top = 4.dp,
                    bottom = 4.dp + LocalMainBottomInsets.current
                ),
                state = lazyListState,
            ) {
                itemsIndexed(
                    items = data,
                    key = { index, row -> "${row.info.threadId}_${row.info.postId}_${row.info.replyer?.id}_$index" },
                ) { _, (info, blocked) ->
                    Container {
                        BlockableContent(
                            blocked = blocked,
                            blockedTip = {
                                BlockTip {
                                    Text(
                                        text = stringResource(id = R.string.tip_blocked_message)
                                    )
                                }
                            },
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                NotificationMessageItem(
                                    info = info,
                                    type = type,
                                    onClick = {
                                        val threadId = info.threadId?.toLongOrNull()
                                        val postId = info.postId?.toLongOrNull()
                                        if (threadId != null && postId != null) {
                                            if (info.isFloor == "1") {
                                                navigator.navigate(
                                                    SubPostsPageDestination(
                                                        threadId = threadId,
                                                        // quotePid 引用不确定，先传 0，在子楼页面获取正确的 postId
                                                        postId = 0,
                                                        subPostId = postId,
                                                        loadFromSubPost = true
                                                    )
                                                )
                                            } else {
                                                navigator.navigate(
                                                    ThreadPageDestination(
                                                        threadId = threadId,
                                                        postId = postId
                                                    )
                                                )
                                            }
                                        }
                                    }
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
/**
 * 贴吧式消息行：头像 + 昵称/时间 → 动作文案 → 内容块 → 吧名。
 * 「赞我的」内容块展示被赞的原回复；「回复我/@我」正文直接展示，引用块单独显示。
 */
@OptIn(ExperimentalMaterialApi::class)
@Composable
private fun NotificationMessageItem(
    info: MessageListBean.MessageInfoBean,
    type: NotificationsType,
    onClick: () -> Unit,
) {
    val context = LocalContext.current
    val navigator = LocalNavigator.current
    val actionText = when (type) {
        NotificationsType.ReplyMe -> stringResource(id = R.string.msg_action_reply_you)
        NotificationsType.AtMe -> stringResource(id = R.string.msg_action_mention_you)
        NotificationsType.AgreeMe -> stringResource(id = R.string.msg_action_agree_you)
    }

    val name = info.replyer?.nameShow?.takeIf { it.isNotBlank() }
        ?: info.replyer?.name?.takeIf { it.isNotBlank() }
        ?: stringResource(R.string.flow_unknown_sender)
    val uid = info.replyer?.id?.toLongOrNull()?.takeIf { it > 0 }
    val time = info.time?.takeIf { it.toLongOrNull() != null }?.let {
        DateTimeUtils.getRelativeTimeString(context, it)
    }.orEmpty()
    val quote = when {
        type == NotificationsType.AgreeMe -> info.content
        type == NotificationsType.ReplyMe && info.isFloor != "1" ->
            stringResource(R.string.text_message_list_item_reply_my_thread, info.title.orEmpty())
        type == NotificationsType.AtMe -> info.quoteContent?.takeIf { it.isNotBlank() } ?: info.title
        else -> info.quoteContent
    }
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val palette = androidx.compose.material3.MaterialTheme.colorScheme
    val typography = androidx.compose.material3.MaterialTheme.typography
    val portrait: @Composable () -> Unit = {
        Box(Modifier.size(FlowSpacing.touch).clip(CircleShape)
            .then(if (uid == null) Modifier else Modifier.clickable(onClickLabel = name) {
                navigator.navigate(UserProfilePageDestination(uid))
            }), contentAlignment = Alignment.Center) {
            if (info.replyer?.portrait.isNullOrBlank()) {
                Box(Modifier.size(FlowSpacing.postAvatar).background(palette.secondaryContainer, CircleShape),
                    contentAlignment = Alignment.Center) {
                    Text(name.take(Character.charCount(name.codePointAt(0))), color = palette.onSecondaryContainer)
                }
            } else {
                Avatar(data = StringUtil.getAvatarUrl(info.replyer?.portrait),
                    size = if (glass) FlowSpacing.control else FlowSpacing.postAvatar,
                    contentDescription = name)
            }
        }
    }
    val body: @Composable () -> Unit = {
        if (type != NotificationsType.AgreeMe && !info.content.isNullOrBlank()) {
            EmoticonText(text = info.content, color = palette.onSurface,
                fontSize = if (glass) typography.bodyLarge.fontSize else typography.bodyMedium.fontSize)
        }
        if (!quote.isNullOrBlank()) {
            if (glass) {
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(FlowSpacing.medium)) {
                    Box(Modifier.width(FlowSpacing.replyRail).fillMaxHeight().background(palette.primary, CircleShape))
                    EmoticonText(text = quote, color = palette.onSurfaceVariant,
                        fontSize = typography.bodyMedium.fontSize, modifier = Modifier.weight(1f))
                }
            } else {
                EmoticonText(text = quote, color = palette.onSurfaceVariant,
                    fontSize = typography.bodyMedium.fontSize,
                    modifier = Modifier.fillMaxWidth().background(palette.surfaceContainerHighest, FlowShapes.control)
                        .padding(FlowSpacing.postPadding))
            }
        }
    }
    val source = info.forumName.orEmpty()
    if (glass) {
        Row(Modifier.fillMaxWidth().background(ExtendedTheme.colors.card).clickable(onClick = onClick)
            .padding(start = FlowSpacing.medium, end = FlowSpacing.gutter, top = FlowSpacing.postPadding),
            horizontalArrangement = Arrangement.spacedBy(FlowSpacing.medium)) {
            portrait()
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(FlowSpacing.small)) {
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(FlowSpacing.medium)) {
                    Text(name, Modifier.weight(1f), style = typography.titleMedium, color = palette.onSurface,
                        fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(time, style = typography.bodySmall, color = palette.onSurfaceVariant)
                }
                Text(listOf(actionText, source).filter { it.isNotBlank() }.joinToString(" · "),
                    style = typography.bodySmall, color = palette.onSurfaceVariant)
                body()
                androidx.compose.material3.HorizontalDivider(Modifier.padding(top = FlowSpacing.medium),
                    color = palette.outlineVariant)
            }
        }
    } else {
        Column(Modifier.fillMaxWidth().padding(horizontal = FlowSpacing.medium, vertical = FlowSpacing.small)
            .clip(LocalFlowListLayout.current.cardShape).background(palette.surfaceContainer).clickable(onClick = onClick)
            .padding(FlowSpacing.postPadding), verticalArrangement = Arrangement.spacedBy(FlowSpacing.medium)) {
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(FlowSpacing.medium)) {
                portrait()
                Column(Modifier.weight(1f)) {
                    Text(name, style = typography.titleSmall, color = palette.onSurface,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(listOf(source, time).filter { it.isNotBlank() }.joinToString(" · "),
                        style = typography.bodySmall, color = palette.onSurfaceVariant,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Text(actionText, Modifier.background(palette.secondaryContainer, FlowShapes.pill)
                    .padding(horizontal = FlowSpacing.medium, vertical = FlowSpacing.small),
                    style = typography.labelMedium, color = palette.onSecondaryContainer)
            }
            body()
        }
    }
}
