package com.sinux.tvhome.looks;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;

import java.util.Locale;

/** 07 Departures: a station board; your apps are the destinations and the letters flap over. */
final class L07Departures extends Look {

    L07Departures() {
        super(7, "Departures", "PLAYFUL · MOTION");
    }

    private static final float CELL = 34, CW = 30, CH = 48, ROW = 64, TOP = 176;
    private static final float X_DEST = 110, X_PLAT = 560, X_STAT = 840;
    private static final int N_DEST = 12, N_PLAT = 7, N_STAT = 8;
    private static final int YELLOW = 0xFFF5C400;

    private Bitmap board;
    private final Paint fill = Kit.paint(0), split = Kit.paint(0xD9000000);
    private Paint ch, title, colHead, small, clockCh, foot, footR;

    @Override
    public int[][] cells(Home h) {
        return column(h);
    }

    @Override
    public int fps(Home h) {
        return 5;
    }

    @Override
    public void prepare(Home h) {
        board = Kit.cache(1280, 720);
        Canvas c = Kit.canvas(board);
        Paint bg = Kit.paint(0);
        bg.setShader(Kit.rad(640, 288, 820, 0xFF16181D, 0xFF0A0B0D));
        c.drawRect(0, 0, 1280, 720, bg);
        Paint cellP = Kit.paint(0xFF22252C);
        for (int r = 0; r < h.apps.size(); r++) {
            float y = TOP + 8 + r * ROW;
            cells(c, X_DEST, y, N_DEST, cellP);
            cells(c, X_PLAT, y, N_PLAT, cellP);
            cells(c, X_STAT, y, N_STAT, cellP);
        }
        cells(c, 988 + 0, 48, 5, cellP, 40, 64, 44);
        Paint line = Kit.paint(0xFF2A2D34);
        c.drawRect(72, 640, 1208, 641, line);

        ch = Kit.text(h.font("jbmono-800"), 34, 0xFFEDEDED, 0f, Paint.Align.CENTER);
        clockCh = Kit.text(h.font("jbmono-800"), 46, 0xFFF2F2F2, 0f, Paint.Align.CENTER);
        title = Kit.text(h.sans(800), 30, YELLOW, 0.22f);
        colHead = Kit.text(h.sans(700), 13, 0xFF7E838D, 0.26f);
        small = Kit.text(h.sans(700), 14, 0xFF8C9099, 0.22f, Paint.Align.RIGHT);
        foot = Kit.text(h.sans(700), 14, YELLOW, 0.26f);
        footR = Kit.text(h.sans(700), 14, 0xFF8C9099, 0.22f, Paint.Align.RIGHT);
    }

    private static void cells(Canvas c, float x, float y, int n, Paint p) {
        cells(c, x, y, n, p, CW, CH, CELL);
    }

    private static void cells(Canvas c, float x, float y, int n, Paint p, float w, float hgt, float pitch) {
        Paint split = Kit.paint(0xD9000000);
        for (int i = 0; i < n; i++) {
            Kit.rr(c, x + i * pitch, y, w, hgt, 4, p);
            c.drawRect(x + i * pitch, y + hgt / 2 - 1, x + i * pitch + w, y + hgt / 2 + 1, split);
        }
    }

    @Override
    public void release() {
        board = null;
    }

    /** One row of flaps; flip runs 0 to 1 and turns each flap over, left to right, from old to new text. */
    private void flaps(Canvas c, float x, float y, int n, String now, String was, float flip, int color, int cellColor,
                       boolean paintCells) {
        for (int i = 0; i < n; i++) {
            float cx = x + i * CELL + CW / 2;
            float q = Kit.clamp(flip * 1.6f - i * 0.06f);
            String s = q < 0.5f ? at(was, i) : at(now, i);
            float sy = Math.abs((float) Math.cos(Math.PI * q));
            if (paintCells) {
                fill.setColor(cellColor);
                Kit.rr(c, x + i * CELL, y, CW, CH, 4, fill);
            }
            if (s.equals(" ")) continue;
            c.save();
            c.scale(1f, Math.max(0.05f, sy), cx, y + CH / 2);
            ch.setColor(color);
            c.drawText(s, cx, y + 36, ch);
            c.restore();
            if (paintCells) c.drawRect(x + i * CELL, y + CH / 2 - 1, x + i * CELL + CW, y + CH / 2 + 1, split);
        }
    }

