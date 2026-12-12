# Ashika TV — production release readiness

Review date: 12 December 2026
Repository: Ali-Haider1l/Ashika-Android
Scope: Android phone/TV and LG webOS. This document distinguishes source/build evidence from real-device and store approval evidence.

## Current platform baseline

| Platform | Source/build baseline | Distribution status |
|---|---|---|
| Android | Native Jetpack Compose, Media3, M3U/M3U8, XMLTV EPG, local profiles, favourites/recent, PiP and TV/D-pad UI. Android 3.2.0 is proposed in PR #1. | Main currently has 3.0.0 debug APK. PR #1 has a passing test/debug build on an earlier revision; latest CI adds lint and unsigned AAB packaging and must pass before merge. |
| LG webOS | Separate web app, 1920x1080, IPK v9.5.6. | IPK v9.5.6 built and uploaded by GitHub Actions. Physical LG validation and Seller Lounge approval are not complete. |
| Fire TV | Android-compatible APK can be sideloaded where device/API compatibility permits. | No separate Amazon Appstore release or certification. |
| Samsung Tizen / Roku / Apple TV | No native package in this repository. | Not supported; each requires a separate platform implementation and store review. |

## Verified build evidence

- Android PR #1 revision 1098702a650a122e762aeb2444d60190ab266bb5c807484a97816823d9482ba1: GitHub Actions unit tests and debug APK build passed. The artifact is a debug APK, not a Play upload.
- LG webOS run 48917575335: IPK packaging, metadata checks, transpilation checks, IPK contents verification and release publication passed.
- Android 3.0.0 debug APK release: 30,732,545 bytes.
- webOS 9.5.6 IPK release: 2,585,248 bytes.
- A passing CI build does not establish playback quality, remote usability, compatibility with every stream, or store approval.

## Store and legal release blockers

### 1. Content rights and source provenance

The Android repository currently contains first-run logic that seeds third-party channel URLs and automatically fetches external playlists, including FreeHunter, BDIX and IPTV-org lists. It also contains a Toffee page-data extractor that searches public HTML/JSON for stream URLs and can carry provider headers/cookies.

Before a public store release:
- Remove bundled third-party channel URLs and automatic external playlist imports unless Ashika has documented permission to distribute every listed stream.
- Replace page scraping/stream extraction with a provider-authorized API or a link to the official provider app/site. Do not extract session cookies, evade access controls, or bypass DRM/login/paid entitlements.
- Keep Ashika positioned as a player and playlist manager for sources the user is authorized to access.
- Do not advertise Toffee integration, sports streaming rights, catch-up, DVR/recording, multiview, Xtream Codes or Stalker Portal until the exact capability and provider permissions are implemented and tested.

### 2. Android security and privacy

Source review found:
- android:usesCleartextTraffic=true globally permits HTTP traffic. Keep HTTPS as the default and provide a clear per-source warning/consent for user-supplied HTTP playlists.
- Firebase Auth/Firestore dependencies and legacy cloud-sync source remain although startup uses local Guest mode and passes no cloud-sync repository. Remove unused cloud code/dependencies before production, or clearly implement and disclose an opt-in cloud feature.
- Android backup/extraction XML files are still template rules. Decide deliberately whether playlist URLs, credentials, profile data and viewing history are excluded from OS cloud/device backup.
- Playlist URLs and custom headers can contain credentials. Never put them in logs, analytics, crash reports or public diagnostic exports.

### 3. LG webOS security and privacy

Source review found relay credentials and the local administrator PIN hash stored in browser localStorage. These are client-side convenience controls, not robust security boundaries.
- Do not describe the local PIN as tamper-proof parental control.
- Avoid storing reusable relay bearer keys in localStorage; use short-lived, scoped credentials or remove the relay feature from the public build.
- Do not store or forward provider cookies unless the provider explicitly authorizes that integration.
- Add a clear privacy policy and explain local storage, playlist credentials, diagnostics and any network requests.

## Google Play / Android TV release gates

