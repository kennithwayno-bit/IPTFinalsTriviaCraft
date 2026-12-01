package com.triviacraft.app.ui.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

public class PixelHeaderStripView extends View {

    private final Paint paint = new Paint();
    private boolean isTall = false;

    public PixelHeaderStripView(Context context) {
        super(context);
        init();
    }

    public PixelHeaderStripView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public PixelHeaderStripView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        paint.setAntiAlias(false);
    }

    public void setTall(boolean tall) {
        this.isTall = tall;
        requestLayout();
        invalidate();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int density = (int) getResources().getDisplayMetrics().density;
        int heightDp = isTall ? (56 + 16) : (40 + 12);
        int desiredHeight = heightDp * density;
        setMeasuredDimension(resolveSize(100, widthMeasureSpec), resolveSize(desiredHeight, heightMeasureSpec));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int width = getWidth();
        int height = getHeight();
        if (width <= 0 || height <= 0) return;

        int density = (int) getResources().getDisplayMetrics().density;
        int grassHeight = isTall ? 56 * density : 40 * density;

        // Grass top
        paint.setColor(0xFF4F9A32);
        canvas.drawRect(0, 0, width, grassHeight, paint);

        // Dirt bottom
        paint.setColor(0xFF7A5230);
        canvas.drawRect(0, grassHeight, width, height, paint);

        // Black 4dp bottom border
        paint.setColor(0xFF000000);
        int borderHeight = 4 * density;
        canvas.drawRect(0, height - borderHeight, width, height, paint);

        // Repeating vertical stripes every 56dp
        paint.setColor(0x33000000);
        int stripeWidth = 4 * density;
        int stripeSpacing = 56 * density;
        for (int x = 0; x < width; x += stripeSpacing) {
            canvas.drawRect(x, 0, x + stripeWidth, grassHeight, paint);
        }
    }
}
