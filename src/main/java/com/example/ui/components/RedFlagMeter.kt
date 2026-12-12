package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.GppBad
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.ConfidenceLevel
import com.example.model.FactCheckVerdict
import com.example.model.RiskCategory
import com.example.model.RiskLevel
import com.example.ui.theme.BluePastelBg
import com.example.ui.theme.BluePastelBorder
import com.example.ui.theme.BluePastelCard
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NavySecondary
import com.example.ui.theme.RiskHighBg
import com.example.ui.theme.RiskHighRed
import com.example.ui.theme.RiskLowBg
import com.example.ui.theme.RiskLowGreen
import com.example.ui.theme.RiskModerateBg
import com.example.ui.theme.RiskModerateOrange
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

fun riskColorFor(level: RiskLevel): Color = when (level) {
    RiskLevel.HIGH -> RiskHighRed
    RiskLevel.MODERATE -> RiskModerateOrange
    RiskLevel.LOW -> RiskLowGreen
}

fun riskContainerColorFor(level: RiskLevel): Color = when (level) {
    RiskLevel.HIGH -> RiskHighBg
    RiskLevel.MODERATE -> RiskModerateBg
    RiskLevel.LOW -> RiskLowBg
}

fun verdictColorFor(verdict: FactCheckVerdict): Color = when (verdict) {
    FactCheckVerdict.LIKELY_TRUE -> RiskLowGreen
    FactCheckVerdict.POTENTIALLY_FAKE -> RiskHighRed
    FactCheckVerdict.MISLEADING -> RiskModerateOrange
    FactCheckVerdict.UNVERIFIED -> NavySecondary
}

fun verdictContainerColorFor(verdict: FactCheckVerdict): Color = when (verdict) {
    FactCheckVerdict.LIKELY_TRUE -> RiskLowBg
    FactCheckVerdict.POTENTIALLY_FAKE -> RiskHighBg
    FactCheckVerdict.MISLEADING -> RiskModerateBg
    FactCheckVerdict.UNVERIFIED -> BluePastelBg
}

fun verdictIconFor(verdict: FactCheckVerdict): ImageVector = when (verdict) {
    FactCheckVerdict.LIKELY_TRUE -> Icons.Filled.Verified
    FactCheckVerdict.POTENTIALLY_FAKE -> Icons.Filled.GppBad
    FactCheckVerdict.MISLEADING -> Icons.Filled.WarningAmber
    FactCheckVerdict.UNVERIFIED -> Icons.Filled.HelpOutline
}

fun confidenceColorFor(level: ConfidenceLevel): Color = when (level) {
    ConfidenceLevel.HIGH -> RiskLowGreen
    ConfidenceLevel.MEDIUM -> NavySecondary
    ConfidenceLevel.LOW -> RiskModerateOrange
}

fun confidenceContainerFor(level: ConfidenceLevel): Color = when (level) {
    ConfidenceLevel.HIGH -> RiskLowBg
    ConfidenceLevel.MEDIUM -> BluePastelBg
    ConfidenceLevel.LOW -> RiskModerateBg
}

@Composable
fun RedFlagMeterCard(
    verdict: FactCheckVerdict,
    confidenceLevel: ConfidenceLevel,
    confidenceNote: String,
    confidenceHeading: String,
    usedLiveWebSearch: Boolean,
    liveWebSearchBadge: String,
    score: Int,
    riskLevel: RiskLevel,
    riskCategory: RiskCategory,
    scoreExplanation: String,
    modifier: Modifier = Modifier
) {
    val clampedScore = score.coerceIn(0, 5)
    val verdictColor = verdictColorFor(verdict)
    val verdictBg = verdictContainerColorFor(verdict)
    val riskAccent = riskColorFor(riskLevel)
    val confidenceAccent = confidenceColorFor(confidenceLevel)
    val confidenceBg = confidenceContainerFor(confidenceLevel)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("fact_check_verdict_card"),
        shape = RoundedCornerShape(26.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, BluePastelBorder),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Centered circular hero verdict emblem in soft navy-mist halo (Matcha layout)
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(BluePastelBg),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(78.dp)
                        .clip(CircleShape)
                        .background(verdictBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = verdictIconFor(verdict),
                        contentDescription = "Fact-check verdict: ${verdict.label}",
                        tint = verdictColor,
                        modifier = Modifier.size(42.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Primary Fact-Check Verdict Pill
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = verdictColor,
                modifier = Modifier.testTag("verdict_badge_${verdict.name.lowercase()}")
            ) {
                Text(
                    text = verdict.label,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = SurfaceWhite,
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 7.dp)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = verdict.defaultDescription,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Category, Red Flag Score, and Live Web Search badges
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = NavyPrimary
                ) {
                    Text(
                        text = riskCategory.shortBadge,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = SurfaceWhite,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = riskContainerColorFor(riskLevel)
                ) {
                    Text(
                        text = "Red Flags: $clampedScore/5",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = riskAccent,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }

            if (usedLiveWebSearch) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = BluePastelBg,
                    border = BorderStroke(1.dp, BluePastelBorder),
                    modifier = Modifier.testTag("live_web_search_badge")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Public,
                            contentDescription = null,
                            tint = NavyPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = liveWebSearchBadge,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = NavyPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Matcha signature 5-circular Red Flag indicator row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics {
                        contentDescription = "Verdict ${verdict.label}, Red Flag Meter $clampedScore out of 5"
                    },
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (segment in 1..5) {
                    val active = segment <= clampedScore
                    Surface(
                        shape = CircleShape,
                        color = if (active) riskAccent else BluePastelBg,
                        border = if (active) null else BorderStroke(1.dp, BluePastelBorder),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (active) Icons.Filled.Flag else Icons.Outlined.Flag,
                                contentDescription = null,
                                tint = if (active) SurfaceWhite else NavyPrimary.copy(alpha = 0.45f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (segment in 1..5) {
                    val active = segment <= clampedScore
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(7.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (active) riskAccent else BluePastelCard)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = scoreExplanation,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(14.dp))

            // AI Confidence Estimate Box — explicitly framed as an estimate, not proof
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_confidence_card"),
                shape = RoundedCornerShape(18.dp),
                color = BluePastelBg,
                border = BorderStroke(1.dp, BluePastelBorder)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = "AI confidence estimate info",
                                tint = NavyPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = confidenceHeading,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = NavyPrimary
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = confidenceBg
                        ) {
                            Text(
                                text = confidenceLevel.badgeText,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = confidenceAccent,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Text(
                        text = confidenceNote.ifBlank { confidenceLevel.defaultNote },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}
