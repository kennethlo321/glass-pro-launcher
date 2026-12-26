package com.glassprolauncher;

import android.content.ComponentName;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Build;
import android.provider.Settings;
import android.util.Log;
import com.glassprolauncher.adb.AdbMdns;
import com.glassprolauncher.adb.AdbTlsClient;
import com.glassprolauncher.adb.AdbTlsIdentity;
import java.util.function.BooleanSupplier;

/**
 * Permissions over Wireless Debugging, with the key the TV was paired with.
 *
 * Android 13+ (never on Fire OS): an update installed from a file blocks "restricted settings" for the app again, and
 * Android then takes the Home button service off its list. Where Wireless Debugging is on, repair() puts both back
 * without a word. Where it's off, Glass doesn't switch it on by itself: on a network that isn't "always" allowed,
 * Android asks about it in a window of its own, a fright right after an update, and nothing tells beforehand. The home
 * screen says once what to do instead, and Settings › ADB Shell › Set up permissions again (setUp) switches it on and,
 * after, off again. A service the owner switched off is left off.
 */
public final class AdbRepair {
    private static final String TAG = "AdbTls";
    /** Settings.Global.ADB_WIFI_ENABLED (not in the SDK). */
    private static final String WIRELESS = "adb_wifi_enabled";
    /**
     * OURS: Wireless Debugging is on because of setUp.
     * TOLD_IN: the install (its time) in which the home screen said the Home button is off.
     * STEADY_IN: the last install the Home button service ran in, or OWNER_OFF.
     */
    private static final String PREFS = "adb_repair", OURS = "on_for_setup", TOLD_IN = "told", STEADY_IN = "steady";
    /** Not -1: up to 5.3 that was also noted when an update stopped the service, so it says nothing about the owner. */
    private static final long OWNER_OFF = -2;
    /** The service has been on this long: the update left it alone (when Android takes it off, that's within seconds). */
    static final long STEADY = 10_000L;
    /** How setUp ended. DECLINED: Wireless Debugging didn't come on. NOT_LET_IN: the TV no longer knows the pairing.
     *  NOT_FOUND: Wireless Debugging is on, but nothing answers. */
    static final int DONE = 0, FAILED = 1, DECLINED = 2, NOT_LET_IN = 3, NOT_FOUND = 4;

    /** Paired before, allowed to, and the Home button service is off without the owner having switched it off. */
    public static boolean needed(Context c) {
        if (Build.VERSION.SDK_INT < 33 || !AdbTlsIdentity.exists(c) || !maySwitch(c)) return false;
        if (prefs(c).getLong(STEADY_IN, 0) == OWNER_OFF) return false;
        return !switchedOn(c);
    }

