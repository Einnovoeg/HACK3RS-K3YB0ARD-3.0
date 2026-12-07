#!/usr/bin/env python3
"""Build app/src/main/assets/emoji.tsv from Unicode data.

Sources (all redistributable under the Unicode License):
  * emoji-test.txt      https://unicode.org/Public/emoji/16.0/emoji-test.txt
  * emoji-data.txt      https://unicode.org/Public/16.0.0/ucd/emoji/emoji-data.txt
  * CLDR annotations    common/annotations/en.xml (unicode-org/cldr)

Run from the repository root:
    python3 dictgen/emoji_pack.py
"""
import os
import re
import sys
import urllib.request
import xml.etree.ElementTree as ET

EMOJI_VERSION = "16.0"
BASE = "https://unicode.org/Public"
URLS = {
    "emoji-test.txt": f"{BASE}/emoji/{EMOJI_VERSION}/emoji-test.txt",
    "emoji-data.txt": f"{BASE}/{EMOJI_VERSION}.0/ucd/emoji/emoji-data.txt",
    "annotations.xml": "https://raw.githubusercontent.com/unicode-org/cldr/main/common/annotations/en.xml",
}
OUT = os.path.join("app", "src", "main", "assets", "emoji.tsv")
CACHE = os.path.join("/tmp", "hk-emoji-src")

GROUP_KEYS = {
    "Smileys & Emotion": "smileys",
    "People & Body": "people",
    "Animals & Nature": "nature",
    "Food & Drink": "food",
    "Travel & Places": "travel",
    "Activities": "activities",
    "Objects": "objects",
    "Symbols": "symbols",
    "Flags": "flags",
}
TONE_BASE = re.compile(r"^([0-9A-F]+)(?:\.\.([0-9A-F]+))?\s*;\s*Emoji_Modifier_Base")


def fetch(name):
    os.makedirs(CACHE, exist_ok=True)
    path = os.path.join(CACHE, name)
    if not os.path.exists(path):
        print("fetch", URLS[name])
        urllib.request.urlretrieve(URLS[name], path)
    with open(path, encoding="utf-8") as handle:
        return handle.read()


def strip_vs16(text):
    return text.replace("\ufe0f", "").replace("\ufe0e", "")


def load_annotations():
    root = ET.fromstring(fetch("annotations.xml"))
    keywords = {}
    names = {}
    for annotation in root.iter("annotation"):
        cp = annotation.get("cp", "")
        text = (annotation.text or "").strip()
        if not cp or not text:
            continue
        key = strip_vs16(cp)
        if annotation.get("type") == "tts":
            names[key] = text
        else:
            keywords.setdefault(key, text)
    return keywords, names


def load_tone_bases():
    bases = set()
    for line in fetch("emoji-data.txt").splitlines():
        match = TONE_BASE.match(line.split("#")[0].strip())
        if not match:
            continue
        first = int(match.group(1), 16)
        last = int(match.group(2), 16) if match.group(2) else first
        bases.update(range(first, last + 1))
    return bases


def clean(text):
    return re.sub(r"\s+", " ", text.replace("\t", " ")).strip()


def main():
    keywords, names = load_annotations()
    tone_bases = load_tone_bases()

    entries = []
    seen = set()
    group = None
    for line in fetch("emoji-test.txt").splitlines():
        if line.startswith("# group:"):
            group = line.split(":", 1)[1].strip()
            continue
        if not line or line.startswith("#"):
            continue
        payload, _, comment = line.partition("#")
        parts = payload.split(";")
        if len(parts) != 2:
            continue
        codepoints, status = parts[0].strip(), parts[1].strip()
        if status != "fully-qualified" or group not in GROUP_KEYS:
            continue
        if any(0x1F3FB <= int(cp, 16) <= 0x1F3FF for cp in codepoints.split()):
            continue  # tone variants are generated at runtime
        emoji = "".join(chr(int(cp, 16)) for cp in codepoints.split())
        if emoji in seen:
            continue
        seen.add(emoji)

        label = clean(comment.split("E", 1)[1] if "E" in comment else comment)
        label = re.sub(r"^\d+(\.\d+)?\s*", "", label)  # drop version tag
        key = strip_vs16(emoji)
        name = clean(names.get(key, label)) or label or key
        terms = clean(keywords.get(key, name)).lower()
        if name.lower() not in terms:
            terms = (name.lower() + " " + terms).strip()

        base = strip_vs16(emoji)
        tone = len(base) == 1 and ord(base) in tone_bases
        entries.append((emoji, GROUP_KEYS[group], name, terms, "1" if tone else "0"))

    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    with open(OUT, "w", encoding="utf-8", newline="\n") as handle:
        handle.write("# HACK3RS K3YB0ARD emoji catalogue v1\n")
        handle.write("# derived from Unicode emoji-test.txt, emoji-data.txt and CLDR en annotations\n")
        for emoji, category, name, terms, tone in entries:
            handle.write(f"{emoji}\t{category}\t{name}\t{terms}\t{tone}\n")

    counts = {}
    for entry in entries:
        counts[entry[1]] = counts.get(entry[1], 0) + 1
    print(f"wrote {len(entries)} emoji to {OUT}")
    print("categories:", ", ".join(f"{k}={v}" for k, v in counts.items()))
    print(f"size: {os.path.getsize(OUT)} bytes")


if __name__ == "__main__":
    sys.exit(main())
