package com.prod.data.socket

import com.prod.domain.chat.model.ChatSocketEvent
import com.prod.domain.chat.model.ConnectionState
import com.prod.domain.chat.repository.ChatSocketRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

class ChatSocketRepositoryImpl(
    private val socketService: ChatSocketService
) : ChatSocketRepository {

    override val connectionState: StateFlow<ConnectionState>
        get() = socketService.connectionState

    override val events: Flow<ChatSocketEvent>
        get() = socketService.events

    override fun connect() = socketService.connect()

    override fun disconnect() = socketService.disconnect()

    override fun joinMatch(matchId: String) = socketService.joinMatch(matchId)

    override fun leaveMatch(matchId: String) = socketService.leaveMatch(matchId)

    override fun sendMessage(matchId: String, content: String, idempotencyKey: String) =
        socketService.sendMessage(matchId, content, idempotencyKey)

    override fun sendTyping(matchId: String) = socketService.sendTyping(matchId)

    override fun markRead(matchId: String) = socketService.markRead(matchId)
}
