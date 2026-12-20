package com.polatse.maxpaint;

import android.content.Context;
import android.widget.ImageView;

import java.util.function.Consumer;

public class ToolBar extends ButtonBar {
    public ToolBar(Context context, Consumer<Tool> onTool, Runnable onHome) {
        super(context);
        for (Tool tool : Tool.values()) {
            ImageView b = icon(context, tool.icon, tool.label);
            b.setOnClickListener(v -> {
                select(v);
                onTool.accept(tool);
            });
            addView(b);
            if (tool == Tool.BRUSH) b.setSelected(true);
        }
        ImageView home = icon(context, R.drawable.ic_home, R.string.home);
        home.setOnClickListener(v -> onHome.run());
        addView(home);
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
