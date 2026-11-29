package com.sinux.tvhome.looks;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;

import java.util.Locale;

/**
 * 14 Duotone: a concert scene in two tones of the app's colour, stage lights sweeping, big bold
 * type. Netflix turns it red, Prime blue.
 */
final class L14Duotone extends Look {

    L14Duotone() {
        super(14, "Duotone", "PHOTOGRAPHIC · BOLD COLOUR");
    }

    private static final String PERFORMER = "M752 430 L758 372 L748 340 L756 318 C756 304 776 304 776 318 L784 340"
            + " L790 360 L812 330 L816 334 L796 372 L792 430 Z";
    private static final String CROWD = "M0 720 L0 560 C20 540 46 540 58 560 C64 520 100 520 104 556 L118 470"
            + " L128 472 L122 556 C140 530 172 532 178 560 C188 536 220 538 226 566 C236 540 270 540 276 562"
            + " L292 486 L302 488 L292 566 C310 540 342 544 346 570 C358 544 392 546 396 572 C410 546 444 548"
            + " 448 574 C460 550 494 552 498 574 L512 498 L522 500 L514 576 C530 552 562 552 566 576"
            + " C580 554 612 554 616 578 C630 556 662 556 666 580 C680 558 712 558 716 580 L730 506 L740 508"
            + " L732 582 C748 560 780 560 784 584 C798 562 830 562 834 584 C848 562 880 562 884 584"
            + " C898 562 930 562 934 584 L950 512 L960 514 L950 586 C966 564 998 564 1002 588"
            + " C1016 566 1048 566 1052 588 C1066 566 1098 566 1102 588 C1116 566 1148 566 1152 588"
            + " L1168 520 L1178 522 L1168 590 C1184 568 1216 568 1220 590 C1236 570 1262 572 1280 590"
            + " L1280 720 Z";

    /** The front layer (stage and silhouettes) only covers the lower part of the screen. */
    private static final float FRONT_Y = 296;
    /** The beam sprite, with room round it for its blur. */
    private static final float BW = 150, BH = 790;

    private final Path performer = Kit.svg(PERFORMER), crowd = Kit.svg(CROWD);
    private Bitmap front, beam, dots;
    private BitmapShader dotShader;
    private final Matrix m = new Matrix(), dm = new Matrix();
    private final Paint fill = Kit.paint(0), beamP = new Paint(Paint.FILTER_BITMAP_FLAG), dotP = new Paint();
    private Shader skyCur, skyPrev, spotCur, spotPrev;
    private int colourFor = 0, colourPrev = 0;
    private boolean painted;
    private Paint title, line, tab, time, brand, btn;
    private int tabC, tabOnC, inkC, lineC, btnInkC;
    private int lastFocus = -1;
    private String[] names = new String[0], titleLines = new String[0], lines = new String[0];
    private float[] tabX = new float[0], tabW = new float[0];

    @Override
    public int fps(Home h) {
        return 20;
    }

    @Override
    public void prepare(Home h) {
        title = Kit.text(h.font("archivoblack"), 120, 0xFFFFFFFF, -0.03f);
        line = Kit.text(h.sans(600), 22, 0xFFFFFFFF);
        tab = Kit.text(h.sans(800), 15, 0xFFFFFFFF, 0.14f);
        time = Kit.text(h.sans(800), 22, 0xFFFFFFFF, 0f, Paint.Align.RIGHT);
        brand = Kit.text(h.sans(800), 12, 0xFFFFFFFF, 0.34f, Paint.Align.RIGHT);
        btn = Kit.text(h.sans(800), 18, 0xFF000000, 0f, Paint.Align.CENTER);
        front = Kit.cache(1280, 720 - FRONT_Y);
        beam = Kit.cache(BW, BH);
        dots = Kit.cache(6, 6);
        dotShader = new BitmapShader(dots, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT);
        dm.setScale(1f / Kit.S, 1f / Kit.S);
        dotShader.setLocalMatrix(dm);
        dotP.setShader(dotShader);
        painted = false;
        skyPrev = spotPrev = null;
        lastFocus = -1;

        int n = h.apps.size();
        names = new String[n];
        tabX = new float[n];
        tabW = new float[n];
        float x = 72;
        for (int i = 0; i < n; i++) {
            names[i] = h.apps.get(i).name.toUpperCase(Locale.ENGLISH);
            tabX[i] = x;
            tabW[i] = tab.measureText(names[i]) - 15 * 0.14f;
            x += tab.measureText(names[i]) + 26;
        }
    }

