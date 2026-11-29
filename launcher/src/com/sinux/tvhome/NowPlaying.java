package com.sinux.tvhome;

import android.content.ComponentName;
import android.content.Context;
import android.graphics.Bitmap;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.sinux.tvhome.looks.Home;

import java.util.List;

/**
 * What's playing, for the Now Playing look: follows Spotify's media session (or whichever app is
 * playing) while the home screen is in front, and stops listening when it isn't. Needs the
 * notification-listener grant ({@link MediaListener}); without it the look shows its idle state.
 */
final class NowPlaying implements MediaSessionManager.OnActiveSessionsChangedListener {

    static final String SPOTIFY = "com.spotify.tv.android";

    private final Context ctx;
    private final Home.Now out;
    private final Runnable changed;
    private final Handler main = new Handler(Looper.getMainLooper());
    private MediaSessionManager msm;
    private MediaController ctl;
    private boolean started;

    private final Callback cb = new Callback(this);

    /** Named rather than anonymous: d8 from build-tools 34 trips over this anonymous class. */
    static final class Callback extends MediaController.Callback {
        private final NowPlaying np;

        Callback(NowPlaying np) {
            this.np = np;
        }

        @Override
        public void onPlaybackStateChanged(PlaybackState state) {
            np.read();
        }

        @Override
        public void onMetadataChanged(MediaMetadata metadata) {
            np.read();
        }

        @Override
        public void onSessionDestroyed() {
            np.choose(np.sessions());
        }
    }

    NowPlaying(Context ctx, Home.Now out, Runnable changed) {
        this.ctx = ctx.getApplicationContext();
        this.out = out;
        this.changed = changed;
    }

    private ComponentName listener() {
        return new ComponentName(ctx, MediaListener.class);
    }

    private List<MediaController> sessions() {
        try {
            return msm == null ? null : msm.getActiveSessions(listener());
        } catch (SecurityException e) {
            return null;
        }
    }

    void start() {
        if (started) return;
        started = true;
        msm = (MediaSessionManager) ctx.getSystemService(Context.MEDIA_SESSION_SERVICE);
        try {
            msm.addOnActiveSessionsChangedListener(this, listener(), main);
            out.access = true;
            choose(msm.getActiveSessions(listener()));
        } catch (SecurityException | NullPointerException e) {
            if (out.access || !logged) Log.i(Intro.TAG, "now playing: no notification-listener grant, idle only");
            logged = true;
            out.access = false;
            attach(null);
            read();
        }
    }

    private boolean logged;

    void stop() {
        if (!started) return;
        started = false;
        try {
            if (msm != null) msm.removeOnActiveSessionsChangedListener(this);
        } catch (RuntimeException ignored) {
        }
        attach(null);
    }

    @Override
    public void onActiveSessionsChanged(List<MediaController> list) {
        choose(list);
    }

    /**
     * The session to show: what's playing (Spotify first), else your last Spotify track, ready to
     * resume (Spotify keeps it even once it has stopped), else anything else paused with a track.
     * Errored sessions, such as Bluetooth audio's, are skipped.
     */
    private void choose(List<MediaController> list) {
        MediaController best = null;
        if (list != null) {
            best = pick(list, true, PLAYING);
            if (best == null) best = pick(list, false, PLAYING);
            if (best == null) best = pick(list, true, ANY_TRACK);
            if (best == null) best = pick(list, false, PAUSED_TRACK);
        }
        if (best != ctl) {
            Log.i(Intro.TAG, "now playing: " + (best == null ? "nothing" : best.getPackageName() + " "
                    + stateName(best.getPlaybackState())));
        }
        attach(best);
        read();
    }

    private static final int PLAYING = 0, ANY_TRACK = 1, PAUSED_TRACK = 2;

    private static MediaController pick(List<MediaController> list, boolean spotifyOnly, int want) {
        for (MediaController c : list) {
            if (spotifyOnly && !SPOTIFY.equals(c.getPackageName())) continue;
            PlaybackState s = c.getPlaybackState();
            int st = s == null ? PlaybackState.STATE_NONE : s.getState();
            boolean track = c.getMetadata() != null && st != PlaybackState.STATE_ERROR;
            boolean ok = want == PLAYING ? st == PlaybackState.STATE_PLAYING
                    : want == ANY_TRACK ? track
                    : track && st != PlaybackState.STATE_NONE;
            if (ok) return c;
        }
        return null;
    }

    private static String stateName(PlaybackState s) {
        int st = s == null ? PlaybackState.STATE_NONE : s.getState();
        switch (st) {
            case PlaybackState.STATE_PLAYING:
                return "playing";
            case PlaybackState.STATE_PAUSED:
                return "paused";
            case PlaybackState.STATE_STOPPED:
                return "stopped";
            case PlaybackState.STATE_BUFFERING:
                return "buffering";
            default:
                return "state " + st;
        }
    }

    private void attach(MediaController c) {
        if (ctl != null) {
            try {
                ctl.unregisterCallback(cb);
            } catch (RuntimeException ignored) {
            }
        }
        ctl = c;
        if (c != null) c.registerCallback(cb, main);
    }

    private static String str(MediaMetadata md, String... keys) {
        if (md == null) return "";
        for (String k : keys) {
            CharSequence v = md.getText(k);
            if (v != null && v.length() > 0) return v.toString();
        }
        return "";
    }

    private void read() {
        Home.Now n = out;
        MediaMetadata md = ctl == null ? null : ctl.getMetadata();
        PlaybackState ps = ctl == null ? null : ctl.getPlaybackState();
        n.active = ctl != null && md != null;
        n.pkg = ctl == null ? "" : ctl.getPackageName();
        n.title = str(md, MediaMetadata.METADATA_KEY_TITLE, MediaMetadata.METADATA_KEY_DISPLAY_TITLE);
        n.artist = str(md, MediaMetadata.METADATA_KEY_ARTIST, MediaMetadata.METADATA_KEY_ALBUM_ARTIST,
                MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE);
        n.album = str(md, MediaMetadata.METADATA_KEY_ALBUM);
        Bitmap art = null;
        if (md != null) {
            art = md.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART);
            if (art == null) art = md.getBitmap(MediaMetadata.METADATA_KEY_ART);
            if (art == null) art = md.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON);
        }
        n.art = art;
        n.duration = md == null ? 0 : Math.max(0, md.getLong(MediaMetadata.METADATA_KEY_DURATION));
        n.playing = ps != null && ps.getState() == PlaybackState.STATE_PLAYING;
        n.position = ps == null ? 0 : Math.max(0, ps.getPosition());
        n.at = ps == null ? 0 : ps.getLastPositionUpdateTime();
        changed.run();
    }

    /** Play or pause, skip on or back. False when there is no track to send it to (open Spotify instead). */
    boolean control(int what) {
        if (ctl == null || !out.active) return false;
        MediaController.TransportControls t = ctl.getTransportControls();
        if (what == Home.PREV) t.skipToPrevious();
        else if (what == Home.NEXT) t.skipToNext();
        else if (out.playing) t.pause();
        else t.play();
        return true;
    }
}
