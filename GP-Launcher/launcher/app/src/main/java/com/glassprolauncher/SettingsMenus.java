package com.glassprolauncher;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.provider.Settings;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The Settings pill's menus (System Settings, Language ›, Screensaver ›, Hidden Apps ›, ADB Shell ›) and the
 * Shortcuts pill's list. HomeActivity draws the menu and handles its keys; this
 * class only decides what's in it and what each row does.
 */
final class SettingsMenus {

    /** What the menus need from the home screen. */
    interface Host {
        /** Shows items under the Settings pill. back: what Back / Left does (null closes); selectRow: -1 = first selectable. */
        void showSettingsMenu(List<MenuItem> items, Runnable back, int selectRow);
        void notice(CharSequence text);
        void launch(Intent intent);
        /** The grid / dock changed on disk (an app was unhidden): load them again. */
        void reloadApps();
        /** Shows items under the Shortcuts pill. */
        void showShortcutsMenu(List<MenuItem> items);
        /** Glass's own adb, for ADB Shell ›. */
        AdbShell adb();
        /** Asks GitHub for a newer Glass in the background; asked: say what came of it even if nothing new. */
        void checkForUpdate(boolean asked);
        /** Downloads and installs a newer Glass (the TV asks to confirm). */
        void installUpdate(Updater.Release update);
        /** Downloads and installs a newer release of an app followed on GitHub (the TV asks to confirm). */
        void installGitHub(GitHubApps.Sub app);
        /** Update checks were switched on or off: the Settings button's update dot may change. */
        void updateDotChanged();
        /** The open menu ignores OK for this long. */
        void holdOk(long ms);
        /** work off the main thread, then done back on it. */
        void background(Runnable work, Runnable done);
        /** Nothing else has opened meanwhile, and the home screen still shows. */
        boolean canOpenMenu();
    }

    /** Hidden Apps ignores OK this long after opening, so the press that opened it doesn't bring its first app back. */
    private static final long HIDDEN_OK_DELAY_MS = 500;

    private final Activity activity;
    private final Host host;
    /** Loaded when Hidden Apps opens and kept while restoring, so each restore doesn't reload icons. */
    private List<AppInfo> hiddenList = new ArrayList<>();

    SettingsMenus(Activity activity, Host host) {
        this.activity = activity;
        this.host = host;
    }

    /** The main list as last opened, and the update that was on its way then (its rows depend on it). */
    private List<MenuItem> rootItems;
    private String rootBusy;
    /** ADB Shell's light in it. */
    private int rootAdb;
    private String rootExtras;

    void open() {
        open(null);
    }

    /** The main list is on screen and an update has begun or ended since: its update rows are out of date. */
    boolean outOfDate(List<MenuItem> shown) {
        return shown == rootItems && (!java.util.Objects.equals(rootBusy, Installing.busy()) || rootAdb != AdbShell.state(activity)
                || !java.util.Objects.equals(rootExtras, AdbShell.extrasOff(activity)));
    }

