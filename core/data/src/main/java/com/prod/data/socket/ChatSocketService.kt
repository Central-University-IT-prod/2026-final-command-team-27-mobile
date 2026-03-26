package com.prod.data.socket

import android.util.Log
import com.prod.data.remote.TokenStorage
import com.prod.domain.chat.model.ChatSocketEvent
import com.prod.domain.chat.model.ConnectionState
import com.prod.domain.conversations.model.Message
import com.prod.domain.meetups.model.Meetup
import com.prod.domain.meetups.model.MeetupStatus
import io.socket.client.IO
import io.socket.client.Socket
import io.socket.engineio.client.transports.WebSocket
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject
import java.net.URI
import kotlin.time.Instant
import kotlin.uuid.Uuid

class ChatSocketService(
    private val baseUrl: String,
    private val tokenStorage: TokenStorage
) {
    private var socket: Socket? = null

    private val _connectionState = MutableStateFlow(ConnectionState.DISCONNECTED)
    val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    private val _events = MutableSharedFlow<ChatSocketEvent>(
        replay = 0,
        extraBufferCapacity = 64,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val events: SharedFlow<ChatSocketEvent> = _events.asSharedFlow()

    @Synchronized
    fun connect() {
        // Socket.IO disabled — chat uses HTTP polling + REST fallback
    }

    @Synchronized
    fun disconnect() {
        socket?.off()
        socket?.disconnect()
        socket = null
        _connectionState.value = ConnectionState.DISCONNECTED
    }

    fun joinMatch(matchId: String) {
        socket?.emit(EVENT_JOIN_MATCH, JSONObject().put(KEY_MATCH_ID, matchId))
    }

    fun leaveMatch(matchId: String) {
        socket?.emit(EVENT_LEAVE_MATCH, JSONObject().put(KEY_MATCH_ID, matchId))
    }

    fun sendMessage(matchId: String, content: String, idempotencyKey: String) {
        socket?.emit(
            EVENT_SEND_MESSAGE,
            JSONObject().apply {
                put(KEY_MATCH_ID, matchId)
                put("content", content)
                put("idempotencyKey", idempotencyKey)
            }
        )
    }

    fun sendTyping(matchId: String) {
        socket?.emit(EVENT_TYPING, JSONObject().put(KEY_MATCH_ID, matchId))
    }

    fun markRead(matchId: String) {
        socket?.emit(EVENT_MARK_READ, JSONObject().put(KEY_MATCH_ID, matchId))
    }

    private fun Socket.registerListeners() {
        on(Socket.EVENT_CONNECT) {
            Log.d(TAG, "Socket connected")
            _connectionState.value = ConnectionState.CONNECTED
        }
        on(Socket.EVENT_DISCONNECT) {
            Log.d(TAG, "Socket disconnected")
            _connectionState.value = ConnectionState.DISCONNECTED
        }
        on(Socket.EVENT_CONNECT_ERROR) { args ->
            Log.e(TAG, "Socket connect error: ${args.firstOrNull()}")
            _connectionState.value = ConnectionState.DISCONNECTED
        }

        on(EVENT_JOINED_MATCH) { args ->
            val data = args.firstOrNull() as? JSONObject ?: return@on
            runCatching {
                _events.tryEmit(
                    ChatSocketEvent.JoinedRoom(matchId = data.getString(KEY_MATCH_ID))
                )
                val partnerOnline = data.optBoolean("partnerOnline", false)
                _events.tryEmit(
                    if (partnerOnline) ChatSocketEvent.PartnerOnline(userId = "")
                    else ChatSocketEvent.PartnerOffline(userId = "")
                )
            }.onFailure { e -> Log.e(TAG, "Failed to parse joinedMatch", e) }
        }

        on(EVENT_NEW_MESSAGE) { args ->
            val data = args.firstOrNull() as? JSONObject ?: return@on
            runCatching {
                Message(
                    id = Uuid.parse(data.getString("id")),
                    senderId = Uuid.parse(data.getString("senderId")),
                    senderName = data.getString("senderName"),
                    content = data.getString("content"),
                    createdAt = Instant.parse(data.getString("createdAt")),
                    readAt = data.optString("readAt", null)
                        ?.takeIf { it != "null" && it.isNotEmpty() }
                        ?.let { Instant.parse(it) }
                )
            }.onSuccess { message ->
                _events.tryEmit(ChatSocketEvent.MessageReceived(message))
            }.onFailure { e ->
                Log.e(TAG, "Failed to parse newMessage", e)
            }
        }

        on(EVENT_PARTNER_TYPING) { args ->
            val data = args.firstOrNull() as? JSONObject ?: return@on
            _events.tryEmit(
                ChatSocketEvent.PartnerTyping(userId = data.optString("userId", ""))
            )
        }

        on(EVENT_PARTNER_ONLINE) { args ->
            val data = args.firstOrNull() as? JSONObject ?: return@on
            _events.tryEmit(
                ChatSocketEvent.PartnerOnline(userId = data.optString("userId", ""))
            )
        }

        on(EVENT_PARTNER_OFFLINE) { args ->
            val data = args.firstOrNull() as? JSONObject ?: return@on
            _events.tryEmit(
                ChatSocketEvent.PartnerOffline(userId = data.optString("userId", ""))
            )
        }

        on(EVENT_MATCH_CLOSED) { args ->
            val data = args.firstOrNull() as? JSONObject ?: return@on
            runCatching {
                ChatSocketEvent.MatchClosed(
                    matchId = data.getString(KEY_MATCH_ID),
                    reason = data.getString("reason")
                )
            }.onSuccess { event ->
                _events.tryEmit(event)
            }.onFailure { e ->
                Log.e(TAG, "Failed to parse matchClosed", e)
            }
        }

        on(EVENT_MESSAGES_READ) { args ->
            val data = args.firstOrNull() as? JSONObject ?: return@on
            runCatching {
                ChatSocketEvent.MessagesRead(
                    matchId = data.getString(KEY_MATCH_ID),
                    readAt = Instant.parse(data.getString("readAt"))
                )
            }.onSuccess { event ->
                _events.tryEmit(event)
            }.onFailure { e ->
                Log.e(TAG, "Failed to parse messagesRead", e)
            }
        }

        on(EVENT_ERROR) { args ->
            val data = args.firstOrNull() as? JSONObject ?: return@on
            _events.tryEmit(
                ChatSocketEvent.SocketError(
                    code = data.optString("code", "UNKNOWN"),
                    message = data.optString("message", "Unknown error")
                )
            )
        }

        on(EVENT_CHAT_LIST_UPDATE) { args ->
            val data = args.firstOrNull() as? JSONObject ?: return@on
            runCatching {
                val matchId = data.getString(KEY_MATCH_ID)
                val msgJson = data.getJSONObject("lastMessage")
                val message = Message(
                    id = Uuid.parse(msgJson.getString("id")),
                    senderId = Uuid.parse(msgJson.getString("senderId")),
                    senderName = msgJson.getString("senderName"),
                    content = msgJson.getString("content"),
                    createdAt = Instant.parse(msgJson.getString("createdAt")),
                    readAt = msgJson.optString("readAt", null)
                        ?.takeIf { it != "null" && it.isNotEmpty() }
                        ?.let { Instant.parse(it) }
                )
                ChatSocketEvent.ChatListUpdate(matchId = matchId, lastMessage = message)
            }.onSuccess { event ->
                _events.tryEmit(event)
            }.onFailure { e ->
                Log.e(TAG, "Failed to parse chatListUpdate", e)
            }
        }

        on(EVENT_MEETUP_REQUEST) { args ->
            val data = args.firstOrNull() as? JSONObject ?: return@on
            parseMeetup(data)?.let { meetup ->
                _events.tryEmit(ChatSocketEvent.MeetupRequested(meetup))
            }
        }

        on(EVENT_MEETUP_UPDATED) { args ->
            val data = args.firstOrNull() as? JSONObject ?: return@on
            parseMeetup(data)?.let { meetup ->
                _events.tryEmit(ChatSocketEvent.MeetupUpdated(meetup))
            }
        }
    }

    private fun parseMeetup(data: JSONObject): Meetup? = runCatching {
        Meetup(
            id = Uuid.parse(data.getString("id")),
            matchId = Uuid.parse(data.getString("matchId")),
            creatorId = Uuid.parse(data.getString("creatorId")),
            status = when (data.getString("status")) {
                "ACCEPTED" -> MeetupStatus.ACCEPTED
                "DECLINED" -> MeetupStatus.DECLINED
                "CANCELLED" -> MeetupStatus.CANCELLED
                else -> MeetupStatus.PENDING
            },
            dateTime = data.optString("dateTime", null)
                ?.takeIf { it != "null" && it.isNotEmpty() }
                ?.let { Instant.parse(it) },
            latitude = if (data.isNull("latitude")) null else data.getDouble("latitude"),
            longitude = if (data.isNull("longitude")) null else data.getDouble("longitude"),
            placeName = data.optString("placeName", null)
                ?.takeIf { it != "null" && it.isNotEmpty() },
            createdAt = Instant.parse(data.getString("createdAt"))
        )
    }.onFailure { e ->
        Log.e(TAG, "Failed to parse meetup event", e)
    }.getOrNull()

    private companion object {
        const val TAG = "ChatSocket"
        const val NAMESPACE = "/chat"
        const val KEY_MATCH_ID = "matchId"

        const val EVENT_JOIN_MATCH = "joinMatch"
        const val EVENT_LEAVE_MATCH = "leaveMatch"
        const val EVENT_SEND_MESSAGE = "sendMessage"
        const val EVENT_TYPING = "typing"
        const val EVENT_MARK_READ = "markRead"

        const val EVENT_JOINED_MATCH = "joinedMatch"
        const val EVENT_NEW_MESSAGE = "newMessage"
        const val EVENT_CHAT_LIST_UPDATE = "chatListUpdate"
        const val EVENT_PARTNER_TYPING = "partnerTyping"
        const val EVENT_PARTNER_ONLINE = "partnerOnline"
        const val EVENT_PARTNER_OFFLINE = "partnerOffline"
        const val EVENT_MATCH_CLOSED = "matchClosed"
        const val EVENT_MESSAGES_READ = "messagesRead"
        const val EVENT_ERROR = "error"
        const val EVENT_MEETUP_REQUEST = "meetupRequest"
        const val EVENT_MEETUP_UPDATED = "meetupUpdated"
    }
}
