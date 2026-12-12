package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Original Is It Chrue? Navy Blue palette mapped to the 3-tone Matcha template hierarchy
val NavyPrimary = Color(0xFF0D203B)       // Deep signature navy (Matcha dark anchor)
val NavySecondary = Color(0xFF17325B)     // Mid navy (Matcha mid accent / splash gradient)
val NavyAccent = Color(0xFF23457A)        // Elevated navy accent for subtle depth
val NavySurfaceCard = Color(0xFF162E54)
val NavyBorder = Color(0xFF28487A)

// Matcha pastel surfaces rendered in soft ice-navy mist
val BluePastelBg = Color(0xFFE7EDF7)      // Soft pastel blue-mist (replaces matcha pastel green)
val BluePastelCard = Color(0xFFD9E3F3)    // Tinted pastel blue-slate for highlights & halos
val BluePastelBorder = Color(0xFFCBD7EC)  // Crisp subtle blue-gray border

// Semantic aliases aligned strictly to the original navy palette
val BluePrimary = NavyPrimary
val BluePrimaryLight = NavySecondary
val BlueDeep = NavyPrimary
val BlueInk = NavyPrimary

val AppBackground = Color(0xFFF4F6FA)     // Original very light gray-blue background
val SurfaceWhite = Color(0xFFFFFFFF)
val SurfaceSubtle = BluePastelBg
val ThumbnailTint = BluePastelCard
val OutlineSubtle = BluePastelBorder
val DashedBorder = Color(0xFF8A9BB8)

val TextPrimary = NavyPrimary
val TextSecondary = Color(0xFF475569)
val TextMuted = Color(0xFF64748B)
val TextOnNavy = Color(0xFFFFFFFF)
val TextOnNavyMuted = Color(0xFFCBD5E1)

// Semantic Risk Colors (original palette)
val RiskHighRed = Color(0xFFC62828)
val RiskHighBg = Color(0xFFFDECEC)
val RiskModerateOrange = Color(0xFFD97706)
val RiskModerateBg = Color(0xFFFEF3C7)
val RiskLowGreen = Color(0xFF15803D)
val RiskLowBg = Color(0xFFDCFCE7)
