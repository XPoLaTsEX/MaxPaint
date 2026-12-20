package com.polatse.maxpaint;

import android.graphics.Paint;
import android.graphics.Path;

public class Stroke {
    public final Tool tool;
    public final Paint paint;
    public final Path path = new Path();
    public float lastX;
    public float lastY;

    public Stroke(Tool tool, Paint paint, float x, float y) {
        this.tool = tool;
        this.paint = paint;
        lastX = x;
        lastY = y;
        path.moveTo(x, y);
        path.lineTo(x + 0.01f, y);
    }

    public void lineTo(float x, float y) {
        path.quadTo(lastX, lastY, (lastX + x) / 2, (lastY + y) / 2);
        lastX = x;
        lastY = y;
    }
}
