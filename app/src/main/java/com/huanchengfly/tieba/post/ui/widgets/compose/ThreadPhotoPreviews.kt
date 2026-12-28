package com.huanchengfly.tieba.post.ui.widgets.compose

/** In-memory hints only. Sketch owns the bitmaps and may evict them at any time. */
internal object ThreadPhotoPreviews {
    data class Preview(val picId: String, val ratio: Float?, val cacheKey: String?)
    private val otherTiles = object : LinkedHashMap<Pair<Long, String>, String>(128, .75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Pair<Long, String>, String>) = size > 128
    }

    private val entriesByThread = object : LinkedHashMap<Long, Preview>(128, .75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Long, Preview>) = size > 128
    }

    @Synchronized fun save(id: Long, picId: String, ratio: Float, key: String? = null) {
        if (id <= 0L) return
        val previous = entriesByThread[id]?.takeIf { it.picId == picId }
        entriesByThread[id] = Preview(picId, ratio.takeIf { it.isFinite() && it > 0f } ?: previous?.ratio,
            key ?: previous?.cacheKey)
    }

    @Synchronized operator fun get(id: Long): Preview? = entriesByThread[id]

    @Synchronized fun saveTile(id: Long, picId: String, key: String) {
        if (id > 0L && picId.isNotBlank()) otherTiles[id to picId] = key
    }

    @Synchronized fun cacheKey(id: Long, picId: String): String? {
        if (id <= 0L || picId.isBlank()) return null
        return get(id)?.takeIf { it.picId == picId }?.cacheKey ?: otherTiles[id to picId]
    }
}
