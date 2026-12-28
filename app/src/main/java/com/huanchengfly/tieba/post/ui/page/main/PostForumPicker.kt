package com.huanchengfly.tieba.post.ui.page.main

import com.huanchengfly.tieba.post.ui.designsystem.glass.GlassSearchSurface
import com.huanchengfly.tieba.post.ui.theme.flow.GlassSymbols
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.ui.page.main.home.HomeUiState
import com.huanchengfly.tieba.post.ui.theme.flow.*
import com.huanchengfly.tieba.post.ui.widgets.compose.Avatar
import com.huanchengfly.tieba.post.ui.widgets.compose.PlatformActionDialog

@Composable
internal fun PostForumPicker(
    forums: List<HomeUiState.Forum>,
    onDismiss: () -> Unit,
    onSelect: (Long, String) -> Unit
) {
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val colors = MaterialTheme.colorScheme
    var query by rememberSaveable { mutableStateOf("") }
    val choices = remember(forums, query) {
        val term = query.trim()
        forums.filter { it.forumName.contains(term, ignoreCase = true) }.distinctBy { it.forumId }
    }
    val list = rememberLazyListState()
    LaunchedEffect(query) { list.scrollToItem(0) }
    PlatformActionDialog(stringResource(R.string.flow_select_post_forum), onDismiss, scrollContent = false) {
        if (glass) {
            GlassSearchSurface(Modifier.fillMaxWidth(), stringResource(R.string.flow_clear_forum_query),
                query.isNotEmpty(), { query = "" }) {
                BasicTextField(query, { query = it }, Modifier.fillMaxWidth(), singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.onSurface, textAlign = TextAlign.Start),
                    cursorBrush = SolidColor(colors.primary)) { field ->
                    Box {
                        if (query.isEmpty()) Text(stringResource(R.string.title_search_forum), color = colors.onSurfaceVariant)
                        field()
                    }
                }
            }
        } else Row(Modifier.fillMaxWidth().clip(FlowShapes.pill)
            .background(colors.surfaceContainerHighest).heightIn(min = FlowSpacing.touch)
            .padding(start = FlowSpacing.postPadding), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(FlowSpacing.medium)) {
            Icon(Icons.Rounded.Search, stringResource(R.string.title_search_forum), tint = colors.onSurfaceVariant)
            BasicTextField(query, { query = it }, Modifier.weight(1f), singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.onSurface, textAlign = TextAlign.Start),
                cursorBrush = SolidColor(colors.primary)) { field ->
                Box {
                    if (query.isEmpty()) Text(stringResource(R.string.title_search_forum), color = colors.onSurfaceVariant)
                    field()
                }
            }
            if (query.isNotEmpty()) IconButton(onClick = { query = "" }) {
                Icon(Icons.Rounded.Cancel, stringResource(R.string.flow_clear_forum_query), tint = colors.onSurfaceVariant)
            }
        }
        if (choices.isEmpty()) Text(stringResource(R.string.flow_no_matching_forum),
            Modifier.padding(FlowSpacing.gutter), color = colors.onSurfaceVariant)
        LazyColumn(Modifier.fillMaxWidth().heightIn(max = FlowSpacing.dialogListMax),
            state = list, flingBehavior = platformFling()) {
            items(choices, key = { it.forumId }) { forum ->
                val id = forum.forumId.toLongOrNull()
                Row(Modifier.fillMaxWidth().clip(if (glass) FlowGlassShapes.control else FlowShapes.item)
                    .clickable(enabled = id != null, role = Role.Button) { id?.let { onSelect(it, forum.forumName) } }
                    .heightIn(min = FlowSpacing.toolbar).padding(FlowSpacing.medium),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(FlowSpacing.postPadding)) {
                    Avatar(data = forum.avatar, size = FlowSpacing.replyAvatar, contentDescription = null,
                        shape = if (glass) FlowGlassShapes.control else FlowShapes.pill)
                    Text(forum.forumName, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge,
                        color = if (id == null) colors.onSurfaceVariant else colors.onSurface, textAlign = TextAlign.Start)
                    if (glass) Icon(GlassSymbols.next(), null, tint = colors.onSurfaceVariant)
                }
            }
        }
    }
}
