package com.sinux.tvhome.looks;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Shader;

import java.util.Locale;

/** 10 Dot Matrix: black, white and one red dot; a huge clock and your apps in LED dots. */
final class L10DotMatrix extends Look {

    L10DotMatrix() {
        super(10, "Dot Matrix", "TYPOGRAPHY · MINIMAL");
    }

    private static final int RED = 0xFFFF2A2A;
    private final Paint fill = Kit.paint(0), grid = new Paint();
    private Paint greet, clock, date, now, nowLine, item, itemOn, more, mark, hint;

    @Override
    public int[][] cells(Home h) {
        return column(h);
    }

    @Override
    public int fps(Home h) {
        return 2;
    }

    @Override
    public void prepare(Home h) {
        Bitmap dot = Bitmap.createBitmap(12, 12, Bitmap.Config.ARGB_8888);
        new Canvas(dot).drawCircle(6, 6, 1.3f, Kit.paint(0x12FFFFFF));
        grid.setShader(new BitmapShader(dot, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT));
        greet = Kit.text(h.font("doto-900"), 22, 0xFF8A8A8A, 0.12f);
        clock = Kit.text(h.font("doto-900"), 216, 0xFFFFFFFF, -0.02f);
        date = Kit.text(h.font("doto-900"), 34, 0xFF9A9A9A, 0.1f);
        now = Kit.text(h.font("doto-900"), 18, RED, 0.14f);
        nowLine = Kit.text(h.font("doto-900"), 30, 0xFFFFFFFF, 0.06f);
        item = Kit.text(h.font("doto-900"), 40, 0xFF565656, 0.06f);
        itemOn = Kit.text(h.font("doto-900"), 48, 0xFFFFFFFF, 0.06f);
        more = Kit.text(h.font("doto-900"), 28, 0xFF3C3C3C, 0.1f);
        mark = Kit.text(h.font("doto-900"), 22, 0xFF6E6E6E, 0.24f, Paint.Align.RIGHT);
        hint = Kit.text(h.font("doto-900"), 18, 0xFF4E4E4E, 0.14f);
    }

    @Override
    public void draw(Canvas c, Home h) {
        Home.App a = h.focused();
        if (a == null) return;
        c.drawColor(0xFF000000);
        c.drawRect(0, 0, 1280, 720, grid);
        boolean blink = h.second % 2 == 0;
        fill.setColor(blink ? RED : Kit.alpha(RED, 0.15f));
        c.drawCircle(79, 72, 7, fill);
        c.drawText(h.greeting.toUpperCase(Locale.ENGLISH), 100, 80, greet);
        c.drawText(h.h24, 60, 286, clock);
        c.drawText(h.dateShort(), 76, 412, date);

        c.drawText("NOW SELECTED", 76, 488, now);
        String[] lines = wrap(a.line.toUpperCase(Locale.ENGLISH), nowLine, 560);
        for (int i = 0; i < lines.length && i < 3; i++) {
            nowLine.setAlpha(Math.round(255 * (0.3f + 0.7f * h.p)));
            c.drawText(lines[i], 76, 530 + i * 38, nowLine);
        }

        fill.setColor(0xFF3A3A3A);
        for (float y = 150; y < 620; y += 8) c.drawCircle(779, y, 1.2f, fill);
        float y = 196;
        for (int i = 0; i < h.apps.size(); i++) {
            String s = h.apps.get(i).name.toUpperCase(Locale.ENGLISH);
            float on = i == h.focus ? h.p : i == h.prevFocus ? 1f - h.p : 0f;
            if (on > 0.5f) {
                fill.setColor(RED);
                c.drawCircle(822, y - 16, 8, fill);
                itemOn.setColor(Kit.mix(0xFF565656, 0xFFFFFFFF, on));
                Kit.fit(itemOn, s, 360);
                c.drawText(s, 846, y, itemOn);
                itemOn.setTextSize(48);
            } else {
                item.setColor(Kit.mix(0xFF565656, 0xFFFFFFFF, on));
                Kit.fit(item, s, 360);
                c.drawText(s, 846, y, item);
                item.setTextSize(40);
            }
            y += 66;
        }
        c.drawText("ALL APPS +", 846, y - 6, more);
        c.drawText("SINUX", 1208, 676, mark);
        c.drawText("UP DOWN TO CHOOSE · OK TO OPEN", 76, 676, hint);
    }

    static String[] wrap(String s, Paint p, float max) {
        java.util.List<String> out = new java.util.ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String w : s.split(" ")) {
            String t = line.length() == 0 ? w : line + " " + w;
            if (p.measureText(t) > max && line.length() > 0) {
                out.add(line.toString());
                line = new StringBuilder(w);
            } else {
                line = new StringBuilder(t);
            }
        }
        if (line.length() > 0) out.add(line.toString());
        return out.toArray(new String[0]);
    }
}
