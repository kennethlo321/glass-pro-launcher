package com.glassprolauncher;

import android.accessibilityservice.AccessibilityService;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.AudioManager;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.provider.Settings;
import android.view.KeyEvent;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;

import java.util.List;

/**
 * Fire OS protects its launcher, so it can't be disabled and stays the system
 * home. This service makes Glass the effective home screen instead:
 *  - the remote's Home button is consumed and opens Glass;
 *  - whenever the Amazon launcher comes to the front anyway (after boot, or when
 *    an app exits), Glass is brought straight back on top; on other TVs (Google TV, Android TV)
 *    the same is done for their stock launcher's home screen, which can't be disabled without adb either;
 *  - if that moment was missed (the service connected just after Amazon's home appeared
 *    at boot, or the screen comes on with Amazon's home still up), Glass opens then;
 *  - when Android gives up on this service, or never starts it after a restart (see ensureRunning),
 *    Glass switches it back on;
 *  - on TVs other than Fire TV it looks again a few times after boot, when their home can come up late.
 *  - every key press re-arms the screensaver's idle timer (any app, not just Glass).
 * Event-driven only: it receives window changes and key events, and does
 * nothing in between.
 */
public class HomeButtonService extends AccessibilityService {

    static final String AMAZON_LAUNCHER = "com.amazon.tv.launcher";
    /** Fire OS trampoline activity that enables and launches com.amazon.tv.launcher. */
    static final String AMAZON_HOME_STARTER = "com.amazon.firehomestarter";
    private static final long RECHECK = 60_000L;
    /** A service that connects this soon after boot was racing Amazon's home to the screen. */
    private static final long BOOT_WINDOW = 3 * 60_000L;
    private static volatile HomeButtonService running;

    /** The Home button service is connected (Fire OS 6 never connects it: HomeKeeper stands in there). */
    static boolean isRunning() {
        return running != null;
    }

    /**
     * Android has the service connected right now: its own list of the services it is running, not the setting
     * that says which ones are switched on. Any of Glass's processes may ask (isRunning only knows about its own).
     */
    static boolean isBound(Context context) {
        android.view.accessibility.AccessibilityManager am =
                context.getSystemService(android.view.accessibility.AccessibilityManager.class);
        if (am == null) return false;
        for (android.accessibilityservice.AccessibilityServiceInfo info : am.getEnabledAccessibilityServiceList(
                android.accessibilityservice.AccessibilityServiceInfo.FEEDBACK_ALL_MASK)) {
            android.content.pm.ResolveInfo ri = info.getResolveInfo();
            if (ri != null && ri.serviceInfo != null && context.getPackageName().equals(ri.serviceInfo.packageName)
                    && HomeButtonService.class.getName().equals(ri.serviceInfo.name)) return true;
        }
        return false;
    }

    private final Handler handler = new Handler(Looper.getMainLooper());
    /** One launch per Home press / launcher flash: another this soon after it is left out. */
    private static final long LAUNCH_GAP = 600L;
    private long lastLaunch = -LAUNCH_GAP;
    /** The stock home screen came up on top of Glass this soon after it: tried again, but never in a loop. */
    private static final int MAX_RETRIES = 3;
    private static final long RETRY_WINDOW = 10_000L;
    private int retries;
    private long firstRetry;
    /** After boot on TVs other than Fire TV: when to look whether their home screen is what's showing after all. */
    private static final long[] BOOT_LOOKS = {5_000L, 15_000L, 30_000L};
    /**
     * Some Fire TV sticks open Fire OS's Network page by themselves at boot while Wi-Fi is still
     * connecting, and with Glass taking over from Amazon's home nothing closes it again. Only in the
     * first minutes after boot, only when the user didn't open it (see bootNetworkPage), and only a
     * few times, in case Fire OS insists.
     */
    private static final long NETWORK_PAGE_WINDOW = 2 * 60_000L;
    // Generous: a busy TV just after boot can take 6 s and more to show the page a key or the Wi-Fi pill opened
    private static final long NETWORK_PAGE_KEY_GAP = 15_000L;
    private static final int NETWORK_PAGE_MAX_COVERS = 3;
    private int networkPageCovers;
    private long lastKey = -NETWORK_PAGE_KEY_GAP;
    /** When Glass last opened a screen of any kind (HomeActivity.startActivity). */
    private static volatile long lastGlassOpen = -NETWORK_PAGE_KEY_GAP;
    /** The activity on screen before the current one, to tell Fire OS Settings › Network apart. */
    private String foregroundCls;

    static void glassOpened() {
        lastGlassOpen = SystemClock.uptimeMillis();
    }
    /** Amazon's home screen was the last screen to come up (the redirect may have missed it). */
    private boolean fireHomeOnTop;
    /**
     * Connected after a repair while the screen was off: what's on screen is unknown (no window
     * change came in while the service was gone), so the next screen-on looks at it.
     */
    private boolean screenUnknown;

    static final int SCREEN_ON_NONE = 0, SCREEN_ON_CHECK_AMAZON = 1, SCREEN_ON_OPEN_GLASS = 2;

