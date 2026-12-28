package com.huanchengfly.tieba.post.ui.widgets.compose

import androidx.activity.BackEventCompat
import androidx.activity.OnBackPressedDispatcher
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SdkSuppress
import androidx.test.platform.app.InstrumentationRegistry
import com.huanchengfly.tieba.post.LocalNavController
import com.huanchengfly.tieba.post.ui.theme.flow.navigationTransform
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ThreadMotionInstrumentedTest {
    @get:Rule val compose = createComposeRule()
    private lateinit var nav: NavHostController
    private lateinit var back: OnBackPressedDispatcher
    @Volatile private var active: ThreadMotion? = null
    private var diagnostic: () -> String = { "not ready" }
    private fun main(block: () -> Unit) = InstrumentationRegistry.getInstrumentation().runOnMainSync { block() }
    private fun event(fraction: Float) = BackEventCompat(500f * fraction, 500f, fraction, BackEventCompat.EDGE_LEFT)

    private fun waitForPhase(expected: Float) {
        var actual = -1f
        try {
            compose.waitUntil(timeoutMillis = 4000) {
                main { actual = active?.phase?.invoke() ?: -1f }
                kotlin.math.abs(actual - expected) < .07f
            }
        } catch (e: Throwable) {
            var detail = ""
            main { detail = diagnostic() }
            throw AssertionError("Expected phase $expected, got $actual. $detail", e)
        }
    }

    private fun mountFeed() {
        val push = navigationTransform(false, false, false, false, true, true)
        val pop = navigationTransform(false, false, false, true, true, true)
        compose.setContent {
            nav = rememberNavController()
            back = LocalOnBackPressedDispatcherOwner.current!!.onBackPressedDispatcher
            CompositionLocalProvider(
                LocalNavController provides nav,
                LocalThreadTransition provides remember { ThreadOrigins() },
            ) {
                NavHost(nav, "feed",
                    enterTransition = { push.targetContentEnter },
                    exitTransition = { push.initialContentExit },
                    popEnterTransition = { pop.targetContentEnter },
                    popExitTransition = { pop.initialContentExit },
                ) {
                    composable("feed") {
                        CompositionLocalProvider(LocalThreadVisibility provides this) {
                            Box(Modifier.fillMaxSize()) {
                                Box(Modifier.offset(y = 160.dp).fillMaxWidth().height(220.dp)
                                    .sharedThreadBounds(7L).background(Color.LightGray)) {
                                    Box(Modifier.offset(12.dp, 12.dp).size(90.dp, 24.dp)
                                        .sharedThreadBounds(7L, ThreadPart.Title).background(Color.Red))
                                    Box(Modifier.offset(12.dp, 55.dp).size(120.dp)
                                        .sharedThreadBounds(7L, ThreadPart.Photo).background(Color.Blue))
                                }
                            }
                        }
                    }
                    composable("detail") { entry ->
                        val motion = rememberThreadMotion(7L, entry.id, this)
                        val clock = transition
                        SideEffect {
                            active = motion
                            diagnostic = {
                                val visible = nav.visibleEntries.value.map { it.destination.route }
                                "Routes $visible, state ${clock.currentState}->${clock.targetState}, " +
                                    "clock ${clock.playTimeNanos}/${clock.totalDurationNanos}, running ${clock.isRunning}"
                            }
                        }
                        CompositionLocalProvider(LocalThreadMotion provides motion) {
                            Box(Modifier.fillMaxSize().threadWindow(motion).background(Color.White)) {
                                Box(Modifier.offset(16.dp, 50.dp).size(100.dp, 26.dp)
                                    .testTag("title")
                                    .threadDetailPart(ThreadPart.Title).background(Color.Red))
                                Box(Modifier.offset(y = 130.dp).fillMaxWidth().height(240.dp)
                                    .testTag("photo")
                                    .threadDetailPart(ThreadPart.Photo).background(Color.Blue))
                            }
                        }
                    }
                }
            }
        }
    }

    @Test
    @SdkSuppress(minSdkVersion = 26)
    fun repeatOpenPaintsBothElementsAfterHandoff() {
        mountFeed()
        repeat(3) {
            compose.runOnIdle { nav.navigate("detail") }
            compose.waitForIdle()
            for ((tag, color) in listOf("title" to Color.Red, "photo" to Color.Blue)) {
                val pixels = compose.onNodeWithTag(tag).captureToImage().toPixelMap()
                assertEquals(tag, color, pixels[pixels.width / 2, pixels.height / 2])
            }
            compose.runOnIdle { back.onBackPressed() }
            compose.runOnIdle { assertEquals("feed", nav.currentDestination?.route) }
        }
    }

    @Test fun reverseCancelAndCommitThroughNavHost() {
        mountFeed()
        compose.runOnIdle { nav.navigate("detail") }
        compose.waitForIdle()
        main {
            assertNotNull(active?.card)
            assertNotNull(active?.source(ThreadPart.Title))
            assertNotNull(active?.source(ThreadPart.Photo))
            back.dispatchOnBackStarted(event(0f))
        }
        compose.mainClock.advanceTimeBy(64)
        main { back.dispatchOnBackProgressed(event(.15f)) }
        compose.mainClock.advanceTimeBy(64)
        main { back.dispatchOnBackProgressed(event(.55f)) }
        waitForPhase(.45f)
        compose.waitUntil(timeoutMillis = 3000) {
            var lifted = 0
            main { lifted = active!!.elements.values.count { it.lifted } }
            lifted == 2
        }
        main { back.dispatchOnBackProgressed(event(.2f)) }
        waitForPhase(.8f)
        main { back.dispatchOnBackCancelled() }
        waitForPhase(1f)
        compose.runOnIdle {
            assertEquals("detail", nav.currentDestination?.route)
            back.dispatchOnBackStarted(event(0f))
        }
        compose.mainClock.advanceTimeBy(64)
        main { back.dispatchOnBackProgressed(event(.65f)) }
        waitForPhase(.35f)
        main { back.onBackPressed() }
        compose.runOnIdle { assertEquals("feed", nav.currentDestination?.route) }
    }
}
