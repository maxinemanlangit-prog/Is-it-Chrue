package com.example.ocr

import android.graphics.Bitmap
import android.graphics.Color
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class OcrExtractionResult(
    val extractedText: String,
    val blockCount: Int = 0,
    val isBlurry: Boolean = false,
    val isIncomplete: Boolean = false,
    val qualityWarning: String? = null
)

interface OcrTextExtractor {
    suspend fun extractText(bitmap: Bitmap): OcrExtractionResult
}

/**
 * On-device OCR powered by Google ML Kit Text Recognition (bundled Latin model).
 * Extracts readable text from camera-captured posts and checks image sharpness / text completeness
 * so blurry or partial scans surface a helpful warning before fact-checking.
 */
class MlKitOcrTextExtractor : OcrTextExtractor {

    override suspend fun extractText(bitmap: Bitmap): OcrExtractionResult = withContext(Dispatchers.Default) {
        val sharpnessScore = estimateSharpnessVariance(bitmap)
        val isBlurry = sharpnessScore < BLUR_VARIANCE_THRESHOLD

        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        try {
            val inputImage = InputImage.fromBitmap(bitmap, 0)
            val visionText: Text = suspendCancellableCoroutine { continuation ->
                recognizer.process(inputImage)
                    .addOnSuccessListener { result ->
                        if (continuation.isActive) continuation.resume(result)
                    }
                    .addOnFailureListener { error ->
                        if (continuation.isActive) continuation.resumeWithException(error)
                    }
            }

            val cleanedText = visionText.textBlocks
                .map { it.text.trim() }
                .filter { it.isNotEmpty() }
                .joinToString("\n\n")
                .trim()
                .ifEmpty { visionText.text.trim() }

            val blockCount = visionText.textBlocks.size
            val wordCount = cleanedText
                .split(Regex("\\s+"))
                .count { it.length >= 2 }

            val isIncomplete = cleanedText.length < MIN_COMPLETE_CHAR_COUNT || wordCount < MIN_COMPLETE_WORD_COUNT
            val qualityWarning = when {
                cleanedText.isBlank() && isBlurry ->
                    "The captured image appears blurry and no readable text was detected. Retake a clearer photo or type the post text below."
                cleanedText.isBlank() ->
                    "No readable text was detected in this photo. You can retake a closer photo, type the claim below, or analyze the visual image directly."
                isBlurry ->
                    "The photo looks slightly blurry, so some words may be inaccurate. Please review and fix the extracted text below or retake the photo."
                isIncomplete ->
                    "Only a small amount of text was detected. Review the extracted text below or retake the photo if part of the post was cut off."
                else -> null
            }

            OcrExtractionResult(
                extractedText = cleanedText,
                blockCount = blockCount,
                isBlurry = isBlurry,
                isIncomplete = isIncomplete,
                qualityWarning = qualityWarning
            )
        } finally {
            runCatching { recognizer.close() }
        }
    }

    /**
     * Lightweight Laplacian variance estimator on a downsampled luminance grid.
     * Lower variance indicates motion blur or out-of-focus text.
     */
    internal fun estimateSharpnessVariance(bitmap: Bitmap): Double {
        val sampleWidth = minOf(bitmap.width, 240)
        val sampleHeight = minOf(bitmap.height, 240)
        if (sampleWidth < 6 || sampleHeight < 6) return 100.0

        val scaled = if (bitmap.width > 240 || bitmap.height > 240) {
            Bitmap.createScaledBitmap(bitmap, sampleWidth, sampleHeight, true)
        } else {
            bitmap
        }

        return try {
            val pixels = IntArray(sampleWidth * sampleHeight)
            scaled.getPixels(pixels, 0, sampleWidth, 0, 0, sampleWidth, sampleHeight)
            val luma = DoubleArray(pixels.size) { i ->
                val c = pixels[i]
                0.299 * Color.red(c) + 0.587 * Color.green(c) + 0.114 * Color.blue(c)
            }

            var sum = 0.0
            var sumSq = 0.0
            var count = 0
            for (y in 1 until sampleHeight - 1) {
                val rowOffset = y * sampleWidth
                for (x in 1 until sampleWidth - 1) {
                    val idx = rowOffset + x
                    val laplacian = (
                        -4.0 * luma[idx] +
                            luma[idx - 1] +
                            luma[idx + 1] +
                            luma[idx - sampleWidth] +
                            luma[idx + sampleWidth]
                        )
                    sum += laplacian
                    sumSq += laplacian * laplacian
                    count++
                }
            }
            if (count == 0) return 100.0
            val mean = sum / count
            (sumSq / count) - (mean * mean)
        } finally {
            if (scaled !== bitmap && !scaled.isRecycled) {
                scaled.recycle()
            }
        }
    }

    companion object {
        private const val BLUR_VARIANCE_THRESHOLD = 45.0
        private const val MIN_COMPLETE_CHAR_COUNT = 20
        private const val MIN_COMPLETE_WORD_COUNT = 4
    }
}
