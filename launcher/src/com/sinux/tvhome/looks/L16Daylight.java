package com.sinux.tvhome.looks;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

import java.util.Locale;

/**
 * 16 Daylight: warm paper white with a big serif clock, like a magazine page. From 7pm to 7am it
 * turns to dark paper on its own. The apps are cards grouped into Listen, Watch and TV.
 */
final class L16Daylight extends Look {

    L16Daylight() {
        super(16, "Daylight", "LIGHT · EDITORIAL");
    }

    /** One set of colours: paper by day, dark paper by night. */
    private static final class Pal {
        final int bg, glow, ink, sub, muted, label, card, ring, rule, shadow, shadowOn, speckle;

        Pal(int bg, int glow, int ink, int sub, int muted, int label, int card, int ring, int rule, int shadow,
            int shadowOn, int speckle) {
            this.bg = bg;
            this.glow = glow;
            this.ink = ink;
            this.sub = sub;
            this.muted = muted;
            this.label = label;
            this.card = card;
            this.ring = ring;
            this.rule = rule;
            this.shadow = shadow;
            this.shadowOn = shadowOn;
            this.speckle = speckle;
        }
    }

    private static final Pal DAY = new Pal(0xFFF2EEE6, 0xFFFFF8E8, 0xFF151412, 0xFF4A463F, 0xFF6E6A62, 0xFF8B867C,
            0xFFFFFFFF, 0xFF151412, 0x1F151412, 0x143C321E, 0x2E3C321E, 60);
    private static final Pal NIGHT = new Pal(0xFF12110F, 0xFF2A241B, 0xFFF2EEE6, 0xFFBDB6AA, 0xFF8F897E, 0xFF7D776C,
            0xFF1F1D1A, 0xFFF2EEE6, 0x24F2EEE6, 0x40000000, 0x8C000000, 36);

    /** The cards' shared bottom edge. */
    private static final float BOTTOM = 602;

    private Bitmap back;
    private Pal backFor;
    private Paint head, clock, pm, greet, onLabel, onName, onDesc, group, cardName, hint;
    private Typeface semi, bold;
    private final Paint fill = Kit.paint(0), card = Kit.paint(0), ring = Kit.stroke(0, 2);
    private final Path clip = new Path();
    private final RectF box = new RectF();
    private int lastFocus = -1;
    private String[] lines = new String[0];
    private float[] xs = new float[0], ws = new float[0], hs = new float[0], ks = new float[0];

    @Override
    public void prepare(Home h) {
        head = Kit.text(h.sans(700), 13, 0, 0.26f);
        clock = Kit.text(h.font("instrumentserif"), 250, 0, -0.03f);
        pm = Kit.text(h.font("instrumentserif-italic"), 54, 0);
        greet = Kit.text(h.font("instrumentserif-italic"), 40, 0);
        onLabel = Kit.text(h.sans(700), 12, 0, 0.26f);
        onName = Kit.text(h.font("instrumentserif"), 40, 0);
        onDesc = Kit.text(h.sans(400), 17, 0);
        group = Kit.text(h.sans(700), 12, 0, 0.26f);
        semi = h.sans(600);
        bold = h.sans(700);
        cardName = Kit.text(semi, 19, 0);
        hint = Kit.text(h.sans(600), 13, 0, 0.2f);
        backFor = null;
        lastFocus = -1;
    }

    @Override
    public void release() {
        back = null;
        backFor = null;
    }

    private static boolean day(Home h) {
        return h.hour >= 7 && h.hour < 19;
    }

    /** Listen, Watch or TV, from the app's category. */
    private static String shelf(Home.App a) {
        if ("MUSIC".equals(a.cat)) return "LISTEN";
        if ("ANTENNA".equals(a.cat)) return "TV";
        return "WATCH";
    }

    private void paintBack(Pal pal) {
        if (back == null) back = Kit.cache(1280, 720);
        Canvas c = Kit.canvas(back);
        c.drawColor(pal.bg);
        Kit.glow(c, 998, 144, 538, 353, pal.glow);
        Paint grain = new Paint();
        grain.setShader(new BitmapShader(Kit.noise(128, 16, 90), Shader.TileMode.REPEAT, Shader.TileMode.REPEAT));
        grain.setAlpha(pal.speckle);
        c.drawRect(0, 0, 1280, 720, grain);
        fill.setColor(pal.rule);
        c.drawRect(72, 69, 1208, 70, fill);
        backFor = pal;
    }

