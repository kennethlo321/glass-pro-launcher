package com.glassprolauncher;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;

import java.io.File;
import java.io.IOException;

/**
 * The home screen's background of the user's own: a picture (wallpaper.jpg / .png, as before) or a
 * looping video (background.mp4, with its first frame kept as background_frame.jpg). For frosted
 * glass a small, heavily blurred copy is made once (wallpaper_blur.png) and the glass panels draw
 * their part of it, so frosting costs almost nothing while the home screen is on.
 */
final class Background {

    static final String VIDEO = "background.mp4";
    static final String VIDEO_FRAME = "background_frame.jpg";
    static final String BLUR = "wallpaper_blur.png";
    static final String PICTURE = "wallpaper.jpg";
    static final String PICTURE_PNG = "wallpaper.png";

    /** The blurred copy's width; the screen-sized picture is shrunk to this before blurring. */
    static final int BLUR_WIDTH = 256;
    static final int BLUR_RADIUS = 6, BLUR_PASSES = 3;
    /** The dim laid over a picture so white text stays readable (the same as before). */
    static final int DIM_ALPHA = 115;

    /** The picture in use, or null (default background, or a video). */
    static File picture(File filesDir) {
        if (new File(filesDir, VIDEO).isFile()) return null;
        for (String name : new String[] {PICTURE, PICTURE_PNG}) {
            File f = new File(filesDir, name);
            if (f.isFile()) return f;
        }
        return null;
    }

    static File video(File filesDir) {
        File f = new File(filesDir, VIDEO);
        return f.isFile() ? f : null;
    }

    static boolean custom(File filesDir) {
        return picture(filesDir) != null || video(filesDir) != null;
    }

    /** The still the blur is made from: the picture, or the video's first frame. */
    static File still(File filesDir) {
        File p = picture(filesDir);
        if (p != null) return p;
        File frame = new File(filesDir, VIDEO_FRAME);
        return video(filesDir) != null && frame.isFile() ? frame : null;
    }

    /** Removes the user's background (picture and video): the default comes back. */
    static void clear(File filesDir) {
        for (String name : new String[] {PICTURE, PICTURE_PNG, VIDEO, VIDEO_FRAME, BLUR}) Store.delete(new File(filesDir, name));
    }

    /**
     * Decodes a picture no smaller than needed to cover width x height, or null if it can't be
     * read or memory runs short (the caller then keeps the default background).
     */
    static Bitmap decode(File file, int width, int height, boolean opaque565) {
        try {
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(file.getPath(), o);
            if (o.outWidth <= 0 || o.outHeight <= 0) return null;
            o.inSampleSize = 1;
            while (o.outWidth / (o.inSampleSize * 2) >= width && o.outHeight / (o.inSampleSize * 2) >= height) o.inSampleSize *= 2;
            o.inJustDecodeBounds = false;
            if (opaque565) o.inPreferredConfig = Bitmap.Config.RGB_565;
            return BitmapFactory.decodeFile(file.getPath(), o);
        } catch (OutOfMemoryError | RuntimeException e) {
            return null;
        }
    }

    /**
     * Makes the blurred copy of the current still for a screen of the given aspect, cropped the same
     * way the home screen crops the picture (centre crop), so each panel's part lines up with what
     * is behind it. Removes any old copy when there is no still.
     */
    static void makeBlur(File filesDir, int screenW, int screenH) throws IOException {
        File out = new File(filesDir, BLUR);
        File still = still(filesDir);
        if (still == null || screenW <= 0 || screenH <= 0) {
            Store.delete(out);
            return;
        }
        int w = BLUR_WIDTH, h = Math.max(1, Math.round(BLUR_WIDTH * (float) screenH / screenW));
        Bitmap src = decode(still, w * 2, h * 2, false);
        if (src == null) throw new IOException("can't read the background");
        Bitmap small = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(small);
        int[] crop = centerCrop(src.getWidth(), src.getHeight(), w, h);
        c.drawBitmap(src, new Rect(crop[0], crop[1], crop[2], crop[3]), new Rect(0, 0, w, h), new Paint(Paint.FILTER_BITMAP_FLAG));
        src.recycle();
        int[] px = new int[w * h];
        small.getPixels(px, 0, w, 0, 0, w, h);
        blur(px, w, h, BLUR_RADIUS, BLUR_PASSES);
        small.setPixels(px, 0, w, 0, 0, w, h);
        try {
            Store.write(out, os -> small.compress(Bitmap.CompressFormat.PNG, 100, os));
        } finally {
            small.recycle();
        }
    }

