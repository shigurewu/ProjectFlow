package com.huanchengfly.tieba.post.ui.page.history

import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.clipToBounds
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.GlassSymbols

import com.huanchengfly.tieba.post.utils.AccountUtil
import com.huanchengfly.tieba.post.utils.AccountUtil.LocalAccount
import com.huanchengfly.tieba.post.utils.localDataOwner
import com.huanchengfly.tieba.post.ui.widgets.compose.ConfirmDialog
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberDialogState
import kotlinx.coroutines.CancellationException
import androidx.compose.runtime.key
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.rememberScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.arch.emitGlobalEvent
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.page.ProvideNavigator
import com.huanchengfly.tieba.post.ui.page.history.list.HistoryListPage
import com.huanchengfly.tieba.post.ui.page.history.list.HistoryListUiEvent
import com.huanchengfly.tieba.post.ui.widgets.compose.BackNavigationIcon
import com.huanchengfly.tieba.post.ui.widgets.compose.MyScaffold
import com.huanchengfly.tieba.post.ui.widgets.compose.FlowSegment
import com.huanchengfly.tieba.post.ui.widgets.compose.FlowSegmentedPill
import com.huanchengfly.tieba.post.ui.widgets.compose.TitleCentredToolbar
import com.huanchengfly.tieba.post.utils.HistoryUtil
import com.ramcosta.composedestinations.annotation.DeepLink
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Destination(
    deepLinks = [
        DeepLink(uriPattern = "tblite://history")
    ]
)
@Composable
fun HistoryPage(
    navigator: DestinationsNavigator
) {
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val pagerMotion = com.huanchengfly.tieba.post.ui.theme.flow.rememberFlowPagerMotion()
    val pagerState = rememberPagerState { 2 }
    val owner = localDataOwner(LocalAccount.current?.uid)
    key(owner) {
        val coroutineScope = rememberCoroutineScope()
        val scaffoldState = rememberScaffoldState()
        val context = LocalContext.current
        val confirmClear = rememberDialogState()
        ConfirmDialog(
            dialogState = confirmClear,
            title = { Text(stringResource(R.string.title_history_delete)) },
            content = { Text(stringResource(R.string.message_clear_browsing_history)) },
            onConfirm = {
                if (localDataOwner(AccountUtil.currentAccount?.uid) == owner) coroutineScope.launch {
                    try {
                        HistoryUtil.deleteAll(owner)
                        if (localDataOwner(AccountUtil.currentAccount?.uid) == owner) {
                            emitGlobalEvent(HistoryListUiEvent.DeleteAll)
                            scaffoldState.snackbarHostState.showSnackbar(context.getString(R.string.toast_clear_success))
                        }
                    } catch (error: CancellationException) {
                        throw error
                    } catch (error: Exception) {
                        scaffoldState.snackbarHostState.showSnackbar(context.getString(R.string.toast_clear_failure, error.localizedMessage.orEmpty()))
                    }
                }
            },
        )
        MyScaffold(
            backgroundColor = if (glass) androidx.compose.material3.MaterialTheme.colorScheme.background.copy(alpha = 1f)
                else MaterialTheme.colors.background,
            scaffoldState = scaffoldState,
            topBar = {
                TitleCentredToolbar(
                    title = {
                        Text(
                            text = stringResource(id = R.string.title_history),
                            fontWeight = FontWeight.Bold, style = MaterialTheme.typography.h6
                        )
                    },
                    navigationIcon = {
                        BackNavigationIcon(onBackPressed = { navigator.navigateUp() })
                    },
                    actions = {
                        IconButton(onClick = { confirmClear.show() }) {
                            Icon(
                                imageVector = if (glass) GlassSymbols.trash() else Icons.Outlined.Delete,
                                contentDescription = stringResource(id = R.string.title_history_delete),
                                tint = ExtendedTheme.colors.onTopBar
                            )
                        }
                    },
                    content = {
                        FlowSegmentedPill(
                            first = FlowSegment(stringResource(R.string.title_history_thread)),
                            second = FlowSegment(stringResource(R.string.title_history_forum)),
                            selectedIndex = pagerState.currentPage,
                            onSelect = { index -> coroutineScope.launch { pagerMotion.select(pagerState, index) } },
                            modifier = Modifier.align(Alignment.CenterHorizontally).width(224.dp),
                            verticalInset = 5.dp,
                            pagerPosition = { pagerState.currentPage + pagerState.currentPageOffsetFraction },
                        )
                    }
                )
            }
        ) {
            ProvideNavigator(navigator = navigator) {
                HorizontalPager(
                    state = pagerState,
                    flingBehavior = com.huanchengfly.tieba.post.ui.theme.flow.platformPagerFling(pagerState),
                    modifier = Modifier.fillMaxSize().clipToBounds().graphicsLayer { alpha = pagerMotion.alpha },
                    key = { it },
                    verticalAlignment = Alignment.Top,
                    userScrollEnabled = true,
                ) {
                    if (it == 0) {
                        HistoryListPage(type = HistoryUtil.TYPE_THREAD)
                    } else {
                        HistoryListPage(type = HistoryUtil.TYPE_FORUM)
                    }
                }
            }
        }
    }
}
