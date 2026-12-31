package com.huanchengfly.tieba.post.arch

import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PageIntentsTest {
    @Test fun startupReachesEarlyAndLateBranchesOnce() = runBlocking {
        withTimeout(3000) {
            val intents = PageIntents<Int>()
            val first = async(start = CoroutineStart.UNDISPATCHED) { intents.flow.first() }
            assertTrue(intents.initialize(listOf(1, 2)))
            assertFalse(intents.initialize(listOf(3)))
            assertEquals(1, first.await())
            assertEquals(2, intents.flow.filter { it % 2 == 0 }.first())
        }
    }

    @Test fun actionsAreNotReplayedWhenACollectorIsReplaced() = runBlocking {
        withTimeout(3000) {
            val intents = PageIntents<String>()
            val sending = async(start = CoroutineStart.UNDISPATCHED) { intents.send("first") }
            assertEquals("first", intents.flow.first())
            sending.await()
            val latest = async(start = CoroutineStart.UNDISPATCHED) { intents.flow.take(1).toList() }
            intents.send("second")
            assertEquals(listOf("second"), latest.await())
        }
    }
}
