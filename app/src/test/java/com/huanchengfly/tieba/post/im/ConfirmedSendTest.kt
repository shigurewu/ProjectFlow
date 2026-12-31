package com.huanchengfly.tieba.post.im

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class ConfirmedSendTest {
    @Test fun confirmedMessageDoesNotBecomeASendFailureWhenStorageFails() = runBlocking {
        assertEquals(ConfirmedSend(7, true), persistConfirmedSend(7) {})
        val outcome = persistConfirmedSend(8) { error("disk full") }
        assertEquals(8L, outcome.msgId)
        assertFalse(outcome.savedLocally)
    }

    @Test fun cancellationIsNeverSwallowed() {
        assertThrows(CancellationException::class.java) {
            runBlocking { persistConfirmedSend(7) { throw CancellationException() } }
        }
    }
}
