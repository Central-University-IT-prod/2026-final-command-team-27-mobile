package com.prod.domain.conversations.model

data class MessageDraft(
    val content: String,
    val idempotencyKey: String
)
