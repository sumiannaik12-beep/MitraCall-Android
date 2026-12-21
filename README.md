# Mitra Call

An Android-native dialer foundation with a clean, iOS-inspired interface.

## Technology
- Kotlin
- Jetpack Compose + Material 3
- Android Gradle Plugin 8.9.1
- Kotlin 2.1.10
- Android min SDK 29 / target SDK 35

## Current milestone
**Phase 3 — phone data and dial hand-off.** The app now requests Contacts and Call Log access only when the related tab is opened, displays phone contacts and recent call entries, and opens Android's system dialler with a selected or typed number. The call action intentionally uses `ACTION_DIAL`, so the user confirms the call in the system dialler. Native in-app calling, incoming-call UI, `InCallService`, call screening, and default-dialer role integration are still pending.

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
