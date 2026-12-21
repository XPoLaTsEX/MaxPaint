package com.polatse.maxpaint;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Saved drawings in app-private storage. Per drawing: id.png (paint layer), id_t.png (thumbnail),
 * id.txt (mode tag), id.front (family stickers, one per line), id.car (car page and place), id.star (present when starred). All file work runs on one background thread.
 */
public class Gallery {
    public interface Result<T> {
        void done(T value);
    }

    private static final int KEEP = 60;
    private static final int THUMB = 360;
    private static final String[] SUFFIXES = {".png", "_t.png", ".txt", ".front", ".car", ".star"};

    private final File dir;
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final Handler main = new Handler(Looper.getMainLooper());

    public Gallery(Context context) {
        dir = new File(context.getFilesDir(), "gallery");
        if (!dir.isDirectory() && !dir.mkdirs()) Log.w("MaxPaint", "gallery dir not created");
    }

    /**
     * Saves paint (and recycles it) in the background, skipping a blank canvas.
     * id null starts a new drawing. Returns the id used. With a backdrop, pixels still showing it
     * are saved transparent, so reopening draws the current background under the child's work.
     */
    public String save(String id, Bitmap paint, Bitmap backdrop, int viewW, int viewH, String mode,
                       List<StickerPlace> people, String car) {
        String use = id != null ? id : String.valueOf(System.currentTimeMillis());
        StringBuilder front = new StringBuilder();
        for (StickerPlace p : people) {
            String line = p.encode();
            if (line != null) front.append(line).append('\n');
        }
        worker.execute(() -> {
            write(use, paint, backdrop, viewW, viewH, mode, front.toString(), car);
            paint.recycle();
            prune();
        });
        return use;
    }

    /** Newest first, with thumbnails. */
    public void list(Result<List<Drawing>> done) {
        worker.execute(() -> {
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inPreferredConfig = Bitmap.Config.RGB_565;
            List<Drawing> out = new ArrayList<>();
            for (File f : thumbs()) {
                Bitmap b = BitmapFactory.decodeFile(f.getPath(), o);
                String id = idOf(f);
                if (b != null) out.add(new Drawing(id, file(id, ".star").exists(), b));
            }
            main.post(() -> done.done(out));
        });
    }

    public void load(String id, Result<Bitmap> done) {
        worker.execute(() -> {
            Bitmap b = BitmapFactory.decodeFile(file(id, ".png").getPath());
            main.post(() -> done.done(b));
        });
    }

    /** Mode tag saved with the drawing; "free" if missing. Tiny file, read on the caller's thread. */
    public String mode(String id) {
        try (java.io.FileInputStream in = new java.io.FileInputStream(file(id, ".txt"))) {
            byte[] b = new byte[32];
            int n = in.read(b);
            String m = n > 0 ? new String(b, 0, n, StandardCharsets.UTF_8).trim() : "";
            return m.isEmpty() ? "free" : m;
        } catch (IOException e) {
            return "free";
        }
    }

    /** Family stickers saved with the drawing (empty if none). Small file, read on the caller's thread. */
    public List<StickerPlace> people(String id) {
        List<StickerPlace> out = new ArrayList<>();
        for (String line : read(file(id, ".front")).split("\n")) {
            StickerPlace p = line.isEmpty() ? null : StickerPlace.decode(line);
            if (p != null) out.add(p);
        }
        return out;
    }

    /** Car page line saved with a Cars drawing, or null. Tiny file, read on the caller's thread. */
    public String car(String id) {
        String s = read(file(id, ".car")).trim();
        return s.isEmpty() ? null : s;
    }

    /** Whole small text file, or "" when missing. */
    private static String read(File f) {
        try (java.io.FileInputStream in = new java.io.FileInputStream(f)) {
            byte[] b = new byte[(int) f.length()];
            int n = 0;
            while (n < b.length) {
                int r = in.read(b, n, b.length - n);
                if (r < 0) break;
                n += r;
            }
            return new String(b, 0, n, StandardCharsets.UTF_8);
        } catch (IOException e) {
            return "";
        }
    }

    public void delete(String id) {
        worker.execute(() -> deleteNow(id));
    }

    public void setStar(String id, boolean on) {
        worker.execute(() -> {
            File f = file(id, ".star");
            try {
                if (on) f.createNewFile();
                else f.delete();
            } catch (IOException e) {
                Log.w("MaxPaint", "star failed", e);
            }
        });
    }

