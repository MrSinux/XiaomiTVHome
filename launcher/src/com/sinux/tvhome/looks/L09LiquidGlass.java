package com.sinux.tvhome.looks;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;

import java.util.Locale;

/** 09 Liquid Glass: thick, bright glass lenses over a vivid colour field. */
final class L09LiquidGlass extends Look {

    L09LiquidGlass() {
        super(9, "Liquid Glass", "GLASS AND LIGHT");
    }

    private Bitmap field;
    private final Paint fill = Kit.paint(0), rim = Kit.stroke(0, 1.5f);
    private Paint greet, clock, date, mark, lensName, label, caption;

    @Override
    public void prepare(Home h) {
        field = Kit.cache(1280, 720);
        Canvas c = Kit.canvas(field);
        c.drawColor(0xFF2A0F4A);
        Kit.glow(c, 154, 130, 560, 560, 0xFFFF3D9A);
        Kit.glow(c, 230, 662, 560, 560, 0xFFFF9A3D);
        Kit.glow(c, 1126, 504, 600, 600, 0xFF3D7BFF);
        Kit.glow(c, 1050, 58, 520, 520, 0xFF8B3DFF);
        Kit.glow(c, 350, 510, 150, 150, 0xFF3DE0FF);

        greet = Kit.text(h.sans(700), 14, 0xE0FFFFFF, 0.24f);
        clock = Kit.text(h.sans(600), 116, 0xFFFFFFFF, -0.05f);
        clock.setShadowLayer(20, 0, 2, 0x59FFFFFF);
        date = Kit.text(h.sans(600), 15, 0xD9FFFFFF, 0.2f);
        mark = Kit.text(h.sans(800), 12, 0xD9FFFFFF, 0.34f, Paint.Align.RIGHT);
        lensName = Kit.text(h.sans(800), 26, 0xFFFFFFFF, -0.01f, Paint.Align.CENTER);
        label = Kit.text(h.sans(700), 16, 0xFFFFFFFF, 0f, Paint.Align.CENTER);
        caption = Kit.text(h.sans(600), 15, 0xEBFFFFFF, 0f, Paint.Align.CENTER);
    }

    @Override
    public void release() {
        field = null;
    }

    @Override
    public int fps(Home h) {
        return 15;
    }

    private void lens(Canvas c, float cx, float cy, float r, int color, float on) {
        Kit.glow(c, cx, cy + r * 0.55f, r * 1.25f, r * 0.7f, Kit.alpha(Kit.mix(0xFF1E003C, Kit.dark(color, 0.6f), on), 0.4f));
        fill.setShader(Kit.lin(cx - r, cy - r, cx + r, cy + r, Kit.alpha(Kit.mix(0xFFFFFFFF, color, on), 0.16f + 0.4f * on),
                Kit.alpha(0xFFFFFFFF, 0.12f)));
        fill.setAlpha(255);
        c.drawCircle(cx, cy, r, fill);
        fill.setShader(Kit.rad(cx, cy + r * 0.35f, r, 0x00000000, 0x00000000, Kit.alpha(0xFF14002A, 0.22f)));
        c.drawCircle(cx, cy, r, fill);
        fill.setShader(Kit.rad(cx - r * 0.4f, cy - r * 0.48f, r * 0.55f, 0xD9FFFFFF, 0x00FFFFFF));
        c.drawCircle(cx, cy, r, fill);
        fill.setShader(null);
        rim.setStrokeWidth(Kit.lerp(1.5f, 2.2f, on));
        rim.setColor(Kit.alpha(0xFFFFFFFF, Kit.lerp(0.5f, 0.85f, on)));
        c.drawCircle(cx, cy, r, rim);
    }

    @Override
    public void draw(Canvas c, Home h) {
        Home.App a = h.focused();
        if (a == null) return;
        Kit.blit(c, field, 0, 0, 1280, 720);
        float w = Kit.smooth(Kit.wave(h.t, 18f));
        Home.App pa = h.app(h.prevFocus);
        int blob = Kit.mix(pa.color, a.color, h.p);
        Kit.glow(c, 850 - 60 * w, 330 + 30 * w, 220 * (1 + .1f * w), 220 * (1 + .1f * w), Kit.alpha(Kit.light(blob, 0.25f), 0.95f));
        Kit.glow(c, 820 - 60 * w, 300 + 30 * w, 90, 90, 0x99FFE27A);

        // The glass clock slab.
        fill.setShader(Kit.lin(72, 56, 542, 286, 0x57FFFFFF, 0x14FFFFFF));
        fill.setAlpha(255);
        Kit.rr(c, 72, 56, 470, 230, 40, fill);
        fill.setShader(Kit.lin(0, 56, 0, 120, 0x30FFFFFF, 0x00FFFFFF));
        Kit.rr(c, 74, 58, 466, 60, 38, fill);
        fill.setShader(null);
        rim.setStrokeWidth(1.5f);
        rim.setColor(0x99FFFFFF);
        Kit.rr(c, 72, 56, 470, 230, 40, rim);
        c.drawText(h.greeting.toUpperCase(Locale.ENGLISH), 108, 104, greet);
        c.drawText(h.hm, 100, 216, clock);
        c.drawText(h.dateLong(), 108, 252, date);
        c.drawText("SINUX", 1208, 76, mark);

        int n = h.apps.size();
        float span = 1136, x0 = 72;
        for (int i = 0; i < n; i++) {
            Home.App ai = h.apps.get(i);
            float on = i == h.focus ? h.p : i == h.prevFocus ? 1f - h.p : 0f;
            float r = Kit.lerp(64, 84, on);
            float cx = x0 + 84 + (span - 168) * (n == 1 ? 0.5f : i / (float) (n - 1));
            float cy = 666 - 40 - r;
            lens(c, cx, cy, r, ai.color, on);
            if (on > 0.5f) {
                lensName.setAlpha(Math.round(255 * (on - 0.5f) * 2));
                Kit.fit(lensName, ai.name, r * 1.7f);
                c.drawText(ai.name, cx, cy + 9, lensName);
                lensName.setTextSize(26);
                c.drawText(ai.line.length() > 30 ? ai.cat.charAt(0) + ai.cat.substring(1).toLowerCase(Locale.ENGLISH) : ai.line,
                        cx, 660, caption);
            } else {
                fill.setColor(ai.color | 0xFF000000);
                c.drawCircle(cx, cy, 7, fill);
                c.drawText(ai.name, cx, 660, label);
            }
        }
    }
}
