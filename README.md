# LAST CHANCE — Free Fire India Community Esports Android App

Native Android application built with Kotlin, Jetpack Compose, Material 3, Firebase Authentication (Google Sign-In via Jetpack Credential Manager), and Cloud Firestore using MVVM architecture.

## Project Highlights

- **Player Application**:
  - Animated Splash Screen with the LAST CHANCE brand emblem
  - Google Sign-In & Free Fire player onboarding (In-Game Name + Free Fire UID + editable profile)
  - Home Dashboard (Featured tournaments, active/upcoming matches, announcements, recent winners, quick navigation)
  - Solo, Duo & Squad free-entry tournaments with non-cash recognition rewards
  - My Tournaments with entry approval status, match schedule, and protected Private Room ID & Password vault (unlocked strictly for approved players)
  - Admin-verified Leaderboard, Top 3 Podium, Winners & Match History, Achievement Badges, and Career Statistics
  - Real-time Notifications feed and local push alerts

- **Admin Dashboard (Role-Gated)**:
  - Role-based access verified by Firebase Authentication and Cloud Firestore security rules (`admins/{uid}`)
  - Create, edit, and delete Solo / Duo / Squad tournaments
  - Approve or reject player registrations (automatically updates open slots and notifies players)
  - Publish protected Room ID & Password to approved registrants
  - Enter verified kills, placements, total points, and achievement badges; publish leaderboard and announce winners
  - Manage app announcements, send targeted/broadcast player notifications, view tournament history, and manage staff admin roles

## Firebase Configuration

- `app/google-services.json` and `app/src/main/res/values/firebase_applet_config.xml` are provisioned for the project.
- `firestore.rules` enforces zero-trust schema validation, player data isolation, admin RBAC, and private room credential protection.
- If exporting to a separate Firebase project later, place your project's `google-services.json` in `app/`, enable Google Sign-In in Firebase Authentication, add your debug/release SHA-1 and SHA-256 fingerprints, and deploy `firestore.rules`.
- If you also add Firebase Storage for custom user-uploaded banners later, enable Storage in the Firebase console and add `firebase-storage` to `app/build.gradle.kts`.

## Generating a Signed Release APK / AAB

### Option 1: Using AI Studio
Open the AI Studio settings menu to export the source ZIP or generate a signed APK/AAB directly.

### Option 2: Using Android Studio
1. Open the project root in **Android Studio**.
2. Go to **Build -> Generate Signed App Bundle / APK...**
3. Choose **APK** (or **Android App Bundle** for Google Play), click **Next**.
4. Select or create a release `.jks` keystore (`keyAlias`: `upload`, plus your keystore and key passwords).
5. Select the **release** build variant and click **Create**.
6. Register your release keystore's SHA-1 and SHA-256 certificates in the Firebase Console under Project Settings -> Android App so Google Sign-In works in release builds.

### Option 3: Command Line (Gradle)
Set signing environment variables (`KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD`) and run:
```bash
gradle :app:assembleRelease
```
The signed APK will be output to `app/build/outputs/apk/release/app-release.apk`.
