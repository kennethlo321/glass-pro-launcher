package com.glassprolauncher;

import static org.junit.Assert.*;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.net.InetAddress;
import java.util.Arrays;
import java.util.List;

/** AI cards: what a card may contain, where the TV may fetch from, and the values it takes out of an answer. */
public class CardsTest {

    @Rule public TemporaryFolder tmp = new TemporaryFolder();
    private static final long NOW = 1798269000000L; // 2026-12-26T07:10:00Z

    private static final String[] EN = Cards.units("en");

    private static JSONObject card(String more) throws org.json.JSONException {
        return new JSONObject("{\"title\":\"T\",\"url\":\"https://example.com/\"," + more + "}");
    }

    @Test public void nothingOnTheHomeNetworkCanBeReached() throws Exception {
        for (String a : new String[] {"192.168.1.1", "10.0.0.1", "172.16.0.1", "127.0.0.1", "169.254.1.1", "100.64.0.1", "0.0.0.0", "224.0.0.1",
                "::1", "fe80::1", "fd00::1", "::ffff:192.168.1.1", "::"}) assertFalse(a, Cards.isPublic(InetAddress.getByName(a)));
        for (String a : new String[] {"8.8.8.8", "172.32.0.1", "100.128.0.1", "2606:4700::1"}) assertTrue(a, Cards.isPublic(InetAddress.getByName(a)));
        for (String u : new String[] {"http://8.8.8.8/", "https://8.8.8.8:8443/", "https://me@8.8.8.8/", "https://192.168.1.1/", "https://[::1]/", "file:///data", "nonsense"}) {
            try {
                Cards.checked(u);
                fail(u);
            } catch (java.io.IOException expected) {
            }
        }
        assertEquals("8.8.8.8", Cards.checked("https://8.8.8.8/x").getHost());
    }

    @Test public void timesAreReadInEveryUsualShape() {
        assertEquals(NOW, Cards.time("2026-12-26T07:10:00Z", ""));
        assertEquals(NOW, Cards.time("2026-12-26T15:10:00+08:00", ""));
        assertEquals(NOW, Cards.time("2026-12-26T08:10:00+0100", "Asia/Tokyo"));
        assertEquals(NOW, Cards.time("2026-12-26 15:10:00", "Asia/Hong_Kong"));
        assertEquals(NOW, Cards.time("2026-12-26T02:10", "America/New_York"));
        assertEquals(NOW, Cards.time("2026-12-26T07:10:00.123Z", ""));
        assertEquals(NOW, Cards.time("1798269000", ""));
        assertEquals(NOW, Cards.time("1798269000000", ""));
        assertEquals(Long.MIN_VALUE, Cards.time("soon", ""));
    }

    @Test public void busesAreSortedCountedDownAndTheGoneOnesLeftOut() throws Exception {
        JSONObject json = new JSONObject("{\"data\":[{\"to\":\"A\",\"dir\":\"O\",\"eta\":\"2026-12-26T15:22:00+08:00\"},{\"to\":\"B\",\"dir\":\"I\",\"eta\":\"2026-12-26T15:11:00+08:00\"},"
                + "{\"to\":\"C\",\"dir\":\"O\",\"eta\":\"2026-12-26T15:14:00+08:00\"},{\"to\":\"D\",\"dir\":\"O\",\"eta\":\"2026-12-26T14:00:00+08:00\"},{\"to\":\"E\",\"dir\":\"O\",\"eta\":null}]}");
        List<Cards.Row> r = Cards.rows(json, card("\"list\":\"data\",\"where_path\":\"dir\",\"where_equals\":\"O\",\"label_path\":\"to\",\"value_path\":\"eta\",\"value_as\":\"minutes\",\"limit\":3"), NOW);
        assertEquals(2, r.size());
        assertEquals("C", r.get(0).label);
        assertEquals("4 minutes", Cards.shown(r.get(0), NOW, EN));
        assertEquals("3 minutes", Cards.shown(r.get(0), NOW + 60_000, EN));
        assertEquals("12 minutes", Cards.shown(r.get(1), NOW, EN));
    }

