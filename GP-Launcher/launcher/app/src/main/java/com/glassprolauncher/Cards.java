package com.glassprolauncher;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * AI cards: small panels on the home screen with a few values from a public address (a bus stop's next buses, a share
 * price). The AI runs on the phone and only writes a card's description, once; the TV fetches the address and takes the
 * values out of the answer by itself. No code comes from outside, only the names of fields.
 */
final class Cards {

    static final String FILE = "cards.json";
    static final int ROWS = 4;
    /** The places in their row on the home screen: a square card takes one, a wide card two. */
    static final int PLACES = 4;
    /** No place is narrower than this (dp): beside the compact clock a small dock leaves room for three only. */
    private static final int PLACE_MIN_DP = 140;
    /** The most a card's own answer may weigh, and what the AI may look through while it sets a card up. */
    static final int CARD_BYTES = 1 << 20, LOOK_BYTES = 6 << 20;
    private static final int LOOKS = 10, SHOWN = 8000, SHOWN_EACH = 900;
    private static final String[] FIELDS = {"title", "url", "list", "where_path", "where_equals", "label_path", "value_path",
            "value_as", "unit", "zone", "times", "icon", "trend_path", "bar_path", "bar_from", "bar_to", "bar_look", "ask", "size"};

    // ---------------------------------------------------------------- saved cards

    static List<JSONObject> load(File files) {
        List<JSONObject> out = new ArrayList<>();
        byte[] b = Store.read(new File(files, FILE), 128 * 1024);
        if (b == null) return out;
        try {
            JSONArray a = new JSONArray(new String(b, StandardCharsets.UTF_8));
            for (int i = 0; i < a.length(); i++) {
                JSONObject c = clean(a.optJSONObject(i));
                if (c != null) out.add(c);
            }
        } catch (JSONException ignored) { // damaged: no cards
        }
        return fit(out);
    }

    static void save(File files, List<JSONObject> cards) throws IOException {
        Store.writeText(new File(files, FILE), new JSONArray(cards).toString());
    }

    /** What a backup says about them, as the phone sent it: only what a card may be is taken from it. */
    static void restore(File files, String cards, String own) throws IOException {
        if (cards != null) {
            List<JSONObject> list = new ArrayList<>();
            try {
                JSONArray a = new JSONArray(cards);
                for (int i = 0; i < a.length(); i++) {
                    JSONObject c = clean(a.optJSONObject(i));
                    if (c != null) list.add(c);
                }
            } catch (JSONException e) {
                return;
            }
            save(files, fit(list));
        }
        if (own != null && own.length() <= OWN_MAX) Store.writeText(new File(files, OWN), own.trim());
    }

    static boolean wide(JSONObject card) {
        return "wide".equals(card.optString("size"));
    }

    static int used(List<JSONObject> cards) {
        int n = 0;
        for (JSONObject c : cards) n += wide(c) ? 2 : 1;
        return n;
    }

    /** No more than there is room for: a wide one becomes square in the last place, the rest are left out. */
    private static List<JSONObject> fit(List<JSONObject> cards) {
        List<JSONObject> out = new ArrayList<>();
        int[] spans = spans(cards, PLACES);
        for (int i = 0; i < spans.length && spans[i] > 0; i++) {
            if (spans[i] == 1) resize(cards.get(i), false);
            out.add(cards.get(i));
        }
        return out;
    }

    static void resize(JSONObject card, boolean wide) {
        try {
            card.put("size", wide ? "wide" : "square");
        } catch (JSONException ignored) { // a text always goes in
        }
    }

    /** How many places each card gets where so many fit, 0 for one that has to stay out. */
    static int[] spans(List<JSONObject> cards, int places) {
        int[] out = new int[cards.size()];
        for (int i = 0; i < out.length; i++) {
            out[i] = Math.min(places, wide(cards.get(i)) ? 2 : 1);
            places -= out[i];
        }
        return out;
    }

    /** The places that fit: with the big clock always all of them, with the compact clock as many as the dock (840 dp, at this size) is wide enough for. */
    static int places(boolean compact, int dockSize) {
        if (!compact) return PLACES;
        float wide = 8.4f * dockSize, gap = 0.24f * dockSize;
        return Math.min(PLACES, (int) ((wide + gap) / (PLACE_MIN_DP + gap)));
    }

    /** Only the fields a card has, each a short text; null if it can't be a card. */
    static JSONObject clean(JSONObject c) {
        if (c == null) return null;
        try {
            JSONObject out = new JSONObject();
            for (String f : FIELDS) {
                String v = c.isNull(f) ? "" : c.optString(f, "").trim();
                if (f.equals("title") && v.length() > 60) v = v.substring(0, 60).trim();
                if (v.length() > (f.equals("url") ? 600 : 200)) return null;
                if (!v.isEmpty()) out.put(f, v);
            }
            if (!out.has("title") || !out.has("url") || !out.has("value_as")) return null;
            out.put("limit", Math.max(1, Math.min(ROWS, c.optInt("limit", 3))));
            String size = out.optString("size");
            resize(out, size.equals("wide") || !size.equals("square") && out.getInt("limit") > 1);
            JSONObject words = words(c.optJSONObject("words"), out.toString());
            if (words.length() > 0) out.put("words", words);
            return out;
        } catch (JSONException e) {
            return null;
        }
    }

