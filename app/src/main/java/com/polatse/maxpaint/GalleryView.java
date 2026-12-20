package com.polatse.maxpaint;

import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;

import java.util.List;

/**
 * Big thumbnail grid. Tap a drawing to reopen it. In parent mode (opened from the parent menu,
 * so already behind the PIN) each drawing also has star and delete (tap twice) buttons.
 */
public class GalleryView extends LinearLayout {
    private static final int CELL_DP = 260;
    private static final int BUTTON_DP = 88;

    private final MainActivity a;
    private final Gallery gallery;
    private final boolean parent;
    private final GridView grid;

    public GalleryView(MainActivity a, Gallery gallery, boolean parent) {
        super(a);
        this.a = a;
        this.gallery = gallery;
        this.parent = parent;
        float d = getResources().getDisplayMetrics().density;
        int m = (int) (16 * d);
        setOrientation(VERTICAL);
        setBackgroundColor(Color.WHITE);
        setClickable(true);

        LinearLayout top = new LinearLayout(a);
        top.setGravity(Gravity.END);
        LayoutParams lp = new LayoutParams((int) (BUTTON_DP * d), (int) (BUTTON_DP * d));
        lp.setMargins(m, m, m, m);
        top.addView(new IconButton(a, R.drawable.ic_close, R.string.close, parent ? a::close : a::showHome), lp);
        addView(top, new LayoutParams(-1, -2));

        grid = new GridView(a);
        grid.setNumColumns(GridView.AUTO_FIT);
        grid.setColumnWidth((int) (CELL_DP * d));
        grid.setStretchMode(GridView.STRETCH_COLUMN_WIDTH);
        grid.setHorizontalSpacing(m);
        grid.setVerticalSpacing(m);
        grid.setPadding(m, 0, m, m);
        grid.setClipToPadding(false);
        grid.setSelector(android.R.color.transparent);

        ImageView empty = new ImageView(a);
        empty.setImageResource(R.drawable.ic_gallery);
        empty.setImageAlpha(50);
        int e = (int) (CELL_DP * d);
        FrameLayout body = new FrameLayout(a);
        body.addView(grid, new FrameLayout.LayoutParams(-1, -1));
        body.addView(empty, new FrameLayout.LayoutParams(e, e, Gravity.CENTER));
        grid.setEmptyView(empty);
        addView(body, new LayoutParams(-1, 0, 1));

        gallery.list(this::show);
    }

    public boolean isParent() {
        return parent;
    }

    private void show(List<Drawing> items) {
        grid.setAdapter(new BaseAdapter() {
            @Override
            public int getCount() {
                return items.size();
            }

            @Override
            public Object getItem(int i) {
                return items.get(i);
            }

            @Override
            public long getItemId(int i) {
                return i;
            }

            @Override
            public View getView(int i, View old, ViewGroup p) {
                Drawing dr = items.get(i);
                return cell(dr, () -> {
                    items.remove(dr);
                    notifyDataSetChanged();
                });
            }
        });
    }

    private View cell(Drawing dr, Runnable removed) {
        float d = getResources().getDisplayMetrics().density;
        int pad = (int) (12 * d);
        int btn = (int) (BUTTON_DP * d);
        FrameLayout cell = new FrameLayout(a);
        cell.setLayoutParams(new AbsListView.LayoutParams(-1, grid.getColumnWidth()));
        cell.setBackgroundResource(R.drawable.key_bg);

        ImageView img = new ImageView(a);
        img.setImageBitmap(dr.thumb);
        img.setScaleType(ImageView.ScaleType.FIT_CENTER);
        img.setPadding(pad, pad, pad, pad);
        img.setContentDescription(a.getString(R.string.open_drawing));
        img.setOnClickListener(v -> a.openDrawing(dr.id));
        cell.addView(img, new FrameLayout.LayoutParams(-1, -1));
        if (!parent) return cell;

        ImageView[] star = new ImageView[1];
        star[0] = new IconButton(a, R.drawable.ic_star, R.string.star, () -> {
            dr.starred = !dr.starred;
            gallery.setStar(dr.id, dr.starred);
            showStar(star[0], dr.starred);
        });
        showStar(star[0], dr.starred);
        cell.addView(star[0], new FrameLayout.LayoutParams(btn, btn, Gravity.TOP | Gravity.START));

        ImageView[] del = new ImageView[1];
        del[0] = new IconButton(a, R.drawable.ic_delete, R.string.delete_drawing, () -> {
            if (!del[0].isSelected()) {
                del[0].setSelected(true);
                del[0].setImageResource(R.drawable.ic_check);
                del[0].setContentDescription(a.getString(R.string.delete_confirm));
                return;
            }
            gallery.delete(dr.id);
            removed.run();
        });
        cell.addView(del[0], new FrameLayout.LayoutParams(btn, btn, Gravity.TOP | Gravity.END));
        return cell;
    }

    private static void showStar(ImageView v, boolean on) {
        v.setSelected(on);
        v.setImageAlpha(on ? 255 : 90);
    }
}
