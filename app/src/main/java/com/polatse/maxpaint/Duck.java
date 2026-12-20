package com.polatse.maxpaint;

import android.graphics.Canvas;
import android.graphics.Path;

public class Duck implements Sticker {
    @Override
    public int label() {
        return R.string.sticker_duck;
    }

    @Override
    public float scale() {
        return 0.7f;
    }

    @Override
    public void draw(Canvas c) {
        Ink.poly(c, 38, 82, 50, 82, 44, 94);
        Ink.poly(c, 54, 82, 66, 82, 60, 94);
        Ink.poly(c, 22, 56, 4, 42, 16, 70);
        Ink.oval(c, 15, 48, 85, 86);
        Ink.oval(c, 30, 56, 62, 76);
        Ink.circle(c, 70, 32, 16);
        Ink.poly(c, 82, 28, 98, 34, 82, 40);
        Ink.dot(c, 74, 28, 2.2f);
    }
}
