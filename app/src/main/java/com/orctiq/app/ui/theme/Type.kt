package com.orctiq.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// ── Orctiq Typography ─────────────────────────────────────────────────────────
// Uses system sans-serif for clean, bold aesthetic consistent with brand identity
val OrctiqTypography = Typography(
    // App logo / brand name heading
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        lineHeight = 40.sp,
        letterSpacing = 6.sp,
        color = OrctiqWhite
    ),
    // Coordinate values — large monospace-style for data readability
    displayMedium = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = 0.5.sp,
        color = OrctiqWhite
    ),
    // Secondary data values (accuracy, timestamp)
    displaySmall = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp,
        color = OrctiqWhite
    ),
    // Card section headings (e.g., "LOCATION")
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 20.sp,
        letterSpacing = 3.sp,
        color = OrctiqAccent
    ),
    // Muted field labels (e.g., "LATITUDE", "LONGITUDE")
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        lineHeight = 16.sp,
        letterSpacing = 2.sp,
        color = OrctiqMuted
    ),
    // Status bar text
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 18.sp,
        letterSpacing = 1.sp,
        color = OrctiqMuted
    ),
    // Subtitle under logo
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 20.sp,
        letterSpacing = 2.sp,
        color = OrctiqMuted
    )
)