    /** A ready widget's own words, {name: {language: text}}: those it has as {name} in its fields. They stay with it, so it follows the language without the list. */
    private static JSONObject words(JSONObject all, String card) throws JSONException {
        JSONObject out = new JSONObject();
        JSONArray names = all == null ? null : all.names();
        for (int i = 0; names != null && i < names.length() && out.length() < 6; i++) {
            String name = names.getString(i);
            JSONObject texts = all.optJSONObject(name), kept = new JSONObject();
            if (texts == null || name.isEmpty() || !card.contains("{" + name + "}")) continue;
            for (String[] l : Lang.LANGUAGES) {
                String text = texts.optString(l[0], "").trim();
                if (!text.isEmpty() && text.length() <= 40) kept.put(l[0], text);
            }
            if (kept.has("en")) out.put(name, kept);
        }
        return out;
    }

    /** The card with its words in that language; one without words as it is. */
    static JSONObject worded(JSONObject card, String language) {
        JSONObject words = card.optJSONObject("words");
        JSONArray names = words == null ? null : words.names();
        if (names == null) return card;
        try {
            JSONObject out = new JSONObject(card.toString());
            out.remove("words");
            for (String f : FIELDS) {
                String v = out.optString(f, "");
                for (int i = 0; i < names.length() && v.indexOf('{') >= 0; i++) {
                    JSONObject texts = words.getJSONObject(names.getString(i));
                    v = v.replace("{" + names.getString(i) + "}", texts.optString(language, texts.optString("en")));
                }
                if (!v.isEmpty()) out.put(f, v);
            }
            return out;
        } catch (JSONException e) {
            return card;
        }
    }

    /** The address of the TV's own values (TvFacts). */
    private static final String TV = "tv:";

    static boolean ofTv(JSONObject card) {
        return TV.equals(card.optString("url"));
    }

    /** Its values change by the minute: fetched often, and counted down in between. */
    static boolean timed(JSONObject card) {
        String as = card.optString("value_as");
        return as.equals("minutes") || as.equals("seconds");
    }

    /** Under a single value stands its name: always for a time, otherwise if the title doesn't say it already and no line or bar is there. */
    static boolean named(JSONObject card, String label, boolean drawn) {
        return !label.isEmpty() && (timed(card)
                || !drawn && !card.optString("title").toLowerCase(Locale.ROOT).contains(label.toLowerCase(Locale.ROOT)));
    }

    // ---------------------------------------------------------------- fetching: public https addresses only

    /** What an address answered. */
    static final class Answer {
        int status;
        String text = "";

        Object json() {
            String s = text.trim();
            if (!s.startsWith("{") && !s.startsWith("[")) return null;
            try {
                return new JSONTokener(s).nextValue();
            } catch (JSONException | StackOverflowError e) {
                return null;
            }
        }
    }

    /**
     * Nothing on the home network can be reached: only https on its usual port, never an address of a private network,
     * and the same for wherever it sends on to. (A name that changed its address in between would still need a
     * certificate for that name.)
     */
    static URL checked(String address) throws IOException {
        URL u = new URL(address);
        if (!"https".equalsIgnoreCase(u.getProtocol()) || u.getUserInfo() != null || (u.getPort() != -1 && u.getPort() != 443)
                || u.getHost().isEmpty()) throw new IOException("only plain https addresses are allowed");
        for (InetAddress a : InetAddress.getAllByName(u.getHost())) {
            if (!isPublic(a)) throw new IOException("addresses on the home network are not allowed");
        }
        return u;
    }

    static boolean isPublic(InetAddress a) {
        if (a.isAnyLocalAddress() || a.isLoopbackAddress() || a.isLinkLocalAddress() || a.isSiteLocalAddress() || a.isMulticastAddress()) {
            return false;
        }
        byte[] b = a.getAddress();
        if (a instanceof Inet6Address) return (b[0] & 0xE0) == 0x20; // 2000::/3
        int first = b[0] & 255, second = b[1] & 255;
        return first != 0 && first < 224 && !(first == 100 && second >= 64 && second < 128);
    }

    private static final Pattern DATE = Pattern.compile("\\{date([+-]\\d{1,2})?(?:@([A-Za-z_]+/[A-Za-z_/]+))?:([yMd/.-]{1,12})\\}");

    /** "{date:yyyy/MM/dd}" in an address is today on the TV's clock, "{date-1:yyyy-MM-dd}" yesterday, "{date@Asia/Tokyo:MM}" the day there. */
    static String dated(String address, long now) {
        Matcher m = DATE.matcher(address);
        StringBuilder out = new StringBuilder();
        int from = 0;
        while (m.find()) {
            TimeZone zone = m.group(2) == null ? TimeZone.getDefault() : TimeZone.getTimeZone(m.group(2));
            Calendar c = new GregorianCalendar(zone, Locale.ROOT);
            java.text.SimpleDateFormat format = new java.text.SimpleDateFormat(m.group(3), Locale.ENGLISH);
            format.setTimeZone(zone);
            c.setTimeInMillis(now);
            c.add(Calendar.DAY_OF_MONTH, m.group(1) == null ? 0 : Integer.parseInt(m.group(1)));
            out.append(address, from, m.start()).append(format.format(c.getTime()));
            from = m.end();
        }
        return out.append(address.substring(from)).toString();
    }

