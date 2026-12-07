package org.pocketworkstation.pckeyboard;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;

/**
 * Pan/zoom crop surface with a fixed aspect frame. The bitmap always covers the
 * frame, so the saved result is exactly the keyboard-shaped region the user
 * chose without letterboxing.
 */
public class CropView extends View {

    private Bitmap mBitmap;
    private final Matrix mMatrix = new Matrix();
    private final RectF mFrame = new RectF();
    private final RectF mBitmapRect = new RectF();
    private final Paint mPaint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
    private final Paint mScrim = new Paint();
    private final Paint mBorder = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final ScaleGestureDetector mScaleDetector;
    private float mAspect = 1.2f;
    private float mLastX;
    private float mLastY;
    private float mMinScale;

    public CropView(Context context, AttributeSet attrs) {
        super(context, attrs);
        mScrim.setColor(0xB3000000);
        mBorder.setStyle(Paint.Style.STROKE);
        mBorder.setStrokeWidth(2f * getResources().getDisplayMetrics().density);
        mBorder.setColor(0xFFFFFFFF);
        mScaleDetector = new ScaleGestureDetector(context,
                new ScaleGestureDetector.SimpleOnScaleGestureListener() {
                    @Override
                    public boolean onScale(ScaleGestureDetector detector) {
                        mMatrix.postScale(detector.getScaleFactor(), detector.getScaleFactor(),
                                detector.getFocusX(), detector.getFocusY());
                        clamp();
                        invalidate();
                        return true;
                    }
                });
        setBackgroundColor(Color.BLACK);
    }

    public void setAspect(float aspect) {
        mAspect = Math.max(0.5f, Math.min(4f, aspect));
        requestLayout();
        invalidate();
    }

    public void setBitmap(Bitmap bitmap) {
        mBitmap = bitmap;
        if (getWidth() > 0 && getHeight() > 0) {
            layoutFrame(getWidth(), getHeight());
            fit();
        }
        invalidate();
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);
        layoutFrame(width, height);
        if (mBitmap != null) fit();
    }

    private void layoutFrame(int width, int height) {
        int margin = Math.round(16 * getResources().getDisplayMetrics().density);
        float availableWidth = Math.max(1, width - 2 * margin);
        float availableHeight = Math.max(1, height - 2 * margin);
        float frameWidth = availableWidth;
        float frameHeight = frameWidth / mAspect;
        if (frameHeight > availableHeight) {
            frameHeight = availableHeight;
            frameWidth = frameHeight * mAspect;
        }
        float left = (width - frameWidth) / 2f;
        float top = (height - frameHeight) / 2f;
        mFrame.set(left, top, left + frameWidth, top + frameHeight);
    }

    private void fit() {
        if (mBitmap == null || mFrame.isEmpty()) return;
        float scale = Math.max(mFrame.width() / mBitmap.getWidth(),
                mFrame.height() / mBitmap.getHeight());
        mMinScale = scale;
        mMatrix.reset();
        mMatrix.setScale(scale, scale);
        mMatrix.postTranslate(mFrame.centerX() - mBitmap.getWidth() * scale / 2f,
                mFrame.centerY() - mBitmap.getHeight() * scale / 2f);
        clamp();
        invalidate();
    }

    private void clamp() {
        if (mBitmap == null || mFrame.isEmpty()) return;
        mBitmapRect.set(0, 0, mBitmap.getWidth(), mBitmap.getHeight());
        mMatrix.mapRect(mBitmapRect);
        float[] values = new float[9];
        mMatrix.getValues(values);
        float scale = values[Matrix.MSCALE_X];
        if (scale < mMinScale) {
            mMatrix.postScale(mMinScale / scale, mMinScale / scale,
                    mFrame.centerX(), mFrame.centerY());
            mBitmapRect.set(0, 0, mBitmap.getWidth(), mBitmap.getHeight());
            mMatrix.mapRect(mBitmapRect);
        }
        float dx = 0;
        float dy = 0;
        if (mBitmapRect.left > mFrame.left) dx = mFrame.left - mBitmapRect.left;
        if (mBitmapRect.right < mFrame.right) dx = mFrame.right - mBitmapRect.right;
        if (mBitmapRect.top > mFrame.top) dy = mFrame.top - mBitmapRect.top;
        if (mBitmapRect.bottom < mFrame.bottom) dy = mFrame.bottom - mBitmapRect.bottom;
        if (dx != 0 || dy != 0) mMatrix.postTranslate(dx, dy);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (mBitmap == null || mFrame.isEmpty()) return;
        canvas.drawBitmap(mBitmap, mMatrix, mPaint);
        canvas.drawRect(0, 0, getWidth(), mFrame.top, mScrim);
        canvas.drawRect(0, mFrame.bottom, getWidth(), getHeight(), mScrim);
        canvas.drawRect(0, mFrame.top, mFrame.left, mFrame.bottom, mScrim);
        canvas.drawRect(mFrame.right, mFrame.top, getWidth(), mFrame.bottom, mScrim);
        canvas.drawRect(mFrame, mBorder);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (mBitmap == null) return false;
        mScaleDetector.onTouchEvent(event);
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                mLastX = event.getX();
                mLastY = event.getY();
                return true;
            case MotionEvent.ACTION_MOVE:
                if (!mScaleDetector.isInProgress() && event.getPointerCount() == 1) {
                    float dx = event.getX() - mLastX;
                    float dy = event.getY() - mLastY;
                    mMatrix.postTranslate(dx, dy);
                    clamp();
                    invalidate();
                }
                mLastX = event.getX();
                mLastY = event.getY();
                return true;
            case MotionEvent.ACTION_UP:
                performClick();
                return true;
            default:
                return true;
        }
    }

    /** Renders the framed region at {@code outputWidth} pixels wide. */
    public Bitmap crop(int outputWidth) {
        if (mBitmap == null || mFrame.isEmpty()) return null;
        int width = Math.max(1, outputWidth);
        int height = Math.max(1, Math.round(width / mAspect));
        Bitmap output = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(output);
        Matrix matrix = new Matrix(mMatrix);
        matrix.postTranslate(-mFrame.left, -mFrame.top);
        matrix.postScale(width / mFrame.width(), height / mFrame.height());
        canvas.drawBitmap(mBitmap, matrix, mPaint);
        return output;
    }
}
