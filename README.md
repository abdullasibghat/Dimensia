# Memorelle

**A stage-aware Android mobile app (Kotlin + Jetpack Compose) that helps family caregivers support a person with Alzheimer’s disease.**

> **Disclaimer:** Memorelle supports daily routines, cognitive engagement, and wandering safety. It does **not** diagnose, treat, or cure dementia.

---

## Core Features

- **Caregiver-Owned Patient Profile & Consent (`MemorelleDbHelper`)**
  - Offline-first SQLite storage for patient profile, medications, abilities/limits, emergency contacts, versioned consent records, and family co-caregiver roles.
- **Stage Assessment Questionnaire (`StageAssessmentEngine`)**
  - Caregiver-rated questionnaire in **English**, **Roman Urdu**, and **Urdu** that computes an *estimated stage* (`Mild`, `Moderate`, `Moderate-Severe`). Stage updates are never automatic and always require caregiver confirmation.
- **Daily Routine & Familiar-Voice Reminders (`CareHomeScreen`)**
  - Stage-matched daily schedule with localized titles (`English`, `Roman Urdu`, `اردو`) and familiar-voice reminder indicators.
- **PIN-Locked Patient Mode & Stage-Matched Games (`PatientModeScreen`)**
  - Distraction-free, large-text accessible Patient Mode locked by a caregiver PIN (default `1234`), featuring:
    - *Familiar Faces & Names*
    - *Daily Word & Object Recall*
    - *Photo Memory Match*
    - *Reminiscence Corner* (family photos, voice notes, classic songs)
- **Multilingual Behaviour Logging (`MultilingualBehaviourExtractor`)**
  - Parses free-text caregiver notes in **Urdu**, **Roman Urdu**, and **English** into structured behaviour types, time-of-day, trigger tags, and severity levels, plus quick-tap logging.
- **Explainable Adaptive Rule Engine (`AdaptiveRuleEngine`)**
  - Suggests small-step game difficulty adjustments based on accuracy, response time, and distress flags — requiring explicit caregiver approval, edit, or rejection. Surfaces *possible triggers* and flags sustained decline for a clinic visit.
- **Distance-Based Safe-Zone Monitoring (`SafeZoneMonitor`)**
  - Configurable radius (in meters) with Haversine distance evaluation, alert delay measurement, battery tracking, and wandering event log.
- **Doctor Visit PDF Report & Narrow Caregiver Assistant (`DoctorPdfReportGenerator`, `CaregiverAssistantEngine`)**
  - Generates a shareable clinic summary PDF via native Android `PdfDocument` + `FileProvider`, and provides a profile-grounded caregiver guidance assistant that refuses medical diagnosis or prescribing.

---

## Tech Stack

- **Language:** Kotlin 2.1.10
- **UI:** Jetpack Compose + Material 3
- **Storage:** Local SQLite (`SQLiteOpenHelper`)
- **PDF Generation:** Android `PdfDocument` + `FileProvider`
- **Build System:** Gradle 9.3.0 / Android Gradle Plugin 8.9.1 (`compileSdk = 36`, `minSdk = 26`)

---

## Project Structure

```text
app/src/main/java/com/memorelle/app/
├── MainActivity.kt                  # 5-tab Caregiver navigation + PIN-locked Patient Mode
├── data/
│   ├── local/MemorelleDbHelper.kt   # Offline SQLite schema & CRUD
│   └── sample/SampleCareData.kt     # Starter profile, routines, logs & reminiscence
├── domain/model/Models.kt           # Domain models & enums
├── engine/
│   ├── StageAssessmentEngine.kt     # Multilingual stage questionnaire
│   ├── AdaptiveRuleEngine.kt        # Explainable difficulty & trigger rules
│   ├── MultilingualBehaviourExtractor.kt # Urdu / Roman Urdu / English NLP parser
│   ├── DocumentExtractionEngine.kt  # Prescription / note field extraction
│   ├── CaregiverAssistantEngine.kt  # Guardrailed caregiver guidance assistant
│   ├── SafeZoneMonitor.kt           # Distance geofence & battery/delay logger
│   └── DoctorPdfReportGenerator.kt  # Clinic summary PDF generator
└── ui/
    ├── MemorelleViewModel.kt        # State management
    ├── theme/Theme.kt               # Material 3 color scheme
    └── screens/                     # CareHome, PatientMode, BehaviourLog, SafeZone, InsightsProfile
```

---

## Building & Running

1. Open the project in **Android Studio** and let Gradle sync.
2. Run on an Android emulator or physical device (Android 8.0+ / API 26+).
3. Or build the debug APK from the command line:
   ```powershell
   .\gradlew.bat assembleDebug
   ```
   Output APK: `app/build/outputs/apk/debug/app-debug.apk`

---

## Demo Video

- [Watch App Screen Recording (`Screen_recording_20261207_194851.webm`)](https://github.com/abdullasibghat/Dimensia/releases/tag/v1.0.0) *(hosted in GitHub Releases due to GitHub's 100 MB git push limit)*

