package com.prod.data.repository.streak

import com.prod.data.remote.TokenStorage
import com.prod.data.remote.applyToken
import com.prod.data.remote.bodyOrThrow
import com.prod.data.remote.generated.apis.ProfileApi
import com.prod.domain.streak.model.Streak
import com.prod.domain.streak.repository.StreakRepository

class StreakRepositoryImpl(
    private val profileApi: ProfileApi,
    private val tokenStorage: TokenStorage
) : StreakRepository {

    override suspend fun getCurrentStreak(): Streak {
        profileApi.applyToken(tokenStorage)
        val response = profileApi.getCurrentStreak().bodyOrThrow()
        return StreakMapper.profileStreakToDomain(response.data)
    }

    override suspend fun incrementStreak(): Streak {
        profileApi.applyToken(tokenStorage)
        val response = profileApi.incrementStreak().bodyOrThrow()
        return StreakMapper.profileStreakToDomain(response.data)
    }
}
