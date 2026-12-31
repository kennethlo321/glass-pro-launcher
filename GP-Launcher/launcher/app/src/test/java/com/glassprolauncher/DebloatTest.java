package com.glassprolauncher;

import static org.junit.Assert.*;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;
import java.net.SocketTimeoutException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Unit tests for Debloat: package validation, protection list, list parsing, two-phase record, and restore. */
public class DebloatTest {

    @Rule public TemporaryFolder tmp = new TemporaryFolder();

    // ---------------------------------------------------------------- package & folder validation

    @Test public void packageNameValidation() {
        assertTrue(Debloat.isValidPackage("com.amazon.advertisingidsettings"));
        assertTrue(Debloat.isValidPackage("com.google.android.tv.ads"));
        assertTrue(Debloat.isValidPackage("org.example_1.app2"));

        assertFalse(Debloat.isValidPackage(null));
        assertFalse(Debloat.isValidPackage(""));
        assertFalse(Debloat.isValidPackage("singleword"));
        assertFalse(Debloat.isValidPackage("1com.bad.pkg"));
        assertFalse(Debloat.isValidPackage("-com.bad.pkg"));
        assertFalse(Debloat.isValidPackage("com.bad..pkg"));
        assertFalse(Debloat.isValidPackage("com.bad.pkg."));
        assertFalse(Debloat.isValidPackage("com.bad.pkg;rm -rf /"));
        assertFalse(Debloat.isValidPackage("com.bad.pkg && id"));
        assertFalse(Debloat.isValidPackage("com.bad.pkg|cat"));
        assertFalse(Debloat.isValidPackage("com.bad.pkg$(id)"));
        assertFalse(Debloat.isValidPackage("com.bad.pkg\nid"));
        assertFalse(Debloat.isValidPackage("com.bad.pkg-hyphen"));
        StringBuilder tooLong = new StringBuilder("com.a");
        while (tooLong.length() <= Debloat.MAX_PACKAGE_LEN) tooLong.append(".segment");
        assertFalse(Debloat.isValidPackage(tooLong.toString()));
    }

    @Test public void folderValidationBlocksTraversal() {
        assertTrue(Debloat.isValidFolder("amazon-fire-tv-stick-4k-2023"));
        assertTrue(Debloat.isValidFolder("sony_bravia.2024"));
        assertFalse(Debloat.isValidFolder(null));
        assertFalse(Debloat.isValidFolder(""));
        assertFalse(Debloat.isValidFolder("."));
        assertFalse(Debloat.isValidFolder(".."));
        assertFalse(Debloat.isValidFolder("../docs"));
        assertFalse(Debloat.isValidFolder("a/b"));
        assertFalse(Debloat.isValidFolder("bad name"));
    }

    // ---------------------------------------------------------------- permanent protected list

    @Test public void protectedListBlocksCoreAndDynamicPackages() {
        Set<String> dyn = new HashSet<>(Arrays.asList("com.oem.launcher", "com.oem.ime", "com.oem.tvinput"));
        assertTrue(Debloat.isProtected("com.glassprolauncher", dyn));
        assertTrue(Debloat.isProtected("android", dyn));
        assertTrue(Debloat.isProtected("com.android.systemui", dyn));
        assertTrue(Debloat.isProtected("com.android.settings", dyn));
        assertTrue(Debloat.isProtected("com.google.android.gms", dyn));
        assertTrue(Debloat.isProtected("com.google.android.webview", dyn));
        assertTrue(Debloat.isProtected("com.android.packageinstaller", dyn));
        assertTrue(Debloat.isProtected("com.amazon.tv.launcher", dyn));
        assertTrue(Debloat.isProtected("com.google.android.tvlauncher", dyn));
        assertTrue(Debloat.isProtected("com.oem.launcher", dyn));
        assertTrue(Debloat.isProtected("com.oem.ime", dyn));
        assertTrue(Debloat.isProtected("com.oem.tvinput", dyn));

        assertFalse(Debloat.isProtected("com.vendor.bloatware", dyn));
    }

    // ---------------------------------------------------------------- list parsing & exact model matching

