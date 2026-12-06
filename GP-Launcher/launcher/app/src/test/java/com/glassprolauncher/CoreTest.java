package com.glassprolauncher;

import static org.junit.Assert.*;

import com.google.zxing.common.BitMatrix;
import com.google.zxing.common.DecoderResult;
import com.google.zxing.qrcode.decoder.Decoder;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Properties;

/** The home screen's pure logic: QR codes, settings, tiers, safe mode, blur, atomic files. */
public class CoreTest {

    @Rule public TemporaryFolder tmp = new TemporaryFolder();

    // ---------------------------------------------------------------- QR

    private static String decode(QrCode qr) throws Exception {
        BitMatrix m = new BitMatrix(qr.size);
        for (int y = 0; y < qr.size; y++) for (int x = 0; x < qr.size; x++) if (qr.get(x, y)) m.set(x, y);
        DecoderResult r = new Decoder().decode(m);
        return r.getText();
    }

    @Test public void qrRoundTripsTypicalUrls() throws Exception {
        String[] urls = {
                "http://192.168.1.20:8080/#k=AbCdEfGhIjKlMnOpQrStUv",
                "http://10.0.0.5:8888/#k=_-_-_-_-_-_-_-_-_-_-_-",
                "http://172.16.254.254:65535/#k=0123456789abcdefABCDEF",
                "a",
                "",
        };
        for (String url : urls) {
            for (int ecc = QrCode.ECC_L; ecc <= QrCode.ECC_H; ecc++) {
                assertEquals(url, decode(QrCode.encode(url, ecc)));
            }
        }
    }

    @Test public void qrRoundTripsEveryVersionSize() throws Exception {
        StringBuilder sb = new StringBuilder();
        int lastVersion = 0;
        for (int len = 1; len <= 2300; len += 37) {
            while (sb.length() < len) sb.append((char) ('A' + sb.length() % 26));
            String text = sb.toString();
            QrCode qr = QrCode.encode(text, QrCode.ECC_M);
            assertTrue(qr.version >= lastVersion);
            lastVersion = qr.version;
            assertEquals(text, decode(qr));
        }
        assertTrue("reached large versions", lastVersion >= 30);
    }

    @Test public void qrUtf8() throws Exception {
        String text = "電視 · テレビ · ТВ";
        assertEquals(text, decode(QrCode.encode(text, QrCode.ECC_Q)));
    }

    @Test(expected = IllegalArgumentException.class)
    public void qrTooLong() {
        char[] c = new char[3000];
        Arrays.fill(c, 'x');
        QrCode.encode(new String(c), QrCode.ECC_H);
    }

    // ---------------------------------------------------------------- Advanced settings

    @Test public void advancedDefaultsAndValidation() {
        Properties p = new Properties();
        Advanced a = Advanced.fromProperties(p);
        assertEquals(Advanced.GLASS_BASIC, a.glass);
        assertEquals(Advanced.GLOW_AUTO, a.glow);
        assertEquals(Advanced.TIER_AUTO, a.tier);
        p.setProperty("glass", " frost ");
        p.setProperty("glow", "rainbow");
        p.setProperty("quality", "saver");
        p.setProperty("tier", "ultra");
        p.setProperty("changedAt", "-5");
        a = Advanced.fromProperties(p);
        assertEquals(Advanced.GLASS_FROST, a.glass);
        assertEquals(Advanced.GLOW_AUTO, a.glow); // unknown value falls back
        assertEquals(Advanced.QUALITY_SAVER, a.quality);
        assertEquals(Advanced.TIER_AUTO, a.tier);
        assertEquals(0, a.changedAt);
        p.setProperty("changedAt", "not a number");
        assertEquals(0, Advanced.fromProperties(p).changedAt);
    }

    @Test public void advancedDockAndClearGlass() throws Exception {
        Advanced a = Advanced.fromProperties(new Properties());
        assertEquals(100, a.dockSize);
        assertEquals(Advanced.HIDE_OFF, a.dockHide);
        assertFalse(a.hideWhenIdle());
        assertFalse(a.clearOn());
        Properties p = new Properties();
        p.setProperty("glass", "clear");
        p.setProperty("dockSize", "65");
        p.setProperty("dockHide", "idle");
        a = Advanced.fromProperties(p);
        assertTrue(a.clearOn());
        assertFalse(a.frostOn(true)); // clear is its own style, not frost
        assertEquals(65, a.dockSize);
        assertTrue(a.hideWhenIdle());
        File dir = java.nio.file.Files.createTempDirectory("adv").toFile();
        a.save(dir);
        Advanced b = Advanced.load(dir);
        assertEquals(Advanced.GLASS_CLEAR, b.glass);
        assertEquals(65, b.dockSize);
        assertEquals(Advanced.HIDE_IDLE, b.dockHide);
        p.setProperty("dockHide", "always");
        for (String bad : new String[] {"huge", "55", "105", "72", "-75", ""}) {
            p.setProperty("dockSize", bad);
            assertEquals(bad, 100, Advanced.fromProperties(p).dockSize); // unknown values fall back
        }
        a = Advanced.fromProperties(p);
        assertEquals(Advanced.HIDE_OFF, a.dockHide);
    }

