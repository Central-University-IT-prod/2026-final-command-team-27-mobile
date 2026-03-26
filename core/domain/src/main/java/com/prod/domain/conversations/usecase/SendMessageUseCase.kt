package com.prod.domain.conversations.usecase

import com.prod.domain.conversations.model.Message
import com.prod.domain.conversations.model.MessageDraft
import com.prod.domain.conversations.repository.ConversationsRepository
import kotlin.uuid.Uuid

class SendMessageUseCase(
    private val repository: ConversationsRepository
) {
    suspend operator fun invoke(
        matchId: Uuid,
        draft: MessageDraft
    ): Message {
        return repository.sendMessage(
            matchId = matchId,
            draft = draft
        )
    }
}