    @Override
    public void draw(Canvas c, Home h) {
        Home.App a = h.focused();
        if (a == null) return;
        Pal pal = day(h) ? DAY : NIGHT;
        if (back == null || backFor != pal) paintBack(pal);
        if (lastFocus != h.focus) {
            lastFocus = h.focus;
            lines = Kit.wrap(a.line + ". Press OK to open.", onDesc, 304);
        }
        Kit.blit(c, back, 0, 0, 1280, 720);

        String date = h.dateLong();
        float wl = head.measureText("TV HOME"), wm = head.measureText(date), wr = head.measureText("SINUX");
        float gap = (1136 - wl - wm - wr) / 2;
        head.setColor(pal.ink);
        c.drawText("TV HOME", 72, 52, head);
        head.setColor(pal.muted);
        c.drawText(date, 72 + wl + gap, 52, head);
        c.drawText("SINUX", 1208 - wr, 52, head);

        clock.setColor(pal.ink);
        c.drawText(h.hm, 66, 283, clock);
        pm.setColor(pal.ink);
        c.drawText(h.ampm.toLowerCase(Locale.ENGLISH), 66 + clock.measureText(h.hm) + 16, 264, pm);
        greet.setColor(pal.sub);
        c.drawText(h.greeting + ".", 76, 370, greet);

        // On now: the app you're on, in words.
        fill.setColor(pal.rule);
        c.drawRect(878, 120, 879, 202 + lines.length * 25.5f, fill);
        onLabel.setColor(pal.label);
        c.drawText("ON NOW", 904, 131, onLabel);
        int al = Math.round(255 * Kit.clamp(h.p));
        onName.setColor(pal.ink);
        onName.setAlpha(al);
        c.drawText(a.name, 904, 179, onName);
        onDesc.setColor(pal.sub);
        onDesc.setAlpha(al);
        for (int i = 0; i < lines.length; i++) c.drawText(lines[i], 904, 215 + i * 25.5f, onDesc);

        cards(c, h, pal);

        hint.setColor(pal.label);
        c.drawText("ARROWS TO MOVE · OK TO OPEN · DOWN FOR ALL APPS", 72, 683, hint);
    }

    /** The cards in shelves; the one you're on grows, lifts and gets a ring. */
    private void cards(Canvas c, Home h, Pal pal) {
        int n = h.apps.size();
        if (xs.length != n) {
            xs = new float[n];
            ws = new float[n];
            hs = new float[n];
            ks = new float[n];
        }
        float x = 72;
        for (int i = 0; i < n; i++) {
            ks[i] = i == h.focus ? h.p : i == h.prevFocus ? 1f - h.p : 0f;
            ws[i] = Kit.lerp(160, 190, ks[i]);
            hs[i] = Kit.lerp(112, 132, ks[i]);
            if (i > 0) x += shelf(h.apps.get(i)).equals(shelf(h.apps.get(i - 1))) ? 14 : 20;
            xs[i] = x;
            x += ws[i];
        }
        // Shelf names, above the first card of each shelf.
        group.setColor(pal.label);
        for (int i = 0; i < n; i++) {
            String s = shelf(h.apps.get(i));
            if (i > 0 && s.equals(shelf(h.apps.get(i - 1)))) continue;
            float tall = 0;
            for (int j = i; j < n && shelf(h.apps.get(j)).equals(s); j++) tall = Math.max(tall, hs[j]);
            c.drawText(s, xs[i], BOTTOM - tall - 13, group);
        }
        for (int i = 0; i < n; i++) {
            Home.App ai = h.apps.get(i);
            float k = ks[i], w = ws[i], ht = hs[i], top = BOTTOM - ht - 8 * k, r = Kit.lerp(16, 18, k);
            card.setColor(pal.card);
            card.setShadowLayer(Kit.lerp(8, 34, k), 0, Kit.lerp(2, 22, k), Kit.mix(pal.shadow, pal.shadowOn, k));
            Kit.rr(c, xs[i], top, w, ht, r, card);
            if (k > 0f) {
                ring.setColor(Kit.alpha(pal.ring, k));
                Kit.rr(c, xs[i] - 1, top - 1, w + 2, ht + 2, r + 1, ring);
            }
            clip.reset();
            box.set(xs[i], top, xs[i] + w, top + ht);
            clip.addRoundRect(box, r, r, Path.Direction.CW);
            c.save();
            c.clipPath(clip);
            fill.setColor(ai.color | 0xFF000000);
            c.drawRect(xs[i], top, xs[i] + w, top + Kit.lerp(6, 8, k), fill);
            c.restore();
            float pad = Kit.lerp(16, 18, k);
            cardName.setTypeface(k > 0.5f ? bold : semi);
            cardName.setTextSize(Kit.lerp(19, 24, k));
            cardName.setColor(pal.ink);
            Kit.fit(cardName, ai.name, w - pad * 2);
            c.drawText(ai.name, xs[i] + pad, top + ht - Kit.lerp(18.6f, 21.9f, k), cardName);
        }
    }
}
