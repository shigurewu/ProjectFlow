package com.huanchengfly.tieba.post.ui.page.forum.detail

import com.huanchengfly.tieba.post.ui.theme.flow.platformFling
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.FlowGlassShapes
import com.huanchengfly.tieba.post.ui.theme.flow.FlowShapes
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.api.models.protos.PbContent
import com.huanchengfly.tieba.post.api.models.protos.RecommendForumInfo
import com.huanchengfly.tieba.post.api.models.protos.plainText
import com.huanchengfly.tieba.post.arch.ImmutableHolder
import com.huanchengfly.tieba.post.arch.collectPartialAsState
import com.huanchengfly.tieba.post.arch.getOrNull
import com.huanchengfly.tieba.post.arch.pageViewModel
import com.huanchengfly.tieba.post.arch.wrapImmutable
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.common.theme.compose.TiebaLiteTheme
import com.huanchengfly.tieba.post.ui.widgets.compose.Avatar
import com.huanchengfly.tieba.post.ui.widgets.compose.BackNavigationIcon
import com.huanchengfly.tieba.post.ui.widgets.compose.Chip
import com.huanchengfly.tieba.post.ui.widgets.compose.Container
import com.huanchengfly.tieba.post.ui.widgets.compose.ErrorScreen
import com.huanchengfly.tieba.post.ui.widgets.compose.HorizontalDivider
import com.huanchengfly.tieba.post.ui.widgets.compose.LazyLoad
import com.huanchengfly.tieba.post.ui.widgets.compose.MyScaffold
import com.huanchengfly.tieba.post.ui.widgets.compose.Sizes
import com.huanchengfly.tieba.post.ui.widgets.compose.TitleCentredToolbar
import com.huanchengfly.tieba.post.ui.widgets.compose.states.StateScreen
import com.huanchengfly.tieba.post.utils.StringUtil.getShortNumString
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator

@Destination
@Composable
fun ForumDetailPage(
    forumId: Long,
    navigator: DestinationsNavigator,
    memberCount: Int = 0,
    threadCount: Int = 0,
    viewModel: ForumDetailViewModel = pageViewModel(),
) {
    LazyLoad(loaded = viewModel.initialized) {
        viewModel.send(ForumDetailUiIntent.Load(forumId))
        viewModel.initialized = true
    }

    val isLoading by viewModel.uiState.collectPartialAsState(
        prop1 = ForumDetailUiState::isLoading,
        initial = true
    )
    val error by viewModel.uiState.collectPartialAsState(
        prop1 = ForumDetailUiState::error,
        initial = null
    )
    val forumInfo by viewModel.uiState.collectPartialAsState(
        prop1 = ForumDetailUiState::forumInfo,
        initial = null
    )

    val isEmpty by remember {
        derivedStateOf { forumInfo == null }
    }
    val isError by remember {
        derivedStateOf { error != null }
    }

    StateScreen(
        isEmpty = isEmpty,
        isError = isError,
        isLoading = isLoading,
        onReload = {
            viewModel.send(ForumDetailUiIntent.Load(forumId))
        },
        errorScreen = {
            ErrorScreen(error = error.getOrNull())
        },
        modifier = Modifier.fillMaxSize(),
    ) {
        MyScaffold(
            topBar = {
                TitleCentredToolbar(
                    title = {
                        Text(text = stringResource(id = R.string.title_forum_info))
                    },
                    navigationIcon = {
                        BackNavigationIcon {
                            navigator.navigateUp()
                        }
                    }
                )
            }
        ) { paddingValues ->
            Container(modifier = Modifier.padding(paddingValues)) {
                forumInfo?.let {
                    ForumDetailContent(
                        forumInfo = it,
                        memberCount = memberCount,
                        threadCount = threadCount,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun ForumDetailContent(
    forumInfo: ImmutableHolder<RecommendForumInfo>,
    memberCount: Int = 0,
    threadCount: Int = 0,
    modifier: Modifier = Modifier,
) {
    val intro = remember(forumInfo) {
        forumInfo.get { content.plainText }
    }
    val colors = androidx.compose.material3.MaterialTheme.colorScheme
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val title = stringResource(R.string.title_forum, forumInfo.get { forum_name })
    val stats = listOf(
        stringResource(R.string.text_stat_follow) to (memberCount.takeIf { it > 0 } ?: forumInfo.get { member_count }),
        stringResource(R.string.text_stat_threads) to (threadCount.takeIf { it > 0 } ?: forumInfo.get { thread_count })
    )
    val description = listOf(forumInfo.get { slogan }, intro).filter { it.isNotBlank() }.distinct()
    Column(modifier.verticalScroll(rememberScrollState(), flingBehavior = platformFling()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        if (glass) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Avatar(data = forumInfo.get { avatar }, size = 64.dp, contentDescription = null)
                Text(title, color = colors.onSurface, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            Column(Modifier.fillMaxWidth().clip(FlowGlassShapes.group).background(colors.surfaceContainer)) {
                stats.forEachIndexed { index, (label, count) ->
                    if (index > 0) androidx.compose.material3.HorizontalDivider(
                        Modifier.padding(start = 16.dp), thickness = 0.5.dp, color = colors.outlineVariant)
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(label, Modifier.weight(1f), color = colors.onSurface)
                        Text(count.getShortNumString(), color = colors.onSurfaceVariant)
                    }
                }
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Avatar(data = forumInfo.get { avatar }, size = Sizes.Large, contentDescription = null)
                Text(title, style = androidx.compose.material3.MaterialTheme.typography.headlineSmall, color = colors.onSurface)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                stats.forEach { (label, count) ->
                    Column(Modifier.weight(1f).clip(FlowShapes.item).background(colors.secondaryContainer).padding(16.dp)) {
                        Text(count.getShortNumString(), color = colors.onSecondaryContainer,
                            style = androidx.compose.material3.MaterialTheme.typography.headlineSmall)
                        Text(label, color = colors.onSecondaryContainer, fontSize = 13.sp)
                    }
                }
            }
        }
        if (description.isNotEmpty()) {
            Text(stringResource(R.string.title_forum_intro), color = if (glass) colors.onSurfaceVariant else colors.primary,
                fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Column(Modifier.fillMaxWidth().clip(if (glass) FlowGlassShapes.group else FlowShapes.item)
                .background(colors.surfaceContainer).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                description.forEach { Text(it, color = colors.onSurface, style = MaterialTheme.typography.body1) }
            }
        }
    }
}

@Preview("ForumDetailPage", backgroundColor = 0xFFFFFFFF, showBackground = true)
@Composable
fun PreviewForumDetailPage() {
    TiebaLiteTheme {
        ForumDetailContent(
            forumInfo = RecommendForumInfo(
                forum_name = "minecraft",
                slogan = "位于百度贴吧的像素点之家",
                content = listOf(
                    PbContent(
                        type = 0,
                        text = "minecraft……",
                    )
                ),
                member_count = 2520287,
                thread_count = 31531580
            ).wrapImmutable(),
            modifier = Modifier.fillMaxWidth()
        )
    }
}