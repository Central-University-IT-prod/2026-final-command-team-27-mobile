package com.prod.domain.conversations.model

import kotlin.time.Instant
import kotlin.uuid.Uuid

enum class OutgoingMessageStatus {
    PENDING,
    SENDING,
    RETRYING,
    FAILED
}

data class OutgoingMessage(
    val localId: String,
    val matchId: Uuid,
    val content: String,
    val idempotencyKey: String,
    val createdAt: Instant,
    val status: OutgoingMessageStatus,
    val attemptCount: Int,
    val lastAttemptAt: Instant? = null,
    val serverMessageId: Uuid? = null
)
