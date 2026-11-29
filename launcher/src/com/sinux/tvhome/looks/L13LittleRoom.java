package com.sinux.tvhome.looks;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

/**
 * 13 Little Room: a tiny isometric room where each app is a thing in it (Spotify is the speaker,
 * Netflix the popcorn); a label hops to the one you're on and it glows.
 */
final class L13LittleRoom extends Look {

    L13LittleRoom() {
        super(13, "Little Room", "PLAYFUL · DEPTH");
    }

    /** The room's drawing sits this far right of its own coordinates. */
    private static final float DX = 120;

    /** One shape of a thing, filled or stroked. */
    private static final class Part {
        final Path path;
        final Paint paint;

        Part(Path path, Paint paint) {
            this.path = path;
            this.paint = paint;
        }
    }

    /** A thing standing for an app: its shapes, where its label points and where its glow falls. */
    private static final class Thing {
        final String pkg, noun;
        final float tipX, tipY, gx, gy, grx, gry;
        final Part[] parts;

        Thing(String pkg, String noun, float tipX, float tipY, float gx, float gy, float grx, float gry,
              Part... parts) {
            this.pkg = pkg;
            this.noun = noun;
            this.tipX = tipX;
            this.tipY = tipY;
            this.gx = gx;
            this.gy = gy;
            this.grx = grx;
            this.gry = gry;
            this.parts = parts;
        }
    }

    private static Part poly(String pts, int color) {
        return new Part(Kit.svg("M" + pts.trim().replace(" ", " L ") + " Z"), Kit.paint(color));
    }

    private static Part bar(float x0, float y0, float x1, float y1, int color, float w, boolean round) {
        Path p = new Path();
        p.moveTo(x0, y0);
        p.lineTo(x1, y1);
        Paint s = Kit.stroke(color, w);
        if (!round) s.setStrokeCap(Paint.Cap.BUTT);
        return new Part(p, s);
    }

    private static Part ellipse(float cx, float cy, float rx, float ry, float deg, int color) {
        Path p = new Path();
        p.addOval(new RectF(cx - rx, cy - ry, cx + rx, cy + ry), Path.Direction.CW);
        if (deg != 0) {
            Matrix m = new Matrix();
            m.setRotate(deg, cx, cy);
            p.transform(m);
        }
        return new Part(p, Kit.paint(color));
    }

    private static Part box(float x, float y, float w, float h, float r, int color) {
        Path p = new Path();
        p.addRoundRect(new RectF(x, y, x + w, y + h), r, r, Path.Direction.CW);
        return new Part(p, Kit.paint(color));
    }

    /** The things, back to front so nearer ones draw over farther ones. */
    private static Thing[] build() {
        return new Thing[]{
                new Thing("com.google.android.youtube.tv", "Screen", 527, 174, 527, 250, 124, 98,
                        poly("579,257 475,317 475,243 579,183", 0xFF1C1C24),
                        poly("574,254 481,308 481,246 574,192", 0xFFFF3B3B),
                        poly("519,236 519,260 539,244", 0xFFFFFFFF)),
                new Thing("com.mitv.livetv", "Antenna", 862, 262, 862, 318, 96, 74,
                        poly("893,346 870,359 870,351 893,338", 0xFF9C88C2),
                        poly("834,338 870,359 870,351 834,330", 0xFFA996CF),
                        poly("856,317 893,338 870,351 834,330", 0xFFB9A6DA),
                        box(853, 322, 20, 12, 3, 0xFF5D6170),
                        bar(859, 322, 837, 276, 0xFF8D93A3, 3, true),
                        bar(867, 322, 887, 274, 0xFF8D93A3, 3, true),
                        ellipse(837, 276, 4, 4, 0, 0xFFC0C8D8),
                        ellipse(887, 274, 4, 4, 0, 0xFFC0C8D8)),
                new Thing("com.wbd.stream", "Projector", 711, 364, 711, 432, 92, 46,
                        poly("744,430 713,448 713,414 744,396", 0xFF5B43C9),
                        poly("678,428 713,448 713,414 678,394", 0xFF7C5CFF),
                        poly("709,376 744,396 713,414 678,394", 0xFF9B85FF),
                        ellipse(728, 421, 8, 11, 30, 0xFF1A1238)),
                new Thing("com.netflix.ninja", "Popcorn", 514, 410, 514, 492, 84, 42,
                        poly("542,488 514,504 514,458 542,442", 0xFFE5E0D8),
                        poly("487,488 514,504 514,458 487,442", 0xFFF4EFE8),
                        poly("514,426 542,442 514,458 487,442", 0xFFFFF4D6),
                        bar(492, 492, 492, 446, 0xFFE50914, 5, false),
                        bar(501, 496, 501, 450, 0xFFE50914, 5, false),
                        bar(509, 502, 509, 456, 0xFFE50914, 5, false),
                        bar(537, 492, 537, 446, 0xFFE50914, 5, false),
                        bar(528, 496, 528, 450, 0xFFE50914, 5, false),
                        bar(520, 502, 520, 456, 0xFFE50914, 5, false),
                        ellipse(514, 436, 26, 12, 0, 0xFFFFE7A3),
                        ellipse(504, 430, 7, 7, 0, 0xFFFFF6DA),
                        ellipse(520, 428, 8, 8, 0, 0xFFFFF1C4),
                        ellipse(528, 436, 6, 6, 0, 0xFFFFF6DA)),
                new Thing("com.spotify.tv.android", "Speaker", 779, 328, 779, 490, 110, 56,
                        poly("822,485 779,510 779,390 822,365", 0xFF262A33),
                        poly("735,485 779,510 779,390 735,365", 0xFF2F343E),
                        poly("779,340 822,365 779,390 735,365", 0xFF3A3F4A),
                        ellipse(757, 436, 16, 24, -30, 0xFF1ED760),
                        ellipse(757, 436, 7, 11, -30, 0xFF0B3B22),
                        ellipse(757, 398, 7, 10, -30, 0xFF9FF5C0)),
                new Thing("com.amazon.amazonvideo.livingroom", "Box", 618, 448, 618, 532, 104, 52,
                        poly("662,528 618,552 618,508 662,484", 0xFFB98A4E),
                        poly("575,528 618,552 618,508 575,484", 0xFFCC9C5E),
                        poly("618,458 662,484 618,508 575,484", 0xFFE2B77A),
                        bar(640, 471, 597, 496, 0xFF1A98FF, 7, false),
                        bar(597, 540, 597, 496, 0xFF1A98FF, 7, false)),
        };
    }

