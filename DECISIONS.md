# Decisions

Why Xiaomi TV Home is built the way it is. Newest first within each part.

## Debloat

**Disable, never uninstall.** Every package goes off with `pm disable-user --user 0`. Nothing is
removed from the system image, `pm enable` brings any package back in a second, and a factory reset
restores the TV exactly. `pm uninstall --user 0` saves no storage on a system app and is harder to
undo, so it isn't used.

**No root, no unlocked bootloader, no custom firmware.** Everything goes through adb with the
permissions Android gives the shell user. The TV keeps its warranty, its updates and its DRM
(Netflix and Prime Video check it).

**Sort all 162 packages before changing any.** Each one is put in keep, safe to disable or leave
alone, and the list is approved before the first command runs. Android core packages, Play Services,
the remote, Bluetooth, HDMI, the tuner and the firmware updaters are never on the list.

**Check for TV input packages.** Before disabling, each package's requested permissions are checked
for `TV_INPUT_HARDWARE`. A package that has it can sit under the HDMI ports, and disabling it can
leave a port on "No signal". None of the 26 has it.

**Keep the firmware updaters.** Turning them off would stop the update pop-ups, but it would also
stop security patches. Updates can switch packages back on, so the scripts are written to be run
again after one.

**AdGuard DNS for tracker blocking, not a hosts file.** A hosts file needs root. Private DNS is a
stock Android setting, covers every app on the TV, needs no account and is one command to undo.
Google Play Services stays on (the streaming apps need it), so the TV still talks to Google; the aim
is no ads, no Xiaomi tracking and as little Google telemetry as the TV allows.

## Looks

**Twenty looks you switch on the TV, rather than one redesign.** The first home screen was calm but
plain. Twenty full designs (motion, depth, glass and light, cinematic, type-led, playful, dark luxe)
were drawn up as samples, and instead of picking one, all twenty went in, with a picker on the
remote. Lohan's favourites were Giant Type, Aurora and Now Playing, and Now Playing became the
default.

**One canvas, not twenty layouts.** Every look draws the whole screen in code on one view, in the
same 1280 x 720 design space. There are no view trees or image files per look, each one can move
however suits it, and switching is just handing the canvas to another class. The panels (quick
panel, All apps, the picker) stay ordinary views shared by all twenty, so the remote behaves the
same everywhere.

**Pre-draw, then move.** On this TV's Mali-G31 the expensive parts (blurred neon tubes, skylines,
film, 168 px type) are drawn into bitmaps once when a look comes on, and only moved or faded per
frame. Ticker draws a frame in 6 ms that way. Carousel's 3D cards still take about 23 ms, so its
idle motion runs at 20 fps instead of 30.

**Let the pictures go when nobody's looking.** A look's bitmaps are dropped when another look is
picked and whenever an app, the screensaver or standby covers the home screen, and rebuilt in about
a tenth of a second on the way back. On a 1 GB TV that memory belongs to the app in front.

**A look that fails falls back.** A launcher that crashes leaves the TV with no home screen. If a
look throws or runs out of memory, the view logs it and puts Giant Type on instead, or plain black
if even that fails, and the panels and apps keep working.

**Fonts in the APK, subset.** The looks use 23 Google Fonts (15 families) under the SIL Open Font
License, cut down to the characters they draw: about 430 KB, or 230 KB compressed, which is most of
the 330 KB APK. With no network permission they couldn't be downloaded anyway.

**Now Playing reads media sessions, not notifications.** `MediaSessionManager` only lists sessions
for an app with notification access, so TV Home has a notification listener that does nothing
else; the access is one adb command. It shows what's playing (Spotify first), then your last
Spotify track (Spotify keeps it in its session after it stops, so it's ready to resume), then
anything else paused, and skips errored sessions (Bluetooth audio keeps one). If Play doesn't start
the player within two seconds, OK opens the app instead, so it always does something.

**A blank paint is opaque.** Android scales a shader by its paint's alpha, so gradients drawn with
a paint that started transparent came out as nothing (the first run on the TV had no Petronas
Towers). `Kit.paint(0)` now means "colour to be set later" and starts opaque.

## Home screen

**Write a launcher instead of installing one.** Store launchers either show their own content rows
or ask for broad permissions, and since late 2026 Google TV updates have stopped some of them from
taking over Home. A small launcher of our own does exactly one job, and the Home handover is done
over adb, where it works reliably.

**Plain Java on framework APIs, no Kotlin, no AndroidX.** On a TV with about 1 GB of RAM, the home
screen should be the lightest thing running. Without the Kotlin runtime and support libraries the
code is about 140 KB of dex for all twenty looks (the whole APK was 30 KB before them), and there is
nothing to keep up to date.

**No Gradle.** `build.sh` calls aapt2, javac, d8, zipalign and apksigner directly. It builds the
same way on a laptop, in CI or in a container with only a JDK and two SDK zips, in a few seconds.

**A 1280 x 720 design space, scaled.** The layout is written in the pixel sizes of the design
mockups and multiplied by `screenWidth / 1280`, so it matches the mockups on this 720p panel and
scales cleanly on a 1080p or 4K set.

**The backdrops are drawn, not pictures.** Skies, rooms, stages and skylines are Canvas paths and
gradients, so there's no image to download, decode or keep up to date. A look only redraws while
something moves.

**The app's colour leads every look.** It replaces the stock home's content rows with something
calm: no recommendations, but the screen still reacts as you move. The colour per app sits in the
`DOCK` table, and each look lights, tints or fills with it.

**The intro waits for the panel.** Android reports the screen on well before this TV shows a
picture: the backlight and the panel's own restore come about half a second later. So the intro is
armed black at screen off, holds black once the screen is on, and only then plays, on a clock that
moves per drawn frame rather than per millisecond. Starting it on the screen-on broadcast, as 1.3
did, meant most of it played to a dark panel.

**The intro gets its own window when allowed.** With "display over other apps" (granted over adb)
it plays over whatever the TV wakes into, not only the home screen. That window exists from screen
off until the intro ends, takes the remote's keys while it's up, and removes itself after at most a
few seconds even if something goes wrong.

**No network permission.** The launcher can't phone home, show ads or fetch artwork. Weather or
photo wallpapers, if added, would come as an optional add-on rather than in the launcher itself.

**Hand over Home in a fixed order.** Re-join Wi-Fi first (the setup wizard can own it), then turn
off the setup wizard, then the Google TV home, then reboot. Turning off the Google TV home on its
own crash-loops this firmware (see [the device notes](docs/device-notes.md#handing-over-home)).

**Keep the signing key out of git.** `home.keystore` and its password in `keystore.properties` stay
on the build machine. CI signs with a throwaway key just to prove the build works.
