package com.ivantrj.glasslauncher;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.text.InputType;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * A tile's own touches, from its Menu (☰) › More ›: Rename, Change Icon › (a picture from Downloads)
 * and Add to / Remove from Settings. What's chosen is kept by Custom; HomeActivity draws the menus.
 */
final class CustomizeMenus {

    interface Host {
        /** Shows items under the focused tile. back: what Back / Left does; selectRow: -1 = first selectable. */
        void showTileMenu(List<MenuItem> items, Runnable back, int selectRow);
        /** The tile's own menu again, with More › selected (Back from More ›). */
        void reopenTileMenu();
        void notice(CharSequence text);
        void reloadApps();
        /** Runs work off the main thread, then done on the main thread. */
        void background(Runnable work, Runnable done);
    }

    static final int PERMISSION_REQUEST = 41;
    /** Pictures per page of the icon picker (the menu can't scroll). */
    private static final int PAGE_SIZE = 5;
    private static final int NAME_MAX_CHARS = 28;

    private final Activity activity;
    private final Host host;
    /** The app whose icon is being picked, kept while the storage permission is asked for. */
    private AppInfo pickingFor;
    /** The Change Icon › row in More ›, selected again when Back leaves the picker. */
    private int pickerBackRow = -1;
    private List<File> pictures = new ArrayList<>();

    CustomizeMenus(Activity activity, Host host) {
        this.activity = activity;
        this.host = host;
    }

    /** Read when needed: this object is made before the activity has its resources. */
    private float density() {
        return activity.getResources().getDisplayMetrics().density;
    }

    /** A tile's Menu › More ›: Rename, Change Icon ›, Add to / Remove from Settings. */
    void openMore(AppInfo app) {
        openMore(app, -1);
    }

    /** selectRow: -1 = the first row (Back from Change Icon › passes its row, so it comes back selected). */
    private void openMore(AppInfo app, int selectRow) {
        List<MenuItem> items = new ArrayList<>();
        items.add(MenuItem.caption(app.label));
        items.add(MenuItem.divider());
        items.add(new MenuItem("Rename", () -> rename(app)));
        int iconRow = items.size();
        items.add(new MenuItem("Change Icon  ›", () -> pickIcon(app, iconRow)));
        if (!AppLoader.isShortcut(app.packageName)) { // Glass's own tiles can't be opened from Settings
            boolean listed = Custom.isShortcut(activity, app.packageName);
            items.add(new MenuItem(listed ? "Remove from Settings" : "Add to Settings",
                    () -> setShortcut(app, !listed)));
        }
        host.showTileMenu(items, host::reopenTileMenu, selectRow);
    }

    // ---------------------------------------------------------------- Settings menu

    private void setShortcut(AppInfo app, boolean on) {
        Custom.setShortcut(activity, app.packageName, on);
        host.notice(on ? "✓  " + app.label + " added to the Settings menu"
                : "✓  " + app.label + " removed from the Settings menu");
    }

    // ---------------------------------------------------------------- Rename…

