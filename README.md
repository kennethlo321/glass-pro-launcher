https://github.com/user-attachments/assets/ac499329-61bc-4525-8dd3-3938fce4cd9b

<div align="center">

<img src="docs/banner.png" alt="Glass Pro Launcher icon" width="360">

# Glass Pro Launcher

### The Apple TV feel, on your Android TV / Fire TV.

A calm, minimal home screen in the style of Apple TV, for Fire TV and Android TV.
No ads, no clutter, no computer needed.

**English** · [繁體中文](docs/readme/README.zh-TW.md) · [简体中文](docs/readme/README.zh-CN.md) · [Bahasa Indonesia](docs/readme/README.id.md) · [Čeština](docs/readme/README.cs.md) · [Deutsch](docs/readme/README.de.md) · [Español](docs/readme/README.es.md) · [Français](docs/readme/README.fr.md) · [Italiano](docs/readme/README.it.md) · [Nederlands](docs/readme/README.nl.md) · [Polski](docs/readme/README.pl.md) · [Português (Brasil)](docs/readme/README.pt-BR.md) · [Tiếng Việt](docs/readme/README.vi.md) · [Türkçe](docs/readme/README.tr.md) · [Русский](docs/readme/README.ru.md) · [Українська](docs/readme/README.uk.md) · [हिन्दी](docs/readme/README.hi.md) · [ไทย](docs/readme/README.th.md) · [日本語](docs/readme/README.ja.md) · [한국어](docs/readme/README.ko.md)

