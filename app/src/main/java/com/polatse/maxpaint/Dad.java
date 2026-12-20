package com.polatse.maxpaint;

import android.graphics.Canvas;
import android.graphics.Path;

public class Dad implements Sticker {
    @Override
    public int label() {
        return R.string.sticker_dad;
    }

    @Override
    public int depth() {
        return 5;
    }

    @Override
    public float scale() {
        return 1.15f;
    }

    @Override
    public void draw(Canvas c) {
        Ink.setOutline(2.3f / (float) Math.sqrt(scale()));
        Ink.oval(c, 30, 13, 36, 24);
        Ink.oval(c, 64, 13, 70, 24);
        Ink.rect(c, 34, 3, 66, 33, 11);
        Path hair = path(33, 19);
        hair.quadTo(31, 0, 50, 1);
        hair.quadTo(69, 0, 67, 19);
        hair.lineTo(63, 13);
        hair.quadTo(56, 11, 52, 6);
        hair.quadTo(47, 12, 38, 12);
        hair.lineTo(36, 19);
        hair.close();
        Ink.shape(c, hair);
        Ink.eye(c, 44, 19, 4.4f);
        Ink.eye(c, 56, 19, 4.4f);
        Ink.smile(c, 50, 26, 8);
        Ink.rect(c, 30, 35, 38, 62, 4);
        Ink.rect(c, 62, 35, 70, 62, 4);
        Ink.rect(c, 36, 32, 64, 64, 7);
        Ink.poly(c, 42, 32, 50, 32, 45, 38);
        Ink.poly(c, 50, 32, 58, 32, 55, 38);
        Ink.rect(c, 38, 63, 62, 90);
        Path gap = path(50, 69);
        gap.lineTo(50, 90);
        Ink.line(c, gap);
        Ink.oval(c, 33, 88, 50, 96);
        Ink.oval(c, 50, 88, 67, 96);
        Ink.setOutline(Ink.OUTLINE);
    }

    private static Path path(float x, float y) {
        Path p = new Path();
        p.moveTo(x, y);
        return p;
    }
}
