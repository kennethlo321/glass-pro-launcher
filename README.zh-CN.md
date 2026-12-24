<div align="center">

<img src="docs/banner.png" alt="Glass Pro Launcher 图标" width="360">

# Glass Pro Launcher

### 在 Fire TV 上，享受 Apple TV 的感觉。

简洁的 Apple TV 风格电视桌面，适用于 Fire TV 和 Android TV。
没有广告，没有杂乱，不需要电脑。

[English](README.md) · [繁體中文](README.zh-TW.md) · **简体中文** · [日本語](README.ja.md) · [한국어](README.ko.md) · [Français](README.fr.md)

<br>

https://github.com/user-attachments/assets/b48f2536-5b4a-4bda-ad3d-6344dcc808ce

</div>

## 特色

<table>
  <tr>
    <td colspan="2" valign="top">
      <h3>💻 全程设置，不需要电脑</h3>
      现已完整支持 <b>Android 7 至最新版本（不限 Fire TV、Google TV、Android TV）</b>：同时支持直接连接（port 5555）和 Android 11+ 无线调试 6 位配对码，设置权限和执行 ADB 命令都无需电脑。<b>设置 › ADB Shell</b> 亮绿灯 🟢 即完成。在 Android 13 及以上，更新可能令主页键失效：以配对码设置的电视会自动修复，或提示你立即修复。
      <br><br>
      <sub>直接连接仅在设置期间临时开启本地 VPN，数据不会离开电视；无线调试配对后直接通过加密 TLS 执行，无需 VPN。如果失败，也可以<a href="README.md#get-it">用电脑设置权限</a>。</sub>
      <br><br>
      <img src="docs/settings-5.2.jpg" alt="设置菜单，ADB Shell 旁边有绿点" width="560"> <img src="docs/phone-setup-5.2.jpg" alt="手机页上的直接连接和配对码连接" width="174">
    </td>
  </tr>
  <tr>
    <td colspan="2" valign="top">
      <h3>🪶 只有 839 KB</h3>
      比手机里大部分照片还小：下载快，也几乎不占用电视的存储空间。开源，没有追踪，没有广告。
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <h3>✨ 像 Apple TV 一样简洁</h3>
      大玻璃图块、安静的 Dock 和时钟。没有推广内容，没有广告。按下，所有应用整齐排列。
    </td>
    <td width="50%" valign="top"><img src="docs/home-5.2.jpg" alt="主屏幕：大时钟、圆形按钮和玻璃 Dock"><br><br><img src="docs/all-apps-5.2.jpg" alt="Dock 下面的所有应用"></td>
  </tr>
  <tr>
    <td colspan="2" valign="top">
      <h3>🎬 用你自己的视频做背景</h3>
      在手机选一张照片或一段短视频（最高 4K），就会变成主界面背景。每段视频都会先在电视试播，只用播得流畅的。放下遥控器一会儿，Dock 会淡出，只留下时钟和你的视频；按任意按钮就回来。
      <br><br>
      <img src="docs/live-background-5.2.gif" alt="视频做背景：Dock 和按钮淡出，只剩时钟" width="640">
    </td>
  </tr>
  <tr>
    <td colspan="2" valign="top">
      <h3>🪟 真正的玻璃</h3>
      <b>毛玻璃</b>实时模糊你的视频，<b>透明玻璃</b>让背景透出来。可以保留大时钟，或者用<b>精简模式</b>：时间变成一颗小玻璃胶囊，一移上去就弹出按钮，可放左边或右边，播歌时会伸长显示歌名。菜单和焦点框移动时都会轻轻弹动。
      <br><br>
      下图从上到下是基本、毛玻璃和透明玻璃：边缘会反光，下方有柔和阴影，边缘像真玻璃一样折射背景。把“画面效果”设为“画质”就能看到全部效果。
      <br><br>
      <img src="docs/glass-5.2.jpg" alt="基本、毛玻璃和透明玻璃的 Dock" width="640">
      <br><br>
      <img src="docs/glass-menus-5.2.jpg" alt="毛玻璃的应用菜单和网络状态" width="640">
    </td>
  </tr>
  <tr>
    <td valign="top">
      <h3>📱 用手机设置</h3>
      用手机扫描电视上的 <b>QR</b> 按钮，就可以：
      <ul>
        <li>更换背景、玻璃、Dock 和图标</li>
        <li>拖动应用来排序，也可以移入或移出 Dock</li>
        <li>备份设置，并在另一台电视恢复</li>
      </ul>
      全部只在你家的网络内进行。
    </td>
    <td valign="top"><img src="docs/phone-background-5.2.jpg" alt="在手机页选择背景" width="180"> <img src="docs/phone-reorder-5.2.jpg" alt="在手机页拖动应用来排序" width="180"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>📦 用手机安装和更新应用</h3>
      <b>Push APK</b>：在手机上选一个 .apk、.apks 或 .xapk，电视就会安装。不用 Downloader，不用 USB。
      <br><br>
      <b>GitHub 订阅</b>：把应用关联到它的 GitHub 页面，就会自动保持最新，连不会自己更新的应用也可以。
    </td>
    <td valign="top"><img src="docs/phone-more-5.2.jpg" alt="手机页上的 Push APK 和 GitHub 订阅" width="400"></td>
  </tr>
  <tr>
    <td colspan="2" valign="top">
      <h3>🎮 主屏幕直接切换 HDMI 输入</h3>
      直接从主屏幕切换到接在电视上的游戏机或机顶盒，按<b>返回键</b>或<b>主页键</b>即可返回。在手机页面的<b>更多 › HDMI 输入</b>，可选择替换 Wi-Fi、蓝牙或快捷方式按钮，并为每个输入改名或隐藏。适用于有 HDMI 接口，且允许其他应用显示输入的电视；电视盒和电视棒没有 HDMI 输入，因此不会出现此选项。
      <br><br>
      <img src="docs/hdmi-5.2.jpg" alt="主屏幕的 HDMI 菜单，第一个输入命名为 Nintendo Switch" width="560"> <img src="docs/phone-inputs-5.2.jpg" alt="在手机页为 HDMI 输入改名或隐藏" width="155">
    </td>
  </tr>
  <tr>
    <td valign="top">
      <h3>🎨 随你喜欢</h3>
      在任何应用上按 Menu，就可以<b>移动</b>、<b>隐藏</b>、<b>改名</b>或换上自己的<b>图标</b>。偶尔才用的应用可放进 🔗 按钮后面的<b>快捷方式</b>。
    </td>
    <td valign="top"><img src="docs/app-menu-5.2.jpg" alt="紧贴应用的菜单：应用信息、移动、隐藏、重命名，往下还有更多"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>🎏 锦鲤池屏保</h3>
      锦鲤池跟着你所在地的真实天空变化：晴天、日落、雾、雨和夜晚。
    </td>
    <td valign="top"><img src="docs/pond-5.2.jpg" alt="雨夜的锦鲤池屏保"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>🌏 11 种语言</h3>
      English, 繁體中文, 简体中文, Français, 日本語, 한국어, Deutsch, Español, Português (Brasil), Italiano, Русский，不受电视语言影响。
    </td>
    <td valign="top"><img src="docs/language-5.2.jpg" alt="语言菜单"></td>
  </tr>
