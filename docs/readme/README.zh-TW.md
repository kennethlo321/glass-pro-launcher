https://github.com/user-attachments/assets/ac499329-61bc-4525-8dd3-3938fce4cd9b

<div align="center">

<img src="../banner.png" alt="Glass Pro Launcher 圖示" width="360">

# Glass Pro Launcher

### 在 Android TV / Fire TV 上，享受 Apple TV 的感覺。

簡潔的 Apple TV 風格電視桌面，適用於 Fire TV 和 Android TV。
沒有廣告，沒有雜物，不需要電腦。

[English](../../README.md) · **繁體中文** · [简体中文](README.zh-CN.md) · [Bahasa Indonesia](README.id.md) · [Čeština](README.cs.md) · [Deutsch](README.de.md) · [Español](README.es.md) · [Français](README.fr.md) · [Italiano](README.it.md) · [Nederlands](README.nl.md) · [Polski](README.pl.md) · [Português (Brasil)](README.pt-BR.md) · [Tiếng Việt](README.vi.md) · [Türkçe](README.tr.md) · [Русский](README.ru.md) · [Українська](README.uk.md) · [हिन्दी](README.hi.md) · [ไทย](README.th.md) · [日本語](README.ja.md) · [한국어](README.ko.md)

</div>

## 特色

### 💻 全程設定，不需要電腦

支援 **Android 7 至最新版本的 Android TV、Google TV 和 Fire TV**。直接在電視或手機上設定權限、執行 ADB 指令：

- **直接連線：** 使用連接埠 5555。本機 VPN 只會短暫開啟，僅用來連接電視本身，用完自動關閉。
- **配對碼連線：** 使用無線偵錯的 6 位配對碼（Android 11 以上），經加密 TLS 執行，不需要 VPN。
- **不會一直保持連線：** Glass Pro Launcher 只在設定時，或你執行指令時使用 ADB，完成後就中斷連線。設定完成後可以關閉偵錯，主頁鍵仍可正常使用。
- **綠燈：** **設定 › ADB Shell** 亮綠燈 🟢 就完成了。
- **主頁鍵：** 在 Android 13 以上，更新可能讓它失效。以配對碼設定的電視會自動修復，或顯示**立即處理**。

