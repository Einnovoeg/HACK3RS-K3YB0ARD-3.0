package org.pocketworkstation.pckeyboard;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.SystemClock;
import android.util.Log;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.inputmethod.InputConnection;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.SoundEffectConstants;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

/**
 * Controller surface drawn over the keyboard. Every control emits real Android
 * gamepad key events (KEYCODE_BUTTON_*) through the current input connection,
 * so apps and emulators that map a controller receive them exactly as if a
 * physical pad were attached.
 */
public class GamepadPanel {

    // 0 = Xbox, 1 = Switch, 2 = PlayStation
    public static final String PREF_GLYPHS = "pref_gamepad_glyphs";
    public static final String PREF_THEME = "pref_gamepad_theme";
    public static final String PREF_BACKGROUND = "pref_gamepad_background";
    public static final String PREF_SWAP = "pref_gamepad_swap";

    private static PopupWindow sWindow;

    /** True while the controller surface is on screen. */
    public static boolean isShowing() {
        return sWindow != null && sWindow.isShowing();
    }

    /** Hides the controller surface and returns to the normal keyboard. */
    public static void dismiss() {
        if (sWindow != null) {
            sWindow.dismiss();
            sWindow = null;
        }
    }

    /** Theme order must match KeyboardSwitcher.THEMES. */
    static final String[] THEME_NAMES = {
            "ics", "gingerbread", "stone_bold", "trans_neon",
            "material_dark", "material_light", "ics_darker", "material_black",
            "modern_dark", "modern_light", "modern_clear", "modern_oled",
            "wood", "ocean", "forest", "sunset",
            "nebula", "rose", "sandstone", "midnight",
            "aurora", "cyberpunk", "paper", "carbon",
            "lagoon", "ember", "cobalt", "blossom", "glacier", "obsidian",
            "orchid", "reef", "crimson", "arctic", "graphite", "solar"
    };

    private static final int CODE_A = KeyEvent.KEYCODE_BUTTON_A;
    private static final int CODE_B = KeyEvent.KEYCODE_BUTTON_B;
    private static final int CODE_X = KeyEvent.KEYCODE_BUTTON_X;
    private static final int CODE_Y = KeyEvent.KEYCODE_BUTTON_Y;
    private static final int CODE_L1 = KeyEvent.KEYCODE_BUTTON_L1;
    private static final int CODE_R1 = KeyEvent.KEYCODE_BUTTON_R1;
    private static final int CODE_L2 = KeyEvent.KEYCODE_BUTTON_L2;
    private static final int CODE_R2 = KeyEvent.KEYCODE_BUTTON_R2;

    private static int intPref(Context context, String key, int fallback) {
        SharedPreferences prefs = context.getSharedPreferences(
                context.getPackageName() + "_preferences", Context.MODE_PRIVATE);
        try {
            return Integer.parseInt(prefs.getString(key, Integer.toString(fallback)));
        } catch (ClassCastException e) {
            // Written as a boolean by a checkbox row.
            try {
                return prefs.getBoolean(key, fallback != 0) ? 1 : 0;
            } catch (ClassCastException ignored) {
                return fallback;
            }
        } catch (RuntimeException e) {
            return fallback;
        }
    }

    /** Theme index for the pad: its own choice, else the keyboard theme. */
    static int resolvedTheme(Context context) {
        int value = intPref(context, PREF_THEME, -1);
        if (value < 0) {
            value = LatinIME.sKeyboardSettings == null ? 8
                    : LatinIME.sKeyboardSettings.keyboardTheme;
        }
        return Math.max(0, Math.min(value, THEME_NAMES.length - 1));
    }

    /** Background art index for the pad: its own choice, else the keyboard's. */
    static int resolvedBackground(Context context) {
        int value = intPref(context, PREF_BACKGROUND, -1);
        if (value < 0) return BackgroundImages.selected(context);
        return Math.max(0, Math.min(value, BackgroundImages.DRAWABLES.length - 1));
    }

    static boolean swapSides(Context context) {
        return intPref(context, PREF_SWAP, 0) != 0;
    }

    public static int glyphSet(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(
                context.getPackageName() + "_preferences", Context.MODE_PRIVATE);
        try {
            return Integer.parseInt(prefs.getString(PREF_GLYPHS, "0"));
        } catch (RuntimeException e) {
            return 0;
        }
    }

    /** Face button label for a position: 0 bottom, 1 right, 2 top, 3 left. */
    static String faceLabel(int set, int position) {
        switch (set) {
            case 1: // Switch: B A Y X clockwise from bottom
                return new String[]{"B", "A", "Y", "X"}[position];
            case 2: // PlayStation: cross circle triangle square
                return new String[]{"\u2715", "\u25cb", "\u25b3", "\u25a1"}[position];
            default: // Xbox: A B Y X
                return new String[]{"A", "B", "Y", "X"}[position];
        }
    }

    /** Key code for a face button position (semantics follow the physical pad). */
    static int faceCode(int set, int position) {
        // Nintendo swaps A/B relative to Xbox; PlayStation uses the same layout
        // as Xbox but with its own marks.
        switch (set) {
            case 1:
                return new int[]{CODE_B, CODE_A, CODE_Y, CODE_X}[position];
            default:
                return new int[]{CODE_A, CODE_B, CODE_Y, CODE_X}[position];
        }
    }

    static String shoulderLabel(int set, boolean right) {
        if (set == 1) return right ? "R" : "L";
        if (set == 2) return right ? "R1" : "L1";
        return right ? "RB" : "LB";
    }

    static String triggerLabel(int set, boolean right) {
        if (set == 1) return right ? "ZR" : "ZL";
        if (set == 2) return right ? "R2" : "L2";
        return right ? "RT" : "LT";
    }