- Build an Android App Bundle (AAB), not only an APK. Google Play requires AAB for TV apps.
- Configure the owner's private upload key using protected CI secrets. Never commit keystores or passwords. The current CI AAB task is unsigned until those secrets are configured; it is a packaging check, not an upload-ready release.
- Current app configuration targets API 36, which meets the current Android 16 target requirement for general Play submissions.
- Validate 32-bit and 64-bit support and 16 KB page-size compatibility for any native libraries, required for TV apps from 1 August 2026.
- Preserve TV launcher icon and banner requirements; the banner must include the Ashika TV name.
- Meet Android TV Tier 3 requirements: stable install/launch, D-pad navigation, Back behavior, focus visibility, overscan-safe layout, correct TV manifest metadata and high-resolution screenshots.
- Target Tier 2 next: baseline profiles, 4K-ready assets, and Cast Connect if a compatible mobile casting flow is implemented.
- Complete Play Console privacy/data safety, content rating, app access, support contact, screenshots, description and policy declarations using the owner's account.

Official references:
- https://developer.android.com/develop/adaptive-apps/quality-guidelines/tv-app-quality
- https://support.google.com/googleplay/android-developer/answer/9844279
- https://developer.android.com/google/play/requirements/target-sdk

## LG Seller Lounge release gates

- Download and complete the current official LG App Self Checklist against the exact submitted IPK. Mark Pass only after the test is observed; use N/A only when genuinely not applicable.
- Test the target LG 32LM636BPTB on its actual webOS version and firmware.
- Test D-pad, OK, Back, Magic Remote pointer, pointer click, wheel scrolling, visible focus, virtual keyboard, color/media keys, Home/Exit behavior and focus restoration.
- Test known-good authorized HLS streams, subtitles, audio tracks, aspect ratio, fullscreen, channel changes, long-duration playback, network loss/recovery, invalid playlists, storage reset and TV power cycles.
- Submit the IPK, accurate screenshots, UX scenario, privacy/legal information and completed checklist through Seller Lounge. LG QA approval is required before LG Apps publication.

Official references:
- https://webostv.developer.lge.com/distribute/app-self-checklist
- https://webostv.developer.lge.com/distribute/app-approval-process

## Feature roadmap to compete with leading IPTV players

### P0 — reliability and release safety
- Remove unauthorized/default channel seeding and provider page scraping.
- Stable playback service/session lifecycle, deterministic retry/backoff and meaningful errors.
- Large-playlist performance: incremental parsing, indexed search, background refresh and cancellation.
- Secure credential handling, export/import controls, clear privacy policy and diagnostic redaction.
- Automated parser, EPG, repository, player-state and UI navigation tests.
- Android TV and LG physical-device test matrix.

### P1 — core player parity
- Multiple playlists with per-source refresh, priority, headers and EPG mapping.
- Xtream Codes API support only for providers and credentials the user is authorized to use.
- Full EPG grid: current/next programme, progress, timezone, search and channel mapping.
- Catch-up only when the provider exposes authorized catch-up metadata and URLs.
- Parental controls with accurate security claims and per-profile restrictions.
- Favorites, hidden groups, custom groups, channel numbers and fast channel zapping.
- Track selection, subtitles, aspect ratio, audio language and playback diagnostics.

### P2 — premium experience
- Optional DVR/recording only where source rights, storage and platform capabilities permit.
- Multiview only where device decoder limits and provider permissions allow.
- Casting / companion remote, QR-based playlist setup and opt-in local network discovery.
- Baseline Profiles, startup/jank instrumentation, low-memory behavior and accessible focus states.
- Localized Bengali/English UI and professional store assets.

## Product truth

No player can guarantee a stream is online, legal, compatible or high quality. Those properties depend on the broadcaster, source authorization, network, codecs, DRM and device. Ashika should compete through excellent playback, navigation, privacy, EPG and reliability—not through bundled unauthorized channels or claims that cannot be verified.

## CI failure diagnosis and correction

The Android 3.2.0 quality workflow initially failed at `lintDebug`, not at Kotlin compilation or unit tests. The job log identified Picture-in-Picture platform APIs in `PipHelper.kt` being called while the app supports minSdk 24; the relevant Activity/PiP parameter APIs require Android 8.0 (API 26). The helper now explicitly checks API 26 before entering API-specific methods annotated with `@RequiresApi(26)`. Android 7.0/7.1 devices retain ordinary fullscreen playback instead of invoking unsupported PiP APIs. The same change set removes two Kotlin compiler warnings (RTL auto-mirrored playlist icon and redundant non-null assertion). CI must re-run against the latest PR head before this correction is considered verified.
