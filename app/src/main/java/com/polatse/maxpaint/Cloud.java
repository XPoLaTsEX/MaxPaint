package com.polatse.maxpaint;

import android.graphics.Canvas;

public class Cloud implements Sticker {
    @Override
    public int label() {
        return R.string.sticker_cloud;
    }

    @Override
    public int depth() {
        return 1;
    }

    @Override
    public boolean sky() {
        return true;
    }

    @Override
    public float scale() {
        return 0.9f;
    }

    @Override
    public void draw(Canvas c) {
        Ink.blob(c, 26, 60, 16, 46, 48, 22, 68, 52, 18, 82, 64, 12, 50, 66, 16);
    }
}
