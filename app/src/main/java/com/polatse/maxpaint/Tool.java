package com.polatse.maxpaint;

import android.graphics.Color;
import android.graphics.Paint;

public enum Tool {
    PENCIL(R.drawable.ic_pencil, R.string.tool_pencil, 5, 255),
    BRUSH(R.drawable.ic_brush, R.string.tool_brush, 22, 255),
    MARKER(R.drawable.ic_marker, R.string.tool_marker, 40, 130),
    SPRAY(R.drawable.ic_spray, R.string.tool_spray, 34, 255),
    ERASER(R.drawable.ic_eraser, R.string.tool_eraser, 56, 255),
    FILL(R.drawable.ic_fill, R.string.tool_fill, 0, 255),
    SHAPE(R.drawable.ic_circle, R.string.shape_circle, 10, 255),
    /** Cars mode: drag the zoomed page. Draws nothing. */
    HAND(R.drawable.ic_hand, R.string.tool_hand, 0, 255);

    public final int icon;
    public final int label;
    public final int sizeDp;
    private final int alpha;

    Tool(int icon, int label, int sizeDp, int alpha) {
        this.icon = icon;
        this.label = label;
        this.sizeDp = sizeDp;
        this.alpha = alpha;
    }

    public Paint makePaint(int color, float density) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(this == ERASER ? Color.WHITE : color);
        p.setAlpha(alpha);
        p.setStyle(this == SPRAY ? Paint.Style.FILL : Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
        p.setStrokeWidth(sizeDp * density);
        return p;
    }
}
