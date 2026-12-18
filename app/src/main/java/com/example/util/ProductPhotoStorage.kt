package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object ProductPhotoStorage {
    private const val DIR_NAME = "egg_photos"
    private const val CAMERA_CACHE_DIR = "egg_camera"

    fun createCameraCaptureTarget(context: Context): Pair<Uri, String>? {
        return try {
            val cacheDir = File(context.cacheDir, CAMERA_CACHE_DIR)
            if (!cacheDir.exists()) cacheDir.mkdirs()
            val file = File(cacheDir, "cam_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}.jpg")
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            uri to file.absolutePath
        } catch (_: Throwable) {
            null
        }
    }

    suspend fun copyCameraFileToInternal(context: Context, tempFilePath: String): String? = withContext(Dispatchers.IO) {
        if (tempFilePath.isBlank()) return@withContext null
        val file = File(tempFilePath)
        if (!file.exists() || file.length() <= 0L) return@withContext null
        val copied = copyPickedImageToInternal(context, Uri.fromFile(file))
        runCatching { file.delete() }
        copied
    }

    suspend fun copyPickedImageToInternal(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }

            val dir = File(context.filesDir, DIR_NAME)
            if (!dir.exists()) dir.mkdirs()

            var decoded: Bitmap? = null

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                try {
                    val source = ImageDecoder.createSource(context.contentResolver, uri)
                    decoded = ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                        decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                        val maxSide = maxOf(info.size.width, info.size.height)
                        if (maxSide > 720) {
                            val ratio = 720f / maxSide.toFloat()
                            decoder.setTargetSize(
                                (info.size.width * ratio).toInt().coerceAtLeast(1),
                                (info.size.height * ratio).toInt().coerceAtLeast(1)
                            )
                        }
                        decoder.isMutableRequired = true
                    }
                } catch (_: Throwable) {
                    decoded = null
                }
            }

            if (decoded == null) {
                decoded = decodeViaBitmapFactory(context, uri)
            }

            val uniqueSuffix = UUID.randomUUID().toString().take(6)
            val outFile = File(dir, "egg_${System.currentTimeMillis()}_$uniqueSuffix.jpg")

            if (decoded != null) {
                val compressedOk = try {
                    FileOutputStream(outFile).use { fos ->
                        val ok = decoded.compress(Bitmap.CompressFormat.JPEG, 88, fos)
                        fos.flush()
                        ok
                    }
                } catch (_: Throwable) {
                    false
                } finally {
                    if (!decoded.isRecycled) decoded.recycle()
                }

                if (compressedOk && outFile.exists() && outFile.length() > 0L) {
                    return@withContext outFile.absolutePath
                }
                runCatching { outFile.delete() }
            }

            // Raw stream fallback if bitmap decoding/compression failed for a specific URI
            val rawFile = File(dir, "egg_raw_${System.currentTimeMillis()}_$uniqueSuffix.img")
            val copiedBytes = context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(rawFile).use { output ->
                    val bytes = input.copyTo(output)
                    output.flush()
                    bytes
                }
            } ?: 0L

            if (copiedBytes > 0L && rawFile.exists() && rawFile.length() > 0L) {
                rawFile.absolutePath
            } else {
                runCatching { rawFile.delete() }
                null
            }
        } catch (_: Throwable) {
            null
        }
    }

    private fun decodeViaBitmapFactory(context: Context, uri: Uri): Bitmap? {
        return try {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }

            val maxDim = maxOf(boundsOpts.outWidth, boundsOpts.outHeight)
            var sampleSize = 1
            if (maxDim > 720) {
                while (maxDim / sampleSize > 720) {
                    sampleSize *= 2
                }
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val rawBitmap = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return null

            applyExifRotationIfNeeded(context, uri, rawBitmap)
        } catch (_: Throwable) {
            null
        }
    }

    private fun applyExifRotationIfNeeded(context: Context, uri: Uri, bitmap: Bitmap): Bitmap {
        return try {
            val orientation = context.contentResolver.openInputStream(uri)?.use { stream ->
                ExifInterface(stream).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            } ?: ExifInterface.ORIENTATION_NORMAL

            val degrees = when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
            if (degrees == 0f) return bitmap

            val matrix = Matrix().apply { postRotate(degrees) }
            val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
            if (rotated != bitmap) bitmap.recycle()
            rotated
        } catch (_: Throwable) {
            bitmap
        }
    }

    fun loadBitmapFromPath(path: String): ImageBitmap? {
        if (path.isBlank()) return null
        return try {
            val file = File(path)
            if (!file.exists() || file.length() <= 0L) return null
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            var sample = 1
            val maxDim = maxOf(bounds.outWidth, bounds.outHeight)
            if (maxDim > 720) {
                while (maxDim / sample > 720) sample *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            BitmapFactory.decodeFile(file.absolutePath, opts)?.asImageBitmap()
        } catch (_: Throwable) {
            null
        }
    }
}

@Composable
fun rememberProductImageBitmap(path: String): ImageBitmap? {
    val state = produceState<ImageBitmap?>(initialValue = null, key1 = path) {
        value = if (path.isBlank()) {
            null
        } else {
            withContext(Dispatchers.IO) {
                ProductPhotoStorage.loadBitmapFromPath(path)
            }
        }
    }
    return state.value
}