    @Override
    public void release() {
        front = beam = dots = null;
        dotShader = null;
        skyCur = skyPrev = spotCur = spotPrev = null;
    }

    /** Re-tone everything for an app colour: the sky fades across, the rest is re-lit at once. */
    private void tone(int col) {
        if (painted) {
            skyPrev = skyCur;
            spotPrev = spotCur;
            colourPrev = colourFor;
        }
        colourFor = col;
        painted = true;
        skyCur = Kit.linAt(0, 0, 0, 720, new int[]{Kit.dark(col, 0.8f), Kit.dark(col, 0.89f), Kit.dark(col, 0.95f)},
                new float[]{0f, 0.7f, 1f});
        int lit = Kit.light(col, 0.15f);
        spotCur = Kit.rad(0, 0, 358, lit, Kit.alpha(lit, 0.45f), lit & 0x00FFFFFF);

        tabC = Kit.mix(Kit.light(col, 0.45f), 0xFF000000, 0.12f);
        tabOnC = Kit.light(col, 0.9f);
        inkC = Kit.light(col, 0.86f);
        lineC = Kit.light(col, 0.65f);
        btnInkC = Kit.dark(col, 0.9f);

        front.eraseColor(0);
        Canvas c = Kit.canvas(front);
        c.translate(0, -FRONT_Y);
        fill.setShader(null);
        fill.setColor(Kit.dark(col, 0.85f));
        c.drawRect(560, 430, 980, 446, fill);
        fill.setColor(Kit.dark(col, 0.95f));
        c.drawPath(performer, fill);
        c.drawPath(crowd, fill);

        beam.eraseColor(0);
        Canvas b = Kit.canvas(beam);
        Path tr = new Path();
        float cx = BW / 2, top = 10, w = 120;
        tr.moveTo(cx - w * 0.04f, top);
        tr.lineTo(cx + w * 0.04f, top);
        tr.lineTo(cx + w / 2, top + 760);
        tr.lineTo(cx - w / 2, top + 760);
        tr.close();
        Paint bp = Kit.paint(0);
        int bc = Kit.light(col, 0.75f);
        bp.setShader(Kit.lin(0, top, 0, top + 760, bc, bc & 0x00FFFFFF));
        bp.setMaskFilter(new BlurMaskFilter(7, BlurMaskFilter.Blur.NORMAL));
        b.drawPath(tr, bp);

        dots.eraseColor(0);
        Canvas d = Kit.canvas(dots);
        d.drawCircle(3, 3, 1.35f, Kit.paint(Kit.alpha(Kit.light(col, 0.7f), 0.14f)));
    }

