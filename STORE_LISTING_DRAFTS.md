# Ashika TV store listing drafts

These are drafts only. Confirm final feature behavior on the release candidate and complete legal/privacy declarations before submission.

## LG webOS / LG Apps

**App title:** Ashika TV

**Short description:** Organize and watch your own live TV playlists with channel browsing and an electronic programme guide.

**Long description:**

Ashika TV brings your compatible live-TV playlists together in one TV-friendly interface.

Browse channels by category, find channels with search, save favourites, revisit recently watched channels and switch channels from the player. Import a compatible M3U playlist and an XMLTV programme guide to organize the channels and programme information available from your own provider.

Features:
- Live channel browsing with categories and search
- M3U playlist import and playlist management
- Favourites and recently watched channels
- XMLTV EPG import and programme listings
- Player controls, channel switching and channel list
- Subtitle and audio track selection when exposed by the stream/browser
- Stream health information and local backup/restore
- TV remote navigation with directional keys, OK, Back and supported number/channel/media keys
- Bengali and English interface options

Ashika TV is a media player and playlist organizer. It does not provide, sell or bundle television channels, subscriptions or copyrighted programmes. You must supply playlists and streams that you are authorized to use. Playback depends on the provider, stream format, network, region and your TV's supported codecs and DRM. Some streams may not work on every TV.

**Package ID:** com.ashika.livetv  
**Current package version:** 9.5.6  
**Minimum/target TV:** Confirm exact supported model and webOS version through LG Seller Lounge and physical testing. Do not advertise broad compatibility before validation.

### LG UX scenario outline

1. Launch app and show the home / channel browsing screen.
2. Navigate the sidebar with D-pad; confirm focus is always visible.
3. Open Playlists and add a lawful M3U URL or local playlist.
4. Browse channel categories and search; select a channel with OK.
5. Confirm playback, title, channel switching and player controls.
6. Open EPG, import XMLTV URL/file and inspect current/upcoming programme data.
7. Save a favourite and verify the favourites page.
8. Test Back from dialogs, feature panels and player; verify predictable return.
9. Test number keys and CH+/CH− only on remotes that send those key events.
10. Test invalid playlist, empty playlist, offline network, unsupported stream, expired provider URL and app restart.
11. Verify local backup export/import and confirm no playlist credentials are transmitted unexpectedly.

### LG self-check evidence status

- D-pad / OK / Back: code mapping exists; must be tested on physical Magic Remote and IR universal remote.
- Pointer/cursor operation: must be physically tested.
- Playback and stream compatibility: must be tested with lawful sample streams on each target TV.
- Network interruption / invalid source / empty state: must be tested and recorded.
- Privacy and content declarations: owner must review and complete.
- Screenshots, icon, UX scenario and mandatory LG self-checklist: capture/complete from the actual release candidate; do not fabricate test results.

## Google Play / Android TV

**App title:** Ashika TV

**Short description:** Your live-TV playlists, favourites and programme guide in one place.

**Long description:**

Ashika TV helps organize compatible live-TV playlists on Android devices and Android TV.

Import your own M3U/M3U8 playlists, browse channels by category, search for channels, save favourites and view programme information from an XMLTV guide you provide. The TV-oriented interface supports remote navigation, while Android playback uses Media3.

Features:
- M3U/M3U8 playlist import and local playlist library
- Channel search, categories, favourites and recently watched
- XMLTV / EPG guide and programme information
- Media3 video playback, fullscreen and supported audio/subtitle tracks
- Picture-in-picture where supported by the device and Android version
- Local profiles, playlist management and playback diagnostics
- TV remote / D-pad navigation

Ashika TV does not provide television channels, subscriptions or copyrighted content. Add only sources you are legally entitled to access. Playback quality and availability depend on the source provider, network, device, codec and DRM support.

### Google Play submission notes

The sideload APK is not the Play Store artifact. Build and sign an Android App Bundle (AAB) using the owner's upload key. Complete the current Play Console TV quality checklist, Data safety form, content rating, privacy policy, app access instructions and dedicated unaltered high-resolution Android TV screenshots. Verify ABI and 16 KB page-size requirements for the final release.
