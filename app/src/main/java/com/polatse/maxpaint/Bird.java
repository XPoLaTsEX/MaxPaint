package com.polatse.maxpaint;

import android.graphics.Canvas;
import android.graphics.Path;

public class Bird implements Sticker {
    @Override
    public int label() {
        return R.string.sticker_bird;
    }

    @Override
    public float scale() {
        return 0.55f;
    }

    @Override
    public void draw(Canvas c) {
        Ink.rect(c, 43, 74, 47, 92);
        Ink.rect(c, 53, 74, 57, 92);
        Ink.poly(c, 8, 40, 8, 64, 30, 56);
        Ink.oval(c, 20, 36, 76, 80);
        Ink.oval(c, 30, 48, 58, 68);
        Ink.circle(c, 70, 36, 15);
        Ink.poly(c, 83, 32, 98, 38, 83, 44);
        Ink.dot(c, 73, 32, 2.2f);
    }
}