    /** returnTo: the submenu ("language" / "screensaver" / "hidden" / "adb" / "updates") being left, so its row comes back selected. */
    private void open(String returnTo) {
        HomeButtonService.fitScreensaver(activity);
        int minutes = HomeButtonService.screensaverMinutes(activity);
        List<MenuItem> items = new ArrayList<>();
        rootItems = items;
        Savers.look(activity, null); // here before the Screensaver menu is open
        rootBusy = Installing.busy();
        String wait = rootBusy == null ? null : activity.getString(R.string.menu_update_waits, rootBusy); // one at a time
        Updater.Release update = Updater.offered(activity);
        if (update != null) { // always first while a newer Glass is waiting
            String label = activity.getString(R.string.menu_update_to, Updater.shown(update.version));
            items.add(wait != null ? MenuItem.dimmed(label, wait)
                    : new MenuItem(label, activity.getString(R.string.menu_update_to_detail), () -> host.installUpdate(update)));
        }
        List<GitHubApps.Sub> apps = GitHubApps.offered(activity);
        for (GitHubApps.Sub app : apps) { // then apps followed on GitHub (phone page › More)
            String label = activity.getString(R.string.gh_update_to, GitHubApps.label(activity, app.pkg),
                    app.version != null ? app.version : app.tag);
            items.add(wait != null ? MenuItem.dimmed(label, wait)
                    : new MenuItem(label, activity.getString(R.string.gh_update_detail, app.repo), () -> host.installGitHub(app)));
        }
        if (update != null || !apps.isEmpty()) items.add(MenuItem.divider()); // one line under all the updates
        items.add(new MenuItem(activity.getString(R.string.menu_system_settings), this::openSystemSettings));
        int adbRow = items.size();
        rootAdb = AdbShell.state(activity);
        rootExtras = AdbShell.extrasOff(activity);
        items.add(new MenuItem(inline(activity.getString(R.string.menu_adb, "●"), '●', dot(activity, rootAdb)),
                rootAdb == AdbShell.READY && rootExtras != null ? rootExtras
                        : activity.getString(rootAdb == AdbShell.MISSING ? (android.os.Build.VERSION.SDK_INT < 30 // no pairing codes before Android 11
                                ? R.string.menu_adb_detail_missing_old : R.string.menu_adb_detail_missing)
                        : rootAdb == AdbShell.STOPPED ? R.string.menu_adb_detail_stopped
                        : HomeButtonService.repairedSinceBoot(activity) ? R.string.menu_adb_detail_repaired : R.string.menu_adb_detail),
                this::openAdb));
        int languageRow = items.size();
        items.add(new MenuItem(activity.getString(R.string.menu_language), Lang.name(activity), this::openLanguage));
        int screensaverRow = items.size();
        items.add(new MenuItem(activity.getString(R.string.menu_screensaver), screensaverSummary(minutes),
                this::openScreensaver));
        int hiddenRow = items.size();
        items.add(new MenuItem(activity.getString(R.string.menu_hidden_apps), activity.getString(
                AppLoader.readList(activity, "hidden.txt").isEmpty() ? R.string.hidden_none : R.string.hidden_some),
                this::openHiddenApps));
        int updatesRow = items.size();
        items.add(new MenuItem(activity.getString(R.string.menu_updates), activity.getString(
                Updater.enabled(activity) ? R.string.updates_daily_detail : R.string.updates_off_detail), this::openUpdates));
        int select = returnTo == null ? -1 : returnTo.equals("hidden") ? hiddenRow
                : returnTo.equals("language") ? languageRow : returnTo.equals("adb") ? adbRow
                : returnTo.equals("updates") ? updatesRow : screensaverRow;
        host.showSettingsMenu(items, null, select);
    }

    /** A green (ok) or red status dot, the same as ADB Shell's. */
    static android.graphics.drawable.Drawable dot(Context context, boolean ok) {
        return dot(context, ok ? AdbShell.READY : AdbShell.MISSING);
    }

    /** ADB Shell's: green, yellow (the Home button service isn't running) or red. Drawn by Glass, so it looks the same on every TV. */
    private static android.graphics.drawable.Drawable dot(Context context, int state) {
        int size = Math.round(12 * context.getResources().getDisplayMetrics().density);
        android.graphics.drawable.GradientDrawable dot = new android.graphics.drawable.GradientDrawable();
        dot.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        dot.setColor(state == AdbShell.READY ? 0xFF34C759 : state == AdbShell.STOPPED ? 0xFFFFCC00 : 0xFFFF453A);
        dot.setSize(size, size);
        return dot;
    }

    /** label with its status dot after it (one row on its own; see MenuItem.endIcon for a column). */
    static CharSequence withDot(Context context, String label, boolean ok) {
        return inline(label + "  ●", '●', dot(context, ok));
    }