如果設定失敗，也可以[用電腦設定權限](../../README.md#get-it)。

<p align="center"><img src="../setup-6.0.jpg" alt="電視和手機上的五個設定步驟" width="720"></p>

1. <sub>選擇語言</sub>
2. <sub>選擇連線方式</sub>
3. <sub>掃描 QR code</sub>
4. <sub>在手機上設定權限</sub>
5. <sub>亮起綠燈就完成了</sub>

### 🪶 只有 920 KB

比手機裡大部分的照片還小：下載快，也幾乎不佔用電視的儲存空間。開源，沒有追蹤，沒有廣告。

### 🧩 自製小工具

說出想看的內容，例如公車到站時間、股價或天氣，任何 AI 都能幫你編寫小工具，主畫面上的數字會持續更新。

<p align="center"><img src="../widgets-6.0.jpg" alt="Dock 上方的小工具：可用 RAM、下一個假日、美元匯率和天氣" width="640"></p>

1. 在手機頁開啟**更多 › 自製小工具**，寫下想看什麼。
2. **複製 prompt**，貼到任何 AI 的對話，不需要 API KEY。
3. 把回答貼回來，確認預覽後加到電視。

<p align="center"><img src="../make-widget-6.0.jpg" alt="自製小工具" width="640"></p>

**你想放什麼？** 只要有公開的資料來源，電視就能顯示。用自己的話說就好：

- 接下來三次火箭發射
- 現在的極光強度，用儀表顯示
- 太空站現在飛得多快
- 美元兌新台幣，加上一個月的走勢
- 距離下一個國定假日還有幾天
- 現在有多少人在玩我最愛的遊戲
- 全球最新的地震

<p align="center"><img src="../widgets-space-6.0.jpg" alt="太空主題的小工具：火箭發射、太空站和極光" width="640"></p>

<p align="center"><img src="../widgets-world-6.0.jpg" alt="Dock 上方的小工具：班夫的氣溫、最新的地震和比特幣一個月的走勢" width="640"></p>

小工具排在 Dock 上方，共有四格（精簡時鐘搭配較小的 Dock 時為三格）：正方形佔一格，長方形佔兩格，可在手機頁選擇形狀、次序和高度；調低高度時，內容會自動重新排列和縮小。使用精簡時鐘時，小工具從時鐘那一邊開始排列。開啟選單時小工具會淡出，Dock 淡出時則會移到 Dock 的位置。放了小工具後，主畫面不再顯示所選應用程式的名稱。在手機頁可以選擇讓小工具和 Dock 一起淡出，或只在 Dock 淡出時顯示。

**電視本身的資料：** 另有十款小工具，以圓環、儀表、方格、水位或數字顯示剩餘的 RAM、剩餘空間和開機時間。在同一頁開啟**電視狀態**，點一下即可加入。清單在開啟時才從 GitHub 下載，電視的資料不會外傳。你也可以請 AI 用這些資料製作其他小工具。

<p align="center"><img src="../widgets-tv-6.0.jpg" alt="以水位、橫條、儀表和方格顯示可用儲存空間和 RAM" width="640"></p>

資料由電視直接向公開來源讀取，製作小工具時才需要 AI。需要登入的資料不能顯示。

### ✨ 像 Apple TV 一樣簡潔

大玻璃圖塊、安靜的 Dock 和時鐘。沒有推廣內容，沒有廣告。按下，所有應用程式整齊排列。

<p align="center"><img src="../home-5.2.jpg" alt="主畫面：大時鐘、圓形按鈕和玻璃 Dock" width="368"> <img src="../all-apps-5.2.jpg" alt="Dock 下面的所有應用程式" width="368"></p>

### 🎬 用你自己的影片做背景

在手機選一張照片或一段短片（最高 4K），就會變成主畫面背景。每段影片都會先在電視試播，只用播放流暢的。

放下遙控器一會兒，Dock 會淡出，只留下時鐘和你的影片；按任何按鈕就回來。

<p align="center"><img src="../live-background-5.4.webp" alt="影片做背景：Dock 和按鈕淡出，只剩時鐘" width="640"></p>

### 🪟 真正的玻璃

- **毛玻璃**即時模糊你的影片，**透明**讓背景透出來，**基本**則最簡單。
- **精簡**把時間放進一顆小玻璃膠囊，可放左邊或右邊。一移上去就彈出按鈕，播歌時會伸長顯示歌名。
- 選單和焦點框移動時都會輕輕彈動。

下圖由上到下是基本、毛玻璃和透明玻璃：邊緣會反光，下方有柔和陰影，邊緣像真玻璃一樣折射背景。把「畫面效果」設為「畫質」就能看到全部效果。

<p align="center"><img src="../glass-5.2.jpg" alt="基本、毛玻璃和透明玻璃的 Dock" width="640"></p>

<p align="center"><img src="../glass-menus-5.2.jpg" alt="毛玻璃的應用程式選單和網路狀態" width="640"></p>

### 📱 用手機設定

用手機掃描電視上的 **QR** 按鈕，就可以：

- 更換背景、玻璃、Dock 和圖示
- 拖動應用程式來排序，也可以移入或移出 Dock
- 設定權限，可用直接連線或配對碼連線
- 為 HDMI 輸入命名，並隱藏不用的輸入
- 備份設定，並在另一台電視還原

全部只在你家的網路內進行。

**ADB Shell** · *允許這個手機執行指令嗎？* 每次手機連線時，電視只會詢問一次。請只允許自己的手機。

<p align="center"><img src="../phone-tabs-6.0.jpg" alt="手機頁的所有分頁" width="720"></p>

### 📦 用手機安裝和更新應用程式

- **推送 APK**：在手機選一個 .apk、.apks 或 .xapk，電視就會安裝。不用 Downloader，不用 USB。
- **GitHub 訂閱**：把應用程式連到它的 GitHub 頁面，就會自動保持最新，連不會自己更新的應用程式也可以。

<p align="center"><img src="../phone-more-5.2.jpg" alt="手機頁上的推送 APK 和 GitHub 訂閱" width="320"></p>

### 🎮 主畫面直接切換 HDMI 輸入

直接從主畫面切換到接在電視上的遊戲機或機上盒，按**返回鍵**或**主頁鍵**即可返回。

在手機頁面的**更多 › HDMI 輸入**，可選擇取代 Wi-Fi、藍牙或捷徑按鈕，並為每個輸入重新命名或隱藏。

適用於有 HDMI 連接埠，且允許其他應用程式顯示輸入的電視；電視盒和電視棒沒有 HDMI 輸入，因此不會出現此選項。

<p align="center"><img src="../hdmi-5.2.jpg" alt="主畫面的 HDMI 選單，第一個輸入命名為 Nintendo Switch" width="480"> <img src="../phone-inputs-5.2.jpg" alt="在手機頁為 HDMI 輸入改名或隱藏" width="160"></p>

### 🎨 隨你喜歡

在任何應用程式上按選單鍵或**長按 OK**，就可以**移動**、**隱藏**、**改名**或換上自己的**圖示**。偶爾才用的應用程式可放進 🔗 按鈕後面的**捷徑**。

<p align="center"><img src="../app-menu-5.2.jpg" alt="緊貼應用程式的選單：應用程式資訊、移動、隱藏、重新命名，往下還有更多" width="640"></p>

### 🎏 十款螢幕保護程式

錦鯉池、流動色彩、立體水管、數位雨、黃昏飛鳥、波浪、星點連線、煙火、翻頁時鐘和海上夕陽。在**設定 › 螢幕保護**或手機上選擇，並設定多久後出現。Android 14 以上會成為電視本身的螢幕保護程式。

<p align="center"><img src="../screensavers-6.0.jpg" alt="十款螢幕保護程式" width="720"></p>

選好後只需下載一次，之後不用網路也能播放。電視只會保留選用的那一款，在手機頁按**從電視移除**就會完全清除。錦鯉池是新安裝時的預設，會跟著你所在地的真實天空變化：晴天、日落、霧、雨和夜晚。

**也可以自製：** 在手機頁開啟**核心功能 › 自製螢幕保護程式**，寫下想看的畫面，把 prompt 貼到任何 AI 的對話，再把回答貼回來，就能在電視上預覽。如果有錯誤或不夠流暢，手機頁會提供內容讓你貼回給 AI 修改。換用其他螢幕保護程式時，自製的那一款仍會保留，而且不能連上網路。**更多 › 備份**會把它和小工具一起存進備份檔。

<p align="center"><img src="../make-screensaver-6.0.jpg" alt="自製螢幕保護程式" width="640"></p>

**這三款各自從一句話開始：** 雪湖上的極光、古鎮上空的天燈、深海裡發光的水母。AI 依照 App 提供的 prompt 寫成，直接在電視上播放。

<p align="center"><img src="../screensavers-own-6.0.jpg" alt="AI 寫的三款螢幕保護程式：極光、天燈和水母" width="640"></p>

### 🧹 停用預載的應用程式

在手機頁開啟「**核心功能 › ADB Shell › 停用預載應用程式**」，勾選不需要的應用程式，再到電視上按「**允許**」。不會刪除：應用程式只是停用，隨時可以還原一個或全部。

移除 Glass Pro Launcher 前，請先按「**全部還原**」。部分應用程式因電視系統限制而無法停用。清單來自 Gathin23 的 [cleanyourtv](https://github.com/Gathin23/cleanyourtv)。

### 🌏 20 種語言

English, 繁體中文, 简体中文, Bahasa Indonesia, Čeština, Deutsch, Español, Français, Italiano, Nederlands, Polski, Português (Brasil), Tiếng Việt, Türkçe, Русский, Українська, हिन्दी, ไทย, 日本語, 한국어，不受電視語言影響。

<p align="center"><img src="../language-5.2.jpg" alt="語言選單" width="640"></p>

### 另外

- 🎵 頂列顯示**正在播放**（太長的歌名會捲動一次顯示全部；主畫面上遙控器的倒轉 / 快轉可切上一首 / 下一首）。
- 📶 一眼看到 **Wi-Fi、乙太網路和藍牙**狀態。
- 🏠 **主頁鍵**永遠回到 Glass Pro Launcher 的 Dock 第一個應用程式，Fire OS 6 也可以。
- 🆕 每次更新後顯示**更新內容**，並簡列先前略過的更新。
- ⬆️ 從 GitHub **自動更新**。
- 🛡️ 設定出問題時自動改用**安全外觀**。

## 🔐 首次啟動：Glass Pro Launcher 需要的權限

感謝你支持 Glass Pro Launcher！

**兩種設定方式**（首次啟動的視窗會逐步說明）

- **直接連線**（Fire TV，或已開放連接埠 5555 的 Android TV）：開啟 **ADB 偵錯**，選「直接連線」，接著會出現兩個提示：
  1. **連線要求（VPN）：** 僅使用一次，用來連接電視本身的 ADB，不經過任何伺服器，設定完成後自動關閉。
  2. **「允許 USB 偵錯嗎？」：** 請勾選「一律允許」，再按「確定」。
- **配對碼連線**（Google TV，或支援配對碼的 Android TV）：開啟**無線偵錯**，選「配對碼連線」，用手機掃描 QR 碼，再輸入 6 位數字。不會出現 VPN 要求。

**將會開啟的權限**（全程在電視上完成，不需要電腦）

- `WRITE_SECURE_SETTINGS`：讓主頁鍵服務保持開啟
- `ACCESS_FINE_LOCATION`：讀取 Wi-Fi 名稱（不會讀取你的位置）
- `READ_EXTERNAL_STORAGE` / `READ_MEDIA_IMAGES` (Android 13+)：「更換圖示」時選擇照片
- `REQUEST_INSTALL_PACKAGES`：在應用程式內直接安裝更新
- 通知存取：「正在播放」顯示歌曲資訊並控制播放
- 無障礙服務：按主頁鍵回到 Glass Pro Launcher，並偵測閒置時間以顯示螢幕保護程式
- `BLUETOOTH_CONNECT`（Android 12 以上）：藍牙按鈕顯示開關狀態
- `ACCESS_RESTRICTED_SETTINGS`（Android 13 以上）：讓側載安裝的主頁鍵服務保持開啟（Google TV 通常隱藏了手動「允許受限制的設定」選項）
- `GET_USAGE_STATS`、`SYSTEM_ALERT_WINDOW`、`DUMP`（僅 Fire OS 6）：Fire OS 6 不支援主頁鍵服務，改用這些權限代替，並偵測閒置時間以顯示螢幕保護程式

**ADB Shell 綠燈**

設定完成後，設定 › ADB Shell 會顯示綠燈。若關閉了無障礙服務或通知存取、系統大版本更新（Fire OS / Google TV），或重新安裝 App，就會變成紅燈；到設定 › ADB Shell › 重新設定權限，或透過手機頁配對碼重新連線即可恢復。黃燈代表權限正常，但主頁鍵服務未啟動；到同一頁選「重新啟動主頁鍵服務」即可。

## 安裝

1. **在電視上：** 設定 › My Fire TV › About，連按名稱 7 次。在 Developer Options 開啟 **ADB debugging** 和
   Downloader 的 **Install unknown apps**。
   Google TV / Android TV：設定 › 系統 › 關於，在 **Android TV 作業系統版本**上連按確定 7 下。
2. **安裝 APK：** 從 Appstore 下載 **Downloader**，輸入代碼 **7175518**，或以下網址：

   ```
   https://github.com/kennethlo321/glass-pro-launcher/releases/latest/download/GlassProLauncher.apk
   ```

3. **開啟 Glass Pro Launcher**，依照上面的說明選**直接連線**或**配對碼連線**。完成，按主頁鍵即可。

之後的新版本可在電視上的**設定 › 更新**安裝。更新會逐一安裝，安裝期間主畫面會顯示「正在安裝」。自行編譯或用電腦設定權限，請看[英文版說明](../../README.md#get-it)。

## ☕ 支持 Glass Pro Launcher

Glass Pro Launcher 完全免費，沒有廣告，也沒有追蹤，是我用自己的時間製作的。如果你喜歡，請我喝杯咖啡，可以幫助我繼續改進它。謝謝！

<a href="https://buymeacoffee.com/kennethlo1w"><img src="https://cdn.buymeacoffee.com/buttons/v2/default-yellow.png" alt="Buy Me a Coffee" height="50"></a>

## 同作者其他作品

<table>
<tr>
<td width="112"><a href="https://github.com/kennethlo321/bv-pro"><img src="https://raw.githubusercontent.com/kennethlo321/suboverlay/main/docs/icons/bv-pro.png" alt="BV Pro" width="88"></a></td>
<td><a href="https://github.com/kennethlo321/bv-pro"><b>BV Pro</b></a><br>同款玻璃風格的 Android TV Bilibili 客戶端。</td>
</tr>
<tr>
<td width="112"><a href="https://github.com/kennethlo321/suboverlay"><img src="https://raw.githubusercontent.com/kennethlo321/suboverlay/main/docs/icons/suboverlay.png" alt="SubOverlay" width="88"></a></td>
<td><a href="https://github.com/kennethlo321/suboverlay"><b>SubOverlay</b></a><br>適用於 Android 手機、平板和電視（含 Fire TV）的零延遲雙語懸浮字幕助手。</td>
</tr>
</table>

## 鳴謝

Glass Pro Launcher 基於以下開源專案，詳情見[英文版](../../README.md#credits-and-licences)：
[Glass TV](https://github.com/R4maa/glass-tv-launcher)（R4maa）、
[Fire TV Glass](https://github.com/ivantrj/firetv-glass-launcher)（ivantrj）、
[nagomi](https://github.com/msk1039/nagomi)（錦鯉池，僅限非商業用途）、
[WebGL-Fluid-Simulation](https://github.com/PavelDoGreat/WebGL-Fluid-Simulation)、
[pipes](https://github.com/1j01/pipes)、
[matrix](https://github.com/Rezmason/matrix)、
[vanta](https://github.com/tengbao/vanta)、
[particles.js](https://github.com/VincentGarreau/particles.js)、
[fireworks-js](https://github.com/crashmax-dev/fireworks-js)、
[FlipClock](https://github.com/objectivehtml/FlipClock)、
[three.js](https://github.com/mrdoob/three.js)（其他九款螢幕保護程式）、
[Stickman](https://github.com/MohamedNofal/stickman)（免電腦 adb）。

由 Kenneth 與 Anthropic 的 **[Claude Code](https://claude.com/claude-code)** 一起製作。

<div align="center">
<br>
<sub>與 Apple、Amazon、Google 無關。Apple TV、Fire TV、Google TV 和 Android TV 為其各自擁有者的商標。</sub>
</div>
