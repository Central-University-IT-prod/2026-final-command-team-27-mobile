package com.prod.domain.profile.repository

import com.prod.domain.profile.model.LifestyleTag
import com.prod.domain.profile.model.Profile
import com.prod.domain.profile.model.ProfileChanges
import com.prod.domain.profile.model.ProfileDraft
import com.prod.domain.profile.model.ProfilePhoto

interface ProfileRepository {
    suspend fun getMyProfile(): Profile

    suspend fun completeOnboarding(draft: ProfileDraft): Profile

    suspend fun updateProfile(changes: ProfileChanges): Profile

    suspend fun uploadPhoto(
        photoBytes: ByteArray,
        fileName: String,
        contentType: String? = null
    ): ProfilePhoto

    suspend fun getAvailableTags(): List<LifestyleTag>
}
