package com.triviacraft.app.ui.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

public class PixelLogoTileView extends View {

    private final Paint paint = new Paint();

    public PixelLogoTileView(Context context) {
        super(context);
        init();
    }

    public PixelLogoTileView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public PixelLogoTileView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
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

        // Black 4dp outline
        paint.setColor(0xFF000000);
        canvas.drawRect(0, 0, w, h, paint);

        // Grass top background (half)
        paint.setColor(0xFF4F9A32);
        canvas.drawRect(4, 4, w - 4, h / 2, paint);

        // Dirt bottom background (half)
        paint.setColor(0xFF7A5230);
        canvas.drawRect(4, h / 2, w - 4, h - 4, paint);

        // 16x16 Pixel Golden Trophy in center
        int tileSize = Math.min(w, h) - 16;
        int startX = (w - tileSize) / 2;
        int startY = (h - tileSize) / 2;

        paint.setColor(0xFFF5C542); // Gold
        RectF cup = new RectF(startX + tileSize * 0.25f, startY + tileSize * 0.2f, startX + tileSize * 0.75f, startY + tileSize * 0.55f);
        canvas.drawRect(cup, paint);

        // Stem & Base
        canvas.drawRect(startX + tileSize * 0.42f, startY + tileSize * 0.55f, startX + tileSize * 0.58f, startY + tileSize * 0.72f, paint);
        canvas.drawRect(startX + tileSize * 0.25f, startY + tileSize * 0.72f, startX + tileSize * 0.75f, startY + tileSize * 0.85f, paint);
    }
}
