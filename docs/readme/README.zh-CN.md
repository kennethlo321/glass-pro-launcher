https://github.com/user-attachments/assets/ac499329-61bc-4525-8dd3-3938fce4cd9b

<div align="center">

<img src="../banner.png" alt="Glass Pro Launcher 图标" width="360">

# Glass Pro Launcher

### 在 Android TV / Fire TV 上，享受 Apple TV 的感觉。

简洁的 Apple TV 风格电视桌面，适用于 Fire TV 和 Android TV。
没有广告，没有杂乱，不需要电脑。

[English](../../README.md) · [繁體中文](README.zh-TW.md) · **简体中文** · [Bahasa Indonesia](README.id.md) · [Čeština](README.cs.md) · [Deutsch](README.de.md) · [Español](README.es.md) · [Français](README.fr.md) · [Italiano](README.it.md) · [Nederlands](README.nl.md) · [Polski](README.pl.md) · [Português (Brasil)](README.pt-BR.md) · [Tiếng Việt](README.vi.md) · [Türkçe](README.tr.md) · [Русский](README.ru.md) · [Українська](README.uk.md) · [हिन्दी](README.hi.md) · [ไทย](README.th.md) · [日本語](README.ja.md) · [한국어](README.ko.md)

</div>

## 特色

### 💻 全程设置，不需要电脑

支持 **Android 7 至最新版本的 Android TV、Google TV 和 Fire TV**。直接在电视或手机上设置权限、执行 ADB 命令：

- **直接连接：** 使用端口 5555。本地 VPN 只会短暂开启，仅用来连接电视本身，用完自动关闭。
- **配对码连接：** 使用无线调试的 6 位配对码（Android 11 及以上），通过加密 TLS 执行，无需 VPN。
- **不会一直保持连接：** Glass Pro Launcher 只在设置时，或你执行命令时使用 ADB，完成后就断开。设置完成后可以关闭调试，主页键仍可正常使用。
- **绿灯：** **设置 › ADB Shell** 亮绿灯 🟢 就完成了。
- **主页键：** 在 Android 13 及以上，更新可能让它失效。以配对码设置的电视会自动修复，或显示**立即处理**。

