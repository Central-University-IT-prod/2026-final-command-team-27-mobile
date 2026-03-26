package com.prod.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "matches")
data class MatchEntity(
    @PrimaryKey val id: String,
    val profileId: String,
    val profileName: String,
    val profileAge: Int,
    val profileGender: String,
    val profilePhotoUrl: String,
    val profileBio: String?,
    val state: String,
    val conversationStarters: String,
    val createdAt: Long,
    val lastMessageId: String?,
    val lastMessageSenderId: String?,
    val lastMessageSenderName: String?,
    val lastMessageContent: String?,
    val lastMessageCreatedAt: Long?,
    val unreadCount: Int?
)
