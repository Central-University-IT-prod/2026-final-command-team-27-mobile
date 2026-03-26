package com.prod.domain.conversations.usecase

import com.prod.domain.conversations.model.MessagePage
import com.prod.domain.conversations.repository.ConversationsRepository
import kotlin.time.Instant
import kotlin.uuid.Uuid

class GetMessagesUseCase(
    private val repository: ConversationsRepository
) {
    suspend operator fun invoke(
        matchId: Uuid,
        after: Instant? = null,
        limit: Int? = null
    ) : MessagePage {
        return repository.getMessages(
            matchId = matchId,
            after = after,
            limit = limit
        )
    }
}