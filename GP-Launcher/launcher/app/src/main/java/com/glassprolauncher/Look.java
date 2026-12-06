package com.glassprolauncher;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.PorterDuff;
import android.graphics.SurfaceTexture;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.os.Handler;
import android.os.Looper;
import android.view.Surface;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * The home screen's background and glass (Advanced Settings): picture or looping video, frosted
 * panels, the dock glow and the effects resolution. Everything here falls back to the plain look
 * on any failure (a picture that won't decode, a video that won't play, memory running short), so a
 * background can make the home screen plainer but never stop it.
 */
final class Look {

    private final Activity activity;
    private final View root;
    private final ImageView wallpaper;
    private final FrameLayout videoHolder;
    private final View videoDim, glow;
    private final Handler main = new Handler(Looper.getMainLooper());
    /** Its own thread: decoding a 4K picture must not hold up app loading on Glass's io thread. */
    private final ExecutorService work = Executors.newSingleThreadExecutor();
    private final FrostDrawable.Source frostSource = new FrostDrawable.Source();
    private final float density;

    /** The panels that turn frosted, with the background they had before. */
    private final List<View> frostViews = new ArrayList<>();
    private final List<Drawable> plainBackgrounds = new ArrayList<>();
    private final List<float[]> frostStyles = new ArrayList<>(); // radius dp, tint, stroke, stroke width dp, clear tint

    private String loadedKey = "";
    private boolean started;
    private boolean frostOn, liveFrost;
    private TextureView videoView;
    private MediaPlayer player;
    private Bitmap liveGrab, liveA, liveB;
    private boolean liveBusy;

    Look(Activity activity, View root, ImageView wallpaper, FrameLayout videoHolder, View videoDim, View glow) {
        this.activity = activity;
        this.root = root;
        this.wallpaper = wallpaper;
        this.videoHolder = videoHolder;
        this.videoDim = videoDim;
        this.glow = glow;
        this.density = activity.getResources().getDisplayMetrics().density;
        frostSource.screen = root;
    }

    /**
     * A panel that turns frosted when frosted glass is on, and almost see-through with clear glass
     * (clearTint; 0 keeps its normal background, as menus do so their text stays readable).
     */
    void addFrostPanel(View v, float radiusDp, int tint, int stroke, float strokeDp, int clearTint) {
        frostViews.add(v);
        plainBackgrounds.add(v.getBackground());
        frostStyles.add(new float[] {radiusDp, tint, stroke, strokeDp, clearTint});
    }

    private static final int CLEAR_STROKE = 0x40FFFFFF;
    private boolean clearOn;

    /** Clear glass is showing (the home screen adds shadows to text and the focus frame). */
    boolean clear() {
        return clearOn;
    }

