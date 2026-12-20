package com.polatse.maxpaint;

import android.graphics.Canvas;

public class Tree implements Sticker {
    @Override
    public int label() {
        return R.string.sticker_tree;
    }

    @Override
    public int depth() {
        return 4;
    }

    @Override
    public float scale() {
        return 1.5f;
    }

    @Override
    public void draw(Canvas c) {
        Ink.poly(c, 43, 97, 46, 50, 54, 50, 57, 97);
        Ink.blob(c, 50, 22, 20, 30, 38, 18, 70, 38, 18, 40, 54, 16, 60, 54, 16);
    }
}
