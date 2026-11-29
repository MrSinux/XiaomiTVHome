package com.sinux.tvhome.looks;

import android.graphics.Bitmap;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;

import java.util.Locale;

/** 04 Showroom: each app sits on a lit plinth over a glossy black floor; the spotlight follows. */
final class L04Showroom extends Look {

    L04Showroom() {
        super(4, "Showroom", "DARK LUXE · DEPTH");
    }

    private static final float[] KS = {1f, .7f, .55f, .45f}, KT = {214, 300, 330, 345},
            KA = {1f, .72f, .45f, 0f};

    private Bitmap room;
    private Paint brand, clock, date, title, caption, face, tileName;
    private final Paint fill = Kit.paint(0);

    @Override
    public void prepare(Home h) {
        room = Kit.cache(1280, 720);
        Canvas c = Kit.canvas(room);
        Paint p = Kit.paint(0);
        p.setShader(Kit.linAt(0, 0, 0, 720, new int[]{0xFF101012, 0xFF08080A, 0xFF000000, 0xFF0B0B0D, 0xFF020203},
                new float[]{0f, 0.58f, 0.582f, 0.7f, 1f}));
        c.drawRect(0, 0, 1280, 720, p);
        p.setShader(Kit.lin(0, 0, 1280, 0, 0x00FFFFFF, 0x2EFFFFFF, 0x00FFFFFF));
        c.drawRect(0, 418, 1280, 419, p);
        Path cone = new Path();
        cone.moveTo(613, -20);
        cone.lineTo(667, -20);
        cone.lineTo(810, 500);
        cone.lineTo(470, 500);
        cone.close();
        p.setShader(Kit.lin(0, -20, 0, 500, 0x57FFFAEB, 0x0DFFFAEB));
        p.setMaskFilter(new BlurMaskFilter(10, BlurMaskFilter.Blur.NORMAL));
        c.drawPath(cone, p);
        p.setMaskFilter(null);
        p.setShader(null);
        Kit.glow(c, 640, 515, 210, 45, 0x47FFF8E6);

        brand = Kit.text(h.font("syncopate-700"), 14, 0xFFA9A59C, 0.42f);
        clock = Kit.text(h.font("syncopate-700"), 22, 0xFFFFFFFF, 0.12f, Paint.Align.RIGHT);
        date = Kit.text(h.sans(600), 12, 0xFF8C8A84, 0.3f, Paint.Align.RIGHT);
        title = Kit.text(h.font("syncopate-700"), 40, 0xFFFFFFFF, 0.2f, Paint.Align.CENTER);
        caption = Kit.text(h.sans(600), 13, 0xFF9C9A93, 0.32f, Paint.Align.CENTER);
        face = Kit.text(h.font("syncopate-700"), 13, 0xFFBDBAB2, 0.36f, Paint.Align.CENTER);
        tileName = Kit.text(h.sans(800), 24, 0xFFFFFFFF);
    }

    @Override
    public void release() {
        room = null;
    }

    @Override
    public boolean wraps() {
        return true;
    }

    @Override
    public int fps(Home h) {
        return 20;
    }

    private static float key(float[] k, float d) {
        d = Math.min(3f, Math.abs(d));
        int i = (int) Math.floor(d);
        if (i >= 3) return k[3];
        return Kit.lerp(k[i], k[i + 1], d - i);
    }

    @Override
    public void draw(Canvas c, Home h) {
        Home.App a = h.focused();
        if (a == null) return;
        Kit.blit(c, room, 0, 0, 1280, 720);
        c.drawText("SINUX", 72, 64, brand);
        c.drawText(h.hm + " " + h.ampm, 1208, 66, clock);
        c.drawText(h.dateLong(), 1208, 90, date);

        int n = h.apps.size();
        float pos = L02Carousel.spin(h);
        Integer[] order = new Integer[n];
        final float[] ks = new float[n];
        for (int i = 0; i < n; i++) {
            order[i] = i;
            ks[i] = L02Carousel.offset(i, pos, n);
        }
        java.util.Arrays.sort(order, (p, q) -> Float.compare(Math.abs(ks[q]), Math.abs(ks[p])));
        float hover = -10 * Kit.wave(h.t, 5.6f);
        for (int idx : order) {
            float k = ks[idx], ak = Math.abs(k);
            if (ak >= 2.9f) continue;
            float cx = 640 + Math.signum(k) * keyOff(ak);
            float sc = key(KS, k), top = key(KT, k), al = key(KA, k);
            float front = Kit.clamp(1f - ak);
            float tw = 196 * sc, th = 110 * sc, pw = 240 * sc;
            float ty = top + hover * front;
            Home.App ai = h.apps.get(idx);
            if (front > 0.01f) Kit.glow(c, cx, ty + th * 0.6f, tw * 0.8f, th * 0.9f, Kit.alpha(ai.color, 0.5f * front));
            tileName.setTextSize(24 * sc);
            Kit.tile(c, ai, cx - tw / 2, ty, tw, th, 20 * sc, al, tileName);
            if (front > 0.01f) Kit.ring(c, cx - tw / 2, ty, tw, th, 20 * sc, 2, Kit.alpha(0xFFFFFFFF, 0.7f * front));
            float ey = top + th + 26 * sc, eh = 40 * sc, bh = 120 * sc;
            // Plinth: a lit top, a shaded body, a faint reflection on the floor.
            fill.setAlpha(255);
            fill.setShader(Kit.lin(cx - pw / 2, 0, cx + pw / 2, 0, Kit.alpha(0xFF18181B, al),
                    Kit.alpha(Kit.mix(0xFF38383E, 0xFF4C4C53, front), al), Kit.alpha(0xFF18181B, al)));
            Kit.rr(c, cx - pw / 2, ey + eh / 2, pw, bh, eh / 2, fill);
            fill.setShader(Kit.rad(cx, ey + eh / 2, pw / 2, Kit.alpha(Kit.mix(0xFF505056, 0xFF8B8A86, front), al),
                    Kit.alpha(0xFF2A2A2F, al)));
            Kit.oval(c, cx, ey + eh / 2, pw / 2, eh / 2, fill);
            fill.setShader(Kit.lin(0, ey + eh / 2 + bh, 0, ey + eh / 2 + bh + 70 * sc, Kit.alpha(0xFF2E2E33, 0.35f * al), 0x002E2E33));
            c.drawRect(cx - pw / 2, ey + eh / 2 + bh, cx + pw / 2, ey + eh / 2 + bh + 70 * sc, fill);
            fill.setShader(null);
            if (front > 0.5f) {
                face.setAlpha(Math.round(255 * (front - 0.5f) * 2));
                c.drawText(ai.cat, cx, ey + eh / 2 + bh / 2 + 12, face);
            }
        }

        title.setAlpha(Math.round(255 * (0.3f + 0.7f * h.p)));
        String t = a.name.toUpperCase(Locale.ENGLISH);
        title.setTextSize(40);
        Kit.fit(title, t, 1100);
        c.drawText(t, 640, 642, title);
        c.drawText(a.line.toUpperCase(Locale.ENGLISH) + " · OK TO OPEN", 640, 676, caption);
    }

    /** Horizontal distance from the centre for an offset of d plinths. */
    private static float keyOff(float d) {
        float[] off = {0, 285, 474, 600};
        d = Math.min(3f, d);
        int i = (int) Math.floor(d);
        if (i >= 3) return off[3];
        return Kit.lerp(off[i], off[i + 1], d - i);
    }
}
