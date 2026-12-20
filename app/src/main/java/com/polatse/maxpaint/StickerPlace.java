package com.polatse.maxpaint;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RectF;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * A sticker placed on the paint layer, centred on the touch point. Replayable for undo.
 * It is cut out wherever an earlier, nearer sticker stands (see Sticker.depth), so it goes behind it.
 */
public class StickerPlace implements Action {
    private static final Paint CUT = new Paint();

    static {
        CUT.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_OUT));
    }

    private final Sticker sticker;
    private final float cx, cy, side;
    private final List<StickerPlace> behind;

    public StickerPlace(Sticker sticker, float cx, float cy, float side, List<StickerPlace> placed) {
        this.sticker = sticker;
        this.cx = cx;
        this.cy = cy;
        this.side = side;
        List<StickerPlace> nearer = new ArrayList<>();
        for (StickerPlace p : placed) if (p.sticker.depth() > sticker.depth()) nearer.add(p);
        behind = nearer.isEmpty() ? null : nearer;
    }

    /** Lowest part of the drawing in the 100 box: a cloud ends at 82. */
    public static final float CLOUD_BOTTOM = 0.82f;

    @Override
    public void apply(Bitmap bitmap, Canvas canvas) {
        if (behind == null) {
            drawSelf(canvas);
            return;
        }
        RectF box = new RectF(cx - side / 2, cy - side / 2, cx + side / 2, cy + side / 2);
        int layer = canvas.saveLayer(box, null);
        drawSelf(canvas);
        for (StickerPlace p : behind) {
            int cut = canvas.saveLayer(box, CUT);
            p.drawSelf(canvas);
            canvas.restoreToCount(cut);
        }
        canvas.restoreToCount(layer);
    }

    private void drawSelf(Canvas canvas) {
        draw(canvas, sticker, cx - side / 2, cy - side / 2, side);
    }

    /** One line for the saved drawing: family index, centre, side. Null for an animal. */
    public String encode() {
        int i = indexOf(sticker);
        if (i < 0) return null;
        return String.format(Locale.US, "%d %.1f %.1f %.1f", i, cx, cy, side);
    }

    /** Reads a line from encode(), or null when it is not a family sticker. */
    public static StickerPlace decode(String line) {
        try {
            String[] f = line.trim().split(" ");
            Sticker s = Family.ALL[Integer.parseInt(f[0])];
            return new StickerPlace(s, Float.parseFloat(f[1]), Float.parseFloat(f[2]),
                    Float.parseFloat(f[3]), new ArrayList<>());
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static int indexOf(Sticker s) {
        for (int i = 0; i < Family.ALL.length; i++) if (Family.ALL[i] == s) return i;
        return -1;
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
