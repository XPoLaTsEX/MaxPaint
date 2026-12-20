package com.polatse.maxpaint;

import android.content.Intent;
import android.graphics.Color;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** First-launch help for the parent: turn on app pinning, then set the PIN. */
public class SetupView extends ScrollView {
    public SetupView(MainActivity a, Runnable onNext) {
        super(a);
        float d = getResources().getDisplayMetrics().density;
        setBackgroundColor(Color.WHITE);
        setFillViewport(true);
        setClickable(true);

        LinearLayout col = new LinearLayout(a);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER);
        int pad = (int) (32 * d);
        col.setPadding(pad, pad, pad, pad);

        TextView title = new TextView(a);
        title.setText(R.string.setup_title);
        title.setTextSize(32);
        title.setTextColor(0xFF222222);
        col.addView(title);

        TextView body = new TextView(a);
        body.setText(R.string.setup_body);
        body.setTextSize(20);
        body.setTextColor(0xFF444444);
        body.setLineSpacing(0, 1.3f);
        body.setPadding(0, pad / 2, 0, pad / 2);
        body.setMaxWidth((int) (640 * d));
        col.addView(body);

        LinearLayout row = new LinearLayout(a);
        int size = (int) (120 * d);
        int m = (int) (12 * d);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(size, size);
        lp.setMargins(m, m, m, m);
        row.addView(new IconButton(a, R.drawable.ic_settings, R.string.open_settings, () -> openSettings(a)), lp);
        row.addView(new IconButton(a, R.drawable.ic_check, R.string.next, onNext), lp);
        col.addView(row);
        addView(col);
    }

    private static void openSettings(MainActivity a) {
        try {
            a.startActivity(new Intent(Settings.ACTION_SECURITY_SETTINGS));
        } catch (RuntimeException e) {
            a.startActivity(new Intent(Settings.ACTION_SETTINGS));
        }
    }
}
