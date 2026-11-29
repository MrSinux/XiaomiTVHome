package com.sinux.tvhome;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Canvas;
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
import android.os.SystemClock;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.sinux.tvhome.looks.Home;
import com.sinux.tvhome.looks.Kit;
import com.sinux.tvhome.looks.Look;
import com.sinux.tvhome.looks.Looks;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * TV Home: a home screen for Android TV / Google TV with twenty looks to switch between on the
 * remote. The look draws the whole screen (clock, the dock apps, the focused app) on one canvas;
 * this activity feeds it the apps, the time and what's playing, moves the focus through it, and
 * keeps three panels that are the same in every look: All apps (down from the bottom row), the
 * quick panel with Look, Inputs, Wi-Fi and Settings (up from the top row) and the look picker
 * (Menu, or hold OK). No network permission; nothing runs while another app is in front.
 */
public class HomeActivity extends Activity {

    /** The dock, in order: package, name, category, one line, colour. */
    private static final String[][] DOCK = {
            {"com.spotify.tv.android", "Spotify", "MUSIC", "Your playlists and podcasts on the big speakers", "#1ED760"},
            {"com.amazon.amazonvideo.livingroom", "Prime Video", "FILMS", "Films, series and live sport", "#1A98FF"},
            {"com.wbd.stream", "HBO Max", "SERIES", "Series, films and originals", "#7C5CFF"},
            {"com.netflix.ninja", "Netflix", "SERIES", "Films and series on your plan", "#E50914"},
            {"com.google.android.youtube.tv", "YouTube", "VIDEO", "Subscriptions, Watch later, the lot", "#FF3030"},
            {"com.mitv.livetv", "Live TV", "ANTENNA", "Free-to-air channels", "#C0C8D8"},
    };
    private static final String LIVE_TV = "com.mitv.livetv";
    private static final int LONG_PRESS_MS = 600;

    private float s;
    private PackageManager pm;
    private SharedPreferences prefs;
    private Home h;
    private LookView view;
    private NowPlaying now;
    private int lookNum, pickerFrom;
    private String appsSignature = "", lastFocusPkg;
    private boolean resumed, pausedAsleep, sheetOpen, panelOpen, pickerOpen, okLong;
    private long okDownAt;
    private BroadcastReceiver tick, screen;
    private Intro intro, overlay;

    private FrameLayout sheet, picker;
    private LinearLayout sheetRow, panel;
    private TextView lookPill, pickerTitle, pickerTags;
    private final List<View> sheetTiles = new ArrayList<>();

    private int px(float design) {
        return Math.round(design * s);
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        pm = getPackageManager();
        prefs = getSharedPreferences("tvhome", MODE_PRIVATE);
        DisplayMetrics dm = getResources().getDisplayMetrics();
        s = Math.max(dm.widthPixels, dm.heightPixels) / 1280f;
        Kit.S = s;
        h = new Home(this);

        FrameLayout root = new FrameLayout(this);
        view = new LookView(this, h, this::lookFellBack);
        root.addView(view, new FrameLayout.LayoutParams(-1, -1));
        buildSheet(root);
        buildPanel(root);
        buildPicker(root);
        intro = new Intro(this, s, v -> v.setVisibility(View.GONE));
        root.addView(intro, new FrameLayout.LayoutParams(-1, -1));
        setContentView(root);

        loadApps(true);
        lookNum = clampLook(prefs.getInt("look", Looks.DEFAULT));
        showLook(lookNum);
        now = new NowPlaying(this, h.now, view::invalidate);
        handleIntent(getIntent());

        // The intro plays on a cold start here, and again every time the TV wakes from standby
        // (waking resumes this activity instead of starting it, so onCreate alone would miss it).
        screen = new ScreenReceiver(this);
        IntentFilter sf = new IntentFilter(Intent.ACTION_SCREEN_OFF);
        sf.addAction(Intent.ACTION_SCREEN_ON);
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(screen, sf, Context.RECEIVER_NOT_EXPORTED);
        else registerReceiver(screen, sf);
        PowerManager power = (PowerManager) getSystemService(Context.POWER_SERVICE);
        intro.arm(power == null || power.isInteractive() ? Intro.HOLD_START : Intro.HOLD_WAKE, "start");
        Log.i(Intro.TAG, "intro: over other apps on wake: "
                + (Build.VERSION.SDK_INT < 23 || Settings.canDrawOverlays(this) ? "allowed" : "not allowed"));
    }

