package com.polatse.maxpaint;

import android.content.Context;
import android.graphics.Color;
import android.view.View;
import android.view.ViewGroup;

/**
 * Row (or column) of equal buttons. When the side is too short for 72dp buttons it wraps
 * into a second line, so the bar gets thicker instead of the buttons getting smaller.
 */
public abstract class ButtonBar extends ViewGroup {
    public static final int THICKNESS_DP = 88;
    private static final int MIN_BUTTON_DP = 72;
    private static final int MARGIN_DP = 4;

    protected final float density;
    private boolean vertical;
    private int lines = 1;

    public ButtonBar(Context context) {
        super(context);
        density = getResources().getDisplayMetrics().density;
        setBackgroundColor(Color.rgb(0xEE, 0xEE, 0xEE));
        int pad = (int) (MARGIN_DP * density);
        setPadding(pad, pad, pad, pad);
    }

    public void setVertical(boolean vertical) {
        this.vertical = vertical;
        requestLayout();
    }

    /** Thickness for a given length: one line, or more when the buttons would be under 72dp. */
    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int length = MeasureSpec.getSize(vertical ? heightSpec : widthSpec);
        int cell = (int) ((MIN_BUTTON_DP + 2 * MARGIN_DP) * density);
        int n = visibleCount();
        int perLine = Math.max(1, (length - getPaddingLeft() - getPaddingRight()) / cell);
        lines = Math.max(1, (n + perLine - 1) / perLine);
        int thick = (int) (THICKNESS_DP * density) * lines;
        int w = vertical ? thick : MeasureSpec.getSize(widthSpec);
        int h = vertical ? MeasureSpec.getSize(heightSpec) : thick;
        setMeasuredDimension(w, h);
        int[] size = new int[2];
        for (int i = 0; i < getChildCount(); i++) {
            View v = getChildAt(i);
            if (v.getVisibility() == GONE) continue;
            cellSize(i, size);
            v.measure(MeasureSpec.makeMeasureSpec(size[0], MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(size[1], MeasureSpec.EXACTLY));
        }
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        int n = visibleCount();
        int perLine = (n + lines - 1) / lines;
        int m = (int) (MARGIN_DP * density);
        float lineSize = (float) ((vertical ? getWidth() : getHeight()) - getPaddingLeft() - getPaddingRight()) / lines;
        float step = (float) ((vertical ? getHeight() : getWidth()) - getPaddingTop() - getPaddingBottom()) / perLine;
        int k = 0;
        for (int i = 0; i < getChildCount(); i++) {
            View v = getChildAt(i);
            if (v.getVisibility() == GONE) continue;
            int line = k / perLine, pos = k % perLine;
            k++;
            int along = getPaddingTop() + Math.round(pos * step) + m;
            int across = getPaddingLeft() + Math.round(line * lineSize) + m;
            int x = vertical ? across : along, y = vertical ? along : across;
            v.layout(x, y, x + v.getMeasuredWidth(), y + v.getMeasuredHeight());
        }
    }

    private void cellSize(int i, int[] out) {
        int n = visibleCount();
        int perLine = (n + lines - 1) / lines;
        int m = (int) (MARGIN_DP * density);
        int across = ((vertical ? getMeasuredWidth() : getMeasuredHeight()) - getPaddingLeft() - getPaddingRight()) / lines - 2 * m;
        int along = ((vertical ? getMeasuredHeight() : getMeasuredWidth()) - getPaddingTop() - getPaddingBottom()) / perLine - 2 * m;
        out[0] = Math.max(0, vertical ? across : along);
        out[1] = Math.max(0, vertical ? along : across);
    }

    private int visibleCount() {
        int n = 0;
        for (int i = 0; i < getChildCount(); i++) if (getChildAt(i).getVisibility() != GONE) n++;
        return n;
    }

    protected void select(View chosen) {
        for (int i = 0; i < getChildCount(); i++) {
            View v = getChildAt(i);
            v.setSelected(v == chosen);
        }
    }
}
