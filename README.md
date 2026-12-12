# Is It Chrue?

**Is It Chrue?** is a native Android application built with **Kotlin**, **Jetpack Compose**, **Material 3**, **CameraX**, and **Firebase AI Logic (Gemini)** for **ITMSD 1 Final Project (DOrSU, AY 2026–2027)**.

It helps students, parents, and community members scan social media posts, printed announcements, scholarship offers, payment requests, and disaster advisories directly with their phone camera to evaluate credibility, read extracted OCR text, review warning signs, and verify claims against credible sources—so everyone can **Think Before They Share**.

---

## Core Features

- **Live Camera Scanning & On-Device OCR (`SCAN POST`)**:
  - Uses **CameraX** (`PreviewView` + `ImageCapture`) with runtime `CAMERA` permission handling, a framing reticle, torch/flash toggle, camera flip (back/front), and EXIF orientation correction.
  - Automatically extracts readable text on-device using **Google ML Kit Text Recognition (`16.0.1`)**, checks image sharpness/text completeness for blurry or partial scans, and lets users **review and edit the extracted OCR text** before starting the fact-check.
- **Two-Stage Live Web-Grounded AI Fact-Checking**:
  - **Stage 1 (Live Web Investigation)**: Runs Gemini (`gemini-3.8-flash`) via **Firebase AI Logic** with **`Tool.googleSearch()`** to extract the main claim & entities (names, dates, locations, organizations), search live credible news, official government websites, and fact-checking portals, check outdated/out-of-context/recycled visuals, and compare supporting vs. contradicting evidence.
  - **Stage 2 (Structured Evidence Synthesis)**: Produces strict structured JSON with:
    - **LIKELY TRUE**, **POTENTIALLY FAKE**, **MISLEADING**, or **UNVERIFIED**
    - **AI Confidence Estimate** (High/Medium/Low, transparently explained as an estimate and not proof)
    - **Supporting Evidence**, **Contradicting Evidence**, **Important Red Flags**, and **Verified Sources** populated strictly from real Google Search `groundingMetadata` links (never hallucinated citations)
    - Interactive **Before You Share** checklist, recommended action, and **Scan Another Post** button
- **Local Persistence**:
  - **Room SQLite** (`AppDatabase` v3 with `MIGRATION_1_2` and `MIGRATION_2_3`) stores saved scan history, verdicts, confidence estimates, OCR text, evidence, verified sources, and thumbnails with search and category filtering.
  - **Jetpack DataStore Preferences** persists selected language (**English**, **Tagalog**, **Bisaya**) and onboarding state.
- **Additional Built-In Tools**:
  - Paste text from clipboard + Android `ACTION_SEND` Share Target support.
  - 4 local Davao Oriental / Philippine sample scenarios for quick testing (`Load Text` & `Sample Scan`).
  - Official Verification & Red Flag Guide (DOrSU, PAGASA, NDRRMC, DOH, CHED, DepEd, BSP, PNP ACG).
  - Native **Warn My GC** Android share sheet & Copy Warning actions.

---

## Tech Stack & Requirements

| Layer | Technology |
| --- | --- |
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 (Deep Navy Blue + Matcha-inspired layout, Poppins font) |
| Minimum SDK | Android 8.0 (API 26) |
| Target / Compile SDK | Android 16 (API 36) |
| Camera | AndroidX CameraX (`1.5.0`) |
| On-Device OCR | Google ML Kit Text Recognition (`16.0.1`) |
| AI & Live Search Grounding | Firebase AI Logic (`gemini-3.8-flash` + `Tool.googleSearch()`) + Firebase App Check |
| Local Storage | Room SQLite (`2.7.0`, v3) + DataStore Preferences (`1.1.7`) |
| Navigation | Navigation Compose (`2.8.9`) |
| Image Loading | Coil Compose (`2.7.0`) |

---

## Project Structure

