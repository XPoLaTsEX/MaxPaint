package com.polatse.maxpaint;

import android.graphics.Canvas;
import android.graphics.Path;

public class Sister implements Sticker {
    @Override
    public int label() {
        return R.string.sticker_sister;
    }

    @Override
    public int depth() {
        return 5;
    }

    @Override
    public float scale() {
        return 0.78f;
    }

    @Override
    public void draw(Canvas c) {
        Ink.setOutline(2.3f / (float) Math.sqrt(scale()));
        Ink.rect(c, 28, 4, 72, 58, 16);
        Ink.rect(c, 32, 6, 68, 40, 13);
        Path fringe = path(32, 22);
        fringe.quadTo(33, 5, 50, 6);
        fringe.quadTo(67, 5, 68, 22);
        fringe.quadTo(61, 17, 57, 11);
        fringe.quadTo(51, 18, 41, 16);
        fringe.quadTo(35, 18, 32, 22);
        fringe.close();
        Ink.shape(c, fringe);
        Ink.eye(c, 43, 26, 5.2f);
        Ink.eye(c, 57, 26, 5.2f);
        Ink.smile(c, 50, 33, 10);
        Ink.rect(c, 25, 45, 33, 68, 4);
        Ink.rect(c, 67, 45, 75, 68, 4);
        Ink.poly(c, 38, 42, 62, 42, 72, 80, 28, 80);
        for (float y : new float[]{52, 60, 68}) Ink.circle(c, 50, y, 2.4f);
        Ink.rect(c, 40, 80, 47, 91);
        Ink.rect(c, 53, 80, 60, 91);
        Ink.oval(c, 34, 89, 49, 98);
        Ink.oval(c, 51, 89, 66, 98);
        Ink.setOutline(Ink.OUTLINE);
    }

    private static Path path(float x, float y) {
        Path p = new Path();
        p.moveTo(x, y);
        return p;
    }
}
