package com.sinux.tvhome.looks;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.SweepGradient;

import java.util.Locale;

/**
 * 17 Now Playing: music first. Whatever Spotify (or any app) is playing, with its album art on a
 * sleeve, a record that spins while it plays, the track's progress and the controls. The other
 * apps sit underneath. The light behind it takes the album art's colour.
 */
final class L17NowPlaying extends Look {

    L17NowPlaying() {
        super(17, "Now Playing", "MUSIC FIRST");
    }

    private static final String SPOTIFY_PKG = "com.spotify.tv.android";
    private static final int GREEN = 0xFF1ED760, CYAN = 0xFF00AAC8, INK = 0xFF07090C;
    /** The sleeve (album art), the record behind it, and the text column. */
    private static final float AX = 72, AY = 122, AS = 370, RX = 415, RY = 307, RR = 175, TX = 650, TW = 560;
    private static final float TILE_Y = 612, TILE_W = 150, TILE_H = 64;
    private static final float CTRL_PREV = 682, CTRL_PLAY = 778, CTRL_NEXT = 874;

    private Bitmap record;
    private Shader glowA, glowB, sheen, sky, under;
    private Shader[] tiles = new Shader[0];
    private final Path sleeve = new Path(), hill1 = Kit.svg("M0 290 C80 240 150 320 230 270 C290 232 330 262 370 240"
            + " L370 370 L0 370 Z"), hill2 = Kit.svg("M0 320 C90 290 170 350 250 315 C300 294 340 310 370 300 L370 370"
            + " L0 370 Z");
    /** fill takes colours; sp only ever draws shaders, so its alpha is always full. */
    private final Paint fill = Kit.paint(0), sp = Kit.paint(0xFF000000), line = Kit.stroke(0xFFFFFFFF, 1),
            shade = Kit.paint(INK),
            spin = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
    private Paint top, clock, brand, title, sub, times, hint, label, tileName;
    private int accent = GREEN;
    private Bitmap artFor;
    private boolean artChecked;
    private float angle, lastT = -1;
    private String key = null;
    private String[] titleLines = new String[0];
    private String subLine = "";
    private final android.graphics.Matrix m = new android.graphics.Matrix();

    @Override
    public int[][] cells(Home h) {
        int sp = h.indexOf(SPOTIFY_PKG), n = 0;
        int[] others = new int[Math.max(0, h.apps.size() - (sp >= 0 ? 1 : 0))];
        for (int i = 0; i < h.apps.size(); i++) if (i != sp) others[n++] = i;
        int[] controls = {Home.SPOTIFY, Home.PREV, Home.PLAY, Home.NEXT};
        return others.length == 0 ? new int[][]{controls} : new int[][]{controls, others};
    }

    @Override
    public int fps(Home h) {
        return h.now.playing ? 20 : 0;
    }

