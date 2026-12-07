# Third-party notices

HACK3RS K3YB0ARD 3.0.0 is based on Hacker's Keyboard and the AOSP
Gingerbread keyboard. This file records the third-party material used by the
project and where its licence text lives. The repository's own source is under
the Apache License 2.0 in [LICENSE](LICENSE). Third-party components remain
under the licences listed here.

## Upstream and source heritage

| Component | Use | Licence and credit |
| --- | --- | --- |
| [Hacker's Keyboard](https://github.com/klausw/hackerskeyboard) | Original keyboard, native dictionary code and much of the input architecture | Apache License 2.0. Copyright Klaus Weidner and contributors. |
| AOSP Gingerbread keyboard / LatinIME | Original keyboard UI, dictionaries and input logic | Apache License 2.0. Copyright The Android Open Source Project. |
| AndroidX | Compatibility, preferences, annotations and lifecycle support | Apache License 2.0. Copyright The Android Open Source Project and contributors. |
| Material Components for Android | Material theming and controls | Apache License 2.0. Copyright The Android Open Source Project and contributors. |
| `app/libs/voiceimeutils.jar` | AOSP-derived voice input helper | Apache License 2.0. Copyright The Android Open Source Project. |

## Art and audio

| Component | Use | Licence and credit |
| --- | --- | --- |
| Mechvibes key-click samples | Ten mechanical key sound packs in `app/src/main/assets/keysounds` | MIT License. Copyright (c) 2026 Hải Nguyễn and Mechvibes contributors. Full text: [third_party/MIT-Mechvibes.txt](third_party/MIT-Mechvibes.txt). |
| Google Fonts typefaces | Optional downloadable fonts and specimen previews | SIL Open Font License 1.1. Copyright the respective Google Fonts authors. Full text: [third_party/OFL-1.1.txt](third_party/OFL-1.1.txt). Font binaries are not redistributed; they are downloaded only when a user requests one. |
| Unicode emoji data | Offline emoji catalogue and English search keywords in `app/src/main/assets/emoji.tsv` | Unicode License v3. Copyright (c) 1991-2026 Unicode, Inc. Full text: [third_party/UNICODE-LICENSE.txt](third_party/UNICODE-LICENSE.txt). |
| Background artwork, app icon and custom UI | Original project artwork drawn or generated for this fork | Copyright 2026 HACK3RS K3YB0ARD contributors, Apache License 2.0, unless a separate notice applies. |
| [FrequencyWords](https://github.com/hermitdave/FrequencyWords) English list | `dictionaries/en_frequency.txt` and the generated `app/src/main/res/raw/main.dict` | Content licensed CC BY-SA 4.0 (https://creativecommons.org/licenses/by-sa/4.0/). Copyright (c) 2016 Hermit Dave. Derived from the OpenSubtitles2018 corpus. FrequencyWords' own generator code is MIT; this project's `dictgen/build_dictionary.py` is Apache 2.0. |
| Konami code / Hackerman title card | Cultural reference and an original code-drawn tribute | No film footage, audio or third-party artwork is included. |

The font catalogue includes Space Mono, Bebas Neue, Anton, Press Start 2P,
VT323, Righteous, Russo One, Pacifico, Lobster, Audiowide, Archivo Black,
Playfair Display and Oswald. Each family is served from the official Google
Fonts repository and is used under the SIL Open Font License.

## Build- and test-only tools

These are not part of the shipped APK and do not affect its licensing:

- Gradle 9.9.1 — Apache License 2.0.
- Android Gradle Plugin 9.5.1 — Apache License 2.0.
- JDK 17 — GPLv2 with the Classpath Exception.
- Android SDK, NDK and CMake — their respective Android SDK licence terms.
- JUnit 4.13.2 — Eclipse Public License 1.0 (test-only).
- Robolectric 4.18 — Apache License 2.0 (test-only).
- AndroidX Test runner 1.6.2 and AndroidX Test Ext JUnit 1.2.1 — Apache License 2.0 (test-only).
- Kotlin standard library 2.2.10 and AndroidX Tracing test jars — Apache License 2.0 (test-only).

The test source and test-only jars are deliberately excluded from the public
repository. See [DEPENDENCIES.md](DEPENDENCIES.md) for the runtime/build list.

## Redistribution checklist

If you redistribute this app or a modified APK:

1. Keep [LICENSE](LICENSE), [NOTICE](NOTICE) and this file with the source.
2. Keep the copyright notices for Hacker's Keyboard, AOSP, AndroidX, Material,
   Mechvibes and Google Fonts.
3. If you bundle downloaded font binaries, include the OFL text and the font
   copyright notices as required by the OFL.
4. Do not imply that the original authors endorse your fork.
5. Keep the Unicode copyright and licence notice when redistributing
   `app/src/main/assets/emoji.tsv`.
6. Keep the FrequencyWords attribution and CC BY-SA 4.0 notice when
   redistributing the bundled word list or the generated `main.dict`.
