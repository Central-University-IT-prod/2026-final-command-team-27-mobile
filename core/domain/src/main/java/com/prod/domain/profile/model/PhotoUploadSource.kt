package com.prod.domain.profile.model

data class PhotoUploadSource(
    val bytes: ByteArray,
    val fileName: String,
    val contentType: String?
)
