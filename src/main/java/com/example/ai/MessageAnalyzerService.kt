package com.example.ai

import android.graphics.Bitmap
import com.example.model.AppLanguage
import com.example.model.ScanAnalysisResponse

class AiNotConfiguredException(
    message: String = "Gemini API key is missing. Add your key in Settings or local.properties (GEMINI_API_KEY)."
) : Exception(message)

interface MessageAnalyzerService {
    fun isConfigured(): Boolean
    suspend fun analyzeText(text: String, language: AppLanguage): ScanAnalysisResponse
    suspend fun analyzeImageAndText(
        bitmap: Bitmap,
        optionalText: String?,
        language: AppLanguage
    ): ScanAnalysisResponse
}
