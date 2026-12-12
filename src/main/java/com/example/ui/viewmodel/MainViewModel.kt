package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.ai.DirectGeminiAnalyzerService
import com.example.data.ImageBitmapLoader
import com.example.data.SampleScreenshotGenerator
import com.example.database.AppDatabase
import com.example.model.AppLanguage
import com.example.model.AppStringsProvider
import com.example.model.HistoryFilter
import com.example.model.SampleMessage
import com.example.model.ScanResult
import com.example.repository.ScanRepository
import com.example.repository.SettingsRepository
import com.example.settings.SettingsDataStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

sealed interface AnalysisUiState {
    data object Idle : AnalysisUiState
    data object Loading : AnalysisUiState
    data class Error(
        val title: String = "Fact-Check Could Not Be Completed",
        val message: String,
        val action: String = "Please try again.",
        val helpUrl: String? = null,
        val isQuotaExhausted: Boolean = false
    ) : AnalysisUiState
}

data class ScanDraftState(
    val selectedImageUri: Uri? = null,
    val pastedText: String = "",
    val isTextInputVisible: Boolean = false,
    val isExtractingOcr: Boolean = false,
    val ocrCompletedForImage: Boolean = false,
    val ocrQualityWarning: String? = null,
    val validationError: String? = null,
    val activeSampleTitle: String? = null
)

