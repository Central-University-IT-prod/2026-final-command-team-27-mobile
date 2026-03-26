package com.prod.data.remote

class PhotoUrlResolver(private val mediaBaseUrl: String) {

    fun resolve(relativeOrAbsoluteUrl: String?): String {
        if (relativeOrAbsoluteUrl.isNullOrBlank()) return ""
        if (relativeOrAbsoluteUrl.startsWith("http://") ||
            relativeOrAbsoluteUrl.startsWith("https://")
        ) {
            return relativeOrAbsoluteUrl
        }
        return mediaBaseUrl.trimEnd('/') + "/" + relativeOrAbsoluteUrl.trimStart('/')
    }
}
