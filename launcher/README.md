# TV Home (launcher)

The home screen half of [Xiaomi TV Home](../README.md): package `com.sinux.tvhome`, plain Java on
framework APIs only, about 30 KB, no network permission and no background services. It plays a
SINUX intro whenever the TV is turned on, from cold or from standby, once the panel has lit (any
key skips it).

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
and the colour the backdrop glow takes. Apps that aren't installed are skipped, and every other
TV app shows in the second row.
