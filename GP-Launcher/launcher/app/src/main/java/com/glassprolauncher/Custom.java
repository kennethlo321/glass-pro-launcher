package com.glassprolauncher;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Environment;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The user's own touches to tiles, kept in Glass's private files dir:
 * names.txt (package, tab, name), icons/&lt;package&gt;.png (a picture picked from Downloads,
 * already shrunk to tile size) and shortcuts.txt (apps listed under the Shortcuts pill).
 * Anything not set falls back to the app's own name and icon.
 */
final class Custom {

    private static final String NAMES = "names.txt";
    private static final String ICONS = "icons";
    private static final String SHORTCUTS = "shortcuts.txt";

    /** Pictures at least this much wider than tall fill the tile like a TV banner; others sit in the middle like an icon. */
    private static final float BANNER_RATIO = 1.4f;
    /** Longest side kept: a tile is 180x101dp (about 360x202px on a Fire TV), a centred icon 64dp. */
    private static final int BANNER_MAX_PX = 640, ICON_MAX_PX = 256;
    private static final List<String> PICTURE_TYPES = Arrays.asList(".png", ".jpg", ".jpeg", ".webp", ".bmp", ".gif");

    // ---------------------------------------------------------------- names

    static Map<String, String> names(Context context) {
        Map<String, String> names = new LinkedHashMap<>();
        for (String line : readLines(new File(context.getFilesDir(), NAMES))) {
            int tab = line.indexOf('\t');
            if (tab > 0 && tab < line.length() - 1) names.put(line.substring(0, tab), line.substring(tab + 1));
        }
        return names;
    }

