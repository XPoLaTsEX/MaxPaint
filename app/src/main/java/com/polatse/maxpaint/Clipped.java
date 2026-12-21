package com.polatse.maxpaint;

import android.graphics.Bitmap;
import android.graphics.Canvas;

/** An action that only paints inside one car region (Cars mode). */
public class Clipped implements Action {
    private final Region region;
    private final Action inner;

    public Clipped(Region region, Action inner) {
        this.region = region;
        this.inner = inner;
    }

    @Override
    public void apply(Bitmap bitmap, Canvas canvas) {
        int layer = region.begin(canvas);
        inner.apply(bitmap, canvas);
        region.end(canvas, layer);
    }
}
