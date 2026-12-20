package com.polatse.maxpaint;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

/** Drawing helpers for Java stickers: every part is white with a thick black outline, ready for the child to colour. */
public final class Ink {
    public static final float OUTLINE = 3f;
    private static final Paint FILL = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint LINE = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint DOT = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final RectF R = new RectF();

    static {
        FILL.setColor(Color.WHITE);
        LINE.setStyle(Paint.Style.STROKE);
        LINE.setStrokeWidth(OUTLINE);
        LINE.setStrokeJoin(Paint.Join.ROUND);
        LINE.setStrokeCap(Paint.Cap.ROUND);
        LINE.setColor(Color.BLACK);
    }

    private Ink() {
    }

    public static void shape(Canvas c, Path p) {
        c.drawPath(p, FILL);
        c.drawPath(p, LINE);
    }

    public static void oval(Canvas c, float l, float t, float r, float b) {
        R.set(l, t, r, b);
        c.drawOval(R, FILL);
        c.drawOval(R, LINE);
    }

    public static void circle(Canvas c, float x, float y, float r) {
        oval(c, x - r, y - r, x + r, y + r);
    }

    public static void rect(Canvas c, float l, float t, float r, float b) {
        rect(c, l, t, r, b, 2);
    }

    /** Rounded box with corner radius rad. */
    public static void rect(Canvas c, float l, float t, float r, float b, float rad) {
        R.set(l, t, r, b);
        c.drawRoundRect(R, rad, rad, FILL);
        c.drawRoundRect(R, rad, rad, LINE);
    }

    /** Outline width for the next shapes; people use a thinner line, then reset to OUTLINE. */
    public static void setOutline(float w) {
        LINE.setStrokeWidth(w);
    }

    /** Closed polygon from x,y pairs. */
    public static void poly(Canvas c, float... xy) {
        Path p = new Path();
        p.moveTo(xy[0], xy[1]);
        for (int i = 2; i < xy.length; i += 2) p.lineTo(xy[i], xy[i + 1]);
        p.close();
        shape(c, p);
    }

    /** Solid black dot (eyes, nostrils). */
    public static void dot(Canvas c, float x, float y, float r) {
        c.drawCircle(x, y, r, DOT);
    }

    /** Union of circles (x, y, r triples) as one outlined shape: tree crown, cloud. */
    public static void blob(Canvas c, float... xyr) {
        Path all = new Path();
        for (int i = 0; i < xyr.length; i += 3) {
            Path p = new Path();
            p.addCircle(xyr[i], xyr[i + 1], xyr[i + 2], Path.Direction.CW);
            all.op(p, Path.Op.UNION);
        }
        shape(c, all);
    }

    /** Round eye: white ball with outline and a black pupil. */
    public static void eye(Canvas c, float x, float y, float r) {
        circle(c, x, y, r);
        dot(c, x + r * 0.2f, y + r * 0.15f, r * 0.42f);
    }

    /** Smile line centred at x,y, w wide. */
    public static void smile(Canvas c, float x, float y, float w) {
        Path m = new Path();
        m.moveTo(x - w / 2, y);
        m.quadTo(x, y + w * 0.45f, x + w / 2, y);
        line(c, m);
    }

    /** Black line only (curly tails, legs). */
    public static void line(Canvas c, Path p) {
        c.drawPath(p, LINE);
    }
}