    private void write(String id, Bitmap paint, Bitmap backdrop, int w, int h, String mode, String front, String car) {
        Rect box = backdrop != null ? new Rect(0, 0, 1, 1) : content(paint);
        if (box == null) return;
        box.union(0, 0, Math.min(w, paint.getWidth()), Math.min(h, paint.getHeight()));
        float s = Math.min(1f, (float) THUMB / Math.max(box.width(), box.height()));
        Bitmap thumb = Bitmap.createBitmap(Math.max(1, Math.round(box.width() * s)),
                Math.max(1, Math.round(box.height() * s)), Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(thumb);
        c.drawColor(Color.WHITE);
        c.drawBitmap(paint, box, new Rect(0, 0, thumb.getWidth(), thumb.getHeight()),
                new Paint(Paint.FILTER_BITMAP_FLAG));
        if (backdrop != null) strip(paint, backdrop);
        try {
            writeAtomic(file(id, ".png"), paint, null);
            writeAtomic(file(id, ".txt"), null, mode.getBytes(StandardCharsets.UTF_8));
            writeAtomic(file(id, ".front"), null, front.getBytes(StandardCharsets.UTF_8));
            if (car != null) writeAtomic(file(id, ".car"), null, car.getBytes(StandardCharsets.UTF_8));
            writeAtomic(file(id, "_t.png"), thumb, null);
        } catch (IOException e) {
            Log.w("MaxPaint", "save failed", e);
        }
        thumb.recycle();
    }

    private static void writeAtomic(File f, Bitmap png, byte[] bytes) throws IOException {
        File tmp = new File(f.getPath() + ".tmp");
        try (OutputStream out = new FileOutputStream(tmp)) {
            if (png != null) png.compress(Bitmap.CompressFormat.PNG, 100, out);
            else out.write(bytes);
        }
        if (!tmp.renameTo(f)) throw new IOException("rename " + f);
    }

    /** Makes pixels that match the backdrop transparent. paint must be mutable and the same size. */
    private static void strip(Bitmap paint, Bitmap backdrop) {
        int w = Math.min(paint.getWidth(), backdrop.getWidth());
        int h = Math.min(paint.getHeight(), backdrop.getHeight());
        int[] row = new int[w], bg = new int[w];
        paint.setHasAlpha(true);
        for (int y = 0; y < h; y++) {
            paint.getPixels(row, 0, w, 0, y, w, 1);
            backdrop.getPixels(bg, 0, w, 0, y, w, 1);
            for (int x = 0; x < w; x++) if (row[x] == bg[x]) row[x] = 0;
            paint.setPixels(row, 0, w, 0, y, w, 1);
        }
    }

    /** Bounding box of non-white pixels, or null when blank. */
    private static Rect content(Bitmap b) {
        int w = b.getWidth(), h = b.getHeight();
        int[] row = new int[w];
        int left = w, top = -1, right = -1, bottom = -1;
        for (int y = 0; y < h; y++) {
            b.getPixels(row, 0, w, 0, y, w, 1);
            for (int x = 0; x < w; x++) {
                if (row[x] == Color.WHITE) continue;
                if (top < 0) top = y;
                bottom = y;
                left = Math.min(left, x);
                right = Math.max(right, x);
            }
        }
        return right < 0 ? null : new Rect(left, top, right + 1, bottom + 1);
    }

    /** Keeps the newest KEEP unstarred drawings; starred ones are never removed. */
    private void prune() {
        int kept = 0;
        for (File f : thumbs()) {
            String id = idOf(f);
            if (file(id, ".star").exists()) continue;
            if (++kept > KEEP) deleteNow(id);
        }
    }

    private void deleteNow(String id) {
        for (String s : SUFFIXES) file(id, s).delete();
    }

    private File[] thumbs() {
        File[] fs = dir.listFiles((d, n) -> n.endsWith("_t.png"));
        if (fs == null) return new File[0];
        Arrays.sort(fs, (a, b) -> {
            int c = Long.compare(b.lastModified(), a.lastModified());
            return c != 0 ? c : b.getName().compareTo(a.getName());
        });
        return fs;
    }

    private static String idOf(File thumb) {
        String n = thumb.getName();
        return n.substring(0, n.length() - "_t.png".length());
    }

    private File file(String id, String suffix) {
        return new File(dir, id + suffix);
    }
}
