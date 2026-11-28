package com.sinux.tvhome;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.view.View;

/**
 * The home screen backdrop: a night sky over three ridgelines, plus a soft glow that takes the
 * colour of the app in focus. Drawn with plain Canvas calls; it only redraws while the glow fades.
 * All coordinates are in a 1280x720 design space and scaled to the screen.
 */
public class SceneView extends View {

    private static final float[] RIDGE_1 = {0, 430, 120, 392, 230, 418, 360, 360, 470, 404, 590, 372, 700, 410, 820, 352, 940, 398, 1060, 366, 1170, 402, 1280, 380};
    private static final float[] RIDGE_2 = {0, 480, 140, 446, 260, 470, 400, 428, 520, 466, 660, 438, 790, 474, 910, 432, 1040, 468, 1160, 440, 1280, 462};
    private static final float[] RIDGE_3 = {0, 540, 170, 508, 300, 532, 450, 500, 600, 530, 740, 506, 880, 538, 1020, 510, 1150, 534, 1280, 514};
    // x, y, radius, alpha (0..1)
    private static final float[] STARS = {
            612, 74, 1.2f, .8f, 702, 132, .9f, .6f, 818, 58, 1.3f, .9f, 884, 188, .8f, .5f, 948, 96, 1f, .7f,
            1088, 66, 1.2f, .8f, 1152, 214, .9f, .55f, 1214, 122, 1.1f, .7f, 540, 168, .8f, .5f, 760, 230, .9f, .45f,
            1010, 250, .8f, .4f, 470, 96, 1f, .6f, 1240, 292, .8f, .4f, 660, 300, .7f, .35f, 380, 40, .9f, .5f,
            300, 140, .8f, .4f, 1180, 30, 1f, .6f};

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path ridge1 = new Path(), ridge2 = new Path(), ridge3 = new Path();
    private LinearGradient sky, shade;
    private float s = 1f;
    private int glow = Color.argb(110, 30, 215, 96);
    private ValueAnimator anim;

    public SceneView(Context c) {
        super(c);
    }

    /** Fade the glow to a new colour (ARGB, alpha included). */
    public void setGlow(int target) {
        if (anim != null) anim.cancel();
        anim = ValueAnimator.ofObject(new ArgbEvaluator(), glow, target);
        anim.setDuration(450);
        anim.addUpdateListener(a -> {
            glow = (Integer) a.getAnimatedValue();
            invalidate();
        });
        anim.start();
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        s = w / 1280f;
        sky = new LinearGradient(0, 0, 0, h, new int[]{0xFF070B17, 0xFF121A33, 0xFF1B2342},
                new float[]{0f, .55f, 1f}, Shader.TileMode.CLAMP);
        shade = new LinearGradient(0, h - 300 * s, 0, h, 0x0005070D, 0xC805070D, Shader.TileMode.CLAMP);
        build(ridge1, RIDGE_1, w, h);
        build(ridge2, RIDGE_2, w, h);
        build(ridge3, RIDGE_3, w, h);
    }

    private void build(Path p, float[] pts, int w, int h) {
        p.reset();
        p.moveTo(pts[0] * s, pts[1] * s);
        for (int i = 2; i < pts.length; i += 2) p.lineTo(pts[i] * s, pts[i + 1] * s);
        p.lineTo(w, h);
        p.lineTo(0, h);
        p.close();
    }

    @Override
    protected void onDraw(Canvas c) {
        int w = getWidth(), h = getHeight();
        paint.setShader(sky);
        c.drawRect(0, 0, w, h, paint);
        paint.setShader(null);

        for (int i = 0; i < STARS.length; i += 4) {
            paint.setColor(Color.argb(Math.round(STARS[i + 3] * 255), 221, 227, 243));
            c.drawCircle(STARS[i] * s, STARS[i + 1] * s, STARS[i + 2] * s * 1.2f, paint);
        }
        // Moon with a soft halo, kept clear of the buttons at the top right.
        float mx = 1104 * s, my = 238 * s;
        paint.setShader(new RadialGradient(mx, my, 64 * s, new int[]{0x22E9EDF7, 0x00E9EDF7},
                new float[]{0.25f, 1f}, Shader.TileMode.CLAMP));
        c.drawCircle(mx, my, 64 * s, paint);
        paint.setShader(null);
        paint.setColor(Color.argb(235, 238, 241, 248));
        c.drawCircle(mx, my, 17 * s, paint);

        paint.setColor(0xFF161D36);
        c.drawPath(ridge1, paint);
        paint.setColor(0xFF11172C);
        c.drawPath(ridge2, paint);
        paint.setColor(0xFF0C1122);
        c.drawPath(ridge3, paint);

        // App-colour glow: an ellipse 52% wide and 62% tall, centred at 24% / 60%.
        float rx = .52f * w, ry = .62f * h;
        c.save();
        c.translate(.24f * w, .60f * h);
        c.scale(1f, ry / rx);
        paint.setShader(new RadialGradient(0, 0, rx, new int[]{glow, glow & 0x00FFFFFF},
                new float[]{0f, 1f}, Shader.TileMode.CLAMP));
        c.drawCircle(0, 0, rx, paint);
        c.restore();

        paint.setShader(shade);
        c.drawRect(0, h - 300 * s, w, h, paint);
        paint.setShader(null);
    }
}