    static Answer get(String address, int max) throws IOException {
        address = dated(address, System.currentTimeMillis());
        for (int hop = 0; hop < 4; hop++) {
            URL u = checked(address);
            HttpURLConnection c = (HttpURLConnection) u.openConnection();
            try {
                c.setInstanceFollowRedirects(false);
                c.setConnectTimeout(8000);
                c.setReadTimeout(12000);
                c.setRequestProperty("User-Agent", "GlassProLauncher");
                c.setRequestProperty("Accept", "application/json, */*;q=0.5"); // Poland has only its own kind of JSON, and says 406 without the second
                int status = c.getResponseCode();
                String to = c.getHeaderField("Location");
                if (status >= 300 && status < 400 && to != null) {
                    address = new URL(u, to).toString();
                    continue;
                }
                Answer a = new Answer();
                a.status = status;
                try (InputStream in = status >= 400 ? c.getErrorStream() : c.getInputStream()) {
                    if (in != null) a.text = new String(Store.readAll(in, max), StandardCharsets.UTF_8);
                }
                if (a.text.startsWith("\uFEFF")) a.text = a.text.substring(1);
                return a;
            } finally {
                c.disconnect();
            }
        }
        throw new IOException("too many redirects");
    }

    // ---------------------------------------------------------------- the list of sources the AI starts from

    /**
     * Public sources known to work without a key, for the AI on the phone. They change more often than the app, so the
     * list isn't in the app: it is read from this project on GitHub when a card is set up. The 1 is the format: a list that needs a newer app gets a new name, so that older apps never see it.
     */
    private static final String SOURCES_URL = "https://raw.githubusercontent.com/" + Updater.REPO
            + "/main/GP-Launcher/launcher/card-sources-1.txt";
    /** Widgets to pick from on the phone page, in the same way: descriptions like those an AI writes, read when the user opens them. */
    private static final String READY_URL = "https://raw.githubusercontent.com/" + Updater.REPO
            + "/main/GP-Launcher/launcher/ready-widgets-1.json";
    static final Listed SOURCES = new Listed(SOURCES_URL, Cards::sourceList), READY = new Listed(READY_URL, Cards::readyList);

    /** A list from GitHub, asked at most once an hour. */
    static final class Listed {
        private static final long KEPT_MS = 60 * 60_000L, WAIT_MS = 5000;
        private static final int BYTES = 64 * 1024;
        private final String url;
        private final java.util.function.UnaryOperator<String> whole;
        private String newest;
        private long at;

        Listed(String url, java.util.function.UnaryOperator<String> whole) {
            this.url = url;
            this.whole = whole;
        }