    /** Re-reads the settings and files; only what changed is reloaded. force: reload the background even if it looks the same. */
    void apply(boolean force) {
        File files = activity.getFilesDir();
        Advanced adv = Advanced.load(files);
        DeviceTier.Specs specs = DeviceTier.read(activity);
        String tier = DeviceTier.effective(adv, specs, DeviceTier.Measured.load(files));
        File video = Background.video(files), picture = Background.picture(files);
        boolean custom = video != null || picture != null;

        glow.setVisibility(adv.glowOn(custom) ? View.VISIBLE : View.INVISIBLE);
        boolean wantFrost = adv.frostOn(custom);
        boolean wantClear = adv.clearOn();
        boolean wantLive = wantFrost && video != null && Background.liveFrost(tier);

        String key = (video != null ? video.getPath() + video.lastModified() + video.length() : "")
                + "|" + (picture != null ? picture.getPath() + picture.lastModified() + picture.length() : "")
                + "|" + adv.quality + "|" + wantFrost + "|" + wantLive + "|" + wantClear;
        if (!force && key.equals(loadedKey)) return;
        loadedKey = key;

        stopVideo();
        stopLive();
        frostOn = wantFrost;
        clearOn = wantClear;
        liveFrost = wantLive;
        int screenW = Math.max(1, root.getWidth() > 0 ? root.getWidth() : activity.getResources().getDisplayMetrics().widthPixels);
        int screenH = Math.max(1, root.getHeight() > 0 ? root.getHeight() : activity.getResources().getDisplayMetrics().heightPixels);
        boolean saver = Advanced.QUALITY_SAVER.equals(adv.quality) && specs.uiHeight > 1080;
        int decodeW = saver ? Math.min(screenW, 1920) : screenW, decodeH = saver ? Math.min(screenH, 1080) : screenH;

        // The still: the picture itself, or the video's first frame while the video starts (and if it can't play)
        File still = Background.still(files);
        if (still == null) {
            wallpaper.setImageDrawable(null);
            wallpaper.setVisibility(View.GONE);
        } else {
            File s = still;
            work.execute(() -> {
                Bitmap bmp = Background.decode(s, decodeW, decodeH, true);
                main.post(() -> {
                    if (!key.equals(loadedKey)) {
                        if (bmp != null) bmp.recycle();
                        return;
                    }
                    wallpaper.setImageBitmap(bmp);
                    wallpaper.setColorFilter(Color.argb(Background.DIM_ALPHA, 0, 0, 0), PorterDuff.Mode.SRC_ATOP);
                    wallpaper.setVisibility(bmp == null ? View.GONE : View.VISIBLE);
                });
            });
        }

        // The frosted panels' blurred copy (made by the phone page's server; made here if it's missing)
        frostSource.blur = null;
        if (wantFrost) {
            work.execute(() -> {
                File blurFile = new File(files, Background.BLUR);
                try {
                    if (!blurFile.isFile()) Background.makeBlur(files, screenW, screenH);
                } catch (Exception ignored) {
                }
                Bitmap blur = blurFile.isFile() ? BitmapFactory.decodeFile(blurFile.getPath()) : null;
                main.post(() -> {
                    if (!key.equals(loadedKey)) return;
                    frostSource.blur = blur != null ? blur.copy(Bitmap.Config.ARGB_8888, true) : null;
                    if (blur != null) blur.recycle();
                    applyFrost(frostSource.blur != null);
                });
            });
        } else {
            applyFrost(false);
        }

        if (video != null && started) startVideo(video);
        videoDim.setVisibility(video != null ? View.VISIBLE : View.GONE);
    }

    private void applyFrost(boolean on) {
        for (int i = 0; i < frostViews.size(); i++) {
            View v = frostViews.get(i);
            float[] s = frostStyles.get(i);
            if (on) {
                v.setBackground(new FrostDrawable(v, frostSource, s[0] * density, (int) s[1], (int) s[2], s[3] * density));
            } else if (clearOn && (int) s[4] != 0) {
                GradientDrawable g = new GradientDrawable();
                g.setCornerRadius(s[0] * density);
                g.setColor((int) s[4]);
                g.setStroke(Math.max(1, Math.round(s[3] * density)), CLEAR_STROKE);
                v.setBackground(g);
            } else {
                v.setBackground(plainBackgrounds.get(i));
            }
        }
    }

    /** Panels moved (the page slid, a menu opened): their frosted part must follow. */
    void invalidateFrost() {
        if (!frostOn || frostSource.blur == null) return;
        for (View v : frostViews) v.invalidate();
    }

    void onStart() {
        started = true;
        File video = Background.video(activity.getFilesDir());
        if (video != null && player == null) startVideo(video);
    }

    void onStop() {
        started = false;
        stopVideo();
        stopLive();
    }

    void onDestroy() {
        onStop();
        work.shutdownNow();
    }

    // ---------------------------------------------------------------- video

