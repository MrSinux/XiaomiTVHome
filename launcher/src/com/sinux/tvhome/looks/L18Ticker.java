package com.sinux.tvhome.looks;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;

import java.util.Locale;

/**
 * 18 Ticker: big words on the move. The app you're on streams across in huge type like a market
 * tape, the others drift the other way, and the clock's digits roll over each minute.
 */
final class L18Ticker extends Look {

    L18Ticker() {
        super(18, "Ticker", "MOTION · TYPOGRAPHY");
    }

    private static final int ACCENT = 0xFF2EE6A6;
    private static final float BAND_Y = 214, BAND_H = 190, SUB_Y = 418, SUB_H = 64, TAPE_Y = 632, TAPE_H = 52;
    /** Scroll speeds, design pixels a second. */
    private static final float BAND_V = 110, SUB_V = 60, TAPE_V = 46;
    private static final float CLOCK_X = 72, CLOCK_BASE = 135, CLOCK_TOP = 40, CLOCK_H = 112, ROLL = 0.6f;

    private Bitmap band, bandPrev, sub, tape;
    private int bandFor = -1, bandPrevFor = -1, subFor = -1, tapeFor = -1;
    private final Paint fill = Kit.paint(0);
    private Paint big, outline, subP, tapeP, clock, ampm, date, brand, line, hint;
    private String shown = "", rollFrom = "";
    private float rollAt = -10;

    @Override
    public int fps(Home h) {
        return 30;
    }

    @Override
    public void prepare(Home h) {
        big = Kit.text(h.font("spacegrotesk-700"), 168, 0xFFFFFFFF, -0.03f);
        outline = Kit.text(h.font("spacegrotesk-700"), 168, 0xFFFFFFFF, -0.03f);
        outline.setStyle(Paint.Style.STROKE);
        outline.setStrokeWidth(2);
        subP = Kit.text(h.font("spacegrotesk-500"), 44, 0xFF5C626C);
        tapeP = Kit.text(h.font("jbmono-800"), 20, 0xFF7FA898);
        clock = Kit.text(h.font("spacegrotesk-700"), 112, 0xFFFFFFFF, -0.04f);
        ampm = Kit.text(h.font("spacegrotesk-700"), 20, 0xFFFFFFFF);
        date = Kit.text(h.font("spacegrotesk-500"), 14, 0xFF8A9099, 0.18f);
        brand = Kit.text(h.sans(700), 12, 0xFF7C828C, 0.34f, Paint.Align.RIGHT);
        line = Kit.text(h.sans(400), 20, 0xFFC4CAD3);
        hint = Kit.text(h.sans(600), 14, 0xFF6F7680, 0.2f);
        band = bandPrev = sub = tape = null;
        bandFor = bandPrevFor = subFor = tapeFor = -1;
        shown = "";
    }

    @Override
    public void release() {
        band = bandPrev = sub = tape = null;
    }

    /** The big band for one app: its name, the name in outline, and a dot. One copy of the loop. */
    private Bitmap makeBand(Home.App a) {
        String w = a.name.toUpperCase(Locale.ENGLISH);
        float gap = 60, ww = big.measureText(w), r = 40;
        float total = (ww + gap) * 2 + r * 2 + gap;
        Bitmap b = Kit.cache(total, BAND_H);
        Canvas c = Kit.canvas(b);
        c.drawText(w, 0, 153, big);
        c.drawText(w, ww + gap, 153, outline);
        fill.setColor(ACCENT);
        c.drawCircle((ww + gap) * 2 + r, 98, r, fill);
        return b;
    }

    /** The second band: every other app, and All apps. */
    private Bitmap makeSub(Home h) {
        java.util.List<String> words = new java.util.ArrayList<>();
        for (int i = 0; i < h.apps.size(); i++) if (i != h.focus) words.add(h.apps.get(i).name.toUpperCase(Locale.ENGLISH));
        words.add("ALL APPS");
        float total = 0;
        for (String w : words) total += subP.measureText(w) + 56;
        Bitmap b = Kit.cache(total, SUB_H);
        Canvas c = Kit.canvas(b);
        float x = 0;
        for (String w : words) {
            c.drawText(w, x, 47, subP);
            x += subP.measureText(w) + 56;
        }
        return b;
    }

    /** The tape along the bottom: the app you're on first, then the rest, then a sign-off. */
    private Bitmap makeTape(Home h) {
        java.util.List<String> words = new java.util.ArrayList<>();
        java.util.List<Integer> cols = new java.util.ArrayList<>();
        Home.App a = h.focused();
        words.add(a.name.toUpperCase(Locale.ENGLISH) + " ↑ NOW");
        cols.add(ACCENT);
        for (int i = 0; i < h.apps.size(); i++) {
            if (i == h.focus) continue;
            words.add(h.apps.get(i).name.toUpperCase(Locale.ENGLISH));
            cols.add(0xFF7FA898);
        }
        words.add("SINUX TV HOME");
        cols.add(0xFF4E6E62);
        float total = 0;
        for (String w : words) total += tapeP.measureText(w) + 48;
        Bitmap b = Kit.cache(total, TAPE_H);
        Canvas c = Kit.canvas(b);
        float x = 0;
        for (int i = 0; i < words.size(); i++) {
            tapeP.setColor(cols.get(i));
            c.drawText(words.get(i), x, 33, tapeP);
            x += tapeP.measureText(words.get(i)) + 48;
        }
        return b;
    }

