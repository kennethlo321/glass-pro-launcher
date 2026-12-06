<div align="center">

<img src="docs/banner.png" alt="Glass Pro Launcher のアイコン" width="360">

# Glass Pro Launcher

### Fire TV で、Apple TV のような使い心地を。

Fire TV と Android TV のための、Apple TV 風のシンプルなホーム画面です。
広告なし、ごちゃごちゃなし、パソコン不要。

[English](README.md) · [繁體中文](README.zh-TW.md) · [简体中文](README.zh-CN.md) · **日本語** · [한국어](README.ko.md) · [Français](README.fr.md)

<br>

<img src="docs/home.jpg" alt="Glass Pro Launcher のホーム画面" width="900">

</div>

## 特長

<table>
  <tr>
    <td width="50%" valign="top">
      <h3>✨ Apple TV 風のすっきりデザイン</h3>
      ガラス風の大きなタイル、Dock と時計だけ。おすすめ枠も広告もありません。下へスクロールすると、すべてのアプリが整然と並びます。
    </td>
    <td width="50%" valign="top"><img src="docs/all-apps.jpg" alt="すべてのアプリ"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>💻 パソコンも adb も不要</h3>
      Glass Pro Launcher はテレビ上で自分で権限を設定します。<b>常に許可</b>に一度チェックを入れるだけで完了。
      <b>設定 › ADB Shell</b> に緑の点が付き、テレビ上で adb コマンドも実行できます。
      <br><br>
      🟢 <b>緑:</b> すべて設定済み（ホームボタン、再生中の表示、設定の権限）。<br>
      🔴 <b>赤:</b> 権限が足りません（再インストール後など）。<b>ADB Shell › 権限をもう一度設定</b> を開いてください。<br>
      <sub>点の色は「設定」を開くたびに確認されます。</sub>
      <br><br>
      <sub>設定中だけ VPN を一時的にオンにします（テレビ自身の adb に接続するためだけで、データはテレビの外に出ません）。終わるとすぐにオフになります。</sub>
    </td>
    <td valign="top"><img src="docs/settings.jpg" alt="ADB Shell の横に緑の点がある設定メニュー"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>🎵 再生中の曲</h3>
      再生中の曲とアルバムアートを上部バーに表示。OK でそのアプリを開き、Menu で再生・一時停止。何も再生していないときは表示されません。
    </td>
    <td valign="top"><img src="docs/now-playing.jpg" alt="再生中の曲"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>📶 ネットワークと Bluetooth の状態</h3>
      Wi-Fi または Bluetooth ボタンに 0.5 秒フォーカスを置くと表示されます。Wi-Fi はネットワーク名・周波数帯・Wi-Fi 規格・電波（例：<i>5 GHz | Wi-Fi 6 | 電波 80%</i>）、有線 LAN やオフラインも表示します。Bluetooth はペアリング済みのデバイスを一覧表示：🟢 接続中、🔴 未接続。フォーカスを外すと消え、OK はこれまでどおりテレビの設定を開きます。
    </td>
    <td valign="top"><img src="docs/status.jpg" alt="上部バーのボタンの下に表示される有線 LAN と Bluetooth の状態"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>🙈 どのアプリも非表示に</h3>
      使わないプリインストールアプリは、Menu（または OK 長押し）で <b>非表示</b> に。「設定 › 非表示のアプリ」から戻せます。
    </td>
    <td valign="top"><img src="docs/app-menu.jpg" alt="アプリのメニュー"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>↔️ 好きな並び順に</h3>
      <b>移動</b> で、アプリを Dock やその下の好きな位置に動かせます。
    </td>
    <td valign="top"><img src="docs/move.jpg" alt="アプリの移動"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>🎨 名前とアイコンを自由に</h3>
      どのアプリも <b>名前を変更</b> でき、「ダウンロード」フォルダの画像をアイコンにできます。
    </td>
    <td valign="top"><img src="docs/customize.jpg" alt="名前の変更とアイコンの変更"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>🔗 ショートカット</h3>
      ホーム画面には置きたくないけれど、たまに使うアプリは <b>ショートカット</b> に追加して非表示に。上部バーの 🔗 ボタンから開けます。
    </td>
    <td valign="top"><img src="docs/shortcuts.jpg" alt="ショートカットのメニュー"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>🌏 11 言語対応</h3>
      日本語を含む 11 言語。テレビ本体の言語に関係なく、「設定 › 言語」で選べます。
    </td>
    <td valign="top"><img src="docs/language.jpg" alt="言語メニュー"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>🎏 鯉の池スクリーンセーバー</h3>
      お住まいの地域の実際の空模様に合わせて変化します：日中、夕焼け、霧、雨、夜。開始までの時間は「設定 › スクリーンセーバー」で選べます。
    </td>
    <td valign="top"><img src="docs/pond.jpg" alt="夜の鯉の池"></td>
  </tr>
  <tr>
    <td colspan="2" valign="top">
      <h3>🎬 自分の写真や動画を背景に</h3>
      スマホで写真や短い動画を選ぶと、ホーム画面の背景になります。動画はまずテレビで試しに再生し、滑らかに再生できるものだけを使います。
      <b>操作がないときにフェードアウト</b> をオンにすると、ボタンを 10 秒押さないと Dock と上部バーのボタンが消え、時計だけが残ります。次に押すと元に戻るだけです。
      <br><br>
      <img src="docs/live-background.gif" alt="猫の動画が背景：Dock とボタンが消えて時計だけになり、また戻る" width="640">
    </td>
  </tr>
  <tr>
    <td valign="top">
      <h3>🪟 クリアガラスと小さな Dock</h3>
      ガラスは 3 種類：<b>ベーシック</b>、<b>すりガラス</b>（パネルの後ろをぼかす）、<b>クリア</b>（ほとんど見えないパネル。文字と選択枠に柔らかい影が付き、読みやすいまま）。動画の背景では、ハイエンドのテレビと Android 12 以降のミドルクラスのテレビで、すりガラスが動画に合わせてリアルタイムに変わります（ぼかしは GPU が担当）。
      Dock は 60% から 100% まで設定でき、背景をより多く見せられます。アプリ一覧では元の大きさに戻ります。
    </td>
    <td valign="top"><img src="docs/clear-glass.jpg" alt="動画の背景の上のクリアガラスと小さな Dock"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>📱 スマホから詳細設定</h3>
      上のバーの <b>QR</b> ボタンで OK を押してスキャンすると、スマホに設定ページが開きます（同じネットワーク内だけで、データは家の外に出ません）。
      アプリ名の変更、アイコンの切り抜き、写真や短い動画の背景、すりガラスやクリアガラス、Dock の光、Dock の縮小や操作がないときのフェードアウト、設定のファイルへのバックアップと別のテレビでの復元ができます。「その他」タブには、スクリーンセーバー（テレビでプレビュー可）、アップデート、スマホでコマンドを入力して結果を読める ADB Shell、GitHub へのリンクもあります。
      タップするとテレビがすぐ変わります。Glass Pro Launcher はテレビの描画の滑らかさを測り、重い効果は余裕のあるテレビだけで使います。
      万一ある変更でクラッシュしたら、一度だけ基本の見た目のセーフモードで起動します。
    </td>
    <td valign="top"><img src="docs/phone-settings.jpg" alt="スマホの設定ページの「表示」タブ：ガラスの種類、Dock のサイズのスライダー、操作がないときのフェードアウト" width="400"></td>
  </tr>
  <tr>
    <td colspan="2" valign="top">
      <h3>🪶 オープンソースで軽量</h3>
      わずか約 <b>1.5 MB</b>。トラッキングも広告もなく、ソースコードはすべて公開しています。
    </td>
  </tr>
