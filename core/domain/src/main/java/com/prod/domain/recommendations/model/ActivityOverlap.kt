package com.prod.domain.recommendations.model

data class ActivityOverlap(
    val slot: Slot,
    val label: String,
    val profileActivity: String,
    val recommendationActivity: String,
    val aligned: Boolean
) {
    enum class Slot {
        MORNING,
        AFTERNOON,
        EVENING,
        FRIDAY,
        WEEKEND
    }
}
