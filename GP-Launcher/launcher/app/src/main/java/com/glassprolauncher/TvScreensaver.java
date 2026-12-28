package com.glassprolauncher;

import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.provider.Settings;
import android.util.Log;

/**
 * Makes the koi pond (PondDream) the TV's own screensaver while it is on in Settings › Screensaver, and gives the TV
 * the one it had back when it is turned off. Without this the TV's own (Google TV's Ambient mode) took over from the
 * pond after a while. Needs setUp's WRITE_SECURE_SETTINGS. With Glass uninstalled, Android goes back to its default.
 * From Android 14 only: Android 11 opens a screensaver's screen in the app's main process whatever process its service
 * is in, which crashes with the pond in its own. There the pond holds the screen instead (holdFor).
 */
final class TvScreensaver {

    private static final String COMPONENTS = "screensaver_components";
    private static final String DEFAULT = "screensaver_default_component";

    static final boolean SUPPORTED = Build.VERSION.SDK_INT >= 34;

    static final int LEAVE = 0, TAKE = 1, GIVE_BACK = 2;

    private TvScreensaver() { }

    /**
     * What to do with the TV's choice. tookBefore: the pond was already made the TV's screensaver once; if it no longer
     * is, someone chose another in the TV's settings, and that stays until the pond is chosen again here (chosen).
     * A TV whose own screensaver is off is left alone: nothing takes over from the pond there.
     */
    static int decide(boolean pondOn, boolean tvSaverOn, boolean ours, boolean tookBefore, boolean chosen) {
        if (!pondOn) return ours ? GIVE_BACK : LEAVE;
        if (ours || !tvSaverOn) return LEAVE;
        return tookBefore && !chosen ? LEAVE : TAKE;
    }

    /** Main process. chosen: the owner has just picked the pond's time, or turned it off. */
    static void sync(Context context, boolean chosen) {
        if (!SUPPORTED) return;
        if (context.checkSelfPermission(android.Manifest.permission.WRITE_SECURE_SETTINGS)
                != PackageManager.PERMISSION_GRANTED) return;
        ContentResolver cr = context.getContentResolver();
        SharedPreferences prefs = context.getSharedPreferences("tv_screensaver", Context.MODE_PRIVATE);
        try {
            String now = Settings.Secure.getString(cr, COMPONENTS);
            boolean pondOn = HomeButtonService.pondAfter(context) > 0;
            if (pondOn && !Savers.ready(context)) return; // once it is downloaded
            switch (decide(pondOn, HomeButtonService.tvScreensaverAfter(context) > 0, isPond(context, now),
                    prefs.getBoolean("took", false), chosen)) {
                case TAKE:
                    prefs.edit().putBoolean("took", true).putString("before", now).apply();
                    Settings.Secure.putString(cr, COMPONENTS, pond(context).flattenToShortString());
                    Log.i("Screensaver", "the pond is the TV's screensaver now, instead of " + now);
                    break;
                case GIVE_BACK:
                    String before = prefs.getString("before", null);
                    Settings.Secure.putString(cr, COMPONENTS,
                            before != null ? before : Settings.Secure.getString(cr, DEFAULT));
                    Log.i("Screensaver", "the TV has its own screensaver back: " + before);
                    break;
                default:
            }
            if (!pondOn) prefs.edit().clear().apply();
        } catch (RuntimeException e) {
            Log.w("Screensaver", "the TV keeps its own screensaver", e);
        }
    }

    /**
     * How long Glass's own pond (ScreensaverActivity) keeps the screen on, in ms; 0 = as long as it is there. The time
     * the TV would stay awake by itself: then it sleeps, or the pond carries on as the TV's screensaver. Where it can't
     * be that and the TV has another, letting go would only bring that one up instead: held until the TV's sleep time,
     * if it has one.
     */
    static long holdFor(boolean canBeTvs, boolean tvSaverOn, long screenOffAfter, long sleepAfter) {
        if (canBeTvs || !tvSaverOn) return screenOffAfter;
        return sleepAfter > 0 ? Math.max(screenOffAfter, sleepAfter) : 0;
    }

    /**
     * The TV's sleep time is what ended holdFor. Letting go of the screen starts Android's count anew, with the TV's own
     * screensaver in between: the TV has to be put to sleep right then instead (HomeButtonService.sleep).
     */
    static boolean sleepsAfterHold(Context context) {
        try {
            return !SUPPORTED && HomeButtonService.tvScreensaverAfter(context) > 0
                    && Settings.Secure.getLong(context.getContentResolver(), "sleep_timeout", -1) > 0;
        } catch (RuntimeException e) {
            return false;
        }
    }

    static long holdFor(Context context) {
        ContentResolver cr = context.getContentResolver();
        long screenOff = Settings.System.getLong(cr, Settings.System.SCREEN_OFF_TIMEOUT, 15 * 60_000L);
        try {
            return holdFor(SUPPORTED, HomeButtonService.tvScreensaverAfter(context) > 0, screenOff,
                    Settings.Secure.getLong(cr, "sleep_timeout", -1));
        } catch (RuntimeException e) {
            return screenOff;
        }
    }

    /** The pond is what the TV starts by itself when its own time is up. */
    static boolean isPond(Context context) {
        if (!SUPPORTED) return false;
        try {
            return isPond(context, Settings.Secure.getString(context.getContentResolver(), COMPONENTS));
        } catch (RuntimeException e) {
            return false;
        }
    }

    private static boolean isPond(Context context, String components) {
        return components != null && pond(context).equals(ComponentName.unflattenFromString(first(components)));
    }

    /** The setting may be a list ("a/b,c/d"); Android starts the first. */
    static String first(String components) {
        int comma = components.indexOf(',');
        return comma < 0 ? components : components.substring(0, comma);
    }

    private static ComponentName pond(Context context) {
        return new ComponentName(context, PondDream.class);
    }
}
