package com.sinux.tvhome.looks;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.Shader;

import java.util.Locale;
import java.util.Random;

/**
 * 19 Film Strip: each app is a frame on a strip of film, lit by the projector, the rest in faded
 * sepia. Left and Right wind the reel to the next frame; the strip sways a little in the warmth.
 */
final class L19FilmStrip extends Look {

    L19FilmStrip() {
        super(19, "Film Strip", "CINEMATIC · PLAYFUL");
    }

    /** The strip and its frames. The pitch is a whole number of sprocket holes so the reel winds seamlessly. */
    private static final float SY = 190, SH = 300, FY = SY + 52, FH = 196, FW = 300, FWON = 330, PITCH = 336, HOLE = 48;
    private static final int BASE = 0xFF1B1814, ROOM = 0xFF0D0B09;

    private Bitmap holes;
    private BitmapShader holeShader;
    private final android.graphics.Matrix hm = new android.graphics.Matrix();
    private ColorMatrixColorFilter faded;
    private Shader projector, shadeBelow, shadeAbove;
    private Shader[] grads = new Shader[0];
    private final Paint fill = Kit.paint(0), sp = Kit.paint(0xFF000000), old = Kit.paint(0xFF000000),
            strip = Kit.paint(BASE), rings = Kit.stroke(0xFFFFFFFF, 2), border = Kit.stroke(0xFFF4ECD9, 3);
    private Paint clockP, dateP, edge, title, line, hint, name;
    private final Random rnd = new Random(19);
    private int nameDim;

    @Override
    public boolean wraps() {
        return true;
    }

    @Override
    public int fps(Home h) {
        return 12;
    }

