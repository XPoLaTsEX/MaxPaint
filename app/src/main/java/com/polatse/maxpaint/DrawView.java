package com.polatse.maxpaint;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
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
    /** Cars mode: the car page; paint stays inside the region where a touch started. */
    private CarPage car;
    /** Cars mode: false lets pens, spray, shapes and stickers go anywhere; bucket and eraser keep to a part. */
    private boolean inside = true;
    private static final float MAX_ZOOM = 4f;
    private final Paint smooth = new Paint(Paint.FILTER_BITMAP_FLAG);
    /** View transform: screen = paint layer * zoom + pan. Only Cars mode zooms. */
    private float zoom = 1f, panX, panY;
    /** Zoom step 1..MAX_ZOOM over the base transform, which fits the car frame into the view. */
    private int level = 1;
    private float baseZoom = 1f, baseX, baseY;
    /** Finger moving the page with the hand tool, or -1. */
    private int handId = -1;
    private float handX, handY;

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

    /** Cars mode page (null in other modes). Takes effect at the next clear or load. */
    public void setCar(CarPage c) {
        car = c;
    }

    public void setStayInside(boolean on) {
        inside = on;
    }

    /** Saved car name and place, or null outside Cars mode. */
    public String carLine() {
        return car != null ? car.encode() : null;
    }

    /** Car colouring page: the car stands on the road, fitted to the view; undo stops at it. */
    public void pageCar(CarPage c) {
        car = c;
        if (getWidth() > 0) c.fit(getWidth(), getHeight());
        clear();
    }

    public void zoomIn() {
        zoomTo(Math.min((int) MAX_ZOOM, level + 1));
    }

    public void zoomOut() {
        zoomTo(Math.max(1, level - 1));
    }

    /** Zooms around the screen centre; back at step 1 the base transform returns. */
    private void zoomTo(int step) {
        if (step == level || strokes.size() > 0) return;
        float cx = (getWidth() / 2f - panX) / zoom, cy = (getHeight() / 2f - panY) / zoom;
        level = step;
        zoom = baseZoom * level;
        panX = getWidth() / 2f - cx * zoom;
        panY = getHeight() / 2f - cy * zoom;
        clampPan();
        invalidate();
    }

    /** Keeps the point at the screen centre inside the car frame (or the view, without a car). */
    private void clampPan() {
        if (level == 1) {
            zoom = baseZoom;
            panX = baseX;
            panY = baseY;
            return;
        }
        RectF f = car != null ? car.frame() : new RectF(0, 0, getWidth(), getHeight());
        float cx = (getWidth() / 2f - panX) / zoom, cy = (getHeight() / 2f - panY) / zoom;
        cx = Math.max(f.left, Math.min(f.right, cx));
        cy = Math.max(f.top, Math.min(f.bottom, cy));
        panX = getWidth() / 2f - cx * zoom;
        panY = getHeight() / 2f - cy * zoom;
    }

    /** Back to step 1. The base shows the page as drawn, unless the car frame doesn't fit (after a rotation). */
    private void resetZoom() {
        level = 1;
        handId = -1;
        baseZoom = 1f;
        baseX = baseY = 0;
        int w = getWidth(), h = getHeight();
        if (car != null && w > 0 && h > 0) {
            RectF f = car.frame();
            if (f.left < 0 || f.top < 0 || f.right > w || f.bottom > h) {
                baseZoom = Math.min(1f, Math.min(w / f.width(), h / f.height()));
                baseX = w / 2f - f.centerX() * baseZoom;
                baseY = h / 2f - f.centerY() * baseZoom;
            }
        }
        clampPan();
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
        resetZoom();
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
        resetZoom();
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
            if (w == oldw && h == oldh) return;
            if (!untouched) {
                resetZoom();
                return;
            }
            if (pageSticker != null) page(pageSticker);
            else if (car != null) pageCar(car);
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
        if (car != null) {
            backdrop = car.backdrop(bitmap.getWidth());
            bitmapCanvas.drawBitmap(backdrop, 0, 0, null);
            car.draw(bitmapCanvas);
            return;
        }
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
        canvas.drawColor(car != null ? CarPage.SKY_TOP : Color.WHITE);
        canvas.save();
        canvas.translate(panX, panY);
        canvas.scale(zoom, zoom);
        if (bitmap != null) canvas.drawBitmap(bitmap, 0, 0, zoom > 1f ? smooth : null);
        for (int i = 0; i < strokes.size(); i++) {
            Stroke s = strokes.valueAt(i);
            if (s.tool == Tool.SPRAY) continue;
            if (s.region == null) {
                canvas.drawPath(s.path, s.paint);
                continue;
            }
            int layer = s.region.begin(canvas);
            canvas.drawPath(s.path, s.paint);
            s.region.end(canvas, layer);
        }
        canvas.restore();
    }

    private float toPageX(float x) {
        return (x - panX) / zoom;
    }

    private float toPageY(float y) {
        return (y - panY) / zoom;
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
                if (sticker == null && tool == Tool.HAND) {
                    if (handId < 0) {
                        handId = id;
                        handX = e.getX(index);
                        handY = e.getY(index);
                    }
                    break;
                }
                down(id, toPageX(e.getX(index)), toPageY(e.getY(index)));
                break;
            case MotionEvent.ACTION_MOVE:
                int hand = handId < 0 ? -1 : e.findPointerIndex(handId);
                if (hand >= 0) {
                    panX += e.getX(hand) - handX;
                    panY += e.getY(hand) - handY;
                    handX = e.getX(hand);
                    handY = e.getY(hand);
                    clampPan();
                }
                for (int p = 0; p < e.getPointerCount(); p++) {
                    Stroke s = strokes.get(e.getPointerId(p));
                    if (s == null) continue;
                    for (int h = 0; h < e.getHistorySize(); h++) {
                        moveTo(s, toPageX(e.getHistoricalX(p, h)), toPageY(e.getHistoricalY(p, h)));
                    }
                    moveTo(s, toPageX(e.getX(p)), toPageY(e.getY(p)));
                }
                break;
            case MotionEvent.ACTION_POINTER_UP:
                if (id == handId) handId = -1;
                finish(strokes.get(id));
                strokes.remove(id);
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                for (int i = 0; i < strokes.size(); i++) finish(strokes.valueAt(i));
                strokes.clear();
                handId = -1;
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
        float d = density / zoom;
        Region region = null;
        if (car != null) {
            region = car.regionAt(x, y);
            boolean keep = inside || tool == Tool.FILL || (tool == Tool.ERASER && sticker == null);
            if (region == null && keep) return;
            if (!keep) region = null;
        }
        if (sticker != null) {
            float side = STICKER_DP * sticker.scale() * d;
            if (sticker.sky() && backdrop != null) {
                y = Math.min(y, skyBottom - side * (StickerPlace.CLOUD_BOTTOM - 0.5f));
            }
            StickerPlace sp = new StickerPlace(sticker, x, y, side, people);
            Action a = region != null ? new Clipped(region, sp) : sp;
            a.apply(bitmap, bitmapCanvas);
            if (region == null) people.add(sp);
            group.add(a);
            if (sounds != null) sounds.pop();
            if (!repeat) {
                sticker = null;
                tool = Tool.BRUSH;
                if (onStickerPlaced != null) onStickerPlaced.run();
            }
        } else if (tool == Tool.FILL && region != null) {
            Paint p = new Paint();
            p.setColor(color | 0xFF000000);
            android.graphics.Path all = new android.graphics.Path();
            all.addRect(region.dst, android.graphics.Path.Direction.CW);
            Action a = new Clipped(region, new Stamp(all, p));
            a.apply(bitmap, bitmapCanvas);
            group.add(a);
            if (sounds != null) sounds.pop();
        } else if (tool == Tool.FILL) {
            if (isBackdrop((int) x, (int) y)) return;
            Fill f = new Fill((int) x, (int) y, color, Math.round(POCKET_DP * POCKET_DP * density * density));
            if (!f.changes(bitmap)) return;
            f.apply(bitmap, bitmapCanvas);
            group.add(f);
            if (sounds != null) sounds.pop();
        } else if (tool == Tool.SHAPE) {
            Action st = new Stamp(shape.path(x, y, STAMP_RADIUS_DP * d), tool.makePaint(color, d));
            if (region != null) st = new Clipped(region, st);
            st.apply(bitmap, bitmapCanvas);
            group.add(st);
            if (sounds != null) sounds.pop();
        } else if (strokes.size() < MAX_FINGERS) {
            Paint p = tool.makePaint(color, d);
            if (tool == Tool.ERASER && backdrop != null && car == null) {
                p.setShader(new BitmapShader(backdrop, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP));
            }
            Stroke s = new Stroke(tool, p, x, y);
            s.region = region;
            strokes.put(id, s);
            if (tool == Tool.SPRAY) spray(s, x, y);
        }
    }

    private void moveTo(Stroke s, float x, float y) {
        if (sounds != null) {
            sounds.moved(s.tool, (float) Math.hypot(x - s.lastX, y - s.lastY) * zoom / density);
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
        float dot = radius * 0.044f;
        int layer = 0;
        if (s.region != null) {
            layer = bitmapCanvas.saveLayer(x - radius - dot, y - radius - dot, x + radius + dot, y + radius + dot, null);
        }
        for (int i = 0; i < SPRAY_DOTS; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double dist = Math.sqrt(random.nextDouble()) * radius;
            float dx = x + (float) (Math.cos(angle) * dist), dy = y + (float) (Math.sin(angle) * dist);
            bitmapCanvas.drawCircle(dx, dy, dot, s.paint);
            s.path.addCircle(dx, dy, dot, android.graphics.Path.Direction.CW);
        }
        if (s.region != null) s.region.end(bitmapCanvas, layer);
    }

    private void finish(Stroke s) {
        if (s == null) return;
        Action a = s.region != null ? new Clipped(s.region, s) : s;
        if (s.tool != Tool.SPRAY) {
            s.path.lineTo(s.lastX, s.lastY);
            a.apply(bitmap, bitmapCanvas);
        }
        group.add(a);
    }
}
