package com.glassprolauncher;

import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.zip.GZIPInputStream;

/**
 * The screensavers: each is one packed web page on GitHub (screensaver/ready, with its list), none is in the app. The
 * chosen one is downloaded once and shown by Pond, without the network. The TV only ever keeps that one: another
 * chosen takes its place, and remove() leaves nothing behind. A download is checked whole, in memory, before it is
 * written, so one that was cut off never reaches the disk.
 *
 * One more can be the owner's own: a page an AI wrote, pasted on the phone page (OWN). It can't be downloaded again, so it
 * stays when another is chosen, until it is replaced or removed.
 *
 * Main process only, but for page(): the pond's process reads the one that is there.
 */
final class Savers {

    private static final String TAG = "Screensaver";
    static final String DIR = "screensaver";
    /** What a TV starts with. */
    static final String FIRST = "koi";
    private static final String LIST = "list.json", END = ".html.gz";
    /** The owner's own; and a page that is only being tried, with how that went: both gone once it closes. */
    static final String OWN = "own", TRIAL = "try";
    private static final String TRIED = "try.json";
    /** The most a page of the owner's own may weigh, unpacked. */
    static final int OWN_MAX = 2 << 20;
    /** The most one may weigh as it is downloaded, and unpacked. */
    static final int MAX = 4 << 20, UNPACKED = 16 << 20;
    /** After a download that failed, by itself again no sooner than this. */
    private static final long RETRY_MS = 5 * 60_000;

    private Savers() { }

    /** One of the list. */
    static final class Saver {
        final String id, file, sha256;
        final int bytes;
        private final JSONObject names;

        private Saver(String id, String file, String sha256, int bytes, JSONObject names) {
            this.id = id;
            this.file = file;
            this.sha256 = sha256;
            this.bytes = bytes;
            this.names = names;
        }

        String name(String language) {
            return names.optString(language, names.optString("en", id));
        }
    }

    /** The list as it is on GitHub; an entry that isn't right is left out. */
    static List<Saver> parse(String json) {
        List<Saver> out = new ArrayList<>();
        try {
            JSONArray all = new JSONArray(json);
            for (int i = 0; i < all.length(); i++) {
                JSONObject o = all.optJSONObject(i);
                if (o == null) continue;
                String id = o.optString("id"), file = o.optString("file"), sha = o.optString("sha256");
                int bytes = o.optInt("bytes");
                if (!id.matches("[a-z0-9]{1,24}") || !file.matches("[a-z0-9-]{1,40}\\.html\\.gz") || !sha.matches("[0-9a-f]{64}")
                        || bytes <= 0 || bytes > MAX) continue;
                JSONObject names = o.optJSONObject("name");
                out.add(new Saver(id, file, sha, bytes, names != null ? names : new JSONObject()));
            }
        } catch (JSONException e) {
            return new ArrayList<>();
        }
        return out;
    }

    /** Exactly what the list promised, and a page that unpacks to something reasonable. */
    static boolean good(byte[] packed, Saver saver) {
        if (packed.length != saver.bytes) return false;
        try {
            StringBuilder hex = new StringBuilder();
            for (byte b : MessageDigest.getInstance("SHA-256").digest(packed)) hex.append(String.format("%02x", b));
            return hex.toString().equals(saver.sha256)
                    && Store.readAll(new GZIPInputStream(new ByteArrayInputStream(packed)), UNPACKED).length > 0;
        } catch (IOException | java.security.GeneralSecurityException e) {
            return false;
        }
    }

    // ---------------------------------------------------------------- the one on the TV

    /** The one that shows: what is downloaded, else the owner's own (choosing that deletes the download); null: none. */
    static File kept(File files) {
        File[] all = new File(files, DIR).listFiles((dir, name) -> name.endsWith(END) && !name.equals(OWN + END) && !name.equals(TRIAL + END));
        if (all != null && all.length > 0) return all[0];
        File own = file(files, OWN);
        return own.isFile() ? own : null;
    }

    static File file(File files, String id) {
        return new File(new File(files, DIR), id + END);
    }

    static boolean ready(Context context) {
        return kept(context.getFilesDir()) != null;
    }

    static String id(File kept) {
        return kept.getName().substring(0, kept.getName().length() - END.length());
    }

    /** Its page, unpacked; IOException if there is none. */
    static InputStream page(File kept) throws IOException {
        byte[] b = kept == null ? null : Store.read(kept, MAX);
        if (b == null) throw new IOException("no screensaver on this TV");
        return new GZIPInputStream(new ByteArrayInputStream(b));
    }

    /** Writes it, and takes away every other one but the owner's own. */
    static void keep(File files, String id, byte[] packed) throws IOException {
        Store.write(file(files, id), packed);
        only(files, id);
    }

