package com.prod.domain.profile.usecase

import com.prod.domain.profile.model.ProfilePhoto
import com.prod.domain.profile.repository.ProfileRepository

class UploadPhotoUseCase(
    private val repository: ProfileRepository
) {
    suspend operator fun invoke(
        photoBytes: ByteArray,
        fileName: String,
        contentType: String? = null
    ): ProfilePhoto {
        return repository.uploadPhoto(
            photoBytes = photoBytes,
            fileName = fileName,
            contentType = contentType
        )
    }
}