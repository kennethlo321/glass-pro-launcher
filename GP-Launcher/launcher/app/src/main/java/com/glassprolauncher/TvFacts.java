package com.glassprolauncher;

import android.app.ActivityManager;
import android.content.Context;
import android.os.Environment;
import android.os.StatFs;
import android.os.SystemClock;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * What a widget may show about the TV itself, under the address "tv:". Only what any app may read without a permission:
 * the use of the processor and its temperature aren't among it since Android 8. Nothing of it leaves the TV by itself.
 */
final class TvFacts {

    static JSONObject read(Context c, long now, String[] units) {
        ActivityManager.MemoryInfo ram = new ActivityManager.MemoryInfo();
        ActivityManager am = (ActivityManager) c.getSystemService(Context.ACTIVITY_SERVICE);
        if (am != null) am.getMemoryInfo(ram);
        StatFs disk = new StatFs(Environment.getDataDirectory().getPath());
        return json(ram.totalMem, ram.availMem, disk.getTotalBytes(), disk.getAvailableBytes(), SystemClock.elapsedRealtime(), now, units);
    }

    /** RAM in units of 1,024, storage in units of 1,000, as Android's own settings count them. */
    static JSONObject json(long ram, long ramFree, long disk, long diskFree, long on, long now, String[] units) {
        long min = on / 60_000, hours = min / 60;
        try {
            return new JSONObject().put("ram", part(ram, ramFree, 1 << 30)).put("storage", part(disk, diskFree, 1e9))
                    .put("on", new JSONObject().put("since", String.valueOf(now - on)).put("hours", hours).put("days", hours / 24)
                            .put("text", hours >= 24 ? Cards.count(hours / 24, Cards.DAYS, units) + " " + Cards.count(hours % 24, Cards.HOURS, units)
                                    : (hours > 0 ? Cards.count(hours, Cards.HOURS, units) + " " : "") + Cards.count(min % 60, Cards.MINUTES, units)));
        } catch (JSONException e) {
            return new JSONObject();
        }
    }

    private static JSONObject part(long all, long free, double gb) throws JSONException {
        long percent = all <= 0 ? 0 : Math.round(100d * free / all);
        return new JSONObject().put("total_gb", tenths(all / gb)).put("free_gb", tenths(free / gb)).put("used_gb", tenths((all - free) / gb))
                .put("free_percent", percent).put("used_percent", 100 - percent);
    }

    private static double tenths(double v) {
        return Math.round(v * 10) / 10d;
    }

    private TvFacts() {}
}
