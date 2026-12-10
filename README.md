# HACK3RS K3YB0ARD 3.0.0

A five-row, PC-style soft keyboard for Android, rebuilt for modern devices with
a clean Material look, deep visual customisation, and the desktop keys Android
keyboards usually leave out: **Esc, Tab, Ctrl, Alt, arrows, a real function row
and a five-row layout** for terminals, SSH clients and remote desktops.

This is a fork of the original [Hacker's Keyboard](https://github.com/klausw/hackerskeyboard)
by Klaus Weidner and contributors, which in turn descends from the AOSP
Gingerbread keyboard. The upstream project name is kept in the credits; this fork
ships as HACK3RS K3YB0ARD 3.0.0. See
[Credits and licences](#credits-and-licences).

[![Add to Obtainium](docs/assets/obtainium-badge.svg)](https://apps.obtainium.imranr.dev/redirect?r=obtainium%3A%2F%2Fadd%2Fhttps%3A%2F%2Fgithub.com%2FEinnovoeg%2FHACK3RS-K3YB0ARD-3.0)

[![Buy Me a Coffee](https://img.shields.io/badge/Buy%20Me%20a%20Coffee-support-FFDD00?logo=buymeacoffee&logoColor=black)](https://buymeacoffee.com/einnovoeg)

---

## What it does

**A real keyboard layout**

- Five-row QWERTY, AZERTY and Dvorak layouts, switchable in Settings.
- Dedicated Esc, Tab, Ctrl, Alt/Meta, function row and arrow cluster.
- Multi-touch modifiers: hold Ctrl with one thumb and type with the other.
- Long-press popups for accents, symbols and alternate characters.
- Compact and phone layouts for smaller screens and landscape use.

**Appearance**

- **36 themes**, including modern dark/light/OLED, glass, wood, ocean, forest,
  nebula, carbon, the 3.0 palettes Lagoon, Ember, Cobalt, Blossom, Glacier and
  Obsidian, plus Orchid, Reef, Crimson, Arctic, Graphite and Solar.
- **32 high-resolution bundled background images**, including 20 at
  2160 × 4800 and 12 at 1440 × 3200: Abyss, Solar corona, Orchid bloom, Brushed
  titanium, Reef light, Volcanic fissures, Arctic ice and Mirage dunes among them.
- **18 background animations plus None** — matrix rain, starfield, aurora,
  scanlines, rain, bubbles, neon grid, fireflies, plasma, snow, vortex, ripples,
  light beams, liquid flow, constellation, lava lamp, tidal waves and meteor
  shower. Speed (0.2×–3×), intensity (10–100%) and background dim are adjustable.
- **Nine key-press effects plus None**, eight accent colours, and RGB lighting
  with Rainbow, Breathing, Wave, Reactive press and Static colour modes.
- Per-element styling: glyph style, cap style, letter colour, font, corner radius,
  opacity, shadow depth, shadow softness and label scaling.
- **Font library** with 13 downloadable Google Fonts — Space Mono, Bebas Neue,
  Anton, Press Start 2P, VT323, Righteous, Russo One, Pacifico, Lobster,
  Audiowide, Archivo Black, Playfair Display and Oswald — previewed before download.
- **Appearance Studio** — pick any photo, crop it to the keyboard's own aspect,
  generate a matching palette from it, save palettes as favourites and apply
  Material You dynamic colour on Android 12+ without removing the 36 themes.
- **Vial-style per-layer key remapping** for letters, symbols, compact and phone
  boards, including optional label and colour overrides.

**Workflow extras**

- Grouped, searchable settings hub with eight screens and a live keyboard preview.
- Gamepad panel that emits controller key events, with Xbox/Switch/PlayStation
  glyph sets, its own theme/background and side swapping.
- Clipboard history, text snippets, macros and per-app theme rules.
- Offline emoji picker with nine categories, keyword search, recents,
  favourites, skin tones and styling that follows the active theme.
- Adjustable height, one-handed mode, key sounds (ten mechanical packs, system
  tone or spoken letters), haptics and a mute-when-device-muted guard.
- Adaptive launcher icon, portrait/landscape layouts and no ads or telemetry.

## Install

### From a release

1. Download `hack3rs-keyboard-3.0.0.apk` from the
   [Releases](../../releases) page.
2. Install it. Allow “install unknown apps” for your browser or file manager if
   prompted.
3. Open **HACK3RS K3YB0ARD 3.0.0** and follow the setup buttons: enable the
   keyboard in Android settings, then select it as the current keyboard.

### Verify the download

Every release includes a SHA-256 checksum file. Download
[`hack3rs-keyboard-3.0.0.apk.sha256`](../../releases/download/v3.0.0/hack3rs-keyboard-3.0.0.apk.sha256)
and place it next to the APK, then run one of:

```bash
shasum -a 256 -c hack3rs-keyboard-3.0.0.apk.sha256   # macOS
sha256sum -c hack3rs-keyboard-3.0.0.apk.sha256       # Linux
```

Both commands should print `hack3rs-keyboard-3.0.0.apk: OK`. The expected
SHA-256 is
`8398e3e1ff870eda0a6883248fb90ae047df89c6f4c8002690adce7ad9aac43e`.

### With Obtainium

Tap the badge at the top on your phone. It opens [Obtainium](https://github.com/ImranR98/Obtainium)
with this repository already filled in, so you only confirm **Add**; updates then
arrive through this repository's releases. The badge uses Obtainium's public
redirect page, which also offers a download if Obtainium is not installed yet.

You can also add it by hand in Obtainium's **Add App** screen with this
repository's address. Each release carries the APK and its SHA-256
checksum; Obtainium installs the APK and ignores the checksum file.

### Build from source

**Requirements**

- JDK 17.
- Android SDK with platform 37 and build-tools 35+.
- Android NDK 28.2.13676358 and CMake 3.22.1.
- Internet access on the first Gradle run.

```bash
git clone <your-fork-url>
cd hackerskeyboard
echo "sdk.dir=$ANDROID_HOME" > local.properties
./gradlew :app:assembleDebug
```

Or build an unsigned release APK and sign it with your own keystore:

```bash
./gradlew :app:assembleRelease
$ANDROID_HOME/build-tools/37.0.0/apksigner sign \
  --ks /path/to/your-keystore.jks \
  --out hack3rs-keyboard-3.0.0.apk \
  app/build/outputs/apk/release/app-release-unsigned.apk
```

See [DEPENDENCIES.md](DEPENDENCIES.md) for the full dependency and version list.

### Enable the keyboard

1. **Settings → System → Languages & input → On-screen keyboard → Manage keyboards**
   and enable **HACK3RS K3YB0ARD 3.0.0**.
2. Select it from the keyboard switcher or set it as the default input method.
3. To use it only sometimes, keep another keyboard as default and switch with the
   keyboard button in the navigation bar.

## Using it

- **Modifiers:** tap Ctrl/Alt/Fn once to latch them for the next key, or hold them
  with another finger.
- **Arrows and Tab** behave like hardware keys in terminals, editors and text
  fields.
- **Gesture typing is not included** — this is a precision keyboard, not a
  swipe-typing keyboard.
- **Height:** drag the top edge of the keyboard, or use Settings → Keyboard height.
- **Gamepad:** choose **Gamepad** in Settings → Layout, for portrait or
  landscape. The controller takes the place of the keys, and the keys are not
  visible behind it. The **Settings** button on the pad opens Layout & sizing,
  where you choose another layout to type again. In landscape the pad is built
  smaller, so it stays inside the keyboard area. Every button sends a real
  `KEYCODE_BUTTON_*` / `KEYCODE_DPAD_*` event. Enter ↑ ↑ ↓ ↓ ← → ← → B A for a
  surprise.

The complete settings reference is in [docs/SETTINGS.md](docs/SETTINGS.md). The
full user guide — every screen, every option, what is new in 3.0 and what is
still broken — is in **[docs/GUIDE.md](docs/GUIDE.md)**, and the same guide is
split into pages in the **[wiki](https://github.com/Einnovoeg/HACK3RS-K3YB0ARD-3.0/wiki)**
with a sidebar and an A–Z list of pages.

## Settings overview

Settings are a grouped hub, searchable and previewed live:

- **Theme & background** — 36 themes, 32 background images, 18 animations with
  speed/intensity, dimming, key-press effects, accent colour and RGB lighting.
- **Layout & sizing** — portrait/landscape modes and heights, QWERTY/AZERTY/Dvorak,
  one-handed mode, label/suggestion scaling, fifth-row height, settings and voice
  keys.
- **Keys & remapping** — per-layer key remapping, glyph/style/colour/font, bold,
  tracking, hints, radius, opacity, shadow depth/softness, font library and
  long-press controls.
- **Typing & prediction** — languages, suggestions, autocorrect strength,
  recorrection, tap precision, tap lock time, terminal-safe mode and speech.
- **Gesture and key actions** — swipe gestures and hardware volume keys.
- **Sounds & haptics** — audio, vibration, sound packs, mute-when-muted and preview.
- **Tools & gamepad** — clipboard history, snippets, macros, per-app themes and
  gamepad appearance.
- **Advanced** — render mode, input behaviour, touch diagnostics and version.

## Security and privacy

- The app requests **INTERNET solely for user-initiated font downloads**. Typing,
  themes, backgrounds, previews, clipboard history, snippets and macros work fully
  offline. There are no ads, analytics, telemetry, trackers or remote logging.
- Downloaded fonts are fetched over HTTPS, capped at 6 MB, validated by Android's
  typeface parser, promoted atomically from a temporary file, and stored in the
  app's private files directory. Users can remove them at any time.
- Clipboard history, snippets, macros, per-app theme rules, diagnostics and
  settings stay in the app's private data directory. They are not uploaded.
- Appearance Studio photos are cropped on device and copied into app-private
  storage. They are excluded from cloud backup and never leave the phone.
- The IME service is protected by `BIND_INPUT_METHOD`; internal editor activities
  are not exported. The launcher entry and settings entry are exported as required
  by Android. No content provider, cleartext endpoint or embedded WebView is used.
- Release builds are minified with R8 and signed; build caches, keys, signing
  credentials and local SDK paths are excluded from the repository.
- To report a security issue, use a private security advisory on the repository
  rather than a public issue. Do not include device logs containing personal data.

## Known limitations and work needed

These are real gaps, not planned features. This section is kept up to date so
nobody has to guess what works and what does not.

- **No gesture typing / swipe decoding.**
- **Basic dictionaries and next-word prediction.** Some language packs are
  incomplete and the bundled word lists are old.
- **Incomplete translations** for the newer 3.0 settings.
- **Gamepad limitations:** the panel sends key events through the input connection;
  games that read the physical controller API will not detect it.
- **Tablets and foldables** only have basic layout tuning; per-window-size layouts
  would help.
- **Accessibility:** custom-drawn keys expose limited spoken feedback.
- **Device coverage:** manual verification has focused on Android 16 / a Motorola
  moto g 2025; broader OEM coverage is needed.
- **Network-dependent font library:** previews work offline, but downloading a new
  font requires internet access.

## Open issues

Work in progress and open bugs. Each item states what is wrong and what is still
needed. Items without a fix are open; please report if you see them on your device.

| Issue | Status | What is needed |
| --- | --- | --- |
| Long-press popup slide in one-handed mode | **Fixed** | With the 1-0 row hidden, the accent strip opened on the key's number, so a straight slide up typed the number. The number now sits at the end of the strip and the key still shows it as a hint. |
| Robolectric JVM test | **Open** | 61 of 62 local JVM tests pass. `KeyboardLayoutMatrixRobolectricTest.oneHandedFitsInPortraitAndLandscape` fails while Robolectric loads its native runtime library, before any app code runs. Needs a working Robolectric setup or a replacement test harness. |
| Automatic tap tests | **Work in progress** | Taps, long-press popups and one-handed modes were checked by hand on one phone. Automatic tests for normal, Left, Right and landscape modes would catch regressions without a phone. |
| Rotate with the keyboard open | **Work in progress** | Taps were verified after rotating and re-focusing. Taps right after a rotation with the keyboard already open were not measured. |
| Device coverage | **Open** | Verified on Android 16 (Motorola moto g 2025) and Android 17 (Pixel 11). Reports from other brands, versions, tablets and foldables are welcome. |
| Gesture typing | **Not started** | A swipe decoder is not implemented. This is a precision keyboard today. |
| Dictionaries and prediction | **Work in progress** | Word lists are old and some language packs are incomplete. Next-word prediction is basic. |
| Translations | **Work in progress** | Newer 3.0 settings strings are not translated in every locale. |
| Accessibility | **Open** | Custom-drawn keys give limited spoken feedback for screen readers. |
| Hover tips | **Work in progress** | Hover tips were added to the main setup screen and the font library. The rest of the settings screens still need them. |
| Gamepad in games | **Known limit** | The panel sends key events through the input connection. Games that read the physical controller API do not detect it. |

**Help wanted.** If you find a bug, please open an issue with the device,
Android version, reproduction steps and expected/actual behaviour. Pull requests
are welcome for translations, dictionaries, gesture typing, accessibility,
foldable layouts and device-specific fixes. Please read
[CONTRIBUTING](docs/CONTRIBUTING.md) first; small, tested changes are easiest to
review. If you can reproduce a known limitation on your device, a detailed report
is genuinely useful even if you cannot fix it. Fixes for any item in the table
above are welcome, especially the one-handed Right popup and the test setup.

## Credits and licences

This project is a derivative work. Full credit and licence texts are in
[NOTICE](NOTICE), [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) and
[LICENSE](LICENSE).

- **Hacker's Keyboard** — the original project by Klaus Weidner and contributors,
  <https://github.com/klausw/hackerskeyboard>, Apache License 2.0.
- **AOSP Gingerbread keyboard and LatinIME** — Copyright The Android Open Source
  Project, Apache License 2.0.
- **AndroidX, Material Components for Android** — Copyright The Android Open Source
  Project and contributors, Apache License 2.0.
- **Google Fonts typefaces** — 13 font families available in the font library,
  licensed under the SIL Open Font License 1.1; preview specimens identify each
  family. Font files are downloaded only when the user requests them.
- **Mechvibes key-click samples** — Copyright Hải Nguyễn and Mechvibes contributors,
  MIT License, <https://github.com/hainguyents13/mechvibes>.
- The Konami code is a cultural reference; the Hackerman title card is an original,
  non-infringing tribute drawn in code. No film footage or audio is used.
- Background artwork, icons and the custom Material UI in this fork are original
  project assets unless a third-party notice says otherwise.

This fork is released under the **Apache License 2.0**. You may reuse, modify and
redistribute the code provided you retain the copyright notices and licence texts.
Third-party components remain under their own licences.

## Contributors

GitHub hides the contributor list on a fork's front page, so the names are also
kept in **[CONTRIBUTORS.md](CONTRIBUTORS.md)**. In short:

- **Klaus Weidner** — original author of Hacker's Keyboard, and author of most of
  the code this fork builds on: <https://github.com/klausw/hackerskeyboard>.
- **The Android Open Source Project and its contributors** — the Gingerbread
  keyboard and LatinIME that Hacker's Keyboard descends from. The AOSP authors are
  named in [CONTRIBUTORS.md](CONTRIBUTORS.md).
- **Everyone in the upstream contributor graph**:
  <https://github.com/klausw/hackerskeyboard/graphs/contributors>.
- **This fork's maintainer and contributors** — see the commit history and
  <https://github.com/Einnovoeg/HACK3RS-K3YB0ARD-3.0/graphs/contributors>.

This is an **unofficial community fork**. It is not the original project, and the
original authors do not endorse or support it. Please report bugs in this fork
here, not to the upstream project.

## Contributing

Bug reports, feature requests and pull requests are welcome. Read
[CONTRIBUTING](docs/CONTRIBUTING.md), keep changes focused, and report what you
tested. See [CHANGELOG.md](CHANGELOG.md) for release notes.
