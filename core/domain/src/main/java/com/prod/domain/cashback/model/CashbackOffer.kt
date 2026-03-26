package com.prod.domain.cashback.model

import kotlin.time.Instant
import kotlin.uuid.Uuid

data class CashbackOffer(
    val id: Uuid,
    val matchId: String,
    val type: CashbackType,
    val percentage: Int,
    val expiresAt: Instant,
    val status: CashbackStatus
)

enum class CashbackType {
    FIRST_MEETUP,
    REENGAGEMENT
}

enum class CashbackStatus {
    AVAILABLE,
    CLAIMED,
    EXPIRED
}
