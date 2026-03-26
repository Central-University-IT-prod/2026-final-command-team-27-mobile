package com.prod.data.debug.mock

import com.prod.domain.conversations.model.Message
import com.prod.domain.conversations.model.MessageDraft
import com.prod.domain.conversations.model.MessagePage
import com.prod.domain.conversations.repository.ConversationsRepository
import kotlin.time.Instant
import kotlin.uuid.Uuid

class MockConversationsRepository(
    private val store: DebugMockDataStore
) : ConversationsRepository {
    override suspend fun getMessages(
        matchId: Uuid,
        after: Instant?,
        limit: Int?
    ): MessagePage = store.getMessages(matchId, after, limit)

    override suspend fun sendMessage(
        matchId: Uuid,
        draft: MessageDraft
    ): Message = store.sendMessage(matchId, draft)
}
