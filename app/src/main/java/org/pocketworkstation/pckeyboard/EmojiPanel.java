package org.pocketworkstation.pckeyboard;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.inputmethodservice.Keyboard;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputConnection;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.GridView;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

/**
 * Emoji picker shown over the keyboard.
 *
 * <p>Everything is offline: the catalogue lives in {@code assets/emoji.tsv},
 * while recents, favourites and the chosen skin tone live in app-private
 * preferences. The panel takes its colours from the live keyboard view, so it
 * follows all 36 themes instead of using one fixed dark palette.
 *
 * <p>Search is driven by the keyboard's own keys rather than an {@code EditText}:
 * an IME cannot receive text into its own window, so {@link LatinIME} routes
 * printable keys here while search is active.
 */
public final class EmojiPanel {

    private static EmojiPanel sInstance;
    private static PopupWindow sWindow;

    private final LatinIME mIme;
    private final Context mContext;
    private final float mDensity;
    private final Palette mPalette;

    private TextView mTitle;
    private TextView mSearchField;
    private TextView mClearSearch;
    private final TextView mEmptyView;
    private final GridView mGrid;
    private final EmojiAdapter mAdapter;
    private final List<TextView> mCategoryChips = new ArrayList<>();
    private final List<TextView> mToneChips = new ArrayList<>();

    private String mCategory = EmojiData.RECENTS;
    private int mTone;
    private boolean mSearchActive;
    private String mQuery = "";

    private static final String[][] CATEGORY_CHIPS = {
            {EmojiData.RECENTS, "\uD83D\uDD58"},
            {EmojiData.FAVOURITES, "\u2605"},
            {"smileys", "\uD83D\uDE00"},
            {"people", "\uD83E\uDD1D"},
            {"nature", "\uD83D\uDC3B"},
            {"food", "\uD83C\uDF54"},
            {"travel", "\u2708\uFE0F"},
            {"activities", "\u26BD"},
            {"objects", "\uD83D\uDCA1"},
            {"symbols", "\uD83D\uDD23"},
            {"flags", "\uD83C\uDFC1"},
    };

    private static final int[] CATEGORY_LABELS = {
            R.string.emoji_category_recents,
            R.string.emoji_category_favourites,
            R.string.emoji_category_smileys,
            R.string.emoji_category_people,
            R.string.emoji_category_nature,
            R.string.emoji_category_food,
            R.string.emoji_category_travel,
            R.string.emoji_category_activities,
            R.string.emoji_category_objects,
            R.string.emoji_category_symbols,
            R.string.emoji_category_flags,
    };

