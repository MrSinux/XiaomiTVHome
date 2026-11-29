# TV Home (launcher)

The home screen half of [Xiaomi TV Home](../README.md): package `com.sinux.tvhome`, plain Java on
framework APIs only, about 330 KB (most of it fonts), no network permission and no background
services. It has [twenty looks](../README.md#twenty-looks) you switch between on the remote (Menu or
hold OK, Left and Right, OK keeps one), opens on Now Playing, and plays a SINUX intro whenever the
TV is turned on, from cold or from standby, once the panel has lit (any key skips it).

## Build (no Gradle)

Needs JDK 11+ (`javac`), Android platform 34 (`android.jar`) and build-tools 34:

```bash
SDK_PLATFORM=/path/to/platforms/android-34/android.jar \
BUILD_TOOLS=/path/to/build-tools/34.0.0 \
bash build.sh
```

The APK lands in `build/home.apk`. The first build makes a signing key, `home.keystore`, and keeps
its password in `keystore.properties`. Both are git-ignored. **Keep both**: Android only installs
an update over the app when it is signed with the same key.

## Install and make it Home

```bash
adb install -r build/home.apk
adb shell am start -n com.sinux.tvhome/.HomeActivity          # try it first, with the remote
adb shell pm disable-user --user 0 com.google.android.tungsten.setupwraith
adb shell pm disable-user --user 0 com.google.android.apps.tv.launcherx
adb shell cmd package set-home-activity --user 0 com.sinux.tvhome/.HomeActivity
adb shell appops set com.sinux.tvhome SYSTEM_ALERT_WINDOW allow          # optional: intro over any app
adb shell cmd notification allow_listener com.sinux.tvhome/com.sinux.tvhome.MediaListener   # optional: Now Playing
```

Order matters on Google TV 14, and the saved Wi-Fi must not belong to the setup wizard first:
see [the device notes](../docs/device-notes.md#handing-over-home).

## Undo

```bash
adb shell pm enable com.google.android.apps.tv.launcherx     # stock home first
adb shell pm enable com.google.android.tungsten.setupwraith
adb uninstall com.sinux.tvhome                               # optional
```

## Change the dock

The dock is the `DOCK` table at the top of
[`HomeActivity.java`](src/com/sinux/tvhome/HomeActivity.java): package, name, category, one line
and the colour every look lights or tints with. Apps that aren't installed are skipped, and every
other TV app shows in All apps (Down from the bottom row).

## Add a look

A look is one class in [`looks/`](src/com/sinux/tvhome/looks): extend `Look`, draw the whole screen
in `draw()` from what `Home` holds (apps, focus, time, now playing), return how the remote moves
through it from `cells()`, and how many frames a second it wants from `fps()`. Pre-draw anything
expensive in `prepare()` and drop it in `release()`. Then give it a number in `Looks.java`.

Try any look without touching the saved one, or keep it:

```bash
adb shell am start -n com.sinux.tvhome/.HomeActivity --ei look 12               # show look 12
adb shell am start -n com.sinux.tvhome/.HomeActivity --ei look 12 --ez keep true # and keep it
```
