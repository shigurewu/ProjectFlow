package com.huanchengfly.tieba.post.ui.page.main

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MainRouteTest {
    private val all = MainRoute.visible(false)
    private val compact = MainRoute.visible(true)

    @Test fun hidingDiscoverKeepsStableDestinationIds() {
        assertEquals(listOf("explore", "home", "notification", "user"), all.map { it.id })
        assertEquals(all.drop(1), compact)
        assertNull(resolveTabAction(compact, "home", "explore", TabSource.Shortcut))
        assertNull(resolveTabAction(all, "home", "unknown", TabSource.Control))
    }

    @Test fun onlyControlReselectionRefreshes() {
        for (source in TabSource.entries) {
            assertEquals(TabAction(MainRoute.Spaces, source == TabSource.Control, false),
                resolveTabAction(all, "home", "home", source))
        }
    }

    @Test fun shortcutClearsInboxWithoutRetriggeringRefresh() {
        for (routes in listOf(all, compact)) {
            assertEquals(TabAction(MainRoute.Inbox, false, true),
                resolveTabAction(routes, "notification", "notification", TabSource.Shortcut))
            assertEquals(TabAction(MainRoute.Inbox, true, true),
                resolveTabAction(routes, "notification", "notification", TabSource.Control))
            assertEquals(TabAction(MainRoute.Inbox, false, true),
                resolveTabAction(routes, "user", "notification", TabSource.Control))
        }
    }

    @Test fun hiddenSelectionFallsBackToSpaces() {
        assertEquals(TabAction(MainRoute.Spaces, true, false),
            resolveTabAction(compact, "explore", "home", TabSource.Control))
    }

    @Test fun backToFirstVisibleTabHasNoSideEffects() {
        for (routes in listOf(all, compact)) {
            assertEquals(TabAction(routes.first(), false, false),
                resolveTabAction(routes, "user", routes.first().id, TabSource.Internal))
        }
    }
}
