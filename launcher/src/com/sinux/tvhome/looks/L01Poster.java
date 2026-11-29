package com.sinux.tvhome.looks;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Shader;

import java.util.Locale;

/** 01 Poster: the app you land on fills the screen like a film poster, with a slow push-in. */
final class L01Poster extends Look {

    L01Poster() {
        super(1, "Poster", "CINEMATIC");
    }

    private Bitmap grain;
    private Paint grainPaint, title, small, date, mark, eyebrow, line, btn, btnDark, poster;
    private final Paint fill = Kit.paint(0), ringP = Kit.stroke(0, 2);

    @Override
    public void prepare(Home h) {
        grain = Kit.noise(128, 7, 120);
        grainPaint = new Paint();
        grainPaint.setShader(new BitmapShader(grain, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT));
        grainPaint.setAlpha(40);
        title = Kit.text(h.font("anton"), 168, 0xFFFFFFFF, 0.01f);
        small = Kit.text(h.sans(600), 28, 0xFFFFFFFF, -0.01f);
        date = Kit.text(h.sans(600), 13, 0xFFB9C2BC, 0.22f);
        mark = Kit.text(h.sans(700), 12, 0xFF8FA096, 0.34f, Paint.Align.RIGHT);
        eyebrow = Kit.text(h.sans(700), 14, 0xFFCFE9D9, 0.24f);
        line = Kit.text(h.sans(400), 22, 0xFFD5DCD7);
        btn = Kit.text(h.sans(700), 18, 0xFF06120B, 0f, Paint.Align.CENTER);
        btnDark = Kit.text(h.sans(600), 18, 0xFFFFFFFF, 0f, Paint.Align.CENTER);
        poster = Kit.text(h.sans(700), 14, 0xFFFFFFFF);
    }

    @Override
    public int fps(Home h) {
        return 15;
    }

    @Override
    public void release() {
        grain = null;
    }

    private void art(Canvas c, int color, float alpha) {
        fill.setShader(null);
        Kit.glow(c, 896, 302, 590, 432, Kit.a(color, 0.5f * alpha));
        float[] r = {210, 280, 360, 450, 550, 660};
        float[] w = {3, 2.5f, 2, 2, 1.5f, 1.5f};
        float[] o = {.55f, .42f, .3f, .2f, .12f, .07f};
        for (int i = 0; i < r.length; i++) {
            ringP.setStrokeWidth(w[i]);
            ringP.setColor(Kit.alpha(color, o[i] * alpha));
            c.drawCircle(920, 350, r[i], ringP);
        }
        fill.setShader(Kit.rad(880, 300, 190, Kit.light(color, 0.45f), color | 0xFF000000, Kit.dark(color, 0.8f)));
        fill.setAlpha(Math.round(255 * alpha));
        c.drawCircle(920, 350, 150, fill);
        fill.setShader(null);
        fill.setColor(Kit.alpha(Kit.dark(color, 0.85f), 0.85f * alpha));
        c.drawCircle(920, 350, 62, fill);
        fill.setColor(Kit.alpha(color, alpha));
        c.drawCircle(920, 350, 22, fill);
    }

