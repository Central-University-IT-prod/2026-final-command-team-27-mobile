@file:OptIn(ExperimentalUuidApi::class, ExperimentalTime::class)

package com.prod.data.repository.cashback

import com.prod.domain.cashback.model.CashbackOffer
import com.prod.domain.cashback.model.CashbackStatus
import com.prod.domain.cashback.model.CashbackType
import com.prod.domain.cashback.repository.CashbackRepository
import kotlinx.coroutines.delay
import java.util.concurrent.ConcurrentHashMap
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours
import kotlin.time.ExperimentalTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

private const val MOCK_PERCENTAGE = 15
private const val CLAIM_DELAY_MS = 800L

class MockCashbackRepositoryImpl : CashbackRepository {

    private val cache = ConcurrentHashMap<String, CashbackOffer>()

    override suspend fun getOffer(matchId: String): CashbackOffer? {
        return cache.getOrPut(matchId) { createMockOffer(matchId) }
            .let { offer ->
                if (offer.status == CashbackStatus.AVAILABLE &&
                    offer.expiresAt < Clock.System.now()
                ) {
                    val expired = offer.copy(status = CashbackStatus.EXPIRED)
                    cache[matchId] = expired
                    expired
                } else {
                    offer
                }
            }
    }

    override suspend fun claimCashback(
        offerId: String,
        matchId: String
    ): Result<CashbackOffer> {
        delay(CLAIM_DELAY_MS)

        val existing = cache[matchId]
            ?: return Result.failure(IllegalStateException("Offer not found"))

        if (existing.status != CashbackStatus.AVAILABLE) {
            return Result.failure(
                IllegalStateException("Offer is ${existing.status}")
            )
        }

        val claimed = existing.copy(status = CashbackStatus.CLAIMED)
        cache[matchId] = claimed
        return Result.success(claimed)
    }

    private fun createMockOffer(matchId: String): CashbackOffer =
        CashbackOffer(
            id = Uuid.random(),
            matchId = matchId,
            type = CashbackType.FIRST_MEETUP,
            percentage = MOCK_PERCENTAGE,
            expiresAt = Clock.System.now() + 48.hours,
            status = CashbackStatus.AVAILABLE
        )
}
