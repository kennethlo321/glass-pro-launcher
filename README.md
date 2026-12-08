<div align="center">

<img src="docs/banner.png" alt="Glass Pro Launcher icon" width="360">

# Glass Pro Launcher

### The Apple TV feel, on your Android TV / Fire TV.

A calm, minimal home screen in the style of Apple TV, for Fire TV and Android TV.
No ads, no clutter, no computer needed.

**English** · [繁體中文](README.zh-TW.md) · [简体中文](README.zh-CN.md) · [日本語](README.ja.md) · [한국어](README.ko.md) · [Français](README.fr.md)

<sub>Built on [Glass TV](https://github.com/R4maa/glass-tv-launcher) and [Fire TV Glass](https://github.com/ivantrj/firetv-glass-launcher) · [credits](#credits-and-licences)</sub>

[![Fire TV](https://img.shields.io/badge/Fire_TV-Stick-FF9900?style=flat-square)](#get-it)
[![Android TV](https://img.shields.io/badge/Android_TV-7.1%2B-3DDC84?style=flat-square&logo=android&logoColor=white)](#get-it)
[![No root](https://img.shields.io/badge/root-not_needed-blue?style=flat-square)](#undo)
[![No computer](https://img.shields.io/badge/after_install-no_computer_needed-8A2BE2?style=flat-square)](#why-glass-pro-launcher)

<br>

<img src="docs/home.jpg" alt="Glass Pro Launcher home screen: clock and date, Now Playing and round buttons in the top bar, the app dock" width="900">

</div>

## Why Glass Pro Launcher

<table>
  <tr>
    <td width="50%" valign="top">
      <h3>✨ Apple TV-style, clean</h3>
      Big glassy tiles, a quiet dock and a clock. No sponsored rows, no ads, nothing to scroll past.
      Scroll down for every app in a tidy grid.
    </td>
    <td width="50%" valign="top"><img src="docs/all-apps.jpg" alt="Every app in a grid under the dock"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>💻 No computer, no adb</h3>
      Glass Pro Launcher sets up its own permissions on the TV. Tick <b>Always allow</b> once and you're done:
      <b>Settings › ADB Shell</b> shows a green dot, and you can run adb commands right there.
      <br><br>
      🟢 <b>Green:</b> all set (Home button, Now Playing, settings permission).<br>
      🔴 <b>Red:</b> something's missing, e.g. after a reinstall. Open <b>ADB Shell › Set up permissions again</b>.<br>
      <sub>The dot is checked each time you open Settings.</sub>
      <br><br>
      <sub>To do it, Glass Pro Launcher turns on a VPN only while setup runs (just to reach the TV's own adb, no traffic leaves the
      TV) and switches it off straight after; it never stays on. If setup fails on your TV, give the permissions
      <a href="#get-it">from a computer</a> instead.</sub>
    </td>
    <td valign="top"><img src="docs/settings.jpg" alt="Settings menu with a green dot next to ADB Shell"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>🎵 Now Playing</h3>
      What's playing, with album art, in the top bar. Select opens the app, Menu plays or pauses.
      Nothing playing? It steps aside.
    </td>
    <td valign="top"><img src="docs/now-playing.jpg" alt="Now Playing showing a song and its album art, beside the round buttons"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>📶 Network and Bluetooth at a glance</h3>
      Rest on the Wi-Fi or Bluetooth button for half a second. Wi-Fi shows its name, band, Wi-Fi standard and signal (e.g. <i>5 GHz | Wi-Fi 6 | Signal 80%</i>); Ethernet and Offline show too. Bluetooth lists your paired devices: 🟢 connected, 🔴 not. Move on and it's gone; OK still opens the TV's settings.
    </td>
    <td valign="top"><img src="docs/status.jpg" alt="Ethernet and Bluetooth status under the top-bar buttons"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>🙈 Hide any app</h3>
      Preloaded junk you never open? Press Menu on it (or hold OK) and <b>Hide</b>. Settings › Hidden Apps brings it back.
    </td>
    <td valign="top"><img src="docs/app-menu.jpg" alt="An app's menu: App Info, Move, Hide, More"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>↔️ Your order</h3>
      <b>Move</b> any app along the dock or into the grid with the arrows.
    </td>
    <td valign="top"><img src="docs/move.jpg" alt="Moving an app, with the arrows hint at the bottom"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>🎨 Your icons, your names</h3>
      <b>Rename</b> any app and give it your own icon, straight from the Downloads folder.
    </td>
    <td valign="top"><img src="docs/customize.jpg" alt="More menu: Rename, Change Icon, Add to Shortcuts"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>🔗 Shortcuts</h3>
      Apps you don't want on your home screen but still need now and then (a file sender, a cleaner, a VPN): add them
      to <b>Shortcuts</b>, hide their tiles, and they wait behind the 🔗 button in the top bar.
    </td>
    <td valign="top"><img src="docs/shortcuts.jpg" alt="The Shortcuts menu under the link button"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>🌏 Eleven languages</h3>
      English, 繁體中文, 简体中文, Français, 日本語, 한국어, Deutsch, Español, Português (Brasil), Italiano and Русский,
      picked in Settings › Language, whatever the TV is set to.
    </td>
    <td valign="top"><img src="docs/language.jpg" alt="The Language menu"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>🎏 A koi pond screensaver</h3>
      It follows the real sky where you are: sun, sunset, mist, rain and night. Pick when it starts in
      Settings › Screensaver.
    </td>
    <td valign="top"><img src="docs/pond.jpg" alt="The koi pond screensaver at night"></td>
  </tr>
  <tr>
    <td colspan="2" valign="top">
      <h3>🎬 Your own picture or video behind your apps</h3>
      Pick a photo or a short video on your phone and it becomes the home screen's background. Videos are test-played
      on your TV first, so only ones it can play smoothly are used. Turn on <b>Fade away when idle</b>: after 10 seconds
      without a button press the dock and the top-bar buttons fade out and only the clock stays; the next press just
      brings them back.
      <br><br>
      <img src="docs/live-background.gif" alt="A video of a cat as the background: the dock and buttons fade away, leaving the clock, then come back" width="640">
    </td>
  </tr>
  <tr>
    <td valign="top">
      <h3>🪟 Clear glass, a smaller dock</h3>
      Three glass styles: <b>Basic</b>, <b>Frosted</b> (panels blur what's behind them) and <b>Clear</b> (barely-there
      panels; text and the focus frame get a soft shadow so they stay readable). Over a video, frosted glass follows it live on high-end TVs, and on mid-range ones with Android 12 or later (the GPU does the blur). Set the dock anywhere from 60% to 100%
      to show more of your picture; in the app grid it grows back to full size.
    </td>
    <td valign="top"><img src="docs/clear-glass.jpg" alt="Clear glass and a smaller dock over a video background"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>📱 Advanced Settings from your phone</h3>
      Press OK on the <b>QR</b> button in the top bar and scan it. A page opens on your phone (same home network, nothing
      leaves your home): rename apps, crop your own icons, pick a picture or a short video as the background, turn on
      frosted or clear glass and the dock glow, make the dock smaller or let it fade away when idle, back up everything to a file and restore it on another TV. The <b>More</b> tab also has the screensaver (with a preview on the TV), updates, an ADB Shell where you type commands on your phone and read what they print, and a link to this page on GitHub. The TV changes as you
      tap. Glass Pro Launcher measures how smoothly your TV draws and keeps the heavy effects for TVs that can take them;
      if a change ever makes it crash, it starts once in safe mode with the plain look.
    </td>
    <td valign="top"><img src="docs/phone-settings.jpg" alt="The phone page's Display tab: glass style, dock size slider, fade when idle" width="400"></td>
  </tr>
  <tr>
    <td colspan="2" valign="top">
      <h3>🪶 Open source and tiny</h3>
      About <b>1.5 MB</b>, plain Java, no trackers and no ads. Every line is here to read, build and change.
    </td>
  </tr>
</table>

**Also:** 🏠 Home always opens Glass Pro Launcher · ⬆️ updates itself from GitHub · 🛠️ run adb commands on the TV

## Get it

1. **On the TV:** Settings › My Fire TV › About, click the name 7 times. In Developer Options turn on
   **ADB debugging** (Glass Pro Launcher uses it to set itself up) and **Install unknown apps** for Downloader.
2. **Install the APK.** Get **Downloader** from the Appstore and open this address in it:

   ```
   https://github.com/kennethlo321/glass-pro-launcher/releases/latest/download/GlassProLauncher.apk
   ```

   Or download it from [Releases](https://github.com/kennethlo321/glass-pro-launcher/releases/latest) on a computer and
   `adb install` it.
3. **Open Glass Pro Launcher**, accept the VPN request (it only lasts while setup runs) and tick **Always allow**. Done: press Home.
   If that fails, use the computer commands below.

Later versions install from **Settings › Updates** on the TV.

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

Self-setup needs adb on port 5555 ("ADB debugging" on Fire TV, "Network debugging" on many Android TVs). Newer
Google TVs with only "Wireless debugging" need this instead:

```bash
adb -s 192.168.1.50:5555 shell settings put secure enabled_accessibility_services com.glassprolauncher/com.glassprolauncher.HomeButtonService
adb -s 192.168.1.50:5555 shell settings put secure accessibility_enabled 1
adb -s 192.168.1.50:5555 shell cmd notification allow_listener com.glassprolauncher/com.glassprolauncher.MediaListener
adb -s 192.168.1.50:5555 shell pm grant com.glassprolauncher android.permission.WRITE_SECURE_SETTINGS
adb -s 192.168.1.50:5555 shell pm grant com.glassprolauncher android.permission.ACCESS_FINE_LOCATION
adb -s 192.168.1.50:5555 shell pm grant com.glassprolauncher android.permission.READ_EXTERNAL_STORAGE
adb -s 192.168.1.50:5555 shell appops set com.glassprolauncher REQUEST_INSTALL_PACKAGES allow
```

| Permission | Why |
|---|---|
| Glass Pro Launcher Home button (accessibility) | Takes over the Home button: Fire OS and Google TV don't let you pick a launcher |
| Notification access | Now Playing reads what other apps are playing |
| Write secure settings | Switches the Home button service back on if Android stops it |
| Location | Shows your Wi-Fi network's name |
| Photos and media | Change Icon reads pictures from Downloads |
| Install apps | Settings › Update installs new versions of Glass Pro Launcher |

Settings › ADB Shell shows a green dot once Glass Pro Launcher has them all.

</details>

<details>
<summary><b>Use the koi pond as your screensaver</b></summary>

<br>

In **Fire TV Settings › Display & Sounds › Screensaver**, set **Start Time** to **Never**, then pick the idle time in
Glass Pro Launcher's **Settings › Screensaver**. *Never* also stops Fire OS sleeping; to keep the usual 15-minute sleep:

```bash
adb -s 192.168.1.50:5555 shell settings put system screen_off_timeout 900000
adb -s 192.168.1.50:5555 shell settings put secure contextual_screen_off_timeout 900000
```

</details>

<details>
<summary><b>Debloat Amazon (optional, not part of the app)</b></summary>

<br>

Glass Pro Launcher doesn't remove anything. On a Fire TV the easy way is [Stickman](https://github.com/MohamedNofal/stickman),
right on the TV. This repo also keeps a computer script from Fire TV Glass:
[`GP-Launcher/debloat.sh`](GP-Launcher/debloat.sh) disables the 39 packages in
[`debloat/disable-list.txt`](GP-Launcher/debloat/disable-list.txt) (read it first). It runs from macOS, Linux or
Git Bash and needs Python. Packages are disabled, not removed.

</details>

## Undo

- **Just for now:** the **System Home** tile opens the stock home.
- **Turn Glass Pro Launcher off:** Settings › Accessibility › Glass Pro Launcher Home button › Off.
- **Undo a debloat:** [`firestick-restore.ps1`](firestick-restore.ps1) (Windows) or
  [`GP-Launcher/restore.sh`](GP-Launcher/restore.sh).

<details>
<summary><b>Good to know</b></summary>

<br>

- Tested on a Fire TV Stick 4K Max (2nd gen, Fire OS 8.1). Other Fire TVs (Fire OS 6+) and Android TVs should work
  but are untested.
- The pond gets your rough location from your IP ([ipwho.is](https://ipwho.is)) and the weather from
  [Open-Meteo](https://open-meteo.com). Offline, it follows the clock.
- Amazon's sponsored rows come from Amazon's servers; with Glass Pro Launcher as your home you just don't see them.
- Switch **ADB debugging** off when you're done, unless you use Settings › ADB Shell.

| Path | What it is |
|---|---|
| [`GP-Launcher/`](GP-Launcher) | The launcher (Java, Gradle) and the debloat, install and restore scripts |
| [`screensaver/nagomi/`](screensaver/nagomi) | The koi pond, adapted for TV ([changes](screensaver/nagomi/GLASS-CHANGES.md)) |
| [`CHANGELOG.md`](CHANGELOG.md) · [`RELEASING.md`](RELEASING.md) | What changed, and how a version is built |

</details>

## Also try: BV Pro

<a href="https://github.com/kennethlo321/bv-pro"><img src="https://raw.githubusercontent.com/kennethlo321/bv-pro/master/icon.png" alt="BV Pro" width="120"></a>

[BV Pro](https://github.com/kennethlo321/bv-pro) is a bilibili client for Android TV by the same author, in the same glass style, with steadier
playback and a daily update check.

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
  are listed in [GLASS-CHANGES.md](screensaver/nagomi/GLASS-CHANGES.md). The pond, and any build that includes it,
  may only be used for non-commercial purposes.

  Required Notice: Copyright 2026 Mayank Kadam (https://github.com/msk1039)
- **[Stickman](https://github.com/MohamedNofal/stickman)** by [MohamedNofal](https://github.com/MohamedNofal), MIT
  ([licence](GP-Launcher/launcher/app/src/main/java/com/glassprolauncher/adb/LICENSE-stickman.txt)): the on-device
  adb client, the user-space TCP stack and the VPN technique behind ADB without a computer. Also the recommended
  way to debloat a Fire TV.
- **[CleanYourTV](https://github.com/Gathin23/cleanyourtv)** by Gathin23: the inspiration for the debloat list.
- **Outfit** font, SIL Open Font License ([licence](GP-Launcher/launcher/app/src/main/assets/fonts/OFL.txt)).
- Icons based on Google's **Material Icons**, Apache License 2.0.
- Built by Kenneth together with **[Claude Code](https://claude.com/claude-code)** by Anthropic, which wrote and
  tested much of the code, the translations and this README on a real Fire TV.

<div align="center">
<br>
<sub>Not affiliated with Apple, Amazon or Google. Apple TV is a trademark of Apple Inc.; Fire TV is a trademark of Amazon.com, Inc.; Google TV and Android TV are trademarks of Google LLC.</sub>
</div>
