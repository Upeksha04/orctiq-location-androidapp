package com.orctiq.app.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orctiq.app.LocationState
import com.orctiq.app.ui.theme.OrctiqAccent
import com.orctiq.app.ui.theme.OrctiqAccentDim
import com.orctiq.app.ui.theme.OrctiqMuted
import com.orctiq.app.ui.theme.OrctiqNavy
import com.orctiq.app.ui.theme.OrctiqSignalOff
import com.orctiq.app.ui.theme.OrctiqSignalOn
import com.orctiq.app.ui.theme.OrctiqSurface
import com.orctiq.app.ui.theme.OrctiqSurfaceAlt
import com.orctiq.app.ui.theme.OrctiqWhite
import java.util.Locale

// ── HomeScreen ────────────────────────────────────────────────────────────────

/**
 * Root composable for the main GPS tracker screen.
 *
 * @param locationState        Current GPS data from [LocationViewModel]
 * @param permissionGranted    Whether location permission is currently held
 * @param isPermanentlyDenied  True when user selected "Don't ask again"; Settings redirect shown
 * @param onRequestPermission  Callback to re-trigger the system permission dialog
 * @param onOpenSettings       Callback to open app settings for manual permission grant
 */
@Composable
fun HomeScreen(
    locationState       : LocationState,
    permissionGranted   : Boolean,
    isPermanentlyDenied : Boolean,
    onRequestPermission : () -> Unit,
    onOpenSettings      : () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OrctiqNavy)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // ── Brand Header ──────────────────────────────────────────────────────
        BrandHeader()

        Spacer(modifier = Modifier.height(40.dp))

        // ── Primary Location Card ─────────────────────────────────────────────
        LocationCard(locationState = locationState, permissionGranted = permissionGranted)

        Spacer(modifier = Modifier.height(16.dp))

        // ── Secondary Info Row ────────────────────────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            InfoCard(
                modifier    = Modifier.weight(1f),
                label       = "ACCURACY",
                value       = locationState.accuracyMeters
                    ?.let { "± ${"%.1f".format(it)} m" }
                    ?: "-- m",
                valueColor  = if (locationState.accuracyMeters != null) OrctiqAccent else OrctiqMuted
            )
            InfoCard(
                modifier    = Modifier.weight(1f),
                label       = "LAST UPDATED",
                value       = locationState.lastUpdated ?: "--:--:--",
                valueColor  = if (locationState.lastUpdated != null) OrctiqWhite else OrctiqMuted
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ── Status Bar ────────────────────────────────────────────────────────
        StatusBar(
            isActive          = locationState.isActive,
            permissionGranted = permissionGranted
        )

        // ── Permission CTA (shown only when permission is denied) ─────────────
        if (!permissionGranted) {
            Spacer(modifier = Modifier.height(28.dp))
            PermissionPrompt(
                isPermanentlyDenied = isPermanentlyDenied,
                onRequestPermission = onRequestPermission,
                onOpenSettings      = onOpenSettings
            )
        }
    }
}

// ── Brand Header ──────────────────────────────────────────────────────────────

@Composable
private fun BrandHeader() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        // Geometric logo mark
        Text(
            text  = "◈",
            color = OrctiqAccent,
            fontSize = 28.sp
        )
        Spacer(modifier = Modifier.height(6.dp))
        // App name
        Text(
            text  = "ORCTIQ",
            style = MaterialTheme.typography.displayLarge,
            color = OrctiqWhite
        )
        Spacer(modifier = Modifier.height(4.dp))
        // Subtitle
        Text(
            text  = "GPS LOCATION TRACKER",
            style = MaterialTheme.typography.bodyMedium,
            color = OrctiqMuted
        )
    }
}

// ── Primary Location Card ─────────────────────────────────────────────────────

