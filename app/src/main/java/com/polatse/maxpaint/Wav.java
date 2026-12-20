package com.polatse.maxpaint;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

/** Builds the app's short sounds as 16-bit mono WAV files. */
public final class Wav {
    public static final int RATE = 22050;

    private Wav() {
    }

    /** Bubbly pop: fast upward sweep with quick decay. */
    public static float[] pop() {
        int n = RATE * 110 / 1000;
        float[] s = new float[n];
        double phase = 0;
        for (int i = 0; i < n; i++) {
            double t = (double) i / n;
            double f = 300 + 900 * t;
            phase += 2 * Math.PI * f / RATE;
            float attack = Math.min(1f, i / (RATE * 0.004f));
            s[i] = (float) (Math.sin(phase) * Math.exp(-5 * t)) * 0.8f * attack;
        }
        return s;
    }

    public static void write(File file, float[] samples) throws IOException {
        int dataLen = samples.length * 2;
        byte[] b = new byte[44 + dataLen];
        put(b, 0, "RIFF");
        int32(b, 4, 36 + dataLen);
        put(b, 8, "WAVEfmt ");
        int32(b, 16, 16);
        int16(b, 20, 1);
        int16(b, 22, 1);
        int32(b, 24, RATE);
        int32(b, 28, RATE * 2);
        int16(b, 32, 2);
        int16(b, 34, 16);
        put(b, 36, "data");
        int32(b, 40, dataLen);
        for (int i = 0; i < samples.length; i++) {
            float v = Math.max(-1f, Math.min(1f, samples[i]));
            int16(b, 44 + i * 2, (int) (v * 32767));
        }
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(b);
        }
    }

    private static void put(byte[] b, int at, String s) {
        for (int i = 0; i < s.length(); i++) b[at + i] = (byte) s.charAt(i);
    }

    private static void int16(byte[] b, int at, int v) {
        b[at] = (byte) v;
        b[at + 1] = (byte) (v >> 8);
    }

    private static void int32(byte[] b, int at, int v) {
        int16(b, at, v);
        int16(b, at + 2, v >> 16);
    }
}