    /** Where the wall clock hangs, in room coordinates. */
    private static final float CLOCK_X = 744, CLOCK_Y = 228, CLOCK_R = 24;

    private final Thing[] things = build();
    private Bitmap shell;
    private final Matrix wall = new Matrix();
    private final Paint pill = Kit.paint(0xFFFFFFFF), tail = Kit.paint(0xFFFFFFFF), dot = Kit.paint(0xFF2A2340);
    private final Paint hourHand = Kit.stroke(0xFF2A2340, 3), minHand = Kit.stroke(0xFF2A2340, 2);
    private final Path tailPath = new Path();
    private Paint time, date, brand, title, desc, hint, legend, legendOn, label;
    private int lastFocus = -1;
    private String[] lines = new String[0];

    @Override
    public int fps(Home h) {
        return 20;
    }

    @Override
    public void prepare(Home h) {
        wall.setValues(new float[]{0.866f, 0f, 0f, 0.5f, 1f, 0f, 0f, 0f, 1f});
        pill.setShadowLayer(24, 0, 10, 0x4D000000);
        time = Kit.text(h.font("fredoka-600"), 44, 0xFFFFFFFF);
        date = Kit.text(h.font("fredoka-500"), 18, 0xFFCFC4F0);
        brand = Kit.text(h.sans(700), 12, 0xFFB7A9E6, 0.34f, Paint.Align.RIGHT);
        title = Kit.text(h.font("fredoka-600"), 60, 0xFFFFFFFF);
        desc = Kit.text(h.font("fredoka-500"), 20, 0xFFDCD3F7);
        hint = Kit.text(h.font("fredoka-500"), 16, 0xFFA99CD8);
        legend = Kit.text(h.font("fredoka-500"), 15, 0xB3CFC4F0, 0f, Paint.Align.RIGHT);
        legendOn = Kit.text(h.font("fredoka-600"), 15, 0xFFFFFFFF, 0f, Paint.Align.RIGHT);
        label = Kit.text(h.font("fredoka-600"), 22, 0xFF1A1333, 0f, Paint.Align.CENTER);
        lastFocus = -1;

        shell = Kit.cache(1280, 720);
        Canvas c = Kit.canvas(shell);
        Paint p = Kit.paint(0);
        p.setShader(Kit.lin(400, -40, 880, 760, 0xFF1A1333, 0xFF2E2357));
        c.drawRect(0, 0, 1280, 720, p);
        p.setShader(null);
        Kit.glow(c, 794, 396, 448, 302, 0xFF4A3A82);
        p.setColor(0x99FFFFFF);
        float[][] stars = {{90, 420, 1.2f}, {220, 600, 1f}, {1180, 120, 1.3f}, {1110, 300, 1f}, {980, 70, 1f},
                {300, 210, 1f}, {1240, 560, 1.1f}};
        for (float[] s : stars) c.drawCircle(s[0], s[1], s[2], p);

        c.save();
        c.translate(DX, 0);
        Part[] room = {
                poly("380,490 640,340 640,110 380,260", 0xFFE9DDF7),
                poly("640,340 900,490 900,260 640,110", 0xFFD8C8F0),
                poly("640,340 900,490 640,640 380,490", 0xFFF6EEF8),
                poly("623,420 779,510 640,590 484,500", 0xFFF2C9DA),
                poly("454,340 402,370 402,288 454,258", 0xFF22202B),
        };
        for (Part r : room) c.drawPath(r.path, r.paint);
        // A SINUX sign on the door, painted onto the left wall.
        c.save();
        c.skew(0f, (float) Math.tan(Math.toRadians(-30)));
        c.drawText("SINUX", 428, 565, Kit.text(h.font("fredoka-600"), 12, 0xFFE9DDF7, 0.21f, Paint.Align.CENTER));
        c.restore();
        // The clock face, flat on the right wall; its hands tell the real time.
        c.save();
        c.translate(CLOCK_X, CLOCK_Y);
        c.concat(wall);
        c.drawCircle(0, 0, CLOCK_R, Kit.paint(0xFFFFFFFF));
        c.drawCircle(0, 0, CLOCK_R, Kit.stroke(0xFF7A6A9A, 3));
        c.restore();
        c.restore();
    }

