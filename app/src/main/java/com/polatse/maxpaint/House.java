package com.polatse.maxpaint;

import android.graphics.Canvas;

public class House implements Sticker {
    @Override
    public int label() {
        return R.string.sticker_house;
    }

    @Override
    public int depth() {
        return 3;
    }

    @Override
    public float scale() {
        return 1.5f;
    }

    @Override
    public void draw(Canvas c) {
        Ink.rect(c, 66, 14, 77, 40);
        Ink.rect(c, 16, 44, 84, 97);
        Ink.poly(c, 6, 48, 50, 8, 94, 48);
        Ink.rect(c, 42, 66, 58, 97);
        Ink.dot(c, 55, 82, 1.6f);
        Ink.rect(c, 22, 56, 36, 70);
        Ink.rect(c, 64, 56, 78, 70);
    }
}
