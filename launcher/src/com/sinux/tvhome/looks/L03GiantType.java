package com.sinux.tvhome.looks;

import android.graphics.Canvas;
import android.graphics.Paint;

import java.util.Locale;

/** 03 Giant Type: one giant word, the app you're on, in poster type on that app's own colour. */
final class L03GiantType extends Look {

    L03GiantType() {
        super(3, "Giant Type", "TYPOGRAPHY");
    }

    private Paint word, top, topDate, mark, sub, chip, chipOn, count;
    private final Paint fill = Kit.paint(0);

    @Override
    public void prepare(Home h) {
        word = Kit.text(h.font("anton"), 336, 0xFF050A07, -0.01f);
        top = Kit.text(h.sans(800), 26, 0xFF04140A, -0.01f);
        topDate = Kit.text(h.sans(700), 14, 0xFF04140A, 0.2f);
        mark = Kit.text(h.sans(800), 12, 0xFF04140A, 0.34f, Paint.Align.RIGHT);
        sub = Kit.text(h.sans(700), 24, 0xFF052512);
        chip = Kit.text(h.sans(800), 16, 0xFF0A3A1F, 0.12f);
        chipOn = Kit.text(h.sans(800), 16, 0xFF1ED760, 0.12f);
        count = Kit.text(h.sans(800), 16, 0xFF04140A, 0.12f, Paint.Align.RIGHT);
    }

    /** Ink for type on an app's colour: near-black, tinted. */
    static int ink(int color, float t) {
        return Kit.dark(color, t);
    }

    private void giant(Canvas c, String s, float x, float alpha, int color) {
        word.setTextSize(336);
        Kit.fit(word, s, 1150);
        word.setColor(Kit.alpha(ink(color, 0.94f), alpha));
        c.drawText(s, x, 417, word);
    }

    @Override
    public void draw(Canvas c, Home h) {
        Home.App a = h.focused();
        if (a == null) return;
        Home.App pa = h.app(h.prevFocus);
        int bg = Kit.mix(pa.color, a.color, h.p) | 0xFF000000;
        c.drawColor(bg);
        int ink = ink(bg, 0.94f), soft = ink(bg, 0.72f);

        top.setColor(ink);
        topDate.setColor(ink);
        c.drawText(h.hm + " " + h.ampm, 64, 72, top);
        c.drawText(h.dateLong(), 64 + top.measureText(h.hm + " " + h.ampm) + 14, 71, topDate);
        mark.setColor(Kit.alpha(soft, 0.9f));
        c.drawText("SINUX", 1216, 69, mark);

        if (h.p < 1f && pa != a) giant(c, pa.name.toUpperCase(Locale.ENGLISH), 52 - 60 * h.dir * h.p, 1f - h.p, bg);
        giant(c, a.name.toUpperCase(Locale.ENGLISH), 52 + 60 * h.dir * (1f - h.p), h.p, bg);

        sub.setColor(Kit.alpha(ink(bg, 0.8f), h.p));
        c.drawText(a.cat + " · " + a.line, 62, 466, sub);

        float x = 64;
        for (int i = 0; i < h.apps.size(); i++) {
            Home.App ai = h.apps.get(i);
            String s = ai.name.toUpperCase(Locale.ENGLISH);
            if (i == h.focus) {
                float w = chipOn.measureText(s) + 36;
                fill.setColor(ink);
                Kit.rr(c, x, 632, w, 44, 22, fill);
                chipOn.setColor(bg);
                c.drawText(s, x + 18, 660, chipOn);
                x += w + 8;
            } else {
                chip.setColor(Kit.alpha(soft, 0.85f));
                c.drawText(s, x + 16, 660, chip);
                x += chip.measureText(s) + 32 + 8;
            }
        }
        count.setColor(ink);
        c.drawText((h.focus + 1) + " / " + h.apps.size() + " · OK TO OPEN", 1216, 660, count);
    }
}
