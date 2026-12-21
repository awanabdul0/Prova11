package com.example.core

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.media.ExifInterface
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.max

private const val TAG = "MediaLoader"

data class LoadedMediaResult(
    val bitmap: Bitmap,
    val jpegBytes: ByteArray,
    val width: Int,
    val height: Int,
    val isVideoFrame: Boolean
)

object MediaLoader {
    private const val MAX_DIMENSION = 1024
    private const val MAX_JPEG_BYTES = 1_600_000

    suspend fun loadForAi(context: Context, uri: Uri): Result<LoadedMediaResult> = withContext(Dispatchers.IO) {
        runCatching {
            val mime = context.contentResolver.getType(uri).orEmpty().lowercase()
            val isVideo = mime.startsWith("video/") ||
                uri.toString().lowercase().let { it.endsWith(".mp4") || it.endsWith(".mov") || it.endsWith(".webm") }

            val rawBitmap = if (isVideo) {
                extractVideoFrame(context, uri)
            } else {
                decodeImageRobust(context, uri)
            } ?: error("Non sono riuscito a leggere il file selezionato (formato non supportato o accesso negato).")

            val scaled = scaleDownIfNeeded(rawBitmap)
            val safeSoftware = ensureSoftwareArgbBitmap(scaled)
            val jpegBytes = compressToJpegUnderLimit(safeSoftware)
            // Re-decode from sanitized JPEG to ensure 100% clean compatibility with Firebase AI SDK
            val finalBitmap = BitmapFactory.decodeByteArray(jpegBytes, 0, jpegBytes.size)
                ?: safeSoftware

            Log.d(TAG, "Loaded media ${finalBitmap.width}x${finalBitmap.height}, ${jpegBytes.size} bytes, video=$isVideo")

            LoadedMediaResult(
                bitmap = finalBitmap,
                jpegBytes = jpegBytes,
                width = finalBitmap.width,
                height = finalBitmap.height,
                isVideoFrame = isVideo
            )
        }.onFailure { err ->
            Log.e(TAG, "Failed to load media from $uri", err)
        }
    }

    suspend fun loadScaledBitmap(context: Context, uri: Uri): Bitmap? =
        loadForAi(context, uri).getOrNull()?.bitmap

    private fun decodeImageRobust(context: Context, uri: Uri): Bitmap? {
        // Attempt 1: Modern ImageDecoder (handles HEIC, WebP, PNG, JPEG, EXIF rotation automatically)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                val source = ImageDecoder.createSource(context.contentResolver, uri)
                return ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    decoder.isMutableRequired = true
                    val maxSide = max(info.size.width, info.size.height)
                    if (maxSide > MAX_DIMENSION) {
                        val ratio = MAX_DIMENSION.toFloat() / maxSide.toFloat()
                        decoder.setTargetSize(
                            (info.size.width * ratio).toInt().coerceAtLeast(1),
                            (info.size.height * ratio).toInt().coerceAtLeast(1)
                        )
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "ImageDecoder failed, falling back to BitmapFactory", e)
            }
        }

        // Attempt 2: Stream read into ByteArray so we can safely decode bounds, pixels & EXIF
        val bytes = try {
            context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
        } catch (e: Exception) {
            Log.w(TAG, "openInputStream failed for $uri", e)
            null
        } ?: try {
            context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
                java.io.FileInputStream(pfd.fileDescriptor).use { it.readBytes() }
            }
        } catch (e: Exception) {
            Log.w(TAG, "openFileDescriptor failed for $uri", e)
            null
        } ?: return null

        if (bytes.isEmpty()) return null

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)

        var sampleSize = 1
        if (bounds.outWidth > 0 && bounds.outHeight > 0) {
            val maxSide = max(bounds.outWidth, bounds.outHeight)
            while (maxSide / (sampleSize * 2) >= MAX_DIMENSION) {
                sampleSize *= 2
            }
        }

        val decoded = BitmapFactory.decodeByteArray(
            bytes,
            0,
            bytes.size,
            BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
        ) ?: return null

        return applyExifRotation(bytes, decoded)
    }

    private fun applyExifRotation(bytes: ByteArray, bitmap: Bitmap): Bitmap {
        return try {
            val orientation = ExifInterface(bytes.inputStream())
                .getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
            val degrees = when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
            if (degrees == 0f) bitmap else {
                val matrix = Matrix().apply { postRotate(degrees) }
                Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
            }
        } catch (_: Exception) {
            bitmap
        }
    }

    private fun extractVideoFrame(context: Context, uri: Uri): Bitmap? {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, uri)
            val durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull() ?: 1500L
            val targetUs = (durationMs / 2L).coerceAtLeast(300L) * 1000L
            retriever.getFrameAtTime(targetUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                ?: retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                ?: retriever.frameAtTime
        } catch (e: Exception) {
            Log.e(TAG, "extractVideoFrame failed for $uri", e)
            null
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {
            }
        }
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap): Bitmap {
        val maxSide = max(bitmap.width, bitmap.height)
        if (maxSide <= MAX_DIMENSION) return bitmap
        val ratio = MAX_DIMENSION.toFloat() / maxSide.toFloat()
        val width = (bitmap.width * ratio).toInt().coerceAtLeast(1)
        val height = (bitmap.height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, width, height, true)
    }

    private fun ensureSoftwareArgbBitmap(bitmap: Bitmap): Bitmap {
        val needsCopy = bitmap.config != Bitmap.Config.ARGB_8888 ||
            (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && bitmap.config == Bitmap.Config.HARDWARE)
        if (!needsCopy) return bitmap
        val out = Bitmap.createBitmap(bitmap.width, bitmap.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        canvas.drawColor(Color.WHITE)
        canvas.drawBitmap(bitmap, 0f, 0f, null)
        return out
    }

    private fun compressToJpegUnderLimit(bitmap: Bitmap): ByteArray {
        val qualities = listOf(88, 76, 62, 48)
        for (q in qualities) {
            val out = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, q, out)
            val bytes = out.toByteArray()
            if (bytes.size <= MAX_JPEG_BYTES || q == qualities.last()) return bytes
        }
        return ByteArray(0)
    }
}
