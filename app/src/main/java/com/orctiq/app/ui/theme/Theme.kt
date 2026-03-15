package com.orctiq.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

// ── Orctiq Dark Color Scheme ──────────────────────────────────────────────────
private val OrctiqColorScheme = darkColorScheme(
    primary        = OrctiqAccent,
    onPrimary      = OrctiqNavy,
    secondary      = OrctiqAccentDim,
    onSecondary    = OrctiqWhite,
    background     = OrctiqNavy,
    onBackground   = OrctiqWhite,
    surface        = OrctiqSurface,
    onSurface      = OrctiqWhite,
    surfaceVariant = OrctiqSurfaceAlt,
    onSurfaceVariant = OrctiqMuted,
    outline        = OrctiqDivider,
    error          = OrctiqSignalOff,
    onError        = OrctiqWhite
)

@Composable
fun OrctiqTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = OrctiqColorScheme,
        typography  = OrctiqTypography,
        content     = content
    )
}
