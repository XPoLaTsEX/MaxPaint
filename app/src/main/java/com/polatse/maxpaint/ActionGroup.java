package com.polatse.maxpaint;

import android.graphics.Bitmap;
import android.graphics.Canvas;

import java.util.ArrayList;
import java.util.List;

/** Everything drawn while fingers were down at the same time: one undo step. */
public class ActionGroup implements Action {
    private final List<Action> parts = new ArrayList<>();

    public void add(Action a) {
        parts.add(a);
    }

    public List<Action> parts() {
        return parts;
    }

    public boolean isEmpty() {
        return parts.isEmpty();
    }

    @Override
    public void apply(Bitmap bitmap, Canvas canvas) {
        for (Action a : parts) a.apply(bitmap, canvas);
    }
}
