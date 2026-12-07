package org.pocketworkstation.pckeyboard;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Build;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Appearance Studio state: a photo background, a palette generated from that
 * photo (or from Material You), saved favourite palettes, and the active mode.
 *
 * <p>Everything is local. The cropped photo lives in the app's private files
 * directory and the palette/favourites live in app-private preferences. No
 * image ever leaves the device and no network access is involved.
 */
public final class AppearanceStudio {

    static final String MODE_THEME = "theme";
    static final String MODE_PHOTO = "photo";
    static final String MODE_PALETTE = "palette";
    static final String MODE_DYNAMIC = "dynamic";

    private static final String TAG = "HK/Appearance";
    private static final String PREFS = "hk_appearance";
    private static final String KEY_MODE = "mode";
    private static final String KEY_PALETTE = "palette";
    private static final String KEY_PHOTO = "photo";
    private static final String KEY_FAVOURITES = "favourites";
    private static final String PHOTO_DIR = "appearance";
    private static final String PHOTO_NAME = "keyboard_background.jpg";

    private AppearanceStudio() {
    }

    /** Six colours that fully describe a generated keyboard theme. */
    public static final class Palette {
        public final int panel;
        public final int key;
        public final int pressed;
        public final int text;
        public final int hint;
        public final int accent;

        Palette(int panel, int key, int pressed, int text, int hint, int accent) {
            this.panel = panel;
            this.key = key;
            this.pressed = pressed;
            this.text = text;
            this.hint = hint;
            this.accent = accent;
        }

        JSONObject toJson() {
            JSONObject object = new JSONObject();
            try {
                object.put("panel", panel);
                object.put("key", key);
                object.put("pressed", pressed);
                object.put("text", text);
                object.put("hint", hint);
                object.put("accent", accent);
            } catch (JSONException ignored) {
                // primitive values cannot fail, this is for API completeness
            }
            return object;
        }

        static Palette fromJson(JSONObject object) {
            if (object == null) return null;
            try {
                return new Palette(object.getInt("panel"), object.getInt("key"),
                        object.getInt("pressed"), object.getInt("text"),
                        object.getInt("hint"), object.getInt("accent"));
            } catch (JSONException e) {
                return null;
            }
        }
    }

    /** A saved palette that can be re-applied later. */
    static final class Favourite {
        final String name;
        final Palette palette;

        Favourite(String name, Palette palette) {
            this.name = name;
            this.palette = palette;
        }
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static String mode(Context context) {
        return prefs(context).getString(KEY_MODE, MODE_THEME);
    }

    static boolean isPhotoMode(Context context) {
        return MODE_PHOTO.equals(mode(context));
    }

    /** The active generated palette, or null when a built-in theme is in use. */
    static Palette activePalette(Context context) {
        if (MODE_THEME.equals(mode(context))) return null;
        return storedPalette(context);
    }

    private static Palette storedPalette(Context context) {
        String raw = prefs(context).getString(KEY_PALETTE, null);
        if (raw == null) return null;
        try {
            return Palette.fromJson(new JSONObject(raw));
        } catch (JSONException e) {
            return null;
        }
    }

    /** Absolute path of the cropped photo, or null when there is none. */
    static String photoPath(Context context) {
        if (!isPhotoMode(context)) return null;
        String path = prefs(context).getString(KEY_PHOTO, null);
        if (path == null) return null;
        return new File(path).isFile() ? path : null;
    }

    static boolean applyPhoto(Context context, File cropped, Palette palette) {
        File directory = new File(context.getFilesDir(), PHOTO_DIR);
        if (!directory.exists() && !directory.mkdirs()) {
            Log.w(TAG, "Unable to create appearance directory");
            return false;
        }
        File destination = new File(directory, PHOTO_NAME);
        try {
            copy(cropped, destination);
        } catch (IOException e) {
            Log.w(TAG, "Unable to store cropped photo", e);
            return false;
        }
        prefs(context).edit()
                .putString(KEY_MODE, MODE_PHOTO)
                .putString(KEY_PALETTE, palette.toJson().toString())
                .putString(KEY_PHOTO, destination.getAbsolutePath())
                .apply();
        return true;
    }

