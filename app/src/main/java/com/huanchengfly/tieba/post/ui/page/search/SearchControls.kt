package com.huanchengfly.tieba.post.ui.page.search

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.LocalContentColor
import androidx.compose.material.ProvideTextStyle
import com.huanchengfly.tieba.post.ui.theme.flow.GlassSymbols
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.*
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huanchengfly.tieba.post.ui.theme.flow.*
import com.huanchengfly.tieba.post.ui.widgets.compose.ClickMenu
import com.huanchengfly.tieba.post.ui.widgets.compose.picker.ListSinglePicker
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.launch

@Composable
internal fun SearchSuggestionList(
    suggestions: ImmutableList<String>, onItemClick: (String) -> Unit, query: String = "",
) {
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val colors = MaterialTheme.colorScheme
    LazyColumn(Modifier.fillMaxSize().background(colors.background).imePadding(),
        flingBehavior = platformFling(), contentPadding = PaddingValues(horizontal = FlowSpacing.gutter)) {
        itemsIndexed(suggestions, key = { _, word -> word }) { index, word ->
            val label = buildAnnotatedString {
                append(word)
                val start = word.indexOf(query, ignoreCase = true)
                if (query.isNotEmpty() && start >= 0) {
                    addStyle(SpanStyle(color = if (glass) colors.onSurface else colors.primary,
                        fontWeight = FontWeight.SemiBold), start, start + query.length)
                }
            }
            if (glass) {
                Column(Modifier.animateItem().fillMaxWidth().clickable(role = Role.Button) { onItemClick(word) }) {
                    Row(Modifier.fillMaxWidth().heightIn(min = 50.dp), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(GlassSymbols.search(), null, Modifier.size(20.dp), tint = colors.onSurfaceVariant)
                        Text(label, fontSize = 17.sp, color = colors.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                    if (index < suggestions.lastIndex) Box(Modifier.fillMaxWidth().padding(start = 32.dp)
                        .height(0.5.dp).background(colors.outlineVariant))
                }
            } else {
                Row(Modifier.animateItem().fillMaxWidth().clip(FlowShapes.item)
                    .clickable(role = Role.Button) { onItemClick(word) }.heightIn(min = 56.dp)
                    .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.size(36.dp).background(colors.surfaceContainerHigh, CircleShape),
                        contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Search, null, Modifier.size(19.dp), tint = colors.onSurfaceVariant)
                    }
                    Text(label, style = MaterialTheme.typography.bodyLarge, color = colors.onSurface,
                        maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
internal fun GlassSearchTabs(pager: PagerState, pages: ImmutableList<SearchPageItem>, motion: com.huanchengfly.tieba.post.ui.theme.flow.FlowPagerMotion) {
    val scope = rememberCoroutineScope()
    val colors = MaterialTheme.colorScheme
    Box(Modifier.fillMaxWidth().padding(horizontal = FlowSpacing.gutter), contentAlignment = Alignment.Center) {
        Row(Modifier.widthIn(max = 360.dp).fillMaxWidth().selectableGroup().drawBehind {
            val inset = 3.dp.toPx()
            val height = 36.dp.toPx()
            val top = (size.height - height) / 2
            val width = (size.width - inset * 2) / pages.size
            val position = (pager.currentPage + pager.currentPageOffsetFraction).coerceIn(0f, pages.lastIndex.toFloat())
            val slot = if (layoutDirection == LayoutDirection.Ltr) position else pages.lastIndex - position
            drawRoundRect(colors.surfaceContainerHighest, Offset(0f, top), Size(size.width, height),
                CornerRadius(12.dp.toPx()))
            drawRoundRect(colors.surfaceContainer, Offset(inset + width * slot, top + inset),
                Size(width, height - inset * 2), CornerRadius(9.dp.toPx()))
        }) {
            pages.forEachIndexed { index, page ->
                val selected = pager.currentPage == index
                val label: @Composable () -> Unit = {
                    val tint = if (selected) colors.onSurface else colors.onSurfaceVariant
                    CompositionLocalProvider(LocalContentColor provides tint) {
                        Row(Modifier.fillMaxWidth().height(48.dp), horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically) {
                            ProvideTextStyle(MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp, letterSpacing = 0.sp)) {
                                page.text(selected)
                            }
                            if (selected && page.supportSort) Icon(GlassSymbols.down(), null,
                                Modifier.size(16.dp), tint = tint)
                        }
                    }
                }
                if (selected && page.supportSort) {
                    ClickMenu(modifier = Modifier.weight(1f).semantics(mergeDescendants = true) {
                        role = Role.Tab
                        this.selected = true
                    }, menuContent = {
                        ListSinglePicker(
                            itemTitles = page.sortTypes.keys.toImmutableList(),
                            itemValues = page.sortTypes.values.toImmutableList(),
                            selectedPosition = page.sortTypes.values.indexOf(page.selectedSortType()),
                            onItemSelected = { _, _, value, changed ->
                                if (changed) page.onSelectedSortTypeChange(value)
                                dismiss()
                            },
                        )
                    }, content = label)
                } else {
                    Box(Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).selectable(selected, role = Role.Tab) {
                        scope.launch { motion.select(pager, index) }
                    }) { label() }
                }
            }
        }
    }
}
