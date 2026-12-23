package com.polatse.maxpaint;

import android.graphics.Color;
import android.view.Gravity;
import android.widget.LinearLayout;

import java.util.function.Consumer;

/** Colouring mode: big animal buttons; the picked one fills the page as an outline to colour. */
public class AnimalPicker extends LinearLayout {
    private static final int MAX_DP = 280;
    private final StickerButton[] buttons;

    public AnimalPicker(MainActivity a, Sticker[] animals, Consumer<Sticker> onPick) {
        super(a);
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER);
        setBackgroundColor(Color.WHITE);
        setClickable(true);
        buttons = new StickerButton[animals.length];
        for (int i = 0; i < animals.length; i++) {
            Sticker s = animals[i];
            buttons[i] = new StickerButton(a, s, null);
            buttons[i].setBackgroundResource(R.drawable.key_bg);
            buttons[i].setOnClickListener(v -> onPick.accept(s));
        }
    }

    /** Four per row in landscape, two in portrait; as big as fits. */
    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        post(() -> arrange(w, h));
    }

    private void arrange(int w, int h) {
        float d = getResources().getDisplayMetrics().density;
        int cols = w > h ? 4 : 2;
        int rows = (buttons.length + cols - 1) / cols;
        int size = (int) Math.min(MAX_DP * d, Math.min(w / (cols + 0.6f), h / (rows + 0.6f)));
        int m = size / 14;
        // Empty the old rows first: a button still inside one cannot be added to a new row (crash on rotation).
        for (int i = 0; i < getChildCount(); i++) ((LinearLayout) getChildAt(i)).removeAllViews();
        removeAllViews();
        LinearLayout row = null;
        for (int i = 0; i < buttons.length; i++) {
            if (i % cols == 0) {
                row = new LinearLayout(getContext());
                addView(row);
            }
            LayoutParams lp = new LayoutParams(size - 2 * m, size - 2 * m);
            lp.setMargins(m, m, m, m);
            row.addView(buttons[i], lp);
        }
    }
}
