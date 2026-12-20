package com.polatse.maxpaint;

import android.content.Context;

/** Placeholder until Phase 5: always lets the parent through. */
public final class PinGate {
    private PinGate() {
    }

    public static void ask(Context context, Runnable onPass) {
        onPass.run();
    }
}