    /** The part (left, top, right, bottom) of a srcW x srcH picture that a centre crop shows in a dstW x dstH box. */
    static int[] centerCrop(int srcW, int srcH, int dstW, int dstH) {
        float scale = Math.max((float) dstW / srcW, (float) dstH / srcH);
        int cw = Math.min(srcW, Math.round(dstW / scale)), ch = Math.min(srcH, Math.round(dstH / scale));
        int x = (srcW - cw) / 2, y = (srcH - ch) / 2;
        return new int[] {x, y, x + cw, y + ch};
    }

    /** Repeated box blur (close to a Gaussian after 3 passes), in place. Pure Java, so tests can run it. */
    static void blur(int[] px, int w, int h, int radius, int passes) {
        if (radius < 1 || w < 1 || h < 1) return;
        int[] tmp = new int[px.length];
        for (int p = 0; p < passes; p++) {
            boxPass(px, tmp, w, h, radius, true);
            boxPass(tmp, px, w, h, radius, false);
        }
    }

    private static void boxPass(int[] in, int[] out, int w, int h, int r, boolean horizontal) {
        int lines = horizontal ? h : w, len = horizontal ? w : h;
        int window = 2 * r + 1;
        for (int line = 0; line < lines; line++) {
            int a = 0, rd = 0, g = 0, b = 0;
            for (int i = -r; i <= r; i++) {
                int c = in[index(line, clampIndex(i, len), w, horizontal)];
                a += c >>> 24; rd += (c >> 16) & 0xFF; g += (c >> 8) & 0xFF; b += c & 0xFF;
            }
            for (int i = 0; i < len; i++) {
                out[index(line, i, w, horizontal)] = ((a / window) << 24) | ((rd / window) << 16) | ((g / window) << 8) | (b / window);
                int add = in[index(line, clampIndex(i + r + 1, len), w, horizontal)];
                int sub = in[index(line, clampIndex(i - r, len), w, horizontal)];
                a += (add >>> 24) - (sub >>> 24);
                rd += ((add >> 16) & 0xFF) - ((sub >> 16) & 0xFF);
                g += ((add >> 8) & 0xFF) - ((sub >> 8) & 0xFF);
                b += (add & 0xFF) - (sub & 0xFF);
            }
        }
    }

    private static int index(int line, int i, int w, boolean horizontal) {
        return horizontal ? line * w + i : i * w + line;
    }

    private static int clampIndex(int i, int len) {
        return i < 0 ? 0 : i >= len ? len - 1 : i;
    }

    /**
     * Frosted glass that follows a moving (video) background. High-tier TVs always (blurred on the
     * GPU from Android 12, on the CPU before that); mid-tier TVs only with the GPU blur, which costs
     * them almost no CPU. Entry-tier TVs keep the first frame's blur.
     */
    static boolean liveFrost(String tier, int sdk) {
        return DeviceTier.HIGH.equals(tier) || DeviceTier.MID.equals(tier) && gpuBlur(sdk);
    }

    /** Android 12 (API 31) added RenderEffect, which lets the GPU blur the frame. */
    static boolean gpuBlur(int sdk) {
        return sdk >= 31;
    }

    /** Whether the CPU blur may stand in when the GPU one can't start: high tier only, as before Android 12. */
    static boolean cpuLiveFrost(String tier) {
        return DeviceTier.HIGH.equals(tier);
    }

    /**
     * The GPU blur's radius, matched to the CPU blur: BLUR_PASSES box blurs of BLUR_RADIUS are close to a
     * Gaussian with this sigma, and Android turns a radius r into sigma = 0.57735 r + 0.5.
     */
    static float gpuBlurRadius() {
        int width = 2 * BLUR_RADIUS + 1;
        double sigma = Math.sqrt(BLUR_PASSES * (width * width - 1) / 12.0);
        return (float) ((sigma - 0.5) / 0.57735);
    }

    private Background() {}
}
