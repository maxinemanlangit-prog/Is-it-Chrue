package com.example.repository

import android.net.Uri
import com.example.ai.MessageAnalyzerService
import com.example.data.ImageBitmapLoader
import com.example.data.ScanJsonSerializer
import com.example.database.ScanHistoryDao
import com.example.database.ScanHistoryEntity
import com.example.model.AppLanguage
import com.example.model.ConfidenceLevel
import com.example.model.FactCheckVerdict
import com.example.model.RiskCategory
import com.example.model.RiskLevel
import com.example.model.ScanResult
import com.example.model.VerificationSourceType
import com.example.ocr.MlKitOcrTextExtractor
import com.example.ocr.OcrExtractionResult
import com.example.ocr.OcrTextExtractor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.File

class ScanRepository(
    private val dao: ScanHistoryDao,
    private val analyzerService: MessageAnalyzerService,
    private val imageLoader: ImageBitmapLoader,
    private val ocrTextExtractor: OcrTextExtractor = MlKitOcrTextExtractor()
) {
    val allHistory: Flow<List<ScanResult>> = dao.getAllScans().map { entities ->
        entities.map { it.toDomain() }
    }

    fun isAiConfigured(): Boolean = analyzerService.isConfigured()

    fun createCameraOutputFile(): File = imageLoader.createScanImageFile()

    suspend fun persistScannedImage(sourceUri: Uri): Uri =
        imageLoader.persistImageToAppStorage(sourceUri)

    /**
     * Runs on-device ML Kit OCR on the captured image so the user can review and
     * edit the extracted text before starting the live AI fact-check.
     */
    suspend fun extractTextFromImage(imageUri: Uri): OcrExtractionResult {
        val bitmap = imageLoader.loadBitmapForAnalysis(imageUri)
        return try {
            ocrTextExtractor.extractText(bitmap)
        } finally {
            if (!bitmap.isRecycled) {
                bitmap.recycle()
            }
        }
    }

    suspend fun analyzeSubmission(
        text: String,
        imageUri: Uri?,
        language: AppLanguage
    ): ScanResult {
        val cleanedText = text.trim()
        val response = if (imageUri != null) {
            val bitmap = imageLoader.loadBitmapForAnalysis(imageUri)
            try {
                analyzerService.analyzeImageAndText(
                    bitmap = bitmap,
                    optionalText = cleanedText.ifEmpty { null },
                    language = language
                )
            } finally {
                if (!bitmap.isRecycled) {
                    bitmap.recycle()
                }
            }
        } else {
            analyzerService.analyzeText(
                text = cleanedText,
                language = language
            )
        }

        val resolvedText = cleanedText.ifEmpty { response.extractedText.trim() }

        return ScanResult(
            scanId = 0L,
            title = response.title,
            originalText = resolvedText,
            imageUri = imageUri?.toString(),
            verdict = response.verdict,
            confidenceLevel = response.confidenceLevel,
            confidenceNote = response.confidenceNote.ifBlank { response.confidenceLevel.defaultNote },
            mainClaim = response.mainClaim,
            keyEntities = response.keyEntities,
            explanation = response.explanation.ifBlank { response.summary },
            summary = response.summary,
            supportingEvidence = response.supportingEvidence,
            contradictingEvidence = response.contradictingEvidence,
            redFlagScore = response.redFlagScore,
            riskLevel = response.riskLevel,
            riskCategory = response.riskCategory,
            warningSigns = response.warningSigns,
            credibleSources = response.credibleSources,
            webSearchQueries = response.webSearchQueries,
            usedLiveWebSearch = response.usedLiveWebSearch,
            beforeYouShare = response.beforeYouShare,
            recommendedAction = response.recommendedAction,
            scanDate = System.currentTimeMillis(),
            isSaved = false
        )
    }


    suspend fun saveResult(result: ScanResult): ScanResult {
        val id = dao.insertScan(result.toEntity())
        return result.copy(scanId = id, isSaved = true)
    }

    suspend fun getScanById(scanId: Long): ScanResult? =
        dao.getScanById(scanId)?.toDomain()

    suspend fun deleteScan(scanId: Long) {
        dao.deleteScanById(scanId)
    }

    suspend fun clearAllHistory() {
        dao.clearAllScans()
    }

    private fun ScanHistoryEntity.toDomain(): ScanResult {
        val resolvedRisk = RiskLevel.fromString(riskLevel)
        val resolvedConfidence = ConfidenceLevel.fromString(confidenceLevel)
        val resolvedSourceType = runCatching { VerificationSourceType.valueOf(sourceType) }
            .getOrDefault(VerificationSourceType.SCAN)
        return ScanResult(
            scanId = scanId,
            title = title,
            originalText = originalText,
            imageUri = imageUri,
            sourceType = resolvedSourceType,
            sourceUrl = sourceUrl,
            sourceDisplayName = sourceDisplayName,
            verdict = FactCheckVerdict.fromString(verdict, fallbackRiskLevel = resolvedRisk),
            confidenceLevel = resolvedConfidence,
            confidenceNote = confidenceNote.ifBlank { resolvedConfidence.defaultNote },
            mainClaim = mainClaim,
            keyEntities = ScanJsonSerializer.stringListFromJson(keyEntitiesJson),
            explanation = explanation.ifBlank { summary },
            summary = summary,
            supportingEvidence = ScanJsonSerializer.stringListFromJson(supportingEvidenceJson),
            contradictingEvidence = ScanJsonSerializer.stringListFromJson(contradictingEvidenceJson),
            redFlagScore = redFlagScore.coerceIn(0, 5),
            riskLevel = resolvedRisk,
            riskCategory = RiskCategory.fromLabel(riskCategory),
            warningSigns = ScanJsonSerializer.warningSignsFromJson(warningSignsJson),
            credibleSources = ScanJsonSerializer.credibleSourcesFromJson(credibleSourcesJson),
            webSearchQueries = ScanJsonSerializer.stringListFromJson(webSearchQueriesJson),
            usedLiveWebSearch = usedLiveWebSearch,
            beforeYouShare = ScanJsonSerializer.stringListFromJson(beforeYouShareJson),
            recommendedAction = recommendedAction,
            scanDate = scanDate,
            isSaved = true
        )
    }

    private fun ScanResult.toEntity(): ScanHistoryEntity = ScanHistoryEntity(
        scanId = scanId,
        title = title,
        originalText = originalText,
        imageUri = imageUri,
        sourceType = sourceType.name,
        sourceUrl = sourceUrl,
        sourceDisplayName = sourceDisplayName,
        verdict = verdict.name,
        confidenceLevel = confidenceLevel.name,
        confidenceNote = confidenceNote.ifBlank { confidenceLevel.defaultNote },
        mainClaim = mainClaim,
        keyEntitiesJson = ScanJsonSerializer.stringListToJson(keyEntities),
        explanation = explanation.ifBlank { summary },
        summary = summary,
        supportingEvidenceJson = ScanJsonSerializer.stringListToJson(supportingEvidence),
        contradictingEvidenceJson = ScanJsonSerializer.stringListToJson(contradictingEvidence),
        redFlagScore = redFlagScore.coerceIn(0, 5),
        riskLevel = riskLevel.label,
        riskCategory = riskCategory.label,
        warningSignsJson = ScanJsonSerializer.warningSignsToJson(warningSigns),
        credibleSourcesJson = ScanJsonSerializer.credibleSourcesToJson(credibleSources),
        webSearchQueriesJson = ScanJsonSerializer.stringListToJson(webSearchQueries),
        usedLiveWebSearch = usedLiveWebSearch,
        beforeYouShareJson = ScanJsonSerializer.stringListToJson(beforeYouShare),
        recommendedAction = recommendedAction,
        scanDate = scanDate
    )
}
