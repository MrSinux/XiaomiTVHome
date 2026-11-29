package com.sinux.tvhome;

import android.content.Context;
import android.graphics.Canvas;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;

import com.sinux.tvhome.looks.Home;
import com.sinux.tvhome.looks.Kit;
import com.sinux.tvhome.looks.Look;
import com.sinux.tvhome.looks.Looks;

/**
 * Draws the picked look full screen, scaled from its 1280 x 720 design space. It only asks for
 * frames while a move is easing in or the look has ambient motion, and none at all while the home
 * screen is out of sight.
 *
 * <p>A look that throws (or runs out of memory) never takes the home screen down: the view puts
 * the safe look on instead, and if even that fails it shows plain black, so the panels and apps
 * still work.
 */
final class LookView extends View {

    static final int MOVE_MS = 420;

    private final Home h;
    private final Runnable onFallback;
    private Look look;
    private long shownAt, movedAt = -100000;
    private boolean active = true, broken, asleep;
    private final Runnable frame = this::invalidate;

    /** onFallback runs when a failing look was swapped for the safe one. */
    LookView(Context c, Home h, Runnable onFallback) {
        super(c);
        this.h = h;
        this.onFallback = onFallback;
    }

    Look look() {
        return look;
    }

    void show(Look l) {
        if (look != null) release(look);
        look = l;
        broken = false;
        if (getWidth() > 0) Kit.S = getWidth() / 1280f;
        shownAt = SystemClock.uptimeMillis();
        movedAt = -100000;
        if (!asleep) prepare();
        invalidate();
    }

    /** The apps changed: let the look rebuild what it pre-drew. */
    void refresh() {
        if (look != null && !asleep) prepare();
        invalidate();
    }

    private void prepare() {
        long t0 = SystemClock.uptimeMillis();
        try {
            look.prepare(h);
            Log.i(Intro.TAG, "look " + look.num + " " + look.name + " ready in " + (SystemClock.uptimeMillis() - t0) + " ms");
        } catch (RuntimeException | OutOfMemoryError e) {
            fallBack(e);
        }
    }

    /** The home screen is out of sight (an app, the screensaver or standby): drop the look's pictures. */
    void sleep() {
        if (look == null || asleep) return;
        asleep = true;
        release(look);
    }

    /** Back in sight: rebuild what sleep() dropped. */
    void wake() {
        if (look == null || !asleep) return;
        asleep = false;
        if (!broken) prepare();
        invalidate();
    }

    private static void release(Look l) {
        try {
            l.release();
        } catch (RuntimeException ignored) {
        }
    }

    /** The look failed: log it and put the safe look on (or plain black if the safe look failed). */
    private void fallBack(Throwable e) {
        Log.e(Intro.TAG, "look " + look.num + " " + look.name + " failed", e);
        release(look);
        if (look.num == Looks.SAFE) {
            broken = true;
            return;
        }
        look = Looks.make(Looks.SAFE);
        try {
            look.prepare(h);
        } catch (RuntimeException | OutOfMemoryError e2) {
            Log.e(Intro.TAG, "the safe look failed too", e2);
            broken = true;
        }
        invalidate();
        if (onFallback != null) post(onFallback);
    }

    /** Focus moved: ease the look into the new cell. */
    void moved() {
        movedAt = SystemClock.uptimeMillis();
        invalidate();
    }

    void setActive(boolean a) {
        active = a;
        removeCallbacks(frame);
        if (a) invalidate();
    }

    @Override
    protected void onSizeChanged(int w, int hgt, int ow, int oh) {
        super.onSizeChanged(w, hgt, ow, oh);
        Kit.S = w / 1280f;
        if (look != null && !asleep) prepare();
    }

    @Override
    protected void onDraw(Canvas c) {
        if (look == null || asleep) return;
        if (broken) {
            c.drawColor(0xFF000000);
            return;
        }
        long now = SystemClock.uptimeMillis();
        h.t = (now - shownAt) / 1000f;
        float raw = (now - movedAt) / (float) MOVE_MS;
        h.p = raw >= 1f ? 1f : Kit.ease(raw);
        h.tick();
        int save = c.save();
        c.scale(getWidth() / 1280f, getHeight() / 720f);
        try {
            look.draw(c, h);
        } catch (RuntimeException | OutOfMemoryError e) {
            c.restoreToCount(save);
            fallBack(e);
            return;
        }
        c.restoreToCount(save);
        if (!active) return;
        removeCallbacks(frame);
        if (raw < 1f) {
            postInvalidateOnAnimation();
        } else {
            // Ask a little early: the frame then lands on the display's next refresh, so a 30 fps
            // look really gets 30 (asking at exactly 33 ms waited for the refresh after, about 20).
            int fps = look.fps(h);
            if (fps > 0) postDelayed(frame, Math.max(0, 1000 / fps - 10));
        }
    }
}