    @Override
    public void draw(Canvas c, Home h) {
        Home.App a = h.focused();
        if (a == null || front == null) return;
        if (!painted || colourFor != a.color) tone(a.color);
        if (lastFocus != h.focus) {
            lastFocus = h.focus;
            String t = a.name.toUpperCase(Locale.ENGLISH);
            title.setTextSize(120);
            titleLines = title.measureText(t) > 600 && t.contains(" ") ? t.split(" ", 2) : new String[]{t};
            lines = Kit.wrap(a.line, line, 560);
        }

        // Sky and spotlight, the new colour fading in over the last.
        boolean fading = skyPrev != null && h.p < 1f;
        sky(c, skyPrev, spotPrev, 1f, h, fading);
        sky(c, skyCur, spotCur, fading ? h.p : 1f, h, true);

        beamAt(c, 820, Kit.lerp(-14, 12, Kit.smooth(Kit.wave(h.t, 12f))), 0.75f);
        beamAt(c, 660, Kit.lerp(16, -10, Kit.smooth(Kit.wave(h.t, 14f))), 0.6f);
        beamAt(c, 1040, 18, 0.5f);
        Kit.blit(c, front, 0, FRONT_Y, 1280, 720 - FRONT_Y);
        c.drawRect(0, 0, 1280, 720, dotP);

        // Tabs along the top; the underline slides to the one you're on.
        int n = names.length;
        for (int i = 0; i < n && i < tabX.length; i++) {
            tab.setColor(i == h.focus ? tabOnC : tabC);
            c.drawText(names[i], tabX[i], 58, tab);
        }
        if (h.focus < n) {
            int pf = Math.max(0, Math.min(n - 1, h.prevFocus));
            float ux = Kit.lerp(tabX[pf], tabX[h.focus], h.p), uw = Kit.lerp(tabW[pf], tabW[h.focus], h.p);
            fill.setShader(null);
            fill.setColor(a.color | 0xFF000000);
            c.drawRect(ux, 68, ux + uw, 71, fill);
        }
        brand.setColor(tabC);
        c.drawText("SINUX", 1208, 62, brand);
        time.setColor(tabOnC);
        c.drawText(h.hm + " " + h.ampm, 1208 - brand.measureText("SINUX") - 20, 64, time);

        // The title block slides in from the side you moved.
        float in = Kit.clamp(h.p);
        int al = Math.round(255 * in);
        float dx = 28f * (1f - in) * (h.dir == 0 ? 1 : h.dir);
        float top = 196 - (titleLines.length - 1) * 60;
        title.setColor(inkC);
        title.setAlpha(al);
        for (int i = 0; i < titleLines.length; i++) {
            title.setTextSize(120);
            Kit.fit(title, titleLines[i], 600);
            c.drawText(titleLines[i], 72 + dx, top + 94 + i * 108, title);
        }
        float y = top + titleLines.length * 108 + 16;
        line.setColor(lineC);
        line.setAlpha(al);
        for (int i = 0; i < lines.length; i++) c.drawText(lines[i], 72 + dx, y + 23 + i * 31, line);
        y += lines.length * 31 + 22;
        String open = "Open " + a.name;
        float bw = btn.measureText(open) + 60;
        fill.setColor(a.color | 0xFF000000);
        fill.setAlpha(al);
        Kit.rr(c, 72 + dx, y, bw, 52, 26, fill);
        btn.setColor(btnInkC);
        btn.setAlpha(al);
        c.drawText(open, 72 + dx + bw / 2, y + 32, btn);
    }

    private void sky(Canvas c, Shader sky, Shader spot, float alpha, Home h, boolean draw) {
        if (!draw || sky == null) return;
        int al = Math.round(255 * Kit.clamp(alpha));
        fill.setShader(sky);
        fill.setAlpha(al);
        c.drawRect(0, 0, 1280, 720, fill);
        c.save();
        c.translate(819, 360);
        c.scale(1f, 171f / 358f);
        fill.setShader(spot);
        fill.setAlpha(Math.round(al * (0.85f + 0.15f * Kit.wave(h.t, 4f))));
        c.drawCircle(0, 0, 358, fill);
        c.restore();
        fill.setShader(null);
        fill.setAlpha(255);
    }

    /** One stage light, hung at (x, -60), swung by deg. */
    private void beamAt(Canvas c, float x, float deg, float alpha) {
        m.setScale(1f / Kit.S, 1f / Kit.S);
        m.postTranslate(x - BW / 2, -70);
        m.postRotate(deg, x, -60);
        beamP.setAlpha(Math.round(255 * alpha));
        c.drawBitmap(beam, m, beamP);
    }
}
