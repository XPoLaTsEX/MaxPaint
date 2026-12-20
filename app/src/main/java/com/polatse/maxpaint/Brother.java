package com.polatse.maxpaint;

import android.graphics.Canvas;
import android.graphics.Path;

public class Brother implements Sticker {
    @Override
    public int label() {
        return R.string.sticker_brother;
    }

    @Override
    public int depth() {
        return 5;
    }

    @Override
    public float scale() {
        return 0.75f;
    }

    @Override
    public void draw(Canvas c) {
        Ink.setOutline(2.3f / (float) Math.sqrt(scale()));
        Ink.oval(c, 27, 20, 34, 31);
        Ink.oval(c, 66, 20, 73, 31);
        Ink.rect(c, 32, 6, 68, 40, 13);
        Path hair = path(31, 23);
        hair.quadTo(29, 2, 50, 3);
        hair.quadTo(71, 2, 69, 23);
        hair.lineTo(66, 16);
        hair.quadTo(57, 14, 53, 8);
        hair.quadTo(47, 15, 36, 15);
        hair.lineTo(32, 23);
        hair.close();
        Ink.shape(c, hair);
        Ink.eye(c, 43, 26, 5.2f);
        Ink.eye(c, 57, 26, 5.2f);
        Ink.smile(c, 50, 33, 10);
        Ink.rect(c, 27, 43, 35, 66, 4);
        Ink.rect(c, 65, 43, 73, 66, 4);
        Ink.rect(c, 34, 40, 66, 68, 9);
        Ink.rect(c, 36, 66, 64, 78);
        Path gap = path(50, 70);
        gap.lineTo(50, 78);
        Ink.line(c, gap);
        Ink.rect(c, 39, 78, 47, 90);
        Ink.rect(c, 53, 78, 61, 90);
        Ink.oval(c, 33, 88, 49, 97);
        Ink.oval(c, 51, 88, 67, 97);
        Ink.setOutline(Ink.OUTLINE);
    }

    private static Path path(float x, float y) {
        Path p = new Path();
        p.moveTo(x, y);
        return p;
    }
}
