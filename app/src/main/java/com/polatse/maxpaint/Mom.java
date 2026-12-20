package com.polatse.maxpaint;

import android.graphics.Canvas;
import android.graphics.Path;

public class Mom implements Sticker {
    @Override
    public int label() {
        return R.string.sticker_mom;
    }

    @Override
    public int depth() {
        return 5;
    }

    @Override
    public float scale() {
        return 1.08f;
    }

    @Override
    public void draw(Canvas c) {
        Ink.setOutline(2.3f / (float) Math.sqrt(scale()));
        Ink.rect(c, 31, 2, 69, 37, 15);
        Ink.rect(c, 36, 6, 64, 33, 11);
        Path fringe = path(36, 19);
        fringe.quadTo(37, 5, 51, 5);
        fringe.quadTo(64, 5, 64, 15);
        fringe.quadTo(55, 14, 49, 8);
        fringe.quadTo(45, 15, 36, 19);
        fringe.close();
        Ink.shape(c, fringe);
        Ink.eye(c, 44, 20, 4.3f);
        Ink.eye(c, 56, 20, 4.3f);
        Ink.smile(c, 50, 27, 8);
        Ink.rect(c, 31, 37, 38, 62, 4);
        Ink.rect(c, 62, 37, 69, 62, 4);
        Ink.rect(c, 37, 34, 63, 60, 7);
        Path neck = path(44, 34);
        neck.quadTo(50, 40, 56, 34);
        Ink.line(c, neck);
        Ink.poly(c, 39, 58, 61, 58, 68, 80, 32, 80);
        Ink.rect(c, 41, 80, 47, 91);
        Ink.rect(c, 53, 80, 59, 91);
        Ink.oval(c, 35, 89, 48, 97);
        Ink.oval(c, 52, 89, 65, 97);
        Ink.setOutline(Ink.OUTLINE);
    }

    private static Path path(float x, float y) {
        Path p = new Path();
        p.moveTo(x, y);
        return p;
    }
}