    private static void only(File files, String id) {
        File[] all = new File(files, DIR).listFiles();
        if (all == null) return;
        for (File f : all) {
            String name = f.getName();
            if (!name.equals(id + END) && !name.equals(OWN + END) && !name.equals(LIST)) Store.delete(f);
        }
    }

    /** All there are, as last seen, and the owner's own; the one on the TV that shows comes first. Empty before the first look. */
    static List<Saver> list(Context context) {
        List<Saver> seen = looked, all = new ArrayList<>(seen != null ? seen : listed(context));
        String own = ownName(context.getFilesDir());
        if (own != null) try {
            all.add(new Saver(OWN, "", "", 0, new JSONObject().put("en", own)));
        } catch (JSONException ignored) {
        }
        File kept = kept(context.getFilesDir());
        return kept == null ? all : first(all, id(kept));
    }

    /** The same list with that one at the top. */
    static List<Saver> first(List<Saver> all, String id) {
        for (int i = 1; i < all.size(); i++) if (all.get(i).id.equals(id)) all.add(0, all.remove(i));
        return all;
    }

    // ---------------------------------------------------------------- the owner's own

    /** A page as pasted: a whole one, not too big. */
    static boolean page(String html) {
        String low = html.toLowerCase(java.util.Locale.ROOT);
        return html.length() <= OWN_MAX && low.contains("<html") && low.contains("</html>");
    }

    /** The same for a packed one, such as from a backup. */
    static boolean whole(File packed) {
        try (InputStream in = page(packed)) {
            return page(new String(Store.readAll(in, OWN_MAX * 4L), StandardCharsets.UTF_8));
        } catch (IOException e) {
            return false;
        }
    }

    /** To try (TRIAL) or to stay (OWN). */
    static void write(File files, String id, String html) throws IOException {
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        try (java.util.zip.GZIPOutputStream zip = new java.util.zip.GZIPOutputStream(out)) {
            zip.write(html.getBytes(StandardCharsets.UTF_8));
        }
        Store.delete(new File(new File(files, DIR), TRIED));
        Store.write(file(files, id), out.toByteArray());
    }

    /** The page being tried has closed (tried: how it went, for the phone) or is in use: it goes. */
    static void endTrial(File files, JSONObject tried) {
        File at = new File(new File(files, DIR), TRIED);
        try {
            if (tried != null) Store.writeText(at, tried.toString());
            else Store.delete(at);
        } catch (IOException e) {
            Log.w(TAG, "trial", e);
        }
    }

    /** How the last trial went; null while it is still showing. */
    static String tried(File files) {
        byte[] b = Store.read(new File(new File(files, DIR), TRIED), 64 * 1024);
        return b == null ? null : new String(b, StandardCharsets.UTF_8);
    }

    private static final java.util.regex.Pattern TITLE = java.util.regex.Pattern.compile("(?is)<title[^>]*>(.*?)</title>");