    static void applyPalette(Context context, Palette palette, String mode) {
        prefs(context).edit()
                .putString(KEY_MODE, mode)
                .putString(KEY_PALETTE, palette.toJson().toString())
                .apply();
    }

    /** Applies one of the saved favourites without a photo. */
    static void applyFavourite(Context context, Palette palette) {
        applyPalette(context, palette, MODE_PALETTE);
    }

    /** Returns to the built-in theme and drops the custom photo/palette. */
    static void reset(Context context) {
        prefs(context).edit()
                .remove(KEY_MODE)
                .remove(KEY_PALETTE)
                .remove(KEY_PHOTO)
                .apply();
        File photo = new File(new File(context.getFilesDir(), PHOTO_DIR), PHOTO_NAME);
        if (photo.isFile()) {
            // Best effort: a stale file is harmless if deletion fails.
            //noinspection ResultOfMethodCallIgnored
            photo.delete();
        }
    }

    static List<Favourite> favourites(Context context) {
        List<Favourite> result = new ArrayList<>();
        String raw = prefs(context).getString(KEY_FAVOURITES, null);
        if (raw == null) return result;
        try {
            JSONArray array = new JSONArray(raw);
            for (int i = 0; i < array.length(); i++) {
                JSONObject object = array.optJSONObject(i);
                if (object == null) continue;
                Palette palette = Palette.fromJson(object.optJSONObject("palette"));
                if (palette != null) {
                    result.add(new Favourite(object.optString("name", "Studio"), palette));
                }
            }
        } catch (JSONException ignored) {
            // a corrupted list is simply discarded
        }
        return result;
    }

    static void saveFavourite(Context context, Palette palette) {
        List<Favourite> favourites = favourites(context);
        favourites.add(new Favourite("Studio " + (favourites.size() + 1), palette));
        writeFavourites(context, favourites);
    }

    static void deleteFavourite(Context context, int index) {
        List<Favourite> favourites = favourites(context);
        if (index < 0 || index >= favourites.size()) return;
        favourites.remove(index);
        writeFavourites(context, favourites);
    }

    private static void writeFavourites(Context context, List<Favourite> favourites) {
        JSONArray array = new JSONArray();
        for (Favourite favourite : favourites) {
            array.put(favouriteJson(favourite));
        }
        prefs(context).edit().putString(KEY_FAVOURITES, array.toString()).apply();
    }

    private static JSONObject favouriteJson(Favourite favourite) {
        JSONObject object = new JSONObject();
        try {
            object.put("name", favourite.name);
            object.put("palette", favourite.palette.toJson());
        } catch (JSONException ignored) {
            // Strings and JSON objects always encode; kept for the checked API.
        }
        return object;
    }

