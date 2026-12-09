# Contributors

HACK3RS K3YB0ARD 3.0 is an **unofficial community fork** of Hacker's Keyboard.
It is built on work by many people, and almost all of it was written before this
fork existed.

GitHub hides the contributor list on the front page of a fork, so this file keeps
the credit in plain view. The names below come from the copyright headers in the
source and from the authors recorded in this repository's commit history.

## Original author

- **Klaus Weidner** — author of
  [Hacker's Keyboard](https://github.com/klausw/hackerskeyboard), the project this
  fork starts from (Apache License 2.0). He wrote most of the code here: the
  keyboard view, the key layout engine, tap detection, the native dictionary code,
  the settings screens and the build files.

The original project is not connected to this fork. It does not endorse or
support it.

## AOSP keyboard authors

Hacker's Keyboard descends from the AOSP Gingerbread keyboard and from LatinIME.
Those files carry `Copyright (C) 2008-2011 The Android Open Source Project` and
`Copyright (C) 2008-2010 Google Inc.` and are used under the Apache License 2.0.

These authors of that code appear in this repository's history, most commits
first:

1. Tadashi G. Takaoka
2. Amith Yamasani
3. Eric Fischer
4. Ken Wakasa
5. `satok` (author name as recorded in git)
6. Kenny Root
7. Jean-Baptiste Queru
8. Valentin Kravtsov
9. Maryam Garrett
10. Mike LeBeau
11. Daniel Sandler
12. Christopher Tate
13. Ying Wang
14. Jeff Hamilton
15. Dan Bornstein
16. Mike Cleron
17. Mitsuru Oshima

The complete list, with the work each person did, is in the git history:
<https://github.com/klausw/hackerskeyboard/graphs/contributors>.

Some commits are recorded as "The Android Open Source Project" or "Android
(Google) Code Review" rather than as a person. These are automated or project
accounts.

## Other copyright holders in this repository

- **Darren Salt** — author of `ComposeSequence.java` and
  `DeadAccentSequence.java`, the compose and dead-key accent tables.
- **Hải Nguyễn and Mechvibes contributors** — the key-click sound packs
  ([Mechvibes](https://github.com/hainguyents13/mechvibes), MIT License).
- **Hermit Dave** — the FrequencyWords English word list
  ([FrequencyWords](https://github.com/hermitdave/FrequencyWords), CC BY-SA 4.0).
- **The Google Fonts authors** — the 13 typefaces offered by the font library
  (SIL Open Font License 1.1).
- **The Unicode Consortium** — the emoji catalogue in
  `app/src/main/assets/emoji.tsv` (Unicode License v3).

## This fork

The maintainer of this fork and its contributors are listed in the commit history
of `master`. Work added here covers the 3.0 interface, the themes and background
engine, the font library, tools, the gamepad panel, the accessibility fixes and
the documentation.

## Adding your name

Send a pull request that adds one line to this file. Put it under **This fork**
if you changed this fork, or under the correct section if your work belongs to an
upstream project. Keep the list in the order shown.

## Licence

The repository's own work is under the [Apache License 2.0](LICENSE). Upstream and
third-party work stays under the licences listed in [NOTICE](NOTICE) and
[THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
