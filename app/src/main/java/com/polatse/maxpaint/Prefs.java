package com.polatse.maxpaint;

import android.content.Context;
import android.content.SharedPreferences;

/** Settings: PIN, auto-pin, first-launch setup done, last drawing per mode. */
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

    /** Cars mode: paint stays inside the car part where a touch started. Off lets older kids paint anywhere. */
    public boolean carInside() {
        return p.getBoolean("car_inside", true);
    }

    public void setCarInside(boolean on) {
        p.edit().putBoolean("car_inside", on).apply();
    }

    public boolean setupDone() {
        return p.getBoolean("setup_done", false);
    }

    public void setSetupDone() {
        p.edit().putBoolean("setup_done", true).apply();
    }

    /** Gallery id of the drawing each mode last showed; null for a blank page. */
    public String last(String mode) {
        return p.getString("last_" + mode, null);
    }

    public void setLast(String mode, String id) {
        p.edit().putString("last_" + mode, id).apply();
    }
}
