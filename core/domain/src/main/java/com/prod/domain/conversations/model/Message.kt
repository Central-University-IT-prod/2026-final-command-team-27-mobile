package com.prod.domain.conversations.model

import kotlin.time.Instant
import kotlin.uuid.Uuid

data class Message(
    val id: Uuid,
    val senderId: Uuid,
    val senderName: String,
    val content: String,
    val createdAt: Instant,
    val readAt: Instant? = null
)
