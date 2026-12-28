package com.huanchengfly.tieba.post.ui.widgets.compose

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FeedPhotoRowsTest {
    @Test fun singleImageBoundsAndDecodeFallback() {
        assertEquals(FeedPhotoPreview(.75f, true), feedPhotoPreview(.2f, 1f))
        assertEquals(FeedPhotoPreview(16f / 9f, true), feedPhotoPreview(0f, 5f))
        assertEquals(FeedPhotoPreview(4f / 3f, false), feedPhotoPreview(Float.NaN, Float.POSITIVE_INFINITY))
        for (ratio in listOf(.75f, 1f, 1.5f, 16f / 9f)) {
            assertEquals(FeedPhotoPreview(ratio, false), feedPhotoPreview(ratio, .1f))
        }
    }

    @Test fun pairsOccupyOneFullRowInBothStyles() {
        for (glass in listOf(false, true)) assertEquals(listOf(listOf(0, 1)), feedPhotoRows(2, glass))
    }

    @Test fun preserveViewerIndicesAndFillRows() {
        for (count in 2..9) {
            val pixel = feedPhotoRows(count, false)
            val glass = feedPhotoRows(count, true)
            for (rows in listOf(pixel, glass)) {
                assertEquals((0 until count).toList(), rows.flatten())
                assertTrue(rows.all { it.size in 2..3 })
                assertEquals((count + 2) / 3, rows.size)
            }
            assertEquals(pixel.map { it.size }.reversed(), glass.map { it.size })
            assertTrue(pixel.first().size <= pixel.last().size)
        }
    }
}
