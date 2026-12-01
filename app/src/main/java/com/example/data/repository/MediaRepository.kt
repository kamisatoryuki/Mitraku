package com.example.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import com.example.data.model.UploadedChatFile
import com.example.data.supabase.SupabaseProvider
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.storage.storage
import java.io.ByteArrayOutputStream
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MediaRepository(
  private val client: SupabaseClient = SupabaseProvider.client,
) {
  companion object {
    const val BUCKET_NAME = "sevent-media"
    private const val MAX_DIMENSION_PX = 1280
    private const val JPEG_QUALITY = 82
    private const val MAX_CHAT_FILE_BYTES = 15L * 1024L * 1024L
  }

  suspend fun uploadImageFromUri(
    context: Context,
    uri: Uri,
    folder: String,
    userId: String,
  ): Result<String> = withContext(Dispatchers.IO) {
    runCatching {
      val bytes = compressUriToJpeg(context, uri)
      val path = "$folder/$userId/${UUID.randomUUID()}.jpg"
      val bucket = client.storage.from(BUCKET_NAME)
      bucket.upload(path, bytes) {
        upsert = true
      }
      bucket.publicUrl(path)
    }.recoverCatching { error ->
      throw mapStorageError(error, "gambar")
    }
  }

  suspend fun uploadChatFileFromUri(
    context: Context,
    uri: Uri,
    userId: String,
  ): Result<UploadedChatFile> = withContext(Dispatchers.IO) {
    runCatching {
      val resolver = context.contentResolver
      var displayName = "lampiran-${System.currentTimeMillis()}"
      var reportedSize = -1L

      resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) {
          val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
          val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
          if (nameIdx >= 0) {
            cursor.getString(nameIdx)?.takeIf { it.isNotBlank() }?.let { displayName = it }
          }
          if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
            reportedSize = cursor.getLong(sizeIdx)
          }
        }
      }

      if (reportedSize > MAX_CHAT_FILE_BYTES) {
        throw IllegalArgumentException("Ukuran file maksimal 15 MB.")
      }

      val mimeType = resolver.getType(uri) ?: "application/octet-stream"
      val bytes =
        if (mimeType.startsWith("image/") && reportedSize > 3L * 1024L * 1024L) {
          compressUriToJpeg(context, uri)
        } else {
          resolver.openInputStream(uri)?.use { stream ->
            val read = stream.readBytes()
            if (read.size.toLong() > MAX_CHAT_FILE_BYTES) {
              throw IllegalArgumentException("Ukuran file maksimal 15 MB.")
            }
            read
          } ?: throw IllegalStateException("Tidak dapat membaca file yang dipilih.")
        }

      val safeFileName = displayName.replace(Regex("[^A-Za-z0-9._-]"), "_")
      val path = "global-chat/$userId/${UUID.randomUUID()}_$safeFileName"
      val bucket = client.storage.from(BUCKET_NAME)
      bucket.upload(path, bytes) {
        upsert = true
      }

      UploadedChatFile(
        url = bucket.publicUrl(path),
        fileName = displayName,
        mimeType = mimeType,
        sizeBytes = bytes.size.toLong(),
      )
    }.recoverCatching { error ->
      throw mapStorageError(error, "file")
    }
  }

  private fun mapStorageError(error: Throwable, mediaLabel: String): Throwable {
    val msg = error.message.orEmpty()
    return if (
      msg.contains("Bucket not found", ignoreCase = true) ||
        msg.contains("not found", ignoreCase = true) ||
        msg.contains("row-level security", ignoreCase = true) ||
        msg.contains("403", ignoreCase = true) ||
        msg.contains("404", ignoreCase = true)
    ) {
      IllegalStateException(
        "Gagal mengunggah $mediaLabel ke bucket '$BUCKET_NAME' di Supabase Storage. " +
          "Pastikan bucket publik '$BUCKET_NAME' dan kebijakan upload sudah dibuat.",
      )
    } else {
      error
    }
  }

  private fun compressUriToJpeg(context: Context, uri: Uri): ByteArray {
    val resolver = context.contentResolver
    val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { stream ->
      BitmapFactory.decodeStream(stream, null, boundsOpts)
    } ?: throw IllegalStateException("Tidak dapat membaca gambar yang dipilih.")

    val sampleSize = calculateInSampleSize(boundsOpts.outWidth, boundsOpts.outHeight, MAX_DIMENSION_PX)
    val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
    val bitmap = resolver.openInputStream(uri)?.use { stream ->
      BitmapFactory.decodeStream(stream, null, decodeOpts)
    } ?: throw IllegalStateException("Format gambar tidak didukung.")

    val scaled = scaleDownIfNeeded(bitmap, MAX_DIMENSION_PX)
    val out = ByteArrayOutputStream()
    scaled.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)
    if (scaled !== bitmap) scaled.recycle()
    bitmap.recycle()
    return out.toByteArray()
  }

  private fun calculateInSampleSize(width: Int, height: Int, maxDim: Int): Int {
    var sample = 1
    if (width > maxDim || height > maxDim) {
      var halfW = width / 2
      var halfH = height / 2
      while (halfW / sample >= maxDim || halfH / sample >= maxDim) {
        sample *= 2
      }
    }
    return sample
  }

  private fun scaleDownIfNeeded(bitmap: Bitmap, maxDim: Int): Bitmap {
    val w = bitmap.width
    val h = bitmap.height
    if (w <= maxDim && h <= maxDim) return bitmap
    val ratio = minOf(maxDim.toFloat() / w, maxDim.toFloat() / h)
    val targetW = (w * ratio).toInt().coerceAtLeast(1)
    val targetH = (h * ratio).toInt().coerceAtLeast(1)
    return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
  }
}
