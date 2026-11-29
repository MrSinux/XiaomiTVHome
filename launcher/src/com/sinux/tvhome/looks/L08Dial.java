package com.sinux.tvhome.looks;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.SweepGradient;

import java.util.Locale;

/** 08 Dial: a big machined dial like hi-fi gear, with your apps round the rim. */
final class L08Dial extends Look {

    L08Dial() {
        super(8, "Dial", "PLAYFUL · INDUSTRIAL");
    }

    private static final float CX = 470, CY = 410, STEP = 40, ORANGE_R = 270;
    private static final int ORANGE = 0xFFFF6A13;

    private Bitmap panel, knurl;
    private final Paint fill = Kit.paint(0), tick = Kit.stroke(0x733A3833, 1.5f), tickBig = Kit.stroke(0xFF3A3833, 3);
    private final Paint pointer = Kit.stroke(ORANGE, 5);
    private Paint label, labelOn, lcdDate, lcdClock, lcdAm, lcdApp, lcdLine, foot, hint;

    @Override
    public boolean wraps() {
        return true;
    }

    @Override
    public void prepare(Home h) {
        panel = Kit.cache(1280, 720);
        Canvas c = Kit.canvas(panel);
        Paint p = Kit.paint(0);
        p.setShader(Kit.lin(0, 0, 1280, 720, 0xFFEFEDE8, 0xFFDCD9D2));
        c.drawRect(0, 0, 1280, 720, p);
        Paint brush = Kit.paint(0x05000000);
        for (int y = 0; y < 720; y += 3) c.drawRect(0, y, 1280, y + 1, brush);
        // Knob shadow, the LCD window and the speaker grille.
        Kit.glow(c, CX, CY + 46, 230, 200, 0x593C372D);
        p.setShader(null);
        p.setColor(0xFF151714);
        Kit.rr(c, 820, 70, 388, 232, 18, p);
        p.setColor(0x12FFFFFF);
        c.drawRect(828, 301, 1200, 302, p);
        p.setColor(0xFFD3D0C9);
        Kit.rr(c, 820, 324, 388, 150, 18, p);
        p.setColor(0xFF8F8C85);
        for (float y = 338; y < 466; y += 14) for (float x = 834; x < 1200; x += 14) c.drawCircle(x, y, 2.2f, p);

        knurl = Kit.cache(360, 360);
        Canvas k = Kit.canvas(knurl);
        int[] cols = new int[180];
        for (int i = 0; i < cols.length; i++) cols[i] = i % 2 == 0 ? 0xFFB7B3AB : 0xFFDAD7D0;
        Paint kp = Kit.paint(0);
        kp.setShader(new SweepGradient(180, 180, cols, null));
        k.drawCircle(180, 180, 180, kp);

        label = Kit.text(h.font("spacegrotesk-500"), 19, 0xFF4A4843, 0.1f, Paint.Align.CENTER);
        labelOn = Kit.text(h.font("spacegrotesk-700"), 30, ORANGE, 0.08f, Paint.Align.CENTER);
        lcdDate = Kit.text(h.font("spacegrotesk-500"), 13, 0xFF9C9A92, 0.24f);
        lcdClock = Kit.text(h.font("spacegrotesk-500"), 76, 0xFFF2F1EC, -0.03f);
        lcdAm = Kit.text(h.font("spacegrotesk-500"), 22, 0xFFF2F1EC);
        lcdApp = Kit.text(h.font("spacegrotesk-700"), 26, 0xFFFF8A47, 0.04f);
        lcdLine = Kit.text(h.sans(400), 15, 0xFFBDBBB3);
        foot = Kit.text(h.font("spacegrotesk-700"), 13, 0xFF6A675F, 0.28f);
        hint = Kit.text(h.font("spacegrotesk-500"), 15, 0xFF5A5751, 0.2f, Paint.Align.CENTER);
    }

    @Override
    public void release() {
        panel = knurl = null;
    }

    /** A turn that overshoots a touch and settles, like a detent. */
    private static float detent(float p) {
        float s = 1.70158f, x = p - 1f;
        return x * x * ((s + 1) * x + s) + 1f;
    }

