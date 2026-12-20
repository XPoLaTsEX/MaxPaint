package com.polatse.maxpaint;

import android.graphics.Canvas;
import android.graphics.Path;

public class Cat implements Sticker {
    @Override
    public int label() {
        return R.string.sticker_cat;
    }

    @Override
    public float scale() {
        return 0.8f;
    }

    @Override
    public void draw(Canvas c) {
        Path tail = new Path();
        tail.moveTo(68, 86);
        tail.quadTo(96, 86, 90, 58);
        tail.lineTo(84, 60);
        tail.quadTo(88, 78, 68, 78);
        tail.close();
        Ink.shape(c, tail);
        Ink.oval(c, 28, 48, 72, 96);
        Ink.oval(c, 31, 88, 48, 98);
        Ink.oval(c, 52, 88, 69, 98);
        Ink.poly(c, 30, 28, 32, 6, 46, 18);
        Ink.poly(c, 54, 18, 68, 6, 70, 28);
        Ink.circle(c, 50, 34, 22);
        Ink.dot(c, 42, 32, 2.6f);
        Ink.dot(c, 58, 32, 2.6f);
        Ink.poly(c, 47, 40, 53, 40, 50, 44);
    }
}