        /** The list; an older one if GitHub doesn't answer soon enough, or null. */
        String newest() {
            synchronized (this) {
                if (newest != null && Math.abs(System.currentTimeMillis() - at) < KEPT_MS) return newest;
            }
            Thread t = new Thread(() -> {
                String name = url.substring(url.lastIndexOf('/') + 1);
                try {
                    Answer a = get(url, BYTES);
                    String list = a.status == 200 ? whole.apply(a.text) : null;
                    android.util.Log.i("Cards", name + ": " + (list != null ? list.length() + " characters" : "HTTP " + a.status));
                    if (list == null) return;
                    synchronized (this) {
                        newest = list;
                        at = System.currentTimeMillis();
                    }
                } catch (IOException | RuntimeException e) {
                    android.util.Log.i("Cards", name + ": " + e.getClass().getSimpleName());
                }
            }, "glass-card-list");
            t.start();
            try {
                t.join(WAIT_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            synchronized (this) {
                return newest;
            }
        }
    }

    /** The text if it is a list of ready widgets: {"texts": {name: {language: text}}, "widgets": [cards]}; else null. */
    static String readyList(String text) {
        try {
            JSONArray all = new JSONObject(text).optJSONArray("widgets");
            return all != null && all.length() > 0 ? text : null;
        } catch (JSONException e) {
            return null;
        }
    }

    static final String OWN = "card-sources-own.txt";
    static final int OWN_MAX = 4000;

    /** The sources the user wrote on the phone page, or "". */
    static String ownSources(File files) {
        byte[] b = Store.read(new File(files, OWN), 4 * OWN_MAX);
        return b == null ? "" : new String(b, StandardCharsets.UTF_8).trim();
    }

    /** What the AI starts from: the user's own sources first, then the list from GitHub; null if there is neither. */
    static String sources(String own, String list) {
        if (own.isEmpty()) return list;
        return "The user's own sources, tried before all others:\n" + own + (list == null ? "" : "\n" + list);
    }

    /** The text if it is a whole list of sources, not an error page or half a file; else null. */
    static String sourceList(String text) {
        String s = text.replace("\r\n", "\n").trim();
        return s.startsWith("Sources known to work without a key") && s.length() > 1000 && s.split("\n").length > 10 ? s : null;
    }

    // ---------------------------------------------------------------- what the AI is shown while it sets a card up

    static String look(List<String> urls, String word, android.content.Context c) {
        if (urls.isEmpty()) return "ERROR no address";
        if (urls.size() == 1) return look(urls.get(0), word, c);
        int n = Math.min(LOOKS, urls.size());
        String[] said = new String[n];
        Thread[] each = new Thread[n];
        for (int i = 0; i < n; i++) {
            int at = i;
            each[i] = new Thread(() -> said[at] = look(urls.get(at), word, c), "glass-card-look");
            each[i].start();
        }
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < n; i++) {
            try {
                each[i].join(30_000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            out.append(urls.get(i)).append('\n').append(said[i] == null ? "ERROR no answer" : cut(said[i], SHOWN_EACH)).append("\n\n");
        }
        return out.toString();
    }

    private static String look(String url, String word, android.content.Context c) {
        if (url.equals(TV)) return "HTTP 200\n" + TvFacts.read(c, System.currentTimeMillis(), units(language));
        Answer a;
        try {
            a = get(url, LOOK_BYTES);
        } catch (IOException | RuntimeException e) {
            return "ERROR " + (e instanceof java.net.UnknownHostException ? "no such host" : e.getMessage());
        }
        Object json = a.json();
        if (json == null) {
            String lines = word == null || word.trim().isEmpty() ? "" : mentions(a.text, word.trim());
            if (!lines.isEmpty()) return "HTTP " + a.status + ", not JSON (fine to read, not for a card), where it mentions \"" + word + "\":\n" + cut(lines, SHOWN);
            String plain = a.text.replaceAll("(?is)<(script|style)\\b.*?</\\1>", " ").replaceAll("<[^>]*>", " ").replaceAll("\\s+", " ");
            return "HTTP " + a.status + ", not JSON (fine to read, not for a card)" + (word == null || word.trim().isEmpty() ? "" : ", nothing here mentions \"" + word + "\"; it starts") + ": " + cut(plain, 3000);
        }
        if (word == null || word.trim().isEmpty()) return "HTTP " + a.status + "\n" + cut(String.valueOf(slim(json)), SHOWN);
        JSONArray hits = new JSONArray();
        find(json, word.trim().toLowerCase(Locale.ROOT), "", hits, 0);
        if (hits.length() == 0) {
            return "HTTP " + a.status + ", nothing here mentions \"" + word + "\". The answer starts:\n" + cut(String.valueOf(slim(json)), 1500);
        }
        return "HTTP " + a.status + ", " + hits.length() + " match(es) for \"" + word + "\"\n" + cut(String.valueOf(slim(hits)), SHOWN);
    }

    /** The lines of a text (a public list of APIs, a page about one) with a word in them; a very long line only around it. */
    static String mentions(String text, String word) {
        String s = text.replaceAll("(?is)<(script|style)\\b.*?</\\1>", " ");
        Matcher m = Pattern.compile(word, Pattern.LITERAL | Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE).matcher(s);
        StringBuilder out = new StringBuilder();
        int n = 0;
        for (int next = 0; n < 25 && m.find(next); n++) {
            int from = Math.max(s.lastIndexOf('\n', m.start()) + 1, m.start() - 200), end = s.indexOf('\n', m.end());
            next = Math.min(end < 0 ? s.length() : end, m.end() + 200);
            out.append(s.substring(from, next).trim()).append('\n');
        }
        return plain(out.toString());
    }

    /** A page writes the signs of an address its own way. */
    private static String plain(String s) {
        return s.replace("&quot;", "\"").replace("&#39;", "'").replace("&lt;", "<").replace("&gt;", ">").replace("&#038;", "&").replace("&amp;", "&");
    }

    /** What says nothing is left out of what the AI sees: empty values, links, type names. */
    static Object slim(Object o) {
        try {
            if (o instanceof JSONArray) {
                JSONArray out = new JSONArray();
                for (int i = 0; i < ((JSONArray) o).length(); i++) out.put(slim(((JSONArray) o).opt(i))); // places in a list stay
                return out;
            }
            if (!(o instanceof JSONObject)) return o;
            JSONObject in = (JSONObject) o, out = new JSONObject();
            for (java.util.Iterator<String> it = in.keys(); it.hasNext(); ) {
                String k = it.next();
                if (in.isNull(k) || "".equals(in.opt(k)) || k.equals("links") || k.startsWith("$")) continue;
                Object v = slim(in.opt(k));
                if (v instanceof JSONObject && ((JSONObject) v).length() == 0) continue;
                out.put(k, v);
            }
            return out;
        } catch (JSONException e) {
            return o;
        }
    }

    private static String cut(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max) + "\n... (cut: " + s.length() + " characters in all; use find)";
    }

    /** The smallest objects that mention the word in a value, or have a field of that name, each with its path. */
    static void find(Object o, String word, String path, JSONArray hits, int depth) {
        if (hits.length() >= 25 || depth > 40) return;
        boolean list = o instanceof JSONArray;
        if (!list && !(o instanceof JSONObject)) return;
        List<String> names = new ArrayList<>();
        if (list) for (int i = 0; i < ((JSONArray) o).length(); i++) names.add(String.valueOf(i));
        else for (java.util.Iterator<String> it = ((JSONObject) o).keys(); it.hasNext(); ) names.add(it.next());
        for (String n : names) {
            Object v = list ? ((JSONArray) o).opt(Integer.parseInt(n)) : ((JSONObject) o).opt(n);
            if (!list && !(v instanceof JSONObject) && !(v instanceof JSONArray) && n.toLowerCase(Locale.ROOT).equals(word)) {
                try { // the name of a field, as in {"HKD": 7.8}: only that one, the object may be long
                    hits.put(new JSONObject().put("path", path).put("value", new JSONObject().put(n, v)));
                } catch (JSONException ignored) {
                }
                return;
            }
            if ((v instanceof String || v instanceof Number) && String.valueOf(v).toLowerCase(Locale.ROOT).contains(word)) {
                try {
                    hits.put(new JSONObject().put("path", path).put("value", o));
                } catch (JSONException ignored) {
                }
                return;
            }
        }
        for (String n : names) {
            Object v = list ? ((JSONArray) o).opt(Integer.parseInt(n)) : ((JSONObject) o).opt(n);
            find(v, word, list ? path + "[" + n + "]" : path.isEmpty() ? n : path + "." + n, hits, depth + 1);
        }
    }

    // ---------------------------------------------------------------- a card's values

    /** One line of a card. time: when it is due (0: value says it all); day: the data name only the day, which starts then. */
    static final class Row {
        final String label, value;
        final long time;
        final boolean day;
        /** Where in the answer it came from, until the card is read. */
        private Object of;
        /** Which of the card's value paths it came from. */
        private int nth;
        /** Its own bar, or null. */
        Bar bar;

        Row(String label, String value, long time, boolean day) {
            this.label = label;
            this.value = value;
            this.time = time;
            this.day = day;
        }

        /** Due before that moment; a day is over when the next one starts. */
        boolean over(long at) {
            return value == null && (day ? days(time, at) < 0 : time <= at);
        }
    }

    /** What a card shows: its rows, and the line or the bar under a single one (null: none). */
    static final class Values {
        final List<Row> rows;
        final float[] trend;
        final Bar bar;

        Values(List<Row> rows, float[] trend, Bar bar) {
            this.rows = rows;
            this.trend = trend;
            this.bar = bar;
        }
    }

    /** A value between two ends: numbers, or moments, and then the value may be the present one. */
    static final class Bar {
        private final double at, from, to;
        private final boolean live;

        Bar(double at, double from, double to, boolean live) {
            this.at = at;
            this.from = from;
            this.to = to;
            this.live = live;
        }

        /** How much of it is full, 0 to 1. */
        float part(long now) {
            return (float) Math.max(0, Math.min(1, ((live ? now : at) - from) / (to - from)));
        }
    }

    /** The site wants to be asked less often. */
    static final class TooOften extends IOException {
        TooOften() {
            super("HTTP 429");
        }
    }

    /** Fetches a card's address and takes its values out; an IOException says in words what is wrong. */
    static Values run(JSONObject card, long now, android.content.Context c) throws IOException {
        Object json;
        if (ofTv(card)) {
            json = TvFacts.read(c, now, units(language));
        } else {
            Answer a = get(card.optString("url"), CARD_BYTES);
            if (a.status == 429) throw new TooOften();
            if (a.status != 200) throw new IOException("HTTP " + a.status);
            json = a.json();
        }
        if (json == null) throw new IOException("the answer is not JSON");
        List<Row> rows = rows(json, card, now);
        for (Row r : rows) {
            r.bar = bar(json, r.of, r.nth, card, now);
            r.of = null;
        }
        Bar bar = rows.isEmpty() ? null : rows.get(0).bar;
        return new Values(rows, timed(card) || bar != null ? null : trend(json, card.optString("trend_path")), bar);
    }

    private static final String NUMBER = "-?\\d+(\\.\\d+)?([eE][+-]?\\d+)?";

    /** A row's bar: where its value (bar_path, or "now") lies between bar_from and bar_to; null without one. */
    static Bar bar(Object json, Object row, int nth, JSONObject card, long now) {
        String[] paths = card.optString("bar_path").split("\\|"); // one for each value path, or one for all
        String path = paths[nth < paths.length ? nth : 0].trim(), zone = card.optString("zone");
        if (path.isEmpty()) return null;
        boolean live = path.equals("now");
        String at = live ? "" : found(json, row, path);
        String from = end(json, row, card.optString("bar_from", live ? "" : "0"), now), to = end(json, row, card.optString("bar_to"), now);
        boolean numbers = !live && at.matches(NUMBER) && from.matches(NUMBER) && to.matches(NUMBER);
        double a = live ? 0 : value(at, zone, numbers), f = value(from, zone, numbers), t = value(to, zone, numbers);
        return Double.isNaN(a) || Double.isNaN(f) || Double.isNaN(t) || f == t ? null : new Bar(a, f, t, live);
    }

    /** An end of a bar: written out as a number or a day ("{date:yyyy}-01-01"), or a path. */
    private static String end(Object json, Object row, String s, long now) {
        String written = dated(s, now);
        return written.matches(NUMBER) || moment(written, "") != Long.MIN_VALUE ? written : found(json, row, s);
    }

    /** What is at a path inside the row, or else of the whole answer. */
    private static String found(Object json, Object row, String path) {
        String s = pick(row, path);
        return s.isEmpty() ? pick(json, path) : s;
    }

    private static double value(String s, String zone, boolean number) {
        if (number) return Double.parseDouble(s);
        long t = moment(s, zone);
        return t == Long.MIN_VALUE ? Double.NaN : t;
    }
    private static final int TREND_LEAST = 5, TREND_MOST = 96, TREND_READ = 20_000;

    /** The numbers at a path of the whole answer, old to new: "hourly.temperature", or "prices[][1]" for one of each item. */
    static float[] trend(Object json, String path) {
        if (path.isEmpty()) return null;
        int each = path.indexOf("[]");
        Object at = at(json, each < 0 ? path : path.substring(0, each));
        if (!(at instanceof JSONArray)) return null;
        JSONArray list = (JSONArray) at;
        List<Float> all = new ArrayList<>();
        for (int i = 0; i < list.length() && i < TREND_READ; i++) {
            try {
                float v = Float.parseFloat(plain(each < 0 ? list.opt(i) : at(list.opt(i), path.substring(each + 2))));
                if (!Float.isNaN(v) && !Float.isInfinite(v)) all.add(v);
            } catch (NumberFormatException ignored) { // a gap: no price that minute
            }
        }
        if (all.size() < TREND_LEAST) return null; // not a line yet
        float[] out = new float[Math.min(TREND_MOST, all.size())]; // no more than can be seen; the first and the last stay
        for (int i = 0; i < out.length; i++) out[i] = all.get(Math.round(i * (all.size() - 1f) / (out.length - 1)));
        return out;
    }

    static List<Row> rows(Object json, JSONObject card, long now) throws IOException {
        Object at = at(json, card.optString("list"));
        if (at == null) throw new IOException("nothing at list \"" + card.optString("list") + "\"");
        JSONArray list = at instanceof JSONArray ? (JSONArray) at : new JSONArray().put(at);
        String where = card.optString("where_path"), as = card.optString("value_as");
        String[] values = card.optString("value_path").split("\\|"), labels = card.optString("label_path").split("\\|"); // "next.time | next2.time": a line for each
        List<Row> out = new ArrayList<>();
        for (int i = 0; i < list.length(); i++) {
            Object row = list.opt(i);
            if (!where.isEmpty() && !card.optString("where_equals").equals(String.valueOf(at(row, where)))) continue;
            for (int v = 0; v < values.length; v++) {
                String text = pick(row, values[v]);
                if (text.isEmpty()) continue;
                String label = card.has("label_path") ? pick(row, labels[v < labels.length ? v : 0]) : "";
                int before = out.size();
                if (as.equals("minutes") && text.matches("\\d{1,3}(\\s*,\\s*\\d{1,3})+")) { // "9, 17, 19"
                    for (String min : text.split(",")) out.add(new Row(label, null, now + Long.parseLong(min.trim()) * 60_000, false));
                } else if (timed(card)) {
                    boolean day = day(text) != Long.MIN_VALUE;
                    long time = day ? day(text) : as.equals("seconds") ? seconds(text, now) : text.matches("\\d{1,4}") ? now + Long.parseLong(text) * 60_000 : time(text, card.optString("zone"));
                    Row due = new Row(label, null, time, day);
                    if (time != Long.MIN_VALUE && !due.over(now - 60_000)) out.add(due);
                } else {
                    String value = as.equals("number") ? number(text, card.optDouble("times", 1)) : as.equals("clock") ? clock(text, card.optString("zone"), now) : text;
                    if (value != null) out.add(new Row(label, withUnit(value, card.optString("unit")), 0, false));
                }
                for (Row r : out.subList(before, out.size())) {
                    r.of = row;
                    r.nth = v;
                }
            }
        }
        if (timed(card)) Collections.sort(out, (a, b) -> Long.compare(a.time, b.time));
        return out.size() > card.optInt("limit", 3) ? new ArrayList<>(out.subList(0, card.optInt("limit", 3))) : out;
    }

    private static final Pattern PART = Pattern.compile("<([^<>]+)>");

    /** The text at a path, or a text with paths in it ("<low>-<high>"); empty if one of them is missing. In quotes it is the text itself. */
    static String pick(Object row, String path) {
        path = path.trim();
        if (path.length() > 1 && path.startsWith("\"") && path.endsWith("\"")) return path.substring(1, path.length() - 1);
        if (!path.contains("<")) return plain(at(row, path));
        Matcher m = PART.matcher(path);
        StringBuilder out = new StringBuilder();
        int from = 0;
        while (m.find()) {
            String v = plain(at(row, m.group(1).trim()));
            if (v.isEmpty()) return "";
            out.append(path, from, m.start()).append(v);
            from = m.end();
        }
        return out.append(path.substring(from)).toString().trim();
    }

    private static String plain(Object o) {
        if (!(o instanceof String || o instanceof Number)) return "";
        String s = String.valueOf(o).replaceAll("[\\s\\p{Cntrl}]+", " ").trim(); // one line, and no longer than a card could show
        return s.length() > 300 ? s.substring(0, 300) : s;
    }

    /** "data.items", "[0].price", "[-1]" for the last one, "*" for all values of an object; empty for the whole answer. */
    static Object at(Object o, String path) {
        for (String k : path.replaceAll("\\[(-?\\d+)\\]", ".$1").split("\\.")) {
            if (k.isEmpty()) continue;
            if (k.equals("*") && o instanceof JSONObject) { // the values of an object, as rows
                JSONArray all = new JSONArray();
                for (java.util.Iterator<String> it = ((JSONObject) o).keys(); it.hasNext(); ) all.put(((JSONObject) o).opt(it.next()));
                o = all;
            } else if (o instanceof JSONObject) o = ((JSONObject) o).opt(k);
            else if (o instanceof JSONArray && k.matches("-\\d{1,6}")) o = ((JSONArray) o).opt(((JSONArray) o).length() + Integer.parseInt(k)); // -1: the last one
            else if (o instanceof JSONArray && k.matches("\\d{1,6}")) o = ((JSONArray) o).opt(Integer.parseInt(k));
            else return null;
            if (o == null || o == JSONObject.NULL) return null;
        }
        return o;
    }

    /** Below zero is a code, not a time: Taiwan's buses write -3 for "the last one has gone". */
    private static long seconds(String s, long now) {
        try {
            double d = Double.parseDouble(s);
            return d < 0 ? Long.MIN_VALUE : now + Math.round(d * 1000);
        } catch (NumberFormatException e) {
            return Long.MIN_VALUE;
        }
    }

    private static String number(String s, double times) {
        try {
            double d = Double.parseDouble(s) * (times == 0 ? 1 : times);
            if (Double.isNaN(d) || Double.isInfinite(d)) return null;
            java.text.NumberFormat f = java.text.NumberFormat.getInstance(Locale.ENGLISH);
            f.setMaximumFractionDigits(Math.abs(d) >= 1000 ? 0 : Math.abs(d) >= 1 ? 2 : 4);
            return f.format(d);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static final Pattern TIME = Pattern.compile(
            "(\\d{4})-?(\\d\\d)-?(\\d\\d)[T ](\\d\\d):?(\\d\\d)(?::?(\\d\\d))?(?:[.,]\\d+)?\\s*(Z|z|[+-]\\d\\d:?\\d\\d)?");

    /** A moment as data write it: ISO with or without a zone (then the card's), seconds or milliseconds since 1970. */
    static long time(String s, String zone) {
        if (s.matches("\\d{9,10}")) return Long.parseLong(s) * 1000;
        if (s.matches("\\d{12,13}")) return Long.parseLong(s);
        Matcher m = TIME.matcher(s);
        if (!m.matches()) return Long.MIN_VALUE;
        String z = m.group(7);
        TimeZone tz = z == null ? TimeZone.getTimeZone(zone == null || zone.isEmpty() ? "UTC" : zone)
                : TimeZone.getTimeZone(z.equalsIgnoreCase("z") ? "UTC" : "GMT" + z);
        Calendar c = new GregorianCalendar(tz, Locale.ROOT);
        c.clear();
        c.set(Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)) - 1, Integer.parseInt(m.group(3)),
                Integer.parseInt(m.group(4)), Integer.parseInt(m.group(5)), m.group(6) == null ? 0 : Integer.parseInt(m.group(6)));
        return c.getTimeInMillis();
    }

    private static final Pattern DAY = Pattern.compile("(\\d{4})-(\\d{1,2})-(\\d{1,2})");

    /** The start of a day written without a time, on the TV's clock: a holiday is the same day everywhere. */
    private static long day(String s) {
        Matcher m = DAY.matcher(s);
        if (!m.matches()) return Long.MIN_VALUE;
        return new GregorianCalendar(Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)) - 1, Integer.parseInt(m.group(3))).getTimeInMillis();
    }

