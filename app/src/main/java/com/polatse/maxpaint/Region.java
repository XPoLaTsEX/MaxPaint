package com.polatse.maxpaint;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RectF;

/** One closed part of a car page: an alpha mask over its box on the paint layer. Paint outside it is cut away. */
public class Region {
    private static final Paint CUT = new Paint(Paint.FILTER_BITMAP_FLAG);

    static {
        CUT.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));
    }

    /** Box of the region on the paint layer. */
    public final RectF dst;
    private final Bitmap mask;

    public Region(Bitmap mask, RectF dst) {
        this.mask = mask;
        this.dst = dst;
    }

    /** Starts a layer over the region; draw into it, then call end(). */
    public int begin(Canvas c) {
        return c.saveLayer(dst, null);
    }

    /** Keeps only what lies inside the region, and puts it on the canvas. */
    public void end(Canvas c, int layer) {
        c.drawBitmap(mask, null, dst, CUT);
        c.restoreToCount(layer);
    }
}