    private EmojiPanel(LatinIME ime, View anchor) {
        mIme = ime;
        mContext = ime;
        mDensity = ime.getResources().getDisplayMetrics().density;
        mPalette = Palette.from(ime, anchor);
        mTone = EmojiStore.tone(ime);

        LinearLayout root = new LinearLayout(ime);
        root.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable background = new GradientDrawable();
        background.setColor(mPalette.panel);
        float radius = dp(22);
        background.setCornerRadii(new float[]{radius, radius, radius, radius, 0, 0, 0, 0});
        root.setBackground(background);

        root.addView(buildHeader());
        root.addView(buildCategoryRow());
        root.addView(buildToneRow());

        mAdapter = new EmojiAdapter();
        mGrid = new GridView(ime);
        mGrid.setNumColumns(8);
        mGrid.setStretchMode(GridView.STRETCH_COLUMN_WIDTH);
        mGrid.setHorizontalSpacing(0);
        mGrid.setVerticalSpacing(0);
        mGrid.setSelector(new ColorDrawable(Color.TRANSPARENT));
        mGrid.setPadding(dp(8), dp(2), dp(8), dp(8));
        mGrid.setClipToPadding(false);
        mGrid.setAdapter(mAdapter);
        mGrid.setOnItemClickListener(this::onEmojiClicked);
        mGrid.setOnItemLongClickListener(this::onEmojiLongClicked);

        mEmptyView = new TextView(ime);
        mEmptyView.setGravity(Gravity.CENTER);
        mEmptyView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        mEmptyView.setTextColor(mPalette.hint);
        mEmptyView.setPadding(dp(28), dp(20), dp(28), dp(20));

        FrameLayout gridHost = new FrameLayout(ime);
        gridHost.addView(mGrid, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        gridHost.addView(mEmptyView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER));
        mGrid.setEmptyView(mEmptyView);
        root.addView(gridHost, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        if (EmojiStore.recents(ime).isEmpty()) {
            mCategory = "smileys";
        }
        applyFilter();
        updateChipSelection();

        int height = Math.min(
                (int) (ime.getResources().getDisplayMetrics().heightPixels * 0.5f),
                dp(410));
        final PopupWindow window = new PopupWindow(
                root, ViewGroup.LayoutParams.MATCH_PARENT, height, true);
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        window.setOutsideTouchable(true);
        window.setElevation(dp(12));
        window.setOnDismissListener(() -> {
            if (sInstance == this) sInstance = null;
            if (sWindow == window) sWindow = null;
        });
        sWindow = window;
        window.showAtLocation(anchor, Gravity.BOTTOM, 0, 0);
    }

    public static void show(final LatinIME ime, View anchor) {
        if (sWindow != null && sWindow.isShowing()) {
            sWindow.dismiss();
        }
        sInstance = new EmojiPanel(ime, anchor);
    }

    /**
     * Routes a key press into the search field while search is active.
     *
     * @return true when the press was consumed by the emoji search
     */
    static boolean handleSearchKey(int primaryCode) {
        EmojiPanel panel = sInstance;
        if (panel == null || !panel.mSearchActive) return false;
        if (primaryCode == Keyboard.KEYCODE_DELETE) {
            panel.deleteSearchChar();
            return true;
        }
        if (primaryCode == LatinIME.ASCII_ENTER
                || primaryCode == Keyboard.KEYCODE_CANCEL) {
            panel.exitSearch();
            return true;
        }
        if (primaryCode == LatinKeyboardView.KEYCODE_ESCAPE) {
            panel.exitSearch();
            return true;
        }
        if (primaryCode >= 32 && !Character.isISOControl(primaryCode)) {
            panel.appendSearchChar((char) primaryCode);
            return true;
        }
        return false;
    }

    private View buildHeader() {
        LinearLayout header = new LinearLayout(mContext);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(14), dp(10), dp(8), dp(4));

        mTitle = new TextView(mContext);
        mTitle.setText(R.string.emoji_title);
        mTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        mTitle.setSingleLine(true);
        mTitle.setTypeface(android.graphics.Typeface.create("sans-serif-medium",
                android.graphics.Typeface.NORMAL));
        mTitle.setTextColor(mPalette.text);
        header.addView(mTitle);

        mSearchField = new TextView(mContext);
        mSearchField.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        mSearchField.setSingleLine(true);
        mSearchField.setEllipsize(TextUtils.TruncateAt.END);
        mSearchField.setGravity(Gravity.CENTER_VERTICAL);
        mSearchField.setPadding(dp(12), dp(8), dp(12), dp(8));
        mSearchField.setContentDescription(mContext.getString(R.string.emoji_search_hint));
        mSearchField.setOnClickListener(v -> {
            if (!mSearchActive) enterSearch();
        });
        LinearLayout.LayoutParams fieldParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        fieldParams.leftMargin = dp(10);
        header.addView(mSearchField, fieldParams);

        // A labelled accent pill, not another "x": clearing the search reads as
        // a different action from closing the whole picker.
        mClearSearch = new TextView(mContext);
        mClearSearch.setText(R.string.emoji_search_clear_label);
        mClearSearch.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        mClearSearch.setSingleLine(true);
        mClearSearch.setGravity(Gravity.CENTER);
        mClearSearch.setIncludeFontPadding(false);
        mClearSearch.setMinHeight(dp(34));
        mClearSearch.setPadding(dp(12), dp(7), dp(12), dp(7));
        mClearSearch.setTextColor(mPalette.accent);
        mClearSearch.setBackground(rounded(withAlpha(mPalette.accent, 0.18f), dp(12)));
        mClearSearch.setContentDescription(mContext.getString(R.string.emoji_search_clear));
        mClearSearch.setOnClickListener(v -> exitSearch());
        mClearSearch.setVisibility(View.GONE);
        LinearLayout.LayoutParams clearParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        clearParams.leftMargin = dp(6);
        clearParams.rightMargin = dp(2);
        header.addView(mClearSearch, clearParams);

        // The dismiss control stays an "x", but in an outlined ring with a fixed
        // 36dp touch target so the two actions never look alike.
        TextView close = new TextView(mContext);
        close.setText("\u00D7");
        close.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        close.setGravity(Gravity.CENTER);
        close.setIncludeFontPadding(false);
        close.setMinWidth(dp(36));
        close.setMinHeight(dp(36));
        close.setPadding(dp(8), 0, dp(8), 0);
        close.setTextColor(mPalette.hint);
        GradientDrawable closeRing = rounded(Color.TRANSPARENT, dp(18));
        closeRing.setStroke(Math.max(1, dp(1)), mPalette.stroke);
        close.setBackground(closeRing);
        close.setContentDescription(mContext.getString(R.string.emoji_close));
        close.setOnClickListener(v -> dismiss());
        header.addView(close);

        updateSearchUi();
        return header;
    }

