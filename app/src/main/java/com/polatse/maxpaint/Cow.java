package com.polatse.maxpaint;

import android.graphics.Canvas;
import android.graphics.Path;

public class Cow implements Sticker {
    @Override
    public int label() {
        return R.string.sticker_cow;
    }

    @Override
    public float scale() {
        return 1.25f;
    }

    @Override
    public void draw(Canvas c) {
        Ink.poly(c, 16, 38, 19, 40, 13, 66, 10, 66);
        Ink.oval(c, 5, 62, 15, 74);
        for (float x : new float[]{22, 32, 64, 74}) {
            Ink.rect(c, x, 56, x + 8, 90);
            Ink.rect(c, x, 88, x + 8, 94);
        }
        Ink.oval(c, 14, 32, 84, 66);
        Ink.oval(c, 30, 38, 46, 52);
        Ink.oval(c, 56, 46, 70, 60);
        Ink.oval(c, 52, 60, 66, 72);
        Ink.poly(c, 77, 21, 74, 9, 81, 18);
        Ink.poly(c, 89, 18, 95, 9, 93, 21);
        Ink.oval(c, 66, 20, 76, 28);
        Ink.oval(c, 72, 16, 96, 44);
        Ink.oval(c, 76, 34, 98, 48);
        Ink.dot(c, 83, 41, 1.5f);
        Ink.dot(c, 91, 41, 1.5f);
        Ink.dot(c, 80, 27, 2.2f);
        Ink.dot(c, 89, 27, 2.2f);
    }
}
