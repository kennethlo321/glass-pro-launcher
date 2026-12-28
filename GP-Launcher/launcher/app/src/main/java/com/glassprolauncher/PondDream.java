package com.glassprolauncher;

import android.annotation.TargetApi;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.service.dreams.DreamService;
import android.util.Log;

/**
 * The koi pond as the TV's own screensaver (TvScreensaver chooses it), so nothing else takes over from it and the TV
 * still goes to sleep when it is set to. Any key closes it: Android ends a screensaver that isn't interactive itself.
 */
@TargetApi(34) // the only versions it is switched on for: res/values-v34/pond.xml
public class PondDream extends DreamService {

    private static final String CLOSE = "com.glassprolauncher.CLOSE_POND";

    private Pond pond;
    private final BroadcastReceiver close = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) { wakeUp(); }
    };
    private boolean listening;

    /**
     * Home was pressed. HomeButtonService keeps that key from Android, so Android doesn't end the screensaver for it:
     * the home screen came up behind the pond. Nothing hears this while the pond isn't on screen.
     */
    static void close(Context context) {
        context.sendBroadcast(new Intent(CLOSE).setPackage(context.getPackageName())
                .addFlags(Intent.FLAG_RECEIVER_REGISTERED_ONLY | Intent.FLAG_RECEIVER_FOREGROUND));
    }

    @Override
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        setInteractive(false);
        setFullscreen(true);
        registerReceiver(close, new IntentFilter(CLOSE), Context.RECEIVER_NOT_EXPORTED);
        listening = true;
        try {
            pond = new Pond(this, null, null, true, false, this::finish);
            setContentView(pond.view);
        } catch (RuntimeException e) { // no WebView just now (it is being updated)
            Log.w("Screensaver", "no pond", e);
            finish();
        }
    }

    @Override
    public void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (listening) unregisterReceiver(close);
        listening = false;
        if (pond != null) pond.end();
        pond = null;
    }
}
