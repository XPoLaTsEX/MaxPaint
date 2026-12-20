package com.polatse.maxpaint;

import android.graphics.Canvas;

public class Brother implements Sticker {
    @Override
    public int label() {
        return R.string.sticker_brother;
    }

    @Override
    public float scale() {
        return 0.75f;
    }

    @Override
    public void draw(Canvas c) {
        Ink.rect(c, 22, 44, 33, 70);
        Ink.rect(c, 67, 44, 78, 70);
        Ink.rect(c, 36, 74, 49, 92);
        Ink.rect(c, 51, 74, 64, 92);
        Ink.oval(c, 31, 89, 51, 98);
        Ink.oval(c, 49, 89, 69, 98);
        Ink.rect(c, 33, 42, 67, 78);
        Ink.circle(c, 50, 24, 20);
        Ink.poly(c, 31, 20, 36, 5, 64, 5, 69, 20, 60, 13, 50, 16, 40, 13);
        Ink.face(c, 50, 27, 20);
    }
}
