# Contributing

Thanks for helping improve HACK3RS K3YB0ARD 3.0.

## Before you start

- Search the existing issues before opening a new one.
- For a large change, open an issue first so the approach can be discussed.
- Keep changes focused: one fix or feature per pull request.
- Do not include personal data, machine paths, signing keys, keystores or build
  output in commits.

## Building

Requirements: JDK 17, Android SDK platform 35+ (the project compiles against 37),
and the Android NDK version declared in `app/build.gradle`.

```bash
echo "sdk.dir=$ANDROID_HOME" > local.properties
./gradlew :app:assembleDebug
```

Install the debug APK with `adb install -r app/build/outputs/apk/debug/app-debug.apk`,
then enable the keyboard in **Settings → System → Languages & input → On-screen
keyboard → Manage keyboards**.

### Release build

The release variant is minified and signed with a key that stays outside the
repository. Make a keystore and a properties file on the build machine:

```properties
storeFile=/absolute/path/to/hack3rs-keyboard-release.jks
storePassword=…
keyAlias=hack3rs-keyboard
keyPassword=…
```

The default path is `~/keystores/hack3rs-keyboard-release.properties`. Set
`KEYSTORE_PROPERTIES` to use another file. Then run:

```bash
./gradlew :app:assembleRelease
```

The signed APK is `app/build/outputs/apk/release/app-release.apk`. Without the
properties file the build succeeds and the APK is unsigned.

## Testing

The public source tree intentionally contains no test sources or test-only jars.
Test your change on a real device or emulator: the keyboard is custom-drawn and
its layout, insets, themes, backgrounds and animations need visual verification.
Check both light and dark system themes, portrait and landscape, one-handed mode,
and at least one background image and animation. Report in the pull request what
you tested and on which Android version/device. Do not commit test files, test
APKs, screenshots, recordings or logs.

## Reporting bugs

Include:

1. Device model and Android version.
2. The keyboard version from **Settings → Debugging → Version**.
3. Steps to reproduce and the expected/actual behaviour.
4. Whether it happens with the default theme, no background image and no animation.
5. A screenshot or screen recording when the issue is visual.

## Translations

Translation strings live in `app/src/main/res/values-*/strings.xml`. Add missing
strings without removing existing translations, and keep placeholders intact.

## Licensing

By contributing you agree that your changes are licensed under the Apache License
2.0. Do not submit code, images, audio or fonts you do not have the right to
redistribute; add attribution to `NOTICE` when you introduce third-party material.