    /** What a page calls itself, short enough for a menu; "" if it doesn't. */
    static String title(String html) {
        java.util.regex.Matcher m = TITLE.matcher(html);
        if (!m.find()) return "";
        String s = m.group(1).replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\"").replace("&#39;", "'").replace("&amp;", "&")
                .replaceAll("[\\s\\p{Cntrl}]+", " ").trim();
        return s.codePointCount(0, s.length()) <= 28 ? s : s.substring(0, s.offsetByCodePoints(0, 27)).trim() + "…";
    }

    private static String ownName;
    private static long ownStamp;

    /** What the owner's own is called; null if there is none. */
    static synchronized String ownName(File files) {
        File own = file(files, OWN);
        long stamp = own.lastModified() * 31 + own.length();
        if (stamp == 0) return null;
        if (ownName == null || ownStamp != stamp) try (InputStream in = page(own)) {
            String name = title(new String(Store.readAll(in, OWN_MAX * 4L), StandardCharsets.UTF_8));
            ownName = name.isEmpty() ? "HTML" : name;
            ownStamp = stamp;
        } catch (IOException e) {
            return null;
        }
        return ownName;
    }

    /** The list as it was when the one on the TV was downloaded. */
    private static List<Saver> listed(Context context) {
        byte[] b = Store.read(new File(new File(context.getFilesDir(), DIR), LIST), 256 * 1024);
        return b == null ? new ArrayList<>() : parse(new String(b, StandardCharsets.UTF_8));
    }

    static String chosen(Context context) {
        return context.getSharedPreferences("home", Context.MODE_PRIVATE).getString("screensaver", FIRST);
    }

    // ---------------------------------------------------------------- what there is to choose from

    /** The list on GitHub now: only in memory, each process its own. A TV without a screensaver keeps nothing of it. */
    private static volatile List<Saver> looked;
    private static long lookedAt;
    private static final long LOOK_MS = 6 * 3_600_000;

    /** Someone is about to choose: looks what there is, every few hours at most. news (or null) runs when the list is another. */
    static void look(Context c, Runnable news) {
        Context context = c.getApplicationContext();
        synchronized (Savers.class) {
            long now = SystemClock.elapsedRealtime();
            if (lookedAt != 0 && now - lookedAt < (looked != null ? LOOK_MS : 60_000)) return;
            lookedAt = now;
        }
        new Thread(() -> {
            try {
                List<Saver> before = looked != null ? looked : listed(context);
                List<Saver> all = parse(new String(get(context.getString(R.string.screensavers_url) + LIST, 256 * 1024), StandardCharsets.UTF_8));
                if (all.isEmpty()) return;
                looked = all;
                if (news != null && !same(before, all)) MAIN.post(news);
            } catch (IOException | RuntimeException e) {
                Log.i(TAG, "no list: " + e);
            }
        }, "glass-screensavers").start();
    }

    private static boolean same(List<Saver> a, List<Saver> b) {
        if (a.size() != b.size()) return false;
        for (int i = 0; i < a.size(); i++) if (!a.get(i).sha256.equals(b.get(i).sha256)) return false;
        return true;
    }

    /** Whether it is on the TV already: the one that shows, and the owner's own. */
    static boolean here(File files, String id) {
        File kept = kept(files);
        return kept != null && id(kept).equals(id) || id.equals(OWN) && file(files, OWN).isFile();
    }

    /** What it is called in a list to choose from: one that has to be downloaded first says so. words: in the app's language. */
    static String label(Context words, File files, Saver saver, String language) {
        String name = saver.name(language);
        return here(files, saver.id) ? name : words.getString(R.string.screensaver_not_here, name);
    }

    /** What the chosen one is called; null while no list has been seen. */
    static String name(Context context) {
        String id = chosen(context);
        for (Saver s : list(context)) if (s.id.equals(id)) return s.name(Lang.get(context));
        return null;
    }

    /** The one on the TV has a newer version on GitHub: that takes its place. */
    static void renew(Context context) {
        File kept = kept(context.getFilesDir());
        List<Saver> now = looked;
        if (busy || kept == null || now == null) return;
        for (Saver had : listed(context)) for (Saver s : now) {
            if (had.id.equals(id(kept)) && s.id.equals(had.id) && !s.sha256.equals(had.sha256)) download(context, s.id, null);
        }
    }

    // ---------------------------------------------------------------- downloading

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static boolean busy;
    private static long failedAt;
    /** Counts the removals: a download that was on its way when everything was removed is dropped. */
    private static volatile int removals;
    /** The one asked for last (null: everything was removed since): another that is still on its way then is dropped, or it would take this one's place. */
    private static volatile String wanted;
    private static final List<Consumer<Boolean>> waiting = new ArrayList<>();

    /** By itself: the screensaver is on and its file isn't there (a new TV, or an update from a version that had it inside). */
    static void ensure(Context context) {
        if (busy || HomeButtonService.pondAfter(context) <= 0 || ready(context)) return;
        if (failedAt != 0 && SystemClock.elapsedRealtime() - failedAt < RETRY_MS) return;
        download(context, chosen(context), null);
    }

    /** The owner has just asked for it: no waiting after one that failed. */
    static void again() {
        failedAt = 0;
    }

    /** Another one: it takes the place of the one there is once it is all here. done (or null) is told how it went. */
    static void choose(Context context, String id, Consumer<Boolean> done) {
        if (!id.equals(wanted)) waiting.clear();
        wanted = id;
        File kept = kept(context.getFilesDir());
        if (kept != null && id(kept).equals(id) && chosen(context).equals(id)) { // not so for an own one that came with a backup
            if (done != null) done.accept(true);
            return;
        }
        if (id.equals(OWN)) {
            synchronized (Savers.class) {
                if (file(context.getFilesDir(), OWN).isFile()) only(context.getFilesDir(), OWN);
                context.getSharedPreferences("home", Context.MODE_PRIVATE).edit().putString("screensaver", OWN).commit();
            }
            SharedState.sync(context);
            TvScreensaver.sync(context, false);
            if (done != null) done.accept(ready(context));
            changed(context);
            return;
        }
        download(context, id, done);
    }

    /** Shows the page that was just pasted, once. */
    static void trial(Context context) {
        if (file(context.getFilesDir(), TRIAL).isFile()) ScreensaverActivity.trial(context);
    }

    /** Shows it now; when it has to be downloaded first, say is told so (true), and that it failed (false). */
    static void preview(Context context, Consumer<Boolean> say) {
        if (ready(context)) {
            ScreensaverActivity.start(context);
            return;
        }
        say.accept(true);
        download(context, chosen(context), ok -> {
            if (ok) ScreensaverActivity.start(context);
            else say.accept(false);
        });
    }

    private static void download(Context c, String id, Consumer<Boolean> done) {
        Context context = c.getApplicationContext();
        if (done != null) waiting.add(done);
        if (busy) return;
        busy = true;
        wanted = id;
        int before = removals;
        new Thread(() -> {
            boolean ok = false;
            try {
                String base = context.getString(R.string.screensavers_url);
                byte[] list = get(base + LIST, 256 * 1024);
                Saver saver = null;
                for (Saver s : parse(new String(list, StandardCharsets.UTF_8))) {
                    if (s.id.equals(id) || saver == null && s.id.equals(FIRST)) saver = s; // one no longer offered: the first
                }
                if (saver == null) throw new IOException("not in the list: " + id);
                byte[] packed = get(base + saver.file, saver.bytes);
                if (!good(packed, saver)) throw new IOException("not what the list says: " + saver.file);
                synchronized (Savers.class) {
                    if (removals != before) throw new IOException("removed meanwhile");
                    if (!id.equals(wanted)) throw new IOException("another chosen meanwhile");
                    keep(context.getFilesDir(), saver.id, packed);
                    Store.write(new File(new File(context.getFilesDir(), DIR), LIST), list);
                    context.getSharedPreferences("home", Context.MODE_PRIVATE).edit().putString("screensaver", saver.id).commit();
                }
                looked = parse(new String(list, StandardCharsets.UTF_8));
                SharedState.sync(context);
                Log.i(TAG, saver.id + " downloaded, " + packed.length + " bytes");
                ok = true;
            } catch (IOException | RuntimeException e) {
                Log.i(TAG, "not downloaded: " + e);
            }
            boolean went = ok;
            MAIN.post(() -> {
                busy = false;
                String next = wanted;
                if (next != null && (removals != before || !id.equals(next))) { // asked for since
                    if (!here(context.getFilesDir(), next)) download(context, next, null); // waiting is already its own
                    return;
                }
                failedAt = went ? 0 : SystemClock.elapsedRealtime();
                if (went) TvScreensaver.sync(context, false);
                List<Consumer<Boolean>> told = new ArrayList<>(waiting);
                waiting.clear();
                for (Consumer<Boolean> w : told) w.accept(went);
                changed(context);
            });
        }, "glass-screensaver").start();
    }

    private static byte[] get(String url, int max) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        try {
            c.setConnectTimeout(8000);
            c.setReadTimeout(15000);
            if (c.getResponseCode() != 200) throw new IOException("HTTP " + c.getResponseCode());
            try (InputStream in = c.getInputStream()) {
                return Store.readAll(in, max);
            }
        } finally {
            c.disconnect();
        }
    }

    // ---------------------------------------------------------------- removing

    /** Turns the screensaver off and takes everything of it off the TV: its file, the list and what the web engine kept. */
    static void remove(Context context) {
        HomeButtonService.setScreensaver(context, 0, 0);
        TvScreensaver.sync(context, false);
        ActivityManager am = context.getSystemService(ActivityManager.class);
        List<ActivityManager.RunningAppProcessInfo> ours = am == null ? null : am.getRunningAppProcesses(); // only Glass's own
        if (ours != null) for (ActivityManager.RunningAppProcessInfo p : ours) {
            if (p.processName.endsWith(":pond")) android.os.Process.killProcess(p.pid); // it still has those files open
        }
        synchronized (Savers.class) {
            removals++;
            wanted = null;
            clear(context.getFilesDir(), context.getDataDir(), context.getCacheDir());
        }
        context.deleteSharedPreferences("weather");
        context.deleteSharedPreferences("WebViewChromiumPrefs"); // the web engine's own
        changed(context);
    }

    /** Nothing else in Glass uses the web engine: its folders are only the screensaver's. */
    static void clear(File files, File data, File cache) {
        Store.delete(new File(files, DIR));
        for (File dir : new File[] {data, cache}) {
            File[] all = dir.listFiles((d, name) -> name.startsWith("app_webview") || name.equals("app_textures")
                    || name.equals("WebView") || name.startsWith("org.chromium"));
            if (all != null) for (File f : all) Store.delete(f);
        }
    }

    /** The phone page shows whether there is one. */
    private static void changed(Context context) {
        context.sendBroadcast(new Intent(WebService.ACTION_CHANGED).setPackage(context.getPackageName()).putExtra("what", "settings"));
    }
}
