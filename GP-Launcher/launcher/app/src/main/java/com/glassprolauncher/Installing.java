package com.glassprolauncher;

import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.provider.Settings;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Updates on their way: from "Update" until Android says how it went. After Install on the TV's own screen the home
 * screen is back at once, but a large app takes the TV 10 seconds or more to install, and until then the old version
 * is what's installed. Without this it was offered again meanwhile, and a second press downloaded and installed it
 * all over again.
 *
 * Whether Install was pressed shows in how the home screen comes back: the install screen closed by itself, or was
 * left with Home. (The install session doesn't tell: its progress is the same before and after.) Cancel is answered
 * by Android at once.
 *
 * Kept in memory (with a mark for the phone page's process): a new process starts with nothing on its way (GitHubApps.cleanUp drops what was left).
 */
final class Installing {
    /** Android never said how it went: offered again after this long. */
    static final long GIVE_UP_AFTER_MS = 3 * 60_000;

    static final class Item {
        final String name, version;
        /** The install session the TV's install screen was opened for, or -1. */
        volatile int session = -1;
        /** When the install screen closed (uptime), or 0. */
        volatile long since;

        Item(String name, String version) {
            this.name = name;
            this.version = version;
        }
    }

    private static final Map<String, Item> items = new ConcurrentHashMap<>();

    /** Tells the phone page (another process) that an update is on its way: there while one is. Null in tests. */
    private static volatile File mark;

    /** The home screen's process starts: nothing is on its way. */
    static void start(Context context) {
        mark = markFile(context);
        Store.delete(mark);
    }

    private static File markFile(Context context) {
        return new File(context.getCacheDir(), "installing");
    }

    /** For the phone page: the app being updated, or null. */
    static String onTv(Context context) {
        byte[] pkg = Store.read(markFile(context), 300);
        return pkg == null || pkg.length == 0 ? null : new String(pkg, StandardCharsets.UTF_8);
    }

    /**
     * One update at a time, from its download to Android's answer: false while any is on its way. Two at once got in
     * each other's way (their notices, and the TV's install screens).
     */
    static synchronized boolean begin(String pkg, String name, String version) {
        if (!items.isEmpty()) return false;
        items.put(pkg, new Item(name, version));
        File m = mark;
        if (m != null) {
            try {
                Store.writeText(m, pkg);
            } catch (IOException ignored) { // the phone page then offers it still; the TV refuses
            }
        }
        return true;
    }

    private static synchronized boolean remove(String pkg, Item item) {
        boolean removed = item == null ? items.remove(pkg) != null : items.remove(pkg, item);
        if (removed && items.isEmpty() && mark != null) Store.delete(mark);
        return removed;
    }

    /** The name of the app whose update is on its way, or null: others wait for it. */
    static String busy() {
        for (Item item : items.values()) return item.name;
        return null;
    }

    /** The TV is being asked (its install screen opens). */
    static void asking(String pkg, int session) {
        Item item = pkg == null ? null : items.get(pkg);
        if (item != null) item.session = session;
    }

    /**
     * Opens the TV's install screen, as a task of its own: one left open earlier (with Home) would otherwise come back
     * in its place, asking about the other app.
     */
    static void ask(Context context, Intent confirm) {
        context.startActivity(confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_MULTIPLE_TASK));
    }

    /**
     * This TV lets the launcher install apps. While it doesn't, the install screen only leads to that setting, and
     * Android says nothing when it is closed: nothing is being installed then.
     */
    static boolean allowed(Context context) {
        try {
            return Build.VERSION.SDK_INT >= 26 ? context.getPackageManager().canRequestPackageInstalls()
                    : Settings.Secure.getInt(context.getContentResolver(), Settings.Secure.INSTALL_NON_MARKET_APPS, 0) != 0;
        } catch (RuntimeException e) {
            return true;
        }
    }

    /** Lets go of an install nobody answered (and of its APK); Android then reports it as cancelled. */
    static void abandon(Context context, int session) {
        try {
            context.getPackageManager().getPackageInstaller().abandonSession(session);
        } catch (RuntimeException ignored) { // gone already
        }
    }

    /** Installed, refused, cancelled or failed. */
    static void end(String pkg) {
        if (pkg != null) remove(pkg, null);
    }

    static boolean contains(String pkg) {
        return items.containsKey(pkg);
    }

    /**
     * The home screen is in front again. byHome: brought back by the Home button (or opened anew), so an install screen
     * that was open is left unanswered and its update is offered again. Returns the sessions so left.
     */
    static List<Integer> homeIsBack(boolean byHome, long now) {
        List<Integer> left = new ArrayList<>();
        for (Map.Entry<String, Item> e : items.entrySet()) {
            Item item = e.getValue();
            if (item.session == -1 || item.since != 0) continue; // downloading, or known to be installing already
            if (!byHome) item.since = now;
            else if (remove(e.getKey(), item)) left.add(item.session);
        }
        return left;
    }

    /** An update the TV is installing now, or null. Those never answered are dropped. */
    static Item current(long now) {
        Item current = null;
        for (Map.Entry<String, Item> e : items.entrySet()) {
            Item item = e.getValue();
            if (item.since == 0) continue;
            if (now - item.since > GIVE_UP_AFTER_MS) remove(e.getKey(), item);
            else if (current == null || item.since < current.since) current = item;
        }
        return current;
    }

    private Installing() {}
}
