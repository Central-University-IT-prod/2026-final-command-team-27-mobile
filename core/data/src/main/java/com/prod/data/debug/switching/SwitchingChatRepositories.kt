package com.prod.data.debug.switching

import com.prod.data.debug.DebugDataSourceResolver
import com.prod.data.debug.DebugLogger
import com.prod.data.debug.json.DebugJsonPresetManager
import com.prod.data.debug.model.DebugDomain
import com.prod.data.debug.model.DebugLogLevel
import com.prod.data.debug.mock.MockChatSocketRepository
import com.prod.data.debug.mock.MockConversationsRepository
import com.prod.data.debug.mock.MockMatchesRepository
import com.prod.data.repository.conversations.ConversationsRepositoryImpl
import com.prod.data.repository.matches.MatchesRepositoryImpl
import com.prod.data.socket.ChatSocketRepositoryImpl
import com.prod.domain.chat.model.ChatSocketEvent
import com.prod.domain.chat.model.ConnectionState
import com.prod.domain.chat.repository.ChatSocketRepository
import com.prod.domain.conversations.model.Message
import com.prod.domain.conversations.model.MessageDraft
import com.prod.domain.conversations.model.MessagePage
import com.prod.domain.conversations.repository.ConversationsRepository
import com.prod.domain.matches.model.Match
import com.prod.domain.matches.model.MatchClosure
import com.prod.domain.matches.model.MatchPage
import com.prod.domain.matches.model.MatchState
import com.prod.domain.matches.repository.MatchesRepository
import kotlin.time.Instant
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

class SwitchingMatchesRepository(
    private val liveRepository: MatchesRepositoryImpl,
    private val mockRepository: MockMatchesRepository,
    private val resolver: DebugDataSourceResolver,
    private val logger: DebugLogger,
    private val jsonPresetManager: DebugJsonPresetManager
) : MatchesRepository {
    override suspend fun getMatches(
        state: MatchState?,
        limit: Int?,
        offset: Int?
    ): MatchPage {
        return if (resolver.isMockEnabled(DebugDomain.CHATS)) {
            logger.client(
                title = "Mock Chats",
                message = "Список матчей получен из локального mock source",
                source = "SwitchingMatchesRepository",
                level = DebugLogLevel.SUCCESS,
                isMock = true
            )
            mockRepository.getMatches(state, limit, offset)
        } else if (resolver.isJsonPresetEnabled(DebugDomain.CHATS) &&
            jsonPresetManager.ensurePresetApplied(
                domain = DebugDomain.CHATS,
                presetId = resolver.presetIdFor(DebugDomain.CHATS)
            )
        ) {
            logger.client(
                title = "JSON Chats",
                message = "Список матчей получен из JSON-пресета",
                source = "SwitchingMatchesRepository",
                level = DebugLogLevel.SUCCESS,
                isMock = true
            )
            mockRepository.getMatches(state, limit, offset)
        } else {
            liveRepository.getMatches(state, limit, offset)
        }
    }

    override suspend fun getMatch(matchId: Uuid): Match {
        return if (resolver.isMockEnabled(DebugDomain.CHATS) || (
                resolver.isJsonPresetEnabled(DebugDomain.CHATS) &&
                    jsonPresetManager.ensurePresetApplied(
                        domain = DebugDomain.CHATS,
                        presetId = resolver.presetIdFor(DebugDomain.CHATS)
                    )
                )
        ) {
            mockRepository.getMatch(matchId)
        } else {
            liveRepository.getMatch(matchId)
        }
    }

    override suspend fun closeMatch(matchId: Uuid): MatchClosure {
        return if (resolver.isMockEnabled(DebugDomain.CHATS) || (
                resolver.isJsonPresetEnabled(DebugDomain.CHATS) &&
                    jsonPresetManager.ensurePresetApplied(
                        domain = DebugDomain.CHATS,
                        presetId = resolver.presetIdFor(DebugDomain.CHATS)
                    )
                )
        ) {
            mockRepository.closeMatch(matchId)
        } else {
            liveRepository.closeMatch(matchId)
        }
    }
}

