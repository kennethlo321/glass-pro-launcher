package com.glassprolauncher;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.os.Build;
import android.view.View;

import androidx.core.graphics.PathParser;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * The small drawings an AI card may have: an icon before its title, and a line under its number, or a bar in one of five looks. The AI only
 * names the icon and the place of the numbers; all are drawn here, in the launcher's own look.
 */
final class CardArt extends View {

    private static JSONObject icons;

    private final Path icon;
    private final float[] line;
    private final Path path = new Path(), under = new Path();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG), fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float stroke;
    /** How much of a bar is full; below 0: not a bar. */
    private float part = -1;
    /** The look of a bar: "ring", "gauge" (an open ring), "blocks", "level" (water in the whole card), or plain. */
    private String look = "";

    private CardArt(Context context, Path icon, float[] line, int color, boolean shadow) {
        super(context);
        this.icon = icon;
        this.line = line;
        float density = getResources().getDisplayMetrics().density;
        stroke = 2 * density;
        paint.setColor(color);
        // Before Android 9 a drawing's shadow takes the drawing's own colour: a white glow, worse than none
        if (shadow && Build.VERSION.SDK_INT >= 28) paint.setShadowLayer(4 * density, 0, density, 0xB3000000);
        if (line == null) return;
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(stroke);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStrokeCap(Paint.Cap.ROUND);
    }

    /** The icon of that name (assets/web/card-icons.json, which the phone page uses too), or null if there is none. */
    @SuppressLint("RestrictedApi") // the parser of vector drawables; a Path from text is nowhere else before Android 12
    static CardArt icon(Context context, String name, int color, boolean shadow) {
        if (name.isEmpty()) return null;
        try {
            if (icons == null) {
                try (InputStream in = context.getAssets().open("web/card-icons.json")) {
                    icons = new JSONObject(new String(Store.readAll(in, 64 * 1024), StandardCharsets.UTF_8));
                }
            }
            String drawn = icons.optString(name);
            return drawn.isEmpty() ? null : new CardArt(context, PathParser.createPathFromPathData(drawn), null, color, shadow);
        } catch (IOException | JSONException | RuntimeException e) {
            return null; // a card without its icon
        }
    }

    static CardArt line(Context context, float[] points, int color, boolean shadow) {
        return new CardArt(context, null, points, color, shadow);
    }

    static CardArt bar(Context context, String look, float part, int color, boolean shadow) {
        boolean level = look.equals("level");
        CardArt bar = new CardArt(context, null, null, level ? 0x24FFFFFF : color, shadow && !level);
        bar.part = part;
        bar.look = look;
        bar.fill.setColor(level ? 0x1AFFFFFF : 0x38FFFFFF);
        if (dial(look)) {
            for (Paint p : new Paint[] {bar.paint, bar.fill}) {
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeCap(Paint.Cap.ROUND);
            }
        }
        return bar;
    }

    /** A look with room for the value inside. */
    static boolean dial(String look) {
        return look.equals("ring") || look.equals("gauge");
    }

    private void dial(int w, int h) {
        float thick = Math.min(w, h) * 0.085f, in = thick / 2 + stroke / 2;
        paint.setStrokeWidth(thick);
        fill.setStrokeWidth(thick);
        boolean ring = look.equals("ring");
        float from = ring ? -90 : 150, all = ring ? 360 : 240;
        under.addArc(in, in, w - in, h - in, from, all);
        if (part > 0) path.addArc(in, in, w - in, h - in, from, all * part);
    }

    private void blocks(int w, int h) {
        int n = 10, full = part <= 0 ? 0 : Math.max(1, Math.round(part * n));
        float gap = w * 0.025f, each = (w - gap * (n - 1)) / n, round = Math.min(each, h) * 0.28f;
        for (int i = 0; i < n; i++) {
            float x = i * (each + gap);
            (i < full ? path : under).addRoundRect(x, 0, x + each, h, round, round, Path.Direction.CW);
        }
    }

    /** Two still waves, the card's round corners cut out of them. */
    private void level(int w, int h) {
        if (part <= 0) return;
        Path card = new Path();
        float round = 15 * stroke; // 30 dp, as band_bg
        card.addRoundRect(0, 0, w, h, round, round, Path.Direction.CW);
        for (Path wave : new Path[] {under, path}) {
            wave.moveTo(0, h);
            for (int i = 0; i <= 60; i++) {
                double at = i / 60d * w / (55 * stroke) * 2 * Math.PI + (wave == under ? 2.2 : 0); // a wave is 110 dp long
                wave.lineTo(w * i / 60f, h * (1 - part) + 2 * stroke * (float) Math.sin(at));
            }
            wave.lineTo(w, h);
            wave.close();
            wave.op(card, Path.Op.INTERSECT);
        }
    }

    @Override protected void onSizeChanged(int w, int h, int oldW, int oldH) {
        path.reset();
        under.reset();
        if (part >= 0) {
            if (dial(look)) dial(w, h);
            else if (look.equals("blocks")) blocks(w, h);
            else if (look.equals("level")) level(w, h);
            else {
                under.addRoundRect(0, 0, w, h, h / 2f, h / 2f, Path.Direction.CW);
                if (part > 0) path.addRoundRect(0, 0, Math.max(h, w * part), h, h / 2f, h / 2f, Path.Direction.CW); // never less than its round ends
            }
            return;
        }
        if (icon != null) {
            Matrix m = new Matrix();
            m.setScale(w / 24f, h / 24f);
            icon.transform(m, path);
            return;
        }
        float low = line[0], high = line[0];
        for (float v : line) {
            low = Math.min(low, v);
            high = Math.max(high, v);
        }
        // The whole height is at least half a percent of the value: a rate that hardly moves isn't drawn as ups and downs
        float spare = (Math.max(Math.abs(low), Math.abs(high)) * 0.005f - (high - low)) / 2;
        if (spare > 0) {
            low -= spare;
            high += spare;
        }
        for (int i = 0; i < line.length; i++) {
            float x = stroke / 2 + (w - stroke) * i / (line.length - 1);
            float y = high == low ? h / 2f : stroke / 2 + (h - stroke) * (high - line[i]) / (high - low);
            if (i == 0) path.moveTo(x, y);
            else path.lineTo(x, y);
        }
        under.set(path);
        under.lineTo(w - stroke / 2, h);
        under.lineTo(stroke / 2, h);
        under.close();
        fill.setShader(new LinearGradient(0, 0, 0, h, 0x33FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
    }

    @Override protected void onDraw(Canvas canvas) {
        if (icon == null) canvas.drawPath(under, fill);
        canvas.drawPath(path, paint);
    }
}
