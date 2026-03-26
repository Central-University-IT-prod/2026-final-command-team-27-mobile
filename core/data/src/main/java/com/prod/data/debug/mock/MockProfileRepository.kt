package com.prod.data.debug.mock

import com.prod.domain.profile.model.LifestyleTag
import com.prod.domain.profile.model.Profile
import com.prod.domain.profile.model.ProfileChanges
import com.prod.domain.profile.model.ProfileDraft
import com.prod.domain.profile.model.ProfilePhoto
import com.prod.domain.profile.repository.ProfileRepository

class MockProfileRepository(
    private val store: DebugMockDataStore
) : ProfileRepository {
    override suspend fun getMyProfile(): Profile = store.getProfile()

    override suspend fun completeOnboarding(draft: ProfileDraft): Profile {
        return store.updateProfile {
            it.copy(
                name = draft.name,
                birthDate = draft.birthDate,
                gender = draft.gender,
                lookingFor = draft.lookingFor,
                bio = draft.bio,
                onboardingComplete = true,
                selectedTags = draft.lifestyleTags
            )
        }
    }

    override suspend fun updateProfile(changes: ProfileChanges): Profile {
        return store.updateProfile { current ->
            current.copy(
                name = changes.name ?: current.name,
                birthDate = changes.birthDate ?: current.birthDate,
                bio = changes.bio ?: current.bio,
                lookingFor = changes.lookingFor ?: current.lookingFor,
                selectedTags = changes.selectedTags ?: current.selectedTags
            )
        }
    }

    override suspend fun uploadPhoto(
        photoBytes: ByteArray,
        fileName: String,
        contentType: String?
    ): ProfilePhoto {
        val photo = ProfilePhoto(
            url = "mock://debug-profile/$fileName"
        )
        store.updateProfile { it.copy(photoUrl = photo.url) }
        return photo
    }

    override suspend fun getAvailableTags(): List<LifestyleTag> =
        store.getAvailableTags()
}
