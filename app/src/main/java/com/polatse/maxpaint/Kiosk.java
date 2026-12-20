package com.polatse.maxpaint;

import android.app.Activity;
import android.app.ActivityManager;
import android.os.Build;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;

/** Immersive sticky full screen and screen pinning (lock task). */
public final class Kiosk {
    private Kiosk() {
    }

    @SuppressWarnings("deprecation")
    public static void immersive(Activity a) {
        Window w = a.getWindow();
        if (Build.VERSION.SDK_INT >= 30) {
            w.setDecorFitsSystemWindows(false);
            WindowInsetsController c = w.getInsetsController();
            if (c == null) return;
            c.hide(WindowInsets.Type.systemBars());
            c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
        } else {
            w.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    | View.SYSTEM_UI_FLAG_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        }
    }

    public static boolean pinned(Activity a) {
        ActivityManager am = a.getSystemService(ActivityManager.class);
        return am != null && am.getLockTaskModeState() != ActivityManager.LOCK_TASK_MODE_NONE;
    }

    public static void pin(Activity a) {
        if (pinned(a)) return;
        try {
            a.startLockTask();
        } catch (RuntimeException e) {
            Log.w("MaxPaint", "startLockTask refused", e);
        }
    }

    public static void unpin(Activity a) {
        if (!pinned(a)) return;
        try {
            a.stopLockTask();
        } catch (RuntimeException ignored) {
            // Not in lock task after all.
        }
    }
}
