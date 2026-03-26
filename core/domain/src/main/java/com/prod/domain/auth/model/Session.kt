package com.prod.domain.auth.model

import kotlin.uuid.Uuid

data class Session(
    val token: String,
    val userId: Uuid,
    val onboardingComplete: Boolean
)
