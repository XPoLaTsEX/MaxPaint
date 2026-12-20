package com.polatse.maxpaint;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;

public class Stamp implements Action {
    private final Path path;
    private final Paint paint;

    public Stamp(Path path, Paint paint) {
        this.path = path;
        this.paint = paint;
    }

    @Override
    public void apply(Bitmap bitmap, Canvas canvas) {
        canvas.drawPath(path, paint);
    }
}
