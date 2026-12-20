package com.polatse.maxpaint;

import android.graphics.Bitmap;
import android.graphics.Canvas;

/** A sticker placed on the paint layer, centred on the touch point. Replayable for undo. */
public class StickerPlace implements Action {
    private final Sticker sticker;
    private final float cx, cy, side;

    public StickerPlace(Sticker sticker, float cx, float cy, float side) {
        this.sticker = sticker;
        this.cx = cx;
        this.cy = cy;
        this.side = side;
    }

    @Override
    public void apply(Bitmap bitmap, Canvas canvas) {
        draw(canvas, sticker, cx - side / 2, cy - side / 2, side);
    }

    /** Draws a sticker into the square at (left, top) with the given side. */
    public static void draw(Canvas c, Sticker s, float left, float top, float side) {
        c.save();
        c.translate(left, top);
        c.scale(side / 100f, side / 100f);
        s.draw(c);
        c.restore();
    }
}
