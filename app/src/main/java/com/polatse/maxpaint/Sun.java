package com.polatse.maxpaint;

import android.graphics.Canvas;

public class Sun implements Sticker {
    @Override
    public int label() {
        return R.string.sticker_sun;
    }

    @Override
    public float scale() {
        return 0.8f;
    }

    @Override
    public void draw(Canvas c) {
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4, w = 0.22;
            Ink.poly(c, x(a - w, 28), y(a - w, 28), x(a, 47), y(a, 47), x(a + w, 28), y(a + w, 28));
        }
        Ink.circle(c, 50, 50, 28);
        Ink.face(c, 50, 52, 26);
    }

    private static float x(double a, float r) {
        return 50 + (float) Math.cos(a) * r;
    }

    private static float y(double a, float r) {
        return 50 + (float) Math.sin(a) * r;
    }
}
