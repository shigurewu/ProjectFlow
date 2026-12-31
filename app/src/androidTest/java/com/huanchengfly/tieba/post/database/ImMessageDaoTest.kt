package com.huanchengfly.tieba.post.database

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.huanchengfly.tieba.post.models.database.ImMessage
import com.huanchengfly.tieba.post.models.database.ImSession
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ImMessageDaoTest {
    @Test fun paginationAndReadReceiptsRespectPeerAndOwner() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(), AppDatabase::class.java,
        ).build()
        try {
            val dao = db.imMessageDao()
            val peer = 7L
            val message = ImMessage(uid = "1", peerUid = peer, createTime = 123, fromUid = peer)
            dao.insertAll((1L..65L).map { message.copy(msgId = it) })
            val cursor = dao.latestRowId("1", peer).first()
            dao.insertAll(listOf(message.copy(uid = "2", msgId = 700), message.copy(peerUid = 8, msgId = 701)))
            assertEquals(cursor, dao.latestRowId("1", peer).first())
            val latest = dao.newest("1", peer, 30)
            assertEquals((65L downTo 36L).toList(), latest.map { it.msgId })

            // These rows arrive between pages. One backfill is chronologically earlier.
            dao.insertAll(listOf(message.copy(msgId = 66), message.copy(msgId = -10, createTime = 1)))
            val end = dao.latestRowId("1", peer).first()
            assertEquals(listOf(66L, -10L), dao.inserted("1", peer, cursor, end, 30).map { it.msgId })
            val oldest = latest.last()
            val next = dao.older("1", peer, oldest.createTime, oldest.msgId, 30)
            assertEquals((35L downTo 6L).toList(), next.map { it.msgId })

            val sessions = db.imSessionDao()
            sessions.insert(ImSession(uid = "1", peerUid = peer, unreadCount = 3))
            sessions.clearUnreadThrough("1", peer, 65)
            assertEquals(1, sessions.getByPeerUid("1", peer)?.unreadCount)
            sessions.clearUnreadThrough("1", peer, 2)
            assertEquals(1, sessions.getByPeerUid("1", peer)?.unreadCount)
        } finally {
            db.close()
        }
    }
}
