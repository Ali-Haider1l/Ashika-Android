# Ashika TV production release setup

This release branch prepares GitHub Releases for both platforms. It does not publish a production Android package until the owner's signing secrets are configured.

## Android signing (required before an android-v* tag)

Create one long-lived upload keystore on a trusted computer. Back it up offline in at least two secure locations. Never commit it or send it in chat.

Example (replace the alias and choose strong passwords locally):

```bash
keytool -genkeypair -v -keystore ashika-upload.jks -alias ashika-upload -keyalg RSA -keysize 4096 -validity 10000
base64 -w 0 ashika-upload.jks > ashika-upload.jks.base64
```

Add these four GitHub Actions repository secrets in Settings → Secrets and variables → Actions:

- `ASHIKA_UPLOAD_KEYSTORE_BASE64`: complete contents of `ashika-upload.jks.base64`
- `ASHIKA_UPLOAD_STORE_PASSWORD`: keystore password
- `ASHIKA_UPLOAD_KEY_ALIAS`: alias used above
- `ASHIKA_UPLOAD_KEY_PASSWORD`: private-key password

Keep the keystore and passwords private. Do not paste them into issues, pull requests, source files, or chat. Do not regenerate the key for later versions: Android updates must keep the same application ID and signing identity. For Google Play, enable Play App Signing and use this key as the upload key; Google manages the app-signing key.

A tagged `android-vX.Y.Z` workflow fails closed if any secret is missing or the keystore cannot be opened. Untagged builds are explicitly QA/debug-signed and are not public production releases. The tag publishes a signed APK for direct download and a signed AAB for Play Console.

## LG webOS

The webOS workflow builds and publishes an IPK as a GitHub Release. Public IPK availability does not remove Developer Mode prompts or replace LG Seller Lounge review. Official LG Apps publication requires the owner's Seller Lounge account, the current self-checklist, device testing, and LG approval.

## Installation prompts and trust

- Google Play installs generally provide the smoothest Android trust experience.
- Direct APK sideloading can still show Android's unknown-app/source confirmation. Ashika cannot suppress OS security prompts.
- LG Developer Mode/IPK installation can still show platform prompts. Only LG's approved store distribution provides the official store install experience.
- No workflow can guarantee zero warnings on every device, firmware, region, or install route.

## Public release gates

Before calling a build final:
1. Android unit tests, lint, signed release APK and signed AAB must all pass on the exact tag.
2. Verify the APK certificate fingerprint against the saved upload certificate.
3. Test install, upgrade-over-previous-version, launch, playback, screen-awake behavior, D-pad/remote navigation, and uninstall on physical Android phone and Android TV hardware.
4. Test the IPK on the target LG TV and complete LG's current checklist; do not mark unobserved tests as passed.
5. Confirm privacy policy, content rights, store listing assets, support contact, and Play Console / Seller Lounge declarations.
6. Publish only feeds and provider integrations that Ashika is authorized to distribute. Ashika is a player; it does not guarantee third-party stream availability or rights.
