package com.huanchengfly.tieba.post.ui.page.subposts

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReplyHeaderDragTest {
    private val drag = ReplyHeaderDrag(64f)

    @Test fun shortDragsDoNotAccumulate() {
        repeat(3) {
            drag.dragBy(40f)
            assertFalse(drag.finish())
        }
    }

    @Test fun reversingBeforeReleaseKeepsSheetOpen() {
        drag.dragBy(95f)
        drag.dragBy(-50f)
        assertFalse(drag.finish())
    }

    @Test fun cancelledDragDoesNotDismiss() {
        drag.dragBy(100f)
        drag.reset()
        assertFalse(drag.finish())
    }

    @Test fun deliberatePullDismissesOnce() {
        drag.dragBy(32f)
        drag.dragBy(32f)
        assertTrue(drag.finish())
        assertFalse(drag.finish())
    }
}
