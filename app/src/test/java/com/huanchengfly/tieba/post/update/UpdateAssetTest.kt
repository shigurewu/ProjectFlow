package com.huanchengfly.tieba.post.update

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class UpdateAssetTest {
    @get:Rule val tmp = TemporaryFolder()
    private val asset = ReleaseInfo.ApkAsset("app.apk", "unused", 3)

    @Test fun cachedFilesRequireACompleteMatch() {
        val file = tmp.newFile()
        assertFalse(file.matchesAsset(asset, cached = true))
        file.writeText("ab")
        assertFalse(file.matchesAsset(asset, cached = true))
        file.writeText("abc")
        assertTrue(file.matchesAsset(asset, cached = true))
        assertFalse(file.matchesAsset(asset.copy(size = 0), cached = true))
        assertTrue(file.matchesAsset(asset.copy(size = 0)))
    }

    @Test fun sameSizeReplacementIsDetectedWithReleaseDigest() {
        val file = tmp.newFile()
        val release = asset.copy(digest = "sha256:ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad")
        file.writeText("abc")
        assertTrue(file.matchesAsset(release, cached = true))
        file.writeText("abd")
        assertFalse(file.matchesAsset(release))
    }
}
