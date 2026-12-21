# Mitra Call

An Android-native dialer foundation with a clean, iOS-inspired interface.

## Technology
- Kotlin
- Jetpack Compose + Material 3
- Android Gradle Plugin 8.9.1
- Kotlin 2.1.10
- Android min SDK 29 / target SDK 35

## Current milestone
**Phase 2 — premium Compose interface.** Includes a home dashboard, bottom navigation, keypad styling, and placeholder states for recents, contacts, and favourites. The keypad UI is still a prototype. Real SIM calling, live contacts, call history data, in-call controls, and default-dialer role integration are not implemented yet.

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
