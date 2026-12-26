package com.glassprolauncher;

import android.content.Context;
import android.graphics.Color;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.webkit.WebViewAssetLoader;

import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * The koi pond itself: nagomi (screensaver/nagomi, built into assets/nagomi) in a WebView. Every start gets a new
 * random pond; its sky follows the real time of day and weather (PondWeather), and 1 in 20 ponds has a giant koi.
 * Shown by ScreensaverActivity (Glass's own idle time, "Preview now") and PondDream (the TV's screensaver), both in
 * the :pond process. Main thread only.
 */
final class Pond {

    private static final String TAG = "Screensaver";
    private static final long WEATHER_REFRESH = 15 * 60_000L;
    private static final int GIANT_ODDS = 20;
    /** The TV's screensaver taking over from the activity this soon after it carries on with the same pond. */
    private static final long SAME_POND = 10_000;

    /** The pond on screen, or the last one there was, and when that one ended (0: still there). */
    private static int lastSeed;
    private static boolean lastGiant;
    private static long lastEnded = -SAME_POND;

    final WebView view;
    private final Context context;
    private final int seed;
    private final boolean pinnedLook; // weather forced by a debug extra: no live updates
    private String shownLook; // what the pond shows now, as PondWeather.Look.toString()
    private boolean ended;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final ExecutorService io = Executors.newSingleThreadExecutor();

    /** pinned: a look to keep (null: the real sky). giant: null for the usual odds. carryOn: see SAME_POND. */
    Pond(Context context, PondWeather.Look pinned, Boolean giant, boolean carryOn) {
        this.context = context.getApplicationContext();
        Random random = new Random();
        boolean same = carryOn && (lastEnded == 0 || SystemClock.elapsedRealtime() - lastEnded < SAME_POND);
        seed = same ? lastSeed : random.nextInt(Integer.MAX_VALUE);
        boolean big = same ? lastGiant : giant != null ? giant : random.nextInt(GIANT_ODDS) == 0;
        lastSeed = seed;
        lastGiant = big;
        lastEnded = 0;
        pinnedLook = pinned != null;
        PondWeather.Look look = pinned != null ? pinned : PondWeather.current(context, seed);
        shownLook = look.toString();
        Log.i(TAG, "seed " + seed + ", " + look + (big ? ", giant koi" : ""));

        WebViewAssetLoader assets = new WebViewAssetLoader.Builder()
                .addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(context))
                .build();
        view = new WebView(context);
        view.setBackgroundColor(Color.BLACK);
        view.setAlpha(0f);
        view.setFocusable(false); // keys go to the screen it is on, which closes on any of them
        WebSettings s = view.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        view.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                WebResourceResponse asset = assets.shouldInterceptRequest(request.getUrl());
                String scheme = String.valueOf(request.getUrl().getScheme());
                if (asset != null || !scheme.startsWith("http")) return asset; // data: and the like stay in the page
                return new WebResourceResponse("text/plain", "utf-8", 403, "Forbidden", null,
                        new java.io.ByteArrayInputStream(new byte[0])); // the pond is all in the app: nothing from the network
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                // A moment for the first frames to draw, then fade the pond in from black
                view.animate().alpha(1f).setStartDelay(400).setDuration(1200).start();
            }
        });
        view.loadUrl(new Uri.Builder().scheme("https").authority(WebViewAssetLoader.DEFAULT_DOMAIN)
                .path("/assets/nagomi/index.html")
                .appendQueryParameter("seed", String.valueOf(seed))
                .appendQueryParameter("weather", look.preset)
                .appendQueryParameter("rain", look.rain ? "1" : "0")
                .appendQueryParameter("giant", big ? "1" : "0")
                .build().toString());

        if (!pinnedLook) refreshWeather.run();
    }

    /** Fetches fresh weather off the main thread and pushes the look to the pond if it changed. */
    private final Runnable refreshWeather = new Runnable() {
        @Override public void run() {
            io.execute(() -> {
                PondWeather.refresh(context);
                PondWeather.Look look = PondWeather.current(context, seed);
                main.post(() -> {
                    if (ended || look.toString().equals(shownLook)) return;
                    shownLook = look.toString();
                    Log.i(TAG, "weather now " + look);
                    view.evaluateJavascript("window.glassTv && glassTv.setWeather('" + look.preset + "', "
                            + look.rain + ")", null);
                });
            });
            main.postDelayed(this, WEATHER_REFRESH);
        }
    };

    void end() {
        if (ended) return;
        ended = true;
        if (lastSeed == seed) lastEnded = SystemClock.elapsedRealtime();
        main.removeCallbacksAndMessages(null);
        io.shutdownNow();
        if (view.getParent() instanceof android.view.ViewGroup) ((android.view.ViewGroup) view.getParent()).removeView(view);
        view.destroy();
    }
}
