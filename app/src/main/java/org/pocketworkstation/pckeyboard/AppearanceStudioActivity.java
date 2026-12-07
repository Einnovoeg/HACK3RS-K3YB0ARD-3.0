package org.pocketworkstation.pckeyboard;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.color.MaterialColors;

import java.io.File;
import java.util.List;

/**
 * Appearance Studio: turn a photo into a keyboard background with a matching
 * palette, apply Material You colours on Android 12+, and save palettes as
 * favourites. Built-in themes remain untouched and can be restored at any time.
 */
public class AppearanceStudioActivity extends AppCompatActivity {

    private static final int FALLBACK_TEXT_COLOR = 0xFF8A919C;
    private static final PickVisualMediaRequest PICK_IMAGE =
            new PickVisualMediaRequest.Builder()
                    .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                    .build();

    private final ActivityResultLauncher<PickVisualMediaRequest> mPickPhoto =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) crop(uri);
            });
    private final ActivityResultLauncher<Intent> mCropPhoto =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK) {
                            onCropped(result.getData());
                        }
                    });

    private FrameLayout mPreviewHost;
    private LinearLayout mFavouritesHost;
    private TextView mStatus;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_appearance_studio);
        EdgeInsets.apply(this, false);

        MaterialToolbar toolbar = findViewById(R.id.studio_toolbar);
        toolbar.setTitle(R.string.title_appearance_studio);
        toolbar.setNavigationOnClickListener(v -> finish());

        mPreviewHost = findViewById(R.id.studio_preview_host);
        mFavouritesHost = findViewById(R.id.studio_favourites);
        mStatus = findViewById(R.id.studio_status);

        findViewById(R.id.studio_choose_photo)
                .setOnClickListener(v -> mPickPhoto.launch(PICK_IMAGE));
        // Keep the button tappable on older devices so it can explain the limit.
        findViewById(R.id.studio_dynamic).setOnClickListener(v -> applyDynamic());
        findViewById(R.id.studio_reset).setOnClickListener(v -> reset());
        findViewById(R.id.studio_save_favourite).setOnClickListener(v -> saveFavourite());

        refresh();
    }

    private void refresh() {
        updatePreview();
        updateStatus();
        rebuildFavourites();
    }

    /** Rebinds this screen and the live keyboard after an appearance change. */
    private void commitAppearance() {
        refresh();
        LatinIME.refreshAppearance();
    }

    private void updatePreview() {
        AppearanceStudio.Palette palette = AppearanceStudio.activePalette(this);
        int panelColor;
        int keyColor;
        int textColor;
        int accentColor;
        if (palette == null) {
            panelColor = 0xFF12151A;
            keyColor = 0xFF262B33;
            textColor = 0xFFF3F6FA;
            accentColor = 0xFF7EA6F6;
        } else {
            panelColor = palette.panel;
            keyColor = palette.key;
            textColor = palette.text;
            accentColor = palette.accent;
        }

        String photo = AppearanceStudio.photoPath(this);
        if (photo != null) {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = 2;
            Bitmap bitmap = BitmapFactory.decodeFile(photo, options);
            mPreviewHost.setBackground(bitmap == null
                    ? null : new BitmapDrawable(getResources(), bitmap));
            // Let the photo read through the preview panel in photo mode.
            panelColor = (panelColor & 0x00FFFFFF) | 0xCC000000;
        } else {
            mPreviewHost.setBackgroundResource(R.drawable.bg_none_tile);
        }

        mPreviewHost.removeAllViews();
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(10), dp(10), dp(10), dp(10));
        panel.setBackground(rounded(panelColor, dp(18)));
        panel.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);

        String[] rows = {"QWERTY", "ASDFGH", "ZXCVBN"};
        for (String row : rows) {
            LinearLayout keys = new LinearLayout(this);
            keys.setOrientation(LinearLayout.HORIZONTAL);
            for (int i = 0; i < row.length(); i++) {
                TextView key = new TextView(this);
                key.setText(String.valueOf(row.charAt(i)));
                key.setGravity(Gravity.CENTER);
                key.setTextSize(13);
                key.setTextColor(textColor);
                key.setBackground(rounded(keyColor, dp(7)));
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        0, dp(34), 1f);
                params.setMargins(dp(2), dp(2), dp(2), dp(2));
                keys.addView(key, params);
            }
            panel.addView(keys);
        }

        TextView space = new TextView(this);
        space.setText(R.string.studio_space_key);
        space.setGravity(Gravity.CENTER);
        space.setTextSize(11);
        space.setTextColor(textColor);
        space.setBackground(rounded(AppearanceStudio.blend(accentColor, keyColor, 0.35f),
                dp(7)));
        LinearLayout.LayoutParams spaceParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(30));
        spaceParams.setMargins(dp(2), dp(6), dp(2), dp(2));
        panel.addView(space, spaceParams);

        mPreviewHost.addView(panel, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private void updateStatus() {
        String mode = AppearanceStudio.mode(this);
        int message;
        if (AppearanceStudio.photoPath(this) != null) {
            message = R.string.studio_status_photo;
        } else if (AppearanceStudio.MODE_DYNAMIC.equals(mode)) {
            message = R.string.studio_status_dynamic;
        } else if (AppearanceStudio.MODE_PALETTE.equals(mode)) {
            message = R.string.studio_status_palette;
        } else {
            message = R.string.studio_status_theme;
        }
        mStatus.setText(message);
    }

    private void rebuildFavourites() {
        mFavouritesHost.removeAllViews();
        List<AppearanceStudio.Favourite> favourites = AppearanceStudio.favourites(this);
        if (favourites.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText(R.string.studio_no_favourites);
            empty.setTextColor(MaterialColors.getColor(this,
                    com.google.android.material.R.attr.colorOnSurfaceVariant,
                    FALLBACK_TEXT_COLOR));
            empty.setTextSize(13);
            empty.setPadding(0, dp(8), 0, dp(8));
            mFavouritesHost.addView(empty);
            return;
        }
        for (int i = 0; i < favourites.size(); i++) {
            final AppearanceStudio.Favourite favourite = favourites.get(i);
            final int index = i;

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, dp(6), 0, dp(6));

            LinearLayout swatches = new LinearLayout(this);
            swatches.setOrientation(LinearLayout.HORIZONTAL);
            int[] colors = {favourite.palette.panel, favourite.palette.key,
                    favourite.palette.accent, favourite.palette.hint};
            for (int color : colors) {
                View swatch = new View(this);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(18), dp(18));
                params.setMargins(0, 0, dp(4), 0);
                swatch.setBackground(rounded(color, dp(9)));
                swatches.addView(swatch, params);
            }
            row.addView(swatches);

            TextView name = new TextView(this);
            name.setText(favourite.name);
            name.setTextSize(14);
            name.setTextColor(MaterialColors.getColor(this,
                    com.google.android.material.R.attr.colorOnSurface, FALLBACK_TEXT_COLOR));
            LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            nameParams.leftMargin = dp(10);
            row.addView(name, nameParams);

            TextView apply = actionText(R.string.studio_apply);
            apply.setTextColor(MaterialColors.getColor(this,
                    androidx.appcompat.R.attr.colorPrimary, FALLBACK_TEXT_COLOR));
            apply.setOnClickListener(v -> {
                AppearanceStudio.applyFavourite(this, favourite.palette);
                commitAppearance();
            });
            row.addView(apply);

            TextView delete = actionText(R.string.studio_delete);
            delete.setTextColor(MaterialColors.getColor(this,
                    com.google.android.material.R.attr.colorOnSurfaceVariant,
                    FALLBACK_TEXT_COLOR));
            delete.setOnClickListener(v -> {
                AppearanceStudio.deleteFavourite(this, index);
                rebuildFavourites();
            });
            row.addView(delete);

            mFavouritesHost.addView(row);
        }
    }

    private TextView actionText(int stringRes) {
        TextView view = new TextView(this);
        view.setText(stringRes);
        view.setTextSize(13);
        view.setGravity(Gravity.CENTER);
        view.setPadding(dp(10), dp(8), dp(10), dp(8));
        view.setMinimumHeight(dp(44));
        return view;
    }

    private void crop(Uri uri) {
        Intent intent = new Intent(this, PhotoCropActivity.class);
        intent.setData(uri);
        intent.putExtra(PhotoCropActivity.EXTRA_ASPECT, AppearanceStudio.keyboardAspect(this));
        mCropPhoto.launch(intent);
    }

    private void applyDynamic() {
        AppearanceStudio.Palette palette = AppearanceStudio.dynamic(this);
        if (palette == null) {
            Toast.makeText(this, R.string.studio_dynamic_unavailable,
                    Toast.LENGTH_SHORT).show();
            return;
        }
        AppearanceStudio.applyPalette(this, palette, AppearanceStudio.MODE_DYNAMIC);
        commitAppearance();
        Toast.makeText(this, R.string.studio_status_dynamic, Toast.LENGTH_SHORT).show();
    }

    private void reset() {
        AppearanceStudio.reset(this);
        commitAppearance();
    }

    private void saveFavourite() {
        AppearanceStudio.Palette palette = AppearanceStudio.activePalette(this);
        if (palette == null) {
            Toast.makeText(this, R.string.studio_favourite_needs_palette,
                    Toast.LENGTH_SHORT).show();
            return;
        }
        AppearanceStudio.saveFavourite(this, palette);
        rebuildFavourites();
        Toast.makeText(this, R.string.studio_saved, Toast.LENGTH_SHORT).show();
    }

    private void onCropped(@Nullable Intent data) {
        String path = data == null ? null : data.getStringExtra(PhotoCropActivity.EXTRA_PATH);
        if (path == null) return;
        File file = new File(path);
        Bitmap bitmap = BitmapFactory.decodeFile(path);
        if (bitmap == null) {
            Toast.makeText(this, R.string.studio_photo_failed, Toast.LENGTH_SHORT).show();
            return;
        }
        AppearanceStudio.Palette palette = AppearanceStudio.extract(bitmap);
        bitmap.recycle();
        if (palette == null) {
            Toast.makeText(this, R.string.studio_photo_failed, Toast.LENGTH_SHORT).show();
            return;
        }
        if (!AppearanceStudio.applyPhoto(this, file, palette)) {
            Toast.makeText(this, R.string.studio_photo_failed, Toast.LENGTH_SHORT).show();
            return;
        }
        // The crop is now in app-private storage; the cache copy can go.
        //noinspection ResultOfMethodCallIgnored
        file.delete();
        commitAppearance();
    }

    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(radius);
        return drawable;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
