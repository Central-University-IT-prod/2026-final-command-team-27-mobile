package com.prod.domain.interactions.model

import kotlin.uuid.Uuid

data class Reaction(
    val targetUserId: Uuid,
    val action: ReactionAction
)
