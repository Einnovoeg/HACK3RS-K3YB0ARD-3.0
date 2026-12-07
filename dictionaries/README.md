# Bundled English dictionary

`en_frequency.txt` is the first 20,000 entries of the English frequency list
published by [FrequencyWords](https://github.com/hermitdave/FrequencyWords),
generated from the OpenSubtitles2018 corpus. The list is licensed
**CC BY-SA 4.0** (https://creativecommons.org/licenses/by-sa/4.0/);
FrequencyWords' own generator code is MIT. This project's
`dictgen/build_dictionary.py` is Apache 2.0, like the rest of the app.

`en_extra.txt` is a small supplemental list of keyboard and device words
("keyboard", "android", "dictionary", "emoji", "settings", ...) that the
subtitle corpus under-represents. It is original to this project.

`app/src/main/res/raw/main.dict` is generated from that list by
`dictgen/build_dictionary.py`. The binary format is the unversioned byte trie
read by `app/src/main/cpp/dictionary.cpp` (the same format the old 34-byte stub
used). The dictionary is data only; it is not linked into the app's code.

Rebuild it with:

```sh
python3 dictgen/build_dictionary.py dictionaries/en_frequency.txt \
    --extra dictionaries/en_extra.txt
```

The generated file is about 213 KiB (218,486 bytes) for 19,371 words after
filtering out non-letter entries and duplicates and merging the supplemental
list.
