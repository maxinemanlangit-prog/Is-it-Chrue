package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.model.AppLanguage
import com.example.model.AppStringsProvider
import com.example.model.HistoryFilter
import com.example.model.RiskLevel
import com.example.model.ScanResult
import com.example.ui.components.riskColorFor
import com.example.ui.components.verdictColorFor
import com.example.ui.components.verdictContainerColorFor
import com.example.ui.theme.AppBackground
import com.example.ui.theme.BlueDeep
import com.example.ui.theme.BluePastelBg
import com.example.ui.theme.BluePastelBorder
import com.example.ui.theme.BluePastelCard
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.RiskHighBg
import com.example.ui.theme.RiskHighRed
import com.example.ui.theme.RiskLowBg
import com.example.ui.theme.RiskLowGreen
import com.example.ui.theme.RiskModerateBg
import com.example.ui.theme.RiskModerateOrange
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.model.VerificationSourceType
import androidx.compose.material.icons.filled.Link
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    items: List<ScanResult>,
    allSavedItems: List<ScanResult>,
    selectedFilter: HistoryFilter,
    searchQuery: String,
    language: AppLanguage,
    onSelectFilter: (HistoryFilter) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onOpenResult: (ScanResult) -> Unit,
    onDeleteItem: (Long) -> Unit,
    onClearAllHistory: () -> Unit,
    onGoToScanner: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = remember(language) { AppStringsProvider.forLanguage(language) }
    var showClearDialog by remember { mutableStateOf(false) }
    val totalSavedCount = allSavedItems.size

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text(strings.clearConfirmTitle) },
            text = { Text(strings.clearConfirmBody) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        onClearAllHistory()
                    },
                    modifier = Modifier.testTag("confirm_clear_history_button")
                ) {
                    Text(
                        text = strings.clearAll,
                        color = RiskHighRed,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AppBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
        ) {
            // Soft pastel-blue curved top header band
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
                color = BluePastelBg
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.historyTitle,
                            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )

                        if (totalSavedCount > 0) {
                            TextButton(
                                onClick = { showClearDialog = true },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("history_clear_all_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteSweep,
                                    contentDescription = "Clear all history",
                                    tint = RiskHighRed,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = strings.clearAll,
                                    color = RiskHighRed,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }

                    if (totalSavedCount > 0) {
                        val highCount = allSavedItems.count { it.riskLevel == RiskLevel.HIGH }
                        val moderateCount = allSavedItems.count { it.riskLevel == RiskLevel.MODERATE }
                        val lowCount = allSavedItems.count { it.riskLevel == RiskLevel.LOW }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HistoryStatBadge(
                                count = highCount,
                                label = "High Risk",
                                textColor = RiskHighRed,
                                bgColor = RiskHighBg,
                                modifier = Modifier.weight(1f)
                            )
                            HistoryStatBadge(
                                count = moderateCount,
                                label = "Moderate",
                                textColor = RiskModerateOrange,
                                bgColor = RiskModerateBg,
                                modifier = Modifier.weight(1f)
                            )
                            HistoryStatBadge(
                                count = lowCount,
                                label = "Low Risk",
                                textColor = RiskLowGreen,
                                bgColor = RiskLowBg,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = onSearchQueryChange,
                            placeholder = {
                                Text(
                                    text = strings.historySearchPlaceholder,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextMuted
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = "Search saved scans",
                                    tint = BluePrimary
                                )
                            },
                            trailingIcon = if (searchQuery.isNotEmpty()) {
                                {
                                    IconButton(
                                        onClick = { onSearchQueryChange("") },
                                        modifier = Modifier.testTag("clear_history_search_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = "Clear search query"
                                        )
                                    }
                                }
                            } else null,
                            singleLine = true,
                            shape = RoundedCornerShape(24.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BlueDeep,
                                unfocusedBorderColor = BluePastelBorder,
                                focusedContainerColor = SurfaceWhite,
                                unfocusedContainerColor = SurfaceWhite
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("history_search_input")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Filter Chips Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HistoryFilter.entries.forEach { filter ->
                    val isSelected = selectedFilter == filter
                    Surface(
                        onClick = { onSelectFilter(filter) },
                        shape = RoundedCornerShape(999.dp),
                        color = if (isSelected) BluePrimary else SurfaceWhite,
                        border = if (isSelected) null else BorderStroke(1.2.dp, BluePastelBorder),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("history_filter_${filter.name.lowercase()}")
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = filter.label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (isSelected) SurfaceWhite else BlueDeep
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (items.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 28.dp, vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.testTag("history_empty_state")
                    ) {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = BluePastelBg,
                            modifier = Modifier.size(76.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.History,
                                    contentDescription = null,
                                    tint = BluePrimary,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        }
                        Text(
                            text = if (totalSavedCount == 0) {
                                strings.historyEmptyTitle
                            } else if (searchQuery.isNotBlank()) {
                                "No matches for \"$searchQuery\""
                            } else {
                                "No scans in \"${selectedFilter.label}\""
                            },
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (totalSavedCount == 0) {
                                strings.historyEmptyDesc
                            } else {
                                "Try clearing your search or selecting All to see saved results."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = {
                                if (totalSavedCount == 0) {
                                    onGoToScanner()
                                } else {
                                    onSearchQueryChange("")
                                    onSelectFilter(HistoryFilter.ALL)
                                }
                            },
                            shape = RoundedCornerShape(24.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BluePrimary,
                                contentColor = SurfaceWhite
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("history_empty_cta_button")
                        ) {
                            Text(
                                text = if (totalSavedCount == 0) {
                                    strings.historyEmptyCta
                                } else {
                                    "Show All Scans"
                                }
                            )
                        }
                        Spacer(modifier = Modifier.height(72.dp))
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 20.dp,
                        end = 20.dp,
                        top = 4.dp,
                        bottom = 104.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(items = items, key = { it.scanId }) { scan ->
                        HistoryScanCard(
                            scan = scan,
                            onClick = { onOpenResult(scan) },
                            onDelete = { onDeleteItem(scan.scanId) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryStatBadge(
    count: Int,
    label: String,
    textColor: Color,
    bgColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = bgColor
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = textColor
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = textColor,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun HistoryScanCard(
    scan: ScanResult,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val scoreColor = riskColorFor(scan.riskLevel)
    val formattedDate = remember(scan.scanDate) {
        SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(scan.scanDate))
    }

    // Matcha Row 2 Card 2 signature solid-tile + paired soft card layout
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("history_card_${scan.scanId}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(16.dp),
            color = BluePrimary,
            modifier = Modifier.size(60.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (!scan.imageUri.isNullOrBlank()) {
                    AsyncImage(
                        model = scan.imageUri,
                        contentDescription = "Saved scan screenshot thumbnail",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = if (scan.sourceType == VerificationSourceType.LINK) Icons.Filled.Link else Icons.Outlined.Description,
                        contentDescription = if (scan.sourceType == VerificationSourceType.LINK) "Link verification item" else "Text scan item",
                        tint = SurfaceWhite,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }

        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(20.dp),
            color = SurfaceWhite,
            border = BorderStroke(1.dp, BluePastelBorder),
            shadowElevation = 1.dp,
            modifier = Modifier.weight(1f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = scan.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = verdictContainerColorFor(scan.verdict)
                        ) {
                            Text(
                                text = scan.verdict.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = verdictColorFor(scan.verdict),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        if (scan.sourceType == VerificationSourceType.LINK) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = BluePastelBg
                            ) {
                                Text(
                                    text = "LINK",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = BluePrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = if (scan.sourceType == VerificationSourceType.LINK && scan.sourceUrl.isNotBlank()) {
                            "$formattedDate • ${scan.sourceUrl}"
                        } else {
                            "$formattedDate • ${scan.historyDisplayLabel()}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = "${scan.redFlagScore}/5",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = scoreColor
                )

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("delete_history_item_${scan.scanId}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "Delete saved scan",
                        tint = TextMuted
                    )
                }
            }
        }
    }
}



private fun com.example.model.ScanResult.historyDisplayLabel(): String {
    val haystack = (warningSigns.flatMap { listOf(it.title, it.evidence, it.explanation) } +
        listOf(summary, mainClaim, recommendedAction, explanation, title))
        .joinToString(" ")
        .lowercase()

    val hasOtpSignal = haystack.contains("otp") || haystack.contains("one-time password") || haystack.contains("password") || haystack.contains("pin code")
    val hasPaymentSignal = haystack.contains("send money") || haystack.contains("payment") || haystack.contains("gcash") ||
        haystack.contains("bank transfer") || haystack.contains("processing fee") || haystack.contains("advance payment") ||
        haystack.contains("wallet") || haystack.contains("remit")
    return when {
        hasOtpSignal -> "OTP / Password Request Warning"
        hasPaymentSignal || (riskCategory == com.example.model.RiskCategory.PAYMENT_SCAM_INDICATORS && (verdict == com.example.model.FactCheckVerdict.POTENTIALLY_FAKE || riskLevel == com.example.model.RiskLevel.HIGH)) ->
            "Advance Payment / Scam Warning"
        haystack.contains("giveaway") || haystack.contains("prize") || haystack.contains("winner") ->
            "Suspicious Giveaway"
        haystack.contains("job offer") || haystack.contains("hiring") || haystack.contains("recruit") ->
            "Suspicious Job Offer"
        verdict == com.example.model.FactCheckVerdict.MISLEADING ||
            riskCategory == com.example.model.RiskCategory.MISLEADING_OR_CLICKBAIT ->
            "Misleading Information"
        verdict == com.example.model.FactCheckVerdict.UNVERIFIED ||
            riskCategory == com.example.model.RiskCategory.OTHER_UNCLEAR && riskLevel != com.example.model.RiskLevel.HIGH ->
            "Unverified / Needs Verification"
        verdict == com.example.model.FactCheckVerdict.LIKELY_TRUE && riskLevel == com.example.model.RiskLevel.LOW ->
            "No Major Red Flags"
        riskCategory == com.example.model.RiskCategory.SUSPICIOUS_ANNOUNCEMENT ->
            "Suspicious Announcement"
        verdict == com.example.model.FactCheckVerdict.POTENTIALLY_FAKE ->
            "Possible Scam / Fake Content"
        else -> riskCategory.shortBadge
    }
}
