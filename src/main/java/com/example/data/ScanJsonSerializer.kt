package com.example.data

import com.example.model.ConfidenceLevel
import com.example.model.CredibleSource
import com.example.model.FactCheckVerdict
import com.example.model.RiskCategory
import com.example.model.RiskLevel
import com.example.model.ScanAnalysisResponse
import com.example.model.WarningSign
import org.json.JSONArray
import org.json.JSONObject

object ScanJsonSerializer {

    fun warningSignsToJson(signs: List<WarningSign>): String {
        val array = JSONArray()
        signs.forEach { sign ->
            val obj = JSONObject().apply {
                put("title", sign.title)
                put("evidence", sign.evidence)
                put("explanation", sign.explanation)
            }
            array.put(obj)
        }
        return array.toString()
    }

    fun warningSignsFromJson(json: String): List<WarningSign> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(json)
            (0 until array.length()).mapNotNull { index ->
                val obj = array.optJSONObject(index) ?: return@mapNotNull null
                WarningSign(
                    title = obj.optString("title", "").trim(),
                    evidence = obj.optString("evidence", "").trim(),
                    explanation = obj.optString("explanation", "").trim()
                )
            }.filter { it.title.isNotEmpty() || it.explanation.isNotEmpty() }
        }.getOrDefault(emptyList())
    }

    fun credibleSourcesToJson(sources: List<CredibleSource>): String {
        val array = JSONArray()
        sources.forEach { source ->
            val obj = JSONObject().apply {
                put("name", source.name)
                put("description", source.description)
                put("url", source.url)
            }
            array.put(obj)
        }
        return array.toString()
    }

    fun credibleSourcesFromJson(json: String): List<CredibleSource> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(json)
            (0 until array.length()).mapNotNull { index ->
                val obj = array.optJSONObject(index) ?: return@mapNotNull null
                val name = obj.optString("name", "").trim()
                val description = obj.optString("description", "").trim()
                val url = sanitizeHttpUrl(obj.optString("url", ""))
                if (name.isEmpty()) null else CredibleSource(
                    name = name,
                    description = description.ifEmpty { "Verified web search source." },
                    url = url
                )
            }
        }.getOrDefault(emptyList())
    }

    fun stringListToJson(items: List<String>): String {
        val array = JSONArray()
        items.forEach { array.put(it) }
        return array.toString()
    }

    fun stringListFromJson(json: String): List<String> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(json)
            (0 until array.length()).mapNotNull { index ->
                array.optString(index, "").trim().takeIf { it.isNotEmpty() }
            }
        }.getOrDefault(emptyList())
    }

    fun sanitizeHttpUrl(rawUrl: String?): String {
        val trimmed = rawUrl?.trim().orEmpty()
        return if (trimmed.startsWith("https://", ignoreCase = true) ||
            trimmed.startsWith("http://", ignoreCase = true)
        ) {
            trimmed
        } else {
            ""
        }
    }

    fun parseAnalysisResponse(rawJson: String): ScanAnalysisResponse {
        val json = JSONObject(rawJson)
        val rawScore = json.optInt("redFlagScore", 0).coerceIn(0, 5)
        val parsedLevel = RiskLevel.fromString(json.optString("riskLevel", ""))
        val resolvedLevel = when {
            rawScore >= 4 -> RiskLevel.HIGH
            rawScore in 2..3 -> RiskLevel.MODERATE
            rawScore <= 1 && parsedLevel == RiskLevel.LOW -> RiskLevel.LOW
            else -> parsedLevel
        }
        val verdict = FactCheckVerdict.fromString(
            value = json.optString("verdict", ""),
            fallbackRiskLevel = resolvedLevel
        )
        val confidenceLevel = ConfidenceLevel.fromString(json.optString("confidenceLevel", ""))
        val confidenceNote = json.optString("confidenceNote", "").trim()
            .ifEmpty { confidenceLevel.defaultNote }

        val category = RiskCategory.fromLabel(json.optString("riskCategory", ""))

        val warningsArray = json.optJSONArray("warningSigns") ?: JSONArray()
        val warnings = (0 until warningsArray.length()).mapNotNull { i ->
            val item = warningsArray.optJSONObject(i) ?: return@mapNotNull null
            val title = item.optString("title", "").trim()
            val evidence = item.optString("evidence", "").trim()
            val explanation = item.optString("explanation", "").trim()
            if (title.isEmpty() && explanation.isEmpty()) null
            else WarningSign(
                title = title.ifEmpty { "Warning Sign" },
                evidence = evidence.ifEmpty { "Observed in scanned content" },
                explanation = explanation.ifEmpty { "Review this detail carefully against official sources." }
            )
        }

        val sourcesArray = json.optJSONArray("credibleSources") ?: JSONArray()
        val sources = (0 until sourcesArray.length()).mapNotNull { i ->
            val item = sourcesArray.optJSONObject(i) ?: return@mapNotNull null
            val name = item.optString("name", "").trim()
            val description = item.optString("description", "").trim()
            val url = sanitizeHttpUrl(item.optString("url", ""))
            if (name.isEmpty()) null
            else CredibleSource(
                name = name,
                description = description.ifEmpty { "Check this credible source to verify the claim." },
                url = url
            )
        }

        val keyEntities = parseStringArray(json.optJSONArray("keyEntities"))
        val supportingEvidence = parseStringArray(json.optJSONArray("supportingEvidence"))
        val contradictingEvidence = parseStringArray(json.optJSONArray("contradictingEvidence"))

        val checklist = parseStringArray(json.optJSONArray("beforeYouShare")).ifEmpty {
            listOf(
                "Verify this claim on official school, LGU, or agency channels.",
                "Do not send money or share personal credentials.",
                "Pause before forwarding to your family or class group chat."
            )
        }

        val summary = json.optString(
            "summary",
            verdict.defaultDescription
        ).trim().ifEmpty { verdict.defaultDescription }

        val explanation = json.optString("explanation", summary).trim().ifEmpty { summary }
        val extractedText = json.optString("extractedText", "").trim()
        val mainClaim = json.optString("mainClaim", "").trim()

        return ScanAnalysisResponse(
            title = json.optString("title", "Scanned Post Fact-Check").trim().ifEmpty { "Scanned Post Fact-Check" },
            verdict = verdict,
            confidenceLevel = confidenceLevel,
            confidenceNote = confidenceNote,
            mainClaim = mainClaim,
            keyEntities = keyEntities,
            explanation = explanation,
            extractedText = extractedText,
            summary = summary,
            supportingEvidence = supportingEvidence,
            contradictingEvidence = contradictingEvidence,
            redFlagScore = rawScore,
            riskLevel = resolvedLevel,
            riskCategory = category,
            warningSigns = warnings,
            credibleSources = sources,
            beforeYouShare = checklist,
            recommendedAction = json.optString(
                "recommendedAction",
                "Verify directly with official sources before acting or sharing."
            ).trim()
        )
    }

    private fun parseStringArray(array: JSONArray?): List<String> {
        if (array == null) return emptyList()
        return (0 until array.length()).mapNotNull { i ->
            array.optString(i, "").trim().takeIf { it.isNotEmpty() }
        }
    }
}
