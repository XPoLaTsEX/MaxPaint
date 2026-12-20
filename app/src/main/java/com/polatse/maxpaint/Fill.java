package com.polatse.maxpaint;

import android.graphics.Bitmap;
import android.graphics.Canvas;

/** Scanline flood fill with a small colour tolerance so anti-aliased edges get covered. */
public class Fill implements Action {
    private static final int TOLERANCE = 60;

    private final int x;
    private final int y;
    private final int color;

    public Fill(int x, int y, int color) {
        this.x = x;
        this.y = y;
        this.color = color | 0xFF000000;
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
        boolean[] done = new boolean[w * h];
        int target = px[y * w + x];
        int[] stack = new int[1024];
        int top = 0;
        stack[top++] = y * w + x;
        while (top > 0) {
            int i = stack[--top];
            if (done[i]) continue;
            int row = i / w, rowStart = row * w;
            int l = i, r = i;
            while (l > rowStart && !done[l - 1] && near(px[l - 1], target)) l--;
            while (r < rowStart + w - 1 && !done[r + 1] && near(px[r + 1], target)) r++;
            boolean upPrev = false, downPrev = false;
            for (int j = l; j <= r; j++) {
                px[j] = color;
                done[j] = true;
                boolean up = row > 0 && !done[j - w] && near(px[j - w], target);
                boolean down = row < h - 1 && !done[j + w] && near(px[j + w], target);
                if ((up && !upPrev) || (down && !downPrev)) {
                    if (top + 2 > stack.length) stack = java.util.Arrays.copyOf(stack, stack.length * 2);
                    if (up && !upPrev) stack[top++] = j - w;
                    if (down && !downPrev) stack[top++] = j + w;
                }
                upPrev = up;
                downPrev = down;
            }
        }
        bitmap.setPixels(px, 0, w, 0, 0, w, h);
    }

    private static boolean near(int a, int b) {
        return Math.abs(((a >> 16) & 0xFF) - ((b >> 16) & 0xFF)) <= TOLERANCE
                && Math.abs(((a >> 8) & 0xFF) - ((b >> 8) & 0xFF)) <= TOLERANCE
                && Math.abs((a & 0xFF) - (b & 0xFF)) <= TOLERANCE
                && Math.abs((a >>> 24) - (b >>> 24)) <= TOLERANCE;
    }
}