    @Test public void parseIndexAndExactModelMatch() {
        String readme = "# Examples\n"
                + "| Folder | TV | OS | Notes |\n"
                + "| --- | --- | --- | --- |\n"
                + "| `amazon-fire-tv-stick-4k-2023/` | Amazon Fire TV Stick 4K, 2nd gen 2023 (AFTKM, karat), Brazil | Fire OS 8.1.8.5 / Android 11 | Tested |\n"
                + "| `tcl-43s450f-ca/` | TCL 43S450F-CA (AFTDEC012E, ginza), Canada | Fire OS 8.1.8.5 / Android 11 | TCL S4 |\n"
                + "| `tcl-58s571f-fire-tv/` | TCL 58S571F (AFTDEC012E, ginza), US | Fire OS 8 / Android 11 | TCL S5 |\n"
                + "| `../evil/` | Bad | Bad | Traversal |\n"
                + "- [Xiaomi F Pro](../docs/devices/xiaomi-l55mb-fpeu.md) (`AFTBR92D74`): single-session note\n";

        List<Debloat.IndexEntry> entries = Debloat.parseIndex(readme);
        assertEquals(3, entries.size());
        assertEquals("amazon-fire-tv-stick-4k-2023", entries.get(0).folder);

        // Exact unique match
        Debloat.IndexEntry hit = Debloat.findExactModelMatch(entries, "AFTKM");
        assertNotNull(hit);
        assertEquals("amazon-fire-tv-stick-4k-2023", hit.folder);

        // Partial match must NOT auto-match
        assertNull(Debloat.findExactModelMatch(entries, "AFTK"));
        assertNull(Debloat.findExactModelMatch(entries, "Fire TV"));

        // Ambiguous exact token shared by two entries must NOT auto-match
        assertNull(Debloat.findExactModelMatch(entries, "AFTDEC012E"));
    }

    @Test public void parseDebloatFileGroupsAndOptional() {
        String txt = "# Telemetry & Ads\n"
                + "com.vendor.ads # sponsored row\n"
                + "com.vendor.metrics\n"
                + "# Optional preloads\n"
                + "# com.vendor.music # owner choice\n"
                + "not-a-valid-package\n"
                + "com.vendor.ads # duplicate ignored\n";

        List<Debloat.ListItem> items = Debloat.parseDebloatList(txt);
        assertEquals(3, items.size());

        assertEquals("com.vendor.ads", items.get(0).pkg);
        assertEquals("Telemetry & Ads", items.get(0).group);
        assertEquals("sponsored row", items.get(0).note);
        assertFalse(items.get(0).optional);

        assertEquals("com.vendor.metrics", items.get(1).pkg);
        assertFalse(items.get(1).optional);

        assertEquals("com.vendor.music", items.get(2).pkg);
        assertEquals("Optional preloads", items.get(2).group);
        assertTrue(items.get(2).optional);
    }

