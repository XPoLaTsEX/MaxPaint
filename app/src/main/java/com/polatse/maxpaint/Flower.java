package com.polatse.maxpaint;

import android.graphics.Canvas;

public class Flower implements Sticker {
    @Override
    public int label() {
        return R.string.sticker_flower;
    }

    @Override
    public int depth() {
        return 5;
    }

    @Override
    public float scale() {
        return 0.45f;
    }

    @Override
    public void draw(Canvas c) {
        Ink.rect(c, 47, 44, 53, 98);
        Ink.poly(c, 52, 80, 74, 62, 70, 76);
        for (int i = 0; i < 6; i++) {
            double a = i * Math.PI / 3;
            Ink.circle(c, 50 + (float) Math.cos(a) * 17, 30 + (float) Math.sin(a) * 17, 12);
        }
        Ink.circle(c, 50, 30, 11);
    }
}
