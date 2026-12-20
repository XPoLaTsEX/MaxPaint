package com.polatse.maxpaint;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.SparseArray;
import android.view.MotionEvent;
import android.view.View;

public class DrawView extends View {
    private static final int MAX_FINGERS = 5;

    private final Paint brush = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final SparseArray<float[]> lastPoints = new SparseArray<>();
    private Bitmap bitmap;
    private Canvas bitmapCanvas;

    public DrawView(Context context) {
        super(context);
        brush.setColor(Color.BLACK);
        brush.setStyle(Paint.Style.STROKE);
        brush.setStrokeCap(Paint.Cap.ROUND);
        brush.setStrokeJoin(Paint.Join.ROUND);
        brush.setStrokeWidth(24 * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        int side = Math.max(w, h);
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
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (bitmapCanvas == null) return true;
        int index = e.getActionIndex();
        int id = e.getPointerId(index);
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_POINTER_DOWN:
                if (lastPoints.size() < MAX_FINGERS) {
                    float x = e.getX(index), y = e.getY(index);
                    lastPoints.put(id, new float[]{x, y});
                    bitmapCanvas.drawPoint(x, y, brush);
                    invalidate();
                }
                break;
            case MotionEvent.ACTION_MOVE:
                for (int p = 0; p < e.getPointerCount(); p++) {
                    float[] last = lastPoints.get(e.getPointerId(p));
                    if (last == null) continue;
                    for (int h = 0; h < e.getHistorySize(); h++) {
                        lineTo(last, e.getHistoricalX(p, h), e.getHistoricalY(p, h));
                    }
                    lineTo(last, e.getX(p), e.getY(p));
                }
                invalidate();
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_POINTER_UP:
                lastPoints.remove(id);
                break;
            case MotionEvent.ACTION_CANCEL:
                lastPoints.clear();
                break;
        }
        return true;
    }

    private void lineTo(float[] last, float x, float y) {
        bitmapCanvas.drawLine(last[0], last[1], x, y, brush);
        last[0] = x;
        last[1] = y;
    }
}
