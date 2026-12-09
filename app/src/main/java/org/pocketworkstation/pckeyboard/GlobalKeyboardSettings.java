package org.pocketworkstation.pckeyboard;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import android.content.SharedPreferences;
import android.content.res.Resources;
import android.util.Log;

/**
 * Global current settings for the keyboard.
 * 
 * <p>
 * Yes, globals are evil. But the persisted shared preferences are global data
 * by definition, and trying to hide this by propagating the current manually
 * just adds a lot of complication. This is especially annoying due to Views
 * getting constructed in a way that doesn't support adding additional
 * constructor arguments, requiring post-construction method calls, which is
 * error-prone and fragile.
 * 
 * <p>
 * The comments below indicate which class is responsible for updating the
 * value, and for recreating keyboards or views as necessary. Other classes
 * MUST treat the fields as read-only values, and MUST NOT attempt to save
 * these values or results derived from them across re-initializations.

 * <p>This class deliberately centralises the persisted global state used by the
 * custom-drawn keyboard. It is not a place to store secrets or per-user data.
 */
public final class GlobalKeyboardSettings {
    protected static final String TAG = "HK/Globals";

    /* Simple prefs updated by this class */
    //
    // Read by Keyboard
    public int popupKeyboardFlags = 0x1;
    public float topRowScale = 1.0f;
    //
    // Read by LatinKeyboardView
    public boolean showTouchPos = false;
    //
    // Read by LatinIME
    public String suggestedPunctuation = "!?,.";
    public int keyboardModePortrait = 0;
    public int keyboardModeLandscape = 2;
    public boolean compactModeEnabled = true;  // always on
    /** One-handed side: "off", "left" or "right". */
    public String oneHandedMode = "off";
    /** Whether one-handed mode keeps the 1-0 row. */
    public boolean oneHandedNumberRow = false;
    public int ctrlAOverride = 0;
    public int chordingCtrlKey = 0;
    public int chordingAltKey = 0;
    public int chordingMetaKey = 0;
    public float keyClickVolume = 0.0f;
    public int keyClickMethod = 0;
    public int keySoundProfile = 0;
    public int keyStyle = 1;
    public int keyFont = 0;
    public int keyTextColor = 0;
    public int keyGlyphs = 0;
    public int keyEffect = 0;
    public float keyEffectSpeed = 1.0f;
    public float keyEffectIntensity = 0.85f;
    public int keyAccent = 0;
    public int keyPressEffect = 0;
    public int keyRgbMode = RGB_OFF;
    public float keyRgbSpeed = 1.0f;
    public int keyRgbHue = 0;
    public float keyRgbBrightness = 0.85f;
    public boolean keyBold = false;
    public float keyTracking = 0f;
    public int keyboardTheme = 0;
    public boolean capsLock = true;
    public boolean shiftLockModifiers = false;
    //
    // Read by LatinKeyboardBaseView
    public float labelScalePref = 1.0f;
    //
    // Read by CandidateView
    public float candidateScalePref = 1.0f;
    //
    // Read by PointerTracker
    public int sendSlideKeys = 0;
    
    /* Updated by LatinIME */
    //
    // Read by KeyboardSwitcher
    public int keyboardMode = 0;
    /** 0 = QWERTY, 1 = AZERTY, 2 = Dvorak; selects the full-mode letter layout. */
    public int keyboardLayout = 0;
    public boolean useExtension = false;
    //
    // Read by LatinKeyboardView and KeyboardSwitcher
    public float keyboardHeightPercent = 40.0f; // percent of screen height
    //
    // Read by LatinKeyboardBaseView
    public int hintMode = 0;
    public int renderMode = 1;
    //
    // Read by PointerTracker
    public int longpressTimeout = 400;
    /**
     * Milliseconds that a new touch keeps the key it landed on. A slow typist
     * lifts the finger a little to the side; without this window the release
     * point picked the neighbour key. 0 turns the lock off.
     */
    public int tapSettleMs = 60;
    /**
     * How far a tap may miss a key and still count: 0 exact key only,
     * 1 normal near-miss help, 2 forgiving (takes the nearest key).
     */
    public int tapTolerance = 1;
    //
    // Read by LatinIMESettings
    // These are cached values for informational display, don't use for other purposes
    public String editorPackageName; 
    public String editorFieldName; 
    public int editorFieldId; 
    public int editorInputType;

