package com.sinux.tvhome;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.hardware.display.DisplayManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.provider.Settings;
import android.util.Log;
import android.view.Display;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;

/**
 * The SINUX intro: black, then the mark fades and scales in while a line grows under it, it holds,
 * and everything fades away. It plays on a cold start and every time the TV wakes from standby.
 *
 * <p>Waking is the hard part. The intro is armed (black, empty) when the screen goes off, so the
 * first picture after a wake is black rather than the app underneath. It starts counting when the
 * screen is back on, then stays black for {@link #HOLD_WAKE} ms while the panel and its backlight
 * come up (on the Xiaomi A Pro 32 the picture appears about half a second after Android turns the
 * screen on). Its clock only moves on drawn frames, at most {@link #MAX_STEP} ms per frame, so a busy
 * wake can slow it down but can never skip it ahead. A key pressed after the screen came on skips
 * it; the power press that woke the TV doesn't.
 *
 * <p>With the "display over other apps" permission it gets a window of its own, so it plays over
 * whatever app the TV wakes into; without it, it plays inside the home screen.
 */
final class Intro extends View implements DisplayManager.DisplayListener {

    interface Done {
        void done(Intro intro);
    }

    static final String TAG = "TVHome";
    /** Black after the screen comes on and before the mark appears. */
    static final int HOLD_WAKE = 900, HOLD_START = 150;
    // The timeline once the hold is over, in ms: mark in, line in, hold the logo, fade out.
    private static final int MARK_IN = 650, LINE_FROM = 220, LINE_IN = 680, FADE_AT = 1900, FADE = 500,
            TOTAL = FADE_AT + FADE, SKIP = 180, MAX_STEP = 40;
    private static final int IDLE = 0, ARMED = 1, HOLD = 2, RUN = 3, SKIPPING = 4;

    private final float s;
    private final Done done;
    private final Paint bg = new Paint(), mark = new Paint(Paint.ANTI_ALIAS_FLAG), line = new Paint();
    private final Rect markBox = new Rect();
    private final PowerManager power;
    private final DisplayManager displays;
    private final Handler main = new Handler(Looper.getMainLooper());
    private WindowManager wm;
    private int state = IDLE, hold;
    private String why = "";
    private long onAt, holdUntil, lastFrame, keysFrom, skipAt;
    private float t, skipFrom = 1f;
    private boolean listening, loggedFull;

    Intro(Context c, float scale, Done done) {
        super(c);
        s = scale;
        this.done = done;
        bg.setColor(0xFF070A12);
        mark.setColor(0xFFFFFFFF);
        mark.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        mark.setTextSize(46 * s);
        mark.setLetterSpacing(.5f);
        mark.setTextAlign(Paint.Align.CENTER);
        mark.getTextBounds("SINUX", 0, 5, markBox);
        line.setColor(0xFF9AA3B5);
        power = (PowerManager) c.getSystemService(Context.POWER_SERVICE);
        displays = (DisplayManager) c.getSystemService(Context.DISPLAY_SERVICE);
        setVisibility(GONE);
    }

