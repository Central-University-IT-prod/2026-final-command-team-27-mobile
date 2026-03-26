package com.prod.domain.interactions.model

import kotlin.uuid.Uuid

data class ReactionOutcome(
    val status: Status,
    val matchId: Uuid? = null
) {
    enum class Status {
        RECORDED,
        MATCHED
    }
}
