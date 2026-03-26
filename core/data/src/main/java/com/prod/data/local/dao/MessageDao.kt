package com.prod.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.prod.data.local.entity.MessageEntity

@Dao
interface MessageDao {

    @Query("SELECT * FROM messages WHERE matchId = :matchId ORDER BY createdAt DESC LIMIT :limit")
    suspend fun getMessages(matchId: String, limit: Int): List<MessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(messages: List<MessageEntity>)

    @Query(
        """
        UPDATE messages
        SET readAt = :readAt
        WHERE matchId = :matchId
        AND senderId = :senderId
        AND readAt IS NULL
        """
    )
    suspend fun markReadForSender(matchId: String, senderId: String, readAt: Long)

    @Query("DELETE FROM messages WHERE matchId = :matchId")
    suspend fun clearByMatch(matchId: String)

    @Transaction
    suspend fun replaceMessages(matchId: String, messages: List<MessageEntity>) {
        clearByMatch(matchId)
        insertAll(messages)
    }

    @Query(
        """
        DELETE FROM messages 
        WHERE matchId = :matchId 
        AND id NOT IN (
            SELECT id FROM messages 
            WHERE matchId = :matchId 
            ORDER BY createdAt DESC 
            LIMIT :keep
        )
        """
    )
    suspend fun trimMessages(matchId: String, keep: Int)
}
