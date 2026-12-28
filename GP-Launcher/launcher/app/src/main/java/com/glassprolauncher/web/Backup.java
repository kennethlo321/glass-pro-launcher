package com.glassprolauncher.web;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * Export / import of everything the user customised, as one .zip: names, icons, dock, hidden apps,
 * order, Shortcuts, background (picture or video), Advanced settings and a few preferences.
 * Importing checks every entry against a fixed list of names and sizes before anything is replaced,
 * so a damaged or hostile file can't write anywhere else or fill the disk. Pure Java (tested on the computer).
 */
public final class Backup {

    public static final String MANIFEST = "glass-backup.properties";
    public static final String PREFS = "prefs.properties";
    public static final int FORMAT = 1;
    static final int MAX_ENTRIES = 600;
    static final long MAX_TOTAL = Limits.IMPORT_MAX;

    static final String[] TEXT_FILES = {"names.txt", "shortcuts.txt", "dock.txt", "hidden.txt", "order.txt", "advanced.properties"};
    static final String[] MEDIA_FILES = {"wallpaper.jpg", "wallpaper.png", "background.mp4", "background_frame.jpg"};
    /** The owner's own screensaver, only in the backup of a TV that has one (versions before 5.5 refuse it). A restore without one leaves it be. */
    public static final String SAVER = "screensaver/own.html.gz";
    static final Pattern ICON = Pattern.compile("icons/[A-Za-z0-9_][A-Za-z0-9._-]{0,199}\\.png");

    /** The largest allowed size for an entry name, or -1 if the name isn't allowed. */
    static long maxSize(String name) {
        if (name.equals(MANIFEST) || name.equals(PREFS)) return 64 * 1024;
        for (String t : TEXT_FILES) if (t.equals(name)) return Limits.MB;
        if (name.equals(SAVER)) return 4 * Limits.MB;
        if (name.equals("background.mp4")) return 160 * Limits.MB;
        for (String m : MEDIA_FILES) if (m.equals(name)) return 30 * Limits.MB;
        if (ICON.matcher(name).matches() && !name.contains("..")) return Limits.ICON_MAX;
        return -1;
    }

    /** Writes the backup. prefs: language and screensaver minutes, from the main process's preferences. */
    public static void export(File filesDir, Properties prefs, String appVersion, OutputStream out) throws IOException {
        try (ZipOutputStream zip = new ZipOutputStream(out)) {
            Properties manifest = new Properties();
            manifest.setProperty("format", String.valueOf(FORMAT));
            manifest.setProperty("app", "Glass Pro Launcher " + appVersion);
            putProperties(zip, MANIFEST, manifest);
            putProperties(zip, PREFS, prefs);
            for (String name : TEXT_FILES) putFile(zip, name, new File(filesDir, name));
            for (String name : MEDIA_FILES) putFile(zip, name, new File(filesDir, name));
            putFile(zip, SAVER, new File(filesDir, SAVER));
            File[] icons = new File(filesDir, "icons").listFiles();
            if (icons != null) {
                for (File icon : icons) {
                    String name = "icons/" + icon.getName();
                    if (maxSize(name) > 0) putFile(zip, name, icon);
                }
            }
        }
    }

    private static void putProperties(ZipOutputStream zip, String name, Properties p) throws IOException {
        zip.putNextEntry(new ZipEntry(name));
        p.store(zip, null);
        zip.closeEntry();
    }

    private static void putFile(ZipOutputStream zip, String name, File f) throws IOException {
        if (!f.isFile()) return;
        zip.putNextEntry(new ZipEntry(name));
        try (InputStream in = new FileInputStream(f)) {
            byte[] buf = new byte[32 * 1024];
            int n;
            while ((n = in.read(buf)) > 0) zip.write(buf, 0, n);
        }
        zip.closeEntry();
    }

    /** What an import found, once everything checked out. */
    public static final class Staged {
        public final File dir;
        public final Properties prefs;
        final List<String> names;

        Staged(File dir, Properties prefs, List<String> names) {
            this.dir = dir;
            this.prefs = prefs;
            this.names = names;
        }
    }

