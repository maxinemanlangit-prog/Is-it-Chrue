package com.example.model

enum class AppLanguage(
    val code: String,
    val displayName: String,
    val promptInstruction: String
) {
    ENGLISH(
        code = "en",
        displayName = "English",
        promptInstruction = "Write the title, mainClaim, summary, explanation, confidenceNote, supportingEvidence, contradictingEvidence, warning sign titles/explanations, beforeYouShare items, and recommendedAction in clear, student-friendly English."
    ),
    TAGALOG(
        code = "tl",
        displayName = "Tagalog",
        promptInstruction = "Write the title, mainClaim, summary, explanation, confidenceNote, supportingEvidence, contradictingEvidence, warning sign titles/explanations, beforeYouShare items, and recommendedAction in natural, easy-to-understand Tagalog (Filipino)."
    ),
    BISAYA(
        code = "ceb",
        displayName = "Bisaya",
        promptInstruction = "Write the title, mainClaim, summary, explanation, confidenceNote, supportingEvidence, contradictingEvidence, warning sign titles/explanations, beforeYouShare items, and recommendedAction in natural, everyday Cebuano / Bisaya spoken in Davao Oriental."
    );

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ENGLISH
    }
}

enum class FactCheckVerdict(
    val label: String,
    val defaultDescription: String
) {
    LIKELY_TRUE(
        label = "LIKELY LEGITIMATE",
        defaultDescription = "No major suspicious indicators were identified and available evidence supports the content."
    ),
    POTENTIALLY_FAKE(
        label = "SCAM / FAKE",
        defaultDescription = "Strong indicators suggest scam, fraud, phishing, or fabricated content."
    ),
    MISLEADING(
        label = "MISLEADING",
        defaultDescription = "The content is misleading, missing important context, or presents information deceptively."
    ),
    UNVERIFIED(
        label = "UNVERIFIED",
        defaultDescription = "There is not enough reliable evidence to confirm or reject the claim."
    );

    companion object {
        fun fromString(value: String?, fallbackRiskLevel: RiskLevel = RiskLevel.MODERATE): FactCheckVerdict {
            val normalized = value?.trim()?.uppercase()?.replace(" ", "_").orEmpty()
            return when (normalized) {
                "LIKELY_TRUE", "TRUE", "CREDIBLE", "LEGITIMATE", "LIKELY_LEGITIMATE" -> LIKELY_TRUE
                "POTENTIALLY_FAKE", "FAKE", "SCAM", "FALSE", "HOAX" -> POTENTIALLY_FAKE
                "MISLEADING", "PARTIALLY_FALSE", "OUT_OF_CONTEXT", "CLICKBAIT" -> MISLEADING
                "UNVERIFIED", "UNCLEAR", "INSUFFICIENT_EVIDENCE", "RUMOR", "RUMOUR" -> UNVERIFIED
                else -> when (fallbackRiskLevel) {
                    RiskLevel.HIGH -> POTENTIALLY_FAKE
                    RiskLevel.MODERATE -> MISLEADING
                    RiskLevel.LOW -> UNVERIFIED
                }
            }
        }
    }
}

enum class ConfidenceLevel(
    val label: String,
    val badgeText: String,
    val defaultNote: String
) {
    HIGH(
        label = "High",
        badgeText = "High Confidence (Estimate)",
        defaultNote = "Multiple consistent signals or verified sources aligned on this finding. This is an AI estimate, not definitive proof."
    ),
    MEDIUM(
        label = "Medium",
        badgeText = "Medium Confidence (Estimate)",
        defaultNote = "Some relevant evidence was found, but additional official confirmation is recommended. This is an AI estimate, not definitive proof."
    ),
    LOW(
        label = "Low",
        badgeText = "Low Confidence (Estimate)",
        defaultNote = "Limited or incomplete verifiable information was available. This is an AI estimate, not definitive proof."
    );

    companion object {
        fun fromString(value: String?): ConfidenceLevel = when (value?.trim()?.uppercase()) {
            "HIGH" -> HIGH
            "LOW" -> LOW
            else -> MEDIUM
        }
    }
}

enum class RiskLevel(val label: String) {
    LOW("LOW"),
    MODERATE("MODERATE"),
    HIGH("HIGH");

    companion object {
        fun fromString(value: String?): RiskLevel = when (value?.trim()?.uppercase()) {
            "HIGH" -> HIGH
            "MODERATE", "MEDIUM" -> MODERATE
            else -> LOW
        }
    }
}

