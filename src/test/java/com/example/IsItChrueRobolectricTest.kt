package com.example

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.ai.MessageAnalyzerService
import com.example.data.ImageBitmapLoader
import com.example.data.SampleMessagesProvider
import com.example.data.ScanJsonSerializer
import com.example.database.AppDatabase
import com.example.database.ScanHistoryEntity
import com.example.model.AppLanguage
import com.example.model.ConfidenceLevel
import com.example.model.FactCheckVerdict
import com.example.model.HistoryFilter
import com.example.model.RiskCategory
import com.example.model.RiskLevel
import com.example.model.ScanAnalysisResponse
import com.example.model.ScanResult
import com.example.model.VerificationSourceType
import com.example.model.WarningSign
import com.example.ocr.OcrExtractionResult
import com.example.ocr.OcrTextExtractor
import com.example.repository.ScanRepository
import com.example.repository.SettingsRepository
import com.example.settings.SettingsDataStore
import com.example.ui.viewmodel.AnalysisUiState
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class IsItChrueRobolectricTest {

    private lateinit var context: Context
    private lateinit var database: AppDatabase

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun appNameMatchesBranding() {
        assertEquals("Is It Chrue?", context.getString(R.string.app_name))
    }

    @Test
    fun roomPersistsInsertsDeletesAndClearsScanHistoryWithEvidenceFields() = runTest {
        val dao = database.scanHistoryDao()
        val warningJson = ScanJsonSerializer.warningSignsToJson(
            listOf(
                WarningSign(
                    title = "Upfront payment fee",
                    evidence = "P200 GCash processing fee",
                    explanation = "Legitimate university scholarships do not require GCash fees."
                )
            )
        )
        val checklistJson = ScanJsonSerializer.stringListToJson(
            listOf("Check official DOrSU page", "Do not send money")
        )
        val entitiesJson = ScanJsonSerializer.stringListToJson(listOf("DOrSU", "GCash", "2026"))
        val contradictingJson = ScanJsonSerializer.stringListToJson(
            listOf("Official DOrSU announcements confirm scholarships never charge GCash fees.")
        )

        val insertedId = dao.insertScan(
            ScanHistoryEntity(
                title = "Scholarship slots open",
                originalText = "Send P200 GCash fee within 1 hour",
                imageUri = null,
                verdict = FactCheckVerdict.POTENTIALLY_FAKE.name,
                confidenceLevel = ConfidenceLevel.HIGH.name,
                confidenceNote = "High AI confidence estimate based on scam indicators and official scholarship policies.",
                mainClaim = "Students must pay P200 via GCash to claim a DOrSU scholarship.",
                keyEntitiesJson = entitiesJson,
                explanation = "Official university scholarship grants never collect personal GCash processing fees.",
                summary = "Multiple payment scam indicators were observed.",
                supportingEvidenceJson = "[]",
                contradictingEvidenceJson = contradictingJson,
                redFlagScore = 4,
                riskLevel = RiskLevel.HIGH.label,
                riskCategory = RiskCategory.PAYMENT_SCAM_INDICATORS.label,
                warningSignsJson = warningJson,
                usedLiveWebSearch = true,
                beforeYouShareJson = checklistJson,
                recommendedAction = "Verify directly with the official DOrSU scholarship office.",
                scanDate = 1764500000000L
            )
        )

        val loaded = dao.getAllScans().first()
        assertEquals(1, loaded.size)
        assertEquals(insertedId, loaded.first().scanId)
        assertEquals("Scholarship slots open", loaded.first().title)
        assertEquals(ConfidenceLevel.HIGH.name, loaded.first().confidenceLevel)
        assertTrue(loaded.first().usedLiveWebSearch)

        val fetchedById = dao.getScanById(insertedId)
        assertNotNull(fetchedById)
        assertEquals(4, fetchedById?.redFlagScore)
        assertEquals(
            listOf("Official DOrSU announcements confirm scholarships never charge GCash fees."),
            ScanJsonSerializer.stringListFromJson(fetchedById?.contradictingEvidenceJson.orEmpty())
        )

        dao.deleteScanById(insertedId)
        assertTrue(dao.getAllScans().first().isEmpty())

        dao.insertScan(
            ScanHistoryEntity(
                title = "Typhoon alert",
                originalText = "Signal #4 declared tonight",
                imageUri = null,
                summary = "Unverified disaster claim.",
                redFlagScore = 3,
                riskLevel = RiskLevel.MODERATE.label,
                riskCategory = RiskCategory.SUSPICIOUS_ANNOUNCEMENT.label,
                warningSignsJson = "[]",
                beforeYouShareJson = "[]",
                recommendedAction = "Check PAGASA and MDRRMO advisories.",
                scanDate = 1764500005000L
            )
        )
        assertEquals(1, dao.getAllScans().first().size)
        dao.clearAllScans()
        assertTrue(dao.getAllScans().first().isEmpty())
    }

    @Test
    fun dataStorePersistsLanguageAndOnboardingPreferences() = runTest {
        val tempFile = File(context.cacheDir, "test_prefs_${System.nanoTime()}.preferences_pb")
        val dataStore = PreferenceDataStoreFactory.create(
            scope = backgroundScope,
            produceFile = { tempFile }
        )
        val settings = SettingsDataStore(dataStore)

        assertEquals(AppLanguage.ENGLISH, settings.selectedLanguage.first())
        assertFalse(settings.onboardingCompleted.first())

        settings.setLanguage(AppLanguage.BISAYA)
        settings.setOnboardingCompleted(true)

        assertEquals(AppLanguage.BISAYA, settings.selectedLanguage.first())
        assertTrue(settings.onboardingCompleted.first())
    }

    @Test
    fun structuredJsonParserParsesExtendedFactCheckSchemaCleanly() {
        val sampleJson = """
            {
              "title": "DOrSU Scholarship GCash Fee",
              "verdict": "POTENTIALLY_FAKE",
              "confidenceLevel": "HIGH",
              "confidenceNote": "High AI confidence estimate — official agencies confirm free scholarships never charge GCash fees. This is an estimate, not proof.",
              "mainClaim": "Applicants must pay a P200 GCash fee within 1 hour to receive a DOrSU scholarship.",
              "keyEntities": ["DOrSU", "GCash", "P200"],
              "explanation": "The post demands an upfront GCash payment within one hour, contradicting official university scholarship procedures.",
              "summary": "Likely fabricated scholarship scam demanding an upfront GCash payment.",
              "supportingEvidence": [],
              "contradictingEvidence": [
                "Official DOrSU scholarship notices do not collect processing fees through personal GCash numbers.",
                "Urgent 1-hour payment deadlines are a common social media scam tactic."
              ],
              "redFlagScore": 4,
              "riskLevel": "HIGH",
              "riskCategory": "Payment Scam Indicators",
              "warningSigns": [
                {
                  "title": "Fake urgency",
                  "evidence": "WITHIN 1 HOUR",
                  "explanation": "Pressuring applicants to act immediately discourages verification."
                },
                {
                  "title": "Unverified payment request",
                  "evidence": "P200 GCash processing fee",
                  "explanation": "Official school scholarships do not collect personal GCash fees."
                }
              ],
              "beforeYouShare": [
                "Check the official DOrSU page",
                "Do not send money",
                "Warn your group chat"
              ],
              "recommendedAction": "Verify directly with DOrSU before sharing or paying."
            }
        """.trimIndent()

        val parsed = ScanJsonSerializer.parseAnalysisResponse(sampleJson)
        assertEquals("DOrSU Scholarship GCash Fee", parsed.title)
        assertEquals(FactCheckVerdict.POTENTIALLY_FAKE, parsed.verdict)
        assertEquals(ConfidenceLevel.HIGH, parsed.confidenceLevel)
        assertTrue(parsed.confidenceNote.contains("estimate", ignoreCase = true))
        assertTrue(parsed.mainClaim.contains("GCash"))
        assertEquals(listOf("DOrSU", "GCash", "P200"), parsed.keyEntities)
        assertTrue(parsed.supportingEvidence.isEmpty())
        assertEquals(2, parsed.contradictingEvidence.size)
        assertEquals(4, parsed.redFlagScore)
        assertEquals(RiskLevel.HIGH, parsed.riskLevel)
        assertEquals(RiskCategory.PAYMENT_SCAM_INDICATORS, parsed.riskCategory)
        assertEquals(2, parsed.warningSigns.size)
        assertEquals("WITHIN 1 HOUR", parsed.warningSigns.first().evidence)
        assertEquals(3, parsed.beforeYouShare.size)
    }

    @Test
    fun viewModelExtractsOcrTextForUserReviewAndHandlesBlurryWarning() = runTest {
        val dispatcher = kotlinx.coroutines.test.UnconfinedTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val fakeAnalyzer = object : MessageAnalyzerService {
                override fun isConfigured(): Boolean = true
                override suspend fun analyzeText(text: String, language: AppLanguage): ScanAnalysisResponse {
                    return ScanAnalysisResponse(
                        title = "Scholarship Fee Warning",
                        verdict = FactCheckVerdict.POTENTIALLY_FAKE,
                        confidenceLevel = ConfidenceLevel.HIGH,
                        mainClaim = "Pay P200 via GCash for scholarship.",
                        summary = "Shows payment scam warning signs.",
                        redFlagScore = 4,
                        riskLevel = RiskLevel.HIGH,
                        riskCategory = RiskCategory.PAYMENT_SCAM_INDICATORS,
                        warningSigns = listOf(
                            WarningSign("Urgency", "within 1 hour", "Creates panic.")
                        ),
                        beforeYouShare = listOf("Check official DOrSU page"),
                        recommendedAction = "Do not send money."
                    )
                }

                override suspend fun analyzeImageAndText(
                    bitmap: Bitmap,
                    optionalText: String?,
                    language: AppLanguage
                ): ScanAnalysisResponse = analyzeText(optionalText.orEmpty(), language)
            }

            val fakeOcrExtractor = object : OcrTextExtractor {
                override suspend fun extractText(bitmap: Bitmap): OcrExtractionResult {
                    return OcrExtractionResult(
                        extractedText = "BREAKING: Class suspension declared tomorrow.",
                        blockCount = 1,
                        isBlurry = true,
                        isIncomplete = false,
                        qualityWarning = "The photo looks slightly blurry, so some words may be inaccurate."
                    )
                }
            }

            // Create a small real JPEG file on disk so ImageBitmapLoader decodes it cleanly
            val sampleFile = File(context.cacheDir, "ocr_test_${System.nanoTime()}.jpg")
            val bitmap = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
            FileOutputStream(sampleFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
            }
            bitmap.recycle()

            val tempFile = File(context.cacheDir, "vm_prefs_${System.nanoTime()}.preferences_pb")
            val dataStore = PreferenceDataStoreFactory.create(
                scope = backgroundScope,
                produceFile = { tempFile }
            )
            val viewModel = MainViewModel(
                application = context as Application,
                scanRepository = ScanRepository(
                    dao = database.scanHistoryDao(),
                    analyzerService = fakeAnalyzer,
                    imageLoader = ImageBitmapLoader(context),
                    ocrTextExtractor = fakeOcrExtractor
                ),
                settingsRepository = SettingsRepository(SettingsDataStore(dataStore))
            )

            // Empty submission triggers validation message
            viewModel.analyzeCurrentSubmission {}
            assertNotNull(viewModel.scanDraft.value.validationError)
            assertEquals(AnalysisUiState.Idle, viewModel.analysisState.value)

            // Camera capture triggers automatic OCR extraction for review BEFORE fact-checking
            viewModel.onCameraImageCaptured(Uri.fromFile(sampleFile))
            advanceUntilIdle()
            // Production code performs file/bitmap IO on Dispatchers.IO (real threads).
            // Wait briefly for that real IO to complete, then drain Main dispatcher updates.
                        for (i in 0 until 40) {
                val d = viewModel.scanDraft.value
                if (!d.isExtractingOcr && (d.ocrCompletedForImage || d.ocrQualityWarning != null || d.selectedImageUri != null)) break
                Thread.sleep(50)
                advanceUntilIdle()
            }
            advanceUntilIdle()

            val draftAfterOcr = viewModel.scanDraft.value
            assertFalse("Expected OCR extraction to finish. draft=$draftAfterOcr", draftAfterOcr.isExtractingOcr)
            assertTrue("Expected OCR completion flag to be true. draft=$draftAfterOcr", draftAfterOcr.ocrCompletedForImage)
            assertEquals("BREAKING: Class suspension declared tomorrow.", draftAfterOcr.pastedText)
            assertNotNull(draftAfterOcr.ocrQualityWarning)
            assertTrue(draftAfterOcr.isTextInputVisible)

            // Loading a sample populates text input and clears validation error
            viewModel.loadSampleMessage(SampleMessagesProvider.samples.first())
            assertTrue(viewModel.scanDraft.value.pastedText.contains("GCash"))
            assertEquals(null, viewModel.scanDraft.value.validationError)

            // History filter selection updates cleanly
            viewModel.selectHistoryFilter(HistoryFilter.PAYMENT_SCAM)
            assertEquals(HistoryFilter.PAYMENT_SCAM, viewModel.selectedFilter.value)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun dataStorePersistsLocalProfileAndClearsBlankValues() = runTest {
        val tempFile = File(context.cacheDir, "profile_prefs_${System.nanoTime()}.preferences_pb")
        val dataStore = PreferenceDataStoreFactory.create(
            scope = backgroundScope,
            produceFile = { tempFile }
        )
        val settings = SettingsDataStore(dataStore)
        val repository = SettingsRepository(settings)

        assertEquals("", repository.profileDisplayName.first())
        assertEquals("", repository.profilePhotoUri.first())

        repository.setProfileDisplayName("  Maxine  ")
        repository.setProfilePhotoUri("  content://photos/maxine.jpg  ")

        assertEquals("Maxine", repository.profileDisplayName.first())
        assertEquals("content://photos/maxine.jpg", repository.profilePhotoUri.first())

        repository.setProfileDisplayName("   ")
        repository.setProfilePhotoUri("")

        assertEquals("", repository.profileDisplayName.first())
        assertEquals("", repository.profilePhotoUri.first())
    }

    @Test
    fun legacyLinkHistoryRecordsRemainReadableAfterVerifyLinkRemoval() = runTest {
        val fakeAnalyzer = object : MessageAnalyzerService {
            override fun isConfigured(): Boolean = true
            override suspend fun analyzeText(text: String, language: AppLanguage): ScanAnalysisResponse {
                return ScanAnalysisResponse(
                    title = "Unused",
                    verdict = FactCheckVerdict.UNVERIFIED,
                    confidenceLevel = ConfidenceLevel.LOW,
                    confidenceNote = "n/a",
                    mainClaim = "n/a",
                    summary = "n/a",
                    redFlagScore = 0,
                    riskLevel = RiskLevel.LOW,
                    riskCategory = RiskCategory.OTHER_UNCLEAR,
                    warningSigns = emptyList(),
                    credibleSources = emptyList(),
                    beforeYouShare = emptyList(),
                    recommendedAction = "n/a"
                )
            }

            override suspend fun analyzeImageAndText(
                bitmap: Bitmap,
                optionalText: String?,
                language: AppLanguage
            ): ScanAnalysisResponse = analyzeText(optionalText.orEmpty(), language)
        }

        val repository = ScanRepository(
            dao = database.scanHistoryDao(),
            analyzerService = fakeAnalyzer,
            imageLoader = ImageBitmapLoader(context),
            ocrTextExtractor = object : OcrTextExtractor {
                override suspend fun extractText(bitmap: Bitmap): OcrExtractionResult =
                    OcrExtractionResult("", 0, false, false, null)
            }
        )

        val legacyLinkResult = ScanResult(
            title = "Scholarship Update",
            originalText = "Send P200 to claim your scholarship now.",
            sourceType = VerificationSourceType.LINK,
            sourceUrl = "https://example.com/post",
            sourceDisplayName = "Scholarship Update",
            verdict = FactCheckVerdict.POTENTIALLY_FAKE,
            confidenceLevel = ConfidenceLevel.MEDIUM,
            confidenceNote = "Estimate based on available evidence.",
            mainClaim = "Students must pay a fee via personal GCash.",
            explanation = "The page contains payment-scam indicators.",
            summary = "The page contains payment-scam indicators.",
            redFlagScore = 4,
            riskLevel = RiskLevel.HIGH,
            riskCategory = RiskCategory.PAYMENT_SCAM_INDICATORS,
            warningSigns = listOf(WarningSign("Upfront fee", "Send P200", "Unofficial payment request.")),
            beforeYouShare = listOf("Verify with the official office."),
            recommendedAction = "Do not send money.",
            scanDate = 1_700_000_000_000L
        )

        val saved = repository.saveResult(legacyLinkResult)
        assertTrue(saved.scanId > 0)
        assertEquals(VerificationSourceType.LINK, saved.sourceType)

        val history = database.scanHistoryDao().getAllScans().first()
        assertEquals(1, history.size)
        assertEquals("LINK", history.first().sourceType)
        assertEquals("https://example.com/post", history.first().sourceUrl)
        assertEquals("Scholarship Update", history.first().sourceDisplayName)
        assertEquals(saved.scanId, history.first().scanId)
        assertTrue(saved.isSaved)
    }
}
