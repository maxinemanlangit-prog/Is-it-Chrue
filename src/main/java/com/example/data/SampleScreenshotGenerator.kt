package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import com.example.model.SampleMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

/**
 * Renders a realistic local chat/social-post screenshot image for a sample message
 * so evaluators and users can test Track B (Gemini Computer Vision) immediately
 * even on an emulator with an empty photo library.
 */
class SampleScreenshotGenerator(private val context: Context) {

    suspend fun generateSampleScreenshot(sample: SampleMessage): Uri = withContext(Dispatchers.IO) {
        val width = 960
        val height = 1120
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Chat background
        canvas.drawColor(Color.parseColor("#EEF2F7"))

        // Top mock chat header bar
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0D203B")
        }
        canvas.drawRect(0f, 0f, width.toFloat(), 148f, headerPaint)

        // Avatar circle
        val avatarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#C62828")
        }
        canvas.drawCircle(92f, 76f, 38f, avatarPaint)

        val avatarLetterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 36f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("!", 92f, 89f, avatarLetterPaint)

        val senderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 36f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val senderName = when (sample.id) {
            "sample_scholarship" -> "Scholarship Updates PH (Forwarded)"
            "sample_typhoon" -> "Mindanao Breaking News GC"
            "sample_gcash" -> "Promo Raffle Claims Dept"
            else -> "Viral Campus News Alert"
        }
        canvas.drawText(senderName, 152f, 70f, senderPaint)

        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD5E1")
            textSize = 26f
        }
        canvas.drawText("Forwarded many times • Active now", 152f, 110f, subtitlePaint)

        // Sample indicator pill
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FEF3C7")
        }
        val badgeRect = RectF(56f, 184f, 540f, 240f)
        canvas.drawRoundRect(badgeRect, 24f, 24f, badgePaint)

        val badgeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#B45309")
            textSize = 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("SAMPLE SCREENSHOT FOR VISION SCAN", 82f, 220f, badgeTextPaint)

        // Message bubble card
        val bubblePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
        }
        val bubbleRect = RectF(56f, 268f, width - 56f, 960f)
        canvas.drawRoundRect(bubbleRect, 34f, 34f, bubblePaint)

        val bubbleBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#DCE3EF")
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        canvas.drawRoundRect(bubbleRect, 34f, 34f, bubbleBorderPaint)

        // Forwarded tag inside bubble
        val forwardedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        }
        canvas.drawText("↪ Forwarded message", 96f, 326f, forwardedPaint)

        // Wrapped message body
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 36f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
        drawWrappedText(
            canvas = canvas,
            text = sample.fullText,
            paint = bodyPaint,
            startX = 96f,
            startY = 392f,
            maxWidth = (width - 192).toFloat(),
            lineHeight = 52f,
            maxY = 890f
        )

        val timePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            textSize = 24f
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText("10:42 AM", width - 96f, 932f, timePaint)

        // Bottom watermark
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            textSize = 24f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            "Generated sample image • Analyzed live with Gemini Computer Vision",
            width / 2f,
            1048f,
            footerPaint
        )

        val scansDir = File(context.filesDir, "scans").apply { mkdirs() }
        val file = File(scansDir, "sample_${sample.id}_${System.currentTimeMillis()}.jpg")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
        }
        bitmap.recycle()
        Uri.fromFile(file)
    }

    private fun drawWrappedText(
        canvas: Canvas,
        text: String,
        paint: Paint,
        startX: Float,
        startY: Float,
        maxWidth: Float,
        lineHeight: Float,
        maxY: Float
    ) {
        val words = text.split(" ")
        var line = StringBuilder()
        var y = startY
        for (word in words) {
            val testLine = if (line.isEmpty()) word else "$line $word"
            if (paint.measureText(testLine) > maxWidth && line.isNotEmpty()) {
                canvas.drawText(line.toString(), startX, y, paint)
                y += lineHeight
                if (y > maxY) return
                line = StringBuilder(word)
            } else {
                line = StringBuilder(testLine)
            }
        }
        if (line.isNotEmpty() && y <= maxY) {
            canvas.drawText(line.toString(), startX, y, paint)
        }
    }
}
