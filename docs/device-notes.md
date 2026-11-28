# Xiaomi TV A Pro 32 (MiTV-AXFU0): device notes

Everything here was read off one TV over adb on 28 Nov 2026. Other Xiaomi Google TV models are
close, but check your own before you copy a list.

## The set

| Property | Value |
| --- | --- |
| Model (`ro.product.model`) | `MiTV-AXFU0` (Xiaomi TV A Pro 32") |
| Codename (`ro.product.device`) | `arctictale` |
| Platform (`ro.board.platform`) | `t6d` (Amlogic) |
| OS | Google TV, Android 14 (SDK 34) |
| Firmware (`ro.build.display.id`) | `UKG3.241124.001.V816.0.25.6.18.UXFAATV` |
| Security patch | 2025-05-01 |
| RAM | 993,640 kB total (`ro.config.low_ram=true`), about 970 MB usable |
| Storage | `/data` 3.8 GB, 2.9 GB free after setup |
| Display | 1280 x 720 |
| Packages | 162 (159 system, 3 preloaded third-party: Apple TV, Disney+, HBO Max) |
| Stock home | `com.google.android.apps.tv.launcherx` |
| Live TV | `com.mitv.livetv` |
| HDMI / tuner inputs | `com.droidlogic.tvinput`, `com.droidlogic.dtvkit.inputsource` |
| Default keyboard | `com.google.android.tv.remote.service/.ImeBridgeService` |

## adb

With **USB debugging** on in Developer options, the TV listens for adb on port 5555 on the home
network. No pairing code is needed: the first `adb connect <tv-ip>:5555` shows "Allow USB debugging?"
on the TV, and "Always allow from this computer" makes later connections silent. While the TV is
off or in standby it drops off the network, so adb can't reach it.

## Standby and waking

Standby is a real suspend: the CPU stops and Wi-Fi goes off, so adb can put the TV to sleep but
can't wake it. The remote's power button does.

On a wake, Android counts the screen as on well before there's a picture. From the kernel log
(`adb logcat -b kernel`) on two wakes, timed from the kernel's late resume, which lines up with
Android's "Waking up":

| Step | Kernel log line | Wake at 22:42 | Wake at 23:31 |
| --- | --- | --- | --- |
| Panel power on | `lcd: lcd_power_ctrl: 1` | +67 ms | +16 ms |
| Backlight on | `bl: backlight power on` | +430 ms | +379 ms |
| Picture back | `lcd: lcd_screen_restore` | +501 ms | +450 ms |

Android itself unblocks the screen about 0.1 to 0.15 s after waking (`DisplayPowerController:
Unblocked screen on after 112 ms`), and sends `SCREEN_ON` sooner still. So anything started on
`SCREEN_ON` runs for about a third of a second before the panel shows it. TV Home's intro is armed
black at screen off, waits for the display to be on, then holds black for 0.9 s, so the mark
appears about half a second after the picture is back.

Compare times within one log: after a suspend, the kernel log's timestamps can be off by up to
half a second against the main log's.

## Packages that must stay

- `com.mitv.overseaservice`: despite the name, it reconnects the Bluetooth remote after standby.
- `com.xiaomi.android.tvsetup.partnercustomizer`: the remote's Netflix, Prime Video and YouTube buttons.
- `com.mi.bluetooth`, `com.android.bluetooth`: the remote itself.
- `com.droidlogic.*` and `com.mitv.livetv`: HDMI, AV and the tuner. Disabling an input package can
  leave a port on "No signal" until a full restore.
- Firmware updaters (`com.xiaomi.mitv.updateservice`, `com.mitv.upgrader`, `com.mitv.ABUpdateStatus`,
  `com.droidlogic.updater`): left on so the TV still gets updates.

The full sort of all 162 packages is in [`debloat/packages.md`](../debloat/packages.md).

## What was running before the debloat

From `dumpsys meminfo` at 30 minutes of uptime: the Google TV home 81 MB plus 26 MB for its core
services, Xiaomi's phone link (`mi_connect_service`) 17 MB, TV Manager 12 MB, Xiaomi analytics 10 MB
and the "Mi Home" tab 9 MB. After the debloat and a reboot, free memory (`MemAvailable`) went from
349 MB to 432 MB and used RAM from 944 MB to 745 MB. The two readings were taken at different
uptimes, so treat them as a guide, not a benchmark.

TV Home itself, measured on the home screen after the handover: 52 MB PSS
(`dumpsys meminfo com.sinux.tvhome`, about 13 MB of it graphics), against 107 MB for the Google TV home
and its core services.

## Handing over Home

Google TV 14 picks the Home app by intent priority, and the saved "default home" alone doesn't win:

| Home candidate | Priority |
| --- | --- |
| `com.google.android.apps.tv.launcherx` (Google TV home) | 2 |
| `com.google.android.tungsten.setupwraith/.RecoveryActivity` (setup wizard) | 1 |
| Any sideloaded launcher, TV Home included | 0 |
| `com.android.tv.settings/.system.FallbackHome` | fallback |

So the Google TV home **and** the setup wizard have to be off. With only the Google TV home off,
Home lands on the wizard's `RecoveryActivity`, which crash-loops `system_server` (a soft reboot
about every minute, with Wi-Fi dropping each time).

The catch: if the TV was set up with the Google Home app, the saved Wi-Fi network belongs to the
setup wizard, and turning the wizard off drops Wi-Fi (and adb with it). Check the owner first:

```bash
adb shell "dumpsys wifi | grep -o 'cname=[^ ]*' | sort -u"
```

If it shows `com.google.android.tungsten.setupwraith`, forget the network in Settings > Network &
Internet and join it again. It then shows `android.uid.system:1000`, and the handover is safe:

1. Install TV Home and try it (`am start`), so you know it works with your remote.
2. Disable `com.google.android.tungsten.setupwraith`. Wi-Fi should stay up.
3. Disable `com.google.android.apps.tv.launcherx`.
4. `cmd package set-home-activity --user 0 com.sinux.tvhome/.HomeActivity`.
5. Press Home and Back, then reboot and check Home again.

With the setup wizard off, casting from a phone with Google Cast may stop working after a reboot.
Spotify Connect is separate and keeps working. Undo is the two `pm enable` commands, Google TV home
first.

## Private DNS

```bash
adb shell settings put global private_dns_mode hostname
adb shell settings put global private_dns_specifier dns.adguard-dns.com
```

`dumpsys connectivity` then shows `PrivateDnsServerName: dns.adguard-dns.com` with validated
addresses. Netflix, Prime Video, HBO Max, YouTube and Spotify all played normally with it on.
Undo: `adb shell settings put global private_dns_mode opportunistic`.

## Credit

The CleanYourTV project's notes for this model (`examples/xiaomi-mitv-axfu0` and
`docs/devices/xiaomi-mitv-axfu0.md` in [Gathin23/cleanyourtv](https://github.com/Gathin23/cleanyourtv),
MIT) were the starting point for the package list and the Home handover.