    @Test public void advancedOldCompactDockBecomes75() {
        Properties p = new Properties();
        p.setProperty("dock", "compact");
        assertEquals(Advanced.DOCK_OLD_COMPACT, Advanced.fromProperties(p).dockSize);
        p.setProperty("dock", "normal");
        assertEquals(100, Advanced.fromProperties(p).dockSize);
        p.setProperty("dockSize", "80"); // the new key wins
        p.setProperty("dock", "compact");
        assertEquals(80, Advanced.fromProperties(p).dockSize);
        assertFalse(Advanced.fromProperties(p).toProperties().containsKey("dock"));
    }

    @Test public void advancedRoundTripAndRules() throws Exception {
        File dir = tmp.newFolder();
        Advanced a = new Advanced();
        a.glass = Advanced.GLASS_FROST;
        a.glow = Advanced.GLOW_OFF;
        a.tier = DeviceTier.HIGH;
        a.changedAt = 1234;
        a.save(dir);
        Advanced b = Advanced.load(dir);
        assertEquals(a.glass, b.glass);
        assertEquals(a.glow, b.glow);
        assertEquals(a.tier, b.tier);
        assertEquals(1234, b.changedAt);

        Advanced auto = new Advanced();
        assertTrue(auto.glowOn(false));
        assertFalse(auto.glowOn(true)); // auto: off over the user's own background
        auto.glow = Advanced.GLOW_ON;
        assertTrue(auto.glowOn(true));
        auto.glass = Advanced.GLASS_FROST;
        assertFalse(auto.frostOn(false)); // nothing to blur
        assertTrue(auto.frostOn(true));
    }

    // ---------------------------------------------------------------- device tier

    private static DeviceTier.Specs specs(int sdk, long ram, boolean lowRam, boolean hevc4k, String chip) {
        DeviceTier.Specs s = new DeviceTier.Specs();
        s.sdk = sdk;
        s.ramMb = ram;
        s.lowRam = lowRam;
        s.hevc4k = hevc4k;
        s.chip = chip;
        s.uiWidth = 1920;
        s.uiHeight = 1080;
        return s;
    }

    @Test public void classify() {
        assertEquals(DeviceTier.ENTRY, DeviceTier.classify(specs(30, 1800, false, true, ""))); // Fire TV 1.8 GB
        assertEquals(DeviceTier.ENTRY, DeviceTier.classify(specs(30, 4096, true, true, "")));
        assertEquals(DeviceTier.ENTRY, DeviceTier.classify(specs(25, 4096, false, true, "")));
        assertEquals(DeviceTier.ENTRY, DeviceTier.classify(specs(30, 4096, false, true, "Amlogic S905W")));
        assertEquals(DeviceTier.ENTRY, DeviceTier.classify(specs(30, 4096, false, true, "allwinner h6")));
        assertEquals(DeviceTier.MID, DeviceTier.classify(specs(30, 2800, false, true, "")));
        assertEquals(DeviceTier.MID, DeviceTier.classify(specs(30, 4096, false, false, "")));
        assertEquals(DeviceTier.HIGH, DeviceTier.classify(specs(30, 3072, false, true, "tegra x1")));
        assertFalse(DeviceTier.weakChip("mt8693h3x"));
        assertFalse(DeviceTier.weakChip(null));
        assertTrue(DeviceTier.weakChip("rk3318-box"));
    }