    /* Updated by KeyboardSwitcher */
    //
    // Used by LatinKeyboardBaseView and LatinIME

    /* Updated by LanguageSwitcher */
    //
    // Used by Keyboard and KeyboardSwitcher
    public Locale inputLocale = Locale.getDefault();

    // Auto pref implementation follows
    private Map<String, BooleanPref> mBoolPrefs = new HashMap<String, BooleanPref>();
    private Map<String, StringPref> mStringPrefs = new HashMap<String, StringPref>();
    /** RGB lighting modes. */
    public static final int RGB_OFF = 0;
    public static final int RGB_RAINBOW = 1;
    public static final int RGB_BREATHING = 2;
    public static final int RGB_WAVE = 3;
    public static final int RGB_REACTIVE = 4;
    public static final int RGB_STATIC = 5;

    public static final int FLAG_PREF_NONE = 0;
    public static final int FLAG_PREF_NEED_RELOAD = 0x1;
    public static final int FLAG_PREF_NEW_PUNC_LIST = 0x2;
    public static final int FLAG_PREF_RECREATE_INPUT_VIEW = 0x4;
    public static final int FLAG_PREF_RESET_KEYBOARDS = 0x8;
    public static final int FLAG_PREF_RESET_MODE_OVERRIDE = 0x10;
    private int mCurrentFlags = 0;
    
    /** Never let a corrupted or hand-edited value crash the keyboard. */
    static int parseInt(String val, int fallback) {
        try {
            return Integer.parseInt(val.trim());
        } catch (RuntimeException e) {
            return fallback;
        }
    }

    static float parseFloat(String val, float fallback) {
        try {
            return Float.parseFloat(val.trim());
        } catch (RuntimeException e) {
            return fallback;
        }
    }

    private interface BooleanPref {
        void set(boolean val);
        boolean getDefault();
        int getFlags();
    }

    private interface StringPref {
        void set(String val);
        String getDefault();
        int getFlags();
    }

