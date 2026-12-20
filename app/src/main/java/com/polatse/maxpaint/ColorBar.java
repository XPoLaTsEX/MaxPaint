package com.polatse.maxpaint;

import android.content.Context;
import android.graphics.Color;

import java.util.function.IntConsumer;

public class ColorBar extends ButtonBar {
    private static final int[] COLORS = {
            Color.BLACK, Color.rgb(0xE5, 0x39, 0x35), Color.rgb(0xFB, 0x8C, 0x00),
            Color.rgb(0xFD, 0xD8, 0x35), Color.rgb(0x43, 0xA0, 0x47), Color.rgb(0x1E, 0x88, 0xE5),
            Color.rgb(0x8E, 0x24, 0xAA), Color.rgb(0x79, 0x55, 0x48)
    };
    private static final int[] LABELS = {
            R.string.color_black, R.string.color_red, R.string.color_orange, R.string.color_yellow,
            R.string.color_green, R.string.color_blue, R.string.color_purple, R.string.color_brown
    };

    public ColorBar(Context context, IntConsumer onColor) {
        super(context);
        for (int i = 0; i < COLORS.length; i++) {
            ColorButton b = new ColorButton(context, COLORS[i], LABELS[i]);
            b.setOnClickListener(v -> {
                select(v);
                onColor.accept(((ColorButton) v).color);
            });
            addView(b);
        }
        select(getChildAt(0));
    }

    public int firstColor() {
        return COLORS[0];
    }
}
