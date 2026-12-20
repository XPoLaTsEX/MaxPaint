package com.polatse.maxpaint;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Undo by action replay: last MAX actions, a bitmap checkpoint every EVERY actions. */
public class History {
    private static final int MAX = 30;
    private static final int EVERY = 10;

    private final List<Action> actions = new ArrayList<>();
    private final TreeMap<Integer, Bitmap> marks = new TreeMap<>();
    private Bitmap base;
    private Canvas baseCanvas;
    private int dropped;

    public History(Bitmap current) {
        reset(current);
    }

    public void reset(Bitmap current) {
        release();
        base = current.copy(Bitmap.Config.ARGB_8888, true);
        baseCanvas = new Canvas(base);
    }

    public void release() {
        trim();
        actions.clear();
        dropped = 0;
        if (base != null) base.recycle();
        base = null;
    }

    public void add(Action a, Bitmap current) {
        actions.add(a);
        if (actions.size() > MAX) {
            actions.remove(0).apply(base, baseCanvas);
            dropped++;
            while (!marks.isEmpty() && marks.firstKey() <= dropped) {
                marks.remove(marks.firstKey()).recycle();
            }
        }
        int abs = dropped + actions.size();
        if (abs % EVERY != 0) return;
        try {
            marks.put(abs, current.copy(Bitmap.Config.ARGB_8888, false));
        } catch (OutOfMemoryError e) {
            trim();
        }
    }

    /** Frees the checkpoints; undo then replays from the base. */
    public void trim() {
        for (Bitmap b : marks.values()) b.recycle();
        marks.clear();
    }

    /** Undoes the last action and returns it, or null when there is nothing to undo. */
    public Action undo(Bitmap target, Canvas canvas) {
        if (actions.isEmpty()) return null;
        Action undone = actions.remove(actions.size() - 1);
        int abs = dropped + actions.size();
        while (!marks.isEmpty() && marks.lastKey() > abs) {
            marks.remove(marks.lastKey()).recycle();
        }
        Map.Entry<Integer, Bitmap> mark = marks.floorEntry(abs);
        Bitmap from = mark != null ? mark.getValue() : base;
        int start = mark != null ? mark.getKey() - dropped : 0;
        target.eraseColor(Color.WHITE);
        canvas.drawBitmap(from, 0, 0, null);
        for (int i = start; i < actions.size(); i++) actions.get(i).apply(target, canvas);
        return undone;
    }
}
