package com.polatse.maxpaint;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import java.io.File;
import java.io.IOException;

/** Brush, pencil, spray and eraser loops that play only while a finger moves, pop for fill/stamp, one mute flag. */
public class Sounds {
    private static final String PREFS = "settings";
    private static final String KEY_MUTED = "muted";
    private static final long POP_GAP_MS = 80;

    private final SoundPool pool;
    private final SharedPreferences prefs;
    private final Loop brush;
    private final Loop pencil;
    private final Loop spray;
    private final Loop eraser;
    private final int pop;
    private boolean muted;
    private long lastPop;

    public Sounds(Context context) {
        prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        muted = prefs.getBoolean(KEY_MUTED, false);
        pool = new SoundPool.Builder()
                .setMaxStreams(6)
                .setAudioAttributes(new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build())
                .build();
        Handler handler = new Handler(Looper.getMainLooper());
        brush = new Loop(pool, handler, pool.load(context, R.raw.brush, 1), 0.8f, 1f);
        pencil = new Loop(pool, handler, pool.load(context, R.raw.pencil, 1), 0.8f, 1f);
        spray = new Loop(pool, handler, pool.load(context, R.raw.spray, 1), 0.6f, 1f);
        eraser = new Loop(pool, handler, pool.load(context, R.raw.eraser, 1), 0.7f, 0.85f);
        pop = load(new File(context.getCacheDir(), "pop.wav"), Wav.pop());
    }

    private int load(File file, float[] samples) {
        try {
            Wav.write(file, samples);
            return pool.load(file.getPath(), 1);
        } catch (IOException e) {
            return 0;
        }
    }

    /** A finger moved this far (dp). */
    public void moved(Tool tool, float dp) {
        if (muted) return;
        if (tool == Tool.ERASER) eraser.moved(dp);
        else if (tool == Tool.PENCIL) pencil.moved(dp);
        else if (tool == Tool.SPRAY) spray.moved(dp);
        else brush.moved(dp);
    }

    public void pop() {
        long now = SystemClock.uptimeMillis();
        if (muted || now - lastPop < POP_GAP_MS) return;
        lastPop = now;
        pool.play(pop, 0.9f, 0.9f, 1, 0, 1f);
    }

    /** Silence everything now (mute, app in background). */
    public void stop() {
        brush.stop();
        pencil.stop();
        spray.stop();
        eraser.stop();
    }

    public boolean isMuted() {
        return muted;
    }

    public void setMuted(boolean muted) {
        this.muted = muted;
        prefs.edit().putBoolean(KEY_MUTED, muted).apply();
        if (muted) stop();
    }

    public void release() {
        stop();
        pool.release();
    }
}
