package com.prod.data.repository.conversations

import com.prod.data.local.mapper.LocalMapper
import com.prod.data.local.dao.MessageDao
import com.prod.data.remote.TokenStorage
import com.prod.data.remote.applyToken
import com.prod.data.remote.bodyOrThrow
import com.prod.data.remote.generated.apis.ConversationsApi
import com.prod.data.remote.generated.models.SendMessageDto
import com.prod.data.repository.matches.MatchesMapper
import com.prod.domain.common.PageInfo
import com.prod.domain.conversations.model.Message
import com.prod.domain.conversations.model.MessageDraft
import com.prod.domain.conversations.model.MessagePage
import com.prod.domain.conversations.repository.ConversationsRepository
import kotlin.time.Instant
import kotlin.uuid.Uuid

class ConversationsRepositoryImpl(
    private val conversationsApi: ConversationsApi,
    private val tokenStorage: TokenStorage,
    private val messageDao: MessageDao
) : ConversationsRepository {

    override suspend fun getMessages(
        matchId: Uuid,
        after: Instant?,
        limit: Int?
    ): MessagePage {
        return try {
            fetchMessagesFromNetwork(matchId, after, limit).also { page ->
                runCatching {
                    cacheMessages(matchId, page.messages, isInitialLoad = after == null)
                }
            }
        } catch (e: Exception) {
            loadMessagesFromCache(matchId) ?: throw e
        }
    }

    override suspend fun sendMessage(
        matchId: Uuid,
        draft: MessageDraft
    ): Message {
        conversationsApi.applyToken(tokenStorage)

        val response = conversationsApi.sendMessage(
            matchId = matchId.toString(),
            sendMessageDto = SendMessageDto(
                content = draft.content,
                idempotencyKey = draft.idempotencyKey
            )
        ).bodyOrThrow()

        val message = MatchesMapper.messageItemToDomain(response.data)

        runCatching {
            val entity = LocalMapper.messageToEntity(matchId, message)
            messageDao.insertAll(listOf(entity))
            messageDao.trimMessages(matchId.toString(), MAX_CACHED_MESSAGES)
        }

        return message
    }

    private suspend fun fetchMessagesFromNetwork(
        matchId: Uuid,
        after: Instant?,
        limit: Int?
    ): MessagePage {
        conversationsApi.applyToken(tokenStorage)

        val response = conversationsApi.getMessages(
            matchId = matchId.toString(),
            after = after?.toString(),
            limit = limit
        ).bodyOrThrow()

        val data = response.data
        return MessagePage(
            messages = data.messages.map { MatchesMapper.messageItemToDomain(it) },
            pageInfo = PageInfo(total = data.meta.total, hasMore = data.meta.hasMore)
        )
    }

    private suspend fun cacheMessages(
        matchId: Uuid,
        messages: List<Message>,
        isInitialLoad: Boolean
    ) {
        val entities = messages.map { LocalMapper.messageToEntity(matchId, it) }
        if (isInitialLoad) {
            messageDao.replaceMessages(
                matchId.toString(),
                entities.take(MAX_CACHED_MESSAGES)
            )
        } else {
            messageDao.insertAll(entities)
            messageDao.trimMessages(matchId.toString(), MAX_CACHED_MESSAGES)
        }
    }

    private suspend fun loadMessagesFromCache(matchId: Uuid): MessagePage? {
        val cached = messageDao.getMessages(matchId.toString(), MAX_CACHED_MESSAGES)
        if (cached.isEmpty()) return null
        return MessagePage(
            messages = cached.map { LocalMapper.entityToMessage(it) }
        )
    }

    private companion object {
        const val MAX_CACHED_MESSAGES = 20
    }
}
