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
    private static final int STAMP_RADIUS_DP = 70;
    private static final int POCKET_DP = 8;
    private static final int STICKER_DP = 240;

    private final SparseArray<Stroke> strokes = new SparseArray<>();
    private final Random random = new Random();
    private final float density;
    private Bitmap bitmap;
    private Canvas bitmapCanvas;
    private History history;
    private ActionGroup group;
    private Tool tool = Tool.BRUSH;
    private Shape shape = Shape.CIRCLE;
    /** Picked sticker: the next tap places one copy, then the brush is back. */
    private Sticker sticker;
    private Runnable onStickerPlaced;
    private int color = Color.BLACK;
    private Sounds sounds;
    private boolean dirty;

    public DrawView(Context context) {
        super(context);
        density = getResources().getDisplayMetrics().density;
    }

    public void setTool(Tool tool) {
        this.tool = tool;
        sticker = null;
    }

    public void setSticker(Sticker sticker) {
        this.sticker = sticker;
    }

    public void setOnStickerPlaced(Runnable r) {
        onStickerPlaced = r;
    }

    public boolean hasSticker() {
        return sticker != null;
    }

    public void setShape(Shape shape) {
        this.shape = shape;
    }

    public void setSounds(Sounds sounds) {
        this.sounds = sounds;
    }

    public void setColor(int color) {
        this.color = color;
    }

    public void undo() {
        if (history == null || group != null) return;
        if (history.undo(bitmap, bitmapCanvas)) {
            dirty = true;
            invalidate();
        }
    }

    /** True if changed since the last clear, load or save. */
    public boolean isDirty() {
        return dirty;
    }

    public void markSaved() {
        dirty = false;
    }

    /** Copy of the paint layer, or null before layout. */
    public Bitmap snapshot() {
        return bitmap == null ? null : bitmap.copy(Bitmap.Config.ARGB_8888, false);
    }

    /** Replaces the drawing with a saved paint layer; undo starts from it. */
    public void load(Bitmap saved) {
        if (bitmap == null) return;
        strokes.clear();
        group = null;
        bitmap.eraseColor(Color.WHITE);
        bitmapCanvas.drawBitmap(saved, 0, 0, null);
        history.reset(bitmap);
        dirty = false;
        invalidate();
    }

    /** Colouring page: the animal outline fills the visible canvas; undo stops at it. */
    public void page(Sticker s) {
        clear();
        if (bitmap == null) return;
        float side = Math.min(getWidth(), getHeight()) * 0.9f;
        StickerPlace.draw(bitmapCanvas, s, (getWidth() - side) / 2, (getHeight() - side) / 2, side);
        history.reset(bitmap);
        invalidate();
    }

    public void clear() {
        if (bitmap == null) return;
        strokes.clear();
        group = null;
        bitmap.eraseColor(Color.WHITE);
        history.reset(bitmap);
        dirty = false;
        invalidate();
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
        strokes.clear();
        group = null;
        if (history == null) history = new History(bitmap); else history.reset(bitmap);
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
                if (group == null) group = new ActionGroup();
                down(id, e.getX(index), e.getY(index));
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
            case MotionEvent.ACTION_POINTER_UP:
                finish(strokes.get(id));
                strokes.remove(id);
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                for (int i = 0; i < strokes.size(); i++) finish(strokes.valueAt(i));
                strokes.clear();
                if (group != null && !group.isEmpty()) {
                    history.add(group, bitmap);
                    dirty = true;
                }
                group = null;
                break;
        }
        invalidate();
        return true;
    }

    private void down(int id, float x, float y) {
        if (sticker != null) {
            StickerPlace sp = new StickerPlace(sticker, x, y, STICKER_DP * sticker.scale() * density);
            sp.apply(bitmap, bitmapCanvas);
            group.add(sp);
            if (sounds != null) sounds.pop();
            sticker = null;
            tool = Tool.BRUSH;
            if (onStickerPlaced != null) onStickerPlaced.run();
        } else if (tool == Tool.FILL) {
            Fill f = new Fill((int) x, (int) y, color, Math.round(POCKET_DP * POCKET_DP * density * density));
            if (!f.changes(bitmap)) return;
            f.apply(bitmap, bitmapCanvas);
            group.add(f);
            if (sounds != null) sounds.pop();
        } else if (tool == Tool.SHAPE) {
            Stamp st = new Stamp(shape.path(x, y, STAMP_RADIUS_DP * density),
                    tool.makePaint(color, density));
            st.apply(bitmap, bitmapCanvas);
            group.add(st);
            if (sounds != null) sounds.pop();
        } else if (strokes.size() < MAX_FINGERS) {
            Stroke s = new Stroke(tool, tool.makePaint(color, density), x, y);
            strokes.put(id, s);
            if (tool == Tool.SPRAY) spray(s, x, y);
        }
    }

    private void moveTo(Stroke s, float x, float y) {
        if (sounds != null) {
            sounds.moved(s.tool, (float) Math.hypot(x - s.lastX, y - s.lastY) / density);
        }
        if (s.tool == Tool.SPRAY) {
            spray(s, x, y);
            s.lastX = x;
            s.lastY = y;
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
            float dx = x + (float) (Math.cos(angle) * dist), dy = y + (float) (Math.sin(angle) * dist);
            bitmapCanvas.drawCircle(dx, dy, dot, s.paint);
            s.path.addCircle(dx, dy, dot, android.graphics.Path.Direction.CW);
        }
    }

    private void finish(Stroke s) {
        if (s == null) return;
        if (s.tool != Tool.SPRAY) {
            s.path.lineTo(s.lastX, s.lastY);
            s.apply(bitmap, bitmapCanvas);
        }
        group.add(s);
    }
}
