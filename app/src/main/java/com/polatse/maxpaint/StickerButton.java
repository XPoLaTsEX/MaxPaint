package com.polatse.maxpaint;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;

/**
 * Picker button that shows its sticker, drawn by the sticker itself. A touch picks one copy;
 * holding 2 s (progress ring) keeps the sticker, so every tap on the canvas places another.
 * With no OnPick (colouring picker) it is a plain clickable button.
 */
public class StickerButton extends View {
    public interface OnPick {
        void pick(StickerButton b, boolean repeat);
    }

    private static final long HOLD_MS = 2000;
    private static final int REPEAT_COLOR = 0xFFFB8C00;

    public final Sticker sticker;
    private final OnPick onPick;
    private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();
    private final float density;
    private long downAt = -1;
    private boolean repeat;

    public StickerButton(Context context, Sticker sticker, OnPick onPick) {
        super(context);
        this.sticker = sticker;
        this.onPick = onPick;
        density = getResources().getDisplayMetrics().density;
        setBackgroundResource(R.drawable.tool_bg);
        setContentDescription(context.getString(sticker.label()));
        ring.setStyle(Paint.Style.STROKE);
        ring.setStrokeCap(Paint.Cap.ROUND);
        ring.setStrokeWidth(6 * density);
        ring.setColor(REPEAT_COLOR);
    }

    public void setRepeat(boolean on) {
        repeat = on;
        invalidate();
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (onPick == null) return super.onTouchEvent(e);
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                onPick.pick(this, false);
                downAt = SystemClock.uptimeMillis();
                invalidate();
                break;
            case MotionEvent.ACTION_MOVE:
                if (e.getX() < 0 || e.getY() < 0 || e.getX() > getWidth() || e.getY() > getHeight()) {
                    stopHold();
                }
                break;
            case MotionEvent.ACTION_UP:
                performClick();
                stopHold();
                break;
            case MotionEvent.ACTION_CANCEL:
                stopHold();
                break;
        }
        return true;
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    private void stopHold() {
        downAt = -1;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas c) {
        float pad = Math.min(getWidth(), getHeight()) * 0.12f;
        float side = Math.min(getWidth(), getHeight()) - 2 * pad;
        StickerPlace.draw(c, sticker, (getWidth() - side) / 2, (getHeight() - side) / 2, side);
        float m = 5 * density;
        oval.set(m, m, getWidth() - m, getHeight() - m);
        if (repeat) {
            c.drawRoundRect(oval, 18 * density, 18 * density, ring);
            return;
        }
        if (downAt < 0) return;
        float p = (SystemClock.uptimeMillis() - downAt) / (float) HOLD_MS;
        if (p >= 1f) {
            downAt = -1;
            repeat = true;
            onPick.pick(this, true);
            invalidate();
            return;
        }
        c.drawArc(oval, -90, 360 * p, false, ring);
        postInvalidateOnAnimation();
    }
}
