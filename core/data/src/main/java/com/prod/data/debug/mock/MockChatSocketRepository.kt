package com.prod.data.debug.mock

import com.prod.domain.chat.model.ChatSocketEvent
import com.prod.domain.chat.model.ConnectionState
import com.prod.domain.chat.repository.ChatSocketRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow

class MockChatSocketRepository : ChatSocketRepository {
    private val connection = MutableStateFlow(ConnectionState.DISCONNECTED)
    private val eventFlow = MutableSharedFlow<ChatSocketEvent>()

    override val connectionState: StateFlow<ConnectionState> = connection

    override val events: Flow<ChatSocketEvent> = eventFlow.asSharedFlow()

    override fun connect() = Unit

    override fun disconnect() = Unit

    override fun joinMatch(matchId: String) = Unit

    override fun leaveMatch(matchId: String) = Unit

    override fun sendMessage(matchId: String, content: String, idempotencyKey: String) = Unit

    override fun sendTyping(matchId: String) = Unit

    override fun markRead(matchId: String) = Unit
}
