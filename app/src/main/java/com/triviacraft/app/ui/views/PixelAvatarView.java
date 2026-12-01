package com.triviacraft.app.ui.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

public class PixelAvatarView extends View {

    private final Paint paint = new Paint();

    public PixelAvatarView(Context context) {
        super(context);
        init();
    }

    public PixelAvatarView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public PixelAvatarView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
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

        // Blue background
        paint.setColor(0xFF2F6DB5);
        canvas.drawRect(4, 4, w - 4, h - 4, paint);

        // Pixel Face Skin
        paint.setColor(0xFFF0B788);
        canvas.drawRect(w * 0.25f, h * 0.25f, w * 0.75f, h * 0.75f, paint);

        // Pixel Hair (Brown)
        paint.setColor(0xFF5A3A1A);
        canvas.drawRect(w * 0.25f, h * 0.25f, w * 0.75f, h * 0.40f, paint);

        // Pixel Eyes (Black)
        paint.setColor(0xFF000000);
        canvas.drawRect(w * 0.35f, h * 0.48f, w * 0.43f, h * 0.56f, paint);
        canvas.drawRect(w * 0.57f, h * 0.48f, w * 0.65f, h * 0.56f, paint);

        // Pixel Smile
        canvas.drawRect(w * 0.42f, h * 0.64f, w * 0.58f, h * 0.70f, paint);
    }
}
