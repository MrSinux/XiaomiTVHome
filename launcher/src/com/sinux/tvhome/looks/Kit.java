package com.sinux.tvhome.looks;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

import java.util.Random;

/** Small drawing helpers for looks. Everything is in the 1280 x 720 design space. */
public final class Kit {

    private Kit() {
    }

    /** Screen pixels per design pixel, set by the view; caches are drawn at this resolution. */
    public static float S = 1f;

    private static final RectF R = new RectF();

    /**
     * A fill paint. A colour of 0 means "set later" and gives opaque black: a paint's alpha also
     * scales any shader set on it, so a transparent one would draw gradients as nothing at all.
     */
    public static Paint paint(int color) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color == 0 ? 0xFF000000 : color);
        return p;
    }

    public static Paint stroke(int color, float width) {
        Paint p = paint(color);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(width);
        p.setStrokeCap(Paint.Cap.ROUND);
        return p;
    }

    public static Paint text(Typeface tf, float size, int color) {
        return text(tf, size, color, 0f, Paint.Align.LEFT);
    }

    public static Paint text(Typeface tf, float size, int color, float spacing) {
        return text(tf, size, color, spacing, Paint.Align.LEFT);
    }

    public static Paint text(Typeface tf, float size, int color, float spacing, Paint.Align align) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
        p.setTypeface(tf);
        p.setTextSize(size);
        p.setColor(color);
        p.setLetterSpacing(spacing);
        p.setTextAlign(align);
        return p;
    }

    /** The colour with its alpha multiplied by a (0 to 1). */
    public static int a(int color, float a) {
        int al = Math.round(((color >>> 24) & 0xFF) * clamp(a));
        return (color & 0x00FFFFFF) | (al << 24);
    }

    /** The colour at an exact alpha (0 to 1). */
    public static int alpha(int color, float a) {
        return (color & 0x00FFFFFF) | (Math.round(255 * clamp(a)) << 24);
    }

    public static int mix(int c1, int c2, float t) {
        t = clamp(t);
        int a = Math.round(((c1 >>> 24) & 0xFF) + ((((c2 >>> 24) & 0xFF) - ((c1 >>> 24) & 0xFF)) * t));
        int r = Math.round(((c1 >> 16) & 0xFF) + ((((c2 >> 16) & 0xFF) - ((c1 >> 16) & 0xFF)) * t));
        int g = Math.round(((c1 >> 8) & 0xFF) + ((((c2 >> 8) & 0xFF) - ((c1 >> 8) & 0xFF)) * t));
        int b = Math.round((c1 & 0xFF) + (((c2 & 0xFF) - (c1 & 0xFF)) * t));
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    /** Darker towards black by t (0 to 1), opaque. */
    public static int dark(int color, float t) {
        return mix(color | 0xFF000000, 0xFF000000, t);
    }

    public static int light(int color, float t) {
        return mix(color | 0xFF000000, 0xFFFFFFFF, t);
    }

    public static float clamp(float x) {
        return x < 0f ? 0f : x > 1f ? 1f : x;
    }

    public static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    /** Decelerating (cubic out), like the rest of the home screen's motion. */
    public static float ease(float x) {
        x = clamp(x);
        float r = 1f - x;
        return 1f - r * r * r;
    }

    public static float smooth(float x) {
        x = clamp(x);
        return x * x * (3f - 2f * x);
    }

    /** 0 to 1 and back, over a period in seconds. */
    public static float wave(float t, float period) {
        return 0.5f - 0.5f * (float) Math.cos(t * 2 * Math.PI / period);
    }

    public static void rr(Canvas c, float x, float y, float w, float h, float r, Paint p) {
        R.set(x, y, x + w, y + h);
        c.drawRoundRect(R, r, r, p);
    }

    public static void oval(Canvas c, float cx, float cy, float rx, float ry, Paint p) {
        R.set(cx - rx, cy - ry, cx + rx, cy + ry);
        c.drawOval(R, p);
    }

    public static Shader lin(float x0, float y0, float x1, float y1, int... colors) {
        return new LinearGradient(x0, y0, x1, y1, colors, null, Shader.TileMode.CLAMP);
    }

    public static Shader linAt(float x0, float y0, float x1, float y1, int[] colors, float[] pos) {
        return new LinearGradient(x0, y0, x1, y1, colors, pos, Shader.TileMode.CLAMP);
    }

    public static Shader rad(float cx, float cy, float r, int... colors) {
        return new RadialGradient(cx, cy, Math.max(1f, r), colors, null, Shader.TileMode.CLAMP);
    }

    private static final Paint GLOW = new Paint(Paint.ANTI_ALIAS_FLAG);

    /** A soft elliptical glow, colour at the centre fading to nothing. */
    public static void glow(Canvas c, float cx, float cy, float rx, float ry, int color) {
        c.save();
        c.translate(cx, cy);
        c.scale(1f, ry / Math.max(1f, rx));
        GLOW.setShader(new RadialGradient(0, 0, Math.max(1f, rx), new int[]{color, a(color, 0.45f), color & 0x00FFFFFF},
                new float[]{0f, 0.45f, 1f}, Shader.TileMode.CLAMP));
        c.drawCircle(0, 0, rx, GLOW);
        c.restore();
    }

    public static float tw(Paint p, String s) {
        return p.measureText(s);
    }

    /** Shrink a paint's text size until s fits in max. */
    public static void fit(Paint p, String s, float max) {
        float w = p.measureText(s);
        if (w > max && w > 0) p.setTextSize(p.getTextSize() * max / w);
    }

    /** Break s into lines no wider than max, at spaces. */
    public static String[] wrap(String s, Paint p, float max) {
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

    /** A bitmap to pre-draw into, at screen resolution, with a canvas already in design units. */
    public static Bitmap cache(float w, float h) {
        return Bitmap.createBitmap(Math.max(1, Math.round(w * S)), Math.max(1, Math.round(h * S)),
                Bitmap.Config.ARGB_8888);
    }

    public static Canvas canvas(Bitmap b) {
        Canvas c = new Canvas(b);
        c.scale(S, S);
        return c;
    }

    private static final Paint BLIT = new Paint(Paint.FILTER_BITMAP_FLAG);

    public static void blit(Canvas c, Bitmap b, float x, float y, float w, float h) {
        blit(c, b, x, y, w, h, 1f);
    }

    public static void blit(Canvas c, Bitmap b, float x, float y, float w, float h, float alpha) {
        if (b == null) return;
        R.set(x, y, x + w, y + h);
        BLIT.setAlpha(Math.round(255 * clamp(alpha)));
        c.drawBitmap(b, null, R, BLIT);
    }

    /** Fine grey noise for film grain and paper, tiled by the caller. */
    public static Bitmap noise(int size, int seed, int strength) {
        Bitmap b = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Random r = new Random(seed);
        int[] px = new int[size * size];
        for (int i = 0; i < px.length; i++) {
            int v = r.nextInt(256);
            px[i] = (r.nextInt(255) < strength ? 0x40 : 0) << 24 | v << 16 | v << 8 | v;
        }
        b.setPixels(px, 0, size, 0, 0, size, size);
        return b;
    }

    private static final Path PATH = new Path();

    /** A chevron pointing left (dir -1) or right (dir 1), centred on (cx, cy). */
    public static void chevron(Canvas c, float cx, float cy, float size, int dir, Paint stroke) {
        PATH.reset();
        PATH.moveTo(cx - dir * size * 0.3f, cy - size * 0.5f);
        PATH.lineTo(cx + dir * size * 0.3f, cy);
        PATH.lineTo(cx - dir * size * 0.3f, cy + size * 0.5f);
        c.drawPath(PATH, stroke);
    }

    /** Play (a triangle), centred. */
    public static void play(Canvas c, float cx, float cy, float size, Paint fill) {
        PATH.reset();
        PATH.moveTo(cx - size * 0.35f, cy - size * 0.5f);
        PATH.lineTo(cx + size * 0.5f, cy);
        PATH.lineTo(cx - size * 0.35f, cy + size * 0.5f);
        PATH.close();
        c.drawPath(PATH, fill);
    }

    public static void pause(Canvas c, float cx, float cy, float size, Paint fill) {
        float w = size * 0.28f;
        rr(c, cx - size * 0.38f, cy - size * 0.5f, w, size, w / 3, fill);
        rr(c, cx + size * 0.38f - w, cy - size * 0.5f, w, size, w / 3, fill);
    }

    /** Skip to next (dir 1) or previous (dir -1): a triangle and a bar. */
    public static void skip(Canvas c, float cx, float cy, float size, int dir, Paint fill) {
        PATH.reset();
        float x0 = cx - dir * size * 0.45f, x1 = cx + dir * size * 0.25f;
        PATH.moveTo(x0, cy - size * 0.45f);
        PATH.lineTo(x1, cy);
        PATH.lineTo(x0, cy + size * 0.45f);
        PATH.close();
        c.drawPath(PATH, fill);
        float bw = size * 0.14f;
        float bx = dir > 0 ? cx + size * 0.3f : cx - size * 0.3f - bw;
        rr(c, bx, cy - size * 0.45f, bw, size * 0.9f, bw / 2, fill);
    }

    /** A dock app's tile colour pair: deep at one corner, the app colour at the other. */
    public static Shader tileShader(int color, float x, float y, float w, float h) {
        return lin(x, y, x + w * 0.6f, y + h * 1.1f, dark(color, 0.78f), dark(color, 0.35f), color | 0xFF000000);
    }

    private static final java.util.WeakHashMap<Bitmap, android.graphics.BitmapShader> SHADERS =
            new java.util.WeakHashMap<>();
    private static final Paint BAN = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private static final android.graphics.Matrix M = new android.graphics.Matrix();

    /** A bitmap filling a rounded box (cropped to fill, like centerCrop). */
    public static void image(Canvas c, Bitmap b, float x, float y, float w, float h, float r, float alpha) {
        if (b == null) return;
        android.graphics.BitmapShader sh = SHADERS.get(b);
        if (sh == null) {
            sh = new android.graphics.BitmapShader(b, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
            SHADERS.put(b, sh);
        }
        float sc = Math.max(w / b.getWidth(), h / b.getHeight());
        M.setScale(sc, sc);
        M.postTranslate(x + (w - b.getWidth() * sc) / 2f, y + (h - b.getHeight() * sc) / 2f);
        sh.setLocalMatrix(M);
        BAN.setShader(sh);
        BAN.setAlpha(Math.round(255 * clamp(alpha)));
        rr(c, x, y, w, h, r, BAN);
    }

    private static final Paint TILE = new Paint(Paint.ANTI_ALIAS_FLAG);

    /**
     * An app as a tile: its own TV banner when it has one, otherwise its colour with its name.
     * name may be null to leave the name off a banner-less tile.
     */
    public static void tile(Canvas c, Home.App a, float x, float y, float w, float h, float r, float alpha,
                            Paint name) {
        if (a.banner != null) {
            image(c, a.banner, x, y, w, h, r, alpha);
            return;
        }
        TILE.setShader(tileShader(a.color, x, y, w, h));
        TILE.setAlpha(Math.round(255 * clamp(alpha)));
        rr(c, x, y, w, h, r, TILE);
        if (name != null) {
            int was = name.getAlpha();
            name.setAlpha(Math.round(was * clamp(alpha)));
            Paint.Align al = name.getTextAlign();
            name.setTextAlign(Paint.Align.LEFT);
            c.drawText(a.name, x + Math.min(16, w * 0.08f), y + h - Math.min(14, h * 0.12f), name);
            name.setTextAlign(al);
            name.setAlpha(was);
        }
    }

    /** A path from absolute SVG commands: M, L, H, V, C, Q and Z (numbers separated by spaces or commas). */
    public static Path svg(String d) {
        Path p = new Path();
        String[] tok = d.replace(",", " ").replaceAll("([MLHVCQZmlhvcqz])", " $1 ").trim().split("\\s+");
        char cmd = 'M';
        float x = 0, y = 0;
        int i = 0;
        while (i < tok.length) {
            String t = tok[i];
            if (t.length() == 1 && Character.isLetter(t.charAt(0))) {
                cmd = t.charAt(0);
                i++;
                if (cmd == 'Z' || cmd == 'z') {
                    p.close();
                    continue;
                }
            }
            switch (cmd) {
                case 'M':
                    x = Float.parseFloat(tok[i++]);
                    y = Float.parseFloat(tok[i++]);
                    p.moveTo(x, y);
                    cmd = 'L';
                    break;
                case 'L':
                    x = Float.parseFloat(tok[i++]);
                    y = Float.parseFloat(tok[i++]);
                    p.lineTo(x, y);
                    break;
                case 'H':
                    x = Float.parseFloat(tok[i++]);
                    p.lineTo(x, y);
                    break;
                case 'V':
                    y = Float.parseFloat(tok[i++]);
                    p.lineTo(x, y);
                    break;
                case 'C': {
                    float x1 = Float.parseFloat(tok[i++]), y1 = Float.parseFloat(tok[i++]);
                    float x2 = Float.parseFloat(tok[i++]), y2 = Float.parseFloat(tok[i++]);
                    x = Float.parseFloat(tok[i++]);
                    y = Float.parseFloat(tok[i++]);
                    p.cubicTo(x1, y1, x2, y2, x, y);
                    break;
                }
                case 'Q': {
                    float x1 = Float.parseFloat(tok[i++]), y1 = Float.parseFloat(tok[i++]);
                    x = Float.parseFloat(tok[i++]);
                    y = Float.parseFloat(tok[i++]);
                    p.quadTo(x1, y1, x, y);
                    break;
                }
                default:
                    i++;
                    break;
            }
        }
        return p;
    }

    /** A white focus ring just outside a rounded box. */
    public static void ring(Canvas c, float x, float y, float w, float h, float r, float width, int color) {
        Paint p = stroke(color, width);
        rr(c, x - width / 2, y - width / 2, w + width, h + width, r + width / 2, p);
    }
}