    @Test public void oneNumberOutOfAnObjectAndSeconds() throws Exception {
        assertEquals("7.84", Cards.rows(new JSONObject("{\"rates\":{\"HKD\":7.838221}}"), card("\"list\":\"rates\",\"value_path\":\"HKD\",\"value_as\":\"number\""), NOW).get(0).value);
        assertEquals("345.67 USD", Cards.rows(new JSONObject("{\"chart\":{\"result\":[{\"meta\":{\"p\":345.67}}]}}"),
                card("\"list\":\"chart.result[0]\",\"value_path\":\"meta.p\",\"value_as\":\"number\",\"unit\":\"USD\""), NOW).get(0).value);
        assertEquals("5 minutes", Cards.shown(Cards.rows(new JSONArray("[{\"s\":300}]"), card("\"value_path\":\"s\",\"value_as\":\"seconds\""), NOW).get(0), NOW, EN));
        assertTrue(Cards.rows(new JSONArray("[{\"s\":\"-3\"}]"), card("\"value_path\":\"s\",\"value_as\":\"seconds\""), NOW).isEmpty());
        assertEquals("7 minutes", Cards.shown(Cards.rows(new JSONArray("[{\"m\":\"7\"}]"), card("\"value_path\":\"m\",\"value_as\":\"minutes\""), NOW).get(0), NOW, EN));
        try {
            Cards.rows(new JSONObject("{}"), card("\"list\":\"no.such\",\"value_path\":\"x\",\"value_as\":\"text\""), NOW);
            fail();
        } catch (java.io.IOException e) {
            assertTrue(e.getMessage().contains("no.such"));
        }
    }

    @Test public void severalValuesInARowTextsWithPathsAndTimesOfDay() throws Exception {
        JSONObject bus = new JSONObject("{\"s\":[{\"no\":\"15\",\"a\":{\"t\":\"2026-12-26T15:14:00+08:00\"},\"b\":{\"t\":\"2026-12-26T15:20:00+08:00\"},\"c\":null}]}");
        List<Cards.Row> r = Cards.rows(bus, card("\"list\":\"s\",\"label_path\":\"no\",\"value_path\":\"a.t | b.t | c.t\",\"value_as\":\"minutes\""), NOW);
        assertEquals(2, r.size());
        assertEquals("15", r.get(1).label);
        assertEquals("10 minutes", Cards.shown(r.get(1), NOW, EN));
        r = Cards.rows(new JSONArray("[{\"to\":\"North\",\"next\":\"9, 17, 19\"}]"), card("\"label_path\":\"to\",\"value_path\":\"next\",\"value_as\":\"minutes\",\"limit\":2"), NOW);
        assertEquals(2, r.size());
        assertEquals("17 minutes", Cards.shown(r.get(1), NOW, EN));
        JSONObject day = new JSONObject("{\"low\":{\"v\":9},\"high\":{\"v\":15},\"up\":\"2026-12-26T06:58\"}");
        assertEquals("9-15 C", Cards.rows(day, card("\"value_path\":\"<low.v>-<high.v> C\",\"value_as\":\"text\""), NOW).get(0).value);
        assertEquals(0, Cards.rows(day, card("\"value_path\":\"<low.v>-<gone>\",\"value_as\":\"text\""), NOW).size());
        assertEquals("06:58", Cards.rows(day, card("\"value_path\":\"up\",\"value_as\":\"clock\""), NOW).get(0).value);
        java.util.TimeZone was = java.util.TimeZone.getDefault();
        try {
            java.util.TimeZone.setDefault(java.util.TimeZone.getTimeZone("Asia/Hong_Kong"));
            assertEquals("15:14", Cards.clock("2026-12-26T07:14:00Z", "", NOW));
            assertEquals("12-27 08:00", Cards.clock("2026-12-27T00:00Z", "", NOW));
            assertEquals("17:46", Cards.clock("2026-12-26T17:46", "Asia/Tokyo", NOW)); // the time at that place
            assertNull(Cards.clock("soon", "", NOW));
            Cards.hours("h:mm a", java.util.Locale.ENGLISH); // a TV set to 12 hours
            assertEquals("3:14 PM", Cards.clock("2026-12-26T07:14:00Z", "", NOW));
            assertEquals("12-27 8:00 AM", Cards.clock("2026-12-27T00:00Z", "", NOW));
            assertEquals("5:46 PM", Cards.clock("2026-12-26T17:46", "Asia/Tokyo", NOW));
        } finally {
            Cards.hours("HH:mm", java.util.Locale.ROOT);
            java.util.TimeZone.setDefault(was);
        }
    }