    @Test public void parseUntruncatedPackageList() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 600; i++) {
            sb.append("package:com.example.app").append(i).append("\n");
        }
        assertTrue("larger than ADB_OUTPUT_MAX", sb.length() > 14000);
        Set<String> pkgs = Debloat.parsePackageList(sb.toString());
        assertEquals(600, pkgs.size());
        assertTrue(pkgs.contains("com.example.app0"));
        assertTrue(pkgs.contains("com.example.app599"));
    }

    // ---------------------------------------------------------------- two-phase record, batch execution, restore & failures

    private static final class FakeTv implements Debloat.Shell {
        final Set<String> enabled = new LinkedHashSet<>();
        final Set<String> disabled = new LinkedHashSet<>();
        final Set<String> systemProtected = new HashSet<>();
        final Set<String> timeoutPkgs = new HashSet<>();
        final Set<String> disconnectPkgs = new HashSet<>();
        final Map<String, Integer> user0Enabled = new HashMap<>();
        final List<String> commands = new ArrayList<>();
        boolean connected = true;

        @Override public String exec(String cmd) throws Exception {
            if (!connected) throw new IOException("connection closed");
            commands.add(cmd);
            if ("pm list packages -e".equals(cmd)) return format(enabled);
            if ("pm list packages -d".equals(cmd)) return format(disabled);
            if (cmd.startsWith("dumpsys package ")) {
                String pkg = cmd.substring("dumpsys package ".length());
                if (timeoutPkgs.contains(pkg)) throw new SocketTimeoutException("timed out");
                if (disconnectPkgs.contains(pkg)) { connected = false; throw new IOException("broken pipe"); }
                Integer st = user0Enabled.get(pkg);
                if (st == null) return "Packages:\n  Package [" + pkg + "]\n    User 0: installed=true\n";
                return "Packages:\n  Package [" + pkg + "]\n    User 0: ceDataInode=123 installed=true hidden=false enabled=" + st + " stopped=true\n";
            }
            if (cmd.startsWith("pm disable-user --user 0 ")) {
                String pkg = cmd.substring("pm disable-user --user 0 ".length());
                if (timeoutPkgs.contains(pkg)) throw new SocketTimeoutException("timed out");
                if (disconnectPkgs.contains(pkg)) { connected = false; throw new IOException("broken pipe"); }
                if (systemProtected.contains(pkg)) return "SecurityException: Cannot disable protected package";
                if (enabled.remove(pkg)) {
                    disabled.add(pkg);
                    user0Enabled.put(pkg, 3);
                    return "Package " + pkg + " new state: disabled-user";
                }
                return "Failure";
            }
            if (cmd.startsWith("pm enable --user 0 ")) {
                String pkg = cmd.substring("pm enable --user 0 ".length());
                if (timeoutPkgs.contains(pkg)) throw new SocketTimeoutException("timed out");
                if (disconnectPkgs.contains(pkg)) { connected = false; throw new IOException("broken pipe"); }
                if (disabled.remove(pkg)) {
                    enabled.add(pkg);
                    user0Enabled.put(pkg, 1);
                    return "Package " + pkg + " new state: enabled";
                }
                return "Failure";
            }
            throw new IOException("unexpected cmd: " + cmd);
        }

        private static String format(Set<String> set) {
            StringBuilder sb = new StringBuilder();
            for (String p : set) sb.append("package:").append(p).append('\n');
            return sb.toString();
        }
    }

    private static final class MemoryPersistence implements Debloat.Persistence {
        Debloat.State state = new Debloat.State();
        final List<Set<String>> pendingDisableSnapshots = new ArrayList<>();

        @Override public Debloat.State load() { return state; }
        @Override public void save(Debloat.State s) {
            this.state = s;
            pendingDisableSnapshots.add(new LinkedHashSet<>(s.pendingDisable));
        }
    }

    @Test public void disableRecordsTwoPhaseAndSeparatesFailureReasons() {
        FakeTv tv = new FakeTv();
        tv.enabled.addAll(Arrays.asList("com.bloat.ok", "com.bloat.syslock", "com.bloat.timeout", "com.oem.launcher"));
        tv.disabled.add("com.user.already_off");
        tv.systemProtected.add("com.bloat.syslock");
        tv.timeoutPkgs.add("com.bloat.timeout");

        MemoryPersistence store = new MemoryPersistence();
        Set<String> prot = Collections.singleton("com.oem.launcher");

        Debloat.BatchResult res = Debloat.runBatch(
                Debloat.ACTION_DISABLE,
                Arrays.asList("com.bloat.ok", "com.bloat.syslock", "com.bloat.timeout",
                        "com.bloat.missing", "com.user.already_off", "com.oem.launcher"),
                prot, tv, store);

        assertNull(res.error);
        // Never chained with ';'
        for (String c : tv.commands) assertFalse("must not chain commands: " + c, c.contains(";"));
        // pm list packages -e and -d run BEFORE and AFTER
        assertEquals("pm list packages -e", tv.commands.get(0));
        assertEquals("pm list packages -d", tv.commands.get(1));
        assertEquals("pm list packages -e", tv.commands.get(tv.commands.size() - 2));
        assertEquals("pm list packages -d", tv.commands.get(tv.commands.size() - 1));

        // Verify two-phase save saw pendingDisable before commit
        assertTrue(store.pendingDisableSnapshots.stream().anyMatch(s -> s.contains("com.bloat.ok")));

        // Verify each item's status
        assertEquals(6, res.items.size());
        assertEquals(Debloat.STATUS_OK, res.items.get(0).status);
        assertEquals(Debloat.STATUS_SYSTEM_PROTECTED, res.items.get(1).status);
        assertEquals(Debloat.STATUS_TIMEOUT, res.items.get(2).status);
        assertEquals(Debloat.STATUS_NOT_FOUND, res.items.get(3).status);
        assertEquals(Debloat.STATUS_ALREADY_DISABLED, res.items.get(4).status);
        assertEquals(Debloat.STATUS_PROTECTED, res.items.get(5).status);

        // Only com.bloat.ok is recorded as disabled by this app (NOT com.user.already_off!)
        assertEquals(Collections.singleton("com.bloat.ok"), store.state.disabled);
        assertTrue(store.state.pendingDisable.isEmpty());
    }

    @Test public void restoreOnlyTouchesManagedPackagesAndReapplyHandlesOta() {
        FakeTv tv = new FakeTv();
        tv.disabled.addAll(Arrays.asList("com.bloat.one", "com.user.own_disabled"));
        tv.enabled.add("com.bloat.ota_back"); // was disabled by us, re-enabled by OTA

        MemoryPersistence store = new MemoryPersistence();
        store.state.disabled.addAll(Arrays.asList("com.bloat.one", "com.bloat.ota_back"));

        // 1. Reapply after update: should only re-disable com.bloat.ota_back
        Debloat.BatchResult reapply = Debloat.runBatch(Debloat.ACTION_REAPPLY, null, Collections.emptySet(), tv, store);
        assertEquals(1, reapply.items.size());
        assertEquals("com.bloat.ota_back", reapply.items.get(0).pkg);
        assertEquals(Debloat.STATUS_OK, reapply.items.get(0).status);
        assertTrue(tv.disabled.contains("com.bloat.ota_back"));

        // 2. Trying to restore a user-disabled package explicitly -> not_managed
        Debloat.BatchResult skip = Debloat.runBatch(
                Debloat.ACTION_ENABLE, Collections.singletonList("com.user.own_disabled"),
                Collections.emptySet(), tv, store);
        assertEquals(Debloat.STATUS_NOT_MANAGED, skip.items.get(0).status);
        assertTrue(tv.disabled.contains("com.user.own_disabled"));

        // 3. Restore all -> restores com.bloat.one and com.bloat.ota_back, leaves com.user.own_disabled disabled!
        Debloat.BatchResult restoreAll = Debloat.runBatch(
                Debloat.ACTION_ENABLE, Collections.emptyList(), Collections.emptySet(), tv, store);
        assertEquals(2, restoreAll.items.size());
        assertEquals(Debloat.STATUS_OK, restoreAll.items.get(0).status);
        assertEquals(Debloat.STATUS_OK, restoreAll.items.get(1).status);
        assertTrue(store.state.disabled.isEmpty());
        assertTrue(tv.enabled.contains("com.bloat.one"));
        assertTrue(tv.enabled.contains("com.bloat.ota_back"));
        assertTrue(tv.disabled.contains("com.user.own_disabled"));
    }

    @Test public void disconnectLeavesPendingAndNextSyncReconciles() {
        FakeTv tv = new FakeTv();
        tv.enabled.addAll(Arrays.asList("com.bloat.a", "com.bloat.b"));
        tv.disconnectPkgs.add("com.bloat.a");

        MemoryPersistence store = new MemoryPersistence();
        Debloat.BatchResult res = Debloat.runBatch(
                Debloat.ACTION_DISABLE, Arrays.asList("com.bloat.a", "com.bloat.b"),
                Collections.emptySet(), tv, store);

        assertEquals(Debloat.STATUS_DISCONNECTED, res.items.get(0).status);
        assertEquals(Debloat.STATUS_DISCONNECTED, res.items.get(1).status);
        // com.bloat.a stayed in pendingDisable because post-check couldn't run
        assertTrue(store.state.pendingDisable.contains("com.bloat.a"));

        // Simulate TV actually disabled com.bloat.a before disconnect, and reconnect for sync
        tv.connected = true;
        tv.disconnectPkgs.clear();
        tv.enabled.remove("com.bloat.a");
        tv.disabled.add("com.bloat.a");

        Debloat.BatchResult sync = Debloat.runBatch(Debloat.ACTION_SYNC, null, Collections.emptySet(), tv, store);
        assertNull(sync.error);
        assertTrue(store.state.pendingDisable.isEmpty());
        assertTrue(store.state.disabled.contains("com.bloat.a"));
    }

    @Test public void backupRoundTripPreservesManagedRecord() throws Exception {
        File dir = tmp.newFolder("files");
        Debloat.State s = new Debloat.State();
        s.device = "AFTKM";
        s.disabled.add("com.bloat.one");
        s.disabled.add("com.bloat.two");
        Debloat.save(dir, s);

        String packed = Debloat.forBackup(dir);
        assertNotNull(packed);

        File dir2 = tmp.newFolder("files2");
        assertTrue(Debloat.fromBackup(dir2, packed));
        Debloat.State restored = Debloat.load(dir2);
        assertEquals("AFTKM", restored.device);
        assertEquals(new LinkedHashSet<>(Arrays.asList("com.bloat.one", "com.bloat.two")), restored.disabled);
    }

    @Test public void parseUser0EnabledState() {
        String userDisabled = "Packages:\n  Package [com.other.app] (abc):\n"
                + "    User 0: ceDataInode=42 installed=true hidden=false stopped=true enabled=3 instant=false\n"
                + "    User 10: installed=true enabled=0\n";
        assertEquals(3, Debloat.parseUser0Enabled(userDisabled));
        assertTrue(Debloat.isUserDisabled(userDisabled));

        String factoryDisabled = "Packages:\n  Package [com.oem.factory] (abc):\n"
                + "    User 0: installed=true enabled=2 stopped=true\n"
                + "    User 10: installed=true enabled=3\n";
        assertEquals(2, Debloat.parseUser0Enabled(factoryDisabled));
        assertFalse(Debloat.isUserDisabled(factoryDisabled));

        // Hidden system packages section must be ignored
        String hiddenOnly = "Packages:\n  Package [com.oem.sys] (abc):\n"
                + "    User 0: installed=true enabled=2\n"
                + "Hidden system packages:\n  Package [com.oem.sys] (def):\n"
                + "    User 0: installed=true enabled=3\n";
        assertEquals(2, Debloat.parseUser0Enabled(hiddenOnly));
        assertFalse(Debloat.isUserDisabled(hiddenOnly));

        assertEquals(-1, Debloat.parseUser0Enabled(""));
        assertEquals(-1, Debloat.parseUser0Enabled(null));
        assertFalse(Debloat.isUserDisabled("User 0: installed=true"));
    }

    @Test public void inspectOtherExcludesFactoryDisabledAndManagedRecords() {
        FakeTv tv = new FakeTv();
        tv.disabled.addAll(Arrays.asList(
                "com.other.adb_a", "com.other.adb_b", "com.oem.factory_2",
                "com.oem.factory_4", "com.oem.missing_flag",
                "com.mine.disabled", "com.mine.pending_dis", "com.mine.pending_en"));
        tv.user0Enabled.put("com.other.adb_a", 3);
        tv.user0Enabled.put("com.other.adb_b", 3);
        tv.user0Enabled.put("com.oem.factory_2", 2);
        tv.user0Enabled.put("com.oem.factory_4", 4);
        tv.user0Enabled.put("com.mine.disabled", 3);
        tv.user0Enabled.put("com.mine.pending_dis", 3);
        tv.user0Enabled.put("com.mine.pending_en", 3);

        Debloat.State state = new Debloat.State();
        state.disabled.add("com.mine.disabled");
        state.pendingDisable.add("com.mine.pending_dis");
        state.pendingEnable.add("com.mine.pending_en");
        List<String> candidates = Debloat.otherDisabledCandidates(tv.disabled, state);
        assertFalse(candidates.contains("com.mine.disabled"));
        assertFalse(candidates.contains("com.mine.pending_dis"));
        assertFalse(candidates.contains("com.mine.pending_en"));

        MemoryPersistence store = new MemoryPersistence();
        store.state.disabled.add("com.mine.disabled");
        store.state.pendingDisable.add("com.mine.pending_dis");
        store.state.pendingEnable.add("com.mine.pending_en");

        Debloat.BatchResult res = Debloat.runBatch(Debloat.ACTION_INSPECT_OTHER, null, Collections.emptySet(), tv, store);
        assertNull(res.error);
        assertTrue(res.otherInspected);
        assertEquals(Arrays.asList("com.other.adb_a", "com.other.adb_b"), res.otherDisabled);
        assertFalse(res.otherDisabled.contains("com.oem.factory_2"));
        assertFalse(res.otherDisabled.contains("com.oem.factory_4"));
        assertFalse(res.otherDisabled.contains("com.oem.missing_flag"));
        assertFalse(res.otherDisabled.contains("com.mine.disabled"));
    }

    @Test public void restoreAllAndReapplyNeverIncludeOtherDisabled() {
        FakeTv tv = new FakeTv();
        tv.disabled.addAll(Arrays.asList("com.mine.one", "com.other.adb"));
        tv.user0Enabled.put("com.mine.one", 3);
        tv.user0Enabled.put("com.other.adb", 3);

        MemoryPersistence store = new MemoryPersistence();
        store.state.disabled.add("com.mine.one");

        // Restore all must only touch com.mine.one
        Debloat.BatchResult restoreAll = Debloat.runBatch(Debloat.ACTION_ENABLE, Collections.emptyList(), Collections.emptySet(), tv, store);
        assertNull(restoreAll.error);
        assertEquals(1, restoreAll.items.size());
        assertEquals("com.mine.one", restoreAll.items.get(0).pkg);
        assertTrue(tv.enabled.contains("com.mine.one"));
        assertTrue(tv.disabled.contains("com.other.adb"));

        // Reapply must never include com.other.adb even if it gets re-enabled
        tv.disabled.remove("com.other.adb");
        tv.enabled.add("com.other.adb");
        Debloat.BatchResult reapply = Debloat.runBatch(Debloat.ACTION_REAPPLY, null, Collections.emptySet(), tv, store);
        assertNull(reapply.error);
        assertTrue(reapply.items.isEmpty());
        assertTrue(tv.enabled.contains("com.other.adb"));
    }

    @Test public void enableOtherAllowsOnlyOneAndRejectsForgedOrFactory() {
        FakeTv tv = new FakeTv();
        tv.disabled.addAll(Arrays.asList("com.other.one", "com.other.two", "com.oem.factory"));
        tv.user0Enabled.put("com.other.one", 3);
        tv.user0Enabled.put("com.other.two", 3);
        tv.user0Enabled.put("com.oem.factory", 2);

        MemoryPersistence store = new MemoryPersistence();

        // 0 packages -> rejected
        Debloat.BatchResult none = Debloat.runBatch(Debloat.ACTION_ENABLE_OTHER, Collections.emptyList(), Collections.emptySet(), tv, store);
        assertEquals(Debloat.STATUS_ONLY_ONE, none.error);

        // 2 packages -> rejected, neither enabled
        Debloat.BatchResult two = Debloat.runBatch(Debloat.ACTION_ENABLE_OTHER, Arrays.asList("com.other.one", "com.other.two"), Collections.emptySet(), tv, store);
        assertEquals(Debloat.STATUS_ONLY_ONE, two.error);
        assertTrue(tv.disabled.contains("com.other.one"));
        assertTrue(tv.disabled.contains("com.other.two"));

        // Forged/invalid package name -> rejected
        Debloat.BatchResult forged = Debloat.runBatch(Debloat.ACTION_ENABLE_OTHER, Collections.singletonList("com.evil;rm -rf /"), Collections.emptySet(), tv, store);
        assertEquals(1, forged.items.size());
        assertEquals(Debloat.STATUS_INVALID, forged.items.get(0).status);

        // Factory-disabled (enabled=2) -> TV re-checks dumpsys and refuses
        Debloat.BatchResult factory = Debloat.runBatch(Debloat.ACTION_ENABLE_OTHER, Collections.singletonList("com.oem.factory"), Collections.emptySet(), tv, store);
        assertEquals(1, factory.items.size());
        assertEquals(Debloat.STATUS_NOT_USER_DISABLED, factory.items.get(0).status);
        assertTrue(tv.disabled.contains("com.oem.factory"));
        assertFalse(tv.commands.contains("pm enable --user 0 com.oem.factory"));
    }

    @Test public void enableOtherRestoresVerifiedWithoutTouchingRecordOrBackup() throws Exception {
        File dir = tmp.newFolder("debloat_other");
        Debloat.State initial = new Debloat.State();
        initial.device = "AFTKM";
        initial.disabled.add("com.mine.kept");
        Debloat.save(dir, initial);
        String backupBefore = Debloat.forBackup(dir);

        FakeTv tv = new FakeTv();
        tv.disabled.addAll(Arrays.asList("com.mine.kept", "com.other.adb"));
        tv.user0Enabled.put("com.mine.kept", 3);
        tv.user0Enabled.put("com.other.adb", 3);

        Debloat.Persistence persistence = Debloat.filePersistence(dir, "AFTKM");
        Debloat.BatchResult res = Debloat.runBatch(Debloat.ACTION_ENABLE_OTHER,
                Collections.singletonList("com.other.adb"), Collections.emptySet(), tv, persistence);

        assertNull(res.error);
        assertEquals(1, res.items.size());
        assertEquals(Debloat.STATUS_OK, res.items.get(0).status);
        assertTrue(tv.enabled.contains("com.other.adb"));
        assertFalse(tv.disabled.contains("com.other.adb"));
        // Verified dumpsys was run before pm enable, and pm list -e after
        int dumpIdx = tv.commands.indexOf("dumpsys package com.other.adb");
        int enableIdx = tv.commands.indexOf("pm enable --user 0 com.other.adb");
        int postListIdx = tv.commands.lastIndexOf("pm list packages -e");
        assertTrue(dumpIdx >= 0 && enableIdx > dumpIdx && postListIdx > enableIdx);

        // Persistent record and backup JSON are completely unchanged
        assertEquals(backupBefore, Debloat.forBackup(dir));
        assertEquals(Collections.singleton("com.mine.kept"), Debloat.load(dir).disabled);
        assertTrue(Debloat.load(dir).pendingDisable.isEmpty());
        assertTrue(Debloat.load(dir).pendingEnable.isEmpty());
    }

    @Test public void staticProtectedIncludesCommunityNeverDisablePackages() {
        List<String> expected = Arrays.asList(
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
        );
        for (String pkg : expected) {
            assertTrue("valid package name: " + pkg, Debloat.isValidPackage(pkg));
            assertTrue("in STATIC_PROTECTED: " + pkg, Debloat.STATIC_PROTECTED.contains(pkg));
            assertTrue("isProtected: " + pkg, Debloat.isProtected(pkg, Collections.emptySet()));
        }

        FakeTv tv = new FakeTv();
        tv.enabled.addAll(Arrays.asList("com.tcl.tv", "com.tcl.sourcemananger", "com.mediatek.tvinput"));
        MemoryPersistence store = new MemoryPersistence();
        Debloat.BatchResult res = Debloat.runBatch(
                Debloat.ACTION_DISABLE,
                Arrays.asList("com.tcl.tv", "com.tcl.sourcemananger", "com.mediatek.tvinput"),
                Collections.emptySet(), tv, store);
        assertNull(res.error);
        assertEquals(3, res.items.size());
        for (Debloat.ItemResult item : res.items) {
            assertEquals(Debloat.STATUS_PROTECTED, item.status);
        }
        assertTrue(store.state.disabled.isEmpty());
        for (String cmd : tv.commands) {
            assertFalse("must never disable protected pkg: " + cmd, cmd.startsWith("pm disable-user"));
        }
    }

    @Test public void previouslyDisabledProtectedPackagesRemainListedAndRestorable() {
        FakeTv tv = new FakeTv();
        tv.disabled.addAll(Arrays.asList("com.tcl.tv", "com.tcl.tcl_bt_rcu_service", "com.mediatek.tvinput"));
        tv.user0Enabled.put("com.tcl.tv", 3);
        tv.user0Enabled.put("com.tcl.tcl_bt_rcu_service", 3);
        tv.user0Enabled.put("com.mediatek.tvinput", 3);

        MemoryPersistence store = new MemoryPersistence();
        store.state.disabled.addAll(Arrays.asList("com.tcl.tv", "com.tcl.tcl_bt_rcu_service"));

        // Sync still exposes managed protected packages in state.disabled and tvDisabled
        Debloat.BatchResult sync = Debloat.runBatch(Debloat.ACTION_SYNC, null, Collections.emptySet(), tv, store);
        assertNull(sync.error);
        assertTrue(sync.state.disabled.contains("com.tcl.tv"));
        assertTrue(sync.state.disabled.contains("com.tcl.tcl_bt_rcu_service"));
        assertTrue(sync.tvDisabled.contains("com.tcl.tv"));
        assertTrue(sync.tvDisabled.contains("com.tcl.tcl_bt_rcu_service"));

        // Single restore of a newly protected package succeeds
        Debloat.BatchResult one = Debloat.runBatch(
                Debloat.ACTION_ENABLE, Collections.singletonList("com.tcl.tv"),
                Collections.emptySet(), tv, store);
        assertNull(one.error);
        assertEquals(1, one.items.size());
        assertEquals(Debloat.STATUS_OK, one.items.get(0).status);
        assertTrue(tv.enabled.contains("com.tcl.tv"));
        assertFalse(store.state.disabled.contains("com.tcl.tv"));

        // Restore all restores remaining newly protected managed package
        Debloat.BatchResult all = Debloat.runBatch(
                Debloat.ACTION_ENABLE, Collections.emptyList(),
                Collections.emptySet(), tv, store);
        assertNull(all.error);
        assertEquals(1, all.items.size());
        assertEquals("com.tcl.tcl_bt_rcu_service", all.items.get(0).pkg);
        assertEquals(Debloat.STATUS_OK, all.items.get(0).status);
        assertTrue(tv.enabled.contains("com.tcl.tcl_bt_rcu_service"));
        assertTrue(store.state.disabled.isEmpty());

        // Externally disabled protected package is still inspectable and restorable via enable_other
        Debloat.BatchResult inspected = Debloat.runBatch(
                Debloat.ACTION_INSPECT_OTHER, null, Collections.emptySet(), tv, store);
        assertNull(inspected.error);
        assertEquals(Collections.singletonList("com.mediatek.tvinput"), inspected.otherDisabled);

        Debloat.BatchResult other = Debloat.runBatch(
                Debloat.ACTION_ENABLE_OTHER, Collections.singletonList("com.mediatek.tvinput"),
                Collections.emptySet(), tv, store);
        assertNull(other.error);
        assertEquals(1, other.items.size());
        assertEquals(Debloat.STATUS_OK, other.items.get(0).status);
        assertTrue(tv.enabled.contains("com.mediatek.tvinput"));
    }

    @Test public void oldBackupCannotReDisableProtectedPackages() throws Exception {
        File dir = tmp.newFolder("old_backup");
        String oldBackupJson = "{\"device\":\"50P8M\","
                + "\"disabled\":[\"com.tcl.tv\",\"com.bloat.ok\"],"
                + "\"pendingDisable\":[\"com.tcl.tcl_bt_rcu_service\"],"
                + "\"pendingEnable\":[]}";
        assertTrue(Debloat.fromBackup(dir, oldBackupJson));

        FakeTv tv = new FakeTv();
        tv.enabled.addAll(Arrays.asList("com.tcl.tv", "com.tcl.tcl_bt_rcu_service", "com.bloat.ok"));

        Debloat.Persistence persistence = Debloat.filePersistence(dir, "50P8M");

        // Sync reconciles pendingDisable without disabling com.tcl.tcl_bt_rcu_service
        Debloat.BatchResult sync = Debloat.runBatch(Debloat.ACTION_SYNC, null, Collections.emptySet(), tv, persistence);
        assertNull(sync.error);
        assertTrue(sync.state.pendingDisable.isEmpty());
        assertFalse(sync.state.disabled.contains("com.tcl.tcl_bt_rcu_service"));
        assertTrue(tv.enabled.contains("com.tcl.tcl_bt_rcu_service"));

        // Reapply refuses to disable protected com.tcl.tv while still reapplying non-protected com.bloat.ok
        Debloat.BatchResult reapply = Debloat.runBatch(Debloat.ACTION_REAPPLY, null, Collections.emptySet(), tv, persistence);
        assertNull(reapply.error);
        assertEquals(2, reapply.items.size());
        assertEquals("com.tcl.tv", reapply.items.get(0).pkg);
        assertEquals(Debloat.STATUS_PROTECTED, reapply.items.get(0).status);
        assertEquals("com.bloat.ok", reapply.items.get(1).pkg);
        assertEquals(Debloat.STATUS_OK, reapply.items.get(1).status);
        assertTrue(tv.enabled.contains("com.tcl.tv"));
        assertTrue(tv.disabled.contains("com.bloat.ok"));
        assertFalse(tv.commands.contains("pm disable-user --user 0 com.tcl.tv"));
        assertFalse(tv.commands.contains("pm disable-user --user 0 com.tcl.tcl_bt_rcu_service"));
    }
}
