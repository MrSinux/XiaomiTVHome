package com.sinux.tvhome.looks;

import android.graphics.Camera;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;

/** 02 Carousel: big cards on a 3D ring; left and right spin it and the front card lights up. */
final class L02Carousel extends Look {

    L02Carousel() {
        super(2, "Carousel", "DEPTH · MOTION");
    }

    private static final float W = 400, H = 225;
    private static final float[] KX = {0, 330, 560, 400}, KZ = {0, 220, 520, 800}, KR = {0, -38, -58, -80},
            KA = {1f, .8f, .5f, .18f};

    private final Camera cam = new Camera();
    private final Matrix m = new Matrix();
    private final Path card = new Path();
    private final Paint fill = Kit.paint(0), sheen = Kit.paint(0);
    private Paint clock, ampm, date, mark, name, line, cardName;
    private final Paint ringP = Kit.stroke(0x48FFFFFF, 1.5f), arrow = Kit.stroke(0xFFFFFFFF, 2.4f);

    @Override
    public void prepare(Home h) {
        cam.setLocation(0, 0, -16);
        card.reset();
        card.addRoundRect(0, 0, W, H, 22, 22, Path.Direction.CW);
        clock = Kit.text(h.sans(300), 56, 0xFFFFFFFF, -0.02f);
        ampm = Kit.text(h.sans(600), 18, 0xFFC9CFDB);
        date = Kit.text(h.sans(600), 14, 0xFF9AA3B5, 0.22f);
        mark = Kit.text(h.sans(700), 12, 0xFF8790A3, 0.34f, Paint.Align.RIGHT);
        name = Kit.text(h.sans(800), 34, 0xFFFFFFFF, -0.02f, Paint.Align.CENTER);
        line = Kit.text(h.sans(400), 20, 0xFFD3D8E2, 0f, Paint.Align.CENTER);
        cardName = Kit.text(h.sans(800), 30, 0xFFFFFFFF);
    }

    @Override
    public boolean wraps() {
        return true;
    }

    @Override
    public int fps(Home h) {
        return 30;
    }

    private static float key(float[] k, float d) {
        d = Math.min(3f, Math.abs(d));
        int i = (int) Math.floor(d);
        if (i >= 3) return k[3];
        return Kit.lerp(k[i], k[i + 1], d - i);
    }

    /** Where the ring stands now, as a fractional app index. */
    static float spin(Home h) {
        int n = h.apps.size();
        float delta = h.focus - h.prevFocus;
        if (h.dir > 0 && delta < 0) delta += n;
        if (h.dir < 0 && delta > 0) delta -= n;
        return h.prevFocus + delta * h.p;
    }

    static float offset(float i, float pos, int n) {
        float k = i - pos;
        float half = n / 2f;
        while (k >= half) k -= n;
        while (k < -half) k += n;
        return k;
    }

    @Override
    public void draw(Canvas c, Home h) {
        Home.App a = h.focused();
        if (a == null) return;
        Home.App pa = h.app(h.prevFocus);
        int glowC = Kit.mix(pa.color, a.color, h.p);
        fill.setShader(Kit.lin(0, 0, 0, 720, 0xFF07090F, 0xFF0C1020, 0xFF05060A));
        fill.setAlpha(255);
        c.drawRect(0, 0, 1280, 720, fill);
        fill.setShader(null);
        Kit.glow(c, 640, 317, 512, 331, Kit.alpha(glowC, 0.3f));
        fill.setShader(Kit.lin(0, 470, 0, 720, 0x09FFFFFF, 0x00FFFFFF));
        fill.setAlpha(255);
        c.drawRect(0, 470, 1280, 720, fill);
        fill.setShader(null);

        c.drawText(h.hm, 72, 92, clock);
        float x = 72 + clock.measureText(h.hm) + 8;
        c.drawText(h.ampm, x, 92, ampm);
        c.drawText(h.dateLong(), x + ampm.measureText(h.ampm) + 18, 90, date);
        c.drawText("SINUX", 1208, 74, mark);

        int n = h.apps.size();
        float pos = spin(h);
        Integer[] order = new Integer[n];
        final float[] ks = new float[n];
        for (int i = 0; i < n; i++) {
            order[i] = i;
            ks[i] = offset(i, pos, n);
        }
        java.util.Arrays.sort(order, (p, q) -> Float.compare(Math.abs(ks[q]), Math.abs(ks[p])));
        float bob = -8 * Kit.wave(h.t, 6.4f);
        for (int idx : order) {
            float k = ks[idx];
            float ak = Math.abs(k);
            if (ak > 3f) continue;
            float sx = Math.signum(k);
            float alpha = key(KA, k);
            float front = Kit.clamp(1f - ak);
            cam.save();
            cam.translate(sx * key(KX, k), 0, key(KZ, k));
            cam.rotateY(sx * key(KR, k));
            cam.getMatrix(m);
            cam.restore();
            m.preTranslate(-W / 2, -H / 2);
            m.postTranslate(640, 252 + bob * front);
            c.save();
            c.concat(m);
            Home.App ai = h.apps.get(idx);
            if (front > 0.01f) Kit.glow(c, W / 2, H * 0.7f, W * 0.75f, H * 0.7f, Kit.alpha(ai.color, 0.45f * front));
            Kit.tile(c, ai, 0, 0, W, H, 22, alpha, cardName);
            if (front > 0.01f) {
                // Reflection on the floor, then the ring and a glint sweeping across.
                c.save();
                c.translate(0, H * 2 + 18);
                c.scale(1, -1);
                Kit.tile(c, ai, 0, 0, W, H, 22, 0.2f * front, null);
                c.restore();
                fill.setShader(Kit.lin(0, H + 18, 0, H + 18 + H * 0.55f, 0x660C1020, 0xFF0A0D18));
                fill.setAlpha(255);
                c.drawRect(-20, H + 16, W + 20, H + 18 + H + 4, fill);
                fill.setShader(null);
                Kit.ring(c, 0, 0, W, H, 22, 3, Kit.alpha(0xFFFFFFFF, front));
                float ph = (h.t % 4.5f) / 4.5f;
                if (ph < 0.55f) {
                    float sxp = Kit.lerp(-0.4f, 1.4f, ph / 0.55f) * W;
                    c.save();
                    c.clipPath(card);
                    c.skew(-0.32f, 0);
                    sheen.setShader(Kit.lin(sxp - 45, 0, sxp + 45, 0, 0x00FFFFFF, Kit.alpha(0xFFFFFFFF, 0.28f * front), 0x00FFFFFF));
                    c.drawRect(sxp - 45 + 40, 0, sxp + 45 + 80, H, sheen);
                    c.restore();
                }
            }
            c.restore();
        }

        name.setAlpha(Math.round(255 * (0.4f + 0.6f * h.p)));
        c.drawText(a.name, 640, 540, name);
        c.drawText(a.line, 640, 574, line);
        float dw = 26 + (n - 1) * 14, dx = 640 - dw / 2;
        for (int i = 0; i < n; i++) {
            fill.setColor(i == h.focus ? 0xFFFFFFFF : 0x59FFFFFF);
            float w = i == h.focus ? 26 : 6;
            Kit.rr(c, dx, 609, w, 6, 3, fill);
            dx += w + 8;
        }
        c.drawCircle(640 - dw / 2 - 40, 612, 22, ringP);
        c.drawCircle(640 + dw / 2 + 40, 612, 22, ringP);
        Kit.chevron(c, 640 - dw / 2 - 41, 612, 16, -1, arrow);
        Kit.chevron(c, 640 + dw / 2 + 41, 612, 16, 1, arrow);
    }
}