    @Test public void timesToTheSamePlaceShareALine() throws Exception {
        List<Cards.Row> r = Cards.rows(new JSONArray("[{\"to\":\"North\",\"m\":\"7, 17\"},{\"to\":\"Union\",\"m\":\"9\"}]"), card("\"label_path\":\"to\",\"value_path\":\"m\",\"value_as\":\"minutes\""), NOW);
        List<String[]> l = Cards.lines(r, NOW, EN);
        assertEquals(2, l.size());
        assertArrayEquals(new String[] {"North", "7 · 17 minutes"}, l.get(0));
        assertArrayEquals(new String[] {"North", "4 · 14 minutes"}, Cards.lines(r, NOW + 180_000, EN).get(0));
        r = Cards.rows(new JSONArray("[{\"a\":\"x\",\"v\":\"1\"},{\"a\":\"x\",\"v\":\"2\"}]"), card("\"label_path\":\"a\",\"value_path\":\"v\",\"value_as\":\"text\""), NOW);
        assertEquals(2, Cards.lines(r, NOW, EN).size());
    }

    @Test public void theLastOneAllValuesAndAMultiple() throws Exception {
        assertEquals("3", Cards.rows(new JSONArray("[{\"k\":1},{\"k\":3}]"), card("\"list\":\"[-1]\",\"value_path\":\"k\",\"value_as\":\"number\""), NOW).get(0).value);
        assertNull(Cards.at(new JSONArray("[1]"), "[-5]"));
        assertEquals(2, Cards.rows(new JSONObject("{\"A\":{\"name\":\"cold\"},\"B\":{\"name\":\"frost\"}}"), card("\"list\":\"*\",\"value_path\":\"name\",\"value_as\":\"text\""), NOW).size());
        JSONObject yen = Cards.clean(card("\"value_path\":\"hkd\",\"value_as\":\"number\",\"times\":100"));
        assertEquals("4.84", Cards.rows(new JSONObject("{\"hkd\":0.0484}"), yen, NOW).get(0).value);
    }

    @Test public void aLineNeedsAListOfNumbers() throws Exception {
        assertArrayEquals(new float[] {1, 2, 3, 4, 5.5f}, Cards.trend(new JSONObject("{\"h\":{\"t\":[1,2,null,\"3\",4,\"x\",5.5]}}"), "h.t"), 0);
        assertArrayEquals(new float[] {5, 6, 5, 6, 7}, Cards.trend(new JSONObject("{\"p\":[[1,5],[2,6],[3,5],[4,6],[5,7]]}"), "p[][1]"), 0);
        assertArrayEquals(new float[] {5, 6, 5, 6, 7}, Cards.trend(new JSONArray("[{\"v\":{\"a\":5}},{\"v\":{\"a\":6}},{\"v\":{\"a\":5}},{\"v\":{\"a\":6}},{\"v\":{\"a\":7}}]"), "[].v.a"), 0);
        assertNull(Cards.trend(new JSONArray("[1,2,3,4]"), "[]")); // too few
        assertNull(Cards.trend(new JSONObject("{\"a\":5}"), "a"));
        assertNull(Cards.trend(new JSONObject("{\"a\":5}"), "no.such"));
        assertNull(Cards.trend(new JSONArray("[1,2,3,4,5]"), ""));
        JSONArray many = new JSONArray();
        for (int i = 0; i < 1000; i++) many.put(i);
        float[] few = Cards.trend(many, "[]");
        assertEquals(96, few.length);
        assertEquals(0, few[0], 0);
        assertEquals(999, few[95], 0);
    }

    @Test public void onlyAWholeListOfSourcesIsTaken() throws Exception {
        java.io.File f = new java.io.File("../card-sources-1.txt");
        String own = new String(java.nio.file.Files.readAllBytes(f.toPath()), java.nio.charset.StandardCharsets.UTF_8);
        assertNotNull(Cards.sourceList(own));
        assertEquals(Cards.sourceList(own), Cards.sourceList(own.replace("\r\n", "\n").replace("\n", "\r\n")));
        assertNull(Cards.sourceList("404: Not Found"));
        assertNull(Cards.sourceList("<html>" + own));
        assertNull(Cards.sourceList(own.substring(0, 300)));
    }

