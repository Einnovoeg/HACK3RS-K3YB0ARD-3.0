package org.pocketworkstation.pckeyboard;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;

/** Persists recent and favourite emoji plus the selected skin tone. */
final class EmojiStore {

    private static final String PREFS = "hk_emoji";
    private static final String KEY_RECENT = "recent";
    private static final String KEY_FAVOURITES = "favourites";
    private static final String KEY_TONE = "tone";

    static final int MAX_RECENT = 36;
    static final int MAX_FAVOURITES = 240;

    private EmojiStore() {
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static int tone(Context context) {
        int tone = prefs(context).getInt(KEY_TONE, 0);
        return Math.max(0, Math.min(5, tone));
    }

    static void setTone(Context context, int tone) {
        prefs(context).edit().putInt(KEY_TONE, Math.max(0, Math.min(5, tone))).apply();
    }

    static List<String> recents(Context context) {
        return read(prefs(context).getString(KEY_RECENT, null));
    }

    static List<String> favourites(Context context) {
        return read(prefs(context).getString(KEY_FAVOURITES, null));
    }

    static boolean isFavourite(Context context, String emoji) {
        return favourites(context).contains(emoji);
    }

    /** Adds a clip to the front of recents and trims the tail. */
    static void addRecent(Context context, String emoji) {
        List<String> entries = recents(context);
        entries.remove(emoji);
        entries.add(0, emoji);
        while (entries.size() > MAX_RECENT) {
            entries.remove(entries.size() - 1);
        }
        write(context, KEY_RECENT, entries);
    }

    /** Toggles a favourite and reports the new state. */
    static boolean toggleFavourite(Context context, String emoji) {
        List<String> entries = favourites(context);
        boolean added;
        if (entries.contains(emoji)) {
            entries.remove(emoji);
            added = false;
        } else {
            entries.add(0, emoji);
            while (entries.size() > MAX_FAVOURITES) {
                entries.remove(entries.size() - 1);
            }
            added = true;
        }
        write(context, KEY_FAVOURITES, entries);
        return added;
    }

    private static List<String> read(String raw) {
        List<String> result = new ArrayList<>();
        if (raw == null) return result;
        try {
            JSONArray array = new JSONArray(raw);
            for (int i = 0; i < array.length(); i++) {
                String value = array.optString(i, "");
                if (!value.isEmpty()) result.add(value);
            }
        } catch (JSONException ignored) {
            // a corrupted list is simply discarded
        }
        return result;
    }

    private static void write(Context context, String key, List<String> values) {
        JSONArray array = new JSONArray();
        for (String value : values) {
            array.put(value);
        }
        prefs(context).edit().putString(key, array.toString()).apply();
    }
}
