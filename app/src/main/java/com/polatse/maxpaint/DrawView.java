package com.polatse.maxpaint;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.util.SparseArray;
import android.view.MotionEvent;
import android.view.View;

import java.util.Random;

public class DrawView extends View {
    private static final int MAX_FINGERS = 5;
    private static final int SPRAY_DOTS = 12;

    private final SparseArray<Stroke> strokes = new SparseArray<>();
    private final Random random = new Random();
    private final float density;
    private Bitmap bitmap;
    private Canvas bitmapCanvas;
    private Tool tool = Tool.BRUSH;
    private int color = Color.BLACK;

    public DrawView(Context context) {
        super(context);
        density = getResources().getDisplayMetrics().density;
    }

    public void setTool(Tool tool) {
        this.tool = tool;
    }

    public void setColor(int color) {
        this.color = color;
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        int side = Math.max(getResources().getDisplayMetrics().widthPixels,
                getResources().getDisplayMetrics().heightPixels);
        side = Math.max(side, Math.max(w, h));
        if (side <= 0 || (bitmap != null && bitmap.getWidth() >= side)) return;
        Bitmap fresh = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(fresh);
        c.drawColor(Color.WHITE);
        if (bitmap != null) {
            c.drawBitmap(bitmap, 0, 0, null);
            bitmap.recycle();
        }
        bitmap = fresh;
        bitmapCanvas = c;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        canvas.drawColor(Color.WHITE);
        if (bitmap != null) canvas.drawBitmap(bitmap, 0, 0, null);
        for (int i = 0; i < strokes.size(); i++) {
            Stroke s = strokes.valueAt(i);
            if (s.tool != Tool.SPRAY) canvas.drawPath(s.path, s.paint);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (bitmapCanvas == null) return true;
        int index = e.getActionIndex();
        int id = e.getPointerId(index);
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_POINTER_DOWN:
                if (strokes.size() < MAX_FINGERS) {
                    float x = e.getX(index), y = e.getY(index);
                    Stroke s = new Stroke(tool, tool.makePaint(color, density), x, y);
                    strokes.put(id, s);
                    if (tool == Tool.SPRAY) spray(s, x, y);
                }
                break;
            case MotionEvent.ACTION_MOVE:
                for (int p = 0; p < e.getPointerCount(); p++) {
                    Stroke s = strokes.get(e.getPointerId(p));
                    if (s == null) continue;
                    for (int h = 0; h < e.getHistorySize(); h++) {
                        moveTo(s, e.getHistoricalX(p, h), e.getHistoricalY(p, h));
                    }
                    moveTo(s, e.getX(p), e.getY(p));
                }
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_POINTER_UP:
                finish(strokes.get(id));
                strokes.remove(id);
                break;
            case MotionEvent.ACTION_CANCEL:
                for (int i = 0; i < strokes.size(); i++) finish(strokes.valueAt(i));
                strokes.clear();
                break;
        }
        invalidate();
        return true;
    }

    private void moveTo(Stroke s, float x, float y) {
        if (s.tool == Tool.SPRAY) {
            spray(s, x, y);
        } else {
            s.lineTo(x, y);
        }
    }

    private void spray(Stroke s, float x, float y) {
        float radius = s.paint.getStrokeWidth();
        float dot = 1.5f * density;
        for (int i = 0; i < SPRAY_DOTS; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double dist = Math.sqrt(random.nextDouble()) * radius;
            bitmapCanvas.drawCircle(x + (float) (Math.cos(angle) * dist),
                    y + (float) (Math.sin(angle) * dist), dot, s.paint);
        }
    }

    private void finish(Stroke s) {
        if (s == null || s.tool == Tool.SPRAY) return;
        s.path.lineTo(s.lastX, s.lastY);
        bitmapCanvas.drawPath(s.path, s.paint);
    }
}
