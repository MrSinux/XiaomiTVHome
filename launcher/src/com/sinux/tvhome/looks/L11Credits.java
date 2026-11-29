package com.sinux.tvhome.looks;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Shader;

import java.util.Locale;

/** 11 Opening Credits: letterboxed, film grain, a slow drift; each app's name fades in like a title card. */
final class L11Credits extends Look {

    L11Credits() {
        super(11, "Opening Credits", "CINEMATIC");
    }

    private static final float TOP = 92, HGT = 536;
    private Bitmap scene, grain;
    private BitmapShader grainShader;
    private final Matrix gm = new Matrix();
    private final Paint fill = Kit.paint(0), grainP = new Paint();
    private Paint bar, barR, pres, title, sub, tab, tabOn;
    private Shader vignette;
    private int sceneFor = -1;
    private int lastFocus = -1;
    private float since;

    @Override
    public void prepare(Home h) {
        grain = Kit.noise(160, 3, 160);
        grainShader = new BitmapShader(grain, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT);
        grainP.setShader(grainShader);
        grainP.setAlpha(70);
        bar = Kit.text(h.font("jost-500"), 16, 0xFFCFCFCF, 0.3f);
        barR = Kit.text(h.font("jost-500"), 16, 0xFFCFCFCF, 0.3f, Paint.Align.RIGHT);
        vignette = Kit.rad(640, TOP + HGT / 2, 760, 0x00000000, 0x00000000, 0x8C000000);
        pres = Kit.text(h.font("jost-500"), 14, 0xBFFFFFFF, 0.5f, Paint.Align.CENTER);
        title = Kit.text(h.font("jost-300"), 100, 0xFFFFFFFF, 0.42f, Paint.Align.CENTER);
        sub = Kit.text(h.font("playfair-italic"), 24, 0xE0FFF0E1, 0f, Paint.Align.CENTER);
        tab = Kit.text(h.font("jost-500"), 16, 0xFF6E6E6E, 0.3f);
        tabOn = Kit.text(h.font("jost-500"), 16, 0xFFFFFFFF, 0.3f);
        sceneFor = -1;
    }

    @Override
    public void release() {
        scene = grain = null;
        grainShader = null;
        vignette = null;
    }

    @Override
    public int fps(Home h) {
        return 12;
    }

    /** The graded landscape behind the title, tinted a little towards the app's colour. */
    private void paintScene(int color) {
        if (scene == null) scene = Kit.cache(1340, 600);
        Canvas c = Kit.canvas(scene);
        Paint p = Kit.paint(0);
        int sky1 = Kit.mix(0xFF0D2B33, Kit.dark(color, 0.7f), 0.3f), sky2 = Kit.mix(0xFF1F4A52, Kit.dark(color, 0.5f), 0.25f);
        p.setShader(Kit.linAt(0, 0, 0, 600, new int[]{sky1, sky2, 0xFF7A6A55, 0xFF2A2420, 0xFF0E0C0B},
                new float[]{0f, 0.4f, 0.66f, 0.67f, 1f}));
        c.drawRect(0, 0, 1340, 600, p);
        p.setShader(null);
        Kit.glow(c, 914, 372, 402, 240, 0xBFFFBE78);
        p.setColor(0xE618201F);
        c.drawPath(Kit.svg("M0 380 L120 352 L260 368 L380 330 L520 362 L640 344 L760 366 L900 336 L1040 360 L1180 340 L1340 358 L1340 600 L0 600 Z"), p);
        p.setColor(0xCC2B2622);
        c.drawPath(Kit.svg("M560 600 L668 392 L690 392 L800 600 Z"), p);
        p.setColor(0x8CE9C99A);
        c.drawPath(Kit.svg("M676 600 L679 400 L681 400 L686 600 Z"), p);
    }

    @Override
    public void draw(Canvas c, Home h) {
        Home.App a = h.focused();
        if (a == null) return;
        if (sceneFor != a.color) {
            paintScene(a.color);
            sceneFor = a.color;
        }
        if (lastFocus != h.focus) {
            lastFocus = h.focus;
            since = h.t;
        }
        c.drawColor(0xFF000000);
        c.save();
        c.clipRect(0, TOP, 1280, TOP + HGT);
        float d = Kit.smooth(Kit.wave(h.t, 36f));
        c.translate(-30 - 40 * d, TOP - 30);
        float sc = 1.05f + 0.03f * d;
        c.scale(sc, sc, 670, 300);
        Kit.blit(c, scene, 0, 0, 1340, 600);
        c.restore();

        c.save();
        c.clipRect(0, TOP, 1280, TOP + HGT);
        gm.setTranslate((float) (Math.random() * 160), (float) (Math.random() * 160));
        grainShader.setLocalMatrix(gm);
        c.drawRect(0, TOP, 1280, TOP + HGT, grainP);
        fill.setShader(vignette);
        fill.setAlpha(255);
        c.drawRect(0, TOP, 1280, TOP + HGT, fill);
        fill.setShader(null);

        float cyc = ((h.t - since) % 7f) / 7f;
        float al = cyc < 0.3f ? cyc / 0.3f : cyc < 0.85f ? 1f : 1f - (cyc - 0.85f) / 0.15f;
        float sp = cyc < 0.3f ? Kit.lerp(0.3f, 0.42f, cyc / 0.3f) : Kit.lerp(0.42f, 0.44f, (cyc - 0.3f) / 0.7f);
        c.drawText("A SINUX HOME PRESENTATION", 640, TOP + 168, pres);
        String t = a.name.toUpperCase(Locale.ENGLISH);
        title.setLetterSpacing(sp);
        title.setTextSize(100);
        Kit.fit(title, t, 1120);
        float fade = Kit.smooth(al);
        title.setAlpha(Math.round(255 * fade));
        title.setShadowLayer(30, 0, 2, Kit.a(0x80000000, fade));
        c.drawText(t, 640 + title.getTextSize() * sp / 2, TOP + 282, title);
        String line = a.line.isEmpty() ? "" : Character.toLowerCase(a.line.charAt(0)) + a.line.substring(1);
        c.drawText(line, 640, TOP + 330, sub);
        c.restore();

        c.drawText(h.hm + " " + h.ampm, 72, 56, bar);
        c.drawText(h.dateLong(), 1208, 56, barR);

        float total = 0;
        for (Home.App ai : h.apps) total += tab.measureText(ai.name.toUpperCase(Locale.ENGLISH));
        total += 34 * (h.apps.size() - 1);
        float x = 640 - total / 2;
        for (int i = 0; i < h.apps.size(); i++) {
            String s = h.apps.get(i).name.toUpperCase(Locale.ENGLISH);
            Paint p = i == h.focus ? tabOn : tab;
            c.drawText(s, x, 676, p);
            float w = tab.measureText(s);
            if (i == h.focus) {
                fill.setColor(0xFFFFFFFF);
                c.drawRect(x, 684, x + w - 4, 686, fill);
            }
            x += w + 34;
        }
    }
}