    /** Smallest build factor used to fit a short keyboard area, as in landscape. */
    private static final float MIN_SCALE = 0.45f;

    public static void show(final LatinIME ime, View anchor) {
        if (isShowing()) {
            dismiss();
            return;
        }
        show(ime, anchor, false, 1f);
    }

    /**
     * Opens the pad for the gamepad keyboard layout. The window must not take focus:
     * a focused window without an editor makes the system hide the keyboard at once.
     * The pad takes the whole keyboard area, the keys under it are drawn transparent,
     * and the pad carries no close button: it has a Settings button instead, because
     * the layout is changed where it was chosen.
     */
    public static void showAsLayout(final LatinIME ime, View anchor) {
        if (isShowing()) {
            dismiss();
        }
        show(ime, anchor, true, 1f);
    }

    /**
     * Builds and shows the pad.
     *
     * @param asLayout true when the pad is the chosen keyboard layout: it then fills
     *                 the keyboard area, hides the keys behind it, does not take
     *                 focus and drops the close and back-to-keyboard buttons
     * @param scale    size factor below 1 when the pad must fit a short keyboard
     *                 area, as in landscape
     */
    private static void show(final LatinIME ime, View anchor, boolean asLayout, float scale) {
        final Context context = ime;
        final float density = context.getResources().getDisplayMetrics().density * scale;
        final int theme = resolvedTheme(context);
        final int keyColor = themeColor(context, theme, "key", 0xFF23262B);
        final int pressedColor = themeColor(context, theme, "key_pressed", 0xFF3A3F45);
        final int textColor = themeColor(context, theme, "key_text", 0xFFEDEDED);
        final int strokeColor = themeColor(context, theme, "key_stroke", 0xFF3A3F45);
        final int panelColor = themeColor(context, theme, "panel", 0xEE101216);
        final int set = glyphSet(context);

        final int bgIndex = resolvedBackground(context);
        final boolean hasArt = bgIndex > 0;
        // Art needs a lighter scrim so it stays visible behind the caps.
        final int plateColor = hasArt ? ((panelColor & 0x00FFFFFF) | 0xB4000000) : panelColor;

        // The layout pad fills the keyboard edge to edge, so it has square corners
        // there. The one-off pad keeps floating rounded corners over the keys.
        final float corner = asLayout ? 0f : 16 * density;

        FrameLayout frame = new FrameLayout(context);
        GradientDrawable panel = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM, new int[]{plateColor, plateColor});
        panel.setCornerRadius(corner);
        panel.setStroke(Math.max(1, (int) density), strokeColor);
        if (hasArt) {
            // Art is painted by a drawable that reports no intrinsic size: a plain
            // bitmap drawable would make the wrapped popup measure screen-height.
            android.graphics.drawable.Drawable art =
                    context.getDrawable(BackgroundImages.DRAWABLES[bgIndex]);
            frame.setBackground(new ArtPlate(art, plateColor, corner,
                    Math.max(1, (int) density), strokeColor));
        } else {
            frame.setBackground(panel);
        }

        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding((int) (10 * density), (int) (10 * density),
                (int) (10 * density), (int) (10 * density));
        // Centred, so that a layout pad taller than its content keeps the controls
        // in the middle of the keyboard area instead of at its top edge.
        frame.addView(root, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER_VERTICAL));

        // The pad never takes window focus. A focused popup without an editor makes
        // the system hide the keyboard at once, and that closes the pad with it (Back
        // then reaches the app, which hides the keyboard and the pad goes as well).
        Konami.sOnComplete = () -> celebrate(frame, density, anchor);
        Konami.reset();

        // The connection is read at each press, never kept: a pad that stays open across
        // a focus change would otherwise send into a dead connection.

        // --- header: title on the one-off pad, one action button on the right ---
        // The one-off pad closes from here. The layout pad has no close button, so a
        // stray tap cannot change the layout the user picked; its Settings button is
        // the only way out, and it opens the screen where the layout is chosen.
        final int headerHeight = dp(asLayout ? 38 : 40, density);
        LinearLayout header = new LinearLayout(context);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(asLayout ? Gravity.END : Gravity.CENTER_VERTICAL);
        if (!asLayout) {
            TextView title = new TextView(context);
            title.setText("Gamepad");
            title.setTextSize(13);
            title.setTextColor(textColor);
            header.addView(title, new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        }
        GamepadButton action = new GamepadButton(context,
                asLayout ? "\u2699 Settings" : "\u2715  Close", keyColor, pressedColor,
                textColor, strokeColor, density);
        action.setTextSize(12);
        action.setOnPress(() -> {
            playFeedback(anchor);
            if (asLayout) {
                openLayoutSettings(context);
            } else {
                dismiss();
            }
        }, null);
        header.addView(action, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, headerHeight));
        root.addView(header, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, headerHeight));

        // --- triggers: wide, analog-feel with a held state ---
        LinearLayout triggerRow = new LinearLayout(context);
        triggerRow.setOrientation(LinearLayout.HORIZONTAL);
        triggerRow.setGravity(Gravity.CENTER);
        GamepadButton lt = new GamepadButton(context, triggerLabel(set, false), keyColor,
                pressedColor, textColor, strokeColor, density);
        lt.setOnPress(() -> sendKey(ime, CODE_L2, true), () -> sendKey(ime, CODE_L2, false));
        GamepadButton rt = new GamepadButton(context, triggerLabel(set, true), keyColor,
                pressedColor, textColor, strokeColor, density);
        rt.setOnPress(() -> sendKey(ime, CODE_R2, true), () -> sendKey(ime, CODE_R2, false));
        triggerRow.addView(lt, cellParams(density));
        triggerRow.addView(rt, cellParams(density));
        root.addView(triggerRow);

        // --- bumpers ---
        LinearLayout bumperRow = new LinearLayout(context);
        bumperRow.setOrientation(LinearLayout.HORIZONTAL);
        bumperRow.setGravity(Gravity.CENTER);
        GamepadButton lb = new GamepadButton(context, shoulderLabel(set, false), keyColor,
                pressedColor, textColor, strokeColor, density);
        lb.setOnPress(() -> sendKey(ime, CODE_L1, false), null);
        GamepadButton rb = new GamepadButton(context, shoulderLabel(set, true), keyColor,
                pressedColor, textColor, strokeColor, density);
        rb.setOnPress(() -> sendKey(ime, CODE_R1, false), null);
        bumperRow.addView(lb, cellParams(density));
        bumperRow.addView(rb, cellParams(density));
        root.addView(bumperRow);

        // --- middle: d-pad + face buttons ---
        LinearLayout middle = new LinearLayout(context);
        middle.setOrientation(LinearLayout.HORIZONTAL);
        middle.setPadding(0, (int) (8 * density), 0, (int) (8 * density));

        LinearLayout dpadSide = buildDpad(context, ime, keyColor, pressedColor, textColor,
                strokeColor, density);
        LinearLayout faceSide = buildFaceButtons(context, ime, set, keyColor, pressedColor,
                textColor, strokeColor, density);
        final boolean swap = swapSides(context);
        middle.addView(swap ? faceSide : dpadSide,
                new LinearLayout.LayoutParams(0, dp(168, density), 1f));
        middle.addView(swap ? dpadSide : faceSide,
                new LinearLayout.LayoutParams(0, dp(168, density), 1f));
        root.addView(middle);

        // --- start / select ---
        LinearLayout systemRow = new LinearLayout(context);
        systemRow.setOrientation(LinearLayout.HORIZONTAL);
        systemRow.setGravity(Gravity.CENTER);
        GamepadButton select = new GamepadButton(context, "SELECT", keyColor, pressedColor,
                textColor, strokeColor, density);
        select.setOnPress(() -> sendKey(ime, KeyEvent.KEYCODE_BUTTON_SELECT, false), null);
        GamepadButton start = new GamepadButton(context, "START", keyColor, pressedColor,
                textColor, strokeColor, density);
        start.setOnPress(() -> sendKey(ime, KeyEvent.KEYCODE_BUTTON_START, false), null);
        systemRow.addView(select, cellParams(density));
        systemRow.addView(start, cellParams(density));
        root.addView(systemRow);

        // --- explicit, always-visible exit at the bottom edge (one-off pad only) ---
        if (!asLayout) {
            GamepadButton backToKeyboard = new GamepadButton(context,
                    "Back to keyboard", keyColor, pressedColor, textColor, strokeColor,
                    density);
            backToKeyboard.setTextSize(12);
            backToKeyboard.setOnPress(() -> {
                playFeedback(anchor);
                dismiss();
            }, null);
            LinearLayout.LayoutParams backParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(42, density));
            int backMargin = dp(4, density);
            backParams.setMargins(backMargin, backMargin, backMargin, 0);
            root.addView(backToKeyboard, backParams);
        }

        // --- window ---
        // In layout mode the pad stands in for the keys: its plate covers the whole
        // keyboard area, and the keys under it are drawn transparent (see
        // LatinIME.showGamepadLayout). A landscape keyboard is much shorter than the
        // pad, so the pad is rebuilt smaller to stay inside that area. Drawing the
        // built view at a smaller scale would not work: view sizes ignore scale and
        // the frame would still be laid out taller than the area.
        if (asLayout && anchor.getHeight() > 0) {
            final int available = anchor.getHeight();
            final int width = anchor.getWidth() > 0 ? anchor.getWidth()
                    : context.getResources().getDisplayMetrics().widthPixels;
            // Every pad row has a fixed height, so this measure gives the real answer.
            frame.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            final int content = frame.getMeasuredHeight();
            final float smaller = Math.min(scale,
                    Math.max(MIN_SCALE, scale * available / content));
            if (content > available && smaller < scale) {
                show(ime, anchor, true, smaller);
                return;
            }
            // A shorter pad fills the area, so the plate covers the keys exactly. A
            // pad that still does not fit keeps its height and reaches a little above
            // the keys, which only happens in a very short window.
            frame.setMinimumHeight(available);
        }

        final PopupWindow window = new PopupWindow(frame,
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                false);
        window.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
        // A tap outside the layout pad must not close it: the keyboard would flash
        // back under a layout the user did not change.
        window.setOutsideTouchable(!asLayout);

        playFeedback(anchor);

        window.setOnDismissListener(() -> {
            sWindow = null;
            Konami.reset();
            Konami.sOnComplete = null;
            if (asLayout) {
                // The keys come back as soon as the pad goes away.
                anchor.setAlpha(1f);
            }
        });
        if (asLayout) {
            anchor.setAlpha(0f);
        }
        sWindow = window;
        try {
            window.showAtLocation(anchor, Gravity.BOTTOM, 0, 0);
        } catch (RuntimeException e) {
            // A popup that cannot attach must not take the input method down with it,
            // and the keys hidden for the layout must come back.
            Log.e("GamepadPanel", "pad could not open", e);
            sWindow = null;
            if (asLayout) {
                anchor.setAlpha(1f);
            }
        }
    }

    /** Compact, non-interactive copy of the pad used by the settings preview. */
    public static View buildPreview(Context context, float scale) {
        final float density = context.getResources().getDisplayMetrics().density * scale;
        final int theme = resolvedTheme(context);
        final int set = glyphSet(context);
        final int keyColor = themeColor(context, theme, "key", 0xFF23262B);
        final int pressedColor = themeColor(context, theme, "key_pressed", 0xFF3A3F45);
        final int textColor = themeColor(context, theme, "key_text", 0xFFEDEDED);
        final int strokeColor = themeColor(context, theme, "key_stroke", 0xFF3A3F45);
        final int panelColor = themeColor(context, theme, "panel", 0xEE101216);
        final int bgIndex = resolvedBackground(context);
        final boolean hasArt = bgIndex > 0;
        final int plateColor = hasArt ? ((panelColor & 0x00FFFFFF) | 0xB4000000) : panelColor;

        FrameLayout frame = new FrameLayout(context);
        GradientDrawable panel = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM, new int[]{plateColor, plateColor});
        panel.setCornerRadius(16 * density);
        panel.setStroke(Math.max(1, (int) density), strokeColor);
        if (hasArt) {
            frame.setBackground(new ArtPlate(context.getDrawable(BackgroundImages.DRAWABLES[bgIndex]),
                    plateColor, 16 * density, Math.max(1, (int) density), strokeColor));
        } else {
            frame.setBackground(panel);
        }

        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding((int) (10 * density), (int) (10 * density),
                (int) (10 * density), (int) (6 * density));

        LinearLayout triggerRow = new LinearLayout(context);
        triggerRow.setOrientation(LinearLayout.HORIZONTAL);
        triggerRow.addView(new GamepadButton(context, triggerLabel(set, false), keyColor,
                pressedColor, textColor, strokeColor, density), cellParams(density));
        triggerRow.addView(new GamepadButton(context, triggerLabel(set, true), keyColor,
                pressedColor, textColor, strokeColor, density), cellParams(density));
        root.addView(triggerRow);

        LinearLayout bumperRow = new LinearLayout(context);
        bumperRow.setOrientation(LinearLayout.HORIZONTAL);
        bumperRow.addView(new GamepadButton(context, shoulderLabel(set, false), keyColor,
                pressedColor, textColor, strokeColor, density), cellParams(density));
        bumperRow.addView(new GamepadButton(context, shoulderLabel(set, true), keyColor,
                pressedColor, textColor, strokeColor, density), cellParams(density));
        root.addView(bumperRow);

        LinearLayout middle = new LinearLayout(context);
        middle.setOrientation(LinearLayout.HORIZONTAL);
        middle.setPadding(0, (int) (6 * density), 0, (int) (6 * density));
        LinearLayout dpadSide = buildDpad(context, null, keyColor, pressedColor, textColor,
                strokeColor, density);
        LinearLayout faceSide = buildFaceButtons(context, null, set, keyColor, pressedColor,
                textColor, strokeColor, density);
        if (swapSides(context)) {
            middle.addView(faceSide, new LinearLayout.LayoutParams(0, dp(168, density), 1f));
            middle.addView(dpadSide, new LinearLayout.LayoutParams(0, dp(168, density), 1f));
        } else {
            middle.addView(dpadSide, new LinearLayout.LayoutParams(0, dp(168, density), 1f));
            middle.addView(faceSide, new LinearLayout.LayoutParams(0, dp(168, density), 1f));
        }
        root.addView(middle);

        LinearLayout systemRow = new LinearLayout(context);
        systemRow.setOrientation(LinearLayout.HORIZONTAL);
        systemRow.addView(new GamepadButton(context, "SELECT", keyColor, pressedColor,
                textColor, strokeColor, density), cellParams(density));
        systemRow.addView(new GamepadButton(context, "START", keyColor, pressedColor,
                textColor, strokeColor, density), cellParams(density));
        root.addView(systemRow);

        frame.addView(root, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        frame.setClickable(false);
        frame.setFocusable(false);
        return frame;
    }

    /**
     * Opens Layout & sizing, where the keyboard shape and the Gamepad choice live.
     * The input method service is not an Activity, so the intent needs its own task.
     */
    private static void openLayoutSettings(Context context) {
        try {
            Intent intent = new Intent(context, PrefScreenLayout.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (RuntimeException e) {
            // A missing screen must not take the pad down with it.
            try {
                Intent intent = new Intent(context, LatinIMESettings.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(intent);
            } catch (RuntimeException ignored) {
                // Nothing else can be done from here.
            }
        }
    }

    private static void playFeedback(View anchor) {
        if (anchor == null) return;
        anchor.playSoundEffect(SoundEffectConstants.CLICK);
        if (Build.VERSION.SDK_INT >= 26) {
            anchor.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
        }
    }

    private static LinearLayout buildDpad(Context context, LatinIME ime, int keyColor,
            int pressedColor, int textColor, int strokeColor, float density) {
        LinearLayout grid = new LinearLayout(context);
        grid.setOrientation(LinearLayout.VERTICAL);
        grid.setGravity(Gravity.CENTER);

        // 3x3: corners are diagonals (two directions at once).
        String[] symbols = {"\u2196", "\u2191", "\u2197", "\u2190", "", "\u2192", "\u2199", "\u2193", "\u2198"};
        int[][] codes = {
                {KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_DPAD_LEFT},
                {KeyEvent.KEYCODE_DPAD_UP},
                {KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_DPAD_RIGHT},
                {KeyEvent.KEYCODE_DPAD_LEFT},
                {},
                {KeyEvent.KEYCODE_DPAD_RIGHT},
                {KeyEvent.KEYCODE_DPAD_DOWN, KeyEvent.KEYCODE_DPAD_LEFT},
                {KeyEvent.KEYCODE_DPAD_DOWN},
                {KeyEvent.KEYCODE_DPAD_DOWN, KeyEvent.KEYCODE_DPAD_RIGHT}
        };

        for (int row = 0; row < 3; row++) {
            LinearLayout line = new LinearLayout(context);
            line.setOrientation(LinearLayout.HORIZONTAL);
            line.setGravity(Gravity.CENTER);
            for (int col = 0; col < 3; col++) {
                int index = row * 3 + col;
                if (index == 4) {
                    View spacer = new View(context);
                    line.addView(spacer, new LinearLayout.LayoutParams(dp(52, density), dp(52, density)));
                    continue;
                }
                final int[] pressed = codes[index];
                GamepadButton button = new GamepadButton(context, symbols[index], keyColor,
                        pressedColor, textColor, strokeColor, density);
                button.setTextSize(16);
                if (pressed.length == 2) {
                    // diagonals: press both directions, release together
                    button.setOnPress(() -> {
                        sendKey(ime, pressed[0], true);
                        sendKey(ime, pressed[1], true);
                    }, () -> {
                        sendKey(ime, pressed[1], false);
                        sendKey(ime, pressed[0], false);
                    });
                } else if (pressed.length == 1) {
                    final int code = pressed[0];
                    button.setOnPress(() -> {
                        Konami.onKey(code);
                        sendKey(ime, code, true);
                    }, () -> sendKey(ime, code, false));
                }
                line.addView(button, new LinearLayout.LayoutParams(dp(52, density), dp(52, density)));
            }
            grid.addView(line);
        }
        return grid;
    }

    private static LinearLayout buildFaceButtons(Context context, LatinIME ime, int set,
            int keyColor, int pressedColor, int textColor, int strokeColor, float density) {
        LinearLayout grid = new LinearLayout(context);
        grid.setOrientation(LinearLayout.VERTICAL);
        grid.setGravity(Gravity.CENTER);

        for (int row = 0; row < 3; row++) {
            LinearLayout line = new LinearLayout(context);
            line.setOrientation(LinearLayout.HORIZONTAL);
            line.setGravity(Gravity.CENTER);
            for (int col = 0; col < 3; col++) {
                int position = -1;
                if (row == 0 && col == 1) position = 2; // top
                if (row == 1 && col == 0) position = 3; // left
                if (row == 1 && col == 2) position = 1; // right
                if (row == 2 && col == 1) position = 0; // bottom
                if (position < 0) {
                    View spacer = new View(context);
                    line.addView(spacer, new LinearLayout.LayoutParams(dp(52, density), dp(52, density)));
                    continue;
                }
                final int pos = position;
                final int code = faceCode(set, pos);
                final int glyph = pos == 1 ? KeyEvent.KEYCODE_BUTTON_B
                        : KeyEvent.KEYCODE_BUTTON_A;
                GamepadButton button = new GamepadButton(context, faceLabel(set, pos),
                        keyColor, pressedColor, textColor, strokeColor, density);
                button.setTextSize(18);
                button.setOnPress(() -> {
                    if (pos <= 1) Konami.onKey(glyph);
                    sendKey(ime, code, false);
                }, null);
                line.addView(button, new LinearLayout.LayoutParams(dp(52, density), dp(52, density)));
            }
            grid.addView(line);
        }
        return grid;
    }

    private static void sendKey(LatinIME ime, int code, boolean held) {
        final InputConnection ic = ime == null ? null : ime.getCurrentInputConnection();
        if (ic == null) return;
        ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, code));
        // Face buttons also type their letter, so the panel is usable in text fields.
        String typed = letterFor(code);
        if (typed != null) {
            ic.commitText(typed, 1);
        }
        if (!held) {
            ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, code));
        }
    }

    private static String letterFor(int code) {
        switch (code) {
            case KeyEvent.KEYCODE_BUTTON_A: return "A";
            case KeyEvent.KEYCODE_BUTTON_B: return "B";
            case KeyEvent.KEYCODE_BUTTON_X: return "X";
            case KeyEvent.KEYCODE_BUTTON_Y: return "Y";
            default: return null;
        }
    }

    private static int dp(int value, float density) {
        return Math.round(value * density);
    }

    /**
     * One half-width row cell. The height is fixed on purpose: a weighted cell in a
     * wrap-content column collapses to nothing as soon as the pad content is taller
     * than the space it fills, which hides whole rows of the pad.
     */
    private static LinearLayout.LayoutParams cellParams(float density) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0,
                dp(44, density), 1f);
        int margin = dp(4, density);
        params.setMargins(margin, margin, margin, margin);
        return params;
    }

    static int themeColor(Context context, int theme, String suffix, int fallback) {
        String name = "kb_" + THEME_NAMES[theme] + "_" + suffix;
        int id = context.getResources().getIdentifier(name, "color", context.getPackageName());
        if (id == 0) {
            // Modern Dark is the guaranteed complete palette.
            id = context.getResources().getIdentifier("kb_modern_dark_" + suffix,
                    "color", context.getPackageName());
        }
        return id == 0 ? fallback : context.getResources().getColor(id, null);
    }

    /** Rounded art plate with a scrim, reporting no intrinsic size. */
    private static class ArtPlate extends android.graphics.drawable.Drawable {
        private final android.graphics.drawable.Drawable mArt;
        private final int mScrim;
        private final int mStroke;
        private final int mStrokeWidth;
        private final float mRadius;
        private final Paint mPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path mPath = new Path();

        ArtPlate(android.graphics.drawable.Drawable art, int scrim, float radius,
                int strokeWidth, int stroke) {
            mArt = art;
            mScrim = scrim;
            mRadius = radius;
            mStrokeWidth = strokeWidth;
            mStroke = stroke;
            mPaint.setStyle(Paint.Style.STROKE);
            mPaint.setStrokeWidth(strokeWidth);
            mPaint.setColor(stroke);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            mPath.reset();
            mPath.addRoundRect(new android.graphics.RectF(bounds), mRadius, mRadius,
                    Path.Direction.CW);
            canvas.save();
            canvas.clipPath(mPath);
            mArt.setBounds(bounds);
            mArt.draw(canvas);
            canvas.drawColor(mScrim);
            canvas.restore();
            mPaint.setColor(mStroke);
            mPaint.setStrokeWidth(mStrokeWidth);
            canvas.drawPath(mPath, mPaint);
        }

        @Override public void setAlpha(int alpha) { mPaint.setAlpha(alpha); }
        @Override public void setColorFilter(android.graphics.ColorFilter filter) { }
        @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
        @Override public int getIntrinsicWidth() { return -1; }
        @Override public int getIntrinsicHeight() { return -1; }
    }

    /** Clickable pad button: gradient-free themed cap with press feedback. */
    private static class GamepadButton extends TextView {
        private final int mNormal;
        private final int mPressed;
        private final int mStroke;
        private final float mDensity;
        private Runnable mDown;
        private Runnable mUp;

        GamepadButton(Context context, String label, int normal, int pressed, int text,
                int stroke, float density) {
            super(context);
            mNormal = normal;
            mPressed = pressed;
            mStroke = stroke;
            mDensity = density;
            setText(label);
            setTextColor(text);
            setGravity(Gravity.CENTER);
            setSingleLine(true);
            setPadding(dp(2, density), 0, dp(2, density), 0);
            setBackground(cap(normal));
            setOnTouchListener((v, event) -> {
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        setBackground(cap(mPressed));
                        v.playSoundEffect(SoundEffectConstants.CLICK);
                        v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                        if (mDown != null) mDown.run();
                        return true;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        setBackground(cap(mNormal));
                        if (mUp != null) mUp.run();
                        return true;
                    default:
                        return true;
                }
            });
        }

        void setOnPress(Runnable down, Runnable up) {
            mDown = down;
            mUp = up;
        }

        private GradientDrawable cap(int color) {
            GradientDrawable drawable = new GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM, new int[]{color, color});
            drawable.setCornerRadius(10 * mDensity);
            drawable.setStroke(Math.max(1, (int) mDensity), mStroke);
            return drawable;
        }
    }

    /**
     * The Konami code, entered on the pad: up up down down left right left right B A.
     * Other controls are ignored (not treated as a mistake), and a real controller
     * gets the same easter egg through the panel's key listener.
     */
    static final class Konami {
        private static final int[] SEQUENCE = {
                KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_DPAD_UP,
                KeyEvent.KEYCODE_DPAD_DOWN, KeyEvent.KEYCODE_DPAD_DOWN,
                KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_RIGHT,
                KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_RIGHT,
                KeyEvent.KEYCODE_BUTTON_B, KeyEvent.KEYCODE_BUTTON_A,
        };

        private static int sIndex;
        private static Runnable sOnComplete;

        private Konami() {
        }

        static void reset() {
            sIndex = 0;
        }

        static void onKey(int code) {
            if (!isPartOfCode(code)) return;
            if (code == SEQUENCE[sIndex]) {
                sIndex++;
                if (sIndex == SEQUENCE.length) {
                    sIndex = 0;
                    if (sOnComplete != null) sOnComplete.run();
                }
            } else {
                // A wrong direction starts over, but a repeated first step counts as one.
                sIndex = code == SEQUENCE[0] ? 1 : 0;
            }
        }

        private static boolean isPartOfCode(int code) {
            for (int step : SEQUENCE) {
                if (step == code) return true;
            }
            return false;
        }
    }

    private static void celebrate(FrameLayout frame, float density, View anchor) {
        final HackermanBurst burst = new HackermanBurst(frame.getContext(), density);
        // Keep the pad exactly its current size: a MATCH_PARENT child would make the
        // wrap-content popup grow and swallow the keyboard while the card plays.
        final int overlayHeight = frame.getHeight();
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                overlayHeight > 0 ? overlayHeight : ViewGroup.LayoutParams.MATCH_PARENT);
        params.gravity = Gravity.BOTTOM;
        frame.addView(burst, params);
        if (anchor != null) {
            anchor.playSoundEffect(SoundEffectConstants.CLICK);
            if (Build.VERSION.SDK_INT >= 26) {
                anchor.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            }
        }
        burst.start();
        HackermanSound.play(frame.getContext());
    }

    /**
     * The reward for the code: a short Hackerman-style title card. A CRT wakes up,
     * a green terminal logs the break-in, then a synthwave sunset and chrome
     * HACKERMAN logo take over. Self-dismissing, and a tap closes it early.
     */
    private static class HackermanBurst extends View {
        private static final String[] TERMINAL = {
                "> CONNECTING TO MAINFRAME...",
                "> BYPASSING FIREWALL [OK]",
                "> TRACING ROUTE 0x1337",
                "> ACCESS GRANTED",
        };
        private static final int TERMINAL_CHARS = 112;

        private final Paint mPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint mText = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint mGlow = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint mGrid = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path mPath = new Path();
        private final float mDensity;
        private final long mStart = SystemClock.uptimeMillis();
        private boolean mClosing;

        HackermanBurst(Context context, float density) {
            super(context);
            mDensity = density;
            mText.setTextAlign(Paint.Align.CENTER);
            mText.setTypeface(Typeface.DEFAULT_BOLD);
            mGrid.setStyle(Paint.Style.STROKE);
            setClickable(true);
            setOnClickListener(v -> close());
        }

        void start() {
            postInvalidateOnAnimation();
            postDelayed(this::close, 5400);
        }

        private void close() {
            if (mClosing) return;
            mClosing = true;
            ViewGroup parent = (ViewGroup) getParent();
            if (parent != null) parent.removeView(this);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            final long elapsed = SystemClock.uptimeMillis() - mStart;
            final float t = elapsed / 1000f;
            final float w = getWidth();
            final float h = getHeight();
            if (w <= 0 || h <= 0) return;

            canvas.drawColor(0xF2000000);
            if (t < 1.15f) {
                drawTerminal(canvas, t, w, h);
            } else {
                drawTitleCard(canvas, t - 1.15f, w, h);
            }
            postInvalidateOnAnimation();
        }

        /** CRT wake-up plus a green terminal log of the alleged break-in. */
        private void drawTerminal(Canvas canvas, float t, float w, float h) {
            if (t < 0.32f) {
                // Thin bright line stretching open into a picture.
                float open = Math.min(1f, t / 0.32f);
                float half = h * 0.5f * open + 1f;
                mPaint.setStyle(Paint.Style.FILL);
                mPaint.setColor(0xCC8CFFC1);
                canvas.drawRect(0, h / 2f - half, w, h / 2f + half, mPaint);
                mPaint.setColor(0x3300FF66);
                canvas.drawRect(0, h / 2f - half - 3 * mDensity, w,
                        h / 2f + half + 3 * mDensity, mPaint);
                return;
            }
            final float typed = Math.min(1f, (t - 0.32f) / 0.7f) * TERMINAL_CHARS;
            mText.setTextAlign(Paint.Align.LEFT);
            mText.setTypeface(Typeface.MONOSPACE);
            mText.setFakeBoldText(false);
            mText.setTextSize(9.5f * mDensity);
            float lineHeight = 15 * mDensity;
            float y = h * 0.5f - lineHeight * TERMINAL.length * 0.5f + lineHeight;
            float left = 14 * mDensity;
            int budget = (int) typed;
            for (String line : TERMINAL) {
                int shown = Math.max(0, Math.min(line.length(), budget));
                budget -= line.length();
                if (shown == 0) break;
                // Occasional one-frame glitch keeps the CRT feel.
                float jitter = ((SystemClock.uptimeMillis() / 90) % 13 == 0) ? 2 * mDensity : 0;
                mText.setColor(0xFF39FF14);
                mText.setShadowLayer(6 * mDensity, 0, 0, 0x8839FF14);
                canvas.drawText(line.substring(0, shown), left + jitter, y, mText);
                mText.clearShadowLayer();
                y += lineHeight;
            }
            // Blinking cursor after the last visible character.
            if (((SystemClock.uptimeMillis() / 380) % 2) == 0) {
                mText.setColor(0xFFFFFFFF);
                canvas.drawRect(left, y - lineHeight + 2 * mDensity,
                        left + 7 * mDensity, y - lineHeight + 12 * mDensity, mPaint);
            }
        }

        /** Synthwave sky, striped sun, perspective grid and the chrome logo. */
        private void drawTitleCard(Canvas canvas, float t, float w, float h) {
            final float horizon = h * 0.60f;
            final float sunY = horizon - h * 0.10f;
            final float sunR = Math.min(w, h) * 0.19f;

            mPaint.setStyle(Paint.Style.FILL);
            mPaint.setShader(new LinearGradient(0, 0, 0, horizon,
                    new int[]{0xFF1B0533, 0xFF5B0F63, 0xFFC21B77, 0xFFFF6B6B},
                    new float[]{0f, 0.45f, 0.78f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, w, horizon, mPaint);
            mPaint.setShader(null);

            // Sun with the classic horizontal bands cut out of its lower half.
            mPaint.setShader(new LinearGradient(0, sunY - sunR, 0, sunY + sunR,
                    new int[]{0xFFFFE066, 0xFFFF9A3C, 0xFFFF4D6D},
                    new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawCircle(w / 2f, sunY, sunR, mPaint);
            mPaint.setShader(null);
            mPaint.setColor(0xFF5B0F63);
            for (int i = 0; i < 5; i++) {
                float bandTop = sunY + sunR * (0.10f + i * 0.17f);
                float thickness = sunR * (0.035f + i * 0.012f);
                canvas.drawRect(w / 2f - sunR, bandTop, w / 2f + sunR,
                        bandTop + thickness, mPaint);
            }

            // Lightning, flickering on alternating beats.
            if (((SystemClock.uptimeMillis() / 160) % 3) != 0) {
                mGlow.setStyle(Paint.Style.STROKE);
                mGlow.setStrokeWidth(1.6f * mDensity);
                mGlow.setColor(0x99CFFBFF);
                mGlow.setShadowLayer(8 * mDensity, 0, 0, 0xFF00E5FF);
                for (int side = 0; side < 2; side++) {
                    float baseX = side == 0 ? w * 0.16f : w * 0.84f;
                    float dir = side == 0 ? 1f : -1f;
                    mPath.reset();
                    mPath.moveTo(baseX, 0);
                    mPath.lineTo(baseX + dir * 9 * mDensity, h * 0.18f);
                    mPath.lineTo(baseX - dir * 4 * mDensity, h * 0.26f);
                    mPath.lineTo(baseX + dir * 12 * mDensity, h * 0.40f);
                    mPath.lineTo(baseX + dir * 2 * mDensity, horizon - 2 * mDensity);
                    canvas.drawPath(mPath, mGlow);
                }
                mGlow.clearShadowLayer();
            }

            // Perspective floor: verticals from the vanishing point, horizontals
            // scrolling toward the viewer.
            mGrid.setStrokeWidth(Math.max(1f, 1f * mDensity));
            mGrid.setColor(0xCC2AF7FF);
            for (int i = -7; i <= 7; i++) {
                float x = w / 2f + i * w * 0.5f;
                canvas.drawLine(w / 2f, horizon, x, h, mGrid);
            }
            mGrid.setColor(0x992AF7FF);
            float travel = (t * 0.55f) % (1f / 9f);
            for (int i = 0; i < 9; i++) {
                float p = (i / 9f + travel);
                p = p * p;
                float y = horizon + p * (h - horizon);
                canvas.drawLine(0, y, w, y, mGrid);
            }
            mPaint.setColor(0xFFFF2FB3);
            canvas.drawRect(0, horizon - 1 * mDensity, w, horizon + 1.5f * mDensity, mPaint);

            // Chrome HACKERMAN, sized to fit narrow panels.
            String title = "HACKERMAN";
            mText.setTextAlign(Paint.Align.CENTER);
            mText.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
            mText.setFakeBoldText(true);
            float titleSize = 40 * mDensity;
            mText.setTextSize(titleSize);
            float measured = mText.measureText(title);
            float maxWidth = w * 0.86f;
            if (measured > maxWidth) {
                titleSize *= maxWidth / measured;
                mText.setTextSize(titleSize);
            }
            float titleY = h * 0.42f;
            float glitch = ((SystemClock.uptimeMillis() / 120) % 17 == 0) ? 2 * mDensity : 0;
            mText.setColor(0xFFFF2FB3);
            mText.setShadowLayer(14 * mDensity, 0, 0, 0xFFFF2FB3);
            canvas.drawText(title, w / 2f - glitch, titleY, mText);
            mText.clearShadowLayer();
            mText.setColor(0xFFF4FBFF);
            canvas.drawText(title, w / 2f, titleY, mText);
            // A chrome highlight band and scanlines over the letters.
            mText.setColor(0xFF7FE9FF);
            canvas.save();
            canvas.clipRect(w / 2f - measured / 2f, titleY - titleSize * 0.52f,
                    w / 2f + measured / 2f, titleY - titleSize * 0.30f);
            canvas.drawText(title, w / 2f, titleY, mText);
            canvas.restore();
            mPaint.setColor(0x66000000);
            for (float y = titleY - titleSize * 0.55f; y < titleY + titleSize * 0.1f;
                    y += 3 * mDensity) {
                canvas.drawRect(w / 2f - measured / 2f, y,
                        w / 2f + measured / 2f, y + Math.max(1f, 1f * mDensity), mPaint);
            }

            // Dark band behind the strapline so it stays readable over the sun stripes.
            mPaint.setStyle(Paint.Style.FILL);
            mPaint.setColor(0x99000000);
            canvas.drawRect(w * 0.06f, titleY + 6 * mDensity,
                    w * 0.94f, titleY + 44 * mDensity, mPaint);

            mText.setFakeBoldText(false);
            mText.setTypeface(Typeface.DEFAULT_BOLD);
            mText.setTextSize(8.5f * mDensity);
            mText.setColor(0xFFFFE3F4);
            canvas.drawText("IT'S 1980-SOMETHING AND HACKERS HACK",
                    w / 2f, titleY + 18 * mDensity, mText);
            mText.setTextSize(10 * mDensity);
            mText.setColor(0xCCBFFBFF);
            canvas.drawText("↑ ↑ ↓ ↓ ← → ← → B A",
                    w / 2f, titleY + 34 * mDensity, mText);
            mText.setTextSize(8 * mDensity);
            mText.setColor(0x99FFFFFF);
            canvas.drawText("tap to dismiss", w / 2f, h - 5 * mDensity, mText);
        }
    }

    /** A short 8-bit arpeggio, synthesised so no audio asset is needed. */
    private static class HackermanSound {
        static void play(final Context context) {
            try {
                android.media.AudioManager audio =
                        (android.media.AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
                if (audio != null
                        && audio.getRingerMode() == android.media.AudioManager.RINGER_MODE_SILENT) {
                    return;
                }
            } catch (RuntimeException ignored) {
                // Never let the joke break the keyboard.
            }
            Thread thread = new Thread(() -> {
                android.media.AudioTrack track = null;
                try {
                    final int rate = 22050;
                    final double[] notes = {220.0, 277.18, 329.63, 440.0, 329.63, 277.18, 220.0};
                    final int per = rate / 8;          // eighth notes
                    final short[] samples = new short[per * notes.length];
                    for (int i = 0; i < samples.length; i++) {
                        int note = Math.min(notes.length - 1, i / per);
                        double phase = 2 * Math.PI * notes[note] * (i % per) / rate;
                        double square = Math.sin(phase) >= 0 ? 1 : -1;
                        double envelope = 1.0 - (i % per) / (double) per;
                        samples[i] = (short) (square * envelope * 0.20 * Short.MAX_VALUE);
                    }
                    track = new android.media.AudioTrack(
                            android.media.AudioManager.STREAM_MUSIC, rate,
                            android.media.AudioFormat.CHANNEL_OUT_MONO,
                            android.media.AudioFormat.ENCODING_PCM_16BIT,
                            samples.length * 2, android.media.AudioTrack.MODE_STATIC);
                    track.write(samples, 0, samples.length);
                    track.play();
                    Thread.sleep(notes.length * 1000L / 8 + 120);
                } catch (Throwable ignored) {
                    // Silent mode, no audio output, or a busy track: the visual still plays.
                } finally {
                    if (track != null) {
                        try {
                            track.stop();
                        } catch (Throwable ignored) {
                        }
                        try {
                            track.release();
                        } catch (Throwable ignored) {
                        }
                    }
                }
            }, "konami-hackerman");
            thread.setDaemon(true);
            thread.start();
        }
    }
}
