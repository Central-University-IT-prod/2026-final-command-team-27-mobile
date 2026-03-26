package com.prod.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "outgoing_messages",
    indices = [Index("matchId"), Index("idempotencyKey", unique = true)]
)
data class OutgoingMessageEntity(
    @PrimaryKey val localId: String,
    val matchId: String,
    val content: String,
    val idempotencyKey: String,
    val createdAt: Long,
    val status: String,
    val attemptCount: Int,
    val lastAttemptAt: Long? = null,
    val serverMessageId: String? = null
)
