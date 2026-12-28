package com.glassprolauncher;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import java.io.IOException;

/**
 * Applies, in the main process, the phone page's changes that live in the main process's own
 * preferences (language, screensaver idle time, daily update checks) or files it alone writes (the measured tier).
 * Not exported: only Glass's own processes can send it anything. Values are checked again here.
 */
public class ApplyReceiver extends BroadcastReceiver {

    static final String ACTION_PREFS = "com.glassprolauncher.APPLY_PREFS";
    static final String ACTION_ACCEPT_TIER = "com.glassprolauncher.ACCEPT_TIER";
    /** From the pond's process: the TV's own sleep time has come (TvScreensaver.sleepsAfterHold). */
    static final String ACTION_SLEEP = "com.glassprolauncher.SLEEP";

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        String what = "settings";
        if (ACTION_PREFS.equals(action)) {
            int minutes = intent.getIntExtra("screensaver", -1);
            int custom = intent.getIntExtra("screensaverCustom", 0);
            if (HomeButtonService.isScreensaverChoice(minutes) || minutes == HomeButtonService.CUSTOM
                    && (custom > 0 || HomeButtonService.customSeconds(context) > 0)) {
                HomeButtonService.setScreensaver(context, minutes, custom);
            }
            if (intent.getBooleanExtra("screensaverRemove", false)) Savers.remove(context);
            String saver = intent.getStringExtra("saver");
            if (saver != null) Savers.choose(context, saver, null);
            if (intent.hasExtra("whatsNew")) ReleaseNotes.setShowAfterUpdate(context, intent.getBooleanExtra("whatsNew", true));
            if (intent.hasExtra("updates")) {
                Updater.setEnabled(context, intent.getBooleanExtra("updates", true));
                what = "updates"; // the home screen shows or hides its update dot, and checks if switched on
            }
            String tag = intent.getStringExtra("language");
            if (tag != null && !tag.equals(Lang.get(context))) {
                for (String[] l : Lang.LANGUAGES) {
                    if (l[0].equals(tag)) {
                        Lang.set(context, tag);
                        what = "language";
                    }
                }
            }
        } else if (ACTION_ACCEPT_TIER.equals(action)) {
            DeviceTier.Measured m = DeviceTier.Measured.load(context.getFilesDir());
            if (m.suggestion != null) {
                m.tier = m.suggestion;
                m.suggestion = null;
                try {
                    m.save(context.getFilesDir());
                } catch (IOException ignored) {
                }
            }
        } else {
            if (ACTION_SLEEP.equals(action)) HomeButtonService.sleep();
            return;
        }
        context.sendBroadcast(new Intent(WebService.ACTION_CHANGED).setPackage(context.getPackageName()).putExtra("what", what));
    }
}
