package com.prod.domain.recommendations.usecase

import com.prod.domain.recommendations.model.RecommendationFeed
import com.prod.domain.recommendations.repository.RecommendationsRepository

class GetRecommendationsUseCase(
    private val repository: RecommendationsRepository
) {
    suspend operator fun invoke(limit: Int? = null): RecommendationFeed {
        return repository.getRecommendations(limit)
    }
}