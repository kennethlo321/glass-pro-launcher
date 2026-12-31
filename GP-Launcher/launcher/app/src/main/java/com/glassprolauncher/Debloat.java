package com.glassprolauncher;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.media.tv.TvInputInfo;
import android.media.tv.TvInputManager;
import android.os.Build;
import android.provider.Settings;
import android.view.inputmethod.InputMethodInfo;
import android.view.inputmethod.InputMethodManager;
import android.webkit.WebView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * TV Debloat engine: strict package validation, TV-side permanent protection list,
 * two-phase persistent record (pending -> confirmed) with backup support, single-session
 * batch execution via ADB (using pm list packages -e / -d before and after), and
 * community list parsing for Gathin23/cleanyourtv.
 */
final class Debloat {

    static final String FILE = "debloat.json";
    static final int MAX_PACKAGE_LEN = 128;
    static final int MAX_BATCH_PACKAGES = 200;

    static final String STATUS_OK = "ok";
    static final String STATUS_ALREADY_DISABLED = "already_disabled";
    static final String STATUS_ALREADY_ENABLED = "already_enabled";
    static final String STATUS_PROTECTED = "protected";
    static final String STATUS_INVALID = "invalid";
    static final String STATUS_NOT_MANAGED = "not_managed";
    static final String STATUS_NOT_FOUND = "not_found";
    static final String STATUS_SYSTEM_PROTECTED = "system_protected";
    static final String STATUS_TIMEOUT = "timeout";
    static final String STATUS_DISCONNECTED = "disconnected";
    static final String STATUS_NOT_USER_DISABLED = "not_user_disabled";
    static final String STATUS_ONLY_ONE = "only_one";

    static final String ACTION_SYNC = "sync";
    static final String ACTION_DISABLE = "disable";
    static final String ACTION_ENABLE = "enable";
    static final String ACTION_REAPPLY = "reapply";
    static final String ACTION_INSPECT_OTHER = "inspect_other";
    static final String ACTION_ENABLE_OTHER = "enable_other";

    /** Only letters, digits, dots, underscores; must start with a letter and have at least two dot-separated segments. */
    private static final Pattern PACKAGE_PATTERN = Pattern.compile("^[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z0-9_]+)+$");
    private static final Pattern FOLDER_PATTERN = Pattern.compile("^[A-Za-z0-9._-]+$");
    private static final Pattern INDEX_ROW_PATTERN = Pattern.compile("^\\|\\s*`([A-Za-z0-9._-]+)/`\\s*\\|\\s*([^|]+?)\\s*\\|\\s*([^|]+?)\\s*\\|\\s*(.*?)\\s*\\|\\s*$");
    private static final Pattern USER_LINE_PATTERN = Pattern.compile("^User\\s+(\\d+):(.*)");
    private static final Pattern ENABLED_VALUE_PATTERN = Pattern.compile("\\benabled=(\\d+)\\b");

    /** Core system/launcher/input/WebView/Play/installer packages that must never be disabled even if listed. */
    static final Set<String> STATIC_PROTECTED = Collections.unmodifiableSet(new LinkedHashSet<>(Arrays.asList(
            "android",
            "com.glassprolauncher",
            "com.android.systemui",
            "com.android.settings",
            "com.android.providers.settings",
            "com.android.tv.settings",
            "com.android.inputmethod.latin",
            "com.google.android.inputmethod.latin",
            "com.android.packageinstaller",
            "com.google.android.packageinstaller",
            "com.android.permissioncontroller",
            "com.google.android.permissioncontroller",
            "com.android.webview",
            "com.google.android.webview",
            "com.android.providers.tv",
            "com.android.tv",
            "com.google.android.gms",
            "com.google.android.gsf",
            "com.google.android.gsf.login",
            "com.google.android.tvlauncher",
            "com.google.android.apps.tv.launcherx",
            "com.google.android.tv.remote.service",
            "com.amazon.tv.launcher",
            "com.amazon.tv.settings",
            "com.amazon.tv.settings.v2",
            "com.amazon.tv.ime",
            "com.amazon.firehomestarter",
            "com.amazon.ftv.glorialist",
            "com.amazon.webview.chromium",
            "com.amazon.packageinstaller",
            "com.amazon.tv.input",
            "com.amazon.tv.oobe",
            "com.mediatek.tvinput",
            "com.mediatek.tv.service",
            "com.mediatek.wwtv.tvcenter",
            "com.mediatek.autopair",
            "com.tcl.tv",
            "com.tcl.tvinput",
            "com.tcl.tvpassthrough",
            "com.tcl.autopair",
            "com.tcl.settings",
            "com.tcl.tcl_bt_rcu_service",
            "com.tcl.providers.config",
            "com.tcl.inputmethod.international",
            "com.tcl.systemserver",
            "com.tcl.system.server",
            "com.tcl.keycustomfunctionservice",
            "com.tcl.sourcemananger",
            "com.tcl.framework.custom",
            "com.android.bluetooth",
            "com.google.android.tv.inputplayer",
            "com.droidlogic.tvinput",
            "com.sony.dtv.tvx",
            "com.sony.dtv.tvapi",
            "org.droidtv.playtv",
            "org.droidtv.GlobalKey",
            "org.droidtv.settings",
            "com.smartdevice.livetv",
            "com.smartdevice.duplebluetooth",
            "com.realtek.dtv",
            "com.realtek.tv",
            "com.realtek.tv.passthrough",
            "com.hisense.tv.inputs",
            "com.hisense.tv.hitvinput",
            "com.hisense.bluetoothpair",
            "com.sdmc.bluetoothconnect",
            "com.sdmc.btservice",
            "com.sdmc.remotecontrolservice",
            "com.mi.bluetooth",
            "com.mitv.livetv",
            "com.vt.tv.input",
            "com.nes.tvglobalkeyhandler",
            "com.apps.bluetoothremote",
            "com.android.location.fused"
    )));