    /** Every widget on GitHub shows its values, in every language, with what the TV says about itself. */
    @Test public void theReadyWidgetsWork() throws Exception {
        String list = new String(java.nio.file.Files.readAllBytes(new java.io.File("../ready-widgets-1.json").toPath()), java.nio.charset.StandardCharsets.UTF_8);
        assertNotNull(Cards.readyList(list));
        assertNull(Cards.readyList("404: Not Found"));
        assertNull(Cards.readyList("{\"widgets\":[]}"));
        JSONObject all = new JSONObject(list), texts = all.getJSONObject("texts");
        JSONObject tv = TvFacts.json(2L << 30, 1L << 30, 6_000_000_000L, 1_500_000_000L, 77 * 3_600_000L + 60_000, NOW, Cards.units("en"));
        for (java.util.Iterator<String> it = texts.keys(); it.hasNext(); ) assertEquals(20, texts.getJSONObject(it.next()).length());
        JSONArray widgets = all.getJSONArray("widgets");
        assertEquals(10, widgets.length());
        for (int i = 0; i < widgets.length(); i++) {
            JSONObject card = Cards.clean(widgets.getJSONObject(i));
            assertNotNull(card);
            assertTrue(Cards.ofTv(card));
            assertEquals(widgets.getJSONObject(i).getString("size"), card.getString("size"));
            List<Cards.Row> rows = Cards.rows(tv, card, NOW);
            assertEquals(widgets.getJSONObject(i).getInt("limit"), rows.size());
            for (int r = 0; card.has("bar_path") && r < rows.size(); r++) {
                assertEquals(rows.get(r).value.startsWith("1.5") ? 0.25f : 0.5f, Cards.bar(tv, tv, r, card, NOW).part(NOW), 0.001f);
            }
        }
    }

    /** A ready widget keeps its words in every language, on the TV and in a backup. */
    @Test public void aReadyWidgetFollowsTheLanguage() throws Exception {
        JSONObject all = new JSONObject(new String(java.nio.file.Files.readAllBytes(new java.io.File("../ready-widgets-1.json").toPath()), java.nio.charset.StandardCharsets.UTF_8));
        JSONArray widgets = all.getJSONArray("widgets"), four = new JSONArray();
        java.io.File dir = tmp.newFolder();
        for (int i = 0; i < widgets.length(); i++) {
            JSONObject card = Cards.clean(widgets.getJSONObject(i).put("words", all.getJSONObject("texts")));
            for (String[] l : Lang.LANGUAGES) {
                JSONObject c = Cards.worded(card, l[0]);
                assertFalse(l[0] + c, c.has("words") || c.toString().contains("{"+"ram") || c.toString().contains("{"+"tv") || c.toString().contains("{"+"on") || c.toString().contains("{"+"storage"));
            }
            assertEquals(card.toString(), Cards.clean(card).toString());
        }
        JSONObject list = Cards.clean(widgets.getJSONObject(9).put("size", "square"));
        for (int i = 0; i < 4; i++) four.put(list);
        Cards.restore(dir, four.toString(), null);
        assertEquals(4, Cards.load(dir).size());
        JSONObject kept = Cards.load(dir).get(3);
        assertEquals("這台電視", Cards.worded(kept, "zh-TW").getString("title"));
        assertEquals("Dieser Fernseher", Cards.worded(kept, "de").getString("title"));
        assertEquals("This TV", Cards.worded(kept, "xx").getString("title"));
        assertFalse(Cards.clean(widgets.getJSONObject(0)).getJSONObject("words").has("storage")); // only its own
        JSONObject plain = Cards.clean(card("\"value_as\":\"number\",\"bar_to\":\"{date:yyyy}\"").put("words", all.getJSONObject("texts")));
        assertFalse(plain.has("words"));
        assertSame(plain, Cards.worded(plain, "de"));
    }

