package com.huanchengfly.tieba.post.ui.page.main

const val MAIN_TAB_ID_NOTIFICATION = "notification"

internal enum class MainRoute(val id: String) {
    Discover("explore"), Spaces("home"), Inbox(MAIN_TAB_ID_NOTIFICATION), Profile("user");

    companion object {
        private val withoutDiscover = entries.filterNot { it == Discover }
        fun visible(hideExplore: Boolean): List<MainRoute> = if (hideExplore) withoutDiscover else entries
    }
}

internal enum class TabSource { Control, Shortcut, Internal }
internal data class TabAction(val route: MainRoute, val reselect: Boolean, val clearInbox: Boolean)

internal fun resolveTabAction(
    visible: List<MainRoute>,
    currentId: String,
    targetId: String,
    source: TabSource,
): TabAction? {
    val target = visible.firstOrNull { it.id == targetId } ?: return null
    val current = visible.firstOrNull { it.id == currentId } ?: MainRoute.Spaces
    return TabAction(
        route = target,
        reselect = source == TabSource.Control && current == target,
        clearInbox = target == MainRoute.Inbox && source != TabSource.Internal,
    )
}
