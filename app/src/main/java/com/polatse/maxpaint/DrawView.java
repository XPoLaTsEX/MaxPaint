package com.polatse.maxpaint;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.util.SparseArray;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class DrawView extends View {
    private static final int MAX_FINGERS = 5;
    private static final int SPRAY_DOTS = 12;
    private static final int STAMP_RADIUS_DP = 70;
    private static final int POCKET_DP = 8;
    private static final int STICKER_DP = 240;
    private static final int SKY_TOP = 0xFF78C3F5;
    private static final int SKY_LOW = 0xFFCDECFF;
    private static final int HILL = 0xFFAADE82;
    private static final int GRASS_TOP = 0xFF8CCE64;
    private static final int GRASS_LOW = 0xFF6EB450;
    private static final int SUN = 0xFFFFD63C;
    private static final int RAYS = 0xFFFFC828;
    /** Horizon as a fraction of the view height. */
    private static final float HORIZON = 0.62f;
    /** Hill tops above the horizon, as a fraction of the view height. */
    private static final float HILLS = 0.12f;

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
    /** Held sticker button: every tap places another copy until a tool is chosen. */
    private boolean repeat;
    private Runnable onStickerPlaced;
    private int color = Color.BLACK;
    private Sounds sounds;
    private boolean dirty;
    /** Family mode: the page starts as sky + grass; the eraser paints it back. */
    private boolean scene;
    private Bitmap backdrop;
    /** Lowest y a cloud may reach: the top of the hills on the current backdrop. */
    private float skyBottom;
    /** Untouched new page: on rotation it is redrawn for the new shape (sky/grass, colouring outline). */
    private boolean untouched;
    private Sticker pageSticker;
    /** Stickers on this page, in placing order; a later one goes behind nearer ones (Sticker.depth). */
    private final List<StickerPlace> people = new ArrayList<>();

    public DrawView(Context context) {
        super(context);
        density = getResources().getDisplayMetrics().density;
    }

    public void setTool(Tool tool) {
        this.tool = tool;
        sticker = null;
    }

    /** Sky + grass start page (Family mode). Takes effect at the next clear or load. */
    public void setScene(boolean on) {
        scene = on;
    }

    public void setSticker(Sticker sticker, boolean repeat) {
        this.sticker = sticker;
        this.repeat = sticker != null && repeat;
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
        Action undone = history.undo(bitmap, bitmapCanvas);
        if (undone != null) {
            if (undone instanceof ActionGroup) people.removeAll(((ActionGroup) undone).parts());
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
        if (bitmap == null) return null;
        try {
            return bitmap.copy(Bitmap.Config.ARGB_8888, true);
        } catch (OutOfMemoryError e) {
            trimMemory();
            try {
                return bitmap.copy(Bitmap.Config.ARGB_8888, true);
            } catch (OutOfMemoryError again) {
                return null;
            }
        }
    }

    /** Low memory: drop undo checkpoints (undo still works, by replaying from the base). */
    public void trimMemory() {
        if (history != null) history.trim();
    }

    /** The sky/grass page under the drawing, or null on a white page. Never changed after creation. */
    public Bitmap backdrop() {
        return backdrop;
    }

    /** Stickers on the page, for saving. */
    public List<StickerPlace> people() {
        return new ArrayList<>(people);
    }

    /** Replaces the drawing with a saved paint layer and its people; undo starts from it. */
    public void load(Bitmap saved, List<StickerPlace> savedPeople) {
        if (bitmap == null) return;
        strokes.clear();
        group = null;
        blank();
        people.clear();
        people.addAll(savedPeople);
        bitmapCanvas.drawBitmap(saved, 0, 0, null);
        history.reset(bitmap);
        dirty = false;
        untouched = false;
        invalidate();
    }

    /** Colouring page: the animal outline fills the visible canvas; undo stops at it. */
    public void page(Sticker s) {
        clear();
        if (bitmap == null) return;
        float side = Math.min(getWidth(), getHeight()) * 0.9f;
        StickerPlace.draw(bitmapCanvas, s, (getWidth() - side) / 2, (getHeight() - side) / 2, side);
        history.reset(bitmap);
        pageSticker = s;
        invalidate();
    }

    public void clear() {
        if (bitmap == null) return;
        strokes.clear();
        group = null;
        blank();
        people.clear();
        history.reset(bitmap);
        dirty = false;
        untouched = true;
        pageSticker = null;
        invalidate();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        int side = Math.max(getResources().getDisplayMetrics().widthPixels,
                getResources().getDisplayMetrics().heightPixels);
        side = Math.max(side, Math.max(w, h));
        if (side <= 0) return;
        if (bitmap != null && bitmap.getWidth() >= side) {
            if (!untouched || (w == oldw && h == oldh)) return;
            if (pageSticker != null) page(pageSticker);
            else if (scene) clear();
            return;
        }
        Bitmap fresh = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(fresh);
        c.drawColor(Color.WHITE);
        if (scene) {
            backdrop = makeBackdrop(side, w, h);
            skyBottom = (h > 0 ? h : side) * (HORIZON - HILLS);
            c.drawBitmap(backdrop, 0, 0, null);
        }
        if (bitmap != null) {
            c.drawBitmap(bitmap, 0, 0, null);
            bitmap.recycle();
        }
        bitmap = fresh;
        bitmapCanvas = c;
        strokes.clear();
        group = null;
        if (history == null) history = new History(bitmap); else history.reset(bitmap);
        untouched = true;
    }

    /** Empty page: white, or sky + grass in scene mode. */
    private void blank() {
        if (!scene) {
            bitmap.eraseColor(Color.WHITE);
            backdrop = null;
            return;
        }
        backdrop = makeBackdrop(bitmap.getWidth(), getWidth(), getHeight());
        skyBottom = (getHeight() > 0 ? getHeight() : bitmap.getWidth()) * (HORIZON - HILLS);
        bitmapCanvas.drawBitmap(backdrop, 0, 0, null);
    }

    /** Sky, hills, grass and a fixed sun (top left, clear of the parent lock corner). */
    private static Bitmap makeBackdrop(int side, int viewW, int viewH) {
        if (viewW <= 0) viewW = side;
        if (viewH <= 0) viewH = side;
        float hz = viewH * HORIZON;
        Bitmap b = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new LinearGradient(0, 0, 0, hz, SKY_TOP, SKY_LOW, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, side, hz, p);
        p.setShader(null);
        p.setColor(HILL);
        c.drawOval(-viewW * 0.3f, hz - viewH * HILLS, viewW * 0.6f, hz + viewH * 0.2f, p);
        c.drawOval(viewW * 0.35f, hz - viewH * 0.09f, viewW * 1.3f, hz + viewH * 0.2f, p);
        p.setShader(new LinearGradient(0, hz, 0, viewH, GRASS_TOP, GRASS_LOW, Shader.TileMode.CLAMP));
        c.drawRect(0, hz, side, side, p);
        p.setShader(null);
        float sx = viewW * 0.16f, sy = viewH * 0.13f, sr = Math.min(viewW, viewH) * 0.075f;
        p.setColor(RAYS);
        p.setStrokeWidth(sr * 0.16f);
        p.setStrokeCap(Paint.Cap.ROUND);
        for (int i = 0; i < 12; i++) {
            double a = i * Math.PI / 6;
            float cos = (float) Math.cos(a), sin = (float) Math.sin(a);
            c.drawLine(sx + cos * sr * 1.25f, sy + sin * sr * 1.25f, sx + cos * sr * 1.7f, sy + sin * sr * 1.7f, p);
        }
        p.setColor(SUN);
        c.drawCircle(sx, sy, sr, p);
        return b;
    }

    /** True on a pixel that still shows the sky/grass page: the bucket leaves those alone. */
    private boolean isBackdrop(int x, int y) {
        if (backdrop == null || x < 0 || y < 0 || x >= bitmap.getWidth() || y >= bitmap.getHeight()) return false;
        return bitmap.getPixel(x, y) == backdrop.getPixel(x, y);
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
                    untouched = false;
                }
                group = null;
                break;
        }
        invalidate();
        return true;
    }

    private void down(int id, float x, float y) {
        if (sticker != null) {
            float side = STICKER_DP * sticker.scale() * density;
            if (sticker.sky() && backdrop != null) {
                y = Math.min(y, skyBottom - side * (StickerPlace.CLOUD_BOTTOM - 0.5f));
            }
            StickerPlace sp = new StickerPlace(sticker, x, y, side, people);
            sp.apply(bitmap, bitmapCanvas);
            people.add(sp);
            group.add(sp);
            if (sounds != null) sounds.pop();
            if (!repeat) {
                sticker = null;
                tool = Tool.BRUSH;
                if (onStickerPlaced != null) onStickerPlaced.run();
            }
        } else if (tool == Tool.FILL) {
            if (isBackdrop((int) x, (int) y)) return;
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
            Paint p = tool.makePaint(color, density);
            if (tool == Tool.ERASER && backdrop != null) {
                p.setShader(new BitmapShader(backdrop, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP));
            }
            Stroke s = new Stroke(tool, p, x, y);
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
