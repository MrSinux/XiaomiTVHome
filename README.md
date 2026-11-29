<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/hero-dark.png">
    <img src="docs/hero.png" width="100%" alt="Xiaomi TV Home: a calm home screen for a 1 GB Google TV, with twenty looks to switch between on the remote. On the right, a TV shows the Aurora look: Good morning and a thin 9:33 clock top left, northern lights in green and violet over dark ridges, Spotify and its line in the middle, and frosted glass tiles for Spotify, Prime Video, HBO Max, Netflix, YouTube and Live TV.">
  </picture>
</p>

<p align="center">
  <a href="https://github.com/MrSinux/XiaomiTVHome/actions/workflows/ci.yml"><img src="https://github.com/MrSinux/XiaomiTVHome/actions/workflows/ci.yml/badge.svg" alt="CI status"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-blue.svg" alt="License: MIT"></a>
  <img src="https://img.shields.io/badge/platform-Android%20TV%20%C2%B7%20Google%20TV-3DDC84" alt="Platform: Android TV and Google TV">
  <img src="https://img.shields.io/badge/tested%20on-Xiaomi%20TV%20A%20Pro%2032-FF6900" alt="Tested on: Xiaomi TV A Pro 32">
  <img src="https://img.shields.io/badge/looks-20-8C88FF" alt="Looks: 20">
  <img src="https://img.shields.io/badge/APK-330%20KB-4B4FE0" alt="APK size: 330 KB">
  <img src="https://img.shields.io/badge/root-not%20needed-0E8F5B" alt="Root: not needed">
</p>