如果设置失败，也可以[用电脑设置权限](../../README.md#get-it)。

<p align="center"><img src="../setup-6.0.jpg" alt="电视和手机上的五个设置步骤" width="720"></p>

1. <sub>选择语言</sub>
2. <sub>选择连接方式</sub>
3. <sub>扫描二维码</sub>
4. <sub>在手机上设置权限</sub>
5. <sub>亮起绿灯就完成了</sub>

### 🪶 只有 920 KB

比手机里大部分照片还小：下载快，也几乎不占用电视的存储空间。开源，没有跟踪，没有广告。

### 🧩 自制小组件

说出想看的内容，例如公交到站时间、股价或天气，任何 AI 都能帮你编写小组件，主屏幕上的数字会持续更新。

<p align="center"><img src="../widgets-6.0.jpg" alt="Dock 上方的小组件：可用 RAM、下一个假日、美元汇率和天气" width="640"></p>

1. 在手机页打开**更多 › 自制小组件**，写下想看什么。
2. 点**复制提示词**，粘贴到任何 AI 的对话，不需要 API KEY。
3. 把回答粘贴回来，确认预览后添加到电视。

<p align="center"><img src="../make-widget-6.0.jpg" alt="自制小组件" width="640"></p>

**你想放什么？** 只要有公开的数据来源，电视就能显示。用自己的话说就行：

- 接下来三次火箭发射
- 现在的极光强度，用仪表显示
- 空间站现在飞得多快
- 美元兑人民币，加上一个月的走势
- 距离下一个法定节假日还有几天
- 现在有多少人在玩我最喜欢的游戏
- 全球最新的地震

<p align="center"><img src="../widgets-space-6.0.jpg" alt="太空主题的小组件：火箭发射、空间站和极光" width="640"></p>

<p align="center"><img src="../widgets-world-6.0.jpg" alt="Dock 上方的小组件：班夫的气温、最新的地震和比特币一个月的走势" width="640"></p>

小组件排在 Dock 上方，共有四格（精简时钟搭配较小的 Dock 时为三格）：正方形占一格，长方形占两格，可在手机页选择形状、次序和高度；调低高度时，内容会自动重新排列和缩小。使用精简时钟时，小组件从时钟那一边开始排列。打开菜单时小组件会淡出，Dock 淡出时则会移到 Dock 的位置。放了小组件后，主屏幕不再显示所选应用的名称。在手机页可以选择让小组件和 Dock 一起淡出，或只在 Dock 淡出时显示。

**电视本身的数据：** 另有十款小组件，以圆环、仪表、方格、水位或数字显示剩余的 RAM、剩余空间和开机时间。在同一页打开**电视状态**，点一下即可添加。列表在打开时才从 GitHub 下载，电视的数据不会外传。你也可以让 AI 用这些数据制作其他小组件。

<p align="center"><img src="../widgets-tv-6.0.jpg" alt="以水位、横条、仪表和方格显示可用存储空间和 RAM" width="640"></p>

数据由电视直接从公开来源读取，制作小组件时才需要 AI。需要登录的数据不能显示。

### ✨ 像 Apple TV 一样简洁

大玻璃图块、安静的 Dock 和时钟。没有推广内容，没有广告。按下，所有应用整齐排列。

<p align="center"><img src="../home-5.2.jpg" alt="主屏幕：大时钟、圆形按钮和玻璃 Dock" width="368"> <img src="../all-apps-5.2.jpg" alt="Dock 下面的所有应用" width="368"></p>

### 🎬 用你自己的视频做背景

在手机选一张照片或一段短视频（最高 4K），就会变成主屏幕背景。每段视频都会先在电视试播，只用播得流畅的。

放下遥控器一会儿，Dock 会淡出，只留下时钟和你的视频；按任意按钮就回来。

<p align="center"><img src="../live-background-5.4.webp" alt="视频做背景：Dock 和按钮淡出，只剩时钟" width="640"></p>

### 🪟 真正的玻璃

- **毛玻璃**实时模糊你的视频，**透明**让背景透出来，**基本**则最简单。
- **精简**把时间放进一颗小玻璃胶囊，可放左边或右边。一移上去就弹出按钮，播放歌曲时会伸长显示歌名。
- 菜单和焦点框移动时都会轻轻弹动。

下图从上到下是基本、毛玻璃和透明玻璃：边缘会反光，下方有柔和阴影，边缘像真玻璃一样折射背景。把“画面效果”设为“画质”就能看到全部效果。

<p align="center"><img src="../glass-5.2.jpg" alt="基本、毛玻璃和透明玻璃的 Dock" width="640"></p>

<p align="center"><img src="../glass-menus-5.2.jpg" alt="毛玻璃的应用菜单和网络状态" width="640"></p>

### 📱 用手机设置

用手机扫描电视上的 **QR** 按钮，就可以：

- 更换背景、玻璃、Dock 和图标
- 拖动应用来排序，也可以移入或移出 Dock
- 设置权限，可用直接连接或配对码连接
- 为 HDMI 输入命名，并隐藏不用的输入
- 备份设置，并在另一台电视恢复

全部只在你家的网络内进行。

**ADB Shell** · *允许这部手机运行命令吗？* 每次手机连接时，电视只会询问一次。请只允许自己的手机。

<p align="center"><img src="../phone-tabs-6.0.jpg" alt="手机页的所有标签页" width="720"></p>

### 📦 用手机安装和更新应用

- **推送 APK**：在手机上选一个 .apk、.apks 或 .xapk，电视就会安装。不用 Downloader，不用 USB。
- **GitHub 订阅**：把应用关联到它的 GitHub 页面，就会自动保持最新，连不会自己更新的应用也可以。

<p align="center"><img src="../phone-more-5.2.jpg" alt="手机页上的推送 APK 和 GitHub 订阅" width="320"></p>

### 🎮 主屏幕直接切换 HDMI 输入

直接从主屏幕切换到接在电视上的游戏机或机顶盒，按**返回键**或**主页键**即可返回。

在手机页面的**更多 › HDMI 输入**，可选择替换 Wi-Fi、蓝牙或快捷方式按钮，并为每个输入改名或隐藏。

适用于有 HDMI 接口，且允许其他应用显示输入的电视；电视盒和电视棒没有 HDMI 输入，因此不会出现此选项。

<p align="center"><img src="../hdmi-5.2.jpg" alt="主屏幕的 HDMI 菜单，第一个输入命名为 Nintendo Switch" width="480"> <img src="../phone-inputs-5.2.jpg" alt="在手机页为 HDMI 输入改名或隐藏" width="160"></p>

### 🎨 随你喜欢

在任何应用上按菜单键或**长按 OK**，就可以**移动**、**隐藏**、**改名**或换上自己的**图标**。偶尔才用的应用可放进 🔗 按钮后面的**快捷方式**。

<p align="center"><img src="../app-menu-5.2.jpg" alt="紧贴应用的菜单：应用信息、移动、隐藏、重命名，往下还有更多" width="640"></p>

### 🎏 十款屏幕保护程序

锦鲤池、流动色彩、立体水管、数字雨、黄昏飞鸟、波浪、星点连线、烟花、翻页时钟、海上夕阳。在**设置 › 屏幕保护**或手机上选择，并设置多久后出现。Android 14 以上会成为电视本身的屏幕保护程序。

<p align="center"><img src="../screensavers-6.0.jpg" alt="十款屏幕保护程序" width="720"></p>

选好后只需下载一次，之后不用网络也能播放。电视只会保留选用的那一款，在手机页点**从电视移除**就会完全清除。锦鲤池是新安装时的默认选项，会跟着你所在地的真实天空变化：晴天、日落、雾、雨和夜晚。

**也可以自制：** 在手机页打开**核心功能 › 自制屏幕保护程序**，写下想看的画面，把提示词粘贴到任何 AI 的对话，再把回答粘贴回来，就能在电视上预览。如果有错误或不够流畅，手机页会提供内容让你粘贴回给 AI 修改。换用其他屏幕保护程序时，自制的那一款仍会保留，而且不能连接网络。**更多 › 备份**会把它和小组件一起存进备份文件。

<p align="center"><img src="../make-screensaver-6.0.jpg" alt="自制屏幕保护程序" width="640"></p>

**这三款各自从一句话开始：** 雪湖上的极光、古镇上空的天灯、深海里发光的水母。AI 按照 App 提供的提示词写成，直接在电视上播放。

<p align="center"><img src="../screensavers-own-6.0.jpg" alt="AI 写的三款屏幕保护程序：极光、天灯和水母" width="640"></p>

### 🧹 停用预装应用

在手机页面打开「**核心功能 › ADB Shell › 停用预装应用**」，勾选不需要的应用，再到电视上按「**允许**」。不会删除：应用只是停用，随时可以还原一个或全部。

卸载 Glass Pro Launcher 前，请先按「**全部还原**」。部分应用因电视系统限制而无法停用。列表来自 Gathin23 的 [cleanyourtv](https://github.com/Gathin23/cleanyourtv)。

### 🌏 20 种语言

English, 繁體中文, 简体中文, Bahasa Indonesia, Čeština, Deutsch, Español, Français, Italiano, Nederlands, Polski, Português (Brasil), Tiếng Việt, Türkçe, Русский, Українська, हिन्दी, ไทย, 日本語, 한국어，不受电视语言影响。

<p align="center"><img src="../language-5.2.jpg" alt="语言菜单" width="640"></p>

### 另外

- 🎵 顶栏显示**正在播放**（太长的歌名会滚动一次显示全部；主屏幕上遥控器的快退 / 快进可切上一首 / 下一首）。
- 📶 一眼看到 **Wi-Fi、以太网和蓝牙**状态。
- 🏠 **主页键**永远回到 Glass Pro Launcher 的 Dock 第一个应用，Fire OS 6 也可以。
- 🆕 每次更新后显示**更新内容**，并简要列出之前跳过的更新。
- ⬆️ 从 GitHub **自动更新**。
- 🛡️ 设置出问题时自动改用**安全外观**。

## 🔐 首次启动：Glass Pro Launcher 需要的权限

感谢你支持 Glass Pro Launcher！

**两种设置方式**（首次启动的窗口会逐步说明）

- **直接连接**（Fire TV，或已开放端口 5555 的 Android TV）：开启 **ADB 调试**，选“直接连接”，接着会出现两个提示：
  1. **连接请求（VPN）：** 仅使用一次，用来连接电视本身的 ADB，不经过任何服务器，设置完成后自动关闭。
  2. **“允许 USB 调试吗？”：** 请勾选“一律允许”，再按“确定”。
- **配对码连接**（Google TV，或支持配对码的 Android TV）：开启**无线调试**，选“配对码连接”，用手机扫描二维码，再输入 6 位数字。不会出现 VPN 请求。

**将会开启的权限**（全程在电视上完成，不需要电脑）

- `WRITE_SECURE_SETTINGS`：让主页键服务保持开启
- `ACCESS_FINE_LOCATION`：读取 Wi-Fi 名称（不会读取你的位置）
- `READ_EXTERNAL_STORAGE` / `READ_MEDIA_IMAGES` (Android 13+)：“更换图标”时选择照片
- `REQUEST_INSTALL_PACKAGES`：在应用内直接安装更新
- 通知使用权：“正在播放”显示歌曲信息并控制播放
- 无障碍服务：按主页键回到 Glass Pro Launcher，并检测闲置时间以显示屏幕保护程序
- `BLUETOOTH_CONNECT`（Android 12 及以上）：蓝牙按钮显示开关状态
- `ACCESS_RESTRICTED_SETTINGS`（Android 13 及以上）：让侧载安装的主页键服务保持开启（Google TV 通常隐藏了手动“允许受限制的设置”选项）
- `GET_USAGE_STATS`、`SYSTEM_ALERT_WINDOW`、`DUMP`（仅 Fire OS 6）：Fire OS 6 不支持主页键服务，改用这些权限代替，并检测闲置时间以显示屏幕保护程序

**ADB Shell 绿灯**

设置完成后，设置 › ADB Shell 会显示绿灯。若关闭了无障碍服务或通知使用权、系统大版本更新（Fire OS / Google TV），或重新安装 App，就会变成红灯；到设置 › ADB Shell › 重新设置权限，或通过手机页配对码重新连接即可恢复。黄灯代表权限正常，但主页键服务未启动；到同一页选“重新启动主页键服务”即可。

## 安装

1. **在电视上：** 设置 › My Fire TV › About，连按名称 7 次。在 Developer Options 开启 **ADB debugging** 和
   Downloader 的 **Install unknown apps**。
   Google TV / Android TV：设置 › 系统 › 关于，在 **Android TV 操作系统版本**上连按确定 7 下。
2. **安装 APK：** 从 Appstore 下载 **Downloader**，输入代码 **7175518**，或以下网址：

   ```
   https://github.com/kennethlo321/glass-pro-launcher/releases/latest/download/GlassProLauncher.apk
   ```

3. **打开 Glass Pro Launcher**，按照上面的说明选**直接连接**或**配对码连接**。完成，按主页键即可。

之后的新版本可在电视上的**设置 › 更新**安装。更新会逐一安装，安装期间主屏幕会显示“正在安装”。自行编译或用电脑设置权限，请看[英文版说明](../../README.md#get-it)。

## ☕ 支持 Glass Pro Launcher

Glass Pro Launcher 完全免费，没有广告，也没有跟踪，是我用自己的时间制作的。如果你喜欢，请我喝杯咖啡，可以帮助我继续改进它。谢谢！

<a href="https://buymeacoffee.com/kennethlo1w"><img src="https://cdn.buymeacoffee.com/buttons/v2/default-yellow.png" alt="Buy Me a Coffee" height="50"></a>

## 同作者其他作品

<table>
<tr>
<td width="112"><a href="https://github.com/kennethlo321/bv-pro"><img src="https://raw.githubusercontent.com/kennethlo321/suboverlay/main/docs/icons/bv-pro.png" alt="BV Pro" width="88"></a></td>
<td><a href="https://github.com/kennethlo321/bv-pro"><b>BV Pro</b></a><br>同款玻璃风格的 Android TV Bilibili 客户端。</td>
</tr>
<tr>
<td width="112"><a href="https://github.com/kennethlo321/suboverlay"><img src="https://raw.githubusercontent.com/kennethlo321/suboverlay/main/docs/icons/suboverlay.png" alt="SubOverlay" width="88"></a></td>
<td><a href="https://github.com/kennethlo321/suboverlay"><b>SubOverlay</b></a><br>适用于 Android 手机、平板和电视（含 Fire TV）的零延迟双语悬浮字幕助手。</td>
</tr>
</table>

## 鸣谢

Glass Pro Launcher 基于以下开源项目，详情见[英文版](../../README.md#credits-and-licences)：
[Glass TV](https://github.com/R4maa/glass-tv-launcher)（R4maa）、
[Fire TV Glass](https://github.com/ivantrj/firetv-glass-launcher)（ivantrj）、
[nagomi](https://github.com/msk1039/nagomi)（锦鲤池，仅限非商业用途）、
[WebGL-Fluid-Simulation](https://github.com/PavelDoGreat/WebGL-Fluid-Simulation)、
[pipes](https://github.com/1j01/pipes)、
[matrix](https://github.com/Rezmason/matrix)、
[vanta](https://github.com/tengbao/vanta)、
[particles.js](https://github.com/VincentGarreau/particles.js)、
[fireworks-js](https://github.com/crashmax-dev/fireworks-js)、
[FlipClock](https://github.com/objectivehtml/FlipClock)、
[three.js](https://github.com/mrdoob/three.js)（其他九款屏幕保护程序）、
[Stickman](https://github.com/MohamedNofal/stickman)（免电脑 adb）。

由 Kenneth 与 Anthropic 的 **[Claude Code](https://claude.com/claude-code)** 一起制作。

<div align="center">
<br>
<sub>与 Apple、Amazon、Google 无关。Apple TV、Fire TV、Google TV 和 Android TV 为其各自所有者的商标。</sub>
</div>
