package com.prod.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prod.data.remote.runSafeCatching
import com.prod.domain.matches.model.Target
import com.prod.domain.profile.model.Gender
import com.prod.domain.profile.model.LifestyleTag
import com.prod.domain.profile.model.Profile
import com.prod.domain.profile.model.ProfileChanges
import com.prod.domain.profile.repository.ProfileRepository
import com.prod.domain.profile.service.PhotoUploadSourceResolver
import com.prod.domain.profile.usecase.GetTagsUseCase
import com.prod.domain.profile.usecase.UpdateProfileUseCase
import com.prod.domain.profile.usecase.UploadPhotoUseCase
import com.prod.domain.session.usecase.LogoutUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.todayIn
import kotlinx.datetime.yearsUntil

private const val MIN_AGE = 18
private const val MIN_TAGS = 3
const val MAX_BIO_LENGTH = 300

class ProfileViewModel(
    private val profileRepository: ProfileRepository,
    private val getTagsUseCase: GetTagsUseCase,
    private val updateProfileUseCase: UpdateProfileUseCase,
    private val uploadPhotoUseCase: UploadPhotoUseCase,
    private val photoUploadSourceResolver: PhotoUploadSourceResolver,
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileState())
    val state = _state.asStateFlow()

    private var cachedTags: List<LifestyleTag> = emptyList()
    private var savedGoals: List<Target> = listOf(Target.RELATIONSHIPS)
    private var savedTagIds: Set<String> = emptySet()
    private var originalForm: EditFormData? = null

    init {
        loadProfile()
        loadTags()
    }

    private fun loadTags() {
        viewModelScope.launch {
            runSafeCatching { getTagsUseCase() }
                .onSuccess { tags ->
                    cachedTags = tags
                    refreshProfileTags()
                }
                .onFailure {
                    _state.update {
                        it.copy(error = ProfileError.TAGS_LOAD_FAILED)
                    }
                }
        }
    }

    private fun refreshProfileTags() {
        val current = _state.value.profile ?: return
        val resolvedTags = cachedTags.filter {
            it.tag in savedTagIds
        }
        _state.update {
            it.copy(profile = current.copy(tags = resolvedTags))
        }
    }

    private fun loadProfile() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            runSafeCatching {
                profileRepository.getMyProfile()
            }.onSuccess { profile ->
                savedTagIds = profile.selectedTags.toSet()
                _state.update {
                    it.copy(
                        isLoading = false,
                        profile = profile.toProfileData()
                    )
                }
            }.onFailure {
                _state.update { it.copy(isLoading = false, error = ProfileError.LOAD_FAILED) }
            }
        }
    }

    fun onDismissError() {
        _state.update { it.copy(error = null) }
    }

    fun onLogoutClick() {
        _state.update { it.copy(showLogoutDialog = true) }
    }

    fun onDismissLogoutDialog() {
        _state.update { it.copy(showLogoutDialog = false) }
    }

    fun onConfirmLogout() {
        _state.update { it.copy(showLogoutDialog = false) }
        viewModelScope.launch(Dispatchers.IO) {
            runSafeCatching { logoutUseCase() }
                .onSuccess {
                    _state.update { it.copy(loggedOut = true) }
                }
                .onFailure {
                    _state.update { it.copy(error = ProfileError.LOGOUT_FAILED) }
                }
        }
    }

    fun onEditClick() {
        val profile = _state.value.profile ?: return
        val form = EditFormData(
            name = profile.name,
            birthDate = profile.birthDate,
            bio = profile.bio.orEmpty(),
            lookingFor = profile.lookingFor.toSet(),
            goals = savedGoals.toSet(),
            photoUri = profile.photoUrl,
            originalPhotoUrl = profile.photoUrl,
            availableTags = cachedTags,
            selectedTags = savedTagIds
        )
        originalForm = form
        _state.update {
            it.copy(isEditing = true, editForm = form)
        }
    }

    fun onCancelEdit() {
        if (hasUnsavedChanges()) {
            _state.update {
                it.copy(showDiscardDialog = true)
            }
        } else {
            _state.update { it.copy(isEditing = false) }
        }
    }

    fun onConfirmDiscard() {
        _state.update {
            it.copy(
                isEditing = false,
                showDiscardDialog = false
            )
        }
    }

    fun onDismissDiscardDialog() {
        _state.update {
            it.copy(showDiscardDialog = false)
        }
    }

    fun onValidationShakeConsumed() {
        _state.update { it.copy(validationShake = false) }
    }

    fun onNameChanged(name: String) {
        _state.update {
            it.copy(editForm = it.editForm.copy(name = name))
        }
    }

    fun onBirthDateSelected(date: LocalDate) {
        _state.update {
            it.copy(
                editForm = it.editForm.copy(
                    birthDate = date,
                    birthDateError = false
                )
            )
        }
    }

    fun onBioChanged(bio: String) {
        if (bio.length > MAX_BIO_LENGTH) return
        _state.update {
            it.copy(editForm = it.editForm.copy(bio = bio))
        }
    }

    fun onLookingForToggled(gender: Gender) {
        _state.update { state ->
            val current = state.editForm.lookingFor
            val updated = if (gender in current) {
                current - gender
            } else {
                current + gender
            }
            state.copy(
                editForm = state.editForm.copy(
                    lookingFor = updated,
                    lookingForError = false
                )
            )
        }
    }

    fun onGoalToggled(target: Target) {
        _state.update { state ->
            val current = state.editForm.goals
            val updated = if (target in current) {
                current - target
            } else {
                current + target
            }
            state.copy(
                editForm = state.editForm.copy(
                    goals = updated,
                    goalsError = false
                )
            )
        }
    }

    fun onPhotoSelected(uri: String?) {
        _state.update {
            it.copy(editForm = it.editForm.copy(photoUri = uri))
        }
    }

    fun onTagToggled(tag: String) {
        _state.update { state ->
            val current = state.editForm.selectedTags
            val updated = if (tag in current) {
                current - tag
            } else {
                current + tag
            }
            state.copy(
                editForm = state.editForm.copy(
                    selectedTags = updated,
                    tagsError = false
                )
            )
        }
    }

    fun onSaveClick() {
        if (_state.value.isSaving) return
        val form = _state.value.editForm
        val birthDateValid = form.birthDate != null &&
            isAtLeast18(form.birthDate)
        val lookingForValid = form.lookingFor.isNotEmpty()
        val tagsValid = form.selectedTags.size >= MIN_TAGS
        val goalsValid = form.goals.isNotEmpty()

        if (!birthDateValid || !lookingForValid || !tagsValid || !goalsValid) {
            _state.update {
                it.copy(
                    validationShake = true,
                    editForm = it.editForm.copy(
                        birthDateError = !birthDateValid,
                        lookingForError = !lookingForValid,
                        tagsError = !tagsValid,
                        goalsError = !goalsValid
                    )
                )
            }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isSaving = true) }

            val formData = _state.value.editForm

            runSafeCatching {
                uploadPhotoIfChanged(formData)

                val changes = ProfileChanges(
                    name = formData.name,
                    birthDate = formData.birthDate,
                    bio = formData.bio.ifBlank { null },
                    lookingFor = GENDER_ORDER.filter { it in formData.lookingFor },
                    selectedTags = formData.selectedTags.toList()
                )
                updateProfileUseCase(changes)

                profileRepository.getMyProfile()
            }.onSuccess { freshProfile ->
                savedGoals = formData.goals.toList()
                savedTagIds = freshProfile.selectedTags.toSet()
                val resolvedTags = cachedTags.filter {
                    it.tag in savedTagIds
                }

                _state.update { state ->
                    state.copy(
                        isEditing = false,
                        isSaving = false,
                        profile = freshProfile.toProfileData().copy(
                            goals = savedGoals,
                            tags = resolvedTags
                        )
                    )
                }
            }.onFailure {
                _state.update { it.copy(isSaving = false, error = ProfileError.SAVE_FAILED) }
            }
        }
    }

    private fun hasUnsavedChanges(): Boolean {
        val original = originalForm ?: return false
        val current = _state.value.editForm
        return current.name != original.name ||
            current.bio != original.bio ||
            current.lookingFor != original.lookingFor ||
            current.goals != original.goals ||
            current.photoUri != original.photoUri ||
            current.selectedTags != original.selectedTags ||
            current.birthDate != original.birthDate
    }

    private suspend fun uploadPhotoIfChanged(
        form: EditFormData
    ) {
        val newUri = form.photoUri ?: return
        if (newUri == form.originalPhotoUrl) return

        val source = photoUploadSourceResolver.resolve(newUri)
        uploadPhotoUseCase(
            photoBytes = source.bytes,
            fileName = source.fileName,
            contentType = source.contentType
        )
    }

    private fun isAtLeast18(date: LocalDate?): Boolean {
        date ?: return false
        val today = kotlin.time.Clock.System.todayIn(
            kotlinx.datetime.TimeZone.currentSystemDefault()
        )
        return date.yearsUntil(today) >= MIN_AGE
    }

    private fun Profile.toProfileData(): ProfileData {
        val resolvedTags = cachedTags.filter {
            it.tag in savedTagIds
        }
        return ProfileData(
            name = name,
            age = age,
            birthDate = birthDate,
            gender = gender,
            lookingFor = lookingFor,
            bio = bio,
            photoUrl = photoUrl,
            goals = savedGoals,
            tags = resolvedTags
        )
    }

    private companion object {
        val GENDER_ORDER = listOf(Gender.MALE, Gender.FEMALE)
    }
}