    /** null or blank puts the app's own name back. */
    /** False when the names file could not be written (a full disk): nothing changed. */
    static boolean setName(Context context, String pkg, String name) {
        Map<String, String> names = names(context);
        name = name == null ? "" : name.replace('\t', ' ').replace('\n', ' ').trim();
        if (name.isEmpty()) names.remove(pkg); else names.put(pkg, name);
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> e : names.entrySet()) sb.append(e.getKey()).append('\t').append(e.getValue()).append('\n');
        return write(new File(context.getFilesDir(), NAMES), sb.toString());
    }

    // ---------------------------------------------------------------- icons

    private static File iconFile(Context context, String pkg) {
        return new File(new File(context.getFilesDir(), ICONS), pkg + ".png");
    }

    static boolean hasIcon(Context context, String pkg) {
        return iconFile(context, pkg).isFile();
    }

    static void clearIcon(Context context, String pkg) {
        //noinspection ResultOfMethodCallIgnored
        iconFile(context, pkg).delete();
    }

    /** Shrinks the picture to tile size and keeps it as the app's icon. Runs off the main thread. */
    static void setIcon(Context context, String pkg, File picture) throws IOException {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(picture.getPath(), bounds);
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) throw new IOException("not a picture");
        boolean banner = bounds.outWidth >= bounds.outHeight * BANNER_RATIO;
        int max = banner ? BANNER_MAX_PX : ICON_MAX_PX;
        Bitmap bmp = decodeScaled(picture, bounds, max);
        if (bmp == null) throw new IOException("not a picture");
        File out = iconFile(context, pkg);
        //noinspection ResultOfMethodCallIgnored
        out.getParentFile().mkdirs();
        File tmp = new File(out.getPath() + ".tmp");
        boolean written = false;
        try (FileOutputStream os = new FileOutputStream(tmp)) {
            // compress() reports a full disk by returning false: only a whole file may replace the old icon
            if (bmp.compress(Bitmap.CompressFormat.PNG, 100, os)) {
                os.getFD().sync();
                written = true;
            }
        } finally {
            bmp.recycle();
            //noinspection ResultOfMethodCallIgnored
            if (!written) tmp.delete();
        }
        if (!written) throw new IOException("can't save");
        if (!tmp.renameTo(out)) {
            //noinspection ResultOfMethodCallIgnored
            tmp.delete();
            throw new IOException("can't save");
        }
    }

    /** A small preview for the picker's rows, or null. Runs off the main thread. */
    static Bitmap thumbnail(File picture, int maxPx) {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(picture.getPath(), bounds);
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;
        return decodeScaled(picture, bounds, maxPx);
    }

    /** Decodes at the smallest power-of-two step still at least maxPx, then scales to fit maxPx. */
    private static Bitmap decodeScaled(File picture, BitmapFactory.Options bounds, int maxPx) {
        int longest = Math.max(bounds.outWidth, bounds.outHeight);
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = 1;
        while (longest / (opts.inSampleSize * 2) >= maxPx) opts.inSampleSize *= 2;
        Bitmap bmp;
        try {
            bmp = BitmapFactory.decodeFile(picture.getPath(), opts);
        } catch (OutOfMemoryError e) {
            return null;
        }
        if (bmp == null) return null;
        float scale = Math.min(1f, (float) maxPx / Math.max(bmp.getWidth(), bmp.getHeight()));
        if (scale >= 1f) return bmp;
        Bitmap scaled = Bitmap.createScaledBitmap(bmp,
                Math.max(1, Math.round(bmp.getWidth() * scale)), Math.max(1, Math.round(bmp.getHeight() * scale)), true);
        if (scaled != bmp) bmp.recycle();
        return scaled;
    }

    /** Pictures in the Downloads folder, newest first. Empty when there are none or Glass may not read it. */
    static List<File> downloadPictures() {
        List<File> out = new ArrayList<>();
        File[] files = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).listFiles();
        if (files == null) return out;
        for (File f : files) {
            String name = f.getName().toLowerCase(Locale.ROOT);
            int dot = name.lastIndexOf('.');
            if (f.isFile() && dot >= 0 && PICTURE_TYPES.contains(name.substring(dot))) out.add(f);
        }
        out.sort((a, b) -> Long.compare(b.lastModified(), a.lastModified()));
        return out;
    }

    /**
     * A saved icon, never larger than a tile needs. Icons Glass Pro Launcher saved itself are already
     * that size; one restored from a backup might not be, and decoding a huge one whole could run
     * the home screen out of memory at every start.
     */
    private static Bitmap readIcon(File iconFile) {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(iconFile.getPath(), bounds);
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;
        return decodeScaled(iconFile, bounds, Math.max(BANNER_MAX_PX, ICON_MAX_PX));
    }

    /** The app with the user's name and icon in place of its own. Runs off the main thread. */
    static AppInfo apply(Context context, AppInfo app, Map<String, String> names) {
        String name = names.get(app.packageName);
        File iconFile = iconFile(context, app.packageName);
        Bitmap bmp = iconFile.isFile() ? readIcon(iconFile) : null;
        if (name == null && bmp == null) return app;
        Drawable banner = app.banner, icon = app.icon;
        int glow = app.glowColor;
        if (bmp != null) {
            Drawable picture = new BitmapDrawable(context.getResources(), bmp);
            if (bmp.getWidth() >= bmp.getHeight() * BANNER_RATIO) {
                banner = picture;
            } else {
                banner = null; // a square picture shows as the icon, so the app's own banner must step aside
                icon = picture;
            }
            glow = AppLoader.sampleColor(picture);
        }
        return new AppInfo(app.packageName, name != null ? name : app.label, banner, icon, glow, app.launchIntent);
    }

    // ---------------------------------------------------------------- Shortcuts pill

    static List<String> shortcuts(Context context) {
        File file = new File(context.getFilesDir(), SHORTCUTS);
        return file.isFile() ? readLines(file) : new ArrayList<>(); // none until you add some
    }

    static boolean isShortcut(Context context, String pkg) {
        return shortcuts(context).contains(pkg);
    }

    /** Adds the app at the end of the Shortcuts pill's list, or takes it out. */
    static void setShortcut(Context context, String pkg, boolean on) {
        List<String> list = shortcuts(context);
        list.remove(pkg);
        if (on) list.add(pkg);
        StringBuilder sb = new StringBuilder();
        for (String p : list) sb.append(p).append('\n');
        write(new File(context.getFilesDir(), SHORTCUTS), sb.toString()); // an empty file = no shortcuts
    }

    // ---------------------------------------------------------------- files

    private static List<String> readLines(File file) {
        List<String> lines = new ArrayList<>();
        if (!file.isFile()) return lines;
        try (BufferedReader r = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = r.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty() && !line.startsWith("#")) lines.add(line);
            }
        } catch (IOException ignored) {
        }
        return lines;
    }

    private static boolean write(File file, String text) {
        try {
            Store.writeText(file, text); // whole or not at all: the other process may be reading it
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    private Custom() {}
}
