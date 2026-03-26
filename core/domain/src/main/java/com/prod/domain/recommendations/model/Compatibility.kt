package com.prod.domain.recommendations.model

import com.prod.domain.profile.model.LifestyleTag

data class Compatibility(
    val sharedTags: List<LifestyleTag>,
    val profileOnlyTags: List<LifestyleTag>,
    val recommendationOnlyTags: List<LifestyleTag>,
    val overlaps: List<ActivityOverlap>,
    val score: Float? = null
)
