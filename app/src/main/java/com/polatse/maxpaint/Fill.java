package com.polatse.maxpaint;

import android.graphics.Bitmap;
import android.graphics.Canvas;

/**
 * Scanline flood fill with a small colour tolerance. Afterwards the 1 px ring around the
 * filled area is re-blended. Small pockets of the old colour trapped inside the filled area
 * (gaps between spray dots) are filled too. Each anti-aliased edge pixel keeps its share of the line
 * colour and gets the fill colour instead of the old background, so no light specks stay.
 * Near-black outline pixels (sticker and colouring-page lines) are a hard wall, so filling a
 * dark-coloured part never spills into the outline and on into the next part.
 */
public class Fill implements Action {
    private static final int TOLERANCE = 60;
    private static final int SEARCH = 2;
    private static final int DARK = 50;

    private final int x;
    private final int y;
    private final int color;
    private final int maxPocket;
    /** True when the tapped colour is not near-black: then outline pixels are a hard wall. */
    private boolean walls;

    /** maxPocket: enclosed areas of the old colour up to this many pixels get filled too. */
    public Fill(int x, int y, int color, int maxPocket) {
        this.x = x;
        this.y = y;
        this.color = color | 0xFF000000;
        this.maxPocket = maxPocket;
    }

    /** True if a fill at this point would change something. */
    public boolean changes(Bitmap b) {
        return x >= 0 && y >= 0 && x < b.getWidth() && y < b.getHeight() && b.getPixel(x, y) != color;
    }

    @Override
    public void apply(Bitmap bitmap, Canvas canvas) {
        if (!changes(bitmap)) return;
        int w = bitmap.getWidth(), h = bitmap.getHeight();
        int[] px = new int[w * h];
        bitmap.getPixels(px, 0, w, 0, 0, w, h);
        byte[] mark = new byte[w * h]; // 1 = filled, 2 = edge ring, 3 = checked, not a pocket
        int target = px[y * w + x];
        walls = !dark(target);
        int minX = x, maxX = x, minY = y, maxY = y;
        int[] stack = new int[1024];
        int top = 0;
        stack[top++] = y * w + x;
        while (top > 0) {
            int i = stack[--top];
            if (mark[i] != 0) continue;
            int row = i / w, rowStart = row * w;
            int l = i, r = i;
            while (l > rowStart && mark[l - 1] == 0 && near(px[l - 1], target)) l--;
            while (r < rowStart + w - 1 && mark[r + 1] == 0 && near(px[r + 1], target)) r++;
            minX = Math.min(minX, l - rowStart);
            maxX = Math.max(maxX, r - rowStart);
            minY = Math.min(minY, row);
            maxY = Math.max(maxY, row);
            boolean upPrev = false, downPrev = false;
            for (int j = l; j <= r; j++) {
                px[j] = color;
                mark[j] = 1;
                boolean up = row > 0 && mark[j - w] == 0 && near(px[j - w], target);
                boolean down = row < h - 1 && mark[j + w] == 0 && near(px[j + w], target);
                if ((up && !upPrev) || (down && !downPrev)) {
                    if (top + 2 > stack.length) stack = java.util.Arrays.copyOf(stack, stack.length * 2);
                    if (up && !upPrev) stack[top++] = j - w;
                    if (down && !downPrev) stack[top++] = j + w;
                }
                upPrev = up;
                downPrev = down;
            }
        }
        fillPockets(px, mark, w, target, minX, maxX, minY, maxY);
        blendEdges(px, mark, w, h, target,
                Math.max(0, minX - 1), Math.min(w - 1, maxX + 1),
                Math.max(0, minY - 1), Math.min(h - 1, maxY + 1));
        bitmap.setPixels(px, 0, w, 0, 0, w, h);
    }

    /** Fills small areas of the old colour that lie fully inside the fill's bounding box. */
    private void fillPockets(int[] px, byte[] mark, int w, int target,
                             int x0, int x1, int y0, int y1) {
        int[] stack = new int[256];
        int[] pocket = new int[256];
        for (int yy = y0; yy <= y1; yy++) {
            for (int xx = x0; xx <= x1; xx++) {
                int start = yy * w + xx;
                if (mark[start] != 0 || !near(px[start], target)) continue;
                int top = 0, n = 0;
                boolean ok = true;
                mark[start] = 3;
                stack[top++] = start;
                while (top > 0) {
                    int i = stack[--top];
                    int cx = i % w, cy = i / w;
                    if (cx == x0 || cx == x1 || cy == y0 || cy == y1) ok = false;
                    if (ok && n < maxPocket) {
                        if (n == pocket.length) pocket = java.util.Arrays.copyOf(pocket, n * 2);
                        pocket[n] = i;
                    }
                    n++;
                    if (top + 4 > stack.length) stack = java.util.Arrays.copyOf(stack, stack.length * 2);
                    if (cx > x0) top = push(px, mark, stack, top, i - 1, target);
                    if (cx < x1) top = push(px, mark, stack, top, i + 1, target);
                    if (cy > y0) top = push(px, mark, stack, top, i - w, target);
                    if (cy < y1) top = push(px, mark, stack, top, i + w, target);
                }
                if (!ok || n > maxPocket) continue;
                for (int k = 0; k < n; k++) {
                    px[pocket[k]] = color;
                    mark[pocket[k]] = 1;
                }
            }
        }
    }