    @Test public void theTvSaysHowLongItIsOn() throws Exception {
        String[] units = Cards.units("en");
        assertEquals("3 days 5 hours", TvFacts.json(1, 1, 1, 1, 77 * 3_600_000L, NOW, units).getJSONObject("on").getString("text"));
        assertEquals("5 hours 7 minutes", TvFacts.json(1, 1, 1, 1, 307 * 60_000L, NOW, units).getJSONObject("on").getString("text"));
        assertEquals("7 minutes", TvFacts.json(1, 1, 1, 1, 7 * 60_000L, NOW, units).getJSONObject("on").getString("text"));
        JSONObject none = TvFacts.json(0, 0, 0, 0, 0, NOW, units).getJSONObject("ram"); // a TV that doesn't say
        assertEquals(0, none.getInt("free_percent"));
    }

    @Test public void aLabelInQuotesIsTheTextItself() {
        assertEquals("Free RAM", Cards.pick(new JSONObject(), " \"Free RAM\" "));
        assertEquals("", Cards.pick(new JSONObject(), "\""));
    }

    @Test public void ownSourcesComeFirstAndWorkAlone() {
        assertNull(Cards.sources("", null));
        assertEquals("list", Cards.sources("", "list"));
        assertTrue(Cards.sources("mine", null).endsWith("\nmine"));
        assertTrue(Cards.sources("mine", "list").endsWith("\nmine\nlist"));
    }

    @Test public void aDayInTheAddressIsFilledIn() {
        java.util.TimeZone was = java.util.TimeZone.getDefault();
        try {
            java.util.TimeZone.setDefault(java.util.TimeZone.getTimeZone("Asia/Hong_Kong"));
            assertEquals("https://a.b/2026/12/26?x=20261225", Cards.dated("https://a.b/{date:yyyy/MM/dd}?x={date-1:yyyyMMdd}", NOW));
            assertEquals("https://a.b/{other}", Cards.dated("https://a.b/{other}", NOW));
            assertEquals("https://a.b/?m=12&d=26", Cards.dated("https://a.b/?m={date:MM}&d={date:dd}", NOW));
            assertEquals("https://a.b/2026-12-25", Cards.dated("https://a.b/{date@Pacific/Honolulu:yyyy-MM-dd}", NOW)); // still the evening before there
        } finally {
            java.util.TimeZone.setDefault(was);
        }
    }

    @Test public void theSearchFindsValuesAndFieldNames() throws Exception {
        JSONArray hits = new JSONArray();
        Cards.find(new JSONObject("{\"rates\":{\"HKD\":7.8,\"USD\":1}}"), "hkd", "", hits, 0);
        assertEquals("{\"HKD\":7.8}", hits.getJSONObject(0).get("value").toString());
        assertEquals("rates", hits.getJSONObject(0).getString("path"));
        hits = new JSONArray();
        Cards.find(new JSONObject("{\"d\":[{\"n\":\"Kings Cross\",\"id\":7},{\"n\":\"Angel\"}]}"), "kings", "", hits, 0);
        assertEquals(1, hits.length());
        assertEquals("d[0]", hits.getJSONObject(0).getString("path"));
    }

    @Test public void whatSaysNothingIsLeftOutForTheAi() throws Exception {
        assertEquals("[{\"id\":7},{}]", Cards.slim(new JSONArray("[{\"id\":7,\"links\":{\"self\":\"x\"},\"a\":null,\"b\":\"\",\"$type\":\"T\",\"c\":{\"d\":null}},{}]")).toString());
    }

    @Test public void cardsAreCleanedSavedAndLimited() throws Exception {
        assertNull(Cards.clean(new JSONObject("{\"title\":\"x\"}")));
        assertNull(Cards.clean(card("\"value_as\":\"text\",\"unit\":\"" + new String(new char[300]).replace('\0', 'x') + "\"")));
        JSONObject c = Cards.clean(card("\"value_as\":\"text\",\"limit\":99,\"script\":\"alert(1)\""));
        assertFalse(c.has("script"));
        assertEquals(Cards.ROWS, c.getInt("limit"));
        Cards.save(tmp.getRoot(), Arrays.asList(c, c, c));
        assertEquals(2, Cards.load(tmp.getRoot()).size()); // each of them wide: two fill the row
        Store.writeText(new java.io.File(tmp.getRoot(), Cards.FILE), "{broken");
        assertEquals(0, Cards.load(tmp.getRoot()).size());
    }

