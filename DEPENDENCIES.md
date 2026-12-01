# Dependencies

The public project does not contain tests or test-only jars. The versions below
are the ones used by release 3.0.17.

## Runtime libraries (shipped in the APK)

| Dependency | Version | Purpose | Licence |
| --- | --- | --- | --- |
| `androidx.annotation:annotation` | 1.9.1 | Nullability and support annotations | Apache 2.0 |
| `androidx.appcompat:appcompat` | 1.7.1 | AppCompat activities and theming | Apache 2.0 |
| `androidx.core:core` | 1.15.0 | AndroidX compatibility helpers | Apache 2.0 |
| `androidx.preference:preference` | 1.2.1 | Settings screens and preference widgets | Apache 2.0 |
| `com.google.android.material:material` | 1.14.0 | Material components and themes | Apache 2.0 |
| `app/libs/voiceimeutils.jar` | bundled | AOSP-derived voice input helper | Apache 2.0 |

The optional downloadable fonts are fetched from the official Google Fonts
repository at runtime and are not bundled in the APK.

## Build requirements

| Tool | Version |
| --- | --- |
| JDK | 17 |
| Gradle | 9.9.1 (wrapper included) |
| Android Gradle Plugin | 9.5.1 |
| Android compile SDK | 37 |
| Android target SDK | 37 |
| Android min SDK | 27 |
| Android NDK | 28.2.13676358 |
| CMake | 3.22.1 |
| Android build-tools | 35.0.0 or later |
| Android SDK platform | 37 |

## Network endpoints

The app contacts `raw.githubusercontent.com` only when the user taps Download in
the font library. There is no app server, account service, analytics endpoint or
telemetry service.
