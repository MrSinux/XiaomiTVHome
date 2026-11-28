package com.sinux.tvhome;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.media.tv.TvContract;
import android.media.tv.TvInputInfo;
import android.media.tv.TvInputManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * TV Home: a home screen for Android TV / Google TV. A big clock with a greeting, glass buttons for
 * Inputs, Wi-Fi and Settings, the focused app's name in large type above a glass dock, and a
 * backdrop whose glow takes the focused app's colour. Everything else that can be launched sits
 * in a second row below the dock. No network permission, no services, nothing running when idle.
 * Layout is written in a 1280x720 design space and scaled to the screen.
 */
public class HomeActivity extends Activity {

    /** The dock, in order: package, name, category, one line, colour (for the backdrop glow). */
    private static final String[][] DOCK = {
            {"com.spotify.tv.android", "Spotify", "MUSIC", "Your playlists and podcasts on the big speakers", "#1ED760"},
            {"com.amazon.amazonvideo.livingroom", "Prime Video", "STREAMING", "Films, series and live sport", "#1A98FF"},
            {"com.wbd.stream", "HBO Max", "STREAMING", "Series, films and originals", "#7C5CFF"},
            {"com.netflix.ninja", "Netflix", "STREAMING", "Films and series on your plan", "#E50914"},
            {"com.google.android.youtube.tv", "YouTube", "VIDEO", "Subscriptions, Watch later, the lot", "#FF3030"},
            {"com.mitv.livetv", "Live TV", "ANTENNA", "Free-to-air channels", "#C0C8D8"},
    };
    private static final String LIVE_TV = "com.mitv.livetv";

    private float s;
    private PackageManager pm;
    private SceneView scene;
    private FrameLayout content;
    private TextView greeting, clock, ampm, date, heroCat, heroName, heroLine;
    private LinearLayout dockRow, moreRow;
    private final List<View> dockTiles = new ArrayList<>();
    private final List<View> moreTiles = new ArrayList<>();
    private String appsSignature = "";
    private String lastFocusPkg;
    private boolean rowTwo, resumed;
    private BroadcastReceiver tick, screen;
    private View intro, introLine;
    private TextView introMark;
    private boolean introPlaying;
    boolean sawScreenOff;

    private int px(float design) {
        return Math.round(design * s);
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        pm = getPackageManager();
        DisplayMetrics dm = getResources().getDisplayMetrics();
        s = Math.max(dm.widthPixels, dm.heightPixels) / 1280f;

        FrameLayout root = new FrameLayout(this);
        root.setClipChildren(false);
        scene = new SceneView(this);
        root.addView(scene, new FrameLayout.LayoutParams(-1, -1));

        content = new FrameLayout(this);
        content.setClipChildren(false);
        content.setClipToPadding(false);
        root.addView(content, new FrameLayout.LayoutParams(-1, -1));

        buildTopBar();
        buildHero();
        buildDock();
        buildMoreRow();

        TextView mark = text("SINUX", 12, 0xFF9AA3B5, Typeface.create("sans-serif", Typeface.BOLD), .34f);
        FrameLayout.LayoutParams mlp = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.END);
        mlp.rightMargin = px(72);
        mlp.bottomMargin = px(26);
        root.addView(mark, mlp);

        buildIntro(root);

        setContentView(root);
        loadApps(true);
        handleIntent(getIntent());

