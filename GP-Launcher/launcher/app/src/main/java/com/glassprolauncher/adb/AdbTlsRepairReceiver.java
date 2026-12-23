package com.glassprolauncher.adb;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import com.glassprolauncher.AdbRepair;

/**
 * Android 13+ only (never runs on Fire OS): right after an update (MY_PACKAGE_REPLACED), where Wireless Debugging is on,
 * silently allows restricted settings again, turns HomeButtonService back on and brings the home screen back (see AdbRepair).
 */
public final class AdbTlsRepairReceiver extends BroadcastReceiver {
    private static final String DONE = "REPAIR_OK";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (!Intent.ACTION_MY_PACKAGE_REPLACED.equals(intent.getAction())) return;
        Context app = context.getApplicationContext();
        if (!AdbRepair.needed(app)) return;
        String pkg = app.getPackageName(), svc = pkg + "/" + pkg + ".HomeButtonService";
        String script = "appops set " + pkg + " ACCESS_RESTRICTED_SETTINGS allow"
                + " && e=$(settings get secure enabled_accessibility_services)"
                + " && case \"$e\" in *" + svc + "*) ;;"
                + " ''|null) settings put secure enabled_accessibility_services " + svc + " ;;"
                + " *) settings put secure enabled_accessibility_services \"$e:" + svc + "\" ;; esac"
                + " && settings put secure accessibility_enabled 1"
                + " && am start -n " + pkg + "/.HomeActivity >/dev/null 2>&1"
                + " && echo " + DONE;
        PendingResult pending = goAsync();
        new Thread(() -> {
            try {
                AdbRepair.repair(app, script, DONE, 4000);
            } finally {
                pending.finish();
            }
        }, "adb-tls-post-update").start();
    }
}
