# CampusBuddy — Freshers’ Campus Guide Bot

**CampusBuddy** is a native Android app built with Kotlin and Jetpack Compose that helps first-year college students navigate campus life with a playful pastel Material 3 interface, an AI FAQ guide bot, an interactive campus map, onboarding checklists, daily academics, clubs, and an SOS safety hub.

## Core Features

1. **24/7 Conversational AI Chatbot**
   - Natural-language Q&A powered by Firebase AI Logic, tailored to the student's branch, section, and hosteler vs. day scholar status.
   - Animated quick-reply chips for **Today's Timetable**, **Canteen Menu**, **Bus Timings**, **Exam Cell**, and **Wi-Fi & ERP**.
   - Escalation/human handoff to message a senior mentor or coordinator.
2. **Interactive Campus Navigation & Directory**
   - Pinpointed campus map covering academic blocks, labs, auditoriums, hostels, canteens, ATMs, parking, medical room, and restrooms.
   - Floor-by-floor room finder by room code (e.g., `CS-304`) and GPS-free QR-code indoor wayfinding.
   - Offline-cached room directory for low-signal areas.
3. **Onboarding & Fresher Checklists**
   - Interactive admission and document tracker synced to Cloud Firestore.
   - Day-by-day orientation schedule and first-day essentials guide (attendance, credits, grading, dress code).
4. **Academics & Daily Utilities**
   - Section-wise timetable highlighting the next upcoming class.
   - Searchable faculty & department directory, bus routes, daily canteen/mess menus, and academic calendar.
5. **Student Life, Clubs & Community**
   - Club & society discovery, live announcements feed, and a Lost & Found board using the zero-permission Android Photo Picker.
   - Role-based access for **Guest** (offline 4-tab preview), **Verified Student**, and **Admin / Coordinator** (moderation and escalated query tracking).
6. **Safety, Health & Emergency Hub**
   - One-tap dialer for campus security, medical/ambulance, anti-ragging helpline, hostel wardens, and counseling contacts.

## Tech Stack

- **Language & UI:** Kotlin, Jetpack Compose, Material 3, adaptive `NavigationBar` / `NavigationRail` (`BoxWithConstraints`)
- **Architecture:** MVVM with `ViewModel`, `StateFlow`, `collectAsStateWithLifecycle`, and Navigation Compose
- **Backend & AI:** Firebase Cloud Firestore, Firebase Authentication (Google Sign-In via Jetpack Credential Manager), Firebase AI Logic, Firebase App Check
- **Media & Images:** Coil, Android Photo Picker (`PickVisualMedia`)
- **Build & Tooling:** Gradle (Kotlin DSL), Version Catalog (`gradle/libs.versions.toml`), Secrets Gradle Plugin, KSP
- **Testing:** JUnit, Robolectric, Firebase Firestore Emulator (`firestore.test.js`)

## Project Structure

```text
.
├── .env.example                    # Placeholder documentation for environment configuration
├── app/
│   ├── build.gradle.kts            # App module config, dependencies, and signing setup
│   ├── google-services.json        # Firebase Android client configuration (project-specific)
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/
│       │   ├── MainActivity.kt     # Entry point, App Check init, auth gate, adaptive shell
│       │   ├── data/               # Static data, Firestore repository, AI Logic repository
│       │   ├── firebase/           # App Check, Google Sign-In helper, error mapping
│       │   ├── model/              # Data models and UI state sealed classes
│       │   └── ui/
│       │       ├── components/     # Reusable pastel cards, custom Canvas icons, quick-reply chips
│       │       ├── screens/        # Auth, Guest, Chat, Explore, Guide, Community, Safety/Profile
│       │       ├── theme/          # Color palette, Typography, Shapes, Theme
│       │       └── viewmodel/      # State management and business logic
│       └── res/                    # Drawables, bundled fonts, adaptive icons, strings, XML config
├── firebase-blueprint.json         # Firestore schema reference
├── firebase.json                   # Firestore rules and local emulator configuration
├── firestore.rules                 # Zero-trust Firestore security rules
├── firestore.test.js               # Automated Firestore security rules tests
├── gradle/libs.versions.toml       # Dependency version catalog
└── settings.gradle.kts
```

## Environment Variables & Configuration

This project uses the **Secrets Gradle Plugin** configured to read from `.env` (gitignored) with `.env.example` as defaults.

- **AI API Keys:** **No `GEMINI_API_KEY` is required.** CampusBuddy calls Gemini through **Firebase AI Logic** backed by **Firebase App Check**, avoiding client-side API keys in the APK.
- **Firebase Config Files:** When connecting your own Firebase project, place your `google-services.json` in `app/` and configure `app/src/main/res/values/firebase_applet_config.xml` with your Firestore database ID. Enable **Firestore**, **Authentication (Google Sign-In)**, **App Check**, and **Firebase AI Logic** in the Firebase Console, and register your debug/release SHA-1 and SHA-256 fingerprints.
- **Release Signing (Optional):** Release builds read the following environment variables if you build a signed release artifact:
  - `KEYSTORE_PATH` (defaults to `./my-upload-key.jks`)
  - `STORE_PASSWORD`
  - `KEY_PASSWORD`

> **Security Note:** Never commit `.env`, `debug.keystore`, release keystores, or personal access tokens to version control.

## Prerequisites

- **Android Studio** (recent version supporting AGP and Gradle Kotlin DSL)
- **JDK 11+**
- **Android SDK** (`compileSdk 37`, `targetSdk 37`, `minSdk 24`)
- *(Optional, for Firestore rules tests)* **Node.js** and **Firebase CLI** (`firebase`)

## Running Locally

### Option 1: Android Studio
1. Clone the repository and open the root folder in Android Studio.
2. Let Gradle sync dependencies.
3. Ensure `app/google-services.json` matches your Firebase project (or use the **Browse as Guest** button to explore the offline 4-tab preview without signing in).
4. Select an Android emulator or physical device (API 24+) and click **Run**.

### Option 2: Command Line (Gradle)
Build a debug APK:
```bash
./gradlew :app:assembleDebug
```

Run local JVM unit and Robolectric tests:
```bash
./gradlew :app:testDebugUnitTest
```

### Testing Firestore Security Rules
Start the local Firestore emulator (configured in `firebase.json` on `127.0.0.1:8085`) and run the test suite:
```bash
firebase emulators:start --only firestore
```
In a second terminal:
```bash
FIRESTORE_EMULATOR_HOST="127.0.0.1:8085" node --test firestore.test.js
```

## Web App (Vercel-Ready)

A matching **React + Vite + Tailwind CSS** web edition lives in **`web/`** (with `web/vercel.json`, `web/.env.example`, and `web/README.md`).

To run locally:
```bash
npm --prefix web install
npm --prefix web run dev
```

To deploy on **Vercel**, import this repository in Vercel and set **Root Directory** to **`web`**.

## Notes

- All user-editable inputs are trimmed, blank-checked, and length-bounded before persistence.
- `app/build.gradle.kts` sets `applicationId = "com.aistudio.campusbuddy.qvxkmp"` and `namespace = "com.example"`.