    private static long moment(String s, String zone) {
        long day = day(s);
        return day == Long.MIN_VALUE ? time(s, zone) : day;
    }

    /** How many midnights lie before the start of a day; below 0 once it is over. */
    private static long days(long start, long now) {
        Calendar today = Calendar.getInstance();
        today.setTimeInMillis(now);
        long since = new GregorianCalendar(today.get(Calendar.YEAR), today.get(Calendar.MONTH), today.get(Calendar.DATE)).getTimeInMillis();
        return Math.round((start - since) / 86_400_000d); // a day of 23 or 25 hours counts as one
    }

    /** Only days are counted, or nothing comes in the next three hours: it needn't be asked for every minute. */
    static boolean farOff(List<Row> rows, long now) {
        if (rows == null || rows.isEmpty()) return false;
        for (Row r : rows) if (!r.day && r.time - now <= 180 * 60_000L) return false;
        return true;
    }

    /** How a time of day is written: as the TV's clock is set, 24 hours or 12 ("5:46 PM", "下午5:46"). */
    private static volatile String hours = "HH:mm";
    private static volatile Locale hoursIn = Locale.ROOT;
    private static volatile String language = "en";

    static void hours(String pattern, Locale language) {
        hours = pattern;
        hoursIn = language;
    }

    static void hours(android.content.Context c, String language) { // c in the launcher's language: a TV that was never set goes by it
        Cards.language = language;
        Locale l = Locale.forLanguageTag(language);
        hours(android.text.format.DateFormat.is24HourFormat(c) ? "HH:mm"
                : android.text.format.DateFormat.getBestDateTimePattern(l, "hm").replace('\u202f', ' '), l);
    }