class MainViewModel(
    application: Application,
    private val scanRepository: ScanRepository,
    private val settingsRepository: SettingsRepository,
    private val sampleScreenshotGenerator: SampleScreenshotGenerator = SampleScreenshotGenerator(application)
) : AndroidViewModel(application) {

    private class ApiKeyHolder { @Volatile var value: String = "" }

    private var apiKeyHolder = ApiKeyHolder()

    constructor(application: Application) : this(application = application, dataStore = SettingsDataStore(application), keyHolder = ApiKeyHolder())

    private constructor(
        application: Application,
        dataStore: SettingsDataStore,
        keyHolder: ApiKeyHolder
    ) : this(
        application = application,
        scanRepository = ScanRepository(
            dao = AppDatabase.getInstance(application).scanHistoryDao(),
            analyzerService = DirectGeminiAnalyzerService(apiKeyProvider = {
                val stored = keyHolder.value
               if (stored.isNotBlank()) stored else BuildConfig.GEMINI_API_KEY.trim()
            }),
            imageLoader = ImageBitmapLoader(application)
        ),
        settingsRepository = SettingsRepository(dataStore),
        sampleScreenshotGenerator = SampleScreenshotGenerator(application)
    ) {
        this.apiKeyHolder = keyHolder
    }

    val selectedLanguage: StateFlow<AppLanguage> = settingsRepository.selectedLanguage
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = AppLanguage.ENGLISH
        )

    val onboardingCompleted: StateFlow<Boolean?> = settingsRepository.onboardingCompleted
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = null
        )

    val geminiApiKey: StateFlow<String> = settingsRepository.geminiApiKey
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = ""
        )

    val profileDisplayName: StateFlow<String> = settingsRepository.profileDisplayName
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = ""
        )

    val profilePhotoUri: StateFlow<String> = settingsRepository.profilePhotoUri
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = ""
        )

    val profileEmail: StateFlow<String> = settingsRepository.profileEmail
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = ""
        )

    init {
        viewModelScope.launch {
            settingsRepository.geminiApiKey.collect { key ->
                apiKeyHolder.value = key.trim()
            }
        }
    }

    private val _scanDraft = MutableStateFlow(ScanDraftState())
    val scanDraft: StateFlow<ScanDraftState> = _scanDraft.asStateFlow()

    private val _analysisState = MutableStateFlow<AnalysisUiState>(AnalysisUiState.Idle)
    val analysisState: StateFlow<AnalysisUiState> = _analysisState.asStateFlow()

    private val _currentResult = MutableStateFlow<ScanResult?>(null)
    val currentResult: StateFlow<ScanResult?> = _currentResult.asStateFlow()

    private val _isSavingResult = MutableStateFlow(false)
    val isSavingResult: StateFlow<Boolean> = _isSavingResult.asStateFlow()

    private val _checkedChecklistIndices = MutableStateFlow<Set<Int>>(emptySet())
    val checkedChecklistIndices: StateFlow<Set<Int>> = _checkedChecklistIndices.asStateFlow()

    private val _selectedFilter = MutableStateFlow(HistoryFilter.ALL)
    val selectedFilter: StateFlow<HistoryFilter> = _selectedFilter.asStateFlow()

    private val _historySearchQuery = MutableStateFlow("")
    val historySearchQuery: StateFlow<String> = _historySearchQuery.asStateFlow()

    val allHistory: StateFlow<List<ScanResult>> = scanRepository.allHistory
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    val filteredHistory: StateFlow<List<ScanResult>> = combine(
        allHistory,
        selectedFilter,
        historySearchQuery
    ) { items, filter, query ->
        val category = filter.category
        val byCategory = if (category == null) items else items.filter { it.riskCategory == category }
        val trimmedQuery = query.trim()
        if (trimmedQuery.isEmpty()) {
            byCategory
        } else {
            byCategory.filter { scan ->
                scan.title.contains(trimmedQuery, ignoreCase = true) ||
                    scan.mainClaim.contains(trimmedQuery, ignoreCase = true) ||
                    scan.verdict.label.contains(trimmedQuery, ignoreCase = true) ||
                    scan.summary.contains(trimmedQuery, ignoreCase = true) ||
                    scan.explanation.contains(trimmedQuery, ignoreCase = true) ||
                    scan.originalText.contains(trimmedQuery, ignoreCase = true) ||
                    scan.riskCategory.label.contains(trimmedQuery, ignoreCase = true) ||
                    scan.warningSigns.any {
                        it.title.contains(trimmedQuery, ignoreCase = true) ||
                            it.evidence.contains(trimmedQuery, ignoreCase = true)
                    }
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = emptyList()
    )

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    val isAiConfigured: Boolean
        get() = scanRepository.isAiConfigured()

    fun createCameraCaptureFile(): File = scanRepository.createCameraOutputFile()

    fun completeOnboarding() {
        viewModelScope.launch {
            settingsRepository.setOnboardingCompleted(true)
        }
    }

    fun handleIncomingShare(sharedText: String?, sharedImageUri: Uri?) {
        val hasText = !sharedText.isNullOrBlank()
        val hasImage = sharedImageUri != null
        if (!hasText && !hasImage) return

        viewModelScope.launch {
            settingsRepository.setOnboardingCompleted(true)
        }
        if (hasImage) {
            onCameraImageCaptured(
                uri = sharedImageUri!!,
                prefilledText = sharedText?.trim()
            )
        } else if (hasText) {
            _scanDraft.update {
                it.copy(
                    pastedText = sharedText!!.trim(),
                    isTextInputVisible = true,
                    ocrCompletedForImage = false,
                    ocrQualityWarning = null,
                    validationError = null,
                    activeSampleTitle = null
                )
            }
            _snackbarMessage.value = "Shared post loaded. Review the text and tap Start Fact-Check."
        }
    }

    /**
     * Called immediately after the user captures and confirms a photo in CameraScannerScreen.
     * Persists the photo, automatically runs on-device ML Kit OCR to extract readable text,
     * checks for blurry/incomplete scans, and displays the editable text for user review
     * before starting the live AI fact-check.
     */
    /**
     * Handles an image selected from the gallery/photo picker.
     * Reuses the same persist + OCR + preview pipeline as camera capture.
     */
    fun onGalleryImageSelected(uri: Uri?) {
        if (uri == null) return
        onCameraImageCaptured(uri)
    }

    fun onCameraImageCaptured(
        uri: Uri,
        sampleTitle: String? = null,
        prefilledText: String? = null
    ) {
        viewModelScope.launch {
            _analysisState.value = AnalysisUiState.Idle
            val storedUri = runCatching {
                scanRepository.persistScannedImage(uri)
            }.getOrDefault(uri)

            _scanDraft.update {
                it.copy(
                    selectedImageUri = storedUri,
                    isTextInputVisible = true,
                    isExtractingOcr = true,
                    ocrCompletedForImage = false,
                    ocrQualityWarning = null,
                    validationError = null,
                    activeSampleTitle = sampleTitle
                )
            }

            runCatching {
                scanRepository.extractTextFromImage(storedUri)
            }.onSuccess { ocrResult ->
                val resolvedText = when {
                    !prefilledText.isNullOrBlank() && ocrResult.extractedText.isNotBlank() ->
                        "${ocrResult.extractedText}\n\n${prefilledText.trim()}"
                    ocrResult.extractedText.isNotBlank() -> ocrResult.extractedText
                    !prefilledText.isNullOrBlank() -> prefilledText.trim()
                    else -> ""
                }

                _scanDraft.update {
                    it.copy(
                        selectedImageUri = storedUri,
                        pastedText = resolvedText,
                        isTextInputVisible = true,
                        isExtractingOcr = false,
                        ocrCompletedForImage = true,
                        ocrQualityWarning = ocrResult.qualityWarning,
                        validationError = null
                    )
                }

                _snackbarMessage.value = if (ocrResult.extractedText.isNotBlank()) {
                    "Text extracted via OCR. Review or edit it, then tap Start Fact-Check."
                } else {
                    "No text was detected automatically. Retake a clearer photo or type the claim below."
                }
            }.onFailure { err ->
                val msg = err.localizedMessage.orEmpty()
                val isImageLoadFailure = msg.contains("unable to load", ignoreCase = true) ||
                    msg.contains("could not read the selected image", ignoreCase = true) ||
                    msg.contains("could not read the scanned image", ignoreCase = true)

                _scanDraft.update {
                    it.copy(
                        selectedImageUri = storedUri,
                        pastedText = prefilledText?.trim().orEmpty(),
                        isTextInputVisible = true,
                        isExtractingOcr = false,
                        ocrCompletedForImage = true,
                        ocrQualityWarning = if (isImageLoadFailure) {
                            "The selected image could not be loaded for analysis. Please choose another image or retake the photo."
                        } else {
                            "Automatic text extraction could not read this image. You can still analyze the image with Gemini Vision, or type/paste text manually."
                        },
                        validationError = if (isImageLoadFailure) {
                            "Image could not be loaded. Please select another image or retake the photo."
                        } else {
                            null
                        }
                    )
                }
                _snackbarMessage.value = if (isImageLoadFailure) {
                    "Image could not be loaded. Please choose another image."
                } else {
                    "Text extraction was not available. You can still analyze the image."
                }
            }
        }
    }

    fun removeScannedImage() {
        _scanDraft.update {
            it.copy(
                selectedImageUri = null,
                isExtractingOcr = false,
                ocrCompletedForImage = false,
                ocrQualityWarning = null,
                validationError = null
            )
        }
    }

    fun revealTextInput() {
        _scanDraft.update {
            it.copy(
                isTextInputVisible = true,
                validationError = null
            )
        }
    }

    fun updatePastedText(newText: String) {
        _scanDraft.update {
            it.copy(
                pastedText = newText,
                isTextInputVisible = true,
                validationError = null,
                activeSampleTitle = if (newText.isBlank() && it.selectedImageUri == null) null else it.activeSampleTitle
            )
        }
        if (_analysisState.value is AnalysisUiState.Error) {
            _analysisState.value = AnalysisUiState.Idle
        }
    }

    fun pasteTextFromClipboard(clipboardText: String?) {
        val trimmed = clipboardText?.trim().orEmpty()
        if (trimmed.isEmpty()) {
            _snackbarMessage.value = "Clipboard is empty. Copy a message first."
            return
        }
        _scanDraft.update {
            it.copy(
                pastedText = trimmed,
                isTextInputVisible = true,
                validationError = null,
                activeSampleTitle = null
            )
        }
        _analysisState.value = AnalysisUiState.Idle
        _snackbarMessage.value = "Message pasted from clipboard."
    }

    fun clearTextInput() {
        _scanDraft.update {
            it.copy(
                pastedText = "",
                activeSampleTitle = if (it.selectedImageUri == null) null else it.activeSampleTitle,
                validationError = null
            )
        }
    }

    fun resetScanDraft() {
        _scanDraft.value = ScanDraftState()
        _analysisState.value = AnalysisUiState.Idle
    }

    fun loadSampleMessage(sample: SampleMessage) {
        _scanDraft.update {
            it.copy(
                selectedImageUri = null,
                pastedText = sample.fullText,
                isTextInputVisible = true,
                isExtractingOcr = false,
                ocrCompletedForImage = false,
                ocrQualityWarning = null,
                validationError = null,
                activeSampleTitle = sample.title
            )
        }
        _analysisState.value = AnalysisUiState.Idle
        _snackbarMessage.value = "Loaded \"${sample.title}\". Review the text and tap Start Fact-Check."
    }

    fun loadSampleScanImage(sample: SampleMessage) {
        viewModelScope.launch {
            runCatching {
                sampleScreenshotGenerator.generateSampleScreenshot(sample)
            }.onSuccess { generatedUri ->
                onCameraImageCaptured(
                    uri = generatedUri,
                    sampleTitle = "${sample.title} (Sample Scan)"
                )
            }.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "Could not load sample scan image."
            }
        }
    }

    fun analyzeCurrentSubmission(onSuccess: () -> Unit) {
        if (_analysisState.value is AnalysisUiState.Loading) return
        val draft = _scanDraft.value
        if (draft.isExtractingOcr) {
            _snackbarMessage.value = "Please wait for OCR text extraction to finish."
            return
        }

        val hasText = draft.pastedText.isNotBlank()
        val hasImage = draft.selectedImageUri != null

        if (!hasText && !hasImage) {
            val strings = AppStringsProvider.forLanguage(selectedLanguage.value)
            _scanDraft.update {
                it.copy(validationError = strings.validationEmpty)
            }
            return
        }

        viewModelScope.launch {
            _scanDraft.update { it.copy(validationError = null) }
            _analysisState.value = AnalysisUiState.Loading
            try {
                val result = scanRepository.analyzeSubmission(
                    text = draft.pastedText,
                    imageUri = draft.selectedImageUri,
                    language = selectedLanguage.value
                )
                _currentResult.value = result
                _checkedChecklistIndices.value = emptySet()
                _analysisState.value = AnalysisUiState.Idle
                onSuccess()
            } catch (e: com.example.ai.DirectGeminiAnalyzerService.GeminiRequestException) {
                val is429 = e.statusCode == 429 || e.kind == com.example.ai.DirectGeminiAnalyzerService.GeminiErrorKind.TEMPORARY_RATE_LIMIT || e.kind == com.example.ai.DirectGeminiAnalyzerService.GeminiErrorKind.QUOTA_EXHAUSTED
                _analysisState.value = AnalysisUiState.Error(
                    title = e.userTitle,
                    message = e.message ?: "Gemini request failed.",
                    action = e.userAction,
                    helpUrl = if (is429) "https://ai.google.dev/gemini-api/docs/rate-limits" else null,
                    isQuotaExhausted = e.kind == com.example.ai.DirectGeminiAnalyzerService.GeminiErrorKind.QUOTA_EXHAUSTED
                )
            } catch (e: Exception) {
                _analysisState.value = AnalysisUiState.Error(
                    title = "Fact-Check Could Not Be Completed",
                    message = e.message ?: "Unable to complete fact-checking right now. Please try again.",
                    action = "Please try again. Your scanned image/text is still here."
                )
            }
        }
    }

    fun dismissAnalysisError() {
        _analysisState.value = AnalysisUiState.Idle
    }

    fun toggleBeforeShareChecklist(index: Int) {
        _checkedChecklistIndices.update { current ->
            if (index in current) current - index else current + index
        }
    }

    fun saveCurrentResult() {
        val current = _currentResult.value ?: return
        if (current.isSaved) {
            _snackbarMessage.value = "Result is already saved in History."
            return
        }
        if (_isSavingResult.value) return
        _isSavingResult.value = true
        viewModelScope.launch {
            try {
                val saved = scanRepository.saveResult(current)
                _currentResult.value = saved
                _snackbarMessage.value = "Saved to scan history."
            } catch (err: Exception) {
                _snackbarMessage.value = err.localizedMessage ?: "Failed to save scan result."
            } finally {
                _isSavingResult.value = false
            }
        }
    }

    fun openHistoryResult(result: ScanResult) {
        _currentResult.value = result
        _checkedChecklistIndices.value = emptySet()
    }

    fun selectHistoryFilter(filter: HistoryFilter) {
        _selectedFilter.value = filter
    }

    fun updateHistorySearchQuery(query: String) {
        _historySearchQuery.value = query
    }

    fun deleteHistoryItem(scanId: Long) {
        viewModelScope.launch {
            scanRepository.deleteScan(scanId)
            if (_currentResult.value?.scanId == scanId) {
                _currentResult.value = _currentResult.value?.copy(scanId = 0L, isSaved = false)
            }
            _snackbarMessage.value = "Scan removed from history."
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            scanRepository.clearAllHistory()
            _currentResult.value = _currentResult.value?.copy(scanId = 0L, isSaved = false)
            _snackbarMessage.value = "All scan history cleared."
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            settingsRepository.setLanguage(language)
            _snackbarMessage.value = "Language set to ${language.displayName}."
        }
    }

    fun updateGeminiApiKey(key: String) {
        viewModelScope.launch {
            settingsRepository.setGeminiApiKey(key)
            apiKeyHolder.value = key.trim()
            _snackbarMessage.value = if (key.trim().isBlank()) "Gemini API key removed." else "Gemini API key saved securely on device."
        }
    }

    fun updateProfileDisplayName(displayName: String) {
        viewModelScope.launch {
            settingsRepository.setProfileDisplayName(displayName)
        }
    }

    fun updateProfilePhotoUri(photoUri: String) {
        viewModelScope.launch {
            val normalized = photoUri.trim()
            if (normalized.isBlank()) {
                settingsRepository.setProfilePhotoUri("")
                return@launch
            }
            val stored = runCatching {
                val uri = android.net.Uri.parse(normalized)
                val app = getApplication<Application>()
                // Copy to app-private storage for reliable persistence across providers/restarts.
                val dir = java.io.File(app.filesDir, "profile").apply { mkdirs() }
                val dest = java.io.File(dir, "profile_photo.jpg")
                val input = app.contentResolver.openInputStream(uri) ?: throw IllegalArgumentException("Cannot open selected photo.")
                input.use { ins ->
                    java.io.FileOutputStream(dest).use { outs -> ins.copyTo(outs) }
                }
                android.net.Uri.fromFile(dest).toString()
            }.getOrElse {
                // Fallback: keep original URI string if copy failed.
                normalized
            }
            settingsRepository.setProfilePhotoUri(stored)
        }
    }

    fun updateProfileEmail(email: String) {
        viewModelScope.launch {
            settingsRepository.setProfileEmail(email)
        }
    }

    fun clearProfile() {
        viewModelScope.launch {
            settingsRepository.setProfileDisplayName("")
            settingsRepository.setProfilePhotoUri("")
            settingsRepository.setProfileEmail("")
        }
    }

    fun notifyCopiedWarning() {
        _snackbarMessage.value = "Fact-check summary copied to clipboard."
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun buildWarnGcShareText(result: ScanResult): String = buildString {
        appendLine("Heads up, GC! Please think before sharing this post.")
        appendLine()
        appendLine("Checked with Is It Chrue?: ${result.title}")
        if (result.mainClaim.isNotBlank()) {
            appendLine("Claim Checked: ${result.mainClaim}")
        }
        appendLine("Fact-Check Verdict: ${result.verdict.label}")
        appendLine("AI Confidence: ${result.confidenceLevel.badgeText}")
        appendLine("Explanation: ${result.explanation.ifBlank { result.summary }}")
        if (result.credibleSources.isNotEmpty()) {
            appendLine()
            appendLine("Verified sources retrieved:")
            result.credibleSources.take(3).forEach { source ->
                if (source.url.isNotBlank()) {
                    appendLine("- ${source.name}: ${source.url}")
                } else {
                    appendLine("- ${source.name}: ${source.description}")
                }
            }
        }
        if (result.warningSigns.isNotEmpty()) {
            appendLine()
            appendLine("Red flags observed:")
            result.warningSigns.take(3).forEach { sign ->
                appendLine("- ${sign.title}: \"${sign.evidence}\"")
            }
        }
        appendLine()
        append("Note: AI confidence is an estimate based on available evidence, not definitive proof. Always verify with official channels.")
    }
}
