package com.yasminhosam.brandora.feature.profile.data.local

import android.content.ContentResolver
import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import com.yasminhosam.brandora.feature.profile.domain.model.LogoFileResult
import com.yasminhosam.brandora.feature.profile.domain.model.ProfileLimits
import com.yasminhosam.brandora.feature.profile.domain.repository.LogoFileReader
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.ByteArrayOutputStream
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AndroidLogoFileReader @Inject constructor(
    @ApplicationContext private val context: Context,
) : LogoFileReader {

    private val resolver: ContentResolver = context.contentResolver

    override suspend fun read(uri: String): LogoFileResult = withContext(Dispatchers.IO) {
        val parsed = runCatching { Uri.parse(uri) }.getOrNull()
            ?: return@withContext LogoFileResult.Unreadable

        val mimeType = resolveMimeType(parsed)
            ?: return@withContext LogoFileResult.InvalidType
        if (mimeType !in ProfileLimits.LOGO_MIME_TYPES) {
            return@withContext LogoFileResult.InvalidType
        }

        val size = resolveSize(parsed)
        if (size != null && size > ProfileLimits.LOGO_BYTES) {
            return@withContext LogoFileResult.TooLarge
        }

        val (width, height) = resolveBounds(parsed)
        if (width <= 0 || height <= 0) {
            return@withContext LogoFileResult.Unreadable
        }
        if (width.toLong() * height.toLong() > ProfileLimits.LOGO_PIXELS) {
            return@withContext LogoFileResult.TooManyPixels
        }

        val bytes = try {
            readLimited(parsed)
        } catch (e: LogoTooLargeException) {
            return@withContext LogoFileResult.TooLarge
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            return@withContext LogoFileResult.Unreadable
        }
        if (bytes.isEmpty()) return@withContext LogoFileResult.Unreadable
        if (bytes.size.toLong() > ProfileLimits.LOGO_BYTES) {
            return@withContext LogoFileResult.TooLarge
        }

        LogoFileResult.Success(bytes, mimeType)
    }

    private fun resolveMimeType(uri: Uri): String? {
        val declared = resolver.getType(uri)
            ?.lowercase()
            ?.let { if (it == "image/jpg") "image/jpeg" else it }
        if (declared != null && declared in ProfileLimits.LOGO_MIME_TYPES) return declared

        val name = queryDisplayName(uri)
        val inferred = name
            ?.substringAfterLast('.', "")
            ?.lowercase()
            ?.takeIf { it.isNotEmpty() }
            ?.let { MimeTypeMap.getSingleton().getMimeTypeFromExtension(it) }
            ?.let { if (it == "image/jpg") "image/jpeg" else it }

        return inferred ?: declared
    }

    private fun resolveSize(uri: Uri): Long? {
        val descriptorSize = runCatching {
            resolver.openAssetFileDescriptor(uri, "r")?.use { it.length }
        }.getOrNull()
        if (descriptorSize != null && descriptorSize >= 0) return descriptorSize

        return runCatching {
            resolver.query(
                uri,
                arrayOf(OpenableColumns.SIZE),
                null,
                null,
                null,
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val index = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (index >= 0 && !cursor.isNull(index)) cursor.getLong(index) else null
                } else {
                    null
                }
            }
        }.getOrNull()
    }

    private fun resolveBounds(uri: Uri): Pair<Int, Int> {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        runCatching {
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
        }
        return options.outWidth to options.outHeight
    }

    private fun queryDisplayName(uri: Uri): String? =
        runCatching {
            resolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null,
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (index >= 0) cursor.getString(index) else null
                } else {
                    null
                }
            }
        }.getOrNull()

    /** Caps the read at the byte limit even when the provider did not report a size. */
    private fun readLimited(uri: Uri): ByteArray {
        val input = resolver.openInputStream(uri)
            ?: throw IllegalStateException("Logo stream is unavailable")
        input.use { stream ->
            val output = ByteArrayOutputStream()
            val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
            var total = 0L
            while (true) {
                val read = stream.read(buffer)
                if (read <= 0) break
                total += read
                if (total > ProfileLimits.LOGO_BYTES) throw LogoTooLargeException()
                output.write(buffer, 0, read)
            }
            return output.toByteArray()
        }
    }

    private class LogoTooLargeException : Exception()
}
