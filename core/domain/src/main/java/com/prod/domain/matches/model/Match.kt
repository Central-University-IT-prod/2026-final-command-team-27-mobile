package com.prod.domain.matches.model

import com.prod.domain.conversations.model.Message
import com.prod.domain.profile.model.PublicProfile
import com.prod.domain.recommendations.model.Compatibility
import kotlin.time.Instant
import kotlin.uuid.Uuid

data class Match(
    val id: Uuid,
    val profile: PublicProfile,
    val state: MatchState,
    val conversationStarters: List<String> = emptyList(),
    val createdAt: Instant,
    val compatibility: Compatibility? = null,
    val lastMessage: Message? = null,
    val unreadCount: Int? = null
)
