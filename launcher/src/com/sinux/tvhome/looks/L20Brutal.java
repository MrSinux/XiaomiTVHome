package com.sinux.tvhome.looks;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;

import java.util.Locale;

/**
 * 20 Brutal: loud and raw. Thick black rules, a huge clock and numbered blocks, one per app, with
 * one hot orange block for the app you're on.
 */
final class L20Brutal extends Look {

    L20Brutal() {
        super(20, "Brutal", "TYPOGRAPHY · BOLD");
    }

    private static final int INK = 0xFF111111, PAPER = 0xFFF2F2EE, HOT = 0xFFFF4D00;
    private static final float B = 6, TOP = 300, SIDE = 360, GRID_Y = 300, GRID_H = 414, COLS = 3;

    private final Paint fill = Kit.paint(0), hatch = Kit.stroke(0x0F111111, 8), arrow = Kit.stroke(INK, 3);
    private final Path head = new Path();
    private Paint clock, small, day, mono, block;

    @Override
    public int[][] cells(Home h) {
        return grid(h, 3);
    }

    @Override
    public int fps(Home h) {
        return 12;
    }

    @Override
    public void prepare(Home h) {
        clock = Kit.text(h.font("archivoblack"), 236, INK, -0.05f);
        small = Kit.text(h.font("spacemono-700"), 18, INK);
        day = Kit.text(h.font("archivoblack"), 72, INK);
        mono = Kit.text(h.font("spacemono-700"), 14, INK);
        block = Kit.text(h.font("archivoblack"), 44, INK, -0.02f);
        hatch.setStrokeCap(Paint.Cap.BUTT);
    }

    @Override
    public void draw(Canvas c, Home h) {
        Home.App a = h.focused();
        if (a == null) return;
        c.drawColor(PAPER);

        // Top: the clock, and the day in a side panel.
        float left = 1280 - B - SIDE;
        clock.setTextSize(236);
        Kit.fit(clock, h.hm, left - B - 80);
        c.drawText(h.hm, B + 40, 229, clock);
        float px = left + B + 30, pr = 1280 - B - 30;
        c.drawText(h.ampm + " / " + h.dayShort.toUpperCase(Locale.ENGLISH), px, 52, small);
        String d = h.dayNum + " " + h.monthShort.toUpperCase(Locale.ENGLISH);
        day.setTextSize(72);
        Kit.fit(day, d, pr - px);
        c.drawText(d, px, 177, day);
        mono.setTextAlign(Paint.Align.LEFT);
        c.drawText("TV HOME", px, 263, mono);
        mono.setTextAlign(Paint.Align.RIGHT);
        c.drawText("SINUX", pr, 263, mono);
        mono.setTextAlign(Paint.Align.LEFT);

        // The blocks: three across, numbered, the one you're on wiped in orange from the side you came.
        int n = h.apps.size(), rows = Math.max(1, (n + 2) / 3);
        float cw = (1280 - 2 * B) / COLS, rh = GRID_H / rows;
        for (int i = 0; i < rows * 3; i++) {
            int col = i % 3, row = i / 3;
            float x0 = B + col * cw, y0 = GRID_Y + row * rh;
            float x1 = x0 + cw - (col < 2 ? B : 0), y1 = y0 + rh - (row < rows - 1 ? B : 0);
            float k = i == h.focus ? h.p : i == h.prevFocus && h.prevFocus != h.focus ? 1f - h.p : 0f;
            if (i == h.focus && h.prevFocus == h.focus) k = 1f;
            if (i >= n) {
                hatch(c, x0, y0, x1, y1);
                continue;
            }
            if (k > 0f) wipe(c, h, i, x0, y0, x1, y1, k);
            else if (i == n - 1 && n % 3 == 0) hatch(c, x0, y0, x1, y1);
            Home.App ai = h.apps.get(i);
            small.setTextAlign(Paint.Align.LEFT);
            c.drawText((i < 9 ? "0" : "") + (i + 1) + " / " + ai.cat, x0 + 28, y0 + 42, small);
            if (i == h.focus) okArrow(c, x1 - 28, y0 + 36, h, k);
            String name = ai.name.toUpperCase(Locale.ENGLISH);
            block.setTextSize(Kit.lerp(44, 56, k));
            Kit.fit(block, name, x1 - x0 - 56);
            c.drawText(name, x0 + 28, y1 - 28 - 2 * k, block);
        }

        // The rules, drawn last so the blocks butt up against them.
        fill.setColor(INK);
        c.drawRect(0, 0, 1280, B, fill);
        c.drawRect(0, 720 - B, 1280, 720, fill);
        c.drawRect(0, 0, B, 720, fill);
        c.drawRect(1280 - B, 0, 1280, 720, fill);
        c.drawRect(0, TOP - B, 1280, TOP, fill);
        c.drawRect(left - B, 0, left, TOP, fill);
        for (int col = 1; col < 3; col++) c.drawRect(B + col * cw - B, TOP, B + col * cw, 720, fill);
        for (int row = 1; row < rows; row++) c.drawRect(0, GRID_Y + row * rh - B, 1280, GRID_Y + row * rh, fill);
    }

    /** The orange fill, growing in from the side the focus came from (and shrinking away from the last block). */
    private void wipe(Canvas c, Home h, int i, float x0, float y0, float x1, float y1, float k) {
        fill.setColor(HOT);
        boolean in = i == h.focus;
        int dr = h.row - h.prevRow, dc = h.col - h.prevCol;
        if (k >= 1f || (dr == 0 && dc == 0)) {
            c.drawRect(x0, y0, x1, y1, fill);
        } else if (dc != 0) {
            float w = (x1 - x0) * k;
            boolean fromLeft = in ? dc > 0 : dc < 0;
            if (fromLeft) c.drawRect(x0, y0, x0 + w, y1, fill);
            else c.drawRect(x1 - w, y0, x1, y1, fill);
        } else {
            float hgt = (y1 - y0) * k;
            boolean fromTop = in ? dr > 0 : dr < 0;
            if (fromTop) c.drawRect(x0, y0, x1, y0 + hgt, fill);
            else c.drawRect(x0, y1 - hgt, x1, y1, fill);
        }
    }

    /** "OK" with an arrow that nudges forward. */
    private void okArrow(Canvas c, float right, float base, Home h, float k) {
        small.setTextAlign(Paint.Align.RIGHT);
        small.setAlpha(Math.round(255 * k));
        c.drawText("OK", right, base + 6, small);
        small.setAlpha(255);
        small.setTextAlign(Paint.Align.LEFT);
        float nudge = 10f * (float) Math.sin(Math.PI * ((h.t % 1.2f) / 1.2f));
        float ax = right - small.measureText("OK") - 34 + nudge, ay = base;
        arrow.setColor(Kit.alpha(INK, k));
        c.drawLine(ax, ay, ax + 20, ay, arrow);
        head.reset();
        head.moveTo(ax + 13, ay - 7);
        head.lineTo(ax + 20, ay);
        head.lineTo(ax + 13, ay + 7);
        c.drawPath(head, arrow);
    }

    private void hatch(Canvas c, float x0, float y0, float x1, float y1) {
        c.save();
        c.clipRect(x0, y0, x1, y1);
        float span = (x1 - x0) + (y1 - y0);
        for (float s = -span; s < span; s += 22.6f) c.drawLine(x0 + s, y1, x0 + s + (y1 - y0), y0, hatch);
        c.restore();
    }
}