    @Test public void tierDropsAfterSteadyJank() {
        DeviceTier.Specs s = specs(30, 4096, false, true, "");
        Advanced auto = new Advanced();
        DeviceTier.Measured m = new DeviceTier.Measured();
        assertEquals(DeviceTier.HIGH, DeviceTier.effective(auto, s, m));
        for (int i = 0; i < DeviceTier.BAD_WINDOWS_TO_DROP - 1; i++) DeviceTier.recordWindow(m, s, auto, 0.5f);
        assertNull(m.tier);
        DeviceTier.recordWindow(m, s, auto, 0.5f);
        assertEquals(DeviceTier.MID, m.tier);
        assertTrue(m.droppedNotice);
        // a smooth window in between starts the count again
        m.droppedNotice = false;
        DeviceTier.recordWindow(m, s, auto, 0.5f);
        DeviceTier.recordWindow(m, s, auto, 0.05f);
        DeviceTier.recordWindow(m, s, auto, 0.5f);
        DeviceTier.recordWindow(m, s, auto, 0.5f);
        assertEquals(DeviceTier.MID, m.tier);
        DeviceTier.recordWindow(m, s, auto, 0.5f);
        assertEquals(DeviceTier.ENTRY, m.tier);
        for (int i = 0; i < 10; i++) DeviceTier.recordWindow(m, s, auto, 0.9f);
        assertEquals(DeviceTier.ENTRY, m.tier); // never below entry
    }

    @Test public void manualTierIsNeverChanged() {
        DeviceTier.Specs s = specs(30, 4096, false, true, "");
        Advanced manual = new Advanced();
        manual.tier = DeviceTier.HIGH;
        DeviceTier.Measured m = new DeviceTier.Measured();
        for (int i = 0; i < 20; i++) DeviceTier.recordWindow(m, s, manual, 0.9f);
        assertNull(m.tier);
        assertFalse(m.droppedNotice);
        assertEquals(DeviceTier.HIGH, DeviceTier.effective(manual, s, m));
    }

    @Test public void smoothRunSuggestsUpgradeOnlyAboveFloor() {
        Advanced auto = new Advanced();
        DeviceTier.Specs weak = specs(30, 1800, false, true, ""); // entry; floor for mid is 1536 MB
        DeviceTier.Measured m = new DeviceTier.Measured();
        for (int i = 0; i < DeviceTier.GOOD_WINDOWS_TO_SUGGEST; i++) DeviceTier.recordWindow(m, weak, auto, 0f);
        assertEquals(DeviceTier.MID, m.suggestion);
        assertNull(m.tier); // only suggested: the user accepts it on the phone page

        DeviceTier.Specs tiny = specs(30, 1024, false, true, "");
        DeviceTier.Measured t = new DeviceTier.Measured();
        for (int i = 0; i < 30; i++) DeviceTier.recordWindow(t, tiny, auto, 0f);
        assertNull(t.suggestion);
    }

    @Test public void measuredSaveLoad() throws Exception {
        File dir = tmp.newFolder();
        DeviceTier.Measured m = new DeviceTier.Measured();
        m.tier = DeviceTier.MID;
        m.suggestion = DeviceTier.HIGH;
        m.badWindows = 2;
        m.droppedNotice = true;
        m.save(dir);
        DeviceTier.Measured n = DeviceTier.Measured.load(dir);
        assertEquals(DeviceTier.MID, n.tier);
        assertEquals(DeviceTier.HIGH, n.suggestion);
        assertEquals(2, n.badWindows);
        assertTrue(n.droppedNotice);
        Files.write(new File(dir, "tier.properties").toPath(), "tier=ultra\nbad=x\n".getBytes(StandardCharsets.UTF_8));
        n = DeviceTier.Measured.load(dir);
        assertNull(n.tier);
        assertEquals(0, n.badWindows);
    }

    // ---------------------------------------------------------------- safe mode

    @Test public void safeModeDecision() {
        long now = 1_000_000;
        assertFalse(SafeMode.shouldRevert(Collections.emptyList(), 0, now));
        assertFalse(SafeMode.shouldRevert(Arrays.asList(now - 1000), now - 5000, now));
        assertTrue(SafeMode.shouldRevert(Arrays.asList(now - 1000, now - 500), now - 5000, now)); // 2 after a change
        assertFalse(SafeMode.shouldRevert(Arrays.asList(now - 1000, now - 500), 0, now)); // no change: needs 3
        assertTrue(SafeMode.shouldRevert(Arrays.asList(now - 100_000, now - 1000, now - 500), 0, now));
        assertFalse(SafeMode.shouldRevert(Arrays.asList(now - 500_000, now - 400_000, now - 300_000), 0, now)); // old
        assertFalse(SafeMode.shouldRevert(Arrays.asList(now + 60_000, now + 70_000, now + 80_000), 0, now)); // clock jumped
    }

