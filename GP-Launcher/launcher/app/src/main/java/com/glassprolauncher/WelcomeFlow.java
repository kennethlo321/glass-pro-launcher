package com.glassprolauncher;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;

/**
 * First-install-only onboarding flow (Language picker -> Welcome to Glass Pro Launcher -> ADB setup).
 * Strictly skipped on every app update so existing users never see it. Only someone who left it at the language picker
 * and then updated (a newer APK installed by hand) gets it again: they never set anything up.
 */
final class WelcomeFlow {
    private static final String PREFS = "home";
    private static final String KEY_SHOWN = "welcomeShown";
    private static final String KEY_PENDING_WELCOME = "welcomePending";
    private static final String KEY_PAIRING = "welcomePairing";

    private WelcomeFlow() {}

    static boolean shouldShow(Context ctx) {
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        if (prefs.getBoolean(KEY_PENDING_WELCOME, false)) return true;
        if (prefs.getBoolean(KEY_SHOWN, false)) return false;
        boolean fresh = !hasLegacySetup(ctx) && (isFreshInstall(ctx)
                || leftUnfinished(ctx.getSharedPreferences("focus", Context.MODE_PRIVATE).getString("lastVersion", null)));
        if (!fresh) {
            prefs.edit().putBoolean(KEY_SHOWN, true).apply();
            return false;
        }
        return true;
    }

