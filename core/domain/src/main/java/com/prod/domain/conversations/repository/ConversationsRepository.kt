package com.prod.domain.conversations.repository

import com.prod.domain.conversations.model.Message
import com.prod.domain.conversations.model.MessageDraft
import com.prod.domain.conversations.model.MessagePage
import kotlin.time.Instant
import kotlin.uuid.Uuid

interface ConversationsRepository {
    suspend fun getMessages(
        matchId: Uuid,
        after: Instant? = null,
        limit: Int? = null
    ): MessagePage

    suspend fun sendMessage(
        matchId: Uuid,
        draft: MessageDraft
    ): Message
}