    private void startVideo(File video) {
        stopVideo();
        videoView = new TextureView(activity);
        videoHolder.addView(videoView, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        videoHolder.setVisibility(View.VISIBLE);
        videoView.setSurfaceTextureListener(new TextureView.SurfaceTextureListener() {
            @Override public void onSurfaceTextureAvailable(SurfaceTexture st, int w, int h) { play(video, st); }
            @Override public void onSurfaceTextureSizeChanged(SurfaceTexture st, int w, int h) { fitVideo(); }
            @Override public boolean onSurfaceTextureDestroyed(SurfaceTexture st) { releasePlayer(); return true; }
            @Override public void onSurfaceTextureUpdated(SurfaceTexture st) { }
        });
    }

    private void play(File video, SurfaceTexture st) {
        releasePlayer();
        try {
            MediaPlayer p = new MediaPlayer();
            player = p;
            p.setDataSource(video.getPath());
            Surface surface = new Surface(st);
            p.setSurface(surface);
            surface.release(); // the player holds its own reference
            p.setLooping(true);
            p.setVolume(0f, 0f); // silent, and no audio focus asked: Now Playing keeps showing the real music
            p.setOnVideoSizeChangedListener((mp, w, h) -> fitVideo());
            p.setOnPreparedListener(mp -> {
                if (player != mp) return;
                mp.start();
                if (liveFrost) startLive();
            });
            p.setOnErrorListener((mp, what, extra) -> {
                // The still (the first frame) stays on screen: plainer, but the home screen carries on
                main.post(this::stopVideo);
                return true;
            });
            p.prepareAsync();
        } catch (Exception | OutOfMemoryError e) {
            stopVideo();
        }
    }

    /** Centre crop, as the picture background does. */
    private void fitVideo() {
        if (videoView == null || player == null) return;
        int vw, vh;
        try {
            vw = player.getVideoWidth();
            vh = player.getVideoHeight();
        } catch (IllegalStateException e) {
            return;
        }
        float w = videoView.getWidth(), h = videoView.getHeight();
        if (vw <= 0 || vh <= 0 || w <= 0 || h <= 0) return;
        float scale = Math.max(w / vw, h / vh);
        Matrix m = new Matrix();
        m.setScale(vw * scale / w, vh * scale / h, w / 2f, h / 2f);
        videoView.setTransform(m);
    }

    private void releasePlayer() {
        MediaPlayer p = player;
        player = null;
        if (p == null) return;
        try {
            p.stop();
        } catch (IllegalStateException ignored) {
        }
        p.release();
    }

    private void stopVideo() {
        stopLive();
        releasePlayer();
        if (videoView != null) {
            videoHolder.removeView(videoView);
            videoView = null;
        }
        videoHolder.setVisibility(View.GONE);
    }

    // ---------------------------------------------------------------- live frost (high-end TVs, video background)

    private static final long LIVE_FRAME_MS = 66; // about 15 blurs a second is plenty for a soft background

    private final Runnable liveTick = new Runnable() {
        @Override public void run() {
            if (!liveFrost || videoView == null || player == null) return;
            main.postDelayed(this, LIVE_FRAME_MS);
            if (liveBusy || liveGrab == null) return;
            try {
                videoView.getBitmap(liveGrab);
            } catch (RuntimeException e) {
                return;
            }
            liveBusy = true;
            Bitmap target = frostSource.blur == liveA ? liveB : liveA;
            int w = liveGrab.getWidth(), h = liveGrab.getHeight();
            int[] px = new int[w * h];
            liveGrab.getPixels(px, 0, w, 0, 0, w, h);
            work.execute(() -> {
                Background.blur(px, w, h, Background.BLUR_RADIUS, Background.BLUR_PASSES);
                main.post(() -> {
                    liveBusy = false;
                    if (!liveFrost || target == null || target.isRecycled()) return;
                    target.setPixels(px, 0, w, 0, 0, w, h);
                    frostSource.blur = target;
                    invalidateFrost();
                });
            });
        }
    };

    private void startLive() {
        stopLive();
        int w = Background.BLUR_WIDTH;
        int h = Math.max(1, Math.round(w * (float) Math.max(1, root.getHeight()) / Math.max(1, root.getWidth())));
        try {
            liveGrab = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            liveA = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            liveB = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        } catch (OutOfMemoryError e) {
            return; // stays on the still's blur
        }
        main.post(liveTick);
    }

    private void stopLive() {
        main.removeCallbacks(liveTick);
        // the bitmaps are dropped, not recycled: a frame may still be drawing with one
        liveGrab = null;
        liveA = null;
        liveB = null;
        liveBusy = false;
    }
}
