<div align="center">

<img src="docs/banner.png" alt="Glass Pro Launcher 圖示" width="360">

# Glass Pro Launcher

### 在 Fire TV 上，享受 Apple TV 的感覺。

簡潔的 Apple TV 風格電視桌面，適用於 Fire TV 和 Android TV。
沒有廣告，沒有雜物，不需要電腦。

[English](README.md) · **繁體中文** · [简体中文](README.zh-CN.md) · [日本語](README.ja.md) · [한국어](README.ko.md) · [Français](README.fr.md)

<br>

<img src="docs/home.jpg" alt="Glass Pro Launcher 主畫面" width="900">

</div>

## 特色

<table>
  <tr>
    <td width="50%" valign="top">
      <h3>✨ Apple TV 風格，乾淨</h3>
      大玻璃圖塊、Dock 列和時鐘。沒有推廣內容，沒有廣告。往下捲動，所有應用程式整齊排列。
    </td>
    <td width="50%" valign="top"><img src="docs/all-apps.jpg" alt="所有應用程式"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>💻 不需要電腦和 adb</h3>
      Glass Pro Launcher 會在電視上自己設定權限。勾選一次<b>一律允許</b>就完成：
      <b>設定 › ADB Shell</b> 出現綠點，還可以直接在電視上執行 adb 指令。
      <br><br>
      🟢 <b>綠點：</b>一切就緒（Home 鍵、正在播放、系統設定權限）。<br>
      🔴 <b>紅點：</b>缺少權限，例如重新安裝後。開啟 <b>ADB Shell › 重新設定權限</b>即可。<br>
      <sub>每次打開設定時檢查一次。</sub>
      <br><br>
      <sub>設定期間會短暫開啟 VPN（只用來連接電視本身的 adb，資料不會離開電視），完成後立即關閉。</sub>
    </td>
    <td valign="top"><img src="docs/settings.jpg" alt="設定選單，ADB Shell 旁有綠點"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>🎵 正在播放</h3>
      頂欄顯示正在播放的歌曲和專輯封面。按 OK 開啟該應用程式，按 Menu 播放或暫停。沒有播放時自動隱藏。
    </td>
    <td valign="top"><img src="docs/now-playing.jpg" alt="正在播放"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>📶 網路與藍牙狀態</h3>
      焦點停在 Wi-Fi 或藍牙按鈕半秒就會顯示。Wi-Fi 顯示網路名稱、頻段、Wi-Fi 規格和訊號（例如 <i>5 GHz | Wi-Fi 6 | 訊號 80%</i>），有線網路和離線也會顯示。藍牙列出已配對的裝置：🟢 已連線，🔴 未連線。焦點移開就消失，按 OK 照樣開啟電視的設定。
    </td>
    <td valign="top"><img src="docs/status.jpg" alt="頂欄按鈕下方的有線網路與藍牙狀態"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>🙈 隱藏任何應用程式</h3>
      預裝了用不著的應用程式？在它上面按 Menu（或長按 OK），選<b>隱藏</b>。設定 › 已隱藏的應用程式可以找回。
    </td>
    <td valign="top"><img src="docs/app-menu.jpg" alt="應用程式選單"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>↔️ 自訂排序</h3>
      用<b>移動</b>把應用程式放到 Dock 列或下方任何位置。
    </td>
    <td valign="top"><img src="docs/move.jpg" alt="移動應用程式"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>🎨 自訂名稱和圖示</h3>
      <b>重新命名</b>任何應用程式，並用「下載」資料夾裡的圖片作為圖示。
    </td>
    <td valign="top"><img src="docs/customize.jpg" alt="重新命名、更換圖示"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>🔗 捷徑</h3>
      不想放在主畫面、但偶爾要用的應用程式，可以加入<b>捷徑</b>再隱藏，從頂欄的 🔗 按鈕開啟。
    </td>
    <td valign="top"><img src="docs/shortcuts.jpg" alt="捷徑選單"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>🌏 11 種語言</h3>
      包括繁體中文和简体中文，在設定 › 語言中選擇，不受電視系統語言影響。
    </td>
    <td valign="top"><img src="docs/language.jpg" alt="語言選單"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>🎏 錦鯉池螢幕保護</h3>
      跟隨你所在地的真實天色：日出、日落、霧、雨和黑夜。在設定 › 螢幕保護中選擇開始時間。
    </td>
    <td valign="top"><img src="docs/pond.jpg" alt="夜晚的錦鯉池"></td>
  </tr>
  <tr>
    <td colspan="2" valign="top">
      <h3>🎬 用自己的相片或影片做背景</h3>
      在手機選一張相片或一段短片，就會成為主畫面的背景。影片會先在電視上試播，只採用電視播得順的。
      開啟「<b>閒置時淡出</b>」後，10 秒沒有按按鈕，Dock 和頂列按鈕就會淡出，只留下時鐘；再按一下只會把它們叫回來。
      <br><br>
      <img src="docs/live-background.gif" alt="貓咪影片做背景：Dock 和按鈕淡出，只剩時鐘，之後再出現" width="640">
    </td>
  </tr>
  <tr>
    <td valign="top">
      <h3>🪟 透明玻璃、縮小 Dock</h3>
      三種玻璃樣式：<b>基本</b>、<b>毛玻璃</b>（面板會模糊後面的畫面）和<b>透明</b>（幾乎看不見的面板，文字和選取框加上柔和陰影，保持清楚）。用影片做背景時，高階電視和 Android 12 以上的中階電視，毛玻璃會即時跟著影片變化（由 GPU 負責模糊）。
      Dock 可以設成 60% 至 100%，露出更多背景；進入 App 格時會變回原大小。
    </td>
    <td valign="top"><img src="docs/clear-glass.jpg" alt="影片背景上的透明玻璃和縮小的 Dock"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>📱 用手機做進階設定</h3>
      在頂列的 <b>QR</b> 按鈕按 OK，用手機掃描，就會在手機開啟設定頁（同一個網絡，資料不會離開你家）：
      幫 App 改名、裁剪自訂圖示、用相片或短片做背景、選毛玻璃或透明玻璃、開關 Dock 背光、將 Dock 縮細或閒置時淡出，以及把全部設定備份成檔案、在另一部電視還原。「更多」分頁還有螢幕保護程式（可在電視上預覽）、更新、可以在手機打指令並看到結果的 ADB Shell，以及前往 GitHub 的連結。
      按一下，電視即時更新。Glass Pro Launcher 會量度電視畫面是否流暢，較重的效果只留給應付得來的電視；
      萬一某個改動令它當機，會以安全模式和基本外觀重新啟動。
    </td>
    <td valign="top"><img src="docs/phone-settings.jpg" alt="手機設定頁的「顯示」分頁：玻璃樣式、Dock 大小拉桿、閒置時淡出" width="400"></td>
  </tr>
  <tr>
    <td colspan="2" valign="top">
      <h3>🪶 開源、輕巧</h3>
      只有約 <b>1.5 MB</b>，沒有追蹤，沒有廣告，原始碼全部公開。
    </td>
  </tr>
