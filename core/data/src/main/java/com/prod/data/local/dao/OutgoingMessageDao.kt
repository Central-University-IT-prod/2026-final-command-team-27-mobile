package com.prod.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.prod.data.local.entity.OutgoingMessageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface OutgoingMessageDao {

    @Query("SELECT * FROM outgoing_messages WHERE matchId = :matchId ORDER BY createdAt ASC")
    fun observeByMatch(matchId: String): Flow<List<OutgoingMessageEntity>>

    @Query("SELECT * FROM outgoing_messages WHERE matchId = :matchId ORDER BY createdAt ASC")
    suspend fun getByMatch(matchId: String): List<OutgoingMessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(message: OutgoingMessageEntity)

    @Query(
        """
        UPDATE outgoing_messages
        SET status = :status,
            attemptCount = attemptCount + 1,
            lastAttemptAt = :lastAttemptAt
        WHERE localId = :localId
        """
    )
    suspend fun updateStatus(localId: String, status: String, lastAttemptAt: Long)

    @Query("DELETE FROM outgoing_messages WHERE localId = :localId")
    suspend fun delete(localId: String)
}
