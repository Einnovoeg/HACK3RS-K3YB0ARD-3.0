# Security policy

## Reporting a vulnerability

Please use the repository's **private security advisory** feature for suspected
vulnerabilities. Do not post signing keys, device identifiers, clipboard content
or personal logs in a public issue. Include the affected version, Android
version, reproduction steps and a minimal proof of concept where possible.

## Permission and data model

- **VIBRATE** — haptic key feedback.
- **POST_NOTIFICATIONS** — optional persistent keyboard notification.
- **INTERNET** — only for user-initiated font downloads from Google Fonts.
- No contacts, microphone, camera, location, SMS, call-log or storage permission
  is requested. Voice input is delegated to the platform's configured recognizer
  and does not add a microphone permission to this app.

Typing, themes, background art, animations, previews, clipboard history,
snippets, macros and per-app rules work offline. The app contains no analytics,
ads, telemetry, trackers or remote logging.

## Download hardening

Font downloads:

- use HTTPS with connect/read timeouts;
- are capped at 6 MB;
- are written to a temporary private file;
- are validated by Android's typeface parser before being promoted;
- are stored in private app storage and can be removed by the user.

## Repository hygiene

The public repository excludes signing material, `local.properties`, Gradle
caches, release staging, local screenshots, agent notes, session logs and test
source/jars. Never commit a keystore or credential file. If a secret is exposed,
rotate it and remove it from history rather than only deleting the working copy.

## Supported versions

Security fixes are made on the current 3.x release. Older builds may not receive
backports; upgrade to the latest signed APK from Releases.