    private static String at(String s, int i) {
        return i < s.length() ? String.valueOf(s.charAt(i)) : " ";
    }

    @Override
    public void draw(Canvas c, Home h) {
        Kit.blit(c, board, 0, 0, 1280, 720);
        // Header: a plane, the title, the date and a flap clock.
        Paint plane = Kit.stroke(YELLOW, 2.2f);
        c.save();
        c.translate(72, 51);
        c.scale(1.4f, 1.4f);
        c.drawPath(Kit.svg("M3 15 L10 14 L14 5 L16 6 L14 14 L19 13 L21 10 L23 10 L22 15 L23 20 L21 20 L19 17 L14 16 L16 24 L14 25 L10 16 L3 15 Z"), plane);
        c.restore();
        c.drawText("DEPARTURES", 122, 92, title);
        c.drawText(h.dateShort(), 966, 88, small);
        String hm = h.h24;
        for (int i = 0; i < 5; i++) c.drawText(at(hm, i), 988 + i * 44 + 20, 48 + 47, clockCh);

        c.drawText("APP", X_DEST, 150, colHead);
        c.drawText("PLATFORM", X_PLAT, 150, colHead);
        c.drawText("STATUS", X_STAT, 150, colHead);

        boolean blinkOn = ((int) (h.t / 0.6f)) % 2 == 0;
        for (int r = 0; r < h.apps.size(); r++) {
            Home.App a = h.apps.get(r);
            float y = TOP + 8 + r * ROW;
            boolean on = r == h.focus, was = r == h.prevFocus && h.prevFocus != h.focus;
            float flip = on || was ? h.p : 1f;
            if (on) {
                fill.setColor(Kit.alpha(YELLOW, 0.1f * h.p));
                Kit.rr(c, 60, y - 8, 1100, CH + 16, 10, fill);
                fill.setColor(Kit.alpha(YELLOW, h.p));
                c.drawRect(60, y - 8, 64, y + CH + 8, fill);
                ch.setColor(Kit.alpha(YELLOW, h.p));
                c.drawText("›", 88, y + 36, ch);
            }
            int textC = on ? Kit.mix(0xFFEDEDED, YELLOW, h.p) : was ? Kit.mix(YELLOW, 0xFFEDEDED, h.p) : 0xFFEDEDED;
            String dest = a.name.toUpperCase(Locale.ENGLISH), plat = a.cat;
            flaps(c, X_DEST, y, N_DEST, dest, dest, on ? flip : 1f, textC, 0, false);
            flaps(c, X_PLAT, y, N_PLAT, plat, plat, 1f, textC, 0, false);
            if (on) {
                boolean lit = blinkOn || h.p < 1f;
                flaps(c, X_STAT, y, N_STAT, "BOARDING", "ON TIME", flip, 0xFF0E0F12, lit ? YELLOW : 0xFF6B5A14, true);
            } else if (was) {
                flaps(c, X_STAT, y, N_STAT, "ON TIME", "BOARDING", flip, 0xFF8FD18F, 0xFF22252C, true);
            } else {
                flaps(c, X_STAT, y, N_STAT, "ON TIME", "ON TIME", 1f, 0xFF8FD18F, 0, false);
            }
        }

        c.drawText("OPERATED BY SINUX", 72, 676, foot);
        c.drawText("UP AND DOWN TO CHOOSE · OK TO BOARD", 1208, 676, footR);
    }
}
