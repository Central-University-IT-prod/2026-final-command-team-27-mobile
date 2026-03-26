package com.prod.domain.chat.model

import com.prod.domain.conversations.model.Message
import com.prod.domain.meetups.model.Meetup

sealed interface ChatSocketEvent {

    data class JoinedRoom(val matchId: String) : ChatSocketEvent

    data class MessageReceived(val message: Message) : ChatSocketEvent

    data class ChatListUpdate(
        val matchId: String,
        val lastMessage: Message
    ) : ChatSocketEvent

    data class PartnerTyping(val userId: String) : ChatSocketEvent

    data class MatchClosed(
        val matchId: String,
        val reason: String
    ) : ChatSocketEvent

    data class SocketError(
        val code: String,
        val message: String
    ) : ChatSocketEvent

    data class MeetupRequested(val meetup: Meetup) : ChatSocketEvent

    data class MeetupUpdated(val meetup: Meetup) : ChatSocketEvent

    data class MessagesRead(
        val matchId: String,
        val readAt: kotlin.time.Instant
    ) : ChatSocketEvent

    data class PartnerOnline(val userId: String) : ChatSocketEvent

    data class PartnerOffline(val userId: String) : ChatSocketEvent
}
