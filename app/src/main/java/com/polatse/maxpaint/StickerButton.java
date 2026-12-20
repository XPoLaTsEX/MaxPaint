package com.polatse.maxpaint;

import android.content.Context;
import android.graphics.Canvas;
import android.view.View;

/** Picker button that shows its sticker, drawn by the sticker itself. */
public class StickerButton extends View {
    public final Sticker sticker;

    public StickerButton(Context context, Sticker sticker) {
        super(context);
        this.sticker = sticker;
        setBackgroundResource(R.drawable.tool_bg);
        setContentDescription(context.getString(sticker.label()));
    }

    @Override
    protected void onDraw(Canvas c) {
        float pad = Math.min(getWidth(), getHeight()) * 0.12f;
        float side = Math.min(getWidth(), getHeight()) - 2 * pad;
        StickerPlace.draw(c, sticker, (getWidth() - side) / 2, (getHeight() - side) / 2, side);
    }
}