<sub>Built on [Glass TV](https://github.com/R4maa/glass-tv-launcher) and [Fire TV Glass](https://github.com/ivantrj/firetv-glass-launcher) · [credits](#credits-and-licences)</sub>

[![Fire TV](https://img.shields.io/badge/Fire_TV-Stick-FF9900?style=flat-square)](#get-it)
[![Android TV](https://img.shields.io/badge/Android_TV-7.1%2B-3DDC84?style=flat-square&logo=android&logoColor=white)](#get-it)
[![No root](https://img.shields.io/badge/root-not_needed-blue?style=flat-square)](#undo)
[![No computer](https://img.shields.io/badge/after_install-no_computer_needed-8A2BE2?style=flat-square)](#why-glass-pro-launcher)

</div>

## Why Glass Pro Launcher

### 💻 Full setup, no computer

Works from **Android 7 to the latest Android TV, Google TV and Fire TV**. Set up permissions and run ADB commands right from the TV or your phone:

- **Direct connection:** uses port 5555. A local VPN opens for a moment, only to reach the TV itself, and closes by itself.
- **Pairing code:** 6 digits from Wireless debugging (Android 11+), over encrypted TLS with no VPN.
- **Nothing stays connected:** Glass Pro Launcher uses ADB only for setup or a command you run, then disconnects. After setup you can turn debugging off, and the Home button keeps working.
- **Green light:** once **Settings › ADB Shell** turns green 🟢, you're all set.
- **Home button:** on Android 13 and later an update can switch it off. A TV set up with a pairing code repairs itself, or offers **Fix now**.

If setup ever fails, you can still give permissions [from a computer](#get-it).

<p align="center"><img src="docs/setup-6.0.jpg" alt="The five setup steps on the TV and the phone" width="720"></p>

### 🪶 Only 920 KB

Smaller than most photos on your phone: quick to download, and it leaves the TV's storage for your apps. Open source, no trackers, no ads.

### 🧩 Make your own widgets

Say what you want to see: your bus stop, a share price, the weather. Any AI writes the widget for you, and the numbers on
the home screen stay live.

<p align="center"><img src="docs/widgets-6.0.jpg" alt="Widgets above the dock: free RAM, the next holiday, the US dollar and the weather" width="640"></p>

1. On the phone page, open **More › Make your own widgets** and write what you want to see.
2. **Copy the prompt**, and paste it into a chat with any AI you like. No API KEY needed.
3. Paste its answer back, check the preview, and add it to the TV.

<p align="center"><img src="docs/make-widget-6.0.jpg" alt="Make your own widgets" width="640"></p>

**What will you put there?** If a public source has it, your TV can show it. Say it in your own words:

- The next three rocket launches
- How strong the northern lights are now, as a gauge
- How fast the space station is flying
- The US dollar in my currency, with a line for the month
- Days until the next public holiday
- How many people are playing my favourite game
- The latest earthquakes in the world

<p align="center"><img src="docs/widgets-space-6.0.jpg" alt="Widgets about space: rocket launches, the space station and the northern lights" width="640"></p>

<p align="center"><img src="docs/widgets-world-6.0.jpg" alt="Widgets above the dock: the temperature in Banff, the latest earthquakes and Bitcoin this month" width="640"></p>

They sit in a row right above the dock, which has four places (three with the compact clock and a small dock): a square widget
takes one, a wide one two. Choose the shape, the order and the height on the phone page; in a low widget the text moves and shrinks to fit. With the compact clock
the row starts at the clock's side. It steps aside for menus, and when the dock fades away it comes down to its place. With
widgets on the home screen, the name of the selected app isn't shown. On the phone page you can have them fade away with the dock, or show only when the dock has faded away.

**About the TV itself:** ten widgets show its free RAM, its free storage and how long it has been on, as a ring, a gauge,
blocks, water or plain numbers. Open **TV status** on the same page and tap one. The list comes from GitHub only when you open
it; the values never leave the TV. An AI can make others from them.

<p align="center"><img src="docs/widgets-tv-6.0.jpg" alt="Free storage and free RAM as water, a bar, a gauge and blocks" width="640"></p>

The TV gets the data itself, straight from the public source; the AI is only
needed to make the widget. Data that needs a login can't be shown.

### ✨ Clean, like Apple TV

Big glassy tiles, a quiet dock and a clock. No sponsored rows, no ads. Press down for every app in a tidy grid.

<p align="center"><img src="docs/home-5.2.jpg" alt="The home screen: a big clock, round buttons and a glass dock" width="368"> <img src="docs/all-apps-5.2.jpg" alt="Every app in a grid under the dock" width="368"></p>

### 🎬 Your own video behind your apps

Send a photo or a short video (up to 4K) from your phone and it becomes the background. Every video is test-played on your TV first, so only ones it plays smoothly are used.

Leave the remote alone and the dock fades away, leaving just the clock and your video. Any button brings it back.

<p align="center"><img src="docs/live-background-5.4.webp" alt="A video as the background: the dock and buttons fade away, leaving the clock" width="640"></p>

### 🪟 Real glass

- **Frosted** blurs your video live, **Clear** lets it shine through, and **Basic** keeps it simple.
- **Compact** puts the time in a small glass pill, on the left or the right. It bursts into buttons when you reach it, and grows to show the song while music plays.
- Menus and the focus frame bounce as you move.

Basic, Frosted and Clear, top to bottom: a bright rim catches the light, a soft shadow adds depth, and the edges bend what's behind them. Set **Effects** to Quality to see it all.

<p align="center"><img src="docs/glass-5.2.jpg" alt="The dock in basic, frosted and clear glass" width="640"></p>

<p align="center"><img src="docs/glass-menus-5.2.jpg" alt="An app menu and the network status in frosted glass" width="640"></p>

### 📱 Set it up from your phone

Scan the **QR** button on the TV. On your phone you can:

- change the background, glass, dock and icons
- reorder your apps by dragging them, in and out of the dock
- set up permissions, with a direct connection or a pairing code
- name your HDMI inputs, and hide the ones you don't use
- back up your setup, GitHub Subscriptions included, and restore it on another TV

It all stays on your home network.

**ADB Shell** · *Allow this phone to run commands?* The TV asks once each time a phone connects. Only allow your own phone.

<p align="center"><img src="docs/phone-tabs-6.0.jpg" alt="All the tabs of the phone page" width="720"></p>

### 📦 Install and update apps from your phone

- **Push APK:** pick an .apk, .apks or .xapk on your phone and the TV installs it. No Downloader, no USB.
- **GitHub Subscriptions:** link an app to its GitHub page and it stays up to date, even apps that can't update themselves.

<p align="center"><img src="docs/phone-more-5.2.jpg" alt="Push APK and GitHub Subscriptions on the phone page" width="320"></p>

### 🎮 Your HDMI inputs, on the home screen

Switch to a console or a box plugged into your TV right from the home screen. **Back** or **Home** brings you straight back.

On the phone page, **More › HDMI Inputs** puts them on the Wi-Fi, Bluetooth or Shortcuts button, and lets you rename or hide each one.

For TVs with HDMI ports that let other apps show them; boxes and sticks have none.

<p align="center"><img src="docs/hdmi-5.2.jpg" alt="The HDMI menu on the home screen, with the first input named Nintendo Switch" width="480"> <img src="docs/phone-inputs-5.2.jpg" alt="Naming and hiding HDMI inputs on the phone page" width="160"></p>

### 🎨 Make it yours

Press Menu, or **hold OK**, on any app to **move** it, **hide** it, **rename** it or give it your own **icon**. Apps you only need now and then go in **Shortcuts**, behind the 🔗 button.

<p align="center"><img src="docs/app-menu-5.2.jpg" alt="An app's menu, right against the app: App Info, Move, Hide, Rename and more below" width="640"></p>

### 🎏 Ten screensavers

Koi Pond, Fluid, 3D Pipes, Digital Rain, Birds at Dusk, Waves, Starry Lines, Fireworks, Flip Clock and Ocean Sunset. Choose one
in **Settings › Screensaver** or on your phone, and pick when it starts. On Android 14 and later it becomes the TV's own
screensaver.

<p align="center"><img src="docs/screensavers-6.0.jpg" alt="The ten screensavers" width="720"></p>

The one you choose is downloaded once and then works offline. Only that one stays on the TV, and **Remove from this TV** on the
phone page leaves nothing behind. The koi pond, which a new TV starts with, follows the real sky where you are: sun, sunset, mist, rain and
night.

**Or make your own:** on the phone page, **Main › Make your own screensaver**. Write what you want to see, copy the prompt into a
chat with any AI, paste its answer back and look at it on the TV. If it has an error or isn't smooth, the page gives you the text
to send back to the AI. Your own one stays on the TV when you choose another, and it can't reach the network. **More › Backup** keeps it, and your widgets, in the same file as everything else.

<p align="center"><img src="docs/make-screensaver-6.0.jpg" alt="Make your own screensaver" width="640"></p>

**These three began as one sentence each:** northern lights over a snowy lake, sky lanterns above an old town, glowing jellyfish in the deep sea. An AI wrote them with the app's prompt, and they run on the TV.

<p align="center"><img src="docs/screensavers-own-6.0.jpg" alt="Three screensavers written by an AI: northern lights, sky lanterns and jellyfish" width="640"></p>

### 🧹 Turn off preloaded apps

On the phone page, open **Main › ADB Shell › Debloat**, tick the apps you don't use, and press **Allow** on the TV. Nothing is deleted: apps are only turned off, and you can restore one or all of them anytime.

Before you uninstall Glass Pro Launcher, press **Restore all**. The TV's system doesn't allow some apps to be turned off. The lists come from [cleanyourtv](https://github.com/Gathin23/cleanyourtv) by Gathin23.

### 🌏 Twenty languages

English, 繁體中文, 简体中文, Bahasa Indonesia, Čeština, Deutsch, Español, Français, Italiano, Nederlands, Polski, Português (Brasil), Tiếng Việt, Türkçe, Русский, Українська, हिन्दी, ไทย, 日本語 and 한국어, whatever the TV is set to.

<p align="center"><img src="docs/language-5.2.jpg" alt="The Language menu" width="640"></p>

### And also

- 🎵 **Now Playing** in the top bar. A long title slides once so you can read it all, and the remote's rewind / fast-forward skip songs from the home screen.
- 📶 **Wi-Fi, Ethernet and Bluetooth** status at a glance.
- 🏠 **Home** always opens Glass Pro Launcher on the dock's first app, on Fire OS 6 too.
- 🆕 **What's new** after each update, and what you skipped.
- ⬆️ **Updates itself** from GitHub.
- 🛡️ **A safe look** to fall back to if a setting ever crashes it.

## 🔐 First launch: what Glass Pro Launcher asks for

Thanks for supporting Glass Pro Launcher!

**Two ways to set up** (the first-run window explains both, step by step)

- **Direct connection** (Fire TV, or an Android TV with port 5555 open): turn on **ADB debugging** and choose **Direct connection**. Two prompts come up:
  1. **Connection request (VPN):** used only once, to reach the TV's own ADB. Nothing goes through any server, and it closes by itself when setup is done.
  2. **"Allow USB debugging?":** tick **Always allow**, then press **OK**.
- **Pairing code** (Google TV, or a TV with "Pair device with pairing code"): turn on **Wireless debugging**, choose **Pairing code**, scan the QR code with your phone and enter the 6 digits there. No VPN request.

**Permissions it turns on** (all on the TV, no computer needed)

- `WRITE_SECURE_SETTINGS`: keeps the Home button service on
- `ACCESS_FINE_LOCATION`: reads the Wi-Fi name (your location is never read)
- `READ_EXTERNAL_STORAGE` / `READ_MEDIA_IMAGES` (Android 13+): picks photos in **Change Icon**
- `REQUEST_INSTALL_PACKAGES`: installs updates straight from the app
- Notification access: Now Playing shows the song and controls playback
- Accessibility service: Home goes back to Glass Pro Launcher, and idle time is detected to show the screensaver
- `BLUETOOTH_CONNECT` (Android 12 and later): the Bluetooth button shows whether it's on
- `ACCESS_RESTRICTED_SETTINGS` (Android 13 and later): allows the Home button service to stay on for sideloaded installs (Google TV often hides the manual "Allow restricted settings" option)
- `GET_USAGE_STATS`, `SYSTEM_ALERT_WINDOW`, `DUMP` (Fire OS 6 only): Fire OS 6 doesn't support the Home button service, so these stand in for it, and detect idle time for the screensaver

**ADB Shell's green light**

Once set up, Settings › ADB Shell shows a green light. It turns red if accessibility or notification access is switched off, after a major OS update (Fire OS / Google TV), or after reinstalling. Settings › ADB Shell › **Set up permissions again** (or re-pairing on the phone page) brings it back. A yellow light means the Home button service isn't running: choose “Restart the Home button service” there.

## Get it

1. **On the TV:** Settings › My Fire TV › About, click the name 7 times. In Developer Options turn on
   **ADB debugging** (Glass Pro Launcher uses it to set itself up) and **Install unknown apps** for Downloader.
   Google TV / Android TV: Settings › System › About, press OK 7 times on **Android TV OS build**.
2. **Install the APK.** Get **Downloader** from the Appstore and enter the code **7175518**, or this address:

   ```
   https://github.com/kennethlo321/glass-pro-launcher/releases/latest/download/GlassProLauncher.apk
   ```

   Or download it from [Releases](https://github.com/kennethlo321/glass-pro-launcher/releases/latest) on a computer and
   `adb install` it.
3. **Open Glass Pro Launcher** and choose **Direct connection** or **Pairing code**, as above. Done: press Home.
   If that fails, use the computer commands below.

Later versions install from **Settings › Updates** on the TV. After an update it shows what's new once, with a short list of
what any updates you skipped brought; a followed
GitHub app shows its release notes before it updates. Updates install one at a time, and the home screen says when one is
still installing.

<details>
<summary><b>Build it yourself instead</b></summary>

<br>

Needs **git**, **JDK 17+**, the **Android SDK** and `adb` ([platform-tools](https://developer.android.com/tools/releases/platform-tools)).
Replace `192.168.1.50` with your TV's IP (Settings › My Fire TV › About › Network).

```powershell
git clone https://github.com/kennethlo321/glass-pro-launcher.git
cd glass-pro-launcher\GP-Launcher\launcher
"sdk.dir=$($env:LOCALAPPDATA -replace '\\','/')/Android/Sdk" | Set-Content local.properties -Encoding ascii
mkdir keystore
keytool -genkeypair -keystore keystore\glass.keystore -alias androiddebugkey -storepass android -keypass android -keyalg RSA -validity 10000 -dname "CN=Glass"
.\gradlew.bat assembleDebug
adb connect 192.168.1.50:5555
adb -s 192.168.1.50:5555 install -r app\build\outputs\apk\debug\app-debug.apk
```

Builds are signed with `keystore/glass.keystore` (kept out of git). Keep it: every build signed with it installs over
the last one and keeps your settings.

</details>

<details>
<summary><b>Self-setup didn't work? Give the permissions from the computer</b></summary>

<br>

Self-setup works without a computer on both port 5555 ("ADB debugging" on Fire TV, "Network debugging" on Android TV)
and Android 11+ / Google TV "Wireless debugging" (6-digit pairing code from the phone page). If you ever prefer to
grant permissions from a computer instead:

```bash
adb -s 192.168.1.50:5555 shell appops set com.glassprolauncher ACCESS_RESTRICTED_SETTINGS allow
adb -s 192.168.1.50:5555 shell settings put secure enabled_accessibility_services com.glassprolauncher/com.glassprolauncher.HomeButtonService
adb -s 192.168.1.50:5555 shell settings put secure accessibility_enabled 1
adb -s 192.168.1.50:5555 shell cmd notification allow_listener com.glassprolauncher/com.glassprolauncher.MediaListener
adb -s 192.168.1.50:5555 shell pm grant com.glassprolauncher android.permission.WRITE_SECURE_SETTINGS
adb -s 192.168.1.50:5555 shell pm grant com.glassprolauncher android.permission.ACCESS_FINE_LOCATION
adb -s 192.168.1.50:5555 shell pm grant com.glassprolauncher android.permission.READ_EXTERNAL_STORAGE  # Android 13+: READ_MEDIA_IMAGES
adb -s 192.168.1.50:5555 shell appops set com.glassprolauncher REQUEST_INSTALL_PACKAGES allow
```

| Permission | Why |
|---|---|
| Allow restricted settings (Android 13+) | Lets the Home button service stay on for sideloaded installs (Google TV often hides this option in Settings) |
| Glass Pro Launcher Home button (accessibility) | Takes over the Home button: Fire OS and Google TV don't let you pick a launcher |
| Notification access | Now Playing reads what other apps are playing |
| Write secure settings | Switches the Home button service back on if Android stops it |
| Location | Shows your Wi-Fi network's name |
| Photos and media | Change Icon reads pictures from Downloads |
| Install apps | Settings › Updates installs new versions of Glass Pro Launcher |
| Usage access (Fire OS 6 only) | Brings Glass Pro Launcher back after Home: Fire OS 6 never runs the Home button service |
| Draw over other apps (Fire OS 6 only) | Covers Amazon's home for the moment after Home, until Glass Pro Launcher is back |
| Dump system state (Fire OS 6 only) | Reads when the remote was last used, to start the screensaver after the idle time |

Settings › ADB Shell shows a green dot once Glass Pro Launcher has them all.

**Setup fails on Fire OS 6?** Fire OS 6 allows one ADB connection at a time. Disconnect anything else using the TV's
ADB (a computer, a phone app like Easy Fire Tools or adbLink, Home Assistant), turn ADB debugging off and on again, then
choose **Settings › ADB Shell › Set up permissions again**. Once the dot is green you can reconnect the others.

</details>

<details>
<summary><b>When the screensaver starts</b></summary>

<br>

Pick the idle time in Glass Pro Launcher's **Settings › Screensaver**. If the TV's own screensaver would start first,
Glass Pro Launcher's starts 5 seconds before it. To use your own time, in **Fire TV Settings › Display & Sounds ›
Screensaver** set **Start Time** to **Never**. *Never* also stops Fire OS sleeping; to keep the usual 15-minute sleep:

```bash
adb -s 192.168.1.50:5555 shell settings put system screen_off_timeout 900000
adb -s 192.168.1.50:5555 shell settings put secure contextual_screen_off_timeout 900000
```

</details>

<details>
<summary><b>Turn off Amazon apps from a computer instead (optional)</b></summary>

<br>

The phone page can do this without a computer: see [Turn off preloaded apps](#-turn-off-preloaded-apps). This repo also
keeps a computer script for Fire TV, from Fire TV Glass:
[`GP-Launcher/debloat.sh`](GP-Launcher/debloat.sh) disables the 39 packages in
[`debloat/disable-list.txt`](GP-Launcher/debloat/disable-list.txt) (read it first). It runs from macOS, Linux or
Git Bash and needs Python. Packages are disabled, not removed.

</details>

## Undo

- **Just for now:** the **System Home** tile opens the stock home.
- **Turn Glass Pro Launcher off:** Settings › Accessibility › Glass Pro Launcher Home button › Off. On Fire OS 6, uninstall
  it, or over ADB: `adb shell appops set com.glassprolauncher GET_USAGE_STATS ignore`.
- **Bring preloaded apps back:** press **Restore all** on the phone page before you uninstall Glass Pro Launcher. If you
  used the computer script: [`firestick-restore.ps1`](firestick-restore.ps1) (Windows) or
  [`GP-Launcher/restore.sh`](GP-Launcher/restore.sh).

<details>
<summary><b>Good to know</b></summary>

<br>

- Tested on a Fire TV Stick 4K Max (2nd gen, Fire OS 8.1). Other Fire TVs (Fire OS 6+) and Android TVs should work
  but are untested.
- Screensavers come from this repository ([`screensaver/ready/`](screensaver/ready)). While one is showing, it can't reach the
  network.
- The koi pond gets your rough location from your IP ([ipwho.is](https://ipwho.is)) and the weather from
  [Open-Meteo](https://open-meteo.com). Offline, it follows the clock.
- Amazon's sponsored rows come from Amazon's servers; with Glass Pro Launcher as your home you just don't see them.
- Switch **ADB debugging** off when you're done, unless you use Settings › ADB Shell.

| Path | What it is |
|---|---|
| [`GP-Launcher/`](GP-Launcher) | The launcher (Java, Gradle) and the debloat, install and restore scripts |
| [`screensaver/nagomi/`](screensaver/nagomi) | The koi pond, adapted for TV ([changes](screensaver/nagomi/GLASS-CHANGES.md)) |
| [`screensaver/savers/`](screensaver/savers) | The other nine screensavers, adapted for TV, each with its licence |
| [`screensaver/ready/`](screensaver/ready) | The ten as the TV downloads them |
| [`CHANGELOG.md`](CHANGELOG.md) · [`RELEASING.md`](RELEASING.md) | What changed, and how a version is built |

</details>

## ☕ Support Glass Pro Launcher

Glass Pro Launcher is free, with no ads and no tracking, and I build it in my own time. If you enjoy it, a coffee helps me keep improving it. Thank you!

<a href="https://buymeacoffee.com/kennethlo1w"><img src="https://cdn.buymeacoffee.com/buttons/v2/default-yellow.png" alt="Buy Me a Coffee" height="50"></a>

## Also by the same author

<table>
<tr>
<td width="112"><a href="https://github.com/kennethlo321/bv-pro"><img src="https://raw.githubusercontent.com/kennethlo321/suboverlay/main/docs/icons/bv-pro.png" alt="BV Pro" width="88"></a></td>
<td><a href="https://github.com/kennethlo321/bv-pro"><b>BV Pro</b></a><br>Bilibili client for Android TV in the same clean glass style.</td>
</tr>
<tr>
<td width="112"><a href="https://github.com/kennethlo321/suboverlay"><img src="https://raw.githubusercontent.com/kennethlo321/suboverlay/main/docs/icons/suboverlay.png" alt="SubOverlay" width="88"></a></td>
<td><a href="https://github.com/kennethlo321/suboverlay"><b>SubOverlay</b></a><br>Zero-delay dual floating subtitles for Android phones, tablets & TVs, including Fire TV.</td>
</tr>
</table>

## Credits and licences

Glass Pro Launcher stands on other people's open-source work. Please go give them a star.

- **[Glass TV](https://github.com/R4maa/glass-tv-launcher)** by [R4maa](https://github.com/R4maa): the version this
  fork started from (1.2.2), with the Now Playing pill, tile moving, the Settings menu, Home handling and the koi pond
  integration. If you like the pond and the Now Playing pill, you can
  [support R4maa on Ko-fi](https://ko-fi.com/rama2019).
- **[Fire TV Glass](https://github.com/ivantrj/firetv-glass-launcher)** by [ivantrj](https://github.com/ivantrj),
  MIT, Copyright (c) 2026 ivantrj ([licence](GP-Launcher/LICENSE)): the original Glass launcher, its design, the
  debloat list and the install and restore scripts. Everything in `GP-Launcher/` started as a fork of it.
- **[nagomi](https://github.com/msk1039/nagomi)** by [Mayank Kadam (msk1039)](https://github.com/msk1039),
  **PolyForm Noncommercial 1.0.0** ([licence](screensaver/nagomi/LICENSE)): the koi pond. The changes made for the TV
  are listed in [GLASS-CHANGES.md](screensaver/nagomi/GLASS-CHANGES.md). The pond may only be
  used for non-commercial purposes. It is no longer part of the app: the TV downloads it when it is chosen.

  Required Notice: Copyright 2026 Mayank Kadam (https://github.com/msk1039)
- **The other nine screensavers**, all MIT, each adapted for TV with its licence inside the file:

  | Screensaver | From | By |
  |---|---|---|
  | Fluid | [WebGL-Fluid-Simulation](https://github.com/PavelDoGreat/WebGL-Fluid-Simulation) | Pavel Dobryakov |
  | 3D Pipes | [pipes](https://github.com/1j01/pipes) | Isaiah Odhner |
  | Digital Rain | [matrix](https://github.com/Rezmason/matrix) | Rezmason |
  | Birds at Dusk, Waves | [vanta](https://github.com/tengbao/vanta) | Teng Bao |
  | Starry Lines | [particles.js](https://github.com/VincentGarreau/particles.js) | Vincent Garreau |
  | Fireworks | [fireworks-js](https://github.com/crashmax-dev/fireworks-js) | Vitalij Ryndin |
  | Flip Clock | [FlipClock](https://github.com/objectivehtml/FlipClock) | Objective HTML |
  | Ocean Sunset | [three.js](https://github.com/mrdoob/three.js) | three.js authors |

  They also use [three.js](https://github.com/mrdoob/three.js), [regl](https://github.com/regl-project/regl) and
  [gl-matrix](https://github.com/toji/gl-matrix) (all MIT).
- **Widget data** comes from public sources that the TV asks directly ([the list](GP-Launcher/launcher/card-sources-1.txt)).
  Each widget's preview names its source. Among them: Hong Kong's DATA.GOV.HK, the Hong Kong Observatory, Transport for London, New Taipei
  City (Open Government Data License), 出典：気象庁 (Japan Meteorological Agency), BMKG, Environment Agency flood data (Open Government
  Licence v3.0), Carbon Intensity API (CC BY 4.0), [Open-Meteo](https://open-meteo.com) (CC BY 4.0), GIOŚ, Nantes Métropole
  and Eurométropole de Strasbourg (Licence Ouverte 2.0), Kandilli Observatory, Alternative.me and openvan.camp.
- **[Stickman](https://github.com/MohamedNofal/stickman)** by [MohamedNofal](https://github.com/MohamedNofal), MIT
  ([licence](GP-Launcher/launcher/app/src/main/java/com/glassprolauncher/adb/LICENSE-stickman.txt)): the on-device
  adb client, the user-space TCP stack and the VPN technique behind ADB without a computer. Also the recommended
  way to debloat a Fire TV.
- **[CleanYourTV](https://github.com/Gathin23/cleanyourtv)** by Gathin23: the inspiration for the debloat list.
- **Outfit** font (the clock's digits), SIL Open Font License ([licence](GP-Launcher/launcher/app/src/main/assets/fonts/OFL.txt)).
- Icons based on Google's **Material Icons**, Apache License 2.0.
- Built by Kenneth together with **[Claude Code](https://claude.com/claude-code)** by Anthropic, which wrote and
  tested much of the code, the translations and this README on a real Fire TV.

<div align="center">
<br>
<sub>Not affiliated with Apple, Amazon or Google. Apple TV is a trademark of Apple Inc.; Fire TV is a trademark of Amazon.com, Inc.; Google TV and Android TV are trademarks of Google LLC.</sub>
</div>