</table>

**ほかにも:** 🏠 ホームボタンでいつでも Glass Pro Launcher に戻る · ⬆️ GitHub から自動アップデート

## インストール

1. **テレビで:** 設定 › My Fire TV › バージョン情報 で、名前を 7 回クリック。開発者オプションで
   **ADB デバッグ** と、Downloader の **不明なアプリのインストール** をオンにします。
2. **APK をインストール:** アプリストアから **Downloader** を入れて、次のアドレスを開きます。

   ```
   https://github.com/kennethlo321/glass-pro-launcher/releases/latest/download/GlassProLauncher.apk
   ```

3. **Glass Pro Launcher を開き**、VPN のリクエストを許可して **常に許可** にチェック。これで完了です。ホームボタンを押してください。

新しいバージョンはテレビの **設定 › アップデート** からインストールできます。自分でビルドする方法やパソコンから権限を設定する方法は [英語版](README.md#get-it) をご覧ください。

## おすすめ：BV Pro

<a href="https://github.com/kennethlo321/bv-pro"><img src="https://raw.githubusercontent.com/kennethlo321/bv-pro/master/icon.png" alt="BV Pro" width="120"></a>

[BV Pro](https://github.com/kennethlo321/bv-pro) は同じ作者による Android TV 向けの bilibili クライアントです。同じガラス風デザインで再生がより安定し、毎日自動で更新を確認します。

## クレジット

Glass Pro Launcher は次のオープンソースプロジェクトをもとにしています。詳しくは [英語版](README.md#credits-and-licences) をご覧ください。
[Glass TV](https://github.com/R4maa/glass-tv-launcher)（R4maa）、
[Fire TV Glass](https://github.com/ivantrj/firetv-glass-launcher)（ivantrj）、
[nagomi](https://github.com/msk1039/nagomi)（鯉の池、非商用のみ）、
[Stickman](https://github.com/MohamedNofal/stickman)（パソコン不要の adb）。

Kenneth と Anthropic の **[Claude Code](https://claude.com/claude-code)** で作りました。

<div align="center">
<br>
<sub>Apple、Amazon、Google とは関係ありません。Apple TV、Fire TV、Google TV、Android TV は各社の商標です。</sub>
</div>
