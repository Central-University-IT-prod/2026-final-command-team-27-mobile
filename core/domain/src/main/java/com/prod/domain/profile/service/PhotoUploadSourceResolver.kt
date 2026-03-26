package com.prod.domain.profile.service

import com.prod.domain.profile.model.PhotoUploadSource

interface PhotoUploadSourceResolver {
    suspend fun resolve(photoUri: String): PhotoUploadSource
}
