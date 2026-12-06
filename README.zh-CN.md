<div align="center">

<img src="docs/banner.png" alt="Glass Pro Launcher 图标" width="360">

# Glass Pro Launcher

### 在 Fire TV 上，享受 Apple TV 的感觉。

简洁的 Apple TV 风格电视桌面，适用于 Fire TV 和 Android TV。
没有广告，没有杂乱，不需要电脑。

[English](README.md) · [繁體中文](README.zh-TW.md) · **简体中文** · [日本語](README.ja.md) · [한국어](README.ko.md) · [Français](README.fr.md)

<br>

<img src="docs/home.jpg" alt="Glass Pro Launcher 主界面" width="900">

</div>

## 特色

<table>
  <tr>
    <td width="50%" valign="top">
      <h3>✨ Apple TV 风格，干净</h3>
      大玻璃图块、Dock 栏和时钟。没有推广内容，没有广告。往下滚动，所有应用整齐排列。
    </td>
    <td width="50%" valign="top"><img src="docs/all-apps.jpg" alt="所有应用"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>💻 不需要电脑和 adb</h3>
      Glass Pro Launcher 会在电视上自己设置权限。勾选一次<b>始终允许</b>就完成：
      <b>设置 › ADB Shell</b> 出现绿点，还可以直接在电视上运行 adb 命令。
      <br><br>
      🟢 <b>绿点：</b>一切就绪（Home 键、正在播放、系统设置权限）。<br>
      🔴 <b>红点：</b>缺少权限，例如重新安装后。打开 <b>ADB Shell › 重新设置权限</b>即可。<br>
      <sub>每次打开设置时检查一次。</sub>
      <br><br>
      <sub>设置期间会短暂开启 VPN（只用来连接电视本身的 adb，数据不会离开电视），完成后立即关闭。</sub>
    </td>
    <td valign="top"><img src="docs/settings.jpg" alt="设置菜单，ADB Shell 旁有绿点"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>🎵 正在播放</h3>
      顶栏显示正在播放的歌曲和专辑封面。按 OK 打开该应用，按 Menu 播放或暂停。没有播放时自动隐藏。
    </td>
    <td valign="top"><img src="docs/now-playing.jpg" alt="正在播放"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>📶 网络和蓝牙状态</h3>
      焦点停在 Wi-Fi 或蓝牙按钮半秒就会显示。Wi-Fi 显示网络名称、频段、Wi-Fi 标准和信号（例如 <i>5 GHz | Wi-Fi 6 | 信号 80%</i>），有线网络和离线也会显示。蓝牙列出已配对的设备：🟢 已连接，🔴 未连接。焦点移开就消失，按 OK 照样打开电视的设置。
    </td>
    <td valign="top"><img src="docs/status.jpg" alt="顶栏按钮下方的有线网络和蓝牙状态"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>🙈 隐藏任何应用</h3>
      预装了用不上的应用？在它上面按 Menu（或长按 OK），选<b>隐藏</b>。设置 › 已隐藏的应用可以找回。
    </td>
    <td valign="top"><img src="docs/app-menu.jpg" alt="应用菜单"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>↔️ 自定义排序</h3>
      用<b>移动</b>把应用放到 Dock 栏或下方任何位置。
    </td>
    <td valign="top"><img src="docs/move.jpg" alt="移动应用"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>🎨 自定义名称和图标</h3>
      <b>重命名</b>任何应用，并用"下载"文件夹里的图片作为图标。
    </td>
    <td valign="top"><img src="docs/customize.jpg" alt="重命名、更换图标"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>🔗 快捷方式</h3>
      不想放在主界面、但偶尔要用的应用，可以添加到<b>快捷方式</b>再隐藏，从顶栏的 🔗 按钮打开。
    </td>
    <td valign="top"><img src="docs/shortcuts.jpg" alt="快捷方式菜单"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>🌏 11 种语言</h3>
      包括简体中文和繁體中文，在设置 › 语言中选择，不受电视系统语言影响。
    </td>
    <td valign="top"><img src="docs/language.jpg" alt="语言菜单"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>🎏 锦鲤池屏保</h3>
      跟随你所在地的真实天色：日出、日落、雾、雨和夜晚。在设置 › 屏幕保护中选择开始时间。
    </td>
    <td valign="top"><img src="docs/pond.jpg" alt="夜晚的锦鲤池"></td>
  </tr>
  <tr>
    <td colspan="2" valign="top">
      <h3>🎬 用自己的照片或视频做背景</h3>
      在手机上选一张照片或一段短视频，就会成为主屏幕的背景。视频会先在电视上试播，只采用电视播得流畅的。
      打开「<b>闲置时淡出</b>」后，10 秒没有按按钮，Dock 和顶栏按钮就会淡出，只留下时钟；再按一下只会把它们唤回来。
      <br><br>
      <img src="docs/live-background.gif" alt="猫咪视频做背景：Dock 和按钮淡出，只剩时钟，之后再出现" width="640">
    </td>
  </tr>
  <tr>
    <td valign="top">
      <h3>🪟 透明玻璃、缩小 Dock</h3>
      三种玻璃样式：<b>基本</b>、<b>毛玻璃</b>（面板会模糊后面的画面）和<b>透明</b>（几乎看不见的面板，文字和选取框加上柔和阴影，保持清晰）。用视频做背景时，高端电视和 Android 12 以上的中端电视，毛玻璃会实时跟着视频变化（由 GPU 负责模糊）。
      Dock 可以设为 60% 至 100%，露出更多背景；进入应用网格时会恢复原大小。
    </td>
    <td valign="top"><img src="docs/clear-glass.jpg" alt="视频背景上的透明玻璃和缩小的 Dock"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>📱 用手机做高级设置</h3>
      在顶栏的 <b>QR</b> 按钮按 OK，用手机扫描，就会在手机打开设置页（同一个网络，数据不会离开你家）：
      给应用改名、裁剪自定义图标、用照片或短视频做背景、选毛玻璃或透明玻璃、开关 Dock 背光、把 Dock 缩小或闲置时淡出，以及把全部设置备份成文件、在另一台电视还原。“更多”标签页还有屏幕保护程序（可在电视上预览）、更新、可以在手机输入命令并看到结果的 ADB Shell，以及前往 GitHub 的链接。
      点一下，电视即时更新。Glass Pro Launcher 会测量电视画面是否流畅，较重的效果只留给带得动的电视；
      万一某个改动让它崩溃，会以安全模式和基本外观重新启动。
    </td>
    <td valign="top"><img src="docs/phone-settings.jpg" alt="手机设置页的「显示」标签：玻璃样式、Dock 大小滑块、闲置时淡出" width="400"></td>
  </tr>
  <tr>
    <td colspan="2" valign="top">
      <h3>🪶 开源、轻巧</h3>
      只有约 <b>1.5 MB</b>，没有追踪，没有广告，源代码全部公开。
    </td>
  </tr>
</table>

**另外：** 🏠 Home 键永远回到 Glass Pro Launcher · ⬆️ 从 GitHub 自动更新

## 安装

1. **在电视上：** 设置 › My Fire TV › About，连按名称 7 次。在 Developer Options 开启 **ADB debugging** 和
   Downloader 的 **Install unknown apps**。
2. **安装 APK：** 从 Appstore 下载 **Downloader**，输入以下网址：

   ```
   https://github.com/kennethlo321/glass-pro-launcher/releases/latest/download/GlassProLauncher.apk
   ```

3. **打开 Glass Pro Launcher**，接受 VPN 请求，勾选**始终允许**。完成，按 Home 键即可。

之后的新版本可在电视上的**设置 › 更新**安装。自行编译或用电脑设置权限，请看[英文版说明](README.md#get-it)。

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