    static boolean isPendingWelcome(Context ctx) {
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_PENDING_WELCOME, false);
    }

    static void markLanguagePicked(Context ctx) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY_PENDING_WELCOME, true).commit();
    }

    /** pairing: the owner chose the pairing code (takePairing). */
    static void markDone(Context ctx, boolean pairing) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putBoolean(KEY_SHOWN, true)
                .putBoolean(KEY_PAIRING, pairing)
                .remove(KEY_PENDING_WELCOME)
                .commit();
        if (pairing) AdbShell.skipFirstRun(ctx);
    }

    /** True once after the welcome window's pairing code button. */
    static boolean takePairing(Context ctx) {
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        boolean pairing = prefs.getBoolean(KEY_PAIRING, false);
        if (prefs.contains(KEY_PAIRING)) prefs.edit().remove(KEY_PAIRING).apply();
        return pairing;
    }

    /**
     * Updated from this version (HomeActivity keeps it) without the welcome ever done. Since 5.0, the first with a
     * welcome, every start has noted it as done or not needed, so without that note it was left open.
     */
    static boolean leftUnfinished(String lastVersion) {
        return lastVersion != null && Updater.compare(lastVersion, "5.0.0") >= 0;
    }

    private static boolean isFreshInstall(Context ctx) {
        try {
            PackageInfo pi = ctx.getPackageManager().getPackageInfo(ctx.getPackageName(), 0);
            return pi.firstInstallTime == pi.lastUpdateTime;
        } catch (Throwable t) {
            return false;
        }
    }

    private static boolean hasLegacySetup(Context ctx) {
        if (ctx.getSharedPreferences("adb_shell", Context.MODE_PRIVATE).getBoolean("asked", false)) return true;
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("lastVersion", null) != null;
    }

    static String title() {
        return "Welcome to Glass Pro Launcher";
    }

    /** The two ways to set up, named as on the phone page: over port 5555, or with a pairing code from the phone. */
    static String directButton(Context ctx) {
        switch (Lang.get(ctx)) {
            case "zh-TW": return "直接連線";
            case "zh-CN": return "直接连接";
            case "ja": return "直接接続";
            case "ko": return "직접 연결";
            case "fr": return "Connexion directe";
            case "de": return "Direktverbindung";
            case "es": return "Conexión directa";
            case "pt-BR": return "Conexão direta";
            case "it": return "Connessione diretta";
            case "ru": return "Прямое подключение";
            default: return "Direct connection";
        }
    }

    static String pairButton(Context ctx) {
        switch (Lang.get(ctx)) {
            case "zh-TW": return "配對碼連線";
            case "zh-CN": return "配对码连接";
            case "ja": return "ペアリングコード接続";
            case "ko": return "페어링 코드 연결";
            case "fr": return "Connexion par code";
            case "de": return "Kopplungscode-Verbindung";
            case "es": return "Conexión por código";
            case "pt-BR": return "Conexão por código";
            case "it": return "Connessione con codice";
            case "ru": return "Подключение по коду";
            default: return "Pairing code";
        }
    }

    /** The steps for both ways (which one a TV needs, only its own settings tell), then what the permissions are for. */
    static CharSequence body(Context ctx) {
        // Reading pictures has another name from Android 13: the text says this TV's
        String text = text(Lang.get(ctx)).replace("READ_EXTERNAL_STORAGE", CustomizeMenus.PICTURES.replace("android.permission.", ""));
        return ReleaseNotes.render(ctx, ReleaseNotes.parse(text));
    }

    /** Markdown, as ReleaseNotes reads it. */
    static String text(String lang) {
        switch (lang) {
            case "zh-TW": return
                "感謝你支持 Glass Pro Launcher！完成以下設定，主頁鍵就能回到這裡，全程不需要電腦。\n\n"
                + "## 第 1 步：開啟「開發人員選項」（Developer options）\n"
                + "先按遙控器的主頁鍵離開，進入電視的設定：\n"
                + "- Fire TV：設定 › 我的 Fire TV（My Fire TV，部分電視為 Device & Software）› 關於（About），在裝置名稱上連按確定 7 下\n"
                + "- Google TV / Android TV：設定 › 系統 › 關於，在「Android TV 作業系統版本」上連按確定 7 下\n\n"
                + "## 第 2 步：在「開發人員選項」選擇一種方式\n"
                + "**直接連線（Fire TV，或已開放 port 5555 的 Android TV）**\n"
                + "- 開啟「ADB 偵錯」（ADB debugging）或「網路偵錯」\n"
                + "- 重新打開 Glass Pro Launcher，選「直接連線」\n"
                + "- 出現連線要求（VPN）：按「確定」。僅使用一次，用來連接電視本身的 ADB，不經過任何伺服器，完成後自動關閉\n"
                + "- 出現「允許 USB 偵錯嗎？」（Allow USB debugging?）：勾選「一律允許」（Always allow），再按「確定」（OK）\n\n"
                + "**配對碼連線（Google TV，或支援配對碼的 Android TV）**\n"
                + "- 開啟「無線偵錯」\n"
                + "- 重新打開 Glass Pro Launcher，選「配對碼連線」\n"
                + "- 用手機掃描 QR Code，進入「更多」分頁，在「配對碼連線」按「幫助」，照著步驟完成\n\n"
                + "不確定選哪一種？打開「無線偵錯」，如果有「使用配對碼配對裝置」這個選項，就選配對碼連線；沒有，就選直接連線。\n\n"
                + "## 將會開啟的權限\n"
                + "- 無障礙服務：按主頁鍵回到 Glass Pro Launcher，並偵測閒置時間以顯示錦鯉池\n"
                + "- 通知存取：「播放中」顯示歌曲資訊並控制播放\n"
                + "- WRITE_SECURE_SETTINGS：讓主頁鍵服務保持開啟\n"
                + "- ACCESS_FINE_LOCATION：讀取 Wi-Fi 名稱（不會讀取你的位置）\n"
                + "- READ_EXTERNAL_STORAGE：「更換圖示」時選擇照片\n"
                + "- REQUEST_INSTALL_PACKAGES：在 App 內直接安裝更新\n"
                + "- ACCESS_RESTRICTED_SETTINGS（Android 13+）：讓側載安裝的主頁鍵服務保持開啟\n"
                + "- BLUETOOTH_CONNECT（Android 12+）：藍牙按鈕顯示開關狀態\n"
                + "- GET_USAGE_STATS、SYSTEM_ALERT_WINDOW、DUMP（僅 Fire OS 6）：Fire OS 6 不支援主頁鍵服務，改用這些權限代替，並偵測閒置時間以顯示錦鯉池\n\n"
                + "## ADB Shell 綠燈\n"
                + "設定完成後，設定 › ADB Shell 會顯示綠燈。若關閉了無障礙服務或通知存取、系統大版本更新（Fire OS / Google TV），或重新安裝 App，就會變成紅燈；到設定 › ADB Shell › 重新設定權限，或透過手機頁配對碼重新連線即可恢復。";

            case "zh-CN": return
                "感谢你支持 Glass Pro Launcher！完成以下设置，主页键就能回到这里，全程不需要电脑。\n\n"
                + "## 第 1 步：开启“开发者选项”（Developer options）\n"
                + "先按遥控器的主页键离开，进入电视的设置：\n"
                + "- Fire TV：设置 › 我的 Fire TV（My Fire TV，部分电视为 Device & Software）› 关于（About），在设备名称上连按确定 7 下\n"
                + "- Google TV / Android TV：设置 › 系统 › 关于，在“Android TV 操作系统版本”上连按确定 7 下\n\n"
                + "## 第 2 步：在“开发者选项”选择一种方式\n"
                + "**直接连接（Fire TV，或已开放 port 5555 的 Android TV）**\n"
                + "- 开启“ADB 调试”（ADB debugging）或“网络调试”\n"
                + "- 重新打开 Glass Pro Launcher，选“直接连接”\n"
                + "- 出现连接请求（VPN）：按“确定”。仅使用一次，用来连接电视本身的 ADB，不经过任何服务器，完成后自动关闭\n"
                + "- 出现“是否允许 USB 调试？”（Allow USB debugging?）：勾选“一律允许”（Always allow），再按“确定”（OK）\n\n"
                + "**配对码连接（Google TV，或支持配对码的 Android TV）**\n"
                + "- 开启“无线调试”\n"
                + "- 重新打开 Glass Pro Launcher，选“配对码连接”\n"
                + "- 用手机扫描 QR Code，进入“更多”标签页，在“配对码连接”按“帮助”，照着步骤完成\n\n"
                + "不确定选哪一种？打开“无线调试”，如果有“使用配对码配对设备”这个选项，就选配对码连接；没有，就选直接连接。\n\n"
                + "## 将会开启的权限\n"
                + "- 无障碍服务：按主页键回到 Glass Pro Launcher，并检测闲置时间以显示锦鲤池\n"
                + "- 通知使用权：“正在播放”显示歌曲信息并控制播放\n"
                + "- WRITE_SECURE_SETTINGS：让主页键服务保持开启\n"
                + "- ACCESS_FINE_LOCATION：读取 Wi-Fi 名称（不会读取你的位置）\n"
                + "- READ_EXTERNAL_STORAGE：“更换图标”时选择照片\n"
                + "- REQUEST_INSTALL_PACKAGES：在 App 内直接安装更新\n"
                + "- ACCESS_RESTRICTED_SETTINGS（Android 13+）：让侧载安装的主页键服务保持开启\n"
                + "- BLUETOOTH_CONNECT（Android 12+）：蓝牙按钮显示开关状态\n"
                + "- GET_USAGE_STATS、SYSTEM_ALERT_WINDOW、DUMP（仅 Fire OS 6）：Fire OS 6 不支持主页键服务，改用这些权限代替，并检测闲置时间以显示锦鲤池\n\n"
                + "## ADB Shell 绿灯\n"
                + "设置完成后，设置 › ADB Shell 会显示绿灯。若关闭了无障碍服务或通知使用权、系统大版本更新（Fire OS / Google TV），或重新安装 App，就会变成红灯；到设置 › ADB Shell › 重新设置权限，或通过手机页配对码重新连接即可恢复。";

            case "ja": return
                "Glass Pro Launcher をご利用いただきありがとうございます！この設定を済ませると、ホームボタンでここに戻れます。パソコンは不要です。\n\n"
                + "## ステップ 1：開発者向けオプションを有効にする\n"
                + "リモコンのホームボタンでいったん離れ、テレビの設定を開きます：\n"
                + "- Fire TV：設定 › My Fire TV（一部のテレビでは Device & Software）› バージョン情報で、デバイス名を選んで決定ボタンを 7 回押す\n"
                + "- Google TV / Android TV：設定 › システム › デバイス情報で、「Android TV の OS ビルド」を選んで決定ボタンを 7 回押す\n\n"
                + "## ステップ 2：開発者向けオプションで方法を 1 つ選ぶ\n"
                + "**直接接続（Fire TV、またはポート 5555 が開いている Android TV）**\n"
                + "- 「ADB デバッグ」または「ネットワーク デバッグ」をオンにする\n"
                + "- Glass Pro Launcher をもう一度開き、「直接接続」を選ぶ\n"
                + "- 接続リクエスト（VPN）：「OK」を押す。テレビ本体の ADB に接続するために一度だけ使い、外部サーバーは経由せず、完了すると自動で閉じます\n"
                + "- 「USB デバッグを許可しますか？」（Allow USB debugging?）：「常に許可」（Always allow）にチェックを入れ、「OK」を押す\n\n"
                + "**ペアリングコード接続（Google TV、または「ペア設定コードによるデバイスのペア設定」があるテレビ）**\n"
                + "- 「ワイヤレス デバッグ」をオンにする\n"
                + "- Glass Pro Launcher をもう一度開き、「ペアリングコード接続」を選ぶ\n"
                + "- スマホで QR コードを読み取り、「その他」タブの「ペアリングコード接続」にある「ヘルプ」を押して、手順どおりに進める\n\n"
                + "どちらか分からないときは「ワイヤレス デバッグ」を開き、「ペア設定コードによるデバイスのペア設定」があればペアリングコード接続、なければ直接接続を選んでください。\n\n"
                + "## 有効にする権限\n"
                + "- ユーザー補助サービス：ホームボタンで戻る・鯉の池の待機時間検知\n"
                + "- 通知へのアクセス：「再生中」の曲情報表示と操作\n"
                + "- WRITE_SECURE_SETTINGS：ホームボタンのサービスを維持\n"
                + "- ACCESS_FINE_LOCATION：Wi-Fi 名を読み取り（位置情報は取得しません）\n"
                + "- READ_EXTERNAL_STORAGE：「アイコンを変更」で写真を選択\n"
                + "- REQUEST_INSTALL_PACKAGES：アプリ内からアップデートをインストール\n"
                + "- ACCESS_RESTRICTED_SETTINGS（Android 13+）：サイドロード時のホームボタンサービスを維持\n"
                + "- BLUETOOTH_CONNECT（Android 12+）：Bluetooth の状態表示\n"
                + "- GET_USAGE_STATS / SYSTEM_ALERT_WINDOW / DUMP（Fire OS 6 のみ）：ホームボタンサービスの代替\n\n"
                + "## ADB Shell の緑のランプ\n"
                + "設定完了後は設定 › ADB Shell が緑色になります。サービスをオフにした場合、大型システム更新後、または再インストール後は赤くなります。設定 › ADB Shell から再設定するか、スマホ画面のペアリングコードで再接続してください。";

            case "ko": return
                "Glass Pro Launcher를 사용해 주셔서 감사합니다! 이 설정을 마치면 홈 버튼으로 이곳에 돌아올 수 있습니다. 컴퓨터는 필요 없습니다.\n\n"
                + "## 1단계: 개발자 옵션(Developer options) 켜기\n"
                + "리모컨의 홈 버튼을 눌러 나간 뒤 TV 설정을 여세요:\n"
                + "- Fire TV: 설정 › 내 Fire TV(My Fire TV, 일부 TV는 Device & Software) › 정보(About)의 기기 이름에서 확인 버튼을 7번 누르기\n"
                + "- Google TV / Android TV: 설정 › 시스템 › 정보의 \"Android TV OS 빌드\"에서 확인 버튼을 7번 누르기\n\n"
                + "## 2단계: 개발자 옵션에서 한 가지 방법 선택\n"
                + "**직접 연결 (Fire TV 또는 포트 5555가 열린 Android TV)**\n"
                + "- \"ADB 디버깅\"(ADB debugging) 또는 \"네트워크 디버깅\" 켜기\n"
                + "- Glass Pro Launcher를 다시 열고 \"직접 연결\" 선택\n"
                + "- 연결 요청(VPN): \"확인\"을 누르세요. TV 자체 ADB에 연결할 때 한 번만 사용하며, 서버를 거치지 않고 완료되면 자동으로 닫힙니다\n"
                + "- \"USB 디버깅을 허용하시겠습니까?\"(Allow USB debugging?): \"항상 허용\"(Always allow)을 체크한 뒤 \"확인\"(OK) 누르기\n\n"
                + "**페어링 코드 연결 (Google TV 또는 \"페어링 코드로 기기 페어링\"이 있는 TV)**\n"
                + "- \"무선 디버깅\" 켜기\n"
                + "- Glass Pro Launcher를 다시 열고 \"페어링 코드 연결\" 선택\n"
                + "- 휴대폰으로 QR 코드를 스캔하고 \"더보기\" 탭의 \"페어링 코드 연결\"에서 \"도움말\"을 눌러 순서대로 진행\n\n"
                + "어느 쪽인지 모르겠다면 \"무선 디버깅\"을 열어 보세요. \"페어링 코드로 기기 페어링\"이 있으면 페어링 코드 연결, 없으면 직접 연결을 선택하세요.\n\n"
                + "## 허용되는 권한\n"
                + "- 접근성 서비스: 홈 버튼 리디렉션 및 잉어 연못 대기 시간 감지\n"
                + "- 알림 접근: 재생 중인 곡 표시 및 제어\n"
                + "- WRITE_SECURE_SETTINGS: 홈 버튼 서비스 유지\n"
                + "- ACCESS_FINE_LOCATION: Wi-Fi 이름 읽기 (위치는 읽지 않음)\n"
                + "- READ_EXTERNAL_STORAGE: 아이콘 변경 시 사진 선택\n"
                + "- REQUEST_INSTALL_PACKAGES: 앱에서 업데이트 직접 설치\n"
                + "- ACCESS_RESTRICTED_SETTINGS (Android 13+): 사이드로드된 홈 버튼 서비스 유지\n"
                + "- BLUETOOTH_CONNECT (Android 12+): 블루투스 상태 표시\n"
                + "- GET_USAGE_STATS / SYSTEM_ALERT_WINDOW / DUMP (Fire OS 6 전용): 홈 버튼 서비스 대체\n\n"
                + "## ADB Shell 초록 불\n"
                + "설정 완료 후 설정 › ADB Shell에 초록 불이 표시됩니다. 서비스를 끄거나 큰 OS 업데이트·재설치 후에는 빨간 불이 되며, 설정 › ADB Shell에서 다시 설정하거나 휴대폰 페이지의 페어링 코드로 다시 연결하면 복구됩니다.";

            case "fr": return
                "Merci de soutenir Glass Pro Launcher ! Terminez cette configuration et le bouton Accueil ramènera ici. Aucun ordinateur nécessaire.\n\n"
                + "## Étape 1 : activer les options pour les développeurs\n"
                + "Appuyez sur Accueil sur la télécommande pour quitter, puis ouvrez les paramètres de la TV :\n"
                + "- Fire TV : Paramètres › Ma Fire TV (Device & Software sur certaines TV) › À propos. Appuyez 7 fois sur OK sur le nom de l'appareil\n"
                + "- Google TV / Android TV : Paramètres › Système › À propos. Appuyez 7 fois sur OK sur « Build Android TV »\n\n"
                + "## Étape 2 : choisir une méthode dans ces options\n"
                + "**Connexion directe (Fire TV, ou Android TV avec le port 5555 ouvert)**\n"
                + "- Activez « Débogage ADB » ou « Débogage réseau »\n"
                + "- Rouvrez Glass Pro Launcher et choisissez « Connexion directe »\n"
                + "- Demande de connexion (VPN) : appuyez sur OK. Elle ne sert qu'une fois, à joindre l'ADB de la TV. Rien ne passe par un serveur, et elle se ferme toute seule à la fin\n"
                + "- « Autoriser le débogage USB ? » (Allow USB debugging?) : cochez « Toujours autoriser » (Always allow), puis OK\n\n"
                + "**Connexion par code (Google TV, ou TV avec « Associer l'appareil avec un code d'association »)**\n"
                + "- Activez « Débogage sans fil »\n"
                + "- Rouvrez Glass Pro Launcher et choisissez « Connexion par code »\n"
                + "- Scannez le QR code avec votre téléphone, ouvrez l'onglet « Plus », appuyez sur « Aide » sous « Connexion par code » et suivez les étapes\n\n"
                + "Vous hésitez ? Ouvrez « Débogage sans fil » : si vous voyez « Associer l'appareil avec un code d'association », choisissez Connexion par code. Sinon, choisissez Connexion directe.\n\n"
                + "## Autorisations activées\n"
                + "- Accessibilité : redirige Accueil et détecte l'inactivité (bassin de koïs)\n"
                + "- Accès aux notifications : contrôle et infos « En lecture »\n"
                + "- WRITE_SECURE_SETTINGS : garde le bouton Accueil actif\n"
                + "- ACCESS_FINE_LOCATION : lit le nom du Wi-Fi (jamais votre position)\n"
                + "- READ_EXTERNAL_STORAGE : choisit des images pour Changer l'icône\n"
                + "- REQUEST_INSTALL_PACKAGES : installe les mises à jour dans l'app\n"
                + "- ACCESS_RESTRICTED_SETTINGS (Android 13+) : garde le service d'accessibilité actif hors Play Store\n"
                + "- BLUETOOTH_CONNECT (Android 12+) : état du bouton Bluetooth\n"
                + "- GET_USAGE_STATS, SYSTEM_ALERT_WINDOW, DUMP (Fire OS 6 uniquement) : remplace le service Accueil\n\n"
                + "## Voyant vert ADB Shell\n"
                + "Une fois prêt, Réglages › ADB Shell affiche un voyant vert. Il passe au rouge après désactivation, mise à jour majeure ou réinstallation ; relancez la configuration depuis Réglages › ADB Shell ou reconnectez-vous par code sur la page téléphone.";

            case "de": return
                "Vielen Dank für deine Unterstützung von Glass Pro Launcher! Nach dieser Einrichtung führt die Home-Taste hierher zurück. Ein Computer ist nicht nötig.\n\n"
                + "## Schritt 1: Entwickleroptionen einschalten\n"
                + "Drücke Home auf der Fernbedienung, um hier herauszugehen, und öffne die TV-Einstellungen:\n"
                + "- Fire TV: Einstellungen › Mein Fire TV (bei manchen TVs Device & Software) › Info. Auf dem Gerätenamen 7-mal OK drücken\n"
                + "- Google TV / Android TV: Einstellungen › System › Info. Auf „Android TV-Betriebssystem-Build“ 7-mal OK drücken\n\n"
                + "## Schritt 2: In den Entwickleroptionen einen Weg wählen\n"
                + "**Direktverbindung (Fire TV oder Android TV mit offenem Port 5555)**\n"
                + "- „ADB-Debugging“ oder „Netzwerk-Debugging“ einschalten\n"
                + "- Glass Pro Launcher wieder öffnen und „Direktverbindung“ wählen\n"
                + "- Verbindungsanfrage (VPN): OK drücken. Sie wird nur einmal gebraucht, um das ADB des TVs selbst zu erreichen. Nichts läuft über einen Server, und danach schließt sie sich von selbst\n"
                + "- „USB-Debugging zulassen?“ (Allow USB debugging?): „Immer zulassen“ (Always allow) anhaken und OK drücken\n\n"
                + "**Kopplungscode-Verbindung (Google TV oder TV mit „Gerät über einen Kopplungscode koppeln“)**\n"
                + "- „Debugging über WLAN“ einschalten\n"
                + "- Glass Pro Launcher wieder öffnen und „Kopplungscode-Verbindung“ wählen\n"
                + "- QR-Code mit dem Handy scannen, den Tab „Mehr“ öffnen, unter „Kopplungscode-Verbindung“ auf „Hilfe“ tippen und den Schritten folgen\n\n"
                + "Nicht sicher? Öffne „Debugging über WLAN“: Steht dort „Gerät über einen Kopplungscode koppeln“, wähle Kopplungscode-Verbindung, sonst Direktverbindung.\n\n"
                + "## Berechtigungen\n"
                + "- Barrierefreiheit: Home-Taste umleiten & Leerlaufzeit für Koi-Teich\n"
                + "- Benachrichtigungszugriff: Aktuelle Wiedergabe anzeigen & steuern\n"
                + "- WRITE_SECURE_SETTINGS: hält den Home-Button-Dienst aktiv\n"
                + "- ACCESS_FINE_LOCATION: liest den WLAN-Namen (keinen Standort)\n"
                + "- READ_EXTERNAL_STORAGE: Bilder für Symbol ändern auswählen\n"
                + "- REQUEST_INSTALL_PACKAGES: Updates direkt in der App installieren\n"
                + "- ACCESS_RESTRICTED_SETTINGS (Android 13+): hält den Sideload-Barrierefreiheitsdienst aktiv\n"
                + "- BLUETOOTH_CONNECT (Android 12+): Bluetooth-Status anzeigen\n"
                + "- GET_USAGE_STATS, SYSTEM_ALERT_WINDOW, DUMP (nur Fire OS 6): Ersatz für Home-Button-Dienst\n\n"
                + "## Grünes ADB-Shell-Licht\n"
                + "Nach der Einrichtung leuchtet Einstellungen › ADB Shell grün. Bei Deaktivierung, großem System-Update oder Neuinstallation wird es rot – dort einfach erneut einrichten oder auf der Handy-Seite per Code neu koppeln.";

            case "es": return
                "¡Gracias por apoyar a Glass Pro Launcher! Termina esta configuración y el botón Inicio volverá aquí. No hace falta ordenador.\n\n"
                + "## Paso 1: activa las opciones para desarrolladores\n"
                + "Pulsa Inicio en el mando para salir y abre los ajustes del televisor:\n"
                + "- Fire TV: Ajustes › Mi Fire TV (Device & Software en algunos televisores) › Acerca de. Pulsa OK 7 veces en el nombre del dispositivo\n"
                + "- Google TV / Android TV: Ajustes › Sistema › Información. Pulsa OK 7 veces en «Compilación del SO de Android TV»\n\n"
                + "## Paso 2: elige una forma en esas opciones\n"
                + "**Conexión directa (Fire TV, o Android TV con el puerto 5555 abierto)**\n"
                + "- Activa «Depuración ADB» o «Depuración de red»\n"
                + "- Vuelve a abrir Glass Pro Launcher y elige «Conexión directa»\n"
                + "- Solicitud de conexión (VPN): pulsa OK. Solo se usa una vez para llegar al ADB del propio televisor. Nada pasa por ningún servidor y se cierra sola al terminar\n"
                + "- «¿Permitir depuración por USB?» (Allow USB debugging?): marca «Permitir siempre» (Always allow) y pulsa OK\n\n"
                + "**Conexión por código (Google TV, o un televisor con «Emparejar dispositivo con código de sincronización»)**\n"
                + "- Activa «Depuración inalámbrica»\n"
                + "- Vuelve a abrir Glass Pro Launcher y elige «Conexión por código»\n"
                + "- Escanea el código QR con el móvil, abre la pestaña «Más», pulsa «Ayuda» en «Conexión por código» y sigue los pasos\n\n"
                + "¿No sabes cuál? Abre «Depuración inalámbrica»: si ves «Emparejar dispositivo con código de sincronización», elige Conexión por código. Si no, elige Conexión directa.\n\n"
                + "## Permisos que se activan\n"
                + "- Accesibilidad: redirige Inicio y detecta inactividad (estanque koi)\n"
                + "- Acceso a notificaciones: muestra y controla «Reproduciendo ahora»\n"
                + "- WRITE_SECURE_SETTINGS: mantiene activo el servicio del botón Inicio\n"
                + "- ACCESS_FINE_LOCATION: lee el nombre del Wi-Fi (nunca tu ubicación)\n"
                + "- READ_EXTERNAL_STORAGE: elige fotos al cambiar iconos\n"
                + "- REQUEST_INSTALL_PACKAGES: instala actualizaciones desde la app\n"
                + "- ACCESS_RESTRICTED_SETTINGS (Android 13+): mantiene activo el servicio en apps instaladas fuera de Play Store\n"
                + "- BLUETOOTH_CONNECT (Android 12+): estado del botón Bluetooth\n"
                + "- GET_USAGE_STATS, SYSTEM_ALERT_WINDOW, DUMP (solo Fire OS 6): sustituye el servicio de Inicio\n\n"
                + "## Luz verde de ADB Shell\n"
                + "Al terminar, Ajustes › ADB Shell mostrará luz verde. Si se desactiva, tras una gran actualización o al reinstalar, se pondrá roja; vuelve a configurar allí o reconecta por código desde la página del móvil.";

            case "pt-BR": return
                "Obrigado por apoiar o Glass Pro Launcher! Conclua esta configuração e o botão Início voltará para cá. Não precisa de computador.\n\n"
                + "## Passo 1: ative as opções do desenvolvedor\n"
                + "Pressione Início no controle para sair e abra as configurações da TV:\n"
                + "- Fire TV: Configurações › Meu Fire TV (Device & Software em algumas TVs) › Sobre. Pressione OK 7 vezes no nome do dispositivo\n"
                + "- Google TV / Android TV: Configurações › Sistema › Sobre. Pressione OK 7 vezes em \"Build do SO do Android TV\"\n\n"
                + "## Passo 2: escolha uma forma nessas opções\n"
                + "**Conexão direta (Fire TV, ou Android TV com a porta 5555 aberta)**\n"
                + "- Ative \"Depuração ADB\" ou \"Depuração de rede\"\n"
                + "- Abra o Glass Pro Launcher de novo e escolha \"Conexão direta\"\n"
                + "- Solicitação de conexão (VPN): pressione OK. Ela é usada só uma vez para chegar ao ADB da própria TV. Nada passa por servidor algum, e ela fecha sozinha ao terminar\n"
                + "- \"Permitir a depuração USB?\" (Allow USB debugging?): marque \"Sempre permitir\" (Always allow) e pressione OK\n\n"
                + "**Conexão por código (Google TV, ou TV com \"Parear o dispositivo com um código de pareamento\")**\n"
                + "- Ative \"Depuração por Wi-Fi\"\n"
                + "- Abra o Glass Pro Launcher de novo e escolha \"Conexão por código\"\n"
                + "- Escaneie o QR code com o celular, abra a aba \"Mais\", toque em \"Ajuda\" em \"Conexão por código\" e siga os passos\n\n"
                + "Não sabe qual? Abra \"Depuração por Wi-Fi\": se aparecer \"Parear o dispositivo com um código de pareamento\", escolha Conexão por código. Se não, escolha Conexão direta.\n\n"
                + "## Permissões ativadas\n"
                + "- Acessibilidade: redireciona o botão Início e detecta inatividade (lago de carpas)\n"
                + "- Acesso a notificações: exibe e controla \"Tocando agora\"\n"
                + "- WRITE_SECURE_SETTINGS: mantém o serviço do botão Início ativo\n"
                + "- ACCESS_FINE_LOCATION: lê o nome do Wi-Fi (nunca sua localização)\n"
                + "- READ_EXTERNAL_STORAGE: escolhe fotos ao trocar ícones\n"
                + "- REQUEST_INSTALL_PACKAGES: instala atualizações pelo próprio app\n"
                + "- ACCESS_RESTRICTED_SETTINGS (Android 13+): mantém o serviço ativo para apps instalados via APK\n"
                + "- BLUETOOTH_CONNECT (Android 12+): status do botão Bluetooth\n"
                + "- GET_USAGE_STATS, SYSTEM_ALERT_WINDOW, DUMP (somente Fire OS 6): substitui o serviço Início\n\n"
                + "## Luz verde do ADB Shell\n"
                + "Quando pronto, Configurações › ADB Shell exibirá luz verde. Ela fica vermelha após desativação, grande atualização ou reinstalação; reconfigurar lá ou reconectar por código na página do celular resolve.";

            case "it": return
                "Grazie per supportare Glass Pro Launcher! Completa questa configurazione e il tasto Home tornerà qui. Non serve un computer.\n\n"
                + "## Passo 1: attiva le opzioni sviluppatore\n"
                + "Premi Home sul telecomando per uscire, poi apri le impostazioni della TV:\n"
                + "- Fire TV: Impostazioni › La mia Fire TV (Device & Software su alcune TV) › Informazioni. Premi OK 7 volte sul nome del dispositivo\n"
                + "- Google TV / Android TV: Impostazioni › Sistema › Informazioni. Premi OK 7 volte su «Build sistema operativo Android TV»\n\n"
                + "## Passo 2: scegli un modo in quelle opzioni\n"
                + "**Connessione diretta (Fire TV, o Android TV con la porta 5555 aperta)**\n"
                + "- Attiva «Debug ADB» o «Debug di rete»\n"
                + "- Riapri Glass Pro Launcher e scegli «Connessione diretta»\n"
                + "- Richiesta di connessione (VPN): premi OK. Serve una sola volta per raggiungere l'ADB della TV stessa. Nulla passa da un server e si chiude da sola al termine\n"
                + "- «Consentire debug USB?» (Allow USB debugging?): seleziona «Consenti sempre» (Always allow), poi premi OK\n\n"
                + "**Connessione con codice (Google TV, o una TV con «Accoppia dispositivo con codice di accoppiamento»)**\n"
                + "- Attiva «Debug wireless»\n"
                + "- Riapri Glass Pro Launcher e scegli «Connessione con codice»\n"
                + "- Scansiona il codice QR con il telefono, apri la scheda «Altro», premi «Aiuto» in «Connessione con codice» e segui i passi\n\n"
                + "Non sai quale? Apri «Debug wireless»: se vedi «Accoppia dispositivo con codice di accoppiamento», scegli Connessione con codice. Altrimenti scegli Connessione diretta.\n\n"
                + "## Permessi attivati\n"
                + "- Accessibilità: reindirizza Home e rileva inattività (laghetto koi)\n"
                + "- Accesso alle notifiche: info e comandi «In riproduzione»\n"
                + "- WRITE_SECURE_SETTINGS: mantiene attivo il servizio del tasto Home\n"
                + "- ACCESS_FINE_LOCATION: legge il nome del Wi-Fi (mai la posizione)\n"
                + "- READ_EXTERNAL_STORAGE: sceglie foto per Cambia icona\n"
                + "- REQUEST_INSTALL_PACKAGES: installa gli aggiornamenti dall'app\n"
                + "- ACCESS_RESTRICTED_SETTINGS (Android 13+): mantiene attivo il servizio per APK installati manualmente\n"
                + "- BLUETOOTH_CONNECT (Android 12+): stato del pulsante Bluetooth\n"
                + "- GET_USAGE_STATS, SYSTEM_ALERT_WINDOW, DUMP (solo Fire OS 6): sostituisce il servizio Home\n\n"
                + "## Spia verde ADB Shell\n"
                + "Al termine, Impostazioni › ADB Shell mostra la spia verde. Diventa rossa dopo disattivazione, aggiornamenti importanti o reinstallazione: riconfigura lì o riconnetti con codice dalla pagina sul telefono.";

            case "ru": return
                "Спасибо за поддержку Glass Pro Launcher! Завершите настройку, и кнопка Home будет возвращать сюда. Компьютер не нужен.\n\n"
                + "## Шаг 1: включите режим разработчика (Developer options)\n"
                + "Нажмите Home на пульте, чтобы выйти, и откройте настройки ТВ:\n"
                + "- Fire TV: Настройки › Мой Fire TV (My Fire TV, на некоторых ТВ — Device & Software) › О системе (About). Нажмите OK 7 раз на имени устройства\n"
                + "- Google TV / Android TV: Настройки › Система › Об устройстве. Нажмите OK 7 раз на «Сборка ОС Android TV»\n\n"
                + "## Шаг 2: выберите один способ в разделе «Для разработчиков»\n"
                + "**Прямое подключение (Fire TV или Android TV с открытым портом 5555)**\n"
                + "- Включите «Отладка ADB» (ADB debugging) или «Отладка по сети»\n"
                + "- Снова откройте Glass Pro Launcher и выберите «Прямое подключение»\n"
                + "- Запрос подключения (VPN): нажмите OK. Он нужен один раз, чтобы связаться с ADB самого ТВ. Ничего не идёт через серверы, и после настройки он закроется сам\n"
                + "- «Разрешить отладку по USB?» (Allow USB debugging?): отметьте «Всегда разрешать» (Always allow) и нажмите OK\n\n"
                + "**Подключение по коду (Google TV или ТВ с пунктом «Подключить устройство с помощью кода подключения»)**\n"
                + "- Включите «Отладка по Wi-Fi»\n"
                + "- Снова откройте Glass Pro Launcher и выберите «Подключение по коду»\n"
                + "- Отсканируйте QR-код телефоном, откройте вкладку «Ещё», нажмите «Справка» в разделе «Подключение по коду» и следуйте шагам\n\n"
                + "Не знаете, что выбрать? Откройте «Отладка по Wi-Fi»: если там есть «Подключить устройство с помощью кода подключения», выберите подключение по коду. Если нет — прямое подключение.\n\n"
                + "## Разрешения\n"
                + "- Спец. возможности: перехват кнопки Home и ожидание для пруда с карпами\n"
                + "- Доступ к уведомлениям: показ и управление «Сейчас играет»\n"
                + "- WRITE_SECURE_SETTINGS: поддерживает работу службы кнопки Home\n"
                + "- ACCESS_FINE_LOCATION: читает имя Wi-Fi (местоположение не читается)\n"
                + "- READ_EXTERNAL_STORAGE: выбор фото при смене иконок\n"
                + "- REQUEST_INSTALL_PACKAGES: установка обновлений из приложения\n"
                + "- ACCESS_RESTRICTED_SETTINGS (Android 13+): сохраняет службу специальных возможностей для APK\n"
                + "- BLUETOOTH_CONNECT (Android 12+): статус кнопки Bluetooth\n"
                + "- GET_USAGE_STATS, SYSTEM_ALERT_WINDOW, DUMP (только Fire OS 6): замена службы Home\n\n"
                + "## Зелёный индикатор ADB Shell\n"
                + "После настройки в Настройки › ADB Shell горит зелёный индикатор. После отключения, крупного обновления или переустановки он станет красным — повторите настройку там или переподключитесь по коду на странице телефона.";

            default: return
                "Thanks for supporting Glass Pro Launcher! Finish this setup and the Home button comes back here. No computer needed.\n\n"
                + "## Step 1: Turn on Developer options\n"
                + "Press Home on the remote to leave, then open the TV's settings:\n"
                + "- Fire TV: Settings › My Fire TV (Device & Software on some TVs) › About. Press OK 7 times on the device name\n"
                + "- Google TV / Android TV: Settings › System › About. Press OK 7 times on \"Android TV OS build\"\n\n"
                + "## Step 2: Choose one way in Developer options\n"
                + "**Direct connection (Fire TV, or an Android TV with port 5555 open)**\n"
                + "- Turn on \"ADB debugging\" or \"Network debugging\"\n"
                + "- Open Glass Pro Launcher again and choose \"Direct connection\"\n"
                + "- Connection request (VPN): press OK. It's used only once to reach the TV's own ADB. Nothing goes through any server, and it closes by itself when setup is done\n"
                + "- \"Allow USB debugging?\": tick \"Always allow\", then press OK\n\n"
                + "**Pairing code (Google TV, or a TV with \"Pair device with pairing code\")**\n"
                + "- Turn on \"Wireless debugging\"\n"
                + "- Open Glass Pro Launcher again and choose \"Pairing code\"\n"
                + "- Scan the QR code with your phone, open the \"More\" tab, press \"Help\" under \"Pairing code\" and follow the steps\n\n"
                + "Not sure which one? Open \"Wireless debugging\": if you see \"Pair device with pairing code\", choose Pairing code. Otherwise, choose Direct connection.\n\n"
                + "## Permissions it turns on\n"
                + "- Accessibility service: Home goes back to Glass Pro Launcher, and idle time shows the koi pond\n"
                + "- Notification access: Now Playing shows the song and controls playback\n"
                + "- WRITE_SECURE_SETTINGS: keeps the Home button service on\n"
                + "- ACCESS_FINE_LOCATION: reads the Wi-Fi name (your location is never read)\n"
                + "- READ_EXTERNAL_STORAGE: picks photos in Change Icon\n"
                + "- REQUEST_INSTALL_PACKAGES: installs updates straight from the app\n"
                + "- ACCESS_RESTRICTED_SETTINGS (Android 13+): lets the Home button service stay on for sideloaded installs\n"
                + "- BLUETOOTH_CONNECT (Android 12+): shows whether Bluetooth is on\n"
                + "- GET_USAGE_STATS, SYSTEM_ALERT_WINDOW, DUMP (Fire OS 6 only): stands in for the Home button service and detects idle time\n\n"
                + "## ADB Shell green light\n"
                + "Once set up, Settings › ADB Shell shows a green light. It turns red if accessibility or notification access is switched off, after a major OS update (Fire OS / Google TV), or after reinstalling. Settings › ADB Shell › Set up permissions again (or re-pairing on the phone page) brings it back.";
        }
    }
}
