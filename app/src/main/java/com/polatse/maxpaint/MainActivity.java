package com.polatse.maxpaint;

import android.app.Activity;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.window.OnBackInvokedDispatcher;

public class MainActivity extends Activity {
    private LinearLayout root;
    private FrameLayout canvasFrame;
    private LinearLayout center;
    private StickerBar stickerBar;
    private StickerBar familyBar;
    private ColorBar colorBar;
    private ToolBar toolBar;
    private DrawView drawView;
    private Sounds sounds;
    private Prefs prefs;
    private View overlay;
    private Gallery gallery;
    /** Gallery id of the drawing on the canvas; null until first saved (or after open/clear). */
    private String drawingId;
    static final String MODE_FREE = "free";
    static final String MODE_STICKER = "sticker";
    static final String MODE_FAMILY = "family";
    static final String MODE_COLOR = "coloring";
    static final String MODE_CARS = "cars";
    /** Mode of the canvas; loaded is false until a mode was opened from home this run. */
    private String mode = MODE_FREE;
    private boolean modeLoaded;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = new Prefs(this);
        gallery = new Gallery(this);
        drawView = new DrawView(this);
        sounds = new Sounds(this);
        drawView.setSounds(sounds);
        drawView.setStayInside(prefs.carInside());
        colorBar = new ColorBar(this, drawView::setColor);
        stickerBar = new StickerBar(this, Animals.ALL, this::pickSticker);
        familyBar = new StickerBar(this, Family.ALL, this::pickSticker);
        toolBar = new ToolBar(this, t -> {
            drawView.setTool(t);
            clearBars();
        }, drawView::setShape, drawView::undo, this::clearAll, this::showHome,
                drawView::zoomIn, drawView::zoomOut);
        drawView.setColor(colorBar.firstColor());
        drawView.setOnStickerPlaced(() -> {
            clearBars();
            toolBar.selectBrush();
        });

        canvasFrame = new FrameLayout(this);
        canvasFrame.addView(drawView, new FrameLayout.LayoutParams(-1, -1));
        int lock = (int) (LockCorner.SIZE_DP * getResources().getDisplayMetrics().density);
        canvasFrame.addView(new LockCorner(this, this::openParentMenu),
                new FrameLayout.LayoutParams(lock, lock, Gravity.TOP | Gravity.END));

        center = new LinearLayout(this);
        center.setOrientation(LinearLayout.VERTICAL);
        center.addView(canvasFrame, new LinearLayout.LayoutParams(-1, 0, 1));
        center.addView(stickerBar, new LinearLayout.LayoutParams(-1, -2));
        center.addView(familyBar, new LinearLayout.LayoutParams(-1, -2));
        applyMode();

        root = new LinearLayout(this);
        root.addView(colorBar);
        root.addView(center);
        root.addView(toolBar);
        applyOrientation(getResources().getConfiguration());
        setContentView(root);

