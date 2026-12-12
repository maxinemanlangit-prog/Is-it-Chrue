package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.BrandShieldLogo
import com.example.ui.theme.AppBackground
import com.example.ui.theme.BlueDeep
import com.example.ui.theme.BluePastelBg
import com.example.ui.theme.BluePastelBorder
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NavySecondary
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AboutPrivacyScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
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
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        onClick = onBack,
                        shape = CircleShape,
                        color = SurfaceWhite,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("about_privacy_back_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = BlueDeep
                            )
                        }
                    }
                    Text(
                        text = "Privacy & About",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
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
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(NavySecondary, NavyPrimary)
                            )
                        )
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = SurfaceWhite,
                            modifier = Modifier.size(72.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                BrandShieldLogo(size = 54.dp)
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Is It Chrue?",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = SurfaceWhite
                            )
                            Text(
                                text = "Version 1.0 • Native Android App",
                                style = MaterialTheme.typography.labelMedium,
                                color = SurfaceWhite.copy(alpha = 0.9f)
                            )
                            Text(
                                text = "ITMSD 1 Final Project • DOrSU, AY 2026–2027",
                                style = MaterialTheme.typography.bodySmall,
                                color = SurfaceWhite.copy(alpha = 0.84f)
                            )
                        }
                    }
                }

                DetailInfoCard(
                    icon = Icons.Outlined.AutoAwesome,
                    title = "How OCR & Live AI Fact-Checking Works",
                    body = "Is It Chrue? connects camera scanning, on-device OCR, and live web-grounded AI fact-checking into one workflow:\n\n" +
                        "• Camera Scan & On-Device OCR (ML Kit): Capture a social media post, news image, or announcement and automatically extract readable text for your review before checking.\n" +
                        "• Live Web Search & Evidence Analysis (Gemini + Google Search): Extracts the main claim, names, dates, and organizations, searches credible news, official government portals, and fact-checking sites, and compares supporting vs. contradicting evidence."
                )

                DetailInfoCard(
                    icon = Icons.Outlined.Info,
                    title = "AI Confidence Estimates & Honesty Principle",
                    body = "Verdicts (LIKELY TRUE, POTENTIALLY FAKE, MISLEADING, UNVERIFIED) and AI confidence levels are evidence-based estimates — not definitive proof. Grammar mistakes alone are never used to label a post fake, and if no reliable web sources are found, the app reports the claim as unverified rather than inventing sources."
                )

                DetailInfoCard(
                    icon = Icons.Outlined.Lock,
                    title = "Data Privacy & Camera Safety",
                    body = "Before scanning any post with your camera or pasting text, keep personal student IDs, phone numbers, addresses, and bank/e-wallet details out of frame. Captured images are sent securely to Gemini only when you confirm and analyze a scan."
                )

                DetailInfoCard(
                    icon = Icons.Outlined.Storage,
                    title = "Local On-Device Persistence",
                    body = "Your saved scan history is stored locally on your device using Room SQLite, and your preferred language (English, Tagalog, or Bisaya) is stored locally with Jetpack DataStore Preferences. You can delete individual scans or clear all history anytime."
                )

                DetailInfoCard(
                    icon = Icons.Outlined.Security,
                    title = "API Key Security Architecture",
                    body = "No Gemini API key is hardcoded in source code, GitHub repositories, or the compiled APK. All requests are authenticated securely through Firebase AI Logic and Firebase App Check attestation."
                )

                Text(
                    text = "Built to help students, parents, and community members in Davao Oriental and across the Philippines pause and think before sharing.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun DetailInfoCard(
    icon: ImageVector,
    title: String,
    body: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = BluePrimary,
            modifier = Modifier.size(48.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = SurfaceWhite,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Surface(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(22.dp),
            color = SurfaceWhite,
            border = BorderStroke(1.dp, BluePastelBorder),
            shadowElevation = 1.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}
