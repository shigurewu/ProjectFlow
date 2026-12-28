package com.huanchengfly.tieba.post.ui.widgets.compose.picker

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.ui.theme.flow.FlowGlassShapes
import kotlinx.coroutines.launch
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TimePicker(currentTime: String, onTimeChanged: (String) -> Unit, is24TimeFormat: Boolean, glass: Boolean) {
    val initial = remember { ClockTime.parse(currentTime) }
    val emit by rememberUpdatedState(onTimeChanged)
    if (!glass) {
        val state = rememberTimePickerState(initial.hour, initial.minute, is24TimeFormat)
        LaunchedEffect(state) {
            snapshotFlow { ClockTime(state.hour, state.minute) }.collect { emit(it.format(is24TimeFormat)) }
        }
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            TimeInput(state)
        }
        return
    }

    var time by remember { mutableStateOf(initial) }
    fun update(value: ClockTime) {
        if (time == value) return
        time = value
        emit(value.format(is24TimeFormat))
    }
    val colors = MaterialTheme.colorScheme
    Box(Modifier.fillMaxWidth().height(180.dp), contentAlignment = Alignment.Center) {
        Box(Modifier.fillMaxWidth().height(36.dp).background(colors.surfaceContainerHighest, FlowGlassShapes.control))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            ClockWheel(if (is24TimeFormat) 24 else 12, if (is24TimeFormat) time.hour else time.hour12 - 1,
                { if (is24TimeFormat) digits(it) else (it + 1).toString() }) {
                update(time.copy(hour = if (is24TimeFormat) it else (it + 1) % 12 + time.period * 12))
            }
            Text(":", style = MaterialTheme.typography.titleLarge, color = colors.onSurface)
            ClockWheel(60, time.minute, ::digits) { update(time.copy(minute = it)) }
            if (!is24TimeFormat) ClockWheel(2, time.period, { if (it == 0) "AM" else "PM" }) {
                update(time.copy(hour = time.hour % 12 + it * 12))
            }
        }
    }
}

private fun digits(value: Int) = value.toString().padStart(2, '0')

@Composable
private fun ClockWheel(count: Int, selected: Int, label: (Int) -> String, change: (Int) -> Unit) {
    val state = rememberLazyListState(selected)
    val scope = rememberCoroutineScope()
    val select by rememberUpdatedState(change)
    LaunchedEffect(state) {
        snapshotFlow {
            val info = state.layoutInfo
            val center = (info.viewportStartOffset + info.viewportEndOffset) / 2
            info.visibleItemsInfo.minByOrNull { abs(it.offset + it.size / 2 - center) }?.index
        }.collect { if (it != null) select(it) }
    }
    LazyColumn(Modifier.width(64.dp).fillMaxHeight(), state = state,
        contentPadding = PaddingValues(vertical = 72.dp), flingBehavior = rememberSnapFlingBehavior(state)) {
        items(count) { index ->
            Box(Modifier.fillMaxWidth().height(36.dp).clickable {
                scope.launch { state.animateScrollToItem(index) }
            }, contentAlignment = Alignment.Center) {
                Text(label(index), color = MaterialTheme.colorScheme.onSurface, maxLines = 1,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = if (selected == index) FontWeight.SemiBold else FontWeight.Normal,
                    modifier = Modifier.graphicsLayer {
                        val distance = index - state.firstVisibleItemIndex -
                            state.firstVisibleItemScrollOffset / 36.dp.toPx()
                        rotationX = -distance * 17f
                        alpha = (1f - abs(distance) * .28f).coerceIn(.2f, 1f)
                    })
            }
        }
    }
}
