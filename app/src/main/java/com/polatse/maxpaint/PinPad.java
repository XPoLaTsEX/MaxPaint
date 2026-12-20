package com.polatse.maxpaint;

import android.content.res.Configuration;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Random;

/** Full-screen 0-9 keypad: enter PIN, set new PIN (twice), or answer a multiplication to reset it. */
public class PinPad extends LinearLayout {
    private static final int PIN_LENGTH = 4;
    private static final int KEY_DP = 88;

    private enum Mode { ENTER, NEW, CONFIRM, QUESTION }

    private final MainActivity activity;
    private final Prefs prefs;
    private final Runnable onPass;
    private final Random random = new Random();
    private final StringBuilder typed = new StringBuilder();
    private final TextView caption;
    private final TextView display;
    private final View forgot;
    private final float density;
    private Mode mode;
    private String first;
    private int qa, qb;

    public PinPad(MainActivity activity, boolean newPin, Runnable onPass) {
        super(activity);
        this.activity = activity;
        this.onPass = onPass;
        prefs = new Prefs(activity);
        density = getResources().getDisplayMetrics().density;
        setBackgroundColor(Color.WHITE);
        setGravity(Gravity.CENTER);
        setClickable(true);

        LinearLayout head = column();
        LinearLayout top = new LinearLayout(activity);
        top.addView(new IconButton(activity, R.drawable.ic_close, R.string.close, activity::close), key(1));
        forgot = new IconButton(activity, R.drawable.ic_help, R.string.pin_forgot, () -> setMode(Mode.QUESTION));
        top.addView(forgot, key(1));
        head.addView(top);
        caption = text(22);
        head.addView(caption);
        display = text(44);
        head.addView(display);
        addView(head);

        LinearLayout pad = column();
        for (int row = 0; row < 4; row++) {
            LinearLayout r = new LinearLayout(activity);
            for (int col = 0; col < 3; col++) {
                int n = row * 3 + col + 1;
                View k;
                if (n <= 9) k = digit(n);
                else if (n == 11) k = digit(0);
                else if (n == 12) k = new IconButton(activity, R.drawable.ic_backspace, R.string.backspace, this::back);
                else k = new View(activity);
                r.addView(k, key(1));
            }
            pad.addView(r);
        }
        addView(pad);
        layoutFor(getResources().getConfiguration());
        setMode(newPin ? Mode.NEW : Mode.ENTER);
    }

    private LinearLayout column() {
        LinearLayout c = new LinearLayout(getContext());
        c.setOrientation(VERTICAL);
        c.setGravity(Gravity.CENTER);
        int pad = (int) (16 * density);
        c.setPadding(pad, pad, pad, pad);
        return c;
    }

    private TextView text(int sp) {
        TextView t = new TextView(getContext());
        t.setTextSize(sp);
        t.setTextColor(0xFF444444);
        t.setGravity(Gravity.CENTER);
        int pad = (int) (8 * density);
        t.setPadding(pad, pad, pad, pad);
        return t;
    }

    private LayoutParams key(int span) {
        int size = (int) (KEY_DP * density);
        LayoutParams lp = new LayoutParams(size * span, size);
        int m = (int) (6 * density);
        lp.setMargins(m, m, m, m);
        return lp;
    }

    private View digit(int n) {
        TextView t = text(40);
        t.setText(String.valueOf(n));
        t.setBackgroundResource(R.drawable.key_bg);
        t.setOnClickListener(v -> type(n));
        return t;
    }

    private void layoutFor(Configuration config) {
        setOrientation(config.orientation == Configuration.ORIENTATION_LANDSCAPE ? HORIZONTAL : VERTICAL);
    }

    @Override
    protected void onConfigurationChanged(Configuration config) {
        super.onConfigurationChanged(config);
        layoutFor(config);
    }

    private void setMode(Mode m) {
        mode = m;
        typed.setLength(0);
        if (m == Mode.QUESTION) {
            qa = 4 + random.nextInt(6);
            qb = 4 + random.nextInt(6);
        }
        int label = m == Mode.ENTER ? R.string.pin_enter
                : m == Mode.NEW ? R.string.pin_new
                : m == Mode.CONFIRM ? R.string.pin_repeat : R.string.pin_answer;
        caption.setText(label);
        forgot.setVisibility(m == Mode.ENTER ? VISIBLE : INVISIBLE);
        refresh();
    }

    private int length() {
        return mode == Mode.QUESTION ? 2 : PIN_LENGTH;
    }

    private void refresh() {
        display.setTextColor(0xFF444444);
        if (mode == Mode.QUESTION) {
            display.setText(getContext().getString(R.string.pin_question, qa, qb, typed.toString()));
            return;
        }
        StringBuilder dots = new StringBuilder();
        for (int i = 0; i < PIN_LENGTH; i++) dots.append(i < typed.length() ? "● " : "○ ");
        display.setText(dots.toString().trim());
    }

    private void back() {
        if (typed.length() > 0) typed.setLength(typed.length() - 1);
        refresh();
    }

    private void type(int n) {
        if (typed.length() >= length()) return;
        typed.append(n);
        refresh();
        if (typed.length() == length()) check(typed.toString());
    }

    private void check(String value) {
        switch (mode) {
            case ENTER:
                if (value.equals(prefs.pin())) pass();
                else wrong(Mode.ENTER);
                break;
            case NEW:
                first = value;
                setMode(Mode.CONFIRM);
                break;
            case CONFIRM:
                if (value.equals(first)) {
                    prefs.setPin(first);
                    pass();
                } else {
                    wrong(Mode.NEW);
                }
                break;
            case QUESTION:
                if (Integer.parseInt(value) == qa * qb) setMode(Mode.NEW);
                else wrong(Mode.QUESTION);
                break;
        }
    }

    private void pass() {
        activity.close();
        onPass.run();
    }

    private void wrong(Mode next) {
        display.setTextColor(Color.RED);
        postDelayed(() -> setMode(next), 600);
    }
}
