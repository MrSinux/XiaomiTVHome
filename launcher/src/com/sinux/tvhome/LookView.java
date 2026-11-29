package com.sinux.tvhome;

import android.content.Context;
import android.graphics.Canvas;
import android.os.SystemClock;
import android.view.View;

import com.sinux.tvhome.looks.Home;
import com.sinux.tvhome.looks.Kit;
import com.sinux.tvhome.looks.Look;

/**
 * Draws the picked look full screen, scaled from its 1280 x 720 design space. It only asks for
 * frames while a move is easing in or the look has ambient motion, and none at all while the home
 * screen is out of sight.
 */
final class LookView extends View {

    static final int MOVE_MS = 420;

    private final Home h;
    private Look look;
    private long shownAt, movedAt = -100000;
    private boolean active = true;
    private final Runnable frame = this::invalidate;

    LookView(Context c, Home h) {
        super(c);
        this.h = h;
    }

    Look look() {
        return look;
    }

    void show(Look l) {
        if (look != null) look.release();
        look = l;
        if (getWidth() > 0) Kit.S = getWidth() / 1280f;
        l.prepare(h);
        shownAt = SystemClock.uptimeMillis();
        movedAt = -100000;
        invalidate();
    }

    /** The apps changed: let the look rebuild what it pre-drew. */
    void refresh() {
        if (look != null) look.prepare(h);
        invalidate();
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
        if (look != null) look.prepare(h);
    }

    @Override
    protected void onDraw(Canvas c) {
        if (look == null) return;
        long now = SystemClock.uptimeMillis();
        h.t = (now - shownAt) / 1000f;
        float raw = (now - movedAt) / (float) MOVE_MS;
        h.p = raw >= 1f ? 1f : Kit.ease(raw);
        h.tick();
        int save = c.save();
        c.scale(getWidth() / 1280f, getHeight() / 720f);
        look.draw(c, h);
        c.restoreToCount(save);
        if (!active) return;
        removeCallbacks(frame);
        if (raw < 1f) {
            postInvalidateOnAnimation();
        } else {
            int fps = look.fps(h);
            if (fps > 0) postDelayed(frame, Math.max(16, 1000 / fps));
        }
    }
}
