package com.prod.domain.profile.model

import kotlinx.datetime.LocalDate

data class ProfileDraft(
    val name: String,
    val birthDate: LocalDate,
    val gender: Gender,
    val lookingFor: List<Gender>,
    val bio: String? = null,
    val lifestyleTags: List<String> = emptyList()
)
