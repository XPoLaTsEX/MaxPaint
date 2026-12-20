package com.polatse.maxpaint;

import android.graphics.Canvas;
import android.graphics.Path;

public class Dog implements Sticker {
    @Override
    public int label() {
        return R.string.sticker_dog;
    }

    @Override
    public float scale() {
        return 0.9f;
    }

    @Override
    public void draw(Canvas c) {
        Path tail = new Path();
        tail.moveTo(22, 52);
        tail.quadTo(8, 40, 12, 26);
        tail.lineTo(17, 28);
        tail.quadTo(14, 42, 27, 54);
        tail.close();
        Ink.shape(c, tail);
        for (float x : new float[]{25, 35, 60, 70}) Ink.rect(c, x, 56, x + 8, 86);
        Ink.oval(c, 20, 40, 82, 68);
        Ink.circle(c, 76, 36, 16);
        Ink.oval(c, 86, 34, 98, 48);
        Ink.oval(c, 62, 24, 72, 52);
        Ink.dot(c, 96, 38, 2.6f);
        Ink.dot(c, 80, 30, 2.2f);
    }
}
