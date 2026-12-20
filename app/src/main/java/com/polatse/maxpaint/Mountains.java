package com.polatse.maxpaint;

import android.graphics.Canvas;

public class Mountains implements Sticker {
    @Override
    public int label() {
        return R.string.sticker_mountains;
    }

    @Override
    public int depth() {
        return 2;
    }

    @Override
    public float scale() {
        return 2.2f;
    }

    @Override
    public void draw(Canvas c) {
        Ink.poly(c, 28, 92, 64, 14, 98, 92);
        Ink.poly(c, 64, 14, 54, 36, 59, 32, 64, 38, 69, 32, 74, 36);
        Ink.poly(c, 2, 92, 30, 36, 60, 92);
        Ink.poly(c, 30, 36, 22, 52, 27, 48, 31, 53, 35, 48, 38, 52);
    }
}
