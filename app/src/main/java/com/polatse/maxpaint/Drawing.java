package com.polatse.maxpaint;

import android.graphics.Bitmap;

/** One saved drawing as listed in the gallery. */
public class Drawing {
    public final String id;
    public final Bitmap thumb;
    public boolean starred;

    public Drawing(String id, boolean starred, Bitmap thumb) {
        this.id = id;
        this.starred = starred;
        this.thumb = thumb;
    }
}