    @Override
    public void prepare(Home h) {
        top = Kit.text(h.sans(700), 14, 0xFF9FE8BC, 0.24f);
        clock = Kit.text(h.sans(600), 24, 0xFFFFFFFF, 0f, Paint.Align.RIGHT);
        brand = Kit.text(h.sans(700), 12, 0xFF7E8A84, 0.34f, Paint.Align.RIGHT);
        title = Kit.text(h.sans(800), 60, 0xFFFFFFFF, -0.03f);
        sub = Kit.text(h.sans(500), 28, 0xFFB8C2BC);
        times = Kit.text(h.sans(500), 14, 0xFF7E8A84);
        hint = Kit.text(h.sans(400), 16, 0xFF9AA59F);
        label = Kit.text(h.sans(700), 13, 0xFF7E8A84, 0.24f);
        tileName = Kit.text(h.sans(700), 16, 0xFFFFFFFF);
        key = null;
        artFor = null;
        artChecked = false;
        accent = GREEN;
        shaders();

        sleeve.reset();
        sleeve.addRoundRect(new RectF(AX, AY, AX + AS, AY + AS), 10, 10, Path.Direction.CW);
        sky = Kit.linAt(AX, AY, AX + AS, AY + AS, new int[]{0xFF0E3B4A, 0xFF137A5A, GREEN}, new float[]{0f, 0.5f, 1f});
        under = Kit.rad(0, 0, RR + 20, 0x8C000000, 0x3F000000, 0x00000000);
        tiles = new Shader[h.apps.size()];
        for (int i = 0; i < tiles.length; i++) {
            int col = h.apps.get(i).color;
            tiles[i] = Kit.lin(0, 0, TILE_W * 0.5f, TILE_H * 1.6f, Kit.dark(col, 0.8f), col | 0xFF000000);
        }
        sheen = new SweepGradient(RX, RY, new int[]{0x00FFFFFF, 0x16FFFFFF, 0x00FFFFFF, 0x00FFFFFF, 0x10FFFFFF,
                0x00FFFFFF, 0x00FFFFFF}, new float[]{0f, 0.07f, 0.15f, 0.5f, 0.57f, 0.65f, 1f});

        // The record, drawn once: grooves, a few track gaps, the label and a highlight that shows it turning.
        record = Kit.cache(2 * RR, 2 * RR);
        Canvas c = Kit.canvas(record);
        c.translate(RR, RR);
        Paint p = Kit.paint(0xFF1B1B1B);
        c.drawCircle(0, 0, RR, p);
        Paint groove = Kit.stroke(0xFF131313, 2);
        groove.setStrokeCap(Paint.Cap.BUTT);
        for (float r = 51; r < RR - 2; r += 4) c.drawCircle(0, 0, r, groove);
        Paint gap = Kit.stroke(0xFF262626, 1.4f);
        for (float r : new float[]{86, 117, 147}) c.drawCircle(0, 0, r, gap);
        p.setColor(0xFF111111);
        c.drawCircle(0, 0, 49.5f, p);
        p.setColor(0xFF0B3B22);
        c.drawCircle(0, 0, 47, p);
        p.setColor(GREEN);
        c.drawCircle(0, 0, 42, p);
        p.setColor(0x40FFFFFF);
        c.drawRect(-1, -105, 1, -75, p);
        c.drawRect(-1, 120, 1, 140, p);
        p.setColor(INK);
        c.drawCircle(0, 0, 3, p);
        shade.setShadowLayer(40, 0, 30, 0x99000000);
    }

    @Override
    public void release() {
        record = null;
        artFor = null;
    }

    private void shaders() {
        glowA = Kit.rad(0, 0, 403, Kit.alpha(accent, 0.35f), Kit.alpha(accent, 0.16f), accent & 0x00FFFFFF);
        int b = Kit.mix(accent, CYAN, 0.55f);
        glowB = Kit.rad(0, 0, 358, Kit.alpha(b, 0.25f), Kit.alpha(b, 0.11f), b & 0x00FFFFFF);
    }

    /** The art's own colour, brightened, for the light behind it; Spotify green when there's no art. */
    private void accentFrom(Bitmap art) {
        int col = GREEN;
        if (art != null) {
            try {
                Bitmap one = Bitmap.createScaledBitmap(art, 1, 1, true);
                float[] hsv = new float[3];
                Color.colorToHSV(one.getPixel(0, 0), hsv);
                if (hsv[1] > 0.12f) {
                    hsv[1] = Math.max(hsv[1], 0.55f);
                    hsv[2] = Math.max(hsv[2], 0.8f);
                    col = Color.HSVToColor(hsv);
                }
            } catch (RuntimeException ignored) {
            }
        }
        if (col != accent) {
            accent = col;
            shaders();
        }
    }

    /** How much a cell is in focus, 0 to 1, easing from the last cell to this one. */
    private static float on(Home h, int r, int c) {
        boolean cur = r == h.row && c == h.col, prev = r == h.prevRow && c == h.prevCol;
        if (cur && prev) return 1f;
        if (cur) return h.p;
        if (prev) return 1f - h.p;
        return 0f;
    }

    private static String clock(long ms) {
        long s = Math.max(0, ms / 1000);
        return (s / 60) + ":" + (s % 60 < 10 ? "0" : "") + (s % 60);
    }

