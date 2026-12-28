package com.huanchengfly.tieba.post.ui.page.settings.meme

import com.huanchengfly.tieba.post.ui.widgets.compose.FlowSegmentedPill
import com.huanchengfly.tieba.post.ui.widgets.compose.FlowSegment
import com.huanchengfly.tieba.post.ui.theme.flow.FlowSpacing
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.graphics.graphicsLayer

import com.huanchengfly.tieba.post.ui.theme.flow.platformFling

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import com.huanchengfly.tieba.post.ui.widgets.compose.PlatformLoading
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.FlowShapes
import com.huanchengfly.tieba.post.ui.theme.flow.FlowGlassShapes
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.panpf.sketch.compose.AsyncImage
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.arch.collectPartialAsState
import com.huanchengfly.tieba.post.arch.pageViewModel
import com.huanchengfly.tieba.post.models.database.MemeEmoticon
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.widgets.compose.BackNavigationIcon
import com.huanchengfly.tieba.post.ui.widgets.compose.ConfirmDialog
import com.huanchengfly.tieba.post.ui.widgets.compose.MyScaffold
import com.huanchengfly.tieba.post.ui.widgets.compose.TitleCentredToolbar
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberDialogState
import com.huanchengfly.tieba.post.ui.widgets.compose.states.StateScreen
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Destination
@Composable
fun MemeEmoticonPage(
    viewModel: MemeEmoticonViewModel = pageViewModel<MemeEmoticonUiIntent, MemeEmoticonViewModel>(
        listOf(MemeEmoticonUiIntent.Load)
    ),
    navigator: DestinationsNavigator,
) {
    val isLoggedIn by viewModel.uiState.collectPartialAsState(
        prop1 = MemeEmoticonUiState::isLoggedIn,
        initial = false
    )
    val isLoading by viewModel.uiState.collectPartialAsState(
        prop1 = MemeEmoticonUiState::isLoading,
        initial = true
    )
    val isSyncing by viewModel.uiState.collectPartialAsState(
        prop1 = MemeEmoticonUiState::isSyncing,
        initial = false
    )
    val memes by viewModel.uiState.collectPartialAsState(
        prop1 = MemeEmoticonUiState::memes,
        initial = persistentListOf()
    )

    var pendingDelete by remember { mutableStateOf<MemeEmoticon?>(null) }
    val deleteDialogState = rememberDialogState()

    val collectList = remember(memes) {
        memes.filter { it.type == MemeEmoticon.TYPE_COLLECT }
    }
    val diyList = remember(memes) {
        memes.filter { it.type == MemeEmoticon.TYPE_DIY }
    }

    ConfirmDialog(
        dialogState = deleteDialogState,
        onConfirm = {
            pendingDelete?.let { viewModel.send(MemeEmoticonUiIntent.Remove(it.picId, it.type)) }
            pendingDelete = null
        },
        onCancel = { pendingDelete = null },
        onDismiss = { pendingDelete = null },
        title = { Text(text = stringResource(id = R.string.title_delete_meme)) },
    ) {
        Text(text = stringResource(id = R.string.tip_delete_meme))
    }

    MyScaffold(
        backgroundColor = com.huanchengfly.tieba.post.ui.page.settings.components.settingsCanvas,
        topBar = {
            TitleCentredToolbar(
                title = {
                    Text(
                        text = stringResource(id = R.string.title_meme_emoticon),
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.h6
                    )
                },
                navigationIcon = {
                    BackNavigationIcon(onBackPressed = { navigator.navigateUp() })
                },
                actions = {
                    if (isLoggedIn) {
                        if (isSyncing) {
                            PlatformLoading(
                                modifier = Modifier
                                    .padding(end = 16.dp)
                                    .size(20.dp),
                                strokeWidth = 2.dp,
                                color = ExtendedTheme.colors.primary
                            )
                        } else {
                            IconButton(onClick = { viewModel.send(MemeEmoticonUiIntent.Sync) }) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = stringResource(id = R.string.desc_sync)
                                )
                            }
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
            if (!isLoggedIn) {
                StateScreen(
                    isEmpty = true,
                    isError = false,
                    isLoading = false,
                    modifier = Modifier.fillMaxSize(),
                    emptyScreen = {
                        Text(
                            text = stringResource(id = R.string.tip_login_first),
                            style = MaterialTheme.typography.body1,
                            color = ExtendedTheme.colors.textSecondary
                        )
                    }
                ) {}
            } else {
                val coroutineScope = rememberCoroutineScope()
                val pagerMotion = com.huanchengfly.tieba.post.ui.theme.flow.rememberFlowPagerMotion()
                val pagerState = rememberPagerState { 2 }
                FlowSegmentedPill(
                    segments = listOf(
                        FlowSegment(stringResource(R.string.title_meme_collect)),
                        FlowSegment(stringResource(R.string.title_meme_diy)),
                    ),
                    selectedIndex = pagerState.currentPage,
                    onSelect = { index -> coroutineScope.launch { pagerMotion.select(pagerState, index) } },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = FlowSpacing.gutter),
                    verticalInset = FlowSpacing.small,
                    pagerPosition = { pagerState.currentPage + pagerState.currentPageOffsetFraction },
                )
                HorizontalPager(
                    state = pagerState,
                    flingBehavior = com.huanchengfly.tieba.post.ui.theme.flow.platformPagerFling(pagerState),
                    modifier = Modifier.weight(1f).graphicsLayer { alpha = pagerMotion.alpha },
                    key = { it },
                ) { page ->
                    val list = if (page == 0) collectList else diyList
                    StateScreen(
                        isEmpty = list.isEmpty(),
                        isError = false,
                        isLoading = isLoading,
                        modifier = Modifier.fillMaxSize(),
                        onReload = { viewModel.send(MemeEmoticonUiIntent.Sync) },
                        clickToReload = true,
                    ) {
                        val glass = LocalFlowDesign.current == FlowDesign.Glass
                        val gap = if (glass) FlowSpacing.small else FlowSpacing.medium
                        LazyVerticalGrid(
                            flingBehavior = platformFling(),
                            columns = GridCells.Adaptive(if (glass) 72.dp else 80.dp),
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = FlowSpacing.gutter),
                            contentPadding = PaddingValues(vertical = FlowSpacing.medium),
                            verticalArrangement = Arrangement.spacedBy(gap),
                            horizontalArrangement = Arrangement.spacedBy(gap),
                        ) {
                            items(list, key = { it.id }) { item ->
                                MemeEmoticonItem(
                                    item = item,
                                    onLongClick = {
                                        pendingDelete = item
                                        deleteDialogState.show = true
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MemeEmoticonItem(
    item: MemeEmoticon,
    onLongClick: () -> Unit,
) {
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val colors = androidx.compose.material3.MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(if (glass) FlowGlassShapes.control else FlowShapes.item)
            .background(if (glass) colors.surfaceContainer else colors.secondaryContainer)
            .combinedClickable(
                onClick = {},
                onLongClick = onLongClick
            ),
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            imageUri = item.thumbnail?.takeIf { it.isNotEmpty() } ?: item.picUrl,
            contentDescription = stringResource(id = R.string.emoticon, ""),
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
        )
    }
}
