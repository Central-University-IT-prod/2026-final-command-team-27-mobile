package com.prod.domain.chat.repository

import com.prod.domain.chat.model.ChatSocketEvent
import com.prod.domain.chat.model.ConnectionState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface ChatSocketRepository {

    val connectionState: StateFlow<ConnectionState>

    val events: Flow<ChatSocketEvent>

    fun connect()

    fun disconnect()

    fun joinMatch(matchId: String)

    fun leaveMatch(matchId: String)

    fun sendMessage(matchId: String, content: String, idempotencyKey: String)

    fun sendTyping(matchId: String)

    fun markRead(matchId: String)
}
