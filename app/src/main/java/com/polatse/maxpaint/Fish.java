package com.polatse.maxpaint;

import android.graphics.Canvas;
import android.graphics.Path;

public class Fish implements Sticker {
    @Override
    public int label() {
        return R.string.sticker_fish;
    }

    @Override
    public float scale() {
        return 0.7f;
    }

    @Override
    public void draw(Canvas c) {
        Ink.poly(c, 4, 26, 4, 74, 30, 50);
        Ink.poly(c, 44, 30, 56, 12, 66, 30);
        Ink.oval(c, 20, 26, 94, 74);
        Ink.oval(c, 44, 50, 60, 64);
        Ink.circle(c, 76, 44, 6);
        Ink.dot(c, 77, 44, 3f);
    }
}
