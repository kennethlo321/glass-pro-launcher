package com.glassprolauncher;

import static org.junit.Assert.*;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.zip.GZIPOutputStream;

public class SaversTest {

    @Rule public TemporaryFolder tmp = new TemporaryFolder();

    /** screensaver/ready: what the TVs download. */
    private static final File READY = new File("../../../screensaver/ready");

    private static byte[] packed(String page) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (GZIPOutputStream gz = new GZIPOutputStream(out)) {
            gz.write(page.getBytes(StandardCharsets.UTF_8));
        }
        return out.toByteArray();
    }

    @Test public void everyOneOfferedIsWhatTheListSays() throws Exception {
        String json = new String(Files.readAllBytes(new File(READY, "list.json").toPath()), StandardCharsets.UTF_8);
        List<Savers.Saver> all = Savers.parse(json);
        assertEquals(new org.json.JSONArray(json).length(), all.size());
        assertEquals(Savers.FIRST, all.get(0).id);
        assertEquals("錦鯉池", all.get(0).name("zh-TW"));
        assertEquals("Koi-Teich", all.get(0).name("de"));
        assertEquals("Koi Pond", all.get(0).name("xx"));
        for (String[] l : Lang.LANGUAGES) for (Savers.Saver s : all) assertTrue(s.id + " " + l[0], l[0].equals("en") || !s.name(l[0]).isEmpty());
        for (Savers.Saver s : all) {
            byte[] b = Files.readAllBytes(new File(READY, s.file).toPath());
            assertTrue(s.id, Savers.good(b, s));
            Savers.keep(tmp.getRoot(), s.id, b);
            String page = new String(Store.readAll(Savers.page(Savers.kept(tmp.getRoot())), Savers.UNPACKED), StandardCharsets.UTF_8);
            assertTrue(s.id + " carries its licence", page.contains("License") || page.contains("Copyright"));
            assertFalse(s.id + " needs other files", page.contains(" src=\"") || page.contains("@import"));
        }
    }

    @Test public void theOneInUseComesFirst() throws Exception {
        String json = new String(Files.readAllBytes(new File(READY, "list.json").toPath()), StandardCharsets.UTF_8);
        List<Savers.Saver> before = Savers.parse(json), now = Savers.first(Savers.parse(json), "pipes");
        assertEquals("pipes", now.get(0).id);
        assertEquals("koi", now.get(1).id); // the others as they were
        assertEquals(before.size(), now.size());
        assertEquals("koi", Savers.first(Savers.parse(json), "gone").get(0).id);
    }

    @Test public void aDamagedDownloadIsTurnedDown() throws Exception {
        String json = new String(Files.readAllBytes(new File(READY, "list.json").toPath()), StandardCharsets.UTF_8);
        Savers.Saver koi = Savers.parse(json).get(0);
        byte[] b = Files.readAllBytes(new File(READY, koi.file).toPath());
        assertFalse(Savers.good(java.util.Arrays.copyOf(b, b.length / 2), koi)); // cut off
        b[b.length / 2] ^= 1;
        assertFalse(Savers.good(b, koi)); // one bit
        assertFalse(Savers.good(new byte[0], koi));
    }

    @Test public void aListThatIsntRightOffersNothing() {
        assertTrue(Savers.parse("<html>").isEmpty());
        assertTrue(Savers.parse("[]").isEmpty());
        String sha = new String(new char[64]).replace('\0', 'a');
        String one = "[{\"id\":\"%s\",\"file\":\"%s\",\"sha256\":\"" + sha + "\",\"bytes\":%d}]";
        assertEquals(1, Savers.parse(String.format(one, "koi", "koi-1.html.gz", 9)).size());
        assertTrue(Savers.parse(String.format(one, "../koi", "koi-1.html.gz", 9)).isEmpty());
        assertTrue(Savers.parse(String.format(one, "koi", "../../koi.html.gz", 9)).isEmpty());
        assertTrue(Savers.parse(String.format(one, "koi", "koi-1.html.gz", Savers.MAX + 1)).isEmpty());
    }

    @Test public void onlyTheOneInUseStaysOnTheTvAndRemovingLeavesNothing() throws Exception {
        File files = tmp.newFolder("files"), cache = tmp.newFolder("cache"), dir = new File(files, Savers.DIR);
        assertNull(Savers.kept(files));
        Savers.keep(files, "koi", packed("one"));
        Store.write(new File(dir, "left.123.tmp"), new byte[9]); // a power cut while writing
        Savers.keep(files, "pipes", packed("two"));
        assertEquals("pipes", Savers.id(Savers.kept(files)));
        assertEquals(1, dir.list().length);
        Store.write(new File(files, "cards.json"), new byte[2]);
        Store.write(new File(files, "app_webview_x/a/b"), new byte[2]);
        Store.write(new File(cache, "WebView/c"), new byte[2]);
        Savers.clear(files, files, cache);
        assertArrayEquals(new String[] {"cards.json"}, files.list()); // nothing else is touched
        assertEquals(0, cache.list().length);
    }

    @Test public void theOwnersOwnStaysWhenAnotherIsChosen() throws Exception {
        File files = tmp.newFolder("own");
        assertNull(Savers.ownName(files));
        Savers.write(files, Savers.OWN, "<html><title> Rain &amp; neon\n</title></html>");
        assertEquals(Savers.OWN, Savers.id(Savers.kept(files)));
        assertEquals("Rain & neon", Savers.ownName(files));
        Savers.write(files, Savers.TRIAL, "<html></html>");
        assertEquals(Savers.OWN, Savers.id(Savers.kept(files))); // a page being tried is never the screensaver
        Savers.keep(files, "koi", packed("one"));
        assertEquals("koi", Savers.id(Savers.kept(files)));
        assertEquals("Rain & neon", Savers.ownName(files));
        assertTrue(Savers.here(files, "koi") && Savers.here(files, Savers.OWN)); // the list marks the others as not downloaded
        assertFalse(Savers.here(files, "ocean"));
        assertFalse(Savers.file(files, Savers.TRIAL).exists());
        Store.delete(Savers.file(files, "koi"));
        assertEquals(Savers.OWN, Savers.id(Savers.kept(files)));
    }

    @Test public void aRestoredPageIsCheckedToo() throws Exception {
        Savers.write(tmp.getRoot(), Savers.OWN, "<html><title>Cats</title></html>");
        assertTrue(Savers.whole(Savers.file(tmp.getRoot(), Savers.OWN)));
        Savers.write(tmp.getRoot(), Savers.OWN, "something else");
        assertFalse(Savers.whole(Savers.file(tmp.getRoot(), Savers.OWN)));
        Files.write(Savers.file(tmp.getRoot(), Savers.OWN).toPath(), new byte[] {1, 2, 3});
        assertFalse(Savers.whole(Savers.file(tmp.getRoot(), Savers.OWN)));
    }

    @Test public void onlyAWholePageIsTaken() {
        assertTrue(Savers.page("<!DOCTYPE html><HTML><body></body></HTML>"));
        assertFalse(Savers.page("<html><body>cut off"));
        assertFalse(Savers.page("{\"title\":\"a widget\"}"));
        assertEquals("", Savers.title("<html></html>"));
        assertEquals(28, Savers.title("<title>" + new String(new char[60]).replace('\0', 'x') + "</title>").length());
    }
}