    @Test public void theRowHasFourPlaces() throws Exception {
        JSONObject wide = Cards.clean(card("\"value_as\":\"text\",\"limit\":3")), square = Cards.clean(card("\"value_as\":\"number\",\"limit\":1"));
        assertTrue(Cards.wide(wide)); // without a size: as its rows need
        assertFalse(Cards.wide(square));
        assertFalse(Cards.wide(Cards.clean(card("\"value_as\":\"text\",\"limit\":3,\"size\":\"square\""))));
        assertFalse(Cards.wide(Cards.clean(card("\"value_as\":\"number\",\"limit\":1,\"size\":\"huge\""))));
        assertArrayEquals(new int[] {2, 1, 1}, Cards.spans(Arrays.asList(wide, square, square), 4));
        assertArrayEquals(new int[] {2, 1, 0}, Cards.spans(Arrays.asList(wide, wide, square), 3)); // square for want of room, then none
        Cards.save(tmp.getRoot(), Arrays.asList(square, square, square, wide, square));
        java.util.List<JSONObject> kept = Cards.load(tmp.getRoot());
        assertEquals(4, kept.size());
        assertFalse(Cards.wide(kept.get(3)));
        assertEquals(4, Cards.used(kept));
    }

    @Test public void aSmallDockHasThreePlacesBesideTheCompactClock() {
        for (int size = Advanced.DOCK_MIN; size <= Advanced.DOCK_MAX; size += Advanced.DOCK_STEP) {
            assertEquals(4, Cards.places(false, size));
            assertEquals(size >= 75 ? 4 : 3, Cards.places(true, size));
        }
    }

    @Test public void aDayWithoutATimeCountsDays() throws Exception {
        java.util.TimeZone was = java.util.TimeZone.getDefault();
        try {
            for (String zone : new String[] {"Asia/Hong_Kong", "America/Toronto", "Pacific/Kiritimati"}) {
                java.util.TimeZone.setDefault(java.util.TimeZone.getTimeZone(zone));
                long now = new java.util.GregorianCalendar(2026, 11, 26, 23, 50).getTimeInMillis();
                JSONArray json = new JSONArray("[{\"n\":\"A\",\"d\":\"2026-12-25\"},{\"n\":\"B\",\"d\":\"2027-1-7\"},{\"n\":\"C\",\"d\":\"2026-12-26\"},{\"n\":\"D\",\"d\":\"2026-12-27\"}]");
                List<Cards.Row> r = Cards.rows(json, card("\"label_path\":\"n\",\"value_path\":\"d\",\"value_as\":\"minutes\",\"limit\":4"), now);
                assertEquals(zone, 3, r.size()); // yesterday is over, today is not
                assertEquals("today", Cards.shown(r.get(0), now, EN));
                assertEquals("1 day", Cards.shown(r.get(1), now, EN));
                assertEquals("12 days", Cards.shown(r.get(2), now, EN));
                assertFalse(r.get(0).over(now));
                assertTrue(r.get(0).over(now + 20 * 60_000)); // past midnight
                assertEquals("today", Cards.shown(r.get(1), now + 20 * 60_000, EN));
                assertTrue(Cards.farOff(r, NOW));
            }
            java.util.TimeZone.setDefault(java.util.TimeZone.getTimeZone("America/Toronto")); // over the change of the clocks
            long march = new java.util.GregorianCalendar(2027, 2, 13, 12, 0).getTimeInMillis();
            assertEquals("2 days", Cards.shown(Cards.rows(new JSONArray("[\"2027-03-15\"]"), card("\"value_as\":\"minutes\""), march).get(0), march, EN));
        } finally {
            java.util.TimeZone.setDefault(was);
        }
        assertFalse(Cards.farOff(new java.util.ArrayList<>(), NOW));
        JSONObject launch = card("\"value_path\":\"m\",\"value_as\":\"minutes\"");
        assertTrue(Cards.farOff(Cards.rows(new JSONArray("[{\"m\":\"400\"},{\"m\":\"900\"}]"), launch, NOW), NOW));
        assertFalse(Cards.farOff(Cards.rows(new JSONArray("[{\"m\":\"20\"},{\"m\":\"900\"}]"), launch, NOW), NOW));
    }