    /** Extracts a balanced keyboard palette from a photo. */
    static Palette extract(Bitmap source) {
        if (source == null) return null;
        final int size = 56;
        Bitmap small = Bitmap.createScaledBitmap(source, size, size, true);
        int[] pixels = new int[size * size];
        small.getPixels(pixels, 0, size, 0, 0, size, size);
        if (small != source) small.recycle();

        Map<Integer, Integer> buckets = new HashMap<>();
        long red = 0, green = 0, blue = 0;
        int counted = 0;
        for (int pixel : pixels) {
            if (Color.alpha(pixel) < 32) continue;
            int r = Color.red(pixel), g = Color.green(pixel), b = Color.blue(pixel);
            red += r;
            green += g;
            blue += b;
            counted++;
            int bucket = ((r >> 4) << 8) | ((g >> 4) << 4) | (b >> 4);
            buckets.merge(bucket, 1, Integer::sum);
        }
        if (counted == 0) return null;

        int base = Color.rgb((int) (red / counted), (int) (green / counted),
                (int) (blue / counted));
        int accent = base;
        double best = -1;
        float[] hsv = new float[3];
        for (Map.Entry<Integer, Integer> entry : buckets.entrySet()) {
            int key = entry.getKey();
            int color = Color.rgb(((key >> 8) & 0xF) * 17, ((key >> 4) & 0xF) * 17,
                    (key & 0xF) * 17);
            Color.colorToHSV(color, hsv);
            double score = entry.getValue()
                    * (0.18 + hsv[1] * 1.9)
                    * (0.25 + hsv[2] * 0.9);
            if (score > best) {
                best = score;
                accent = color;
            }
        }

        boolean dark = Color.luminance(base) < 0.45;
        int panel;
        int key;
        int text;
        int pressed;
        if (dark) {
            panel = blend(base, 0xFF06080B, 0.72f);
            key = blend(panel, 0xFFFFFFFF, 0.16f);
            text = 0xFFF5F8FC;
            pressed = blend(accent, key, 0.62f);
        } else {
            panel = blend(base, 0xFFF8FAFD, 0.80f);
            key = blend(0xFFFFFFFF, panel, 0.82f);
            text = 0xFF14181E;
            pressed = blend(accent, key, 0.42f);
        }
        if (Math.abs(Color.luminance(accent) - Color.luminance(panel)) < 0.18) {
            accent = dark ? blend(accent, 0xFFFFFFFF, 0.55f)
                    : blend(accent, 0xFF000000, 0.35f);
        }
        int hint = blend(text, panel, 0.55f);
        return new Palette(panel, key, pressed, text, hint, accent);
    }

    /** Material You palette on Android 12+, or null on older devices. */
    static Palette dynamic(Context context) {
        if (Build.VERSION.SDK_INT < 31) return null;
        boolean night = (context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        int panel = context.getColor(night
                ? android.R.color.system_neutral1_900 : android.R.color.system_neutral1_50);
        int key = context.getColor(night
                ? android.R.color.system_neutral2_800 : android.R.color.system_neutral1_100);
        int accent = context.getColor(night
                ? android.R.color.system_accent1_200 : android.R.color.system_accent1_600);
        int text = night ? 0xFFF3F6FA : 0xFF15181D;
        int pressed = blend(accent, key, night ? 0.55f : 0.35f);
        int hint = blend(text, panel, 0.55f);
        return new Palette(panel, key, pressed, text, hint, accent);
    }

    /** Aspect ratio of the keyboard surface, used for cropping. */
    static float keyboardAspect(Context context) {
        // With a live keyboard, crop to its exact on-screen shape.
        android.view.View keyboard = LatinKeyboardBaseView.lastInstance();
        if (keyboard != null && keyboard.getWidth() > 0 && keyboard.getHeight() > 0) {
            float live = keyboard.getWidth() / (float) keyboard.getHeight();
            return clampAspect(live);
        }
        float percent = 40f;
        if (LatinIME.sKeyboardSettings != null) {
            percent = LatinIME.sKeyboardSettings.keyboardHeightPercent;
        }
        percent = Math.max(20f, Math.min(70f, percent));
        int width = context.getResources().getDisplayMetrics().widthPixels;
        int height = context.getResources().getDisplayMetrics().heightPixels;
        float aspect = width / Math.max(1f, height * percent / 100f);
        return clampAspect(aspect);
    }

    private static float clampAspect(float aspect) {
        return Math.max(0.9f, Math.min(2.8f, aspect));
    }

    /** Blends {@code first} over {@code second}; amount is the weight of first. */
    static int blend(int first, int second, float amount) {
        float weight = Math.max(0f, Math.min(1f, amount));
        float inverse = 1f - weight;
        return Color.rgb(
                Math.round(Color.red(first) * weight + Color.red(second) * inverse),
                Math.round(Color.green(first) * weight + Color.green(second) * inverse),
                Math.round(Color.blue(first) * weight + Color.blue(second) * inverse));
    }

    private static void copy(File source, File destination) throws IOException {
        Files.copy(source.toPath(), destination.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }
}