    /** A window of its own over every app, or null when the TV doesn't allow it. */
    static Intro overApps(Context c, float scale, Done done) {
        Context app = c.getApplicationContext();
        if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(app)) return null;
        WindowManager wm = (WindowManager) app.getSystemService(Context.WINDOW_SERVICE);
        if (wm == null) return null;
        Intro v = new Intro(app, scale, done);
        v.setFocusable(true);
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(-1, -1,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                        | WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
                PixelFormat.TRANSLUCENT);
        lp.setTitle("TV Home intro");
        lp.windowAnimations = 0;
        try {
            wm.addView(v, lp);
        } catch (RuntimeException e) {
            Log.w(TAG, "intro: can't draw over other apps (" + e + "), playing on the home screen only");
            return null;
        }
        v.wm = wm;
        return v;
    }

    /** Black and waiting: starts once the screen is on, then holds black for holdMs. */
    void arm(int holdMs, String reason) {
        main.removeCallbacksAndMessages(null);
        hold = holdMs;
        why = reason;
        t = 0;
        skipFrom = 1f;
        loggedFull = false;
        state = ARMED;
        setVisibility(VISIBLE);
        if (!listening && displays != null) {
            displays.registerDisplayListener(this, main);
            listening = true;
        }
        Log.i(TAG, "intro: armed (" + why + ")");
        invalidate();
        // The first frame drawn with the screen on starts it; this catches a screen that is already on.
        main.postDelayed(this::invalidate, 50);
    }

    /** The screen came back on (SCREEN_ON): check again, and start anyway if the display never says ON. */
    void wake() {
        if (state != ARMED) return;
        invalidate();
        main.postDelayed(() -> {
            if (state == ARMED && (power == null || power.isInteractive())) {
                Log.i(TAG, "intro: display state not ON after 2.5 s, starting anyway");
                begin(SystemClock.uptimeMillis());
                invalidate();
            }
        }, 2500);
    }

    boolean active() {
        return state != IDLE;
    }

    /** Take the window away (the activity is going). */
    /** Stop it now: take its window away, or hide it in the home screen. */
    void remove() {
        state = IDLE;
        main.removeCallbacksAndMessages(null);
        stopListening();
        if (wm != null) {
            try {
                wm.removeView(this);
            } catch (RuntimeException ignored) {
            }
            wm = null;
        } else {
            setVisibility(GONE);
        }
    }

    boolean ownWindow() {
        return wm != null;
    }

    private boolean screenOn() {
        Display d = getDisplay();
        int st = d == null ? Display.STATE_ON : d.getState();
        boolean lit = st != Display.STATE_OFF && st != Display.STATE_DOZE && st != Display.STATE_DOZE_SUSPEND
                && st != Display.STATE_ON_SUSPEND;
        return lit && (power == null || power.isInteractive());
    }

    /** The screen is on: hold black, then play. A watchdog makes sure it can never stay up. */
    private void begin(long now) {
        state = HOLD;
        onAt = now;
        keysFrom = now;
        holdUntil = now + hold;
        Log.i(TAG, "intro: screen on, black for " + hold + " ms (" + why + ")");
        main.postDelayed(() -> {
            if (state != IDLE && state != ARMED) finish("timed out");
        }, hold + TOTAL + 4000);
    }

    private void step(long now) {
        switch (state) {
            case ARMED:
                if (screenOn()) begin(now);
                break;
            case HOLD:
                if (now >= holdUntil) {
                    state = RUN;
                    t = 0;
                    lastFrame = now;
                    Log.i(TAG, "intro: logo starts " + (now - onAt) + " ms after the screen came on");
                }
                break;
            case RUN:
                t += Math.min(now - lastFrame, MAX_STEP);
                lastFrame = now;
                if (!loggedFull && t >= LINE_FROM + LINE_IN) {
                    loggedFull = true;
                    Log.i(TAG, "intro: logo complete " + (now - onAt) + " ms after the screen came on");
                }
                if (t >= TOTAL) finish("played in full, " + (now - onAt) + " ms after the screen came on");
                break;
            case SKIPPING:
                if (now - skipAt >= SKIP) finish("skipped");
                break;
            default:
                break;
        }
    }

    private void finish(String how) {
        Log.i(TAG, "intro: done, " + how);
        state = IDLE;
        stopListening();
        main.removeCallbacksAndMessages(null);
        if (done != null) main.post(() -> done.done(this));
    }

    private void stopListening() {
        if (listening && displays != null) displays.unregisterDisplayListener(this);
        listening = false;
    }

    private float alphaNow() {
        return state == RUN && t > FADE_AT ? 1f - smooth(clamp((t - FADE_AT) / FADE)) : 1f;
    }

    private void skip() {
        if (state == IDLE || state == SKIPPING) return;
        skipFrom = alphaNow();
        skipAt = SystemClock.uptimeMillis();
        state = SKIPPING;
        invalidate();
    }

    /** Keys while the intro is up: a new press skips it, and none of them go further. */
    boolean key(KeyEvent e) {
        if (state == IDLE) return false;
        if (e.getAction() == KeyEvent.ACTION_DOWN) {
            int k = e.getKeyCode();
            boolean sys = k == KeyEvent.KEYCODE_POWER || k == KeyEvent.KEYCODE_WAKEUP
                    || k == KeyEvent.KEYCODE_SLEEP || k == KeyEvent.KEYCODE_TV_POWER || k == KeyEvent.KEYCODE_UNKNOWN;
            // Armed means the screen hasn't come on yet as far as the intro knows: a real key then is
            // the TV in use, so it goes straight away rather than leaving a black screen.
            boolean stale = state != ARMED && e.getDownTime() < keysFrom;
            if (sys || stale || e.getRepeatCount() > 0) {
                Log.i(TAG, "intro: " + KeyEvent.keyCodeToString(k) + " ignored ("
                        + (sys ? "power key" : stale ? "pressed before the screen came on" : "held") + ")");
            } else if (state != SKIPPING) {
                Log.i(TAG, "intro: " + KeyEvent.keyCodeToString(k) + " skips it");
                skip();
            }
        }
        return true;
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent e) {
        return key(e) || super.dispatchKeyEvent(e);
    }

    @Override
    protected void onDraw(Canvas c) {
        long now = SystemClock.uptimeMillis();
        step(now);
        if (state == IDLE) return;
        float a = alphaNow(), m = 0f, l = 0f;
        if (state == RUN || state == SKIPPING) {
            m = ease(clamp(t / MARK_IN));
            l = ease(clamp((t - LINE_FROM) / LINE_IN));
        }
        if (state == SKIPPING) a = skipFrom * (1f - clamp((now - skipAt) / (float) SKIP));
        int w = getWidth(), h = getHeight();
        bg.setAlpha(Math.round(255 * a));
        c.drawRect(0, 0, w, h, bg);
        float cap = -markBox.top, gap = 30 * s, lineH = Math.max(1, Math.round(2 * s));
        float top = (h - (cap + gap + lineH)) / 2f, base = top + cap, cx = w / 2f;
        if (m > 0f) {
            float sc = .92f + .08f * m;
            c.save();
            c.scale(sc, sc, cx, base - cap / 2f);
            mark.setAlpha(Math.round(255 * m * a));
            c.drawText("SINUX", cx, base, mark);
            c.restore();
        }
        if (l > 0f) {
            float half = 90 * s * l;
            line.setAlpha(Math.round(255 * a));
            c.drawRect(cx - half, base + gap, cx + half, base + gap + lineH, line);
        }
        if (state != ARMED) postInvalidateOnAnimation();
    }

    @Override
    public void onDisplayAdded(int id) {
    }

    @Override
    public void onDisplayRemoved(int id) {
    }

    @Override
    public void onDisplayChanged(int id) {
        if (state == ARMED) invalidate();
    }

    private static float clamp(float x) {
        return x < 0f ? 0f : x > 1f ? 1f : x;
    }

    /** Decelerating, like the rest of the home screen's motion. */
    private static float ease(float x) {
        float r = 1f - x;
        return 1f - r * r * r;
    }

    private static float smooth(float x) {
        return x * x * (3f - 2f * x);
    }
}