        if (Build.VERSION.SDK_INT >= 33) {
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                    OnBackInvokedDispatcher.PRIORITY_DEFAULT, this::back);
        }
        if (!prefs.setupDone()) show(new SetupView(this, this::finishSetup));
        else showHome();
    }

    private void finishSetup() {
        PinGate.change(this, () -> {
            prefs.setSetupDone();
            if (prefs.autoPin()) Kiosk.pin(this);
            showHome();
        });
    }

    private void openParentMenu() {
        PinGate.ask(this, () -> show(new ParentMenu(this, prefs, sounds)));
    }

    /** Full-screen parent screen on top of everything (one at a time). */
    void show(View v) {
        close();
        overlay = v;
        sounds.stop();
        ((ViewGroup) findViewById(android.R.id.content)).addView(v,
                new FrameLayout.LayoutParams(-1, -1));
    }

    void close() {
        if (overlay == null) return;
        ((ViewGroup) findViewById(android.R.id.content)).removeView(overlay);
        overlay = null;
    }

    /** Back never leaves the app. Setup and home stay; the child gallery goes back home. */
    private void back() {
        if (overlay == null || overlay instanceof SetupView || overlay instanceof HomeView) return;
        if (overlay instanceof AnimalPicker || overlay instanceof CarPicker) showHome();
        else if (overlay instanceof GalleryView && !((GalleryView) overlay).isParent()) showHome();
        else close();
    }

    /** Home screen (toolbar home button, launch, child gallery close). */
    void showHome() {
        save();
        show(new HomeView(this));
    }

    /** Switches to a mode and reopens that mode's last drawing (same mode: just back to it). */
    void openMode(String m) {
        save();
        close();
        if (modeLoaded && m.equals(mode)) return;
        mode = m;
        modeLoaded = true;
        applyMode();
        drawView.clear();
        drawingId = null;
        String id = prefs.last(m);
        if (id == null) {
            pickPage();
            return;
        }
        gallery.load(id, b -> {
            if (!m.equals(mode)) {
                if (b != null) b.recycle();
                return;
            }
            if (b == null || !setCar(id)) {
                pickPage();
                return;
            }
            drawView.load(b, gallery.people(id));
            b.recycle();
            drawingId = id;
        });
    }

    @SuppressWarnings("deprecation")
    @Override
    public void onBackPressed() {
        back();
    }

    /** Saves the drawing to the gallery, then starts a blank page (child button and parent menu). */
    void clearAll() {
        save();
        drawView.clear();
        drawingId = null;
        prefs.setLast(mode, null);
        pickPage();
    }

    /** Colouring modes start a new page from a picker; other modes start blank. */
    private void pickPage() {
        if (MODE_COLOR.equals(mode)) pickAnimal();
        else if (MODE_CARS.equals(mode)) pickCar();
    }

    /** Cars mode: choose the car for a new page. */
    private void pickCar() {
        show(new CarPicker(this, CarPage.names(this), n -> {
            close();
            CarPage c = CarPage.load(this, n);
            if (c != null) drawView.pageCar(c);
            drawingId = null;
        }));
    }

    /** Before loading a Cars drawing: its car page and place. False if it can't be read. */
    private boolean setCar(String id) {
        if (!MODE_CARS.equals(mode)) return true;
        CarPage c = CarPage.decode(this, gallery.car(id));
        drawView.setCar(c);
        return c != null;
    }

    /** Colouring mode: choose the animal for a new page. */
    private void pickAnimal() {
        show(new AnimalPicker(this, Animals.ALL, s -> {
            close();
            drawView.page(s);
            drawingId = null;
        }));
    }

    /** Auto-save: only when changed; blank canvases are skipped by Gallery. */
    private void save() {
        if (!drawView.isDirty()) return;
        Bitmap b = drawView.snapshot();
        if (b == null) return;
        drawView.markSaved();
        drawingId = gallery.save(drawingId, b, drawView.backdrop(), drawView.getWidth(), drawView.getHeight(), mode,
                drawView.people(), drawView.carLine());
        prefs.setLast(mode, drawingId);
    }

    /** Child gallery, from the home screen. */
    void openGallery() {
        save();
        show(new GalleryView(this, gallery, false));
    }

    /** Gallery with star and delete; reached from the parent menu. */
    void openGalleryEdit() {
        save();
        show(new GalleryView(this, gallery, true));
    }

    /** Reopens a saved drawing in its own mode. Changes to it are saved as a new drawing. */
    void openDrawing(String id) {
        save();
        close();
        gallery.load(id, b -> {
            if (b == null) return;
            mode = gallery.mode(id);
            modeLoaded = true;
            applyMode();
            if (!setCar(id)) {
                b.recycle();
                drawView.clear();
                pickPage();
                return;
            }
            drawView.load(b, gallery.people(id));
            b.recycle();
            drawingId = null;
        });
    }

    private void pickSticker(Sticker s, boolean repeat) {
        drawView.setSticker(s, repeat);
        toolBar.pause();
    }

    private void clearBars() {
        stickerBar.clear();
        familyBar.clear();
    }

    /** Animal strip in Sticker mode, family strip + sky page in Family mode; switching drops the picked sticker. */
    private void applyMode() {
        boolean family = MODE_FAMILY.equals(mode);
        stickerBar.setVisibility(MODE_STICKER.equals(mode) ? View.VISIBLE : View.GONE);
        familyBar.setVisibility(family ? View.VISIBLE : View.GONE);
        drawView.setScene(family);
        boolean cars = MODE_CARS.equals(mode);
        if (!cars) drawView.setCar(null);
        if (toolBar.setCarMode(cars)) drawView.setTool(Tool.BRUSH);
        if (drawView.hasSticker()) {
            drawView.setSticker(null, false);
            clearBars();
            toolBar.resume();
        }
    }

    void toggleMute() {
        sounds.setMuted(!sounds.isMuted());
    }

    void setAutoPin(boolean on) {
        prefs.setAutoPin(on);
        if (on) Kiosk.pin(this);
        else Kiosk.unpin(this);
    }

    void setCarInside(boolean on) {
        prefs.setCarInside(on);
        drawView.setStayInside(on);
    }

    void exit() {
        close();
        Kiosk.unpin(this);
        finishAndRemoveTask();
    }

    @Override
    protected void onResume() {
        super.onResume();
        Kiosk.immersive(this);
        if (prefs.setupDone() && prefs.autoPin()) Kiosk.pin(this);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) Kiosk.immersive(this);
    }

    @Override
    protected void onPause() {
        save();
        sounds.stop();
        super.onPause();
    }

    @Override
    public void onTrimMemory(int level) {
        super.onTrimMemory(level);
        if (level >= TRIM_MEMORY_RUNNING_LOW) drawView.trimMemory();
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
        int bar = LinearLayout.LayoutParams.WRAP_CONTENT;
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
        center.setLayoutParams(landscape
                ? new LinearLayout.LayoutParams(0, match, 1)
                : new LinearLayout.LayoutParams(match, 0, 1));
    }
}