        // The intro plays on a cold start here, and again every time the TV wakes from standby
        // (waking resumes this activity instead of starting it, so onCreate alone would miss it).
        screen = new ScreenReceiver(this);
        IntentFilter sf = new IntentFilter(Intent.ACTION_SCREEN_OFF);
        sf.addAction(Intent.ACTION_SCREEN_ON);
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(screen, sf, Context.RECEIVER_NOT_EXPORTED);
        else registerReceiver(screen, sf);
        playIntro("start");
    }

    @Override
    protected void onDestroy() {
        if (screen != null) {
            try {
                unregisterReceiver(screen);
            } catch (IllegalArgumentException ignored) {
            }
            screen = null;
        }
        super.onDestroy();
    }

    // ---------------------------------------------------------------- intro

    /** The SINUX intro: the mark fades and scales in over a line that grows under it, then the
     *  whole overlay fades to the home screen. About 1.6 s; any key skips it. */
    private void buildIntro(FrameLayout root) {
        FrameLayout overlay = new FrameLayout(this);
        overlay.setBackgroundColor(0xFF070A12);
        overlay.setClickable(true);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER_HORIZONTAL);
        introMark = text("SINUX", 46, 0xFFFFFFFF, Typeface.create("sans-serif", Typeface.BOLD), .5f);
        col.addView(introMark);
        introLine = new View(this);
        introLine.setBackgroundColor(0xFF9AA3B5);
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(px(180), Math.max(1, px(2)));
        llp.topMargin = px(18);
        col.addView(introLine, llp);
        overlay.addView(col, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));
        overlay.setVisibility(View.GONE);
        root.addView(overlay, new FrameLayout.LayoutParams(-1, -1));
        intro = overlay;
    }

    private void playIntro(String why) {
        if (intro == null) return;
        android.util.Log.i("TVHome", "intro: " + why);
        intro.animate().cancel();
        introMark.animate().cancel();
        introLine.animate().cancel();
        intro.setAlpha(1f);
        intro.setVisibility(View.VISIBLE);
        introMark.setAlpha(0f);
        introMark.setScaleX(.92f);
        introMark.setScaleY(.92f);
        introLine.setScaleX(0f);
        introPlaying = true;
        DecelerateInterpolator ease = new DecelerateInterpolator();
        introMark.animate().alpha(1f).scaleX(1f).scaleY(1f).setStartDelay(80).setDuration(520)
                .setInterpolator(ease).start();
        introLine.animate().scaleX(1f).setStartDelay(320).setDuration(460).setInterpolator(ease).start();
        intro.animate().alpha(0f).setStartDelay(1250).setDuration(380).withEndAction(this::endIntro).start();
    }

    private void skipIntro() {
        intro.animate().cancel();
        introMark.animate().cancel();
        introLine.animate().cancel();
        intro.animate().alpha(0f).setStartDelay(0).setDuration(140).withEndAction(this::endIntro).start();
    }

    private void endIntro() {
        intro.setVisibility(View.GONE);
        introPlaying = false;
    }

    /** Screen on after a screen off: replay the intro if the home screen is what comes back. */
    void onScreenOn() {
        if (resumed && sawScreenOff) {
            sawScreenOff = false;
            playIntro("wake");
        }
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent e) {
        // While the intro plays, any key skips it and goes no further.
        if (introPlaying) {
            if (e.getAction() == KeyEvent.ACTION_DOWN) skipIntro();
            return true;
        }
        return super.dispatchKeyEvent(e);
    }

    // ---------------------------------------------------------------- layout

    private void buildTopBar() {
        LinearLayout left = new LinearLayout(this);
        left.setOrientation(LinearLayout.VERTICAL);
        greeting = text("", 13, 0xFFC9CFDB, Typeface.create("sans-serif-medium", Typeface.NORMAL), .24f);
        left.addView(greeting);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        clock = text("", 64, 0xFFFFFFFF, Typeface.create("sans-serif-light", Typeface.NORMAL), -.02f);
        clock.setIncludeFontPadding(false);
        row.addView(clock);
        ampm = text("", 18, 0xFFDDE2EA, Typeface.create("sans-serif-medium", Typeface.NORMAL), 0f);
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(-2, -2);
        alp.leftMargin = px(6);
        alp.topMargin = px(16);
        row.addView(ampm, alp);
        View div = new View(this);
        div.setBackgroundColor(0x47FFFFFF);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(Math.max(1, px(1)), px(36));
        dlp.leftMargin = px(18);
        dlp.rightMargin = px(18);
        row.addView(div, dlp);
        date = text("", 15, 0xFFC9CFDB, Typeface.create("sans-serif-medium", Typeface.NORMAL), .2f);
        row.addView(date);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-2, -2);
        rlp.topMargin = px(6);
        left.addView(row, rlp);

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.START);
        lp.leftMargin = px(72);
        lp.topMargin = px(44);
        content.addView(left, lp);

        LinearLayout pills = new LinearLayout(this);
        pills.setOrientation(LinearLayout.HORIZONTAL);
        pills.addView(pill("Inputs", this::showInputs));
        pills.addView(pill("Wi-Fi", () -> open(new Intent(Settings.ACTION_WIFI_SETTINGS))), pillLp());
        pills.addView(pill("Settings", () -> open(new Intent(Settings.ACTION_SETTINGS))), pillLp());
        FrameLayout.LayoutParams plp = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.END);
        plp.rightMargin = px(72);
        plp.topMargin = px(62);
        content.addView(pills, plp);
    }

    private LinearLayout.LayoutParams pillLp() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.leftMargin = px(12);
        return lp;
    }

    private TextView pill(String label, final Runnable action) {
        TextView t = text(label, 16, 0xFFFFFFFF, Typeface.create("sans-serif-medium", Typeface.NORMAL), 0f);
        t.setTextColor(new ColorStateList(new int[][]{{android.R.attr.state_focused}, {}},
                new int[]{0xFF0B0E16, 0xFFFFFFFF}));
        t.setGravity(Gravity.CENTER);
        t.setPadding(px(22), 0, px(22), 0);
        t.setHeight(px(48));
        StateListDrawable bg = new StateListDrawable();
        bg.addState(new int[]{android.R.attr.state_focused}, round(0xFFFFFFFF, 0, 24));
        bg.addState(new int[]{}, round(0x17FFFFFF, 0x38FFFFFF, 24));
        t.setBackground(bg);
        t.setFocusable(true);
        t.setClickable(true);
        t.setOnClickListener(v -> action.run());
        t.setOnFocusChangeListener((v, has) -> {
            if (has) slide(false);
        });
        return t;
    }

    private void buildHero() {
        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        heroCat = text("", 13, 0xFFDDE2EA, Typeface.create("sans-serif-medium", Typeface.NORMAL), .24f);
        heroName = text("", 84, 0xFFFFFFFF, Typeface.create("sans-serif-medium", Typeface.NORMAL), -.03f);
        heroName.setIncludeFontPadding(false);
        heroName.setSingleLine(true);
        heroLine = text("", 19, 0xFFDDE2EA, Typeface.create("sans-serif", Typeface.NORMAL), 0f);
        hero.addView(heroCat);
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(-2, -2);
        nlp.topMargin = px(8);
        hero.addView(heroName, nlp);
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(-2, -2);
        llp.topMargin = px(10);
        hero.addView(heroLine, llp);
        // Anchored by its bottom edge, about 26px above the dock.
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.START);
        lp.leftMargin = px(80);
        lp.bottomMargin = px(242);
        content.addView(hero, lp);
    }

    private void buildDock() {
        dockRow = new LinearLayout(this);
        dockRow.setOrientation(LinearLayout.HORIZONTAL);
        dockRow.setGravity(Gravity.CENTER_VERTICAL);
        dockRow.setPadding(px(18), px(16), px(18), px(16));
        dockRow.setBackground(round(0x12FFFFFF, 0x29FFFFFF, 30));
        dockRow.setClipChildren(false);
        dockRow.setClipToPadding(false);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.START);
        lp.leftMargin = px(72);
        lp.topMargin = px(504);
        content.addView(dockRow, lp);
    }

    private void buildMoreRow() {
        HorizontalScrollView scroll = new HorizontalScrollView(this);
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.setClipChildren(false);
        scroll.setClipToPadding(false);
        scroll.setPadding(px(90), px(16), px(72), px(24));
        moreRow = new LinearLayout(this);
        moreRow.setOrientation(LinearLayout.HORIZONTAL);
        moreRow.setClipChildren(false);
        moreRow.setClipToPadding(false);
        scroll.addView(moreRow);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-1, -2, Gravity.TOP | Gravity.START);
        lp.topMargin = px(644);
        content.addView(scroll, lp);
    }

    // ---------------------------------------------------------------- apps

    private Intent launchIntent(String pkg) {
        Intent i = pm.getLeanbackLaunchIntentForPackage(pkg);
        if (i == null) i = pm.getLaunchIntentForPackage(pkg);
        return i;
    }

    /** Rebuild the dock and the second row, only when the installed apps changed (or when forced). */
    private void loadApps(boolean force) {
        Set<String> dockPkgs = new HashSet<>();
        for (String[] d : DOCK) dockPkgs.add(d[0]);
        Intent q = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER);
        List<ResolveInfo> found = pm.queryIntentActivities(q, 0);
        TreeMap<String, String> others = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        Set<String> seen = new HashSet<>();
        StringBuilder sig = new StringBuilder();
        for (ResolveInfo ri : found) {
            String p = ri.activityInfo.packageName;
            if (p.equals(getPackageName()) || !seen.add(p)) continue;
            sig.append(p).append(';');
            if (dockPkgs.contains(p)) continue;
            others.put(ri.loadLabel(pm) + "\u0000" + p, p);
        }
        for (String[] d : DOCK) sig.append(d[0]).append(launchIntent(d[0]) != null ? '+' : '-');
        String signature = sig.toString();
        if (!force && signature.equals(appsSignature)) return;
        appsSignature = signature;

        dockRow.removeAllViews();
        dockTiles.clear();
        for (String[] d : DOCK) {
            if (launchIntent(d[0]) == null) continue;
            View t = tile(d[0], d[1], d[2], d[3], Color.parseColor(d[4]), false);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(px(158), px(92));
            if (!dockTiles.isEmpty()) lp.leftMargin = px(18);
            dockRow.addView(t, lp);
            dockTiles.add(t);
        }
        moreRow.removeAllViews();
        moreTiles.clear();
        for (Map.Entry<String, String> e : others.entrySet()) {
            String key = e.getKey();
            String label = key.substring(0, key.indexOf('\u0000'));
            View t = tile(e.getValue(), label, "APP", "", 0xFF8C9BB0, true);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(px(158), px(92));
            if (!moreTiles.isEmpty()) lp.leftMargin = px(18);
            moreRow.addView(t, lp);
            moreTiles.add(t);
        }

        View target = null;
        if (lastFocusPkg != null) {
            for (View v : dockTiles) if (lastFocusPkg.equals(v.getTag())) target = v;
            for (View v : moreTiles) if (lastFocusPkg.equals(v.getTag())) target = v;
        }
        if (target == null && !dockTiles.isEmpty()) target = dockTiles.get(0);
        if (target != null) {
            final View t = target;
            t.post(t::requestFocus);
        }
    }

    private Drawable banner(String pkg) {
        Drawable d = null;
        Intent li = pm.getLeanbackLaunchIntentForPackage(pkg);
        try {
            if (li != null) d = pm.getActivityBanner(li);
        } catch (PackageManager.NameNotFoundException ignored) {
        }
        if (d == null) {
            try {
                d = pm.getApplicationBanner(pkg);
            } catch (PackageManager.NameNotFoundException ignored) {
            }
        }
        return d;
    }

    private View tile(final String pkg, final String name, final String cat, final String line, int color,
                      final boolean inMoreRow) {
        FrameLayout f = new FrameLayout(this);
        f.setTag(pkg);
        f.setFocusable(true);
        f.setClickable(true);
        f.setBackground(round(0x26FFFFFF, 0, 16));
        f.setClipToOutline(true);
        Drawable banner = banner(pkg);
        if (banner != null) {
            ImageView iv = new ImageView(this);
            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            iv.setImageDrawable(banner);
            f.addView(iv, new FrameLayout.LayoutParams(-1, -1));
        } else {
            LinearLayout col = new LinearLayout(this);
            col.setOrientation(LinearLayout.VERTICAL);
            col.setGravity(Gravity.CENTER);
            ImageView iv = new ImageView(this);
            try {
                iv.setImageDrawable(pm.getApplicationIcon(pkg));
            } catch (PackageManager.NameNotFoundException ignored) {
            }
            col.addView(iv, new LinearLayout.LayoutParams(px(40), px(40)));
            TextView tv = text(name, 14, 0xFFFFFFFF, Typeface.create("sans-serif-medium", Typeface.NORMAL), 0f);
            tv.setSingleLine(true);
            tv.setEllipsize(TextUtils.TruncateAt.END);
            tv.setGravity(Gravity.CENTER);
            tv.setPadding(px(8), 0, px(8), 0);
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(-1, -2);
            tlp.topMargin = px(6);
            col.addView(tv, tlp);
            f.addView(col, new FrameLayout.LayoutParams(-1, -1));
        }
        final int glow = (color & 0x00FFFFFF) | ((LIVE_TV.equals(pkg) || inMoreRow ? 0x48 : 0x7A) << 24);
        f.setOnFocusChangeListener((v, has) -> {
            v.animate().scaleX(has ? 1.1f : 1f).scaleY(has ? 1.1f : 1f).setDuration(160).start();
            v.setElevation(has ? px(18) : 0);
            v.setForeground(has ? ring() : null);
            if (has) {
                lastFocusPkg = pkg;
                heroCat.setText(cat);
                heroName.setText(name);
                heroLine.setText(line);
                scene.setGlow(glow);
                slide(inMoreRow);
            }
        });
        f.setOnClickListener(v -> launch(pkg));
        return f;
    }

    /** Second row in view: the whole page slides up, the backdrop stays. */
    private void slide(boolean down) {
        if (down == rowTwo) return;
        rowTwo = down;
        content.animate().translationY(down ? -px(200) : 0).setDuration(260).start();
    }

    private void launch(String pkg) {
        Intent i = launchIntent(pkg);
        if (i == null) {
            toast("Can't open that app");
            return;
        }
        open(i);
    }

    private void open(Intent i) {
        try {
            startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (ActivityNotFoundException | SecurityException e) {
            toast("Not available on this TV");
        }
    }

    // ---------------------------------------------------------------- inputs

    private void showInputs() {
        final List<String> ids = new ArrayList<>();
        final List<String> names = new ArrayList<>();
        if (launchIntent(LIVE_TV) != null) {
            names.add("Live TV (antenna)");
            ids.add(null);
        }
        TvInputManager tim = (TvInputManager) getSystemService(Context.TV_INPUT_SERVICE);
        if (tim != null) {
            try {
                for (TvInputInfo info : tim.getTvInputList()) {
                    if (info.getType() != TvInputInfo.TYPE_HDMI || info.getParentId() != null) continue;
                    if (info.isHidden(this)) continue;
                    CharSequence l = info.loadCustomLabel(this);
                    if (l == null || l.length() == 0) l = info.loadLabel(this);
                    names.add(String.valueOf(l));
                    ids.add(info.getId());
                }
            } catch (RuntimeException ignored) {
            }
        }
        if (names.isEmpty()) {
            toast("No inputs found");
            return;
        }
        new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle("Inputs")
                .setItems(names.toArray(new String[0]), (d, which) -> {
                    String id = ids.get(which);
                    if (id == null) launch(LIVE_TV);
                    else tune(id);
                })
                .show();
    }

    private void tune(String inputId) {
        Uri uri = TvContract.buildChannelUriForPassthroughInput(inputId);
        Intent v = new Intent(Intent.ACTION_VIEW).setDataAndType(uri, "vnd.android.cursor.item/channel")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            startActivity(new Intent(v).setPackage(LIVE_TV));
            return;
        } catch (ActivityNotFoundException | SecurityException ignored) {
        }
        open(v);
    }

    // ---------------------------------------------------------------- clock and lifecycle

    private void updateClock() {
        Calendar c = Calendar.getInstance();
        int h = c.get(Calendar.HOUR_OF_DAY);
        greeting.setText(h < 5 ? "GOOD NIGHT" : h < 12 ? "GOOD MORNING" : h < 17 ? "GOOD AFTERNOON"
                : h < 22 ? "GOOD EVENING" : "GOOD NIGHT");
        Date now = c.getTime();
        clock.setText(new SimpleDateFormat("h:mm", Locale.ENGLISH).format(now));
        ampm.setText(c.get(Calendar.AM_PM) == Calendar.AM ? "AM" : "PM");
        date.setText(new SimpleDateFormat("EEEE d MMMM", Locale.ENGLISH).format(now).toUpperCase(Locale.ENGLISH));
    }

    @Override
    protected void onResume() {
        super.onResume();
        resumed = true;
        updateClock();
        tick = new TickReceiver(this);
        IntentFilter f = new IntentFilter(Intent.ACTION_TIME_TICK);
        f.addAction(Intent.ACTION_TIME_CHANGED);
        f.addAction(Intent.ACTION_TIMEZONE_CHANGED);
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(tick, f, Context.RECEIVER_NOT_EXPORTED);
        else registerReceiver(tick, f);
        loadApps(false);
        // Back in front after the screen went off: the TV woke up on the home screen.
        if (sawScreenOff) {
            PowerManager power = (PowerManager) getSystemService(Context.POWER_SERVICE);
            if (power == null || power.isInteractive()) {
                sawScreenOff = false;
                playIntro("wake");
            }
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        resumed = false;
        if (tick != null) {
            try {
                unregisterReceiver(tick);
            } catch (IllegalArgumentException ignored) {
            }
            tick = null;
        }
    }

    @Override
    protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        setIntent(i);
        handleIntent(i);
    }

    private void handleIntent(Intent i) {
        if (i == null) return;
        if (Intent.ACTION_ALL_APPS.equals(i.getAction())) {
            focusMoreRow();
            return;
        }
        // Home pressed while already home: back to the first app in the dock.
        if (resumed && i.hasCategory(Intent.CATEGORY_HOME) && !dockTiles.isEmpty()) {
            dockTiles.get(0).requestFocus();
        }
    }

    private void focusMoreRow() {
        if (!moreTiles.isEmpty()) moreTiles.get(0).requestFocus();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_ALL_APPS) {
            focusMoreRow();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    public void onBackPressed() {
        // Home has nowhere to go back to. From the second row, Back returns to the dock.
        if (rowTwo && !dockTiles.isEmpty()) dockTiles.get(0).requestFocus();
    }

    /** Screen off and on, to replay the intro when the TV wakes from standby. */
    static final class ScreenReceiver extends BroadcastReceiver {
        private final HomeActivity home;

        ScreenReceiver(HomeActivity home) {
            this.home = home;
        }

        @Override
        public void onReceive(Context c, Intent i) {
            if (Intent.ACTION_SCREEN_OFF.equals(i.getAction())) home.sawScreenOff = true;
            else if (Intent.ACTION_SCREEN_ON.equals(i.getAction())) home.onScreenOn();
        }
    }

    /** Minute ticks and clock changes keep the clock and greeting current. */
    static final class TickReceiver extends BroadcastReceiver {
        private final HomeActivity home;

        TickReceiver(HomeActivity home) {
            this.home = home;
        }

        @Override
        public void onReceive(Context c, Intent i) {
            home.updateClock();
        }
    }

    // ---------------------------------------------------------------- helpers

    private TextView text(String t, float size, int color, Typeface tf, float spacing) {
        TextView v = new TextView(this);
        v.setText(t);
        v.setTextSize(TypedValue.COMPLEX_UNIT_PX, px(size));
        v.setTextColor(color);
        v.setTypeface(tf);
        v.setLetterSpacing(spacing);
        return v;
    }

    private GradientDrawable round(int fill, int stroke, float radius) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(px(radius));
        if (stroke != 0) g.setStroke(Math.max(1, px(1)), stroke);
        return g;
    }

    private GradientDrawable ring() {
        GradientDrawable g = new GradientDrawable();
        g.setColor(0x00000000);
        g.setCornerRadius(px(16));
        g.setStroke(Math.max(2, px(3)), 0xFFFFFFFF);
        return g;
    }

    private void toast(String m) {
        Toast.makeText(this, m, Toast.LENGTH_SHORT).show();
    }
}
