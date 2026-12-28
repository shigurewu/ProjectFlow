package com.huanchengfly.tieba.post.ui.widgets.compose

import org.junit.Assert.*
import org.junit.Test

class ThreadPhotoPreviewsTest {
    @Test fun gridTilesUseImageIdentityNotDisplayOrder() {
        ThreadPhotoPreviews.save(94, "first", 1f, "one")
        ThreadPhotoPreviews.saveTile(94, "second", "two")
        ThreadPhotoPreviews.saveTile(94, "third", "three")
        assertEquals("three", ThreadPhotoPreviews.cacheKey(94, "third"))
        assertEquals("two", ThreadPhotoPreviews.cacheKey(94, "second"))
        assertEquals("one", ThreadPhotoPreviews.cacheKey(94, "first"))
        assertNull(ThreadPhotoPreviews.cacheKey(95, "second"))
    }

    @Test fun asyncDecodeAndLayoutCanArriveInEitherOrder() {
        ThreadPhotoPreviews.save(91, "a", 0f, "key")
        ThreadPhotoPreviews.save(91, "a", .6f)
        assertEquals("key", ThreadPhotoPreviews.cacheKey(91, "a"))
        assertEquals(.6f, ThreadPhotoPreviews[91]?.ratio)
        ThreadPhotoPreviews.save(91, "a", Float.NaN, "newKey")
        assertEquals(.6f, ThreadPhotoPreviews[91]?.ratio)
        assertEquals("newKey", ThreadPhotoPreviews.cacheKey(91, "a"))
    }

    @Test fun changedPhotoOrThreadDoesNotShowStalePreview() {
        ThreadPhotoPreviews.save(92, "one", 1f, "oneKey")
        assertNull(ThreadPhotoPreviews.cacheKey(93, "one"))
        assertNull(ThreadPhotoPreviews.cacheKey(92, "two"))
        ThreadPhotoPreviews.save(92, "two", 0f)
        assertNull(ThreadPhotoPreviews[92]?.ratio)
        assertNull(ThreadPhotoPreviews.cacheKey(92, "one"))
        assertNull(ThreadPhotoPreviews.cacheKey(92, "two"))
    }
}
