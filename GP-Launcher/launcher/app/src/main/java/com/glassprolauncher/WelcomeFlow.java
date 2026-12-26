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
            case "id": return "Koneksi langsung";
            case "cs": return "Přímé připojení";
            case "nl": return "Directe verbinding";
            case "pl": return "Połączenie bezpośrednie";
            case "vi": return "Kết nối trực tiếp";
            case "tr": return "Doğrudan bağlantı";
            case "uk": return "Пряме з’єднання";
            case "hi": return "सीधा कनेक्शन";
            case "th": return "เชื่อมต่อโดยตรง";
            default: return "Direct connection";
        }
    }

    static String pairButton(Context ctx) {
        switch (Lang.get(ctx)) {
            case "zh-TW": return "配對碼連線";
            case "zh-CN": return "配对码连接";
            case "ja": return "ペア設定コード接続";
            case "ko": return "페어링 코드 연결";
            case "fr": return "Connexion par code";
            case "de": return "Kopplungscode-Verbindung";
            case "es": return "Conexión por código";
            case "pt-BR": return "Conexão por código";
            case "it": return "Connessione con codice";
            case "ru": return "Подключение по коду";
            case "id": return "Kode penyambungan";
            case "cs": return "Párovací kód";
            case "nl": return "Koppelingscode";
            case "pl": return "Kod parowania";
            case "vi": return "Mã ghép nối";
            case "tr": return "Eşleme kodu";
            case "uk": return "Код підключення";
            case "hi": return "जोड़ने का कोड";
            case "th": return "รหัสการจับคู่";
            default: return "Pairing code";
        }
    }

    /** The steps for both ways (which one a TV needs, only its own settings tell), then what the permissions are for. */
    static CharSequence body(Context ctx) {
        // Reading pictures has another name from Android 13: the text says this TV's
        String lang = Lang.get(ctx);
        String text = (pairs() ? text(lang) : textWithoutPairing(lang, android.os.Build.VERSION.SDK_INT <= 25)).replace("READ_EXTERNAL_STORAGE", CustomizeMenus.PICTURES.replace("android.permission.", ""));
        return ReleaseNotes.render(ctx, ReleaseNotes.parse(text));
    }

    /** Pairing codes came with Android 11: on older TVs the welcome has the direct connection only. */
    static boolean pairs() {
        return android.os.Build.VERSION.SDK_INT >= 30;
    }

    /**
     * text without the pairing code: every language has the same parts, of which the fourth and fifth (the pairing code,
     * and how to choose) go, and the third is about one way instead of two.
     */
    static String textWithoutPairing(String lang, boolean fireOs6) {
        String[] parts = text(lang).split("\n\n");
        String[] way = withoutPairing(lang);
        String steps = parts[2].substring(parts[2].indexOf('\n', parts[2].indexOf('\n') + 1)); // after its heading and the way's name
        return parts[0] + "\n\n" + parts[1] + (fireOs6 ? "\n- " + oneConnection(lang) : "") + "\n\n## " + way[0] + steps + "\n\n" + parts[5] + "\n\n" + parts[6].replace(way[1], way[2]);
    }

    /** The end of the first step on Fire OS 6: with a computer or an app connected, Glass can't get in. */
    static String oneConnection(String lang) {
        switch (lang) {
            case "zh-TW": return "Fire OS 6 同一時間只允許一個 ADB 連線：請先中斷電腦、手機 App 或 Home Assistant 的 ADB 連線";
            case "zh-CN": return "Fire OS 6 同一时间只允许一个 ADB 连接：请先断开电脑、手机 App 或 Home Assistant 的 ADB 连接";
            case "ja": return "Fire OS 6 では ADB 接続は同時に 1 つだけです。パソコン、スマホアプリ、Home Assistant の ADB 接続を先に切断してください";
            case "ko": return "Fire OS 6은 ADB 연결을 한 번에 하나만 허용합니다. 컴퓨터, 휴대폰 앱, Home Assistant의 ADB 연결을 먼저 끊으세요";
            case "fr": return "Fire OS 6 n'accepte qu'une seule connexion ADB à la fois : déconnectez d'abord tout ordinateur, application mobile ou Home Assistant qui l'utilise";
            case "de": return "Fire OS 6 erlaubt nur eine ADB-Verbindung gleichzeitig: Trenne zuerst die ADB-Verbindung von Computer, Handy-App oder Home Assistant";
            case "es": return "Fire OS 6 solo admite una conexión ADB a la vez: desconecta antes cualquier ordenador, app del móvil o Home Assistant que la use";
            case "pt-BR": return "O Fire OS 6 aceita só uma conexão ADB por vez: antes, desconecte o computador, o app do celular ou o Home Assistant que a estiver usando";
            case "it": return "Fire OS 6 accetta una sola connessione ADB alla volta: prima scollega il computer, l'app del telefono o Home Assistant che la usa";
            case "ru": return "Fire OS 6 допускает только одно подключение ADB одновременно: сначала отключите ADB на компьютере, в приложении на телефоне или в Home Assistant";
            case "id": return "Fire OS 6 hanya mengizinkan satu koneksi ADB dalam satu waktu: putuskan dulu koneksi ADB dari komputer, aplikasi ponsel, atau Home Assistant";
            case "cs": return "Fire OS 6 povoluje jen jedno připojení ADB současně: nejprve odpojte ADB z počítače, aplikace v telefonu nebo Home Assistant";
            case "nl": return "Fire OS 6 staat maar één ADB-verbinding tegelijk toe: verbreek eerst de ADB-verbinding van je computer, telefoonapp of Home Assistant";
            case "pl": return "Fire OS 6 pozwala tylko na jedno połączenie ADB naraz: najpierw rozłącz ADB z komputera, aplikacji w telefonie lub Home Assistant";
            case "vi": return "Fire OS 6 chỉ cho phép một kết nối ADB tại một thời điểm: trước tiên hãy ngắt kết nối ADB từ máy tính, ứng dụng điện thoại hoặc Home Assistant";
            case "tr": return "Fire OS 6 aynı anda yalnızca bir ADB bağlantısına izin verir: önce bilgisayarın, telefon uygulamasının veya Home Assistant'ın ADB bağlantısını kesin";
            case "uk": return "Fire OS 6 дозволяє лише одне підключення ADB одночасно: спершу від’єднайте ADB на комп’ютері, у застосунку на телефоні або в Home Assistant";
            case "hi": return "Fire OS 6 एक समय में केवल एक ADB कनेक्शन की अनुमति देता है: पहले कंप्यूटर, फ़ोन ऐप या Home Assistant का ADB कनेक्शन हटाएं";
            case "th": return "Fire OS 6 อนุญาตการเชื่อมต่อ ADB ได้ครั้งละหนึ่งรายการ: ตัดการเชื่อมต่อ ADB จากคอมพิวเตอร์ แอปบนโทรศัพท์ หรือ Home Assistant ก่อน";
            default: return "Fire OS 6 allows only one ADB connection at a time: first disconnect any computer, phone app or Home Assistant using it";
        }
    }

    /** The second step's heading, then what the last part says about pairing again, and what it says instead. */
    static String[] withoutPairing(String lang) {
        switch (lang) {
            case "zh-TW": return new String[] {"第 2 步：在「開發人員選項」開啟偵錯", "，或透過手機頁配對碼重新連線即可恢復", "即可恢復"};
            case "zh-CN": return new String[] {"第 2 步：在“开发者选项”开启调试", "，或通过手机页配对码重新连接即可恢复", "即可恢复"};
            case "ja": return new String[] {"ステップ 2：開発者向けオプションでデバッグをオンにする", "から再設定するか、スマホ画面のペア設定コードで再接続してください", "から再設定してください"};
            case "ko": return new String[] {"2단계: 개발자 옵션에서 디버깅 켜기", "에서 다시 설정하거나 휴대폰 페이지의 페어링 코드로 다시 연결하면", "에서 다시 설정하면"};
            case "fr": return new String[] {"Étape 2 : activer le débogage dans ces options", " ou reconnectez-vous par code sur la page téléphone", ""};
            case "de": return new String[] {"Schritt 2: In den Entwickleroptionen das Debugging einschalten", " oder auf der Handy-Seite per Code neu koppeln", ""};
            case "es": return new String[] {"Paso 2: activa la depuración en esas opciones", " o reconecta por código desde la página del móvil", ""};
            case "pt-BR": return new String[] {"Passo 2: ative a depuração nessas opções", " ou reconectar por código na página do celular", ""};
            case "it": return new String[] {"Passo 2: attiva il debug in quelle opzioni", " o riconnetti con codice dalla pagina sul telefono", ""};
            case "ru": return new String[] {"Шаг 2: включите отладку в разделе «Для разработчиков»", " или переподключитесь по коду на странице телефона", ""};
            case "id": return new String[] {"Langkah 2: Nyalakan debugging di Opsi developer", ", atau sambungkan ulang dengan kode di halaman ponsel", ""};
            case "cs": return new String[] {"Krok 2: V nabídce Pro vývojáře zapněte ladění", ", nebo novým spárováním na stránce v telefonu", ""};
            case "nl": return new String[] {"Stap 2: Zet foutopsporing aan in Ontwikkelaarsopties", ", of koppel opnieuw via de telefoonpagina", ""};
            case "pl": return new String[] {"Krok 2: Włącz debugowanie w Opcjach programisty", " lub parując ponownie na stronie w telefonie", ""};
            case "vi": return new String[] {"Bước 2: Bật gỡ lỗi trong Tùy chọn cho nhà phát triển", ", hoặc ghép nối lại trên trang điện thoại", ""};
            case "tr": return new String[] {"2. adım: Geliştirici seçenekleri'nde hata ayıklamayı açın", " ile veya telefon sayfasında yeniden eşleyerek düzeltin", " ile düzeltin"};
            case "uk": return new String[] {"Крок 2. Увімкніть налагодження в параметрах розробника", ", або підключіться повторно на сторінці в телефоні", ""};
            case "hi": return new String[] {"चरण 2: डेवलपर के लिए सेटिंग और टूल में डीबग चालू करें", " से या फ़ोन पेज पर दोबारा जोड़कर इसे ठीक करें", " से इसे ठीक करें"};
            case "th": return new String[] {"ขั้นที่ 2: เปิดการแก้ไขข้อบกพร่องในตัวเลือกสำหรับนักพัฒนาแอป", " หรือจับคู่ใหม่ในหน้าบนโทรศัพท์", ""};
            default: return new String[] {"Step 2: Turn on debugging in Developer options", " (or re-pairing on the phone page)", ""};
        }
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
                + "- 用手機掃描 QR Code，進入「更多」分頁，在「配對碼連線」按「說明」，照著步驟完成\n\n"
                + "不確定選哪一種？打開「無線偵錯」，如果有「使用配對碼配對裝置」這個選項，就選配對碼連線；沒有，就選直接連線。\n\n"
                + "## 將會開啟的權限\n"
                + "- 無障礙服務：按主頁鍵回到 Glass Pro Launcher，並偵測閒置時間以顯示錦鯉池\n"
                + "- 通知存取：「正在播放」顯示歌曲資訊並控制播放\n"
                + "- WRITE_SECURE_SETTINGS：讓主頁鍵服務保持開啟\n"
                + "- ACCESS_FINE_LOCATION：讀取 Wi-Fi 名稱（不會讀取你的位置）\n"
                + "- READ_EXTERNAL_STORAGE：「更換圖示」時選擇照片\n"
                + "- REQUEST_INSTALL_PACKAGES：在 App 內直接安裝更新\n"
                + "- ACCESS_RESTRICTED_SETTINGS（Android 13+）：讓側載安裝的主頁鍵服務保持開啟\n"
                + "- BLUETOOTH_CONNECT（Android 12+）：藍牙按鈕顯示開關狀態\n"
                + "- GET_USAGE_STATS、SYSTEM_ALERT_WINDOW、DUMP（僅 Fire OS 6）：Fire OS 6 不支援主頁鍵服務，改用這些權限代替，並偵測閒置時間以顯示錦鯉池\n\n"
                + "## ADB Shell 綠燈\n"
                + "設定完成後，設定 › ADB Shell 會顯示綠燈。若關閉了無障礙服務或通知存取、系統大版本更新（Fire OS / Google TV），或重新安裝 App，就會變成紅燈；到設定 › ADB Shell › 重新設定權限，或透過手機頁配對碼重新連線即可恢復。黃燈代表權限正常，但主頁鍵服務未啟動；到同一頁選「重新啟動主頁鍵服務」即可。";

            case "zh-CN": return
                "感谢你支持 Glass Pro Launcher！完成以下设置，主页键就能回到这里，全程不需要电脑。\n\n"
                + "## 第 1 步：开启“开发者选项”（Developer options）\n"
                + "先按遥控器的主页键离开，进入电视的设置：\n"
                + "- Fire TV：设置 › 我的 Fire TV（My Fire TV，部分电视为 Device & Software）› 关于（About），在设备名称上连按确定 7 下\n"
                + "- Google TV / Android TV：设置 › 系统 › 关于，在“Android TV 操作系统版本”上连按确定 7 下\n\n"
                + "## 第 2 步：在“开发者选项”选择一种方式\n"
                + "**直接连接（Fire TV，或已开放端口 5555 的 Android TV）**\n"
                + "- 开启“ADB 调试”（ADB debugging）或“网络调试”\n"
                + "- 重新打开 Glass Pro Launcher，选“直接连接”\n"
                + "- 出现连接请求（VPN）：按“确定”。仅使用一次，用来连接电视本身的 ADB，不经过任何服务器，完成后自动关闭\n"
                + "- 出现“是否允许 USB 调试？”（Allow USB debugging?）：勾选“一律允许”（Always allow），再按“确定”（OK）\n\n"
                + "**配对码连接（Google TV，或支持配对码的 Android TV）**\n"
                + "- 开启“无线调试”\n"
                + "- 重新打开 Glass Pro Launcher，选“配对码连接”\n"
                + "- 用手机扫描二维码，进入“更多”标签页，在“配对码连接”按“帮助”，照着步骤完成\n\n"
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
                + "设置完成后，设置 › ADB Shell 会显示绿灯。若关闭了无障碍服务或通知使用权、系统大版本更新（Fire OS / Google TV），或重新安装 App，就会变成红灯；到设置 › ADB Shell › 重新设置权限，或通过手机页配对码重新连接即可恢复。黄灯代表权限正常，但主页键服务未启动；到同一页选“重新启动主页键服务”即可。";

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
                + "**ペア設定コード接続（Google TV、または「ペア設定コードによるデバイスのペア設定」があるテレビ）**\n"
                + "- 「ワイヤレス デバッグ」をオンにする\n"
                + "- Glass Pro Launcher をもう一度開き、「ペア設定コード接続」を選ぶ\n"
                + "- スマホで QR コードを読み取り、「その他」タブの「ペア設定コード接続」にある「ヘルプ」を押して、手順どおりに進める\n\n"
                + "どちらか分からないときは「ワイヤレス デバッグ」を開き、「ペア設定コードによるデバイスのペア設定」があればペア設定コード接続、なければ直接接続を選んでください。\n\n"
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
                + "設定完了後は設定 › ADB Shell が緑色になります。サービスをオフにした場合、大型システム更新後、または再インストール後は赤くなります。設定 › ADB Shell から再設定するか、スマホ画面のペア設定コードで再接続してください。黄色は、権限は設定済みでもホームボタンのサービスが動いていない状態です。同じ画面で「ホームボタンのサービスを再起動」を選んでください。";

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
                + "설정 완료 후 설정 › ADB Shell에 초록 불이 표시됩니다. 서비스를 끄거나 큰 OS 업데이트·재설치 후에는 빨간 불이 되며, 설정 › ADB Shell에서 다시 설정하거나 휴대폰 페이지의 페어링 코드로 다시 연결하면 복구됩니다. 노란 불은 권한은 있지만 홈 버튼 서비스가 실행되지 않는다는 뜻입니다. 같은 화면에서 ‘홈 버튼 서비스 다시 시작’을 선택하세요.";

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
                + "- Accessibilité : redirige Accueil et détecte l'inactivité (étang aux koïs)\n"
                + "- Accès aux notifications : contrôle et infos « En lecture »\n"
                + "- WRITE_SECURE_SETTINGS : garde le bouton Accueil actif\n"
                + "- ACCESS_FINE_LOCATION : lit le nom du Wi-Fi (jamais votre position)\n"
                + "- READ_EXTERNAL_STORAGE : choisit des images pour Changer l'icône\n"
                + "- REQUEST_INSTALL_PACKAGES : installe les mises à jour dans l'app\n"
                + "- ACCESS_RESTRICTED_SETTINGS (Android 13+) : garde le service d'accessibilité actif hors Play Store\n"
                + "- BLUETOOTH_CONNECT (Android 12+) : état du bouton Bluetooth\n"
                + "- GET_USAGE_STATS, SYSTEM_ALERT_WINDOW, DUMP (Fire OS 6 uniquement) : remplace le service Accueil\n\n"
                + "## Voyant vert ADB Shell\n"
                + "Une fois prêt, Paramètres › ADB Shell affiche un voyant vert. Il passe au rouge après désactivation, mise à jour majeure ou réinstallation ; relancez la configuration depuis Paramètres › ADB Shell ou reconnectez-vous par code sur la page téléphone. S'il est jaune, le service du bouton Accueil ne fonctionne pas : choisissez « Relancer le service du bouton Accueil » au même endroit.";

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
                + "Nach der Einrichtung leuchtet Einstellungen › ADB Shell grün. Bei Deaktivierung, großem System-Update oder Neuinstallation wird es rot – dort einfach erneut einrichten oder auf der Handy-Seite per Code neu koppeln. Gelb heißt: Der Dienst für die Home-Taste läuft nicht – dort „Dienst für die Home-Taste neu starten“ wählen.";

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
                + "Al terminar, Ajustes › ADB Shell mostrará luz verde. Si se desactiva, tras una gran actualización o al reinstalar, se pondrá roja; vuelve a configurar allí o reconecta por código desde la página del móvil. En amarillo, el servicio del botón Inicio no está activo: elige allí «Reiniciar el servicio del botón Inicio».";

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
                + "Quando pronto, Configurações › ADB Shell exibirá luz verde. Ela fica vermelha após desativação, grande atualização ou reinstalação; reconfigurar lá ou reconectar por código na página do celular resolve. Amarela significa que o serviço do botão Início não está ativo: escolha lá “Reiniciar o serviço do botão Início”.";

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
                + "Al termine, Impostazioni › ADB Shell mostra la spia verde. Diventa rossa dopo disattivazione, aggiornamenti importanti o reinstallazione: riconfigura lì o riconnetti con codice dalla pagina sul telefono. Gialla significa che il servizio del tasto Home non è attivo: scegli lì «Riavvia il servizio del tasto Home».";

            case "ru": return
                "Спасибо за поддержку Glass Pro Launcher! Завершите настройку, и кнопка «Домой» будет возвращать сюда. Компьютер не нужен.\n\n"
                + "## Шаг 1: включите режим разработчика (Developer options)\n"
                + "Нажмите «Домой» на пульте, чтобы выйти, и откройте настройки ТВ:\n"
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
                + "- Спец. возможности: перехват кнопки «Домой» и ожидание для пруда с карпами\n"
                + "- Доступ к уведомлениям: показ и управление «Сейчас играет»\n"
                + "- WRITE_SECURE_SETTINGS: поддерживает работу службы кнопки «Домой»\n"
                + "- ACCESS_FINE_LOCATION: читает имя Wi-Fi (местоположение не читается)\n"
                + "- READ_EXTERNAL_STORAGE: выбор фото в «Сменить значок»\n"
                + "- REQUEST_INSTALL_PACKAGES: установка обновлений из приложения\n"
                + "- ACCESS_RESTRICTED_SETTINGS (Android 13+): сохраняет службу специальных возможностей для APK\n"
                + "- BLUETOOTH_CONNECT (Android 12+): статус кнопки Bluetooth\n"
                + "- GET_USAGE_STATS, SYSTEM_ALERT_WINDOW, DUMP (только Fire OS 6): замена службы кнопки «Домой»\n\n"
                + "## Зелёный индикатор ADB Shell\n"
                + "После настройки в Настройки › ADB Shell горит зелёный индикатор. После отключения, крупного обновления или переустановки он станет красным — повторите настройку там или переподключитесь по коду на странице телефона. Жёлтый означает, что служба кнопки «Домой» не работает: выберите там «Перезапустить службу кнопки „Домой“».";

            case "id": return
                "Terima kasih telah mendukung Glass Pro Launcher! Selesaikan penyiapan ini dan tombol Beranda akan kembali ke sini. Tidak perlu komputer.\n\n"
                + "## Langkah 1: Aktifkan Opsi developer (Developer options)\n"
                + "Tekan Beranda di remote untuk keluar, lalu buka setelan TV:\n"
                + "- Fire TV: Settings › My Fire TV (Device & Software di sebagian TV) › About. Tekan OK 7 kali pada nama perangkat\n"
                + "- Google TV / Android TV: Setelan › Sistem › Tentang. Tekan OK 7 kali pada \"Versi OS Android TV\" (Android TV OS build)\n\n"
                + "## Langkah 2: Pilih satu cara di Opsi developer\n"
                + "**Koneksi langsung (Fire TV, atau Android TV dengan port 5555 terbuka)**\n"
                + "- Aktifkan \"Debugging ADB\" (ADB debugging) atau \"Debugging jaringan\"\n"
                + "- Buka lagi Glass Pro Launcher dan pilih \"Koneksi langsung\"\n"
                + "- Permintaan koneksi (VPN): tekan OK. Hanya dipakai sekali untuk menjangkau ADB milik TV sendiri. Tidak ada yang melewati server, dan koneksi tertutup sendiri setelah selesai\n"
                + "- \"Izinkan debugging USB?\" (Allow USB debugging?): centang \"Selalu izinkan\" (Always allow), lalu tekan OK\n\n"
                + "**Kode penyambungan (Google TV, atau TV dengan \"Sambungkan perangkat dengan kode penyambungan\")**\n"
                + "- Aktifkan \"Proses debug nirkabel\" (Wireless debugging)\n"
                + "- Buka lagi Glass Pro Launcher dan pilih \"Kode penyambungan\"\n"
                + "- Pindai kode QR dengan ponsel, buka tab \"Lainnya\", tekan \"Bantuan\" di bawah \"Kode penyambungan\", lalu ikuti langkahnya\n\n"
                + "Bingung pilih yang mana? Buka \"Proses debug nirkabel\": jika ada \"Sambungkan perangkat dengan kode penyambungan\" (Pair device with pairing code), pilih Kode penyambungan. Jika tidak ada, pilih Koneksi langsung.\n\n"
                + "## Izin yang diaktifkan\n"
                + "- Layanan aksesibilitas: Beranda kembali ke Glass Pro Launcher, dan waktu tanpa aktivitas memunculkan kolam koi\n"
                + "- Akses notifikasi: Sedang Diputar menampilkan lagu dan mengontrol pemutaran\n"
                + "- WRITE_SECURE_SETTINGS: menjaga layanan tombol Beranda tetap aktif\n"
                + "- ACCESS_FINE_LOCATION: membaca nama Wi-Fi (lokasi Anda tidak pernah dibaca)\n"
                + "- READ_EXTERNAL_STORAGE: memilih foto di Ubah Ikon\n"
                + "- REQUEST_INSTALL_PACKAGES: menginstal pembaruan langsung dari aplikasi\n"
                + "- ACCESS_RESTRICTED_SETTINGS (Android 13+): menjaga layanan tombol Beranda tetap aktif untuk instalasi sideload\n"
                + "- BLUETOOTH_CONNECT (Android 12+): menunjukkan apakah Bluetooth aktif\n"
                + "- GET_USAGE_STATS, SYSTEM_ALERT_WINDOW, DUMP (khusus Fire OS 6): pengganti layanan tombol Beranda dan mendeteksi waktu tanpa aktivitas\n\n"
                + "## Lampu hijau ADB Shell\n"
                + "Setelah siap, Setelan › ADB Shell menampilkan lampu hijau. Lampu menjadi merah jika akses aksesibilitas atau notifikasi dimatikan, setelah pembaruan OS besar (Fire OS / Google TV), atau setelah instal ulang. Pulihkan lewat Setelan › ADB Shell › Siapkan izin lagi, atau sambungkan ulang dengan kode di halaman ponsel. Kuning berarti layanan tombol Beranda tidak berjalan: pilih “Mulai ulang layanan tombol Beranda” di sana.";

            case "cs": return
                "Děkujeme, že podporujete Glass Pro Launcher! Dokončete toto nastavení a tlačítko Domů vás bude vracet sem. Počítač není potřeba.\n\n"
                + "## Krok 1: Zapněte nabídku Pro vývojáře (Developer options)\n"
                + "Tlačítkem Domů na ovladači odejděte a otevřete nastavení TV:\n"
                + "- Fire TV: Settings › My Fire TV (na některých TV Device & Software) › About. Na názvu zařízení stiskněte 7× OK\n"
                + "- Google TV / Android TV: Nastavení › Systém › O zařízení. Na „Sestavení operačního systému Android TV“ (Android TV OS build) stiskněte 7× OK\n\n"
                + "## Krok 2: V nabídce Pro vývojáře vyberte jeden způsob\n"
                + "**Přímé připojení (Fire TV, nebo Android TV s otevřeným portem 5555)**\n"
                + "- Zapněte „Ladění ADB“ (ADB debugging) nebo „Síťové ladění“\n"
                + "- Znovu otevřete Glass Pro Launcher a zvolte „Přímé připojení“\n"
                + "- Žádost o připojení (VPN): stiskněte OK. Použije se jen jednou, k dosažení vlastního ADB v TV. Nic neprochází přes žádný server a po dokončení se samo zavře\n"
                + "- „Povolit ladění přes USB?“ (Allow USB debugging?): zaškrtněte „Vždy povolit“ (Always allow) a stiskněte OK\n\n"
                + "**Párovací kód (Google TV, nebo TV s volbou „Párovat zařízení pomocí párovacího kódu“)**\n"
                + "- Zapněte „Bezdrátové ladění“ (Wireless debugging)\n"
                + "- Znovu otevřete Glass Pro Launcher a zvolte „Párovací kód“\n"
                + "- Naskenujte QR kód telefonem, otevřete kartu „Další“, u položky „Párovací kód“ stiskněte „Nápověda“ a postupujte podle kroků\n\n"
                + "Nevíte, který zvolit? Otevřete „Bezdrátové ladění“: pokud vidíte „Párovat zařízení pomocí párovacího kódu“ (Pair device with pairing code), zvolte Párovací kód. Jinak zvolte Přímé připojení.\n\n"
                + "## Oprávnění, která se zapnou\n"
                + "- Služba usnadnění: tlačítko Domů vede do Glass Pro Launcheru a při nečinnosti se ukáže jezírko s koi\n"
                + "- Přístup k oznámením: Právě hraje ukazuje skladbu a ovládá přehrávání\n"
                + "- WRITE_SECURE_SETTINGS: udržuje službu tlačítka Domů zapnutou\n"
                + "- ACCESS_FINE_LOCATION: čte název Wi-Fi (vaše poloha se nikdy nečte)\n"
                + "- READ_EXTERNAL_STORAGE: výběr fotek ve Změnit ikonu\n"
                + "- REQUEST_INSTALL_PACKAGES: instaluje aktualizace přímo z aplikace\n"
                + "- ACCESS_RESTRICTED_SETTINGS (Android 13+): služba tlačítka Domů zůstane zapnutá i při instalaci mimo obchod\n"
                + "- BLUETOOTH_CONNECT (Android 12+): ukazuje, zda je Bluetooth zapnuté\n"
                + "- GET_USAGE_STATS, SYSTEM_ALERT_WINDOW, DUMP (jen Fire OS 6): zastupuje službu tlačítka Domů a zjišťuje nečinnost\n\n"
                + "## Zelené světlo ADB Shell\n"
                + "Po nastavení ukazuje Nastavení › ADB Shell zelené světlo. Zčervená, když se vypne služba usnadnění nebo přístup k oznámením, po velké aktualizaci systému (Fire OS / Google TV) nebo po přeinstalaci. Obnovíte ho v Nastavení › ADB Shell › Nastavit oprávnění znovu, nebo novým spárováním na stránce v telefonu. Žlutá znamená, že služba tlačítka Domů neběží: vyberte tam „Restartovat službu tlačítka Domů“.";

            case "nl": return
                "Bedankt voor je steun aan Glass Pro Launcher! Rond dit af en de Home-knop brengt je hier terug. Geen computer nodig.\n\n"
                + "## Stap 1: Zet Ontwikkelaarsopties aan (Developer options)\n"
                + "Druk op Home op de afstandsbediening om te vertrekken en open de instellingen van de tv:\n"
                + "- Fire TV: Instellingen (Settings) › My Fire TV (Device & Software op sommige tv's) › About. Druk 7 keer op OK op de apparaatnaam\n"
                + "- Google TV / Android TV: Instellingen › Systeem › Over. Druk 7 keer op OK op \"OS-build van Android TV\" (Android TV OS build)\n\n"
                + "## Stap 2: Kies één manier in Ontwikkelaarsopties\n"
                + "**Directe verbinding (Fire TV, of een Android TV met poort 5555 open)**\n"
                + "- Zet \"ADB-foutopsporing\" (ADB debugging) of \"Netwerkfoutopsporing\" aan\n"
                + "- Open Glass Pro Launcher opnieuw en kies \"Directe verbinding\"\n"
                + "- Verbindingsverzoek (VPN): druk op OK. Dit wordt maar één keer gebruikt om de eigen ADB van de tv te bereiken. Er gaat niets via een server en het sluit vanzelf als het klaar is\n"
                + "- \"USB-foutopsporing toestaan?\" (Allow USB debugging?): vink \"Altijd toestaan\" (Always allow) aan en druk op OK\n\n"
                + "**Koppelingscode (Google TV, of een tv met \"Apparaat koppelen met koppelingscode\")**\n"
                + "- Zet \"Draadloze foutopsporing\" (Wireless debugging) aan\n"
                + "- Open Glass Pro Launcher opnieuw en kies \"Koppelingscode\"\n"
                + "- Scan de QR-code met je telefoon, open het tabblad \"Meer\", druk op \"Hulp\" bij \"Koppelingscode\" en volg de stappen\n\n"
                + "Weet je niet welke? Open \"Draadloze foutopsporing\": zie je \"Apparaat koppelen met koppelingscode\" (Pair device with pairing code), kies dan Koppelingscode. Kies anders Directe verbinding.\n\n"
                + "## Rechten die worden aangezet\n"
                + "- Toegankelijkheidsservice: Home gaat terug naar Glass Pro Launcher en bij inactiviteit verschijnt de koivijver\n"
                + "- Toegang tot meldingen: Speelt nu toont het nummer en bedient het afspelen\n"
                + "- WRITE_SECURE_SETTINGS: houdt de service voor de Home-knop aan\n"
                + "- ACCESS_FINE_LOCATION: leest de naam van de wifi (je locatie wordt nooit gelezen)\n"
                + "- READ_EXTERNAL_STORAGE: kiest foto's in Pictogram wijzigen\n"
                + "- REQUEST_INSTALL_PACKAGES: installeert updates direct vanuit de app\n"
                + "- ACCESS_RESTRICTED_SETTINGS (Android 13+): houdt de service voor de Home-knop aan bij installatie buiten de winkel om\n"
                + "- BLUETOOTH_CONNECT (Android 12+): toont of bluetooth aan staat\n"
                + "- GET_USAGE_STATS, SYSTEM_ALERT_WINDOW, DUMP (alleen Fire OS 6): vervangt de service voor de Home-knop en merkt inactiviteit op\n\n"
                + "## Groen lampje van ADB Shell\n"
                + "Na het instellen toont Instellingen › ADB Shell een groen lampje. Het wordt rood als toegankelijkheid of toegang tot meldingen wordt uitgezet, na een grote systeemupdate (Fire OS / Google TV) of na opnieuw installeren. Herstel het via Instellingen › ADB Shell › Rechten opnieuw instellen, of koppel opnieuw via de telefoonpagina. Geel betekent dat de service voor de Home-knop niet draait: kies daar ‘Service voor de Home-knop opnieuw starten’.";

            case "pl": return
                "Dziękujemy za wspieranie Glass Pro Launchera! Dokończ tę konfigurację, a przycisk Home będzie wracał tutaj. Komputer nie jest potrzebny.\n\n"
                + "## Krok 1: Włącz Opcje programisty (Developer options)\n"
                + "Naciśnij Home na pilocie, aby wyjść, i otwórz ustawienia telewizora:\n"
                + "- Fire TV: Ustawienia (Settings) › My Fire TV (na niektórych telewizorach Device & Software) › About. Na nazwie urządzenia naciśnij OK 7 razy\n"
                + "- Google TV / Android TV: Ustawienia › System › Informacje. Na „Kompilacja systemu operacyjnego Android TV” (Android TV OS build) naciśnij OK 7 razy\n\n"
                + "## Krok 2: Wybierz jeden sposób w Opcjach programisty\n"
                + "**Połączenie bezpośrednie (Fire TV lub Android TV z otwartym portem 5555)**\n"
                + "- Włącz „Debugowanie ADB” (ADB debugging) lub „Debugowanie sieciowe”\n"
                + "- Otwórz ponownie Glass Pro Launcher i wybierz „Połączenie bezpośrednie”\n"
                + "- Prośba o połączenie (VPN): naciśnij OK. Służy tylko raz, do połączenia z własnym ADB telewizora. Nic nie przechodzi przez żaden serwer, a po zakończeniu samo się zamyka\n"
                + "- „Zezwalać na debugowanie USB?” (Allow USB debugging?): zaznacz „Zawsze zezwalaj” (Always allow) i naciśnij OK\n\n"
                + "**Kod parowania (Google TV lub telewizor z opcją „Sparuj urządzenie przy pomocy kodu parowania”)**\n"
                + "- Włącz „Debugowanie bezprzewodowe” (Wireless debugging)\n"
                + "- Otwórz ponownie Glass Pro Launcher i wybierz „Kod parowania”\n"
                + "- Zeskanuj kod QR telefonem, otwórz kartę „Więcej”, naciśnij „Pomoc” przy „Kod parowania” i wykonaj kroki\n\n"
                + "Nie wiesz, co wybrać? Otwórz „Debugowanie bezprzewodowe”: jeśli widzisz „Sparuj urządzenie przy pomocy kodu parowania” (Pair device with pairing code), wybierz Kod parowania. W przeciwnym razie wybierz Połączenie bezpośrednie.\n\n"
                + "## Uprawnienia, które zostaną włączone\n"
                + "- Usługa ułatwień dostępu: Home wraca do Glass Pro Launchera, a przy bezczynności pojawia się staw z koi\n"
                + "- Dostęp do powiadomień: Teraz odtwarzane pokazuje utwór i steruje odtwarzaniem\n"
                + "- WRITE_SECURE_SETTINGS: utrzymuje usługę przycisku Home włączoną\n"
                + "- ACCESS_FINE_LOCATION: odczytuje nazwę Wi-Fi (Twoja lokalizacja nigdy nie jest odczytywana)\n"
                + "- READ_EXTERNAL_STORAGE: wybór zdjęć w Zmień ikonę\n"
                + "- REQUEST_INSTALL_PACKAGES: instaluje aktualizacje prosto z aplikacji\n"
                + "- ACCESS_RESTRICTED_SETTINGS (Android 13+): usługa przycisku Home pozostaje włączona przy instalacji spoza sklepu\n"
                + "- BLUETOOTH_CONNECT (Android 12+): pokazuje, czy Bluetooth jest włączony\n"
                + "- GET_USAGE_STATS, SYSTEM_ALERT_WINDOW, DUMP (tylko Fire OS 6): zastępuje usługę przycisku Home i wykrywa bezczynność\n\n"
                + "## Zielona lampka ADB Shell\n"
                + "Po konfiguracji Ustawienia › ADB Shell pokazuje zieloną lampkę. Zmienia się na czerwoną po wyłączeniu ułatwień dostępu lub dostępu do powiadomień, po dużej aktualizacji systemu (Fire OS / Google TV) albo po ponownej instalacji. Przywrócisz ją w Ustawienia › ADB Shell › Skonfiguruj uprawnienia ponownie lub parując ponownie na stronie w telefonie. Żółta oznacza, że usługa przycisku Home nie działa: wybierz tam „Uruchom ponownie usługę przycisku Home”.";

            case "vi": return
                "Cảm ơn bạn đã ủng hộ Glass Pro Launcher! Hoàn tất phần thiết lập này và nút Home sẽ quay về đây. Không cần máy tính.\n\n"
                + "## Bước 1: Bật Tùy chọn cho nhà phát triển (Developer options)\n"
                + "Nhấn Home trên điều khiển để thoát, rồi mở cài đặt của TV:\n"
                + "- Fire TV: Settings › My Fire TV (Device & Software trên một số TV) › About. Nhấn OK 7 lần vào tên thiết bị\n"
                + "- Google TV / Android TV: Cài đặt › Hệ thống › Giới thiệu. Nhấn OK 7 lần vào \"Bản dựng hệ điều hành Android TV\" (Android TV OS build)\n\n"
                + "## Bước 2: Chọn một cách trong Tùy chọn cho nhà phát triển\n"
                + "**Kết nối trực tiếp (Fire TV, hoặc Android TV đã mở cổng 5555)**\n"
                + "- Bật \"Gỡ lỗi ADB\" (ADB debugging) hoặc \"Gỡ lỗi mạng\"\n"
                + "- Mở lại Glass Pro Launcher và chọn \"Kết nối trực tiếp\"\n"
                + "- Yêu cầu kết nối (VPN): nhấn OK. Chỉ dùng một lần để kết nối với ADB của chính TV. Không có gì đi qua máy chủ nào, và kết nối tự đóng khi xong\n"
                + "- \"Cho phép gỡ lỗi qua USB?\" (Allow USB debugging?): đánh dấu \"Luôn cho phép\" (Always allow), rồi nhấn OK\n\n"
                + "**Mã ghép nối (Google TV, hoặc TV có \"Ghép nối thiết bị bằng mã ghép nối\")**\n"
                + "- Bật \"Gỡ lỗi qua Wi-Fi\" (Wireless debugging)\n"
                + "- Mở lại Glass Pro Launcher và chọn \"Mã ghép nối\"\n"
                + "- Quét mã QR bằng điện thoại, mở thẻ \"Thêm\", nhấn \"Trợ giúp\" ở mục \"Mã ghép nối\" và làm theo các bước\n\n"
                + "Không chắc nên chọn cách nào? Mở \"Gỡ lỗi qua Wi-Fi\": nếu thấy \"Ghép nối thiết bị bằng mã ghép nối\" (Pair device with pairing code), hãy chọn Mã ghép nối. Nếu không, hãy chọn Kết nối trực tiếp.\n\n"
                + "## Các quyền sẽ được bật\n"
                + "- Dịch vụ hỗ trợ tiếp cận: nút Home quay về Glass Pro Launcher, và hồ cá koi hiện khi không dùng\n"
                + "- Quyền truy cập thông báo: Đang phát hiện tên bài hát và điều khiển phát\n"
                + "- WRITE_SECURE_SETTINGS: giữ cho dịch vụ nút Home luôn bật\n"
                + "- ACCESS_FINE_LOCATION: đọc tên Wi-Fi (không bao giờ đọc vị trí của bạn)\n"
                + "- READ_EXTERNAL_STORAGE: chọn ảnh trong Đổi biểu tượng\n"
                + "- REQUEST_INSTALL_PACKAGES: cài bản cập nhật ngay trong ứng dụng\n"
                + "- ACCESS_RESTRICTED_SETTINGS (Android 13+): giữ dịch vụ nút Home luôn bật khi cài từ ngoài cửa hàng\n"
                + "- BLUETOOTH_CONNECT (Android 12+): cho biết Bluetooth có đang bật không\n"
                + "- GET_USAGE_STATS, SYSTEM_ALERT_WINDOW, DUMP (chỉ Fire OS 6): thay cho dịch vụ nút Home và phát hiện thời gian không dùng\n\n"
                + "## Đèn xanh của ADB Shell\n"
                + "Khi thiết lập xong, Cài đặt › ADB Shell hiện đèn xanh. Đèn chuyển đỏ nếu quyền hỗ trợ tiếp cận hoặc thông báo bị tắt, sau bản cập nhật hệ điều hành lớn (Fire OS / Google TV), hoặc sau khi cài lại. Khôi phục bằng Cài đặt › ADB Shell › Thiết lập lại quyền, hoặc ghép nối lại trên trang điện thoại. Đèn vàng nghĩa là dịch vụ nút Home không chạy: chọn “Khởi động lại dịch vụ nút Home” tại đó.";

            case "tr": return
                "Glass Pro Launcher'ı desteklediğiniz için teşekkürler! Bu kurulumu bitirin, Ana Ekran tuşu buraya dönsün. Bilgisayar gerekmez.\n\n"
                + "## 1. adım: Geliştirici seçenekleri'ni açın (Developer options)\n"
                + "Çıkmak için kumandada Ana Ekran tuşuna basın, sonra TV'nin ayarlarını açın:\n"
                + "- Fire TV: Ayarlar (Settings) › My Fire TV (bazı TV'lerde Device & Software) › About. Cihaz adının üzerinde 7 kez OK'a basın\n"
                + "- Google TV / Android TV: Ayarlar › Sistem › Hakkında. \"Android TV OS derlemesi\" (Android TV OS build) üzerinde 7 kez OK'a basın\n\n"
                + "## 2. adım: Geliştirici seçenekleri'nde bir yol seçin\n"
                + "**Doğrudan bağlantı (Fire TV veya 5555 bağlantı noktası açık Android TV)**\n"
                + "- \"ADB hata ayıklaması\" (ADB debugging) veya \"Ağ hata ayıklaması\" seçeneğini açın\n"
                + "- Glass Pro Launcher'ı yeniden açıp \"Doğrudan bağlantı\"yı seçin\n"
                + "- Bağlantı isteği (VPN): OK'a basın. TV'nin kendi ADB'sine ulaşmak için yalnızca bir kez kullanılır. Hiçbir şey bir sunucudan geçmez ve bitince kendiliğinden kapanır\n"
                + "- \"USB hata ayıklamasına izin verilsin mi?\" (Allow USB debugging?): \"Her zaman izin ver\" (Always allow) seçeneğini işaretleyip OK'a basın\n\n"
                + "**Eşleme kodu (Google TV veya \"Eşleme kodu ile cihaz eşle\" bulunan TV)**\n"
                + "- \"Kablosuz hata ayıklama\" (Wireless debugging) seçeneğini açın\n"
                + "- Glass Pro Launcher'ı yeniden açıp \"Eşleme kodu\"nu seçin\n"
                + "- QR kodunu telefonunuzla tarayın, \"Diğer\" sekmesini açın, \"Eşleme kodu\" altındaki \"Yardım\"a basıp adımları izleyin\n\n"
                + "Hangisini seçeceğinizden emin değil misiniz? \"Kablosuz hata ayıklama\"yı açın: \"Eşleme kodu ile cihaz eşle\" (Pair device with pairing code) varsa Eşleme kodu'nu, yoksa Doğrudan bağlantı'yı seçin.\n\n"
                + "## Açılacak izinler\n"
                + "- Erişilebilirlik hizmeti: Ana Ekran tuşu Glass Pro Launcher'a döner, boşta kalınca koi havuzu görünür\n"
                + "- Bildirim erişimi: Şimdi Çalıyor şarkıyı gösterir ve oynatmayı yönetir\n"
                + "- WRITE_SECURE_SETTINGS: Ana Ekran tuşu hizmetini açık tutar\n"
                + "- ACCESS_FINE_LOCATION: kablosuz ağ adını okur (konumunuz asla okunmaz)\n"
                + "- READ_EXTERNAL_STORAGE: Simgeyi Değiştir'de fotoğraf seçer\n"
                + "- REQUEST_INSTALL_PACKAGES: güncellemeleri doğrudan uygulamadan yükler\n"
                + "- ACCESS_RESTRICTED_SETTINGS (Android 13+): mağaza dışından yüklemede Ana Ekran tuşu hizmetini açık tutar\n"
                + "- BLUETOOTH_CONNECT (Android 12+): Bluetooth'un açık olup olmadığını gösterir\n"
                + "- GET_USAGE_STATS, SYSTEM_ALERT_WINDOW, DUMP (yalnızca Fire OS 6): Ana Ekran tuşu hizmetinin yerini tutar ve boşta kalmayı algılar\n\n"
                + "## ADB Shell yeşil ışığı\n"
                + "Kurulum bitince Ayarlar › ADB Shell yeşil ışık gösterir. Erişilebilirlik veya bildirim erişimi kapatılırsa, büyük bir sistem güncellemesinden (Fire OS / Google TV) ya da yeniden yüklemeden sonra kırmızıya döner. Ayarlar › ADB Shell › İzinleri yeniden ayarla ile veya telefon sayfasında yeniden eşleyerek düzeltin. Sarı ışık, Ana Ekran tuşu hizmetinin çalışmadığını gösterir: aynı yerde “Ana Ekran tuşu hizmetini yeniden başlat” seçeneğini seçin.";

            case "uk": return
                "Дякуємо, що підтримуєте Glass Pro Launcher! Завершіть це налаштування, і кнопка «Додому» повертатиме сюди. Комп’ютер не потрібен.\n\n"
                + "## Крок 1. Увімкніть параметри розробника (Developer options)\n"
                + "Натисніть «Додому» на пульті, щоб вийти, і відкрийте налаштування ТВ:\n"
                + "- Fire TV: Settings › My Fire TV (на деяких ТВ Device & Software) › About. На назві пристрою натисніть OK 7 разів\n"
                + "- Google TV / Android TV: Налаштування › Система › Про пристрій. На «Складання ОС Android TV» (Android TV OS build) натисніть OK 7 разів\n\n"
                + "## Крок 2. Виберіть один спосіб у параметрах розробника\n"
                + "**Пряме з’єднання (Fire TV або Android TV з відкритим портом 5555)**\n"
                + "- Увімкніть «Налагодження ADB» (ADB debugging) або «Мережеве налагодження»\n"
                + "- Знову відкрийте Glass Pro Launcher і виберіть «Пряме з’єднання»\n"
                + "- Запит на з’єднання (VPN): натисніть OK. Він потрібен лише раз, щоб дістатися власного ADB телевізора. Нічого не проходить через сервери, а після завершення з’єднання закривається саме\n"
                + "- «Дозволити налагодження USB?» (Allow USB debugging?): позначте «Завжди дозволяти» (Always allow) і натисніть OK\n\n"
                + "**Код підключення (Google TV або ТВ із пунктом «Підключати пристрій за допомогою коду підключення»)**\n"
                + "- Увімкніть «Налагодження через Wi-Fi» (Wireless debugging)\n"
                + "- Знову відкрийте Glass Pro Launcher і виберіть «Код підключення»\n"
                + "- Відскануйте QR-код телефоном, відкрийте вкладку «Більше», натисніть «Довідка» біля «Код підключення» і виконайте кроки\n\n"
                + "Не знаєте, що вибрати? Відкрийте «Налагодження через Wi-Fi»: якщо там є «Підключати пристрій за допомогою коду підключення» (Pair device with pairing code), виберіть «Код підключення». Якщо ні — «Пряме з’єднання».\n\n"
                + "## Дозволи, які буде ввімкнено\n"
                + "- Служба доступності: «Додому» повертає до Glass Pro Launcher, а під час бездіяльності з’являється ставок із коі\n"
                + "- Доступ до сповіщень: «Зараз грає» показує пісню та керує відтворенням\n"
                + "- WRITE_SECURE_SETTINGS: тримає службу кнопки «Додому» ввімкненою\n"
                + "- ACCESS_FINE_LOCATION: читає назву Wi-Fi (ваше місцезнаходження ніколи не читається)\n"
                + "- READ_EXTERNAL_STORAGE: вибір фото в «Змінити значок»\n"
                + "- REQUEST_INSTALL_PACKAGES: установлює оновлення просто з додатка\n"
                + "- ACCESS_RESTRICTED_SETTINGS (Android 13+): служба кнопки «Додому» лишається ввімкненою, якщо додаток установлено не з магазину\n"
                + "- BLUETOOTH_CONNECT (Android 12+): показує, чи ввімкнено Bluetooth\n"
                + "- GET_USAGE_STATS, SYSTEM_ALERT_WINDOW, DUMP (лише Fire OS 6): замінює службу кнопки «Додому» й визначає бездіяльність\n\n"
                + "## Зелений індикатор ADB Shell\n"
                + "Після налаштування Налаштування › ADB Shell показує зелений індикатор. Він стає червоним, якщо вимкнути службу доступності або доступ до сповіщень, після великого оновлення системи (Fire OS / Google TV) або перевстановлення. Відновіть його: Налаштування › ADB Shell › Налаштувати дозволи знову, або підключіться повторно на сторінці в телефоні. Жовтий означає, що служба кнопки «Додому» не працює: виберіть там «Перезапустити службу кнопки „Додому“».";

            case "hi": return
                "Glass Pro Launcher का साथ देने के लिए धन्यवाद! यह सेटअप पूरा करें, फिर होम बटन आपको यहीं लाएगा। कंप्यूटर की ज़रूरत नहीं।\n\n"
                + "## चरण 1: डेवलपर के लिए सेटिंग और टूल चालू करें (Developer options)\n"
                + "बाहर जाने के लिए रिमोट पर होम दबाएं, फिर टीवी की सेटिंग खोलें:\n"
                + "- Fire TV: Settings › My Fire TV (कुछ टीवी पर Device & Software) › About. डिवाइस के नाम पर 7 बार OK दबाएं\n"
                + "- Google TV / Android TV: सेटिंग › सिस्टम › संक्षिप्त विवरण (About). \"Android TV के ओएस बिल्ड का वर्शन\" (Android TV OS build) पर 7 बार OK दबाएं\n\n"
                + "## चरण 2: डेवलपर के लिए सेटिंग और टूल में एक तरीका चुनें\n"
                + "**सीधा कनेक्शन (Fire TV, या Android TV जिसमें पोर्ट 5555 खुला हो)**\n"
                + "- \"ADB डीबग करना\" (ADB debugging) या \"नेटवर्क डीबग करना\" चालू करें\n"
                + "- Glass Pro Launcher फिर से खोलें और \"सीधा कनेक्शन\" चुनें\n"
                + "- कनेक्शन का अनुरोध (VPN): OK दबाएं। यह सिर्फ़ एक बार, टीवी के अपने ADB तक पहुंचने के लिए इस्तेमाल होता है। कुछ भी किसी सर्वर से नहीं गुज़रता और काम पूरा होने पर यह खुद बंद हो जाता है\n"
                + "- \"USB डीबगिंग करने दें?\" (Allow USB debugging?): \"हमेशा अनुमति दें\" (Always allow) पर निशान लगाकर OK दबाएं\n\n"
                + "**जोड़ने का कोड (Google TV, या ऐसा टीवी जिसमें \"जोड़ने का कोड इस्तेमाल करके, डिवाइस जोड़ें\" हो)**\n"
                + "- \"वॉयरलेस डीबगिंग\" (Wireless debugging) चालू करें\n"
                + "- Glass Pro Launcher फिर से खोलें और \"जोड़ने का कोड\" चुनें\n"
                + "- फ़ोन से QR कोड स्कैन करें, \"ज़्यादा\" टैब खोलें, \"जोड़ने का कोड\" के नीचे \"मदद\" दबाएं और चरणों का पालन करें\n\n"
                + "पता नहीं कौन सा चुनें? \"वॉयरलेस डीबगिंग\" खोलें: अगर \"जोड़ने का कोड इस्तेमाल करके, डिवाइस जोड़ें\" (Pair device with pairing code) दिखे, तो जोड़ने का कोड चुनें। नहीं तो सीधा कनेक्शन चुनें।\n\n"
                + "## चालू होने वाली अनुमतियां\n"
                + "- सुलभता सेवा: होम बटन Glass Pro Launcher पर लौटाता है और इस्तेमाल न होने पर मछलियों का तालाब दिखता है\n"
                + "- सूचनाओं का ऐक्सेस: अभी चल रहा है में गाना दिखता है और प्लेबैक कंट्रोल होता है\n"
                + "- WRITE_SECURE_SETTINGS: होम बटन की सेवा चालू रखता है\n"
                + "- ACCESS_FINE_LOCATION: वाई-फ़ाई का नाम पढ़ता है (आपकी जगह कभी नहीं पढ़ी जाती)\n"
                + "- READ_EXTERNAL_STORAGE: आइकॉन बदलें में फ़ोटो चुनने के लिए\n"
                + "- REQUEST_INSTALL_PACKAGES: ऐप्लिकेशन से सीधे अपडेट इंस्टॉल करता है\n"
                + "- ACCESS_RESTRICTED_SETTINGS (Android 13+): स्टोर के बाहर से इंस्टॉल करने पर भी होम बटन की सेवा चालू रखता है\n"
                + "- BLUETOOTH_CONNECT (Android 12+): बताता है कि ब्लूटूथ चालू है या नहीं\n"
                + "- GET_USAGE_STATS, SYSTEM_ALERT_WINDOW, DUMP (सिर्फ़ Fire OS 6): होम बटन की सेवा की जगह काम करता है और इस्तेमाल न होने का पता लगाता है\n\n"
                + "## ADB Shell की हरी बत्ती\n"
                + "सेटअप के बाद सेटिंग › ADB Shell में हरी बत्ती दिखती है। सुलभता या सूचनाओं का ऐक्सेस बंद करने, बड़े सिस्टम अपडेट (Fire OS / Google TV) या फिर से इंस्टॉल करने पर यह लाल हो जाती है। सेटिंग › ADB Shell › अनुमतियां फिर से सेट करें से या फ़ोन पेज पर दोबारा जोड़कर इसे ठीक करें। पीली बत्ती का मतलब है कि होम बटन सेवा नहीं चल रही: वहीं “होम बटन सेवा फिर से चालू करें” चुनें।";

            case "th": return
                "ขอบคุณที่สนับสนุน Glass Pro Launcher! ตั้งค่านี้ให้เสร็จ แล้วปุ่มหน้าแรกจะกลับมาที่นี่ ไม่ต้องใช้คอมพิวเตอร์\n\n"
                + "## ขั้นที่ 1: เปิดตัวเลือกสำหรับนักพัฒนาแอป (Developer options)\n"
                + "กดปุ่มหน้าแรกบนรีโมตเพื่อออก แล้วเปิดการตั้งค่าของทีวี:\n"
                + "- Fire TV: Settings › My Fire TV (บางรุ่นเป็น Device & Software) › About กด OK 7 ครั้งที่ชื่ออุปกรณ์\n"
                + "- Google TV / Android TV: การตั้งค่า › ระบบ › เกี่ยวกับ กด OK 7 ครั้งที่ \"บิลด์ของระบบปฏิบัติการ Android TV\" (Android TV OS build)\n\n"
                + "## ขั้นที่ 2: เลือกหนึ่งวิธีในตัวเลือกสำหรับนักพัฒนาแอป\n"
                + "**เชื่อมต่อโดยตรง (Fire TV หรือ Android TV ที่เปิดพอร์ต 5555)**\n"
                + "- เปิด \"การแก้ไขข้อบกพร่อง ADB\" (ADB debugging) หรือ \"การแก้ไขข้อบกพร่องเครือข่าย\"\n"
                + "- เปิด Glass Pro Launcher อีกครั้ง แล้วเลือก \"เชื่อมต่อโดยตรง\"\n"
                + "- คำขอเชื่อมต่อ (VPN): กด OK ใช้เพียงครั้งเดียวเพื่อเข้าถึง ADB ของทีวีเอง ไม่มีข้อมูลผ่านเซิร์ฟเวอร์ใดๆ และจะปิดเองเมื่อเสร็จ\n"
                + "- \"อนุญาตให้แก้ไขข้อบกพร่อง USB หรือไม่\" (Allow USB debugging?): เลือก \"อนุญาตเสมอ\" (Always allow) แล้วกด OK\n\n"
                + "**รหัสการจับคู่ (Google TV หรือทีวีที่มี \"จับคู่อุปกรณ์ด้วยรหัสการจับคู่\")**\n"
                + "- เปิด \"การแก้ไขข้อบกพร่องผ่าน Wi-Fi\" (Wireless debugging)\n"
                + "- เปิด Glass Pro Launcher อีกครั้ง แล้วเลือก \"รหัสการจับคู่\"\n"
                + "- สแกนคิวอาร์โค้ดด้วยโทรศัพท์ เปิดแท็บ \"เพิ่มเติม\" กด \"ความช่วยเหลือ\" ใต้ \"รหัสการจับคู่\" แล้วทำตามขั้นตอน\n\n"
                + "ไม่แน่ใจว่าจะเลือกวิธีไหน เปิด \"การแก้ไขข้อบกพร่องผ่าน Wi-Fi\": หากมี \"จับคู่อุปกรณ์ด้วยรหัสการจับคู่\" (Pair device with pairing code) ให้เลือกรหัสการจับคู่ หากไม่มี ให้เลือกเชื่อมต่อโดยตรง\n\n"
                + "## สิทธิ์ที่จะเปิด\n"
                + "- บริการการช่วยเหลือพิเศษ: ปุ่มหน้าแรกกลับไปที่ Glass Pro Launcher และแสดงบ่อปลาคาร์ปเมื่อไม่ได้ใช้งาน\n"
                + "- การเข้าถึงการแจ้งเตือน: กำลังเล่นจะแสดงเพลงและควบคุมการเล่น\n"
                + "- WRITE_SECURE_SETTINGS: ทำให้บริการปุ่มหน้าแรกเปิดอยู่เสมอ\n"
                + "- ACCESS_FINE_LOCATION: อ่านชื่อ Wi-Fi (ไม่อ่านตำแหน่งของคุณ)\n"
                + "- READ_EXTERNAL_STORAGE: เลือกรูปในเปลี่ยนไอคอน\n"
                + "- REQUEST_INSTALL_PACKAGES: ติดตั้งการอัปเดตจากในแอปได้เลย\n"
                + "- ACCESS_RESTRICTED_SETTINGS (Android 13+): ทำให้บริการปุ่มหน้าแรกเปิดอยู่เสมอเมื่อติดตั้งจากนอกสโตร์\n"
                + "- BLUETOOTH_CONNECT (Android 12+): แสดงว่าบลูทูธเปิดอยู่หรือไม่\n"
                + "- GET_USAGE_STATS, SYSTEM_ALERT_WINDOW, DUMP (เฉพาะ Fire OS 6): ใช้แทนบริการปุ่มหน้าแรกและตรวจจับช่วงที่ไม่ได้ใช้งาน\n\n"
                + "## ไฟเขียวของ ADB Shell\n"
                + "เมื่อตั้งค่าเสร็จ การตั้งค่า › ADB Shell จะแสดงไฟเขียว ไฟจะเป็นสีแดงหากปิดการช่วยเหลือพิเศษหรือการเข้าถึงการแจ้งเตือน หลังอัปเดตระบบครั้งใหญ่ (Fire OS / Google TV) หรือหลังติดตั้งใหม่ แก้ได้ที่ การตั้งค่า › ADB Shell › ตั้งค่าสิทธิ์อีกครั้ง หรือจับคู่ใหม่ในหน้าบนโทรศัพท์ ไฟเหลืองหมายถึงบริการปุ่มหน้าแรกไม่ทำงาน: เลือก “เริ่มบริการปุ่มหน้าแรกใหม่” ที่หน้าเดียวกัน";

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
                + "Once set up, Settings › ADB Shell shows a green light. It turns red if accessibility or notification access is switched off, after a major OS update (Fire OS / Google TV), or after reinstalling. Settings › ADB Shell › Set up permissions again (or re-pairing on the phone page) brings it back. A yellow light means the Home button service isn't running: choose “Restart the Home button service” there.";
        }
    }
}
