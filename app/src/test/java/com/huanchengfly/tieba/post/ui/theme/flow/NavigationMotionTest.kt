package com.huanchengfly.tieba.post.ui.theme.flow

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import org.junit.Assert.assertEquals
import org.junit.Test

class NavigationMotionTest {
    private val flags = listOf(false, true)

    @Test fun explicitFadeOverridesCardAndSlideInBothDirections() {
        for (glass in flags) for (pop in flags) for (rtl in flags)
            for (thread in flags) for (root in flags) {
                val pair = navigationTransform(glass, true, rtl, pop, thread, root)
                assertEquals(pageFadeIn(glass), pair.targetContentEnter)
                assertEquals(pageFadeOut(glass), pair.initialContentExit)
            }
    }

    @Test fun pixelWindowFollowsTheVisibleCardAndClampsSpringOvershoot() {
        val card = Rect(.025f, .4f, .975f, .8f)
        val size = Size(400f, 800f)
        assertEquals(Rect(10f, 320f, 390f, 640f), threadFrame(card, size, 0f))
        assertEquals(Rect(5f, 160f, 395f, 720f), threadFrame(card, size, .5f))
        assertEquals(Rect(0f, 0f, 400f, 800f), threadFrame(card, size, 1.01f))
        assertEquals(threadFrame(card, size, 0f), threadFrame(card, size, -.01f))
    }

    @Test fun elementsUseTheirOwnRectAndReverseWithoutClippingTheSourcePhoto() {
        val source = Rect(.1f, -.125f, .625f, .25f)
        val size = Size(400f, 800f)
        val end = Rect(20f, 240f, 380f, 610f)
        assertEquals(Rect(40f, -100f, 250f, 200f), elementFrame(source, end, size, 0f))
        assertEquals(elementFrame(source, end, size, 0f), elementFrame(source, end, size, .05f))
        val halfway = elementFrame(source, end, size, (elementArrival + .055f) / 2)
        assertEquals(70f, halfway.top, .001f)
        assertEquals(30f, halfway.left, .001f)
        assertEquals(end, elementFrame(source, end, size, 1.03f))
        assertEquals(1f, threadBodyAlpha(inlineHandoff), .0001f)
        for (step in 0..100) {
            val t = step / 100f
            if (threadBodyAlpha(t) > .01f) assertEquals(end, elementFrame(source, end, size, t))
        }
    }

    @Test fun neverMixDetailTextWithTheFeedEvenOnAnInterruptedReturn() {
        for (step in (-10..110) + (110 downTo -10)) {
            val t = step / 100f
            if (threadContentAlpha(t) > 0f) assertEquals(1f, threadSurfaceAlpha(t))
        }
        assertEquals(0f, threadSurfaceAlpha(0f))
        assertEquals(1f, threadContentAlpha(.2f))
    }

    @Test fun glassThreadsUseParallaxAndPixelKeepsTheDetailOpaque() {
        for (root in flags) for (rtl in flags) for (pop in flags) {
            val direction = if (rtl) -1 else 1
            assertEquals(direction * 1080, GlassNavigationMotion.foregroundOffset(1080, direction))
            assertEquals(-direction * 360, GlassNavigationMotion.backgroundOffset(1080, direction))
            val glass = navigationTransform(true, false, rtl, pop, true, root)
            org.junit.Assert.assertNotEquals(pageFadeIn(true), glass.targetContentEnter)
            org.junit.Assert.assertNotEquals(pageFadeOut(true), glass.initialContentExit)
            val pixel = navigationTransform(false, false, rtl, pop, true, root)
            if (pop) assertEquals(ExitTransition.None, pixel.initialContentExit)
            else assertEquals(EnterTransition.None, pixel.targetContentEnter)
            org.junit.Assert.assertNotEquals(pageFadeIn(false), pixel.targetContentEnter)
            org.junit.Assert.assertNotEquals(pageFadeOut(false), pixel.initialContentExit)
        }
    }
}