    /** A time of day on the TV's clock, with the date if it isn't today; a time without a zone of its own (a sunset) as it is written. */
    static String clock(String s, String zone, long now) {
        Matcher m = TIME.matcher(s);
        if (m.matches() && m.group(7) == null && !zone.matches("(?i)(UTC|GMT|Etc/).*")) {
            Calendar there = new GregorianCalendar(2000, 0, 1, Integer.parseInt(m.group(4)), Integer.parseInt(m.group(5)));
            return new java.text.SimpleDateFormat(hours, hoursIn).format(there.getTime());
        }
        long t = time(s, zone);
        if (t == Long.MIN_VALUE) return null;
        java.text.SimpleDateFormat day = new java.text.SimpleDateFormat("MM-dd", Locale.ROOT), clock = new java.text.SimpleDateFormat(hours, hoursIn);
        java.util.Date d = new java.util.Date(t);
        return day.format(d).equals(day.format(new java.util.Date(now))) ? clock.format(d) : day.format(d) + " " + clock.format(d);
    }

    /** Minutes, hours and days, written out (one|more, or one|a few|many and whose way of counting that is), and today, in the launcher's language. */
    static String[] units(String language) {
        switch (language) {
            case "zh-TW": return new String[] {"分鐘", "小時", "天", "今天"};
            case "zh-CN": return new String[] {"分钟", "小时", "天", "今天"};
            case "ja": return new String[] {"分", "時間", "日", "今日"};
            case "ko": return new String[] {"분", "시간", "일", "오늘"};
            case "fr": return new String[] {"minute|minutes", "heure|heures", "jour|jours", "aujourd'hui"};
            case "de": return new String[] {"Minute|Minuten", "Stunde|Stunden", "Tag|Tage", "heute"};
            case "es": return new String[] {"minuto|minutos", "hora|horas", "día|días", "hoy"};
            case "pt-BR": return new String[] {"minuto|minutos", "hora|horas", "dia|dias", "hoje"};
            case "it": return new String[] {"minuto|minuti", "ora|ore", "giorno|giorni", "oggi"};
            case "ru": return new String[] {"минута|минуты|минут", "час|часа|часов", "день|дня|дней", "сегодня", "ru"};
            case "id": return new String[] {"menit", "jam", "hari", "hari ini"};
            case "cs": return new String[] {"minuta|minuty|minut", "hodina|hodiny|hodin", "den|dny|dní", "dnes", "cs"};
            case "nl": return new String[] {"minuut|minuten", "uur", "dag|dagen", "vandaag"};
            case "pl": return new String[] {"minuta|minuty|minut", "godzina|godziny|godzin", "dzień|dni|dni", "dziś", "pl"};
            case "vi": return new String[] {"phút", "giờ", "ngày", "hôm nay"};
            case "tr": return new String[] {"dakika", "saat", "gün", "bugün"};
            case "uk": return new String[] {"хвилина|хвилини|хвилин", "година|години|годин", "день|дні|днів", "сьогодні", "ru"};
            case "hi": return new String[] {"मिनट", "घंटा|घंटे", "दिन", "आज"};
            case "th": return new String[] {"นาที", "ชั่วโมง", "วัน", "วันนี้"};
            default: return new String[] {"minute|minutes", "hour|hours", "day|days", "today"};
        }
    }

