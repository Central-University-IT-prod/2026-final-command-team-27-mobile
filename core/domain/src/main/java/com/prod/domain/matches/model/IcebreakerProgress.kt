package com.prod.domain.matches.model

data class IcebreakerProgress(
    val myAnswer: String,
    val chatUnlocked: Boolean,
    val partnerAnswer: String? = null
)
