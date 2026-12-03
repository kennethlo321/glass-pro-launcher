# Changelog

What changed in each version. From 1.3.0 this is a personal fork: versions are built and installed here (see
[RELEASING.md](RELEASING.md)); 1.2.2 and earlier are upstream Glass TV releases.

## 2.0.0 · 2026-12-02

### Added

- **Languages:** Settings › **Language ›** (above Screensaver) switches Glass Pro Launcher to 繁體中文, 简体中文, Français, 日本語, 한국어,
  Deutsch, Español, Português (Brasil), Italiano or Русский, six to a page. English is the default, whatever the TV's own language is. Apps' names stay as each app gives them.
  The date under the clock follows it too (weekday and month names, and their order).
- **ADB without a computer.** The first time Glass Pro Launcher opens it sets itself up: accept the TV's VPN request, then tick
  **Always allow** on "Allow USB debugging?", and Glass Pro Launcher gives itself the Home button service, Now Playing and its
  permissions. **Settings › ADB Shell ›** does that again, or runs any command and shows what it printed. Fire OS
  refuses adb connections from the TV itself, so the commands go through a VPN that routes only one made-up address
  and closes when they end. The connection code comes from [Stickman](https://github.com/MohamedNofal/stickman) (MIT).
  ADB debugging has to stay on in Fire TV's Developer options.
  The ADB Shell row shows a green dot once Glass Pro Launcher has everything (however it got it) and a red one until then.
- **Updates are back,** from this project's own GitHub releases ([kennethlo321/glass-pro-launcher](https://github.com/kennethlo321/glass-pro-launcher)).
  Glass Pro Launcher checks once a day; when a newer version is out, a blue dot sits on the Settings button and **Settings ›
  Update to Glass Pro Launcher x.y.z** installs it after the TV asks you to confirm. **Settings › Updates ›** turns the daily
  check off or checks now. Self-setup now also lets Glass Pro Launcher install its own updates.

### Changed

- **A new app: Glass Pro Launcher, package `com.glassprolauncher`.** It installs next to the old Glass
  (`com.ivantrj.glasslauncher`) instead of over it, so the Home button service, Now Playing access and the other
  permissions have to be given to it once (see the README), and the old Glass uninstalled.
- A tile's Menu (☰) is shorter: **App Info**, **Move**, **Hide** and **More ›**; **Rename**, **Change Icon ›** and
  **Add to Shortcuts** moved into **More ›**. Back in **More ›** returns to the tile's menu.
- The tile menu opens beside the tile when it fits neither under nor over it.
- Settings: **FireTV Settings** is now **System Settings**.
- The greeting above the clock is gone, and the clock now sits level with the pills on the right.
- The **Fire TV Home** tile is now **System Home**: it opens the TV's own home screen on any Android TV (Amazon's
  on a Fire TV; Google TV or the maker's launcher elsewhere). Home brings Glass Pro Launcher back.
- **Google TV and other Android TVs:** their stock launcher can't be switched off without adb either, so Glass Pro Launcher now
  treats it like Amazon's: Home opens Glass Pro Launcher, and when the stock home screen comes up anyway Glass Pro Launcher comes back on top.
- **Top bar:** Now Playing, then four round icon-only buttons: network (Wi-Fi, Ethernet or offline), **Bluetooth**
  (on / off; Select opens the TV's Bluetooth page), **Shortcuts** (🔗) and **Settings**. The apps added with a tile's
  Menu › More › **Add to Shortcuts** (was Add to Settings) now live under Shortcuts instead of in the Settings menu.
  Shortcuts start empty: Stickman and LANDrop are no longer added by default (ones you already have stay).
- **Now Playing** only shows while something plays or is paused (it used to offer "Open Spotify").
- **Smaller:** the APK is about 1.3 MB.

### Removed

- The **Cast** tile. Mirroring still works from the TV's own settings, and the screensaver still stays off while a
  phone or laptop is mirrored.
- The unused Inputs / Live TV code.

## 1.5.0 · 2026-12-02

### Added

- **Your own name and icon for any tile.** A tile's Menu (☰) › **More ›** has **Rename** and **Change Icon ›**. Change Icon lists
  the pictures in the TV's Downloads folder (PNG, JPG, WebP), with a preview of each. A wide picture fills the tile
  like a TV banner; a square one sits in the middle like an icon. Glass keeps its own shrunk copy, so the picture can be
  deleted from Downloads afterwards. **Original name** and **Original icon** put the app's own back. The first time,
  the TV asks to let Glass read photos and media.
- **Any app in the Settings menu.** **More ›** also has **Add to Settings** / **Remove from Settings**; added
  apps sit under **System Settings**. Stickman and LANDrop are there to start with and can be removed the same way.

### Changed

- The app is now called **Glass Launcher Pro** (Glass Pro Launcher from 2.0.0), with a new banner: a glass tile with **Glass** and a **PRO** badge.
  Its package name is unchanged, so it installs over the old Glass and keeps everything.

## 1.4.0 · 2026-12-02

### Added

- **The network pill's icon follows the connection:** an Ethernet port on a wired connection, the Wi-Fi fan on Wi-Fi,
  and a struck-through Wi-Fi fan with **Offline** when there's no network. It switches by itself when the cable is
  plugged in or pulled out.

## 1.3.0 · 2026-12-02

### Added

- **App shortcuts in the Settings menu:** **Stickman** and **LANDrop**, right under **FireTV Settings**, open those apps
  in one click (a notice says so if one isn't installed).

### Changed

- **No more updates from upstream.** Settings › Updates, the "Update to Glass" row, the **Settings · Update** badge,
  the daily GitHub check and the "Updated to Glass" notice are gone, along with the permission to install APKs.
  `install.sh` no longer asks about update checks.
- Menu labels: **FireTV Settings** and **Hidden Apps**.
- Every build is signed with one fixed key kept in the project (`keystore/glass.keystore`), and the build finds JDK 21
  and the Android SDK by itself.

### Fixed

- **With exactly four rows of apps in the grid, the highlight sat away from the focused tile** and stayed there. Glass
  kept its own running count of how far the grid had scrolled, and that count could drift from the real position; with
  four rows the drift never corrected itself. Glass now reads the real scroll position from the grid every time.

### Faster

- Installing or updating an app reloads the home screen once instead of three or four times (Fire OS sends several
  broadcasts per app, and updates apps in batches).
- Loading apps reads the hidden-apps list once instead of three times.
- The Home button service remembers which windows are app screens instead of asking the system on every screen change.

## 1.2.2 · 2026-11-17

### Fixed

- **The 1.2.1 fix now works for everyone, with no extra permission.** Fire OS only stopped Glass during a web engine
  update because the koi pond's web view ran inside Glass itself. The pond now runs separately, so the update closes
  only the pond (if it's open) and the Glass Home button keeps working. You don't need to run anything after updating.
  The `adb shell pm grant` command from 1.2.1 is now optional: it lets Glass recover if the service is ever stopped
  some other way.
- Glass uses less memory while you're browsing, because the pond's web engine is no longer loaded into it.

## 1.2.1 · 2026-11-17

### Fixed

- **Turning the TV on showed Amazon's home instead of Glass, and Home didn't bring Glass back.** When Fire OS updates
  its built-in web browser engine (it does this overnight, by itself), it stops every app that uses it, Glass
  included. Android then treats the Glass Home button service as crashed and never starts it again. Glass now switches
  the service back on by itself a few seconds later, and opens if Amazon's home is on screen at that moment or the next
  time the TV comes on. If you switched the service off yourself, Glass leaves it off.

  This needs one new permission, which an update can't grant. Run this once (`install.sh` now does it for new
  installs):

  ```bash
  adb shell pm grant com.ivantrj.glasslauncher android.permission.WRITE_SECURE_SETTINGS
  ```

  Without it, Glass works as before. If Home stops opening Glass, switch **Fire TV Settings › Accessibility › Glass
  Home button** off and on again.

## 1.2.0 · 2026-11-09

### Added

- **Cast tile.** One click opens Fire TV's screen-mirroring receiver, so a phone or laptop can mirror to the TV
  without digging through Amazon's menus (Samsung: Smart View; Windows 11: `Win+K`). The tile only appears on devices
  that have the receiver. For iPhones, install an AirPlay receiver app such as AirScreen; the Cast tile's menu (☰)
  opens it.
- The koi pond screensaver stays off while a phone or laptop is being mirrored.

### Changed

- `debloat.sh` no longer disables Miracast screen mirroring, because the Cast tile uses it.

## 1.1.2 · 2026-11-03

### Added

- **Fire OS 6 support (experimental).** Glass now installs on Fire OS 6 sticks (Android 7.1). It's untested on real
  Fire OS 6 hardware, so please [open an issue](https://github.com/R4maa/glass-tv-launcher/issues) and say what works.
  On Fire OS 6 the Outfit font shows at one weight, with bold where Glass uses heavier text.

## 1.1.1 · 2026-10-25

### Fixed

- After Glass updated itself, the TV showed Amazon's home instead of Glass until you pressed Home. Glass now opens
  again by itself as soon as the update is installed, starting with this one.
- Turning the TV on sometimes left it on Amazon's home. After the stick restarts (Fire OS updates, a power cut), Glass's
  Home button service and Amazon's home start at the same moment, and when Amazon's home got there first nothing
  switched it to Glass. Glass now opens itself at start-up, and also whenever the screen comes on with Amazon's home
  still showing.

## 1.1.0 · 2026-10-25

The first release with a ready-made APK, so you no longer need to build Glass yourself.

> [!IMPORTANT]
> **Installed Glass before this release?** Your copy was built on your own computer and signed with your own key, so
> Android won't let the release replace it. Uninstall it once
> (`adb -s 192.168.1.50:5555 uninstall com.ivantrj.glasslauncher`, with your stick's IP), then follow the
> [Manual setup](https://github.com/R4maa/glass-tv-launcher#manual-setup) from step 1. Your dock order and Glass
> settings start fresh. Every update after this one installs over the top.

### Added

- **Updates.** Glass checks GitHub once a day for a newer release. When there is one, the Settings pill reads
  **Settings · Update**, and **Settings › Update to Glass x.y.z** installs it after your TV asks you to confirm.
  **Settings › Updates** turns the daily check off or runs one now; with it off, Glass only looks when you choose
  **Check now**. Setup offers to turn the check off.
- Releases are signed with the project's own key, so later versions install over this one.

### Fixed

- After you opened the **Fire TV Home** tile, the Home button and switching the TV on could keep showing Amazon's home
  instead of Glass. Opening any other app or Fire TV Settings now brings Home back to Glass.

### Already in Glass

Everything from before releases began: the Home button opens Glass, the Fire TV Home tile, the Now Playing pill,
rearranging tiles, the Settings menu, and the koi pond screensaver (real time of day and weather, plus a Koi Pond tile to
start it any time). Glass also installs on Fire OS 7 (Android 9), though it hasn't been tried on a real Fire OS 7 stick
yet; see [Compatibility](https://github.com/R4maa/glass-tv-launcher#compatibility).