    private Debloat() {}

    /** Strict package name check: letters, digits, dots, underscores only, no '..' or leading non-letter. */
    static boolean isValidPackage(String pkg) {
        if (pkg == null || pkg.isEmpty() || pkg.length() > MAX_PACKAGE_LEN) return false;
        return PACKAGE_PATTERN.matcher(pkg).matches();
    }

    /** Strict folder check for cleanyourtv examples/<folder>/debloat.txt (prevents path traversal). */
    static boolean isValidFolder(String folder) {
        if (folder == null || folder.isEmpty() || folder.length() > 128) return false;
        if (folder.contains("..") || folder.equals(".")) return false;
        return FOLDER_PATTERN.matcher(folder).matches();
    }

    /** Checks whether pkg is in the permanent protected set (case-sensitive Android package name). */
    static boolean isProtected(String pkg, Set<String> protectedSet) {
        if (pkg == null) return true;
        if (STATIC_PROTECTED.contains(pkg)) return true;
        return protectedSet != null && protectedSet.contains(pkg);
    }

    /**
     * Builds the TV-side permanent protected package set:
     * static core packages + dynamically queried current/stock Home launchers, System Settings,
     * keyboards (IMEs), active WebView provider, package installers, TV inputs, and Glass Pro Launcher itself.
     * Never used to check target package existence or disabled state (ADB pm list handles that).
     */
    static Set<String> protectedPackages(Context context) {
        Set<String> out = new LinkedHashSet<>(STATIC_PROTECTED);
        if (context == null) return out;
        try {
            String self = context.getPackageName();
            if (isValidPackage(self)) out.add(self);
        } catch (Throwable ignored) {}

        PackageManager pm = null;
        try { pm = context.getPackageManager(); } catch (Throwable ignored) {}
        if (pm != null) {
            // Current and stock Home launchers
            addIntentPackages(pm, new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME), out);
            try {
                ResolveInfo defHome = pm.resolveActivity(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME), 0);
                if (defHome != null && defHome.activityInfo != null && isValidPackage(defHome.activityInfo.packageName)) {
                    out.add(defHome.activityInfo.packageName);
                }
            } catch (Throwable ignored) {}

            // System Settings
            addIntentPackages(pm, new Intent(Settings.ACTION_SETTINGS), out);

