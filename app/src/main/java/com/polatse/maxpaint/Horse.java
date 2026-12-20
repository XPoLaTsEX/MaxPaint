package com.polatse.maxpaint;

import android.graphics.Canvas;
import android.graphics.Path;

public class Horse implements Sticker {
    @Override
    public int label() {
        return R.string.sticker_horse;
    }

    @Override
    public float scale() {
        return 1.3f;
    }

    @Override
    public void draw(Canvas c) {
        Path tail = new Path();
        tail.moveTo(20, 42);
        tail.quadTo(2, 50, 8, 80);
        tail.quadTo(14, 60, 24, 50);
        tail.close();
        Ink.shape(c, tail);
        for (float x : new float[]{22, 34, 62, 74}) {
            Ink.rect(c, x, 55, x + 8, 90);
            Ink.rect(c, x, 88, x + 8, 94);
        }
        Ink.oval(c, 15, 35, 85, 65);
        Ink.poly(c, 66, 46, 76, 16, 90, 20, 84, 52);
        Ink.poly(c, 76, 12, 68, 28, 62, 44, 68, 44, 75, 28, 83, 14);
        Ink.poly(c, 79, 16, 81, 5, 87, 15);
        Ink.oval(c, 77, 13, 98, 32);
        Ink.dot(c, 87, 20, 1.8f);
        Ink.dot(c, 95, 27, 1.2f);
    }
}