    static final int MINUTES = 0, HOURS = 1, DAYS = 2;

    /** "1 day", "5 days". Russian and Ukrainian go by the last digits (21 like 1, 22 like 2), Polish only for a few, Czech not at all. */
    static String count(long n, int what, String[] units) {
        String[] f = units[what].split("\\|");
        int form = n == 1 ? 0 : f.length - 1;
        if (f.length == 3) {
            String way = units[4];
            long last = way.equals("cs") ? n : n % 100 / 10 == 1 ? 0 : n % 10;
            if (last >= 2 && last <= 4) form = 1;
            else if (last == 1 && way.equals("ru")) form = 0;
        }
        return n + " " + f[f.length == 1 ? 0 : form];
    }

    /** The lines of a card, label and value: times to the same place share one, "7 · 17 · 19 minutes". */
    static List<String[]> lines(List<Row> rows, long now, String[] units) {
        List<String[]> out = new ArrayList<>();
        for (Row r : rows) {
            String value = shown(r, now, units);
            String[] same = null;
            if (r.value == null) for (String[] l : out) if (l[0].equals(r.label)) same = l;
            if (same == null) out.add(new String[] {r.label, value});
            else same[1] = (minutes(same[1], units) && minutes(value, units) ? same[1].substring(0, same[1].lastIndexOf(' ')) : same[1]) + " · " + value;
        }
        return out;
    }

