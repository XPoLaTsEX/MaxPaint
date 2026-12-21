package com.polatse.maxpaint;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * A car colouring page from assets/cars (black lines, white inside, transparent outside).
 * The white parts split into regions walled by the lines; a touch paints only its own region.
 * The assets folder is git-ignored: without it the mode is hidden.
 */
public class CarPage {
    static final String DIR = "cars";
    /** Region maps from tools/make_cars.py, same names: id = red * 256 + green. */
    private static final String MAPS = "carmaps";
    static final int SKY_TOP = 0xFF64B5F6;
    private static final int SKY_LOW = 0xFFD6EEFF;
    private static final int VERGE = 0xFF8CCE64;
    private static final int ROAD = 0xFF7A7F86;
    private static final int ROAD_LOW = 0xFF5F646B;
    private static final int LANE = 0xFFFFFFFF;
    /** A touch on a line still finds the region within this many art pixels. */
    private static final int REACH = 8;

    public final String name;
    private final Bitmap art;
    private final int w, h;
    /** Region number per art pixel; 0 = line or outside. */
    private final int[] labels;
    /** Box per region: minX, minY, maxX, maxY. */
    private int[] boxes = new int[64];
    private final Map<Integer, Region> regions = new HashMap<>();
    private final RectF dst = new RectF();

    private CarPage(String name, Bitmap art, Bitmap map) {
        this.name = name;
        this.art = art;
        w = art.getWidth();
        h = art.getHeight();
        labels = new int[w * h];
        if (map != null && map.getWidth() == w && map.getHeight() == h) {
            map.getPixels(labels, 0, w, 0, 0, w, h);
            read();
        } else {
            art.getPixels(labels, 0, w, 0, 0, w, h);
            label();
        }
    }

    /** Page file names, sorted; empty when the folder is missing. */
    public static String[] names(Context c) {
        try {
            String[] n = c.getAssets().list(DIR);
            if (n == null) return new String[0];
            Arrays.sort(n);
            return n;
        } catch (IOException e) {
            return new String[0];
        }
    }

    /** Small picture for the picker, or null. */
    public static Bitmap thumb(Context c, String name) {
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inSampleSize = 4;
        return decode(c, name, o);
    }

    public static CarPage load(Context c, String name) {
        Bitmap b = decode(c, name, null);
        return b == null ? null : new CarPage(name, b, decode(c, MAPS, name, null));
    }

