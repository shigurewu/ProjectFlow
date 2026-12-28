package com.huanchengfly.tieba.post.ui.page.hottopic.list

import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.MaterialTheme as M3
import com.huanchengfly.tieba.post.ui.theme.flow.FlowShapes
import com.huanchengfly.tieba.post.ui.theme.flow.FlowSpacing
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign
import com.kyant.shapes.RoundedRectangle as ContinuousRoundedRectangle
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.material.Scaffold
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.api.models.protos.topicList.NewTopicList
import com.huanchengfly.tieba.post.arch.collectPartialAsState
import com.huanchengfly.tieba.post.arch.pageViewModel
import com.huanchengfly.tieba.post.ui.page.destinations.TopicDetailPageDestination
import com.huanchengfly.tieba.post.ui.widgets.compose.BackNavigationIcon
import com.huanchengfly.tieba.post.ui.widgets.compose.FlowRefreshBox
import com.huanchengfly.tieba.post.ui.widgets.compose.MyLazyColumn
import com.huanchengfly.tieba.post.ui.widgets.compose.NetworkImage
import com.huanchengfly.tieba.post.ui.widgets.compose.TitleCentredToolbar
import com.huanchengfly.tieba.post.ui.widgets.compose.debounceClickable
import com.huanchengfly.tieba.post.utils.StringUtil.getShortNumString
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator

@Composable
internal fun TopicRank(index: Int) {
    val c = M3.colorScheme
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val accent = index < 3
    val fill = when {
        glass -> Color.Transparent
        index == 0 -> c.primary
        accent -> c.primaryContainer
        else -> c.surfaceContainerHigh
    }
    val ink = when {
        glass && accent -> c.primary
        glass -> c.onSurfaceVariant
        index == 0 -> c.onPrimary
        accent -> c.onPrimaryContainer
        else -> c.onSurfaceVariant
    }
    Box(Modifier.background(fill, FlowShapes.pill).sizeIn(minWidth = 26.dp, minHeight = 26.dp),
        contentAlignment = Alignment.Center) {
        Text((index + 1).toString(), color = ink, fontWeight = FontWeight.Bold,
            style = if (glass) M3.typography.titleMedium else M3.typography.labelMedium)
    }
}

@Composable
internal fun TopicTag(tag: Int) {
    val label = when (tag) {
        2 -> R.string.topic_tag_hot
        1 -> R.string.topic_tag_new
        else -> return
    }
    val c = M3.colorScheme
    val hot = tag == 2
    if (LocalFlowDesign.current == FlowDesign.Glass) {
        Text(stringResource(label), color = if (hot) c.error else c.primary,
            style = M3.typography.labelSmall, fontWeight = FontWeight.Bold)
    } else {
        Text(stringResource(label), color = if (hot) c.onErrorContainer else c.onTertiaryContainer,
            style = M3.typography.labelSmall, modifier = Modifier
                .background(if (hot) c.errorContainer else c.tertiaryContainer, FlowShapes.pill)
                .padding(horizontal = 6.dp, vertical = 1.dp))
    }
}

@Composable
private fun TopicBody(index: Int, item: NewTopicList, modifier: Modifier) {
    val c = M3.colorScheme
    Column(modifier, verticalArrangement = Arrangement.spacedBy(FlowSpacing.small)) {
        Row(verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(FlowSpacing.small)) {
            TopicRank(index)
            Text(item.topic_name, Modifier.weight(1f, fill = false), color = c.onSurface,
                style = if (index < 3) M3.typography.titleMedium else M3.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold)
            TopicTag(item.topic_tag)
        }
        if (item.topic_desc.isNotBlank()) {
            Text(item.topic_desc, maxLines = if (index < 3) 3 else 1,
                overflow = TextOverflow.Ellipsis, style = M3.typography.bodyMedium, color = c.onSurfaceVariant)
        }
        Text(stringResource(R.string.hot_num, item.discuss_num.getShortNumString()),
            style = M3.typography.labelMedium, color = c.onSurfaceVariant)
    }
}

