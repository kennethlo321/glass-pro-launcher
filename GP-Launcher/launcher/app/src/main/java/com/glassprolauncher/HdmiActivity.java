package com.glassprolauncher;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.media.AudioManager;
import android.media.tv.TvContract;
import android.media.tv.TvInputManager;
import android.media.tv.TvView;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.io.IOException;

/**
 * One of the TV's HDMI ports, shown by Glass itself: no adb and no VPN, and Back or Home is the way back. (The TV's own
 * input screen can't be opened from another app on Fire TV, and Back doesn't leave it.) When what's plugged in is
 * switched off, the home screen comes back by itself; a port with nothing on it yet waits for it to be switched on.
 */
public class HdmiActivity extends Activity {

    private static final String ID = "id", NAME = "name", TEST = "test";
    /** How long the picture may be gone (a console changing resolution) before the home screen comes back. */
    private static final long LOST_MS = 10_000;
    /** The same when there never was one: time to find the controller and switch the console on. */
    private static final long NEVER_MS = 3 * 60_000;
    private static final long HINT_MS = 4000;
    /** How long the TV may say nothing at all, and how much longer (once) after it says it's still tuning. */
    private static final long ANSWER_MS = 8000, TUNING_MS = 10_000;

    /** The one with a picture from an HDMI port on screen, or null. */
    private static volatile HdmiActivity active;

    private final Handler main = new Handler(Looper.getMainLooper());
    private TvView tv;
    private TextView words;
    private String name;
    /** The phone page's question this try answers (WebApi.HDMI_RESULT), or null when it's no try. */
    private String test;
    private boolean picture;
    private boolean started;
    /** Nothing but "still tuning" may have come from the TV yet, and it hasn't had the extra time for that. */
    private boolean mayWait;
    private final Runnable noAnswer = this::noAnswer;
    /** The way back is said until then (uptime). */
    private long hintUntil;

    /** A picture is on screen: no koi pond over someone's game (HomeButtonService.busy). */
    static boolean playing() {
        return active != null;
    }

    static void open(Context context, HdmiInputs.Input input) {
        context.startActivity(intent(context, input));
    }

    /** Opens the port for a moment, comes back, and leaves for the phone page whether the TV let it. */
    static void test(Context context, HdmiInputs.Input input, String question) {
        context.startActivity(intent(context, input).putExtra(TEST, question));
    }

