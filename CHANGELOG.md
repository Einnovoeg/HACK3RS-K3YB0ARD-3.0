# Changelog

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
