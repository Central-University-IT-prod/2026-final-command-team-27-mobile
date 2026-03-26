@file:OptIn(ExperimentalUuidApi::class, ExperimentalTime::class)

package com.prod.data.repository.cashback

import com.prod.data.remote.TokenStorage
import com.prod.data.remote.applyToken
import com.prod.data.remote.bodyOrThrow
import com.prod.data.remote.generated.apis.CashbackApi
import com.prod.domain.cashback.model.CashbackOffer
import com.prod.domain.cashback.model.CashbackStatus
import com.prod.domain.cashback.model.CashbackType
import com.prod.domain.cashback.repository.CashbackRepository
import kotlin.time.ExperimentalTime
import kotlin.uuid.ExperimentalUuidApi
import com.prod.data.remote.generated.models.CashbackItem as ApiCashbackItem

class CashbackRepositoryImpl(
    private val cashbackApi: CashbackApi,
    private val tokenStorage: TokenStorage
) : CashbackRepository {

    override suspend fun getOffer(matchId: String): CashbackOffer? {
        cashbackApi.applyToken(tokenStorage)
        val response = cashbackApi.getCashbackOffer(matchId).bodyOrThrow()
        return response.data?.let(::mapToDomain)
    }

    override suspend fun claimCashback(
        offerId: String,
        matchId: String
    ): Result<CashbackOffer> {
        return try {
            cashbackApi.applyToken(tokenStorage)
            val response = cashbackApi.claimCashback(
                matchId = matchId,
                offerId = offerId
            ).bodyOrThrow()
            val offer = response.data
                ?: return Result.failure(IllegalStateException("No offer in response"))
            Result.success(mapToDomain(offer))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun mapToDomain(api: ApiCashbackItem): CashbackOffer = CashbackOffer(
        id = api.id,
        matchId = api.matchId.toString(),
        type = when (api.type) {
            ApiCashbackItem.Type.FIRST_MEETUP -> CashbackType.FIRST_MEETUP
            ApiCashbackItem.Type.REENGAGEMENT -> CashbackType.REENGAGEMENT
        },
        percentage = api.percentage,
        expiresAt = api.expiresAt,
        status = when (api.status) {
            ApiCashbackItem.Status.AVAILABLE -> CashbackStatus.AVAILABLE
            ApiCashbackItem.Status.CLAIMED -> CashbackStatus.CLAIMED
            ApiCashbackItem.Status.EXPIRED -> CashbackStatus.EXPIRED
        }
    )
}
