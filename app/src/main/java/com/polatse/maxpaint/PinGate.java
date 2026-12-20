package com.polatse.maxpaint;

/** Parent gate: asks for the PIN (or sets one if none yet) before running an action. */
public final class PinGate {
    private PinGate() {
    }

    public static void ask(MainActivity a, Runnable onPass) {
        a.show(new PinPad(a, new Prefs(a).pin() == null, onPass));
    }

    public static void change(MainActivity a, Runnable onDone) {
        a.show(new PinPad(a, true, onDone));
    }
}
