package com.polatse.maxpaint;

import android.media.SoundPool;
import android.os.Handler;

/** A looping sound whose volume follows finger speed; silent when the finger is still. */
public class Loop {
    private static final long TICK_MS = 40;
    private static final float FULL_SPEED_DP_PER_MS = 0.6f;
    private static final float FAST_SPEED_DP_PER_MS = 1.5f;
    private static final float SLOWEST = 0.7f;
    private static final float FASTEST = 1.3f;

    private final SoundPool pool;
    private final Handler handler;
    private final int sound;
    private final float maxVolume;
    private final float rate;
    private final Runnable tick = this::tick;
    private int stream;
    private boolean playing;
    private boolean ticking;
    private float movedDp;
    private float volume;
    private float speed;

    /** rate: normal playback speed; slow fingers play it slower, fast fingers faster. */
    public Loop(SoundPool pool, Handler handler, int sound, float maxVolume, float rate) {
        this.pool = pool;
        this.handler = handler;
        this.sound = sound;
        this.maxVolume = maxVolume;
        this.rate = rate;
    }

    public void moved(float dp) {
        if (dp <= 0) return;
        movedDp += dp;
        if (!ticking) {
            ticking = true;
            handler.postDelayed(tick, TICK_MS);
        }
    }

    private void tick() {
        float now = movedDp / TICK_MS;
        movedDp = 0;
        float target = Math.min(1f, now / FULL_SPEED_DP_PER_MS);
        speed += (now - speed) * 0.5f;
        volume += (target - volume) * (target > volume ? 0.6f : 0.4f);
        if (volume < 0.02f) {
            volume = 0;
            speed = 0;
            if (playing) pool.pause(stream);
            playing = false;
            ticking = false;
            return;
        }
        float v = volume * maxVolume;
        if (!playing) {
            if (stream != 0) pool.resume(stream);
            else stream = pool.play(sound, v, v, 1, -1, rate);
            playing = stream != 0;
        }
        if (playing) {
            pool.setVolume(stream, v, v);
            float fast = Math.min(1f, speed / FAST_SPEED_DP_PER_MS);
            pool.setRate(stream, rate * (SLOWEST + (FASTEST - SLOWEST) * fast));
        }
        handler.postDelayed(tick, TICK_MS);
    }

    public void stop() {
        handler.removeCallbacks(tick);
        ticking = false;
        movedDp = 0;
        volume = 0;
        speed = 0;
        if (stream != 0) pool.stop(stream);
        stream = 0;
        playing = false;
    }
}
