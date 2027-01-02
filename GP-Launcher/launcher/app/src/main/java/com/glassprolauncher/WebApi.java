package com.glassprolauncher;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.os.StatFs;

import com.glassprolauncher.web.Backup;
import com.glassprolauncher.web.Gate;
import com.glassprolauncher.web.HttpServer;
import com.glassprolauncher.web.HttpServer.Request;
import com.glassprolauncher.web.HttpServer.Response;
import com.glassprolauncher.web.Limits;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * The phone page's requests (see Advanced-Settings-Spec). Static files come from assets/web; every
 * /api/ call needs the QR code's key and the page's session id (Gate). Only names on fixed lists
 * are accepted, and every upload is size-checked before a byte is stored and checked again (as a
 * picture or video) before it replaces anything. Glass names every file itself.
 */
final class WebApi implements HttpServer.Handler {

    interface Listener {
        /** A request with the right key arrived (keeps the server from stopping as idle). */
        void onActivity();
        /** Too many wrong keys: the server should stop. */
        void onLockedOut();
    }

    private static final Pattern PACKAGE = Pattern.compile("[A-Za-z0-9_][A-Za-z0-9._-]{0,199}");
    private static final Pattern HOST = Pattern.compile("(localhost|\\d{1,3}(\\.\\d{1,3}){3}|\\[[0-9a-fA-F:.]+\\])(:\\d{1,5})?");
    private static final long JSON_MAX = 16 * 1024;

    private final Context context;
    private final Gate gate;
    private final Listener listener;
    private final File files;
    private final DeviceTier.Specs specs;
    /** One change at a time: two requests must never write the same files together. */
    private final Object writeLock = new Object();
    private static final long ADB_BUSY_TIMEOUT_MS = 195_000L; // with the TV's question (AdbShell.ASK_MS)
    private final Object adbLock = new Object();
    private String adbActiveId, adbActiveFile;
    private long adbActiveSince;
    /** The phone (see phone()) whose command that is, and the one the TV's owner allowed to run them. */
    private String adbActivePhone, adbAllowedPhone;
    private Places placesCache;
    private long placesCacheTime;
    private final Map<String, byte[]> thumbs = new HashMap<>();

    WebApi(Context context, Gate gate, Listener listener) {
        this.context = Lang.wrap(context.getApplicationContext());
        this.gate = gate;
        this.listener = listener;
        this.files = context.getFilesDir();
        this.specs = DeviceTier.read(context);
    }

    // ---------------------------------------------------------------- limits per request

    @Override
    public long maxBody(String method, String path) {
        if (!"POST".equals(method)) return 0;
        Limits limits = limits();
        switch (path) {
            case "/api/icon": return Limits.ICON_MAX;
            case "/api/wallpaper": return limits.pictureMax;
            case "/api/video": return limits.videoMax;
            case "/api/import": return Limits.IMPORT_MAX;
            case "/api/apk": return Limits.APK_MAX;
            case "/api/screensaver/try":
            case "/api/screensaver/own": return Savers.OWN_MAX;
            default: return JSON_MAX;
        }
    }

    // ---------------------------------------------------------------- routing

    @Override
    public Response handle(Request r) throws Exception {
        String host = r.header("host");
        if (host == null || !HOST.matcher(host).matches()) return Response.text(400, "bad host");
        if (!r.path.startsWith("/api/")) return staticFile(r);
        Gate.Result g = gate.check(r.header("x-glass-key"), r.header("x-glass-session"), System.currentTimeMillis());
        if (g == Gate.Result.LOCKED_OUT) {
            listener.onLockedOut();
            return error(403, "locked");
        }
        if (g == Gate.Result.BAD_KEY) return error(401, "key");
        if (g == Gate.Result.BUSY) return error(423, "busy");
        listener.onActivity();
        try {
            return route(r);
        } catch (BadJson e) {
            return error(400, "json");
        }
    }

    private Response route(Request r) throws Exception {
        boolean get = "GET".equals(r.method), post = "POST".equals(r.method);
        switch (r.path) {
            case "/api/state": return get ? state() : notAllowed();
            case "/api/thumb": return get ? thumb(r.query.get("pkg")) : notAllowed();
            case "/api/background/still": return get ? still() : notAllowed();
            case "/api/export": return get ? export() : notAllowed();
            case "/api/ping": return post ? ok(new JSONObject()) : notAllowed();
            case "/api/name": return post ? name(json(r)) : notAllowed();
            case "/api/hidden": return post ? hidden(json(r)) : notAllowed();
            case "/api/order": return post ? order(json(r)) : notAllowed();
            case "/api/icon": return post ? icon(r) : notAllowed();
            case "/api/icon/reset": return post ? iconReset(json(r)) : notAllowed();
            case "/api/wallpaper": return post ? wallpaper(r) : notAllowed();
            case "/api/video": return post ? video(r) : notAllowed();
            case "/api/background/reset": return post ? backgroundReset() : notAllowed();
            case "/api/settings": return post ? settings(json(r)) : notAllowed();
            case "/api/prefs": return post ? prefs(json(r)) : notAllowed();
            case "/api/tier/accept": return post ? acceptTier() : notAllowed();
            case "/api/screensaver/preview": return post ? onTv("screensaver") : notAllowed();
            case "/api/screensaver/try": return post ? saverPage(r, Savers.TRIAL) : get ? saverTried() : notAllowed();
            case "/api/screensaver/own": return post ? saverPage(r, Savers.OWN) : notAllowed();
            case "/api/screensaver/own/remove": return post ? saverOwnRemove() : notAllowed();
            case "/api/updates/check": return post ? onTv("updateCheck") : notAllowed();
            case "/api/updates/install": return post ? installUpdate() : notAllowed();
            case "/api/adb/setup": return post ? adbSetup() : notAllowed();
            case "/api/adb/setup/result": return get ? adbSetupResult(ADB_SETUP_RESULT, r.query.get("id")) : notAllowed();
            case "/api/adb/pair": return post ? adbPair(json(r)) : notAllowed();
            case "/api/adb/pair/result": return get ? adbSetupResult(ADB_PAIR_RESULT, r.query.get("id")) : notAllowed();
            case "/api/adb/run": return post ? adbRun(json(r), phone(r)) : notAllowed();
            case "/api/adb/result": return get ? adbResult(r.query.get("id")) : notAllowed();
            case "/api/debloat": return get ? debloatState() : notAllowed();
            case "/api/debloat/run": return post ? debloatRun(json(r), phone(r)) : notAllowed();
            case "/api/debloat/result": return get ? debloatResult(r.query.get("id")) : notAllowed();
            case "/api/hdmi": return post ? hdmi(json(r)) : notAllowed();
            case "/api/hdmi/result": return get ? adbSetupResult(HDMI_RESULT, r.query.get("id")) : notAllowed();
            case "/api/hdmi/input": return post ? hdmiInput(json(r)) : notAllowed();
            case "/api/import": return post ? importBackup(r) : notAllowed();
            case "/api/apk": return post ? pushApk(r) : notAllowed();
            case "/api/apk/status": return get ? apkStatus(r.query.get("id")) : notAllowed();
            case "/api/apk/cancel": return post ? apkCancel(json(r)) : notAllowed();
            case "/api/cards": return get ? cards() : notAllowed();
            case "/api/cards/sources": return get ? cardSources() : post ? cardOwnSources(json(r)) : notAllowed();
            case "/api/cards/ready": return get ? cardsReady() : notAllowed();
            case "/api/cards/look": return post ? cardLook(json(r)) : notAllowed();
            case "/api/cards/try": return post ? cardTry(json(r)) : notAllowed();
            case "/api/cards/save": return post ? cardSave(json(r)) : notAllowed();
            case "/api/cards/arrange": return post ? cardArrange(json(r)) : notAllowed();
            case "/api/cards/remove": return post ? cardRemove(json(r)) : notAllowed();
            case "/api/github": return get ? github() : notAllowed();
            case "/api/github/follow": return post ? githubFollow(json(r)) : notAllowed();
            case "/api/github/asset": return post ? githubDo("ghAsset", json(r), "asset") : notAllowed();
            case "/api/github/channel": return post ? githubChannel(json(r)) : notAllowed();
            case "/api/github/unfollow": return post ? githubDo("ghUnfollow", json(r), null) : notAllowed();
            case "/api/github/check": return post ? onTv("ghCheck") : notAllowed();
            case "/api/github/install": return post ? githubInstall(json(r)) : notAllowed();
            default: return error(404, "unknown");
        }
    }

