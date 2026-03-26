package com.prod.form.presentation

import com.prod.domain.matches.model.Target
import com.prod.domain.profile.model.Gender
import com.prod.domain.profile.model.LifestyleTag
import java.time.LocalDate

enum class FormStep {
    PERSONAL,
    PROFILE,
    GOAL
}

data class PersonalState(
    val name: String = "",
    val nameError: Boolean = false,
    val photoUri: String? = null,
    val photoError: Boolean = false
)

data class ProfileState(
    val gender: Gender? = null,
    val genderError: Boolean = false,
    val lookingFor: Set<Gender> = emptySet(),
    val lookingForError: Boolean = false,
    val birthDate: LocalDate? = null,
    val birthDateError: Boolean = false,
    val bio: String = "",
    val bioError: Boolean = false
)

data class GoalState(
    val availableTags: List<LifestyleTag> = emptyList(),
    val selectedTags: Set<String> = emptySet(),
    val tagsError: Boolean = false,
    val selectedTargets: Set<Target> = emptySet(),
    val targetError: Boolean = false,
    val tagsLoading: Boolean = false,
    val tagsLoadError: Boolean = false
)

data class FormState(
    val step: FormStep = FormStep.PERSONAL,
    val personal: PersonalState = PersonalState(),
    val profile: ProfileState = ProfileState(),
    val goal: GoalState = GoalState(),
    val isSubmitting: Boolean = false,
    val snackbar: FormSnackbarMessage? = null
)

sealed interface FormSnackbarMessage {
    data object SubmissionError : FormSnackbarMessage
}