    private static Cards.Bar bar(String json, String fields) throws Exception {
        JSONObject o = new JSONObject(json);
        return Cards.bar(o, o.optJSONObject("row"), 0, new JSONObject(fields), NOW);
    }

    @Test public void aBarLiesBetweenItsEnds() throws Exception {
        assertEquals(0.52f, bar("{\"stars\":52}", "{\"bar_path\":\"stars\",\"bar_to\":\"100\"}").part(NOW), 0.001f);
        assertEquals(0.25f, bar("{\"row\":{\"bikes\":\"5\"},\"size\":20}", "{\"bar_path\":\"bikes\",\"bar_from\":\"0\",\"bar_to\":\"size\"}").part(NOW), 0.001f); // in the row, and in the whole answer
        assertEquals(1f, bar("{\"a\":12}", "{\"bar_path\":\"a\",\"bar_to\":\"9\"}").part(NOW), 0f);
        assertEquals(0f, bar("{\"a\":-3}", "{\"bar_path\":\"a\",\"bar_to\":\"9\"}").part(NOW), 0f);
        Cards.Bar sun = bar("{\"up\":\"2026-12-26T07:00\",\"down\":\"2026-12-26T17:00\"}", "{\"bar_path\":\"now\",\"bar_from\":\"up\",\"bar_to\":\"down\",\"zone\":\"Asia/Hong_Kong\"}");
        assertEquals(0.8167f, sun.part(NOW), 0.001f); // 15:10
        assertEquals(1f, sun.part(NOW + 6 * 3600_000), 0f);
        float year = bar("{}", "{\"bar_path\":\"now\",\"bar_from\":\"{date:yyyy}-01-01\",\"bar_to\":\"{date:yyyy}-12-31\"}").part(NOW);
        assertTrue("" + year, year > 0.98f && year < 1f);
        for (String none : new String[] {"{}", "{\"bar_path\":\"a\"}", "{\"bar_path\":\"a\",\"bar_to\":\"0\"}", "{\"bar_path\":\"b\",\"bar_to\":\"9\"}",
                "{\"bar_path\":\"now\",\"bar_to\":\"9\"}", "{\"bar_path\":\"word\",\"bar_to\":\"9\"}"}) assertNull(none, bar("{\"a\":5,\"word\":\"x\"}", none));
    }

    @Test public void daysAreCountedAsEachLanguageDoes() {
        String[][] want = {{"en", "1 day", "2 days", "5 days", "11 days", "21 days", "22 days"}, {"ru", "1 день", "2 дня", "5 дней", "11 дней", "21 день", "22 дня"},
                {"uk", "1 день", "2 дні", "5 днів", "11 днів", "21 день", "22 дні"}, {"cs", "1 den", "2 dny", "5 dní", "11 dní", "21 dní", "22 dní"},
                {"pl", "1 dzień", "2 dni", "5 dni", "11 dni", "21 dni", "22 dni"}, {"zh-TW", "1 天", "2 天", "5 天", "11 天", "21 天", "22 天"}};
        long[] n = {1, 2, 5, 11, 21, 22};
        for (String[] l : want) for (int i = 0; i < n.length; i++) assertEquals(l[i + 1], Cards.count(n[i], Cards.DAYS, Cards.units(l[0])));
        assertEquals("112 минут", Cards.count(112, Cards.MINUTES, Cards.units("ru")));
        assertEquals("21 minut", Cards.count(21, Cards.MINUTES, Cards.units("pl")));
        assertEquals("22 minuty", Cards.count(22, Cards.MINUTES, Cards.units("pl")));
        assertEquals("0 минут", Cards.count(0, Cards.MINUTES, Cards.units("ru")));
        assertEquals("1 hour", Cards.count(1, Cards.HOURS, Cards.units("en")));
        for (String[] l : Lang.LANGUAGES) for (int what = 0; what < 3; what++) for (int i = 0; i < 130; i++) assertFalse(l[0], Cards.count(i, what, Cards.units(l[0])).contains("|"));
    }