    @Override
    protected void onDestroy() {
        if (overlay != null) {
            overlay.remove();
            overlay = null;
        }
        intro.remove();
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

    /** Screen off: arm the intro so the first picture after waking is black. With the "display over
     *  other apps" permission it plays over whatever app the TV wakes into; without it, inside the
     *  home screen, when the home screen is what the TV went to standby on. */
    void onScreenOff() {
        if (overlay == null) overlay = Intro.overApps(this, s, this::overlayDone);
        if (overlay != null) {
            intro.remove();
            overlay.arm(Intro.HOLD_WAKE, "wake, over any app");
        } else if (resumed || pausedAsleep) {
            intro.arm(Intro.HOLD_WAKE, "wake, home screen");
        }
    }

    void onScreenOn() {
        if (overlay != null) overlay.wake();
        intro.wake();
    }

    private void overlayDone(Intro v) {
        v.remove();
        if (overlay == v) overlay = null;
    }

    // ---------------------------------------------------------------- looks

    private int clampLook(int n) {
        return n < 1 || n > Looks.count() ? Math.min(Looks.DEFAULT, Looks.count()) : n;
    }

    private void showLook(int n) {
        Look l = Looks.make(clampLook(n));
        view.show(l);
        clampFocus();
        if (lookPill != null) lookPill.setText("Look  ·  " + two(l.num) + " " + l.name);
    }

    /** A look failed and the view put the safe look on: keep the focus and the Look pill in step. */
    private void lookFellBack() {
        clampFocus();
        Look l = view.look();
        if (lookPill != null) lookPill.setText("Look  ·  " + two(l.num) + " " + l.name);
    }

    private static String two(int n) {
        return (n < 10 ? "0" : "") + n;
    }

    /** Keep the focus on a real cell after a look or the apps change. */
    private void clampFocus() {
        int[][] cells = view.look().cells(h);
        if (cells.length == 0) return;
        int want = lastFocusPkg == null ? 0 : Math.max(0, h.indexOf(lastFocusPkg));
        int br = 0, bc = 0;
        boolean found = false;
        for (int r = 0; r < cells.length && !found; r++) {
            for (int c = 0; c < cells[r].length; c++) {
                if (cells[r][c] == want) {
                    br = r;
                    bc = c;
                    found = true;
                    break;
                }
            }
        }
        // Nothing to come back to: start on Play if the look has one (Now Playing), else the first cell.
        if (!found) {
            br = 0;
            bc = 0;
            for (int r = 0; r < cells.length && !found; r++) {
                for (int c = 0; c < cells[r].length; c++) {
                    if (cells[r][c] == Home.PLAY) {
                        br = r;
                        bc = c;
                        found = true;
                        break;
                    }
                }
            }
        }
        h.row = h.prevRow = br;
        h.col = h.prevCol = Math.min(bc, Math.max(0, cells[br].length - 1));
        int target = cells[br].length == 0 ? 0 : cells[br][h.col];
        h.focus = h.prevFocus = target >= 0 ? target : Math.max(0, h.indexOf(NowPlaying.SPOTIFY));
    }

    private void move(int drow, int dcol) {
        Look l = view.look();
        int[][] cells = l.cells(h);
        if (cells.length == 0 || h.apps.isEmpty()) {
            if (drow > 0) openSheet();
            else if (drow < 0) openPanel();
            return;
        }
        int r = Math.min(h.row, cells.length - 1), c = Math.min(h.col, Math.max(0, cells[r].length - 1));
        int nr = r, nc = c;
        if (dcol != 0) {
            int len = cells[r].length;
            nc = c + dcol;
            if (nc < 0 || nc >= len) {
                if (!l.wraps() || len < 2) return;
                nc = (nc + len) % len;
            }
        } else {
            nr = r + drow;
            if (nr < 0) {
                openPanel();
                return;
            }
            if (nr >= cells.length) {
                openSheet();
                return;
            }
            int from = Math.max(1, cells[r].length - 1), to = Math.max(0, cells[nr].length - 1);
            nc = cells[r].length <= 1 ? Math.min(c, to) : Math.round(c * to / (float) from);
            if (cells[nr].length == cells[r].length) nc = Math.min(c, to);
        }
        h.prevRow = r;
        h.prevCol = c;
        h.prevFocus = h.focus;
        h.row = nr;
        h.col = nc;
        h.dir = dcol != 0 ? dcol : drow;
        int target = cells[nr][nc];
        if (target >= 0) h.focus = target;
        else if (target == Home.SPOTIFY && h.indexOf(NowPlaying.SPOTIFY) >= 0) h.focus = h.indexOf(NowPlaying.SPOTIFY);
        if (target >= 0) lastFocusPkg = h.apps.get(target).pkg;
        view.moved();
    }

    /** OK on the look: open the focused app, or play, pause and skip on Now Playing. */
    private void activate() {
        int[][] cells = view.look().cells(h);
        if (cells.length == 0 || h.row >= cells.length || h.col >= cells[h.row].length) return;
        int target = cells[h.row][h.col];
        if (target >= 0) {
            launch(h.apps.get(target).pkg);
        } else if (target == Home.SPOTIFY) {
            launch(h.now.active && h.now.pkg != null ? h.now.pkg : NowPlaying.SPOTIFY);
        } else if (!now.control(target)) {
            launch(NowPlaying.SPOTIFY);
        } else {
            // Asked to play: if the player doesn't start within two seconds (a stopped Spotify
            // can ignore it), open the app instead so OK always does something.
            if (target == Home.PLAY && !h.now.playing) {
                String pkg = h.now.pkg != null ? h.now.pkg : NowPlaying.SPOTIFY;
                view.postDelayed(() -> {
                    if (!h.now.playing && hasWindowFocus()) launch(pkg);
                }, 2000);
            }
            view.invalidate();
        }
    }

    private void home() {
        closeSheet();
        closePanel();
        lastFocusPkg = null;
        clampFocus();
        view.moved();
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent e) {
        if (intro.key(e)) return true;
        int k = e.getKeyCode();
        boolean down = e.getAction() == KeyEvent.ACTION_DOWN;
        boolean ok = k == KeyEvent.KEYCODE_DPAD_CENTER || k == KeyEvent.KEYCODE_ENTER
                || k == KeyEvent.KEYCODE_NUMPAD_ENTER || k == KeyEvent.KEYCODE_BUTTON_A;

        if (pickerOpen) {
            // Ignore key-ups and a still-held OK (the long press that opened the picker).
            if (!down || (ok && e.getRepeatCount() > 0)) return true;
            if (k == KeyEvent.KEYCODE_DPAD_LEFT || k == KeyEvent.KEYCODE_DPAD_UP) pick(-1);
            else if (k == KeyEvent.KEYCODE_DPAD_RIGHT || k == KeyEvent.KEYCODE_DPAD_DOWN) pick(1);
            else if (ok) closePicker(true);
            else if (k == KeyEvent.KEYCODE_BACK || k == KeyEvent.KEYCODE_MENU) closePicker(false);
            else return super.dispatchKeyEvent(e);
            return true;
        }
        if (k == KeyEvent.KEYCODE_MENU) {
            if (down && e.getRepeatCount() == 0) openPicker();
            return true;
        }
        if (panelOpen) {
            if (down && (k == KeyEvent.KEYCODE_DPAD_DOWN || k == KeyEvent.KEYCODE_BACK)) {
                closePanel();
                return true;
            }
            if (k == KeyEvent.KEYCODE_DPAD_UP) return true;
            return super.dispatchKeyEvent(e);
        }
        if (sheetOpen) {
            if (down && (k == KeyEvent.KEYCODE_DPAD_UP || k == KeyEvent.KEYCODE_BACK)) {
                closeSheet();
                return true;
            }
            if (k == KeyEvent.KEYCODE_DPAD_DOWN) return true;
            return super.dispatchKeyEvent(e);
        }

        // Keys on the look itself.
        switch (k) {
            case KeyEvent.KEYCODE_DPAD_LEFT:
                if (down) move(0, -1);
                return true;
            case KeyEvent.KEYCODE_DPAD_RIGHT:
                if (down) move(0, 1);
                return true;
            case KeyEvent.KEYCODE_DPAD_UP:
                if (down) move(-1, 0);
                return true;
            case KeyEvent.KEYCODE_DPAD_DOWN:
                if (down) move(1, 0);
                return true;
            case KeyEvent.KEYCODE_BACK:
                if (down && e.getRepeatCount() == 0) home();
                return true;
            case KeyEvent.KEYCODE_ALL_APPS:
                if (down) openSheet();
                return true;
            default:
                break;
        }
        if (ok) {
            // OK opens on release, so holding it can open the look picker instead.
            if (down) {
                if (e.getRepeatCount() == 0) {
                    okDownAt = SystemClock.uptimeMillis();
                    okLong = false;
                } else if (!okLong && SystemClock.uptimeMillis() - okDownAt >= LONG_PRESS_MS) {
                    okLong = true;
                    openPicker();
                }
            } else if (!okLong && okDownAt != 0) {
                okDownAt = 0;
                activate();
            } else {
                okDownAt = 0;
            }
            return true;
        }
        return super.dispatchKeyEvent(e);
    }

    // ---------------------------------------------------------------- the look picker

    private void buildPicker(FrameLayout root) {
        picker = new FrameLayout(this);
        picker.setBackground(round(0xE6070A12, 0x33FFFFFF, 26));
        picker.setPadding(px(34), px(20), px(34), px(22));
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER_HORIZONTAL);
        pickerTags = text("", 13, 0xFF9AA3B5, Typeface.create("sans-serif-medium", Typeface.NORMAL), .24f);
        col.addView(pickerTags);
        LinearLayout titleRow = new LinearLayout(this);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);
        titleRow.addView(text("‹", 40, 0xFFFFFFFF, Typeface.create("sans-serif-light", Typeface.NORMAL), 0f));
        pickerTitle = text("", 34, 0xFFFFFFFF, Typeface.create("sans-serif-medium", Typeface.NORMAL), -.01f);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(-2, -2);
        tlp.leftMargin = px(26);
        tlp.rightMargin = px(26);
        titleRow.addView(pickerTitle, tlp);
        titleRow.addView(text("›", 40, 0xFFFFFFFF, Typeface.create("sans-serif-light", Typeface.NORMAL), 0f));
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-2, -2);
        rlp.topMargin = px(2);
        col.addView(titleRow, rlp);
        TextView hint = text("Left and Right to try each look  ·  OK keeps it  ·  Back keeps the old one", 14, 0xFFB6BDCB,
                Typeface.create("sans-serif", Typeface.NORMAL), 0f);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(-2, -2);
        hlp.topMargin = px(6);
        col.addView(hint, hlp);
        picker.addView(col, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        lp.bottomMargin = px(36);
        picker.setVisibility(View.GONE);
        root.addView(picker, lp);
    }

    private void updatePicker() {
        Look l = view.look();
        pickerTags.setText("LOOK " + l.num + " OF " + Looks.count() + "  ·  " + l.tags);
        pickerTitle.setText(two(l.num) + "  " + l.name);
    }

    private void openPicker() {
        closeSheet();
        closePanel();
        pickerOpen = true;
        pickerFrom = lookNum;
        updatePicker();
        picker.setAlpha(0f);
        picker.setVisibility(View.VISIBLE);
        picker.animate().alpha(1f).setDuration(160).start();
    }

    private void pick(int d) {
        int n = view.look().num + d;
        int count = Looks.count();
        if (n < 1) n = count;
        if (n > count) n = 1;
        showLook(n);
        updatePicker();
    }

    private void closePicker(boolean keep) {
        pickerOpen = false;
        picker.setVisibility(View.GONE);
        if (keep) {
            lookNum = view.look().num;
            prefs.edit().putInt("look", lookNum).apply();
            Log.i(Intro.TAG, "look: " + lookNum + " " + view.look().name);
        } else if (view.look().num != pickerFrom) {
            showLook(pickerFrom);
        }
    }

    // ---------------------------------------------------------------- quick panel (up from the top)

    private void buildPanel(FrameLayout root) {
        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.HORIZONTAL);
        panel.setGravity(Gravity.CENTER);
        panel.setPadding(px(48), px(30), px(48), px(70));
        panel.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xF2070A12, 0xB3070A12, 0x00070A12}));
        lookPill = pill("Look", this::openPicker);
        panel.addView(lookPill);
        panel.addView(pill("All apps", () -> {
            closePanel();
            openSheet();
        }), pillLp());
        panel.addView(pill("Inputs", this::showInputs), pillLp());
        panel.addView(pill("Wi-Fi", () -> open(new Intent(Settings.ACTION_WIFI_SETTINGS))), pillLp());
        panel.addView(pill("Settings", () -> open(new Intent(Settings.ACTION_SETTINGS))), pillLp());
        panel.setVisibility(View.GONE);
        root.addView(panel, new FrameLayout.LayoutParams(-1, -2, Gravity.TOP));
    }

    private void openPanel() {
        if (panelOpen) return;
        closeSheet();
        panelOpen = true;
        panel.setVisibility(View.VISIBLE);
        panel.setTranslationY(-px(40));
        panel.setAlpha(0f);
        panel.animate().translationY(0).alpha(1f).setDuration(200).start();
        lookPill.requestFocus();
    }

    private void closePanel() {
        if (!panelOpen) return;
        panelOpen = false;
        View f = getCurrentFocus();
        if (f != null) f.clearFocus();
        panel.setVisibility(View.GONE);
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
        bg.addState(new int[]{}, round(0x24FFFFFF, 0x40FFFFFF, 24));
        t.setBackground(bg);
        t.setFocusable(true);
        t.setClickable(true);
        t.setOnClickListener(v -> action.run());
        return t;
    }

    // ---------------------------------------------------------------- All apps (down from the bottom)

    private void buildSheet(FrameLayout root) {
        sheet = new FrameLayout(this);
        sheet.setBackground(new GradientDrawable(GradientDrawable.Orientation.BOTTOM_TOP,
                new int[]{0xF7070A12, 0xE0070A12, 0x00070A12}));
        sheet.setClipChildren(false);
        TextView title = text("ALL APPS", 13, 0xFFC9CFDB, Typeface.create("sans-serif-medium", Typeface.NORMAL), .26f);
        FrameLayout.LayoutParams tlp = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.START);
        tlp.leftMargin = px(90);
        tlp.topMargin = px(92);
        sheet.addView(title, tlp);
        HorizontalScrollView scroll = new HorizontalScrollView(this);
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.setClipChildren(false);
        scroll.setClipToPadding(false);
        scroll.setPadding(px(90), px(16), px(72), px(24));
        sheetRow = new LinearLayout(this);
        sheetRow.setOrientation(LinearLayout.HORIZONTAL);
        sheetRow.setClipChildren(false);
        sheetRow.setClipToPadding(false);
        scroll.addView(sheetRow);
        FrameLayout.LayoutParams slp = new FrameLayout.LayoutParams(-1, -2, Gravity.TOP);
        slp.topMargin = px(116);
        sheet.addView(scroll, slp);
        sheet.setVisibility(View.GONE);
        root.addView(sheet, new FrameLayout.LayoutParams(-1, px(300), Gravity.BOTTOM));
    }

    private void openSheet() {
        if (sheetOpen) return;
        closePanel();
        sheetOpen = true;
        sheet.setVisibility(View.VISIBLE);
        sheet.setTranslationY(px(120));
        sheet.setAlpha(0f);
        sheet.animate().translationY(0).alpha(1f).setDuration(220).start();
        if (!sheetTiles.isEmpty()) sheetTiles.get(0).requestFocus();
    }

    private void closeSheet() {
        if (!sheetOpen) return;
        sheetOpen = false;
        View f = getCurrentFocus();
        if (f != null) f.clearFocus();
        sheet.setVisibility(View.GONE);
    }

    // ---------------------------------------------------------------- apps

    private Intent launchIntent(String pkg) {
        Intent i = pm.getLeanbackLaunchIntentForPackage(pkg);
        if (i == null) i = pm.getLaunchIntentForPackage(pkg);
        return i;
    }

    /** Rebuild the dock apps and All apps, only when the installed apps changed (or when forced). */
    private void loadApps(boolean force) {
        Set<String> dockPkgs = new HashSet<>();
        for (String[] d : DOCK) dockPkgs.add(d[0]);
        Intent q = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER);
        List<ResolveInfo> found = pm.queryIntentActivities(q, 0);
        Set<String> seen = new HashSet<>();
        StringBuilder sig = new StringBuilder();
        List<ResolveInfo> otherInfos = new ArrayList<>();
        for (ResolveInfo ri : found) {
            String p = ri.activityInfo.packageName;
            if (p.equals(getPackageName()) || !seen.add(p)) continue;
            sig.append(p).append(';');
            if (!dockPkgs.contains(p)) otherInfos.add(ri);
        }
        for (String[] d : DOCK) sig.append(d[0]).append(launchIntent(d[0]) != null ? '+' : '-');
        String signature = sig.toString();
        if (!force && signature.equals(appsSignature)) return;
        appsSignature = signature;

        h.apps.clear();
        for (String[] d : DOCK) {
            if (launchIntent(d[0]) == null) continue;
            Home.App a = new Home.App(d[0], d[1], d[2], d[3], Color.parseColor(d[4]));
            a.banner = bannerBitmap(d[0]);
            h.apps.add(a);
        }

        TreeMap<String, String> others = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (ResolveInfo ri : otherInfos) others.put(ri.loadLabel(pm) + "\u0000" + ri.activityInfo.packageName,
                ri.activityInfo.packageName);
        sheetRow.removeAllViews();
        sheetTiles.clear();
        for (Map.Entry<String, String> e : others.entrySet()) {
            String key = e.getKey();
            View t = tile(e.getValue(), key.substring(0, key.indexOf('\u0000')));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(px(158), px(92));
            if (!sheetTiles.isEmpty()) lp.leftMargin = px(18);
            sheetRow.addView(t, lp);
            sheetTiles.add(t);
        }
        if (view.look() != null) {
            clampFocus();
            view.refresh();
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

    /** The app's banner drawn into a 320 x 180 bitmap, for looks that show it. */
    private Bitmap bannerBitmap(String pkg) {
        Drawable d = banner(pkg);
        if (d == null) return null;
        try {
            Bitmap b = Bitmap.createBitmap(320, 180, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(b);
            d.setBounds(0, 0, 320, 180);
            d.draw(c);
            return b;
        } catch (RuntimeException e) {
            return null;
        }
    }

    private View tile(final String pkg, final String name) {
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
        f.setOnFocusChangeListener((v, has) -> {
            v.animate().scaleX(has ? 1.1f : 1f).scaleY(has ? 1.1f : 1f).setDuration(160).start();
            v.setElevation(has ? px(18) : 0);
            v.setForeground(has ? ring() : null);
        });
        f.setOnClickListener(v -> launch(pkg));
        return f;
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

    // ---------------------------------------------------------------- lifecycle

    @Override
    protected void onStart() {
        super.onStart();
        view.wake();
    }

    /** Out of sight (an app, the screensaver or standby): free the look's pictures for the app in front. */
    @Override
    protected void onStop() {
        view.sleep();
        super.onStop();
    }

    @Override
    protected void onResume() {
        super.onResume();
        resumed = true;
        tick = new TickReceiver(this);
        IntentFilter f = new IntentFilter(Intent.ACTION_TIME_TICK);
        f.addAction(Intent.ACTION_TIME_CHANGED);
        f.addAction(Intent.ACTION_TIMEZONE_CHANGED);
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(tick, f, Context.RECEIVER_NOT_EXPORTED);
        else registerReceiver(tick, f);
        loadApps(false);
        now.start();
        view.setActive(true);
        pausedAsleep = false;
    }

    @Override
    protected void onPause() {
        super.onPause();
        resumed = false;
        // Paused because the TV is going to standby, so the home screen is what it wakes up on.
        PowerManager power = (PowerManager) getSystemService(Context.POWER_SERVICE);
        pausedAsleep = power != null && !power.isInteractive();
        view.setActive(false);
        now.stop();
        if (pickerOpen) closePicker(false);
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
        // adb shell am start -n com.sinux.tvhome/.HomeActivity --ei look 7 [--ez keep true]
        if (i.hasExtra("look")) {
            showLook(i.getIntExtra("look", lookNum));
            if (i.getBooleanExtra("keep", false)) {
                lookNum = view.look().num;
                prefs.edit().putInt("look", lookNum).apply();
            }
            return;
        }
        if (Intent.ACTION_ALL_APPS.equals(i.getAction())) {
            openSheet();
            return;
        }
        // Home pressed while already home: close the panels and go back to the first app.
        if (resumed && i.hasCategory(Intent.CATEGORY_HOME)) home();
    }

    @Override
    public void onBackPressed() {
        // Home has nowhere to go back to; Back is handled in dispatchKeyEvent.
    }

    /** Screen off and on, to arm the intro and play it when the TV wakes from standby. */
    static final class ScreenReceiver extends BroadcastReceiver {
        private final HomeActivity home;

        ScreenReceiver(HomeActivity home) {
            this.home = home;
        }

        @Override
        public void onReceive(Context c, Intent i) {
            if (Intent.ACTION_SCREEN_OFF.equals(i.getAction())) home.onScreenOff();
            else if (Intent.ACTION_SCREEN_ON.equals(i.getAction())) home.onScreenOn();
        }
    }

    /** Minute ticks and clock changes keep the look's clock current. */
    static final class TickReceiver extends BroadcastReceiver {
        private final HomeActivity home;

        TickReceiver(HomeActivity home) {
            this.home = home;
        }

        @Override
        public void onReceive(Context c, Intent i) {
            home.view.invalidate();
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
