package com.polatse.maxpaint;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.View;

public class ColorButton extends View {
    public final int color;
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float density;

    public ColorButton(Context context, int color, int label) {
        super(context);
        this.color = color;
        density = getResources().getDisplayMetrics().density;
        fill.setColor(color);
        ring.setColor(Color.rgb(0x44, 0x44, 0x44));
        ring.setStyle(Paint.Style.STROKE);
        setContentDescription(context.getString(label));
        setClickable(true);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float cx = getWidth() / 2f, cy = getHeight() / 2f;
        float r = Math.min(cx, cy) - 8 * density;
        if (isSelected()) {
            ring.setStrokeWidth(5 * density);
            canvas.drawCircle(cx, cy, r + 4 * density, ring);
            canvas.drawCircle(cx, cy, r - 2 * density, fill);
        } else {
            ring.setStrokeWidth(1.5f * density);
            canvas.drawCircle(cx, cy, r - 6 * density, fill);
            canvas.drawCircle(cx, cy, r - 6 * density, ring);
        }
    }

    @Override
    public void setSelected(boolean selected) {
        super.setSelected(selected);
        invalidate();
    }
}