    private Response staticFile(Request r) throws IOException {
        if (!"GET".equals(r.method) && !"HEAD".equals(r.method)) return notAllowed();
        String name;
        String type;
        switch (r.path) {
            case "/": case "/index.html": name = "index.html"; type = "text/html; charset=utf-8"; break;
            case "/app.js": name = "app.js"; type = "text/javascript; charset=utf-8"; break;
            case "/style.css": name = "style.css"; type = "text/css; charset=utf-8"; break;
            case "/i18n.json": name = "texts.json"; type = "application/json; charset=utf-8"; break;
            case "/card-icons.json": name = "card-icons.json"; type = "application/json; charset=utf-8"; break;
            case "/icon.png": name = "icon.png"; type = "image/png"; break;
            default: return Response.text(404, "not found");
        }
        try (InputStream in = context.getAssets().open("web/" + name)) {
            Response res = Response.bytes(200, type, Store.readAll(in, 2 * Limits.MB));
            if (name.equals("index.html")) {
                res.header("Content-Security-Policy", "default-src 'self'; img-src 'self' blob: data:; media-src 'self' blob:; "
                        + "style-src 'self' 'unsafe-inline'; script-src 'self'; connect-src 'self' https://raw.githubusercontent.com; frame-ancestors 'none'");
            }
            return res;
        }
    }

    // ---------------------------------------------------------------- state

    private Response state() throws JSONException {
        JSONObject o = new JSONObject();
        o.put("lang", language());
        o.put("version", Updater.shown(Updater.currentVersion(context)));
        Advanced adv = Advanced.load(files);
        DeviceTier.Measured measured = DeviceTier.Measured.load(files);
        String tier = DeviceTier.effective(adv, specs, measured);
        JSONObject device = new JSONObject();
        device.put("tier", tier);
        device.put("specTier", DeviceTier.classify(specs));
        device.put("measuredTier", measured.tier == null ? JSONObject.NULL : measured.tier);
        device.put("suggestion", measured.suggestion == null ? JSONObject.NULL : measured.suggestion);
        device.put("lastLate", tier.equals(measured.lateTier) ? measured.lastLate : -1);
        device.put("sdk", specs.sdk);
        boolean isTv = context.getPackageManager().hasSystemFeature(android.content.pm.PackageManager.FEATURE_LEANBACK);
        String rel = android.os.Build.VERSION.RELEASE;
        device.put("os", (isTv ? "Android TV" : "Android") + (rel != null && !rel.isEmpty() ? " " + rel : ""));
        device.put("model", android.os.Build.MODEL == null ? "" : android.os.Build.MODEL);
        device.put("brand", android.os.Build.BRAND == null ? "" : android.os.Build.BRAND);
        device.put("manufacturer", android.os.Build.MANUFACTURER == null ? "" : android.os.Build.MANUFACTURER);
        device.put("ramMb", specs.ramMb);
        device.put("uiWidth", specs.uiWidth);
        device.put("uiHeight", specs.uiHeight);
        device.put("panelHeight", Math.max(specs.uiHeight, specs.panelHeight));
        device.put("hevc4k", specs.hevc4k);
        device.put("chip", specs.chip);
        device.put("liveFrost", Background.liveFrost(tier, android.os.Build.VERSION.SDK_INT));
        device.put("frostVideo", Background.frostOverVideo(android.os.Build.VERSION.SDK_INT));
        o.put("device", device);
        Limits l = limits();
        JSONObject limits = new JSONObject();
        limits.put("pictureMax", l.pictureMax);
        limits.put("videoMax", l.videoMax);
        limits.put("videoSeconds", l.videoSeconds);
        limits.put("videoLong", l.videoLong);
        limits.put("videoShort", l.videoShort);
        limits.put("hevc", l.hevc);
        limits.put("iconMax", Limits.ICON_MAX);
        limits.put("importMax", Limits.IMPORT_MAX);
        limits.put("apkMax", Limits.APK_MAX);
        limits.put("nameMax", Limits.MAX_NAME_LENGTH);
        o.put("limits", limits);
        JSONObject settings = new JSONObject();
        settings.put("glass", adv.glass);
        settings.put("glow", adv.glow);
        settings.put("quality", adv.quality);
        settings.put("tier", adv.tier);
        settings.put("dockSize", adv.dockSize);
        settings.put("dockHide", adv.dockHide);
        settings.put("hideDockName", adv.hideDockName);
        settings.put("clockSize", adv.clockSize);
        settings.put("cardsHeight", adv.cardsHeight);
        settings.put("cardsIdle", adv.cardsIdle);
        settings.put("cardsFade", adv.cardsFade);
        settings.put("fadeSeconds", adv.fadeSeconds);
        settings.put("fadeClock", adv.fadeClock);
        settings.put("compact", adv.compact);
        settings.put("foldSeconds", adv.foldSeconds);
        settings.put("alignDock", adv.alignDock);
        settings.put("pillSide", adv.pillLeft ? "left" : "right");
        settings.put("dockApps", adv.dockApps);
        settings.put("qualityChoice", specs.uiHeight >= 1440);
        o.put("settings", settings);
        File still = Background.still(files);
        o.put("background", Background.video(files) != null ? "video" : Background.picture(files) != null ? "image" : "default");
        o.put("backgroundStamp", still == null ? 0 : still.lastModified());
        SharedState shared = SharedState.load(files);
        JSONObject prefs = new JSONObject();
        long tvSaver = HomeButtonService.tvScreensaverAfter(context);
        // As the main process keeps them (fitScreensaver), also when it hasn't yet
        prefs.put("screensaver", HomeButtonService.fitMinutes(shared.screensaverMinutes, tvSaver)); // CUSTOM: the seconds below
        prefs.put("screensaverCustom", HomeButtonService.fitCustom(shared.screensaverMinutes, shared.screensaverCustom, tvSaver));
        prefs.put("screensaverHere", Savers.kept(files) != null);
        Savers.look(context, () -> changed("settings"));
        JSONArray savers = new JSONArray();
        Context words = Lang.wrap(context, shared.language);
        for (Savers.Saver s : Savers.list(context)) savers.put(new JSONArray().put(s.id).put(Savers.label(words, files, s, shared.language)));
        prefs.put("savers", savers);
        prefs.put("saver", shared.saver);
        prefs.put("saverOwn", Savers.ownName(files));
        prefs.put("screensaverCustomMin", HomeButtonService.CUSTOM_MIN);
        prefs.put("screensaverCustomMax", tvSaver > 0 ? tvSaver / 1000 : HomeButtonService.CUSTOM_MAX);
        prefs.put("language", shared.language);
        JSONArray languages = new JSONArray();
        for (String[] lang : Lang.LANGUAGES) languages.put(new JSONArray().put(lang[0]).put(lang[1]));
        prefs.put("languages", languages);
        JSONArray minutes = new JSONArray();
        for (int m : HomeButtonService.screensaverChoices(tvSaver)) { // the choice, and what it comes to
            minutes.put(new JSONArray().put(m).put(HomeButtonService.screensaverShown(m, tvSaver)));
        }
        prefs.put("screensaverChoices", minutes);
        prefs.put("screensaverNote", SettingsMenus.screensaverNote(Lang.wrap(context, shared.language), tvSaver)); // left out when null
        JSONObject updates = new JSONObject();
        updates.put("daily", shared.updateChecks);
        updates.put("whatsNew", shared.whatsNew); // ReleaseNotes.showAfterUpdate
        String newer = shared.updateVersion;
        boolean isNewer = false;
        try {
            isNewer = newer != null && Updater.compare(newer, Updater.currentVersion(context)) > 0;
        } catch (NumberFormatException ignored) {
        }
        updates.put("available", isNewer ? Updater.shown(newer) : JSONObject.NULL);
        updates.put("notes", isNewer ? shared.updateNotes : "");
        updates.put("checkedAt", shared.updateCheckedAt);
        updates.put("triedAt", shared.updateTriedAt);
        prefs.put("updates", updates);
        int adb = AdbShell.state(context);
        prefs.put("adbSetUp", adb != AdbShell.MISSING);
        prefs.put("adbStopped", adb == AdbShell.STOPPED); // set up, but the TV isn't running the Home button service
        prefs.put("adbExtrasOff", AdbShell.extrasOff(Lang.wrap(context, shared.language))); // a ready line, or left out
        if (HdmiInputs.offered(context)) prefs.put("hdmi", hdmiState());
        prefs.put("github", "https://github.com/" + Updater.REPO);
        o.put("prefs", prefs);
        Map<String, String> names = Custom.names(context);
        Set<String> hidden = new HashSet<>(AppLoader.readList(context, "hidden.txt"));
        JSONArray apps = new JSONArray();
        Places places = places();
        for (AppInfo app : places.all) {
            JSONObject a = new JSONObject();
            a.put("pkg", app.packageName);
            a.put("place", places.dock.contains(app.packageName) ? "dock" : places.grid.contains(app.packageName) ? "grid" : "hidden");
            a.put("label", app.label);
            a.put("renamed", names.containsKey(app.packageName));
            a.put("customIcon", Custom.hasIcon(context, app.packageName));
            a.put("hidden", hidden.contains(app.packageName));
            a.put("stamp", stamp(app.packageName));
            apps.put(a);
        }
        o.put("apps", apps);
        return ok(o);
    }