    @Override
    public void release() {
        shell = null;
    }

    private Thing thingFor(Home.App a) {
        if (a == null) return null;
        for (Thing t : things) if (t.pkg.equals(a.pkg)) return t;
        return null;
    }

    @Override
    public void draw(Canvas c, Home h) {
        Home.App a = h.focused();
        if (a == null || shell == null) return;
        Thing cur = thingFor(a), prev = thingFor(h.app(h.prevFocus));
        if (lastFocus != h.focus) {
            lastFocus = h.focus;
            String what = cur != null ? "The " + cur.noun.toLowerCase(java.util.Locale.ENGLISH) + ". " : "";
            lines = Kit.wrap(what + a.line + ".", desc, 400);
        }
        Kit.blit(c, shell, 0, 0, 1280, 720);

        float pulse = 0.55f + 0.45f * Kit.smooth(Kit.wave(h.t, 3.2f));
        boolean moving = prev != null && prev != cur && h.p < 1f;
        c.save();
        c.translate(DX, 0);
        if (moving) {
            Home.App pa = h.app(h.prevFocus);
            Kit.glow(c, prev.gx, prev.gy, prev.grx, prev.gry, Kit.alpha(pa.color, 0.75f * pulse * (1f - h.p)));
        }
        if (cur != null) {
            Kit.glow(c, cur.gx, cur.gy, cur.grx, cur.gry, Kit.alpha(a.color, 0.75f * pulse * (moving ? h.p : 1f)));
        }
        for (Thing t : things) for (Part p : t.parts) c.drawPath(p.path, p.paint);
        hands(c, h);
        c.restore();

        // The label hops from the last thing to this one, then bobs.
        float tx = cur != null ? cur.tipX : 640, ty = cur != null ? cur.tipY : 470;
        if (moving) {
            tx = Kit.lerp(prev.tipX, tx, h.p);
            ty = Kit.lerp(prev.tipY, ty, h.p) - 46f * (float) Math.sin(Math.PI * h.p);
        }
        ty -= 8f * Kit.smooth(Kit.wave(h.t, 3.6f));
        tx += DX;
        float pw = label.measureText(a.name) + 36, ph = 46;
        float px = Math.max(16, Math.min(1264 - pw, tx - pw / 2)), py = ty - 12 - ph;
        Kit.rr(c, px, py, pw, ph, 18, pill);
        tailPath.reset();
        tailPath.moveTo(tx - 10, ty - 13);
        tailPath.lineTo(tx + 10, ty - 13);
        tailPath.lineTo(tx, ty);
        tailPath.close();
        c.drawPath(tailPath, tail);
        c.drawText(a.name, px + pw / 2, py + 31, label);

        c.drawText(h.hm + " " + h.ampm.toLowerCase(java.util.Locale.ENGLISH), 72, 95, time);
        c.drawText(h.dayLong + " " + h.dayNum + " " + h.month, 72, 127, date);
        c.drawText("SINUX", 1208, 74, brand);

        title.setTextSize(60);
        Kit.fit(title, a.name, 420);
        c.drawText(a.name, 72, 504, title);
        for (int i = 0; i < lines.length; i++) c.drawText(lines[i], 72, 543 + i * 28, desc);
        c.drawText("Arrows hop between things · OK opens", 72, 556 + lines.length * 28, hint);

        int n = h.apps.size();
        for (int i = 0; i < n; i++) {
            Home.App ai = h.apps.get(i);
            Thing t = thingFor(ai);
            String s = (t != null ? t.noun + " · " : "") + ai.name;
            c.drawText(s, 1208, 676 - (n - 1 - i) * 24, i == h.focus ? legendOn : legend);
        }
    }

    /** The clock's hands, in the wall's own plane. */
    private void hands(Canvas c, Home h) {
        c.save();
        c.translate(CLOCK_X, CLOCK_Y);
        c.concat(wall);
        double hr = Math.toRadians(((h.hour % 12) + h.minute / 60.0) * 30), mn = Math.toRadians(h.minute * 6);
        c.drawLine(0, 0, (float) (13 * Math.sin(hr)), (float) (-13 * Math.cos(hr)), hourHand);
        c.drawLine(0, 0, (float) (19 * Math.sin(mn)), (float) (-19 * Math.cos(mn)), minHand);
        c.drawCircle(0, 0, 2.5f, dot);
        c.restore();
    }
}
