package com.huanchengfly.tieba.post.api.interfaces.impls

import com.huanchengfly.tieba.post.api.retrofit.exception.TiebaNotLoggedInException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow

// Construct the request inside the flow so the existing UI error handlers see setup failures.
internal fun <T> favoriteRequest(token: String?, request: (String) -> Flow<T>): Flow<T> = flow {
    if (token.isNullOrBlank()) throw TiebaNotLoggedInException()
    emitAll(request(token))
}
