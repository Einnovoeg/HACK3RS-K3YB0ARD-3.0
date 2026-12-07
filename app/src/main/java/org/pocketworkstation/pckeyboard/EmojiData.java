package org.pocketworkstation.pckeyboard;

import android.content.Context;
import android.util.Log;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Offline emoji catalogue, loaded once from {@code assets/emoji.tsv}.
 *
 * <p>The asset is generated from Unicode's emoji-test data and CLDR English
 * annotations by {@code dictgen/emoji_pack.py}. Each row carries the emoji, its
 * category, an English name, search keywords and whether it accepts a skin-tone
 * modifier. No network access is involved.
 */
final class EmojiData {

    private static final String TAG = "HK/Emoji";
    private static final String ASSET = "emoji.tsv";
    static final int MAX_SEARCH_RESULTS = 400;

    static final String RECENTS = "recents";
    static final String FAVOURITES = "favourites";

    static final String[] CATEGORIES = {
            "smileys", "people", "nature", "food", "travel",
            "activities", "objects", "symbols", "flags"
    };

    static final class Emoji {
        final String value;
        final String category;
        final String name;
        final boolean toneCapable;
        final String haystack;

        Emoji(String value, String category, String name, String keywords, boolean toneCapable) {
            this.value = value;
            this.category = category;
            this.name = name;
            this.toneCapable = toneCapable;
            this.haystack = (name + " " + keywords).toLowerCase(Locale.ROOT);
        }
    }

    private static List<Emoji> sAll;
    private static Map<String, Emoji> sByValue;

    private EmojiData() {
    }

    static synchronized List<Emoji> all(Context context) {
        if (sAll == null) {
            load(context);
        }
        return sAll;
    }

    private static void load(Context context) {
        List<Emoji> entries = new ArrayList<>(2048);
        Map<String, Emoji> byValue = new HashMap<>(3072);
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                context.getAssets().open(ASSET), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isEmpty() || line.startsWith("# ")) continue;
                String[] parts = line.split("\t", -1);
                if (parts.length < 5 || parts[0].isEmpty()) continue;
                Emoji emoji = new Emoji(parts[0], parts[1], parts[2], parts[3],
                        "1".equals(parts[4]));
                entries.add(emoji);
                byValue.put(emoji.value, emoji);
            }
        } catch (IOException e) {
            Log.w(TAG, "Unable to read " + ASSET, e);
        }
        sAll = entries;
        sByValue = byValue;
    }

    /** Emoji in one category, in catalogue order. */
    static List<Emoji> byCategory(Context context, String category) {
        List<Emoji> result = new ArrayList<>();
        for (Emoji emoji : all(context)) {
            if (emoji.category.equals(category)) {
                result.add(emoji);
            }
        }
        return result;
    }

    /** The catalogue entry for a stored emoji string, or {@code null}. */
    static Emoji byValue(Context context, String value) {
        all(context);
        return sByValue.get(value);
    }

    /**
     * Offline search over English names and CLDR keywords. Name-prefix matches
     * sort ahead of other matches; an empty query returns the whole catalogue.
     */
    static List<Emoji> search(Context context, String query, int limit) {
        List<Emoji> all = all(context);
        String needle = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        int cap = Math.max(1, limit);
        if (needle.isEmpty()) {
            return new ArrayList<>(all.subList(0, Math.min(cap, all.size())));
        }
        String[] tokens = needle.split("\\s+");
        List<Emoji> prefix = new ArrayList<>();
        List<Emoji> rest = new ArrayList<>();
        for (Emoji emoji : all) {
            boolean matches = true;
            for (String token : tokens) {
                if (!emoji.haystack.contains(token)) {
                    matches = false;
                    break;
                }
            }
            if (!matches) continue;
            if (emoji.name.toLowerCase(Locale.ROOT).startsWith(needle)) {
                prefix.add(emoji);
            } else {
                rest.add(emoji);
            }
        }
        List<Emoji> result = new ArrayList<>(Math.min(cap, prefix.size() + rest.size()));
        for (Emoji emoji : prefix) {
            if (result.size() >= cap) return result;
            result.add(emoji);
        }
        for (Emoji emoji : rest) {
            if (result.size() >= cap) return result;
            result.add(emoji);
        }
        return result;
    }

    /**
     * Applies a Fitzpatrick modifier to a tone-capable emoji.
     *
     * @param tone 0 for the default appearance, otherwise 1–5
     */
    static String applyTone(String emoji, int tone) {
        if (tone <= 0 || emoji == null || emoji.isEmpty()) return emoji;
        int[] codePoints = emoji.codePoints().toArray();
        if (codePoints.length == 0) return emoji;
        int modifier = 0x1F3FA + Math.min(5, tone);
        StringBuilder builder = new StringBuilder(emoji.length() + 2);
        builder.appendCodePoint(codePoints[0]);
        builder.appendCodePoint(modifier);
        boolean variation = false;
        for (int i = 1; i < codePoints.length; i++) {
            if (codePoints[i] == 0xFE0F) {
                variation = true;
            } else if (codePoints[i] != 0xFE0E) {
                builder.appendCodePoint(codePoints[i]);
            }
        }
        if (variation) builder.append('\uFE0F');
        return builder.toString();
    }
}