    private Limits limits() {
        return Limits.forDevice(specs.hevc4k);
    }

    /** The home screen's tiles (the dock, then the apps below, in order) plus the hidden ones. */
    private static final class Places {
        final List<AppInfo> all = new ArrayList<>();
        final List<String> dock = new ArrayList<>(), grid = new ArrayList<>();
    }

    /** As the home screen lays them out, names and icons as the user set them. Cached briefly. */
    private synchronized Places places() {
        long now = System.currentTimeMillis();
        if (placesCache != null && now - placesCacheTime < 15_000) return placesCache;
        AppLoader.Result result = AppLoader.load(context);
        Places p = new Places();
        for (AppInfo a : result.dock) p.dock.add(a.packageName);
        for (AppInfo a : result.grid) p.grid.add(a.packageName);
        p.all.addAll(result.dock);
        p.all.addAll(result.grid);
        p.all.addAll(AppLoader.loadHidden(context));
        placesCache = p;
        placesCacheTime = now;
        thumbs.clear();
        return p;
    }

    private List<AppInfo> apps() {
        return places().all;
    }

    private synchronized void forgetApps() {
        placesCache = null;
        thumbs.clear();
    }

    private AppInfo app(String pkg) {
        if (pkg == null || !PACKAGE.matcher(pkg).matches()) return null;
        for (AppInfo a : apps()) if (a.packageName.equals(pkg)) return a;
        return null;
    }

    private long stamp(String pkg) {
        File icon = new File(new File(files, "icons"), pkg + ".png");
        return icon.isFile() ? icon.lastModified() : 0;
    }

    // ---------------------------------------------------------------- pictures for the page