    @Override
    public void draw(Canvas c, Home h) {
        if (record == null) return;
        Home.Now now = h.now;
        if (now.art != artFor || !artChecked) {
            artFor = now.art;
            artChecked = true;
            accentFrom(now.art);
        }
        float dt = lastT < 0 ? 0 : Math.max(0f, Math.min(0.2f, h.t - lastT));
        lastT = h.t;
        if (now.playing) angle = (angle + dt * 100f) % 360f;

        c.drawColor(INK);
        glow(c, glowA, 282, 324, 403, 302);
        glow(c, glowB, 512, 504, 358, 252);

        // The record, turning behind its sleeve; the light on it stays put.
        glow(c, under, RX, RY + 22, RR + 20, RR + 20);
        c.save();
        c.rotate(angle, RX, RY);
        m.setScale(1f / Kit.S, 1f / Kit.S);
        m.postTranslate(RX - RR, RY - RR);
        c.drawBitmap(record, m, spin);
        c.restore();
        sp.setShader(sheen);
        c.drawCircle(RX, RY, RR, sp);

        // The sleeve: the album art, or a quiet landscape when there's none.
        float fa = on(h, 0, 0), lift = 6f * fa;
        c.save();
        c.translate(0, -lift);
        c.drawPath(sleeve, shade);
        c.save();
        c.clipPath(sleeve);
        if (now.active && now.art != null) {
            Kit.image(c, now.art, AX, AY, AS, AS, 10, 1f);
        } else {
            sp.setShader(sky);
            c.drawRect(AX, AY, AX + AS, AY + AS, sp);
            fill.setColor(0xD9BFFFE0);
            c.drawCircle(AX + 250, AY + 120, 80, fill);
            c.translate(AX, AY);
            fill.setColor(0xE606241C);
            c.drawPath(hill1, fill);
            fill.setColor(0xFF03140F);
            c.drawPath(hill2, fill);
        }
        c.restore();
        if (fa > 0f) Kit.ring(c, AX, AY, AS, AS, 10, 4, Kit.alpha(0xFFFFFFFF, fa));
        c.restore();

        // Top bar.
        String src = appName(h, now.pkg);
        String verb = now.playing ? "NOW PLAYING" : "PAUSED";
        String from = !now.active ? "NOTHING PLAYING" : src != null ? verb + " ON " + src : verb;
        fill.setColor(now.active ? GREEN : 0xFF4A524E);
        c.drawCircle(77, 56, 5, fill);
        top.setColor(now.active ? 0xFF9FE8BC : 0xFF7E8A84);
        c.drawText(from, 94, 61, top);
        c.drawText("SINUX", 1208, 60, brand);
        c.drawText(h.hm + " " + h.ampm, 1208 - brand.measureText("SINUX") - 22, 65, clock);

        // Title, artist and album; wrapped once per track.
        String k = now.active + "|" + now.title + "|" + now.artist + "|" + now.album + "|" + now.access;
        if (!k.equals(key)) {
            key = k;
            String t = now.active && !now.title.isEmpty() ? now.title : "Nothing playing";
            title.setTextSize(60);
            if (title.measureText(t) <= TW) {
                titleLines = new String[]{t};
            } else {
                title.setTextSize(50);
                String[] w = Kit.wrap(t, title, TW);
                titleLines = w.length <= 2 ? w : new String[]{w[0],
                        ellipsize(title, android.text.TextUtils.join(" ", java.util.Arrays.copyOfRange(w, 1, w.length)), TW)};
            }
            if (!now.access) {
                subLine = "Allow notification access to show music here";
            } else if (now.active) {
                String s = now.artist;
                if (!now.album.isEmpty() && !now.album.equals(now.title)) s = s.isEmpty() ? now.album : s + " · " + now.album;
                subLine = ellipsize(sub, s, TW);
            } else {
                subLine = "Press OK to open Spotify and pick something";
            }
        }
        boolean two = titleLines.length > 1;
        title.setTextSize(two ? 50 : 60);
        for (int i = 0; i < titleLines.length; i++) {
            Kit.fit(title, titleLines[i], TW);
            c.drawText(titleLines[i], TX, two ? 201 + i * 52.5f : 210, title);
        }
        float y = two ? 299 : 257;
        sub.setTextSize(now.active ? 28 : 24);
        c.drawText(subLine, TX, y, sub);

        // Progress, with elapsed and total time.
        float by = y + 47;
        fill.setColor(0x29FFFFFF);
        Kit.rr(c, TX, by, TW, 6, 3, fill);
        if (now.active && now.duration > 0) {
            long pos = Math.min(now.duration, now.positionNow());
            float f = pos / (float) now.duration;
            fill.setColor(accent);
            Kit.rr(c, TX, by, Math.max(6, TW * f), 6, 3, fill);
            times.setTextAlign(Paint.Align.LEFT);
            c.drawText(clock(pos), TX, by + 28, times);
            times.setTextAlign(Paint.Align.RIGHT);
            c.drawText(clock(now.duration), TX + TW, by + 28, times);
        }

        // Previous, play or pause, next.
        float cy = by + 88;
        button(c, h, CTRL_PREV, cy, 32, 1, false, now);
        button(c, h, CTRL_PLAY, cy, 42, 2, true, now);
        button(c, h, CTRL_NEXT, cy, 32, 3, false, now);
        int pi = now.pkg == null ? -1 : h.indexOf(now.pkg);
        String opens = pi >= 0 ? h.apps.get(pi).name : SPOTIFY_PKG.equals(now.pkg) ? "Spotify" : "the app";
        String hs = !now.active ? "OK opens Spotify" : h.row == 0 && h.col == 0 ? "OK opens " + opens
                : "OK plays and pauses";
        c.drawText(hs, CTRL_NEXT + 52, cy + 6, hint);

        // The other apps.
        c.drawText("WATCH", 72, TILE_Y + 37, label);
        if (h.apps.isEmpty()) return;
        int[][] cells = cells(h);
        if (cells.length < 2) return;
        float x = 72 + label.measureText("WATCH") + 22;
        for (int i = 0; i < cells[1].length; i++) {
            Home.App a = h.apps.get(cells[1][i]);
            float f = on(h, 1, i), tx = x + i * (TILE_W + 14), ty = TILE_Y - 6 * f;
            c.save();
            c.scale(1f + 0.06f * f, 1f + 0.06f * f, tx + TILE_W / 2, ty + TILE_H / 2);
            int ai = cells[1][i];
            if (ai < tiles.length) {
                c.save();
                c.translate(tx, ty);
                sp.setShader(tiles[ai]);
                Kit.rr(c, 0, 0, TILE_W, TILE_H, 14, sp);
                c.restore();
            }
            tileName.setTextSize(16);
            Kit.fit(tileName, a.name, TILE_W - 32);
            c.drawText(a.name, tx + 16, ty + TILE_H / 2 + 6, tileName);
            if (f > 0f) Kit.ring(c, tx, ty, TILE_W, TILE_H, 14, 3, Kit.alpha(0xFFFFFFFF, f));
            c.restore();
        }
    }

