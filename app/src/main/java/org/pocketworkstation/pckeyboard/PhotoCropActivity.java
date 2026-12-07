package org.pocketworkstation.pckeyboard;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * Full-screen crop step for the Appearance Studio. The frame uses the keyboard's
 * own aspect ratio, so the saved photo drops straight into the keyboard without
 * stretching or letterboxing.
 */
public class PhotoCropActivity extends AppCompatActivity {

    public static final String EXTRA_ASPECT = "extra_aspect";
    public static final String EXTRA_PATH = "extra_path";

    private static final int MAX_SOURCE = 2560;

    private CropView mCropView;
    private MaterialButton mSaveButton;
    private Bitmap mBitmap;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_photo_crop);
        EdgeInsets.apply(this, false);

        MaterialToolbar toolbar = findViewById(R.id.crop_toolbar);
        toolbar.setTitle(R.string.crop_title);
        toolbar.setNavigationOnClickListener(v -> finish());

        mCropView = findViewById(R.id.crop_view);
        mSaveButton = findViewById(R.id.crop_save);
        mSaveButton.setEnabled(false);

        mCropView.setAspect(getIntent().getFloatExtra(EXTRA_ASPECT, 1.2f));

        findViewById(R.id.crop_cancel).setOnClickListener(v -> finish());
        mSaveButton.setOnClickListener(v -> save());

        Uri uri = getIntent().getData();
        if (uri == null) {
            Toast.makeText(this, R.string.studio_photo_failed, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        load(uri);
    }

    private void load(final Uri uri) {
        new Thread(() -> {
            Bitmap bitmap = decode(uri);
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) {
                    if (bitmap != null) bitmap.recycle();
                    return;
                }
                if (bitmap == null) {
                    Toast.makeText(this, R.string.studio_photo_failed, Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }
                mBitmap = bitmap;
                mCropView.setBitmap(bitmap);
                mSaveButton.setEnabled(true);
            });
        }, "appearance-photo").start();
    }

    private Bitmap decode(Uri uri) {
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            try (InputStream in = getContentResolver().openInputStream(uri)) {
                BitmapFactory.decodeStream(in, null, bounds);
            }
            int sample = 1;
            int largest = Math.max(bounds.outWidth, bounds.outHeight);
            while (largest / sample > MAX_SOURCE) {
                sample *= 2;
            }
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = sample;
            Bitmap decoded;
            try (InputStream in = getContentResolver().openInputStream(uri)) {
                decoded = BitmapFactory.decodeStream(in, null, options);
            }
            return decoded == null ? null : applyExifRotation(uri, decoded);
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }

    /** Camera photos are often stored sideways; honour their EXIF orientation. */
    private Bitmap applyExifRotation(Uri uri, Bitmap bitmap) {
        int orientation = ExifInterface.ORIENTATION_NORMAL;
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            if (in != null) {
                ExifInterface exif = new ExifInterface(in);
                orientation = exif.getAttributeInt(
                        ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            }
        } catch (IOException | RuntimeException ignored) {
            return bitmap;
        }
        Matrix matrix = new Matrix();
        switch (orientation) {
            case ExifInterface.ORIENTATION_ROTATE_90:
                matrix.postRotate(90);
                break;
            case ExifInterface.ORIENTATION_ROTATE_180:
                matrix.postRotate(180);
                break;
            case ExifInterface.ORIENTATION_ROTATE_270:
                matrix.postRotate(270);
                break;
            case ExifInterface.ORIENTATION_FLIP_HORIZONTAL:
                matrix.postScale(-1, 1);
                break;
            case ExifInterface.ORIENTATION_FLIP_VERTICAL:
                matrix.postScale(1, -1);
                break;
            default:
                return bitmap;
        }
        Bitmap rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(),
                bitmap.getHeight(), matrix, true);
        if (rotated != bitmap) bitmap.recycle();
        return rotated;
    }

    private void save() {
        Bitmap cropped = mCropView.crop(1600);
        if (cropped == null) {
            Toast.makeText(this, R.string.studio_photo_failed, Toast.LENGTH_SHORT).show();
            return;
        }
        File file = new File(getCacheDir(), "appearance_crop.jpg");
        try (FileOutputStream out = new FileOutputStream(file)) {
            cropped.compress(Bitmap.CompressFormat.JPEG, 92, out);
        } catch (IOException e) {
            Toast.makeText(this, R.string.studio_photo_failed, Toast.LENGTH_SHORT).show();
            return;
        } finally {
            cropped.recycle();
        }
        Intent result = new Intent();
        result.putExtra(EXTRA_PATH, file.getAbsolutePath());
        setResult(RESULT_OK, result);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mBitmap != null) {
            mBitmap.recycle();
            mBitmap = null;
        }
    }
}