    private void rename(AppInfo app) {
        EditText input = new EditText(activity);
        input.setText(app.label);
        input.setSelectAllOnFocus(true);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        input.setImeOptions(EditorInfo.IME_ACTION_DONE);
        FrameLayout box = new FrameLayout(activity);
        int pad = Math.round(20 * density());
        box.setPadding(pad, pad / 2, pad, 0);
        box.addView(input);

        AlertDialog dialog = new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle("Rename " + app.label)
                .setView(box)
                .setPositiveButton("Save", (d, w) -> saveName(app, input.getText().toString()))
                .setNeutralButton("Original name", (d, w) -> saveName(app, null))
                .setNegativeButton("Cancel", null)
                .create();
        input.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId != EditorInfo.IME_ACTION_DONE) return false;
            saveName(app, input.getText().toString());
            dialog.dismiss();
            return true;
        });
        dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        dialog.show();
        input.requestFocus();
    }

    private void saveName(AppInfo app, String name) {
        Custom.setName(activity, app.packageName, name);
        host.reloadApps();
        String shown = name == null ? "" : name.trim();
        host.notice(shown.isEmpty() ? "✓  Original name back" : "✓  Renamed to " + shown);
    }

    // ---------------------------------------------------------------- Change icon ›

    private void pickIcon(AppInfo app, int moreRow) {
        pickingFor = app;
        pickerBackRow = moreRow;
        if (activity.checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            activity.requestPermissions(new String[] {Manifest.permission.READ_EXTERNAL_STORAGE}, PERMISSION_REQUEST);
            return; // onPermissionResult carries on
        }
        loadPictures();
    }

    /** From HomeActivity.onRequestPermissionsResult. */
    void onPermissionResult(boolean granted) {
        if (pickingFor == null) return;
        if (granted) {
            loadPictures();
        } else {
            host.notice("Glass needs storage permission to read pictures in Downloads");
        }
    }

    private void loadPictures() {
        List<File> found = new ArrayList<>();
        host.background(() -> found.addAll(Custom.downloadPictures()), () -> {
            pictures = found;
            showPage(0, 0);
        });
    }

    /** focusNav: +1 / -1 puts the selection on "Next page" / "Previous page" so OK can be pressed repeatedly. */
    private void showPage(int requestedPage, int focusNav) {
        AppInfo app = pickingFor;
        if (app == null) return;
        int pages = Math.max(1, (pictures.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        int page = Math.max(0, Math.min(requestedPage, pages - 1));
        int from = page * PAGE_SIZE, to = Math.min(from + PAGE_SIZE, pictures.size());
        List<File> shown = new ArrayList<>(pictures.subList(from, to));
        int thumbPx = Math.round(36 * density());
        List<Bitmap> thumbs = new ArrayList<>();
        host.background(() -> {
            for (File f : shown) thumbs.add(Custom.thumbnail(f, thumbPx));
        }, () -> showPage(app, page, pages, shown, thumbs, focusNav));
    }

    private void showPage(AppInfo app, int page, int pages, List<File> shown, List<Bitmap> thumbs, int focusNav) {
        boolean custom = Custom.hasIcon(activity, app.packageName);
        List<MenuItem> items = new ArrayList<>();
        items.add(MenuItem.caption("Icon for " + app.label + " · from Downloads" + (pages > 1 ? " · " + (page + 1) + "/" + pages : "")));
        items.add(MenuItem.divider());
        items.add(MenuItem.option("Original icon", !custom, () -> resetIcon(app)));
        items.add(MenuItem.divider());
        if (shown.isEmpty()) {
            items.add(new MenuItem("No pictures in Downloads", "PNG, JPG or WebP; wide ones fill the tile", null));
        }
        for (int i = 0; i < shown.size(); i++) {
            File picture = shown.get(i);
            MenuItem item = new MenuItem(shortName(picture.getName()), () -> setIcon(app, picture));
            Bitmap thumb = thumbs.get(i);
            if (thumb != null) item.icon = new BitmapDrawable(activity.getResources(), thumb);
            items.add(item);
        }
        int prevRow = -1, nextRow = -1;
        if (pages > 1) {
            items.add(MenuItem.divider());
            if (page > 0) {
                prevRow = items.size();
                items.add(new MenuItem("‹  Previous page", () -> showPage(page - 1, -1)));
            }
            if (page < pages - 1) {
                nextRow = items.size();
                items.add(new MenuItem("Next page  ›", () -> showPage(page + 1, 1)));
            }
        }
        int nav = focusNav > 0 ? nextRow : focusNav < 0 ? prevRow : -1;
        host.showTileMenu(items, () -> openMore(app, pickerBackRow), nav);
    }

    private static String shortName(String name) {
        return name.length() <= NAME_MAX_CHARS ? name : name.substring(0, NAME_MAX_CHARS - 1) + "…";
    }

    private void setIcon(AppInfo app, File picture) {
        boolean[] ok = {false};
        host.background(() -> {
            try {
                Custom.setIcon(activity, app.packageName, picture);
                ok[0] = true;
            } catch (Exception ignored) {
            }
        }, () -> {
            if (!ok[0]) {
                host.notice("Couldn't use " + shortName(picture.getName()) + " as an icon");
                return;
            }
            host.reloadApps();
            host.notice("✓  New icon for " + app.label);
        });
    }

    private void resetIcon(AppInfo app) {
        if (!Custom.hasIcon(activity, app.packageName)) return;
        Custom.clearIcon(activity, app.packageName);
        host.reloadApps();
        host.notice("✓  Original icon back for " + app.label);
    }
}
