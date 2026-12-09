package com.example.security

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object IdImageHelper {
  private const val MAX_DIMENSION_PX = 640
  private const val MAX_BASE64_CHARS = 240_000

  suspend fun encodeIdPhotoToBase64(context: Context, uri: Uri): Result<String> =
      withContext(Dispatchers.IO) {
        try {
          val resolver = context.applicationContext.contentResolver
          val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
          resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, bounds)
          } ?: return@withContext Result.failure(IllegalArgumentException("تعذر قراءة ملف الصورة."))

          val srcW = bounds.outWidth
          val srcH = bounds.outHeight
          if (srcW <= 0 || srcH <= 0) {
            return@withContext Result.failure(IllegalArgumentException("الصورة المختارة غير صالحة."))
          }

          var sampleSize = 1
          while ((srcW / sampleSize) > MAX_DIMENSION_PX * 2 ||
              (srcH / sampleSize) > MAX_DIMENSION_PX * 2) {
            sampleSize *= 2
          }

          val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
          val decoded =
              resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
              }
                  ?: return@withContext Result.failure(
                      IllegalStateException("تعذر فك ضغط صورة الهوية.")
                  )

          val scaled = scaleDownIfNeeded(decoded)
          if (scaled !== decoded) {
            decoded.recycle()
          }

          var encoded: String? = null
          for (quality in listOf(74, 58, 44, 32)) {
            val out = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
            val candidate = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
            if (candidate.length <= MAX_BASE64_CHARS) {
              encoded = candidate
              break
            }
          }
          scaled.recycle()

          if (encoded.isNullOrBlank() || encoded.length < 100) {
            Result.failure(IllegalArgumentException("حجم الصورة كبير جداً، يرجى اختيار صورة أوضح وأخف."))
          } else {
            Result.success(encoded)
          }
        } catch (e: OutOfMemoryError) {
          Result.failure(IllegalStateException("الذاكرة غير كافية لمعالجة الصورة.", e))
        } catch (e: Exception) {
          Result.failure(e)
        }
      }

  private fun scaleDownIfNeeded(bitmap: Bitmap): Bitmap {
    val maxSide = max(bitmap.width, bitmap.height)
    if (maxSide <= MAX_DIMENSION_PX) return bitmap
    val ratio = MAX_DIMENSION_PX.toFloat() / maxSide.toFloat()
    val targetW = (bitmap.width * ratio).roundToInt().coerceAtLeast(1)
    val targetH = (bitmap.height * ratio).roundToInt().coerceAtLeast(1)
    return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
  }

  fun decodeBase64ToImageBitmap(base64: String): ImageBitmap? {
    if (base64.isBlank()) return null
    return try {
      val bytes = Base64.decode(base64, Base64.DEFAULT)
      BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
    } catch (_: Exception) {
      null
    } catch (_: OutOfMemoryError) {
      null
    }
  }
}
