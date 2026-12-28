package com.glassprolauncher;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;

/**
 * The koi pond (Pond) as a screen of Glass's own. Any key closes it.
 *
 * Started by HomeButtonService after the idle time set in Glass's Settings menu, by
 * "Preview now", or on demand from the Koi Pond tile (Glass's grid) or entry (Fire TV's Your Apps). Debug extras for screenshots: --es weather moonlight --ez rain true --ez giant true.
 * Where the TV has a screensaver of its own, PondDream carries on from here, or this holds the screen (TvScreensaver).
 *
 * Runs in its own process (":pond", see the manifest) so the WebView never loads into the process
 * of HomeButtonService. Nothing here may rely on static state shared with the rest of Glass.
 */
public class ScreensaverActivity extends Activity {

    static void start(Context context) {
        context.startActivity(new Intent(context, ScreensaverActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    }

    /** Shows a page the owner has just pasted (Savers.TRIAL), and notes how it goes. */
    static void trial(Context context) {
        context.startActivity(new Intent(context, ScreensaverActivity.class).putExtra(Savers.TRIAL, true)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    }

    private Pond pond;
    private final Handler main = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        long hold = TvScreensaver.holdFor(this);
        if (hold > 0) main.postDelayed(() -> {
            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            if (TvScreensaver.sleepsAfterHold(this)) {
                sendBroadcast(new Intent(ApplyReceiver.ACTION_SLEEP).setClass(this, ApplyReceiver.class));
            }
        }, hold);

        show(getIntent());
    }

    /** Another page to try while one is on screen: that takes its place. */
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if (!intent.getBooleanExtra(Savers.TRIAL, false)) return;
        if (pond != null) pond.giveWay();
        pond = null;
        show(intent);
    }

    private void show(Intent in) {
        PondWeather.Look look = in.hasExtra("weather")
                ? new PondWeather.Look(in.getStringExtra("weather"), in.getBooleanExtra("rain", false)) : null;
        try {
            pond = new Pond(this, look, in.hasExtra("giant") ? in.getBooleanExtra("giant", false) : null, false,
                    in.getBooleanExtra(Savers.TRIAL, false), this::finish);
            setContentView(pond.view);
        } catch (RuntimeException e) { // no WebView just now (it is being updated)
            Log.w("Screensaver", "no pond", e);
            finish();
        }
    }

    /** Key whose press started here; -1 until one does. */
    private int pressedKey = -1;

    /**
     * Any key closes it. Down is swallowed and the close happens on up, so the app behind never sees half a press.
     * Only an up whose down came here counts: opened from a tile, the tail of that Select press must not close it.
     */
    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        if (event.getAction() == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0) pressedKey = event.getKeyCode();
        else if (event.getAction() == KeyEvent.ACTION_UP && event.getKeyCode() == pressedKey) finish();
        return true;
    }

    @Override
    protected void onStop() {
        super.onStop();
        finish(); // Home, another app or sleep: a screensaver never waits in the background
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(0, android.R.anim.fade_out);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        main.removeCallbacksAndMessages(null);
        if (pond != null) pond.end();
        pond = null;
    }
}
