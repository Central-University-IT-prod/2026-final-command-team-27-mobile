package com.prod.data.repository.profile

import com.prod.data.remote.PhotoUrlResolver
import com.prod.data.remote.TokenStorage
import com.prod.data.remote.applyToken
import com.prod.data.remote.bodyOrThrow
import com.prod.data.remote.generated.apis.ProfileApi
import com.prod.data.remote.generated.models.OnboardingDto
import com.prod.data.remote.generated.models.UpdateProfileDto
import com.prod.data.repository.auth.AuthMapper
import com.prod.domain.profile.model.Gender
import com.prod.domain.profile.model.LifestyleTag
import com.prod.domain.profile.model.Profile
import com.prod.domain.profile.model.ProfileChanges
import com.prod.domain.profile.model.ProfileDraft
import com.prod.domain.profile.model.ProfilePhoto
import com.prod.domain.profile.repository.ProfileRepository
import io.ktor.client.request.forms.FormPart
import io.ktor.client.request.forms.InputProvider
import io.ktor.utils.io.core.ByteReadPacket

class ProfileRepositoryImpl(
    private val profileApi: ProfileApi,
    private val tokenStorage: TokenStorage,
    private val photoUrlResolver: PhotoUrlResolver
) : ProfileRepository {

    override suspend fun getMyProfile(): Profile {
        profileApi.applyToken(tokenStorage)
        val response = profileApi.updateProfile(UpdateProfileDto()).bodyOrThrow()
        return AuthMapper.profileToDomain(response.data, photoUrlResolver)
    }

    override suspend fun completeOnboarding(draft: ProfileDraft): Profile {
        profileApi.applyToken(tokenStorage)

        val response = profileApi.completeOnboarding(
            OnboardingDto(
                name = draft.name,
                birthDate = draft.birthDate,
                gender = genderToOnboardingGender(draft.gender),
                lookingFor = draft.lookingFor.map { genderToOnboardingLookingFor(it) },
                bio = draft.bio,
                selectedTags = draft.lifestyleTags.mapNotNull { tagToOnboardingTag(it) }.toSet()
            )
        ).bodyOrThrow()

        return AuthMapper.profileToDomain(response.data, photoUrlResolver)
    }

    override suspend fun updateProfile(changes: ProfileChanges): Profile {
        profileApi.applyToken(tokenStorage)

        val response = profileApi.updateProfile(
            UpdateProfileDto(
                name = changes.name,
                bio = changes.bio,
                lookingFor = changes.lookingFor?.map { genderToUpdateLookingFor(it) },
                selectedTags = changes.selectedTags?.mapNotNull { tagToUpdateTag(it) }?.toSet()
            )
        ).bodyOrThrow()

        return AuthMapper.profileToDomain(response.data, photoUrlResolver)
    }

    override suspend fun uploadPhoto(
        photoBytes: ByteArray,
        fileName: String,
        contentType: String?
    ): ProfilePhoto {
        profileApi.applyToken(tokenStorage)

        val formPart = FormPart(
            key = "photo",
            value = InputProvider { ByteReadPacket(photoBytes) },
            headers = io.ktor.http.Headers.build {
                append(io.ktor.http.HttpHeaders.ContentDisposition, "filename=\"$fileName\"")
                append(io.ktor.http.HttpHeaders.ContentType, contentType ?: "application/octet-stream")
            }
        )

        val response = profileApi.uploadPhoto(photo = formPart).bodyOrThrow()
        return ProfilePhoto(url = photoUrlResolver.resolve(response.data.photoUrl))
    }

    override suspend fun getAvailableTags(): List<LifestyleTag> {
        profileApi.applyToken(tokenStorage)

        val response = profileApi.getAvailableTags().bodyOrThrow()
        return response.data.tags.map { item ->
            LifestyleTag(
                tag = item.tag,
                label = item.label,
                emoji = item.emoji
            )
        }
    }

    private fun genderToOnboardingGender(gender: Gender): OnboardingDto.Gender = when (gender) {
        Gender.MALE -> OnboardingDto.Gender.MALE
        Gender.FEMALE -> OnboardingDto.Gender.FEMALE
    }

    private fun genderToOnboardingLookingFor(gender: Gender): OnboardingDto.LookingFor = when (gender) {
        Gender.MALE -> OnboardingDto.LookingFor.MALE
        Gender.FEMALE -> OnboardingDto.LookingFor.FEMALE
    }

    private fun genderToUpdateLookingFor(gender: Gender): UpdateProfileDto.LookingFor = when (gender) {
        Gender.MALE -> UpdateProfileDto.LookingFor.MALE
        Gender.FEMALE -> UpdateProfileDto.LookingFor.FEMALE
    }

    private fun tagToOnboardingTag(tag: String): OnboardingDto.SelectedTags? = runCatching {
        OnboardingDto.SelectedTags.valueOf(tag.uppercase())
    }.getOrNull()

    private fun tagToUpdateTag(tag: String): UpdateProfileDto.SelectedTags? = runCatching {
        UpdateProfileDto.SelectedTags.valueOf(tag.uppercase())
    }.getOrNull()
}
