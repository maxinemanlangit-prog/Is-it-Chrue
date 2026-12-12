package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.GppGood
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Thunderstorm
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.model.AppStringsProvider
import com.example.ui.theme.AppBackground
import com.example.ui.theme.BlueDeep
import com.example.ui.theme.BluePastelBg
import com.example.ui.theme.BluePastelBorder
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NavySecondary
import com.example.ui.theme.RiskHighBg
import com.example.ui.theme.RiskHighRed
import com.example.ui.theme.RiskModerateBg
import com.example.ui.theme.RiskModerateOrange
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private data class OfficialSource(
    val id: String,
    val name: String,
    val category: String,
    val description: String,
    val url: String,
    val icon: ImageVector
)

private data class RedFlagGuideItem(
    val id: String,
    val title: String,
    val examplePhrase: String,
    val whatToDo: String
)

private val officialSources = listOf(
    OfficialSource(
        id = "dorsu",
        name = "Davao Oriental State University (DOrSU)",
        category = "University & Scholarships",
        description = "Confirm campus announcements, class advisories, enrollment updates, and legitimate scholarship programs.",
        url = "https://dorsu.edu.ph",
        icon = Icons.Outlined.School
    ),
    OfficialSource(
        id = "pagasa",
        name = "DOST-PAGASA Weather Advisories",
        category = "Typhoon & Weather",
        description = "Check real-time Tropical Cyclone Wind Signals, rainfall warnings, and official storm bulletins.",
        url = "https://bagong.pagasa.dost.gov.ph",
        icon = Icons.Outlined.Thunderstorm
    ),
    OfficialSource(
        id = "ndrrmc",
        name = "NDRRMC & Official Disaster Advisories",
        category = "Disaster Response",
        description = "Verify nationwide and regional emergency declarations, evacuation alerts, and official advisories.",
        url = "https://ndrrmc.gov.ph",
        icon = Icons.Outlined.Public
    ),
    OfficialSource(
        id = "ched",
        name = "CHED / UniFAST Scholarships",
        category = "Higher Education Grants",
        description = "Verify government tuition subsidies, TES, and TDP announcements directly from official portals.",
        url = "https://ched.gov.ph",
        icon = Icons.Outlined.AccountBalance
    ),
    OfficialSource(
        id = "pnp_acg",
        name = "PNP Anti-Cybercrime Group",
        category = "Report Online Scams",
        description = "Get cyber-safety guidance and report online payment scams, phishing links, or identity impersonation.",
        url = "https://acg.pnp.gov.ph",
        icon = Icons.Outlined.GppGood
    ),
    OfficialSource(
        id = "gcash_help",
        name = "GCash Help Center",
        category = "E-Wallet Safety",
        description = "Learn how to protect your MPIN/OTP and report suspicious e-wallet accounts requesting fees.",
        url = "https://help.gcash.com",
        icon = Icons.Outlined.Payments
    )
)

private val redFlagGuides = listOf(
    RedFlagGuideItem(
        id = "urgency",
        title = "Artificial Urgency & Panic",
        examplePhrase = "\"Within 1 hour!\", \"Last 15 slots!\", \"Share before deleted!\"",
        whatToDo = "Pause for 2 minutes. Scammers rush you so you skip verifying with your school, LGU, or family."
    ),
    RedFlagGuideItem(
        id = "upfront_fee",
        title = "Upfront GCash or Processing Fees",
        examplePhrase = "\"Send P200 GCash fee to personal number to claim scholarship\"",
        whatToDo = "Official university scholarships, relief grants, and legitimate raffles never ask for personal GCash fees."
    ),
    RedFlagGuideItem(
        id = "short_links",
        title = "Suspicious Shortened Links & OTP Requests",
        examplePhrase = "\"Click bit.ly/claim-cash-now\" or \"Reply with your 6-digit OTP\"",
        whatToDo = "Never share OTPs or MPINs and avoid clicking shortened links from unknown forwarders. Open official websites directly."
    ),
    RedFlagGuideItem(
        id = "unverified_source",
        title = "Missing Official Source or Date",
        examplePhrase = "\"Per inside source, Signal #4 declared tonight\"",
        whatToDo = "Check if the notice names an official agency, date, and bulletin number, then confirm on DOST-PAGASA or LGU pages."
    )
)

@Composable
fun VerifyGuideScreen(
    language: AppLanguage,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = remember(language) { AppStringsProvider.forLanguage(language) }
    var expandedGuideId by remember { mutableStateOf<String?>(redFlagGuides.first().id) }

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
                            .testTag("verify_guide_back_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = BlueDeep
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.verifyGuideTitle,
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Text(
                            text = "Official channels & common red flags",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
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
                            text = "Think Before You Share",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = SurfaceWhite
                        )
                        Text(
                            text = "Always confirm scholarships, class suspensions, weather signals, and payment requests directly through official channels below.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SurfaceWhite.copy(alpha = 0.9f)
                        )
                    }
                }

                Text(
                    text = "Official Verification Directory",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )

                officialSources.forEach { source ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(source.url)))
                                }
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = BluePrimary,
                            modifier = Modifier.size(54.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = source.icon,
                                    contentDescription = null,
                                    tint = SurfaceWhite,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }

                        Surface(
                            onClick = {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(source.url)))
                                }
                            },
                            shape = RoundedCornerShape(20.dp),
                            color = SurfaceWhite,
                            border = BorderStroke(1.dp, BluePastelBorder),
                            shadowElevation = 1.dp,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("official_source_${source.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = source.category,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = BluePrimary
                                    )
                                    Text(
                                        text = source.name,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = source.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                    contentDescription = "Open ${source.name}",
                                    tint = BlueDeep,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Common Red Flags Cheat Sheet",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )

                redFlagGuides.forEach { guide ->
                    val expanded = expandedGuideId == guide.id
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(1.dp, BluePastelBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                expandedGuideId = if (expanded) null else guide.id
                            }
                            .testTag("red_flag_guide_${guide.id}")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = RiskHighBg,
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Outlined.WarningAmber,
                                                contentDescription = null,
                                                tint = RiskHighRed,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = guide.title,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = TextPrimary
                                    )
                                }
                                Icon(
                                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                    contentDescription = if (expanded) "Collapse tip" else "Expand tip",
                                    tint = TextMuted
                                )
                            }

                            AnimatedVisibility(visible = expanded) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = RiskModerateBg,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "Watch out for: ${guide.examplePhrase}",
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                            color = TextPrimary,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                    Text(
                                        text = guide.whatToDo,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}
