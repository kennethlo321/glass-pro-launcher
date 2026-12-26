package com.glassprolauncher;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

/**
 * After a restart. Fire OS 6: starts HomeKeeper in case the notification listener (which normally starts it
 * earlier in the boot) wasn't bound. TVs other than Fire TV: some makers' TVs leave the Home button service off
 * though it is switched on; Glass switches it off and on then. Where the service is up, nothing happens.
 */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (!Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) return;
        HomeKeeper.start(context);
        if (HomeButtonService.isRunning() || !HomeButtonService.onOtherTv(context)) return;
        HomeButtonService.ensureRunning(context);
        // Kept going until it's up: a process with nothing to do may be frozen before the repair's turn comes
        PendingResult result = goAsync();
        Handler main = new Handler(Looper.getMainLooper());
        long until = SystemClock.uptimeMillis() + WAIT;
        main.post(new Runnable() {
            @Override public void run() {
                boolean over = HomeButtonService.isRunning() || SystemClock.uptimeMillis() > until;
                if (over && !HomeButtonService.isSwitchingOn()) result.finish(); // not while the service is out of the list
                else main.postDelayed(this, 500);
            }
        });
    }

    /** Less than the 10 s Android gives a receiver. */
    private static final long WAIT = 8_500;
}
