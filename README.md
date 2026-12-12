# Ashika TV — Android TV + LG webOS

**Android app version: 3.4.0**  
**LG webOS IPK version: 9.6.0**

The native Android app and LG webOS app are maintained together but built separately: Android APKs do not run on LG webOS.

## Android TV edition

The native Jetpack Compose app includes channel browsing, user-supplied M3U/M3U8 playlist import, Sports Hub, search/categories/favourites/recent channels, XMLTV EPG, Media3 playback with bounded network reconnect attempts and a foreground MediaSessionService, fullscreen, track selection, picture-in-picture, profiles, admin tools, QR/LAN utilities, diagnostics and TV/D-pad presentation. Ashika does not bundle third-party channel feeds or scrape provider pages for stream URLs.

The app opens directly in local Guest mode. Firebase sign-in and Google sign-in screens are not part of the active startup experience. Legacy cloud-sync source remains in the repository and must not be represented as an enabled end-user account feature.

## LG webOS edition

The webos folder contains the LG webOS app. It includes live channel browsing, playlists, EPG, favourites/recent, player controls, sports helpers, stream health, local backup and a remote-control guide. The webOS build bundles original Ashika artwork and fonts and is packaged as an IPK.

## Builds and downloads

- Android debug APK: GitHub Actions builds the APK for sideload testing. It is debug-key signed and is **not** a Google Play upload bundle.
- Android release AAB: CI builds an unsigned App Bundle to validate Play packaging. It becomes upload-ready only after configuring the owner's private Play upload key through protected GitHub Actions secrets; never commit signing keys.
- LG webOS IPK: GitHub Actions packages the IPK and publishes the versioned webOS release. Install through LG Developer Mode for testing.
- Releases: https://github.com/Ali-Haider1l/Ashika-Android/releases
- Workflows: https://github.com/Ali-Haider1l/Ashika-Android/actions

## Store publication

See [STORE_RESEARCH_AND_SUBMISSION.md](STORE_RESEARCH_AND_SUBMISSION.md) for the product benchmark, current platform quality requirements, required listing materials and LG Seller Lounge / Google Play submission steps.

A downloadable GitHub build is not the same as a store-approved app. Google Play requires a properly signed Android App Bundle and platform declarations. LG Apps requires Seller Lounge registration, submission documents and LG QA approval. The account owner must complete those steps using their own seller accounts and signing keys.

## Project boundaries

- Ashika-tv is the primary Ashika TV source.
- Ashika-webos and Ashika-Live-TV-Android are earlier references; the current Android Compose implementation is preferred over the old Android WebView wrapper.
- Ashika-play-webos is a separately branded app and is not folded into Ashika TV.
- Taka Chain, Facebook TV and the Web3 game remain independent projects.

## Content, rights and privacy

Ashika TV is a media player and playlist organizer, not a broadcaster or channel provider. Add only playlists and streams you are authorized to access. Availability, DRM, codecs, region rules and provider terms remain controlled by each broadcaster/provider. The app does not bypass DRM or paid access controls. Do not claim catch-up, recording, multiview or premium OTT entitlements unless those functions and rights are genuinely implemented.
