package com.huanchengfly.tieba.post.ui.widgets.compose

// Keep source indices stable for the viewer. Pixel leads with wider tiles.
internal fun feedPhotoRows(count: Int, glass: Boolean): List<List<Int>> {
    val widths = when (count) {
        2, 3 -> listOf(count)
        4 -> listOf(2, 2)
        5 -> listOf(2, 3)
        6 -> listOf(3, 3)
        7 -> listOf(2, 2, 3)
        8 -> listOf(2, 3, 3)
        9 -> listOf(3, 3, 3)
        else -> error("Expected 2 to 9 visible photos")
    }
    var start = 0
    return (if (glass) widths.reversed() else widths).map { width ->
        List(width) { start++ }
    }
}

internal data class FeedPhotoPreview(val ratio: Float, val cropped: Boolean)

internal fun feedPhotoPreview(sourceRatio: Float, decodedRatio: Float): FeedPhotoPreview {
    val actual = sourceRatio.takeIf { it.isFinite() && it > 0f }
        ?: decodedRatio.takeIf { it.isFinite() && it > 0f }
        ?: (4f / 3f)
    val ratio = actual.coerceIn(3f / 4f, 16f / 9f)
    return FeedPhotoPreview(ratio, actual != ratio)
}
