# Ashika TV webOS — LG QA pre-check (v9.5.6)

**Internal engineering document only.** This is not the completed official LG Seller Lounge checklist and must not be uploaded as if it were the official form.

Target: LG 32LM636BPTB; firmware previously reported as 05.40.97. Confirm the actual webOS version on the TV before submission. Package: com.ashika.livetv, webOS web app, 1920x1080, version 9.5.6.

Official checklist download: https://webostv.developer.lge.com/distribute/app-self-checklist

## Status rules

- Code present — physical test required: source contains the behaviour, but no Pass is claimed until tested on the target TV.
- N/A candidate — owner confirmation required: feature appears absent; mark N/A only after confirming it is absent from the exact submitted build/content.
- Not verified / potential gap: source review does not establish compliance.
- Fail: use only after a reproducible failed test. Never mark an untested item Pass.

## Cross-reference against LG checklist v5.0 supplied by the developer

| Item(s) | Source review | Internal pre-check |
|---|---|---|
| 1.1 Launch | Splash and UI initialization exist; TV launch not exercised. | Physical test required |
| 1.2 Main page / overscan | 1920x1080 declared; overscan and actual ratio not verified. | Physical test required |
| 1.3 Reboot / recent list | beforeunload persists local data; AC/DC/power-cycle recovery not verified. | Physical test required |
| 1.4 Ads | No in-app ad flow found. | N/A candidate; confirm build |
| 1.5 Resolution / screen transitions | 1920x1080 declared; screen transitions and afterimage need TV test. | Physical test required |
| 1.6 Text / clipping | Bengali and English exist; long text and glyph rendering need review. | Physical test required |
| 1.7 Focus | CSS focus outline/scale exists for buttons and channel cards; every object must be checked. | Code present; physical test |
| 1.8 Flickering | Cannot be established from source. | Physical playback test |
| 1.9 Full-size video | Fullscreen UI exists; player is not always full-height. Test fullscreen and original ratio. | Physical test required |
| 1.10 UI buttons | Handlers exist; no exhaustive regression test completed. | Physical test required |
| 1.11 Back UI | Remote Back handler exists; dedicated Back UI button not found in main layout. Old v5 says optional for webOS. | Verify navigation; potential gap |
| 1.12 Exit UI | Dedicated Exit UI not found; old v5 says optional. | N/A candidate |
| 1.13 Lockup / latchup | Cannot be established from source. | Physical soak test |
| 1.14 Abnormal end / network | Playlist timeout/error and video error handling exist; network and crash recovery untested. | Physical test required |
| 1.15–1.17 Keyboard | Search, playlist, PIN and relay inputs exist; LG virtual keyboard, symbols, cursor and voice input untested. | Physical test required |
| 1.18 Terms | No in-app membership terms flow identified. Store legal/privacy disclosures still need owner review. | N/A candidate for in-app flow |
| 1.19–1.21 Sign-up/sign-in/out | Guest/local profiles; no user account authentication flow identified. | N/A candidate; confirm build |
| 1.22 Search | Channel search and finder exist; unclear/no-result/Bengali cases need testing. | Code present; physical test |
| 1.23 Adult authentication | No adult catalogue or verification workflow identified. | N/A candidate; confirm content |
| 1.24–1.25 Payment | No in-app purchase flow identified. | N/A candidate; confirm no paid content |
| 1.26 General remote | D-pad, OK, Back, number, CH and media/color key mappings exist. IR variants untested. | Code present; physical test |
| 1.27–1.29 Magic Remote/pointer | HTML controls are clickable; pointer, hover/focus and pointer+OK not tested on TV. | Physical test required |
| 1.30 Wheel | No explicit wheel listener found; native browser scroll may work but direction/nested lists unverified. | Not verified; potential gap |
| 1.31 Navigation | Custom spatial D-pad focus navigation exists; all panels and dynamic controls untested. | Code present; physical test |
| 1.32 Color keys | Red/Green/Yellow/Blue mapped to menu/favorites/EPG/sports. | Code present; physical test |
| 1.33 OK | Enter/Select/OK mapping exists. | Code present; physical test |
| 1.34–1.39 HOME/BACK/EXIT/LIVE | Back handler exists; HOME OS behaviour is platform-controlled; dedicated EXIT/LIVE mappings not identified. | Physical test; potential gap |
| 1.40 Unsupported keys | Unmapped keys should be ignored; verify volume/settings/input/guide keys. | Physical test required |
| 1.41 Language | Bengali/English selector exists; all screens and keyboard need testing. | Code present; physical test |
| 1.42 Sound | Stream audio is provided by video element; volume, mute, sync and noise need test. | Physical test required |
| 1.43 Adaptive streaming | HTML video/HLS.js foundation exists; bitrate adaptation depends on source/player. | Physical test required |
| 1.44 Full/original screen | Fullscreen control exists; aspect handling needs test. | Physical test required |
| 1.45 Playback controls | On-screen video controls and app controls exist; media keys map Play/Pause/Stop/seek. | Code present; physical test |
| 1.46 Replay | Live channels can be selected again; VOD series replay is not a claimed feature. | N/A candidate only if no VOD |
| 1.47 Real-time streaming | Playback path exists; lawful sample stream not validated on target TV. | Physical test required |
| 1.48 Subtitles | Track selector exists for tracks exposed by player; subtitle samples untested. | Physical test required |
| 1.49 Resume play | Watch statistics exist; VOD resume-position feature not identified. | N/A candidate if no VOD |
| 1.50 Resolution | SD/HD/FHD/UHD depend on TV/provider. | Physical test required |
| 1.51 Codecs | Browser/native decoder support varies. Test every codec claimed in listing. | Physical test required |
| 1.52 DRM | No licensed DRM playback or entitlements established. Do not advertise paid DRM content. | N/A candidate only if no DRM/paid content |
| 1.53 Factory reset | Clean launch/reinstall/import after reset not tested. | Physical test required |

