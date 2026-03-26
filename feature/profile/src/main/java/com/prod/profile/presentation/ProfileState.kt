package com.prod.profile.presentation

import com.prod.domain.matches.model.Target
import com.prod.domain.profile.model.Gender
import com.prod.domain.profile.model.LifestyleTag
import kotlinx.datetime.LocalDate

enum class ProfileError {
    LOAD_FAILED,
    SAVE_FAILED,
    LOGOUT_FAILED,
    TAGS_LOAD_FAILED
}

data class ProfileState(
    val isLoading: Boolean = true,
    val isEditing: Boolean = false,
    val isSaving: Boolean = false,
    val showDiscardDialog: Boolean = false,
    val showLogoutDialog: Boolean = false,
    val loggedOut: Boolean = false,
    val validationShake: Boolean = false,
    val profile: ProfileData? = null,
    val editForm: EditFormData = EditFormData(),
    val error: ProfileError? = null
)

data class ProfileData(
    val name: String,
    val age: Int?,
    val birthDate: LocalDate?,
    val gender: Gender,
    val lookingFor: List<Gender> = emptyList(),
    val bio: String?,
    val photoUrl: String?,
    val goals: List<Target>,
    val tags: List<LifestyleTag> = emptyList()
)

data class EditFormData(
    val name: String = "",
    val birthDate: LocalDate? = null,
    val birthDateError: Boolean = false,
    val bio: String = "",
    val lookingFor: Set<Gender> = emptySet(),
    val lookingForError: Boolean = false,
    val goals: Set<Target> = emptySet(),
    val goalsError: Boolean = false,
    val photoUri: String? = null,
    val originalPhotoUrl: String? = null,
    val availableTags: List<LifestyleTag> = emptyList(),
    val selectedTags: Set<String> = emptySet(),
    val tagsError: Boolean = false
)