class SwitchingConversationsRepository(
    private val liveRepository: ConversationsRepositoryImpl,
    private val mockRepository: MockConversationsRepository,
    private val resolver: DebugDataSourceResolver,
    private val logger: DebugLogger,
    private val jsonPresetManager: DebugJsonPresetManager
) : ConversationsRepository {
    override suspend fun getMessages(
        matchId: Uuid,
        after: Instant?,
        limit: Int?
    ): MessagePage {
        return if (resolver.isMockEnabled(DebugDomain.CHATS)) {
            logger.client(
                title = "Mock Chats",
                message = "Сообщения для чата $matchId загружены из mock source",
                source = "SwitchingConversationsRepository",
                level = DebugLogLevel.SUCCESS,
                isMock = true
            )
            mockRepository.getMessages(matchId, after, limit)
        } else if (resolver.isJsonPresetEnabled(DebugDomain.CHATS) &&
            jsonPresetManager.ensurePresetApplied(
                domain = DebugDomain.CHATS,
                presetId = resolver.presetIdFor(DebugDomain.CHATS)
            )
        ) {
            logger.client(
                title = "JSON Chats",
                message = "Сообщения для чата $matchId загружены из JSON-пресета",
                source = "SwitchingConversationsRepository",
                level = DebugLogLevel.SUCCESS,
                isMock = true
            )
            mockRepository.getMessages(matchId, after, limit)
        } else {
            liveRepository.getMessages(matchId, after, limit)
        }
    }

    override suspend fun sendMessage(
        matchId: Uuid,
        draft: MessageDraft
    ): Message {
        return if (resolver.isMockEnabled(DebugDomain.CHATS)) {
            logger.client(
                title = "Mock Chats",
                message = "Сообщение отправлено локально в mock chat",
                source = "SwitchingConversationsRepository",
                level = DebugLogLevel.SUCCESS,
                details = draft.content,
                isMock = true
            )
            mockRepository.sendMessage(matchId, draft)
        } else if (resolver.isJsonPresetEnabled(DebugDomain.CHATS) &&
            jsonPresetManager.ensurePresetApplied(
                domain = DebugDomain.CHATS,
                presetId = resolver.presetIdFor(DebugDomain.CHATS)
            )
        ) {
            logger.client(
                title = "JSON Chats",
                message = "Сообщение отправлено поверх JSON-пресета",
                source = "SwitchingConversationsRepository",
                level = DebugLogLevel.SUCCESS,
                details = draft.content,
                isMock = true
            )
            mockRepository.sendMessage(matchId, draft)
        } else {
            liveRepository.sendMessage(matchId, draft)
        }
    }
}

class SwitchingChatSocketRepository(
    private val liveRepository: ChatSocketRepositoryImpl,
    private val mockRepository: MockChatSocketRepository,
    private val resolver: DebugDataSourceResolver,
    private val logger: DebugLogger,
    private val jsonPresetManager: DebugJsonPresetManager
) : ChatSocketRepository {
    override val connectionState: StateFlow<ConnectionState>
        get() = activeRepository().connectionState

    override val events: Flow<ChatSocketEvent>
        get() = activeRepository().events

    override fun connect() {
        if (resolver.isMockEnabled(DebugDomain.CHATS) || resolver.isJsonPresetEnabled(DebugDomain.CHATS)) {
            if (resolver.isJsonPresetEnabled(DebugDomain.CHATS)) {
                jsonPresetManager.ensurePresetApplied(
                    domain = DebugDomain.CHATS,
                    presetId = resolver.presetIdFor(DebugDomain.CHATS)
                )
            }
            logger.client(
                title = "Mock Chats",
                message = "Socket disabled while chat overrides are enabled",
                source = "SwitchingChatSocketRepository",
                level = DebugLogLevel.WARNING,
                isMock = true
            )
        }
        activeRepository().connect()
    }

    override fun disconnect() = activeRepository().disconnect()

    override fun joinMatch(matchId: String) = activeRepository().joinMatch(matchId)

    override fun leaveMatch(matchId: String) = activeRepository().leaveMatch(matchId)

    override fun sendMessage(matchId: String, content: String, idempotencyKey: String) =
        activeRepository().sendMessage(matchId, content, idempotencyKey)

    override fun sendTyping(matchId: String) = activeRepository().sendTyping(matchId)

    override fun markRead(matchId: String) = activeRepository().markRead(matchId)

    private fun activeRepository(): ChatSocketRepository {
        return if (resolver.isMockEnabled(DebugDomain.CHATS) ||
            resolver.isJsonPresetEnabled(DebugDomain.CHATS)
        ) {
            mockRepository
        } else {
            liveRepository
        }
    }
}