</table>

**另外：** 🏠 Home 鍵永遠回到 Glass Pro Launcher · ⬆️ 從 GitHub 自動更新

## 安裝

1. **在電視上：** 設定 › My Fire TV › About，連按名稱 7 次。在 Developer Options 開啟 **ADB debugging** 和
   Downloader 的 **Install unknown apps**。
2. **安裝 APK：** 從 Appstore 下載 **Downloader**，輸入以下網址：

   ```
   https://github.com/kennethlo321/glass-pro-launcher/releases/latest/download/GlassProLauncher.apk
   ```

3. **開啟 Glass Pro Launcher**，接受 VPN 請求，勾選**一律允許**。完成，按 Home 鍵即可。

之後的新版本可在電視上的**設定 › 更新**安裝。自行編譯或用電腦設定權限，請看[英文版說明](README.md#get-it)。

## 推薦：BV Pro

<a href="https://github.com/kennethlo321/bv-pro"><img src="https://raw.githubusercontent.com/kennethlo321/bv-pro/master/icon.png" alt="BV Pro" width="120"></a>

[BV Pro](https://github.com/kennethlo321/bv-pro) 是同一作者的 Android TV 嗶哩嗶哩用戶端，採用同樣的玻璃風格介面，播放更穩定，並會每天自動檢查更新。

## 鳴謝

Glass Pro Launcher 建基於以下開源項目，詳情見[英文版](README.md#credits-and-licences)：
[Glass TV](https://github.com/R4maa/glass-tv-launcher)（R4maa）、
[Fire TV Glass](https://github.com/ivantrj/firetv-glass-launcher)（ivantrj）、
[nagomi](https://github.com/msk1039/nagomi)（錦鯉池，僅限非商業用途）、
[Stickman](https://github.com/MohamedNofal/stickman)（免電腦 adb）。

由 Kenneth 與 Anthropic 的 **[Claude Code](https://claude.com/claude-code)** 一起製作。

<div align="center">
<br>
<sub>與 Apple、Amazon、Google 無關。Apple TV、Fire TV、Google TV 和 Android TV 為其各自擁有者的商標。</sub>
</div>
