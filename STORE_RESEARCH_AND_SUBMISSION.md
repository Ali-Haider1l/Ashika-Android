# Ashika TV — competitive UX benchmark and store release plan

Research snapshot: 12 December 2026. This is a focused benchmark of leading products and official platform requirements, not a claim that every app in every regional store was exhaustively inspected. Product names and marks belong to their owners; Ashika TV should use original layouts, artwork and interaction design.

## Products reviewed

| Product / platform | Strong patterns worth learning from | Ashika TV direction |
|---|---|---|
| TiviMate (Google Play) | TV-first layout, M3U / Xtream Codes / Stalker source support, EPG grid, multiple playlists, favourites, catch-up, recording, search, parental controls and multiview | Keep channel and EPG experience fast and remote-first. Add protocol support only after parser, credential storage and playback tests exist. Do not advertise catch-up, recording or multiview until implemented and validated. |
| IPTV Smarters | Unified Live TV, VOD and series organization; EPG, favourites, search, subtitles and parental controls | Keep Live TV prominent; add VOD/series as separate shelves only when lawful metadata and source support exist. |
| Plex Live TV | Responsive guide, featured rows, recently viewed and genre shelves; DVR is tied to supported tuner/server infrastructure | Use featured rows and recent/favourite shelves. DVR requires a real recording backend and storage policy. |
| YouTube TV / modern OTT players | Content-first home, clear live state, player overlay and low-friction return to playback | Prioritise Watch Now, current channel, quick channel switching, visible playback state and a fast return path from guide/details. |
| SonyLIV on LG webOS | Polished OTT reference for content discovery and TV playback; SonyLIV support lists LG webOS 4.x+ | Benchmark general interaction quality, not private artwork, assets, code or exact screen design. Device and region availability still apply. |

Sources:
- TiviMate Google Play: https://play.google.com/store/apps/details?id=ar.tvplayer.tv
- IPTV Smarters overview: https://getiptvsmarters.com/blog/what-is-iptv-smarters-pro-a-complete-guide-to-the-media-player
- Plex Live TV: https://www.plex.tv/tv/
- SonyLIV platform support: https://www.sonyliv.com/faqs
- Live-viewing / EPG design: https://developer.apple.com/design/human-interface-guidelines/live-viewing-apps
- Android TV quality checklist: https://developer.android.com/training/tv/publishing/checklist
- LG webOS self-checklist: https://webostv.developer.lge.com/distribute/app-self-checklist

## Product experience principles

1. **Live-first home:** show last channel / continue watching, a clear Watch Live action, Live Now, Sports, News, Entertainment, Favourites and Recently Watched. Never make users traverse several menus to reach live playback.
2. **Useful EPG:** show channel identity, current programme, progress, next programme and local time. Keep playing video alive while browsing where the platform permits it. Make returning to Now Playing a single obvious action.
3. **Player is the centre:** uncluttered video, readable channel/title overlay, previous/next channel, channel list, subtitles/audio where available, aspect/fullscreen, playback state and diagnostics behind a secondary action.
4. **Fast discovery:** search channel name, group and programme metadata; recent searches, useful empty/error states, favourites and user-created groups.
5. **Remote-first:** every action reachable by D-pad, OK and Back; visible focus; no focus traps; predictable Back stack; number-key tuning and CH+/CH− where hardware reports them. Touch users get touch-sized targets.
6. **Graceful playback failures:** distinguish offline, unsupported format, authorization/DRM, timeout and provider outage; offer retry/next channel without pretending the app can fix a provider-side failure.
7. **Local-first privacy:** playlist credentials stay on-device by default; explain storage; offer export/delete; never upload playlist URLs or tokens without clear opt-in.
8. **Accessible and regional:** legible 10-foot typography, high contrast, Bengali and English strings, consistent time formatting, and no text baked into images.

## Current project baseline (source review)

The unified repository contains a native Jetpack Compose Android app and a separate LG webOS HTML/JavaScript app. The webOS source has channel browsing, favorites/recent, EPG, sports, Toffee helper, playlist tools, stream health, language selection, local backup, family profiles, channel controls and a universal-remote guide. Android has channel browsing, M3U/M3U8 playlist handling, XMLTV EPG, Media3 playback, favourites/recent, playlists, profiles and D-pad/TV presentation.

Ashika TV is a media player and organizer. It does not supply a licensed channel catalogue, broadcaster subscriptions, universal DRM entitlements, guaranteed streams or a cloud EPG feed. Catch-up, DVR/recording, multiview, Xtream Codes and Stalker Portal must not be listed as supported until implementation and provider compatibility tests are complete.

## Release and store publication

### GitHub downloadable builds

- Android debug APK: built by GitHub Actions and signed with the Android debug key for sideload testing. It is not the Play Store upload artifact.
- LG webOS IPK: built by the LG webOS CLI workflow. Developer Mode installation is for testing, not a public LG Apps listing.
- Test on physical target hardware before describing a build as production-ready.

### Google Play / Android TV

Before submission:
- Create/verify the Play Console developer account and app record.
- Produce a signed Android App Bundle (AAB) using an owner-controlled upload key; keep the private key and passwords out of Git.
- Meet current Android TV quality requirements: D-pad navigation, TV launcher metadata, high-resolution unaltered TV screenshots, accurate listing, privacy/data safety declarations and policy compliance.
- From 1 August 2026, Android TV submissions must support 32-bit and 64-bit architectures and 16 KB page sizes where native libraries are included. Recheck current Play Console requirements at upload time.
- Supply privacy policy, support contact, content rating, app access instructions (if applicable), screenshots and store description.
- Do not claim channels, sports rights, subscriptions, recording or DRM support the app does not provide.

Official requirements: https://developer.android.com/develop/adaptive-apps/quality-guidelines/tv-app-quality

### LG webOS LG Apps / Content Store

Before submission:
- Register an Individual Seller or Corporate Seller in LG Seller Lounge and complete required identity/business and payment/tax details.
- Confirm target countries and TV model / webOS version availability. Store listing is subject to regional catalogue and compatibility decisions.
- Prepare the IPK, app icon, launcher/splash artwork, store screenshots, detailed UX scenario and completed mandatory app self-checklist.
- Test selectable controls using D-pad, OK, Back and Magic Remote pointer; test playback, focus restoration, app exit, network loss, empty playlist, invalid URL and target TV memory/performance.
- Submit through Seller Lounge. LG performs pretest, functional test and content test; approval is required before the app appears in LG Apps. Updates may require separate approval.

Official requirements:
- Approval process: https://webostv.developer.lge.com/distribute/app-approval-process
- Seller ecosystem: https://webostv.developer.lge.com/distribute/app-ecosystem
- Mandatory self-checklist: https://webostv.developer.lge.com/distribute/app-self-checklist

## Owner inputs required for actual store publication

The developer must personally control and complete Play Console and LG Seller Lounge accounts, accept platform agreements, provide identity/business details, own signing credentials and submit final legal declarations. No credentials, signing keys or seller-account access are stored in this repository. Builds can be prepared here; store submission and approval require those owner-controlled steps.
