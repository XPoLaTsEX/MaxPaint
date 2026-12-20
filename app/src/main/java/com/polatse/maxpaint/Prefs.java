package com.polatse.maxpaint;

import android.content.Context;
import android.content.SharedPreferences;

/** Parent settings: PIN, auto-pin, first-launch setup done. */
public class Prefs {
    private static final String FILE = "settings";
    private final SharedPreferences p;

    public Prefs(Context context) {
        p = context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public String pin() {
        return p.getString("pin", null);
    }

    public void setPin(String pin) {
        p.edit().putString("pin", pin).apply();
    }

    public boolean autoPin() {
        return p.getBoolean("auto_pin", true);
    }

    public void setAutoPin(boolean on) {
        p.edit().putBoolean("auto_pin", on).apply();
    }

    public boolean setupDone() {
        return p.getBoolean("setup_done", false);
    }

    public void setSetupDone() {
        p.edit().putBoolean("setup_done", true).apply();
    }
}
