https://github.com/user-attachments/assets/ac499329-61bc-4525-8dd3-3938fce4cd9b

<div align="center">

<img src="../banner.png" alt="Glass Pro Launcher のアイコン" width="360">

# Glass Pro Launcher

### Android TV / Fire TV で、Apple TV のような使い心地を。

Fire TV と Android TV のための、Apple TV 風のシンプルなホーム画面です。
広告なし、ごちゃごちゃなし、パソコン不要。

[English](../../README.md) · [繁體中文](README.zh-TW.md) · [简体中文](README.zh-CN.md) · [Bahasa Indonesia](README.id.md) · [Čeština](README.cs.md) · [Deutsch](README.de.md) · [Español](README.es.md) · [Français](README.fr.md) · [Italiano](README.it.md) · [Nederlands](README.nl.md) · [Polski](README.pl.md) · [Português (Brasil)](README.pt-BR.md) · [Tiếng Việt](README.vi.md) · [Türkçe](README.tr.md) · [Русский](README.ru.md) · [Українська](README.uk.md) · [हिन्दी](README.hi.md) · [ไทย](README.th.md) · **日本語** · [한국어](README.ko.md)

</div>

## 特長

### 💻 設定はすべてパソコン不要

**Android 7 から最新の Android TV・Google TV・Fire TV まで**対応。権限の設定も ADB コマンドの実行も、テレビかスマホだけでできます：

- **直接接続：** ポート 5555 を使います。ローカル VPN はテレビ自身につなぐために少しの間だけ開き、自動で閉じます。
- **ペア設定コード接続：** ワイヤレス デバッグの 6 桁の数字を使います（Android 11 以降）。暗号化 TLS で通信し、VPN は不要です。
- **つながったままにはなりません：** Glass Pro Launcher が ADB を使うのは、設定のときと、自分でコマンドを実行したときだけで、終わると切断します。設定後はデバッグをオフにしても、ホームボタンはそのまま使えます。
- **緑のランプ：** **設定 › ADB Shell** が緑 🟢 になれば完了です。
- **ホームボタン：** Android 13 以降では、更新で効かなくなることがあります。ペア設定コードで設定したテレビは自動で修復するか、**今すぐ修復**を表示します。

