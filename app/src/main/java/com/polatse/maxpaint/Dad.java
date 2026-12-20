package com.polatse.maxpaint;

import android.graphics.Canvas;

public class Dad implements Sticker {
    @Override
    public int label() {
        return R.string.sticker_dad;
    }

    @Override
    public float scale() {
        return 1.15f;
    }

    @Override
    public void draw(Canvas c) {
        Ink.rect(c, 26, 30, 36, 60);
        Ink.rect(c, 64, 30, 74, 60);
        Ink.rect(c, 37, 62, 49, 92);
        Ink.rect(c, 51, 62, 63, 92);
        Ink.oval(c, 32, 89, 50, 98);
        Ink.oval(c, 50, 89, 68, 98);
        Ink.rect(c, 34, 28, 66, 66);
        Ink.circle(c, 50, 16, 13);
        Ink.poly(c, 37, 14, 40, 4, 60, 4, 63, 14, 56, 9, 44, 9);
        Ink.face(c, 50, 18, 14);
    }
}
