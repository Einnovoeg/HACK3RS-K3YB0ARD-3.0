package org.pocketworkstation.pckeyboard;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;

/**
 * Out-of-box baseline, applied once to a brand new install.
 *
 * <p>Only an install with no stored preferences is configured here. A stored
 * preference means the keyboard has run before, so those values are the user's
 * own choices and an upgrade must never rewrite them: themes, background
 * effects and layout picks all survive.
 *
 * <p>Skipping an existing install is safe because each preference below is also
 * the fallback the keyboard uses when the preference is absent.
 */
final class KeyboardDefaults {

    private static final String STATE = "hk_defaults";
    private static final String KEY_VERSION = "version";
    private static final int VERSION = 1;

    private KeyboardDefaults() {
    }

    static void applyOnce(Context context) {
        SharedPreferences state = context.getSharedPreferences(STATE, Context.MODE_PRIVATE);
        if (state.getInt(KEY_VERSION, 0) >= VERSION) return;

        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        if (!prefs.getAll().isEmpty()) {
            state.edit().putInt(KEY_VERSION, VERSION).apply();
            return;
        }

        SharedPreferences.Editor editor = prefs.edit();
        // Shape: compact five-row in portrait, full five-row in landscape.
        editor.putString("pref_keyboard_mode_portrait", "1");
        editor.putString("pref_keyboard_mode_landscape", "2");
        editor.putString("pref_one_handed", "off");
        // Typing: suggestions and correction on, without an extra-strong mode.
        editor.putBoolean("show_suggestions", true);
        editor.putBoolean("auto_complete", true);
        editor.putBoolean("quick_fixes", true);
        editor.putString("pref_autocorrect_strength", "1");
        // Appearance: no animated backdrop, wallpaper, lighting or custom caps.
        // The speed, intensity, hue and brightness of a switched-off effect are
        // never read, so only the switches themselves are set. The theme is not
        // set either; KeyboardSwitcher picks the modern light/dark one on first run.
        editor.putString("pref_key_effect", "0");
        editor.putString("pref_key_press_effect", "0");
        editor.putString("pref_key_accent", "0");
        editor.putString("pref_key_rgb_mode", "0");
        editor.putString("pref_key_style", "1");
        editor.putString("pref_key_font", "0");
        editor.putString("pref_key_text_color", "0");
        editor.putString("pref_key_glyphs", "0");
        editor.putString("pref_key_tracking", "0");
        editor.putBoolean("pref_key_bold", false);
        editor.putString("pref_key_height_scale", "1.0");
        editor.putString("pref_top_row_scale", "1.0");
        editor.putString("pref_label_scale_v2", "1.0");
        editor.putString("pref_candidate_scale", "1.0");
        editor.putString("pref_key_radius", "10");
        editor.putString("pref_key_opacity", "100");
        editor.putString("pref_key_shadow", "100");
        editor.putString("pref_key_shadow_blur", "0");
        editor.putString("pref_background_dim", "0");
        editor.apply();

        // Background art lives in the device preference file used by the view.
        context.getSharedPreferences(context.getPackageName() + "_preferences",
                Context.MODE_PRIVATE).edit()
                .putString(BackgroundImages.PREF, "0").apply();
        AppearanceStudio.reset(context);

        state.edit().putInt(KEY_VERSION, VERSION).apply();
    }
}
