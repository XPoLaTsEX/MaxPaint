package com.polatse.maxpaint;

import android.graphics.Canvas;
import android.graphics.Path;

public class Pig implements Sticker {
    @Override
    public int label() {
        return R.string.sticker_pig;
    }

    @Override
    public float scale() {
        return 0.9f;
    }

    @Override
    public void draw(Canvas c) {
        Path curl = new Path();
        curl.moveTo(17, 50);
        curl.cubicTo(6, 46, 6, 36, 12, 36);
        curl.cubicTo(18, 36, 16, 44, 10, 44);
        Ink.line(c, curl);
        for (float x : new float[]{25, 37, 55, 67}) Ink.rect(c, x, 64, x + 9, 88);
        Ink.oval(c, 15, 35, 80, 75);
        Ink.poly(c, 68, 36, 72, 22, 82, 34);
        Ink.circle(c, 78, 50, 18);
        Ink.oval(c, 87, 44, 98, 60);
        Ink.dot(c, 91, 50, 1.5f);
        Ink.dot(c, 95, 54, 1.5f);
        Ink.dot(c, 80, 43, 2.2f);
    }
}