```text
IsItChrue/
├── .env.example                        # Environment variable reference (no private keys)
├── .gitignore                          # Git exclusions (.env, debug.keystore, build artifacts)
├── .vscode/                            # VS Code workspace settings & recommended extensions
├── build.gradle.kts                    # Root Gradle configuration
├── settings.gradle.kts                 # Project settings (rootProject.name = "IsItChrue")
├── gradle/libs.versions.toml           # Centralized Gradle Version Catalog
└── app/
    ├── build.gradle.kts                # App module dependencies, SDK config, KSP & Google Services
    ├── google-services.json            # Firebase project configuration (AI Logic & App Check)
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml     # INTERNET & CAMERA permissions, ACTION_SEND intent filters
        │   ├── res/                    # Adaptive launcher icon, Poppins font, strings, Firebase config
        │   └── java/com/example/
        │       ├── MainActivity.kt     # Single-activity entry point + App Check wiring
        │       ├── ai/                 # AppCheckConfig & FirebaseGeminiAnalyzerService
        │       ├── data/               # ImageBitmapLoader (EXIF), ScanJsonSerializer, Sample providers
        │       ├── database/           # Room AppDatabase (v2), ScanHistoryDao, ScanHistoryEntity
        │       ├── model/              # FactCheckVerdict, CredibleSource, ScanModels, LocalizedStrings
        │       ├── navigation/         # AppNavigation & route definitions
        │       ├── repository/         # ScanRepository & SettingsRepository
        │       ├── settings/           # DataStore SettingsDataStore
        │       └── ui/
        │           ├── components/     # BrandLogo, FloatingBottomNavBar, RedFlagMeter (Verdict Card)
        │           ├── screens/        # Welcome, Scan, CameraScanner, Result, History, Settings, VerifyGuide, AboutPrivacy
        │           ├── theme/          # Deep Navy + Matcha Color, Theme, and Poppins Type definitions
        │           └── viewmodel/      # MainViewModel
        └── test/java/com/example/      # JVM unit tests & Robolectric tests
```

---

## Local Setup & Running in Visual Studio Code (VS Code)

### 1. Prerequisites
Install the following on your machine before opening the project in VS Code:
1. **JDK 17 or JDK 21** (set `JAVA_HOME` in your system PATH).
2. **Android SDK** (API 36 platform + Android SDK Build-Tools + Android SDK Platform-Tools for `adb`). Set `ANDROID_HOME` (or `ANDROID_SDK_ROOT`) to your Android SDK directory.
3. **Gradle** (or open once in Android Studio to generate/sync wrapper scripts if desired).
4. **Visual Studio Code** with the recommended extensions listed in `.vscode/extensions.json`:
   - Kotlin Language (`fwcd.kotlin` or `mathiasfrohlich.kotlin`)
   - Gradle for Java (`vscjava.vscode-gradle`)
   - XML (`redhat.vscode-xml`)

### 2. Open the Extracted Project in VS Code
1. Extract the downloaded ZIP archive into a folder (for example, `IsItChrue/`).
2. Open **VS Code** → **File → Open Folder...** → select the extracted `IsItChrue` folder.
3. Accept the prompt to install recommended workspace extensions.

### 3. Environment Variables & API Key Security
- This project uses **Firebase AI Logic** with **Firebase App Check** attestation, so **no Gemini API key is hardcoded** in source code, GitHub, or the APK.
- See `.env.example` for documentation. Do **not** commit `.env`, `debug.keystore`, or any private credentials to GitHub.
- Ensure `app/google-services.json` and `app/src/main/res/values/firebase_applet_config.xml` remain in place for Firebase AI Logic connectivity.

### 4. Build, Test, and Run on an Android Phone (from VS Code Terminal)
Open the integrated terminal in VS Code (`Ctrl + ~` / ``Ctrl + ` ``) and run:

```bash
# 1. Verify compilation and assemble a standalone installable Debug APK
gradle :app:assembleDebug

# 2. Run pure JVM unit tests (verdicts, localization, categories, sample cases)
gradle :app:testDebugUnitTest --tests com.example.ScanLogicUnitTest

# 3. Connect an Android phone via USB (with USB Debugging enabled) and install
adb install -r app/build/outputs/apk/debug/app-debug.apk

# 4. Launch the app on the connected device
adb shell am start -n com.aistudio.isitchrue.kxpqzm/com.example.MainActivity
```

> **Tip**: You can also open the exact same extracted folder directly in **Android Studio** and click **Run** to build, inspect Compose Previews, or deploy to a physical Android device or emulator.

---

## Standalone APK Output

After running `gradle :app:assembleDebug`, your installable APK is generated at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

The installed APK runs completely standalone on an Android 8.0+ phone without requiring a local development server.
