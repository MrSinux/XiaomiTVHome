package com.sinux.tvhome;

import android.service.notification.NotificationListenerService;

/**
 * Does nothing itself. Android only shows apps the media sessions of other apps (what Spotify is
 * playing, and its play and skip buttons) when they have a notification listener that the user has
 * allowed. On Google TV that grant is one adb command:
 * {@code adb shell cmd notification allow_listener com.sinux.tvhome/com.sinux.tvhome.MediaListener}
 */
public class MediaListener extends NotificationListenerService {
}
