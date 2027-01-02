https://github.com/user-attachments/assets/ac499329-61bc-4525-8dd3-3938fce4cd9b

<div align="center">

<img src="../banner.png" alt="Glass Pro Launcher simgesi" width="360">

# Glass Pro Launcher

### Android TV / Fire TV'nizde Apple TV hissi.

Fire TV ve Android TV için Apple TV tarzında sakin, sade bir ana ekran.
Reklam yok, karmaşa yok, bilgisayar gerekmez.

[English](../../README.md) · [繁體中文](README.zh-TW.md) · [简体中文](README.zh-CN.md) · [Bahasa Indonesia](README.id.md) · [Čeština](README.cs.md) · [Deutsch](README.de.md) · [Español](README.es.md) · [Français](README.fr.md) · [Italiano](README.it.md) · [Nederlands](README.nl.md) · [Polski](README.pl.md) · [Português (Brasil)](README.pt-BR.md) · [Tiếng Việt](README.vi.md) · **Türkçe** · [Русский](README.ru.md) · [Українська](README.uk.md) · [हिन्दी](README.hi.md) · [ไทย](README.th.md) · [日本語](README.ja.md) · [한국어](README.ko.md)

</div>

## Öne çıkanlar

### 💻 Bilgisayarsız eksiksiz kurulum

**Android 7'den en yeni Android TV, Google TV ve Fire TV'ye** kadar çalışır. İzinleri ayarlayın ve ADB komutlarını doğrudan TV'den veya telefonunuzdan çalıştırın:

- **Doğrudan bağlantı:** 5555 numaralı bağlantı noktasını kullanır. Yerel VPN yalnızca TV'nin kendisine ulaşmak için kısa bir süre açılır ve kendiliğinden kapanır.
- **Eşleme kodu:** Kablosuz hata ayıklamadan alınan 6 hane (Android 11+), VPN olmadan şifreli TLS üzerinden.
- **Hiçbir bağlantı açık kalmaz:** Glass Pro Launcher, ADB'yi yalnızca kurulum için veya sizin çalıştırdığınız bir komut için kullanır, ardından bağlantıyı keser. Kurulumdan sonra hata ayıklamayı kapatabilirsiniz; Ana Ekran tuşu çalışmaya devam eder.
- **Yeşil ışık:** **Ayarlar › ADB Shell** yeşile döndüğünde 🟢 her şey hazırdır.
- **Ana Ekran tuşu:** Android 13 ve sonrasında bir güncelleme bu tuşu kapatabilir. Eşleme koduyla ayarlanan TV bunu kendisi onarır veya **Şimdi düzelt** seçeneğini sunar.

