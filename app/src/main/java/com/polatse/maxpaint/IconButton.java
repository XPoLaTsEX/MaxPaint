package com.polatse.maxpaint;

import android.content.Context;
import android.widget.ImageView;

/** Big rounded icon button for parent screens. */
public class IconButton extends ImageView {
    public IconButton(Context context, int icon, int label, Runnable onClick) {
        super(context);
        float d = getResources().getDisplayMetrics().density;
        int pad = (int) (20 * d);
        setImageResource(icon);
        setBackgroundResource(R.drawable.key_bg);
        setScaleType(ScaleType.FIT_CENTER);
        setPadding(pad, pad, pad, pad);
        setContentDescription(context.getString(label));
        setOnClickListener(v -> onClick.run());
    }
}
