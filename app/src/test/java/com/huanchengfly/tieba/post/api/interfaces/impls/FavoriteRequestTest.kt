package com.huanchengfly.tieba.post.api.interfaces.impls

import com.huanchengfly.tieba.post.api.retrofit.exception.TiebaNotLoggedInException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class FavoriteRequestTest {
    @Test fun missingTokenNeverStartsRequest() = runBlocking {
        for (token in listOf(null, "", " ")) {
            val request = favoriteRequest<Int>(token) { error("unexpected call") }
            assertTrue(runCatching { request.single() }.exceptionOrNull() is TiebaNotLoggedInException)
        }
    }

    @Test fun missingSessionCanBeCaughtByUi() = runBlocking {
        val request = favoriteRequest<Int>("test") { throw TiebaNotLoggedInException() }
        assertEquals(0, request.catch { emit(0) }.single())
    }

    @Test fun normalResponsePassesThrough() = runBlocking {
        assertEquals("test", favoriteRequest("test") { flowOf(it) }.single())
    }
}
