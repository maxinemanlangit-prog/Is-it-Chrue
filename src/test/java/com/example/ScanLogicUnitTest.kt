package com.example

import com.example.data.SampleMessagesProvider
import com.example.data.ScanJsonSerializer
import com.example.model.AppLanguage
import com.example.model.AppStringsProvider
import com.example.model.ConfidenceLevel
import com.example.model.FactCheckVerdict
import com.example.model.HistoryFilter
import com.example.model.RiskCategory
import com.example.model.RiskLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScanLogicUnitTest {

    @Test
    fun appLanguagesRoundTripByCode() {
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromCode("en"))
        assertEquals(AppLanguage.TAGALOG, AppLanguage.fromCode("tl"))
        assertEquals(AppLanguage.BISAYA, AppLanguage.fromCode("ceb"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromCode("unknown"))
    }

    @Test
    fun localizedStringsProvideDistinctTranslationsForAllThreeLanguages() {
        val en = AppStringsProvider.forLanguage(AppLanguage.ENGLISH)
        val tl = AppStringsProvider.forLanguage(AppLanguage.TAGALOG)
        val ceb = AppStringsProvider.forLanguage(AppLanguage.BISAYA)

        assertEquals("Scan a Post", en.scanTitle)
        assertEquals("SCAN POST", en.scanImageButton)
        assertEquals("Scan Another Post", en.scanAnother)
        assertNotEquals(en.scanTitle, tl.scanTitle)
        assertNotEquals(en.scanTitle, ceb.scanTitle)
        assertNotEquals(tl.scanTitle, ceb.scanTitle)
        assertTrue(en.resultDisclaimer.isNotBlank())
        assertTrue(tl.resultDisclaimer.isNotBlank())
        assertTrue(ceb.resultDisclaimer.isNotBlank())
    }

    @Test
    fun factCheckVerdictsMapAllFourRequiredStates() {
        assertEquals(FactCheckVerdict.LIKELY_TRUE, FactCheckVerdict.fromString("LIKELY_TRUE"))
        assertEquals(FactCheckVerdict.POTENTIALLY_FAKE, FactCheckVerdict.fromString("POTENTIALLY FAKE"))
        assertEquals(FactCheckVerdict.MISLEADING, FactCheckVerdict.fromString("MISLEADING"))
        assertEquals(FactCheckVerdict.UNVERIFIED, FactCheckVerdict.fromString("UNVERIFIED"))

        // Display labels are user-facing; enum names remain stable for DB/history compatibility.
        assertEquals("LIKELY LEGITIMATE", FactCheckVerdict.LIKELY_TRUE.label)
        assertEquals("SCAM / FAKE", FactCheckVerdict.POTENTIALLY_FAKE.label)
        assertEquals("MISLEADING", FactCheckVerdict.MISLEADING.label)
        assertEquals("UNVERIFIED", FactCheckVerdict.UNVERIFIED.label)
    }

    @Test
    fun confidenceLevelMapsAndExplainsEstimateDisclaimer() {
        assertEquals(ConfidenceLevel.HIGH, ConfidenceLevel.fromString("HIGH"))
        assertEquals(ConfidenceLevel.MEDIUM, ConfidenceLevel.fromString("MEDIUM"))
        assertEquals(ConfidenceLevel.LOW, ConfidenceLevel.fromString("low"))
        assertEquals(ConfidenceLevel.MEDIUM, ConfidenceLevel.fromString("unknown"))

        ConfidenceLevel.entries.forEach { level ->
            assertTrue(level.badgeText.contains("Estimate", ignoreCase = true))
            assertTrue(level.defaultNote.contains("estimate", ignoreCase = true))
            assertTrue(level.defaultNote.contains("not", ignoreCase = true))
        }
    }

    @Test
    fun sanitizeHttpUrlRejectsUnsafeOrRelativeUrls() {
        assertEquals("https://verafiles.org/article", ScanJsonSerializer.sanitizeHttpUrl("https://verafiles.org/article"))
        assertEquals("http://example.gov.ph", ScanJsonSerializer.sanitizeHttpUrl("  http://example.gov.ph "))
        assertEquals("", ScanJsonSerializer.sanitizeHttpUrl("javascript:alert(1)"))
        assertEquals("", ScanJsonSerializer.sanitizeHttpUrl("not-a-url"))
        assertEquals("", ScanJsonSerializer.sanitizeHttpUrl(null))
    }

    @Test
    fun riskCategoryMappingHandlesStandardAndLegacyLabels() {
        assertEquals(
            RiskCategory.PAYMENT_SCAM_INDICATORS,
            RiskCategory.fromLabel("Payment Scam Indicators")
        )
        assertEquals(
            RiskCategory.SUSPICIOUS_ANNOUNCEMENT,
            RiskCategory.fromLabel("Suspicious Announcement")
        )
        assertEquals(
            RiskCategory.MISLEADING_OR_CLICKBAIT,
            RiskCategory.fromLabel("Misleading or Clickbait")
        )
        assertEquals(
            RiskCategory.OTHER_UNCLEAR,
            RiskCategory.fromLabel("Other / Unclear")
        )
    }

    @Test
    fun riskLevelMappingCoversAllLevels() {
        assertEquals(RiskLevel.LOW, RiskLevel.fromString("low"))
        assertEquals(RiskLevel.MODERATE, RiskLevel.fromString("MODERATE"))
        assertEquals(RiskLevel.HIGH, RiskLevel.fromString("HIGH"))
    }

    @Test
    fun historyFiltersMatchAllRequiredCategories() {
        val labels = HistoryFilter.entries.map { it.label }
        assertEquals(
            listOf(
                "All",
                "Payment Scam Indicators",
                "Suspicious Announcement",
                "Misleading or Clickbait",
                "Other / Unclear"
            ),
            labels
        )
    }

    @Test
    fun sampleMessagesProvideRequiredLocalScenarios() {
        val samples = SampleMessagesProvider.samples
        assertTrue(samples.size >= 6)
        assertTrue(samples.any { it.title.contains("scholarship", ignoreCase = true) })
        assertTrue(samples.any { it.title.contains("gcash", ignoreCase = true) || it.title.contains("giveaway", ignoreCase = true) })
        assertTrue(samples.any { it.title.contains("clickbait", ignoreCase = true) || it.title.contains("misleading", ignoreCase = true) })
        assertTrue(samples.any { it.title.contains("rumor", ignoreCase = true) || it.title.contains("unverified", ignoreCase = true) })
        assertTrue(samples.any { it.title.contains("official", ignoreCase = true) || it.title.contains("legit", ignoreCase = true) })
        // All samples must have non-blank content and be usable by the real scan flow.
        samples.forEach {
            assertTrue(it.id.isNotBlank())
            assertTrue(it.title.isNotBlank())
            assertTrue(it.fullText.isNotBlank())
        }
    }
}