    /** Draw a looping strip across the screen, offset by x (any value; it wraps). */
    private void loop(Canvas c, Bitmap b, float x, float y, float h, float alpha) {
        if (b == null) return;
        float w = b.getWidth() / Kit.S;
        float o = ((x % w) + w) % w - w;
        for (float px = o; px < 1280; px += w) {
            Kit.blit(c, b, px, y, w, h, alpha);
        }
    }

    @Override
    public void draw(Canvas c, Home h) {
        Home.App a = h.focused();
        if (a == null) return;
        if (bandFor != h.focus) {
            bandPrev = band;
            bandPrevFor = bandFor;
            band = makeBand(a);
            bandFor = h.focus;
        }
        if (subFor != h.focus) {
            sub = makeSub(h);
            subFor = h.focus;
        }
        if (tapeFor != h.focus) {
            tape = makeTape(h);
            tapeFor = h.focus;
        }
        c.drawColor(0xFF08090B);

        clock(c, h);
        c.drawText("SINUX", 1208, 67, brand);

        // The big band: the new word rolls up into place while the old one leaves.
        fill.setColor(0xFF1E2127);
        c.drawRect(0, BAND_Y, 1280, BAND_Y + 1, fill);
        c.drawRect(0, BAND_Y + BAND_H - 1, 1280, BAND_Y + BAND_H, fill);
        c.save();
        c.clipRect(0, BAND_Y + 1, 1280, BAND_Y + BAND_H - 1);
        float bx = -h.t * BAND_V;
        boolean rolling = bandPrev != null && h.p < 1f && bandPrevFor != bandFor;
        if (rolling) {
            loop(c, bandPrev, bx, BAND_Y - BAND_H * h.p, BAND_H, 1f - h.p);
            loop(c, band, bx, BAND_Y + BAND_H * (1f - h.p), BAND_H, h.p);
        } else {
            loop(c, band, bx, BAND_Y, BAND_H, 1f);
            bandPrev = null;
        }
        c.restore();

        loop(c, sub, h.t * SUB_V, SUB_Y, SUB_H, 1f);

        String l = a.line.isEmpty() ? a.name : a.name + " · " + Character.toLowerCase(a.line.charAt(0)) + a.line.substring(1);
        c.drawText(l, 72, 535, line);
        c.drawText("LEFT AND RIGHT CHANGE THE WORD · OK OPENS", 72, 565, hint);

        fill.setColor(0xFF0E1A16);
        c.drawRect(0, TAPE_Y, 1280, TAPE_Y + TAPE_H, fill);
        fill.setColor(0xFF1B3A30);
        c.drawRect(0, TAPE_Y, 1280, TAPE_Y + 1, fill);
        c.drawRect(0, TAPE_Y + TAPE_H - 1, 1280, TAPE_Y + TAPE_H, fill);
        loop(c, tape, -h.t * TAPE_V, TAPE_Y, TAPE_H, 1f);
    }

    /** The clock, with digits that roll up when the minute turns over. */
    private void clock(Canvas c, Home h) {
        if (shown.isEmpty()) shown = h.hm;
        if (!h.hm.equals(shown)) {
            rollFrom = shown;
            shown = h.hm;
            rollAt = h.t;
        }
        float e = Kit.ease((h.t - rollAt) / ROLL);
        boolean rolling = e < 1f && !rollFrom.isEmpty();
        float tint = Kit.clamp((h.t - rollAt - ROLL) / 2f);
        String now = h.hm;
        c.save();
        c.clipRect(0, CLOCK_TOP, 1280, CLOCK_TOP + CLOCK_H + 8);
        for (int i = 0; i < now.length(); i++) {
            float x = CLOCK_X + clock.measureText(now.substring(0, i));
            String ch = now.substring(i, i + 1);
            boolean changed = rollFrom.length() != now.length() || rollFrom.charAt(i) != now.charAt(i);
            if (changed && !rollFrom.isEmpty() && (rolling || tint < 1f)) {
                if (rolling && rollFrom.length() == now.length()) {
                    clock.setColor(0xFFFFFFFF);
                    c.drawText(rollFrom.substring(i, i + 1), x, CLOCK_BASE - CLOCK_H * e, clock);
                }
                clock.setColor(Kit.mix(ACCENT, 0xFFFFFFFF, rolling ? 0f : tint));
                c.drawText(ch, x, CLOCK_BASE + (rolling ? CLOCK_H * (1f - e) : 0f), clock);
            } else {
                clock.setColor(0xFFFFFFFF);
                c.drawText(ch, x, CLOCK_BASE, clock);
            }
        }
        c.restore();
        float x = CLOCK_X + clock.measureText(now) + 18;
        c.drawText(h.ampm, x, 112, ampm);
        c.drawText(h.dateShort(), x, 136, date);
    }
}
