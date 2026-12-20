package com.polatse.maxpaint;

import android.app.Activity;
import android.content.res.Configuration;
import android.os.Bundle;
import android.widget.LinearLayout;

public class MainActivity extends Activity {
    private LinearLayout root;
    private ColorBar colorBar;
    private ToolBar toolBar;
    private DrawView drawView;
    private Sounds sounds;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        drawView = new DrawView(this);
        sounds = new Sounds(this);
        drawView.setSounds(sounds);
        colorBar = new ColorBar(this, drawView::setColor);
        toolBar = new ToolBar(this, drawView::setTool, drawView::setShape, drawView::undo, () -> { });
        drawView.setColor(colorBar.firstColor());
        root = new LinearLayout(this);
        root.addView(colorBar);
        root.addView(drawView);
        root.addView(toolBar);
        applyOrientation(getResources().getConfiguration());
        setContentView(root);
    }

    /** Clear all: only the parent menu (Phase 5) calls this. */
    void clearAll() {
        PinGate.ask(this, drawView::clear);
    }

    /** Mute toggle: only the parent menu (Phase 5) calls this. */
    void toggleMute() {
        PinGate.ask(this, () -> sounds.setMuted(!sounds.isMuted()));
    }

    @Override
    protected void onPause() {
        sounds.stop();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        sounds.release();
        super.onDestroy();
    }

    @Override
    public void onConfigurationChanged(Configuration config) {
        super.onConfigurationChanged(config);
        applyOrientation(config);
    }

    private void applyOrientation(Configuration config) {
        boolean landscape = config.orientation == Configuration.ORIENTATION_LANDSCAPE;
        int bar = (int) (ButtonBar.THICKNESS_DP * getResources().getDisplayMetrics().density);
        root.setOrientation(landscape ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        colorBar.setVertical(landscape);
        toolBar.setVertical(landscape);
        int match = LinearLayout.LayoutParams.MATCH_PARENT;
        colorBar.setLayoutParams(landscape
                ? new LinearLayout.LayoutParams(bar, match)
                : new LinearLayout.LayoutParams(match, bar));
        toolBar.setLayoutParams(landscape
                ? new LinearLayout.LayoutParams(bar, match)
                : new LinearLayout.LayoutParams(match, bar));
        drawView.setLayoutParams(landscape
                ? new LinearLayout.LayoutParams(0, match, 1)
                : new LinearLayout.LayoutParams(match, 0, 1));
    }
}
