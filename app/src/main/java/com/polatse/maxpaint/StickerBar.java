package com.polatse.maxpaint;

import android.content.Context;

/**
 * Strip of sticker buttons under the canvas. The picked one stays selected until it is placed
 * or a tool is chosen; a held one (orange frame) stays until a tool or another sticker is chosen.
 */
public class StickerBar extends ButtonBar {
    public interface OnPick {
        void pick(Sticker s, boolean repeat);
    }

    public StickerBar(Context context, Sticker[] stickers, OnPick onPick) {
        super(context);
        for (Sticker s : stickers) {
            addView(new StickerButton(context, s, (b, repeat) -> {
                if (!repeat) {
                    clear();
                    select(b);
                }
                onPick.pick(s, repeat);
            }));
        }
        setVertical(false);
    }

    public void clear() {
        select(null);
        for (int i = 0; i < getChildCount(); i++) ((StickerButton) getChildAt(i)).setRepeat(false);
    }
}
