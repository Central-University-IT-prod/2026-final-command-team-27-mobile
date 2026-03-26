package com.prod.domain.conversations.repository

import com.prod.domain.conversations.model.OutgoingMessage
import kotlinx.coroutines.flow.Flow
import kotlin.uuid.Uuid

interface OutgoingMessageRepository {
    fun observeByMatch(matchId: Uuid): Flow<List<OutgoingMessage>>

    suspend fun upsert(message: OutgoingMessage)

    suspend fun getByMatch(matchId: Uuid): List<OutgoingMessage>

    suspend fun delete(localId: String)
}
