package com.example.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.ConfidenceLevel
import com.example.model.FactCheckVerdict

@Entity(tableName = "scan_history")
data class ScanHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val scanId: Long = 0L,
    val title: String,
    val originalText: String,
    val imageUri: String?,
    val sourceType: String = "SCAN",
    val sourceUrl: String = "",
    val sourceDisplayName: String = "",
    val verdict: String = FactCheckVerdict.UNVERIFIED.name,
    val confidenceLevel: String = ConfidenceLevel.MEDIUM.name,
    val confidenceNote: String = "",
    val mainClaim: String = "",
    val keyEntitiesJson: String = "[]",
    val explanation: String = "",
    val summary: String,
    val supportingEvidenceJson: String = "[]",
    val contradictingEvidenceJson: String = "[]",
    val redFlagScore: Int,
    val riskLevel: String,
    val riskCategory: String,
    val warningSignsJson: String,
    val credibleSourcesJson: String = "[]",
    val webSearchQueriesJson: String = "[]",
    val usedLiveWebSearch: Boolean = false,
    val beforeYouShareJson: String,
    val recommendedAction: String,
    val scanDate: Long
)
