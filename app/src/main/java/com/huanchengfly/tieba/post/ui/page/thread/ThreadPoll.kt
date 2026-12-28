package com.huanchengfly.tieba.post.ui.page.thread

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.*
import androidx.compose.ui.res.stringResource
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.api.models.protos.PollInfo
import com.huanchengfly.tieba.post.ui.common.anim.MotionTokens
import com.huanchengfly.tieba.post.ui.theme.flow.*
import com.huanchengfly.tieba.post.ui.widgets.compose.debounceClickable
import com.huanchengfly.tieba.post.utils.AccountUtil.LocalAccount
import kotlinx.coroutines.delay

@Composable
internal fun ThreadPoll(threadKey: String, poll: PollInfo, submit: (Set<Int>) -> Unit) {
    val account = LocalAccount.current
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    val multi = poll.is_multi == 1
    var chosen by remember(threadKey, account, multi, poll.options.map { it.id }) { mutableStateOf(emptySet<Int>()) }
    val deadline = poll.end_time * 1000L
    val expired by produceState(deadline > 0 && deadline <= System.currentTimeMillis(), deadline) {
        val remaining = deadline - System.currentTimeMillis()
        value = deadline > 0 && remaining <= 0
        if (remaining > 0) {
            delay(remaining)
            value = true
        }
    }
    val voted = poll.is_polled == 1
    val closed = expired || poll.status != 0
    val results = voted || closed || account == null
    val recorded = remember(poll.polled_value) { poll.polled_value.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet() }
    val group = if (glass) FlowGlassShapes.group else FlowShapes.item
    Column(Modifier.fillMaxWidth().padding(horizontal = FlowSpacing.gutter, vertical = FlowSpacing.medium)
        .clip(group).background(if (glass) colors.surface else colors.surfaceContainer)
        .padding(FlowSpacing.postPadding), verticalArrangement = Arrangement.spacedBy(FlowSpacing.medium)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(poll.title.ifEmpty { stringResource(R.string.poll_submit) }, Modifier.weight(1f),
                style = type.titleMedium, color = colors.onSurface)
            Text(stringResource(if (multi) R.string.poll_multi else R.string.poll_single),
                if (glass) Modifier else Modifier.background(colors.secondaryContainer, FlowShapes.pill)
                    .padding(horizontal = FlowSpacing.medium, vertical = FlowSpacing.small),
                style = type.labelMedium, color = if (glass) colors.onSurfaceVariant else colors.onSecondaryContainer)
        }
        if (poll.tips.isNotBlank()) Text(poll.tips, style = type.bodySmall, color = colors.onSurfaceVariant)
        poll.options.forEachIndexed { index, option ->
            val marked = if (results) voted && option.id in recorded else option.id in chosen
            val ratio = pollFraction(option.num, poll.total_poll)
            val fill by animateFloatAsState(if (results) ratio else 0f,
                if (glass) spring(.92f, 400f) else tween(MotionTokens.DurationNormal, easing = MotionTokens.EasingEnter),
                label = "poll result")
            val action = if (results) Modifier else Modifier
                .semantics { selected = marked }
                .clickable(role = if (multi) Role.Checkbox else Role.RadioButton) {
                    chosen = when {
                        !multi -> setOf(option.id)
                        marked -> chosen - option.id
                        else -> chosen + option.id
                    }
                }
            val stats = if (results) stringResource(R.string.poll_votes, option.num, (ratio * 100).toInt()) else null
            if (glass) {
                if (index > 0) HorizontalDivider(color = colors.outlineVariant)
                Column(Modifier.fillMaxWidth().then(action).heightIn(min = FlowSpacing.touch),
                    verticalArrangement = Arrangement.Center) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(option.text, Modifier.weight(1f), style = type.bodyLarge,
                            color = if (marked) colors.primary else colors.onSurface)
                        if (marked) Icon(Icons.Rounded.Check, stringResource(R.string.poll_selected), tint = colors.primary)
                        if (stats != null) Text(stats, style = type.labelMedium, color = colors.onSurfaceVariant)
                    }
                    if (results) Box(Modifier.padding(top = FlowSpacing.small).fillMaxWidth()
                        .height(FlowSpacing.small).clip(FlowShapes.pill).background(colors.surfaceContainerHighest)) {
                        Box(Modifier.fillMaxHeight().fillMaxWidth(fill.coerceIn(0f, 1f)).background(colors.primary))
                    }
                }
            } else {
                Box(Modifier.fillMaxWidth().clip(FlowShapes.control)
                    .background(if (marked) colors.secondaryContainer else colors.surfaceContainerHighest).then(action)) {
                    if (results) Box(Modifier.matchParentSize()) {
                        Box(Modifier.fillMaxHeight().fillMaxWidth(fill.coerceIn(0f, 1f)).background(colors.primary.copy(alpha = .12f)))
                    }
                    Row(Modifier.fillMaxWidth().heightIn(min = FlowSpacing.touch).padding(FlowSpacing.medium),
                        horizontalArrangement = Arrangement.spacedBy(FlowSpacing.medium), verticalAlignment = Alignment.CenterVertically) {
                        if (!results) {
                            if (multi) Checkbox(marked, null) else RadioButton(marked, null)
                        } else if (marked) Icon(Icons.Rounded.Check, stringResource(R.string.poll_selected), tint = colors.primary)
                        Text(option.text, Modifier.weight(1f), color = colors.onSurface, style = type.bodyMedium)
                        if (stats != null) Text(stats, style = type.labelMedium, color = colors.onSurface)
                    }
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.poll_people, poll.total_num), Modifier.weight(1f),
                style = type.bodySmall, color = colors.onSurfaceVariant)
            if (results) {
                Text(stringResource(when {
                    closed -> R.string.poll_closed
                    voted -> R.string.poll_voted
                    else -> R.string.tip_login
                }), style = type.labelMedium, color = colors.onSurfaceVariant)
            } else {
                val active = chosen.isNotEmpty()
                Text(stringResource(R.string.poll_submit), Modifier.clip(if (glass) FlowGlassShapes.control else FlowShapes.pill)
                    .background(if (active) colors.primary else colors.surfaceContainerHighest)
                    .debounceClickable(enabled = active, role = Role.Button, onClick = { submit(chosen) })
                    .padding(horizontal = FlowSpacing.gutter, vertical = FlowSpacing.postPadding),
                    color = if (active) colors.onPrimary else colors.onSurfaceVariant, style = type.labelLarge)
            }
        }
    }
}
