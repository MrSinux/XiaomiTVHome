package com.sinux.tvhome.looks;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Typeface;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Everything a look draws from: the dock apps, where the remote's focus is, the time, and what's
 * playing. The home screen fills it in; a look only reads it.
 */
public final class Home {

    /** One app in the dock. */
    public static final class App {
        public final String pkg, name, cat, line;
        public final int color;
        /** The app's own TV banner (320 x 180), or null when it has none. */
        public Bitmap banner;

        public App(String pkg, String name, String cat, String line, int color) {
            this.pkg = pkg;
            this.name = name;
            this.cat = cat;
            this.line = line;
            this.color = color;
        }
    }

    /** What's playing, from the media session of Spotify (or any app playing). */
    public static final class Now {
        /** False until the notification-listener grant lets TV Home see media sessions. */
        public boolean access;
        public boolean active, playing;
        public String title = "", artist = "", album = "", pkg = "";
        public Bitmap art;
        public long position, duration, at;

        /** Playback position now, in ms, moving on while it plays. */
        public long positionNow() {
            if (!playing || at == 0) return position;
            return position + (android.os.SystemClock.elapsedRealtime() - at);
        }
    }

    // Targets a focus cell can hold besides an app index.
    public static final int SPOTIFY = -5, PREV = -2, PLAY = -3, NEXT = -4;

    public final Context ctx;
    public final List<App> apps = new ArrayList<>();
    public final Now now = new Now();

    /** The focused cell (row, col), the app it points at, and the one before, for transitions. */
    public int row, col, focus, prevFocus, prevRow, prevCol, dir;
    /** 0 to 1 over the move between cells, eased; 1 once settled. */
    public float p = 1f;
    /** Seconds since this look was put on screen, for ambient motion. */
    public float t;

    public int hour, minute, second;
    public String hm = "", ampm = "", h24 = "", greeting = "", dayLong = "", dayShort = "", dayNum = "",
            month = "", monthShort = "";
    public long millis;

    private final Map<String, Typeface> fonts = new HashMap<>();

    public Home(Context ctx) {
        this.ctx = ctx.getApplicationContext();
    }

    public App app(int i) {
        if (apps.isEmpty()) return null;
        return apps.get(Math.max(0, Math.min(apps.size() - 1, i)));
    }

    public App focused() {
        return app(focus);
    }

    public int indexOf(String pkg) {
        for (int i = 0; i < apps.size(); i++) if (apps.get(i).pkg.equals(pkg)) return i;
        return -1;
    }

    /** A bundled font from assets/fonts (subset Google Fonts), or the system sans if it's missing. */
    public Typeface font(String name) {
        Typeface tf = fonts.get(name);
        if (tf == null) {
            try {
                tf = Typeface.createFromAsset(ctx.getAssets(), "fonts/" + name + ".ttf");
            } catch (RuntimeException e) {
                tf = Typeface.DEFAULT;
            }
            fonts.put(name, tf);
        }
        return tf;
    }

    /** The system sans (Roboto on this TV) at a weight. */
    public Typeface sans(int weight) {
        String key = "sans" + weight;
        Typeface tf = fonts.get(key);
        if (tf == null) {
            tf = android.os.Build.VERSION.SDK_INT >= 28 ? Typeface.create(Typeface.DEFAULT, weight, false)
                    : Typeface.create("sans-serif", weight >= 600 ? Typeface.BOLD : Typeface.NORMAL);
            fonts.put(key, tf);
        }
        return tf;
    }

    /** Refresh the time strings; cheap, called before each frame. */
    public void tick() {
        millis = System.currentTimeMillis();
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(millis);
        int h = c.get(Calendar.HOUR_OF_DAY), m = c.get(Calendar.MINUTE);
        second = c.get(Calendar.SECOND);
        if (h == hour && m == minute && !hm.isEmpty()) return;
        hour = h;
        minute = m;
        int h12 = h % 12 == 0 ? 12 : h % 12;
        hm = h12 + ":" + (m < 10 ? "0" : "") + m;
        h24 = (h < 10 ? "0" : "") + h + ":" + (m < 10 ? "0" : "") + m;
        ampm = h < 12 ? "AM" : "PM";
        greeting = h < 5 ? "Good night" : h < 12 ? "Good morning" : h < 17 ? "Good afternoon"
                : h < 22 ? "Good evening" : "Good night";
        java.util.Date d = c.getTime();
        dayLong = new SimpleDateFormat("EEEE", Locale.ENGLISH).format(d);
        dayShort = new SimpleDateFormat("EEE", Locale.ENGLISH).format(d);
        dayNum = String.valueOf(c.get(Calendar.DAY_OF_MONTH));
        month = new SimpleDateFormat("MMMM", Locale.ENGLISH).format(d);
        monthShort = new SimpleDateFormat("MMM", Locale.ENGLISH).format(d);
    }

    /** "SATURDAY 28 NOVEMBER" */
    public String dateLong() {
        return (dayLong + " " + dayNum + " " + month).toUpperCase(Locale.ENGLISH);
    }

    /** "SAT 28 NOV" */
    public String dateShort() {
        return (dayShort + " " + dayNum + " " + monthShort).toUpperCase(Locale.ENGLISH);
    }
}