    private static Intent intent(Context context, HdmiInputs.Input input) {
        return new Intent(context, HdmiActivity.class).putExtra(ID, input.id).putExtra(NAME, input.shown());
    }

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(Lang.wrap(base));
    }

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        asked();
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);
        tv = new TvView(this);
        tv.setCallback(callback);
        root.addView(tv, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        words = new TextView(this);
        words.setTextColor(Color.WHITE);
        words.setTextSize(18);
        words.setTypeface(Fonts.outfit(this, 400));
        words.setGravity(Gravity.CENTER);
        float dp = getResources().getDisplayMetrics().density;
        words.setPadding(Math.round(22 * dp), Math.round(12 * dp), Math.round(22 * dp), Math.round(12 * dp));
        android.graphics.drawable.GradientDrawable pill = new android.graphics.drawable.GradientDrawable();
        pill.setColor(0xB3141417);
        pill.setCornerRadius(28 * dp);
        words.setBackground(pill);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        lp.bottomMargin = Math.round(48 * dp);
        root.addView(words, lp);
        setContentView(root);
    }

    private void asked() {
        name = getIntent().getStringExtra(NAME);
        test = getIntent().getStringExtra(TEST);
    }

    /** Another port (or a try) while this one is in front: the same screen changes over. */
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if (test != null) answer(false, "");
        setIntent(intent);
        asked();
        if (!started) return; // the TV was off: onStart is next
        close();
        tune();
    }

    @Override
    protected void onStart() {
        super.onStart();
        started = true;
        tune();
    }

    private void tune() {
        picture = false;
        hintUntil = 0;
        String id = getIntent().getStringExtra(ID);
        hint();
        AudioManager audio = getSystemService(AudioManager.class); // music from another app makes way
        if (audio != null && test == null) audio.requestAudioFocus(focus, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN);
        mayWait = true;
        main.postDelayed(noAnswer, ANSWER_MS);
        try {
            tv.setStreamVolume(1f);
            tv.tune(id, TvContract.buildChannelUriForPassthroughInput(id));
        } catch (RuntimeException e) {
            refused();
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        started = false;
        close();
        // Left with Home or for another app: over. The TV switched off: the port is back when it's switched on
        PowerManager power = getSystemService(PowerManager.class);
        if (power == null || power.isInteractive()) finish();
    }

    private void close() {
        settled();
        setPlaying(false);
        tv.reset();
        AudioManager audio = getSystemService(AudioManager.class);
        if (audio != null) audio.abandonAudioFocus(focus);
    }

    /** Nothing is waited for any more. */
    private void settled() {
        mayWait = false;
        main.removeCallbacksAndMessages(null);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (test != null) answer(false, ""); // closed before the TV had said anything: not known, so nothing is kept
    }

    private final AudioManager.OnAudioFocusChangeListener focus = change -> { };

    private final TvView.TvInputCallback callback = new TvView.TvInputCallback() {
        @Override public void onVideoAvailable(String id) {
            if (tested(true)) return;
            settled();
            if (!picture) hintUntil = 0; // from the first picture on, long enough to be read
            picture = true;
            setPlaying(true);
            hint(); // some TVs say this twice
        }

        @Override public void onVideoUnavailable(String id, int reason) {
            if (reason == TvInputManager.VIDEO_UNAVAILABLE_REASON_TUNING) { // still opening
                if (!mayWait) return;
                mayWait = false;
                main.removeCallbacks(noAnswer);
                main.postDelayed(noAnswer, TUNING_MS);
                return;
            }
            if (tested(true)) return; // it let us in; there just is nothing switched on
            settled();
            setPlaying(false);
            say(getString(R.string.hdmi_no_signal, name), 0);
            main.postDelayed(HdmiActivity.this::finish, picture ? LOST_MS : NEVER_MS);
        }

        @Override public void onConnectionFailed(String id) {
            refused();
        }

        @Override public void onDisconnected(String id) { // the TV's input service stopped
            if (test == null) finish();
        }
    };

    /** Not a word from the TV about this port. It may only be slow, so a try keeps nothing: the phone can ask again. */
    private void noAnswer() {
        if (picture) return;
        if (test == null) {
            refused();
            return;
        }
        answer(false, ""); // the phone page has its own words for it
        finish();
    }

    /** The TV said no. */
    private void refused() {
        if (tested(false)) return;
        say(getString(R.string.notice_hdmi_failed, name), 0);
        settled();
        main.postDelayed(this::finish, HINT_MS);
    }

    /** True when this was only a try: it's answered and over. */
    private boolean tested(boolean works) {
        if (test == null) return false;
        try {
            HdmiInputs.setWorks(getFilesDir(), works);
            answer(works, works ? "" : getString(R.string.hdmi_unsupported));
        } catch (IOException e) {
            answer(false, getString(R.string.notice_adb_failed, e.getMessage()));
        }
        finish();
        return true;
    }

    private void answer(boolean works, String message) {
        PhoneCommandDispatcher.writeAnswer(this, WebApi.HDMI_RESULT, test, works, message);
        test = null;
    }

    private void setPlaying(boolean on) {
        if (on) active = this;
        else if (active == this) active = null; // not another one's that has started since
        if (on) getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }

    /** Which port this is, and the way back, for HINT_MS. */
    private void hint() {
        long now = SystemClock.uptimeMillis();
        if (hintUntil == 0) hintUntil = now + HINT_MS;
        if (now < hintUntil) say(getString(R.string.hdmi_hint, name), hintUntil - now);
        else words.setVisibility(View.GONE);
    }

    /** forMs 0: until something else is said. */
    private void say(String text, long forMs) {
        words.setText(text);
        words.setVisibility(View.VISIBLE);
        if (forMs > 0) main.postDelayed(() -> words.setVisibility(View.GONE), forMs);
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        if (event.getKeyCode() == KeyEvent.KEYCODE_BACK) {
            if (event.getAction() == KeyEvent.ACTION_UP && !event.isCanceled()) finish();
            return true;
        }
        return super.dispatchKeyEvent(event);
    }
}
