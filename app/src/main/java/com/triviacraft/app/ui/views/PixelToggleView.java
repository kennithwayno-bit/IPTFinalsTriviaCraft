package com.triviacraft.app.ui.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import com.triviacraft.app.audio.PixelSoundEngine;

public class PixelToggleView extends View {

    private final Paint paint = new Paint();
    private final Paint textPaint = new Paint();
    private boolean checked = true;
    private OnCheckedChangeListener listener;

    public interface OnCheckedChangeListener {
        void onCheckedChanged(PixelToggleView toggle, boolean isChecked);
    }

    public PixelToggleView(Context context) {
        super(context);
        init();
    }

    public PixelToggleView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public PixelToggleView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        paint.setAntiAlias(false);
        textPaint.setAntiAlias(false);
        textPaint.setColor(0xFFFFFFFF);
        textPaint.setTextSize(24f);

        setOnClickListener(v -> {
            setChecked(!checked);
            PixelSoundEngine.getInstance(getContext()).playToggle();
            if (listener != null) {
                listener.onCheckedChanged(PixelToggleView.this, checked);
            }
        });
    }

    public boolean isChecked() { return checked; }

    public void setChecked(boolean checked) {
        this.checked = checked;
        invalidate();
    }

    public void setOnCheckedChangeListener(OnCheckedChangeListener listener) {
        this.listener = listener;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int density = (int) getResources().getDisplayMetrics().density;
        setMeasuredDimension(resolveSize(88 * density, widthMeasureSpec), resolveSize(44 * density, heightMeasureSpec));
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

        // Track fill
        paint.setColor(checked ? 0xFF3F7D2A : 0xFF4A4A56);
        canvas.drawRect(4, 4, w - 4, h - 4, paint);

        // Draw ON / OFF text inside track
        String statusText = checked ? "ON" : "OFF";
        float textX = checked ? 16f : w - 48f;
        float textY = h / 2f + 8f;
        canvas.drawText(statusText, textX, textY, textPaint);

        // Gold Square Knob
        float knobWidth = (w - 8) / 2f;
        float left = checked ? (w - 4 - knobWidth) : 4;
        float right = left + knobWidth;

        paint.setColor(0xFFF5C542);
        canvas.drawRect(left, 4, right, h - 4, paint);

        // Knob border
        paint.setColor(0xFF000000);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(4f);
        canvas.drawRect(left, 4, right, h - 4, paint);
        paint.setStyle(Paint.Style.FILL);
    }
}