@Composable
private fun LocationCard(
    locationState    : LocationState,
    permissionGranted: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(OrctiqSurface)
            .border(
                width = 1.dp,
                color = OrctiqAccentDim.copy(alpha = 0.4f),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(24.dp)
    ) {
        // Card heading
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "📍", fontSize = 14.sp)
            Text(
                text     = "  LOCATION",
                style    = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(start = 4.dp)
            )
        }

        HorizontalDivider(
            modifier  = Modifier.padding(vertical = 16.dp),
            color     = OrctiqAccentDim.copy(alpha = 0.3f),
            thickness = 1.dp
        )

        // Latitude row
        CoordinateRow(
            label = "LATITUDE",
            value = locationState.latitude
                ?.let { String.format(Locale.US, "%.6f°", it) }
                ?: if (permissionGranted) "Acquiring…" else "--"
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Longitude row
        CoordinateRow(
            label = "LONGITUDE",
            value = locationState.longitude
                ?.let { String.format(Locale.US, "%.6f°", it) }
                ?: if (permissionGranted) "Acquiring…" else "--"
        )
    }
}

// ── Coordinate Row ────────────────────────────────────────────────────────────

@Composable
private fun CoordinateRow(label: String, value: String) {
    Column {
        Text(
            text  = label,
            style = MaterialTheme.typography.labelSmall
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text  = value,
            style = MaterialTheme.typography.displayMedium,
            color = OrctiqWhite
        )
    }
}

// ── Info Card (Accuracy / Timestamp) ─────────────────────────────────────────

@Composable
private fun InfoCard(
    modifier   : Modifier,
    label      : String,
    value      : String,
    valueColor : androidx.compose.ui.graphics.Color
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(OrctiqSurface)
            .border(
                width = 1.dp,
                color = OrctiqAccentDim.copy(alpha = 0.3f),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(16.dp)
    ) {
        Text(
            text  = label,
            style = MaterialTheme.typography.labelSmall
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text  = value,
            style = MaterialTheme.typography.displaySmall,
            color = valueColor
        )
    }
}

// ── Status Bar ────────────────────────────────────────────────────────────────

@Composable
private fun StatusBar(isActive: Boolean, permissionGranted: Boolean) {
    // Pulsing animation for the active signal dot
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue  = 0.3f,
        animationSpec = infiniteRepeatable(
            animation  = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    val signalColor  = if (isActive) OrctiqSignalOn else OrctiqSignalOff
    val statusText   = when {
        isActive            -> "SIGNAL ACTIVE"
        permissionGranted   -> "ACQUIRING SIGNAL…"
        else                -> "LOCATION PERMISSION REQUIRED"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(50.dp))
            .background(OrctiqSurfaceAlt)
            .border(
                width = 1.dp,
                color = signalColor.copy(alpha = 0.3f),
                shape = RoundedCornerShape(50.dp)
            )
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment    = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Pulsing dot — only pulses when active
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(signalColor)
                    .then(
                        if (isActive) Modifier.alpha(pulseAlpha) else Modifier
                    )
            )
            Text(
                text     = "  $statusText",
                style    = MaterialTheme.typography.bodySmall,
                color    = signalColor,
                modifier = Modifier.padding(start = 4.dp)
            )
        }

        if (isActive) {
            Text(
                text  = "~5s refresh",
                style = MaterialTheme.typography.bodySmall,
                color = OrctiqMuted
            )
        }
    }
}

// ── Permission Prompt ─────────────────────────────────────────────────────────

@Composable
private fun PermissionPrompt(
    isPermanentlyDenied : Boolean,
    onRequestPermission : () -> Unit,
    onOpenSettings      : () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(OrctiqSurface)
            .border(
                width = 1.dp,
                color = OrctiqSignalOff.copy(alpha = 0.4f),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (isPermanentlyDenied)
                "Location permission was permanently denied. Please enable it in app settings."
            else
                "Location access is required to display GPS coordinates.",
            style     = MaterialTheme.typography.bodyMedium,
            color     = OrctiqMuted,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = if (isPermanentlyDenied) onOpenSettings else onRequestPermission,
            shape   = RoundedCornerShape(50.dp),
            colors  = ButtonDefaults.buttonColors(
                containerColor = OrctiqAccent,
                contentColor   = OrctiqNavy
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text(
                text  = if (isPermanentlyDenied) "OPEN SETTINGS" else "GRANT PERMISSION",
                style = MaterialTheme.typography.titleMedium,
                color = OrctiqNavy
            )
        }
    }
}
