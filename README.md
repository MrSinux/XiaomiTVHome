<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/hero-dark.png">
    <img src="docs/hero.png" width="100%" alt="Xiaomi TV Home: a calm home screen for a 1 GB Google TV. On the right, a TV shows the TV Home screen: a big clock reading 10:35 PM with Good night and the date, Inputs, Wi-Fi and Settings buttons at the top right, the word Spotify in large type over a green glow, and a glass dock of app banners: Spotify, Prime Video, HBO Max, Netflix, YouTube and Live TV.">
  </picture>
</p>

<p align="center">
  <a href="https://github.com/MrSinux/XiaomiTVHome/actions/workflows/ci.yml"><img src="https://github.com/MrSinux/XiaomiTVHome/actions/workflows/ci.yml/badge.svg" alt="CI status"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-blue.svg" alt="License: MIT"></a>
  <img src="https://img.shields.io/badge/platform-Android%20TV%20%C2%B7%20Google%20TV-3DDC84" alt="Platform: Android TV and Google TV">
  <img src="https://img.shields.io/badge/tested%20on-Xiaomi%20TV%20A%20Pro%2032-FF6900" alt="Tested on: Xiaomi TV A Pro 32">
  <img src="https://img.shields.io/badge/APK-30%20KB-4B4FE0" alt="APK size: 30 KB">
  <img src="https://img.shields.io/badge/root-not%20needed-0E8F5B" alt="Root: not needed">
</p>

