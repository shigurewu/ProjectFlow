package com.huanchengfly.tieba.post.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.huanchengfly.tieba.post.models.database.ImMessage
import kotlinx.coroutines.flow.Flow

@Dao
interface ImMessageDao {
    // Local insertion order is independent of server timestamps and imported (negative) IDs.
    @Query("SELECT COALESCE(MAX(id), 0) FROM im_message WHERE uid = :uid AND peerUid = :peerUid")
    fun latestRowId(uid: String, peerUid: Long): Flow<Long>

    // No row-id range here. It would compete with the timeline index and force a full sort.
    @Query("""SELECT * FROM im_message WHERE uid = :uid AND peerUid = :peerUid
        ORDER BY createTime DESC, msgId DESC LIMIT :limit""")
    suspend fun newest(uid: String, peerUid: Long, limit: Int): List<ImMessage>

    @Query("""SELECT * FROM im_message WHERE uid = :uid AND peerUid = :peerUid
        AND createTime <= :time AND (createTime < :time OR msgId < :beforeId)
        ORDER BY createTime DESC, msgId DESC LIMIT :limit""")
    suspend fun older(uid: String, peerUid: Long, time: Long, beforeId: Long, limit: Int): List<ImMessage>

    @Query("""SELECT * FROM im_message WHERE uid = :uid AND peerUid = :peerUid
        AND id > :after AND id <= :through ORDER BY id ASC LIMIT :limit""")
    suspend fun inserted(uid: String, peerUid: Long, after: Long, through: Long, limit: Int): List<ImMessage>

    @Query("SELECT * FROM im_message WHERE uid = :uid AND peerUid = :peerUid ORDER BY createTime DESC, msgId DESC LIMIT 1")
    suspend fun getLatestByPeer(uid: String, peerUid: Long): ImMessage?

    @Query("SELECT MAX(msgId) FROM im_message WHERE uid = :uid AND groupId = :groupId AND isMine = 0 AND msgId > 0")
    suspend fun getLatestIncomingId(uid: String, groupId: Long): Long?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(messages: List<ImMessage>): List<Long>

    @Query("DELETE FROM im_message WHERE uid = :uid")
    suspend fun deleteByUid(uid: String)
}
