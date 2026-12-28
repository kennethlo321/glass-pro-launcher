package com.glassprolauncher;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * The AI cards on the home screen (Cards): a row of glass panels between the clock and the dock. Only to look at: the
 * focus never goes there. Nothing is fetched while they can't be seen.
 *
 * Their frame, whatever the AI or a source puts in it, is as the launcher's other panels: the dock's glass, in line with
 * the clock and the top buttons (HomeActivity.placeCards), one place wide or two, as the user chose, and all of one
 * height, which the owner can change (Advanced.cardsHeight). What is too high for it goes into two columns in a wide card,
 * or is written smaller; only what still doesn't fit is left out, by whole lines. What is lower stands in the middle of
 * the room under the title. A number or a time is never cut; a name that doesn't
 * fit slides once and then rests on its start with "…", as in Now Playing; headlines get two lines, a single sentence four.
 * An icon may stand before the title, a line or a bar under a single value (CardArt); they are the first to go when
 * there is no room. A bar may also be a ring or a gauge around the value (two of them in a wide card), a row of blocks,
 * or water in the whole card.
 */
final class CardsPanel {

    private static final long TICK_MS = 10_000, TIMED_MS = 60_000, SLOW_MS = 10 * 60_000, TV_MS = 30_000, RETRY_MS = 30_000;
    /** Values that couldn't be fetched again for this long are taken off: an old price isn't today's. */
    private static final long STALE_TIMED_MS = 5 * 60_000, STALE_MS = 60 * 60_000;

    private static final int SIDE_DP = 18, SIDE_SMALL_DP = 15, TOP_DP = 14, COLUMNS_GAP_DP = 24;
    /** The line under a number: as high as there is room for. */
    private static final int LINE_DP = 30, LINE_MAX_DP = 72, BLOCKS_DP = 22, BLOCKS_MAX_DP = 38;
    /** The least a ring may measure. */
    private static final int DIAL_DP = 56;
    /** A single value is as large as fits on one line. */
    private static final float[] BIG = {36, 31, 27, 24, 21, 19, 17};
    /** The least a name beside its value gets; with less than that it goes above the value, unless there is no room there either. */
    private static final int NAME_DP = 60, NAME_LEAST_DP = 36;
    /** How much smaller things may be drawn to fit a low card, and the smallest letters (the last size is for four lines in a low square). */
    private static final float[] SCALES = {1f, 0.92f, 0.85f, 0.78f, 0.71f, 0.64f, 0.48f};
    private static final int LETTER_DP = 11, LETTER_LEAST_DP = 10;
    /** What draw() is trying: the size, whether the values stand in two columns, and whether names may be cut short for it. */
    private float scale = 1f;
    private boolean columns, tight;
    private static final class Card {
        JSONObject about;
        LinearLayout panel;
        /** The water behind its values, or null. */
        View behind;
        /** The places it has in the row; 0: there is no room for it just now. */
        int span;
        List<Cards.Row> rows;
        float[] trend;
        Cards.Bar bar;
        long fetchedAt, triedAt;
        boolean busy;
        /** The site said it was asked too often. */
        boolean less;

        /** Counts minutes; one that counts days or many hours needs no more than a price does. */
        boolean quick() {
            return !less && Cards.timed(about) && !Cards.farOff(rows, System.currentTimeMillis());
        }

        /** Its one-line names, those that slid already (once each, not every minute), and until when one slides. */
        final List<MarqueeText> names = new ArrayList<>();
        final java.util.Set<String> slid = new java.util.HashSet<>();
        long slidingUntil;
    }

