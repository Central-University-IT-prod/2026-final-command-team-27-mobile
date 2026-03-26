package com.prod.data.profile

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PhotoUploadFormatTest {

    @Test
    fun `detectPhotoFormat prefers image signature`() {
        val jpegBytes = byteArrayOf(
            0xFF.toByte(),
            0xD8.toByte(),
            0xFF.toByte(),
            0x00
        )

        val detectedFormat = detectPhotoFormat(
            bytes = jpegBytes,
            contentType = "image/webp",
            fileName = "avatar.webp"
        )

        assertEquals(SupportedPhotoFormat.Jpeg, detectedFormat)
    }

    @Test
    fun `detectPhotoFormat falls back to mime type when signature is unsupported`() {
        val detectedFormat = detectPhotoFormat(
            bytes = byteArrayOf(0x00, 0x01, 0x02),
            contentType = "image/png",
            fileName = "avatar.bin"
        )

        assertEquals(SupportedPhotoFormat.Png, detectedFormat)
    }

    @Test
    fun `detectPhotoFormat falls back to file extension when mime type is missing`() {
        val detectedFormat = detectPhotoFormat(
            bytes = byteArrayOf(0x00, 0x01, 0x02),
            contentType = null,
            fileName = "avatar.JPEG"
        )

        assertEquals(SupportedPhotoFormat.Jpeg, detectedFormat)
    }

    @Test
    fun `detectPhotoFormat returns null for unsupported image formats`() {
        val detectedFormat = detectPhotoFormat(
            bytes = byteArrayOf(0x52, 0x49, 0x46, 0x46),
            contentType = "image/webp",
            fileName = "avatar.webp"
        )

        assertNull(detectedFormat)
    }

    @Test
    fun `normalizePhotoFileName rewrites extension to supported format`() {
        val normalizedFileName = normalizePhotoFileName(
            fileName = "avatar.heic",
            format = SupportedPhotoFormat.Jpeg
        )

        assertEquals("avatar.jpg", normalizedFileName)
    }
}
