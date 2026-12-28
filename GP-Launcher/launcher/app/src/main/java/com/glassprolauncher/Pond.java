package com.glassprolauncher;

import android.content.Context;
import android.graphics.Color;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.ViewGroup;
import android.webkit.ConsoleMessage;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * The screensaver on this TV (Savers) in a WebView: one web page, with everything in it. It gets a seed, so every start
 * is another, the real time of day and weather (PondWeather), and 1 in 20 times "giant": the koi pond (screensaver/nagomi)
 * makes a pond, a sky and a giant koi of them. It never reaches the network, and starts afresh every RENEW: whatever
 * memory a page doesn't give back is free again then.
 * Shown by ScreensaverActivity (Glass's own idle time, "Preview now") and PondDream (the TV's screensaver), both in
 * the :pond process. Main thread only.
 */
final class Pond {

    private static final String TAG = "Screensaver";
    private static final long WEATHER_REFRESH = 15 * 60_000L;
    private static final int GIANT_ODDS = 20;
    private static final long RENEW = 2 * 3600_000L;
    /** The TV's screensaver taking over from the activity this soon after it carries on with the same pond. */
    private static final long SAME_POND = 10_000;

    /** The pond on screen, or the last one there was, and when that one ended (0: still there). */
    private static int lastSeed;
    private static boolean lastGiant;
    private static long lastEnded = -SAME_POND;

    final FrameLayout view;
    private WebView web;
    private final Context context;
    private final File page;
    /** The web engine gave up (out of memory): the screen this is on closes. */
    private final Runnable gone;
    private Trial trial;
    private int seed;
    private final boolean pinnedLook; // weather forced by a debug extra: no live updates
    private PondWeather.Look shown; // what it shows now
    private boolean ended;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final ExecutorService io = Executors.newSingleThreadExecutor();

    /** pinned: a look to keep (null: the real sky). giant: null for the usual odds. carryOn: see SAME_POND. trial: a page being tried. */
    Pond(Context context, PondWeather.Look pinned, Boolean giant, boolean carryOn, boolean trial, Runnable gone) {
        this.context = context.getApplicationContext();
        this.gone = gone;
        page = trial ? Savers.file(context.getFilesDir(), Savers.TRIAL) : Savers.kept(context.getFilesDir());
        this.trial = trial ? new Trial() : null;
        if (page == null || !page.isFile()) throw new IllegalStateException("no screensaver on this TV");
        view = new FrameLayout(context);
        view.setBackgroundColor(Color.BLACK);
        Random random = new Random();
        boolean same = carryOn && (lastEnded == 0 || SystemClock.elapsedRealtime() - lastEnded < SAME_POND);
        seed = same ? lastSeed : random.nextInt(Integer.MAX_VALUE);
        boolean big = same ? lastGiant : giant != null ? giant : random.nextInt(GIANT_ODDS) == 0;
        pinnedLook = pinned != null;
        open(context, pinned, big);
        if (!pinnedLook) refreshWeather.run();
        main.postDelayed(renew, RENEW);
    }

    /** Another one in its place, through black. */
    private final Runnable renew = new Runnable() {
        @Override public void run() {
            main.postDelayed(this, RENEW);
            WebView old = web;
            old.animate().alpha(0f).setStartDelay(0).setDuration(1200).withEndAction(() -> {
                if (ended) return;
                view.removeView(old);
                old.destroy();
                Random random = new Random();
                seed = random.nextInt(Integer.MAX_VALUE);
                open(view.getContext(), pinnedLook ? shown : null, random.nextInt(GIANT_ODDS) == 0);
            }).start();
        }
    };

    private void open(Context context, PondWeather.Look pinned, boolean big) {
        lastSeed = seed;
        lastGiant = big;
        lastEnded = 0;
        PondWeather.Look look = pinned != null ? pinned : PondWeather.current(context, seed);
        shown = look;
        Log.i(TAG, Savers.id(page) + ", seed " + seed + ", " + look + (big ? ", giant koi" : ""));

        String host = Savers.id(page) + ".invalid"; // no such site: answered here
        WebView web = this.web = new WebView(context);
        web.setBackgroundColor(Color.BLACK);
        web.setAlpha(0f);
        web.setFocusable(false); // keys go to the screen it is on, which closes on any of them
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setCacheMode(WebSettings.LOAD_NO_CACHE); // and no storage of its own: nothing of it stays on the TV
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        web.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                Uri at = request.getUrl();
                if (!String.valueOf(at.getScheme()).startsWith("http")) return null; // data: and the like stay in the page
                if (host.equals(at.getHost()) && "/".equals(at.getPath())) try {
                    return new WebResourceResponse("text/html", "utf-8", 200, "OK",
                            Collections.singletonMap("Content-Security-Policy", ONLY_ITSELF), Savers.page(page));
                } catch (IOException e) {
                    Log.w(TAG, "can't be read", e);
                }
                return new WebResourceResponse("text/plain", "utf-8", 403, "Forbidden", null,
                        new ByteArrayInputStream(new byte[0])); // nothing from the network
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return true; // it stays on its own page
            }