    /** The Home button service is switched on in the TV's settings (whether or not the TV runs it). */
    private static boolean switchedOn(Context c) {
        String on = Settings.Secure.getString(c.getContentResolver(), Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        return Settings.Secure.getInt(c.getContentResolver(), Settings.Secure.ACCESSIBILITY_ENABLED, 0) == 1
                && AdbShell.listed(on, new ComponentName(c, HomeButtonService.class));
    }

    /** The Home button service has been on for STEADY: from here on, going off is the owner's doing. */
    static void serviceOn(Context c) {
        prefs(c).edit().putLong(STEADY_IN, installed(c)).apply();
    }

    /**
     * The service stopped while Glass was running. The owner's doing only when it's switched off in the settings too:
     * an update can stop it in the old version first, just before the whole process ends.
     */
    static void serviceOff(Context c) {
        if (Build.VERSION.SDK_INT >= 33 && !switchedOn(c) && prefs(c).getLong(STEADY_IN, 0) == installed(c)) {
            prefs(c).edit().putLong(STEADY_IN, OWNER_OFF).apply();
        }
    }

    /** True once per update that took the Home button: it's still off, and setUp can put it back (not before the Wi-Fi is there). */
    static boolean tell(Context c) {
        if (!needed(c) || !canSetUp(c) || prefs(c).getLong(TOLD_IN, 0) == installed(c)) return false;
        if (prefs(c).getLong(STEADY_IN, 0) == installed(c)) return false; // it outlived the update: something else did it
        prefs(c).edit().putLong(TOLD_IN, installed(c)).apply();
        return true;
    }

    /**
     * Runs the script on the TV itself if it's still needed and Wireless Debugging is on; true once it printed done.
     * Nothing shows on the screen. Blocking: never on the main thread.
     */
    public static synchronized boolean repair(Context c, String script, String done, long portWaitMs) {
        if (!wireless(c) || !needed(c)) return false; // needed: the other one (after the update, or back home) was first
        try {
            return run(c, script, done, portWaitMs, null) == DONE;
        } finally {
            switchOffAgain(c);
        }
    }

    /** Paired before, and Wireless Debugging is on or can be switched on (Android only has it on Wi-Fi). */
    static boolean canSetUp(Context c) {
        if (Build.VERSION.SDK_INT < 30 || !AdbTlsIdentity.exists(c)) return false;
        return wireless(c) || (Build.VERSION.SDK_INT >= 33 && maySwitch(c) && onWifi(c));
    }

    /**
     * The owner asked for it: the same, but switches Wireless Debugging on for it, waiting for the answer if Android
     * asks about the network. inFront: the home screen has the focus (nothing is being asked). Blocking.
     */
    static synchronized int setUp(Context c, String script, String done, BooleanSupplier inFront) {
        try {
            if (!wireless(c)) {
                if (!maySwitch(c)) return FAILED; // it was on when canSetUp looked, and went off since
                // Before it's on: should the TV be switched off now, it still goes off later
                prefs(c).edit().putBoolean(OURS, true).commit();
                if (!switchOn(c, inFront)) return DECLINED;
            }
            return run(c, script, done, 8000, inFront);
        } catch (InterruptedException | SecurityException e) {
            return FAILED;
        } finally {
            switchOffAgain(c);
        }
    }

    private static int run(Context c, String script, String done, long portWaitMs, BooleanSupplier inFront) {
        AdbTlsClient client = null;
        boolean restarted = turnedOn(c), answered = false;
        try {
            for (int i = 0; i < 3 && client == null; i++) {
                if (i > 0) Thread.sleep(1000); // just switched on, it can still be giving its last port
                int port = AdbMdns.findLocalPort(c, AdbMdns.CONNECT, portWaitMs);
                if (port > 0) {
                    answered = true;
                    client = connect(c, port);
                } else if (inFront == null) {
                    break;
                } else if (!restarted && maySwitch(c)) {
                    // On for hours, it can stop saying which port it's at: off and on again
                    restarted = true;
                    Settings.Global.putInt(c.getContentResolver(), WIRELESS, 0);
                    Thread.sleep(1000);
                    if (!switchOn(c, inFront)) return DECLINED;
                }
            }
            if (client == null) {
                Log.i(TAG, "set up: " + (answered ? "not let in" : "nothing answers"));
                return answered ? NOT_LET_IN : NOT_FOUND;
            }
            String out = client.shell(script);
            boolean ok = out != null && out.contains(done);
            Log.i(TAG, "set up ok=" + ok);
            return ok ? DONE : FAILED;
        } catch (Throwable t) {
            Log.w(TAG, "set up error: " + t.getMessage());
            return FAILED;
        } finally {
            if (client != null) client.close();
        }
    }

    private static AdbTlsClient connect(Context c, int port) throws Exception {
        AdbTlsIdentity id = AdbTlsIdentity.loadOrCreate(c);
        for (String host : new String[] {"127.0.0.1", "::1", WebService.localAddress()}) {
            if (host == null || host.isEmpty()) continue;
            AdbTlsClient client = new AdbTlsClient();
            try {
                client.tls = true;
                client.setClientCert(id.privateKey, id.certPem);
                if (client.connect(host, port, id.privateKey)) return client;
            } catch (Throwable ignored) {
            }
            client.close();
        }
        return null;
    }

    /**
     * Wireless Debugging on. On a network that isn't "always" allowed Android switches it off again at once and asks:
     * waits up to two minutes for a yes. False on a no (the home screen is back in front and it's still off).
     */
    private static boolean switchOn(Context c, BooleanSupplier inFront) throws InterruptedException {
        Settings.Global.putInt(c.getContentResolver(), WIRELESS, 1);
        Thread.sleep(1000);
        for (int i = 0, back = 0; i < 240 && back < 4; i++) {
            if (wireless(c)) return true;
            back = inFront.getAsBoolean() ? back + 1 : 0;
            Thread.sleep(500);
        }
        return wireless(c);
    }

    /** Wireless Debugging off, if it was only on for setUp. */
    static synchronized void switchOffAgain(Context c) {
        if (!turnedOn(c)) return;
        try {
            if (wireless(c) && maySwitch(c)) Settings.Global.putInt(c.getContentResolver(), WIRELESS, 0);
        } catch (SecurityException ignored) {
        } finally {
            prefs(c).edit().remove(OURS).commit();
        }
    }

    static boolean turnedOn(Context c) {
        return prefs(c).getBoolean(OURS, false);
    }

    private static boolean wireless(Context c) {
        return Settings.Global.getInt(c.getContentResolver(), WIRELESS, 0) == 1;
    }

    private static boolean maySwitch(Context c) {
        return c.checkSelfPermission(android.Manifest.permission.WRITE_SECURE_SETTINGS) == PackageManager.PERMISSION_GRANTED;
    }

    @SuppressWarnings("deprecation")
    private static boolean onWifi(Context c) {
        ConnectivityManager cm = c.getSystemService(ConnectivityManager.class);
        if (cm == null) return false;
        for (Network n : cm.getAllNetworks()) {
            NetworkCapabilities caps = cm.getNetworkCapabilities(n);
            if (caps != null && caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) return true;
        }
        return false;
    }

    /** When this version was installed. */
    private static long installed(Context c) {
        try {
            return c.getPackageManager().getPackageInfo(c.getPackageName(), 0).lastUpdateTime;
        } catch (PackageManager.NameNotFoundException e) {
            return 0;
        }
    }

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private AdbRepair() {}
}
