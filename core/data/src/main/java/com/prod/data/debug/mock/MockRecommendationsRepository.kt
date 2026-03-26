package com.prod.data.debug.mock

import com.prod.domain.recommendations.model.RecommendationFeed
import com.prod.domain.recommendations.repository.RecommendationsRepository

class MockRecommendationsRepository(
    private val store: DebugMockDataStore
) : RecommendationsRepository {
    override suspend fun getRecommendations(limit: Int?): RecommendationFeed =
        store.getRecommendationFeed(limit)
}
