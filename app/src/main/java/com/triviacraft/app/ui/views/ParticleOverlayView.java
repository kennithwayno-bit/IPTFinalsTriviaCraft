package com.triviacraft.app.ui.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ParticleOverlayView extends View {

    private static class Particle {
        float x, y;
        float vx, vy;
        int color;
        int size;
        float alpha = 1.0f;

        Particle(float x, float y, int color) {
            this.x = x;
            this.y = y;
            this.color = color;
            Random r = new Random();
            this.vx = (r.nextFloat() - 0.5f) * 16f;
            this.vy = (r.nextFloat() - 0.8f) * 20f;
            this.size = r.nextInt(8) + 6;
        }
    }

    private final Paint paint = new Paint();
    private final List<Particle> particles = new ArrayList<>();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Random random = new Random();

    private final Runnable animateRunnable = new Runnable() {
        @Override
        public void run() {
            if (particles.isEmpty()) return;
            List<Particle> toRemove = new ArrayList<>();
            for (Particle p : particles) {
                p.x += p.vx;
                p.y += p.vy;
                p.vy += 0.8f; // Gravity
                p.alpha -= 0.03f;
                if (p.alpha <= 0) {
                    toRemove.add(p);
                }
            }
            particles.removeAll(toRemove);
            invalidate();
            if (!particles.isEmpty()) {
                handler.postDelayed(this, 20);
            }
        }
    };

    public ParticleOverlayView(Context context) {
        super(context);
        init();
    }

    public ParticleOverlayView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public ParticleOverlayView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        paint.setAntiAlias(false);
    }

    public void triggerBurst(float originX, float originY) {
        int[] colors = {0xFFF5C542, 0xFF6CC24A, 0xFF2F6DB5, 0xFF7A3FB5, 0xFFE08A1E};
        for (int i = 0; i < 30; i++) {
            particles.add(new Particle(originX, originY, colors[random.nextInt(colors.length)]));
        }
        handler.removeCallbacks(animateRunnable);
        handler.post(animateRunnable);
    }

    public void triggerConfettiShower() {
        int w = getWidth() > 0 ? getWidth() : 500;
        int[] colors = {0xFFF5C542, 0xFF6CC24A, 0xFF2F6DB5, 0xFF7A3FB5, 0xFFD9472F};
        for (int i = 0; i < 60; i++) {
            particles.add(new Particle(random.nextFloat() * w, 0, colors[random.nextInt(colors.length)]));
        }
        handler.removeCallbacks(animateRunnable);
        handler.post(animateRunnable);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        for (Particle p : particles) {
            paint.setColor(p.color);
            paint.setAlpha((int) (p.alpha * 255));
            canvas.drawRect(p.x, p.y, p.x + p.size, p.y + p.size, paint);
        }
    }
}