    public void initPrefs(SharedPreferences prefs, Resources resources) {
        final Resources res = resources;

        addStringPref("pref_keyboard_mode_portrait", new StringPref() {
            public void set(String val) { keyboardModePortrait = parseInt(val, 0); }
            public String getDefault() { return res.getString(R.string.default_keyboard_mode_portrait); }
            public int getFlags() { return FLAG_PREF_RESET_KEYBOARDS | FLAG_PREF_RESET_MODE_OVERRIDE; }
        });

        addStringPref("pref_keyboard_mode_landscape", new StringPref() {
            public void set(String val) { keyboardModeLandscape = parseInt(val, 2); }
            public String getDefault() { return res.getString(R.string.default_keyboard_mode_landscape); }
            public int getFlags() { return FLAG_PREF_RESET_KEYBOARDS | FLAG_PREF_RESET_MODE_OVERRIDE; }
        });

        addStringPref("pref_key_layout", new StringPref() {
            public void set(String val) { keyboardLayout = parseInt(val, 0); }
            public String getDefault() { return "0"; }
            // A different layout means different key files, so drop the cached keyboards
            // and rebuild the view that shows them.
            public int getFlags() { return FLAG_PREF_RESET_KEYBOARDS | FLAG_PREF_RECREATE_INPUT_VIEW; }
        });

        addStringPref("pref_one_handed", new StringPref() {
            public void set(String val) { oneHandedMode = val == null ? "off" : val; }
            public String getDefault() { return res.getString(R.string.default_one_handed); }
            public int getFlags() { return FLAG_PREF_NONE; }
        });

        addBooleanPref("pref_one_handed_number_row", new BooleanPref() {
            public void set(boolean val) { oneHandedNumberRow = val; }
            public boolean getDefault() { return false; }
            public int getFlags() { return FLAG_PREF_NONE; }
        });

        addStringPref("pref_tap_settle_ms", new StringPref() {
            public void set(String val) { tapSettleMs = Math.max(0, Math.min(300, parseInt(val, 60))); }
            public String getDefault() { return "60"; }
            public int getFlags() { return FLAG_PREF_NONE; }
        });

        addStringPref("pref_tap_tolerance", new StringPref() {
            public void set(String val) { tapTolerance = Math.max(0, Math.min(2, parseInt(val, 1))); }
            public String getDefault() { return "1"; }
            public int getFlags() { return FLAG_PREF_NONE; }
        });

        addStringPref("pref_slide_keys_int", new StringPref() {
            public void set(String val) { sendSlideKeys = parseInt(val, 0); }
            public String getDefault() { return "0"; }
            public int getFlags() { return FLAG_PREF_NONE; }
        });

        addBooleanPref("pref_touch_pos", new BooleanPref() {
            public void set(boolean val) { showTouchPos = val; }
            public boolean getDefault() { return false; }
            public int getFlags() { return FLAG_PREF_NONE; }
        });

        addStringPref("pref_popup_content", new StringPref() {
            public void set(String val) { popupKeyboardFlags = parseInt(val, 0); }
            public String getDefault() { return res.getString(R.string.default_popup_content); }
            public int getFlags() { return FLAG_PREF_RESET_KEYBOARDS; }
        });

        addStringPref("pref_suggested_punctuation", new StringPref() {
            public void set(String val) { suggestedPunctuation = val; }
            public String getDefault() { return res.getString(R.string.suggested_punctuations_default); }
            public int getFlags() { return FLAG_PREF_NEW_PUNC_LIST; }
        });

        addStringPref("pref_label_scale_v2", new StringPref() {
            public void set(String val) { labelScalePref = parseFloat(val, 1.0f); }
            public String getDefault() { return "1.0"; }
            public int getFlags() { return FLAG_PREF_RECREATE_INPUT_VIEW; }
        });

        addStringPref("pref_candidate_scale", new StringPref() {
            public void set(String val) { candidateScalePref = parseFloat(val, 1.0f); }
            public String getDefault() { return "1.0"; }
            public int getFlags() { return FLAG_PREF_RESET_KEYBOARDS; }
        });

        addStringPref("pref_top_row_scale", new StringPref() {
            public void set(String val) { topRowScale = parseFloat(val, 1.0f); }
            public String getDefault() { return "1.0"; }
            public int getFlags() { return FLAG_PREF_RESET_KEYBOARDS; }
        });

        addStringPref("pref_ctrl_a_override", new StringPref() {
            public void set(String val) { ctrlAOverride = parseInt(val, 0); }
            public String getDefault() { return res.getString(R.string.default_ctrl_a_override); }
            public int getFlags() { return FLAG_PREF_RESET_KEYBOARDS; }
        });

        addStringPref("pref_chording_ctrl_key", new StringPref() {
            public void set(String val) { chordingCtrlKey = parseInt(val, 0); }
            public String getDefault() { return res.getString(R.string.default_chording_ctrl_key); }
            public int getFlags() { return FLAG_PREF_RESET_KEYBOARDS; }
        });

        addStringPref("pref_chording_alt_key", new StringPref() {
            public void set(String val) { chordingAltKey = parseInt(val, 0); }
            public String getDefault() { return res.getString(R.string.default_chording_alt_key); }
            public int getFlags() { return FLAG_PREF_RESET_KEYBOARDS; }
        });

        addStringPref("pref_chording_meta_key", new StringPref() {
            public void set(String val) { chordingMetaKey = parseInt(val, 0); }
            public String getDefault() { return res.getString(R.string.default_chording_meta_key); }
            public int getFlags() { return FLAG_PREF_RESET_KEYBOARDS; }
        });

        addStringPref("pref_click_volume", new StringPref() {
            public void set(String val) { keyClickVolume = parseFloat(val, 0f); }
            public String getDefault() { return res.getString(R.string.default_click_volume); }
            public int getFlags() { return FLAG_PREF_NONE; }
        });

        addStringPref("pref_click_method", new StringPref() {
            public void set(String val) { keyClickMethod = parseInt(val, 0); }
            public String getDefault() { return res.getString(R.string.default_click_method); }
            public int getFlags() { return FLAG_PREF_NONE; }
        });

        addStringPref("pref_key_style", new StringPref() {
            public void set(String val) { keyStyle = parseInt(val, 1); }
            public String getDefault() { return res.getString(R.string.default_key_style); }
            public int getFlags() { return FLAG_PREF_NONE; }
        });

        addStringPref("pref_key_font", new StringPref() {
            public void set(String val) { keyFont = parseInt(val, 0); }
            public String getDefault() { return res.getString(R.string.default_key_font); }
            public int getFlags() { return FLAG_PREF_NONE; }
        });

        addStringPref("pref_key_text_color", new StringPref() {
            public void set(String val) { keyTextColor = parseInt(val, 0); }
            public String getDefault() { return res.getString(R.string.default_key_text_color); }
            public int getFlags() { return FLAG_PREF_NONE; }
        });

        addBooleanPref("pref_key_bold", new BooleanPref() {
            public void set(boolean val) { keyBold = val; }
            public boolean getDefault() { return false; }
            public int getFlags() { return FLAG_PREF_NONE; }
        });

        addStringPref("pref_key_tracking", new StringPref() {
            public void set(String val) {
                try {
                    keyTracking = Float.parseFloat(val);
                } catch (RuntimeException e) {
                    keyTracking = 0f;
                }
            }
            public String getDefault() { return "0"; }
            public int getFlags() { return FLAG_PREF_NONE; }
        });

        addStringPref("pref_key_effect", new StringPref() {
            public void set(String val) { keyEffect = parseInt(val, 0); }
            public String getDefault() { return res.getString(R.string.default_key_effect); }
            public int getFlags() { return FLAG_PREF_NONE; }
        });

        addStringPref("pref_key_effect_speed", new StringPref() {
            public void set(String val) {
                try { keyEffectSpeed = Float.parseFloat(val); }
                catch (RuntimeException e) { keyEffectSpeed = 1.0f; }
                keyEffectSpeed = Math.max(0.2f, Math.min(3.0f, keyEffectSpeed));
            }
            public String getDefault() { return res.getString(R.string.default_background_animation_speed); }
            public int getFlags() { return FLAG_PREF_NONE; }
        });

        addStringPref("pref_key_effect_intensity", new StringPref() {
            public void set(String val) {
                try { keyEffectIntensity = Float.parseFloat(val) / 100f; }
                catch (RuntimeException e) { keyEffectIntensity = 0.85f; }
                keyEffectIntensity = Math.max(0.1f, Math.min(1.0f, keyEffectIntensity));
            }
            public String getDefault() { return res.getString(R.string.default_background_animation_intensity); }
            public int getFlags() { return FLAG_PREF_NONE; }
        });

        addStringPref("pref_key_accent", new StringPref() {
            public void set(String val) {
                try { keyAccent = Integer.parseInt(val); }
                catch (RuntimeException e) { keyAccent = 0; }
            }
            public String getDefault() { return res.getString(R.string.default_key_accent); }
            public int getFlags() { return FLAG_PREF_NONE; }
        });

        addStringPref("pref_key_press_effect", new StringPref() {
            public void set(String val) { keyPressEffect = parseInt(val, 0); }
            public String getDefault() { return res.getString(R.string.default_key_press_effect); }
            public int getFlags() { return FLAG_PREF_NONE; }
        });

        addStringPref("pref_key_rgb_mode", new StringPref() {
            public void set(String val) { keyRgbMode = parseInt(val, RGB_OFF); }
            public String getDefault() { return res.getString(R.string.default_key_rgb_mode); }
            public int getFlags() { return FLAG_PREF_NONE; }
        });

        addStringPref("pref_key_rgb_speed", new StringPref() {
            public void set(String val) {
                try { keyRgbSpeed = Float.parseFloat(val); }
                catch (RuntimeException e) { keyRgbSpeed = 1.0f; }
            }
            public String getDefault() { return res.getString(R.string.default_key_rgb_speed); }
            public int getFlags() { return FLAG_PREF_NONE; }
        });

        addStringPref("pref_key_rgb_hue", new StringPref() {
            public void set(String val) {
                try { keyRgbHue = Integer.parseInt(val); }
                catch (RuntimeException e) { keyRgbHue = 0; }
            }
            public String getDefault() { return res.getString(R.string.default_key_rgb_hue); }
            public int getFlags() { return FLAG_PREF_NONE; }
        });

        addStringPref("pref_key_rgb_brightness", new StringPref() {
            public void set(String val) {
                try { keyRgbBrightness = Float.parseFloat(val); }
                catch (RuntimeException e) { keyRgbBrightness = 0.85f; }
            }
            public String getDefault() { return res.getString(R.string.default_key_rgb_brightness); }
            public int getFlags() { return FLAG_PREF_NONE; }
        });

        addStringPref("pref_key_glyphs", new StringPref() {
            public void set(String val) { keyGlyphs = parseInt(val, 0); }
            public String getDefault() { return res.getString(R.string.default_key_glyphs); }
            public int getFlags() { return FLAG_PREF_NONE; }
        });

        addStringPref("pref_key_sound_profile", new StringPref() {
            public void set(String val) { keySoundProfile = parseInt(val, 0); }
            public String getDefault() { return res.getString(R.string.default_key_sound_profile); }
            public int getFlags() { return FLAG_PREF_NONE; }
        });

        addBooleanPref("pref_caps_lock", new BooleanPref() {
            public void set(boolean val) { capsLock = val; }
            public boolean getDefault() { return res.getBoolean(R.bool.default_caps_lock); }
            public int getFlags() { return FLAG_PREF_NONE; }
        });

        addBooleanPref("pref_shift_lock_modifiers", new BooleanPref() {
            public void set(boolean val) { shiftLockModifiers = val; }
            public boolean getDefault() { return res.getBoolean(R.bool.default_shift_lock_modifiers); }
            public int getFlags() { return FLAG_PREF_NONE; }
        });

        // Set initial values
        for (String key : mBoolPrefs.keySet()) {
            BooleanPref pref = mBoolPrefs.get(key);
            pref.set(prefs.getBoolean(key, pref.getDefault()));
        }
        for (String key : mStringPrefs.keySet()) {
            StringPref pref = mStringPrefs.get(key);
            pref.set(prefs.getString(key, pref.getDefault()));
        }
    }
    
