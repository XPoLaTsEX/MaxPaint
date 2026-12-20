package com.polatse.maxpaint;

import android.graphics.Path;

public enum Shape {
    CIRCLE(R.drawable.ic_circle, R.string.shape_circle),
    SQUARE(R.drawable.ic_square, R.string.shape_square),
    TRIANGLE(R.drawable.ic_triangle, R.string.shape_triangle),
    STAR(R.drawable.ic_star, R.string.shape_star);

    public final int icon;
    public final int label;

    Shape(int icon, int label) {
        this.icon = icon;
        this.label = label;
    }

    public Shape next() {
        return values()[(ordinal() + 1) % values().length];
    }

    /** Outline centred on (cx, cy) with radius r. */
    public Path path(float cx, float cy, float r) {
        Path p = new Path();
        switch (this) {
            case CIRCLE:
                p.addCircle(cx, cy, r, Path.Direction.CW);
                break;
            case SQUARE:
                float s = r * 0.85f;
                p.addRect(cx - s, cy - s, cx + s, cy + s, Path.Direction.CW);
                break;
            case TRIANGLE:
                polygon(p, cx, cy + r * 0.2f, r * 1.1f, r * 1.1f, 3);
                break;
            case STAR:
                polygon(p, cx, cy + r * 0.08f, r * 1.1f, r * 0.48f, 10);
                break;
        }
        return p;
    }

    private static void polygon(Path p, float cx, float cy, float outer, float inner, int corners) {
        for (int i = 0; i < corners; i++) {
            double a = -Math.PI / 2 + i * 2 * Math.PI / corners;
            float rad = i % 2 == 0 ? outer : inner;
            float px = cx + (float) (Math.cos(a) * rad), py = cy + (float) (Math.sin(a) * rad);
            if (i == 0) p.moveTo(px, py); else p.lineTo(px, py);
        }
        p.close();
    }
}
