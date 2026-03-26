package com.prod.domain.recommendations.model

import com.prod.domain.profile.model.PublicProfile

data class Recommendation(
    val profile: PublicProfile,
    val compatibility: Compatibility,
    val isInterestedInYou: Boolean = false
)