            @android.annotation.TargetApi(26)
            @Override
            public boolean onRenderProcessGone(WebView view, RenderProcessGoneDetail detail) {
                Log.w(TAG, "the web engine is gone" + (detail.didCrash() ? ": it crashed" : ": out of memory"));
                if (trial != null) trial.say(detail.didCrash() ? "The page made the web engine crash." : "The page used up the TV's memory.");
                main.post(gone);
                return true; // without this Android ends the whole process
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                // A moment for the first frames to draw, then fade the pond in from black
                view.animate().alpha(1f).setStartDelay(400).setDuration(1200).start();
            }
        });
        if (trial != null) trial.watch(web);
        view.addView(web, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        web.loadUrl(new Uri.Builder().scheme("https").authority(host).path("/")
                .appendQueryParameter("seed", String.valueOf(seed))
                .appendQueryParameter("weather", look.preset)
                .appendQueryParameter("rain", look.rain ? "1" : "0")
                .appendQueryParameter("giant", big ? "1" : "0")
                .appendQueryParameter("h24", android.text.format.DateFormat.is24HourFormat(context) ? "1" : "0")
                .appendQueryParameter("lang", Lang.get(context))
                .build().toString());
    }

    /** Scripts and pictures of its own, no address at all: also for what shouldInterceptRequest isn't asked about (sockets). */
    private static final String ONLY_ITSELF = "default-src 'unsafe-inline' 'unsafe-eval' data: blob:; form-action 'none'";

    /** Fetches fresh weather off the main thread and pushes the look to the pond if it changed. */
    private final Runnable refreshWeather = new Runnable() {
        @Override public void run() {
            io.execute(() -> {
                PondWeather.refresh(context);
                PondWeather.Look look = PondWeather.current(context, seed);
                main.post(() -> {
                    if (ended || look.toString().equals(shown.toString())) return;
                    shown = look;
                    Log.i(TAG, "weather now " + look);
                    web.evaluateJavascript("window.glassTv && glassTv.setWeather('" + look.preset + "', "
                            + look.rain + ")", null);
                });
            });
            main.postDelayed(this, WEATHER_REFRESH);
        }
    };

    /** A page the owner has just pasted: what goes wrong in it, and how smoothly it runs on this TV, for the AI to mend. */
    private final class Trial {
        private final java.util.LinkedHashSet<String> errors = new java.util.LinkedHashSet<>();
        private int fps = -1;

        void say(String error) {
            if (errors.size() < 8) errors.add(error.length() > 300 ? error.substring(0, 300) : error);
        }

        void watch(WebView web) {
            web.setWebChromeClient(new WebChromeClient() {
                @Override
                public boolean onConsoleMessage(ConsoleMessage m) {
                    if (trial == Trial.this && m.messageLevel() == ConsoleMessage.MessageLevel.ERROR) say("line " + m.lineNumber() + ": " + m.message());
                    return true;
                }
            });
            main.postDelayed(() -> web.evaluateJavascript("(function f(){window.__pictures=(window.__pictures||0)+1;requestAnimationFrame(f)})()", null), 5000);
            main.postDelayed(() -> web.evaluateJavascript("window.__pictures", n -> {
                try {
                    fps = Math.round(Integer.parseInt(n) / 4f);
                } catch (NumberFormatException ignored) { // the page is stuck
                }
                if (!ended && trial == this) report();
            }), 9000);
        }

        void report() {
            try {
                Savers.endTrial(context.getFilesDir(), new org.json.JSONObject().put("fps", fps).put("errors", new org.json.JSONArray(errors)));
            } catch (org.json.JSONException ignored) {
            }
        }
    }

    /** Ends for another page to try, whose file is already where this one's was. */
    void giveWay() {
        trial = null;
        end();
    }

    void end() {
        if (ended) return;
        ended = true;
        if (trial != null) {
            trial.report();
            Store.delete(page);
        }
        if (lastSeed == seed) lastEnded = SystemClock.elapsedRealtime();
        main.removeCallbacksAndMessages(null);
        io.shutdownNow();
        web.animate().cancel();
        view.removeAllViews();
        web.destroy();
        if (view.getParent() instanceof ViewGroup) ((ViewGroup) view.getParent()).removeView(view);
    }
}
