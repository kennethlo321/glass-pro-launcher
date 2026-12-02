package com.glassprolauncher;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.provider.Settings;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The Settings pill's menus: the main list (Fire TV settings, the user's app shortcuts, Screensaver ›,
 * Hidden Apps ›) and its two submenus. HomeActivity draws the menu and handles its keys; this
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
    }

    private static final int[] SCREENSAVER_MINUTES = {0, 2, 5, 10, 15, 30};
    /** Apps per page of the Hidden Apps menu (the menu itself can't scroll). */
    private static final int HIDDEN_PAGE_SIZE = 5;

    private final Activity activity;
    private final Host host;
    /** Loaded when Hidden Apps opens and kept while paging / restoring, so paging doesn't reload icons. */
    private List<AppInfo> hiddenList = new ArrayList<>();

    SettingsMenus(Activity activity, Host host) {
        this.activity = activity;
        this.host = host;
    }

    void open() {
        open(null);
    }

    /** returnTo: the submenu ("screensaver" / "hidden") being left, so its row comes back selected. */
    private void open(String returnTo) {
        int minutes = HomeButtonService.screensaverMinutes(activity);
        List<MenuItem> items = new ArrayList<>();
        items.add(new MenuItem("System Settings", this::openFireSettings));
        items.add(MenuItem.divider());
        int beforeShortcuts = items.size();
        addShortcuts(items);
        if (items.size() > beforeShortcuts) items.add(MenuItem.divider()); // no shortcuts: one line, not two
        int screensaverRow = items.size();
        items.add(new MenuItem("Screensaver  ›", minutes == 0 ? "Off" : "Koi pond after " + minutes + " min idle",
                this::openScreensaver));
        int hiddenRow = items.size();
        items.add(new MenuItem("Hidden Apps  ›",
                AppLoader.readList(activity, "hidden.txt").isEmpty() ? "None hidden" : "Show the apps you've hidden",
                this::openHiddenApps));
        int select = returnTo == null ? -1 : returnTo.equals("hidden") ? hiddenRow : screensaverRow;
        host.showSettingsMenu(items, null, select);
    }

    /**
     * The apps added with a tile's Menu › Add to Settings menu (Custom.shortcuts), under their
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
     * Fire OS answers ACTION_SETTINGS with a stub that first sends Home and then opens Settings
     * inside the Amazon launcher, so open that Settings screen directly instead.
     */
    private void openFireSettings() {
        Intent fireSettings = new Intent().setClassName(
                "com.amazon.tv.launcher", "com.amazon.tv.launcher.ui.MainSettingsActivity");
        try {
            activity.startActivity(fireSettings.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (ActivityNotFoundException | SecurityException e) {
            host.launch(new Intent(Settings.ACTION_SETTINGS));
        }
    }

    // ---------------------------------------------------------------- Screensaver ›

    /** The idle time (✓ on the current one) and a preview. */
    private void openScreensaver() {
        int current = HomeButtonService.screensaverMinutes(activity);
        List<MenuItem> items = new ArrayList<>();
        items.add(MenuItem.caption("Screensaver"));
        items.add(MenuItem.divider());
        int selected = -1;
        for (int minutes : SCREENSAVER_MINUTES) {
            String label = minutes == 0 ? "Off" : "After " + minutes + " min";
            if (minutes == current) selected = items.size(); // start on the current choice
            items.add(MenuItem.option(label, minutes == current, () -> setScreensaver(minutes)));
        }
        items.add(MenuItem.divider());
        items.add(new MenuItem("▶  Preview now", () -> ScreensaverActivity.start(activity)));
        host.showSettingsMenu(items, () -> open("screensaver"), selected);
    }

    private void setScreensaver(int minutes) {
        HomeButtonService.setScreensaverMinutes(activity, minutes);
        host.notice(minutes == 0 ? "✓  Screensaver off" : "✓  Koi pond after " + minutes + " min idle");
    }

    // ---------------------------------------------------------------- Hidden Apps ›

    /** Every tile hidden via Menu › Hide; selecting one brings it back. */
    private void openHiddenApps() {
        hiddenList = new ArrayList<>(AppLoader.loadHidden(activity));
        showHiddenApps(0, 0);
    }

    /** focusNav: +1 / -1 puts the selection on "Next page" / "Previous page" so OK can be pressed repeatedly. */
    private void showHiddenApps(int requestedPage, int focusNav) {
        int pages = Math.max(1, (hiddenList.size() + HIDDEN_PAGE_SIZE - 1) / HIDDEN_PAGE_SIZE);
        final int page = Math.max(0, Math.min(requestedPage, pages - 1));
        List<MenuItem> items = new ArrayList<>();
        items.add(MenuItem.caption("Hidden Apps · OK shows it again" + (pages > 1 ? " · " + (page + 1) + "/" + pages : "")));
        items.add(MenuItem.divider());
        int prevRow = -1, nextRow = -1;
        if (hiddenList.isEmpty()) {
            // A menu needs at least one selectable row (OK on an empty selection would crash)
            items.add(new MenuItem("Nothing hidden  ·  OK to go back", () -> open("hidden")));
        } else {
            int from = page * HIDDEN_PAGE_SIZE, to = Math.min(from + HIDDEN_PAGE_SIZE, hiddenList.size());
            for (AppInfo hiddenApp : hiddenList.subList(from, to)) {
                items.add(new MenuItem(hiddenApp.label, () -> unhide(hiddenApp, page)));
            }
            if (pages > 1) {
                items.add(MenuItem.divider());
                if (page > 0) {
                    prevRow = items.size();
                    items.add(new MenuItem("‹  Previous page", () -> showHiddenApps(page - 1, -1)));
                }
                if (page < pages - 1) {
                    nextRow = items.size();
                    items.add(new MenuItem("Next page  ›", () -> showHiddenApps(page + 1, 1)));
                }
            }
        }
        int nav = focusNav > 0 ? nextRow : focusNav < 0 ? prevRow : -1;
        host.showSettingsMenu(items, () -> open("hidden"), nav);
    }

    private void unhide(AppInfo app, int page) {
        AppLoader.unhide(activity, app.packageName);
        hiddenList.remove(app);
        host.reloadApps(); // it comes back to the grid (or the dock, if it was there before)
        showHiddenApps(page, 0); // stay in the list so several can be restored; the row is gone = confirmation
    }
}
