package com.glassprolauncher;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * Glass Pro Launcher is the home screen: if it can't start, the TV has no way back to its settings.
 * So a crash loop after a change made on the phone page puts the risky parts back to their defaults
 * (background picture or video, frosted glass) and says so on the next start.
 *
 * Crashes are counted two ways: the main process's uncaught-exception handler (GlassApp), and a
 * "starting" mark that a start sets and a healthy home screen clears a few seconds later, which also
 * catches deaths the handler never sees (native crashes, the system killing a hung start).
 */
final class SafeMode {

    static final String FILE = "crashes.properties";
    /** Two crashes within this long of a phone-page change undo it. */
    static final long AFTER_CHANGE_MS = 60_000;
    /** Three crashes within this long undo the custom settings whatever their age. */
    static final long LOOP_MS = 120_000;
    static final int KEEP = 6;

    /** Files moved out of the way when reverting (kept in safe/ so nothing the user made is lost). */
    static final String[] RISKY_FILES = {"wallpaper.jpg", "wallpaper.png", Background.VIDEO, Background.BLUR, Background.VIDEO_FRAME};

    /** Called from the uncaught-exception handler: must not throw. */
    static void recordCrash(File filesDir, long now) {
        try {
            Properties p = Store.readProperties(new File(filesDir, FILE));
            List<Long> times = times(p);
            times.add(now);
            save(filesDir, p, times);
        } catch (Throwable ignored) {
        }
    }

    /**
     * The home screen is starting. Returns true if Glass just went back to its defaults (show the
     * notice). A start that never reached ready() counts as a crash at the time it began.
     */
    static boolean onStart(File filesDir, long now) {
        Properties p = Store.readProperties(new File(filesDir, FILE));
        List<Long> times = times(p);
        long pending = parse(p.getProperty("starting"));
        if (pending > 0) times.add(pending);
        boolean revert = shouldRevert(times, Advanced.load(filesDir).changedAt, now);
        if (revert) {
            revert(filesDir);
            times.clear();
        }
        p.setProperty("starting", String.valueOf(now));
        try {
            save(filesDir, p, times);
        } catch (IOException ignored) {
        }
        return revert;
    }

    /** The home screen has been up and drawing for a while: this start went fine. */
    static void ready(File filesDir) {
        Properties p = Store.readProperties(new File(filesDir, FILE));
        if (p.getProperty("starting") == null) return;
        p.remove("starting");
        try {
            Store.writeProperties(new File(filesDir, FILE), p);
        } catch (IOException ignored) {
        }
    }

    /** Pure decision, for tests: crash times (any order), when the phone page last changed something, now. */
    static boolean shouldRevert(List<Long> crashTimes, long changedAt, long now) {
        int sinceChange = 0, recent = 0;
        for (long t : crashTimes) {
            if (t > now + 5_000) continue; // a clock that jumped back: ignore what it says
            if (changedAt > 0 && t >= changedAt && t - changedAt <= AFTER_CHANGE_MS) sinceChange++;
            if (now - t <= LOOP_MS) recent++;
        }
        return sinceChange >= 2 || recent >= 3;
    }

    /** Puts the risky settings back to their defaults; the user's pictures and video go to safe/. */
    static void revert(File filesDir) {
        File safe = new File(filesDir, "safe");
        //noinspection ResultOfMethodCallIgnored
        safe.mkdirs();
        for (String name : RISKY_FILES) {
            File f = new File(filesDir, name);
            if (!f.exists()) continue;
            File to = new File(safe, name);
            //noinspection ResultOfMethodCallIgnored
            to.delete();
            if (!f.renameTo(to)) Store.delete(f);
        }
        Advanced a = Advanced.load(filesDir);
        a.glass = Advanced.GLASS_BASIC;
        a.glow = Advanced.GLOW_AUTO;
        a.quality = Advanced.QUALITY_SAVER;
        a.changedAt = 0;
        try {
            a.save(filesDir);
        } catch (IOException ignored) {
        }
    }

    private static List<Long> times(Properties p) {
        List<Long> out = new ArrayList<>();
        String list = p.getProperty("times", "");
        for (String part : list.split(",")) {
            long t = parse(part);
            if (t > 0) out.add(t);
        }
        return out;
    }

    private static void save(File filesDir, Properties p, List<Long> times) throws IOException {
        StringBuilder sb = new StringBuilder();
        for (int i = Math.max(0, times.size() - KEEP); i < times.size(); i++) {
            if (sb.length() > 0) sb.append(',');
            sb.append(times.get(i));
        }
        p.setProperty("times", sb.toString());
        Store.writeProperties(new File(filesDir, FILE), p);
    }

    private static long parse(String v) {
        try {
            return v == null ? 0 : Long.parseLong(v.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private SafeMode() {}
}