    public void sharedPreferenceChanged(SharedPreferences prefs, String key) {
        boolean found = false;
        mCurrentFlags = FLAG_PREF_NONE;
        BooleanPref bPref = mBoolPrefs.get(key);
        if (bPref != null) {
            found = true;
            bPref.set(prefs.getBoolean(key, bPref.getDefault()));
            mCurrentFlags |= bPref.getFlags(); 
        }
        StringPref sPref = mStringPrefs.get(key);
        if (sPref != null) {
            found = true;
            sPref.set(prefs.getString(key, sPref.getDefault()));
            mCurrentFlags |= sPref.getFlags(); 
        }
        //if (!found) Log.i(TAG, "sharedPreferenceChanged: unhandled key=" + key);
    }
    
    public boolean hasFlag(int flag) {
        if ((mCurrentFlags & flag) != 0) {
            mCurrentFlags &= ~flag;
            return true;
        }
        return false;
    }
    
    public int unhandledFlags() {
        return mCurrentFlags;
    }

    public boolean isOneHanded() {
        return "left".equals(oneHandedMode) || "right".equals(oneHandedMode);
    }

    private void addBooleanPref(String key, BooleanPref setter) {
        mBoolPrefs.put(key, setter);
    }

    private void addStringPref(String key, StringPref setter) {
        mStringPrefs.put(key, setter);
    }
}