**Xiaomi TV Home** turns a budget Xiaomi Google TV into a calm, quick TV that does what you bought it for.\
It switches off 26 pre-installed packages (Xiaomi tracking, the ad and promo rows, Xiaomi extras and apps you don't use) without root, blocks trackers for the whole TV with AdGuard DNS, and replaces Google TV's home screen with **TV Home**: a home screen written from scratch in plain Java, about 30 KB, with no network permission.\
Built and tested on a Xiaomi TV A Pro 32 (MiTV-AXFU0, Google TV on Android 14, about 1 GB of RAM). Every change it makes can be undone.

> [!NOTE]
> **Unofficial.** Xiaomi TV Home is an independent open-source project. It is not affiliated with, endorsed by or supported by Xiaomi or Google. Xiaomi is a trademark of Xiaomi Inc.; Android, Android TV and Google TV are trademarks of Google LLC. App names and banners in the screenshots belong to their owners and are shown only as they appear on the TV.

## Why

The TV is good hardware for the price, but out of the box it works against you:

- **The home screen is an ad surface.** Google TV's home is rows of promoted shows, a "Mi Home" tab, Mi TV+ ad channels and partner apps that install themselves (Apple TV and Disney+ arrived that way). On this set it used about **107 MB of a 1 GB TV** by itself.
- **Xiaomi services run in the background.** Analytics, usage statistics, a quality uploader, a "TV Manager" cleaner and a phone link were all running or waking up on their own.
- **It's slow because of all that.** With about 970 MB usable, every resident service is memory a streaming app doesn't get.

The goal: the apps you actually use, quick to reach, with no ads, no Xiaomi tracking and as little Google telemetry as the TV allows, and without root, so the TV keeps its updates and its DRM.

## How it works

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/how-it-works-dark.png">
    <img src="docs/how-it-works.png" width="100%" alt="How Xiaomi TV Home works, in six steps: 1 Connect over Wi-Fi with adb connect to port 5555. 2 Sort every package: 26 off, 27 kept, 109 system untouched. 3 Debloat with no root using the disable script. 4 Block trackers with AdGuard Private DNS. 5 Install TV Home, a 30 KB APK. 6 Hand over Home: re-join Wi-Fi, then turn off the setup wizard, then the Google TV home, then reboot. Measured on the TV: free memory 349 to 432 MB, RAM in use 944 to 745 MB, home screen 107 to 52 MB (Google TV home against TV Home), undo in one command.">
  </picture>
</p>

1. **Connect.** With USB debugging on, the TV accepts adb over your home Wi-Fi on port 5555. You approve the computer once on the TV.
2. **Sort.** All 162 packages are listed and sorted into keep, safe to disable and leave alone ([`debloat/packages.md`](debloat/packages.md)). Your streaming apps, the remote, Bluetooth, HDMI, the tuner, Play Services and the firmware updaters are never on the list.
3. **Debloat.** Each package on [`debloat/debloat.txt`](debloat/debloat.txt) is disabled for the user with `pm disable-user --user 0`. Nothing is uninstalled.
4. **Block trackers.** Android's Private DNS points at AdGuard DNS, so ad and tracker domains go nowhere for every app on the TV.
5. **Install TV Home** and try it with the remote while Google TV is still the Home app.
6. **Hand over Home.** On Google TV 14 the Google TV home and the setup wizard both have to go off, in that order, after the Wi-Fi is moved off the setup wizard ([why](docs/device-notes.md#handing-over-home)). A reboot confirms it.

## The home screen

<p align="center">
  <img src="docs/screenshots/home.png" width="900" alt="TV Home on the TV: Good night, 10:35 PM, Saturday 28 November at the top left; Inputs, Wi-Fi and Settings buttons at the top right; a night sky with a moon over dark ridgelines and a green glow; MUSIC, Spotify and Your playlists and podcasts on the big speakers in large type; a glass dock with the Spotify banner selected, then Prime Video, HBO Max, Netflix, YouTube and Live TV; the tops of the second row (Google Play Store and Settings) peeking at the bottom; a small SINUX mark at the bottom right.">
  <br><sub>A screenshot from the TV itself (<code>adb exec-out screencap</code>), 1280 × 720.</sub>
</p>

TV Home borrows the parts people liked most in community TV launchers, and leaves out everything else:

- **A big clock** with a greeting for the time of day and the date.
- **The app in focus, large.** Its category, its name and one line about it sit above the dock, the way tvOS does it.
- **A glass dock** of your main apps, in your order, using each app's own TV banner. The focused tile lifts and gets a white ring.
- **A glow that takes the app's colour.** Move from Spotify to Prime Video and the light behind the dock fades from green to blue. It's the only motion on the screen.
- **Everything else one press away.** Down slides the page up to a second row with every other TV app, alphabetically; Back returns to the dock.
- **No rows of content, no ads, no account banner.** The night scene is drawn with a few Canvas paths, not a downloaded picture.

## Features

**Home screen**
- Clock (12-hour) with Good morning / afternoon / evening / night and the date, updated every minute.
- Inputs, Wi-Fi and Settings buttons. Inputs lists Live TV and the TV's HDMI ports (from `TvInputManager`) and tunes them through the Live TV app.
- Dock of up to six apps from a table in the code; apps that aren't installed are skipped.
- Second row with every other launchable TV app, refreshed when you install or remove one.
- A SINUX intro, about 2.4 seconds, every time the TV is turned on: on a cold start and each time it wakes from standby, over whatever app it wakes into. It stays black until the panel has lit, so the whole mark is seen. Any key skips it; the power press that woke the TV doesn't. The same mark sits small in the corner.

**Remote**
- D-pad all the way: Up for the buttons, Down for the second row, Back to return.
- Home while already home jumps back to the first app in the dock; coming back from an app keeps your place.
- The remote's Apps key, where it has one, jumps to the second row.

**Light**
- About **30 KB**, plain Java on framework APIs: no Kotlin runtime, no AndroidX.
- **No network permission** and no background services. Nothing runs while you watch.
- Measured on the TV: about **52 MB** in use (PSS in `dumpsys meminfo`), against 107 MB for the Google TV home it replaces.
- Redraws only while the glow fades between apps.

**Debloat and privacy**
- 26 packages off, grouped and explained, with the reason each one is safe on this TV.
- AdGuard Private DNS for the whole TV; usage & diagnostics off and the advertising ID deleted.
- Packages that look removable but aren't (the remote's reconnect service, the Netflix button handler) are kept and documented.

**Safe to try**
- No root, no unlocked bootloader, no custom firmware.
- Every change has an undo: `restore.sh` / `restore.ps1` for the debloat, two `pm enable` commands for Home, one setting for DNS. A factory reset also restores everything.

## What gets switched off

| Group | Packages | What they do |
| --- | --- | --- |
| Tracking and feedback (6) | `com.miui.tv.analytics`, `com.xiaomi.statistic`, `com.xiaomi.mitv.detection`, `com.xiaomi.tvqs.overseas.y24`, `com.google.android.feedback`, `com.xiaomo.tv.milegal` | Xiaomi analytics, usage stats, diagnostics and a quality-stats uploader; Google feedback reports; Xiaomi's consent pages |
| Ads and promo rows (6) | `com.mitv.tvhome.atv`, `com.mitv.tvhome.oemtab`, `com.mitv.tvhome.michannel`, `com.mitv.tvhome.mitvplus`, `com.xm.webcontent`, `android.autoinstalls.config.soc.amlogic` | PatchWall, the "Mi Home" tab, promo channels, Mi TV+ ad channels, web promos and the partner-app auto-installer |
| Xiaomi extras (5) | `com.xiaomi.mitv.tvmanager`, `com.mitv.toolhouse`, `com.xiaomi.mitv.smartshare`, `com.xiaomi.wfdsinkhelperservice`, `com.xiaomi.mi_connect_service` | The "TV Manager" cleaner, a toolbox, Mi Share, Miracast mirroring and the Xiaomi phone link (Chromecast stays) |
| Apps not used (6) | Apple TV, Disney+, YouTube Music, Play Games, Mi Music, Google Calendar sync | Preloaded apps; Calendar sync alone took about 27 MB right after boot |
| USB media players (3) | `com.mitv.videoplayer`, `com.mitv.gallery`, `com.xiaomi.mitv.mediaexplorer` | Playing films and photos from a USB drive. Leave these on if you use USB drives |

**Kept on purpose:** `com.mitv.overseaservice` (reconnects the Bluetooth remote after standby, despite its name), `com.xiaomi.android.tvsetup.partnercustomizer` (the Netflix, Prime Video and YouTube buttons), the Bluetooth stack, `com.mitv.livetv` and `com.droidlogic.*` (Live TV, HDMI and the tuner), Chromecast, voice search, the keyboards, Play Store and Play Services, and the firmware updaters. The full sort of all 162 packages, with a line on each, is in [`debloat/packages.md`](debloat/packages.md).

> [!IMPORTANT]
> The list matches this TV and the apps used on it. Read it before you run it, and put a `#` in front of anything you use.

## Setup

You need the TV and a computer on the same Wi-Fi, and about 20 minutes.

### 1. Turn on USB debugging

1. Finish the TV's own setup and sign in to Google (the Play Store needs it).
2. **Settings > System > About**: select **Android TV OS build** seven times until it says you're a developer.
3. **Settings > System > Developer options**: turn on **USB debugging**.
4. **Settings > Network & Internet**, select your network and note the TV's **IP address**.

### 2. Get adb

Install Google's [Android SDK Platform-Tools](https://developer.android.com/tools/releases/platform-tools) (Windows, macOS or Linux), then connect:

```bash
adb connect <tv-ip>:5555
adb devices          # shows <tv-ip>:5555  device
```

The TV asks **Allow USB debugging?** the first time. Tick **Always allow from this computer** and choose **Allow**.

### 3. Debloat

Read [`debloat/debloat.txt`](debloat/debloat.txt) and comment out anything you use. Then:

```bash
cd debloat
TV_HOST=<tv-ip> ./disable.sh debloat.txt          # macOS / Linux
```

```powershell
cd debloat
.\disable.ps1 -TvHost <tv-ip>                      # Windows
```

Each line should end in `new state: disabled-user`. Reboot the TV (`adb reboot`) and check your apps still play.

**Undo:** `TV_HOST=<tv-ip> ./restore.sh debloat.txt` or `.\restore.ps1 -TvHost <tv-ip>`.

### 4. Block trackers (optional)

```bash
adb shell settings put global private_dns_mode hostname
adb shell settings put global private_dns_specifier dns.adguard-dns.com
```

On the TV, also turn off **Settings > Privacy > Usage & diagnostics** and use **Settings > Privacy > Ads > Delete advertising ID**.

**Undo:** `adb shell settings put global private_dns_mode opportunistic`.

### 5. Build and try TV Home

See [Build from source](#build-from-source), then:

```bash
adb install -r launcher/build/home.apk
adb shell am start -n com.sinux.tvhome/.HomeActivity
```

Try it with the remote. Google TV is still your Home app at this point.

### 6. Make it the Home app

> [!CAUTION]
> Do these in order. Turning off the Google TV home on its own makes this firmware restart itself about every minute. Turning off the setup wizard while it owns your Wi-Fi takes the TV off the network.

```bash
# 1. Who owns the saved Wi-Fi? If it says setupwraith, forget the network in
#    Settings > Network & Internet, join it again, and check once more.
adb shell "dumpsys wifi | grep -o 'cname=[^ ]*' | sort -u"

# 2. Then hand over Home.
adb shell pm disable-user --user 0 com.google.android.tungsten.setupwraith
adb shell pm disable-user --user 0 com.google.android.apps.tv.launcherx
adb shell cmd package set-home-activity --user 0 com.sinux.tvhome/.HomeActivity

# 3. Check: press Home on the remote, then reboot and press it again.
adb reboot
```

**Undo:** `adb shell pm enable com.google.android.apps.tv.launcherx`, then `adb shell pm enable com.google.android.tungsten.setupwraith`.

### 7. Let the intro play over other apps (optional)

TV Home plays its intro when the TV wakes onto the home screen. To have it play whichever app the TV wakes into (Spotify, Prime Video, Live TV), allow it to draw over other apps. Google TV has no switch for this in Settings, so it's one adb command:

```bash
adb shell appops set com.sinux.tvhome SYSTEM_ALERT_WINDOW allow
```

It takes effect from the next time the screen goes off. The intro's window only exists from then until the intro ends.

**Undo:** `adb shell appops set com.sinux.tvhome SYSTEM_ALERT_WINDOW default`.

## Build from source

No Gradle. You need a JDK (11 or newer) and two pieces of the Android SDK: platform 34 (`android.jar`) and build-tools 34.0.0 (both come with Android Studio, or from `sdkmanager "platforms;android-34" "build-tools;34.0.0"`).

```bash
SDK_PLATFORM=$ANDROID_HOME/platforms/android-34/android.jar \
BUILD_TOOLS=$ANDROID_HOME/build-tools/34.0.0 \
bash launcher/build.sh
```

`build.sh` runs aapt2 (resources), javac (against `android.jar`), d8 (dex), zipalign and apksigner, and leaves the APK in `launcher/build/home.apk` in a few seconds. The first build makes a signing key, `launcher/home.keystore`, with its password in `launcher/keystore.properties`. Both are git-ignored. **Keep both**: Android only installs an update over the app when it's signed with the same key.

CI builds the APK on every push with a throwaway key and keeps it as a workflow artifact.

## Tech stack

| Layer | Technology | Version |
| --- | --- | --- |
| Language | Java (source and target 8), lambdas desugared by d8 | JDK 11+ to build |
| UI | Android framework views and `Canvas`, no AndroidX | minSdk 26, targetSdk 34 |
| App list and banners | `PackageManager`: leanback launch intents, activity and app banners | Android 8.0+ |
| Inputs | `TvInputManager` and `TvContract` passthrough channel URIs, via the TV's Live TV app | Android TV |
| Build | aapt2, javac, d8, zipalign, apksigner; no Gradle | build-tools 34.0.0 |
| Device access | adb over Wi-Fi | Android SDK Platform-Tools |
| Debloat scripts | Bash and PowerShell | any adb |
| Tracker blocking | Android Private DNS with [AdGuard DNS](https://adguard-dns.io/en/public-dns.html) | Android 9+ |
| CI | GitHub Actions on `ubuntu-latest`: script checks and an APK build | n/a |

## Architecture

TV Home is one activity and two custom views. It reads the installed apps from Android and draws everything itself.

```mermaid
flowchart LR
    pc["Your computer<br/>adb over Wi-Fi"] -->|"disable · install · set Home"| tv

    subgraph tv["TV: Google TV 14"]
        home["HomeActivity<br/>clock · buttons · app name · dock · second row"]
        scene["SceneView<br/>night ridges + app-colour glow"]
        intro["Intro<br/>armed at screen off · plays once the panel is lit"]
        pm["PackageManager<br/>launch intents · TV banners"]
        tim["TvInputManager<br/>HDMI ports"]
        live["Live TV app"]
        apps["Your apps<br/>Spotify · Prime Video · HBO Max · Netflix · YouTube"]
        home --> scene
        home --> intro
        home --> pm
        home --> tim
        pm -->|launch| apps
        tim -->|tune| live
    end
```

- **Layout** is written in a 1280 × 720 design space and scaled by the screen width, so it matches the mockups on a 720p panel and stays sharp on 1080p and 4K.
- **Focus** drives everything: a focused tile scales up, gets a ring and a shadow, sets the large app name and fades the glow to its colour over 450 ms.
- **The second row** is a `HorizontalScrollView`; when it takes focus the page slides up 200 px and the backdrop stays put.
- **Clock** updates come from `ACTION_TIME_TICK`, registered only while the screen is showing.
- **App changes** are picked up on resume by comparing the list of launchable apps, so the rows are only rebuilt when something was installed or removed.
- **The intro** is armed the moment the screen goes off: black and empty, in a window of its own over every app when the TV allows it. The first picture after a wake is that black frame, not the app underneath. Once the display is back on it stays black for 0.9 s while the panel and backlight come up (they light about half a second after Android turns the screen on), then plays a 2.4 s timeline. Its clock only moves on drawn frames, at most 40 ms per frame, so a busy wake can slow it down but never skip it ahead.

## Project structure

```text
.
├── debloat/
│   ├── debloat.txt              # The 26 packages, grouped, with why each is safe
│   ├── packages.md              # Every one of the 162 packages, sorted: disabled, kept, left alone
│   ├── disable.sh, disable.ps1  # Disable a list over adb (macOS/Linux, Windows)
│   └── restore.sh, restore.ps1  # Undo: enable the same list again
├── launcher/                    # TV Home
│   ├── AndroidManifest.xml      # HOME + LEANBACK_LAUNCHER; one optional permission, for the intro
│   ├── src/com/sinux/tvhome/
│   │   ├── HomeActivity.java    # Layout, dock, second row, inputs, clock, remote keys
│   │   ├── Intro.java           # The SINUX intro: armed at screen off, played once the panel is lit
│   │   └── SceneView.java       # Night sky, ridgelines and the app-colour glow
│   ├── res/                     # Theme, launcher icon and TV banner
│   ├── build.sh                 # aapt2 → javac → d8 → zipalign → apksigner
│   └── README.md                # Build, install, hand over Home, undo
├── docs/
│   ├── device-notes.md          # The Xiaomi TV A Pro 32 in detail, and the Home handover
│   ├── screenshots/             # From the TV
│   └── hero, how-it-works       # README graphics (light and dark)
├── .github/workflows/ci.yml     # Script checks and an APK build
├── DECISIONS.md                 # Why it is built the way it is
└── LICENSE
```

## Configuration

The dock is a table at the top of [`HomeActivity.java`](launcher/src/com/sinux/tvhome/HomeActivity.java):

```java
private static final String[][] DOCK = {
        {"com.spotify.tv.android", "Spotify", "MUSIC", "Your playlists and podcasts on the big speakers", "#1ED760"},
        {"com.amazon.amazonvideo.livingroom", "Prime Video", "STREAMING", "Films, series and live sport", "#1A98FF"},
        // package, name, category, one line, glow colour
};
```

Reorder the rows, change the colours or add your own apps, rebuild and `adb install -r`. The Live TV package (`com.mitv.livetv` on Xiaomi) is `LIVE_TV` in the same file.

## Limitations

- **Tested on one TV.** The list and the Home handover are for the Xiaomi TV A Pro 32 on firmware V816.0.25.6.18. Other Xiaomi Google TVs are similar but not identical: check your own packages first.
- **Firmware updates can switch packages back on**, and could bring the Google TV home back. Run the disable script again after an update and check Home.
- **Google Cast from a phone** may stop working after a reboot while the setup wizard is off. Spotify Connect is separate and keeps working.
- **The intro over other apps** needs the permission in step 7. And if Android closed TV Home in the background to free memory, that one wake has no intro; it plays again from the next screen-off.
- **Inputs** lists the HDMI ports Android reports and tunes them through the Live TV app; it hasn't been tried on every port yet.
- **Google Play Services stays on.** The streaming apps need it, so the TV still talks to Google.
- **No settings screen yet.** The dock is edited in code, and updates are a rebuild plus `adb install -r`.

## What's next

- A short clip of TV Home in motion, recorded on the TV.
- Hold OK on a tile to move it.
- A clock screensaver to replace Google's ambient mode.
- Photo wallpapers that change with the time of day, as an optional add-on so the launcher itself keeps no network permission.
- A signed APK on the Releases page.

## Decisions

The main design choices and their trade-offs are written up in [DECISIONS.md](DECISIONS.md).

## Credits

Designed and built by **[Lohan Ramachandran](https://lohansinux.com)**.

The package list and the Home handover for this model started from the community notes in [CleanYourTV](https://github.com/Gathin23/cleanyourtv) (MIT), and were checked package by package on the TV. Tracker blocking uses [AdGuard DNS](https://adguard-dns.io). The TV Home icon, banner, night scene and the graphics here are original.

## License

[MIT](LICENSE) © 2026 Lohan Ramachandran
