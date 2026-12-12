package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class ImageBitmapLoader(private val context: Context) {

    /**
     * Creates a destination file in app-private storage for CameraX image capture.
     */
    fun createScanImageFile(): File {
        val scansDir = File(context.filesDir, "scans").apply { mkdirs() }
        return File(scansDir, "scan_${System.currentTimeMillis()}.jpg")
    }

    /**
     * Copies an incoming or captured image into app-private storage (upright & scaled)
     * so thumbnails remain accessible in Room scan history across restarts.
     */
    suspend fun persistImageToAppStorage(sourceUri: Uri): Uri = withContext(Dispatchers.IO) {
        if (sourceUri.scheme == "file") {
            val file = File(sourceUri.path ?: "")
            if (file.exists() && file.parentFile?.name == "scans" && file.length() > 0L) {
                return@withContext sourceUri
            }
        }
        val destination = createScanImageFile()
        val bitmap = decodeScaledBitmap(sourceUri, maxDimension = 1600)
        if (bitmap != null) {
            FileOutputStream(destination).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
            }
            bitmap.recycle()
            return@withContext Uri.fromFile(destination)
        }

        // Fallback: copy raw bytes when bitmap decode/re-encode fails (keeps image usable).
        val copied = runCatching {
            openInputStream(sourceUri)?.use { input ->
                FileOutputStream(destination).use { output -> input.copyTo(output) }
            } ?: -1L
        }.getOrDefault(-1L)

        if (copied > 0L) {
            Uri.fromFile(destination)
        } else {
            destination.delete()
            throw IllegalArgumentException("Could not read the selected image. Please choose another photo or screenshot.")
        }
    }

    /**
     * Loads a memory-safe, EXIF-upright, downscaled Bitmap (<= 1600px longest edge)
     * for Gemini Vision fact-checking analysis.
     */
    suspend fun loadBitmapForAnalysis(uri: Uri): Bitmap = withContext(Dispatchers.IO) {
        decodeScaledBitmap(uri, maxDimension = 1600)
            ?: throw IllegalArgumentException("Unable to load the selected image for AI analysis. Please choose another image or retake the photo.")
    }

    private fun decodeScaledBitmap(uri: Uri, maxDimension: Int): Bitmap? {
        val localFile = resolveLocalFile(uri)

        val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        if (localFile != null) {
            BitmapFactory.decodeFile(localFile.absolutePath, boundsOptions)
        } else {
            openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOptions)
            } ?: return null
        }

        val width = boundsOptions.outWidth
        val height = boundsOptions.outHeight
        if (width <= 0 || height <= 0) {
            // Fallback: try direct decode when bounds could not be determined.
            return decodeDirect(localFile, uri)?.let { normalizeBitmap(it, uri, maxDimension) }
        }

        var sampleSize = 1
        while (width / sampleSize > maxDimension * 2 || height / sampleSize > maxDimension * 2) {
            sampleSize *= 2
        }

        val decodeOptions = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = if (localFile != null) {
            BitmapFactory.decodeFile(localFile.absolutePath, decodeOptions)
        } else {
            openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOptions)
            }
        } ?: decodeDirect(localFile, uri) ?: return null

        return normalizeBitmap(decoded, uri, maxDimension)
    }

    private fun decodeDirect(localFile: File?, uri: Uri): Bitmap? {
        return if (localFile != null) {
            BitmapFactory.decodeFile(localFile.absolutePath)
        } else {
            openInputStream(uri)?.use { stream -> BitmapFactory.decodeStream(stream) }
        }
    }

    private fun normalizeBitmap(decoded: Bitmap, uri: Uri, maxDimension: Int): Bitmap {
        val rotationDegrees = readExifRotationDegrees(uri)
        val rotated = if (rotationDegrees != 0f) {
            val matrix = Matrix().apply { postRotate(rotationDegrees) }
            val result = Bitmap.createBitmap(
                decoded,
                0,
                0,
                decoded.width,
                decoded.height,
                matrix,
                true
            )
            if (result != decoded) decoded.recycle()
            result
        } else {
            decoded
        }

        val maxSide = maxOf(rotated.width, rotated.height)
        if (maxSide <= maxDimension) return rotated

        val scale = maxDimension.toFloat() / maxSide.toFloat()
        val targetW = (rotated.width * scale).toInt().coerceAtLeast(1)
        val targetH = (rotated.height * scale).toInt().coerceAtLeast(1)
        val scaled = Bitmap.createScaledBitmap(rotated, targetW, targetH, true)
        if (scaled != rotated) {
            rotated.recycle()
        }
        return scaled
    }

    private fun resolveLocalFile(uri: Uri): File? {
        if (uri.scheme != "file") return null
        val path = uri.path ?: return null
        return File(path).takeIf { it.exists() && it.length() > 0L }
    }

    private fun readExifRotationDegrees(uri: Uri): Float = runCatching {
        val exif = when (uri.scheme) {
            "file" -> uri.path?.let { ExifInterface(it) }
            else -> openInputStream(uri)?.use { ExifInterface(it) }
        } ?: return 0f
        when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
    }.getOrDefault(0f)

    private fun openInputStream(uri: Uri) = when (uri.scheme) {
        "file" -> uri.path?.let { File(it).takeIf(File::exists)?.inputStream() }
        else -> context.contentResolver.openInputStream(uri)
    }
}
