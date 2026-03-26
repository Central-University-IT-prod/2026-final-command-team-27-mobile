package com.prod.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.prod.data.local.entity.MatchEntity

@Dao
interface MatchDao {

    @Query(
        """
        SELECT * FROM matches 
        WHERE (:state IS NULL OR state = :state) 
        ORDER BY createdAt DESC 
        LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getMatches(state: String?, limit: Int, offset: Int): List<MatchEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(matches: List<MatchEntity>)

    @Query("DELETE FROM matches")
    suspend fun clearAll()

    @Transaction
    suspend fun replaceAll(matches: List<MatchEntity>) {
        clearAll()
        insertAll(matches)
    }
}
