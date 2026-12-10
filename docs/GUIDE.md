# HACK3RS K3YB0ARD 3.0 — user guide

This guide explains what the keyboard does, where every setting lives, and how
each feature works. It covers the 3.0 release of this unofficial fork of
Hacker's Keyboard.

If you only read one section, read **Get started** and **Where everything lives**.

---

## Contents

1. [What this keyboard is](#what-this-keyboard-is)
2. [What is new in 3.0](#what-is-new-in-30)
3. [Get started](#get-started)
4. [Where everything lives](#where-everything-lives)
5. [The keyboard itself](#the-keyboard-itself)
6. [Themes and backgrounds](#themes-and-backgrounds)
7. [Appearance Studio](#appearance-studio)
8. [Layout and sizing](#layout-and-sizing)
9. [Keys, remapping and key look](#keys-remapping-and-key-look)
10. [Font library](#font-library)
11. [Typing and prediction](#typing-and-prediction)
12. [Gestures and hardware keys](#gestures-and-hardware-keys)
13. [Sounds and haptics](#sounds-and-haptics)
14. [Tools: clipboard, snippets, macros, per-app themes](#tools-clipboard-snippets-macros-per-app-themes)
15. [Emoji picker](#emoji-picker)
16. [Gamepad panel](#gamepad-panel)
17. [Advanced settings](#advanced-settings)
18. [Backup, reset and privacy](#backup-reset-and-privacy)
19. [Troubleshooting](#troubleshooting)
20. [What does not work yet](#what-does-not-work-yet)

---

## What this keyboard is

HACK3RS K3YB0ARD 3.0 is an Android keyboard for people who want computer keys
on a phone. It gives you a real five-row layout with **Esc, Tab, Ctrl, Alt, a
function row (F1–F12), Home, End and arrow keys**. That makes terminals, SSH
clients, code editors and remote desktops usable from a phone.

It is a fork of [Hacker's Keyboard](https://github.com/klausw/hackerskeyboard)
by Klaus Weidner and contributors. It is **unofficial**: the original authors do
not support it, and bugs belong here, not upstream.

What this keyboard is not:

- It is not a swipe-typing keyboard. There is no gesture typing.
- It is not a cloud keyboard. Typing works offline. The only network use is
  downloading an extra font when you ask for one.

---

## What is new in 3.0

The 3.0 release adds a full settings hub, a theme system and a set of desktop
tools. In short:

**Look and feel**

- 36 colour themes, from the original Gingerbread and Ice Cream Sandwich looks
  to Material dark, light and OLED, plus Lagoon, Ember, Cobalt, Blossom, Glacier,
  Obsidian, Orchid, Reef, Crimson, Arctic, Graphite and Solar.
- 32 bundled background images, many at phone resolution (2160 × 4800 and
  1440 × 3200), with a "None" option that uses the theme background.
- 18 background animations plus None, with speed (0.2×–3×) and intensity
  (10–100%), and a dimmer to keep labels readable.
- Nine key-press effects plus None, eight accent colours, and RGB lighting with
  Rainbow, Breathing, Wave, Reactive press and Static colour modes.
- Per-element styling: glyph style, cap style, letter colour, font, corner
  radius, opacity, shadow depth, shadow softness and label scaling.

**Tools**

- Clipboard history that skips clips marked sensitive by the copying app.
- Text snippets and macros.
- Per-app theme rules.
- Offline emoji picker with search, recents and favourites.
- Gamepad panel with Xbox, Switch and PlayStation glyph sets.
- Font library of 13 downloadable Google Fonts typefaces.
- Appearance Studio: turn a photo into a keyboard palette.

**Structure**

- A grouped, searchable settings hub with a live keyboard preview.
- A new Material 3 start screen with keyboard status and a try-it-out field.
- Per-layer key remapping in the style of Vial.

**Fixes in 3.0**

- Theme picker no longer swaps Material Black and Material Light.
- Per-app rules store the theme id, not the list position.
- Russian action list matches its value list again.
- No crash on Android 8 and 9 when a key corner radius is applied.
- Damaged preferences can no longer crash startup.
- Empty snippets and empty macros are rejected instead of saved broken.
- Tap position no longer shifts by the keyboard padding (taps hit the key you
  touch, in normal, one-handed and landscape modes).

---

## Get started

1. Install `hack3rs-keyboard-3.0.0.apk` from the Releases page.
2. Open **HACK3RS K3YB0ARD 3.0** from your app list.
3. Tap **Enable in settings**. In the system list, turn on
   **HACK3RS K3YB0ARD 3.0** and accept the Android warning. This warning always
   appears for keyboards that are not preinstalled.
4. Go back and tap **Set input method**, then pick the keyboard.
5. Tap the **Try it out** field and type. If the keys appear, setup is done.

The start screen shows two lines at all times:

- **Enabled in system settings** or **Not enabled yet**
- **Selected as the current keyboard** or **Not the current keyboard**

Use those two lines to find the missing step.

To switch keyboards without changing the default, use the keyboard button in the
navigation bar.

---

## Where everything lives

There are three doors into the app:

| Where | What it opens |
| --- | --- |
| App icon | Start screen: status, setup buttons, try-it-out field |
| Gear key on the keyboard, or the keyboard notification | Settings hub |
| Start screen → **Settings** | The same settings hub |

The settings hub is grouped and searchable. **Search settings** finds any option
by name or keyword, for example `oled`, `dvorak`, `orchid`, `font`, `mute`,
`haptic`, `gamepad`. Choosing a result opens the screen that holds it. A live
miniature keyboard at the top of the hub shows theme, background, animation and
key styling as you change them.

The eight hub screens:

| Screen | What lives there |
| --- | --- |
| **Theme & background** | Themes, Appearance Studio, background images, background animations, dimming, key-press effects, accent colour, RGB lighting |
| **Layout & sizing** | Keyboard shape and letter layout for portrait and landscape, height, one-handed mode, label and suggestion scaling, fifth-row height, settings and voice keys |
| **Keys & remapping** | Per-layer key remapping, key glyph, style, colour, font, bold, letter spacing, hints, radius, opacity, shadow, font library, long-press controls |
| **Typing & prediction** | Languages, suggestions, autocorrect strength, recorrection, terminal-safe typing, speech |
| **Gesture and key actions** | Swipe gestures and hardware volume-key actions |
| **Sounds & haptics** | Key sounds, sound packs, volume, mute-when-muted, vibration, key preview popup |
| **Tools & gamepad** | Clipboard history, snippets, macros, per-app themes, gamepad look |
| **Advanced** | Drawing method, input behaviour, diagnostics, version |

Every option belongs to exactly one screen. The old mixed appearance and feedback
lists are retired.

---

## The keyboard itself

**Rows.** The full keyboard has five rows:

1. **Function row** (optional): F1–F12, Home, End.
2. **Number row**: 1–0, with shifted symbols.
3. **Q row**: q w e r t y u i o p
4. **Home row**: a s d f g h j k l, with Enter at the right.
5. **Bottom row**: Shift, z x c v b n m, punctuation, then arrows. Below that:
   Fn, Ctrl, Alt, commands, space, arrows and a globe key.

**Modifiers.** Tap **Ctrl**, **Alt** or **Fn** once to latch it for the next key.
Hold one with one thumb and type with the other for the same effect. Double-tap
**Shift** for Caps Lock or Shift Lock, depending on your setting.

**Long press.** Hold a key to open the accent and symbol popup. Slide to the
character you want and lift your finger. For example, hold **E** and slide to get
`é`, `è`, `ê`, `ë`.

**Arrows and Tab** send real hardware key events, so they work in terminals and
editors, not just in text fields.

**Height.** Drag the top edge of the keyboard to resize it, or set a fixed height
in **Layout & sizing**.

**Commands key.** The key with the ring icon on the bottom row opens the extra
panels: macro panel, emoji, clipboard, gamepad and settings.

**Gamepad layout.** Choose **Gamepad** in **Layout & sizing** to open the
controller pad over the keys. See [Gamepad panel](#gamepad-panel).

---

## Themes and backgrounds

Open **Theme & background**.

**Keyboard Theme** lists 36 palettes. Each one sets key colours, pressed state,
borders, hint colour, panel colour and a preview background. Changing the theme
does not touch your other settings.

**Background image** opens a grid of 32 bundled artworks. **None** uses the theme
background. The images are bundled at device resolution, so they are not
stretched from a thumbnail.

**Key background effect** adds an animation behind the keys: Matrix rain,
Starfield, Aurora, Scanlines, Rain, Bubbles, Neon grid, Fireflies, Plasma, Snow,
Vortex, Ripples, Light beams, Liquid flow, Constellation, Lava lamp, Tidal waves
and Meteor shower.

- **Animation speed** (0.2×–3×) retimes the effect without restarting it.
- **Animation intensity** (10–100%) sets how strongly the effect covers the image.
- **Background dim** darkens the result so letters stay readable.

**Lighting & key effects**

- **Key press effect**: None, Glow, Ripple, Neon edge, Spark burst, Rainbow
  flash, Scanline sweep, Starlight, Shockwave.
- **Accent colour**: Follow theme, Electric blue, Mint, Violet, Amber, Crimson,
  Rose, Monochrome.
- **RGB lighting**: Off, Rainbow, Breathing, Wave, Reactive press, Static colour,
  with speed, base colour and brightness.

Animated backgrounds and RGB lighting use more battery. Turn them off if you
notice drain.

---

## Appearance Studio

**Theme & background → Appearance Studio** builds a theme from one of your own
photos.

1. Tap **Choose photo** and pick an image.
2. Drag and pinch inside the crop frame. The frame matches the keyboard's shape.
3. The studio reads a six-colour palette from the photo: panel, keys, pressed
   keys, labels, hints and accent.
4. Apply it. The cropped photo and the palette are used together.

Notes:

- The photo is cropped on the device and copied into the app's private storage.
  It is never uploaded.
- **Save palette to favourites** keeps the colours for later. Favourites can be
  re-applied or deleted.
- **Use Material You colours** builds the same six colours from the Android 12+
  system palette instead of a photo.
- **Reset to the built-in theme** returns to the 36 themes without deleting
  favourites.
- Choosing a bundled background image leaves studio mode, so the two pickers
  never fight over the backdrop.

---

## Layout and sizing

Open **Layout & sizing**.

- **Keyboard mode, portrait / landscape**: one list per orientation with every
  shape and letter arrangement: 4-row Gingerbread, 5-row compact (US QWERTY
  labels only), 5-row full QWERTY, 5-row full AZERTY, 5-row full Dvorak and
  Gamepad.
- **One-handed mode**: Off, Left or Right. The key grid keeps 88% of the width
  and sits against the chosen edge, leaving the other side clear for your thumb.
  Letter boards drop the 1–0 row by default and spread that height over the other
  rows, so keys get taller.
- **Number row in one-handed mode**: brings the 1–0 row back on letter boards.
  Symbol and phone boards always keep every key.
- **Suggestions in landscape**: keeps the suggestion bar visible in landscape.
- **Keyboard height, portrait / landscape**: height as a percentage of the screen.
- **Keyboard height**: an extra scale for the whole keyboard.
- **5th row height adjustment**, **Key label scaling**, **Suggestion label
  scaling**: fine tuning for the number row, key labels and the suggestion bar.
- **Show settings key**: never, always, or automatic.
- **Voice input**: microphone key on the main layout, on the symbols layout, or
  nowhere.

**Why the gap appears.** One-handed Left or Right deliberately leaves one side
empty. If you see a large empty side and did not want it, set **One-handed mode**
back to **Off**.

---

## Keys, remapping and key look

Open **Keys & remapping**.

**Customize keys** is the per-layer remapper:

1. Choose a board: full QWERTY, AZERTY, Dvorak, compact, standard or phone.
2. Choose a layer.
3. Pick a key and bind it to one character or to a named action.
4. Optionally set a label and a text colour for that key.

The list shows the current and original binding. **Reset this key** and **Reset
all key bindings** undo changes.

Bindable actions include Shift, Backspace, Enter, Space, Tab, Escape, layer
switch, settings, emoji, clipboard, voice input, next language, Ctrl, Alt, Meta,
Fn, arrows, Home, End, Page Up and Down, forward delete, close keyboard, macros
and gamepad. The symbols board has an **ABC** key that returns to letters.

**Key look**

- **Key glyph style**: default letters, macOS symbols, compact (Ctl / Alt / Esc),
  spelled out (Control / Option / Escape), symbol heavy, lowercase words, Windows
  symbols, spelled-out Windows.
- **Key style**: flat, outlined, raised.
- **Key letter colour**, **Key font**, **Bold key labels**, **Label letter
  spacing**.
- **Labelled alternative keys**: print the alternate characters on the keys.
- **Key corner radius**, **Key cap opacity**, **Key shadow depth**, **Key shadow
  softness** (0–16 dp).

---

## Font library

**Keys & remapping → Font library** offers 13 extra typefaces:
Space Mono, Bebas Neue, Anton, Press Start 2P, VT323, Righteous, Russo One,
Pacifico, Lobster, Audiowide, Archivo Black, Playfair Display and Oswald.

Each entry has a bundled specimen image, so you can compare lettering before
downloading. **Preview** shows a larger sample. **Download** fetches the font at
the current slot, checks it, stores it in app-private storage and applies it. The
font then appears in the **Key font** list. **Remove** deletes it from the device.

Downloading needs internet. Everything else in the keyboard works offline. Font
files are served from Google Fonts and are under the SIL Open Font License.

---

## Typing and prediction

Open **Typing & prediction**.

- **Input languages**: choose the languages and layouts offered by the
  language-switch key. Sliding the space bar switches between them.
- **Quick fixes**, **Show suggestions**, **Auto-complete**, **Suggested
  punctuation**, **Autocorrect strength**, **Recorrection** and **Touch to correct
  words**.
- **Tap precision**: how far a tap may miss a key and still count. **Firm**
  accepts only the key under the finger, **Normal** adds the usual near-miss
  help, and **Forgiving** takes the nearest key for a shaky tap.
- **Tap lock time**: a quick tap keeps the key it lands on. A slow typist often
  lifts the finger a little to the side, and without this the release point
  picked the key next to it. Choose Off, 60 ms, 120 ms or 200 ms.
- **No autocorrect in terminals**: leaves commands alone in Termux, ConnectBot
  and similar apps.
- **Speak keys**, **Speak whole words**, **Voice volume**, **Voice settings**:
  spoken feedback through Android text-to-speech.

Predictions are basic. The bundled word lists are old and some language packs are
incomplete. See [What does not work yet](#what-does-not-work-yet).

---

## Gestures and hardware keys

Open **Gesture and key actions**.

You can assign an action to swiping up, down, left or right, and to the volume
keys while the keyboard is open. Actions: none, close keyboard, toggle extension
row, launch settings, toggle suggestions, voice input, switch layout, clipboard
history, increase height, decrease height, previous language, next language.

The default swipe up opens the extension row and the default swipe down closes
the keyboard.

---

## Sounds and haptics

Open **Sounds & haptics**.

- **Vibrate on keypress** and **Vibrate duration**.
- **Sound on keypress**, **Key sound** and **Key click volume**.
- **Key sound** packs: system tone, Cherry MX Blue, Brown, Red and Black (ABS and
  PBT variants), EG Crystal Purple, EG Oreo, Topre Purple Hybrid, and spoken
  letters through text-to-speech.
- **Mute when device is muted**: on by default. Key clicks stay silent when the
  phone is in silent or vibrate mode, when the audio stream is muted, or when
  media volume is zero. The keyboard follows ring, volume and mute changes live.
- **Click volume control method**: system default, absolute, follow media volume,
  or reverse media volume.
- **Key preview popup**: the enlarged key shown while you press.

The mechanical key samples come from Mechvibes and are under the MIT License.

---

## Tools: clipboard, snippets, macros, per-app themes

Open **Tools & gamepad**.

**Clipboard history**

- Keeps recent copied text on the device.
- Skips clips that the copying app marked sensitive (password managers do this).
- Skips clips longer than 20,000 characters.
- Each entry can be copied again, pinned, or removed. The whole history can be
  cleared.

**Snippets** — a short trigger that expands into longer text. An empty snippet is
rejected with a message instead of saving a broken entry.

**Macros** — a named sequence of steps you can fire from the commands panel. A
macro with no steps is rejected.

**Per-app themes** — apply a theme when a chosen app is in front. Rules store the
theme itself, so reordering the theme list cannot change which theme a rule
applies.

Everything in this section is stored in the app's private data folder and is not
uploaded.

---

## Emoji picker

Open the emoji panel from the commands key or a bound key. It works offline:

- Nine categories.
- Keyword search in English.
- Recent emoji and favourites.
- Skin tone choice.
- Styling that follows the active keyboard theme.

The emoji data is derived from Unicode data and is used under the Unicode License.

---

## Gamepad panel

Choose **Gamepad** in **Layout & sizing**, for portrait or landscape. The pad
then stands in for the keys each time the keyboard shows: it covers the whole
keyboard area, and the keys are not visible behind it. The ⌘ command panels also
list **Gamepad**, for a one-off open on any layout.

The layout pad has no close button on purpose, so a stray tap cannot change the
layout you picked. Its **Settings** button opens **Layout & sizing**, where you
choose another layout to type again. The one-off pad from the ⌘ panel keeps
**Close** and **Back to keyboard**.

In landscape the keyboard is much shorter than the pad, so the pad is built at a
smaller scale. It always stays inside the keyboard area and never covers the app
above the keys.

Every button sends a real `KEYCODE_BUTTON_*` or `KEYCODE_DPAD_*` event through the
input connection. You can choose the glyph set (Xbox, Switch, PlayStation), the
pad theme, the pad background, and swap the pad to the left or right side.

**Work in progress.** The pad works over a text field. It does not work in a game
yet:

- A game does not open the keyboard, so the pad never appears over a game. The pad
  lives on the keyboard window, and Android shows that window only for an app with
  a text field.
- The pad sends its keys through the input connection that Android gives the
  keyboard for a text field. With no text field there is no connection, so no
  button can send a key.
- A text field reacts to A, B, X, Y and the d-pad. It ignores SELECT, START, LT,
  RT, LB and RB, so those six buttons are only seen to arrive at the app window,
  not in a game.
- Games that read the physical controller API do not see this pad.
- **Back** on the one-off pad hides the keyboard with it.

To finish the gamepad, the pad must float over the game instead of sitting on the
keyboard, and something must send keys to the app in front, such as an
accessibility service. Both need a permission the app does not ask for now.

---

## Advanced settings

Open **Advanced**.

- **Fullscreen in landscape**.
- **Show soft keyboard**: always, or only when no hardware keyboard is connected.
- **Keyboard notification**: a permanent notification that opens the keyboard.
- **ConnectBot Tab hack** for Terminal Emulator-style apps.
- **Drawing method**: direct draw, software buffered (default), or hardware
  accelerated (experimental).
- **Debug touch screen position**: draws touch coordinates.
- **Input connection details**: what the last focused editor asked for.
- **Version**.

---

## Backup, reset and privacy

- Settings live in Android's app preferences and are included in Android backup
  when you enable it.
- Clipboard history, snippets, macros, learned words, per-app rules and
  Appearance Studio photos are excluded from cloud backup and device transfer.
- To reset everything, clear the app's storage in Android Settings. This also
  removes clipboard history, snippets, macros and per-app rules.
- The app asks for three permissions only: vibration, notifications and internet.
  Internet is used only for the font download you start yourself.

---

## Troubleshooting

**The keyboard does not appear.**
Open the app and check the two status lines. If it says "Not enabled yet", turn
it on in Android settings. If it says "Not the current keyboard", tap **Set input
method** and choose it.

**The keyboard looks pushed to one side with a big gap.**
**One-handed mode** is on. Set it to **Off** in **Layout & sizing**.

**Keys type the wrong letter.**
Check **Layout & sizing → Keyboard mode**. AZERTY and Dvorak move the letters
on purpose. If it happens only near the edge of a key, note the layout, mode and
Android version and open an issue.

**No key clicks.**
**Mute when device is muted** is on by default. Turn it off in **Sounds &
haptics** if you want clicks even in silent mode.

**Font download fails.**
Downloading needs internet. Previews work offline. Check the connection and try
again.

**Keyboard covers the text field.**
Drag the top edge down to resize it, or lower the height in **Layout & sizing**.

**Something looks wrong after an update.**
Clear the app's storage to reset settings, then set the keyboard up again.

---

## What does not work yet

| Area | Status |
| --- | --- |
| Gesture typing / swipe decoding | Not implemented |
| Dictionaries and next-word prediction | Old word lists, some language packs incomplete |
| Translations of newer 3.0 settings | Incomplete |
| Tablet and foldable layouts | Only basic tuning |
| Screen reader support for custom-drawn keys | Limited |
| Gamepad in a game | Work in progress: a game does not open the keyboard, so the pad does not appear |
| Gamepad SELECT, START, LT, RT, LB and RB | Seen to arrive at an app with a text field only, never in a game |
| Gamepad in games that use the controller API | Not detected |
| Font library without internet | Previews only |
| Long-press popup slide in one-handed mode | Fixed: the number no longer takes the first cell of the accent strip |
| Automatic tap tests | Done by hand on two phones so far |
| Device coverage | Verified on a Motorola moto g 2025 with Android 16 and a Pixel 11 with Android 17 |

Report bugs and send fixes on GitHub:
<https://github.com/Einnovoeg/HACK3RS-K3YB0ARD-3.0/issues>. Include the device,
the Android version, the steps to reproduce and the expected result. Help is
needed most for translations, dictionaries and accessibility.
