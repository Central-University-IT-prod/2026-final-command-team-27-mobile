package com.prod.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.prod.data.local.dao.MatchDao
import com.prod.data.local.dao.MessageDao
import com.prod.data.local.dao.OutgoingMessageDao
import com.prod.data.local.entity.MatchEntity
import com.prod.data.local.entity.MessageEntity
import com.prod.data.local.entity.OutgoingMessageEntity

@Database(
    entities = [MatchEntity::class, MessageEntity::class, OutgoingMessageEntity::class],
    version = 5,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun matchDao(): MatchDao
    abstract fun messageDao(): MessageDao
    abstract fun outgoingMessageDao(): OutgoingMessageDao
}