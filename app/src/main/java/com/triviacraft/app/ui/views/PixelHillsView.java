package com.triviacraft.app.ui.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

public class PixelHillsView extends View {

    private final Paint paint = new Paint();

    public PixelHillsView(Context context) {
        super(context);
        init();
    }

    public PixelHillsView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public PixelHillsView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        paint.setAntiAlias(false);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        // 7-column rising pixel hills
        int columns = 7;
        float colWidth = (float) w / columns;
        int[] heights = {3, 5, 2, 6, 4, 7, 3}; // Out of 8

        for (int i = 0; i < columns; i++) {
            float left = i * colWidth;
            float top = h - (heights[i] * (h / 8f));
            float right = left + colWidth;

            // Grass Green top part
            paint.setColor(0xFF4F9A32);
            canvas.drawRect(left, top, right, top + (h * 0.2f), paint);

            // Dirt Brown body part
            paint.setColor(0xFF7A5230);
            canvas.drawRect(left, top + (h * 0.2f), right, h, paint);

            // Black pixel border
            paint.setColor(0xFF000000);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(4f);
            canvas.drawRect(left, top, right, h, paint);
            paint.setStyle(Paint.Style.FILL);
        }
    }
}