</table>

**另外：** 🎵 顶栏显示正在播放（太长的歌名会滚动一次显示全部；主画面上遥控器的快退 / 快进可切上一首 / 下一首） · 📶 一眼看到 Wi-Fi、以太网和蓝牙状态 · 🏠 主页键永远回到 Glass Pro Launcher 的 Dock 第一个应用程序，Fire OS 6 也可以 · 🆕 每次更新后显示更新内容，并简要列出之前跳过的更新 · ⬆️ 从 GitHub 自动更新 · 🛡️ 设置出问题时自动改用安全外观

## 🔐 首次启动：Glass Pro Launcher 需要的权限

感谢你支持 Glass Pro Launcher！

**两种设置方式**（首次启动的窗口会逐步说明）

- **直接连接**（Fire TV，或已开放 port 5555 的 Android TV）：开启 **ADB 调试**，选“直接连接”，接着会出现两个提示：
  1. **连接请求（VPN）：** 仅使用一次，用来连接电视本身的 ADB，不经过任何服务器，设置完成后自动关闭。
  2. **"允许 USB 调试吗？"：** 请勾选"一律允许"，再按"确定"。
- **配对码连接**（Google TV，或支持配对码的 Android TV）：开启**无线调试**，选“配对码连接”，用手机扫描 QR Code，再输入 6 位数字。不会出现 VPN 请求。