    private static boolean minutes(String value, String[] units) {
        for (String form : units[MINUTES].split("\\|")) if (value.endsWith(" " + form)) return true;
        return false;
    }

    private static final Pattern MONEY = Pattern.compile("([A-Za-z]{0,3}\\p{Sc}) ?(.*)");

    /** The sign of a currency stands before the number (HK$359, ¥174.33/L), any other unit after it (6.4 °C). */
    static String withUnit(String value, String unit) {
        if (unit.isEmpty()) return value;
        Matcher m = MONEY.matcher(unit);
        if (!m.matches()) return value + " " + unit;
        boolean below = value.startsWith("-");
        String rest = m.group(2);
        return (below ? "-" : "") + m.group(1) + (below ? value.substring(1) : value) + (rest.isEmpty() || rest.startsWith("/") ? "" : " ") + rest;
    }

    /** What a row shows now: "4 minutes", "7 hours", "3 days", "today", or its value. */
    static String shown(Row r, long now, String[] units) {
        if (r.value != null) return r.value;
        if (r.day) return days(r.time, now) <= 0 ? units[3] : count(days(r.time, now), DAYS, units);
        long min = Math.max(0, Math.round((r.time - now) / 60_000d));
        return min > 2880 ? count(min / 1440, DAYS, units) : min > 180 ? count(Math.round(min / 60d), HOURS, units) : count(min, MINUTES, units);
    }

    private Cards() {}
}
