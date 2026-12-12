# Ashika TV — Android TV + LG webOS

**Unified development line: 3.0.0**

The native Android application sources and resources have been consolidated from the primary Ashika TV project. The LG webOS source is maintained under `webos/` with its own IPK workflow.

Ashika TV now brings the native Android TV app and the LG webOS app source together in one repository. They remain separate platform builds because Android APKs cannot run directly on LG webOS.

## Android TV edition

The Android app is the native Jetpack Compose implementation migrated from the main Ashika TV project. It includes:

- TV-first navigation and channel browsing
- M3U/M3U8 playlist import and local playlist library
- Channel search, categories, favorites and recent channels
- XMLTV / EPG guide and programme information
- Media3 playback, fullscreen, track selection and picture-in-picture
- Family profiles, admin tools, channel management and QR/LAN companion utilities
- Stream health diagnostics, playback controls and local preferences
- Remote/D-pad navigation support and landscape TV presentation

**Login/signup:** the app opens directly in local Guest mode. Firebase sign-in and Google sign-in screens are not included in this build. Optional cloud-sync source remains dormant and is not initialized by the app.

## LG webOS edition

The `webos/` folder contains the matching LG webOS app source and feature-parity notes. Build an IPK separately using the LG webOS CLI. Android APK and webOS IPK are different packages and cannot be substituted for each other.

## Build Android APK

Requirements: JDK 17, Android SDK Platform 36 (extension 1), and Gradle 9.3.1.

```sh
gradle --no-daemon assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`

GitHub Actions builds a debug APK on pushes to `main` and manual workflow dispatch. The workflow uploads `ashika-tv-android-debug`.

## Build LG webOS IPK

Use LG webOS CLI and the build workflow in GitHub Actions. Install the generated IPK on the paired LG TV using the webOS developer workflow. This does not install Android on the TV.

## Project boundaries

- `Ashika-tv` is the primary source of the native Android and webOS TV application.
- `Ashika-webos` and `Ashika-Live-TV-Android` contain earlier feature implementations and references; the current Android Compose implementation is preferred over the older Android WebView wrapper.
- `Ashika-play-webos` is a separately branded app and is not folded into Ashika TV.
- Taka Chain, Facebook TV, and the Web3 game remain independent projects.

## Content and privacy

No channel service or stream is guaranteed. Add only playlists and streams you are authorized to access. Availability, DRM, codecs, region rules and provider terms remain controlled by each broadcaster/provider. The app does not bypass DRM or paid access controls.

Cloud sync is disabled in the default Guest startup path. The project is not a production-signed release until an owner-controlled signing key and release process are configured.
