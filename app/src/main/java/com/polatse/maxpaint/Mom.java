package com.polatse.maxpaint;

import android.graphics.Canvas;

public class Mom implements Sticker {
    @Override
    public int label() {
        return R.string.sticker_mom;
    }

    @Override
    public float scale() {
        return 1.05f;
    }

    @Override
    public void draw(Canvas c) {
        Ink.oval(c, 34, 6, 66, 44);
        Ink.rect(c, 40, 70, 47, 90);
        Ink.rect(c, 53, 70, 60, 90);
        Ink.oval(c, 35, 88, 49, 97);
        Ink.oval(c, 51, 88, 65, 97);
        Ink.rect(c, 26, 32, 35, 58);
        Ink.rect(c, 65, 32, 74, 58);
        Ink.poly(c, 40, 30, 60, 30, 72, 74, 28, 74);
        Ink.circle(c, 50, 18, 12);
        Ink.face(c, 50, 20, 13);
    }
}
