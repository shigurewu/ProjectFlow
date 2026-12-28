package com.huanchengfly.tieba.post.ui.page.main

import androidx.compose.runtime.*

/**
 * 再次点击当前底栏标签时发出的信号。
 *
 * tick 每次自增，页面用 LaunchedEffect(tick) 触发自己的刷新逻辑，
 * 不依赖 GlobalEvent 的转发链，避免嵌套页面收不到事件。
 */
data class TabReselectSignal(
    val tabId: String = "",
    val tick: Int = 0,
)

val LocalTabReselect = compositionLocalOf { TabReselectSignal() }

/** Ignore events from before this page entered composition, including restored tabs. */
@Composable
internal fun OnTabReselected(id: String, active: Boolean, action: () -> Unit) {
    val signal = LocalTabReselect.current
    var handled by remember(id) { mutableIntStateOf(signal.tick) }
    val latestAction by rememberUpdatedState(action)
    LaunchedEffect(signal, active) {
        if (handled == signal.tick) return@LaunchedEffect
        handled = signal.tick
        if (active && signal.tabId == id) latestAction()
    }
}
