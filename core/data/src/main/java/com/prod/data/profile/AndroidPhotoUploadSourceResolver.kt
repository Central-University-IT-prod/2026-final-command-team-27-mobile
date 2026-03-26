package com.prod.data.profile

import android.content.ContentResolver
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import android.util.Log
import android.webkit.MimeTypeMap
import androidx.core.net.toUri
import com.prod.domain.profile.model.PhotoUploadSource
import com.prod.domain.profile.service.PhotoUploadSourceResolver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

class AndroidPhotoUploadSourceResolver(
    private val context: Context
) : PhotoUploadSourceResolver {

    override suspend fun resolve(photoUri: String): PhotoUploadSource =
        withContext(Dispatchers.IO) {
            val uri = photoUri.toUri()
            val contentResolver = context.contentResolver
            val rawContentType = contentResolver.getType(uri)
            val rawFileName = resolveFileName(contentResolver, uri, rawContentType)

            val compressed = compressToJpeg(contentResolver, uri)
            val fileName = normalizePhotoFileName(rawFileName, SupportedPhotoFormat.Jpeg)

            Log.d(TAG, "resolve: uri=$uri, contentType=$rawContentType, " +
                "outputSize=${compressed.size} bytes, fileName=$fileName")

            PhotoUploadSource(
                bytes = compressed,
                fileName = fileName,
                contentType = SupportedPhotoFormat.Jpeg.mimeType
            )
        }

    private fun resolveFileName(
        contentResolver: ContentResolver,
        uri: Uri,
        contentType: String?
    ): String {
        queryDisplayName(contentResolver, uri)?.takeIf { it.isNotBlank() }?.let {
            return it
        }

        uri.lastPathSegment
            ?.substringAfterLast('/')
            ?.takeIf { it.isNotBlank() }
            ?.let { return it }

        val extension = MimeTypeMap.getSingleton()
            .getExtensionFromMimeType(contentType)
            ?.let { ".$it" }
            ?: ".jpg"

        return "profile_photo$extension"
    }

    private fun queryDisplayName(
        contentResolver: ContentResolver,
        uri: Uri
    ): String? {
        if (uri.scheme != ContentResolver.SCHEME_CONTENT) return null

        return contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null
        )?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (nameIndex == -1 || !cursor.moveToFirst()) {
                null
            } else {
                cursor.getString(nameIndex)
            }
        }
    }

    private fun compressToJpeg(
        contentResolver: ContentResolver,
        uri: Uri
    ): ByteArray {
        val bitmap = decodeBitmapScaled(contentResolver, uri)
            ?: error("Unable to decode photo from uri: $uri")

        return try {
            ByteArrayOutputStream().use { outputStream ->
                check(bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, outputStream)) {
                    "Unable to encode photo as JPEG"
                }
                outputStream.toByteArray()
            }
        } finally {
            bitmap.recycle()
        }
    }

    private fun decodeBitmapScaled(
        contentResolver: ContentResolver,
        uri: Uri
    ): Bitmap? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            ImageDecoder.decodeBitmap(
                ImageDecoder.createSource(contentResolver, uri)
            ) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val width = info.size.width
                val height = info.size.height
                if (width > MAX_DIMENSION || height > MAX_DIMENSION) {
                    val scale = MAX_DIMENSION.toFloat() / maxOf(width, height)
                    decoder.setTargetSize(
                        (width * scale).toInt(),
                        (height * scale).toInt()
                    )
                }
            }
        } else {
            val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, boundsOptions)
            }

            var sampleSize = 1
            while (boundsOptions.outWidth / sampleSize > MAX_DIMENSION ||
                boundsOptions.outHeight / sampleSize > MAX_DIMENSION
            ) {
                sampleSize *= 2
            }

            val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val bitmap = contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, decodeOptions)
            } ?: return null

            val maxDim = maxOf(bitmap.width, bitmap.height)
            if (maxDim > MAX_DIMENSION) {
                val scale = MAX_DIMENSION.toFloat() / maxDim
                val scaled = Bitmap.createScaledBitmap(
                    bitmap,
                    (bitmap.width * scale).toInt(),
                    (bitmap.height * scale).toInt(),
                    true
                )
                bitmap.recycle()
                scaled
            } else {
                bitmap
            }
        }
    }

    private companion object {
        const val TAG = "PhotoResolver"
        const val JPEG_QUALITY = 80
        const val MAX_DIMENSION = 2048
    }
}

internal enum class SupportedPhotoFormat(
    val mimeType: String,
    val extension: String
) {
    Jpeg(mimeType = "image/jpeg", extension = "jpg"),
    Png(mimeType = "image/png", extension = "png")
}

internal fun detectPhotoFormat(
    bytes: ByteArray,
    contentType: String?,
    fileName: String
): SupportedPhotoFormat? {
    detectPhotoFormat(bytes)?.let { return it }
    detectPhotoFormat(contentType)?.let { return it }
    return detectPhotoFormatFromFileName(fileName)
}

internal fun normalizePhotoFileName(
    fileName: String,
    format: SupportedPhotoFormat
): String {
    val baseName = fileName.substringBeforeLast('.').ifBlank { "profile_photo" }
    return "$baseName.${format.extension}"
}

private fun detectPhotoFormat(bytes: ByteArray): SupportedPhotoFormat? {
    if (bytes.size >= 3 &&
        bytes[0] == 0xFF.toByte() &&
        bytes[1] == 0xD8.toByte() &&
        bytes[2] == 0xFF.toByte()
    ) {
        return SupportedPhotoFormat.Jpeg
    }

    if (bytes.size >= 8 &&
        bytes[0] == 0x89.toByte() &&
        bytes[1] == 0x50.toByte() &&
        bytes[2] == 0x4E.toByte() &&
        bytes[3] == 0x47.toByte() &&
        bytes[4] == 0x0D.toByte() &&
        bytes[5] == 0x0A.toByte() &&
        bytes[6] == 0x1A.toByte() &&
        bytes[7] == 0x0A.toByte()
    ) {
        return SupportedPhotoFormat.Png
    }

    return null
}

private fun detectPhotoFormat(contentType: String?): SupportedPhotoFormat? {
    return when (contentType?.lowercase()) {
        "image/jpeg",
        "image/jpg" -> SupportedPhotoFormat.Jpeg
        "image/png" -> SupportedPhotoFormat.Png
        else -> null
    }
}

private fun detectPhotoFormatFromFileName(fileName: String): SupportedPhotoFormat? {
    return when (fileName.substringAfterLast('.', "").lowercase()) {
        "jpg",
        "jpeg" -> SupportedPhotoFormat.Jpeg
        "png" -> SupportedPhotoFormat.Png
        else -> null
    }
}