**将会开启的权限**（全程在电视上完成，不需要电脑）

- `WRITE_SECURE_SETTINGS`：让主页键服务保持开启
- `ACCESS_FINE_LOCATION`：读取 Wi-Fi 名称（不会读取你的位置）
- `READ_EXTERNAL_STORAGE` / `READ_MEDIA_IMAGES` (Android 13+)："更换图标"时选择照片
- `REQUEST_INSTALL_PACKAGES`：在应用程序内直接安装更新
- 通知使用权："正在播放"显示歌曲信息并控制播放
- 无障碍服务：按主页键回到 Glass Pro Launcher，并检测闲置时间以显示锦鲤池
- `BLUETOOTH_CONNECT`（Android 12 及以上）：蓝牙按钮显示开关状态
- `ACCESS_RESTRICTED_SETTINGS`（Android 13 及以上）：让侧载安装的主页键服务保持开启（Google TV 通常隐藏了手动“允许受限制的设置”选项）
- `GET_USAGE_STATS`、`SYSTEM_ALERT_WINDOW`、`DUMP`（仅 Fire OS 6）：Fire OS 6 不支持主页键服务，改用这些权限代替，并检测闲置时间以显示锦鲤池

**ADB Shell 绿灯**

设置完成后，设置 › ADB Shell 会显示绿灯。若关闭了无障碍服务或通知使用权、Fire OS 大版本更新，或重新安装应用程序，就会变成红灯；到设置 › ADB Shell › 重新设置权限即可恢复。

## 安装

1. **在电视上：** 设置 › My Fire TV › About，连按名称 7 次。在 Developer Options 开启 **ADB debugging** 和
   Downloader 的 **Install unknown apps**。
   Google TV / Android TV：设置 › 系统 › 关于，在 **Android TV 操作系统版本**上连按确定 7 下。
2. **安装 APK：** 从 Appstore 下载 **Downloader**，输入代码 **7175518**，或以下网址：

   ```
   https://github.com/kennethlo321/glass-pro-launcher/releases/latest/download/GlassProLauncher.apk
   ```

3. **打开 Glass Pro Launcher**，按照上面的说明选**直接连接**或**配对码连接**。完成，按主页键即可。

之后的新版本可在电视上的**设置 › 更新**安装。更新会逐一安装，安装期间主画面会显示“正在安装”。自行编译或用电脑设置权限，请看[英文版说明](README.md#get-it)。

## ☕ 支持 Glass Pro Launcher

Glass Pro Launcher 完全免费，没有广告，也没有追踪，是我用自己的时间制作的。如果你喜欢，请我喝杯咖啡，可以帮助我继续改进它。谢谢！

<a href="https://buymeacoffee.com/kennethlo1w"><img src="https://cdn.buymeacoffee.com/buttons/v2/default-yellow.png" alt="Buy Me a Coffee" height="50"></a>

## 推荐：BV Pro

<a href="https://github.com/kennethlo321/bv-pro"><img src="https://raw.githubusercontent.com/kennethlo321/bv-pro/master/icon.png" alt="BV Pro" width="120"></a>

[BV Pro](https://github.com/kennethlo321/bv-pro) 是同一作者的 Android TV 哔哩哔哩客户端，采用同样的玻璃风格界面，播放更稳定，并会每天自动检查更新。

## 鸣谢

Glass Pro Launcher 基于以下开源项目，详情见[英文版](README.md#credits-and-licences)：
[Glass TV](https://github.com/R4maa/glass-tv-launcher)（R4maa）、
[Fire TV Glass](https://github.com/ivantrj/firetv-glass-launcher)（ivantrj）、
[nagomi](https://github.com/msk1039/nagomi)（锦鲤池，仅限非商业用途）、
[Stickman](https://github.com/MohamedNofal/stickman)（免电脑 adb）。

由 Kenneth 与 Anthropic 的 **[Claude Code](https://claude.com/claude-code)** 一起制作。

<div align="center">
<br>
<sub>与 Apple、Amazon、Google 无关。Apple TV、Fire TV、Google TV 和 Android TV 为其各自所有者的商标。</sub>
</div>
