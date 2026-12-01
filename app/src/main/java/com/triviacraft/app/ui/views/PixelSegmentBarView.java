package com.triviacraft.app.ui.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import com.triviacraft.app.audio.PixelSoundEngine;

public class PixelSegmentBarView extends View {

    private final Paint paint = new Paint();
    private int totalSegments = 10;
    private int activeSegments = 10;
    private boolean isLowTimePulsing = false;
    private boolean pulseState = false;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable pulseRunnable = new Runnable() {
        @Override
        public void run() {
            if (activeSegments <= 3 && activeSegments > 0) {
                pulseState = !pulseState;
                invalidate();
                PixelSoundEngine.getInstance(getContext()).playTick();
                handler.postDelayed(this, 300);
            } else {
                pulseState = false;
                invalidate();
            }
        }
    };

    public PixelSegmentBarView(Context context) {
        super(context);
        init();
    }

    public PixelSegmentBarView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public PixelSegmentBarView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        paint.setAntiAlias(false);
    }

    public void setProgress(int active, int total) {
        this.activeSegments = active;
        this.totalSegments = total > 0 ? total : 10;
        if (activeSegments <= 3 && activeSegments > 0 && !isLowTimePulsing) {
            isLowTimePulsing = true;
            handler.post(pulseRunnable);
        } else if (activeSegments > 3 || activeSegments <= 0) {
            isLowTimePulsing = false;
            handler.removeCallbacks(pulseRunnable);
        }
        invalidate();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        handler.removeCallbacks(pulseRunnable);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        // Outer 4dp black border
        paint.setColor(0xFF000000);
        canvas.drawRect(0, 0, w, h, paint);

        int padding = 4;
        float availableWidth = w - (padding * 2);
        float segmentGap = 4;
        float segmentWidth = (availableWidth - (segmentGap * (totalSegments - 1))) / totalSegments;

        for (int i = 0; i < totalSegments; i++) {
            float left = padding + i * (segmentWidth + segmentGap);
            float right = left + segmentWidth;
            float top = padding;
            float bottom = h - padding;

            if (i < activeSegments) {
                if (activeSegments <= 3) {
                    paint.setColor(pulseState ? 0xFFD9472F : 0xFFB3332A);
                } else {
                    paint.setColor(0xFF6CC24A); // Bright Green
                }
            } else {
                paint.setColor(0xFF101015); // Dark Empty Input BG
            }

            canvas.drawRect(left, top, right, bottom, paint);
        }
    }
}
