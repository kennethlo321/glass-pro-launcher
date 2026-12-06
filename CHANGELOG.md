# Changelog

What changed in each version. From 1.3.0 this is a personal fork: versions are built and installed here (see
[RELEASING.md](RELEASING.md)); 1.2.2 and earlier are upstream Glass TV releases.

## 3.2.0 · 2026-12-06

### Added

- **More on the phone page's More tab**, set out from the everyday to the rarely needed:
  - **Language**, with a line saying it's for the home screen and this page.
  - **Screensaver**: when it starts, and **Preview on TV**.
  - **Updates**: the installed version, *Check daily* or *Only when I ask*, **Check now** (the answer shows on the phone
    and the TV), and, when a newer version is waiting, **Install on TV**. The TV still asks you to confirm it.
  - **Backup**, as before.
  - **ADB Shell**: whether the permissions are set up, **Set up permissions** (again), and a command box: type a command
    on the phone and its output appears under it. The first time, the TV asks to allow the VPN and USB debugging.
  - **About**: the version and **Open on GitHub**.
  All in 11 languages. The TV's own Settings menu still has all of them.

### Changed

- The language and screensaver, which shared one "Home screen" card, now have a card each.

## 3.1.0 · 2026-12-06

### Added

- **Live frosted glass on Android 12 and later.** Over a video background the frosted panels now follow the video on
  mid-range TVs too, not only high-end ones: from Android 12 the GPU blurs the frame (`RenderEffect`), so it costs
  almost no CPU and runs at about 30 frames a second. High-end TVs on Android 11 or earlier keep the CPU blur (about 15
  a second), and if the GPU blur can't start, high-end TVs fall back to it. Entry-level TVs keep the blurred first
  frame. The phone page's note says which TVs get it, in all 11 languages.

## 3.0.0 · 2026-12-06

### Added

