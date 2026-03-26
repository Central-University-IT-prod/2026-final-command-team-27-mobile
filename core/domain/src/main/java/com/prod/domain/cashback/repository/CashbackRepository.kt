package com.prod.domain.cashback.repository

import com.prod.domain.cashback.model.CashbackOffer

interface CashbackRepository {

    suspend fun getOffer(matchId: String): CashbackOffer?

    suspend fun claimCashback(
        offerId: String,
        matchId: String
    ): Result<CashbackOffer>
}
