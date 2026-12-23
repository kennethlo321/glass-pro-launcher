package com.glassprolauncher;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.TimeInterpolator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

/**
 * The lights go down behind a tile's menu: a dark layer over the home screen (and its picture or video) and under
 * the menu, with the menu's own tile drawn on top of it at full brightness. The page under it is the real one, so
 * the clock, Now Playing and a video background carry on.
 */
@android.annotation.SuppressLint("ViewConstructor") // only ever made in code
final class PageDim extends View {

    /** How dark the page gets: 70%. */
    private static final int DIM = 0xB3;
    private static final int IN_MS = 200, OUT_MS = 140;

    private final ViewGroup root;
    private final int[] at = new int[2], origin = new int[2];
    /** The menu's tile (its whole cell; the app's name fades out for the menu), and how much smaller its row is drawn. */
    private View cell;
    private float cellScale = 1f;
    /** 0: not there, 1: all of it. */
    private float amount;
    private float target;
    private ValueAnimator fade;

    /** Goes into root right over the page. */
    PageDim(Context context, ViewGroup root, View page) {
        super(context);
        this.root = root;
        setVisibility(GONE);
        root.addView(this, root.indexOfChild(page) + 1,
                new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    void show(View cell, float cellScale, TimeInterpolator ease) {
        if (this.cell != null && this.cell != cell) Tiles.coverName(this.cell, false);
        Tiles.coverName(cell, true);
        this.cell = cell;
        this.cellScale = cellScale;
        setVisibility(VISIBLE);
        invalidate();
        fadeTo(1f, IN_MS, ease);
    }

    /** The apps were laid out again while the menu is open: this is the tile now. */
    void follow(View cell) {
        if (target == 1f && cell != this.cell) {
            if (this.cell != null) Tiles.coverName(this.cell, false);
            Tiles.coverName(cell, true);
            this.cell = cell;
            invalidate();
        }
    }

    /** Another of the tile's menus is about to open: stays as it was, unless that takes longer than ms. */
    void hold(Runnable undim, android.os.Handler main, long ms) {
        if (cell == null) return;
        Tiles.coverName(cell, true);
        fadeTo(1f, IN_MS, new android.view.animation.LinearInterpolator());
        main.postDelayed(undim, ms);
    }

    void hide(TimeInterpolator ease) {
        if (target <= 0f) return;
        if (cell != null) Tiles.coverName(cell, false);
        fadeTo(0f, OUT_MS, ease);
    }

    /** Gone at once (Glass is leaving the screen). */
    void clear() {
        if (fade != null) fade.cancel();
        fade = null;
        target = amount = 0f;
        if (cell != null) Tiles.coverName(cell, false);
        done();
    }

    private void fadeTo(float to, int ms, TimeInterpolator ease) {
        target = to;
        if (fade != null) fade.cancel();
        fade = ValueAnimator.ofFloat(amount, to);
        fade.setDuration(ms);
        fade.setInterpolator(ease);
        fade.addUpdateListener(a -> {
            amount = (float) a.getAnimatedValue();
            invalidate();
        });
        fade.addListener(new AnimatorListenerAdapter() {
            private boolean cancelled;
            @Override public void onAnimationCancel(Animator a) { cancelled = true; }
            @Override public void onAnimationEnd(Animator a) { if (!cancelled && to == 0f) done(); }
        });
        fade.start();
    }

    private void done() {
        setVisibility(GONE);
        cell = null;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (amount <= 0f) return;
        canvas.drawColor(Color.argb(Math.round(DIM * amount), 0, 0, 0));
        // The tile itself, where it is now (its page may be sliding as this fades out): drawn whole all along, so it
        // never darkens. On the GPU this only draws its own drawing once more
        if (cell == null || !cell.isAttachedToWindow()) return;
        cell.getLocationInWindow(at);
        root.getLocationInWindow(origin);
        canvas.save();
        canvas.translate(at[0] - origin[0], at[1] - origin[1]);
        canvas.scale(cellScale, cellScale);
        cell.draw(canvas);
        canvas.restore();
    }
}
