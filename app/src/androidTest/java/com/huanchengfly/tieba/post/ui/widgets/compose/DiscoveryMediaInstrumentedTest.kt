package com.huanchengfly.tieba.post.ui.widgets.compose

import android.graphics.Bitmap
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.navigation.compose.rememberNavController
import com.huanchengfly.tieba.post.ui.page.ProvideNavigator
import com.ramcosta.composedestinations.utils.toDestinationsNavigator
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.api.models.protos.Media
import com.huanchengfly.tieba.post.api.models.protos.ThreadInfo
import com.huanchengfly.tieba.post.arch.wrapImmutable
import com.huanchengfly.tieba.post.ui.common.theme.compose.TiebaLiteTheme
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DiscoveryMediaInstrumentedTest {
    @get:Rule val compose = createComposeRule()

    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test fun singlePortraitPhotoUsesShortPreviewWithoutOverlay() {
        showDiscoveryCard(imageCount = 1)
        val image = compose.onAllNodesWithContentDescription(context.getString(R.string.desc_photo), useUnmergedTree = true)
            .fetchSemanticsNodes().single().boundsInRoot
        assertEquals(image.width * 4f / 3f, image.height, 1f)
        compose.onNodeWithText(context.getString(R.string.flow_view_full_image)).assertDoesNotExist()
    }

    @Test fun threePortraitPhotosShareOneRowWithoutSinglePhotoAction() {
        showDiscoveryCard(imageCount = 3)
        val tiles = compose.onAllNodesWithContentDescription(context.getString(R.string.desc_photo), useUnmergedTree = true)
            .fetchSemanticsNodes().map { it.boundsInRoot }.sortedBy { it.left }
        assertEquals(3, tiles.size)
        val first = tiles.first()
        assertEquals(first.width, first.height, 1f)
        tiles.drop(1).forEach { tile ->
            assertEquals(first.top, tile.top, 1f)
            assertEquals(first.height, tile.height, 1f)
            assertEquals(first.width, tile.width, 1f)
        }
        tiles.zipWithNext().forEach { (left, right) -> assertTrue(left.right < right.left) }
        compose.onNodeWithText(context.getString(R.string.flow_view_full_image)).assertDoesNotExist()
    }

    @Test fun singleLandscapePhotoPreservesSourceRatio() {
        showDiscoveryCard(imageCount = 1, width = 128, height = 96)
        val image = compose.onAllNodesWithContentDescription(context.getString(R.string.desc_photo), useUnmergedTree = true)
            .fetchSemanticsNodes().single().boundsInRoot
        assertEquals(image.width * 3f / 4f, image.height, 1f)
        compose.onNodeWithText(context.getString(R.string.flow_view_full_image)).assertDoesNotExist()
    }

    @Test fun twoPhotosUseTheFirstTwoSquareColumns() {
        showDiscoveryCard(imageCount = 2)
        val tiles = compose.onAllNodesWithContentDescription(context.getString(R.string.desc_photo), useUnmergedTree = true)
            .fetchSemanticsNodes().map { it.boundsInRoot }.sortedBy { it.left }
        assertEquals(2, tiles.size)
        val (left, right) = tiles
        assertEquals(left.width, left.height, 1f)
        assertEquals(right.width, right.height, 1f)
        assertEquals(left.width, right.width, 1f)
        assertEquals(left.top, right.top, 1f)
        assertTrue(left.right < right.left)
    }

    private fun showDiscoveryCard(imageCount: Int, width: Int = 64, height: Int = 128) {
        val photos = listOf(0xFF6750A4, 0xFF0B57D0, 0xFF605D66).take(imageCount).mapIndexed { index, color ->
            val file = File(context.cacheDir, "discovery-media-test-$index.png")
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            try {
                bitmap.eraseColor(color.toInt())
                file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
            } finally {
                bitmap.recycle()
            }
            Media(srcPic = file.toURI().toString(), width = width, height = height)
        }
        compose.setContent {
            TiebaLiteTheme {
                ProvideNavigator(rememberNavController().toDestinationsNavigator()) {
                    FeedCard(
                        item = wrapImmutable(ThreadInfo(id = 1, title = "图片预览", media = photos)),
                        onClick = {},
                        onAgree = {},
                        discoverySurface = true,
                    )
                }
            }
        }
    }
}
