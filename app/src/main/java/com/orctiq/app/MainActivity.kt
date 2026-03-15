package com.orctiq.app

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.google.accompanist.permissions.shouldShowRationale
import com.orctiq.app.ui.screens.HomeScreen
import com.orctiq.app.ui.theme.OrctiqTheme

/**
 * Single-activity entry point for Orctiq.
 *
 * Responsibilities:
 *  - Enable edge-to-edge rendering for full immersive display
 *  - Drive runtime permission requests via Accompanist
 *  - Detect permanently-denied permission and offer Settings redirect
 *  - Bridge permission state and location state into [HomeScreen]
 */
class MainActivity : ComponentActivity() {

    @OptIn(ExperimentalPermissionsApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            OrctiqTheme {

                // ── Location permissions ──────────────────────────────────────
                val locationPermissionsState = rememberMultiplePermissionsState(
                    permissions = listOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )

                val permissionGranted = locationPermissionsState.permissions.any { it.status.isGranted }

                // Permanently denied: user clicked "Don't ask again".
                // shouldShowRationale is false AND permission is not granted.
                val isPermanentlyDenied = !permissionGranted &&
                    locationPermissionsState.permissions.none { it.status.shouldShowRationale }

                // ── ViewModel ─────────────────────────────────────────────────
                val viewModel: LocationViewModel = viewModel()
                val locationState by viewModel.locationState.collectAsStateWithLifecycle()

                if (permissionGranted) {
                    viewModel.startLocationUpdates()
                } else {
                    viewModel.onPermissionDenied()
                }

                // ── UI ────────────────────────────────────────────────────────
                HomeScreen(
                    locationState        = locationState,
                    permissionGranted    = permissionGranted,
                    isPermanentlyDenied  = isPermanentlyDenied,
                    onRequestPermission  = { locationPermissionsState.launchMultiplePermissionRequest() },
                    onOpenSettings       = {
                        startActivity(
                            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = Uri.fromParts("package", packageName, null)
                            }
                        )
                    }
                )
            }
        }
    }
}
