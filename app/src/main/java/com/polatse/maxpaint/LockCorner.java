package com.polatse.maxpaint;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;

/** Faint lock in the canvas corner: hold 3 s (progress ring) to open the parent gate. Never draws. */
public class LockCorner extends View {
    public static final int SIZE_DP = 88;
    private static final long HOLD_MS = 3000;

    private final Drawable lock;
    private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();
    private final Runnable onOpen;
    private final float density;
    private long downAt = -1;

    public LockCorner(Context context, Runnable onOpen) {
        super(context);
        this.onOpen = onOpen;
        density = getResources().getDisplayMetrics().density;
        lock = context.getDrawable(R.drawable.ic_lock).mutate();
        lock.setAlpha(60);
        ring.setStyle(Paint.Style.STROKE);
        ring.setStrokeCap(Paint.Cap.ROUND);
        ring.setStrokeWidth(6 * density);
        ring.setColor(0xFF444444);
        setContentDescription(context.getString(R.string.parent_menu));
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                downAt = SystemClock.uptimeMillis();
                invalidate();
                break;
            case MotionEvent.ACTION_MOVE:
                if (e.getX() < 0 || e.getY() < 0 || e.getX() > getWidth() || e.getY() > getHeight()) {
                    reset();
                }
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                reset();
                break;
        }
        return true;
    }

    private void reset() {
        downAt = -1;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int inset = (int) (24 * density);
        lock.setBounds(inset, inset, getWidth() - inset, getHeight() - inset);
        lock.draw(canvas);
        if (downAt < 0) return;
        float p = (SystemClock.uptimeMillis() - downAt) / (float) HOLD_MS;
        if (p >= 1f) {
            reset();
            onOpen.run();
            return;
        }
        float m = 10 * density;
        oval.set(m, m, getWidth() - m, getHeight() - m);
        canvas.drawArc(oval, -90, 360 * p, false, ring);
        postInvalidateOnAnimation();
    }
}