    @Test public void safeModeRevertsAfterCrashLoop() throws Exception {
        File dir = tmp.newFolder();
        Files.write(new File(dir, "background.mp4").toPath(), new byte[] {1, 2, 3});
        Advanced a = new Advanced();
        a.glass = Advanced.GLASS_FROST;
        a.changedAt = 1_000;
        a.save(dir);
        assertFalse(SafeMode.onStart(dir, 2_000)); // first start: nothing yet
        // crashed before ready (the mark stays): counted as a crash at the next start
        assertFalse(SafeMode.onStart(dir, 3_000));
        assertTrue(SafeMode.onStart(dir, 4_000));
        assertFalse(new File(dir, "background.mp4").exists());
        assertTrue(new File(dir, "safe/background.mp4").exists());
        Advanced after = Advanced.load(dir);
        assertEquals(Advanced.GLASS_BASIC, after.glass);
        assertEquals(0, after.changedAt);
    }

    @Test public void safeModeReadyMeansNoCrash() throws Exception {
        File dir = tmp.newFolder();
        long t = 10_000;
        for (int i = 0; i < 6; i++) {
            assertFalse(SafeMode.onStart(dir, t));
            SafeMode.ready(dir);
            t += 1000;
        }
    }

    // ---------------------------------------------------------------- background maths

    @Test public void centerCrop() {
        assertArrayEquals(new int[] {0, 0, 1920, 1080}, Background.centerCrop(1920, 1080, 1920, 1080));
        assertArrayEquals(new int[] {0, 0, 3840, 2160}, Background.centerCrop(3840, 2160, 1920, 1080));
        int[] r = Background.centerCrop(1000, 1000, 1920, 1080); // square picture: top and bottom cut
        assertEquals(0, r[0]);
        assertEquals(1000, r[2]);
        assertEquals(563, r[3] - r[1], 1);
        r = Background.centerCrop(1080, 1920, 1920, 1080); // portrait
        assertEquals(1080, r[2] - r[0]);
        assertEquals(608, r[3] - r[1], 1);
    }

    @Test public void blurKeepsFlatColourAndSpreadsEdges() {
        int w = 64, h = 36;
        int[] px = new int[w * h];
        Arrays.fill(px, 0xFF336699);
        Background.blur(px, w, h, Background.BLUR_RADIUS, Background.BLUR_PASSES);
        for (int c : px) assertEquals(0xFF336699, c);
        Arrays.fill(px, 0xFF000000);
        for (int y = 0; y < h; y++) for (int x = w / 2; x < w; x++) px[y * w + x] = 0xFFFFFFFF;
        Background.blur(px, w, h, Background.BLUR_RADIUS, Background.BLUR_PASSES);
        int mid = px[(h / 2) * w + w / 2] & 0xFF;
        assertTrue(mid > 60 && mid < 200);
        assertEquals(0, px[0] & 0xFF);
        assertEquals(0xFF, px[w - 1] & 0xFF);
        for (int c : px) assertEquals(0xFF, c >>> 24); // stays opaque
        Background.blur(new int[1], 1, 1, 6, 3); // tiny images are fine
        assertTrue(Background.liveFrost(DeviceTier.HIGH, 30)); // CPU blur before Android 12
        assertTrue(Background.liveFrost(DeviceTier.HIGH, 31));
        assertFalse(Background.liveFrost(DeviceTier.MID, 30));
        assertTrue(Background.liveFrost(DeviceTier.MID, 31)); // GPU blur only
        assertFalse(Background.liveFrost(DeviceTier.ENTRY, 34));
        assertTrue(Background.cpuLiveFrost(DeviceTier.HIGH));
        assertFalse(Background.cpuLiveFrost(DeviceTier.MID));
        assertEquals(10.36f, Background.gpuBlurRadius(), 0.05f); // same softness as the CPU blur
    }

    // ---------------------------------------------------------------- atomic files

    @Test public void storeWritesWholeFilesOnly() throws Exception {
        File dir = tmp.newFolder();
        File f = new File(dir, "names.txt");
        Store.writeText(f, "one");
        Store.writeText(f, "two");
        assertEquals("two", new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8));
        String[] left = dir.list();
        assertEquals(Collections.singletonList("names.txt"), Arrays.asList(left)); // no temp files left behind
        assertNull(Store.read(f, 2)); // over the limit
        assertArrayEquals("two".getBytes(StandardCharsets.UTF_8), Store.read(f, 3));
        Properties p = new Properties();
        p.setProperty("a", "b");
        File props = new File(dir, "x/y.properties");
        Store.writeProperties(props, p);
        assertEquals("b", Store.readProperties(props).getProperty("a"));
        assertTrue(Store.readProperties(new File(dir, "missing")).isEmpty());
        Store.delete(new File(dir, "x"));
        assertFalse(new File(dir, "x").exists());
    }

    @SuppressWarnings("unused")
    private static List<Long> list(Long... v) {
        return Arrays.asList(v);
    }
}