うまくいかない場合は[パソコンから権限を設定](../../README.md#get-it)できます。

<p align="center"><img src="../setup-6.0.jpg" alt="テレビとスマホでの 5 つの設定手順" width="720"></p>

1. <sub>言語を選ぶ</sub>
2. <sub>接続方法を選ぶ</sub>
3. <sub>QR コードを読み取る</sub>
4. <sub>スマホで権限を設定する</sub>
5. <sub>緑のランプが点けば完了</sub>

### 🪶 わずか 920 KB

スマホの写真 1 枚より小さいことがほとんど。すぐにダウンロードでき、テレビの容量も圧迫しません。オープンソース、トラッキングなし、広告なし。

### 🧩 自作ウィジェット

バスの到着時刻、株価、天気など、見たいものを書くだけ。好きな AI がウィジェットを作り、ホーム画面の数字は常に更新されます。

<p align="center"><img src="../widgets-6.0.jpg" alt="Dock の上のウィジェット：RAM の空き、次の祝日、ドル、天気" width="640"></p>

1. スマホのページで **その他 › 自作ウィジェット** を開き、見たいものを書きます。
2. **プロンプトをコピー**を押し、好きな AI のチャットに貼り付けます。API KEY は不要です。
3. 回答を貼り付け、プレビューを確認してテレビに追加します。

<p align="center"><img src="../make-widget-6.0.jpg" alt="自作ウィジェット" width="640"></p>

**何を置きますか？** 公開されているデータがあれば、テレビに表示できます。自分の言葉で伝えてください：

- 次のロケット打ち上げ 3 件
- 今のオーロラの強さをメーターで
- 宇宙ステーションの今の速さ
- ドル円と 1 か月の推移
- 次の祝日まであと何日か
- 好きなゲームを今何人が遊んでいるか
- 世界の最新の地震

<p align="center"><img src="../widgets-space-6.0.jpg" alt="宇宙のウィジェット：ロケット打ち上げ、宇宙ステーション、オーロラ" width="640"></p>

<p align="center"><img src="../widgets-world-6.0.jpg" alt="Dock の上のウィジェット：バンフの気温、最新の地震、ビットコインの 1 か月の推移" width="640"></p>

ウィジェットは Dock のすぐ上に並び、場所は 4 つあります（コンパクトな時計と小さい Dock では 3 つ）。正方形は 1 つ分、横長は 2 つ分です。形、順番、高さはスマホのページで選べ、低くすると内容が自動で並び替わり、縮小されます。コンパクトな時計では、時計のある側から並びます。メニューを開くと消え、Dock が消えるとその位置まで下がります。ウィジェットを置くと、選択中のアプリ名は表示されません。スマホのページで、Dock と一緒にフェードアウトさせるか、Dock が消えている間だけ表示するかを選べます。

**テレビ自体の情報：** 空き RAM、空き容量、起動時間を、リング、メーター、ブロック、水位、数字で示すウィジェットが 10 種類あります。同じページの**テレビの状態**を開き、タップして追加します。一覧は開いたときだけ GitHub から読み込み、テレビの情報が外に送られることはありません。この情報を使って、AI に別のウィジェットを作ってもらうこともできます。

<p align="center"><img src="../widgets-tv-6.0.jpg" alt="ストレージと RAM の空きを水位、バー、メーター、ブロックで表示" width="640"></p>

データはテレビが公開元から直接取得します。AI が必要なのは作るときだけです。ログインが必要なデータは表示できません。

### ✨ Apple TV のようにすっきり

大きなガラスのタイル、静かな Dock と時計。広告もおすすめ枠もありません。下を押すと、すべてのアプリが整然と並びます。

<p align="center"><img src="../home-5.2.jpg" alt="ホーム画面：大きな時計、丸いボタン、ガラスの Dock" width="368"> <img src="../all-apps-5.2.jpg" alt="Dock の下に並ぶすべてのアプリ" width="368"></p>

### 🎬 自分の動画を背景に

スマホから写真や短い動画（最大 4K）を送ると、ホーム画面の背景になります。動画はまずテレビで試し再生し、なめらかに再生できるものだけを使います。

リモコンを置いてしばらくすると Dock が消え、時計と動画だけが残ります。ボタンを押せば戻ります。

<p align="center"><img src="../live-background-5.4.webp" alt="動画が背景：Dock とボタンが消えて時計だけになる" width="640"></p>

### 🪟 本物のガラス

- **すりガラス**は動画をリアルタイムでぼかし、**クリア**は背景を透かし、**ベーシック**はいちばんシンプルです。
- **コンパクト**は時刻を小さなガラスのカプセルに収め、左右どちらにも置けます。上に移動するとボタンが弾けるように開き、音楽の再生中は伸びて曲名を表示します。
- メニューとフォーカス枠は動くたびに軽く弾みます。

下の画像は上からベーシック、すりガラス、クリアガラス。縁が光をとらえ、やわらかな影で奥行きが出て、縁は本物のガラスのように背景を曲げます。画面効果を「画質」にするとすべて見られます。

<p align="center"><img src="../glass-5.2.jpg" alt="ベーシック、すりガラス、クリアガラスの Dock" width="640"></p>

<p align="center"><img src="../glass-menus-5.2.jpg" alt="すりガラスのアプリメニューとネットワークの状態" width="640"></p>

### 📱 スマホで設定

テレビの **QR** ボタンをスマホで読み取ると：

- 背景、ガラス、Dock、アイコンを変更
- アプリをドラッグして並べ替え（Dock への出し入れも）
- 直接接続かペア設定コードで権限を設定
- HDMI 入力に名前を付け、使わない入力を非表示に
- 設定をバックアップして別のテレビで復元

すべて家のネットワーク内で完結します。

**ADB Shell** · *このスマホにコマンドの実行を許可しますか？* スマホが接続されるたびに 1 回だけ確認します。自分のスマホだけを許可してください。

<p align="center"><img src="../phone-tabs-6.0.jpg" alt="スマホのページのすべてのタブ" width="720"></p>

### 📦 スマホからアプリをインストール・更新

- **APK を送信**：スマホで .apk、.apks、.xapk を選ぶだけでテレビにインストール。Downloader も USB も不要です。
- **GitHub 購読**：アプリを GitHub のページに紐づけると、自分で更新できないアプリも常に最新に保たれます。

<p align="center"><img src="../phone-more-5.2.jpg" alt="スマホのページの APK を送信と GitHub 購読" width="320"></p>

### 🎮 ホーム画面から HDMI 入力へ

テレビにつないだゲーム機やレコーダーへ、ホーム画面から直接切り替えられます。**戻る**または**ホーム**ボタンですぐに戻れます。

スマホのページの**その他 › HDMI 入力**で、Wi-Fi、Bluetooth、ショートカットのどのボタンと置き換えるかを選び、入力ごとに名前の変更や非表示ができます。

HDMI 端子があり、他のアプリでの表示を許可しているテレビ向けです。HDMI 入力のないボックス型やスティック型では表示されません。

<p align="center"><img src="../hdmi-5.2.jpg" alt="ホーム画面の HDMI メニュー。最初の入力の名前は Nintendo Switch" width="480"> <img src="../phone-inputs-5.2.jpg" alt="スマホのページで HDMI 入力の名前を変えたり隠したりする" width="160"></p>

### 🎨 自分好みに

アプリでメニューを押すか **OK を長押し**すると、**移動**、**非表示**、**名前の変更**、自分の**アイコン**への変更ができます。たまにしか使わないアプリは 🔗 ボタンの**ショートカット**へ。

<p align="center"><img src="../app-menu-5.2.jpg" alt="アプリのすぐそばに開くメニュー：アプリ情報、移動、非表示、名前の変更など" width="640"></p>

### 🎏 10 種類のスクリーンセーバー

鯉の池、流れる色彩、3D パイプ、デジタルレイン、夕暮れの鳥、波、星をつなぐ線、花火、パタパタ時計、海の夕日。**設定 › スクリーンセーバー** かスマホで選び、始まるまでの時間を決めます。Android 14 以降では、テレビ本体のスクリーンセーバーになります。

<p align="center"><img src="../screensavers-6.0.jpg" alt="10 種類のスクリーンセーバー" width="720"></p>

選んだものは一度ダウンロードすれば、オフラインでも動きます。テレビに残るのは選んだ 1 つだけで、スマホのページの**このテレビから削除**で完全に消せます。最初に設定されている鯉の池は、あなたの地域の本当の空に合わせて変わります：晴れ、夕暮れ、霧、雨、夜。

**自分で作ることもできます：** スマホのページで **メイン › 自作スクリーンセーバー** を開き、見たい映像を書きます。プロンプトを好きな AI のチャットに貼り付け、回答を貼り付けると、テレビでプレビューできます。エラーがあるときや滑らかに動かないときは、AI に送り返す文章がページに表示されます。別のスクリーンセーバーを選んでも自作のものはテレビに残り、ネットワークには接続できません。**その他 › バックアップ** で、ウィジェットと一緒に 1 つのファイルに保存されます。

<p align="center"><img src="../make-screensaver-6.0.jpg" alt="自作スクリーンセーバー" width="640"></p>

**この 3 つは、それぞれ一文から始まりました：** 雪の湖のオーロラ、古い町の空に昇るランタン、深海で光るクラゲ。アプリのプロンプトを使って AI が書いたもので、テレビでそのまま動きます。

<p align="center"><img src="../screensavers-own-6.0.jpg" alt="AI が書いた 3 つのスクリーンセーバー：オーロラ、ランタン、クラゲ" width="640"></p>

### 🧹 プリインストールアプリを無効化

スマホのページで「**メイン › ADB Shell › プリインストールアプリを無効化**」を開き、使わないアプリにチェックを入れて、テレビで「**許可**」を押します。削除はしません。アプリを無効にするだけなので、いつでも 1 つずつ、またはまとめて復元できます。

Glass Pro Launcher をアンインストールする前に、「**すべて復元**」を押してください。テレビのシステムの制限で無効にできないアプリもあります。リストは Gathin23 さんの [cleanyourtv](https://github.com/Gathin23/cleanyourtv) のものです。

### 🌏 20 言語

English, 繁體中文, 简体中文, Bahasa Indonesia, Čeština, Deutsch, Español, Français, Italiano, Nederlands, Polski, Português (Brasil), Tiếng Việt, Türkçe, Русский, Українська, हिन्दी, ไทย, 日本語, 한국어。テレビの言語設定に関係なく選べます。

<p align="center"><img src="../language-5.2.jpg" alt="言語メニュー" width="640"></p>

### ほかにも

- 🎵 上部に**再生中の曲**（長い曲名は一度スクロールして全部表示。ホーム画面ではリモコンの早戻し / 早送りで前後の曲へ）。
- 📶 **Wi-Fi、有線 LAN、Bluetooth** の状態をひと目で。
- 🏠 **ホームボタン**でいつでも Glass Pro Launcher の Dock の先頭アプリに戻る（Fire OS 6 でも）。
- 🆕 アップデートのたびに**更新内容**を表示（見逃したアップデートの要点も）。
- ⬆️ GitHub から**自動アップデート**。
- 🛡️ 設定で問題が起きても**安全な表示**で起動。

## 🔐 初回起動：Glass Pro Launcher が求める権限

Glass Pro Launcher を応援していただきありがとうございます！

**設定方法は 2 つ**（初回起動の画面で順を追って説明します）

- **直接接続**（Fire TV、またはポート 5555 が開いている Android TV）：**ADB デバッグ** をオンにして「直接接続」を選びます。次の 2 つの確認が表示されます：
  1. **接続リクエスト（VPN）：** 一度だけ使用し、テレビ本体の ADB に接続するためのものです。どのサーバーも経由せず、設定が終わると自動的に閉じます。
  2. **「USB デバッグを許可しますか？」：** 「常に許可」にチェックを入れて「OK」を押してください。
- **ペア設定コード接続**（Google TV、または「ペア設定コードによるデバイスのペア設定」があるテレビ）：**ワイヤレス デバッグ** をオンにして「ペア設定コード接続」を選び、スマホで QR コードを読み取って 6 桁の数字を入力します。VPN の確認は出ません。

**有効にする権限**（すべてテレビ上で完了し、パソコンは不要です）

- `WRITE_SECURE_SETTINGS`：ホームボタンのサービスをオンのまま保つ
- `ACCESS_FINE_LOCATION`：Wi-Fi 名を読み取る（位置情報は読み取りません）
- `READ_EXTERNAL_STORAGE` / `READ_MEDIA_IMAGES` (Android 13+)：「アイコンを変更」で写真を選ぶ
- `REQUEST_INSTALL_PACKAGES`：アプリから直接アップデートをインストール
- 通知へのアクセス：「再生中」で曲の情報を表示し、再生を操作
- ユーザー補助サービス：ホームボタンで Glass Pro Launcher に戻り、操作のない時間を検知してスクリーンセーバーを表示
- `BLUETOOTH_CONNECT`（Android 12 以降）：Bluetooth ボタンにオン / オフを表示
- `ACCESS_RESTRICTED_SETTINGS`（Android 13 以降）：サイドロードしたアプリでもホームボタンのサービスを有効に保つ（Google TV では手動の「制限付き設定を許可」が表示されないことが多い）
- `GET_USAGE_STATS`、`SYSTEM_ALERT_WINDOW`、`DUMP`（Fire OS 6 のみ）：Fire OS 6 はホームボタンのサービスに対応していないため、これらで代わりを務め、スクリーンセーバーのために操作のない時間を検知

**ADB Shell の緑のランプ**

設定完了後は設定 › ADB Shell が緑色になります。サービスをオフにした場合、大型システム更新後、または再インストール後は赤くなります。設定 › ADB Shell から再設定するか、スマホ画面のペア設定コードで再接続してください。黄色は、権限は設定済みでもホームボタンのサービスが動いていない状態です。同じ画面で「ホームボタンのサービスを再起動」を選んでください。

## インストール

1. **テレビで:** 設定 › My Fire TV › バージョン情報 で、名前を 7 回クリック。開発者向けオプションで
   **ADB デバッグ** と、Downloader の **不明なアプリのインストール** をオンにします。
   Google TV / Android TV：設定 › システム › デバイス情報 で、**Android TV の OS ビルド** を選んで決定ボタンを 7 回押します。
2. **APK をインストール:** アプリストアから **Downloader** を入れて、コード **7175518** か、次のアドレスを入力します。

   ```
   https://github.com/kennethlo321/glass-pro-launcher/releases/latest/download/GlassProLauncher.apk
   ```

3. **Glass Pro Launcher を開き**、上の説明に沿って **直接接続** か **ペア設定コード接続** を選びます。これで完了です。ホームボタンを押してください。

新しいバージョンはテレビの **設定 › アップデート** からインストールできます。アップデートは 1 つずつ行われ、インストール中はホーム画面に表示されます。自分でビルドする方法やパソコンから権限を設定する方法は [英語版](../../README.md#get-it) をご覧ください。

## ☕ Glass Pro Launcher を応援する

Glass Pro Launcher は無料で、広告もトラッキングもありません。自分の時間を使って作っています。気に入ってもらえたら、コーヒー 1 杯の応援が今後の改善の力になります。ありがとうございます！

<a href="https://buymeacoffee.com/kennethlo1w"><img src="https://cdn.buymeacoffee.com/buttons/v2/default-yellow.png" alt="Buy Me a Coffee" height="50"></a>

## 同作者の他のアプリ

<table>
<tr>
<td width="112"><a href="https://github.com/kennethlo321/bv-pro"><img src="https://raw.githubusercontent.com/kennethlo321/suboverlay/main/docs/icons/bv-pro.png" alt="BV Pro" width="88"></a></td>
<td><a href="https://github.com/kennethlo321/bv-pro"><b>BV Pro</b></a><br>同じガラスデザインの Android TV 用 Bilibili クライアント。</td>
</tr>
<tr>
<td width="112"><a href="https://github.com/kennethlo321/suboverlay"><img src="https://raw.githubusercontent.com/kennethlo321/suboverlay/main/docs/icons/suboverlay.png" alt="SubOverlay" width="88"></a></td>
<td><a href="https://github.com/kennethlo321/suboverlay"><b>SubOverlay</b></a><br>Android スマートフォン・タブレット・テレビ（Fire TV を含む）向けの遅延ゼロ二言語フローティング字幕アシスタント。</td>
</tr>
</table>

## クレジット

Glass Pro Launcher は次のオープンソースプロジェクトをもとにしています。詳しくは [英語版](../../README.md#credits-and-licences) をご覧ください。
[Glass TV](https://github.com/R4maa/glass-tv-launcher)（R4maa）、
[Fire TV Glass](https://github.com/ivantrj/firetv-glass-launcher)（ivantrj）、
[nagomi](https://github.com/msk1039/nagomi)（鯉の池、非商用のみ）、
[WebGL-Fluid-Simulation](https://github.com/PavelDoGreat/WebGL-Fluid-Simulation)、
[pipes](https://github.com/1j01/pipes)、
[matrix](https://github.com/Rezmason/matrix)、
[vanta](https://github.com/tengbao/vanta)、
[particles.js](https://github.com/VincentGarreau/particles.js)、
[fireworks-js](https://github.com/crashmax-dev/fireworks-js)、
[FlipClock](https://github.com/objectivehtml/FlipClock)、
[three.js](https://github.com/mrdoob/three.js)（ほかの 9 種類のスクリーンセーバー）、
[Stickman](https://github.com/MohamedNofal/stickman)（パソコン不要の adb）。

Kenneth と Anthropic の **[Claude Code](https://claude.com/claude-code)** で作りました。

<div align="center">
<br>
<sub>Apple、Amazon、Google とは関係ありません。Apple TV、Fire TV、Google TV、Android TV は各社の商標です。</sub>
</div>
