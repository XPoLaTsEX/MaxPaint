package com.polatse.maxpaint;

import android.graphics.Bitmap;
import android.graphics.Canvas;

/** One undoable thing drawn on the paint layer; replaying it must give the same pixels. */
public interface Action {
    void apply(Bitmap bitmap, Canvas canvas);
}