    @Test public void theUnitsFollowTheLanguage() throws Exception {
        String[] zh = Cards.units("zh-TW");
        List<Cards.Row> r = Cards.rows(new JSONArray("[{\"to\":\"A\",\"t\":\"7\"},{\"to\":\"A\",\"t\":\"17\"},{\"to\":\"B\",\"t\":\"300\"}]"), card("\"label_path\":\"to\",\"value_path\":\"t\",\"value_as\":\"minutes\""), NOW);
        assertEquals("7 · 17 分鐘", Cards.lines(r, NOW, zh).get(0)[1]);
        assertEquals("5 小時", Cards.lines(r, NOW, zh).get(1)[1]);
        assertEquals("7 · 17 minutes", Cards.lines(r, NOW, Cards.units("fr")).get(0)[1]);
    }

    @Test public void aBackupBringsTheCardsAndTheUsersSourcesBack() throws Exception {
        java.io.File dir = tmp.newFolder();
        String card = card("\"value_as\":\"number\",\"ask\":\"how many\"").toString();
        Cards.restore(dir, "[" + card + ",{\"title\":\"no address\"}," + card + "," + card + "]", " mine https://a.example \n");
        assertEquals(2, Cards.load(dir).size()); // no more than there is room for, and only whole ones
        assertEquals("how many", Cards.load(dir).get(0).getString("ask"));
        assertEquals("mine https://a.example", Cards.ownSources(dir));
        Cards.restore(dir, null, null); // from before there were cards
        assertEquals(2, Cards.load(dir).size());
        Cards.restore(dir, "damaged", new String(new char[Cards.OWN_MAX + 1]).replace('\0', 'x'));
        assertEquals(2, Cards.load(dir).size());
        assertEquals("mine https://a.example", Cards.ownSources(dir));
        Cards.restore(dir, "[]", "");
        assertEquals(0, Cards.load(dir).size());
        assertEquals("", Cards.ownSources(dir));
    }

    @Test public void aWordIsFoundInAPlainTextToo() {
        String list = "| [Gold](https://a.example) | Gold prices | No |\n| [Trains](https://b.example) | Departures | No |\n| [Metals](https://c.example) | silver, GOLD | No |";
        assertEquals("| [Gold](https://a.example) | Gold prices | No |\n| [Metals](https://c.example) | silver, GOLD | No |\n", Cards.mentions(list, "gold"));
        assertEquals("", Cards.mentions(list, "bus"));
        assertEquals("İstanbul: GOLD\n", Cards.mentions("İstanbul: GOLD", "gold")); // a letter that gets longer in lower case
        assertEquals("\"https://a.example/api?x=1&y=2\"\n", Cards.mentions("&quot;https://a.example/api?x=1&amp;y=2&quot;", "/api"));
        assertEquals("a.b\n", Cards.mentions("a.b\naxb", "a.b"));
        String wide = new String(new char[5000]).replace('\0', 'x') + "gold" + new String(new char[5000]).replace('\0', 'y');
        assertEquals(405, Cards.mentions(wide, "gold").length()); // one endless line: only around the word
        assertEquals("", Cards.mentions("<script>gold</script>", "gold"));
    }

    @Test public void aNameIsShownWhenTheTitleDoesNotSayIt() throws Exception {
        JSONObject match = new JSONObject().put("title", "Real Madrid, next match").put("value_as", "clock");
        assertTrue(Cards.named(match, "Getafe", false));
        assertFalse(Cards.named(match, "", false));
        assertFalse(Cards.named(match, "real madrid", false));
        assertFalse(Cards.named(match, "Getafe", true));
        assertTrue(Cards.named(match.put("value_as", "minutes"), "Real Madrid", true));
    }

    @Test public void theSignOfACurrencyStandsBeforeTheNumber() {
        assertEquals("HK$359", Cards.withUnit("359", "HK$"));
        assertEquals("\u00a5174.33/L", Cards.withUnit("174.33", "\u00a5/L"));
        assertEquals("-$2.5", Cards.withUnit("-2.5", "$"));
        assertEquals("\u20ac1.56 per litre", Cards.withUnit("1.56", "\u20ac per litre"));
        assertEquals("5513 EGP", Cards.withUnit("5513", "EGP"));
        assertEquals("6.4 \u00b0C", Cards.withUnit("6.4", "\u00b0C"));
        assertEquals("7", Cards.withUnit("7", ""));
    }
}
