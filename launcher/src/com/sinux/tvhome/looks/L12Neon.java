package com.sinux.tvhome.looks;

import android.graphics.Bitmap;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Paint;

import java.util.ArrayList;
import java.util.List;

/** 12 Neon: a rainy wall of neon signs, one per app; the one you're on buzzes on. */
final class L12Neon extends Look {

    L12Neon() {
        super(12, "Neon", "NIGHT · LIGHT");
    }

    private static final float GX = 96, GY = 150, CW = 336, CH = 150, GAP = 40, PAD = 40;
    private Bitmap wall, clockSign, mark;
    private final List<Bitmap> lit = new ArrayList<>(), dim = new ArrayList<>();
    private final Paint rain = Kit.stroke(0x17C8DCFF, 1), fill = Kit.paint(0);
    private Paint top, hint;

    @Override
    public int[][] cells(Home h) {
        return grid(h, 3);
    }

    @Override
    public int fps(Home h) {
        return 20;
    }

    /** A sign drawn once: a tube outline and the name, glowing when lit. */
    private Bitmap sign(Home h, Home.App a, boolean on) {
        Bitmap b = Kit.cache(CW + PAD * 2, CH + PAD * 2);
        Canvas c = Kit.canvas(b);
        int tube = on ? Kit.light(a.color, 0.45f) : Kit.mix(Kit.dark(a.color, 0.72f), 0xFF20232C, 0.4f);
        Paint box = Kit.stroke(tube, 3);
        if (on) {
            Paint halo = Kit.stroke(Kit.alpha(a.color, 0.75f), 10);
            halo.setMaskFilter(new BlurMaskFilter(16, BlurMaskFilter.Blur.NORMAL));
            Kit.rr(c, PAD, PAD, CW, CH, 26, halo);
        }
        Kit.rr(c, PAD, PAD, CW, CH, 26, box);
        Paint t = Kit.text(h.font("tiltneon"), on ? 60 : 50, on ? 0xFFF2FFF7 : Kit.mix(Kit.dark(a.color, 0.62f), 0xFF2B3040, 0.4f),
                0f, Paint.Align.CENTER);
        Kit.fit(t, a.name, CW - 40);
        float base = PAD + CH / 2 + t.getTextSize() * 0.32f - (on ? 10 : 0);
        if (on) {
            t.setShadowLayer(26, 0, 0, a.color | 0xFF000000);
            c.drawText(a.name, PAD + CW / 2, base, t);
            t.setShadowLayer(10, 0, 0, Kit.light(a.color, 0.3f));
            c.drawText(a.name, PAD + CW / 2, base, t);
            Paint s = Kit.text(h.font("tiltneon"), 16, Kit.light(a.color, 0.6f), 0.3f, Paint.Align.CENTER);
            s.setShadowLayer(8, 0, 0, a.color | 0xFF000000);
            c.drawText(a.cat + " · OK TO OPEN", PAD + CW / 2, base + 34, s);
        } else {
            c.drawText(a.name, PAD + CW / 2, base, t);
        }
        return b;
    }

    @Override
    public void prepare(Home h) {
        wall = Kit.cache(1280, 720);
        Canvas c = Kit.canvas(wall);
        Paint p = Kit.paint(0);
        p.setShader(Kit.linAt(0, 0, 0, 720, new int[]{0xFF0C0B18, 0xFF120F22, 0xFF06060C, 0xFF0A0912},
                new float[]{0f, 0.76f, 0.778f, 1f}));
        c.drawRect(0, 0, 1280, 720, p);
        Paint brick = Kit.paint(0x05FFFFFF);
        for (int y = 0; y < 560; y += 34) c.drawRect(0, y, 1280, y + 2, brick);
        for (int x = 0; x < 1280; x += 70) c.drawRect(x, 0, x + 2, 560, brick);

        lit.clear();
        dim.clear();
        for (Home.App a : h.apps) {
            lit.add(sign(h, a, true));
            dim.add(sign(h, a, false));
        }
        clockSign = Kit.cache(320, 110);
        mark = Kit.cache(200, 70);
        top = Kit.text(h.font("tiltneon"), 18, 0xFFE8E4FF, 0.3f);
        top.setShadowLayer(8, 0, 0, 0xCCE8E4FF);
        hint = Kit.text(h.sans(600), 13, 0xFF8D88A8, 0.24f, Paint.Align.RIGHT);
        clockDrawn = "";

        Canvas m = Kit.canvas(mark);
        Paint mp = Kit.text(h.font("tiltneon"), 22, 0xFFF4F1FF, 0.34f);
        mp.setShadowLayer(14, 0, 0, 0xB3C8BEFF);
        m.drawText("SINUX", 20, 44, mp);
    }

