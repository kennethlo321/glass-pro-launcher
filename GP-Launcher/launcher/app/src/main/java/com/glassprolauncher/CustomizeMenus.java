package com.glassprolauncher;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.os.Build;
import android.text.InputType;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * A tile's own touches, from its Menu (☰): Rename, Change Icon › (a picture from Downloads)
 * and Add to / Remove from Shortcuts. What's chosen is kept by Custom; HomeActivity draws the menus.
 */
final class CustomizeMenus {

    interface Host {
        /** Shows items under the focused tile. back: what Back / Left does; selectRow: -1 = first selectable. */
        void showTileMenu(List<MenuItem> items, Runnable back, int selectRow);
        /** The tile's own menu again, with Change Icon › selected (Back from it). */
        void reopenTileMenu();
        void notice(CharSequence text);
        void reloadApps();
        /** Runs work off the main thread, then done on the main thread. */
        void background(Runnable work, Runnable done);
    }

    static final int PERMISSION_REQUEST = 41;
    /** What reading the pictures in Downloads takes: pictures have their own permission from Android 13. */
    static final String PICTURES = Build.VERSION.SDK_INT >= 33
            ? Manifest.permission.READ_MEDIA_IMAGES : Manifest.permission.READ_EXTERNAL_STORAGE;
    /** Pictures per page of the icon picker. */
    private static final int PAGE_SIZE = 5;
    private static final int NAME_MAX_CHARS = 28;

    private final Activity activity;
    private final Host host;
    /** The app whose icon is being picked, kept while the storage permission is asked for. */
    private AppInfo pickingFor;
    private List<File> pictures = new ArrayList<>();

    CustomizeMenus(Activity activity, Host host) {
        this.activity = activity;
        this.host = host;
    }

    /** Read when needed: this object is made before the activity has its resources. */
    private float density() {
        return activity.getResources().getDisplayMetrics().density;
    }

    /** Adds Rename, Change Icon › and Add to / Remove from Shortcuts to a tile's Menu; returns Change Icon ›'s row. */
    int addItems(AppInfo app, List<MenuItem> items) {
        items.add(new MenuItem(activity.getString(R.string.menu_rename), () -> rename(app)));
        int iconRow = items.size();
        items.add(toMenu(activity.getString(R.string.menu_change_icon), () -> pickIcon(app)));
        // Glass's own tiles can't be opened from there; with the HDMI inputs on its button there is no Shortcuts list to see
        if (!AppLoader.isShortcut(app.packageName)
                && !HdmiInputs.SHORTCUTS.equals(HdmiInputs.place(activity.getFilesDir()))) {
            boolean listed = Custom.isShortcut(activity, app.packageName);
            items.add(new MenuItem(activity.getString(listed ? R.string.menu_remove_settings : R.string.menu_add_settings),
                    () -> setShortcut(app, !listed)));
        }
        return iconRow;
    }

    private static MenuItem toMenu(String label, Runnable action) {
        MenuItem item = new MenuItem(label, action);
        item.opensMenu = true;
        return item;
    }

    // ---------------------------------------------------------------- Shortcuts pill

    private void setShortcut(AppInfo app, boolean on) {
        Custom.setShortcut(activity, app.packageName, on);
        host.notice(activity.getString(on ? R.string.notice_added_settings : R.string.notice_removed_settings, app.label));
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
                .setTitle(activity.getString(R.string.rename_title, app.label))
                .setView(box)
                .setPositiveButton(R.string.rename_save, (d, w) -> saveName(app, input.getText().toString()))
                .setNeutralButton(R.string.rename_original, (d, w) -> saveName(app, null))
                .setNegativeButton(R.string.rename_cancel, null)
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
        host.notice(shown.isEmpty() ? activity.getString(R.string.notice_name_back)
                : activity.getString(R.string.notice_renamed, shown));
    }

    // ---------------------------------------------------------------- Change icon ›

    private void pickIcon(AppInfo app) {
        pickingFor = app;
        if (activity.checkSelfPermission(PICTURES) != PackageManager.PERMISSION_GRANTED) {
            activity.requestPermissions(new String[] {PICTURES}, PERMISSION_REQUEST);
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
            host.notice(activity.getString(R.string.notice_storage_needed));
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
        items.add(MenuItem.caption(activity.getString(R.string.icon_caption, app.label) + (pages > 1
                ? " · " + (page + 1) + "/" + pages : "")));
        items.add(MenuItem.divider());
        items.add(MenuItem.option(activity.getString(R.string.icon_original), !custom, () -> resetIcon(app)));
        items.add(MenuItem.divider());
        if (shown.isEmpty()) {
            items.add(new MenuItem(activity.getString(R.string.icon_none), activity.getString(R.string.icon_none_detail), null));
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
                items.add(toMenu(activity.getString(R.string.page_previous), () -> showPage(page - 1, -1)));
            }
            if (page < pages - 1) {
                nextRow = items.size();
                items.add(toMenu(activity.getString(R.string.page_next), () -> showPage(page + 1, 1)));
            }
        }
        int nav = focusNav > 0 ? nextRow : focusNav < 0 ? prevRow : -1;
        host.showTileMenu(items, host::reopenTileMenu, nav);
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
                host.notice(activity.getString(R.string.notice_icon_failed, shortName(picture.getName())));
                return;
            }
            host.reloadApps();
            host.notice(activity.getString(R.string.notice_new_icon, app.label));
        });
    }

    private void resetIcon(AppInfo app) {
        if (!Custom.hasIcon(activity, app.packageName)) return;
        Custom.clearIcon(activity, app.packageName);
        host.reloadApps();
        host.notice(activity.getString(R.string.notice_icon_back, app.label));
    }
}
