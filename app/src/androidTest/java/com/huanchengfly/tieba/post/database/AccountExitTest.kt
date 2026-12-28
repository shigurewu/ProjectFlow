package com.huanchengfly.tieba.post.database

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.huanchengfly.tieba.post.models.database.Account
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class AccountExitTest {
    private fun verifyExit(leaving: Int, expected: List<Int>) = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(), AppDatabase::class.java
        ).build()
        try {
            val dao = db.accountDao()
            val target = Account(id = leaving, uid = leaving.toString())
            dao.insert(target)
            expected.reversed().forEach { dao.insert(Account(id = it, uid = it.toString())) }
            val remaining = dao.deleteAndListRemaining(target)
            assertEquals(expected, remaining.map { it.id })
            assertEquals(expected.firstOrNull(), remaining.firstOrNull()?.id)
            assertEquals(remaining, dao.getAll())
            dao.update(target)
            assertEquals(remaining, dao.getAll())
        } finally {
            db.close()
        }
    }

    @Test fun exitFirst() = verifyExit(1, listOf(2, 3))
    @Test fun exitMiddle() = verifyExit(2, listOf(1, 3))
    @Test fun exitLast() = verifyExit(1, emptyList())
}