    @Override
    public void release() {
        wall = clockSign = mark = null;
        lit.clear();
        dim.clear();
    }

    private Bitmap clockFor(Home h) {
        Canvas c = Kit.canvas(clockSign);
        c.drawColor(0, android.graphics.PorterDuff.Mode.CLEAR);
        Paint box = Kit.stroke(0xFFFF4FA3, 2);
        Paint halo = Kit.stroke(0x99FF4FA3, 6);
        halo.setMaskFilter(new BlurMaskFilter(8, BlurMaskFilter.Blur.NORMAL));
        Paint t = Kit.text(h.font("tiltneon"), 34, 0xFFFFD6EA, 0f, Paint.Align.CENTER);
        String s = h.hm + " " + h.ampm;
        float w = t.measureText(s) + 44;
        float x = 300 - w;
        Kit.rr(c, x, 20, w, 62, 16, halo);
        Kit.rr(c, x, 20, w, 62, 16, box);
        t.setShadowLayer(16, 0, 0, 0xFFFF4FA3);
        c.drawText(s, x + w / 2, 63, t);
        return clockSign;
    }

    private String clockDrawn = "", label = "";

    @Override
    public void draw(Canvas c, Home h) {
        Home.App a = h.focused();
        if (a == null || lit.size() != h.apps.size()) return;
        Kit.blit(c, wall, 0, 0, 1280, 720);
        int col = h.focus % 3;
        float gx = GX + col * (CW + GAP) + CW / 2;
        Kit.glow(c, gx, 600, 300, 90, Kit.alpha(a.color, 0.35f * h.p));

        // Rain, falling at a slant to the left.
        float fall = (h.t * 900f) % 240f;
        for (float x = -100; x < 1480; x += 23) {
            float y0 = ((x * 7.3f) % 240f + 240f) % 240f + fall;
            for (float y = y0 - 960; y < 720; y += 240) c.drawLine(x - y * 0.25f, y, x - y * 0.25f - 15, y + 60, rain);
        }

        String now = h.hm + h.ampm;
        if (!now.equals(clockDrawn)) {
            clockFor(h);
            clockDrawn = now;
            String part = h.hour >= 18 || h.hour < 5 ? "NIGHT" : h.hour < 12 ? "MORNING" : "AFTERNOON";
            label = h.dayLong.toUpperCase(java.util.Locale.ENGLISH) + " " + part;
        }
        c.drawText(label, 72, 66, top);
        Kit.blit(c, clockSign, 908, 24, 320, 110);

        float flick = flicker(h.t);
        for (int i = 0; i < h.apps.size(); i++) {
            int r = i / 3, cc = i % 3;
            float x = GX + cc * (CW + GAP) - PAD, y = GY + r * (CH + GAP) - PAD;
            float on = i == h.focus ? h.p : i == h.prevFocus ? 1f - h.p : 0f;
            if (on < 1f) Kit.blit(c, dim.get(i), x, y, CW + PAD * 2, CH + PAD * 2, 1f - on);
            if (on > 0f) Kit.blit(c, lit.get(i), x, y, CW + PAD * 2, CH + PAD * 2, on * (i == h.focus ? flick : 1f));
        }
        Kit.blit(c, mark, 52, 640, 200, 70);
        c.drawText("ARROWS TO MOVE · OK TO OPEN", 1208, 680, hint);
    }

    /** Mostly on, with the odd buzz. */
    private static float flicker(float t) {
        float ph = (t % 4f) / 4f;
        if ((ph > 0.18f && ph < 0.22f) || (ph > 0.62f && ph < 0.64f)) return 0.55f;
        return 1f;
    }
}
