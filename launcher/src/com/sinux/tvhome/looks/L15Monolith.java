package com.sinux.tvhome.looks;

import android.graphics.Bitmap;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Shader;

import java.util.Locale;
import java.util.Random;

/**
 * 15 Monolith: black and brushed titanium, like a luxury watch. The clock is engraved on a slab,
 * the apps are a list in a fine serif with a gold mark on the one you're on.
 */
final class L15Monolith extends Look {

    L15Monolith() {
        super(15, "Monolith", "DARK LUXE");
    }

    private static final float SX = 460, SY = 56, SW = 360, SH = 610;
    private static final int GOLD = 0xFFC8A96A, DIM = 0xFF5F5D58;

    private Bitmap back;
    private Shader glint;
    private final Paint fill = Kit.paint(0), glintP = Kit.paint(0);
    private Paint clock, date, greet, item, cat, desc, hint;
    private int lastFocus = -1;
    private String[] lines = new String[0];

    @Override
    public int[][] cells(Home h) {
        return column(h);
    }

    @Override
    public int fps(Home h) {
        return 12;
    }

    @Override
    public void prepare(Home h) {
        clock = Kit.text(h.font("cormorant-300"), 120, 0xFFDCD8CF, 0f, Paint.Align.CENTER);
        date = Kit.text(h.sans(600), 12, 0xFFA8A49A, 0.4f, Paint.Align.CENTER);
        greet = Kit.text(h.font("cormorant-italic"), 22, 0xFFC9C4B8, 0f, Paint.Align.CENTER);
        item = Kit.text(h.font("cormorant-500"), 40, DIM);
        cat = Kit.text(h.sans(700), 12, GOLD, 0.4f);
        desc = Kit.text(h.font("cormorant-italic"), 30, 0xFFD6D1C6);
        hint = Kit.text(h.sans(600), 12, 0xFF77746C, 0.32f);
        glint = Kit.lin(0, 0, 0, 160, 0x00FFFFFF, 0x12FFFFFF, 0x00FFFFFF);
        lastFocus = -1;

        back = Kit.cache(1280, 720);
        Canvas c = Kit.canvas(back);
        c.drawColor(0xFF020202);
        Paint p = Kit.paint(0);
        c.save();
        c.translate(640, 324);
        c.scale(1f, 504f / 768f);
        p.setShader(Kit.rad(0, 0, 576, 0xFF121212, 0xFF020202));
        c.drawCircle(0, 0, 577, p);
        c.restore();

        // The slab: a long soft shadow, brushed metal, a lit top and left edge.
        Paint shadow = Kit.paint(0xE6000000);
        shadow.setMaskFilter(new BlurMaskFilter(60, BlurMaskFilter.Blur.NORMAL));
        Kit.rr(c, SX + 6, SY + 40, SW - 12, SH, 6, shadow);
        p.setShader(Kit.linAt(SX, 0, SX + SW, 0,
                new int[]{0xFF17181B, 0xFF34363B, 0xFF575A61, 0xFF33353A, 0xFF151619},
                new float[]{0f, 0.28f, 0.5f, 0.72f, 1f}));
        Kit.rr(c, SX, SY, SW, SH, 6, p);
        p.setShader(null);
        c.save();
        c.clipRect(SX + 1, SY + 1, SX + SW - 1, SY + SH - 1);
        Random r = new Random(15);
        for (float x = SX; x < SX + SW; x += 3) {
            boolean light = r.nextInt(5) > 0;
            p.setColor(light ? Kit.alpha(0xFFFFFFFF, 0.02f + r.nextFloat() * 0.035f)
                    : Kit.alpha(0xFF000000, 0.05f + r.nextFloat() * 0.06f));
            c.drawRect(x, SY, x + 1, SY + SH, p);
        }
        c.restore();
        p.setColor(0x38FFFFFF);
        c.drawRect(SX + 3, SY, SX + SW - 3, SY + 1, p);
        p.setColor(0x4DFFFFFF);
        c.drawRect(SX, SY + 3, SX + 1, SY + SH - 3, p);
        p.setColor(0x99000000);
        c.drawRect(SX + SW - 1, SY + 3, SX + SW, SY + SH - 3, p);

        Paint mark = Kit.text(h.sans(700), 11, 0xFF8E8A80, 0.5f, Paint.Align.CENTER);
        engrave(c, "SINUX", SX + SW / 2 + 11 * 0.25f, SY + SH - 36.7f, mark, 0x1FFFFFFF);
    }

    @Override
    public void release() {
        back = null;
    }

    /** Text cut into metal: a dark edge above, a faint lit edge below. */
    private static void engrave(Canvas c, String s, float x, float y, Paint p, int lit) {
        int col = p.getColor();
        p.setColor(lit);
        c.drawText(s, x, y + 1, p);
        p.setColor(0xB3000000);
        c.drawText(s, x, y - 1, p);
        p.setColor(col);
        c.drawText(s, x, y, p);
    }

    @Override
    public void draw(Canvas c, Home h) {
        Home.App a = h.focused();
        if (a == null || back == null) return;
        if (lastFocus != h.focus) {
            lastFocus = h.focus;
            lines = Kit.wrap(a.line + ".", desc, 328);
        }
        Kit.blit(c, back, 0, 0, 1280, 720);

        // A glint of light slides slowly down the slab and back.
        c.save();
        c.clipRect(SX, SY, SX + SW, SY + SH);
        float gy = SY + Kit.lerp(-192, 384, Kit.wave(h.t, 9f));
        c.translate(SX, gy);
        glintP.setShader(glint);
        c.drawRect(0, 0, SW, 160, glintP);
        c.restore();

        float mid = SX + SW / 2;
        engrave(c, h.hm, mid, 304, clock, 0x2EFFFFFF);
        String d = h.dayLong.toUpperCase(Locale.ENGLISH) + " · " + h.dayNum + " " + h.month.toUpperCase(Locale.ENGLISH);
        // Cormorant's figures hang below the line, so the date sits a little lower than the sample's.
        engrave(c, d, mid + 12 * 0.2f, 362, date, 0x00000000);
        fill.setColor(GOLD);
        c.drawRect(mid - 20, 394, mid + 20, 395, fill);
        c.drawText(h.greeting.toLowerCase(Locale.ENGLISH), mid, 441, greet);

        // The list: the one you're on grows, turns white and gets its gold mark.
        for (int i = 0; i < h.apps.size(); i++) {
            float k = i == h.focus ? h.p : i == h.prevFocus ? 1f - h.p : 0f;
            float y = 214 + i * 62;
            item.setTextSize(Kit.lerp(40, 48, k));
            item.setColor(Kit.mix(DIM, 0xFFFFFFFF, k));
            c.drawText(h.apps.get(i).name, 116, y, item);
            if (k > 0f) {
                fill.setColor(Kit.alpha(GOLD, k));
                c.drawRect(72 + 28 * (1f - k), y - 16, 100, y - 14, fill);
            }
        }

        int al = Math.round(255 * Kit.clamp(h.p));
        cat.setAlpha(al);
        c.drawText(a.cat, 880, 261, cat);
        desc.setAlpha(al);
        for (int i = 0; i < lines.length; i++) c.drawText(lines[i], 880, 309 + i * 39, desc);
        c.drawText("UP AND DOWN · OK TO OPEN", 880, 280 + lines.length * 39 + 26 + 11, hint);
    }
}
