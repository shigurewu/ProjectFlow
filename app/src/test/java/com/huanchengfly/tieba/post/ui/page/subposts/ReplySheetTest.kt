package com.huanchengfly.tieba.post.ui.page.subposts

import org.junit.Assert.assertEquals
import org.junit.Test

class ReplySheetTest {
    @Test fun leavesSpaceForTheThreadAboveThePanel() {
        assertEquals(1188, replySheetHeight(1280, 48, 18))
    }

    @Test fun givesTallStatusBarsAndLandscapeEnoughClearance() {
        assertEquals(648, replySheetHeight(720, 60, 12))
        assertEquals(316, replySheetHeight(360, 32, 12))
    }

    @Test fun neverRequestsNegativeHeightDuringResize() {
        assertEquals(0, replySheetHeight(32, 30, 12))
    }

    @Test fun onlyTheVisibleParentTakesAListSlot() {
        assertEquals(0, replyListIndex(0, showParent = false))
        assertEquals(1, replyListIndex(0, showParent = true))
        assertEquals(38, replyListIndex(38, showParent = false))
        assertEquals(39, replyListIndex(38, showParent = true))
        assertEquals(4, replyListIndex(2, showParent = true, showRetry = true))
        assertEquals(3, replyListIndex(2, showParent = false, showRetry = true))
    }
}
