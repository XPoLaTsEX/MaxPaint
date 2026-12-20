package com.polatse.maxpaint;

import android.content.Context;

import java.util.function.Consumer;

/** Strip of sticker buttons under the canvas. The picked one stays selected until it is placed or a tool is chosen. */
public class StickerBar extends ButtonBar {
    public StickerBar(Context context, Sticker[] stickers, Consumer<Sticker> onPick) {
        super(context);
        for (Sticker s : stickers) {
            StickerButton b = new StickerButton(context, s);
            b.setOnClickListener(v -> {
                select(v);
                onPick.accept(s);
            });
            addView(b);
        }
        setVertical(false);
    }

    public void clear() {
        select(null);
    }
}
