# Ashika-Android Complete Feature Expansion

Status: approved product scope; implementation is staged. This document is not a claim that these features are already implemented.

## Non-negotiable project rules

- Preserve the existing Android Jetpack Compose, Room, Media3, playlist, EPG, profile, favourites, recents, Sports Hub, diagnostics, PiP and D-pad flows.
- Keep local Guest mode as the default. No mandatory account, Firebase startup, telemetry, or cloud dependency.
- Do not bundle channel feeds, scrape provider pages, extract protected stream URLs, bypass DRM, defeat paid access, or imply that Ashika supplies broadcast rights.
- Any provider-specific feature must use an authorized API/account and must be opt-in.
- Recording, catch-up, downloads, multiview, casting and OTT integrations are capability-gated: expose only when the provider, content rights, Android version and hardware support them.
- Store credentials with Android Keystore-backed encryption; redact secrets from logs and diagnostics.
- Bengali-first UX with English support; retain accessible touch, keyboard, remote and D-pad navigation.
- Never commit API keys, signing keys, passwords, tokens, or personal playlist URLs.
- APK/AAB/IPK assembly, signing, release tagging, upload and publishing are explicitly out of scope until the owner authorizes them.

## Feature catalogue

### A. Live TV and discovery
- Fast channel switching with bounded retry/backoff and visible failure reasons.
- Channel number entry, channel-up/down, recent-channel return and customizable channel groups.
- Channel logos, favourites, pinned channels, custom ordering and category filters.
- Mini-player, fullscreen, system PiP and in-app PiP.
- Universal search across channels, programme guide and locally imported media.
- Fuzzy and multilingual search, optional speech input, search history and filters.
- Smart Discovery recommendations based only on local viewing preferences unless the user opts into a service.

### B. Guide and reminders
- Now/next and multi-day XMLTV guide, programme detail pages and timeline navigation.
- EPG source management, channel mapping, timezone handling and stale-data warnings.
- Programme search, favourites, watch reminders and optional notification scheduling.
- Show programme artwork only when valid metadata is supplied.

### C. Player and reliability
- Media3 playback profiles for supported HLS/DASH/progressive streams.
- Track selection, subtitle selection, subtitle/audio delay where supported, aspect ratio and playback speed.
- Resume position for on-demand files; keep-screen-awake while actively playing.
- Playback diagnostics: network, buffering, resolution, codec, dropped frames, HTTP/decoder errors.
- Stream Doctor: safe connectivity checks, retry suggestions and clear provider-vs-device error guidance.
- Adaptive retry and network-change handling without infinite reconnect loops.
- Device capability detection and hardware/software decoder fallback only where supported.
- Optional audio normalization and frame-rate matching when the platform supports them.

### D. Personal media library
- User-selected local folders and files through Android's Storage Access Framework.
- Movie/series folders, posters and metadata supplied by the user or an authorized metadata provider.
- Seasons/episodes, watchlist, recently watched, resume, sorting and filters.
- Local subtitle files and subtitle search/import from user-selected sources.
- Offline downloads only for files the user owns or is authorized to download; storage quota and cleanup controls.

### E. Sports Centre
- Cricket and football schedules, live scores, standings, match detail and notifications.
- Ball-by-ball/commentary only where an authorized data source provides it.
- Configurable data providers and transparent attribution, quota and freshness indicators.
- Broadcaster links only; no stream scraping or unauthorized retransmission.

### F. Ashika assistant and voice
- Optional connection to the user's Ashika AI service; no embedded secret or hard-coded endpoint credential.
- Voice search and hands-free navigation with Bengali and English recognition.
- Spoken responses through Android TTS, with voice/language/rate selection and clear stop control.
- Assistant can search local channels, explain player errors and guide settings.
- AI recommendations are opt-in; local search/navigation must work without AI or internet.

### G. Household and profiles
- Multiple local profiles, per-profile favourites and history.
- Profile-specific home layouts and accessible simplified mode.
- No hidden surveillance or remote monitoring.

### H. Multi-device and sharing
- QR-based local network pairing and phone-as-remote controls.
- Local network playlist transfer and encrypted export/import.
- Optional encrypted backup/sync only after the user configures a service and consents.
- Never expose playlist credentials in QR codes, URLs, logs or LAN endpoints.

### I. Home dashboard and integrations
- Customizable home dashboard with clock, weather, sports and recently played cards.
- Weather is optional and requires a configured data source/location permission or manual location.
- Android widgets, notifications, shortcuts and app links.
- Chromecast/cast targets, Android Auto, Wear OS, Google Assistant and Android TV integrations only where platform APIs and device support permit.
- Companion controls must use explicit pairing and authenticated local transport.

