# Release Folder — PY Fare Calculator

This folder holds the packaged Android APK builds and SHA-256 checksums for GitHub distribution and CI/CD.

> **Disclaimer:** Every fare included in this app is **sample teaching data, not official Putrajaya Line fares**.

## Contents

- `py-fare-calculator-debug.apk` — Installable debug build for testing and classroom demos.
- `checksums.sha256` — SHA-256 digest(s) for verifying APK integrity.

When release signing secrets are configured in GitHub Actions (`RELEASE_KEYSTORE_BASE64`, `STORE_PASSWORD`, `KEY_PASSWORD`), the CD workflow also produces and attaches `py-fare-calculator-release.apk` to the GitHub Release.

## Verify APK Integrity

```bash
cd release
sha256sum -c checksums.sha256
```

## Installing on Android

Transfer `py-fare-calculator-debug.apk` to your Android device (Android 7.0 / API 24 or higher), open the file, and allow installation from unknown sources if prompted.
