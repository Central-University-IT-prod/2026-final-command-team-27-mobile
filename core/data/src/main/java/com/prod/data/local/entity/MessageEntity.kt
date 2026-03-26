package com.prod.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "messages",
    indices = [Index("matchId")]
)
data class MessageEntity(
    @PrimaryKey val id: String,
    val matchId: String,
    val senderId: String,
    val senderName: String,
    val content: String,
    val createdAt: Long,
    val readAt: Long? = null
)
