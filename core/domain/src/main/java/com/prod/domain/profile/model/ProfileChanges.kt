package com.prod.domain.profile.model

import kotlinx.datetime.LocalDate

data class ProfileChanges(
    val name: String? = null,
    val birthDate: LocalDate? = null,
    val bio: String? = null,
    val lookingFor: List<Gender>? = null,
    val selectedTags: List<String>? = null
)