    private int push(int[] px, byte[] mark, int[] stack, int top, int i, int target) {
        if (mark[i] != 0 || !near(px[i], target)) return top;
        mark[i] = 3;
        stack[top] = i;
        return top + 1;
    }

    /** Re-blends the unfilled pixels touching the filled area. Never spreads further, so no leaks. */
    private void blendEdges(int[] px, byte[] mark, int w, int h, int target,
                            int x0, int x1, int y0, int y1) {
        for (int yy = y0; yy <= y1; yy++) {
            for (int xx = x0; xx <= x1; xx++) {
                int i = yy * w + xx;
                if (mark[i] == 1 || mark[i] == 2) continue;
                if ((xx > 0 && mark[i - 1] == 1) || (xx < w - 1 && mark[i + 1] == 1)
                        || (yy > 0 && mark[i - w] == 1) || (yy < h - 1 && mark[i + w] == 1)) {
                    mark[i] = 2;
                }
            }
        }
        int n = 0;
        int[] ring = new int[256];
        int[] out = new int[256];
        for (int yy = y0; yy <= y1; yy++) {
            for (int xx = x0; xx <= x1; xx++) {
                int i = yy * w + xx;
                if (mark[i] != 2) continue;
                if (n == ring.length) {
                    ring = java.util.Arrays.copyOf(ring, n * 2);
                    out = java.util.Arrays.copyOf(out, n * 2);
                }
                ring[n] = i;
                out[n++] = reblend(px, mark, w, h, xx, yy, target);
            }
        }
        for (int k = 0; k < n; k++) px[ring[k]] = out[k];
    }

    /** Line colour = the unfilled pixel nearby that differs most from the old background. */
    private int reblend(int[] px, byte[] mark, int w, int h, int xx, int yy, int target) {
        int p = px[yy * w + xx];
        int line = p, best = -1;
        for (int dy = -SEARCH; dy <= SEARCH; dy++) {
            int ny = yy + dy;
            if (ny < 0 || ny >= h) continue;
            for (int dx = -SEARCH; dx <= SEARCH; dx++) {
                int nx = xx + dx;
                if (nx < 0 || nx >= w || mark[ny * w + nx] == 1) continue;
                int c = px[ny * w + nx];
                int d = dist(c, target);
                if (d > best) {
                    best = d;
                    line = c;
                }
            }
        }
        int lr = ch(line, 16) - ch(target, 16), lg = ch(line, 8) - ch(target, 8), lb = ch(line, 0) - ch(target, 0);
        int len = lr * lr + lg * lg + lb * lb;
        if (len == 0) return color;
        int pr = ch(p, 16) - ch(target, 16), pg = ch(p, 8) - ch(target, 8), pb = ch(p, 0) - ch(target, 0);
        float a = (pr * lr + pg * lg + pb * lb) / (float) len;
        if (a >= 1f) return p;
        if (a < 0f) a = 0f;
        int r = Math.round(ch(color, 16) + (ch(line, 16) - ch(color, 16)) * a);
        int g = Math.round(ch(color, 8) + (ch(line, 8) - ch(color, 8)) * a);
        int b = Math.round(ch(color, 0) + (ch(line, 0) - ch(color, 0)) * a);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    private static int ch(int c, int shift) {
        return (c >> shift) & 0xFF;
    }

    private static int dist(int a, int b) {
        return Math.abs(ch(a, 16) - ch(b, 16)) + Math.abs(ch(a, 8) - ch(b, 8)) + Math.abs(ch(a, 0) - ch(b, 0));
    }

    /** Opaque and near-black: an outline pixel. */
    private static boolean dark(int c) {
        return (c >>> 24) >= 200 && ch(c, 16) <= DARK && ch(c, 8) <= DARK && ch(c, 0) <= DARK;
    }

    /** Within tolerance of the tapped colour, and not an outline pixel (unless filling black). */
    private boolean near(int a, int b) {
        if (walls && dark(a)) return false;
        return Math.abs(((a >> 16) & 0xFF) - ((b >> 16) & 0xFF)) <= TOLERANCE
                && Math.abs(((a >> 8) & 0xFF) - ((b >> 8) & 0xFF)) <= TOLERANCE
                && Math.abs((a & 0xFF) - (b & 0xFF)) <= TOLERANCE
                && Math.abs((a >>> 24) - (b >>> 24)) <= TOLERANCE;
    }
}
