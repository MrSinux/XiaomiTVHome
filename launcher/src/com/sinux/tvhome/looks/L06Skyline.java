package com.sinux.tvhome.looks;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Shader;

/** 06 KL Skyline: Kuala Lumpur behind your apps, under a sky that follows the real clock. */
final class L06Skyline extends Look {

    L06Skyline() {
        super(6, "KL Skyline", "PHOTOGRAPHIC · LIVE");
    }

    // Sky colours (top, middle, low, horizon) at times of day, in hours.
    private static final float[] AT = {0, 5f, 6.5f, 8f, 17f, 18.75f, 20f, 24};
    private static final int[][] SKY = {
            {0xFF040922, 0xFF121A44, 0xFF2C2456, 0xFFB8644E},
            {0xFF040922, 0xFF121A44, 0xFF2C2456, 0xFFB8644E},
            {0xFF1B2A5A, 0xFF6B5A8E, 0xFFE8907A, 0xFFFFC58A},
            {0xFF2F6FD0, 0xFF5D97E0, 0xFFA9CBEF, 0xFFE6EEF5},
            {0xFF2F6FD0, 0xFF5D97E0, 0xFFA9CBEF, 0xFFE6EEF5},
            {0xFF1A2050, 0xFF6A3D7A, 0xFFE0685A, 0xFFFFB067},
            {0xFF040922, 0xFF121A44, 0xFF2C2456, 0xFFB8644E},
            {0xFF040922, 0xFF121A44, 0xFF2C2456, 0xFFB8644E},
    };

    private Bitmap back, towers, front, windows;
    private final Paint fill = Kit.paint(0), tint = new Paint(Paint.FILTER_BITMAP_FLAG), star = Kit.paint(0);
    private final Paint arc = Kit.stroke(0x59FFFFFF, 1.5f);
    private Paint place, clock, ampm, date, mark, tileName;

    @Override
    public void prepare(Home h) {
        back = Kit.cache(1280, 720);
        Canvas c = Kit.canvas(back);
        Paint white = Kit.paint(0xFFFFFFFF);
        c.drawPath(Kit.svg("M0 540 L0 470 L40 470 L40 440 L90 440 L90 500 L130 500 L130 420 L180 420 L180 480 L230 480 "
                + "L230 455 L300 455 L300 395 L350 395 L350 470 L400 470 L400 520 Z"), white);
        c.drawPath(Kit.svg("M700 520 L700 430 L760 430 L760 380 L800 380 L800 450 L840 450 L840 500 L960 500 L960 410 "
                + "L1010 410 L1010 360 L1060 360 L1060 440 L1120 440 L1120 400 L1180 400 L1180 470 L1280 470 L1280 540 Z"), white);
        // KL Tower: shaft, pod, antenna.
        c.drawRect(878, 250, 894, 550, white);
        Kit.rr(c, 858, 214, 56, 40, 14, white);
        c.drawRect(884, 120, 888, 216, white);

        towers = Kit.cache(1280, 720);
        c = Kit.canvas(towers);
        Path t1 = Kit.svg("M452 560 L452 300 L458 300 L458 262 L464 262 L464 232 L470 232 L470 206 L476 206 L478 150 "
                + "L480 206 L486 206 L486 232 L492 232 L492 262 L498 262 L498 300 L504 300 L504 560 Z");
        Path t2 = new Path(t1);
        t2.offset(108, 0);
        Paint metal = Kit.paint(0);
        metal.setShader(Kit.lin(452, 0, 504, 0, 0xFF7C8399, 0xFFE4E8F2, 0xFF6A7186));
        c.drawPath(t1, metal);
        metal.setShader(Kit.lin(560, 0, 612, 0, 0xFF7C8399, 0xFFE4E8F2, 0xFF6A7186));
        c.drawPath(t2, metal);
        c.drawRect(504, 372, 560, 379, Kit.paint(0xFFC8CDDA));
        Paint v = Kit.stroke(0xFFAEB4C4, 3);
        c.drawPath(Kit.svg("M504 379 L532 404 L560 379"), v);
        Paint seam = Kit.stroke(0x40FFFFFF, 1);
        c.drawLine(478, 300, 478, 560, seam);
        c.drawLine(586, 300, 586, 560, seam);

        String fr = "M0 720 L0 520 L60 520 L60 480 L120 480 L120 540 L200 540 L200 470 L260 470 L260 510 L330 510 "
                + "L330 460 L420 460 L420 530 L640 530 L640 490 L700 490 L700 455 L780 455 L780 520 L860 520 L860 470 "
                + "L940 470 L940 520 L1040 520 L1040 480 L1100 480 L1100 430 L1160 430 L1160 500 L1280 500 L1280 720 Z";
        front = Kit.cache(1280, 720);
        Kit.canvas(front).drawPath(Kit.svg(fr), white);
        windows = Kit.cache(1280, 720);
        c = Kit.canvas(windows);
        Bitmap cell = Bitmap.createBitmap(9, 12, Bitmap.Config.ARGB_8888);
        new Canvas(cell).drawRect(2, 3, 5, 7, Kit.paint(0x8CF6C76A));
        Paint pat = new Paint();
        pat.setShader(new BitmapShader(cell, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT));
        c.drawPath(Kit.svg(fr), pat);

        place = Kit.text(h.sans(700), 13, 0xFFC9C6E0, 0.3f);
        clock = Kit.text(h.sans(300), 72, 0xFFFFFFFF, -0.03f);
        ampm = Kit.text(h.sans(600), 20, 0xFFDAD7EC);
        date = Kit.text(h.sans(600), 14, 0xFFB3AFCF, 0.22f);
        mark = Kit.text(h.sans(700), 12, 0xFFB3AFCF, 0.34f, Paint.Align.RIGHT);
        tileName = Kit.text(h.sans(700), 16, 0xFFFFFFFF);
    }

