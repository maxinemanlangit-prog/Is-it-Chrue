package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.model.AppLanguage
import com.example.model.AppStringsProvider
import com.example.model.CredibleSource
import com.example.model.ScanResult
import com.example.model.WarningSign
import com.example.ui.components.RedFlagMeterCard
import com.example.ui.components.riskColorFor
import com.example.ui.components.riskContainerColorFor
import com.example.ui.theme.AppBackground
import com.example.ui.theme.BlueDeep
import com.example.ui.theme.BluePastelBg
import com.example.ui.theme.BluePastelBorder
import com.example.ui.theme.BluePastelCard
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NavySecondary
import com.example.ui.theme.RiskHighBg
import com.example.ui.theme.RiskHighRed
import com.example.ui.theme.RiskLowBg
import com.example.ui.theme.RiskLowGreen
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.model.VerificationSourceType
import androidx.compose.material.icons.filled.Link

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ResultScreen(
    result: ScanResult?,
    language: AppLanguage,
    checkedChecklistIndices: Set<Int>,
    onToggleChecklistItem: (Int) -> Unit,
    onBack: () -> Unit,
    onSaveResult: () -> Unit,
    onOpenVerifyGuide: () -> Unit,
    onScanAnother: () -> Unit,
    onCopyWarning: () -> Unit,
    buildShareText: (ScanResult) -> String,
    isSavingResult: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val strings = remember(language) { AppStringsProvider.forLanguage(language) }
    var showFullImagePreview by remember { mutableStateOf(false) }

    if (result == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(AppBackground)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "No analysis result selected.",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(onClick = onBack) {
                    Text("Go Back")
                }
            }
        }
        return
    }

    if (showFullImagePreview && !result.imageUri.isNullOrBlank()) {
        FullScreenImageDialog(
            imageModel = result.imageUri,
            onDismiss = { showFullImagePreview = false }
        )
    }

    val riskAccent = riskColorFor(result.riskLevel)
    val checkedAtText = remember(result.scanDate) {
        SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.getDefault()).format(Date(result.scanDate))
    }
    val checkedAtLabel = if (result.sourceType == VerificationSourceType.LINK) "Verified" else "Checked"

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = AppBackground,
        topBar = {
            Surface(
                color = BluePastelBg,
                shape = RoundedCornerShape(bottomStart = 26.dp, bottomEnd = 26.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        onClick = onBack,
                        shape = CircleShape,
                        color = SurfaceWhite,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("result_back_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back to previous screen",
                                tint = BlueDeep
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.resultTitle,
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Text(
                            text = result.title,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$checkedAtLabel on $checkedAtText",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(buildShareText(result)))
                            onCopyWarning()
                        },
                        shape = CircleShape,
                        color = SurfaceWhite,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("copy_warning_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.ContentCopy,
                                contentDescription = strings.copyWarning,
                                tint = BlueDeep,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                color = SurfaceWhite,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = {
                            val shareText = buildShareText(result)
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "Is It Chrue? Fact-Check: ${result.title}")
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(
                                Intent.createChooser(sendIntent, "Warn your group chat via")
                            )
                        },
                        modifier = Modifier
                            .weight(1.35f)
                            .height(54.dp)
                            .testTag("warn_my_gc_button"),
                        shape = RoundedCornerShape(27.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BluePrimary,
                            contentColor = SurfaceWhite
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.warnMyGc,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    OutlinedButton(
                        onClick = onSaveResult,
                        enabled = !isSavingResult,
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag("save_result_button"),
                        shape = RoundedCornerShape(27.dp),
                        border = BorderStroke(
                            width = 1.5.dp,
                            color = if (result.isSaved) RiskLowGreen else BluePrimary
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (result.isSaved) RiskLowBg.copy(alpha = 0.45f) else BluePastelBg.copy(alpha = 0.4f),
                            contentColor = if (result.isSaved) RiskLowGreen else BlueDeep
                        )
                    ) {
                        if (isSavingResult) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = BlueDeep
                            )
                        } else {
                            Icon(
                                imageVector = if (result.isSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (result.isSaved) strings.saved else strings.saveResult,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Scanned Image Preview
                if (!result.imageUri.isNullOrBlank()) {
                    SectionHeading(text = strings.scannedImagePreviewHeading)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showFullImagePreview = true }
                            .testTag("result_scanned_image_preview"),
                        shape = RoundedCornerShape(22.dp),
                        color = BluePastelCard,
                        border = BorderStroke(1.dp, BluePastelBorder)
                    ) {
                        Box {
                            AsyncImage(
                                model = result.imageUri,
                                contentDescription = "Scanned image preview. Tap to view full screen.",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(185.dp)
                                    .clip(RoundedCornerShape(22.dp))
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = BlueDeep.copy(alpha = 0.85f),
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ZoomIn,
                                        contentDescription = null,
                                        tint = SurfaceWhite,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Inspect",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SurfaceWhite
                                    )
                                }
                            }
                        }
                    }
                }

                if (result.sourceType == VerificationSourceType.LINK && result.sourceUrl.isNotBlank()) {
                    SectionHeading(text = "Submitted Link")
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = BluePastelBg,
                        border = BorderStroke(1.dp, BluePastelBorder)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Link,
                                    contentDescription = null,
                                    tint = BluePrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = result.sourceDisplayName.ifBlank { "Webpage link" },
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = result.sourceUrl,
                                style = MaterialTheme.typography.bodySmall,
                                color = BluePrimary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Link verification uses the available webpage content as untrusted material. Results are based only on the submitted content and do not prove a site or claim is safe or true.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }

                // 2. Extracted Text (OCR / Submitted)
                if (result.originalText.isNotBlank()) {
                    SectionHeading(text = if (result.sourceType == VerificationSourceType.LINK) "Submitted Webpage Content" else strings.extractedTextHeading)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("result_extracted_text_card"),
                        shape = RoundedCornerShape(20.dp),
                        color = BluePastelBg,
                        border = BorderStroke(1.dp, BluePastelBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = NavyPrimary,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.Description,
                                        contentDescription = null,
                                        tint = SurfaceWhite,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Text(
                                text = "\"${result.originalText}\"",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // 3. Fact-Checking Status + AI Confidence Estimate + Red Flag Meter
                SectionHeading(text = strings.factCheckStatusHeading)
                RedFlagMeterCard(
                    verdict = result.verdict,
                    confidenceLevel = result.confidenceLevel,
                    confidenceNote = sanitizeAnalysisText(result.confidenceNote),
                    confidenceHeading = strings.aiConfidenceHeading,
                    usedLiveWebSearch = result.usedLiveWebSearch,
                    liveWebSearchBadge = strings.liveWebSearchBadge,
                    score = result.redFlagScore,
                    riskLevel = result.riskLevel,
                    riskCategory = result.riskCategory,
                    scoreExplanation = strings.resultScoreExplanation
                )
                if (!result.usedLiveWebSearch) {
                    Text(
                        text = "This result is based on the submitted content and AI analysis. Live web-search confirmation was not available or not confirmed for this check.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }

                // 4. AI Analysis (Main Claim, Key Entities, Short Explanation)
                SectionHeading(text = strings.aiAnalysisHeading)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("result_ai_analysis_card"),
                    shape = RoundedCornerShape(22.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.dp, BluePastelBorder),
                    shadowElevation = 1.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (result.mainClaim.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = BluePastelBg
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.FactCheck,
                                            contentDescription = null,
                                            tint = NavyPrimary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = strings.mainClaimLabel,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = NavyPrimary
                                        )
                                    }
                                    Text(
                                        text = result.mainClaim,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = TextPrimary
                                    )
                                }
                            }
                        }

                        if (result.keyEntities.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = strings.keyDetailsLabel,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = TextSecondary
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    result.keyEntities.forEach { entity ->
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = BluePastelBg,
                                            border = BorderStroke(1.dp, BluePastelBorder)
                                        ) {
                                            Text(
                                                text = entity,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                                color = NavyPrimary,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = strings.verdictExplanationHeading,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = NavyPrimary
                            )
                            Text(
                                text = sanitizeAnalysisText(result.explanation.ifBlank { result.summary }.ifBlank { result.verdict.defaultDescription }),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )
                        }
                    }
                }

                // 5. Supporting & Contradicting Evidence
                SectionHeading(text = strings.supportingEvidenceHeading)
                EvidenceListCard(
                    items = result.supportingEvidence,
                    emptyText = strings.noSupportingEvidence,
                    accentColor = RiskLowGreen,
                    containerTint = RiskLowBg.copy(alpha = 0.55f),
                    isSupporting = true,
                    modifier = Modifier.testTag("supporting_evidence_card")
                )

                if (result.contradictingEvidence.isNotEmpty()) {
                    SectionHeading(text = strings.contradictingEvidenceHeading)
                    EvidenceListCard(
                        items = result.contradictingEvidence,
                        emptyText = strings.noContradictingEvidence,
                        accentColor = RiskHighRed,
                        containerTint = RiskHighBg.copy(alpha = 0.55f),
                        isSupporting = false,
                        modifier = Modifier.testTag("contradicting_evidence_card")
                    )
                }

                // 6. Verified Sources (strictly from real Google Search grounding metadata)
                SectionHeading(
                    text = strings.credibleSourcesHeading,
                    modifier = Modifier.testTag("credible_sources_heading")
                )

                if (result.credibleSources.isEmpty()) {
                    Surface(
                        onClick = onOpenVerifyGuide,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("credible_sources_empty_card"),
                        shape = RoundedCornerShape(20.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(1.dp, BluePastelBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = BluePastelBg,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.VerifiedUser,
                                        contentDescription = null,
                                        tint = NavyPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Text(
                                text = strings.credibleSourcesEmpty,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                } else {
                    result.credibleSources.forEachIndexed { index, source ->
                        CredibleSourceCard(
                            source = source,
                            onClick = {
                                val rawUrl = source.url.trim()
                                val safeUrl = if (rawUrl.startsWith("https://") || rawUrl.startsWith("http://")) {
                                    rawUrl
                                } else ""
                                if (safeUrl.isNotEmpty()) {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)))
                                    }.onFailure {
                                        onOpenVerifyGuide()
                                    }
                                } else {
                                    onOpenVerifyGuide()
                                }
                            },
                            modifier = Modifier.testTag("credible_source_card_$index")
                        )
                    }
                }

                // 7. Important Red Flags Found
                SectionHeading(text = strings.observedWarningSigns)

                if (result.warningSigns.isEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(1.dp, BluePastelBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = RiskLowGreen
                            )
                            Text(
                                text = strings.noMajorWarnings,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                } else {
                    result.warningSigns.forEach { sign ->
                        WarningSignCard(
                            sign = sign,
                            evidenceLabel = strings.evidenceLabel,
                            accentColor = riskAccent,
                            evidenceBg = riskContainerColorFor(result.riskLevel)
                        )
                    }
                }

                // AI Transparency Disclaimer Card
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("result_disclaimer_card"),
                    shape = RoundedCornerShape(18.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.dp, BluePastelBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = BluePastelBg,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Info,
                                    contentDescription = "AI fact-check limitation disclaimer",
                                    tint = BlueDeep,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Text(
                            text = strings.resultDisclaimer,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = TextPrimary
                        )
                    }
                }

                // Interactive Before You Share Checklist Card (Matcha pastel card)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = BluePastelBg,
                    border = BorderStroke(1.dp, BluePastelBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = BluePrimary,
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Outlined.Shield,
                                            contentDescription = null,
                                            tint = SurfaceWhite,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = strings.beforeYouShare,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                            }

                            val checkedCount = checkedChecklistIndices.count { it in result.beforeYouShare.indices }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (checkedCount == result.beforeYouShare.size && result.beforeYouShare.isNotEmpty()) {
                                    RiskLowBg
                                } else {
                                    SurfaceWhite
                                }
                            ) {
                                Text(
                                    text = "$checkedCount/${result.beforeYouShare.size}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (checkedCount == result.beforeYouShare.size && result.beforeYouShare.isNotEmpty()) {
                                        RiskLowGreen
                                    } else {
                                        BlueDeep
                                    },
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        result.beforeYouShare.forEachIndexed { idx, step ->
                            val isChecked = idx in checkedChecklistIndices
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = SurfaceWhite,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onToggleChecklistItem(idx) }
                                    .testTag("checklist_item_$idx")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isChecked) Icons.Filled.CheckBox else Icons.Filled.CheckBoxOutlineBlank,
                                        contentDescription = if (isChecked) "Checked verification step" else "Unchecked verification step",
                                        tint = if (isChecked) RiskLowGreen else BluePrimary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Text(
                                        text = step,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            textDecoration = if (isChecked) TextDecoration.LineThrough else TextDecoration.None
                                        ),
                                        color = if (isChecked) TextMuted else TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }

                // Recommended Action Banner in deep navy gradient
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(NavySecondary, NavyPrimary)
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = strings.recommendedAction,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = SurfaceWhite.copy(alpha = 0.85f)
                        )
                        Text(
                            text = result.recommendedAction,
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                            color = SurfaceWhite
                        )
                    }
                }

                // Prominent Scan Another Post button + Official Sources directory button
                Button(
                    onClick = onScanAnother,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("result_scan_another_button"),
                    shape = RoundedCornerShape(27.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NavyPrimary,
                        contentColor = SurfaceWhite
                    )
                ) {
                    Icon(
                        imageVector = Icons.Filled.PhotoCamera,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.scanAnother,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                OutlinedButton(
                    onClick = onOpenVerifyGuide,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("result_verify_sources_button"),
                    shape = RoundedCornerShape(25.dp),
                    border = BorderStroke(1.2.dp, BluePrimary),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = SurfaceWhite,
                        contentColor = BlueDeep
                    )
                ) {
                    Icon(
                        imageVector = Icons.Outlined.VerifiedUser,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.verifyOfficialSources,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun SectionHeading(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = TextPrimary,
        modifier = modifier
    )
}

@Composable
private fun EvidenceListCard(
    items: List<String>,
    emptyText: String,
    accentColor: Color,
    containerTint: Color,
    isSupporting: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, BluePastelBorder),
        shadowElevation = 1.dp
    ) {
        if (items.isEmpty()) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = emptyText,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items.forEach { evidenceItem ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = containerTint
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (isSupporting) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(18.dp)
                            )
                            Text(
                                text = evidenceItem,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = TextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CredibleSourceCard(
    source: CredibleSource,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(16.dp),
            color = NavyPrimary,
            modifier = Modifier.size(50.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.Public,
                    contentDescription = null,
                    tint = SurfaceWhite,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Surface(
            onClick = onClick,
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(20.dp),
            color = SurfaceWhite,
            border = BorderStroke(1.dp, BluePastelBorder),
            shadowElevation = 1.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = source.name,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = NavyPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = source.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    if (source.url.isNotBlank()) {
                        Text(
                            text = source.url,
                            style = MaterialTheme.typography.labelSmall,
                            color = NavySecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                    contentDescription = "Open verified source ${source.name}",
                    tint = NavyPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun WarningSignCard(
    sign: WarningSign,
    evidenceLabel: String,
    accentColor: Color,
    evidenceBg: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = accentColor,
            modifier = Modifier.size(52.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Outlined.WarningAmber,
                    contentDescription = null,
                    tint = SurfaceWhite,
                    modifier = Modifier.size(26.dp)
                )
            }
        }

        Surface(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(20.dp),
            color = SurfaceWhite,
            border = BorderStroke(1.dp, BluePastelBorder),
            shadowElevation = 1.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = sign.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = accentColor
                )

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = evidenceBg
                ) {
                    Text(
                        text = "$evidenceLabel \"${sign.evidence}\"",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Medium
                        ),
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }

                Text(
                    text = sign.explanation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }
    }
}

private fun sanitizeAnalysisText(text: String): String {
    if (text.isBlank()) return text
    return text
        .replace(Regex("(?i)live\\s+google\\s+search\\s+unavailable\\.?"), "Live web-search confirmation was not available")
        .replace(Regex("(?i)google\\s+search\\s+unavailable\\.?"), "Live web-search confirmation was not available")
        .trim()
}