    /** Page and place from encode(), or null. */
    public static CarPage decode(Context c, String line) {
        if (line == null) return null;
        try {
            String[] f = line.trim().split(" ");
            CarPage p = load(c, f[0]);
            if (p != null) p.place(new RectF(Float.parseFloat(f[1]), Float.parseFloat(f[2]),
                    Float.parseFloat(f[3]), Float.parseFloat(f[4])));
            return p;
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static Bitmap decode(Context c, String name, BitmapFactory.Options o) {
        return decode(c, DIR, name, o);
    }

    private static Bitmap decode(Context c, String dir, String name, BitmapFactory.Options o) {
        try (InputStream in = c.getAssets().open(dir + "/" + name)) {
            return BitmapFactory.decodeStream(in, null, o);
        } catch (IOException | OutOfMemoryError e) {
            return null;
        }
    }

    public String encode() {
        return String.format(Locale.US, "%s %.1f %.1f %.1f %.1f", name, dst.left, dst.top, dst.right, dst.bottom);
    }

    /** Centres the car in a view of this size, standing on the road. */
    public void fit(int viewW, int viewH) {
        float s = Math.min(viewW * 0.86f / w, viewH * 0.7f / h);
        float cw = w * s, ch = h * s;
        float left = (viewW - cw) / 2, top = viewH * 0.56f - ch / 2;
        place(new RectF(left, top, left + cw, top + ch));
    }

    /** The car with some sky and road around it: what the view always shows at 1x. */
    public RectF frame() {
        RectF f = new RectF(dst);
        f.inset(-dst.width() * 0.07f, -dst.height() * 0.15f);
        return f;
    }

    private void place(RectF r) {
        dst.set(r);
        regions.clear();
    }

    public void draw(Canvas c) {
        c.drawBitmap(art, null, dst, new Paint(Paint.FILTER_BITMAP_FLAG));
    }

    /** Sky, a green verge and a road under the car. */
    public Bitmap backdrop(int side) {
        Bitmap b = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        float road = dst.bottom - dst.height() * 0.2f, verge = dst.height() * 0.05f;
        p.setShader(new LinearGradient(0, 0, 0, road, SKY_TOP, SKY_LOW, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, side, road, p);
        p.setShader(null);
        p.setColor(VERGE);
        c.drawRect(0, road - verge, side, road, p);
        p.setShader(new LinearGradient(0, road, 0, side, ROAD, ROAD_LOW, Shader.TileMode.CLAMP));
        c.drawRect(0, road, side, side, p);
        p.setShader(null);
        p.setColor(LANE);
        float y = dst.bottom + dst.height() * 0.08f, dash = dst.width() * 0.12f, t = dst.height() * 0.025f;
        for (float x = -dash / 2; x < side; x += dash * 2) c.drawRect(x, y, x + dash, y + t, p);
        return b;
    }

    /** Region under a point of the paint layer, or null on the sky, road or a line. */
    public Region regionAt(float x, float y) {
        if (dst.isEmpty()) return null;
        int ax = (int) ((x - dst.left) * w / dst.width()), ay = (int) ((y - dst.top) * h / dst.height());
        int id = 0;
        for (int r = 0; r <= REACH && id == 0; r++) {
            for (int dy = -r; dy <= r && id == 0; dy++) {
                for (int dx = -r; dx <= r; dx++) {
                    int px = ax + dx, py = ay + dy;
                    if (px < 0 || py < 0 || px >= w || py >= h) continue;
                    if (labels[py * w + px] != 0) {
                        id = labels[py * w + px];
                        break;
                    }
                }
            }
        }
        if (id == 0) return null;
        Region cached = regions.get(id);
        if (cached != null) return cached;
        Region made = make(id);
        regions.put(id, made);
        return made;
    }

    private Region make(int id) {
        int x0 = boxes[id * 4], y0 = boxes[id * 4 + 1], x1 = boxes[id * 4 + 2], y1 = boxes[id * 4 + 3];
        // One clear pixel around the region, so the box edge never falls on paint that must stay.
        int bw = x1 - x0 + 3, bh = y1 - y0 + 3;
        int[] px = new int[bw * bh];
        for (int y = 1; y < bh - 1; y++) {
            int row = (y0 + y - 1) * w + x0 - 1;
            for (int x = 1; x < bw - 1; x++) if (labels[row + x] == id) px[y * bw + x] = 0xFF000000;
        }
        // A full ARGB image, not extractAlpha(): software canvases draw an alpha-only bitmap as a coverage
        // mask, so DST_IN would leave everything outside the region untouched when a stroke is saved.
        Bitmap mask = Bitmap.createBitmap(px, bw, bh, Bitmap.Config.ARGB_8888);
        float sx = dst.width() / w, sy = dst.height() / h;
        RectF box = new RectF(dst.left + (x0 - 1) * sx, dst.top + (y0 - 1) * sy,
                dst.left + (x1 + 2) * sx, dst.top + (y1 + 2) * sy);
        // Whole pixels: a box edge between pixels left half-cut paint there, seen as thin straight lines.
        android.graphics.Rect whole = new android.graphics.Rect();
        box.roundOut(whole);
        return new Region(mask, new RectF(whole));
    }

    /** Turns map colours into region numbers and finds each region's box. */
    private void read() {
        int n = 0;
        for (int i = 0; i < labels.length; i++) {
            int c = labels[i];
            labels[i] = ((c >> 8) & 0xFF00) | ((c >> 8) & 0xFF);
            n = Math.max(n, labels[i]);
        }
        boxes = new int[n * 4 + 4];
        for (int id = 1; id <= n; id++) {
            boxes[id * 4] = w;
            boxes[id * 4 + 1] = h;
            boxes[id * 4 + 2] = -1;
            boxes[id * 4 + 3] = -1;
        }
        for (int i = 0; i < labels.length; i++) {
            int id = labels[i];
            if (id == 0) continue;
            int x = i % w, y = i / w, b = id * 4;
            if (x < boxes[b]) boxes[b] = x;
            if (y < boxes[b + 1]) boxes[b + 1] = y;
            if (x > boxes[b + 2]) boxes[b + 2] = x;
            if (y > boxes[b + 3]) boxes[b + 3] = y;
        }
    }

    /** Fallback without a map: turns the pixels into region numbers: opaque light pixels are inside, the rest is wall. */
    private void label() {
        for (int i = 0; i < labels.length; i++) {
            int c = labels[i];
            int lum = (((c >> 16) & 0xFF) * 3 + ((c >> 8) & 0xFF) * 6 + (c & 0xFF)) / 10;
            labels[i] = (c >>> 24) >= 128 && lum >= 128 ? -1 : 0;
        }
        int next = 1;
        int[] stack = new int[1024];
        for (int start = 0; start < labels.length; start++) {
            if (labels[start] != -1) continue;
            int id = next++;
            if (id * 4 + 4 > boxes.length) boxes = Arrays.copyOf(boxes, boxes.length * 2);
            int minX = w, minY = h, maxX = -1, maxY = -1;
            int top = 0;
            stack[top++] = start;
            labels[start] = id;
            while (top > 0) {
                int i = stack[--top];
                int x = i % w, y = i / w;
                if (x < minX) minX = x;
                if (x > maxX) maxX = x;
                if (y < minY) minY = y;
                if (y > maxY) maxY = y;
                if (top + 4 > stack.length) stack = Arrays.copyOf(stack, stack.length * 2);
                if (x > 0 && labels[i - 1] == -1) { labels[i - 1] = id; stack[top++] = i - 1; }
                if (x < w - 1 && labels[i + 1] == -1) { labels[i + 1] = id; stack[top++] = i + 1; }
                if (y > 0 && labels[i - w] == -1) { labels[i - w] = id; stack[top++] = i - w; }
                if (y < h - 1 && labels[i + w] == -1) { labels[i + w] = id; stack[top++] = i + w; }
            }
            boxes[id * 4] = minX;
            boxes[id * 4 + 1] = minY;
            boxes[id * 4 + 2] = maxX;
            boxes[id * 4 + 3] = maxY;
        }
    }
}