    /** A tile as the home screen draws it, 320x180 JPEG. */
    private Response thumb(String pkg) {
        AppInfo app = app(pkg);
        if (app == null) return error(404, "app");
        byte[] cached;
        synchronized (this) {
            cached = thumbs.get(pkg);
        }
        if (cached == null) {
            int w = 320, h = 180;
            Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(bmp);
            c.drawColor(0xFF2A2A30);
            Drawable d = app.banner != null ? app.banner : app.icon;
            if (d != null) {
                Drawable copy = d.getConstantState() != null ? d.getConstantState().newDrawable().mutate() : d;
                if (app.banner != null) {
                    copy.setBounds(0, 0, w, h);
                } else {
                    int s = 114;
                    copy.setBounds((w - s) / 2, (h - s) / 2, (w + s) / 2, (h + s) / 2);
                }
                copy.draw(c);
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            bmp.compress(Bitmap.CompressFormat.JPEG, 85, out);
            bmp.recycle();
            cached = out.toByteArray();
            synchronized (this) {
                thumbs.put(pkg, cached);
            }
        }
        return Response.bytes(200, "image/jpeg", cached).header("Cache-Control", "private, max-age=600");
    }

    /** The background still (picture or the video's first frame), 640 wide. */
    private Response still() {
        File still = Background.still(files);
        if (still == null) return error(404, "none");
        Bitmap bmp = Background.decode(still, 640, 360, false);
        if (bmp == null) return error(404, "none");
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        bmp.compress(Bitmap.CompressFormat.JPEG, 85, out);
        bmp.recycle();
        return Response.bytes(200, "image/jpeg", out.toByteArray());
    }

    // ---------------------------------------------------------------- apps

    private Response name(JSONObject body) {
        AppInfo app = app(body.optString("pkg", null));
        if (app == null) return error(404, "app");
        String name = body.optString("name", "").trim();
        if (name.length() > Limits.MAX_NAME_LENGTH) return error(422, "name");
        synchronized (writeLock) {
            if (!Custom.setName(context, app.packageName, name)) return error(500, "save");
        }
        changed("apps");
        return ok(new JSONObject());
    }

    private Response hidden(JSONObject body) {
        AppInfo app = app(body.optString("pkg", null));
        if (app == null) return error(404, "app");
        synchronized (writeLock) {
            boolean saved = body.optBoolean("hidden", false) ? AppLoader.hide(context, app.packageName)
                    : AppLoader.unhide(context, app.packageName);
            if (!saved) return error(500, "save");
        }
        changed("apps");
        return ok(new JSONObject());
    }

    /**
     * The phone's Reorder: the dock's apps and the ones below, each in their new order. They must be
     * the same apps the TV shows now, or 409 (one was installed, removed or hidden meanwhile: the page reloads).
     */
    private Response order(JSONObject body) {
        JSONArray dock = body.optJSONArray("dock"), grid = body.optJSONArray("grid");
        if (dock == null || grid == null) return error(422, "order");
        if (dock.length() > Advanced.load(files).dockApps) return error(422, "dock");
        List<String> newDock = new ArrayList<>(), newGrid = new ArrayList<>();
        for (int i = 0; i < dock.length(); i++) newDock.add(dock.optString(i, ""));
        for (int i = 0; i < grid.length(); i++) newGrid.add(grid.optString(i, ""));
        synchronized (writeLock) {
            forgetApps(); // compared with the TV as it is now, not as cached
            Places now = places();
            Set<String> before = new HashSet<>(now.dock), after = new HashSet<>(newDock);
            before.addAll(now.grid);
            after.addAll(newGrid);
            if (after.size() != newDock.size() + newGrid.size() || !after.equals(before)) return error(409, "changed");
            if (!AppLoader.writePackages(context, "dock.txt", newDock)
                    || !AppLoader.writePackages(context, "order.txt", newGrid)) return error(500, "save");
        }
        changed("apps");
        return ok(new JSONObject());
    }

    private Response icon(Request r) throws IOException {
        AppInfo app = app(r.query.get("pkg"));
        if (app == null) return error(404, "app");
        if (!isPicture(r.header("content-type"))) return error(415, "type");
        if (!Limits.roomFor(r.contentLength * 2, freeSpace())) return error(507, "space"); // the upload, then the PNG
        File tmp = new File(context.getCacheDir(), "icon-upload-" + System.nanoTime());
        try {
            receive(r, tmp);
            if (!pictureOk(tmp)) return error(422, "picture");
            synchronized (writeLock) {
                try {
                    Custom.setIcon(context, app.packageName, tmp);
                } catch (IOException e) {
                    return error(500, "save"); // the old icon is untouched
                }
            }
        } finally {
            Store.delete(tmp);
        }
        changed("apps");
        return ok(new JSONObject());
    }

    private Response iconReset(JSONObject body) {
        AppInfo app = app(body.optString("pkg", null));
        if (app == null) return error(404, "app");
        synchronized (writeLock) {
            Custom.clearIcon(context, app.packageName);
        }
        changed("apps");
        return ok(new JSONObject());
    }

    // ---------------------------------------------------------------- background

    private Response wallpaper(Request r) throws IOException {
        String type = r.header("content-type");
        if (!isPicture(type)) return error(415, "type");
        if (!Limits.roomFor(r.contentLength, freeSpace())) return error(507, "space");
        File upload = new File(files, "wallpaper-" + System.nanoTime() + ".upload");
        try {
            receive(r, upload);
            if (!pictureOk(upload)) return error(422, "picture");
            synchronized (writeLock) {
                boolean png = type.toLowerCase(Locale.ROOT).contains("png");
                Background.clear(files);
                if (!upload.renameTo(new File(files, png ? Background.PICTURE_PNG : Background.PICTURE))) throw new IOException("save");
                makeBlur();
                touchAdvanced();
            }
        } finally {
            Store.delete(upload);
        }
        changed("background");
        return ok(new JSONObject());
    }

    private Response video(Request r) throws IOException, JSONException {
        String type = r.header("content-type");
        if (type == null || !type.toLowerCase(Locale.ROOT).startsWith("video/")) return error(415, "type");
        if (!Limits.roomFor(r.contentLength, freeSpace())) return error(507, "space");
        long stamp = System.nanoTime();
        File upload = new File(files, "background-" + stamp + ".upload");
        try {
            receive(r, upload);
            VideoCheck.Result check = VideoCheck.check(upload, limits());
            JSONObject o = new JSONObject();
            o.put("verdict", check.verdict.name().toLowerCase(Locale.ROOT));
            o.put("width", check.width);
            o.put("height", check.height);
            o.put("seconds", check.durationUs / 1e6);
            o.put("frameRate", check.frameRate);
            o.put("decodeFps", Math.round(check.decodeFps * 10) / 10.0);
            if (check.verdict != VideoCheck.Verdict.OK) return Response.json(422, o.toString());
            synchronized (writeLock) {
                File frame = new File(files, "background_frame-" + stamp + ".upload");
                if (!VideoCheck.saveFirstFrame(upload, frame, Math.min(1920, Math.max(640, specs.uiWidth)))) {
                    Store.delete(frame);
                    o.put("verdict", "not_video");
                    return Response.json(422, o.toString());
                }
                Background.clear(files);
                if (!frame.renameTo(new File(files, Background.VIDEO_FRAME)) || !upload.renameTo(new File(files, Background.VIDEO))) {
                    Background.clear(files);
                    throw new IOException("save");
                }
                makeBlur();
                touchAdvanced();
            }
            changed("background");
            return ok(o);
        } finally {
            Store.delete(upload);
        }
    }

    private Response backgroundReset() {
        synchronized (writeLock) {
            Background.clear(files);
            touchAdvanced();
        }
        changed("background");
        return ok(new JSONObject());
    }

    private void makeBlur() {
        try {
            Background.makeBlur(files, specs.uiWidth, specs.uiHeight);
        } catch (IOException e) {
            Store.delete(new File(files, Background.BLUR)); // frosted glass then falls back to plain glass
        }
    }

    // ---------------------------------------------------------------- settings

    private Response settings(JSONObject body) {
        synchronized (writeLock) {
            Advanced a = Advanced.load(files);
            Properties p = a.toProperties();
            for (String key : new String[] {"glass", "glow", "quality", "tier", "dockSize", "dockHide", "hideDockName", "clockSize", "cardsHeight", "cardsIdle", "cardsFade", "dockApps", "fadeSeconds", "fadeClock", "compact", "foldSeconds", "alignDock", "pillSide"}) {
                if (body.has(key)) p.setProperty(key, body.optString(key, ""));
            }
            Advanced updated = Advanced.fromProperties(p); // unknown values fall back to defaults
            if (body.has("tier") && !body.optString("tier", "").equals(updated.tier)) return error(422, "tier");
            if (body.has("dockSize") && !body.optString("dockSize", "").equals(String.valueOf(updated.dockSize))) return error(422, "dockSize");
            if (body.has("hideDockName") && !body.optString("hideDockName", "").equals(updated.hideDockName ? "on" : "off")) return error(422, "hideDockName");
            if (body.has("clockSize") && !body.optString("clockSize", "").equals(String.valueOf(updated.clockSize))) return error(422, "clockSize");
            if (body.has("cardsHeight") && !body.optString("cardsHeight", "").equals(String.valueOf(updated.cardsHeight))) return error(422, "cardsHeight");
            if (body.has("cardsIdle") && !body.optString("cardsIdle", "").equals(updated.cardsIdle ? "on" : "off")) return error(422, "cardsIdle");
            if (body.has("cardsFade") && !body.optString("cardsFade", "").equals(updated.cardsFade ? "on" : "off")) return error(422, "cardsFade");
            if (body.has("fadeSeconds") && !body.optString("fadeSeconds", "").equals(String.valueOf(updated.fadeSeconds))) return error(422, "fadeSeconds");
            if (body.has("fadeClock") && !body.optString("fadeClock", "").equals(updated.fadeClock ? "on" : "off")) return error(422, "fadeClock");
            if (body.has("compact") && !body.optString("compact", "").equals(updated.compact ? "on" : "off")) return error(422, "compact");
            if (body.has("foldSeconds") && !body.optString("foldSeconds", "").equals(String.valueOf(updated.foldSeconds))) return error(422, "foldSeconds");
            if (body.has("alignDock") && !body.optString("alignDock", "").equals(updated.alignDock ? "on" : "off")) return error(422, "alignDock");
            if (body.has("pillSide") && !body.optString("pillSide", "").equals(updated.pillLeft ? "left" : "right")) return error(422, "pillSide");
            if (body.has("dockApps") && !body.optString("dockApps", "").equals(String.valueOf(updated.dockApps))) return error(422, "dockApps");
            updated.changedAt = System.currentTimeMillis();
            try {
                updated.save(files);
            } catch (IOException e) {
                return error(500, "save");
            }
        }
        changed("settings");
        return ok(new JSONObject());
    }

    /** Language and screensaver live in the main process's preferences: it applies them (ApplyReceiver). */
    private Response prefs(JSONObject body) {
        Intent apply = new Intent(ApplyReceiver.ACTION_PREFS).setClass(context, ApplyReceiver.class);
        if (body.has("screensaver")) {
            int m = body.optInt("screensaver", -1), custom = body.optInt("screensaverCustom", 0);
            boolean own = m == HomeButtonService.CUSTOM && (custom >= HomeButtonService.CUSTOM_MIN
                    || custom == 0 && SharedState.load(files).screensaverCustom > 0);
            if (!own && !HomeButtonService.isScreensaverChoice(m)) return error(422, "screensaver");
            apply.putExtra("screensaver", m);
            apply.putExtra("screensaverCustom", custom);
        }
        if (body.optBoolean("screensaverRemove")) apply.putExtra("screensaverRemove", true);
        if (body.has("saver")) {
            String id = body.optString("saver");
            boolean offered = false;
            for (Savers.Saver s : Savers.list(context)) offered |= s.id.equals(id);
            if (!offered) return error(422, "saver");
            apply.putExtra("saver", id);
        }
        if (body.has("language")) {
            String tag = body.optString("language", "");
            boolean allowed = false;
            for (String[] l : Lang.LANGUAGES) allowed |= l[0].equals(tag);
            if (!allowed) return error(422, "language");
            apply.putExtra("language", tag);
        }
        if (body.has("updates")) {
            String u = body.optString("updates", "");
            if (!u.equals("daily") && !u.equals("off")) return error(422, "updates");
            apply.putExtra("updates", u.equals("daily"));
        }
        if (body.has("whatsNew")) {
            Object w = body.opt("whatsNew");
            if (!(w instanceof Boolean)) return error(422, "whatsNew");
            apply.putExtra("whatsNew", (Boolean) w);
        }
        context.sendBroadcast(apply);
        return ok(new JSONObject());
    }

    // ---------------------------------------------------------------- More tab: things done on the TV

    /** Where the home screen leaves the output of a command typed on the phone (see HomeActivity.fromPhone). */
    static final String ADB_RESULT = "adb_result.json";
    /** The same for how setting up over port 5555, and pairing with a code, ended. */
    static final String ADB_SETUP_RESULT = "adb_setup_result.json", ADB_PAIR_RESULT = "adb_pair_result.json";
    static final String DEBLOAT_RESULT = "debloat_result.json";
    /** And for whether the TV's HDMI inputs could be shown (HdmiActivity.test). */
    static final String HDMI_RESULT = "hdmi_result.json";
    private static final int ADB_COMMAND_MAX = 2000, ADB_OUTPUT_MAX = 20000;

    /** The home screen does it (it holds the screensaver, the updater and ADB, and their prompts on the TV). */
    private Response onTv(String what) {
        return onTv(new Intent(WebService.ACTION_DO).putExtra("do", what));
    }

    private Response onTv(Intent intent) {
        context.sendBroadcast(intent.setPackage(context.getPackageName()));
        return ok(new JSONObject());
    }

    /** A screensaver an AI wrote, as pasted on the phone: shown once, or in use from now on. */
    private Response saverPage(Request r, String id) throws IOException {
        String html = r.bodyText(Savers.OWN_MAX);
        if (!Savers.page(html)) return error(422, "page");
        try {
            Savers.write(files, id, html);
        } catch (IOException e) {
            return error(500, "save");
        }
        if (id.equals(Savers.TRIAL)) return onTv("screensaverTry");
        context.sendBroadcast(new Intent(ApplyReceiver.ACTION_PREFS).setClass(context, ApplyReceiver.class).putExtra("saver", Savers.OWN));
        return ok(new JSONObject());
    }

    /** What went wrong on the TV, and how many pictures a second it managed; not done while it is still being watched. */
    private Response saverTried() throws JSONException {
        String tried = Savers.tried(files);
        return ok((tried == null ? new JSONObject() : new JSONObject(tried)).put("done", tried != null));
    }

    /** The owner's own, while another is in use; the one in use goes with "Remove from this TV". */
    private Response saverOwnRemove() {
        File own = Savers.file(files, Savers.OWN);
        if (own.equals(Savers.kept(files))) return error(409, "used");
        Store.delete(own);
        changed("settings");
        return ok(new JSONObject());
    }

    private Response installUpdate() {
        String newer = SharedState.load(files).updateVersion;
        try {
            if (newer == null || Updater.compare(newer, Updater.currentVersion(context)) <= 0) return error(409, "none");
        } catch (NumberFormatException e) {
            return error(409, "none");
        }
        if (Installing.onTv(context) != null) return error(409, "busy");
        return onTv("updateInstall");
    }

    private Response adbSetup() throws JSONException {
        String id = Long.toHexString(new java.security.SecureRandom().nextLong());
        Store.delete(new File(files, ADB_SETUP_RESULT));
        onTv(new Intent(WebService.ACTION_DO).putExtra("do", "adbSetup").putExtra("id", id));
        return ok(new JSONObject().put("id", id));
    }

    private Response adbPair(JSONObject body) throws JSONException {
        String code = body.optString("code", "").trim();
        if (!code.matches("\\d{6}")) return error(422, "code");
        int port = body.optInt("port", -1);
        String id = Long.toHexString(new java.security.SecureRandom().nextLong());
        Store.delete(new File(files, ADB_PAIR_RESULT));
        onTv(new Intent(WebService.ACTION_DO)
                .putExtra("do", "adbPair")
                .putExtra("id", id)
                .putExtra("code", code)
                .putExtra("port", port));
        return ok(new JSONObject().put("id", id));
    }

    /** done: false until it has ended; then whether it worked, and the TV's words for it. */
    private Response adbSetupResult(String file, String id) throws JSONException {
        JSONObject o = new JSONObject().put("done", false);
        byte[] bytes = id == null ? null : Store.read(new File(files, file), 1 << 16);
        if (bytes == null) return ok(o);
        try {
            JSONObject saved = new JSONObject(new String(bytes, java.nio.charset.StandardCharsets.UTF_8));
            if (id.equals(saved.optString("id"))) {
                o.put("done", true).put("worked", saved.optBoolean("worked")).put("message", saved.optString("message", ""));
            }
        } catch (JSONException ignored) { // half written: asked again in a moment
        }
        return ok(o);
    }

    /** This phone, for as long as it is connected with this QR code. */
    private String phone(Request r) {
        try {
            byte[] d = java.security.MessageDigest.getInstance("SHA-256").digest((gate.key() + " " + r.header("x-glass-session"))
                    .getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return android.util.Base64.encodeToString(d, android.util.Base64.NO_WRAP);
        } catch (java.security.NoSuchAlgorithmException e) { // every Android has it
            throw new IllegalStateException(e);
        }
    }

    /** ask: the phone's first command, which waits for Allow on the TV (AdbShell.askForPhone, which decides). */
    private Response adbRun(JSONObject body, String phone) throws JSONException {
        String cmd = body.optString("cmd", "").trim();
        if (cmd.isEmpty() || cmd.length() > ADB_COMMAND_MAX) return error(422, "cmd");
        String id;
        boolean ask;
        synchronized (adbLock) {
            long now = System.currentTimeMillis();
            if (adbActiveId != null && !adbResultMatches(adbActiveId, adbActiveFile) && now - adbActiveSince < ADB_BUSY_TIMEOUT_MS) {
                return error(409, "busy");
            }
            id = Long.toHexString(new java.security.SecureRandom().nextLong());
            adbActiveId = id;
            adbActiveFile = ADB_RESULT;
            adbActiveSince = now;
            adbActivePhone = phone;
            ask = !phone.equals(adbAllowedPhone);
            Store.delete(new File(files, ADB_RESULT)); // the last command's output is gone; this one's comes later
        }
        onTv(new Intent(WebService.ACTION_DO).putExtra("do", "adbRun").putExtra("id", id).putExtra("cmd", cmd).putExtra("phone", phone));
        return ok(new JSONObject().put("id", id).put("ask", ask));
    }

    private boolean adbResultMatches(String id, String file) {
        if (id == null || file == null) return false;
        byte[] bytes = Store.read(new File(files, file), 2 << 20);
        if (bytes == null) return false;
        try {
            return id.equals(new JSONObject(new String(bytes, java.nio.charset.StandardCharsets.UTF_8)).optString("id"));
        } catch (JSONException e) {
            return false;
        }
    }

    /** done: false until the TV has run it (the first time it waits for Allow on the TV). */
    private Response adbResult(String id) throws JSONException {
        JSONObject o = new JSONObject().put("done", false);
        if (id == null) return ok(o);
        byte[] bytes = Store.read(new File(files, ADB_RESULT), 1 << 20);
        if (bytes == null) return ok(o); // not there yet
        try {
            JSONObject saved = new JSONObject(new String(bytes, java.nio.charset.StandardCharsets.UTF_8));
            if (id.equals(saved.optString("id"))) {
                synchronized (adbLock) {
                    if (id.equals(adbActiveId)) {
                        adbActiveId = null;
                        adbActiveFile = null;
                        if (saved.optBoolean("allowed")) adbAllowedPhone = adbActivePhone;
                    }
                }
                String output = saved.optString("output", "");
                if (output.length() > ADB_OUTPUT_MAX) output = output.substring(0, ADB_OUTPUT_MAX) + "\n…";
                o.put("done", true).put("output", output);
            }
        } catch (JSONException ignored) { // the old command's file, or half written: asked again in a moment
        }
        return ok(o);
    }

    // ---------------------------------------------------------------- More tab: TV Debloat

    private Response debloatState() throws JSONException {
        JSONObject o = new JSONObject();
        o.put("state", Debloat.load(files).toJson());
        JSONArray prot = new JSONArray();
        for (String p : Debloat.protectedPackages(context)) prot.put(p);
        o.put("protected", prot);
        o.put("model", android.os.Build.MODEL == null ? "" : android.os.Build.MODEL);
        o.put("brand", android.os.Build.BRAND == null ? "" : android.os.Build.BRAND);
        o.put("manufacturer", android.os.Build.MANUFACTURER == null ? "" : android.os.Build.MANUFACTURER);
        return ok(o);
    }

    private Response debloatRun(JSONObject body, String phone) throws JSONException {
        String action = body.optString("action", "").trim();
        if (!Debloat.ACTION_SYNC.equals(action) && !Debloat.ACTION_DISABLE.equals(action)
                && !Debloat.ACTION_ENABLE.equals(action) && !Debloat.ACTION_REAPPLY.equals(action)
                && !Debloat.ACTION_INSPECT_OTHER.equals(action) && !Debloat.ACTION_ENABLE_OTHER.equals(action)) {
            return error(422, "action");
        }
        JSONArray arr = body.optJSONArray("packages");
        java.util.List<String> pkgs = new java.util.ArrayList<>();
        if (arr != null) {
            if (arr.length() > Debloat.MAX_BATCH_PACKAGES) return error(422, "packages");
            for (int i = 0; i < arr.length(); i++) {
                String p = arr.optString(i, "").trim();
                if (!Debloat.isValidPackage(p)) return error(422, "package");
                pkgs.add(p);
            }
        }
        if (Debloat.ACTION_DISABLE.equals(action) && pkgs.isEmpty()) return error(422, "packages");
        if (Debloat.ACTION_ENABLE_OTHER.equals(action) && pkgs.size() != 1) return error(422, "packages");
        String id;
        boolean ask;
        synchronized (adbLock) {
            long now = System.currentTimeMillis();
            if (adbActiveId != null && !adbResultMatches(adbActiveId, adbActiveFile) && now - adbActiveSince < ADB_BUSY_TIMEOUT_MS) {
                return error(409, "busy");
            }
            id = Long.toHexString(new java.security.SecureRandom().nextLong());
            adbActiveId = id;
            adbActiveFile = DEBLOAT_RESULT;
            adbActiveSince = now;
            adbActivePhone = phone;
            ask = !phone.equals(adbAllowedPhone);
            Store.delete(new File(files, DEBLOAT_RESULT));
        }
        Intent intent = new Intent(WebService.ACTION_DO)
                .putExtra("do", "debloatRun")
                .putExtra("id", id)
                .putExtra("action", action)
                .putExtra("packages", pkgs.toArray(new String[0]))
                .putExtra("phone", phone);
        onTv(intent);
        return ok(new JSONObject().put("id", id).put("ask", ask));
    }

    private Response debloatResult(String id) throws JSONException {
        JSONObject o = new JSONObject().put("done", false);
        if (id == null) return ok(o);
        byte[] bytes = Store.read(new File(files, DEBLOAT_RESULT), 2 << 20);
        if (bytes == null) return ok(o);
        try {
            JSONObject saved = new JSONObject(new String(bytes, java.nio.charset.StandardCharsets.UTF_8));
            if (id.equals(saved.optString("id"))) {
                synchronized (adbLock) {
                    if (id.equals(adbActiveId)) {
                        adbActiveId = null;
                        adbActiveFile = null;
                        if (saved.optBoolean("allowed")) adbAllowedPhone = adbActivePhone;
                    }
                }
                saved.put("done", true);
                return ok(saved);
            }
        } catch (JSONException ignored) {
        }
        return ok(o);
    }

    // ---------------------------------------------------------------- More tab: HDMI inputs

    private JSONObject hdmiState() throws JSONException {
        JSONArray inputs = new JSONArray();
        for (HdmiInputs.Input i : HdmiInputs.inputs(context)) {
            inputs.put(new JSONObject().put("port", i.port).put("label", i.label).put("name", i.name).put("hidden", i.hidden));
        }
        return new JSONObject().put("place", HdmiInputs.place(files)).put("inputs", inputs);
    }

    /**
     * Which button shows the TV's HDMI inputs. The first time it isn't set yet: the TV is asked to try one, and
     * the phone gets the id to ask about; once that has worked it sends its choice again.
     */
    private Response hdmi(JSONObject body) throws JSONException {
        String place = body.optString("place", "");
        if (!HdmiInputs.isPlace(place)) return error(422, "place");
        if (!place.equals(HdmiInputs.OFF) && !HdmiInputs.works(files)) {
            if (!HdmiInputs.offered(context)) return error(409, "none");
            String id = Long.toHexString(new java.security.SecureRandom().nextLong());
            Store.delete(new File(files, HDMI_RESULT));
            onTv(new Intent(WebService.ACTION_DO).putExtra("do", "hdmiTest").putExtra("id", id));
            return ok(new JSONObject().put("id", id));
        }
        synchronized (writeLock) {
            try {
                HdmiInputs.setPlace(files, place);
            } catch (IOException e) {
                return error(500, "save");
            }
        }
        changed("hdmi");
        return ok(new JSONObject());
    }

    /** One port's name ("" for the TV's own) or whether it's hidden. The last one shown stays. */
    private Response hdmiInput(JSONObject body) {
        int port = body.optInt("port", 0);
        synchronized (writeLock) {
            List<HdmiInputs.Input> inputs = HdmiInputs.inputs(context);
            boolean known = false;
            for (HdmiInputs.Input i : inputs) known |= i.port == port;
            if (!known) return error(404, "port");
            try {
                if (body.has("name")) {
                    String name = body.optString("name", "").trim();
                    if (name.length() > Limits.MAX_NAME_LENGTH) return error(422, "name");
                    HdmiInputs.setName(files, port, name);
                }
                if (body.has("hidden") && !HdmiInputs.setHidden(files, inputs, port, body.optBoolean("hidden"))) return error(409, "last");
            } catch (IOException e) {
                return error(500, "save");
            }
        }
        changed("hdmi");
        return ok(new JSONObject());
    }

    // ---------------------------------------------------------------- More tab: Push APK

    /**
     * The upload streams straight into an install session (ApkPush): no file is made. ?kind=bundle
     * for a .apks / .xapk. Answers with the id the phone asks about while the TV shows its install screen.
     */
    private Response pushApk(Request r) throws JSONException {
        if (r.contentLength <= 0) return error(422, "apk");
        if (r.contentLength > Limits.APK_MAX) return error(413, "too_big");
        // staged, then unpacked by Android: room for twice the upload, plus the usual margin
        if (!Limits.roomFor(Math.multiplyExact(r.contentLength, 2L), freeSpace())) return error(507, "space");
        boolean bundle = "bundle".equals(r.query.get("kind"));
        try {
            String id = ApkPush.push(context, r.body, r.contentLength, bundle, freeSpace() - Limits.FREE_SPACE_MARGIN);
            return ok(new JSONObject().put("id", id));
        } catch (ApkPush.Refused e) {
            switch (e.code) {
                case "busy": return error(409, "busy");
                case "apk": return error(422, "apk");
                case "space": return error(507, "space");
                default: return error(500, "failed");
            }
        }
    }

    /** state: upload, waiting, confirm (the TV is asking), installed, failed or gone. Asked every second. */
    private Response apkStatus(String id) throws JSONException {
        ApkPush.Status s = ApkPush.status(id);
        JSONObject o = new JSONObject().put("state", s.state);
        if (s.reason != null) o.put("reason", s.reason);
        if (s.label != null) o.put("label", s.label);
        if (s.version != null) o.put("version", s.version);
        return ok(o);
    }

    /** The phone page closing (or Cancel): the install is given up and nothing is left on the TV. */
    private Response apkCancel(JSONObject body) {
        ApkPush.cancel(context, body.optString("id", null));
        return ok(new JSONObject());
    }

    // ---------------------------------------------------------------- More tab: GitHub apps

    /**
     * The followed apps (github.json, written by the home screen) with what is installed, and the
     * apps that could be followed: installed by the user, by name.
     */
    private Response github() throws JSONException {
        JSONObject o = new JSONObject();
        JSONArray subs = new JSONArray();
        Set<String> followed = new HashSet<>();
        for (GitHubApps.Sub s : GitHubApps.load(context)) {
            followed.add(s.pkg);
            String installed = GitHubApps.installedVersion(context, s.pkg);
            JSONObject j = new JSONObject().put("pkg", s.pkg).put("label", GitHubApps.label(context, s.pkg))
                    .put("repo", s.repo).put("state", s.state).put("verified", s.verified)
                    .put("installed", installed == null ? JSONObject.NULL : installed)
                    .put("update", GitHubApps.hasUpdate(context, s))
                    .put("assets", new JSONArray(s.assets)).put("chosen", s.pattern != null)
                    .put("beta", s.betaNow).put("channelChosen", s.beta != null);
            if (s.tag != null) j.put("tag", s.tag);
            if (s.version != null) j.put("version", s.version);
            if (s.assetName != null) j.put("asset", s.assetName);
            subs.put(j);
        }
        o.put("subs", subs);
        android.content.pm.PackageManager pm = context.getPackageManager();
        List<JSONObject> apps = new ArrayList<>();
        for (android.content.pm.ApplicationInfo ai : pm.getInstalledApplications(0)) {
            if ((ai.flags & android.content.pm.ApplicationInfo.FLAG_SYSTEM) != 0) continue;
            if (ai.packageName.equals(context.getPackageName()) || followed.contains(ai.packageName)) continue;
            apps.add(new JSONObject().put("pkg", ai.packageName).put("label", String.valueOf(ai.loadLabel(pm))));
        }
        apps.sort((a, b) -> a.optString("label").compareToIgnoreCase(b.optString("label")));
        o.put("apps", new JSONArray(apps));
        SharedState shared = SharedState.load(files);
        o.put("max", GitHubApps.MAX);
        o.put("daily", shared.updateChecks);
        o.put("triedAt", shared.ghTriedAt);
        String busy = Installing.onTv(context);
        o.put("busy", busy == null ? JSONObject.NULL : busy);
        return ok(o);
    }

    private Response githubFollow(JSONObject body) throws JSONException {
        String pkg = body.optString("pkg", ""), repo = GitHubApps.parseRepo(body.optString("repo", ""));
        if (!PACKAGE.matcher(pkg).matches() || GitHubApps.installedVersion(context, pkg) == null) return error(422, "pkg");
        if (repo == null) return error(422, "repo");
        boolean already = false;
        List<GitHubApps.Sub> list = GitHubApps.load(context);
        for (GitHubApps.Sub s : list) already |= s.pkg.equals(pkg);
        if (!already && list.size() >= GitHubApps.MAX) return error(409, "full");
        return onTv(new Intent(WebService.ACTION_DO).putExtra("do", "ghFollow").putExtra("pkg", pkg).putExtra("value", repo));
    }

    /** Asks the home screen (the one writer of github.json) to change one followed app. */
    private Response githubDo(String what, JSONObject body, String valueKey) {
        String pkg = body.optString("pkg", "");
        if (!PACKAGE.matcher(pkg).matches()) return error(422, "pkg");
        Intent i = new Intent(WebService.ACTION_DO).putExtra("do", what).putExtra("pkg", pkg);
        if (valueKey != null) {
            String value = body.optString(valueKey, "");
            if (value.isEmpty() || value.length() > 300) return error(422, valueKey);
            i.putExtra("value", value);
        }
        return onTv(i);
    }

    /** Stable releases only, or betas (pre-releases) too: "stable" or "beta". */
    private Response githubChannel(JSONObject body) {
        String channel = body.optString("channel", "");
        if (!channel.equals("stable") && !channel.equals("beta")) return error(422, "channel");
        return githubDo("ghChannel", body, "channel");
    }

    private Response githubInstall(JSONObject body) {
        String pkg = body.optString("pkg", "");
        if (Installing.onTv(context) != null) return error(409, "busy"); // one update at a time
        for (GitHubApps.Sub s : GitHubApps.load(context)) {
            if (s.pkg.equals(pkg) && GitHubApps.hasUpdate(context, s)) {
                return onTv(new Intent(WebService.ACTION_DO).putExtra("do", "ghInstall").putExtra("pkg", pkg));
            }
        }
        return error(409, "none");
    }

    // ---------------------------------------------------------------- AI cards (Cards)

    private Response cards() throws JSONException {
        Advanced adv = Advanced.load(files);
        String language = SharedState.load(files).language;
        JSONArray cards = new JSONArray();
        for (JSONObject c : Cards.load(files)) cards.put(Cards.worded(c, language));
        return ok(new JSONObject().put("cards", cards).put("places", Cards.PLACES)
                .put("shown", Cards.places(adv.compact, adv.dockSize))
                .put("fromRight", adv.compact && !adv.pillLeft).put("own", Cards.ownSources(files)));
    }

    /** What the phone's AI starts from: the user's own sources and the list on GitHub. */
    private Response cardSources() throws JSONException {
        String list = Cards.sources(Cards.ownSources(files), Cards.SOURCES.newest());
        return list == null ? error(502, "sources") : ok(new JSONObject().put("text", list));
    }

    private Response cardsReady() throws JSONException {
        String list = Cards.READY.newest();
        return list == null ? error(502, "ready") : ok(new JSONObject(list));
    }

    private Response cardOwnSources(JSONObject body) {
        String own = body.optString("own", "").replace("\r\n", "\n").trim();
        if (own.length() > Cards.OWN_MAX) return error(422, "own");
        try {
            Store.writeText(new File(files, Cards.OWN), own);
        } catch (IOException e) {
            return error(507, "save");
        }
        return ok(new JSONObject());
    }

    /** The phone's AI wants to see what some public addresses answer. */
    private Response cardLook(JSONObject body) throws JSONException {
        List<String> urls = new ArrayList<>();
        JSONArray a = body.optJSONArray("urls");
        for (int i = 0; a != null && i < a.length() && i < 10; i++) urls.add(a.optString(i));
        return ok(new JSONObject().put("text", Cards.look(urls, body.optString("find", ""), context)));
    }

    /** A card as the TV would show it now, or what is wrong with it. */
    private Response cardTry(JSONObject body) throws JSONException {
        JSONObject card = Cards.clean(body.optJSONObject("card")), o = new JSONObject();
        if (card == null) return ok(o.put("problem", "title, url and value_as are needed, each a short text"));
        try {
            long now = System.currentTimeMillis();
            JSONArray rows = new JSONArray();
            String language = SharedState.load(files).language;
            Cards.hours(Lang.wrap(context, language), language);
            Cards.Values got = Cards.run(card, now, context);
            for (String[] l : Cards.lines(got.rows, now, Cards.units(language))) rows.put(new JSONArray().put(l[0]).put(l[1]));
            o.put("rows", rows);
            if (got.trend != null) o.put("trend", new JSONArray(got.trend));
            if (got.bar != null) {
                JSONArray bars = new JSONArray(); // a bar for each row, null where there is none
                for (Cards.Row r : got.rows) bars.put(r.bar == null ? JSONObject.NULL : (Object) r.bar.part(now));
                o.put("bars", bars);
            }
            if (rows.length() == 0) o.put("empty", true).put("problem", "the address works, but no row at list has a usable value: a wrong id, path or direction, or nothing just now");
        } catch (IOException | RuntimeException e) {
            o.put("problem", String.valueOf(e.getMessage()));
            if (String.valueOf(e.getMessage()).startsWith("nothing at list")) o.put("empty", true); // no buses, no list: some sources do that
        }
        return ok(o);
    }

    private Response cardSave(JSONObject body) {
        JSONObject card = Cards.clean(body.optJSONObject("card"));
        if (card == null) return error(422, "card");
        List<JSONObject> list = Cards.load(files);
        int at = body.optInt("at", -1); // a card that changed takes its own place, if it is still there
        if (at >= 0) {
            if (at >= list.size() || !list.get(at).optString("url").equals(body.optString("was"))) return error(409, "gone");
            Cards.resize(card, Cards.wide(list.get(at)));
            list.set(at, card);
            return saveCards(list);
        }
        if (Cards.used(list) >= Cards.PLACES) return error(409, "full");
        list.add(card); // a wide one becomes square if only one place is left (Cards.load)
        return saveCards(list);
    }

    /** A card to another place in the row (to), or to another size (wide). */
    private Response cardArrange(JSONObject body) {
        List<JSONObject> list = Cards.load(files);
        int at = body.optInt("at", -1), to = body.optInt("to", at);
        if (at < 0 || at >= list.size() || !list.get(at).optString("url").equals(body.optString("was"))) return error(409, "gone");
        if (to < 0 || to >= list.size()) return error(422, "to");
        JSONObject card = list.remove(at);
        if (body.has("wide")) Cards.resize(card, body.optBoolean("wide"));
        list.add(to, card);
        return Cards.used(list) > Cards.PLACES ? error(409, "full") : saveCards(list);
    }

    private Response cardRemove(JSONObject body) {
        List<JSONObject> list = Cards.load(files);
        int at = body.optInt("at", -1);
        if (at < 0 || at >= list.size()) return error(422, "at");
        list.remove(at);
        return saveCards(list);
    }

    private Response saveCards(List<JSONObject> list) {
        try {
            Cards.save(files, list);
        } catch (IOException e) {
            return error(507, "save");
        }
        context.sendBroadcast(new Intent(WebService.ACTION_CHANGED).setPackage(context.getPackageName()).putExtra("what", "cards"));
        return ok(new JSONObject());
    }

    private Response acceptTier() {
        context.sendBroadcast(new Intent(ApplyReceiver.ACTION_ACCEPT_TIER).setClass(context, ApplyReceiver.class));
        return ok(new JSONObject());
    }

    // ---------------------------------------------------------------- backup

    private Response export() throws IOException {
        File out = new File(context.getCacheDir(), "glass-backup-" + System.nanoTime() + ".zip");
        SharedState shared = SharedState.load(files);
        Properties prefs = new Properties();
        prefs.setProperty("language", shared.language);
        prefs.setProperty("screensaver", String.valueOf(shared.screensaverMinutes));
        prefs.setProperty("screensaverCustom", String.valueOf(shared.screensaverCustom));
        prefs.setProperty("saver", shared.saver);
        String subs = GitHubApps.forBackup(context);
        if (subs != null) prefs.setProperty("github", subs);
        String debloat = Debloat.forBackup(files);
        if (debloat != null) prefs.setProperty("debloat", packed(debloat));
        prefs.setProperty("cards", packed(new JSONArray(Cards.load(files)).toString())); // here, not files of their own: older versions refuse a backup with files they don't know
        prefs.setProperty("cardSources", packed(Cards.ownSources(files)));
        synchronized (writeLock) {
            try (OutputStream os = new FileOutputStream(out)) {
                Backup.export(files, prefs, Updater.currentVersion(context), os);
            } catch (IOException | RuntimeException e) {
                Store.delete(out);
                throw e;
            }
        }
        return Response.fileOnce("application/zip", out)
                .header("Content-Disposition", "attachment; filename=\"glass-pro-launcher-backup.zip\"");
    }

    /** Properties write a Chinese character as six letters; this way it is four, and the longest cards stay under what a backup's preferences may weigh. */
    private static String packed(String s) {
        return android.util.Base64.encodeToString(s.getBytes(java.nio.charset.StandardCharsets.UTF_8), android.util.Base64.URL_SAFE | android.util.Base64.NO_PADDING | android.util.Base64.NO_WRAP);
    }

    /** Null: not there, or damaged. */
    private static String unpacked(String s) {
        try {
            return s == null ? null : new String(android.util.Base64.decode(s, android.util.Base64.URL_SAFE), java.nio.charset.StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private Response importBackup(Request r) throws IOException {
        if (r.contentLength <= 0) return error(422, "backup");
        if (r.contentLength > Limits.IMPORT_MAX) return error(413, "too_big");
        if (!Limits.roomFor(Math.multiplyExact(r.contentLength, 2L), freeSpace())) return error(507, "space");
        File staging = new File(files, "import-staging");
        synchronized (writeLock) {
            Backup.Staged staged;
            try {
                staged = Backup.stage(r.body, staging);
            } catch (IOException e) {
                return error(422, "backup");
            }
            File own = new File(staged.dir, Backup.SAVER);
            if (own.exists() && !Savers.whole(own)) {
                Backup.discard(staged);
                return error(422, "backup");
            }
            try {
                Backup.apply(staged, files);
            } catch (IOException e) { // everything is as it was
                android.util.Log.w("WebApi", "backup not restored", e);
                return error(500, "failed");
            }
            try { // not in backups from before AI cards: they stay as they are
                Cards.restore(files, unpacked(staged.prefs.getProperty("cards")), unpacked(staged.prefs.getProperty("cardSources")));
            } catch (IOException e) {
                android.util.Log.w("WebApi", "cards not restored", e);
            }
            checkRestoredBackground();
            makeBlur();
            Advanced a = Advanced.load(files);
            a.changedAt = System.currentTimeMillis();
            a.save(files);
            Intent apply = new Intent(ApplyReceiver.ACTION_PREFS).setClass(context, ApplyReceiver.class);
            try {
                apply.putExtra("screensaver", Integer.parseInt(staged.prefs.getProperty("screensaver", "-1").trim()));
                apply.putExtra("screensaverCustom", Integer.parseInt(staged.prefs.getProperty("screensaverCustom", "0").trim()));
            } catch (NumberFormatException ignored) {
            }
            String saver = staged.prefs.getProperty("saver", ""); // not in backups from before 5.5
            if (saver.matches("[a-z0-9]{1,24}") && !"0".equals(staged.prefs.getProperty("screensaver"))
                    && (!saver.equals(Savers.OWN) || Savers.file(files, Savers.OWN).isFile())) apply.putExtra("saver", saver);
            String lang = staged.prefs.getProperty("language");
            if (lang != null) apply.putExtra("language", lang.trim());
            context.sendBroadcast(apply); // ApplyReceiver checks both values again
            String subs = staged.prefs.getProperty("github"); // not in backups from before 5.4
            if (subs != null) onTv(new Intent(WebService.ACTION_DO).putExtra("do", "ghRestore").putExtra("value", subs));
            String debloat = unpacked(staged.prefs.getProperty("debloat")); // record only, never auto-executes ADB
            if (debloat != null) Debloat.fromBackup(files, debloat);
        }
        changed("all");
        return ok(new JSONObject());
    }

    /**
     * A backup may come from another TV (a 4K video on a TV that can't play it) or be damaged: the
     * restored background gets the same checks an upload gets, and what fails goes back to the default.
     */
    private void checkRestoredBackground() {
        File video = Background.video(files);
        if (video != null) {
            File frame = new File(files, Background.VIDEO_FRAME);
            if (VideoCheck.check(video, limits()).verdict != VideoCheck.Verdict.OK) {
                Store.delete(video);
                Store.delete(frame);
            } else if (!frame.isFile() || !pictureOk(frame)) {
                Store.delete(frame);
                if (!VideoCheck.saveFirstFrame(video, frame, Math.min(1920, Math.max(640, specs.uiWidth)))) {
                    Store.delete(video);
                    Store.delete(frame);
                }
            }
        } else {
            Store.delete(new File(files, Background.VIDEO_FRAME)); // a frame without its video is nothing
        }
        for (String name : new String[] {Background.PICTURE, Background.PICTURE_PNG}) {
            File f = new File(files, name);
            if (f.isFile() && !pictureOk(f)) Store.delete(f);
        }
    }

    // ---------------------------------------------------------------- helpers

    private void changed(String what) {
        forgetApps();
        context.sendBroadcast(new Intent(WebService.ACTION_CHANGED).setPackage(context.getPackageName()).putExtra("what", what));
    }

    private void touchAdvanced() {
        Advanced a = Advanced.load(files);
        a.changedAt = System.currentTimeMillis();
        try {
            a.save(files);
        } catch (IOException ignored) {
        }
    }

    /** Glass Pro Launcher's language as the main process last saved it. */
    private String language() {
        return SharedState.load(files).language;
    }

    private long freeSpace() {
        try {
            return new StatFs(files.getPath()).getAvailableBytes();
        } catch (IllegalArgumentException e) {
            return 0;
        }
    }

    private static boolean isPicture(String type) {
        if (type == null) return false;
        String t = type.toLowerCase(Locale.ROOT);
        return t.startsWith("image/jpeg") || t.startsWith("image/png") || t.startsWith("image/webp");
    }

    /** Readable as a picture, and not so large that decoding it could run the TV out of memory. */
    private static boolean pictureOk(File f) {
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(f.getPath(), o);
        return o.outWidth > 0 && o.outHeight > 0 && o.outWidth <= Limits.MAX_PICTURE_SIDE && o.outHeight <= Limits.MAX_PICTURE_SIDE;
    }

    /** Streams the request body into a file (the size was already checked against maxBody). */
    private static void receive(Request r, File to) throws IOException {
        Store.write(to, out -> {
            byte[] buf = new byte[64 * 1024];
            int n;
            long total = 0;
            while ((n = r.body.read(buf)) > 0) {
                total += n;
                out.write(buf, 0, n);
            }
            if (total != r.contentLength) throw new IOException("cut short");
        });
    }

    /** A body that isn't JSON: answered 400, never read as "nothing set". */
    private static final class BadJson extends IOException {
        BadJson() {
            super("bad json");
        }
    }

    private static JSONObject json(Request r) throws IOException {
        try {
            return new JSONObject(r.bodyText((int) JSON_MAX));
        } catch (JSONException e) {
            throw new BadJson();
        }
    }

    private static Response ok(JSONObject o) {
        try {
            o.put("ok", true);
        } catch (JSONException ignored) {
        }
        return Response.json(200, o.toString());
    }

    private static Response error(int status, String code) {
        return Response.json(status, "{\"ok\":false,\"error\":\"" + code + "\"}");
    }

    private static Response notAllowed() {
        return error(405, "method");
    }
}
