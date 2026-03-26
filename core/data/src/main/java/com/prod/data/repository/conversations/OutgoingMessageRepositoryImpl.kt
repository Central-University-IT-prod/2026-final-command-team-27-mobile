package com.prod.data.repository.conversations

import com.prod.data.local.dao.OutgoingMessageDao
import com.prod.data.local.mapper.LocalMapper
import com.prod.domain.conversations.model.OutgoingMessage
import com.prod.domain.conversations.repository.OutgoingMessageRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.uuid.Uuid

class OutgoingMessageRepositoryImpl(
    private val outgoingMessageDao: OutgoingMessageDao
) : OutgoingMessageRepository {

    override fun observeByMatch(matchId: Uuid): Flow<List<OutgoingMessage>> {
        return outgoingMessageDao.observeByMatch(matchId.toString()).map { entities ->
            entities.map(LocalMapper::entityToOutgoingMessage)
        }
    }

    override suspend fun upsert(message: OutgoingMessage) {
        outgoingMessageDao.upsert(LocalMapper.outgoingMessageToEntity(message))
    }

    override suspend fun getByMatch(matchId: Uuid): List<OutgoingMessage> {
        return outgoingMessageDao.getByMatch(matchId.toString()).map(LocalMapper::entityToOutgoingMessage)
    }

    override suspend fun delete(localId: String) {
        outgoingMessageDao.delete(localId)
    }
}
