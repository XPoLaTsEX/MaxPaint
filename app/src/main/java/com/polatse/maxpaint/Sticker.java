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

    /**
     * Depth in the family picture: a sticker goes behind every placed sticker with a higher depth.
     * Clouds 1, mountains 2, house 3, tree 4, people and flowers 5. Animals all share 0.
     */
    default int depth() {
        return 0;
    }

    /** Clouds: always placed up in the sky. */
    default boolean sky() {
        return false;
    }
}