@Composable
private fun TopicArtwork(item: NewTopicList, modifier: Modifier) {
    NetworkImage(imageUri = item.topic_image, contentDescription = null,
        modifier = modifier.background(M3.colorScheme.surfaceContainerHigh), contentScale = ContentScale.Crop)
}

@Composable
private fun PixelTopic(index: Int, item: NewTopicList, open: () -> Unit) {
    val shell = Modifier.fillMaxWidth().clip(FlowShapes.item)
        .background(M3.colorScheme.surfaceContainer).debounceClickable(onClick = open)
    if (index < 3) {
        Column(shell) {
            TopicArtwork(item, Modifier.fillMaxWidth().aspectRatio(2.39f))
            TopicBody(index, item, Modifier.padding(FlowSpacing.postPadding))
        }
    } else {
        Row(shell.padding(FlowSpacing.postPadding), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(FlowSpacing.medium)) {
            TopicArtwork(item, Modifier.size(64.dp).clip(FlowShapes.control))
            TopicBody(index, item, Modifier.weight(1f))
        }
    }
}

@Composable
private fun GlassTopic(index: Int, item: NewTopicList, open: () -> Unit) {
    val shell = Modifier.fillMaxWidth().clip(ContinuousRoundedRectangle(20.dp))
        .background(M3.colorScheme.surfaceContainer).debounceClickable(onClick = open)
    if (index == 0) {
        Column(shell) {
            TopicArtwork(item, Modifier.fillMaxWidth().aspectRatio(2f))
            TopicBody(index, item, Modifier.padding(FlowSpacing.gutter))
        }
    } else {
        Row(shell.padding(FlowSpacing.postPadding), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(FlowSpacing.postPadding)) {
            TopicBody(index, item, Modifier.weight(1f))
            TopicArtwork(item, Modifier.size(if (index < 3) 88.dp else 68.dp)
                .clip(ContinuousRoundedRectangle(14.dp)))
        }
    }
}

@OptIn(ExperimentalMaterialApi::class)
@Destination
@Composable
fun HotTopicListPage(
    viewModel: HotTopicListViewModel = pageViewModel<HotTopicListUiIntent, HotTopicListViewModel>(
        listOf(HotTopicListUiIntent.Load)
    ),
    navigator: DestinationsNavigator,
) {
    val isRefreshing by viewModel.uiState.collectPartialAsState(
        prop1 = HotTopicListUiState::isRefreshing,
        initial = false
    )
    val topicList by viewModel.uiState.collectPartialAsState(
        prop1 = HotTopicListUiState::topicList,
        initial = emptyList()
    )
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    Scaffold(
        backgroundColor = Color.Transparent,
        topBar = {
            TitleCentredToolbar(
                title = {
                    Text(
                        text = stringResource(id = R.string.title_hot_message_list),
                        fontWeight = FontWeight.Bold, style = MaterialTheme.typography.h6
                    )
                },
                navigationIcon = {
                    BackNavigationIcon(onBackPressed = { navigator.navigateUp() })
                }
            )
        },
    ) { contentPaddings ->
        val pullRefreshState = rememberPullRefreshState(
            refreshing = isRefreshing,
            onRefresh = { viewModel.send(HotTopicListUiIntent.Load) }
        )
        FlowRefreshBox(pullRefreshState, isRefreshing,
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPaddings)
                .pullRefresh(pullRefreshState)
        ) {
            MyLazyColumn(
                verticalArrangement = Arrangement.spacedBy(if (glass) FlowSpacing.medium else FlowSpacing.postPadding),
                contentPadding = PaddingValues(16.dp)
            ) {
                itemsIndexed(
                    items = topicList,
                    key = { _, item -> item.topic_id },
                ) { index, item ->
                    val open: () -> Unit = {
                        navigator.navigate(TopicDetailPageDestination(item.topic_id, item.topic_name))
                    }
                    if (glass) GlassTopic(index, item, open) else PixelTopic(index, item, open)
                }
            }

        }
    }
}