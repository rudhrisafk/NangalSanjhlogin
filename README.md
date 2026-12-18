# Nangal Seva

Community-services Android app for Nangal, Punjab (Seeker, Worker and Admin roles).
Kotlin · Jetpack Compose (Material 3) · Firebase (Auth, Firestore, FCM, App Check) · OSMDroid · Coil.

## Setup
1. Open the project in Android Studio and add your own `google-services.json` to `app/`.
2. Create `local.properties` (never commit it) and add:
   `OPENROUTER_API_KEY=your_key_here`
   (used by the AI assistant and the Translate button).
3. In Firebase console enable Phone Auth and App Check (Play Integrity for release).
4. Publish Firestore rules based on `firestore.rules` **after testing them in the emulator / Rules Playground**.

## Build
- Debug: `./gradlew assembleDebug`
- Release: `./gradlew bundleRelease` (needs signing config)

## Features
Community feed, services marketplace, complaints with timeline, emergency SOS,
blood donors, map, in-app chat, worker ratings and reviews, voice input,
Translate button, Hindi / Punjabi / English, themes and text-size setting.

## Security notes
See `PROJECT_AUDIT.md` for known risks and their status.