    private final Activity activity;
    private final Look look;
    final FrameLayout row;
    private final FrameLayout[] places = new FrameLayout[Cards.PLACES];
    private final Handler main = new Handler(Looper.getMainLooper());
    private final ExecutorService net = Executors.newSingleThreadExecutor(r -> new Thread(r, "glass-cards"));
    private final float density;
    private final String[] units;
    private List<Card> cards = new ArrayList<>();
    private boolean started, seen = true;
    /** Not seen now, but soon: their values are kept fresh, so they are there when the dock goes. */
    private boolean soon;
    /** One place's width, the gap between two, the cards' height (all 0 before the first layout) and the places there are. */
    private int width, gap, height, slots = Cards.PLACES;
    /** The first card stands at the right, the next one to the left of it. */
    private boolean fromRight;
    /** The dock is away: the row is down by so much, its cards in the middle of the screen. */
    private boolean away;
    private float slidTo, slidAside;
    /** The room the cards leave in the row. */
    private int free;
    private android.animation.ObjectAnimator slide;

    /** dock: the glass the cards are of, too. */
    CardsPanel(Activity activity, Look look, ViewGroup page, View dock) {
        this.activity = activity;
        this.look = look;
        density = activity.getResources().getDisplayMetrics().density;
        units = Cards.units(Lang.get(activity)); // another language makes a new screen
        row = new FrameLayout(activity);
        row.setClipChildren(false);
        row.setVisibility(View.GONE);
        for (int i = 0; i < places.length; i++) { // the glass knows its panels from the start (Look.addFrostPanel)
            FrameLayout f = places[i] = new FrameLayout(activity);
            f.setBackgroundResource(R.drawable.band_bg);
            f.setVisibility(View.GONE);
            row.addView(f, new FrameLayout.LayoutParams(0, 0, Gravity.TOP | Gravity.LEFT));
            look.addFrostPanelLike(dock, f);
        }
        page.addView(row, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.START));
    }

    private int dp(float v) {
        return Math.round(v * density);
    }

    /** A distance, and letters, at the size being tried. */
    private int sp(float v) {
        return Math.round(v * density * scale);
    }

    private float letters(float dp) {
        return Math.max(Math.min(dp, scale < 0.6f ? LETTER_LEAST_DP : LETTER_DP), dp * scale) * density;
    }

    /** The cards as saved: at the start, and after the phone page changed them. */
    void reload() {
        List<Card> now = new ArrayList<>();
        String language = Lang.get(activity);
        for (JSONObject saved : Cards.load(activity.getFilesDir())) {
            JSONObject about = Cards.worded(saved, language);
            Card c = new Card();
            c.about = about;
            for (Card old : cards) {
                if (!old.about.toString().equals(about.toString())) continue;
                c.rows = old.rows;
                c.trend = old.trend;
                c.bar = old.bar;
                c.fetchedAt = old.fetchedAt;
                c.triedAt = old.triedAt;
                c.less = old.less;
            }
            now.add(c);
        }
        cards = now;
        for (int i = 0; i < places.length; i++) {
            places[i].removeAllViews();
            if (i >= cards.size()) continue;
            LinearLayout panel = cards.get(i).panel = new LinearLayout(activity);
            panel.setOrientation(LinearLayout.VERTICAL);
            places[i].addView(panel);
        }
        spread();
        tick.run();
    }

    boolean isEmpty() {
        return cards.isEmpty();
    }

    /** Each card its places, from the side of the clock. */
    private void spread() {
        List<JSONObject> about = new ArrayList<>();
        for (Card c : cards) about.add(c.about);
        int[] spans = Cards.spans(about, slots);
        row.setVisibility(cards.isEmpty() || height <= 0 ? View.GONE : View.VISIBLE);
        int from = 0, all = slots * width + (slots - 1) * gap;
        for (int i = 0; i < places.length; i++) {
            int span = i < spans.length ? spans[i] : 0;
            places[i].setVisibility(span > 0 ? View.VISIBLE : View.GONE);
            if (span == 0) {
                if (i < spans.length) cards.get(i).span = 0;
                continue;
            }
            cards.get(i).span = span;
            FrameLayout.LayoutParams p = (FrameLayout.LayoutParams) places[i].getLayoutParams();
            int w = span * width + (span - 1) * gap, margin = fromRight ? all - from - w : from;
            from += w + gap;
            if (p.width != w || p.height != height || p.leftMargin != margin) {
                p.width = w;
                p.height = height;
                p.leftMargin = margin;
                places[i].setLayoutParams(p);
                cards.get(i).slidingUntil = 0; // laid out anew, even with a name on the move
            }
            draw(cards.get(i));
        }
        free = from == 0 ? 0 : all - from + gap;
        if (away) slideTo(true, slidTo, 0, null); // one more or one less: still in the middle
    }

    /** Where the row starts, how wide a place is, the gap between two, how high the cards are, how many places fit, and at which end the first is. */
    void place(int left, int top, int width, int gap, int height, int slots, boolean fromRight) {
        FrameLayout.LayoutParams p = (FrameLayout.LayoutParams) row.getLayoutParams();
        if (p.leftMargin != left || p.topMargin != top) {
            p.gravity = Gravity.TOP | Gravity.LEFT;
            p.leftMargin = left;
            p.topMargin = top;
            row.setLayoutParams(p);
        }
        if (this.width == width && this.gap == gap && this.height == height && this.slots == slots && this.fromRight == fromRight) return;
        this.width = width;
        this.gap = gap;
        this.height = height;
        this.slots = slots;
        this.fromRight = fromRight;
        spread();
        tick.run();
    }

    /** Down to where the dock was, by so many pixels, and to the middle of the screen, however many cards there are; or back. */
    void slideTo(boolean away, float down, long ms, android.animation.TimeInterpolator ease) {
        this.away = away;
        float aside = away ? Math.round((fromRight ? -free : free) / 2f) : 0; // the row itself is in the middle
        if (slidTo == down && slidAside == aside) return;
        slidTo = down;
        slidAside = aside;
        if (slide != null) slide.cancel();
        if (ms <= 0) {
            row.setTranslationX(aside);
            row.setTranslationY(down);
            look.invalidateFrost();
            return;
        }
        slide = android.animation.ObjectAnimator.ofPropertyValuesHolder(row,
                android.animation.PropertyValuesHolder.ofFloat(View.TRANSLATION_X, aside),
                android.animation.PropertyValuesHolder.ofFloat(View.TRANSLATION_Y, down));
        slide.setDuration(ms);
        slide.setInterpolator(ease);
        slide.addUpdateListener(a -> look.invalidateFrost()); // the glass shows what is behind its new place
        slide.start();
    }

    /** Away under a menu, and wherever else they would be in the way; nothing is fetched meanwhile. */
    void setSeen(boolean seen, boolean soon, long ms) {
        boolean fetch = soon && !this.soon;
        this.soon = soon;
        if (this.seen == seen) {
            if (fetch) tick.run();
            return;
        }
        this.seen = seen;
        row.animate().cancel();
        row.animate().alpha(seen ? 1f : 0f).setDuration(ms).start();
        for (Card c : cards) {
            if (seen) slide(c);
            else for (MarqueeText name : c.names) name.stop();
        }
        if (seen || soon) tick.run();
    }

    void start() {
        started = true;
        for (Card c : cards) slide(c);
        tick.run();
    }

    void stop() {
        started = false;
        main.removeCallbacks(tick);
    }

    void destroy() {
        stop();
        if (slide != null) slide.cancel();
        net.shutdownNow();
    }

    private final Runnable tick = new Runnable() {
        @Override public void run() {
            main.removeCallbacks(this);
            if (!started || !seen && !soon || height <= 0 || cards.isEmpty()) return;
            long now = System.currentTimeMillis();
            for (Card c : cards) {
                if (c.span == 0) continue;
                long every = Cards.ofTv(c.about) ? TV_MS : c.quick() ? TIMED_MS : SLOW_MS;
                boolean due = now - c.fetchedAt >= every || now < c.fetchedAt; // or the clock was set back
                if (due && !c.busy && Math.abs(now - c.triedAt) >= (c.less ? SLOW_MS : RETRY_MS)) fetch(c, now);
                draw(c);
            }
            main.postDelayed(this, TICK_MS);
        }
    };

    private void fetch(Card c, long now) {
        c.busy = true;
        c.triedAt = now;
        Cards.hours(activity, Lang.get(activity)); // the owner may have changed it since
        net.execute(() -> {
            Cards.Values values = null;
            boolean tooOften = false;
            try {
                values = Cards.run(c.about, System.currentTimeMillis(), activity);
            } catch (IOException | RuntimeException | OutOfMemoryError e) {
                tooOften = e instanceof Cards.TooOften;
                android.util.Log.w("CardsPanel", "not fetched: " + e.getClass().getSimpleName());
            }
            Cards.Values got = values;
            boolean less = tooOften;
            main.post(() -> {
                c.busy = false;
                c.less |= less;
                if (got == null) return; // the last values stay for a while
                c.rows = got.rows;
                c.trend = got.trend;
                c.bar = got.bar;
                c.fetchedAt = System.currentTimeMillis();
                if (cards.contains(c)) draw(c);
            });
        });
    }

    private void draw(Card c) {
        if (c.panel == null || c.span == 0 || height <= 0 || SystemClock.uptimeMillis() < c.slidingUntil) return; // a name on the move: at the next tick
        long now = System.currentTimeMillis();
        boolean timed = Cards.timed(c.about);
        List<Cards.Row> rows = new ArrayList<>();
        if (c.rows != null && now - c.fetchedAt < (c.quick() ? STALE_TIMED_MS : STALE_MS)) {
            for (Cards.Row r : c.rows) if (!r.over(now - 45_000)) rows.add(r);
        }
        List<String[]> lines = Cards.lines(rows, now, units);
        StringBuilder is = new StringBuilder(c.about.optString("title"));
        for (String[] l : lines) is.append('\n').append(l[0]).append('\t').append(l[1]);
        int across = c.span * width + (c.span - 1) * gap, side = dp(across < dp(160) ? SIDE_SMALL_DP : SIDE_DP);
        is.append(look.clear()).append(look.frost()).append(across).append('x').append(height).append(java.util.Arrays.hashCode(c.trend));
        float part = c.bar == null ? -1 : c.bar.part(now);
        is.append(Math.round(part * 200));
        for (Cards.Row r : rows) if (r.bar != null) is.append(' ').append(Math.round(r.bar.part(now) * 200));
        if (is.toString().equals(c.panel.getTag())) return;
        c.panel.setTag(is.toString());
        boolean fits = false;
        tight = false;
        for (int i = 0; i < SCALES.length * 2 && !fits; i++) {
            scale = SCALES[i / 2];
            columns = i % 2 == 1;
            fits = (!columns || c.span > 1 && lines.size() > 1) && fill(c, rows, lines, now, part, across, side);
        }
        if (!fits) { // the smallest, with names cut short; without its last lines if even that is too high
            tight = true;
            columns = c.span > 1 && lines.size() > 1;
            fill(c, rows, lines, now, part, across, side);
        }
        c.panel.post(() -> slide(c)); // once it is laid out
    }

    /** Fills the card in the way being tried; false: it doesn't fit like that. */
    private boolean fill(Card c, List<Cards.Row> rows, List<String[]> lines, long now, float part, int across, int side) {
        boolean timed = Cards.timed(c.about);
        int wide = across - 2 * side;
        c.panel.removeAllViews();
        c.names.clear();
        if (c.behind != null) ((ViewGroup) c.panel.getParent()).removeView(c.behind);
        c.behind = null;
        String shape = c.about.optString("bar_look");
        boolean shadow = look.clear() || look.frost();
        c.panel.setPadding(side, sp(TOP_DP), side, sp(TOP_DP));
        View line = null;
        int lineLeast = LINE_DP, lineMost = LINE_MAX_DP;
        TextView title = name(c, c.about.optString("title"), 13, 0xB8FFFFFF, 500);
        View icon = CardArt.icon(activity, c.about.optString("icon"), 0xB8FFFFFF, look.clear() || look.frost());
        if (icon == null) {
            c.panel.addView(title);
        } else {
            LinearLayout head = new LinearLayout(activity);
            head.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(sp(15), sp(15));
            p.setMarginEnd(sp(6));
            head.addView(icon, p);
            head.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            c.panel.addView(head);
        }
        View dials = timed || !CardArt.dial(shape) ? null : dials(c, rows, now, shape, wide, height - tall(c, across) - sp(8));
        if (dials == row) return false;
        if (dials != null) {
            c.panel.addView(dials, under(8));
        } else if (lines.isEmpty()) {
            c.panel.addView(middle(text("–", 26, 0x99FFFFFF, 400)), under(4));
        } else if (lines.size() == 1) { // one value: large, a sentence smaller and on more lines
            String label = lines.get(0)[0], value = lines.get(0)[1];
            float size = 17;
            for (float s : BIG) {
                if (width(value, s, 500) > wide) continue;
                size = s;
                break;
            }
            boolean sentence = !timed && value.length() > 16 || width(value, size, 500) > wide;
            boolean drawn = !timed && !sentence && c.trend != null; // the line fills the card: its number stays at the left
            TextView only = sentence ? wrapped(value, 4) : text(value, size, 0xF2FFFFFF, 500);
            c.panel.addView(drawn ? only : middle(only), under(sentence ? 5 : 3));
            if (Cards.named(c.about, label, c.trend != null || part >= 0)) {
                TextView of = name(c, label, 13, 0xB8FFFFFF, 400);
                c.panel.addView(drawn ? of : middle(of), under(3));
            }
            if (drawn) {
                LinearLayout.LayoutParams p = under(8);
                p.height = sp(LINE_DP);
                line = CardArt.line(activity, c.trend, 0xD9FFFFFF, look.clear() || look.frost());
                c.panel.addView(line, p);
            } else if (part >= 0 && shape.equals("level")) {
                c.behind = CardArt.bar(activity, shape, part, 0, false);
                ((ViewGroup) c.panel.getParent()).addView(c.behind, 0);
            } else if (part >= 0 && !sentence) {
                boolean blocks = shape.equals("blocks");
                LinearLayout.LayoutParams p = under(10);
                p.height = sp(blocks ? BLOCKS_DP : 6);
                View bar = CardArt.bar(activity, shape, part, 0xD9FFFFFF, shadow);
                c.panel.addView(bar, p);
                if (blocks) {
                    line = bar;
                    lineLeast = BLOCKS_DP;
                    lineMost = BLOCKS_MAX_DP;
                }
            }
        } else if (columns) {
            LinearLayout both = new LinearLayout(activity);
            int cell = (wide - dp(COLUMNS_GAP_DP)) / 2, half = (lines.size() + 1) / 2;
            for (int from = 0; from < lines.size(); from += half) {
                LinearLayout column = new LinearLayout(activity);
                column.setOrientation(LinearLayout.VERTICAL);
                for (String[] l : lines.subList(from, Math.min(lines.size(), from + half))) {
                    if (!tight && (l[0].isEmpty() || width(l[1], 17, 500) + dp(12) + width(l[0], 15, 400) > cell)) return false;
                    column.addView(l[0].isEmpty() ? wrapped(l[1], 2) : pair(c, l, cell), under(6));
                }
                LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(cell, ViewGroup.LayoutParams.WRAP_CONTENT);
                p.leftMargin = from == 0 ? 0 : dp(COLUMNS_GAP_DP);
                both.addView(column, p);
            }
            c.panel.addView(both, under(0));
        } else {
            boolean headlines = false; // one that needs two lines makes them all as small
            for (String[] l : lines) headlines |= l[0].isEmpty() && width(l[1], 17, 500) > wide;
            for (String[] l : lines) {
                float needs = width(l[1], 17, 500);
                TextView value = needs > wide || headlines && l[0].isEmpty() ? wrapped(l[1], 2) : text(l[1], 17, 0xF2FFFFFF, 500);
                if (l[0].isEmpty()) {
                    c.panel.addView(value, under(6));
                    continue;
                }
                c.panel.addView(pair(c, l, wide), under(6));
            }
        }
        int spare = height - tall(c, across);
        if (spare < 0 && !tight) return false;
        while (spare < 0 && c.panel.getChildCount() > 2) { // too tall: without its last lines
            c.panel.removeViewAt(c.panel.getChildCount() - 1);
            spare = height - tall(c, across);
        }
        if (line != null && spare > 0) {
            int more = Math.min(dp(lineMost) - sp(lineLeast), spare);
            line.getLayoutParams().height = sp(lineLeast) + more;
            line.requestLayout();
            spare -= more;
        }
        if (spare > 0 && c.panel.getChildCount() > 1) ((LinearLayout.LayoutParams) c.panel.getChildAt(1).getLayoutParams()).topMargin += spare / 2;
        return true;
    }

    /** A name and its value in so much room: side by side, or the name above. */
    private LinearLayout pair(Card c, String[] l, int room) {
        LinearLayout pair = new LinearLayout(activity);
        float needs = width(l[1], 17, 500);
        TextView value = needs > room ? wrapped(l[1], 2) : text(l[1], 17, 0xF2FFFFFF, 500);
        if (needs <= room - dp(12 + (tight ? NAME_LEAST_DP : NAME_DP)) || needs + dp(12) + width(l[0], 15, 400) <= room) {
            pair.setGravity(Gravity.CENTER_VERTICAL);
            pair.addView(name(c, l[0], 15, 0xD9FFFFFF, 400), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            p.setMarginStart(dp(12));
            pair.addView(value, p);
        } else {
            pair.setOrientation(LinearLayout.VERTICAL);
            pair.addView(name(c, l[0], 13, 0xB8FFFFFF, 400), under(0));
            pair.addView(value, under(1));
        }
        return pair;
    }

    /**
     * The values, each in a ring or a gauge of its own: one in a square card, one or two in a wide one. Null if they
     * can't be shown that way; the row itself (never shown in it) if there is only not enough room at this size.
     */
    private View dials(Card c, List<Cards.Row> rows, long now, String shape, int wide, int high) {
        int n = rows.size();
        if (n == 0 || n > c.span) return null;
        int cell = wide / n, size = Math.min(high, c.span > 1 ? cell / 2 : cell);
        boolean beside = c.span > 1, alone = beside && n == 1; // alone in a wide card: the value large, next to it
        LinearLayout all = new LinearLayout(activity);
        for (Cards.Row r : rows) if (r.bar == null || r.value == null) return null;
        if (size < sp(DIAL_DP)) return tight ? null : row;
        for (Cards.Row r : rows) {
            FrameLayout dial = new FrameLayout(activity);
            dial.addView(CardArt.bar(activity, shape, r.bar.part(now), 0xD9FFFFFF, look.clear() || look.frost()));
            TextView value = alone ? largest(r.value, wide - size - dp(16)) : inside(r.value, size * 0.68f);
            if (value == null) return null;
            LinearLayout one = new LinearLayout(activity);
            one.setGravity(beside ? Gravity.CENTER_VERTICAL : Gravity.CENTER);
            one.addView(dial, new LinearLayout.LayoutParams(size, size));
            if (!alone) dial.addView(value, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
            if (beside) {
                TextView next = value;
                if (!alone) {
                    next = styled(new TextView(activity), 13, 0xB8FFFFFF, 400);
                    next.setSingleLine(false);
                    next.setMaxLines(3);
                    next.setText(r.label);
                }
                LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                p.setMarginStart(dp(alone ? 16 : 10));
                one.addView(next, p);
            }
            all.addView(one, new LinearLayout.LayoutParams(0, size, 1f));
        }
        return all;
    }

    private static TextView middle(TextView v) {
        v.setGravity(Gravity.CENTER_HORIZONTAL);
        return v;
    }

    private TextView largest(String value, float wide) {
        for (float s : BIG) if (width(value, s, 500) <= wide) return text(value, s, 0xF2FFFFFF, 500);
        return null;
    }

    /** A value inside a ring: the number, and its unit small under it; null if it is too long for that. */
    private TextView inside(String value, float wide) {
        int cut = value.indexOf(' ');
        boolean unit = cut > 0 && cut == value.lastIndexOf(' ') && value.length() - cut <= 5;
        String number = unit ? value.substring(0, cut) : value;
        int small = dp(tight || scale < 0.8f ? 9 : LETTER_DP);
        for (float s : new float[] {27, 24, 21, 19, 17, 15, 13}) {
            if (width(number, s, 500) > wide || unit && s > 13 && letters(s) + small > wide * 0.9f) continue;
            TextView v = text(number, s, 0xF2FFFFFF, 500);
            v.setGravity(Gravity.CENTER);
            if (unit) {
                android.text.SpannableString both = new android.text.SpannableString(number + "\n" + value.substring(cut + 1));
                both.setSpan(new android.text.style.AbsoluteSizeSpan(small), number.length() + 1, both.length(), 0);
                v.setSingleLine(false);
                v.setText(both);
            }
            return v;
        }
        return null;
    }

    private static int tall(Card c, int across) {
        c.panel.measure(View.MeasureSpec.makeMeasureSpec(across, View.MeasureSpec.EXACTLY), View.MeasureSpec.UNSPECIFIED);
        return c.panel.getMeasuredHeight();
    }

    /** The names that don't fit slide once, so the whole of them can be read; one that did already stays still. */
    private void slide(Card c) {
        if (!started || !seen || c.span == 0 || c.rows == null) return; // its values first
        long longest = 0;
        for (MarqueeText name : c.names) {
            long takes = name.getWidth() == 0 || !name.isAttachedToWindow() ? 0 : name.runTime(name.getWidth());
            if (takes == 0 || !c.slid.add(name.getText().toString())) continue;
            name.runOnce();
            longest = Math.max(longest, takes);
        }
        if (longest > 0) c.slidingUntil = SystemClock.uptimeMillis() + longest;
    }

    private LinearLayout.LayoutParams under(int gap) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p.topMargin = sp(gap);
        return p;
    }

    private TextView text(String s, float dp, int color, int weight) {
        TextView v = styled(new TextView(activity), dp, color, weight);
        if (android.os.Build.VERSION.SDK_INT >= 28 && s.codePoints().anyMatch(Character::isIdeographic)) {
            v.setFallbackLineSpacing(false); // a Chinese unit doesn't push the number lower than on the card beside it
        }
        v.setText(s);
        return v;
    }

    /** A name on one line, which slides once if it doesn't fit. */
    private TextView name(Card c, String s, float dp, int color, int weight) {
        MarqueeText v = new MarqueeText(activity, null);
        styled(v, dp, color, weight);
        v.setTexts(s, s);
        c.names.add(v);
        return v;
    }

    /** Words over several lines. */
    private TextView wrapped(String s, int lines) {
        TextView v = text(s, 15, 0xF2FFFFFF, 500);
        v.setSingleLine(false);
        v.setMaxLines(lines);
        return v;
    }

    private final android.graphics.Paint ruler = new android.graphics.Paint();

    private float width(String s, float dp, int weight) {
        ruler.setTextSize(letters(dp));
        ruler.setTypeface(Fonts.system(weight));
        return (float) Math.ceil(ruler.measureText(s));
    }

    private TextView styled(TextView v, float dp, int color, int weight) {
        v.setTextSize(TypedValue.COMPLEX_UNIT_PX, letters(dp));
        v.setTextColor(color);
        v.setTypeface(Fonts.system(weight));
        v.setIncludeFontPadding(false);
        v.setSingleLine(true);
        v.setEllipsize(TextUtils.TruncateAt.END);
        if (look.clear() || look.frost()) v.setShadowLayer(dp(4), 0, dp(1), 0xB3000000);
        return v;
    }
}