    @Override
    public void prepare(Home h) {
        clockP = Kit.text(h.font("courierprime-700"), 34, 0xFFE9E1CF);
        dateP = Kit.text(h.font("courierprime-400"), 16, 0xFF9C9384, 0.14f, Paint.Align.RIGHT);
        edge = Kit.text(h.font("courierprime-700"), 11, 0xFFE08A3C, 0.24f);
        title = Kit.text(h.font("courierprime-700"), 46, 0xFFF1E9D6, 0.06f, Paint.Align.CENTER);
        line = Kit.text(h.font("courierprime-400"), 20, 0xFFB8AE9C, 0f, Paint.Align.CENTER);
        hint = Kit.text(h.sans(600), 13, 0xFF7D7466, 0.22f, Paint.Align.CENTER);
        name = Kit.text(h.font("courierprime-700"), 22, 0xFFFFFFFF);

        // Faded frames: sepia at 60%, then half brightness, like the sample.
        float[] s = {0.393f, 0.769f, 0.189f, 0.349f, 0.686f, 0.168f, 0.272f, 0.534f, 0.131f};
        float[] m = new float[20];
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) m[r * 5 + c] = 0.5f * ((r == c ? 0.4f : 0f) + 0.6f * s[r * 3 + c]);
        }
        m[18] = 1f;
        faded = new ColorMatrixColorFilter(new ColorMatrix(m));
        old.setColorFilter(faded);
        nameDim = Kit.mix(0xFFFFFFFF, 0xFFFFFFF0, 0.6f);
        nameDim = 0xFF000000 | (Math.round(((nameDim >> 16) & 0xFF) * 0.5f) << 16)
                | (Math.round(((nameDim >> 8) & 0xFF) * 0.5f) << 8) | Math.round((nameDim & 0xFF) * 0.5f);

        projector = Kit.rad(0, 0, 322, 0x29FFECC8, 0x12FFECC8, 0x00FFECC8);
        // The strip's shadow, as soft bands above and below it (cheaper than blurring every frame).
        shadeBelow = Kit.lin(0, SY + SH - 20, 0, SY + SH + 70, 0xB3000000, 0x00000000);
        shadeAbove = Kit.lin(0, SY - 34, 0, SY + 6, 0x00000000, 0x59000000);
        grads = new Shader[h.apps.size()];
        for (int i = 0; i < grads.length; i++) {
            int col = h.apps.get(i).color;
            grads[i] = Kit.linAt(0, 0, FWON * 0.55f, FH * 1.1f, new int[]{Kit.dark(col, 0.8f),
                    Kit.mix(Kit.dark(col, 0.45f), col, 0.3f), col | 0xFF000000}, new float[]{0f, 0.55f, 1f});
        }

        // One stretch of film base with its two sprocket holes, tiled along the strip.
        holes = Kit.cache(HOLE, SH);
        Canvas c = Kit.canvas(holes);
        c.drawColor(BASE);
        Paint p = Kit.paint(ROOM);
        Kit.rr(c, 14, 12, 20, 18, 3, p);
        Kit.rr(c, 14, SH - 30, 20, 18, 3, p);
        holeShader = new BitmapShader(holes, Shader.TileMode.REPEAT, Shader.TileMode.CLAMP);
        sp.setShader(null);
    }

    @Override
    public void release() {
        holes = null;
        holeShader = null;
        grads = new Shader[0];
    }

    @Override
    public void draw(Canvas c, Home h) {
        Home.App a = h.focused();
        int n = h.apps.size();
        if (a == null || holes == null) return;
        c.drawColor(ROOM);
        c.save();
        c.translate(640, 360);
        c.scale(1f, 232f / 322f);
        sp.setShader(projector);
        c.drawCircle(0, 0, 322, sp);
        c.restore();

        c.drawText(h.hm + " " + h.ampm, 72, 71, clockP);
        c.drawText(h.dateShort() + " · FRAME " + (h.focus < 9 ? "0" : "") + (h.focus + 1), 1208, 71, dateP);

        // The strip: it sways, and winds a frame at a time.
        float sway = -24f * Kit.smooth(Kit.wave(h.t, 9f));
        float pos = L02Carousel.spin(h);
        sp.setShader(shadeBelow);
        c.drawRect(0, SY + SH - 20, 1280, SY + SH + 70, sp);
        sp.setShader(shadeAbove);
        c.drawRect(0, SY - 34, 1280, SY + 6, sp);
        c.drawRect(-20, SY, 1300, SY + SH, strip);
        hm.setScale(1f / Kit.S, 1f / Kit.S);
        hm.postTranslate(sway - pos * PITCH + 640 - FWON / 2, SY);
        holeShader.setLocalMatrix(hm);
        sp.setShader(holeShader);
        c.drawRect(-20, SY, 1300, SY + SH, sp);

        for (int i = 0; i < n; i++) {
            float k = L02Carousel.offset(i, pos, n), ak = Math.min(1f, Math.abs(k)), f = 1f - ak;
            float w = Kit.lerp(FW, FWON, f);
            float cx = 640 + sway + k * PITCH + Math.signum(k) * ak * (FWON - FW) / 2;
            float x0 = cx - w / 2;
            if (x0 > 1290 || x0 + w < -10) continue;
            frame(c, h.apps.get(i), i, x0, w, f);
            c.drawText("SINUX 400 · " + (21 + i) + "A", x0 + 10, SY + 45, edge);
        }

        float al = Kit.clamp(h.p);
        title.setAlpha(Math.round(255 * al));
        c.drawText(a.name.toUpperCase(Locale.ENGLISH), 640, 570, title);
        line.setAlpha(Math.round(255 * al));
        String l = a.line.isEmpty() ? "" : Character.toLowerCase(a.line.charAt(0)) + a.line.substring(1);
        c.drawText(l, 640, 609, line);
        c.drawText("LEFT AND RIGHT WIND THE REEL · OK TO OPEN", 640, 644, hint);
    }

    /** One frame: faded sepia, or lit in full colour (with a border and a flicker) when it's the one you're on. */
    private void frame(Canvas c, Home.App a, int i, float x, float w, float f) {
        if (f > 0f) Kit.glow(c, x + w / 2, FY + FH / 2, w / 2 + 46, FH / 2 + 46, Kit.alpha(0xFFFFECC8, 0.3f * f));
        c.save();
        c.translate(x, FY);
        c.scale(w / FWON, 1f);
        Shader g = i < grads.length ? grads[i] : null;
        if (f < 1f) {
            old.setShader(g);
            Kit.rr(c, 0, 0, FWON, FH, 6, old);
        }
        if (f > 0f) {
            sp.setShader(g);
            sp.setAlpha(Math.round(255 * f));
            Kit.rr(c, 0, 0, FWON, FH, 6, sp);
            sp.setAlpha(255);
            c.save();
            c.clipRect(0, 0, FWON, FH);
            rings.setColor(Kit.alpha(0xFFFFFFFF, 0.25f * f));
            rings.setStrokeWidth(2);
            c.drawCircle(250, 70, 36, rings);
            c.drawCircle(250, 70, 66, rings);
            rings.setStrokeWidth(1.5f);
            c.drawCircle(250, 70, 98, rings);
            c.restore();
            fill.setColor(Kit.alpha(0xFF000000, f * rnd.nextFloat() * 0.08f));
            Kit.rr(c, 0, 0, FWON, FH, 6, fill);
        }
        c.restore();
        if (f > 0f) {
            border.setColor(Kit.alpha(0xFFF4ECD9, f));
            Kit.rr(c, x - 1.5f, FY - 1.5f, w + 3, FH + 3, 7.5f, border);
        }
        name.setTextSize(Kit.lerp(22, 32, f));
        name.setColor(Kit.mix(nameDim, 0xFFFFFFFF, f));
        Kit.fit(name, a.name, w - 30);
        c.drawText(a.name, x + Kit.lerp(14, 16, f), FY + FH - Kit.lerp(20, 22, f), name);
    }
}
