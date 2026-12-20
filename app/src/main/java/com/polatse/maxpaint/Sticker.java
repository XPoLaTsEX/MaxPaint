package com.polatse.maxpaint;

import android.graphics.Canvas;

/**
 * A picture placed on the paint layer. Drawn in Java now; an image-backed version can replace
 * it later. draw() paints into a 100x100 box (origin top-left) with thick black outlines.
 */
public interface Sticker {
    /** Spoken name (content description). */
    int label();

    /** Size relative to a medium sticker: a horse is bigger than a bird. */
    float scale();

    void draw(Canvas c);
}
