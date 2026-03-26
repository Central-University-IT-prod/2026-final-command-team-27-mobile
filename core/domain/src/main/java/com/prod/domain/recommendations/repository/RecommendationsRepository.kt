package com.prod.domain.recommendations.repository

import com.prod.domain.recommendations.model.RecommendationFeed

interface RecommendationsRepository {
    suspend fun getRecommendations(limit: Int? = null): RecommendationFeed
}