    /** One transport button; col is its cell in the top row. */
    private void button(Canvas c, Home h, float cx, float cy, float r, int col, boolean main, Home.Now now) {
        float f = on(h, 0, col), s = 1f + 0.08f * f;
        c.save();
        c.scale(s, s, cx, cy);
        if (main) {
            if (f > 0f) {
                fill.setColor(Kit.alpha(accent, 0.6f * f));
                c.drawCircle(cx, cy, r + 5, fill);
            }
            fill.setColor(now.active ? 0xFFFFFFFF : 0xFFD7DCD9);
            c.drawCircle(cx, cy, r, fill);
            fill.setColor(INK);
            if (now.playing) Kit.pause(c, cx, cy, 26, fill);
            else Kit.play(c, cx + 2, cy, 28, fill);
        } else {
            fill.setColor(Kit.alpha(0xFFFFFFFF, 0.06f + 0.14f * f));
            c.drawCircle(cx, cy, r, fill);
            line.setStrokeWidth(1f + 2f * f);
            line.setColor(Kit.alpha(0xFFFFFFFF, 0.25f + 0.7f * f));
            c.drawCircle(cx, cy, r, line);
            fill.setColor(now.active ? 0xFFFFFFFF : 0x99FFFFFF);
            Kit.skip(c, cx, cy, 20, col == 1 ? -1 : 1, fill);
        }
        c.restore();
    }

    private void glow(Canvas c, Shader s, float cx, float cy, float rx, float ry) {
        c.save();
        c.translate(cx, cy);
        c.scale(1f, ry / rx);
        sp.setShader(s);
        c.drawCircle(0, 0, rx, sp);
        c.restore();
    }

    /** The playing app's name in capitals, or null when it isn't one of the dock apps. */
    private static String appName(Home h, String pkg) {
        int i = pkg == null ? -1 : h.indexOf(pkg);
        if (i >= 0) return h.apps.get(i).name.toUpperCase(Locale.ENGLISH);
        return SPOTIFY_PKG.equals(pkg) ? "SPOTIFY" : null;
    }

    /** Cut s to fit max, ending in an ellipsis. */
    private static String ellipsize(Paint p, String s, float max) {
        if (p.measureText(s) <= max) return s;
        String e = "…";
        int n = s.length();
        while (n > 1 && p.measureText(s.substring(0, n).trim() + e) > max) n--;
        return s.substring(0, n).trim() + e;
    }
}