    /**
     * Reads and checks a backup into staging (a fresh folder). Nothing in filesDir changes yet.
     * Throws IOException with a short reason if anything is wrong; staging is then removed.
     */
    public static Staged stage(InputStream in, File staging) throws IOException {
        deleteTree(staging);
        if (!staging.mkdirs()) throw new IOException("can't stage");
        List<String> names = new ArrayList<>();
        Properties prefs = new Properties();
        boolean manifestOk = false;
        long total = 0;
        try (ZipInputStream zip = new ZipInputStream(in)) {
            ZipEntry e;
            while ((e = zip.getNextEntry()) != null) {
                String name = e.getName();
                if (e.isDirectory()) {
                    if (name.equals("icons/")) continue;
                    throw new IOException("unexpected folder");
                }
                long max = maxSize(name);
                if (max < 0) throw new IOException("unexpected file");
                if (names.contains(name)) throw new IOException("duplicate file");
                if (names.size() >= MAX_ENTRIES) throw new IOException("too many files");
                File target = new File(staging, name);
                if (!target.getCanonicalPath().startsWith(staging.getCanonicalPath() + File.separator)) {
                    throw new IOException("bad path");
                }
                File parent = target.getParentFile();
                if (!parent.isDirectory() && !parent.mkdirs()) throw new IOException("can't stage");
                long size = 0;
                try (OutputStream out = new FileOutputStream(target)) {
                    byte[] buf = new byte[32 * 1024];
                    int n;
                    while ((n = zip.read(buf)) > 0) {
                        size += n;
                        total += n;
                        if (size > max) throw new IOException("file too big");
                        if (total > MAX_TOTAL) throw new IOException("backup too big");
                        out.write(buf, 0, n);
                    }
                }
                names.add(name);
                if (name.equals(MANIFEST)) {
                    Properties m = load(target);
                    manifestOk = String.valueOf(FORMAT).equals(m.getProperty("format"));
                } else if (name.equals(PREFS)) {
                    prefs = load(target);
                }
            }
        } catch (IOException | RuntimeException ex) {
            deleteTree(staging);
            throw ex instanceof IOException ? (IOException) ex : new IOException("damaged file");
        }
        if (!manifestOk) {
            deleteTree(staging);
            throw new IOException("not a Glass Pro Launcher backup");
        }
        return new Staged(staging, prefs, names);
    }

    /** One that isn't wanted after all. */
    public static void discard(Staged staged) {
        deleteTree(staged.dir);
    }

    /** What was there before a restore: SAVING while it is moved aside, PREVIOUS once all of it is, DONE when it may go. */
    static final String SAVING = "restore-saving", PREVIOUS = "restore-previous", DONE = "restore-done";

    /** Everything a restore replaces, as names in filesDir. */
    private static List<String> replaced() {
        List<String> names = new ArrayList<>(java.util.Arrays.asList(TEXT_FILES));
        names.addAll(java.util.Arrays.asList(MEDIA_FILES));
        names.add("wallpaper_blur.png");
        names.add("icons");
        return names;
    }

    /**
     * Replaces the user's customisation with the staged one: what the backup doesn't have goes back
     * to its default. Each file is moved in whole (a rename), never written in place, and what was there
     * is only deleted once all of it is in: if anything fails, or the power goes (recover), it comes back.
     */
    public static void apply(Staged staged, File filesDir) throws IOException {
        recover(filesDir);
        File saving = new File(filesDir, SAVING), previous = new File(filesDir, PREVIOUS), done = new File(filesDir, DONE);
        try {
            if (!saving.mkdirs()) throw new IOException("can't restore");
            for (String name : replaced()) {
                File f = new File(filesDir, name);
                if (f.exists()) move(f, new File(saving, name));
            }
            move(saving, previous);
            for (String name : staged.names) {
                if (name.equals(MANIFEST) || name.equals(PREFS)) continue;
                File to = new File(filesDir, name), parent = to.getParentFile();
                if (!parent.isDirectory() && !parent.mkdirs()) throw new IOException("can't restore");
                move(new File(staged.dir, name), to);
            }
            move(previous, done);
        } catch (IOException | RuntimeException e) {
            recover(filesDir);
            deleteTree(staged.dir);
            throw e;
        }
        deleteTree(done);
        deleteTree(staged.dir);
    }

    /** A restore that didn't get to its end: everything as it was before it. Nothing to do otherwise. */
    public static void recover(File filesDir) {
        File saving = new File(filesDir, SAVING), previous = new File(filesDir, PREVIOUS);
        deleteTree(new File(filesDir, DONE));
        if (previous.isDirectory()) { // what is there now came from the backup
            for (String name : replaced()) deleteTree(new File(filesDir, name));
            if (!previous.renameTo(saving)) return;
        }
        if (!saving.isDirectory()) return;
        boolean all = true;
        for (String name : replaced()) {
            File kept = new File(saving, name), to = new File(filesDir, name);
            if (!kept.exists()) continue; // wasn't there, or wasn't moved aside yet
            deleteTree(to);
            all &= kept.renameTo(to);
        }
        if (all) deleteTree(saving);
    }

    /** recover() for a process that isn't the one restoring: only what was left standing, not one under way. */
    public static void recoverLeft(File filesDir) {
        for (String name : new String[] {SAVING, PREVIOUS}) {
            File f = new File(filesDir, name);
            if (f.isDirectory() && Math.abs(System.currentTimeMillis() - f.lastModified()) > 30_000) {
                recover(filesDir);
                return;
            }
        }
    }

    private static void move(File from, File to) throws IOException {
        if (!from.renameTo(to)) throw new IOException("can't move " + from.getName());
    }

    private static Properties load(File f) {
        Properties p = new Properties();
        try (InputStream in = new FileInputStream(f)) {
            p.load(in);
        } catch (IOException | IllegalArgumentException e) {
            p.clear();
        }
        return p;
    }

    static void deleteTree(File f) {
        if (f == null || !f.exists()) return;
        File[] children = f.listFiles();
        if (children != null) for (File c : children) deleteTree(c);
        //noinspection ResultOfMethodCallIgnored
        f.delete();
    }

    private Backup() {}
}