**Xiaomi TV Home** turns a budget Xiaomi Google TV into a calm, quick TV that does what you bought it for.\
It switches off 26 pre-installed packages (Xiaomi tracking, the ad and promo rows, Xiaomi extras and apps you don't use) without root, blocks trackers for the whole TV with AdGuard DNS, and replaces Google TV's home screen with **TV Home**: a home screen written from scratch in plain Java, with **twenty looks** you switch between on the remote, no network permission and about a third of the stock home's memory.\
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
    <img src="docs/how-it-works.png" width="100%" alt="How Xiaomi TV Home works, in six steps: 1 Connect over Wi-Fi with adb connect to port 5555. 2 Sort every package: 26 off, 27 kept, 109 system untouched. 3 Debloat with no root using the disable script. 4 Block trackers with AdGuard Private DNS. 5 Install TV Home, about 330 KB with twenty looks. 6 Hand over Home: re-join Wi-Fi, then turn off the setup wizard, then the Google TV home, then reboot. Measured on the TV: free memory 349 to 432 MB, RAM in use 944 to 745 MB, home screen 107 to 35 MB (Google TV home against TV Home on Now Playing), undo in one command.">
  </picture>
</p>

1. **Connect.** With USB debugging on, the TV accepts adb over your home Wi-Fi on port 5555. You approve the computer once on the TV.
2. **Sort.** All 162 packages are listed and sorted into keep, safe to disable and leave alone ([`debloat/packages.md`](debloat/packages.md)). Your streaming apps, the remote, Bluetooth, HDMI, the tuner, Play Services and the firmware updaters are never on the list.
3. **Debloat.** Each package on [`debloat/debloat.txt`](debloat/debloat.txt) is disabled for the user with `pm disable-user --user 0`. Nothing is uninstalled.
4. **Block trackers.** Android's Private DNS points at AdGuard DNS, so ad and tracker domains go nowhere for every app on the TV.
5. **Install TV Home** and try it with the remote while Google TV is still the Home app.
6. **Hand over Home.** On Google TV 14 the Google TV home and the setup wizard both have to go off, in that order, after the Wi-Fi is moved off the setup wizard ([why](docs/device-notes.md#handing-over-home)). A reboot confirms it.

## Twenty looks

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/looks-dark.png">
    <img src="docs/looks.png" width="100%" alt="Twenty looks, one remote: a grid of twenty screenshots from the TV, numbered 01 to 20, each with its name and style. 01 Poster, 02 Carousel, 03 Giant Type, 04 Showroom, 05 Aurora, 06 KL Skyline, 07 Departures, 08 Dial, 09 Liquid Glass, 10 Dot Matrix, 11 Opening Credits, 12 Neon, 13 Little Room, 14 Duotone, 15 Monolith, 16 Daylight, 17 Now Playing (marked Default), 18 Ticker, 19 Film Strip and 20 Brutal. Above the grid: Menu or hold OK opens the picker, Left and Right try each look live, OK keeps it, Back keeps the old one.">
  </picture>
</p>

TV Home draws the whole screen itself, and it can draw it twenty ways. Each look is a full design rather than a skin: its own layout, type, motion and way of moving with the remote. The apps, the quick panel, All apps and the remote keys work the same in all of them. Every screen above is a screenshot from the TV (`adb exec-out screencap`, 1280 × 720).

### Switch looks with the remote

1. Press **Menu**, or **hold OK** on the home screen. (Up to the buttons and **Look** does the same.)
2. **Left** and **Right** step through the looks, live, behind the picker.
3. **OK** keeps the one on screen. **Back** or **Menu** keeps the old one.

TV Home remembers the choice. A fresh install opens on **17 Now Playing**.

<p align="center">
  <img src="docs/looks/picker.jpg" width="760" alt="The look picker on the TV: a small dark card over the Now Playing look reading Look 17 of 20, Music first, with arrows either side of 17 Now Playing, and the hint Left and Right to try each look, OK keeps it, Back keeps the old one.">
</p>

| | Look | The idea |
| --- | --- | --- |
| 01 | [Poster](docs/looks/01.jpg) | The app you're on as a film poster: its name in tall type over a slow push-in on rings of its colour, the other apps as small posters. |
| 02 | [Carousel](docs/looks/02.jpg) | Big cards on a 3D ring. Left and Right spin it; the card in front catches a glint and a reflection. |
| 03 | [Giant Type](docs/looks/03.jpg) | One giant word, the app you're on, in poster type on its own colour. Move and the whole screen swaps. |
| 04 | [Showroom](docs/looks/04.jpg) | Each app on a lit plinth over a glossy black floor, like a car launch. The spotlight follows you along the row. |
| 05 | [Aurora](docs/looks/05.jpg) | Northern lights drift behind frosted glass tiles, and the sky takes on the colour of the app you're on. |
| 06 | [KL Skyline](docs/looks/06.jpg) | Kuala Lumpur, Petronas Towers and KL Tower, behind your apps, under a sky that follows the real clock from dawn to night. |
| 07 | [Departures](docs/looks/07.jpg) | A station departure board: your apps are the destinations, and the letters flap over as you move. |
| 08 | [Dial](docs/looks/08.jpg) | A machined hi-fi dial with your apps round the rim. Left and Right turn it a click at a time. |
| 09 | [Liquid Glass](docs/looks/09.jpg) | Thick glass lenses over a vivid colour field. The one you're on swells up. |
| 10 | [Dot Matrix](docs/looks/10.jpg) | Black, white and one red dot: a huge LED clock and your apps in dots, like a piece of hardware. |
| 11 | [Opening Credits](docs/looks/11.jpg) | Letterboxed, with film grain and a slow camera drift. Each app's name fades in like a film's title card. |
| 12 | [Neon](docs/looks/12.jpg) | A rainy wall of neon signs, one per app. The one you're on buzzes on in its colour and lights the wet floor. |
| 13 | [Little Room](docs/looks/13.jpg) | A tiny isometric room where each app is a thing in it: speaker, box, projector, popcorn, screen, antenna. A label hops to the one you're on, and the wall clock keeps time. |
| 14 | [Duotone](docs/looks/14.jpg) | A concert scene in two tones of the app's colour, stage lights sweeping, big bold type. Netflix turns it red, Prime blue. |
| 15 | [Monolith](docs/looks/15.jpg) | Black and brushed titanium, like a luxury watch: the clock engraved on a slab, the apps in a fine serif with a gold mark. |
| 16 | [Daylight](docs/looks/16.jpg) | Warm paper white with a big serif clock, like a magazine page. From 7pm to 7am it turns to dark paper on its own. |
| 17 | [Now Playing](docs/looks/17.jpg) | **The default.** Music first: what's playing, its album art on a sleeve with a record that turns while it plays, the progress and the controls. The other apps sit underneath. |
| 18 | [Ticker](docs/looks/18.jpg) | Big words on the move: the app you're on streams across like a market tape, and the clock's digits roll over each minute. |
| 19 | [Film Strip](docs/looks/19.jpg) | Each app a frame on a strip of film, lit by the projector, the rest in sepia. Left and Right wind the reel. |
| 20 | [Brutal](docs/looks/20.jpg) | Thick black rules, a huge clock and numbered blocks, with one hot orange block for the app you're on. |

### Now Playing

Now Playing shows whatever is playing on the TV (Spotify first). When nothing is, it shows your last Spotify track, ready to pick up where you left off. It shows the title, artist and album, the album art, how far into the track you are, and previous, play/pause and next, which you reach with the remote like any app. The light behind it takes the album art's colour. Left of the controls is the sleeve, which opens the app that's playing. With nothing to resume, OK on Play opens Spotify, and if a player doesn't start within two seconds, OK opens it instead.

It reads Android's media sessions, which needs notification access for TV Home: one adb command, in [setup step 8](#8-show-whats-playing-optional). Without it the look still works, as a music launcher that says nothing is playing.

## Features

**Home screen**
- Twenty looks, picked with the remote and remembered. Now Playing is the default.
- Now Playing: what Spotify (or any app) is playing, with previous, play/pause and next on the remote.
- Clock (12-hour) with Good morning / afternoon / evening / night and the date, updated every minute.
- A quick panel with Look, All apps, Inputs, Wi-Fi and Settings. Inputs lists Live TV and the TV's HDMI ports (from `TvInputManager`) and tunes them through the Live TV app.
- Dock of up to six apps from a table in the code; apps that aren't installed are skipped.
- All apps: every other launchable TV app, refreshed when you install or remove one.
- A SINUX intro, about 2.4 seconds, every time the TV is turned on: on a cold start and each time it wakes from standby, over whatever app it wakes into. It stays black until the panel has lit, so the whole mark is seen. Any key skips it; the power press that woke the TV doesn't. The same mark sits small in the corner.

**Remote**
- D-pad all the way. Each look sets how you move through it (a row, a list, a grid, a dial or a reel); Up from the top opens the quick panel, Down from the bottom opens All apps, Back returns.
- Menu, or holding OK, opens the look picker.
- Home while already home jumps back to the start (the first app, or Play on Now Playing); coming back from an app keeps your place.
- The remote's Apps key, where it has one, opens All apps.

**Light**
- About **330 KB**, most of it the looks' fonts. Plain Java on framework APIs: no Kotlin runtime, no AndroidX, and no pictures besides the apps' own banners and album art.
- **No network permission** and no background services. Nothing runs while you watch.
- Measured on the TV from a fresh start (PSS in `dumpsys meminfo`): about **35 MB** on Now Playing and 27 to 36 MB for most looks, up to 70 MB for KL Skyline. The Google TV home it replaces used 107 MB.
- Each look draws only as often as it needs: still looks not at all, the moving ones at 2 to 30 frames a second, and none while an app is in front.
- While an app, the screensaver or standby covers the home screen, the look's pre-drawn pictures are let go and rebuilt in about a tenth of a second when you come back. In one test TV Home went from 80 to 51 MB with the Play Store in front.
- A look that fails falls back to Giant Type instead of taking the home screen down.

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

TV Home plays its intro when the TV wakes onto the home screen. To have it play over whichever app the TV wakes into (Spotify, Prime Video, Live TV), allow it to draw over other apps. Google TV has no switch for this in Settings, so it's one adb command:

```bash
adb shell appops set com.sinux.tvhome SYSTEM_ALERT_WINDOW allow
```

It takes effect from the next time the screen goes off. The intro's window only exists from then until the intro ends.

**Undo:** `adb shell appops set com.sinux.tvhome SYSTEM_ALERT_WINDOW default`.

### 8. Show what's playing (optional)

Now Playing reads what's playing from Android's media sessions, and Android only hands those to an app with notification access. Google TV has no switch for it in Settings, so it's one adb command:

```bash
adb shell cmd notification allow_listener com.sinux.tvhome/com.sinux.tvhome.MediaListener
```

TV Home's listener is empty: it doesn't read your notifications, it only unlocks the media sessions (title, artist, album, art and whether it's playing). With no network permission, none of it leaves the TV.

**Undo:** `adb shell cmd notification disallow_listener com.sinux.tvhome/com.sinux.tvhome.MediaListener`.

## Build from source

No Gradle. You need a JDK (11 or newer) and two pieces of the Android SDK: platform 34 (`android.jar`) and build-tools 34.0.0 (both come with Android Studio, or from `sdkmanager "platforms;android-34" "build-tools;34.0.0"`).

```bash
SDK_PLATFORM=$ANDROID_HOME/platforms/android-34/android.jar \
BUILD_TOOLS=$ANDROID_HOME/build-tools/34.0.0 \
bash launcher/build.sh
```

`build.sh` runs aapt2 (resources and the fonts in `launcher/assets`), javac (against `android.jar`), d8 (dex), zipalign and apksigner, and leaves the APK in `launcher/build/home.apk` in a few seconds. The first build makes a signing key, `launcher/home.keystore`, with its password in `launcher/keystore.properties`. Both are git-ignored. **Keep both**: Android only installs an update over the app when it's signed with the same key.

CI builds the APK on every push with a throwaway key and keeps it as a workflow artifact.

## Tech stack

| Layer | Technology | Version |
| --- | --- | --- |
| Language | Java (source and target 8), lambdas desugared by d8 | JDK 11+ to build |
| UI | Android framework views and `Canvas`, no AndroidX | minSdk 26, targetSdk 34 |
| Looks | One custom view drawing in a 1280 × 720 design space: gradients, shaders, cached bitmaps | Android 8.0+ |
| Type | 23 subset Google Fonts from [Fontsource](https://fontsource.org), SIL Open Font License | about 230 KB in the APK |
| Now Playing | `MediaSessionManager` and media controllers, unlocked by a `NotificationListenerService` | Android 5.0+ |
| App list and banners | `PackageManager`: leanback launch intents, activity and app banners | Android 8.0+ |
| Inputs | `TvInputManager` and `TvContract` passthrough channel URIs, via the TV's Live TV app | Android TV |
| Build | aapt2, javac, d8, zipalign, apksigner; no Gradle | build-tools 34.0.0 |
| Device access | adb over Wi-Fi | Android SDK Platform-Tools |
| Debloat scripts | Bash and PowerShell | any adb |
| Tracker blocking | Android Private DNS with [AdGuard DNS](https://adguard-dns.io/en/public-dns.html) | Android 9+ |
| CI | GitHub Actions on `ubuntu-latest`: script checks and an APK build | n/a |

## Architecture

TV Home is one activity and one custom view that draws whichever look you picked. It reads the installed apps and what's playing from Android, and draws everything itself.

```mermaid
flowchart LR
    pc["Your computer<br/>adb over Wi-Fi"] -->|"disable · install · set Home · grants"| tv

    subgraph tv["TV: Google TV 14"]
        home["HomeActivity<br/>remote keys · quick panel · All apps · look picker"]
        view["LookView<br/>scales 1280 × 720 · paces frames · safe fallback"]
        looks["20 looks<br/>Look · Kit drawing helpers"]
        state["Home<br/>apps · focus · time · now playing"]
        np["NowPlaying"]
        msm["MediaSessionManager<br/>Spotify and other players"]
        intro["Intro<br/>armed at screen off · plays once the panel is lit"]
        pm["PackageManager<br/>launch intents · TV banners"]
        tim["TvInputManager<br/>HDMI ports"]
        apps["Your apps"]
        live["Live TV app"]
        home --> view --> looks
        looks -->|reads| state
        home --> state
        np --> state
        msm --> np
        home --> intro
        home --> pm
        home --> tim
        pm -->|launch| apps
        tim -->|tune| live
    end
```

- **A look is one class** ([`looks/`](launcher/src/com/sinux/tvhome/looks)): it draws the whole screen from `Home` (the apps, where the focus is, the time and what's playing), says how the remote moves through it as rows of targets, and how many frames a second it wants while nothing moves.
- **One design space.** Every look is drawn in 1280 × 720 and scaled to the screen, so it matches the screenshots on a 720p panel and stays sharp on 1080p and 4K.
- **Pre-drawn once, then moved.** The expensive parts (skylines, neon signs, film, the big type bands) are drawn into bitmaps when a look comes on and only moved or faded on each frame. They're let go when you pick another look, or when an app, the screensaver or standby covers the home screen.
- **Moves ease over 420 ms** from the last cell to the new one; each look decides what that means (a slide, a spin, a flap, a wipe). Frames are asked for just ahead of the display's refresh, so a 30 fps look really gets 30.
- **A safe fallback.** If a look throws or runs out of memory, the view logs it and puts Giant Type on instead, or plain black if even that fails, so the panels and apps keep working.
- **Now Playing** listens for media sessions and picks what's playing (Spotify first), then your last Spotify track, then anything else paused. Play, pause and skip go through the session's transport controls.
- **The panels are ordinary views** shared by every look: the quick panel slides down from the top, All apps up from the bottom, and the picker swaps looks live behind it.
- **Clock** updates come from `ACTION_TIME_TICK`, registered only while the screen is showing.
- **App changes** are picked up on resume by comparing the list of launchable apps, so the looks only rebuild when something was installed or removed.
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
│   ├── AndroidManifest.xml      # HOME + LEANBACK_LAUNCHER; optional: draw over apps (intro), media sessions (Now Playing)
│   ├── src/com/sinux/tvhome/
│   │   ├── HomeActivity.java    # Remote keys, quick panel, All apps, look picker, inputs, clock
│   │   ├── LookView.java        # Draws the picked look, scaled; frame pacing; safe fallback
│   │   ├── NowPlaying.java      # What's playing, and play, pause and skip
│   │   ├── MediaListener.java   # An empty notification listener: the key to the media sessions
│   │   ├── Intro.java           # The SINUX intro: armed at screen off, played once the panel is lit
│   │   └── looks/
│   │       ├── Look.java        # What a look is: draw, how the remote moves, frames a second
│   │       ├── Looks.java       # The twenty, by number, and the default
│   │       ├── Home.java        # What a look draws from: apps, focus, time, now playing
│   │       ├── Kit.java         # Drawing helpers: gradients, glows, tiles, icons, text
│   │       └── L01Poster.java … L20Brutal.java
│   ├── assets/fonts/            # 23 subset Google Fonts (OFL) and their licences
│   ├── res/                     # Theme, launcher icon and TV banner
│   ├── build.sh                 # aapt2 → javac → d8 → zipalign → apksigner
│   └── README.md                # Build, install, hand over Home, undo
├── docs/
│   ├── device-notes.md          # The Xiaomi TV A Pro 32 in detail, and the Home handover
│   ├── looks/                   # Every look, screenshotted on the TV
│   └── hero, how-it-works, looks  # README graphics (light and dark)
├── .github/workflows/ci.yml     # Script checks and an APK build
├── DECISIONS.md                 # Why it is built the way it is
└── LICENSE
```

## Configuration

The dock is a table at the top of [`HomeActivity.java`](launcher/src/com/sinux/tvhome/HomeActivity.java):

```java
private static final String[][] DOCK = {
        {"com.spotify.tv.android", "Spotify", "MUSIC", "Your playlists and podcasts on the big speakers", "#1ED760"},
        {"com.amazon.amazonvideo.livingroom", "Prime Video", "FILMS", "Films, series and live sport", "#1A98FF"},
        // package, name, category, one line, colour
};
```

Every look takes its words and colours from it: the name, the category (Daylight files MUSIC under Listen and ANTENNA under TV), the one line, and the colour each look lights, tints or fills with. Reorder the rows, change the colours or add your own apps, rebuild and `adb install -r`. The Live TV package (`com.mitv.livetv` on Xiaomi) is `LIVE_TV` in the same file, and the look a fresh install opens on is `DEFAULT` in [`Looks.java`](launcher/src/com/sinux/tvhome/looks/Looks.java).

## Limitations

- **Tested on one TV.** The list and the Home handover are for the Xiaomi TV A Pro 32 on firmware V816.0.25.6.18. Other Xiaomi Google TVs are similar but not identical: check your own packages first.
- **Firmware updates can switch packages back on**, and could bring the Google TV home back. Run the disable script again after an update and check Home.
- **Google Cast from a phone** may stop working after a reboot while the setup wizard is off. Spotify Connect is separate and keeps working.
- **The intro over other apps** needs the permission in step 7. And if Android closed TV Home in the background to free memory, that one wake has no intro; it plays again from the next screen-off.
- **Now Playing** needs the notification access in step 8, and shows the one session that's playing; there's no queue or search. Google's screensaver still comes on after the usual idle time, even while music plays.
- **Some looks cost more than others.** KL Skyline holds four full-screen layers (about 70 MB), Neon about 50 MB; Carousel's 3D cards take 23 ms a frame on this TV's GPU, so its idle motion runs at 20 fps.
- **Inputs** lists the HDMI ports Android reports and tunes them through the Live TV app; it hasn't been tried on every port yet.
- **Google Play Services stays on.** The streaming apps need it, so the TV still talks to Google.
- **No settings screen yet.** The look is picked on the TV, but the dock is edited in code, and updates are a rebuild plus `adb install -r`.

## What's next

- A short clip of the looks in motion, recorded on the TV.
- Keep Now Playing on screen while music plays, in place of Google's screensaver.
- Reorder the dock from the TV.
- Photo wallpapers that change with the time of day, as an optional add-on so the launcher itself keeps no network permission.
- A signed APK on the Releases page.

## Decisions

The main design choices and their trade-offs are written up in [DECISIONS.md](DECISIONS.md).

## Credits

Designed and built by **[Lohan Ramachandran](https://lohansinux.com)**.

The package list and the Home handover for this model started from the community notes in [CleanYourTV](https://github.com/Gathin23/cleanyourtv) (MIT), and were checked package by package on the TV. Tracker blocking uses [AdGuard DNS](https://adguard-dns.io). The looks use Anton, Archivo Black, Cormorant Garamond, Courier Prime, Doto, Fredoka, Instrument Serif, JetBrains Mono, Jost, Manrope, Playfair Display, Space Grotesk, Space Mono, Syncopate and Tilt Neon from [Google Fonts](https://fonts.google.com), through [Fontsource](https://fontsource.org), under the SIL Open Font License ([licences](launcher/assets/fonts/LICENSES.txt)). The TV Home icon, banner, the twenty looks and the graphics here are original.

## License

[MIT](LICENSE) © 2026 Lohan Ramachandran