    @Override
    public void release() {
        back = towers = front = windows = null;
    }

    @Override
    public int fps(Home h) {
        return 2;
    }

    private static int[] sky(float hour) {
        int i = 0;
        while (i < AT.length - 2 && hour >= AT[i + 1]) i++;
        float f = (hour - AT[i]) / (AT[i + 1] - AT[i]);
        int[] out = new int[4];
        for (int k = 0; k < 4; k++) out[k] = Kit.mix(SKY[i][k], SKY[i + 1][k], Kit.smooth(f));
        return out;
    }

    /** 1 at night, 0 in the day. */
    private static float night(float hour) {
        if (hour < 5f || hour >= 20f) return 1f;
        if (hour < 7f) return 1f - (hour - 5f) / 2f;
        if (hour >= 18f) return (hour - 18f) / 2f;
        return 0f;
    }

    private void layer(Canvas c, Bitmap b, int color) {
        tint.setColorFilter(new PorterDuffColorFilter(color, PorterDuff.Mode.SRC_IN));
        c.drawBitmap(b, null, new android.graphics.RectF(0, 0, 1280, 720), tint);
    }

    @Override
    public void draw(Canvas c, Home h) {
        float hour = h.hour + h.minute / 60f;
        float nt = night(hour);
        int[] s = sky(hour);
        fill.setShader(Kit.linAt(0, 0, 0, 662, s, new float[]{0f, 0.38f, 0.62f, 1f}));
        fill.setAlpha(255);
        c.drawRect(0, 0, 1280, 720, fill);
        fill.setShader(null);

        if (nt > 0.05f) {
            float[][] st = {{120, 60}, {300, 120}, {700, 48}, {820, 140}, {1210, 150}, {560, 96}, {200, 200}, {980, 210}};
            for (float[] p : st) {
                star.setColor(Kit.alpha(0xFFFFFFFF, nt * (0.35f + 0.3f * Kit.wave(h.t + p[0], 4f))));
                c.drawCircle(p[0], p[1], 1.1f, star);
            }
        }
        // The moon by night, the sun by day, moving along the sky with the clock.
        float f = nt > 0.5f ? ((hour + 6f) % 24f) / 12f : (hour - 6f) / 12f;
        f = Kit.clamp(f);
        float bx = 140 + 1000 * f, by = 110 + 150 * (1f - (float) Math.sin(Math.PI * f));
        if (nt > 0.5f) {
            Kit.glow(c, bx, by, 70, 70, 0x59F3F0E6);
            fill.setColor(0xFFF2EEE3);
            c.drawCircle(bx, by, 20, fill);
        } else {
            Kit.glow(c, bx, by, 110, 110, 0x80FFF4D0);
            fill.setColor(0xFFFFF6DC);
            c.drawCircle(bx, by, 24, fill);
        }

        layer(c, back, Kit.mix(0xFF7C8FB0, 0xFF141433, nt));
        tint.setColorFilter(null);
        tint.setAlpha(Math.round(255 * Kit.lerp(0.75f, 1f, nt)));
        c.drawBitmap(towers, null, new android.graphics.RectF(0, 0, 1280, 720), tint);
        tint.setAlpha(255);
        fill.setColor(Kit.alpha(0xFFF6C76A, 0.7f * nt));
        c.drawRect(866, 222, 906, 228, fill);
        if (nt > 0.3f) {
            fill.setColor(Kit.alpha(0xFFFF4A4A, nt * (0.35f + 0.65f * ((int) (h.t * 2) % 2))));
            c.drawCircle(886, 118, 3, fill);
        }
        layer(c, front, Kit.mix(0xFF54627E, 0xFF0B0A1F, nt));
        tint.setColorFilter(null);
        if (nt > 0.05f) {
            tint.setAlpha(Math.round(255 * nt));
            c.drawBitmap(windows, null, new android.graphics.RectF(0, 0, 1280, 720), tint);
            tint.setAlpha(255);
        }
        fill.setShader(Kit.lin(0, 470, 0, 720, 0x00060612, 0xDB060612));
        fill.setAlpha(255);
        c.drawRect(0, 470, 1280, 720, fill);
        fill.setShader(Kit.lin(0, 0, 0, 230, Kit.alpha(0xFF060612, 0.35f * (1f - nt)), 0x00060612));
        c.drawRect(0, 0, 1280, 230, fill);
        fill.setShader(null);

        String when = nt > 0.6f ? "NIGHT" : hour < 12 ? "MORNING" : hour < 17 ? "AFTERNOON" : "EVENING";
        c.drawText("KUALA LUMPUR · " + when, 72, 58, place);
        c.drawText(h.hm, 68, 132, clock);
        c.drawText(h.ampm, 76 + clock.measureText(h.hm), 132, ampm);
        c.drawText(h.dateLong(), 72, 160, date);
        c.drawText("SINUX", 1208, 60, mark);
        Path p = Kit.svg("M1058 112 Q1133 60 1208 112");
        c.drawPath(p, arc);
        fill.setColor(nt > 0.5f ? 0xFFF2EEE3 : 0xFFFFE9A8);
        float ax = 1058 + 150 * f, ay = 112 - 52 * 4 * f * (1 - f) * 0.5f;
        c.drawCircle(ax, ay, 5, fill);

        float x = 72;
        for (int i = 0; i < h.apps.size(); i++) {
            Home.App ai = h.apps.get(i);
            float g = i == h.focus ? h.p : i == h.prevFocus ? 1f - h.p : 0f;
            float w = Kit.lerp(150, 178, g), ht = Kit.lerp(88, 104, g), y = 676 - ht;
            if (g > 0.01f) Kit.glow(c, x + w / 2, y + ht * 0.7f, w * 0.7f, ht * 0.6f, Kit.alpha(ai.color, 0.45f * g));
            Kit.tile(c, ai, x, y, w, ht, 16, Kit.lerp(0.82f, 1f, g), tileName);
            if (g > 0.01f) Kit.ring(c, x, y, w, ht, 16, 3, Kit.alpha(0xFFFFFFFF, g));
            x += w + 14;
        }
    }
}