enum class RiskCategory(val label: String, val shortBadge: String) {
    PAYMENT_SCAM_INDICATORS("Payment Scam Indicators", "Scam Indicators"),
    SUSPICIOUS_ANNOUNCEMENT("Suspicious Announcement", "Suspicious Notice"),
    MISLEADING_OR_CLICKBAIT("Misleading or Clickbait", "Clickbait"),
    OTHER_UNCLEAR("Other / Unclear", "Other / Unclear");

    companion object {
        fun fromLabel(value: String?): RiskCategory {
            val normalized = value?.trim().orEmpty()
            return entries.firstOrNull {
                it.label.equals(normalized, ignoreCase = true) ||
                    it.name.equals(normalized, ignoreCase = true) ||
                    it.shortBadge.equals(normalized, ignoreCase = true)
            } ?: when {
                normalized.contains("scam", ignoreCase = true) ||
                    normalized.contains("payment", ignoreCase = true) -> PAYMENT_SCAM_INDICATORS
                normalized.contains("announcement", ignoreCase = true) ||
                    normalized.contains("notice", ignoreCase = true) ||
                    normalized.contains("fake news", ignoreCase = true) -> SUSPICIOUS_ANNOUNCEMENT
                normalized.contains("clickbait", ignoreCase = true) ||
                    normalized.contains("misleading", ignoreCase = true) -> MISLEADING_OR_CLICKBAIT
                else -> OTHER_UNCLEAR
            }
        }
    }
}

enum class HistoryFilter(val label: String, val category: RiskCategory?) {
    ALL("All", null),
    PAYMENT_SCAM("Payment Scam Indicators", RiskCategory.PAYMENT_SCAM_INDICATORS),
    SUSPICIOUS_ANNOUNCEMENT("Suspicious Announcement", RiskCategory.SUSPICIOUS_ANNOUNCEMENT),
    MISLEADING_CLICKBAIT("Misleading or Clickbait", RiskCategory.MISLEADING_OR_CLICKBAIT),
    OTHER_UNCLEAR("Other / Unclear", RiskCategory.OTHER_UNCLEAR)
}

data class WarningSign(
    val title: String,
    val evidence: String,
    val explanation: String
)

enum class VerificationSourceType {
    SCAN,
    LINK
}

data class CredibleSource(
    val name: String,
    val description: String,
    val url: String
)

data class ScanAnalysisResponse(
    val title: String,
    val verdict: FactCheckVerdict = FactCheckVerdict.UNVERIFIED,
    val confidenceLevel: ConfidenceLevel = ConfidenceLevel.MEDIUM,
    val confidenceNote: String = "",
    val mainClaim: String = "",
    val keyEntities: List<String> = emptyList(),
    val explanation: String = "",
    val extractedText: String = "",
    val summary: String,
    val supportingEvidence: List<String> = emptyList(),
    val contradictingEvidence: List<String> = emptyList(),
    val redFlagScore: Int,
    val riskLevel: RiskLevel,
    val riskCategory: RiskCategory,
    val warningSigns: List<WarningSign>,
    val credibleSources: List<CredibleSource> = emptyList(),
    val webSearchQueries: List<String> = emptyList(),
    val usedLiveWebSearch: Boolean = false,
    val beforeYouShare: List<String>,
    val recommendedAction: String
)

data class ScanResult(
    val scanId: Long = 0L,
    val title: String,
    val originalText: String,
    val imageUri: String? = null,
    val sourceType: VerificationSourceType = VerificationSourceType.SCAN,
    val sourceUrl: String = "",
    val sourceDisplayName: String = "",
    val verdict: FactCheckVerdict = FactCheckVerdict.UNVERIFIED,
    val confidenceLevel: ConfidenceLevel = ConfidenceLevel.MEDIUM,
    val confidenceNote: String = "",
    val mainClaim: String = "",
    val keyEntities: List<String> = emptyList(),
    val explanation: String = "",
    val summary: String,
    val supportingEvidence: List<String> = emptyList(),
    val contradictingEvidence: List<String> = emptyList(),
    val redFlagScore: Int,
    val riskLevel: RiskLevel,
    val riskCategory: RiskCategory,
    val warningSigns: List<WarningSign>,
    val credibleSources: List<CredibleSource> = emptyList(),
    val webSearchQueries: List<String> = emptyList(),
    val usedLiveWebSearch: Boolean = false,
    val beforeYouShare: List<String>,
    val recommendedAction: String,
    val scanDate: Long = System.currentTimeMillis(),
    val isSaved: Boolean = false
)

data class SampleMessage(
    val id: String,
    val title: String,
    val tag: String,
    val previewLine: String,
    val fullText: String
)