            // Package installers
            Intent install = new Intent(Intent.ACTION_INSTALL_PACKAGE);
            install.setType("application/vnd.android.package-archive");
            addIntentPackages(pm, install, out);
            Intent viewApk = new Intent(Intent.ACTION_VIEW);
            viewApk.setType("application/vnd.android.package-archive");
            addIntentPackages(pm, viewApk, out);
        }

        // Enabled and default keyboards (IMEs)
        try {
            InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                List<InputMethodInfo> list = imm.getEnabledInputMethodList();
                if (list != null) {
                    for (InputMethodInfo info : list) {
                        if (info != null && isValidPackage(info.getPackageName())) out.add(info.getPackageName());
                    }
                }
            }
        } catch (Throwable ignored) {}
        try {
            String defIme = Settings.Secure.getString(context.getContentResolver(), Settings.Secure.DEFAULT_INPUT_METHOD);
            if (defIme != null) {
                int slash = defIme.indexOf('/');
                String imePkg = slash > 0 ? defIme.substring(0, slash) : defIme;
                if (isValidPackage(imePkg)) out.add(imePkg);
            }
        } catch (Throwable ignored) {}

        // Active WebView provider
        try {
            if (Build.VERSION.SDK_INT >= 26) {
                PackageInfo wv = WebView.getCurrentWebViewPackage();
                if (wv != null && isValidPackage(wv.packageName)) out.add(wv.packageName);
            }
        } catch (Throwable ignored) {}
        try {
            String wvProv = Settings.Global.getString(context.getContentResolver(), "webview_provider");
            if (isValidPackage(wvProv)) out.add(wvProv);
        } catch (Throwable ignored) {}

        // TV inputs
        try {
            TvInputManager tim = (TvInputManager) context.getSystemService(Context.TV_INPUT_SERVICE);
            if (tim != null) {
                List<TvInputInfo> inputs = tim.getTvInputList();
                if (inputs != null) {
                    for (TvInputInfo info : inputs) {
                        if (info != null && info.getServiceInfo() != null && isValidPackage(info.getServiceInfo().packageName)) {
                            out.add(info.getServiceInfo().packageName);
                        }
                    }
                }
            }
        } catch (Throwable ignored) {}

        return out;
    }

    private static void addIntentPackages(PackageManager pm, Intent intent, Set<String> out) {
        try {
            List<ResolveInfo> list = pm.queryIntentActivities(intent, 0);
            if (list == null) return;
            for (ResolveInfo ri : list) {
                if (ri != null && ri.activityInfo != null && isValidPackage(ri.activityInfo.packageName)) {
                    out.add(ri.activityInfo.packageName);
                }
            }
        } catch (Throwable ignored) {}
    }

    /** Parses untruncated output of `pm list packages -e` or `pm list packages -d`. */
    static Set<String> parsePackageList(String output) {
        Set<String> pkgs = new LinkedHashSet<>();
        if (output == null || output.isEmpty()) return pkgs;
        for (String rawLine : output.split("\\r?\\n")) {
            String line = rawLine.trim();
            if (!line.startsWith("package:")) continue;
            String pkg = line.substring("package:".length()).trim();
            // Handle optional "=..." suffix if any OEM prints extra fields
            int sp = pkg.indexOf(' ');
            if (sp > 0) pkg = pkg.substring(0, sp).trim();
            if (isValidPackage(pkg)) pkgs.add(pkg);
        }
        return pkgs;
    }

    /**
     * Parses the current user (User 0) `enabled=<n>` value from untruncated `dumpsys package <pkg>` output.
     * Stops before `Hidden system packages:` so archived pre-update system copies are never inspected.
     * Returns -1 if not found.
     */
    static int parseUser0Enabled(String dumpsysOutput) {
        if (dumpsysOutput == null || dumpsysOutput.isEmpty()) return -1;
        boolean inUser0 = false;
        for (String rawLine : dumpsysOutput.split("\\r?\\n")) {
            String trimmed = rawLine.trim();
            if (trimmed.startsWith("Hidden system packages:")) break;
            Matcher um = USER_LINE_PATTERN.matcher(trimmed);
            if (um.matches()) {
                if ("0".equals(um.group(1))) {
                    inUser0 = true;
                    Matcher em = ENABLED_VALUE_PATTERN.matcher(um.group(2));
                    if (em.find()) {
                        try { return Integer.parseInt(em.group(1)); } catch (NumberFormatException ignored) { return -1; }
                    }
                } else {
                    inUser0 = false;
                }
                continue;
            }
            if (inUser0) {
                if (trimmed.isEmpty() || !Character.isWhitespace(rawLine.charAt(0))) {
                    inUser0 = false;
                    continue;
                }
                Matcher em = ENABLED_VALUE_PATTERN.matcher(trimmed);
                if (em.find()) {
                    try { return Integer.parseInt(em.group(1)); } catch (NumberFormatException ignored) { return -1; }
                }
            }
        }
        return -1;
    }

    /** Returns true only when User 0 has `enabled=3` (COMPONENT_ENABLED_STATE_DISABLED_USER). */
    static boolean isUserDisabled(String dumpsysOutput) {
        return parseUser0Enabled(dumpsysOutput) == 3;
    }

    /**
     * Candidates for "disabled elsewhere": packages in `pm list packages -d` excluding every package
     * recorded in this app's state (`disabled`, `pendingDisable`, `pendingEnable`).
     */
    static List<String> otherDisabledCandidates(Set<String> tvDisabled, State state) {
        List<String> out = new ArrayList<>();
        if (tvDisabled == null || tvDisabled.isEmpty()) return out;
        for (String pkg : tvDisabled) {
            if (!isValidPackage(pkg)) continue;
            if (state != null && (state.disabled.contains(pkg) || state.pendingDisable.contains(pkg) || state.pendingEnable.contains(pkg))) {
                continue;
            }
            out.add(pkg);
        }
        Collections.sort(out);
        return out;
    }

    // ---------------------------------------------------------------- two-phase state & backup

    static final class State {
        String device = "";
        final Set<String> disabled = new LinkedHashSet<>();
        final Set<String> pendingDisable = new LinkedHashSet<>();
        final Set<String> pendingEnable = new LinkedHashSet<>();

        JSONObject toJson() throws JSONException {
            JSONObject o = new JSONObject();
            o.put("device", device == null ? "" : device);
            o.put("disabled", toArray(disabled));
            o.put("pendingDisable", toArray(pendingDisable));
            o.put("pendingEnable", toArray(pendingEnable));
            return o;
        }

        static State fromJson(JSONObject o) {
            State s = new State();
            if (o == null) return s;
            s.device = o.optString("device", "");
            readPackages(o.optJSONArray("disabled"), s.disabled);
            readPackages(o.optJSONArray("pendingDisable"), s.pendingDisable);
            readPackages(o.optJSONArray("pendingEnable"), s.pendingEnable);
            return s;
        }

        private static JSONArray toArray(Set<String> set) {
            JSONArray a = new JSONArray();
            for (String p : set) a.put(p);
            return a;
        }

        private static void readPackages(JSONArray a, Set<String> out) {
            if (a == null) return;
            for (int i = 0; i < a.length(); i++) {
                String p = a.optString(i, "").trim();
                if (isValidPackage(p)) out.add(p);
            }
        }
    }

    interface Persistence {
        State load();
        void save(State state);
    }

    static Persistence filePersistence(File filesDir, String deviceModel) {
        return new Persistence() {
            @Override public State load() {
                State s = Debloat.load(filesDir);
                if ((s.device == null || s.device.isEmpty()) && deviceModel != null) s.device = deviceModel;
                return s;
            }
            @Override public void save(State state) {
                if ((state.device == null || state.device.isEmpty()) && deviceModel != null) state.device = deviceModel;
                Debloat.save(filesDir, state);
            }
        };
    }

    static State load(File filesDir) {
        if (filesDir == null) return new State();
        byte[] bytes = Store.read(new File(filesDir, FILE), 1 << 20);
        if (bytes == null) return new State();
        try {
            return State.fromJson(new JSONObject(new String(bytes, StandardCharsets.UTF_8)));
        } catch (JSONException e) {
            return new State();
        }
    }

    static void save(File filesDir, State state) {
        if (filesDir == null || state == null) return;
        try {
            Store.writeText(new File(filesDir, FILE), state.toJson().toString());
        } catch (Exception ignored) {}
    }

    /**
     * Reconciles two-phase pending items against actual TV package state from `pm list packages -e / -d`.
     * Returns true if state changed.
     */
    static boolean reconcile(State state, Set<String> tvEnabled, Set<String> tvDisabled) {
        if (state == null) return false;
        boolean changed = false;
        if (!state.pendingDisable.isEmpty()) {
            for (String pkg : new ArrayList<>(state.pendingDisable)) {
                if (tvDisabled.contains(pkg)) state.disabled.add(pkg);
                state.pendingDisable.remove(pkg);
                changed = true;
            }
        }
        if (!state.pendingEnable.isEmpty()) {
            for (String pkg : new ArrayList<>(state.pendingEnable)) {
                if (tvDisabled.contains(pkg)) state.disabled.add(pkg);
                else state.disabled.remove(pkg);
                state.pendingEnable.remove(pkg);
                changed = true;
            }
        }
        return changed;
    }

    /** Compact JSON string for backup prefs (null when nothing is recorded). */
    static String forBackup(File filesDir) {
        State s = load(filesDir);
        if (s.disabled.isEmpty() && s.pendingDisable.isEmpty() && s.pendingEnable.isEmpty()) return null;
        try {
            return s.toJson().toString();
        } catch (JSONException e) {
            return null;
        }
    }

    /** Restores recorded state from backup prefs without running ADB commands. */
    static boolean fromBackup(File filesDir, String raw) {
        if (filesDir == null || raw == null || raw.trim().isEmpty()) return false;
        try {
            State s = State.fromJson(new JSONObject(raw));
            save(filesDir, s);
            return true;
        } catch (JSONException e) {
            return false;
        }
    }

    // ---------------------------------------------------------------- single-session batch runner

    interface Shell {
        String exec(String cmd) throws Exception;
    }

    static final class ItemResult {
        final String pkg;
        final String status;
        final String detail;

        ItemResult(String pkg, String status, String detail) {
            this.pkg = pkg;
            this.status = status;
            this.detail = detail == null ? "" : detail;
        }

        JSONObject toJson() throws JSONException {
            return new JSONObject().put("pkg", pkg).put("status", status).put("detail", detail);
        }
    }

    static final class BatchResult {
        String error;
        final List<ItemResult> items = new ArrayList<>();
        State state = new State();
        final Set<String> tvEnabled = new LinkedHashSet<>();
        final Set<String> tvDisabled = new LinkedHashSet<>();
        final List<String> reenabled = new ArrayList<>();
        final List<String> otherDisabled = new ArrayList<>();
        boolean otherInspected = false;

        JSONObject toJson(String id, boolean allowed) throws JSONException {
            JSONObject o = new JSONObject();
            o.put("id", id);
            o.put("allowed", allowed);
            if (error != null) o.put("error", error);
            JSONArray arr = new JSONArray();
            for (ItemResult r : items) arr.put(r.toJson());
            o.put("items", arr);
            o.put("state", state.toJson());
            JSONArray re = new JSONArray();
            for (String p : reenabled) re.put(p);
            o.put("reenabled", re);
            JSONArray en = new JSONArray();
            for (String p : tvEnabled) en.put(p);
            o.put("tvEnabled", en);
            JSONArray dis = new JSONArray();
            for (String p : tvDisabled) dis.put(p);
            o.put("tvDisabled", dis);
            if (otherInspected) {
                o.put("otherInspected", true);
                JSONArray oth = new JSONArray();
                for (String p : otherDisabled) oth.put(p);
                o.put("otherDisabled", oth);
            }
            return o;
        }
    }

    static boolean isTimeout(Throwable t) {
        for (Throwable cur = t; cur != null; cur = cur.getCause()) {
            if (cur instanceof SocketTimeoutException) return true;
            String m = cur.getMessage();
            if (m != null) {
                String lower = m.toLowerCase(Locale.ROOT);
                if (lower.contains("timeout") || lower.contains("timed out") || lower.contains("no end after")) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Executes a Debloat batch inside a single ADB session:
     * 1) Runs `pm list packages -e` and `pm list packages -d` before changes
     * 2) Reconciles any two-phase pending items
     * 3) Executes each package individually (never chained with ';') with two-phase persistence
     * 4) Runs `pm list packages -e` and `pm list packages -d` after changes and commits final state.
     */
    static BatchResult runBatch(String action, List<String> requested, Set<String> protectedSet,
                                Shell shell, Persistence persistence) {
        BatchResult res = new BatchResult();
        State state = persistence.load();
        res.state = state;

        // 1. Pre-check via ADB pm list packages -e and -d
        Set<String> beforeEnabled;
        Set<String> beforeDisabled;
        try {
            beforeEnabled = parsePackageList(shell.exec("pm list packages -e"));
            beforeDisabled = parsePackageList(shell.exec("pm list packages -d"));
        } catch (Throwable t) {
            res.error = isTimeout(t) ? STATUS_TIMEOUT : STATUS_DISCONNECTED;
            return res;
        }

        // 2. Reconcile any leftover two-phase items from a prior interrupted session
        if (reconcile(state, beforeEnabled, beforeDisabled)) {
            persistence.save(state);
        }

        if (ACTION_SYNC.equals(action)) {
            res.tvEnabled.addAll(beforeEnabled);
            res.tvDisabled.addAll(beforeDisabled);
            computeReenabled(state, beforeEnabled, res.reenabled);
            return res;
        }

        if (ACTION_INSPECT_OTHER.equals(action)) {
            List<String> candidates = otherDisabledCandidates(beforeDisabled, state);
            for (String pkg : candidates) {
                if (!isValidPackage(pkg)) continue;
                try {
                    String dump = shell.exec("dumpsys package " + pkg);
                    if (isUserDisabled(dump)) res.otherDisabled.add(pkg);
                } catch (Throwable t) {
                    res.error = isTimeout(t) ? STATUS_TIMEOUT : STATUS_DISCONNECTED;
                    break;
                }
            }
            if (res.error == null) res.otherInspected = true;
            res.tvEnabled.addAll(beforeEnabled);
            res.tvDisabled.addAll(beforeDisabled);
            computeReenabled(state, beforeEnabled, res.reenabled);
            return res;
        }

        if (ACTION_ENABLE_OTHER.equals(action)) {
            return runEnableOther(requested, state, beforeEnabled, beforeDisabled, shell, res);
        }

        // Build target list
        List<String> targets = new ArrayList<>();
        if (ACTION_REAPPLY.equals(action)) {
            for (String pkg : state.disabled) {
                if (beforeEnabled.contains(pkg)) targets.add(pkg);
            }
        } else if (ACTION_ENABLE.equals(action) && (requested == null || requested.isEmpty())) {
            targets.addAll(state.disabled);
        } else if (requested != null) {
            Set<String> dedup = new LinkedHashSet<>();
            for (String p : requested) {
                if (p != null) dedup.add(p.trim());
            }
            targets.addAll(dedup);
        }

        boolean isDisable = ACTION_DISABLE.equals(action) || ACTION_REAPPLY.equals(action);
        boolean isEnable = ACTION_ENABLE.equals(action);
        if (!isDisable && !isEnable) {
            res.error = "invalid_action";
            return res;
        }

        // 3. Execute per-package commands individually
        Map<String, String> attemptedOutputs = new LinkedHashMap<>();
        Map<String, String> attemptedErrors = new LinkedHashMap<>();
        Map<String, ItemResult> preResolved = new LinkedHashMap<>();
        boolean connectionLost = false;

        for (String pkg : targets) {
            if (connectionLost) {
                preResolved.put(pkg, new ItemResult(pkg, STATUS_DISCONNECTED, ""));
                continue;
            }
            if (!isValidPackage(pkg)) {
                preResolved.put(pkg, new ItemResult(pkg, STATUS_INVALID, ""));
                continue;
            }
            if (isDisable) {
                if (isProtected(pkg, protectedSet)) {
                    preResolved.put(pkg, new ItemResult(pkg, STATUS_PROTECTED, ""));
                    continue;
                }
                if (!beforeEnabled.contains(pkg) && !beforeDisabled.contains(pkg)) {
                    preResolved.put(pkg, new ItemResult(pkg, STATUS_NOT_FOUND, ""));
                    continue;
                }
                if (beforeDisabled.contains(pkg)) {
                    preResolved.put(pkg, new ItemResult(pkg, STATUS_ALREADY_DISABLED, ""));
                    continue;
                }
                // Phase 1: record pending_disable before executing
                state.pendingDisable.add(pkg);
                persistence.save(state);
                try {
                    String out = shell.exec("pm disable-user --user 0 " + pkg);
                    attemptedOutputs.put(pkg, out == null ? "" : out.trim());
                } catch (Throwable t) {
                    if (isTimeout(t)) {
                        attemptedErrors.put(pkg, STATUS_TIMEOUT);
                    } else {
                        attemptedErrors.put(pkg, STATUS_DISCONNECTED);
                        connectionLost = true;
                    }
                }
            } else { // isEnable (restore)
                if (!state.disabled.contains(pkg) && !state.pendingEnable.contains(pkg)) {
                    preResolved.put(pkg, new ItemResult(pkg, STATUS_NOT_MANAGED, ""));
                    continue;
                }
                if (!beforeEnabled.contains(pkg) && !beforeDisabled.contains(pkg)) {
                    state.disabled.remove(pkg);
                    persistence.save(state);
                    preResolved.put(pkg, new ItemResult(pkg, STATUS_NOT_FOUND, ""));
                    continue;
                }
                if (beforeEnabled.contains(pkg)) {
                    state.disabled.remove(pkg);
                    persistence.save(state);
                    preResolved.put(pkg, new ItemResult(pkg, STATUS_ALREADY_ENABLED, ""));
                    continue;
                }
                // Phase 1: record pending_enable before executing
                state.pendingEnable.add(pkg);
                persistence.save(state);
                try {
                    String out = shell.exec("pm enable --user 0 " + pkg);
                    attemptedOutputs.put(pkg, out == null ? "" : out.trim());
                } catch (Throwable t) {
                    if (isTimeout(t)) {
                        attemptedErrors.put(pkg, STATUS_TIMEOUT);
                    } else {
                        attemptedErrors.put(pkg, STATUS_DISCONNECTED);
                        connectionLost = true;
                    }
                }
            }
        }

        // 4. Post-check via ADB pm list packages -e and -d
        Set<String> afterEnabled = null;
        Set<String> afterDisabled = null;
        if (!connectionLost && (!attemptedOutputs.isEmpty() || !attemptedErrors.isEmpty())) {
            try {
                afterEnabled = parsePackageList(shell.exec("pm list packages -e"));
                afterDisabled = parsePackageList(shell.exec("pm list packages -d"));
            } catch (Throwable t) {
                connectionLost = true;
            }
        }

        // 5. Phase 2 verification and final state commit
        boolean stateDirty = false;
        for (String pkg : targets) {
            if (preResolved.containsKey(pkg)) {
                res.items.add(preResolved.get(pkg));
                continue;
            }
            String errStatus = attemptedErrors.get(pkg);
            String rawOut = attemptedOutputs.get(pkg);
            if (isDisable) {
                if (afterDisabled != null && afterDisabled.contains(pkg)) {
                    state.pendingDisable.remove(pkg);
                    state.disabled.add(pkg);
                    stateDirty = true;
                    res.items.add(new ItemResult(pkg, STATUS_OK, rawOut));
                } else if (afterEnabled != null && afterEnabled.contains(pkg)) {
                    state.pendingDisable.remove(pkg);
                    stateDirty = true;
                    res.items.add(new ItemResult(pkg, errStatus != null ? errStatus : STATUS_SYSTEM_PROTECTED, rawOut));
                } else if (afterDisabled != null) {
                    state.pendingDisable.remove(pkg);
                    stateDirty = true;
                    res.items.add(new ItemResult(pkg, STATUS_NOT_FOUND, rawOut));
                } else {
                    // Post-check unavailable (disconnected/timeout): commit only if output unambiguously confirms disabled-user;
                    // otherwise leave in pendingDisable for next pm list reconciliation!
                    if (rawOut != null && rawOut.toLowerCase(Locale.ROOT).contains("disabled-user")) {
                        state.pendingDisable.remove(pkg);
                        state.disabled.add(pkg);
                        stateDirty = true;
                        res.items.add(new ItemResult(pkg, STATUS_OK, rawOut));
                    } else {
                        res.items.add(new ItemResult(pkg, errStatus != null ? errStatus : STATUS_DISCONNECTED, rawOut));
                    }
                }
            } else {
                if (afterEnabled != null && afterEnabled.contains(pkg)) {
                    state.pendingEnable.remove(pkg);
                    state.disabled.remove(pkg);
                    stateDirty = true;
                    res.items.add(new ItemResult(pkg, STATUS_OK, rawOut));
                } else if (afterDisabled != null && afterDisabled.contains(pkg)) {
                    state.pendingEnable.remove(pkg);
                    state.disabled.add(pkg);
                    stateDirty = true;
                    res.items.add(new ItemResult(pkg, errStatus != null ? errStatus : STATUS_SYSTEM_PROTECTED, rawOut));
                } else if (afterEnabled != null) {
                    state.pendingEnable.remove(pkg);
                    state.disabled.remove(pkg);
                    stateDirty = true;
                    res.items.add(new ItemResult(pkg, STATUS_NOT_FOUND, rawOut));
                } else {
                    if (rawOut != null && rawOut.toLowerCase(Locale.ROOT).contains("new state: enabled")) {
                        state.pendingEnable.remove(pkg);
                        state.disabled.remove(pkg);
                        stateDirty = true;
                        res.items.add(new ItemResult(pkg, STATUS_OK, rawOut));
                    } else {
                        res.items.add(new ItemResult(pkg, errStatus != null ? errStatus : STATUS_DISCONNECTED, rawOut));
                    }
                }
            }
        }
        if (stateDirty) persistence.save(state);

        Set<String> finalEnabled = afterEnabled != null ? afterEnabled : beforeEnabled;
        Set<String> finalDisabled = afterDisabled != null ? afterDisabled : beforeDisabled;
        res.tvEnabled.addAll(finalEnabled);
        res.tvDisabled.addAll(finalDisabled);
        computeReenabled(state, finalEnabled, res.reenabled);
        return res;
    }

    /**
     * Restores a single package that was disabled outside Glass Pro Launcher.
     * Never touches this app's persistent debloat records or backup, always enforces exactly one package,
     * re-verifies User 0 enabled=3 via `dumpsys package <pkg>` on the TV side, and post-verifies via `pm list packages -e`.
     */
    private static BatchResult runEnableOther(List<String> requested, State state,
                                              Set<String> beforeEnabled, Set<String> beforeDisabled,
                                              Shell shell, BatchResult res) {
        List<String> targets = new ArrayList<>();
        if (requested != null) {
            Set<String> dedup = new LinkedHashSet<>();
            for (String p : requested) {
                if (p != null && !p.trim().isEmpty()) dedup.add(p.trim());
            }
            targets.addAll(dedup);
        }
        if (targets.size() != 1) {
            res.error = STATUS_ONLY_ONE;
            res.tvEnabled.addAll(beforeEnabled);
            res.tvDisabled.addAll(beforeDisabled);
            computeReenabled(state, beforeEnabled, res.reenabled);
            return res;
        }
        String pkg = targets.get(0);
        if (!isValidPackage(pkg)) {
            res.items.add(new ItemResult(pkg, STATUS_INVALID, ""));
            res.tvEnabled.addAll(beforeEnabled);
            res.tvDisabled.addAll(beforeDisabled);
            computeReenabled(state, beforeEnabled, res.reenabled);
            return res;
        }
        if (state.disabled.contains(pkg) || state.pendingDisable.contains(pkg) || state.pendingEnable.contains(pkg)) {
            res.items.add(new ItemResult(pkg, STATUS_NOT_USER_DISABLED, ""));
            res.tvEnabled.addAll(beforeEnabled);
            res.tvDisabled.addAll(beforeDisabled);
            computeReenabled(state, beforeEnabled, res.reenabled);
            return res;
        }
        if (!beforeEnabled.contains(pkg) && !beforeDisabled.contains(pkg)) {
            res.items.add(new ItemResult(pkg, STATUS_NOT_FOUND, ""));
            res.tvEnabled.addAll(beforeEnabled);
            res.tvDisabled.addAll(beforeDisabled);
            computeReenabled(state, beforeEnabled, res.reenabled);
            return res;
        }
        if (beforeEnabled.contains(pkg)) {
            res.items.add(new ItemResult(pkg, STATUS_ALREADY_ENABLED, ""));
            res.tvEnabled.addAll(beforeEnabled);
            res.tvDisabled.addAll(beforeDisabled);
            computeReenabled(state, beforeEnabled, res.reenabled);
            return res;
        }
        // Mandatory TV-side re-verification: only restore if User 0 enabled=3
        try {
            String dump = shell.exec("dumpsys package " + pkg);
            if (!isUserDisabled(dump)) {
                res.items.add(new ItemResult(pkg, STATUS_NOT_USER_DISABLED, ""));
                res.tvEnabled.addAll(beforeEnabled);
                res.tvDisabled.addAll(beforeDisabled);
                computeReenabled(state, beforeEnabled, res.reenabled);
                return res;
            }
        } catch (Throwable t) {
            res.items.add(new ItemResult(pkg, isTimeout(t) ? STATUS_TIMEOUT : STATUS_DISCONNECTED, ""));
            res.tvEnabled.addAll(beforeEnabled);
            res.tvDisabled.addAll(beforeDisabled);
            computeReenabled(state, beforeEnabled, res.reenabled);
            return res;
        }

        String rawOut = "";
        String errStatus = null;
        boolean connectionLost = false;
        try {
            String out = shell.exec("pm enable --user 0 " + pkg);
            rawOut = out == null ? "" : out.trim();
        } catch (Throwable t) {
            if (isTimeout(t)) {
                errStatus = STATUS_TIMEOUT;
            } else {
                errStatus = STATUS_DISCONNECTED;
                connectionLost = true;
            }
        }

        Set<String> afterEnabled = null;
        Set<String> afterDisabled = null;
        if (!connectionLost) {
            try {
                afterEnabled = parsePackageList(shell.exec("pm list packages -e"));
                afterDisabled = parsePackageList(shell.exec("pm list packages -d"));
            } catch (Throwable t) {
                connectionLost = true;
            }
        }

        if (afterEnabled != null && afterEnabled.contains(pkg)) {
            res.items.add(new ItemResult(pkg, STATUS_OK, rawOut));
        } else if (afterDisabled != null && afterDisabled.contains(pkg)) {
            res.items.add(new ItemResult(pkg, errStatus != null ? errStatus : STATUS_SYSTEM_PROTECTED, rawOut));
        } else if (afterEnabled != null) {
            res.items.add(new ItemResult(pkg, STATUS_NOT_FOUND, rawOut));
        } else {
            res.items.add(new ItemResult(pkg, errStatus != null ? errStatus : STATUS_DISCONNECTED, rawOut));
        }

        Set<String> finalEnabled = afterEnabled != null ? afterEnabled : beforeEnabled;
        Set<String> finalDisabled = afterDisabled != null ? afterDisabled : beforeDisabled;
        res.tvEnabled.addAll(finalEnabled);
        res.tvDisabled.addAll(finalDisabled);
        computeReenabled(state, finalEnabled, res.reenabled);
        return res;
    }

    private static void computeReenabled(State state, Set<String> tvEnabled, List<String> out) {
        for (String pkg : state.disabled) {
            if (tvEnabled.contains(pkg)) out.add(pkg);
        }
    }

    // ---------------------------------------------------------------- cleanyourtv list parsing

    static final class IndexEntry {
        final String folder;
        final String tv;
        final String os;
        final String notes;
        final List<String> modelTokens;

        IndexEntry(String folder, String tv, String os, String notes, List<String> modelTokens) {
            this.folder = folder;
            this.tv = tv;
            this.os = os;
            this.notes = notes;
            this.modelTokens = modelTokens;
        }
    }

    /**
     * Parses Gathin23/cleanyourtv examples/README.md table rows.
     * Only accepts valid `examples/<folder>/` rows (no '..', ignores docs/devices/ notes).
     */
    static List<IndexEntry> parseIndex(String readme) {
        List<IndexEntry> out = new ArrayList<>();
        if (readme == null || readme.isEmpty()) return out;
        for (String line : readme.split("\\r?\\n")) {
            Matcher m = INDEX_ROW_PATTERN.matcher(line.trim());
            if (!m.matches()) continue;
            String folder = m.group(1).trim();
            if (!isValidFolder(folder)) continue;
            String tv = m.group(2).trim();
            String os = m.group(3).trim();
            String notes = m.group(4).trim();
            out.add(new IndexEntry(folder, tv, os, notes, extractModelTokens(tv)));
        }
        return out;
    }

    /** Extracts exact candidate model tokens from the TV column (parenthesized codes and slash-separated names). */
    static List<String> extractModelTokens(String tv) {
        List<String> tokens = new ArrayList<>();
        if (tv == null || tv.isEmpty()) return tokens;
        Matcher parens = Pattern.compile("\\(([^)]+)\\)").matcher(tv);
        while (parens.find()) {
            for (String part : parens.group(1).split("[,/]")) {
                String t = part.trim();
                if (!t.isEmpty()) tokens.add(t);
            }
        }
        return tokens;
    }

    /**
     * Exact model match only: returns an entry only if deviceModel matches one of its exact model tokens
     * or its exact TV title (case-insensitive). Returns null if ambiguous or no exact match.
     */
    static IndexEntry findExactModelMatch(List<IndexEntry> entries, String deviceModel) {
        if (entries == null || deviceModel == null) return null;
        String target = deviceModel.trim();
        if (target.isEmpty()) return null;
        IndexEntry matched = null;
        for (IndexEntry e : entries) {
            boolean hit = e.tv.equalsIgnoreCase(target);
            if (!hit) {
                for (String tok : e.modelTokens) {
                    if (tok.equalsIgnoreCase(target)) {
                        hit = true;
                        break;
                    }
                }
            }
            if (hit) {
                if (matched != null) return null; // multiple exact matches -> require manual selection
                matched = e;
            }
        }
        return matched;
    }

    static final class ListItem {
        final String pkg;
        final String group;
        final String note;
        final boolean optional;

        ListItem(String pkg, String group, String note, boolean optional) {
            this.pkg = pkg;
            this.group = group;
            this.note = note;
            this.optional = optional;
        }
    }

    /**
     * Parses a cleanyourtv `debloat.txt` file:
     * - `#` headings set the current group name
     * - Uncommented valid package lines are recommended items (optional = false)
     * - Commented lines starting with `# <valid.pkg>` are optional/owner-choice items (optional = true)
     */
    static List<ListItem> parseDebloatList(String text) {
        List<ListItem> out = new ArrayList<>();
        if (text == null || text.isEmpty()) return out;
        String group = "";
        Set<String> seen = new LinkedHashSet<>();
        for (String raw : text.split("\\r?\\n")) {
            String line = raw.trim();
            if (line.isEmpty()) continue;
            if (line.startsWith("#")) {
                String body = line.replaceFirst("^#+\\s*", "").trim();
                if (body.isEmpty() || body.startsWith("===") || body.startsWith("---")) continue;
                String[] parts = splitPackageAndNote(body);
                if (parts != null) {
                    if (seen.add(parts[0])) out.add(new ListItem(parts[0], group, parts[1], true));
                } else if (!body.toLowerCase(Locale.ROOT).startsWith("http")) {
                    // Section header comment (ignore long prose sentences > 80 chars)
                    if (body.length() <= 80) group = body;
                }
                continue;
            }
            String[] parts = splitPackageAndNote(line);
            if (parts != null && seen.add(parts[0])) {
                out.add(new ListItem(parts[0], group, parts[1], false));
            }
        }
        return out;
    }

    private static String[] splitPackageAndNote(String s) {
        if (s == null || s.isEmpty()) return null;
        int hash = s.indexOf('#');
        String head = (hash >= 0 ? s.substring(0, hash) : s).trim();
        String note = hash >= 0 ? s.substring(hash + 1).trim() : "";
        // First whitespace token
        int sp = -1;
        for (int i = 0; i < head.length(); i++) {
            if (Character.isWhitespace(head.charAt(i))) { sp = i; break; }
        }
        String pkg = sp > 0 ? head.substring(0, sp) : head;
        if (!isValidPackage(pkg)) return null;
        if (sp > 0) {
            String rest = head.substring(sp).trim();
            if (!rest.isEmpty()) note = note.isEmpty() ? rest : rest + " · " + note;
        }
        return new String[]{pkg, note};
    }
}