Kurulum başarısız olursa [izinleri bilgisayardan verebilirsiniz](../../README.md#get-it).

<p align="center"><img src="../setup-6.0.jpg" alt="TV'de ve telefonda beş kurulum adımı" width="720"></p>

1. <sub>Dilinizi seçin</sub>
2. <sub>Bağlantı yöntemini seçin</sub>
3. <sub>QR kodunu tarayın</sub>
4. <sub>İzinleri telefonunuzda ayarlayın</sub>
5. <sub>Yeşil ışık: tamamlandı</sub>

### 🪶 Yalnızca 912 KB

Telefonunuzdaki çoğu fotoğraftan küçük: hızla iner ve TV'nin depolama alanını uygulamalarınıza bırakır. Açık kaynak, izleyici yok, reklam yok.

### 🧩 Kendi widget'larınızı yapın

Görmek istediğinizi yazın: otobüs durağınız, bir hisse fiyatı, hava durumu. İstediğiniz yapay zekâ widget'ı sizin için yazar, ana ekrandaki sayılar da hep güncel kalır.

<p align="center"><img src="../widgets-6.0.jpg" alt="Dock'un üstündeki widget'lar: boş RAM, sıradaki tatil, dolar ve hava durumu" width="640"></p>

1. Telefon sayfasında **Diğer › Kendi widget'larınızı yapın** bölümünü açın ve görmek istediğinizi yazın.
2. **Prompt'u kopyala** düğmesine dokunun ve istediğiniz yapay zekâyla bir sohbete yapıştırın. API KEY gerekmez.
3. Yanıtı yapıştırın, önizlemeyi kontrol edin ve TV'ye ekleyin.

<p align="center"><img src="../make-widget-6.0.jpg" alt="Kendi widget'larınızı yapın" width="640"></p>

**Siz oraya ne koyacaksınız?** Herkese açık bir kaynağı varsa TV'niz gösterebilir. Kendi sözlerinizle söyleyin:

- Sıradaki üç roket fırlatması
- Kuzey ışıklarının şu anki gücü, gösterge olarak
- Uzay istasyonunun ne kadar hızlı uçtuğu
- Doların TL karşılığı, bir aylık çizgisiyle
- Bir sonraki resmî tatile kaç gün kaldığı
- En sevdiğim oyunu şu anda kaç kişinin oynadığı
- Dünyadaki son depremler

<p align="center"><img src="../widgets-space-6.0.jpg" alt="Uzayla ilgili widget'lar: roket fırlatmaları, uzay istasyonu ve kuzey ışıkları" width="640"></p>

<p align="center"><img src="../widgets-world-6.0.jpg" alt="Dock'un üstündeki widget'lar: Banff'te sıcaklık, son depremler ve bu ay Bitcoin" width="640"></p>

Widget'lar Dock'un hemen üstünde sıralanır; dört yer vardır (kompakt saat ve küçük Dock ile üç): kare olan bir, geniş olan iki yer kaplar. Biçimi, sırayı ve yüksekliği telefon sayfasında seçersiniz; alçak bir widget'ta içerik kendiliğinden yeniden yerleşir ve küçülür. Kompakt saatle sıra, saatin olduğu taraftan başlar. Menü açılınca kaybolur, Dock kaybolunca onun yerine iner. Widget varken seçili uygulamanın adı gösterilmez. Telefon sayfasında, dock ile birlikte kaybolmalarını veya yalnızca dock kaybolduğunda gösterilmelerini seçebilirsiniz.

**TV'nin kendisi hakkında:** On widget; boş RAM'i, boş alanı ve TV'nin ne kadar süredir açık olduğunu halka, gösterge, bloklar, su veya düz sayılar olarak gösterir. Aynı sayfada **TV durumu** bölümünü açıp birine dokunun. Liste yalnızca açtığınızda GitHub'dan gelir; değerler TV'den hiç çıkmaz. Yapay zekâ bu verilerle başka widget'lar da yapabilir.

<p align="center"><img src="../widgets-tv-6.0.jpg" alt="Boş depolama ve boş RAM: su, çubuk, gösterge ve bloklar hâlinde" width="640"></p>

TV verileri doğrudan herkese açık kaynaktan kendisi alır; yapay zekâ yalnızca widget'ı yaparken gerekir. Giriş gerektiren veriler gösterilemez.

### ✨ Apple TV gibi sade

Büyük cam kutucuklar, sakin bir Dock ve bir saat. Sponsorlu satır yok, reklam yok. Tüm uygulamaları düzenli bir ızgarada görmek için aşağı basın.

<p align="center"><img src="../home-5.2.jpg" alt="Ana ekran: büyük saat, yuvarlak düğmeler ve cam Dock" width="368"> <img src="../all-apps-5.2.jpg" alt="Dock'un altında ızgara halinde tüm uygulamalar" width="368"></p>

### 🎬 Uygulamalarınızın arkasında kendi videonuz

Telefonunuzdan bir fotoğraf veya kısa bir video (4K'ya kadar) gönderin, arka plan olsun. Her video önce TV'nizde denenir, yani yalnızca akıcı oynatılanlar kullanılır.

Kumandayı bırakın, Dock solup gider ve yalnızca saat ile videonuz kalır; herhangi bir tuş onu geri getirir.

<p align="center"><img src="../live-background-5.4.webp" alt="Arka planda video: Dock ve düğmeler solar, saat kalır" width="640"></p>

### 🪟 Gerçek cam

- **Buzlu** cam videonuzu canlı olarak bulanıklaştırır, **Şeffaf** cam arkasını gösterir, **Temel** cam ise en sade olanıdır.
- **Kompakt**, saati solda veya sağda küçük bir cam kapsüle yerleştirir. Üzerine gidince düğmelere açılır, müzik çalarken şarkıyı göstermek için uzar.
- Menüler ve seçim çerçevesi siz gezindikçe hafifçe esner.

Yukarıdan aşağıya temel, buzlu ve şeffaf: parlak kenar ışığı yakalar, yumuşak gölge derinlik verir ve kenarlar arkadakini büker. Hepsini görmek için **Efektler**'i Kalite yapın.

<p align="center"><img src="../glass-5.2.jpg" alt="Temel, buzlu ve şeffaf camda Dock" width="640"></p>

<p align="center"><img src="../glass-menus-5.2.jpg" alt="Buzlu camda bir uygulama menüsü ve ağ durumu" width="640"></p>

### 📱 Telefonunuzdan ayarlayın

TV'deki **QR** düğmesini tarayın. Telefonunuzda şunları yapabilirsiniz:

- arka planı, camı, Dock'u ve simgeleri değiştirme
- uygulamaları sürükleyerek sıralama, Dock'a alma ve Dock'tan çıkarma
- izinleri doğrudan bağlantı veya eşleme koduyla ayarlama
- HDMI girişlerinizi adlandırma ve kullanmadıklarınızı gizleme
- ayarlarınızı yedekleme ve başka bir TV'de geri yükleme

Her şey ev ağınızda kalır.

**ADB Shell** · *Bu telefonun komut çalıştırmasına izin verilsin mi?* TV, bir telefon her bağlandığında bir kez sorar. Yalnızca kendi telefonunuza izin verin.

<p align="center"><img src="../phone-tabs-6.0.jpg" alt="Telefon sayfasının tüm sekmeleri" width="720"></p>

### 📦 Telefonunuzdan uygulama yükleyin ve güncelleyin

- **APK gönder**: telefonunuzda bir .apk, .apks veya .xapk seçin, TV yüklesin. Downloader yok, USB yok.
- **GitHub Abonelikleri**: bir uygulamayı GitHub sayfasına bağlayın, kendini güncelleyemese bile güncel kalsın.

<p align="center"><img src="../phone-more-5.2.jpg" alt="Telefon sayfasında APK gönder ve GitHub Abonelikleri" width="320"></p>

### 🎮 HDMI girişleriniz ana ekranda

TV'nize bağlı bir konsola veya kutuya doğrudan ana ekrandan geçin; **Geri** veya **Ana Ekran** tuşu sizi hemen geri getirir.

Telefon sayfasında **Diğer › HDMI Girişleri**, bunları Wi-Fi, Bluetooth veya Kısayollar düğmesine koyar; her birini yeniden adlandırabilir veya gizleyebilirsiniz.

Diğer uygulamaların göstermesine izin veren HDMI bağlantı noktalı TV'ler içindir; TV kutularında ve stick'lerde bu yoktur.

<p align="center"><img src="../hdmi-5.2.jpg" alt="Ana ekranda HDMI menüsü, ilk girişin adı Nintendo Switch" width="480"> <img src="../phone-inputs-5.2.jpg" alt="Telefon sayfasında HDMI girişlerini adlandırma ve gizleme" width="160"></p>

### 🎨 Kendinize göre ayarlayın

Bir uygulamanın üzerinde Menü tuşuna basarak veya **OK tuşunu basılı tutarak** onu **taşıyın**, **gizleyin**, **yeniden adlandırın** veya ona kendi **simgenizi** verin. Ara sıra kullandığınız uygulamalar 🔗 düğmesinin arkasındaki **Kısayollar**'a gider.

<p align="center"><img src="../app-menu-5.2.jpg" alt="Uygulamanın hemen yanındaki menüsü: bilgi, taşı, gizle, yeniden adlandır ve daha fazlası" width="640"></p>

### 🎏 On ekran koruyucu

Koi Havuzu, Akan Renkler, 3B Borular, Dijital Yağmur, Alacakaranlıkta Kuşlar, Dalgalar, Yıldız Çizgileri, Havai Fişek, Flip Saat, Denizde Gün Batımı. **Ayarlar › Ekran koruyucu** bölümünden veya telefonunuzdan birini seçin ve ne zaman başlayacağını belirleyin. Android 14 ve sonrasında TV'nin kendi ekran koruyucusu olur.

<p align="center"><img src="../screensavers-6.0.jpg" alt="On ekran koruyucu" width="720"></p>

Seçtiğiniz ekran koruyucu bir kez indirilir, sonra internetsiz çalışır. TV'de yalnızca o kalır; telefon sayfasındaki **Bu TV'den kaldır** onu tamamen siler. Başlangıçta seçili gelen koi havuzu, bulunduğunuz yerdeki gerçek gökyüzünü izler: güneş, gün batımı, sis, yağmur ve gece.

**Ya da kendinizinkini yapın:** telefon sayfasında **Genel › Kendi ekran koruyucunuzu yapın** bölümünü açın. Görmek istediğinizi yazın, prompt'u istediğiniz yapay zekâyla bir sohbete yapıştırın, yanıtını geri yapıştırın ve TV'de izleyin. Hata varsa veya akıcı değilse sayfa, yapay zekâya geri göndereceğiniz metni verir. Başka birini seçseniz de sizinki TV'de kalır ve ağa erişemez. **Diğer › Yedekleme**, onu widget'larınızla birlikte aynı dosyada saklar.

<p align="center"><img src="../make-screensaver-6.0.jpg" alt="Kendi ekran koruyucunuzu yapın" width="640"></p>

**Bu üçünün her biri tek bir cümleyle başladı:** karlı bir gölün üzerinde kuzey ışıkları, eski bir kentin üzerinde dilek fenerleri, derin denizde parlayan denizanaları. Bir yapay zekâ bunları uygulamanın prompt'uyla yazdı ve TV'de çalışıyorlar.

<p align="center"><img src="../screensavers-own-6.0.jpg" alt="Bir yapay zekânın yazdığı üç ekran koruyucu: kuzey ışıkları, dilek fenerleri ve denizanaları" width="640"></p>

### 🧹 Ön yüklü uygulamaları devre dışı bırakın

Telefon sayfasında **Genel › ADB Shell › Ön yüklü uygulamaları devre dışı bırak** bölümünü açın, kullanmadığınız uygulamaları işaretleyin ve TV'de **İzin ver** düğmesine basın. Hiçbir şey silinmez: uygulamalar yalnızca devre dışı bırakılır; istediğiniz zaman birini veya tümünü geri yükleyebilirsiniz.

Glass Pro Launcher'ı kaldırmadan önce **Tümünü geri yükle** düğmesine basın. TV'nin sistemi bazı uygulamaların devre dışı bırakılmasına izin vermez. Listeler Gathin23'ün [cleanyourtv](https://github.com/Gathin23/cleanyourtv) projesinden gelir.

### 🌏 Yirmi dil

English, 繁體中文, 简体中文, Bahasa Indonesia, Čeština, Deutsch, Español, Français, Italiano, Nederlands, Polski, Português (Brasil), Tiếng Việt, Türkçe, Русский, Українська, हिन्दी, ไทย, 日本語, 한국어; TV hangi dile ayarlı olursa olsun.

<p align="center"><img src="../language-5.2.jpg" alt="Dil menüsü" width="640"></p>

### Ayrıca

- 🎵 Üst çubukta **Şimdi Çalıyor** (uzun başlık tamamı okunsun diye bir kez kayar), kumandanın geri / ileri sarma tuşları ana ekrandan şarkı değiştirir.
- 📶 **Wi-Fi, Ethernet ve Bluetooth** durumu tek bakışta.
- 🏠 **Ana Ekran tuşu** Fire OS 6'da bile her zaman Glass Pro Launcher'ı Dock'taki ilk uygulamada açar.
- 🆕 Her güncellemeden sonra, atladıklarınız dahil **yenilikleri** gösterir.
- ⬆️ **Kendini GitHub'dan günceller**.
- 🛡️ Bir ayar çökmeye yol açarsa **güvenli görünüme** döner.

## 🔐 İlk açılış: Glass Pro Launcher neler ister

Glass Pro Launcher'ı desteklediğiniz için teşekkürler! Bu kurulumu bitirin, Ana Ekran tuşu buraya dönsün. Bilgisayar gerekmez.

### 1. adım: Geliştirici seçenekleri'ni açın (Developer options)

Çıkmak için kumandada Ana Ekran tuşuna basın, sonra TV'nin ayarlarını açın:

- Fire TV: Ayarlar (Settings) › My Fire TV (bazı TV'lerde Device & Software) › About. Cihaz adının üzerinde 7 kez OK'a basın
- Google TV / Android TV: Ayarlar › Sistem › Hakkında. "Android TV OS derlemesi" (Android TV OS build) üzerinde 7 kez OK'a basın

### 2. adım: Geliştirici seçenekleri'nde bir yol seçin

**Doğrudan bağlantı (Fire TV veya 5555 bağlantı noktası açık Android TV)**

- "ADB hata ayıklaması" (ADB debugging) veya "Ağ hata ayıklaması" seçeneğini açın
- Glass Pro Launcher'ı yeniden açıp "Doğrudan bağlantı"yı seçin
- Bağlantı isteği (VPN): OK'a basın. TV'nin kendi ADB'sine ulaşmak için yalnızca bir kez kullanılır. Hiçbir şey bir sunucudan geçmez ve bitince kendiliğinden kapanır
- "USB hata ayıklamasına izin verilsin mi?" (Allow USB debugging?): "Her zaman izin ver" (Always allow) seçeneğini işaretleyip OK'a basın

**Eşleme kodu (Google TV veya "Eşleme kodu ile cihaz eşle" bulunan TV)**

- "Kablosuz hata ayıklama" (Wireless debugging) seçeneğini açın
- Glass Pro Launcher'ı yeniden açıp "Eşleme kodu"nu seçin
- QR kodunu telefonunuzla tarayın, "Diğer" sekmesini açın, "Eşleme kodu" altındaki "Yardım"a basıp adımları izleyin

Hangisini seçeceğinizden emin değil misiniz? "Kablosuz hata ayıklama"yı açın: "Eşleme kodu ile cihaz eşle" (Pair device with pairing code) varsa Eşleme kodu'nu, yoksa Doğrudan bağlantı'yı seçin.

### Açılacak izinler

- Erişilebilirlik hizmeti: Ana Ekran tuşu Glass Pro Launcher'a döner, boşta kalınca ekran koruyucu görünür
- Bildirim erişimi: Şimdi Çalıyor şarkıyı gösterir ve oynatmayı yönetir
- `WRITE_SECURE_SETTINGS`: Ana Ekran tuşu hizmetini açık tutar
- `ACCESS_FINE_LOCATION`: kablosuz ağ adını okur (konumunuz asla okunmaz)
- `READ_EXTERNAL_STORAGE` / `READ_MEDIA_IMAGES` (Android 13+): Simgeyi Değiştir'de fotoğraf seçer
- `REQUEST_INSTALL_PACKAGES`: güncellemeleri doğrudan uygulamadan yükler
- `ACCESS_RESTRICTED_SETTINGS` (Android 13+): mağaza dışından yüklemede Ana Ekran tuşu hizmetini açık tutar
- `BLUETOOTH_CONNECT` (Android 12+): Bluetooth'un açık olup olmadığını gösterir
- `GET_USAGE_STATS`, `SYSTEM_ALERT_WINDOW`, `DUMP` (yalnızca Fire OS 6): Ana Ekran tuşu hizmetinin yerini tutar ve boşta kalmayı algılar

### ADB Shell yeşil ışığı

Kurulum bitince Ayarlar › ADB Shell yeşil ışık gösterir. Erişilebilirlik veya bildirim erişimi kapatılırsa, büyük bir sistem güncellemesinden (Fire OS / Google TV) ya da yeniden yüklemeden sonra kırmızıya döner. Ayarlar › ADB Shell › İzinleri yeniden ayarla ile veya telefon sayfasında yeniden eşleyerek düzeltin. Sarı ışık, Ana Ekran tuşu hizmetinin çalışmadığını gösterir: aynı yerde “Ana Ekran tuşu hizmetini yeniden başlat” seçeneğini seçin.

## Kurulum

1. **TV'de:** Geliştirici seçeneklerini yukarıdaki 1. adım'daki gibi açın, ardından **ADB hata ayıklama** ve Downloader için **Bilinmeyen uygulamaları yükle** seçeneğini açın.
2. **APK'yı yükleyin.** Appstore'dan **Downloader**'ı alın ve **7175518** kodunu veya şu adresi girin:

   ```
   https://github.com/kennethlo321/glass-pro-launcher/releases/latest/download/GlassProLauncher.apk
   ```

3. **Glass Pro Launcher'ı açın** ve yukarıdaki gibi **Doğrudan bağlantı** veya **Eşleme kodu**'nu seçin. Bitti: Ana Ekran tuşuna basın.

Sonraki sürümler TV'de **Ayarlar › Güncellemeler** üzerinden yüklenir. Güncellemeler sırayla yüklenir ve ana ekran, süren bir yükleme varsa bunu bildirir. Kendiniz derlemek veya izinleri bilgisayardan vermek için [İngilizce sürüme](../../README.md#get-it) bakın.

## ☕ Glass Pro Launcher'a destek olun

Glass Pro Launcher ücretsizdir, reklamsızdır, izleme yapmaz ve onu boş zamanlarımda geliştiriyorum. Beğendiyseniz bir kahve, onu geliştirmeye devam etmeme yardımcı olur. Teşekkürler!

<a href="https://buymeacoffee.com/kennethlo1w"><img src="https://cdn.buymeacoffee.com/buttons/v2/default-yellow.png" alt="Buy Me a Coffee" height="50"></a>

## Aynı Geliştiriciden Diğer Projeler

<table>
<tr>
<td width="112"><a href="https://github.com/kennethlo321/bv-pro"><img src="https://raw.githubusercontent.com/kennethlo321/suboverlay/main/docs/icons/bv-pro.png" alt="BV Pro" width="88"></a></td>
<td><a href="https://github.com/kennethlo321/bv-pro"><b>BV Pro</b></a><br>Aynı cam tasarıma sahip Android TV Bilibili istemcisi.</td>
</tr>
<tr>
<td width="112"><a href="https://github.com/kennethlo321/suboverlay"><img src="https://raw.githubusercontent.com/kennethlo321/suboverlay/main/docs/icons/suboverlay.png" alt="SubOverlay" width="88"></a></td>
<td><a href="https://github.com/kennethlo321/suboverlay"><b>SubOverlay</b></a><br>Fire TV dahil Android telefon, tablet ve TV'ler için sıfır gecikmeli çift dilli kayan altyazı yardımcısı.</td>
</tr>
</table>

## Teşekkürler

Glass Pro Launcher şu açık kaynak projelerin üzerine kuruludur (ayrıntılar [İngilizce sürümde](../../README.md#credits-and-licences)):
[Glass TV](https://github.com/R4maa/glass-tv-launcher) (R4maa),
[Fire TV Glass](https://github.com/ivantrj/firetv-glass-launcher) (ivantrj),
[nagomi](https://github.com/msk1039/nagomi) (koi havuzu, yalnızca ticari olmayan kullanım için),
[WebGL-Fluid-Simulation](https://github.com/PavelDoGreat/WebGL-Fluid-Simulation),
[pipes](https://github.com/1j01/pipes),
[matrix](https://github.com/Rezmason/matrix),
[vanta](https://github.com/tengbao/vanta),
[particles.js](https://github.com/VincentGarreau/particles.js),
[fireworks-js](https://github.com/crashmax-dev/fireworks-js),
[FlipClock](https://github.com/objectivehtml/FlipClock),
[three.js](https://github.com/mrdoob/three.js) (diğer dokuz ekran koruyucu),
[Stickman](https://github.com/MohamedNofal/stickman) (bilgisayarsız adb).

Kenneth tarafından, Anthropic'in **[Claude Code](https://claude.com/claude-code)** aracıyla birlikte geliştirildi.

<div align="center">
<br>
<sub>Apple, Amazon veya Google ile bağlantılı değildir. Apple TV, Fire TV, Google TV ve Android TV ilgili sahiplerinin ticari markalarıdır.</sub>
</div>