- **Advanced Settings from your phone.** A **QR** button in the top bar (after Settings). OK shows a QR code and the
  address; scan it on a phone on the same network (Wi-Fi or wired). The page (in all 11 languages) can rename apps, hide them, give them
  your own icon cropped on the phone, set a picture or short video as the background, switch between the plain and
  frosted glass, turn the dock glow on or off, pick the effect resolution on 1440p and 4K screens, pick the language
  and screensaver, and export or import a backup zip. Changes show on the TV straight away. The page carries the
  Glass Pro Launcher icon, so it is easy to spot on the phone.
  - The page is served by a small web server in its own process (`:web`), so trouble there never takes the home
    screen down. It only answers private home-network addresses, needs a fresh 128-bit key from the QR code, lets one
    phone in at a time, shuts after 10 wrong keys and stops after 10 minutes of quiet. **Disconnect** on the TV sends
    the phone away and retires its key.
  - Videos are checked before they are used: format, size, length, HDR and whether the TV can decode them smoothly
    (the first 5 seconds are test-played on the TV's own decoder).
- **Device tiers.** Glass Pro Launcher sorts the TV into Entry, Mid or High from its memory, Android version and 4K
  decoding, then keeps measuring how many frames the home screen draws late. If it keeps struggling the tier drops one
  step and a notice says so; if it runs smoothly for a long time the phone page suggests going up. A tier you pick
  yourself is never changed.
- **Frosted glass.** Panels can show a blurred copy of the background behind them; on High-tier TVs the frost follows a
  video background as it plays.
- **Clear glass.** A third glass style: barely-there panels with a thin edge, so the background shows through. The app
  name, clock, menus and focus frame get a soft shadow so they stay readable on a bright picture; menus and notices turn
  see-through too. It needs no blur, so it is light enough for any TV.
- **Show more of your background.** Two dock options on the phone page, both off unless you turn them on:
  - **Dock size**: a slider from 60% to 100% (steps of 5). A smaller dock also sits a little lower, never closer to the
    TV's edge than the 75% dock; the focus frame and menus follow it.
    Down in the app grid it grows back to full size, so it lines up with the grid tiles.
  - **Fade away when idle**: after 10 seconds without a button press the dock, its app name, the glow and the
    top-bar buttons fade out; only the clock and date stay. It fades from the top bar too, and waits for an open menu
    to close. The next press only brings everything back, so nothing opens or moves by surprise.
- **Safe mode.** Two crashes within a minute (or three within two minutes) set the background aside and return to the
  plain look, with a notice, so a bad setting can't lock you out of your TV.

### Changed

- Settings subtitles say what each item does and spell out the screensaver minutes.
- The app icon and banner show a bigger glass tile (80% of the banner's height).

### Fixed

- Settings files are written whole or not at all (written to a temporary file, synced, then swapped in).
- Half-finished uploads and leftover backup files are cleaned up when the server next starts.
- A huge icon inside an imported backup is scaled down when read instead of crashing the home screen.
- An imported background video or picture is checked like a new upload; a bad one is dropped.
- Opening the app list no longer fails some thumbnails with "busy" when many load at once.
- Malformed requests from the page get a clear "bad request" instead of being half-applied.
- ADB Shell and first-run setup no longer crash on Android 7.1 TVs (the oldest Fire TVs).
- A fresh install on a TV without the Fire TV apps the dock names (Google TV, other Android TVs) no longer shows an
  empty dock: the first apps from the grid move up. A dock you arranged yourself is never changed.
- Changing the TV's display size or density now lays the home screen out again instead of leaving it half-sized.
- On a full disk, renaming or hiding an app from the phone says the TV is out of storage instead of claiming it
  saved; a new icon is written whole or not at all, so the old one is never damaged.
- The crop window for backgrounds no longer shows the word "null" under its hint.
- The phone page no longer calls a 4K TV "1080p": it shows the screen (4K) and the size Android draws apps at
  (1080p on Fire TV), and explains why there is no higher effect resolution to pick.
  The "1080p power saving" choice now only shows on TVs that draw at 1440p or more, where it does something.
- Picking a photo or video on the phone could drop the connection: on a busy TV the low-memory killer stopped the
  page's server. It now runs as a foreground service while open, and a 4K video's first frame is decoded straight
  at the size kept instead of full size.

## 2.2.0 · 2026-12-04

### Added

- **Network and Bluetooth at a glance.** Rest on the Wi-Fi or Bluetooth button for half a second (passing over it
  looks nothing up). Wi-Fi: its name, then band, Wi-Fi standard and signal (`5 GHz | Wi-Fi 6 | Signal 80%`), each
  only if the TV reports it. Ethernet: the link speed where the TV lets it be read. Offline: a red dot. Bluetooth: your
  paired devices, a green dot when connected and a red one when not, lined up on the right. When something can't be
  read (the Wi-Fi name without location access, a device's connection) nothing is shown rather than a guess.
  OK on the buttons still opens the TV's Wi-Fi and Bluetooth settings.

## 2.1.0 · 2026-12-03

### Added

- **Hold OK on an app** to open its menu, same as pressing Menu (☰). A short press still opens the app.

## 2.0.0 · 2026-12-02

### Added

- **11 languages** in Settings › Language: English, 繁體中文, 简体中文, Français, 日本語, 한국어, Deutsch, Español,
  Português (Brasil), Italiano, Русский.
- **Sets itself up, no computer.** Accept the VPN request and tick **Always allow** once. **Settings › ADB Shell**
  runs any adb command on the TV (green dot = all set). Based on [Stickman](https://github.com/MohamedNofal/stickman).

### Changed

- **Top bar:** Now Playing (only while something plays), then Wi-Fi, Bluetooth, Shortcuts (🔗) and Settings.
- **Tile menu:** App Info, Move, Hide, More › (Rename, Change Icon, Add to Shortcuts).
- **System Home** tile opens the TV's own home screen, on Fire TV, Google TV and other Android TVs.
- Shortcuts start empty.
- APK is now about 1.3 MB.

### Removed

- The Cast tile and the greeting above the clock.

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