    private View buildCategoryRow() {
        HorizontalScrollView scroll = new HorizontalScrollView(mContext);
        scroll.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(mContext);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(dp(10), dp(2), dp(10), dp(4));

        for (int i = 0; i < CATEGORY_CHIPS.length; i++) {
            final String category = CATEGORY_CHIPS[i][0];
            final String glyph = CATEGORY_CHIPS[i][1];
            TextView chip = createChip(glyph, CATEGORY_LABELS[i], 18);
            chip.setOnClickListener(v -> {
                mSearchActive = false;
                mQuery = "";
                mCategory = category;
                updateSearchUi();
                updateChipSelection();
                applyFilter();
            });
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            params.rightMargin = dp(4);
            row.addView(chip, params);
            mCategoryChips.add(chip);
        }
        scroll.addView(row);
        return scroll;
    }

    private View buildToneRow() {
        HorizontalScrollView scroll = new HorizontalScrollView(mContext);
        scroll.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(mContext);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(14), 0, dp(10), dp(4));

        TextView label = new TextView(mContext);
        label.setText(R.string.emoji_skin_tone);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        label.setTextColor(mPalette.hint);
        row.addView(label);

        for (int tone = 0; tone <= 5; tone++) {
            final int selectedTone = tone;
            String glyph = EmojiData.applyTone("\u270B", tone);
            TextView chip = createChip(glyph, tone == 0
                    ? R.string.emoji_skin_tone_default : R.string.emoji_skin_tone_number, 18);
            if (tone > 0) {
                chip.setContentDescription(mContext.getString(
                        R.string.emoji_skin_tone_number, tone));
            }
            chip.setTag(tone);
            chip.setOnClickListener(v -> {
                mTone = selectedTone;
                EmojiStore.setTone(mContext, selectedTone);
                mAdapter.notifyDataSetChanged();
                updateChipSelection();
            });
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            params.leftMargin = dp(6);
            row.addView(chip, params);
            mToneChips.add(chip);
        }
        scroll.addView(row);
        return scroll;
    }

    private TextView createChip(String text, int descriptionRes, int textSizeSp) {
        TextView chip = new TextView(mContext);
        chip.setText(text);
        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, textSizeSp);
        chip.setGravity(Gravity.CENTER);
        chip.setSingleLine(true);
        chip.setPadding(dp(11), dp(6), dp(11), dp(6));
        chip.setTextColor(mPalette.hint);
        chip.setContentDescription(mContext.getString(descriptionRes));
        chip.setBackground(rounded(mPalette.chip, dp(14)));
        return chip;
    }

    private void updateChipSelection() {
        for (int i = 0; i < mCategoryChips.size(); i++) {
            boolean selected = !mSearchActive && CATEGORY_CHIPS[i][0].equals(mCategory);
            TextView chip = mCategoryChips.get(i);
            chip.setTextColor(selected ? mPalette.accent : mPalette.hint);
            chip.setBackground(rounded(selected
                    ? withAlpha(mPalette.accent, 0.16f) : mPalette.chip, dp(14)));
        }
        for (TextView chip : mToneChips) {
            boolean selected = chip.getTag() != null
                    && ((Integer) chip.getTag()) == mTone;
            GradientDrawable background = rounded(selected
                    ? withAlpha(mPalette.accent, 0.20f) : mPalette.chip, dp(14));
            if (selected) {
                background.setStroke(Math.max(1, dp(1)), mPalette.accent);
            }
            chip.setBackground(background);
        }
    }

    private void updateSearchUi() {
        if (mSearchField == null) return;
        mSearchField.setText(mSearchActive ? mQuery : "");
        mSearchField.setHint(mSearchActive
                ? R.string.emoji_search_active : R.string.emoji_search_hint);
        mSearchField.setTextColor(mPalette.text);
        mSearchField.setHintTextColor(mPalette.hint);
        GradientDrawable background = rounded(mPalette.field, dp(12));
        background.setStroke(Math.max(1, dp(1)),
                mSearchActive ? mPalette.accent : mPalette.stroke);
        mSearchField.setBackground(background);
        if (mClearSearch != null) {
            mClearSearch.setVisibility(mSearchActive ? View.VISIBLE : View.GONE);
        }
        // While searching, the title steps aside so the field and both controls
        // still fit narrow keyboards (down to ~280dp with large font scales).
        if (mTitle != null) {
            mTitle.setVisibility(mSearchActive ? View.GONE : View.VISIBLE);
        }
    }

    private void enterSearch() {
        mSearchActive = true;
        mQuery = "";
        updateSearchUi();
        updateChipSelection();
        applyFilter();
    }

    private void exitSearch() {
        mSearchActive = false;
        mQuery = "";
        updateSearchUi();
        updateChipSelection();
        applyFilter();
    }

    private void appendSearchChar(char c) {
        mQuery += c;
        updateSearchUi();
        applyFilter();
    }

    private void deleteSearchChar() {
        if (mQuery.isEmpty()) {
            exitSearch();
            return;
        }
        int end = mQuery.length();
        int start = mQuery.offsetByCodePoints(end, -1);
        mQuery = mQuery.substring(0, start);
        updateSearchUi();
        applyFilter();
    }

    private void applyFilter() {
        if (mAdapter == null) return;
        List<EmojiData.Emoji> items;
        int emptyMessage;
        if (mSearchActive) {
            items = EmojiData.search(mContext, mQuery, EmojiData.MAX_SEARCH_RESULTS);
            emptyMessage = R.string.emoji_no_results;
        } else if (EmojiData.RECENTS.equals(mCategory)) {
            items = resolve(EmojiStore.recents(mContext));
            emptyMessage = R.string.emoji_empty_recents;
        } else if (EmojiData.FAVOURITES.equals(mCategory)) {
            items = resolve(EmojiStore.favourites(mContext));
            emptyMessage = R.string.emoji_empty_favourites;
        } else {
            items = EmojiData.byCategory(mContext, mCategory);
            emptyMessage = R.string.emoji_no_results;
        }
        mAdapter.setItems(items);
        if (mEmptyView != null) {
            mEmptyView.setText(emptyMessage);
        }
        if (mGrid != null) {
            mGrid.setSelection(0);
        }
    }

    private List<EmojiData.Emoji> resolve(List<String> values) {
        List<EmojiData.Emoji> result = new ArrayList<>(values.size());
        for (String value : values) {
            EmojiData.Emoji emoji = EmojiData.byValue(mContext, value);
            if (emoji != null && !result.contains(emoji)) {
                result.add(emoji);
            }
        }
        return result;
    }

    private void onEmojiClicked(AdapterView<?> parent, View view, int position, long id) {
        EmojiData.Emoji emoji = mAdapter.getItem(position);
        if (emoji == null) return;
        InputConnection ic = mIme.getCurrentInputConnection();
        if (ic != null) {
            ic.commitText(display(emoji), 1);
        }
        EmojiStore.addRecent(mContext, emoji.value);
        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
    }

    private boolean onEmojiLongClicked(AdapterView<?> parent, View view, int position, long id) {
        EmojiData.Emoji emoji = mAdapter.getItem(position);
        if (emoji == null) return false;
        boolean added = EmojiStore.toggleFavourite(mContext, emoji.value);
        Toast.makeText(mContext, added
                ? R.string.emoji_favourite_added : R.string.emoji_favourite_removed,
                Toast.LENGTH_SHORT).show();
        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
        if (!mSearchActive && EmojiData.FAVOURITES.equals(mCategory)) {
            applyFilter();
        }
        return true;
    }

    private String display(EmojiData.Emoji emoji) {
        return emoji.toneCapable ? EmojiData.applyTone(emoji.value, mTone) : emoji.value;
    }

    private void dismiss() {
        if (sWindow != null) {
            sWindow.dismiss();
        }
    }

    private int dp(float value) {
        return Math.round(value * mDensity);
    }

    private static int withAlpha(int color, float alpha) {
        return (color & 0x00FFFFFF) | (Math.round(Math.max(0f, Math.min(1f, alpha)) * 255) << 24);
    }

    private static GradientDrawable rounded(int color, float radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(radius);
        return drawable;
    }

    private final class EmojiAdapter extends BaseAdapter {
        private List<EmojiData.Emoji> mItems = new ArrayList<>();

        void setItems(List<EmojiData.Emoji> items) {
            mItems = items;
            notifyDataSetChanged();
        }

        @Override
        public int getCount() {
            return mItems.size();
        }

        @Override
        public EmojiData.Emoji getItem(int position) {
            return position >= 0 && position < mItems.size() ? mItems.get(position) : null;
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            TextView cell = convertView instanceof TextView ? (TextView) convertView : null;
            if (cell == null) {
                cell = new TextView(mContext);
                cell.setGravity(Gravity.CENTER);
                cell.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24);
                cell.setIncludeFontPadding(false);
                cell.setLayoutParams(new AbsListView.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, dp(44)));
            }
            EmojiData.Emoji emoji = getItem(position);
            if (emoji != null) {
                cell.setText(display(emoji));
                cell.setContentDescription(emoji.name);
            }
            return cell;
        }
    }

    /** Colours sampled from the live keyboard so the panel matches the theme. */
    private static final class Palette {
        final int panel;
        final int text;
        final int hint;
        final int accent;
        final int chip;
        final int field;
        final int stroke;

        private Palette(int panel, int text, int accent) {
            this.panel = panel;
            this.text = text;
            this.accent = accent;
            this.hint = blend(text, panel, 0.60f);
            this.chip = blend(text, panel, 0.09f);
            this.field = blend(text, panel, 0.07f);
            this.stroke = blend(text, panel, 0.18f);
        }

        static Palette from(Context context, View anchor) {
            int text = 0xFFF3F6FA;
            int accent = 0;
            if (anchor instanceof LatinKeyboardBaseView) {
                LatinKeyboardBaseView keyboard = (LatinKeyboardBaseView) anchor;
                text = keyboard.getThemeTextColor();
                accent = keyboard.getThemeAccentColor();
            }
            int panel = sampleBackground(anchor);
            if (panel == 0 || Color.alpha(panel) < 128) {
                panel = luminance(text) > 0.5 ? 0xFF12151A : 0xFFF3F5F9;
            }
            panel |= 0xFF000000;
            if (Color.alpha(text) == 0) {
                text = luminance(panel) > 0.5 ? 0xFF15181D : 0xFFF5F7FA;
            }
            if (accent == 0) {
                accent = 0xFF7EA6F6;
            }
            return new Palette(panel, text, accent);
        }

        private static int sampleBackground(View anchor) {
            Drawable background = anchor == null ? null : anchor.getBackground();
            if (background == null) return 0;
            Drawable drawable = background.getConstantState() != null
                    ? background.getConstantState().newDrawable().mutate() : background;
            Bitmap bitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888);
            try {
                Canvas canvas = new Canvas(bitmap);
                drawable.setBounds(0, 0, 1, 1);
                drawable.draw(canvas);
                return bitmap.getPixel(0, 0);
            } finally {
                bitmap.recycle();
            }
        }

        private static double luminance(int color) {
            return Color.luminance(color);
        }

        private static int blend(int foreground, int background, float amount) {
            float weight = Math.max(0f, Math.min(1f, amount));
            float inverse = 1f - weight;
            return Color.rgb(
                    Math.round(Color.red(foreground) * weight + Color.red(background) * inverse),
                    Math.round(Color.green(foreground) * weight + Color.green(background) * inverse),
                    Math.round(Color.blue(foreground) * weight + Color.blue(background) * inverse));
        }
    }
}
