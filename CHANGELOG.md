# Changelog

## [Unreleased]

### Gamepad reachable in one tap

- **GP key** on the bottom row of the 5-row compact board and the 4-row qwerty
  board, next to the settings key. Before this, the gamepad panel could only be
  opened from the command panels or the command key of the full board, so most
  layouts had no way to reach it.

### Accent strip opens on an accent

- **Number no longer first in the strip.** With the 1-0 row hidden (one-handed
  mode), a letter key kept its number in the accent strip, in the first cell.
  That cell sits directly above the key, so a long press and a straight slide
  up typed the number instead of the accented letter. The number now sits at
  the end of the strip, and the key still shows it as its hint.

### Taps stay on the key you hit

- **Tap lock time** (Typing & prediction, default 60 ms): a quick tap keeps the
  key it landed on. A slow lift that drifts a little to the side used to read
  the neighbour key, so one press could type the wrong letter.
- **Tap precision** (Typing & prediction): Firm accepts only the key under the
  finger, Normal keeps the near-miss help, Forgiving takes the nearest key.

### Key labels fully visible

- **Hint glyphs stay inside the key.** The alternate glyph at the top right of a
  key sat on the key edge, and the next key covered half of it. It now keeps a
  small gap from the edge.
- **Fonts without a glyph no longer draw blank keys.** If the chosen key font
  cannot draw a label, the label falls back to a font that can.
- **The suggestion strip fits the screen.** A full row of short suggestions is
  squeezed to the width of the view, so the last glyph is no longer cut off.

Verified on a Pixel 11 with Android 17: the GP key opens the pad, and the hint
and suggestion glyphs at the right edge are complete.

## [3.0.0] - 2026-12-09

### Hit-testing fixes

- **Tap position** — taps landed shifted by the keyboard padding, so a tap on
  a key centre could select the letter to its left. The tap check now uses the
  same padding as the drawing code, and every operation that moves keys
  (width fit, horizontal scale, padding change, one-handed mode) refreshes it.
- **One proximity threshold** — near-miss distance is computed by `Keyboard`
  and read by the proximity detector. Stale copies cannot disagree with the
  current key sizes after a resize.
- **Draw-time fit removed** — width fitting now runs only in `onSizeChanged`,
  before draw. The settings preview still fits through the same path.

Verified on device in normal, one-handed Left, one-handed Right and landscape
modes. Taps at true key centres read back consistently, and the long-press
popup slide selects the intended accent.

### Hover tips

- Main setup and font-library controls now carry hover tips for pointer and
  stylus use.

## [3.0.0] - 2026-12-07

First public 3.0.0 build. Every settings screen, tool screen and theme picker was
walked on device, and the issues found in that pass are fixed here.

### Fixes

- **Theme selection** — the theme value array had "Material Black" and "Material
  Light" swapped, so choosing either one applied the other. Both the global
  picker and per-app theme rules now apply the theme you pick.
- **Per-app theme rules** — a rule stored the list position instead of the theme
  id, so a rule could apply the wrong theme after the list changed. Rules now
  store and resolve theme ids.
- **Russian swipe actions** — the Russian action list was missing the clipboard
  entry, so every option after it (height, language) performed the wrong action.
  The list now matches the value array one to one.
- **Stray characters in string arrays** — three arrays contained a loose `-`
  prefix that could leak into a label; removed.
- **Android 8/9 crash** — applying the key corner radius called API 29-only
  `StateListDrawable` methods, which would fail with `NoSuchMethodError` on
  Android 8 and 9. The call is now guarded.
- **Corrupt preferences** — numeric settings are parsed defensively, so a damaged
  or hand-edited preference can no longer crash the keyboard at startup.
- **Empty snippet / empty macro** — saving a snippet with no replacement text
  deleted the trigger word, and a macro with no steps was accepted. Both are now
  rejected with a message, and existing empty entries are ignored.
- **Destructive buttons** — the macros, snippets and per-app rule editors labelled
  their delete action "Cancel"; they now say "Remove".
- **Per-app rule list** — the divider between rules had zero height and was
  invisible.
- **Background picker** — the "None" tile never showed its selected state.
- **Dictionary plugins** — packages that provide dictionaries were invisible to
  the keyboard on Android 11+ without a package-visibility declaration.

### Security and privacy

- Clipboard history now ignores clips marked sensitive by the copying app (as
  password managers do) and clips longer than 20,000 characters, so secrets and
  oversized documents do not land in the on-device history.
- Font downloads abort if a redirect leaves HTTPS.
- Clipboard history, snippets, macros, learned words and Appearance Studio photos
  remain excluded from cloud backup and device transfer.

### Verification

- `:app:assembleRelease` and `:app:lintRelease` pass; lint reports no runtime
  errors for the app code (translation-coverage notes remain for partially
  translated locales).
- 61 of 62 JVM tests pass. The remaining one,
  `KeyboardLayoutMatrixRobolectricTest.oneHandedFitsInPortraitAndLandscape`,
  fails before running any app code because Robolectric's native runtime library
  cannot load on the build machine.
- All twelve settings/tool screens, the nested Appearance Studio, Key Customize,
  Font Library, theme picker and search results were opened on a moto g 2025
  running Android 16 with no crashes logged.
