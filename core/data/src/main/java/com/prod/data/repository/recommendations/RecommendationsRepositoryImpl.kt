package com.prod.data.repository.recommendations

import com.prod.data.remote.PhotoUrlResolver
import com.prod.data.remote.TokenStorage
import com.prod.data.remote.applyToken
import com.prod.data.remote.bodyOrThrow
import com.prod.data.remote.generated.apis.RecommendationsApi
import com.prod.domain.recommendations.model.RecommendationFeed
import com.prod.domain.recommendations.repository.RecommendationsRepository

class RecommendationsRepositoryImpl(
    private val recommendationsApi: RecommendationsApi,
    private val tokenStorage: TokenStorage,
    private val photoUrlResolver: PhotoUrlResolver
) : RecommendationsRepository {

    override suspend fun getRecommendations(limit: Int?): RecommendationFeed {
        recommendationsApi.applyToken(tokenStorage)

        val response = recommendationsApi.getRecommendations(limit = limit).bodyOrThrow()
        return RecommendationsMapper.recommendationsDataToDomain(response.data, photoUrlResolver)
    }
}
