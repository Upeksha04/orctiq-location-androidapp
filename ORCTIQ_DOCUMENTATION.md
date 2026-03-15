# Orctiq GPS Location Tracker
### Technical & User Documentation — v1.0

---

## Table of Contents

1. [Overview](#1-overview)
2. [Features](#2-features)
3. [UI Design System](#3-ui-design-system)
   - 3.1 [Color Palette](#31-color-palette)
   - 3.2 [Typography](#32-typography)
   - 3.3 [Screen Layout & Components](#33-screen-layout--components)
4. [Architecture](#4-architecture)
   - 4.1 [Project Structure](#41-project-structure)
   - 4.2 [Component Responsibilities](#42-component-responsibilities)
   - 4.3 [Location Data Flow](#43-location-data-flow)
   - 4.4 [Permission State Machine](#44-permission-state-machine)
5. [Tech Stack & Dependencies](#5-tech-stack--dependencies)
6. [Build Environment Setup](#6-build-environment-setup)
   - 6.1 [Prerequisites](#61-prerequisites)
   - 6.2 [Build Instructions](#62-build-instructions)
7. [Installation Guide (End User)](#7-installation-guide-end-user)
   - 7.1 [Requirements](#71-requirements)
   - 7.2 [Enable Unknown Sources](#72-enable-unknown-sources)
   - 7.3 [Install the APK](#73-install-the-apk)
   - 7.4 [First Launch & Permission Grant](#74-first-launch--permission-grant)
8. [Troubleshooting](#8-troubleshooting)
9. [Project File Reference](#9-project-file-reference)

---

## 1. Overview

**Orctiq** is a minimalist, real-time GPS location tracker Android application. It displays live GPS coordinates (latitude, longitude), accuracy radius, and a continuous timestamp of the most recent fix — all within a clean, premium dark-themed interface.

The app is built entirely with modern Android technologies: Kotlin, Jetpack Compose, and the Google Fused Location Provider API. It is distributed as a debug-signed APK and requires no backend server, cloud account, or internet connection.

| Property | Value |
|---|---|
| App Name | Orctiq |
| Package ID | `com.orctiq.app` |
| Version | 1.0 (versionCode 1) |
| Min Android | Android 14 (API 34) |
| Target Android | Android 14 (API 34) |
| APK Size | ~26 MB |
| Signing | Debug keystore |

---

## 2. Features

### Core Features

| Feature | Description |
|---|---|
| **Real-time Latitude** | WGS84 decimal degrees, 6 decimal places, updates every ~5 s |
| **Real-time Longitude** | WGS84 decimal degrees, 6 decimal places, updates every ~5 s |
| **Accuracy Indicator** | Horizontal accuracy radius in metres (e.g. `± 4.2 m`) displayed in accent blue |
| **Last Updated Timestamp** | Time of most recent GPS fix in `HH:MM:SS` format |
| **Signal Status Bar** | Pulsing green dot + "SIGNAL ACTIVE" when GPS is flowing; red when not |
| **Refresh Rate Label** | `~5s refresh` shown in the status bar while signal is active |

### Permission Handling

| Scenario | Behaviour |
|---|---|
| First launch | Android system dialog requests `ACCESS_FINE_LOCATION` + `ACCESS_COARSE_LOCATION` |
| Permission granted | Location updates begin immediately; signal bar turns green |
| Permission denied (once) | In-app card with **GRANT PERMISSION** button to re-request |
| Permission permanently denied | In-app card shows **OPEN SETTINGS** button, navigates to Android app settings |

### UI / UX

- **Edge-to-edge** rendering — content extends under status bar
- **No white launch flash** — system window background is set to brand navy `#0D1B2A`
- **Fully scrollable** — layout scrolls on small screens
- **"Acquiring…" state** — coordinates show `Acquiring…` during initial GPS fix (permission granted but no fix yet)
- **No crashes on denial** — all permission states handled gracefully

---

## 3. UI Design System

### 3.1 Color Palette

| Token | Hex | Usage |
|---|---|---|
| `OrctiqNavy` | `#0D1B2A` | Full-screen background |
| `OrctiqSurface` | `#1A2B3C` | Card / primary surface |
| `OrctiqSurfaceAlt` | `#243447` | Status bar pill background |
| `OrctiqAccent` | `#4FC3F7` | Accent text, borders, accuracy value, buttons |
| `OrctiqAccentDim` | `#1E6E99` | Subtle card borders |
| `OrctiqWhite` | `#FFFFFF` | Primary coordinate text |
| `OrctiqMuted` | `#7B9AB0` | Uppercase field labels, subtitle, helper text |
| `OrctiqSignalOn` | `#00E676` | Pulsing GPS active dot & status text |
| `OrctiqSignalOff` | `#FF5252` | Permission denied dot & status text |
| `OrctiqDivider` | `#243447` | Horizontal dividers inside cards |

### 3.2 Typography

| Token | Size | Weight | Family | Letter Spacing | Used For |
|---|---|---|---|---|---|
| `displayLarge` | 36 sp | Bold | Sans-serif | 6 sp | "ORCTIQ" brand name |
| `displayMedium` | 30 sp | Bold | Monospace | 0.5 sp | Latitude / longitude values |
| `displaySmall` | 22 sp | Bold | Monospace | 0 sp | Accuracy / timestamp values |
| `titleMedium` | 13 sp | SemiBold | Sans-serif | 3 sp | Card heading "LOCATION" |
| `labelSmall` | 10 sp | Medium | Sans-serif | 2 sp | Field labels "LATITUDE" "LONGITUDE" |
| `bodySmall` | 12 sp | Medium | Sans-serif | 1 sp | Status bar text |
| `bodyMedium` | 13 sp | Normal | Sans-serif | 2 sp | Subtitle, permission prompt text |

### 3.3 Screen Layout & Components

```
┌─────────────────────────────────────┐
│  Status Bar (system)                │
├─────────────────────────────────────┤
│                                     │
│          ◈  ORCTIQ                  │  ← BrandHeader composable
│          GPS LOCATION TRACKER       │
│                                     │
│  ┌───────────────────────────────┐  │
│  │ 📍  LOCATION                  │  │  ← LocationCard composable
│  │ ─────────────────────────     │  │
│  │  LATITUDE                     │  │
│  │  -37.774929°                  │  │
│  │                               │  │
│  │  LONGITUDE                    │  │
│  │  144.419416°                  │  │
│  └───────────────────────────────┘  │
│                                     │
│  ┌──────────────┐ ┌───────────────┐ │
│  │  ACCURACY    │ │  LAST UPDATED │ │  ← InfoCard × 2
│  │  ± 4.2 m     │ │  14:32:07     │ │
│  └──────────────┘ └───────────────┘ │
│                                     │
│  ● SIGNAL ACTIVE       ~5s refresh  │  ← StatusBar composable
│                                     │
│  [shown only if permission denied]  │
│  ┌───────────────────────────────┐  │
│  │  Location access required...  │  │  ← PermissionPrompt composable
│  │  [ GRANT PERMISSION ]         │  │
│  └───────────────────────────────┘  │
└─────────────────────────────────────┘
```

**Card styling:** 16 dp rounded corners, `#1A2B3C` fill, 1 dp accent-dim border at 40% alpha.
**Status bar pill:** 50 dp corner radius, `#243447` fill, 1 dp signal-colour border at 30% alpha.
**Button:** 50 dp corner radius, `#4FC3F7` fill, `#0D1B2A` text.

---

## 4. Architecture

### 4.1 Project Structure

```
Orctiq/
├── app/
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/orctiq/app/
│       │   ├── MainActivity.kt          ← Single activity, permission host
│       │   ├── LocationService.kt       ← FusedLocationProviderClient wrapper
│       │   ├── LocationViewModel.kt     ← ViewModel + LocationState data class
│       │   └── ui/
│       │       ├── theme/
│       │       │   ├── Color.kt         ← Brand color tokens
│       │       │   ├── Type.kt          ← Typography scale
│       │       │   └── Theme.kt         ← MaterialTheme composition
│       │       └── screens/
│       │           └── HomeScreen.kt    ← Root composable + all child composables
│       └── res/
│           ├── values/
│           │   ├── strings.xml
│           │   └── themes.xml           ← AppCompat base theme (window colors)
│           ├── drawable/                ← Adaptive icon layers (vector XML)
│           └── mipmap-*/               ← Launcher icons (PNG, all densities)
├── gradle/
│   ├── libs.versions.toml              ← Version catalog
│   └── wrapper/gradle-wrapper.*
├── build.gradle.kts                    ← Root build file
├── app/build.gradle.kts                ← App-level build config
├── gradle.properties                   ← android.useAndroidX=true etc.
└── settings.gradle.kts
```

### 4.2 Component Responsibilities

#### `MainActivity.kt`
The single activity and entry point. Responsibilities:
- Calls `enableEdgeToEdge()` for immersive rendering
- Hosts `rememberMultiplePermissionsState` (Accompanist) for `ACCESS_FINE_LOCATION` + `ACCESS_COARSE_LOCATION`
- Computes `permissionGranted` (at least one permission granted) and `isPermanentlyDenied` (neither granted nor rationale-showable)
- Retrieves `LocationViewModel` via `viewModel()` delegate
- Starts location updates when permitted; calls `onPermissionDenied()` otherwise
- Passes all state and callbacks into `HomeScreen`

#### `LocationService.kt`
A plain Kotlin class (not an Android `Service`) wrapping `FusedLocationProviderClient`.
- Creates a `LocationRequest` with `PRIORITY_HIGH_ACCURACY`, 5 s interval, 2 s minimum
- Exposes `locationFlow(): Flow<Location>` — a **cold** `callbackFlow`
- Registers `LocationCallback` on collection start; calls `removeLocationUpdates` in `awaitClose` for automatic cleanup
- `@SuppressLint("MissingPermission")` is safe because permission is always verified upstream

#### `LocationViewModel.kt`
An `AndroidViewModel` bridging `LocationService` to the UI layer.
- Holds `_locationState: MutableStateFlow<LocationState>` (private) and exposes it as immutable `StateFlow`
- `isCollecting: Boolean` guard prevents duplicate flow collection on rapid recompositions
- `startLocationUpdates()` launches the flow in `viewModelScope`; `onCompletion` resets the guard
- `onPermissionDenied()` sets `isActive = false` without clearing last known coordinates

#### `LocationState` (data class)
```kotlin
data class LocationState(
    val latitude       : Double? = null,   // WGS84, null before first fix
    val longitude      : Double? = null,   // WGS84, null before first fix
    val accuracyMeters : Float?  = null,   // Horizontal accuracy radius in metres
    val lastUpdated    : String? = null,   // "HH:mm:ss" of last fix
    val isActive       : Boolean = false   // True when GPS flow is running
)
```

#### `HomeScreen.kt`
A purely declarative Compose UI with no direct state. Contains five private composables:

| Composable | Purpose |
|---|---|
| `BrandHeader` | Logo mark `◈`, "ORCTIQ" title, subtitle |
| `LocationCard` | Primary card with latitude + longitude rows |
| `CoordinateRow` | Reusable label + large monospace value pair |
| `InfoCard` | Half-width card for accuracy or timestamp |
| `StatusBar` | Pill with pulsing dot, status text, refresh rate |
| `PermissionPrompt` | Error card with grant/settings CTA button |

#### Theme Files (`Color.kt`, `Type.kt`, `Theme.kt`)
- `Color.kt` — 10 named brand colour tokens as `androidx.compose.ui.graphics.Color`
- `Type.kt` — 7 `TextStyle` definitions mapped to Material3 Typography slots
- `Theme.kt` — `darkColorScheme` wired to brand tokens; `OrctiqTheme` composable wraps `MaterialTheme`

### 4.3 Location Data Flow

```
Android System (GPS + Network fused)
          │
          ▼ LocationCallback.onLocationResult()
  LocationService.locationFlow()        ← cold callbackFlow
          │
          ▼ trySend(location)
  LocationViewModel.viewModelScope      ← .onEach { }
          │
          ▼ _locationState.update { copy(...) }
  StateFlow<LocationState>
          │
          ▼ collectAsStateWithLifecycle()
  MainActivity / HomeScreen             ← Compose recomposition
          │
          ▼ renders
  LocationCard, InfoCard, StatusBar
```

**Update rate:** Preferred 5 000 ms, minimum 2 000 ms. The OS may deliver updates slower than requested if power-saving mode is active or the device is stationary.

### 4.4 Permission State Machine

```
App launch
    │
    ├─► Permission granted? ──YES──► startLocationUpdates() ──► SIGNAL ACTIVE (green)
    │
    └─► No
         │
         ├─► shouldShowRationale? ──YES──► Show GRANT PERMISSION button
         │                                  User taps → system dialog
         │                                  Granted → SIGNAL ACTIVE
         │                                  Denied again → back to this state
         │
         └─► Permanently denied ──────► Show OPEN SETTINGS button
                                         User taps → Android App Settings
                                         User enables → SIGNAL ACTIVE on next foreground
```

---

## 5. Tech Stack & Dependencies

### Build Tools

| Tool | Version |
|---|---|
| Android Gradle Plugin (AGP) | 8.5.2 |
| Kotlin | 2.0.0 |
| Gradle | 8.7 |
| Java (JBR) | 17 (OpenJDK) |
| Compile SDK | 34 |
| Min SDK | 34 |
| Target SDK | 34 |

### Runtime Dependencies

| Library | Version | Purpose |
|---|---|---|
| `androidx.core:core-ktx` | 1.13.1 | Kotlin extensions for core Android APIs |
| `androidx.appcompat:appcompat` | 1.7.0 | AppCompat theme required for `themes.xml` parent |
| `androidx.activity:activity-compose` | 1.9.2 | `ComponentActivity.setContent {}` bridge for Compose |
| `androidx.compose:compose-bom` | 2024.09.00 | BOM for consistent Compose library versions |
| `androidx.compose.ui:ui` | (BOM) | Core Compose UI primitives |
| `androidx.compose.material3:material3` | (BOM) | Material 3 components and theming |
| `androidx.lifecycle:lifecycle-runtime-ktx` | 2.8.5 | `lifecycleScope`, lifecycle extensions |
| `androidx.lifecycle:lifecycle-runtime-compose` | 2.8.5 | `collectAsStateWithLifecycle` |
| `androidx.lifecycle:lifecycle-viewmodel-compose` | 2.8.5 | `viewModel()` Compose delegate |
| `com.google.android.gms:play-services-location` | 21.3.0 | `FusedLocationProviderClient` |
| `com.google.accompanist:accompanist-permissions` | 0.36.0 | Compose-native runtime permission handling |

---

## 6. Build Environment Setup

This section is for developers who want to modify, rebuild, or extend the app from source.

### 6.1 Prerequisites

| Requirement | Version | Notes |
|---|---|---|
| **Android Studio** | Hedgehog (2023.1.1) or newer | Provides JBR (Java 17) and Android SDK |
| **Android SDK** | API 34 (Android 14) | Install via SDK Manager |
| **Android Build Tools** | 34.0.0 | Install via SDK Manager |
| **Google Play Services** | Installed on target device | Required for `FusedLocationProviderClient` |
| **ADB (platform-tools)** | Any recent | For device deployment |

> **On this machine:**
> - Java: `C:\Program Files\Android\Android Studio\jbr`
> - Android SDK: `C:\Users\User\AppData\Local\Android\Sdk`
> - ADB: `C:\Users\User\Tools\platform-tools\adb.exe`

### 6.2 Build Instructions

#### Using the Gradle build script

The recommended way to build is via the Python subprocess runner (avoids shell quoting issues on Windows):

```python
import subprocess, os

java_home    = r'C:\Program Files\Android\Android Studio\jbr'
android_home = r'C:\Users\User\AppData\Local\Android\Sdk'
project_dir  = r'C:\Users\User\OneDrive\Documents\Upeksha_Algama_Perpetual_Personal_Folder\Tehnical Projects\Claud Code Test\Android_location_app\Orctiq'
gradlew      = project_dir + r'\gradlew.bat'

env = os.environ.copy()
env['JAVA_HOME']     = java_home
env['ANDROID_HOME']  = android_home
env['PATH']          = java_home + r'\bin;' + env.get('PATH', '')

result = subprocess.run(
    [gradlew, 'assembleDebug'],
    cwd=project_dir, env=env,
    capture_output=True, text=True, timeout=300
)
print(result.stdout)
```

#### Or via Command Prompt

```bat
set JAVA_HOME=C:\Program Files\Android\Android Studio\jbr
set ANDROID_HOME=C:\Users\User\AppData\Local\Android\Sdk
set PATH=%JAVA_HOME%\bin;%PATH%
cd "C:\Users\User\OneDrive\...\Orctiq"
gradlew.bat assembleDebug
```

#### APK output

```
app\build\outputs\apk\debug\app-debug.apk
```

#### Deploy to connected device

```bat
rem Check device is connected
adb devices

rem Install
adb install -r app\build\outputs\apk\debug\app-debug.apk

rem Launch
adb shell am start -n com.orctiq.app/.MainActivity
```

#### Known build requirements

| Requirement | File | Setting |
|---|---|---|
| AndroidX enabled | `gradle.properties` | `android.useAndroidX=true` |
| AppCompat parent | `res/values/themes.xml` | `Theme.AppCompat.DayNight.NoActionBar` |
| Java target | `app/build.gradle.kts` | `jvmTarget = "1.8"` |
| Kotlin Compose plugin | `app/build.gradle.kts` | `alias(libs.plugins.kotlin.compose)` |

---

## 7. Installation Guide (End User)

This guide walks a new user through installing the Orctiq APK on their Android 14 device via sideloading.

### 7.1 Requirements

- Android device running **Android 14 (API level 34) or higher**
- A file manager app (pre-installed on most devices)
- The `app-debug.apk` file transferred to the device

> **Compatibility note:** Google Play Services must be installed on the device. This is pre-installed on all standard Android phones. Devices without Google Play Services (e.g. some Huawei models) are not compatible.

### 7.2 Enable Unknown Sources

Android blocks installation of APKs from outside the Play Store by default. You must enable this once per app source.

**Steps (Android 14):**

1. Open **Settings**
2. Tap **Apps** → **Special app access** (or search "Install unknown apps")
3. Select the app you will use to open the APK:
   - If transferring via USB cable → select **Files** or your file manager
   - If downloading via Chrome → select **Chrome**
4. Toggle **Allow from this source** → **ON**

> On **OPPO / ColorOS** devices:
> `Settings → Security → Install apps from external sources → [your file manager] → Allow`
>
> On **Samsung One UI** devices:
> `Settings → Apps → Special access → Install unknown apps → [your file manager] → Allow`

### 7.3 Install the APK

#### Option A — Transfer via USB cable

1. Connect the device to a PC via USB
2. On the device, select **File Transfer (MTP)** mode when prompted
3. On the PC, open File Explorer → navigate to the device storage
4. Copy `app-debug.apk` to a folder you can easily find (e.g. **Downloads**)
5. On the device, open your **Files** app → navigate to **Downloads**
6. Tap `app-debug.apk`
7. Tap **Install** on the confirmation screen
8. Tap **Open** when installation completes

#### Option B — Transfer via cloud / email

1. Upload `app-debug.apk` to Google Drive, WhatsApp, or email to yourself
2. Open the share on the device and download the file
3. Open your **Files** app → **Downloads**
4. Tap `app-debug.apk` → **Install** → **Open**

#### Option C — ADB install (developer method)

```bat
adb install -r app-debug.apk
adb shell am start -n com.orctiq.app/.MainActivity
```

### 7.4 First Launch & Permission Grant

1. Tap the **Orctiq** icon (deep navy background with blue diamond logo) in your app drawer

2. The app opens to the GPS tracker screen with all data showing `--`

3. A system permission dialog appears:
   > *"Allow Orctiq to access this device's location?"*

4. Tap **While using the app** (recommended) or **Only this time**
   > **Do NOT tap "Don't allow"** — without this permission the app cannot display GPS data

5. After granting permission:
   - The status bar changes from red to **green** with "SIGNAL ACTIVE"
   - The coordinates begin showing `Acquiring…` briefly
   - Within a few seconds, live latitude and longitude values appear
   - The accuracy and timestamp fields populate

6. **If you accidentally denied:**
   - Tap the **GRANT PERMISSION** button shown on screen
   - The system dialog appears again — grant it

7. **If you tapped "Don't ask again" / permanently denied:**
   - Tap the **OPEN SETTINGS** button shown on screen
   - Android App Settings opens for Orctiq
   - Tap **Permissions** → **Location** → select **While using the app**
   - Press back to return to Orctiq — GPS activates automatically

---

## 8. Troubleshooting

| Problem | Likely Cause | Solution |
|---|---|---|
| Coordinates never appear (shows `Acquiring…`) | Weak GPS signal indoors | Move to outdoors or near a window |
| App shows `--` with no prompt | Permission not yet requested (fresh install) | Tap anywhere — app will prompt |
| "LOCATION PERMISSION REQUIRED" status | Permission was denied | Tap **GRANT PERMISSION** and allow |
| "OPEN SETTINGS" button shown | Permission permanently denied | Tap it → enable Location in App Settings |
| App crashes on install | Android version below 14 | Requires Android 14+ |
| APK won't install ("App not installed") | Unknown sources not enabled | Follow Section 7.2 |
| GPS accuracy is very low (> 50 m) | Network-only fix (indoors) | Wait for GPS satellite fix outdoors |
| Coordinates not updating | App in background / screen off | Bring app to foreground |

---

## 9. Project File Reference

| File | Path | Purpose |
|---|---|---|
| `MainActivity.kt` | `java/com/orctiq/app/` | Activity entry point, permission + ViewModel host |
| `LocationService.kt` | `java/com/orctiq/app/` | FusedLocationProviderClient Flow wrapper |
| `LocationViewModel.kt` | `java/com/orctiq/app/` | State holder, `LocationState` data class |
| `HomeScreen.kt` | `ui/screens/` | Full Compose UI (all composables) |
| `Color.kt` | `ui/theme/` | Brand color token definitions |
| `Type.kt` | `ui/theme/` | Typography scale |
| `Theme.kt` | `ui/theme/` | MaterialTheme + dark color scheme |
| `AndroidManifest.xml` | `src/main/` | Permissions, activity declaration |
| `themes.xml` | `res/values/` | AppCompat base theme, window colors |
| `strings.xml` | `res/values/` | App name string resource |
| `libs.versions.toml` | `gradle/` | Centralized dependency version catalog |
| `app/build.gradle.kts` | `app/` | App-level build config, dependency declarations |
| `gradle.properties` | root | AndroidX flag, JVM args, parallel build |
| `gradlew.bat` | root | Windows Gradle wrapper script |
| `app-debug.apk` | `app/build/outputs/apk/debug/` | Installable debug APK (26 MB) |

---

*Orctiq v1.0 — Built with Kotlin 2.0.0 · Jetpack Compose BOM 2024.09.00 · AGP 8.5.2*
