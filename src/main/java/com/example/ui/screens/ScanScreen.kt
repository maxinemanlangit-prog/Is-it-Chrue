package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.SampleMessagesProvider
import com.example.model.AppLanguage
import com.example.model.AppStringsProvider
import com.example.model.SampleMessage
import com.example.ui.theme.BlueDeep
import com.example.ui.theme.BluePastelBg
import com.example.ui.theme.BluePastelBorder
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.RiskHighBg
import com.example.ui.theme.RiskHighRed
import com.example.ui.theme.RiskModerateBg
import com.example.ui.theme.RiskModerateOrange
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.AnalysisUiState
import com.example.ui.viewmodel.ScanDraftState

@Composable
fun ScanScreen(
    draft: ScanDraftState,
    analysisState: AnalysisUiState,
    language: AppLanguage,
    onOpenCameraScanner: () -> Unit,
    onGalleryImageSelected: (Uri) -> Unit,
    onRemoveScannedImage: () -> Unit,
    onRevealTextInput: () -> Unit,
    onTextChanged: (String) -> Unit,
    onPasteFromClipboard: (String) -> Unit,
    onClearText: () -> Unit,
    onSampleSelected: (SampleMessage) -> Unit,
    onSampleScanImageSelected: (SampleMessage) -> Unit,
    onOpenVerifyGuide: () -> Unit,
    onAnalyzeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = remember(language) { AppStringsProvider.forLanguage(language) }
    val clipboardManager = LocalClipboardManager.current
    val isLoading = analysisState is AnalysisUiState.Loading
    val galleryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onGalleryImageSelected(uri)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BluePastelBg, Color(0xFFF8FBFF), BluePastelBg)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)) {
                Text(
                    text = "IS IT CHRUE?",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = BlueDeep,
                        letterSpacing = (-0.5).sp
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Scan a screenshot/photo or paste text. Is It Chrue? will fact-check it with evidence.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, BluePastelBorder),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = "Scan or Upload",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Text(
                        text = "Use Camera or Gallery, then review extracted text before starting fact-check.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = onOpenCameraScanner,
                            enabled = !isLoading,
                            modifier = Modifier.weight(1f).height(52.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
                        ) {
                            Icon(Icons.Filled.CameraAlt, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Take Photo")
                        }
                        OutlinedButton(
                            onClick = { galleryPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            enabled = !isLoading,
                            modifier = Modifier.weight(1f).height(52.dp),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, BluePastelBorder)
                        ) {
                            Icon(Icons.Filled.Image, contentDescription = null, tint = BluePrimary)
                            Spacer(Modifier.width(8.dp))
                            Text("Upload", color = BluePrimary)
                        }
                    }

                    if (draft.selectedImageUri != null) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            AsyncImage(
                                model = draft.selectedImageUri,
                                contentDescription = "Selected scan image",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 180.dp, max = 320.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(1.dp, BluePastelBorder, RoundedCornerShape(16.dp))
                            )
                            IconButton(
                                onClick = onRemoveScannedImage,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp)
                                    .background(Color.Black.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = "Remove image", tint = Color.White)
                            }
                        }
                    }

                    if (draft.isExtractingOcr) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = BluePrimary)
                            Text("Extracting text from image...", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }

                    if (!draft.ocrQualityWarning.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = RiskModerateBg,
                            border = BorderStroke(1.dp, RiskModerateOrange.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Outlined.Info, contentDescription = null, tint = RiskModerateOrange, modifier = Modifier.size(18.dp))
                                Text(draft.ocrQualityWarning ?: "", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                            }
                        }
                    }

                    if (draft.activeSampleTitle != null) {
                        Text(
                            text = "Sample: ${draft.activeSampleTitle}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = BluePrimary
                        )
                    }

                    if (!draft.isTextInputVisible) {
                        OutlinedButton(onClick = onRevealTextInput, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                            Icon(Icons.Outlined.TextFields, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Paste / Type Text")
                        }
                    } else {
                        OutlinedTextField(
                            value = draft.pastedText,
                            onValueChange = onTextChanged,
                            label = { Text("Message / claim text") },
                            placeholder = { Text("Paste or type the message, headline, or announcement here...", color = TextMuted) },
                            minLines = 5,
                            maxLines = 10,
                            modifier = Modifier.fillMaxWidth().testTag("scan_text_input"),
                            shape = RoundedCornerShape(16.dp),
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BluePrimary,
                                unfocusedBorderColor = BluePastelBorder,
                                focusedContainerColor = BluePastelBg,
                                unfocusedContainerColor = BluePastelBg
                            )
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = {
                                val clip = clipboardManager.getText()?.text.orEmpty()
                                if (clip.isNotBlank()) onPasteFromClipboard(clip)
                            }) {
                                Icon(Icons.Outlined.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Paste")
                            }
                            OutlinedButton(onClick = onClearText) {
                                Text("Clear")
                            }
                        }
                    }

                    if (draft.validationError != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = RiskHighBg,
                            modifier = Modifier.fillMaxWidth().testTag("scan_validation_error")
                        ) {
                            Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Outlined.ErrorOutline, contentDescription = null, tint = RiskHighRed, modifier = Modifier.size(18.dp))
                                Text(draft.validationError ?: "", style = MaterialTheme.typography.bodySmall, color = RiskHighRed)
                            }
                        }
                    }

                    Button(
                        onClick = onAnalyzeClick,
                        enabled = !isLoading,
                        modifier = Modifier.fillMaxWidth().height(56.dp).testTag("scan_analyze_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = Color.White)
                            Spacer(Modifier.width(10.dp))
                            Text("Analyzing...")
                        } else {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(strings.analyzeMessage, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }

            if (analysisState is AnalysisUiState.Error) {
                val uriHandler = LocalUriHandler.current
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = RiskHighBg,
                    border = BorderStroke(1.dp, RiskHighRed.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth().testTag("analysis_error_card")
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Outlined.ErrorOutline, contentDescription = "Analysis error", tint = RiskHighRed, modifier = Modifier.size(20.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                                Text(analysisState.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = RiskHighRed)
                                Text(analysisState.message, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                                Text(analysisState.action, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = TextSecondary)
                                if (analysisState.helpUrl != null) {
                                    TextButton(onClick = { uriHandler.openUri(analysisState.helpUrl) }, contentPadding = PaddingValues(0.dp)) {
                                        Text("View Google AI rate limits", color = BluePrimary)
                                    }
                                }
                            }
                        }
                        OutlinedButton(
                            onClick = onAnalyzeClick,
                            enabled = !isLoading,
                            modifier = Modifier.height(48.dp).testTag("retry_analysis_button"),
                            shape = RoundedCornerShape(24.dp),
                            border = BorderStroke(1.2.dp, RiskHighRed),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = RiskHighRed)
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.retryAnalysis)
                        }
                    }
                }
            }
            OutlinedButton(onClick = onOpenVerifyGuide, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                Text("Open Verify Guide")
            }

            Text(strings.sampleMessagesHeading, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
            val sampleRows = remember { SampleMessagesProvider.samples.chunked(2) }
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                sampleRows.forEachIndexed { rowIdx, rowItems ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        rowItems.forEachIndexed { colIdx, sample ->
                            SampleMessageCard(
                                sample = sample,
                                loadTextLabel = strings.sampleTextAction,
                                testImageLabel = strings.sampleImageAction,
                                accentBg = when ((rowIdx * 2 + colIdx) % 4) { 0 -> Color(0xFFEAF1FF); 1 -> Color(0xFFFFF5D9); 2 -> Color(0xFFFFF0F0); else -> Color(0xFFEFF8F1) },
                                onLoadText = { onSampleSelected(sample) },
                                onLoadScanImage = { onSampleScanImageSelected(sample) },
                                modifier = Modifier.weight(1f).testTag("sample_card_${sample.id}")
                            )
                        }
                        if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }

            Text(
                text = "Demo samples: tap Load Text or Test Image, then run Analyze. Results come from the real fact-check pipeline.",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
fun FullScreenImageDialog(
    imageModel: Any?,
    onDismiss: () -> Unit
) {
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.Black,
            modifier = Modifier.fillMaxWidth().padding(8.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                AsyncImage(
                    model = imageModel,
                    contentDescription = "Full image preview",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 240.dp, max = 520.dp)
                        .clip(RoundedCornerShape(16.dp))
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.TopEnd).padding(4.dp)
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White)
                }
            }
        }
    }
}

@Composable
private fun SampleMessageCard(
    sample: SampleMessage,
    loadTextLabel: String,
    testImageLabel: String,
    accentBg: Color,
    onLoadText: () -> Unit,
    onLoadScanImage: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, BluePastelBorder),
        shadowElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentBg)
                    .padding(10.dp)
            ) {
                Text(sample.previewLine, style = MaterialTheme.typography.bodySmall, color = TextPrimary, maxLines = 3, overflow = TextOverflow.Ellipsis)
            }
            Text(sample.title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = TextPrimary, maxLines = 2)
            Text(sample.tag, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(onClick = onLoadText, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)) {
                    Text(loadTextLabel, fontSize = 11.sp, maxLines = 1)
                }
                OutlinedButton(onClick = onLoadScanImage, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)) {
                    Text(testImageLabel, fontSize = 11.sp, maxLines = 1)
                }
            }
        }
    }
}