    @Override
    public void draw(Canvas c, Home h) {
        Home.App a = h.focused();
        if (a == null) return;
        Kit.blit(c, panel, 0, 0, 1280, 720);
        int n = h.apps.size();
        float raw = h.p >= 1f ? 1f : 1f - (float) Math.cbrt(1f - h.p);
        float delta = h.focus - h.prevFocus;
        if (h.dir > 0 && delta < 0) delta += n;
        if (h.dir < 0 && delta > 0) delta -= n;
        float pos = h.prevFocus + delta * detent(raw);

        // Scale ticks and the app names round the rim turn with the dial; the pointer stays on top.
        for (int d = -100; d <= 100; d += 10) {
            float ang = d - (pos * STEP) % 10;
            c.save();
            c.rotate(ang, CX, CY);
            c.drawLine(CX, CY - 206, CX, CY - 216, tick);
            c.restore();
        }
        for (int i = 0; i < n; i++) {
            float off = L02Carousel.offset(i, pos, n) * STEP;
            if (Math.abs(off) > 110) continue;
            c.save();
            c.rotate(off, CX, CY);
            c.drawLine(CX, CY - 204, CX, CY - 226, tickBig);
            c.restore();
            double r = Math.toRadians(off);
            float lx = CX + ORANGE_R * (float) Math.sin(r), ly = CY - ORANGE_R * (float) Math.cos(r) + 8;
            float on = Kit.clamp(1f - Math.abs(off) / STEP);
            String s = h.apps.get(i).name.toUpperCase(Locale.ENGLISH);
            if (on > 0.5f) {
                labelOn.setAlpha(Math.round(255 * on));
                c.drawText(s, lx + 10, ly + 2, labelOn);
                fill.setColor(Kit.alpha(ORANGE, on));
                c.drawCircle(lx - labelOn.measureText(s) / 2 - 6, ly - 9, 6, fill);
            } else {
                label.setAlpha(Math.round(255 * Kit.clamp(1.2f - Math.abs(off) / 110f)));
                c.drawText(s, lx, ly, label);
            }
        }
        c.drawLine(CX, CY - 202, CX, CY - 232, pointer);

        c.save();
        c.rotate(-pos * STEP, CX, CY);
        Kit.blit(c, knurl, CX - 180, CY - 180, 360, 360);
        c.restore();
        fill.setShader(Kit.rad(CX - 40, CY - 50, 190, 0xFFFFFFFF, 0xFFE4E1DA, 0xFFC6C2BA));
        fill.setAlpha(255);
        c.drawCircle(CX, CY, 154, fill);
        fill.setShader(Kit.rad(CX - 12, CY - 14, 60, 0xFFF2F0EC, 0xFFCFCBC3));
        c.drawCircle(CX, CY, 50, fill);
        fill.setShader(null);
        fill.setColor(ORANGE);
        Kit.rr(c, CX - 8, CY - 136, 16, 54, 8, fill);
        Kit.glow(c, CX, CY - 109, 22, 36, 0x59FF6A13);

        c.drawText("‹  TURN  ›      OK TO OPEN", CX, 646, hint);

        c.drawText(h.dateShort(), 848, 112, lcdDate);
        c.drawText(h.hm, 846, 186, lcdClock);
        c.drawText(h.ampm, 854 + lcdClock.measureText(h.hm), 186, lcdAm);
        lcdApp.setAlpha(Math.round(255 * (0.4f + 0.6f * h.p)));
        c.drawText(a.name, 848, 244, lcdApp);
        String ln = a.cat.charAt(0) + a.cat.substring(1).toLowerCase(Locale.ENGLISH) + " · " + a.line;
        lcdLine.setTextSize(15);
        Kit.fit(lcdLine, ln, 340);
        c.drawText(ln, 848, 272, lcdLine);
        c.drawText("TV HOME", 820, 500, foot);
        Paint r = new Paint(foot);
        r.setTextAlign(Paint.Align.RIGHT);
        c.drawText("SINUX · MODEL 2.0", 1208, 500, r);
    }
}
