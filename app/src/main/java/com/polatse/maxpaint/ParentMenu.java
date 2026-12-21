package com.polatse.maxpaint;

import android.graphics.Color;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;

/** Parent menu behind the PIN: exit, mute, auto-pin, car paint inside, change PIN, clear all, gallery, close. Icons only. */
public class ParentMenu extends LinearLayout {
    private static final int BUTTON_DP = 140;

    public ParentMenu(MainActivity a, Prefs prefs, Sounds sounds) {
        super(a);
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER);
        setBackgroundColor(Color.WHITE);
        setClickable(true);

        ImageView[] mute = new ImageView[1];
        mute[0] = new IconButton(a, muteIcon(sounds), R.string.mute, () -> {
            a.toggleMute();
            mute[0].setImageResource(muteIcon(sounds));
        });
        ImageView[] pin = new ImageView[1];
        pin[0] = new IconButton(a, R.drawable.ic_pin, R.string.auto_pin, () -> {
            a.setAutoPin(!prefs.autoPin());
            showPin(pin[0], prefs.autoPin());
        });
        showPin(pin[0], prefs.autoPin());
        ImageView[] inside = new ImageView[1];
        inside[0] = new IconButton(a, R.drawable.ic_inside, R.string.car_inside, () -> {
            a.setCarInside(!prefs.carInside());
            showPin(inside[0], prefs.carInside());
        });
        showPin(inside[0], prefs.carInside());

        addRow(new IconButton(a, R.drawable.ic_exit, R.string.exit, a::exit),
                mute[0],
                pin[0]);
        addRow(new IconButton(a, R.drawable.ic_key, R.string.change_pin, () -> PinGate.change(a, () -> { })),
                new IconButton(a, R.drawable.ic_delete, R.string.clear_all, () -> {
                    a.close();
                    a.clearAll();
                }),
                new IconButton(a, R.drawable.ic_gallery, R.string.gallery_edit, a::openGalleryEdit));
        addRow(inside[0], new IconButton(a, R.drawable.ic_close, R.string.close, a::close));
    }

    private static int muteIcon(Sounds sounds) {
        return sounds.isMuted() ? R.drawable.ic_volume_off : R.drawable.ic_volume_on;
    }

    private static void showPin(ImageView v, boolean on) {
        v.setSelected(on);
        v.setImageAlpha(on ? 255 : 90);
    }

    private void addRow(ImageView... buttons) {
        float d = getResources().getDisplayMetrics().density;
        int size = (int) (BUTTON_DP * d);
        int m = (int) (12 * d);
        LinearLayout row = new LinearLayout(getContext());
        for (ImageView b : buttons) {
            LayoutParams lp = new LayoutParams(size, size);
            lp.setMargins(m, m, m, m);
            row.addView(b, lp);
        }
        addView(row);
    }
}
