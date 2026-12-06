package shop.jokerx.qbank.core.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Resizes & compresses user images to <= 1280px & <= 400 KB WebP before uploading
 * to /api/v1/discussions/{id}/image or /api/v1/me/avatar.
 */
object ImageCompressor {
    const val MAX_DIMENSION_PX = 1280
    const val TARGET_MAX_BYTES = 400 * 1024

    fun compressUriToTempFile(context: Context, uri: Uri): File {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }

        val sampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, MAX_DIMENSION_PX)
        val decoded = context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sampleSize })
        } ?: error("Unable to decode image")

        val scaled = scaleDownIfNeeded(decoded, MAX_DIMENSION_PX)
        if (scaled !== decoded) decoded.recycle()

        val format = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Bitmap.CompressFormat.WEBP_LOSSY
        } else {
            @Suppress("DEPRECATION")
            Bitmap.CompressFormat.WEBP
        }

        val out = ByteArrayOutputStream()
        var quality = 84
        do {
            out.reset()
            scaled.compress(format, quality, out)
            quality -= 8
        } while (out.size() > TARGET_MAX_BYTES && quality >= 40)
        scaled.recycle()

        val file = File.createTempFile("qbank_img_", ".webp", context.cacheDir)
        FileOutputStream(file).use { it.write(out.toByteArray()) }
        return file
    }

    internal fun calculateInSampleSize(width: Int, height: Int, maxDim: Int): Int {
        var inSample = 1
        val largest = max(width, height)
        while ((largest / inSample) > maxDim * 2) inSample *= 2
        return inSample
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap, maxDim: Int): Bitmap {
        val largest = max(bitmap.width, bitmap.height)
        if (largest <= maxDim) return bitmap
        val ratio = maxDim.toFloat() / largest.toFloat()
        return Bitmap.createScaledBitmap(
            bitmap,
            (bitmap.width * ratio).roundToInt().coerceAtLeast(1),
            (bitmap.height * ratio).roundToInt().coerceAtLeast(1),
            true
        )
    }
}
