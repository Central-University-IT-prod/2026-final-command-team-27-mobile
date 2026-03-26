package com.prod.domain.profile.model

import kotlinx.datetime.LocalDate
import kotlin.time.Instant
import kotlin.uuid.Uuid

data class Profile(
    val id: Uuid,
    val email: String,
    val name: String,
    val birthDate: LocalDate,
    val gender: Gender,
    val lookingFor: List<Gender>,
    val streak: Int,
    val onboardingComplete: Boolean,
    val createdAt: Instant,
    val age: Int? = null,
    val bio: String? = null,
    val photoUrl: String? = null,
    val selectedTags: List<String> = emptyList()
)