## Source-review gaps and risks

1. **Pointer:** LG currently says selectable UI must work with screen cursor and OK. Browser-native click support is not test evidence. Test pointer operation on the Magic Remote across menus, cards, modals, and dynamic content.
2. **Wheel:** no explicit wheel event handler was found. Test native scroll first; if scrolling is absent or inverted, implement and retest.
3. **Focus coverage:** CSS focus styles target buttons, form controls and channel cards. Dynamic clickable divs/cards/panels need visible focus and keyboard access checks.
4. **Remote key coverage:** D-pad, Enter/Select, Back, numbers, CH+/CH−, Play/Pause/Stop/Rewind/FastForward and color keys are mapped. Dedicated EXIT and LIVE mappings were not found.
5. **Playback:** HTML video/HLS.js is not universal codec or DRM support. Some streams requiring headers use an optional relay; deployment and key security must be verified.
6. **Sizing:** CSS uses 54px minimum button/input targets in key areas. LG currently recommends 75x75 image dimensions at 1920x1080 and 20px minimum text guidance. Inspect readability at TV distance; these are recommendations, not a substitute for testing.
7. **Credential safety:** relay key and admin PIN are stored in browser localStorage in inspected source. Review before production use; avoid shared privileged credentials and never hardcode private keys or account passwords.
8. **Power/network:** local data persistence exists, but app relaunch, browser storage survival, network loss and router/TV power cycles need physical tests.

## Required physical test plan

Test on the actual LG 32LM636BPTB with both a Magic Remote and the universal IR remote:
- Launch, exit, Home, Back, recent list, app relaunch and TV standby/power cycles.
- D-pad, OK, pointer movement/click, wheel, number keys, CH+/CH−, color/media keys, volume and unsupported keys.
- Search, playlist URL/file import, virtual keyboard, Bengali text, EPG and all panels.
- Lawful known-good HLS stream, subtitles, audio, fullscreen, aspect ratio, channel switching and repeated playback.
- Invalid/empty playlist, expired stream, unsupported codec, network loss, router reboot, static/dynamic IP, and long-duration playback.
- Record TV model, exact webOS version, firmware, remote model, date, stream permission and observed result for every test.

## Submission rule

Do not upload this internal pre-check as the official checklist. Download the latest official template from LG's App Self Checklist page and transfer only observed test results. Every applicable item must be Pass; every N/A must have a defensible reason. Any Fail or untested result means the app is not ready for Seller Lounge submission. Submit accurate screenshots and a UX scenario matching the exact IPK.

Official sources:
- https://webostv.developer.lge.com/distribute/app-self-checklist
- https://webostv.developer.lge.com/distribute/app-approval-process
