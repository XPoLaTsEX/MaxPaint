package com.polatse.maxpaint;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;

import java.util.function.Consumer;

/** Cars mode: big car pictures; the picked one becomes the page. */
public class CarPicker extends LinearLayout {
    private static final int MAX_DP = 280;
    private final ImageView[] buttons;

    public CarPicker(MainActivity a, String[] names, Consumer<String> onPick) {
        super(a);
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER);
        setBackgroundColor(Color.WHITE);
        setClickable(true);
        buttons = new ImageView[names.length];
        for (int i = 0; i < names.length; i++) {
            String n = names[i];
            ImageView b = new ImageView(a);
            Bitmap t = CarPage.thumb(a, n);
            if (t != null) b.setImageBitmap(t);
            b.setBackgroundResource(R.drawable.key_bg);
            b.setScaleType(ImageView.ScaleType.FIT_CENTER);
            b.setContentDescription(a.getString(R.string.mode_cars));
            b.setOnClickListener(v -> onPick.accept(n));
            buttons[i] = b;
        }
    }

    /** Five per row in landscape, three in portrait; as big as fits. */
    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        post(() -> arrange(w, h));
    }

    private void arrange(int w, int h) {
        float d = getResources().getDisplayMetrics().density;
        int cols = w > h ? 5 : 3;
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
            buttons[i].setPadding(m, m, m, m);
            row.addView(buttons[i], lp);
        }
    }
}
