package com.sinux.tvhome.looks;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;

/** 05 Aurora: northern lights drift behind frosted glass tiles, tinted by the app you're on. */
final class L05Aurora extends Look {

    L05Aurora() {
        super(5, "Aurora", "GLASS AND LIGHT · MOTION");
    }

    private final Path ridge = new Path();
    private final Paint fill = Kit.paint(0), edge = Kit.stroke(0, 1), ridgeP = Kit.paint(0xFF040714), star = Kit.paint(0);
    private Paint greet, clock, date, mark, title, line, tileOn, tileOff;
    private static final float[][] STARS = {{90, 70, 1.2f}, {240, 160, 1f}, {420, 58, 1.1f}, {610, 210, .9f},
            {980, 64, 1.2f}, {1150, 190, 1f}, {1220, 80, .9f}, {760, 40, 1f}, {330, 250, .8f}, {1060, 280, .8f}};

    @Override
    public void prepare(Home h) {
        ridge.reset();
        float[] pts = {0, 470, 110, 432, 210, 452, 330, 404, 450, 446, 560, 420, 690, 458, 800, 414, 930, 450, 1060, 418,
                1170, 446, 1280, 424};
        ridge.moveTo(pts[0], pts[1]);
        for (int i = 2; i < pts.length; i += 2) ridge.lineTo(pts[i], pts[i + 1]);
        ridge.lineTo(1280, 720);
        ridge.lineTo(0, 720);
        ridge.close();
        greet = Kit.text(h.sans(600), 14, 0xFFCFE3F0, 0.24f);
        clock = Kit.text(h.font("manrope-200"), 132, 0xFFFFFFFF, -0.04f);
        date = Kit.text(h.sans(600), 15, 0xFFB6C6D8, 0.22f);
        mark = Kit.text(h.sans(700), 12, 0xFF9FB0C6, 0.34f, Paint.Align.RIGHT);
        title = Kit.text(h.font("manrope-800"), 44, 0xFFFFFFFF, -0.02f);
        line = Kit.text(h.sans(400), 18, 0xFFD2DCE8);
        tileOn = Kit.text(h.sans(700), 20, 0xFFFFFFFF);
        tileOff = Kit.text(h.sans(600), 17, 0xFFE3E9F2);
    }

    @Override
    public int fps(Home h) {
        return 20;
    }

    @Override
    public void draw(Canvas c, Home h) {
        Home.App a = h.focused();
        if (a == null) return;
        Home.App pa = h.app(h.prevFocus);
        int tint = Kit.mix(pa.color, a.color, h.p);
        fill.setShader(Kit.lin(0, 0, 0, 720, 0xFF030614, 0xFF07102A, 0xFF0A1530));
        fill.setAlpha(255);
        c.drawRect(0, 0, 1280, 720, fill);
        fill.setShader(null);

        float w1 = Kit.smooth(Kit.wave(h.t, 22f)), w2 = Kit.smooth(Kit.wave(h.t, 26f)), w3 = Kit.smooth(Kit.wave(h.t, 30f));
        c.save();
        c.rotate(-8 + 12 * w1, 570, 170);
        Kit.glow(c, 570 + 120 * w1, 170 + 24 * w1, 450 * (1 + .15f * w1), 130, Kit.alpha(tint, 0.85f));
        c.restore();
        c.save();
        c.rotate(10 - 16 * w2, 900, 230);
        Kit.glow(c, 900 - 140 * w2, 230 - 20 * w2, 380, 110, Kit.alpha(Kit.mix(0xFF19C9A0, tint, 0.35f), 0.7f));
        c.restore();
        Kit.glow(c, 1040 + 80 * w3, 110 - 30 * w3, 280 * (1 + .2f * w3), 130 * (1 + .2f * w3), Kit.alpha(0xFF7A5CFF, 0.62f));
        for (float[] s : STARS) {
            star.setColor(Kit.alpha(0xFFFFFFFF, 0.35f + 0.35f * Kit.wave(h.t + s[0], 5f)));
            c.drawCircle(s[0], s[1], s[2], star);
        }
        c.drawPath(ridge, ridgeP);

        c.drawText(h.greeting.toUpperCase(java.util.Locale.ENGLISH), 72, 70, greet);
        c.drawText(h.hm, 66, 192, clock);
        c.drawText(h.dateLong(), 72, 222, date);
        c.drawText("SINUX", 1208, 72, mark);

        title.setAlpha(Math.round(255 * (0.35f + 0.65f * h.p)));
        c.drawText(a.name, 72, 460, title);
        c.drawText(a.line, 72, 492, line);

        float x = 72;
        for (int i = 0; i < h.apps.size(); i++) {
            Home.App ai = h.apps.get(i);
            float f = i == h.focus ? h.p : i == h.prevFocus ? 1f - h.p : 0f;
            float w = Kit.lerp(156, 184, f), ht = Kit.lerp(98, 116, f), y = 664 - ht;
            if (f > 0.01f) Kit.glow(c, x + w / 2, y + ht * 0.8f, w * 0.75f, ht * 0.6f, Kit.alpha(ai.color, 0.4f * f));
            fill.setColor(Kit.alpha(0xFFFFFFFF, Kit.lerp(0.07f, 0.18f, f)));
            Kit.rr(c, x, y, w, ht, Kit.lerp(20, 22, f), fill);
            fill.setShader(Kit.lin(x, y, x, y + ht * 0.6f, Kit.alpha(0xFFFFFFFF, 0.10f + 0.06f * f), 0x00FFFFFF));
            fill.setAlpha(255);
            Kit.rr(c, x, y, w, ht * 0.6f, Kit.lerp(20, 22, f), fill);
            fill.setShader(null);
            edge.setColor(Kit.alpha(0xFFFFFFFF, Kit.lerp(0.2f, 0.62f, f)));
            Kit.rr(c, x, y, w, ht, Kit.lerp(20, 22, f), edge);
            fill.setColor(ai.color | 0xFF000000);
            c.drawCircle(x + 14 + 6, y + 12 + 6, Kit.lerp(5, 6, f), fill);
            Paint np = f > 0.5f ? tileOn : tileOff;
            Kit.fit(np, ai.name, w - 28);
            c.drawText(ai.name, x + 14, y + ht - 14, np);
            np.setTextSize(f > 0.5f ? 20 : 17);
            x += w + 16;
        }
    }
}
