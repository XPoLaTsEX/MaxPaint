package com.polatse.maxpaint;

import android.graphics.Canvas;

public class Sister implements Sticker {
    @Override
    public int label() {
        return R.string.sticker_sister;
    }

    @Override
    public float scale() {
        return 0.7f;
    }

    @Override
    public void draw(Canvas c) {
        Ink.circle(c, 26, 22, 9);
        Ink.circle(c, 74, 22, 9);
        Ink.rect(c, 40, 76, 47, 90);
        Ink.rect(c, 53, 76, 60, 90);
        Ink.oval(c, 34, 88, 50, 98);
        Ink.oval(c, 50, 88, 66, 98);
        Ink.rect(c, 22, 46, 32, 68);
        Ink.rect(c, 68, 46, 78, 68);
        Ink.poly(c, 40, 42, 60, 42, 74, 80, 26, 80);
        Ink.circle(c, 50, 24, 20);
        Ink.poly(c, 31, 20, 36, 6, 64, 6, 69, 20, 50, 12);
        Ink.face(c, 50, 28, 20);
    }
}
