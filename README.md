<div align="center">

# Glass Pro Launcher

### A calm, ad-free home screen for Fire TV and Android TV

No sponsored rows, no tracking, a clean grid of your own apps, and a koi pond that swims across the TV when it's idle.

[![Fire TV](https://img.shields.io/badge/Fire_TV-Stick-FF9900?style=flat-square)](#what-you-need)
[![Android 7.1+](https://img.shields.io/badge/Android-7.1%2B_(API_25)-3DDC84?style=flat-square&logo=android&logoColor=white)](glass-launcher/launcher)
[![No root](https://img.shields.io/badge/root-not_needed-blue?style=flat-square)](#undoing-everything)
[![Licence](https://img.shields.io/badge/licence-MIT_%2B_PolyForm_NC-lightgrey?style=flat-square)](#credits-and-licences)

[**Features**](#features) · [**Install**](#install) · [**Changelog**](CHANGELOG.md) · [**Undo**](#undoing-everything) · [**Credits**](#credits-and-licences)

<br>

<img src="docs/home.png" alt="Glass home screen: clock, top bar and the app dock" width="900">

<sub>Screenshot from an earlier version; the top bar now has round icon buttons.</sub>

</div>

<br>

Glass Pro Launcher (package `com.glassprolauncher`) is a home screen for Fire TV Sticks and other Android TVs. It
replaces the stock home screen without root: the Home button opens Glass, and the stock launcher (Amazon's, Google
TV's) stays installed one tile away.

It is a personal fork of [**Glass TV**](https://github.com/R4maa/glass-tv-launcher) 1.2.2, which itself builds on
[**Fire TV Glass**](https://github.com/ivantrj/firetv-glass-launcher). See [Credits](#credits-and-licences).

> [!NOTE]
> **No root, nothing uninstalled.** Amazon's packages are only disabled (if you choose to debloat), and one script
> turns everything back on.

## Features

### Home screen

- **Your apps, your order.** A four-app dock and an alphabetical grid. Menu (☰) on a tile › **Move** rearranges it.
- **Rename and re-icon any app.** Menu › More › **Rename**, or **Change Icon ›** with a picture from the TV's
  Downloads folder (a wide picture fills the tile like a banner, a square one sits in the middle like an icon).
- **Hide** apps you never use; Settings › Hidden Apps brings them back.
- **System Home** tile: the TV's own home screen (Amazon's, Google TV's, …), for when you actually want it. Home
  brings you back to Glass.
- **Koi Pond** tile: starts the screensaver now.

### Top bar

- **Clock and date**, in Glass's language.
- **Now Playing**: album art and "Title · Artist" for whatever is playing (Spotify, YouTube, …). Select pauses and
  resumes, Menu opens the app.
- Round icon buttons:
  - **Network**: Wi-Fi, Ethernet or offline; opens Wi-Fi settings.
  - **Bluetooth**: on or off; opens the TV's Bluetooth page.
  - **Shortcuts** (🔗): apps you add with a tile's Menu › More › **Add to Shortcuts**, one click away.
  - **Settings**: System Settings, Language, Screensaver, Hidden Apps and ADB Shell.

### Languages

English by default (whatever the TV's own language), plus 繁體中文, 简体中文, Français, 日本語 and 한국어 in
Settings › Language.

### ADB without a computer

On first launch Glass gives itself its permissions: accept the TV's VPN request, then tick **Always allow** on
"Allow USB debugging?". Fire OS refuses adb connections from the TV itself, so Glass talks to it through a VPN that
routes a single made-up address and closes when it's done (the technique and code come from
[Stickman](https://github.com/MohamedNofal/stickman)).

**Settings › ADB Shell** shows a green dot when Glass has everything and a red one when it doesn't, can set the
permissions up again, and can run any adb shell command on the TV and show what it printed.

This needs adb on port 5555 ("ADB debugging" on Fire TV, "Network debugging" on many Android TVs). Newer Google TV
devices that only have "Wireless debugging" (pairing code, changing port) aren't supported; give the permissions from
a computer there (see [Install](#install)).

### Koi pond screensaver

Starts after 2 to 30 idle minutes (your choice, or off) and never while something is playing or being mirrored.
Every start is a new pond, and one time in twenty a **giant gold or platinum koi** appears. The sky follows your
local sunrise, sunset and weather. Any key closes it.

<table>
  <tr>
    <td><img src="docs/pond-sunny.jpg" alt="Koi pond on a sunny day"><p align="center"><sub>Sunny</sub></p></td>
    <td><img src="docs/pond-sunset.jpg" alt="Koi pond at sunset"><p align="center"><sub>Sunset</sub></p></td>
  </tr>
  <tr>
    <td><img src="docs/pond-mist.jpg" alt="Koi pond in the mist"><p align="center"><sub>Mist</sub></p></td>
    <td><img src="docs/pond-moonlight-rain.jpg" alt="Koi pond by moonlight in the rain"><p align="center"><sub>Moonlight and rain</sub></p></td>
  </tr>
</table>

### Debloat (optional, not part of the app)

Glass itself doesn't debloat anything. Two ways to switch off Amazon's telemetry, ads, recommendations and preloaded
apps:

- **Recommended on Fire TV: [Stickman](https://github.com/MohamedNofal/stickman).** An app that runs on the TV and
  does it from there, no computer needed.
- **Computer scripts in this repo**, kept from Fire TV Glass: [`glass-launcher/debloat.sh`](glass-launcher/debloat.sh)
  disables the 39 packages in [`debloat/disable-list.txt`](glass-launcher/debloat/disable-list.txt) over adb. It's a
  shell script (macOS / Linux, or Git Bash on Windows) and uses Python for `tools/tv`. Packages are disabled, not
  removed, and [`firestick-restore.ps1`](firestick-restore.ps1) / [`restore.sh`](glass-launcher/restore.sh) turn
  them back on.

## What you need

| | |
|---|---|
| **A Fire TV Stick** | Fire OS 6 or newer (Android 7.1+). Built and tested on a Fire TV Stick 4K Max (2nd gen, Fire OS 8.1) |
| **Or another Android TV** | Android 7.1+. Untested; the Home button and System Home tile handle Google TV and other stock launchers, the debloat scripts are Fire TV only |
| **A computer, once** | To build and install the APK: **git**, **JDK 17+**, the **Android SDK** and `adb` ([platform-tools](https://developer.android.com/tools/releases/platform-tools)) |

## Install

There are no prebuilt releases yet: build it from source.

**1. On the TV**

1. **Settings › My Fire TV › About**: click the device name **7 times** to unlock Developer Options.
2. **Settings › My Fire TV › Developer Options**: turn on **ADB debugging**.
3. **Settings › My Fire TV › About › Network**: note the **IP address**.

**2. Build**

```powershell
git clone https://github.com/kennethlo321/glass-pro-launcher.git
cd glass-pro-launcher\glass-launcher\launcher
"sdk.dir=$($env:LOCALAPPDATA -replace '\\','/')/Android/Sdk" | Set-Content local.properties -Encoding ascii
.\gradlew.bat assembleDebug
```

Builds are signed with `glass-launcher/launcher/keystore/glass.keystore`, which is kept out of git. Make your own
once (any build signed with the same key installs over the last one):

```powershell
mkdir keystore
keytool -genkeypair -keystore keystore\glass.keystore -alias androiddebugkey -storepass android -keypass android -keyalg RSA -validity 10000 -dname "CN=Glass"
```

**3. Install** (replace `192.168.1.50` with your TV's IP)

```bash
adb connect 192.168.1.50:5555
adb -s 192.168.1.50:5555 install -r app/build/outputs/apk/debug/app-debug.apk
```

Tick **Always allow** when the TV asks "Allow USB debugging?". Then open Glass: it sets up its own permissions (see
[ADB without a computer](#adb-without-a-computer)). If that can't work on your TV, give them from the computer:

```bash
adb -s 192.168.1.50:5555 shell settings put secure enabled_accessibility_services com.glassprolauncher/com.glassprolauncher.HomeButtonService
adb -s 192.168.1.50:5555 shell settings put secure accessibility_enabled 1
adb -s 192.168.1.50:5555 shell cmd notification allow_listener com.glassprolauncher/com.glassprolauncher.MediaListener
adb -s 192.168.1.50:5555 shell pm grant com.glassprolauncher android.permission.WRITE_SECURE_SETTINGS
adb -s 192.168.1.50:5555 shell pm grant com.glassprolauncher android.permission.ACCESS_FINE_LOCATION
adb -s 192.168.1.50:5555 shell pm grant com.glassprolauncher android.permission.READ_EXTERNAL_STORAGE
```

- **Glass Home button** (an accessibility service) is how Glass takes over the Home button. Fire OS and Google TV
  don't let you pick another launcher, so this is the standard workaround.
- **Notification access** lets Now Playing read other apps' media sessions.
- **Write secure settings** lets Glass switch the Home button service back on if Android stops it.
- **Location** shows the Wi-Fi network's name; **photos and media** lets Change Icon read the Downloads folder.

Press Home on the remote: you should land in Glass.

**4. Screensaver (optional)**

In **Fire TV Settings › Display & Sounds › Screensaver**, set **Start Time** to **Never**, then pick the idle time in
Glass's **Settings › Screensaver**. *Never* also stops Fire OS sleeping; to keep the usual 15-minute sleep:

```bash
adb -s 192.168.1.50:5555 shell settings put system screen_off_timeout 900000
adb -s 192.168.1.50:5555 shell settings put secure contextual_screen_off_timeout 900000
```

**5. Debloat (optional)**

On a Fire TV the easy way is [Stickman](https://github.com/MohamedNofal/stickman), on the TV itself. To use this
repo's computer script instead, read
[`glass-launcher/debloat/disable-list.txt`](glass-launcher/debloat/disable-list.txt), remove anything you use, then
run [`glass-launcher/debloat.sh`](glass-launcher/debloat.sh) from macOS, Linux or Git Bash. See
[glass-launcher/README.md](glass-launcher/README.md) for the walkthrough.

## Undoing everything

| Where | How |
|---|---|
| **On the TV** | The **System Home** tile opens the stock home. To stop Glass taking Home: **Settings › Accessibility › Glass Home button › Off** |
| **Windows** | [`firestick-restore.ps1`](firestick-restore.ps1) re-enables disabled packages, turns Amazon's screensaver back on and gives Home back |
| **macOS / Linux** | [`glass-launcher/restore.sh`](glass-launcher/restore.sh) |

```powershell
.\firestick-restore.ps1 -Stick 192.168.1.50          # everything
.\firestick-restore.ps1 -Stick 192.168.1.50 -Glass   # just give Home back
```

> [!WARNING]
> Switch **ADB debugging** off again in Developer Options when you're done, unless you use Settings › ADB Shell.

## Good to know

- The pond looks up your rough location from your IP ([ipwho.is](https://ipwho.is)) and the weather from
  [Open-Meteo](https://open-meteo.com). Offline, it falls back to the clock.
- Amazon's sponsored rows come from Amazon's servers and can't be removed by debloating; with Glass as your home
  screen you just don't see them.
- Some Amazon packages are "protected" and can't be disabled, and a Fire OS update may switch disabled ones back on.
- Builds are marked *debuggable* so `configure.sh` can write Glass's settings over adb. That only matters while ADB
  debugging is on.

<details>
<summary><b>Repository layout</b></summary>

<br>

| Path | What it is |
|---|---|
| [`glass-launcher/`](glass-launcher) | The launcher: Android project (Java, Gradle) plus the debloat, install and restore scripts |
| [`glass-launcher/launcher/app/src/main/java/com/glassprolauncher/adb/`](glass-launcher/launcher/app/src/main/java/com/glassprolauncher/adb) | The on-device adb client and VPN bridge, from Stickman |
| [`screensaver/nagomi/`](screensaver/nagomi) | The koi pond, a vendored copy of [nagomi](https://github.com/msk1039/nagomi) with a `?tv=1` screensaver mode ([changes](screensaver/nagomi/GLASS-CHANGES.md)) |
| [`screensaver/build.ps1`](screensaver/build.ps1) | Rebuilds the pond into the launcher's assets (needs Node; only after editing the pond) |
| [`demo-player/`](demo-player) | A tiny fake music player for testing Now Playing in an emulator |
| [`firestick-restore.ps1`](firestick-restore.ps1) | Undo script for Windows |
| [`CHANGELOG.md`](CHANGELOG.md) | What changed in each version |
| [`RELEASING.md`](RELEASING.md) | How a new version is built and installed on the TV |

</details>

## Credits and licences

Glass Pro Launcher stands on other people's open-source work. Please go give them a star.

- **[Glass TV](https://github.com/R4maa/glass-tv-launcher)** by [R4maa](https://github.com/R4maa): the version this
  fork started from (1.2.2), with the Now Playing pill, tile moving, the Settings menu, Home handling and the koi pond
  integration. If you like the pond and the Now Playing pill, you can
  [support R4maa on Ko-fi](https://ko-fi.com/rama2019).
- **[Fire TV Glass](https://github.com/ivantrj/firetv-glass-launcher)** by [ivantrj](https://github.com/ivantrj),
  MIT, Copyright (c) 2026 ivantrj ([licence](glass-launcher/LICENSE)): the original Glass launcher, its design, the
  debloat list and the install and restore scripts. Everything in `glass-launcher/` started as a fork of it.
- **[nagomi](https://github.com/msk1039/nagomi)** by [Mayank Kadam (msk1039)](https://github.com/msk1039),
  **PolyForm Noncommercial 1.0.0** ([licence](screensaver/nagomi/LICENSE)): the koi pond. The changes made for the TV
  are listed in [GLASS-CHANGES.md](screensaver/nagomi/GLASS-CHANGES.md). The pond, and any build that includes it,
  may only be used for non-commercial purposes.

  Required Notice: Copyright 2026 Mayank Kadam (https://github.com/msk1039)
- **[Stickman](https://github.com/MohamedNofal/stickman)** by [MohamedNofal](https://github.com/MohamedNofal), MIT
  ([licence](glass-launcher/launcher/app/src/main/java/com/glassprolauncher/adb/LICENSE-stickman.txt)): the on-device
  adb client, the user-space TCP stack and the VPN technique behind ADB without a computer. Also the recommended
  way to debloat a Fire TV.
- **[CleanYourTV](https://github.com/Gathin23/cleanyourtv)** by Gathin23: the inspiration for the debloat list.
- **Outfit** font, SIL Open Font License ([licence](glass-launcher/launcher/app/src/main/assets/fonts/OFL.txt)).
- Icons based on Google's **Material Icons**, Apache License 2.0.

<div align="center">
<br>
<sub>Not affiliated with Amazon or Google. Fire TV is a trademark of Amazon.com, Inc.; Google TV and Android TV are trademarks of Google LLC.</sub>
</div>
