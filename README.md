# Mitra Call

An Android-native dialer foundation with a clean, iOS-inspired interface.

## Technology
- Kotlin
- Jetpack Compose + Material 3
- Android Gradle Plugin 8.9.1
- Kotlin 2.1.10
- Android min SDK 29 / target SDK 35

## Current milestone
**Phase 4 — default dialer integration foundation.** The app now declares an Android `InCallService` and includes a Home-screen action that opens the system `ROLE_DIALER` consent flow. Contacts and call history remain available, and the keypad still hands off through `ACTION_DIAL`. This is an integration foundation only: a complete in-call screen, call controls, incoming-call presentation, call screening, and device/SIM validation are still pending. The user must approve the system role request; the app cannot silently become the default dialer.

## Open and build
1. Clone this repository.
2. Open the project folder in Android Studio (JDK 17 recommended).
3. Let Gradle sync.
4. Run the `app` configuration on an Android device or emulator.

If Android Studio asks to create/download a Gradle wrapper, allow it or generate one with the Gradle installation available on your machine.

## Android dialer notes
Becoming the default dialer requires a correctly implemented `InCallService`, required manifest declarations, and the user's explicit approval through Android's `ROLE_DIALER` flow. This starter is not yet eligible to replace the system dialer. Emergency calling remains governed by Android/system behavior.

## Project structure
```
MitraCall/
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       └── java/com/mitra/call/MainActivity.kt
├── build.gradle.kts
├── gradle.properties
└── settings.gradle.kts
```
