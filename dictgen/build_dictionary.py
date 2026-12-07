#!/usr/bin/env python3
"""Build the keyboard's binary main dictionary from a frequency word list.

The native loader in app/src/main/cpp/dictionary.cpp understands two on-disk
formats.  This tool emits the older, unversioned format (the one the 34-byte
stub uses): a byte trie with no header and no bigram records.  Every node is

    <child count: 1 byte>
    repeated child:
        <character: 1 byte, or 0xFF + 2 big-endian bytes>
        <flags: 0x80 terminal | 0x40 has child address>
        <child address: 3 bytes when 0x40 is set>
        <frequency: 1 byte when 0x80 is set>

Child addresses are absolute offsets into the file.  The root node starts at
offset 0, and an address of 0 means "no children", so no other node may sit at
offset 0.

Input lines are "word count", as published by FrequencyWords.  Output defaults
to app/src/main/res/raw/main.dict.
"""

from __future__ import annotations

import argparse
import math
import re
from pathlib import Path

MAX_WORDS = 20_000
WORD_RE = re.compile(r"^[a-z][a-z']{1,19}$")


class Node:
    __slots__ = ("children", "terminal", "frequency")

    def __init__(self) -> None:
        self.children: dict[str, Node] = {}
        self.terminal = False
        self.frequency = 0


def read_words(path: Path, limit: int) -> dict[str, int]:
    words: dict[str, int] = {}
    with path.open("r", encoding="utf-8") as source:
        for line in source:
            parts = line.split()
            if len(parts) != 2:
                continue
            word, raw_count = parts
            if not WORD_RE.match(word):
                continue
            if "''" in word:
                continue
            try:
                count = int(raw_count)
            except ValueError:
                continue
            if count <= 0:
                continue
            # Keep the best observation if a list repeats a word.
            words[word] = max(words.get(word, 0), count)
            if len(words) >= limit:
                break
    return words


def frequencies(counts: dict[str, int]) -> dict[str, int]:
    """Map corpus counts onto the 1..255 range the native code expects."""
    if not counts:
        return {}
    low = math.log(min(counts.values()))
    high = math.log(max(counts.values()))
    span = max(1e-9, high - low)
    return {
        word: max(1, min(255, round(1 + 254 * (math.log(count) - low) / span)))
        for word, count in counts.items()
    }


def build(words: dict[str, int]) -> tuple[bytearray, int]:
    root = Node()
    for word, frequency in words.items():
        node = root
        for char in word:
            node = node.children.setdefault(char, Node())
        node.terminal = True
        node.frequency = max(node.frequency, frequency)

    # Assign every node an offset before writing.  A node's size does not
    # depend on its children's offsets, so a breadth-first pass is enough.
    nodes: list[Node] = [root]
    offsets: dict[int, int] = {}
    cursor = 0
    index = 0
    while index < len(nodes):
        node = nodes[index]
        index += 1
        offsets[id(node)] = cursor
        cursor += node_size(node)
        for char in sorted(node.children):
            nodes.append(node.children[char])

    if offsets[id(root)] != 0:
        raise AssertionError("root must be at offset 0")

    output = bytearray()
    for node in nodes:
        if len(node.children) > 255:
            raise AssertionError("a trie node has more than 255 children")
        output.append(len(node.children))
        for char in sorted(node.children):
            child = node.children[char]
            code = ord(char)
            if code < 0xFF:
                output.append(code)
            else:
                output.extend((0xFF, (code >> 8) & 0xFF, code & 0xFF))
            flags = (0x80 if child.terminal else 0) | (0x40 if child.children else 0)
            if child.children:
                address = offsets[id(child)]
                if address >= (1 << 22):
                    raise AssertionError("dictionary exceeds the 22-bit address space")
                # The flags byte is the first address byte.
                output.append(flags | ((address >> 16) & 0x3F))
                output.extend(((address >> 8) & 0xFF, address & 0xFF))
            else:
                output.append(flags)
            if child.terminal:
                output.append(max(1, min(255, child.frequency)))

    if len(output) != cursor:
        raise AssertionError(f"wrote {len(output)} bytes, expected {cursor}")
    return output, len(nodes)


def node_size(node: Node) -> int:
    size = 1  # child count
    for child in node.children.values():
        size += 1 + 1  # character (ASCII) and flags
        if child.children:
            size += 2  # the flags byte holds the top address bits
        if child.terminal:
            size += 1
    return size


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("wordlist", type=Path)
    parser.add_argument(
        "-o",
        "--output",
        type=Path,
        default=Path("app/src/main/res/raw/main.dict"),
    )
    parser.add_argument("--limit", type=int, default=MAX_WORDS)
    parser.add_argument(
        "--extra",
        type=Path,
        help="optional supplemental word/count list merged over the main list",
    )
    args = parser.parse_args()

    counts = read_words(args.wordlist, args.limit)
    if args.extra:
        for word, count in read_words(args.extra, MAX_WORDS).items():
            counts[word] = max(counts.get(word, 0), count)
    data, node_count = build(frequencies(counts))
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_bytes(data)
    print(f"{len(counts)} words, {node_count} nodes, {len(data)} bytes -> {args.output}")


if __name__ == "__main__":
    main()
