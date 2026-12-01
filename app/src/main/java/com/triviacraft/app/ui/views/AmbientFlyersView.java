package com.triviacraft.app.ui.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.Nullable;

import com.triviacraft.app.audio.PixelSoundEngine;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class AmbientFlyersView extends View {

    private static class Flyer {
        float x, y;
        float vx, vy;
        int type; // 0: bee, 1: butterfly, 2: firefly, 3: cloud
        int size;
        boolean isBouncing = false;

        Flyer(float x, float y, int type, int size) {
            this.x = x;
            this.y = y;
            this.type = type;
            this.size = size;
            Random r = new Random();
            this.vx = (r.nextFloat() - 0.5f) * 4f;
            this.vy = (r.nextFloat() - 0.5f) * 2f;
        }
    }

    private final Paint paint = new Paint();
    private final List<Flyer> flyers = new ArrayList<>();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Random random = new Random();

    private final Runnable loopRunnable = new Runnable() {
        @Override
        public void run() {
            updateFlyers();
            invalidate();
            handler.postDelayed(this, 30);
        }
    };

    public AmbientFlyersView(Context context) {
        super(context);
        init();
    }

    public AmbientFlyersView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public AmbientFlyersView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        paint.setAntiAlias(false);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        flyers.clear();
        if (w <= 0 || h <= 0) return;

        // Spawn flyers
        flyers.add(new Flyer(w * 0.2f, h * 0.3f, 0, 16)); // Bee
        flyers.add(new Flyer(w * 0.7f, h * 0.4f, 1, 16)); // Butterfly
        flyers.add(new Flyer(w * 0.4f, h * 0.6f, 2, 8));  // Firefly
        flyers.add(new Flyer(w * 0.1f, h * 0.15f, 3, 48)); // Cloud
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        handler.post(loopRunnable);
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        handler.removeCallbacks(loopRunnable);
    }

    private void updateFlyers() {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        for (Flyer f : flyers) {
            f.x += f.vx;
            f.y += f.vy;

            if (f.x < 0 || f.x > w) f.vx = -f.vx;
            if (f.y < 0 || f.y > h) f.vy = -f.vy;
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            float touchX = event.getX();
            float touchY = event.getY();

            for (Flyer f : flyers) {
                float dx = touchX - f.x;
                float dy = touchY - f.y;
                if (Math.hypot(dx, dy) < f.size * 2) {
                    f.vx = (random.nextFloat() - 0.5f) * 12f;
                    f.vy = -6f; // bounce up
                    PixelSoundEngine.getInstance(getContext()).playChirp();
                    invalidate();
                    return true;
                }
            }
        }
        return super.onTouchEvent(event);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        for (Flyer f : flyers) {
            switch (f.type) {
                case 0: // Bee (Yellow & Black)
                    paint.setColor(0xFFF5C542);
                    canvas.drawRect(f.x, f.y, f.x + 12, f.y + 12, paint);
                    paint.setColor(0xFF000000);
                    canvas.drawRect(f.x + 4, f.y, f.x + 8, f.y + 12, paint);
                    break;
                case 1: // Butterfly (Purple & White)
                    paint.setColor(0xFF7A3FB5);
                    canvas.drawRect(f.x, f.y, f.x + 6, f.y + 12, paint);
                    canvas.drawRect(f.x + 8, f.y, f.x + 14, f.y + 12, paint);
                    break;
                case 2: // Firefly (Glowing Gold)
                    paint.setColor(0xFFFFF066);
                    canvas.drawRect(f.x, f.y, f.x + 8, f.y + 8, paint);
                    break;
                case 3: // Cloud (White pixel block)
                    paint.setColor(0x88FFFFFF);
                    canvas.drawRect(f.x, f.y, f.x + 64, f.y + 24, paint);
                    break;
            }
        }
    }
}