    @Override
    public void draw(Canvas c, Home h) {
        Home.App a = h.focused();
        if (a == null) return;
        Home.App pa = h.app(h.prevFocus);
        int bg = Kit.dark(Kit.mix(pa.color, a.color, h.p), 0.94f);
        c.drawColor(bg);

        float push = Kit.smooth(Kit.wave(h.t, 28f));
        c.save();
        c.translate(-14 * push, -8 * push);
        c.scale(1f + 0.07f * push, 1f + 0.07f * push, 640, 360);
        if (h.p < 1f && pa != a) art(c, pa.color, 1f - h.p);
        art(c, a.color, h.p);
        c.restore();

        c.drawRect(0, 0, 1280, 720, grainPaint);
        fill.setShader(Kit.linAt(0, 0, 1280, 0, new int[]{Kit.alpha(bg, 0.96f), Kit.alpha(bg, 0.72f), bg & 0x00FFFFFF},
                new float[]{0f, 0.38f, 0.66f}));
        fill.setAlpha(255);
        c.drawRect(0, 0, 1280, 720, fill);
        fill.setShader(Kit.lin(0, 460, 0, 720, bg & 0x00FFFFFF, Kit.alpha(bg, 0.9f)));
        fill.setAlpha(255);
        c.drawRect(0, 460, 1280, 720, fill);
        fill.setShader(null);

        c.drawText(h.hm + " " + h.ampm, 72, 66, small);
        c.drawText(h.dateLong(), 72, 92, date);
        c.drawText("SINUX", 1208, 62, mark);

        // Eyebrow, the app's name in poster type, its line, and the two actions.
        float in = h.p;
        float dy = 26 * (1f - in);
        fill.setColor(Kit.alpha(a.color, in));
        c.drawCircle(77, 204, 5, fill);
        eyebrow.setAlpha(Math.round(255 * in));
        c.drawText(a.cat, 92, 209, eyebrow);
        String name = a.name.toUpperCase(Locale.ENGLISH);
        title.setTextSize(168);
        Kit.fit(title, name, 640);
        if (h.p < 1f && pa != a) {
            Paint old = new Paint(title);
            old.setTextSize(168);
            Kit.fit(old, pa.name.toUpperCase(Locale.ENGLISH), 640);
            old.setAlpha(Math.round(255 * (1f - h.p)));
            c.drawText(pa.name.toUpperCase(Locale.ENGLISH), 72, 372 - 20 * h.p, old);
        }
        title.setAlpha(Math.round(255 * in));
        c.drawText(name, 72, 372 + dy, title);
        line.setAlpha(Math.round(255 * in));
        c.drawText(a.line, 74, 414, line);

        fill.setColor(0xFFFFFFFF);
        Kit.rr(c, 72, 440, 112, 52, 26, fill);
        c.drawText("Open", 128, 472, btn);
        fill.setColor(0x10FFFFFF);
        Kit.rr(c, 198, 440, 132, 52, 26, fill);
        ringP.setStrokeWidth(1);
        ringP.setColor(0x5CFFFFFF);
        Kit.rr(c, 198, 440, 132, 52, 26, ringP);
        c.drawText("All apps", 264, 472, btnDark);

        // The posters, focused one raised with a ring.
        int n = h.apps.size();
        float[] ws = new float[n], hs = new float[n];
        float total = 0;
        for (int i = 0; i < n; i++) {
            float f = i == h.focus ? h.p : i == h.prevFocus ? 1f - h.p : 0f;
            ws[i] = Kit.lerp(92, 104, f);
            hs[i] = Kit.lerp(136, 152, f);
            total += ws[i] + (i > 0 ? 16 : 0);
        }
        float x = 1208 - total;
        for (int i = 0; i < n; i++) {
            Home.App ai = h.apps.get(i);
            float f = i == h.focus ? h.p : i == h.prevFocus ? 1f - h.p : 0f;
            float y = 672 - hs[i] - 14 * f;
            if (f > 0.01f) Kit.glow(c, x + ws[i] / 2, y + hs[i] * 0.7f, ws[i] * 1.1f, hs[i] * 0.6f, Kit.alpha(ai.color, 0.45f * f));
            fill.setShader(Kit.tileShader(ai.color, x, y, ws[i], hs[i]));
            fill.setAlpha(Math.round(255 * Kit.lerp(0.82f, 1f, f)));
            Kit.rr(c, x, y, ws[i], hs[i], 12, fill);
            fill.setShader(null);
            poster.setTextSize(Kit.lerp(14, 15, f));
            Kit.fit(poster, ai.name, ws[i] - 18);
            c.drawText(ai.name, x + 10, y + hs[i] - 12, poster);
            if (f > 0.01f) Kit.ring(c, x, y, ws[i], hs[i], 12, 3, Kit.alpha(0xFFFFFFFF, f));
            x += ws[i] + 16;
        }
    }
}
