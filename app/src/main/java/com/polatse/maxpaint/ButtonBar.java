package com.polatse.maxpaint;

import android.content.Context;
import android.graphics.Color;
import android.view.View;
import android.widget.LinearLayout;

public abstract class ButtonBar extends LinearLayout {
    public static final int THICKNESS_DP = 88;

    protected final float density;

    public ButtonBar(Context context) {
        super(context);
        density = getResources().getDisplayMetrics().density;
        setBackgroundColor(Color.rgb(0xEE, 0xEE, 0xEE));
        int pad = (int) (4 * density);
        setPadding(pad, pad, pad, pad);
    }

    public void setVertical(boolean vertical) {
        setOrientation(vertical ? VERTICAL : HORIZONTAL);
        int margin = (int) (4 * density);
        for (int i = 0; i < getChildCount(); i++) {
            LayoutParams lp = vertical
                    ? new LayoutParams(LayoutParams.MATCH_PARENT, 0, 1)
                    : new LayoutParams(0, LayoutParams.MATCH_PARENT, 1);
            lp.setMargins(margin, margin, margin, margin);
            getChildAt(i).setLayoutParams(lp);
        }
    }

    protected void select(View chosen) {
        for (int i = 0; i < getChildCount(); i++) {
            View v = getChildAt(i);
            v.setSelected(v == chosen);
        }
    }
}
