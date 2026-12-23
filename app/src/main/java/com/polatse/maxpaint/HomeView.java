package com.polatse.maxpaint;

import android.graphics.Color;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;

/** Home screen: Free, Sticker, Colouring, Cars (when car pages exist), Family modes and the gallery. Big icons, no text. */
public class HomeView extends LinearLayout {
    private static final int MAX_DP = 300;
    private final ImageView[] buttons;

    public HomeView(MainActivity a) {
        super(a);
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER);
        setBackgroundColor(Color.WHITE);
        setClickable(true);
        java.util.List<ImageView> list = new java.util.ArrayList<>();
        list.add(new IconButton(a, R.drawable.ic_mode_free, R.string.mode_free, () -> a.openMode(MainActivity.MODE_FREE)));
        list.add(new IconButton(a, R.drawable.ic_mode_sticker, R.string.mode_sticker, () -> a.openMode(MainActivity.MODE_STICKER)));
        list.add(new IconButton(a, R.drawable.ic_mode_color, R.string.mode_color, () -> a.openMode(MainActivity.MODE_COLOR)));
        if (CarPage.names(a).length > 0) {
            list.add(new IconButton(a, R.drawable.ic_mode_cars, R.string.mode_cars, () -> a.openMode(MainActivity.MODE_CARS)));
        }
        list.add(new IconButton(a, R.drawable.ic_mode_family, R.string.mode_family, () -> a.openMode(MainActivity.MODE_FAMILY)));
        list.add(new IconButton(a, R.drawable.ic_gallery, R.string.gallery, a::openGallery));
        buttons = list.toArray(new ImageView[0]);
    }

    /** One row in landscape, rows of three in portrait; buttons as big as fit. */
    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        post(() -> arrange(w, h));
    }

    private void arrange(int w, int h) {
        float d = getResources().getDisplayMetrics().density;
        boolean wide = w > h;
        int cols = wide ? buttons.length : 3;
        int rows = (buttons.length + cols - 1) / cols;
        int size = (int) Math.min(MAX_DP * d, Math.min(w / (cols + 0.6f), h / (rows + 0.6f)));
        int m = size / 12;
        // Empty the old rows first: a button still inside one cannot be added to a new row (crash on rotation).
        for (int i = 0; i < getChildCount(); i++) ((LinearLayout) getChildAt(i)).removeAllViews();
        removeAllViews();
        LinearLayout row = null;
        for (int i = 0; i < buttons.length; i++) {
            if (i % cols == 0) {
                row = new LinearLayout(getContext());
                row.setGravity(Gravity.CENTER_HORIZONTAL);
                addView(row);
            }
            LayoutParams lp = new LayoutParams(size - 2 * m, size - 2 * m);
            lp.setMargins(m, m, m, m);
            buttons[i].setPadding(size / 10, size / 10, size / 10, size / 10);
            row.addView(buttons[i], lp);
        }
    }
}
