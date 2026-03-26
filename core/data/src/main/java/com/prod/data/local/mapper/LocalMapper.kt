package com.prod.data.local.mapper

import com.prod.data.local.entity.MatchEntity
import com.prod.data.local.entity.MessageEntity
import com.prod.data.local.entity.OutgoingMessageEntity
import com.prod.domain.conversations.model.Message
import com.prod.domain.conversations.model.OutgoingMessage
import com.prod.domain.conversations.model.OutgoingMessageStatus
import com.prod.domain.matches.model.Match
import com.prod.domain.matches.model.MatchState
import com.prod.domain.profile.model.Gender
import com.prod.domain.profile.model.PublicProfile
import kotlinx.serialization.json.Json
import kotlin.time.Instant
import kotlin.uuid.Uuid

internal object LocalMapper {

    private val json = Json { ignoreUnknownKeys = true }

    fun matchToEntity(match: Match): MatchEntity = MatchEntity(
        id = match.id.toString(),
        profileId = match.profile.id.toString(),
        profileName = match.profile.name,
        profileAge = match.profile.age,
        profileGender = match.profile.gender.name,
        profilePhotoUrl = match.profile.photoUrl,
        profileBio = match.profile.bio,
        state = match.state.name,
        conversationStarters = json.encodeToString(match.conversationStarters),
        createdAt = match.createdAt.toEpochMilliseconds(),
        lastMessageId = match.lastMessage?.id?.toString(),
        lastMessageSenderId = match.lastMessage?.senderId?.toString(),
        lastMessageSenderName = match.lastMessage?.senderName,
        lastMessageContent = match.lastMessage?.content,
        lastMessageCreatedAt = match.lastMessage?.createdAt?.toEpochMilliseconds(),
        unreadCount = match.unreadCount
    )

    fun entityToMatch(entity: MatchEntity): Match = Match(
        id = Uuid.parse(entity.id),
        profile = PublicProfile(
            id = Uuid.parse(entity.profileId),
            name = entity.profileName,
            age = entity.profileAge,
            gender = Gender.valueOf(entity.profileGender),
            photoUrl = entity.profilePhotoUrl,
            bio = entity.profileBio
        ),
        state = MatchState.valueOf(entity.state),
        conversationStarters = json.decodeFromString(entity.conversationStarters),
        createdAt = Instant.fromEpochMilliseconds(entity.createdAt),
        lastMessage = run {
            val msgId = entity.lastMessageId ?: return@run null
            val senderId = entity.lastMessageSenderId ?: return@run null
            val senderName = entity.lastMessageSenderName ?: return@run null
            val content = entity.lastMessageContent ?: return@run null
            val createdAt = entity.lastMessageCreatedAt ?: return@run null
            Message(
                id = Uuid.parse(msgId),
                senderId = Uuid.parse(senderId),
                senderName = senderName,
                content = content,
                createdAt = Instant.fromEpochMilliseconds(createdAt)
            )
        },
        unreadCount = entity.unreadCount
    )

    fun messageToEntity(matchId: Uuid, message: Message): MessageEntity = MessageEntity(
        id = message.id.toString(),
        matchId = matchId.toString(),
        senderId = message.senderId.toString(),
        senderName = message.senderName,
        content = message.content,
        createdAt = message.createdAt.toEpochMilliseconds(),
        readAt = message.readAt?.toEpochMilliseconds()
    )

    fun entityToMessage(entity: MessageEntity): Message = Message(
        id = Uuid.parse(entity.id),
        senderId = Uuid.parse(entity.senderId),
        senderName = entity.senderName,
        content = entity.content,
        createdAt = Instant.fromEpochMilliseconds(entity.createdAt),
        readAt = entity.readAt?.let { Instant.fromEpochMilliseconds(it) }
    )

    fun outgoingMessageToEntity(message: OutgoingMessage): OutgoingMessageEntity = OutgoingMessageEntity(
        localId = message.localId,
        matchId = message.matchId.toString(),
        content = message.content,
        idempotencyKey = message.idempotencyKey,
        createdAt = message.createdAt.toEpochMilliseconds(),
        status = message.status.name,
        attemptCount = message.attemptCount,
        lastAttemptAt = message.lastAttemptAt?.toEpochMilliseconds(),
        serverMessageId = message.serverMessageId?.toString()
    )

    fun entityToOutgoingMessage(entity: OutgoingMessageEntity): OutgoingMessage = OutgoingMessage(
        localId = entity.localId,
        matchId = Uuid.parse(entity.matchId),
        content = entity.content,
        idempotencyKey = entity.idempotencyKey,
        createdAt = Instant.fromEpochMilliseconds(entity.createdAt),
        status = OutgoingMessageStatus.valueOf(entity.status),
        attemptCount = entity.attemptCount,
        lastAttemptAt = entity.lastAttemptAt?.let { Instant.fromEpochMilliseconds(it) },
        serverMessageId = entity.serverMessageId?.let(Uuid::parse)
    )
}
