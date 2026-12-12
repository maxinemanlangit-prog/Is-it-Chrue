package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.outlined.Person
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.model.AppStringsProvider
import com.example.ui.components.BrandShieldLogo
import com.example.ui.theme.AppBackground
import com.example.ui.theme.BlueDeep
import com.example.ui.theme.BluePastelBg
import com.example.ui.theme.BluePastelBorder
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.RiskHighRed
import com.example.ui.theme.RiskLowBg
import com.example.ui.theme.RiskLowGreen
import com.example.ui.theme.RiskModerateBg
import com.example.ui.theme.RiskModerateOrange
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SettingsScreen(
    selectedLanguage: AppLanguage,
    isAiConfigured: Boolean,
    geminiApiKey: String,
    savedHistoryCount: Int,
    profileDisplayName: String = "",
    profilePhotoUri: String = "",
    profileEmail: String = "",
    onSelectLanguage: (AppLanguage) -> Unit,
    onUpdateGeminiApiKey: (String) -> Unit,
    onUpdateProfileDisplayName: (String) -> Unit = {},
    onUpdateProfilePhotoUri: (String) -> Unit = {},
    onUpdateProfileEmail: (String) -> Unit = {},
    onClearProfile: () -> Unit = {},
    onClearHistory: () -> Unit,
    onOpenVerifyGuide: () -> Unit,
    onOpenAboutPrivacy: () -> Unit,
    onReplayOnboarding: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = remember(selectedLanguage) { AppStringsProvider.forLanguage(selectedLanguage) }
    var showClearDialog by remember { mutableStateOf(false) }
    var apiKeyDraft by remember(geminiApiKey) { mutableStateOf(geminiApiKey) }
    var showApiKey by remember { mutableStateOf(false) }
    var profileNameDraft by remember(profileDisplayName) { mutableStateOf(profileDisplayName) }
    var profileEmailDraft by remember(profileEmail) { mutableStateOf(profileEmail) }
    val profilePhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onUpdateProfilePhotoUri(uri.toString())
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text(strings.clearConfirmTitle) },
            text = { Text(strings.clearConfirmBody) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        onClearHistory()
                    },
                    modifier = Modifier.testTag("settings_confirm_clear_history")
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
                .verticalScroll(rememberScrollState())
        ) {
            // Matcha Row 2 Card 3 / Row 3 Card 4 centered circular emblem header
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp),
                color = BluePastelBg
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .clip(androidx.compose.foundation.shape.CircleShape)
                            .background(SurfaceWhite)
                            .border(BorderStroke(2.dp, BluePrimary.copy(alpha = 0.25f)), androidx.compose.foundation.shape.CircleShape)
                            .clickable {
                                profilePhotoPicker.launch(
                                    androidx.activity.result.PickVisualMediaRequest(androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (profilePhotoUri.isNotBlank()) {
                            coil.compose.AsyncImage(
                                model = profilePhotoUri,
                                contentDescription = "Profile photo",
                                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.Person,
                                contentDescription = "Default profile avatar",
                                tint = BluePrimary,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                    }
                    Text(
                        text = profileDisplayName.ifBlank { strings.settingsTitle },
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Text(
                        text = if (profileDisplayName.isBlank()) "Tap the photo to personalize your profile" else "Profile photo & name saved on this device",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(1.dp, BluePastelBorder)
                    ) {
                        Text(
                            text = "Is It Chrue? • Version 1.0",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = BlueDeep,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Profile Card (local-only)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.dp, BluePastelBorder),
                    shadowElevation = 2.dp
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Profile",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Text(
                            text = "Your profile photo and name are saved locally on this device.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(BluePastelBg)
                                    .border(BorderStroke(1.dp, BluePastelBorder), CircleShape)
                                    .clickable {
                                        profilePhotoPicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (profilePhotoUri.isNotBlank()) {
                                    coil.compose.AsyncImage(
                                        model = profilePhotoUri,
                                        contentDescription = "Profile photo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Outlined.Person,
                                        contentDescription = "Default profile avatar",
                                        tint = BluePrimary,
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(profileDisplayName.ifBlank { "Add your name" }, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold), color = TextPrimary)
                                Text(if (profilePhotoUri.isBlank()) "No profile photo selected" else "Profile photo saved", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                        OutlinedTextField(
                            value = profileNameDraft,
                            onValueChange = { profileNameDraft = it },
                            label = { Text("Display name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { onUpdateProfileDisplayName(profileNameDraft) },
                                modifier = Modifier.weight(1f)
                            ) { Text("Save Name") }
                            OutlinedButton(
                                onClick = {
                                    onClearProfile()
                                    profileNameDraft = ""
                                },
                                modifier = Modifier.weight(1f)
                            ) { Text("Clear Profile") }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = {
                                    profilePhotoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            ) { Text("Change Photo") }
                            OutlinedButton(
                                onClick = { onUpdateProfilePhotoUri("") },
                                modifier = Modifier.weight(1f)
                            ) { Text("Remove Photo") }
                        }
                    }
                }

                // Language Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.dp, BluePastelBorder),
                    shadowElevation = 2.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = strings.languageHeading,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AppLanguage.entries.forEach { language ->
                                val isSelected = selectedLanguage == language
                                Surface(
                                    onClick = { onSelectLanguage(language) },
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (isSelected) BluePrimary else BluePastelBg.copy(alpha = 0.6f),
                                    border = if (isSelected) null else BorderStroke(1.dp, BluePastelBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("language_option_${language.code}")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = language.displayName,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            color = if (isSelected) SurfaceWhite else BlueDeep
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = strings.languageHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }

                // AI Configuration Status Card (guideline-compliant Gemini API key handling)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_status_card"),
                    shape = RoundedCornerShape(24.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.dp, BluePastelBorder),
                    shadowElevation = 2.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = BluePrimary,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.AutoAwesome,
                                        contentDescription = null,
                                        tint = SurfaceWhite,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Gemini AI Configuration",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isAiConfigured) RiskLowBg else RiskModerateBg,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = if (isAiConfigured) Icons.Filled.CheckCircle else Icons.Outlined.WarningAmber,
                                    contentDescription = if (isAiConfigured) "Gemini AI configured" else "Gemini AI not configured",
                                    tint = if (isAiConfigured) RiskLowGreen else RiskModerateOrange,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = if (isAiConfigured) "Gemini API Ready" else "Gemini API Key Required",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = if (isAiConfigured) RiskLowGreen else RiskModerateOrange
                                    )
                                    Text(
                                        text = if (isAiConfigured)
                                            "Live Gemini fact-checking is enabled. Your key is stored securely on this device."
                                        else
                                            "Add your Gemini API key to enable live AI fact-checking. Get a free key at aistudio.google.com/apikey.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = apiKeyDraft,
                            onValueChange = { apiKeyDraft = it },
                            label = { Text("Gemini API Key") },
                            singleLine = true,
                            visualTransformation = if (showApiKey) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            trailingIcon = {
                                IconButton(onClick = { showApiKey = !showApiKey }) {
                                    Icon(
                                        imageVector = if (showApiKey) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        contentDescription = if (showApiKey) "Hide API key" else "Show API key"
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = { onUpdateGeminiApiKey(apiKeyDraft) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Save Key")
                            }
                            OutlinedButton(
                                onClick = {
                                    apiKeyDraft = ""
                                    onUpdateGeminiApiKey("")
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Clear Key")
                            }
                        }

                        Text(
                            text = "Security: Key is stored locally on-device (DataStore) and never hardcoded in source. For development, you may also set GEMINI_API_KEY in local.properties/.env (gitignored).",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }

                // Matcha-style solid-square-icon + crisp card rows
                SettingsNavigationRow(
                    icon = Icons.Outlined.VerifiedUser,
                    title = strings.verifyGuideCardTitle,
                    subtitle = strings.verifyGuideCardSubtitle,
                    onClick = onOpenVerifyGuide,
                    testTag = "settings_open_verify_guide"
                )

                SettingsNavigationRow(
                    icon = Icons.Outlined.Info,
                    title = strings.aboutPrivacyCardTitle,
                    subtitle = strings.aboutPrivacyCardSubtitle,
                    onClick = onOpenAboutPrivacy,
                    testTag = "settings_open_about_privacy"
                )

                SettingsNavigationRow(
                    icon = Icons.Outlined.PlayCircleOutline,
                    title = strings.replayWelcomeTitle,
                    subtitle = strings.replayWelcomeSubtitle,
                    onClick = onReplayOnboarding,
                    testTag = "settings_replay_onboarding"
                )

                // Clear History CTA
                OutlinedButton(
                    onClick = { showClearDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("settings_clear_history_button"),
                    shape = RoundedCornerShape(27.dp),
                    border = BorderStroke(1.5.dp, RiskHighRed),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = SurfaceWhite,
                        contentColor = RiskHighRed
                    )
                ) {
                    Text(
                        text = if (savedHistoryCount > 0) {
                            "${strings.clearHistory} ($savedHistoryCount)"
                        } else {
                            strings.clearHistory
                        },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                }

                Text(
                    text = strings.footerNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                Spacer(modifier = Modifier.height(92.dp))
            }
        }
    }
}

@Composable
private fun SettingsNavigationRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(16.dp),
            color = BluePrimary,
            modifier = Modifier.size(52.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = SurfaceWhite,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(20.dp),
            color = SurfaceWhite,
            border = BorderStroke(1.dp, BluePastelBorder),
            shadowElevation = 1.dp,
            modifier = Modifier
                .weight(1f)
                .testTag(testTag)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Open $title",
                    tint = BluePrimary
                )
            }
        }
    }
}
