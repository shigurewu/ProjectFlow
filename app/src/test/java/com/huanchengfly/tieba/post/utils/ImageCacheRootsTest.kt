package com.huanchengfly.tieba.post.utils

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ImageCacheRootsTest {
    @get:Rule val tmp = TemporaryFolder()

    @Test fun onlyCountedImageDirectoriesAreEmptied() {
        val internal = tmp.newFolder("cache")
        val external = tmp.newFolder("external")
        val roots = imageCacheRoots(internal, external)
        roots.forEach { root ->
            val nested = File(root, "nested").apply { mkdirs() }
            File(nested, "content").writeText("abc")
        }
        val other = File(internal, "unrelated").apply { writeText("keep") }
        assertEquals(9L, imageDirectoryBytes(roots))
        assertEquals(6L, imageDirectoryBytes(imageCacheRoots(internal, null)))
        assertTrue(clearImageDirectories(roots))
        assertEquals(0L, imageDirectoryBytes(roots))
        assertTrue(roots.all { it.isDirectory })
        assertEquals("keep", other.readText())
    }
}
