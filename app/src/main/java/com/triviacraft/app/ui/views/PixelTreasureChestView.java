package com.triviacraft.app.ui.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

public class PixelTreasureChestView extends View {

    private final Paint paint = new Paint();
    private boolean isShining = false;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable animationRunnable = new Runnable() {
        @Override
        public void run() {
            isShining = !isShining;
            invalidate();
            handler.postDelayed(this, 500);
        }
    };

    public PixelTreasureChestView(Context context) {
        super(context);
        init();
    }

    public PixelTreasureChestView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public PixelTreasureChestView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        paint.setAntiAlias(false);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        handler.post(animationRunnable);
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        handler.removeCallbacks(animationRunnable);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        // Chest Body (Wood Brown)
        paint.setColor(0xFF7A5230);
        canvas.drawRect(w * 0.15f, h * 0.35f, w * 0.85f, h * 0.85f, paint);

        // Gold Trim
        paint.setColor(isShining ? 0xFFFFF066 : 0xFFF5C542);
        canvas.drawRect(w * 0.15f, h * 0.35f, w * 0.85f, h * 0.45f, paint); // Lid trim
        canvas.drawRect(w * 0.45f, h * 0.50f, w * 0.55f, h * 0.65f, paint); // Lock latch

        // Black 4dp Outline
        paint.setColor(0xFF000000);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(8f);
        canvas.drawRect(w * 0.15f, h * 0.35f, w * 0.85f, h * 0.85f, paint);
        paint.setStyle(Paint.Style.FILL);
    }
}
