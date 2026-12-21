package com.polatse.maxpaint;

import android.content.Context;
import android.widget.ImageView;

import java.util.function.Consumer;

public class ToolBar extends ButtonBar {
    private Shape shape = Shape.CIRCLE;
    /** Selected tool button, kept while a sticker is picked. */
    private android.view.View current;
    /** Cars mode only: hand tool, zoom in, zoom out. */
    private final android.view.View hand;
    private final android.view.View zoomIn;
    private final android.view.View zoomOut;

    public ToolBar(Context context, Consumer<Tool> onTool, Consumer<Shape> onShape,
                   Runnable onUndo, Runnable onNew, Runnable onHome, Runnable onZoomIn, Runnable onZoomOut) {
        super(context);
        for (Tool tool : Tool.values()) {
            boolean isShape = tool == Tool.SHAPE;
            ImageView b = isShape ? icon(context, shape.icon, shape.label)
                    : icon(context, tool.icon, tool.label);
            b.setOnClickListener(v -> {
                if (isShape && v.isSelected()) {
                    shape = shape.next();
                    b.setImageResource(shape.icon);
                    b.setContentDescription(context.getString(shape.label));
                    onShape.accept(shape);
                }
                select(v);
                current = v;
                onTool.accept(tool);
            });
            addView(b);
            if (tool == Tool.BRUSH) {
                b.setSelected(true);
                current = b;
            }
        }
        hand = getChildAt(Tool.HAND.ordinal());
        ImageView in = icon(context, R.drawable.ic_zoom_in, R.string.zoom_in);
        in.setOnClickListener(v -> onZoomIn.run());
        addView(in);
        zoomIn = in;
        ImageView out = icon(context, R.drawable.ic_zoom_out, R.string.zoom_out);
        out.setOnClickListener(v -> onZoomOut.run());
        addView(out);
        zoomOut = out;
        setCarMode(false);
        ImageView undo = icon(context, R.drawable.ic_undo, R.string.undo);
        undo.setOnClickListener(v -> onUndo.run());
        addView(undo);
        ImageView fresh = icon(context, R.drawable.ic_new_page, R.string.new_drawing);
        fresh.setOnClickListener(v -> onNew.run());
        addView(fresh);
        ImageView home = icon(context, R.drawable.ic_home, R.string.home);
        home.setOnClickListener(v -> onHome.run());
        addView(home);
    }

    /** Shows the hand and zoom buttons (Cars mode); leaving it with the hand picked returns to the brush. */
    public boolean setCarMode(boolean on) {
        int v = on ? VISIBLE : GONE;
        hand.setVisibility(v);
        zoomIn.setVisibility(v);
        zoomOut.setVisibility(v);
        if (on || current != hand) return false;
        selectBrush();
        return true;
    }

    /** Highlight the brush (after a sticker was placed). */
    public void selectBrush() {
        current = getChildAt(Tool.BRUSH.ordinal());
        select(current);
    }

    /** No tool highlighted (a sticker is picked). */
    public void pause() {
        select(null);
    }

    /** Highlight the tool again after the sticker is dropped. */
    public void resume() {
        select(current);
    }

    private ImageView icon(Context context, int drawable, int label) {
        ImageView b = new ImageView(context);
        b.setImageResource(drawable);
        b.setBackgroundResource(R.drawable.tool_bg);
        b.setScaleType(ImageView.ScaleType.FIT_CENTER);
        int pad = (int) (8 * density);
        b.setPadding(pad, pad, pad, pad);
        b.setContentDescription(context.getString(label));
        return b;
    }
}
