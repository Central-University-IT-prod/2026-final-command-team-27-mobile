package com.prod.data.repository.matches

import com.prod.data.remote.PhotoUrlResolver
import com.prod.data.remote.generated.models.MatchPartner
import com.prod.data.remote.generated.models.MatchSummary
import com.prod.domain.common.PageInfo
import com.prod.domain.conversations.model.Message
import com.prod.domain.matches.model.Match
import com.prod.domain.matches.model.MatchState
import com.prod.domain.profile.model.Gender
import com.prod.domain.profile.model.PublicProfile
import com.prod.data.remote.generated.models.MatchLastMessage
import com.prod.data.remote.generated.models.MessageItem as ApiMessageItem

internal object MatchesMapper {

    fun matchStateToDomain(api: MatchSummary.Status): MatchState = when (api) {
        MatchSummary.Status.ACTIVE -> MatchState.ACTIVE
        MatchSummary.Status.CLOSED -> MatchState.CLOSED
    }

    fun matchStateToApiString(domain: MatchState): String = when (domain) {
        MatchState.ACTIVE -> "ACTIVE"
        MatchState.CLOSED -> "CLOSED"
    }

    fun matchSummaryToDomain(
        api: MatchSummary,
        photoUrlResolver: PhotoUrlResolver? = null
    ): Match = Match(
        id = api.id,
        profile = matchPartnerToDomain(api.partner, photoUrlResolver),
        state = matchStateToDomain(api.status),
        conversationStarters = api.conversationStarters.orEmpty(),
        createdAt = api.createdAt,
        compatibility = null,
        lastMessage = api.lastMessage?.let { matchLastMessageToDomain(it) },
        unreadCount = api.unreadCount
    )

    fun matchPartnerToDomain(
        api: MatchPartner,
        photoUrlResolver: PhotoUrlResolver? = null
    ): PublicProfile = PublicProfile(
        id = api.id,
        name = api.name,
        age = api.age,
        gender = partnerGenderToDomain(api.gender),
        photoUrl = api.photoUrl?.let { photoUrlResolver?.resolve(it) ?: it }.orEmpty(),
        bio = api.bio
    )

    private fun partnerGenderToDomain(api: MatchPartner.Gender): Gender = when (api) {
        MatchPartner.Gender.MALE -> Gender.MALE
        MatchPartner.Gender.FEMALE -> Gender.FEMALE
    }

    fun messageItemToDomain(api: ApiMessageItem): Message = Message(
        id = api.id,
        senderId = api.senderId,
        senderName = api.senderName,
        content = api.content,
        createdAt = api.createdAt,
        readAt = api.readAt
    )

    private fun matchLastMessageToDomain(api: MatchLastMessage): Message = Message(
        id = api.id,
        senderId = api.senderId,
        senderName = api.senderName,
        content = api.content,
        createdAt = api.createdAt,
        readAt = null
    )
}