### J. Personalization and accessibility
- Theme presets, accent colours, font scaling, density and configurable home layout.
- Bengali and English translations, with additional languages only when translations are complete.
- Screen-reader labels, contrast, focus visibility, large touch targets and complete D-pad traversal.
- Respect system language, dark mode, reduced motion and font scale.

### K. Utility and media tools
- Local radio stations supplied by the user.
- Local music and photo/video gallery using user-selected files.
- Basic file browser limited to user-granted storage locations.
- Subtitle editor/viewer and media metadata inspector.
- Emergency recovery: clear cache, reset UI preferences, export diagnostics and restore a local backup.
- App Health Score based on local diagnostics, not user tracking.

### L. Privacy, security and maintenance
- Privacy centre showing stored data, permissions, backup status and deletion/export controls.
- Keystore-backed credential encryption, secure defaults, redacted logs and explicit network permissions.
- Local-first data model; cloud sync remains disabled until configured and enabled by the user.
- Diagnostics bundle excludes passwords, tokens, playlist URLs with credentials and personal identifiers.
- Update checker must verify release metadata and explain installation permissions; never silently install.
- Automated tests for parsers, repository logic, navigation, player state, persistence, privacy and error recovery.

## Delivery sequence

### Phase 0 — Foundation and safety
Audit current code and dependencies; map existing feature coverage; define module boundaries and capability flags; establish regression tests; verify backup, credential and logging policies. No packaging.

### Phase 1 — Core TV quality
Finish channel discovery, player stability, EPG, reminders, search, playlist management, favourites, profile separation and diagnostics.

### Phase 2 — Media and household
Add local media library, watchlists/resume, local radio, gallery and utility tools. Parental controls and Kids Mode are explicitly excluded at the owner's request.

### Phase 3 — Sports and assistant
Add configurable sports data providers, voice search, Bengali/English assistant UX and optional Ashika AI integration.

### Phase 4 — Connected ecosystem
Add authenticated local remote/pairing, optional encrypted backup, widgets, notifications, casting and supported platform integrations.

### Phase 5 — Premium polish and release readiness
Accessibility, performance, battery/memory profiling, security review, device matrix testing and documentation. Release builds remain blocked until explicit owner approval.

## Implemented on `feat/complete-feature-expansion`

- M3U playlist export and local diagnostics for malformed URLs, insecure HTTP and missing metadata.
- Local media centre for user-selected videos, audio and photos, with a separate Media3 player.
- Local SRT/WebVTT subtitle attachment for selected video playback.
- Password-derived AES-256-GCM encrypted backup/restore for channel records, playlist URLs and request headers; restore merges records.
- Bounded Media3 buffer tuning and reduced back-buffer retention.
- Parental controls and Kids Mode are excluded.

These modules have source and unit tests; the test-only CI workflow is running. Device-level playback and restore verification remains required.


### Known limitations and release blockers

- The local library is user-selected SAF media, not a full automatic scanner or season/episode manager. Resume tracking and metadata management are not implemented.
- Subtitle support attaches one selected SRT/WebVTT file to the next local video; it is not a subtitle editor, online search, or delay/offset tool.
- The photo gallery shows user-selected image previews; it is not a full photo/video editor.
- Local audio playback is screen-scoped and does not continue in a foreground music service after leaving Media Centre.
- Encrypted backup currently contains channel records and playlist records/URLs/request headers only. It does not include EPG data, profiles, profile-specific favourites/history, app settings, or local-media URI selections.
- Playlist request headers are still stored in the app-private Room database as JSON. Export files are encrypted, and Android system backup is disabled, but database-level Keystore encryption is not implemented.
- Room currently uses destructive fallback when a schema migration is missing. Do not change the database schema/version until explicit Room migrations are added; otherwise an upgrade can erase local database data.
- Buffer tuning is a configuration change, not a verified fix for every provider/network. Device playback, subtitle, backup/restore, lifecycle, and memory testing are still required on physical Android devices.
- The relay validates allowlisted hosts and public address ranges, but DNS is resolved again by the HTTP client; pinning the validated DNS address is still a security hardening task.

The Android package workflow now runs package/release jobs only for explicit `android-v*` tags. The webOS IPK workflow is manual-dispatch only. Pull-request validation runs tests/lint/syntax checks and does not package APK/AAB/IPK files.

## Acceptance criteria for every feature

1. Has a real user flow, not a decorative/inert button.
2. Has loading, empty, error, offline and permission-denied states.
3. Has unit tests for business logic and regression tests for existing behavior.
4. Does not require an account or network unless the feature genuinely needs one.
5. Has privacy, accessibility and device-capability checks.
6. Is documented with prerequisites, limitations and user controls.
7. Does not trigger APK/AAB/IPK packaging or publishing without separate owner authorization.
