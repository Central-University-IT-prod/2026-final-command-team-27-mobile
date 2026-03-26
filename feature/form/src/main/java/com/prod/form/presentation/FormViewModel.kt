package com.prod.form.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prod.data.remote.runSafeCatching
import com.prod.domain.matches.model.Target
import com.prod.domain.profile.model.Gender
import com.prod.domain.profile.service.PhotoUploadSourceResolver
import com.prod.domain.profile.usecase.CompleteOnboardingUseCase
import com.prod.domain.profile.usecase.GetTagsUseCase
import com.prod.domain.profile.usecase.UploadPhotoUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.Period

class FormViewModel(
    private val uploadPhotoUseCase: UploadPhotoUseCase,
    private val completeOnboardingUseCase: CompleteOnboardingUseCase,
    private val photoUploadSourceResolver: PhotoUploadSourceResolver,
    private val getTagsUseCase: GetTagsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(FormState())
    val state: StateFlow<FormState> = _state.asStateFlow()

    private val _events = Channel<FormEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        loadTags()
    }

    fun retryLoadTags() {
        loadTags()
    }

    private fun loadTags() {
        viewModelScope.launch {
            _state.update {
                it.copy(goal = it.goal.copy(tagsLoading = true, tagsLoadError = false))
            }
            runSafeCatching { getTagsUseCase() }
                .onSuccess { tags ->
                    _state.update {
                        it.copy(
                            goal = it.goal.copy(
                                availableTags = tags,
                                tagsLoading = false,
                                tagsLoadError = false
                            )
                        )
                    }
                }
                .onFailure {
                    _state.update {
                        it.copy(
                            goal = it.goal.copy(
                                tagsLoading = false,
                                tagsLoadError = true
                            )
                        )
                    }
                }
        }
    }

    fun onNameChanged(name: String) {
        val filtered = name.replace("\\s".toRegex(), "")
        _state.update {
            it.copy(
                personal = it.personal.copy(
                    name = filtered,
                    nameError = false
                )
            )
        }
    }

    fun onPhotoSelected(uri: String) {
        _state.update {
            it.copy(
                personal = it.personal.copy(
                    photoUri = uri,
                    photoError = false
                )
            )
        }
    }

    fun onGenderSelected(gender: Gender) {
        _state.update {
            it.copy(
                profile = it.profile.copy(
                    gender = gender,
                    genderError = false
                )
            )
        }
    }

    fun onLookingForToggled(gender: Gender) {
        _state.update { state ->
            val current = state.profile.lookingFor
            val updated = if (gender in current) current - gender else current + gender

            state.copy(
                profile = state.profile.copy(
                    lookingFor = updated,
                    lookingForError = false
                )
            )
        }
    }

    fun onBirthDateSelected(date: LocalDate) {
        _state.update {
            it.copy(
                profile = it.profile.copy(
                    birthDate = date,
                    birthDateError = false
                )
            )
        }
    }

    fun onBioChanged(bio: String) {
        if (bio.length > MAX_BIO_LENGTH) return
        _state.update {
            it.copy(
                profile = it.profile.copy(
                    bio = bio,
                    bioError = false
                )
            )
        }
    }

    fun onTagToggled(tag: String) {
        _state.update { state ->
            val current = state.goal.selectedTags
            val updated = if (tag in current) current - tag else current + tag
            state.copy(
                goal = state.goal.copy(
                    selectedTags = updated,
                    tagsError = false
                )
            )
        }
    }

    fun onTargetToggled(target: Target) {
        _state.update { state ->
            val current = state.goal.selectedTargets
            val updated = if (target in current) current - target else current + target
            state.copy(
                goal = state.goal.copy(
                    selectedTargets = updated,
                    targetError = false
                )
            )
        }
    }

    fun onFinish() {
        if (_state.value.isSubmitting) return
        validateGoalAndSubmit()
    }

    fun next() {
        if (_state.value.isSubmitting) return
        when (_state.value.step) {
            FormStep.PERSONAL -> validateAndProceedPersonal()
            FormStep.PROFILE -> validateAndProceedProfile()
            FormStep.GOAL -> validateGoalAndSubmit()
        }
    }

    fun back() {
        if (_state.value.isSubmitting) return
        val prevStep = when (_state.value.step) {
            FormStep.PERSONAL -> return
            FormStep.PROFILE -> FormStep.PERSONAL
            FormStep.GOAL -> FormStep.PROFILE
        }
        _state.update { it.copy(step = prevStep) }
    }

    fun onSnackbarDismissed() {
        _state.update { it.copy(snackbar = null) }
    }

    private fun validateAndProceedPersonal() {
        val personal = _state.value.personal

        val nameValid = personal.name.isNotBlank()
        val photoValid = personal.photoUri != null

        if (!nameValid || !photoValid) {
            _state.update {
                it.copy(
                    personal = it.personal.copy(
                        nameError = !nameValid,
                        photoError = !photoValid
                    )
                )
            }
            return
        }

        _state.update { it.copy(step = FormStep.PROFILE) }
    }

    private fun validateAndProceedProfile() {
        val profile = _state.value.profile

        val genderValid = profile.gender != null
        val lookingForValid = profile.lookingFor.isNotEmpty()
        val ageValid = profile.birthDate != null &&
                isAtLeast18(profile.birthDate)
        val bioValid = profile.bio.isNotBlank()

        if (!genderValid || !lookingForValid || !ageValid || !bioValid) {
            _state.update {
                it.copy(
                    profile = it.profile.copy(
                        genderError = !genderValid,
                        lookingForError = !lookingForValid,
                        birthDateError = !ageValid,
                        bioError = !bioValid
                    )
                )
            }
            return
        }

        _state.update { it.copy(step = FormStep.GOAL) }
    }

    private fun validateGoalAndSubmit() {
        val goal = _state.value.goal

        val tagsValid = goal.selectedTags.size >= MIN_TAGS
        val targetValid = goal.selectedTargets.isNotEmpty()

        if (!tagsValid || !targetValid) {
            _state.update {
                it.copy(
                    goal = it.goal.copy(
                        tagsError = !tagsValid,
                        targetError = !targetValid
                    )
                )
            }
            return
        }

        submitForm()
    }

    private fun submitForm() {
        val currentState = _state.value
        val photoUri = currentState.personal.photoUri ?: return
        val gender = currentState.profile.gender ?: return
        val birthDate = currentState.profile.birthDate ?: return
        val lookingFor = GENDER_ORDER.filter { it in currentState.profile.lookingFor }
        if (lookingFor.isEmpty()) return

        _state.update {
            it.copy(
                isSubmitting = true,
                snackbar = null
            )
        }

        viewModelScope.launch {
            runSafeCatching {
                val photoSource = photoUploadSourceResolver.resolve(photoUri)
                uploadPhotoUseCase(
                    photoBytes = photoSource.bytes,
                    fileName = photoSource.fileName,
                    contentType = photoSource.contentType
                )
                completeOnboardingUseCase(
                    name = currentState.personal.name,
                    birthDate = birthDate,
                    gender = gender,
                    lookingFor = lookingFor,
                    bio = currentState.profile.bio.trim().ifBlank { null },
                    lifestyleTags = currentState.goal.selectedTags.toList()
                )
            }.onSuccess {
                _state.update { state ->
                    state.copy(isSubmitting = false)
                }
                _events.send(FormEvent.FormCompleted)
            }.onFailure {
                _state.update { state ->
                    state.copy(
                        isSubmitting = false,
                        snackbar = FormSnackbarMessage.SubmissionError
                    )
                }
            }
        }
    }

    private fun isAtLeast18(date: LocalDate): Boolean =
        Period.between(date, LocalDate.now()).years >= MIN_AGE

    private companion object {
        const val MIN_AGE = 18
        const val MAX_BIO_LENGTH = 200
        const val MIN_TAGS = 3
        val GENDER_ORDER = listOf(Gender.MALE, Gender.FEMALE)
    }
}