    /** Swaps the marker character in label for a picture Glass draws (no emoji font involved). */
    private static CharSequence inline(String label, char marker, android.graphics.drawable.Drawable picture) {
        int at = label.lastIndexOf(marker);
        if (at < 0 || picture == null) return label;
        picture.setBounds(0, 0, picture.getIntrinsicWidth(), picture.getIntrinsicHeight());
        int align = android.os.Build.VERSION.SDK_INT >= 29
                ? android.text.style.DynamicDrawableSpan.ALIGN_CENTER : android.text.style.DynamicDrawableSpan.ALIGN_BASELINE;
        android.text.SpannableString text = new android.text.SpannableString(label);
        text.setSpan(new android.text.style.ImageSpan(picture, align), at, at + 1, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return text;
    }

    /** The Shortcuts pill:the apps added with a tile's Menu › More › Add to Shortcuts, or how to add one. */
    void openShortcuts() {
        List<MenuItem> items = new ArrayList<>();
        int before = items.size(); // no heading: the link button already says what this is
        addShortcuts(items);
        if (items.size() == before) {
            items.add(new MenuItem(activity.getString(R.string.shortcuts_empty), activity.getString(R.string.shortcuts_empty_detail), () -> {}));
        }
        host.showShortcutsMenu(items);
    }

    /**
     * The apps added with a tile's Menu › More › Add to Shortcuts (Custom.shortcuts), under their
     * own or custom name. Uninstalled ones are left out but stay listed, so reinstalling brings them back.
     */
    private void addShortcuts(List<MenuItem> items) {
        PackageManager pm = activity.getPackageManager();
        Map<String, String> names = Custom.names(activity);
        for (String pkg : Custom.shortcuts(activity)) {
            Intent intent = pm.getLeanbackLaunchIntentForPackage(pkg);
            if (intent == null) intent = pm.getLaunchIntentForPackage(pkg);
            if (intent == null) continue;
            String label = names.get(pkg);
            if (label == null) {
                try {
                    label = String.valueOf(pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)));
                } catch (PackageManager.NameNotFoundException e) {
                    continue;
                }
            }
            Intent launch = intent;
            items.add(new MenuItem(label, () -> host.launch(launch)));
        }
    }

    /**
     * A page of the TV's own settings, whatever page was left open there before: Google TV would show that one again
     * instead. Fire OS keeps its settings in the Amazon launcher: left as they are.
     */
    static Intent page(Context c, Intent page) {
        page.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        return c.getPackageManager().hasSystemFeature("amazon.hardware.fire_tv") ? page
                : page.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
    }

    /**
     * Fire OS answers ACTION_SETTINGS with a stub that first sends Home and then opens Settings
     * inside the Amazon launcher, so open that Settings screen directly instead.
     */
    void openSystemSettings() {
        Intent fireSettings = new Intent().setClassName(
                "com.amazon.tv.launcher", "com.amazon.tv.launcher.ui.MainSettingsActivity");
        try {
            activity.startActivity(fireSettings.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (ActivityNotFoundException | SecurityException e) {
            host.launch(new Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
        }
    }

    // ---------------------------------------------------------------- Language ›

    /**
     * Glass Pro Launcher's languages, each in its own name (✓ on the current one), in one list that scrolls,
     * opening on the current one. Picking one redraws the home screen in it.
     */
    private void openLanguage() {
        String current = Lang.get(activity);
        List<MenuItem> items = new ArrayList<>();
        items.add(MenuItem.caption(activity.getString(R.string.language_caption)));
        items.add(MenuItem.divider());
        int selected = -1;
        for (int i = 0; i < Lang.LANGUAGES.length; i++) {
            String[] language = Lang.LANGUAGES[i];
            boolean on = language[0].equals(current);
            if (on) selected = items.size();
            items.add(MenuItem.option(language[1], on, () -> {
                if (on) return;
                Lang.set(activity, language[0]);
                activity.recreate(); // every view, menu and tile name again, in the new language
            }));
        }
        host.showSettingsMenu(items, () -> open("language"), selected);
    }

    // ---------------------------------------------------------------- Updates ›

    /** Check daily or never (✓ on the current one), and a check right now. */
    private void openUpdates() {
        boolean on = Updater.enabled(activity);
        List<MenuItem> items = new ArrayList<>();
        items.add(MenuItem.caption(activity.getString(R.string.menu_updates).replace("›", "").trim()));
        items.add(MenuItem.caption(activity.getString(R.string.updates_caption, Updater.shown(Updater.currentVersion(activity)))));
        int followed = GitHubApps.load(activity).size();
        if (followed > 0) items.add(MenuItem.caption(activity.getResources().getQuantityString(R.plurals.gh_caption, followed, followed)));
        items.add(MenuItem.divider());
        int daily = items.size();
        items.add(MenuItem.option(activity.getString(R.string.updates_daily), on, () -> setUpdateChecks(true)));
        items.add(MenuItem.option(activity.getString(R.string.updates_off), !on, () -> setUpdateChecks(false)));
        items.add(MenuItem.divider());
        items.add(new MenuItem(activity.getString(R.string.updates_check_now), () -> host.checkForUpdate(true)));
        host.showSettingsMenu(items, () -> open("updates"), on ? daily : daily + 1);
    }

    private void setUpdateChecks(boolean on) {
        Updater.setEnabled(activity, on);
        host.updateDotChanged();
        host.notice(activity.getString(on ? R.string.notice_updates_daily : R.string.notice_updates_off));
        if (on) host.checkForUpdate(false);
    }

    // ---------------------------------------------------------------- ADB Shell ›

    /** Glass's own adb: give Glass its permissions again, or run any command. */
    private void openAdb() {
        List<MenuItem> items = new ArrayList<>();
        items.add(MenuItem.caption(activity.getString(R.string.adb_caption)));
        items.add(MenuItem.divider());
        int state = AdbShell.state(activity);
        if (state == AdbShell.STOPPED) {
            items.add(new MenuItem(activity.getString(R.string.adb_restart_service), activity.getString(R.string.adb_restart_service_detail),
                    () -> host.adb().restartService((ok, message) -> { })));
        } else {
            String extras = AdbShell.extrasOff(activity);
            if (state == AdbShell.MISSING || extras != null) {
                items.add(new MenuItem(activity.getString(R.string.adb_setup_again),
                        state == AdbShell.MISSING ? activity.getString(R.string.adb_setup_again_detail) : extras,
                        () -> host.adb().setUp()));
            }
        }
        items.add(new MenuItem(activity.getString(R.string.adb_run_command), () -> host.adb().askForCommand()));
        host.showSettingsMenu(items, () -> open("adb"), -1);
    }

    // ---------------------------------------------------------------- Screensaver ›

    /** The idle time (✓ on the current one) and a preview. */
    private void openScreensaver() {
        openScreensaver(false);
    }

    private void openScreensaver(boolean fromSavers) {
        HomeButtonService.fitScreensaver(activity);
        int own = HomeButtonService.customSeconds(activity);
        long tvSaver = HomeButtonService.tvScreensaverAfter(activity);
        int current = HomeButtonService.screensaverMinutes(activity);
        List<MenuItem> items = new ArrayList<>();
        items.add(MenuItem.caption(activity.getString(R.string.screensaver_caption)));
        items.add(MenuItem.divider());
        int selected = -1;
        for (int minutes : HomeButtonService.screensaverChoices(tvSaver)) {
            String label = minutes == 0 ? activity.getString(R.string.screensaver_off)
                    : activity.getString(R.string.screensaver_after, HomeButtonService.screensaverShown(minutes, tvSaver));
            if (minutes == current) selected = items.size(); // start on the current choice
            items.add(MenuItem.option(label, minutes == current, () -> setScreensaver(minutes)));
        }
        // The owner's own time: set on the phone page, and here to choose from then on
        if (own > 0 && (current == HomeButtonService.CUSTOM || tvSaver <= 0 || own * 1000L <= tvSaver)) {
            boolean on = current == HomeButtonService.CUSTOM;
            if (on) selected = items.size();
            items.add(MenuItem.option(activity.getString(R.string.screensaver_custom), on,
                    () -> setScreensaver(HomeButtonService.CUSTOM)));
        }
        Savers.look(activity, null);
        String saver = Savers.name(activity);
        if (saver != null && Savers.list(activity).size() > 1) {
            items.add(MenuItem.divider());
            if (fromSavers) selected = items.size();
            items.add(new MenuItem(saver + "  ›", this::openSavers));
        }
        items.add(MenuItem.divider());
        items.add(new MenuItem(inline(activity.getString(R.string.screensaver_preview), '▶',
                activity.getDrawable(R.drawable.ic_play)), () -> Savers.preview(activity, this::saverNotice)));
        String note = screensaverNote(activity, tvSaver);
        if (note != null) {
            items.add(MenuItem.divider());
            items.add(MenuItem.paragraph(note));
        }

        host.showSettingsMenu(items, () -> open("screensaver"), selected);
    }

    /** Which screensaver: the TV keeps only the chosen one, which is downloaded now. */
    private void openSavers() {
        Savers.renew(activity);
        List<MenuItem> items = new ArrayList<>();
        int selected = -1;
        for (Savers.Saver s : Savers.list(activity)) {
            String name = s.name(Lang.get(activity));
            boolean on = s.id.equals(Savers.chosen(activity));
            if (on) selected = items.size();
            items.add(MenuItem.option(Savers.label(activity, activity.getFilesDir(), s, Lang.get(activity)), on, () -> {
                if (!on) saverNotice(true);
                Savers.choose(activity, s.id, ok -> {
                    if (!ok) saverNotice(false);
                    else if (!on) host.notice("✓  " + name);
                });
            }));
        }
        host.showSettingsMenu(items, () -> openScreensaver(true), selected);
    }

    /** true: it is being downloaded; false: that failed. */
    private void saverNotice(boolean downloading) {
        host.notice(activity.getString(downloading ? R.string.notice_screensaver_downloading : R.string.notice_update_download_failed));
    }

    /** Why there are no longer times, and how to get them; null when none is left out. Also for the phone page. */
    static String screensaverNote(android.content.Context context, long tvSaver) {
        if (!HomeButtonService.screensaverLimited(tvSaver)) return null;
        return context.getString(R.string.screensaver_tv_first, (int) Math.max(1, Math.round(tvSaver / 60_000.0)));
    }

    private void setScreensaver(int chosen) {
        HomeButtonService.setScreensaver(activity, chosen, 0);
        int minutes = HomeButtonService.screensaverMinutes(activity); // the TV's settings may have changed meanwhile
        host.notice(minutes == 0 ? activity.getString(R.string.notice_screensaver_off)
                : "✓  " + screensaverSummary(minutes));
    }

    /** "Koi Pond · After 10 minutes": the TV's own screensaver's time where that comes first. */
    private String screensaverSummary(int minutes) {
        if (minutes == 0) return activity.getString(R.string.screensaver_off);
        int tvSaver = tvSaverFirstMinutes(minutes);
        String when = tvSaver > 0 ? activity.getString(R.string.screensaver_after, tvSaver)
                : minutes == HomeButtonService.CUSTOM ? activity.getString(R.string.screensaver_custom)
                : activity.getString(R.string.screensaver_after, minutes), saver = Savers.name(activity);
        return saver == null ? when : saver + " · " + when;
    }

    /** The TV's own screensaver's minutes when it starts before the pond would (so the pond goes first); else 0. */
    private int tvSaverFirstMinutes(int minutes) {
        long tvSaver = HomeButtonService.tvSaverFirst(activity,
                HomeButtonService.pondAfter(minutes, HomeButtonService.customSeconds(activity)));
        return tvSaver == 0 ? 0 : (int) Math.max(1, Math.round(tvSaver / 60_000.0));
    }

    // ---------------------------------------------------------------- Hidden Apps ›

    /** Every tile hidden via Menu › Hide, in one list that scrolls; selecting one brings it back. */
    private void openHiddenApps() {
        // Reading each app's name and picture takes a moment with many of them: not on the main thread
        List<AppInfo> loaded = new ArrayList<>();
        host.background(() -> loaded.addAll(AppLoader.loadHidden(activity)), () -> {
            if (!host.canOpenMenu()) return;
            hiddenList = loaded;
            showHiddenApps(-1);
            // The OK that opened the list lands on its first app: a press held a moment too long brought it back
            host.holdOk(HIDDEN_OK_DELAY_MS);
        });
    }

    /** select: the index in hiddenList to select (-1: the first). */
    private void showHiddenApps(int select) {
        List<MenuItem> items = new ArrayList<>();
        items.add(MenuItem.caption(activity.getString(R.string.hidden_caption)));
        items.add(MenuItem.divider());
        int first = items.size();
        if (hiddenList.isEmpty()) {
            // A menu needs at least one selectable row (OK on an empty selection would crash)
            items.add(new MenuItem(activity.getString(R.string.hidden_empty), () -> open("hidden")));
        } else {
            for (int i = 0; i < hiddenList.size(); i++) {
                int index = i;
                AppInfo hiddenApp = hiddenList.get(i);
                items.add(new MenuItem(hiddenApp.label, () -> unhide(hiddenApp, index)));
            }
        }
        int row = select < 0 || hiddenList.isEmpty() ? -1 : first + Math.min(select, hiddenList.size() - 1);
        host.showSettingsMenu(items, () -> open("hidden"), row);
    }

    private void unhide(AppInfo app, int index) {
        AppLoader.unhide(activity, app.packageName);
        hiddenList.remove(app);
        host.reloadApps(); // it comes back to the grid (or the dock, if it was there before)
        showHiddenApps(index); // stay in the list so several can be restored; the row is gone = confirmation
    }
}
