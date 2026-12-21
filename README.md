# Mitra Call

An Android-native dialer project with a clean, iOS-inspired interface.

## Current milestone
**Phase 5 — in-call UI and Telecom controls (implementation committed; build/device validation pending).** Added a call-state bridge, Compose in-call screen, and basic answer, reject, end, mute, speaker, and DTMF controls. Android may restrict launching an activity from the background, so incoming-call presentation must be validated on supported Android versions and OEM devices. This phase is not yet certified as a complete replacement dialer.

## Latest stability fix
- The in-call screen now waits for the first real Telecom call-state update before treating a missing state as a removed call, preventing the activity from closing immediately during startup.

## Dual-SIM visibility
- The in-call state now reads the active call's PhoneAccount label from Android Telecom and displays it on the call screen when the device/provider supplies one. This is an identification aid, not a manual SIM selector; outgoing SIM selection remains controlled by Android/OEM dialer settings.

## Features in the project
- Home, keypad, contacts, and recent-call screens.
- Contacts and call-log permission handling.
- Android ROLE_DIALER consent request.
- Telecom InCallService and an in-call UI foundation.

## Build
Open in Android Studio with JDK 17 and allow Gradle sync. Build the app using the debug variant.

## Important
The app does not silently take over calling. Android's system role prompt requires user approval. Device/SIM testing is still required, including incoming calls, dual-SIM selection, Bluetooth audio, emergency-call behavior, and background activity restrictions.

## Caller identification
- During an active call, Mitra Call checks the saved contacts on-device (only when Contacts permission is already granted) and displays the matching contact name with the phone number. If permission is not granted or there is no match, the number remains visible.
