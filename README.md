# Ashika TV for Android TV

**Current development version: 2.0.0**

Ashika TV is an Android TV-style IPTV player project for Android TV devices and HDMI streaming boxes connected to televisions, including LG webOS televisions used as an external display.

> **Important:** An Android APK cannot be installed directly on an LG webOS television. LG webOS requires a webOS application package (.ipk). This Android project is intended to run on a separate Android TV / Google TV device connected to the LG TV by HDMI. See [LG's explanation](https://www.lg.com/ca_en/support/product-support/troubleshoot/help-library/cs-CT52001643-20153621642276LST/).

## Version 2.0.0 updates

- Fixed the player view sizing so the video surface fills the main viewing pane.
- Improved the television interface spacing and live-channel labels.
- Improved playlist request handling with redirect support and clearer HTTP error reporting.
- Updated the app version metadata to 2.0.0.

## Current implementation

- Landscape-first interface designed for television screens.
- D-pad / remote-friendly channel buttons.
- M3U and M3U8 playlist URL loading.
- Basic EXTINF channel-name parsing.
- Media3 / ExoPlayer playback for supported network streams.
- Remembers the last playlist URL locally.
- GitHub Actions workflow builds a debug APK and uploads it as an artifact.

## Build

Requirements: JDK 17, Android SDK Platform 35, and Gradle 8.9.

Run:

    gradle assembleDebug

APK output: app/build/outputs/apk/debug/app-debug.apk

You can also push to main or manually run the Build Ashika TV Android workflow under GitHub Actions. Download the ashika-tv-android-debug artifact from the completed run.

## Install

Install the APK on a compatible Android TV / Google TV device or Android streaming box. Connect that device to the LG television using HDMI, then select the matching HDMI input on the TV.

## Add a playlist

1. Launch Ashika TV.
2. Choose Add playlist.
3. Enter a direct HTTP or HTTPS M3U/M3U8 playlist URL.
4. Select a channel from the channel list to play it.

Only use playlists and streams that you are authorized to access. Stream compatibility depends on the provider, codecs, network, and device.

## Current limitations

This is the initial Android TV foundation, not a finished production release. It currently supports one saved remote playlist URL and basic M3U parsing. It does not yet include EPG, favorites, multiple playlist profiles, playlist-file import, parental controls, sports scores, or a production-signed APK. DRM-protected streams may not work unless the provider's DRM and device requirements are implemented.

## Related project

- [Ashika TV webOS project](https://github.com/Ali-Haider1l/Ashika-tv)

## License

No license has been declared yet. All rights remain with the repository owner unless a license is added.