    /**
     * What screenOn does when the TV wakes: always re-arms the screensaver from wake-up
     * (replacing any 60 s RECHECK queued while the screen was off), then decides what to show.
     */
    static int onScreenOn(boolean[] screenUnknown, boolean fireHomeOnTop, boolean visitingFireHome,
            Runnable armScreensaver) {
        armScreensaver.run();
        if (screenUnknown[0]) {
            screenUnknown[0] = false;
            return SCREEN_ON_CHECK_AMAZON;
        }
        return fireHomeOnTop && !visitingFireHome ? SCREEN_ON_OPEN_GLASS : SCREEN_ON_NONE;
    }

    private final android.content.BroadcastReceiver screenOn = new android.content.BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            boolean[] unknown = {screenUnknown};
            int action = onScreenOn(unknown, fireHomeOnTop, visitingFireHome, HomeButtonService.this::armScreensaver);
            screenUnknown = unknown[0];
            if (action == SCREEN_ON_CHECK_AMAZON) {
                handler.postDelayed(HomeButtonService.this::glassIfAmazonHome, 1_000L);
            } else if (action == SCREEN_ON_OPEN_GLASS) {
                openGlass();
            }
        }
    };

    /** Package of the activity last brought to the front, as far as window events tell. */
    private String foreground;
    /** The koi pond is the screen in front (it runs in its own process, so window events tell). */
    private boolean pondShowing;

    /**
     * Set by the "System Home" tile: the stock home screen (Amazon's on a Fire TV) is left alone until the
     * next Home press or until another app's screen opens, so it can be browsed. The stick's remote
     * doesn't always reach the key filter, and without the second way out the visit never ended.
     * In memory only, so a restart always brings Glass back.
     */
    static volatile boolean visitingFireHome;

    /** Home screens that are only there for boot or setup, never the TV's real home. */
    private static final java.util.Set<String> NOT_A_HOME = new java.util.HashSet<>(java.util.Arrays.asList(
            "com.android.settings", "com.android.tv.settings", "com.android.provision",
            "com.google.android.setupwizard", "com.google.android.tungsten.setupwraith"));

    /**
     * The TV's own home screen: Amazon's on a Fire TV; elsewhere the other installed home app
     * (Google TV, Android TV's launcher, a maker's own), preferring the one that came with the TV.
     * Null if there is none.
     */
    static ComponentName originalHome(Context context) {
        List<ComponentName> homes = stockHomes(context);
        return homes.isEmpty() ? null : homes.get(0);
    }

    /**
     * Every home screen that came with the TV: some makers have their own next to Google TV's, and either can come up.
     * Only Amazon's on a Fire TV. Where none came with the TV, the first other one installed.
     */
    private static List<ComponentName> stockHomes(Context context) {
        PackageManager pm = context.getPackageManager();
        Intent home = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME);
        List<ComponentName> system = new java.util.ArrayList<>();
        ComponentName installed = null;
        for (android.content.pm.ResolveInfo ri : pm.queryIntentActivities(home, 0)) {
            android.content.pm.ActivityInfo ai = ri.activityInfo;
            if (ai == null || ai.packageName.equals(context.getPackageName())
                    || NOT_A_HOME.contains(ai.packageName) || !ai.exported) continue;
            ComponentName c = new ComponentName(ai.packageName, ai.name);
            if (!isComponentEnabled(pm, c, ai)) continue;
            if (AMAZON_LAUNCHER.equals(ai.packageName)) return java.util.Collections.singletonList(c);
            if ((ai.applicationInfo.flags & android.content.pm.ApplicationInfo.FLAG_SYSTEM) != 0) system.add(c);
            else if (installed == null) installed = c;
        }
        if (system.isEmpty() && installed != null) system.add(installed);
        return system;
    }

    /** Runtime component state wins over the manifest default (Fire OS ships HomeActivity_vNext disabled). */
    private static boolean isComponentEnabled(PackageManager pm, ComponentName c, android.content.pm.ActivityInfo ai) {
        int state = pm.getComponentEnabledSetting(c);
        if (state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) return true;
        if (state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                || state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER
                || state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED_UNTIL_USED) return false;
        return ai.enabled;
    }

    /** Opens the TV's own home screen without the redirect bouncing it back. False if there is none. */
    static boolean visitOriginalHome(Context context) {
        ComponentName target = originalHome(context);
        if (target == null) return false;
        Intent intent = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
                .setComponent(target).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        visitingFireHome = true; // the redirect leaves it alone until Home or another app
        try {
            context.startActivity(intent);
            return true;
        } catch (ActivityNotFoundException | SecurityException e) {
            visitingFireHome = false;
            return false;
        }
    }

    /** Settings › Screensaver's times, in minutes; 0 = off. */
    static final int[] SCREENSAVER_CHOICES = {0, 2, 5, 10, 15, 30};
    /** Instead of minutes: the owner's own time (customSeconds), set on the phone page. */
    static final int CUSTOM = -2;
    /** What that time can be, in seconds: a pond sooner than that leaves no time to use the TV. */
    static final int CUSTOM_MIN = 10, CUSTOM_MAX = 24 * 60 * 60 - 1;

    /**
     * The choices that can be had: none longer than the TV's own screensaver takes (tvSaver, ms; 0 = off), as it takes
     * the screen then. The shortest is always there; a TV that is sooner still cuts it short (screensaverShown).
     */
    static List<Integer> screensaverChoices(long tvSaver) {
        List<Integer> can = new java.util.ArrayList<>();
        for (int c : SCREENSAVER_CHOICES) {
            if (tvSaver <= 0 || c <= SCREENSAVER_CHOICES[1] || c * 60_000L <= tvSaver) can.add(c);
        }
        return can;
    }

    /** Longer choices are left out because of the TV's own screensaver. */
    static boolean screensaverLimited(long tvSaver) {
        return tvSaver > 0 && tvSaver < SCREENSAVER_CHOICES[SCREENSAVER_CHOICES.length - 1] * 60_000L;
    }

    /** What a choice comes to on this TV, in minutes. */
    static int screensaverShown(int choice, long tvSaver) {
        return tvSaver > 0 && choice * 60_000L > tvSaver ? (int) Math.max(1, Math.round(tvSaver / 60_000.0)) : choice;
    }

    /** The choice, or the longest there still is when the TV's own screensaver would cut it short. */
    static int fitMinutes(int minutes, long tvSaver) {
        if (minutes == CUSTOM) return minutes; // fitCustom
        int fits = 0;
        for (int c : screensaverChoices(tvSaver)) if (c <= minutes) fits = c;
        return fits;
    }

    /** The owner's own time while it is the one chosen: no longer than the TV's own screensaver takes. */
    static int fitCustom(int minutes, int customSeconds, long tvSaver) {
        return minutes != CUSTOM || tvSaver <= 0 ? customSeconds
                : (int) Math.min(customSeconds, Math.max(CUSTOM_MIN, tvSaver / 1000));
    }

    /**
     * A time the TV's own screensaver cuts short is set to what it comes to, for good: the menus show the time that is
     * kept, and it doesn't jump back to an old choice when the TV's is turned off later. Main process.
     */
    static void fitScreensaver(Context context) {
        int minutes = screensaverMinutes(context), custom = customSeconds(context);
        long tvSaver = tvScreensaverAfter(context);
        int fits = fitMinutes(minutes, tvSaver), fitsCustom = fitCustom(minutes, custom, tvSaver);
        if (fits == minutes && fitsCustom == custom) return;
        context.getSharedPreferences("home", MODE_PRIVATE).edit()
                .putInt("screensaverMinutes", fits).putInt("screensaverCustom", fitsCustom).apply();
        SharedState.sync(context);
    }

    static boolean isScreensaverChoice(int minutes) {
        for (int c : SCREENSAVER_CHOICES) if (c == minutes) return true;
        return false;
    }

    /** The owner's own time, kept while another one is chosen; 0 = never set. */
    static int customSeconds(Context context) {
        return context.getSharedPreferences("home", MODE_PRIVATE).getInt("screensaverCustom", 0);
    }

    /** The chosen idle time in ms; 0 = off. */
    static long pondAfter(int minutes, int customSeconds) {
        return minutes == CUSTOM ? customSeconds * 1000L : Math.max(0, minutes) * 60_000L;
    }

    static long pondAfter(Context context) {
        return pondAfter(screensaverMinutes(context), customSeconds(context));
    }

    /** Idle minutes before the koi screensaver starts; 0 = off, or CUSTOM. Set in Glass's Settings menu. */
    static int screensaverMinutes(Context context) {
        return context.getSharedPreferences("home", MODE_PRIVATE).getInt("screensaverMinutes", 10);
    }

    /** How long before the TV's own screensaver the pond starts, when that would come first. */
    static final long AHEAD_OF_TV_SAVER = 5_000;
    /** The pond never starts sooner than this because of the TV's own screensaver, only when that was chosen. */
    static final long SOONEST_POND = 30_000;

    /**
     * Idle time before the pond starts, in ms; 0 = off. The chosen time (ms), or just before the TV's own
     * screensaver (Fire TV's, Android's dream) when that is on and would start sooner: it takes over the screen
     * and the pond could never show. tvSaverAfter is that screensaver's idle time in ms (0 = off or none).
     */
    static long pondDelay(long chosen, long tvSaverAfter) {
        if (chosen <= 0) return 0;
        if (tvSaverAfter <= 0 || tvSaverAfter - AHEAD_OF_TV_SAVER >= chosen) return chosen;
        return Math.min(chosen, Math.max(SOONEST_POND, tvSaverAfter - AHEAD_OF_TV_SAVER));
    }

    static long pondDelay(Context context) {
        fitScreensaver(context);
        return pondDelay(pondAfter(context), tvScreensaverAfter(context));
    }

    /**
     * The TV's own screensaver's idle time (ms) when that is why the pond comes sooner than chosen; else 0. Once the
     * pond is the TV's screensaver it comes right at that time, not before it.
     */
    static long tvSaverFirst(long chosen, long tvSaverAfter, boolean pondIsTvs) {
        if (chosen <= 0 || tvSaverAfter <= 0) return 0;
        return pondIsTvs ? tvSaverAfter < chosen ? tvSaverAfter : 0
                : pondDelay(chosen, tvSaverAfter) < chosen ? tvSaverAfter : 0;
    }

    static long tvSaverFirst(Context context, long chosen) {
        return tvSaverFirst(chosen, tvScreensaverAfter(context), TvScreensaver.isPond(context));
    }

    /**
     * After how much idle time the TV's own screensaver starts, in ms; 0 = it doesn't. Android starts its dream
     * (Fire TV's screensaver is one) when the screen would time out, if dreams are on and start on sleep;
     * Fire TV's screensaver Start Time is that time out (Never: a time out too long to matter).
     */
    static long tvScreensaverAfter(Context context) {
        ContentResolver cr = context.getContentResolver();
        try {
            if (Settings.Secure.getInt(cr, "screensaver_enabled", 1) == 0) return 0;
            if (Settings.Secure.getInt(cr, "screensaver_activate_on_sleep", 1) == 0) return 0;
            long timeout = Settings.System.getLong(cr, Settings.System.SCREEN_OFF_TIMEOUT, 0);
            return timeout > 0 && timeout < 24 * 60 * 60_000L ? timeout : 0;
        } catch (RuntimeException e) {
            return 0;
        }
    }

    /** customSeconds: 0 keeps the one set before. */
    static void setScreensaver(Context context, int minutes, int customSeconds) {
        android.content.SharedPreferences.Editor home = context.getSharedPreferences("home", MODE_PRIVATE).edit();
        if (customSeconds > 0) home.putInt("screensaverCustom", Math.max(CUSTOM_MIN, Math.min(CUSTOM_MAX, customSeconds)));
        home.putInt("screensaverMinutes", minutes).apply();
        fitScreensaver(context);
        SharedState.sync(context);
        TvScreensaver.sync(context, true);
        Savers.again();
        Savers.ensure(context);
        if (running != null) running.armScreensaver();
    }

    /** Set when Glass was just updated (or set up) and the service hadn't connected yet: open Glass once it has. */
    private static volatile boolean openAfterUpdate;

    /** Opens Glass now, or as soon as the service is on. */
    static void openWhenOn() {
        HomeButtonService service = running;
        if (service != null) service.openGlass();
        else openAfterUpdate = true;
    }
    /** This process was started by an update. */
    private static volatile boolean updated;

    /**
     * Glass was just replaced by an update. The install restarts it, and Amazon's home comes up while
     * this service is still reconnecting, so the redirect misses it: bring Glass back explicitly.
     */
    public static final class Updated extends android.content.BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (!Intent.ACTION_MY_PACKAGE_REPLACED.equals(intent.getAction())) return;
            updated = true;
            HomeButtonService service = running;
            if (service != null) service.openGlass();
            else {
                openAfterUpdate = true;
                // Until the service is back (seconds), the app used before shows. Android 9 and older let Glass
                // open itself now; newer ones refuse a start from the background, so there it isn't tried
                if (android.os.Build.VERSION.SDK_INT <= android.os.Build.VERSION_CODES.P) openNow(context);
            }
        }
    }

    /**
     * Opens Glass after an update without waiting for the service (Android 9 and older only).
     */
    private static void openNow(Context context) {
        try {
            context.startActivity(new Intent(context, HomeActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT));
        } catch (RuntimeException ignored) {
        }
    }

    // ---------------------------------------------------------------- self-repair

    /** How long a restarted Glass gives Android to bind the service by itself before repairing. */
    private static final long REPAIR_WAIT = 5_000L;
    private static final long REPAIR_MIN_GAP = 10 * 60_000L;
    private static long lastRepair = -REPAIR_MIN_GAP;
    private static boolean repairQueued;
    /** The service is out of the list for the second a repair takes: not a moment to end, nor to start another. */
    private static volatile boolean switchingOn;
    /** The same, kept on disk: should Glass be killed in that second, its next start still puts the service back. */
    private static final String SWITCHING_ON = "serviceSwitchingOn";

    static boolean isSwitchingOn() {
        return switchingOn;
    }
    /** Set while a repair switches the service back on, so it looks at the screen once connected. */
    private static boolean repaired;
    /** That repair was Glass's own doing, not asked for in Settings. */
    private static boolean repairedByItself;
    /** The restart (Android's count of them) after which the TV left the service off and Glass repaired it. */
    private static final String REPAIRED_BOOT = "serviceRepairedBoot";
    /** How long a restart asked for in Settings may take: off, on a second later, and Android binding it. */
    private static final long RESTART_WAIT = 12_000L;
    /** A service that came back with a restarted Glass is switched off and on this long after (see restarted). */
    private static final long REBIND_WAIT = 3_000L;

    /**
     * Glass was ended (not by an update or a reboot) and Android has just started it again, this service with it.
     * On Android 9-11 the service then no longer counts as one that may open a screen right after Home: Android holds
     * Glass back for 5 s at every press, until the service is switched off and on.
     */
    private static boolean restarted() {
        int sdk = android.os.Build.VERSION.SDK_INT;
        return sdk >= 28 && sdk <= 30 && !updated
                && SystemClock.elapsedRealtime() - android.os.Process.getStartElapsedRealtime() < RECHECK;
    }

    /**
     * Brings the service back after Android has given up on it. When Glass's process is killed
     * while the service is bound, Android files the service under "crashed services" and never
     * binds it again on its own: Home stops reaching Glass until the service is switched off and on.
     * (Fire OS used to do this on every WebView update; since 1.2.2 the pond's WebView runs in its
     * own process, so that no longer happens. This stays as a safety net for other kills.)
     * Glass does that itself here, if it has been granted WRITE_SECURE_SETTINGS over adb.
     * Called whenever Glass's process comes up (the notification listener is rebound right after
     * such a kill, and Glass's home screen opening). A service the owner switched off on purpose
     * (no longer in the enabled list) is left off.
     */
    static void ensureRunning(Context context) {
        Context app = context.getApplicationContext();
        Handler main = new Handler(Looper.getMainLooper());
        main.post(() -> {
            if (repairQueued || switchingOn || running != null) return;
            if (app.getSharedPreferences("home", MODE_PRIVATE).getBoolean(SWITCHING_ON, false)) {
                switchOn(app); // killed halfway last time: Android starts it now
                return;
            }
            repairQueued = true;
            main.postDelayed(() -> {
                repairQueued = false;
                if (running == null) repairedByItself = repair(app, main, false);
            }, REPAIR_WAIT);
        });
    }

    /** Off and on again because the owner asked (Settings › ADB Shell, the phone page); done hears if it came up. Main thread. */
    static void restart(Context context, java.util.function.Consumer<Boolean> done) {
        Context app = context.getApplicationContext();
        Handler main = new Handler(Looper.getMainLooper());
        if (running == null && !switchingOn && !repair(app, main, true)) {
            done.accept(false);
            return;
        }
        long until = SystemClock.uptimeMillis() + RESTART_WAIT;
        main.post(new Runnable() {
            @Override public void run() {
                if (running != null || SystemClock.uptimeMillis() > until) done.accept(running != null);
                else main.postDelayed(this, 500);
            }
        });
    }

    /** Not a Fire TV: there, Amazon's home is dealt with as it always was. */
    static boolean onOtherTv(Context context) {
        ComponentName home = originalHome(context);
        return home != null && !AMAZON_LAUNCHER.equals(home.getPackageName());
    }

    /** The TV left the service off after its last restart, and Glass put it back. */
    static boolean repairedSinceBoot(Context context) {
        int boot = bootCount(context);
        return boot > 0 && context.getSharedPreferences("home", MODE_PRIVATE).getInt(REPAIRED_BOOT, 0) == boot;
    }

    private static int bootCount(Context context) {
        return Settings.Global.getInt(context.getContentResolver(), Settings.Global.BOOT_COUNT, 0);
    }

    /** True if it began switching the service off and on. asked: by the owner, however soon after the last time. */
    private static boolean repair(Context app, Handler main, boolean asked) {
        if (app.checkSelfPermission(android.Manifest.permission.WRITE_SECURE_SETTINGS)
                != PackageManager.PERMISSION_GRANTED) return false;
        long now = SystemClock.elapsedRealtime();
        if (!asked && now - lastRepair < REPAIR_MIN_GAP) return false; // a service that keeps crashing isn't looped
        ContentResolver cr = app.getContentResolver();
        String me = new ComponentName(app, HomeButtonService.class).flattenToString();
        String enabled = Settings.Secure.getString(cr, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        if (enabled == null) return false;
        StringBuilder others = new StringBuilder();
        boolean listed = false;
        for (String s : enabled.split(":")) {
            if (s.isEmpty()) continue;
            ComponentName c = ComponentName.unflattenFromString(s);
            if (c != null && me.equals(c.flattenToString())) {
                listed = true;
            } else {
                if (others.length() > 0) others.append(':');
                others.append(s);
            }
        }
        if (!listed) return false;
        lastRepair = now;
        repaired = true;
        repairedByItself = false;
        app.getSharedPreferences("home", MODE_PRIVATE).edit().putBoolean(SWITCHING_ON, true).commit(); // on disk first
        switchingOn = true;
        try {
            // Off, then on a moment later: taking it out of the list is what clears "crashed"
            Settings.Secure.putString(cr, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES, others.toString());
            main.postDelayed(() -> switchOn(app), 1_000L);
            return true;
        } catch (SecurityException e) {
            switchingOn = false;
            app.getSharedPreferences("home", MODE_PRIVATE).edit().remove(SWITCHING_ON).apply();
            repaired = false;
            return false;
        }
    }

    /** The second half of repair: the service goes back into the list, next to whatever is in it by now. */
    private static void switchOn(Context app) {
        try {
            ContentResolver cr = app.getContentResolver();
            Settings.Secure.putString(cr, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
                    withService(Settings.Secure.getString(cr, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES),
                            new ComponentName(app, HomeButtonService.class).flattenToString()));
            Settings.Secure.putInt(cr, Settings.Secure.ACCESSIBILITY_ENABLED, 1);
            app.getSharedPreferences("home", MODE_PRIVATE).edit().remove(SWITCHING_ON).apply();
        } catch (SecurityException ignored) { // the permission was taken away meanwhile: the next start tries again
        } finally {
            switchingOn = false;
        }
    }

    static String withService(String enabled, String me) {
        if (enabled == null || enabled.isEmpty()) return me;
        return java.util.Arrays.asList(enabled.split(":")).contains(me) ? enabled : enabled + ":" + me;
    }

    /** Opens Glass if Amazon's home is what's on screen now. */
    private void glassIfAmazonHome() {
        if (visitingFireHome) return;
        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) return;
        CharSequence pkg = root.getPackageName();
        root.recycle();
        if (pkg != null && (AMAZON_LAUNCHER.contentEquals(pkg) || isOtherHome(pkg, null))) openGlass();
    }

    @Override
    protected void onServiceConnected() {
        running = this;
        TvScreensaver.sync(this, false);
        armScreensaver();
        if (android.os.Build.VERSION.SDK_INT >= 33) handler.postDelayed(() -> AdbRepair.serviceOn(this), AdbRepair.STEADY);
        registerReceiver(screenOn, new android.content.IntentFilter(Intent.ACTION_SCREEN_ON));
        android.content.IntentFilter dreamFilter = new android.content.IntentFilter(Intent.ACTION_DREAMING_STARTED);
        dreamFilter.addAction(Intent.ACTION_DREAMING_STOPPED);
        registerReceiver(dreams, dreamFilter);
        android.content.IntentFilter pkgFilter = new android.content.IntentFilter();
        pkgFilter.addAction(Intent.ACTION_PACKAGE_ADDED);
        pkgFilter.addAction(Intent.ACTION_PACKAGE_REMOVED);
        pkgFilter.addAction(Intent.ACTION_PACKAGE_CHANGED);
        pkgFilter.addAction(Intent.ACTION_PACKAGE_REPLACED);
        pkgFilter.addDataScheme("package");
        registerReceiver(packageChanged, pkgFilter);
        // At boot this service and Amazon's home start at the same moment, and when Amazon's home
        // wins there's no later window change to redirect: open Glass now instead
        boolean booting = SystemClock.elapsedRealtime() < BOOT_WINDOW;
        if (repaired && repairedByItself && booting && !updated) {
            getSharedPreferences("home", MODE_PRIVATE).edit().putInt(REPAIRED_BOOT, bootCount(this)).apply();
        }
        if (openAfterUpdate || booting) {
            openAfterUpdate = false;
            repaired = false;
            openGlass();
            if (booting && onOtherTv(this)) for (long after : BOOT_LOOKS) handler.postDelayed(this::lookAfterBoot, after);
        } else if (repaired) {
            // Back after a repair: no window change announced what's on screen meanwhile. Look now
            // if the TV is on, or at the next screen-on. (Only after a repair: switching the
            // service on by hand happens in Fire OS Settings, which shares Amazon's home's package.)
            repaired = false;
            PowerManager pm = getSystemService(PowerManager.class);
            if (pm != null && pm.isInteractive()) {
                handler.postDelayed(this::glassIfAmazonHome, 1_500L);
            } else {
                screenUnknown = true;
            }
        } else if (restarted()) {
            handler.postDelayed(() -> {
                if (restarted()) repair(getApplicationContext(), new Handler(Looper.getMainLooper()), false);
            }, REBIND_WAIT); // by then an update has said that it was one
        }
        HomeActivity.homeButtonServiceChanged(); // the light in an open Settings menu
    }

    /** The stock home screen is still what's showing, though Glass was opened at boot: open it again. */
    private void lookAfterBoot() {
        if (visitingFireHome || HomeActivity.isInFront()) return;
        if (fireHomeOnTop) openGlass();
        else if (foreground == null) glassIfAmazonHome(); // no screen has announced itself: ask what's there
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        running = null;
        AdbRepair.serviceOff(this);
        try {
            unregisterReceiver(screenOn);
            unregisterReceiver(dreams);
            unregisterReceiver(packageChanged);
        } catch (IllegalArgumentException ignored) {
            // destroyed before it connected
        }
        handler.removeCallbacksAndMessages(null);
    }

    /** Puts the TV to sleep as its own sleep time would; nothing where Android can't (before 9) or the service is off. */
    static void sleep() {
        if (running != null && android.os.Build.VERSION.SDK_INT >= 28) running.performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN);
    }

    private void armScreensaver() {
        handler.removeCallbacks(idle);
        fitScreensaver(this);
        long chosen = pondAfter(this);
        long tvSaver = tvScreensaverAfter(this);
        // The pond is the TV's own screensaver and its time is up first: the TV starts it
        if (tvSaver > 0 && tvSaver <= chosen && TvScreensaver.isPond(this)) return;
        long delay = pondDelay(chosen, tvSaver);
        if (delay > 0) handler.postDelayed(idle, delay);
    }

    /**
     * The TV's own screensaver is on, and one that isn't the pond (PondDream.close) only ends for a Home press Android
     * gets to see: kept from it, Glass came up behind the screensaver and Home seemed dead.
     */
    private boolean dreaming;
    private boolean homeIsAndroids;
    private final android.content.BroadcastReceiver dreams = new android.content.BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            dreaming = Intent.ACTION_DREAMING_STARTED.equals(intent.getAction());
        }
    };

    /** Fire TV's own screen for its HDMI ports. */
    private static final String FIRE_TV_INPUTS = "com.amazon.tv.inputpreference.service";

    /** The idle time has passed: show the pond, unless something is playing or the screen is off. */
    private final Runnable idle = () -> {
        if (pondShowing) return;
        if (busy(this, foreground)) {
            handler.postDelayed(this.idle, RECHECK);
            return;
        }
        if (Savers.ready(this)) {
            ScreensaverActivity.start(this);
        } else {
            Savers.ensure(this);
            handler.postDelayed(this.idle, RECHECK);
        }
    };

    /** Not a time for the pond: the screen is off, or something is playing or mirrored. Also used by HomeKeeper. */
    static boolean busy(Context context, String foreground) {
        PowerManager pm = context.getSystemService(PowerManager.class);
        if (pm != null && !pm.isInteractive()) return true;
        // A mirrored phone or laptop is driven from that device, with no remote keys or media session
        if (foreground != null && AppLoader.isCastScreen(context, foreground)) return true;
        // So is a console on one of the TV's HDMI ports: in Glass's own screen, or in Fire TV's
        if (HdmiActivity.playing() || FIRE_TV_INPUTS.equals(foreground)) return true;
        AudioManager am = context.getSystemService(AudioManager.class);
        if (am != null && am.isMusicActive()) return true; // films and music both count
        try {
            MediaSessionManager msm = context.getSystemService(MediaSessionManager.class);
            if (msm != null) {
                for (MediaController c : msm.getActiveSessions(new ComponentName(context, MediaListener.class))) {
                    PlaybackState state = c.getPlaybackState();
                    // Fire TV's YouTube leaves a session at "playing" with speed 0 after it stops: not playing
                    if (state != null && state.getState() == PlaybackState.STATE_PLAYING
                            && state.getPlaybackSpeed() != 0f) return true;
                }
            }
        } catch (SecurityException ignored) {
            // no notification access: the audio check above has to do
        }
        return false;
    }

    @Override
    protected boolean onKeyEvent(KeyEvent event) {
        lastKey = SystemClock.uptimeMillis();
        if (event.getAction() == KeyEvent.ACTION_DOWN) armScreensaver();
        if (event.getKeyCode() != KeyEvent.KEYCODE_HOME) return false;
        if (event.getAction() == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0) {
            homeIsAndroids = dreaming && !TvScreensaver.isPond(this);
        }
        if (homeIsAndroids) { // Android only ends the screensaver for it: Glass comes up behind meanwhile
            visitingFireHome = false;
            if (event.getAction() == KeyEvent.ACTION_UP && !event.isCanceled()) openGlass();
            return false;
        }
        if (event.getAction() == KeyEvent.ACTION_UP && !event.isCanceled()) {
            visitingFireHome = false; // Home always ends a visit to Amazon's home
            openGlass();
            PondDream.close(this);
        }
        return true; // swallow both down and up so Fire OS never sees Home
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        // Only Amazon's home screen itself: Fire OS Settings (MainSettingsActivity) and the side
        // menu live in the same package, and reacting to those would bounce them back to Glass.
        if (event.getEventType() != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return;
        CharSequence pkg = event.getPackageName();
        CharSequence cls = event.getClassName();
        if (pkg == null || cls == null) return;
        String beforePkg = foreground, beforeCls = foregroundCls;
        if (isActivity(pkg.toString(), cls.toString())) {
            // Which screens come up at boot, for a log from a TV where the Network page is called something else
            if (SystemClock.elapsedRealtime() < NETWORK_PAGE_WINDOW) {
                android.util.Log.i("GlassBoot", "Screen: " + pkg + "/" + cls);
            }
            foreground = pkg.toString();
            foregroundCls = cls.toString();
            screenUnknown = false;
            pondShowing = cls.toString().equals(ScreensaverActivity.class.getName());
        }
        if (bootNetworkPage(pkg.toString(), cls.toString(), beforePkg, beforeCls)) {
            networkPageCovers++;
            android.util.Log.i("GlassBoot", "Fire OS opened its Network page at boot: back to Glass ("
                    + networkPageCovers + "/" + NETWORK_PAGE_MAX_COVERS + ")");
            openGlass();
            return;
        }
        if (!AMAZON_LAUNCHER.contentEquals(pkg)) {
            // Google TV and others: their Home button and app exits land on the stock launcher too
            if (isOtherHome(pkg, cls)) {
                fireHomeOnTop = true;
                if (!visitingFireHome) openGlass();
                return;
            }
            boolean ownScreen = pkg.toString().equals(getPackageName()) && isActivity(pkg.toString(), cls.toString());
            if (ownScreen || isOtherAppsScreen(pkg.toString(), cls.toString())) {
                fireHomeOnTop = false;
                if (!ownScreen) visitingFireHome = false;
            }
            return;
        }
        // Fire OS Settings lives in the launcher's package: opening it also ends a visit (its
        // details pages don't, so Back from one stays on Amazon's home)
        if (cls.toString().contains("SettingsActivity")) {
            visitingFireHome = false;
            fireHomeOnTop = false;
        } else if (cls.toString().contains("HomeActivity")) {
            fireHomeOnTop = true;
            if (!visitingFireHome) openGlass();
        }
    }

    /** Fire OS's Network page, opened by Fire OS itself just after boot (see NETWORK_PAGE_WINDOW). */
    private boolean bootNetworkPage(String pkg, String cls, String beforePkg, String beforeCls) {
        if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.P) return false;
        if (!pkg.startsWith("com.amazon.tv.settings") || !cls.endsWith("NetworkActivity")) return false;
        if (SystemClock.elapsedRealtime() > NETWORK_PAGE_WINDOW) return false;
        if (networkPageCovers >= NETWORK_PAGE_MAX_COVERS) return false;
        // Opened by the user? Glass opened something (the Wi-Fi pill) just before
        long now = SystemClock.uptimeMillis();
        if (now - lastGlassOpen < NETWORK_PAGE_KEY_GAP) return false;
        // ...or the user came from Fire OS Settings (its own pages, or the launcher's settings screen)
        if (beforePkg == null) return true;
        if (beforePkg.startsWith("com.amazon.tv.settings")) return false;
        boolean amazonPkg = AMAZON_LAUNCHER.equals(beforePkg);
        if (amazonPkg && beforeCls != null && beforeCls.contains("SettingsActivity")) return false;
        // ...or from another app, with a key pressed just before. On Glass or Amazon's home keys don't
        // count: from there the only way in is through Glass, so pressing keys at boot changes nothing.
        // Voice assistants aren't looked for at all.
        boolean fromHome = beforePkg.equals(getPackageName()) || amazonPkg || isOtherHome(beforePkg, beforeCls);
        return fromHome || now - lastKey >= NETWORK_PAGE_KEY_GAP;
    }

    /** A real activity of another app, not Glass, a system overlay or a popup window. */
    private boolean isOtherAppsScreen(String pkg, String cls) {
        if (pkg.equals(getPackageName()) || pkg.equals("com.android.systemui")
                || pkg.equals(AMAZON_HOME_STARTER)) return false;
        return isActivity(pkg, cls);
    }

    /**
     * Answers of isActivity: every window change asks one or two of these, and the same few screens
     * (Glass, Amazon's home, the apps in use) come up again and again. Bounded, oldest dropped.
     * A package's activities only change when it's updated, and then its entries are dropped too.
     */
    private static final int ACTIVITY_CACHE_SIZE = 64;
    private final java.util.Map<String, Boolean> activityCache =
            new java.util.LinkedHashMap<String, Boolean>(16, 0.75f, true) {
                @Override protected boolean removeEldestEntry(java.util.Map.Entry<String, Boolean> eldest) {
                    return size() > ACTIVITY_CACHE_SIZE;
                }
            };

    private boolean isActivity(String pkg, String cls) {
        String key = pkg + '/' + cls;
        Boolean known = activityCache.get(key);
        if (known != null) return known;
        boolean result;
        try {
            getPackageManager().getActivityInfo(new ComponentName(pkg, cls), 0);
            result = true;
        } catch (PackageManager.NameNotFoundException e) {
            result = false;
        }
        activityCache.put(key, result);
        return result;
    }

    /** An app was installed, updated or removed: forget what its windows were. */
    private final android.content.BroadcastReceiver packageChanged = new android.content.BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent.getData() == null) return;
            String prefix = intent.getData().getSchemeSpecificPart() + '/';
            activityCache.keySet().removeIf(k -> k.startsWith(prefix));
            otherHomeKnown = false; // a launcher may have come or gone
        }
    };

    /**
     * On TVs other than Fire TV (Google TV, Android TV, a maker's own launcher): the stock home
     * screens (stockHomes), as package and activity class names (an alias and the activity it points to).
     * Empty on a Fire TV, so Amazon's own handling above stays exactly as it was.
     */
    private java.util.Map<String, java.util.Set<String>> otherHomes = java.util.Collections.emptyMap();
    private boolean otherHomeKnown;

    private void findOtherHome() {
        if (otherHomeKnown) return;
        otherHomeKnown = true;
        otherHomes = otherHomes(this);
    }

    /** See otherHomes; HomeKeeper goes by the same list. */
    static java.util.Map<String, java.util.Set<String>> otherHomes(Context context) {
        java.util.Map<String, java.util.Set<String>> homes = new java.util.HashMap<>();
        for (ComponentName home : stockHomes(context)) {
            if (AMAZON_LAUNCHER.equals(home.getPackageName())) return java.util.Collections.emptyMap();
            java.util.Set<String> classes = homes.computeIfAbsent(home.getPackageName(), p -> new java.util.HashSet<>());
            classes.add(home.getClassName());
            try {
                android.content.pm.ActivityInfo ai = context.getPackageManager().getActivityInfo(home, 0);
                if (ai.targetActivity != null) classes.add(ai.targetActivity);
            } catch (PackageManager.NameNotFoundException ignored) {
            }
        }
        return homes;
    }

    static boolean isHomeIn(java.util.Map<String, java.util.Set<String>> homes, String pkg, String cls) {
        java.util.Set<String> classes = homes.get(pkg);
        return classes != null && (cls == null || classes.contains(cls));
    }

    /** The stock launcher's home screen itself (not its settings or search screens), on a TV that isn't a Fire TV. */
    private boolean isOtherHome(CharSequence pkg, CharSequence cls) {
        findOtherHome();
        return isHomeIn(otherHomes, pkg.toString(), cls == null ? null : cls.toString());
    }

    private void openGlass() {
        long now = SystemClock.uptimeMillis();
        long wait = lastLaunch + LAUNCH_GAP - now;
        if (wait > 0) {
            // Left out, yet it may be the stock home screen that came up over Glass just after it: look in a moment
            if (fireHomeOnTop) {
                handler.removeCallbacks(stockHomeAgain);
                handler.postDelayed(stockHomeAgain, wait + 100);
            }
            return;
        }
        lastLaunch = now;
        armScreensaver(); // somebody is using the TV, also when Android kept the Home press itself
        startActivity(new Intent(this, HomeActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT));
    }

    /** The stock home screen was announced right after Glass was opened: if it did end up on top, Glass goes back over it. */
    private final Runnable stockHomeAgain = () -> {
        long now = SystemClock.uptimeMillis();
        if (now - firstRetry > RETRY_WINDOW) retries = 0;
        if (!shouldRetry(fireHomeOnTop, visitingFireHome, HomeActivity.isInFront(), retries)) return;
        if (retries++ == 0) firstRetry = now;
        openGlass();
    };

    static boolean shouldRetry(boolean stockHomeOnTop, boolean visiting, boolean glassInFront, int retries) {
        return stockHomeOnTop && !visiting && !glassInFront && retries < MAX_RETRIES;
    }

    @Override public void onInterrupt() {}
}
