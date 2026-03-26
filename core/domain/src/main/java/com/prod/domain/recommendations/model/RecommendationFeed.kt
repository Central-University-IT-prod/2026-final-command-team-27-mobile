package com.prod.domain.recommendations.model

data class RecommendationFeed(
    val recommendations: List<Recommendation>,
    val remainingToday: Int
)
