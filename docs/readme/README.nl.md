https://github.com/user-attachments/assets/ac499329-61bc-4525-8dd3-3938fce4cd9b

<div align="center">

<img src="../banner.png" alt="Pictogram van Glass Pro Launcher" width="360">

# Glass Pro Launcher

### Het Apple TV-gevoel op je Android TV / Fire TV.

Een rustig, minimalistisch startscherm in de stijl van Apple TV, voor Fire TV en Android TV.
Geen reclame, geen rommel, geen computer nodig.

[English](../../README.md) · [繁體中文](README.zh-TW.md) · [简体中文](README.zh-CN.md) · [Bahasa Indonesia](README.id.md) · [Čeština](README.cs.md) · [Deutsch](README.de.md) · [Español](README.es.md) · [Français](README.fr.md) · [Italiano](README.it.md) · **Nederlands** · [Polski](README.pl.md) · [Português (Brasil)](README.pt-BR.md) · [Tiếng Việt](README.vi.md) · [Türkçe](README.tr.md) · [Русский](README.ru.md) · [Українська](README.uk.md) · [हिन्दी](README.hi.md) · [ไทย](README.th.md) · [日本語](README.ja.md) · [한국어](README.ko.md)

</div>

## Hoogtepunten

### 💻 Volledig instellen zonder computer

Werkt van **Android 7 tot de nieuwste Android TV, Google TV en Fire TV**. Stel rechten in en voer ADB-opdrachten uit vanaf de tv of je telefoon:

- **Directe verbinding:** gebruikt poort 5555. Een lokale VPN gaat maar even open, alleen om de tv zelf te bereiken, en sluit vanzelf.
- **Koppelingscode:** 6 cijfers van Draadloze foutopsporing (Android 11+), via versleutelde TLS en zonder VPN.
- **Niets blijft verbonden:** Glass Pro Launcher gebruikt ADB alleen voor het instellen of voor een opdracht die je uitvoert, en verbreekt daarna de verbinding. Na het instellen kun je foutopsporing uitzetten en blijft de Home-knop werken.
- **Groen lampje:** zodra **Instellingen › ADB Shell** groen wordt 🟢, is alles klaar.
- **Home-knop:** op Android 13 en later kan een update die uitschakelen. Een tv die met een koppelingscode is ingesteld herstelt dat zelf, of biedt **Nu oplossen** aan.

Lukt het instellen niet, dan kun je de [rechten vanaf een computer geven](../../README.md#get-it).

<p align="center"><img src="../setup-6.0.jpg" alt="De vijf installatiestappen op de tv en de telefoon" width="720"></p>

1. <sub>Kies je taal</sub>
2. <sub>Kies hoe je verbinding maakt</sub>
3. <sub>Scan de QR-code</sub>
4. <sub>Stel de machtigingen in op je telefoon</sub>
5. <sub>Groen lampje: klaar</sub>

### 🪶 Slechts 920 KB

Kleiner dan de meeste foto's op je telefoon: snel gedownload, en de opslag van de tv blijft vrij voor je apps. Open source, geen trackers, geen reclame.

### 🧩 Maak je eigen widgets

Zeg wat je wilt zien: je bushalte, een aandelenkoers, het weer. Een AI naar keuze schrijft de widget voor je, en de cijfers op het startscherm blijven actueel.

<p align="center"><img src="../widgets-6.0.jpg" alt="Widgets boven het dock: vrij RAM, de volgende feestdag, de dollar en het weer" width="640"></p>

1. Open op de telefoonpagina **Meer › Maak je eigen widgets** en schrijf wat je wilt zien.
2. Tik op **Prompt kopiëren** en plak die in een chat met een AI naar keuze. Je hebt geen API KEY nodig.
3. Plak het antwoord, bekijk het voorbeeld en zet de widget op de tv.

<p align="center"><img src="../make-widget-6.0.jpg" alt="Maak je eigen widgets" width="640"></p>

**Wat zet jij erop?** Als er een openbare bron voor is, kan je tv het laten zien. Zeg het in je eigen woorden:

- De volgende drie raketlanceringen
- Hoe sterk het noorderlicht nu is, als meter
- Hoe snel het ruimtestation vliegt
- De Amerikaanse dollar in euro's, met een lijn voor de maand
- Hoeveel dagen tot de volgende feestdag
- Hoeveel mensen mijn favoriete spel spelen
- De nieuwste aardbevingen ter wereld

<p align="center"><img src="../widgets-space-6.0.jpg" alt="Widgets over de ruimte: raketlanceringen, het ruimtestation en het noorderlicht" width="640"></p>

<p align="center"><img src="../widgets-world-6.0.jpg" alt="Widgets boven het dock: de temperatuur in Banff, de nieuwste aardbevingen en bitcoin deze maand" width="640"></p>

De widgets staan op een rij vlak boven het Dock, met vier plaatsen (drie met de compacte klok en een klein Dock): een vierkante neemt er één in, een brede twee. Vorm, volgorde en hoogte kies je op de telefoonpagina; in een lage widget schikt de inhoud zich opnieuw en wordt die kleiner. Met de compacte klok begint de rij aan de kant van de klok. Bij een menu verdwijnt de rij, en als het Dock vervaagt, zakt ze naar die plek. Met widgets wordt de naam van de gekozen app niet getoond. Op de telefoonpagina kun je ze samen met het dock laten vervagen, of alleen tonen als het dock is vervaagd.

**Over de tv zelf:** tien widgets tonen het vrije RAM, de vrije opslag en hoelang de tv al aanstaat, als ring, meter, blokken, water of gewone cijfers. Open **Status van de tv** op dezelfde pagina en tik er een aan. De lijst komt pas van GitHub als je hem opent; de waarden verlaten de tv nooit. Een AI kan er andere mee maken.

<p align="center"><img src="../widgets-tv-6.0.jpg" alt="Vrije opslag en vrij RAM als water, balk, meter en blokjes" width="640"></p>

De tv haalt de gegevens zelf op, rechtstreeks bij de openbare bron; de AI is alleen nodig om de widget te maken. Gegevens waarvoor je moet inloggen, kunnen niet worden getoond.

### ✨ Opgeruimd, net als Apple TV

Grote glazen tegels, een rustig Dock en een klok. Geen gesponsorde rijen, geen reclame. Druk omlaag voor al je apps in een net raster.

<p align="center"><img src="../home-5.2.jpg" alt="Het startscherm: een grote klok, ronde knoppen en een glazen Dock" width="368"> <img src="../all-apps-5.2.jpg" alt="Alle apps in een raster onder het Dock" width="368"></p>

### 🎬 Je eigen video achter je apps

Stuur een foto of korte video (tot 4K) vanaf je telefoon en het wordt de achtergrond. Elke video wordt eerst op je tv getest, dus alleen video's die soepel lopen worden gebruikt.

Leg de afstandsbediening weg en het Dock vervaagt, tot alleen de klok en je video overblijven; elke knop brengt het terug.

<p align="center"><img src="../live-background-5.4.webp" alt="Een video als achtergrond: het Dock en de knoppen vervagen, de klok blijft" width="640"></p>

### 🪟 Echt glas

- **Mat** vervaagt je video live, **Helder** laat hem doorschijnen en **Basis** houdt het eenvoudig.
- **Compact** zet de tijd in een kleine glazen capsule, links of rechts. Die klapt open in knoppen als je ernaartoe gaat, en wordt langer om het nummer te tonen als er muziek speelt.
- Menu's en het selectiekader veren mee als je beweegt.

Basis, mat en helder, van boven naar beneden: een lichte rand vangt het licht, een zachte schaduw geeft diepte en de randen buigen wat erachter zit. Zet **Effecten** op Kwaliteit om alles te zien.

<p align="center"><img src="../glass-5.2.jpg" alt="Het Dock in basis, mat en helder glas" width="640"></p>

<p align="center"><img src="../glass-menus-5.2.jpg" alt="Een app-menu en de netwerkstatus in mat glas" width="640"></p>

### 📱 Instellen vanaf je telefoon

Scan de **QR**-knop op de tv. Op je telefoon kun je:

- de achtergrond, het glas, het Dock en de pictogrammen wijzigen
- je apps slepen in de volgorde die je wilt, ook in en uit het Dock
- rechten instellen, met een directe verbinding of een koppelingscode
- je HDMI-ingangen een naam geven en verbergen wat je niet gebruikt
- een back-up van je instellingen maken en die op een andere tv terugzetten

Alles blijft in je thuisnetwerk.

**ADB Shell** · *Mag deze telefoon opdrachten uitvoeren?* De tv vraagt dit één keer elke keer dat een telefoon verbinding maakt. Sta alleen je eigen telefoon toe.

<p align="center"><img src="../phone-tabs-6.0.jpg" alt="Alle tabbladen van de telefoonpagina" width="720"></p>

### 📦 Apps installeren en updaten vanaf je telefoon

- **APK sturen**: kies een .apk, .apks of .xapk op je telefoon en de tv installeert het. Geen Downloader, geen USB.
- **GitHub-abonnementen**: koppel een app aan zijn GitHub-pagina en hij blijft bijgewerkt, ook als hij zichzelf niet kan updaten.

<p align="center"><img src="../phone-more-5.2.jpg" alt="APK sturen en GitHub-abonnementen op de telefoonpagina" width="320"></p>

### 🎮 Je HDMI-ingangen op het startscherm

Schakel direct vanaf het startscherm naar een console of kastje aan je tv; met **Terug** of **Home** ben je zo weer terug.

Op de telefoonpagina zet **Meer › HDMI-ingangen** ze achter de knop Wifi, Bluetooth of Snelkoppelingen, en kun je elke ingang een naam geven of verbergen.

Voor tv's met HDMI-poorten die andere apps mogen tonen; kastjes en sticks hebben er geen.

<p align="center"><img src="../hdmi-5.2.jpg" alt="Het HDMI-menu op het startscherm, de eerste ingang heet Nintendo Switch" width="480"> <img src="../phone-inputs-5.2.jpg" alt="HDMI-ingangen een naam geven en verbergen op de telefoonpagina" width="160"></p>

### 🎨 Maak hem van jezelf

Druk op Menu of **houd OK ingedrukt** bij een app om die te **verplaatsen**, te **verbergen**, te **hernoemen** of een eigen **pictogram** te geven. Apps die je maar af en toe nodig hebt, zet je in **Snelkoppelingen**, achter de 🔗-knop.

<p align="center"><img src="../app-menu-5.2.jpg" alt="Het menu van een app, er vlak naast: info, verplaatsen, verbergen, naam wijzigen en meer" width="640"></p>

### 🎏 Tien screensavers

Koivijver, Vloeiende kleuren, 3D-buizen, Digitale regen, Vogels in de schemering, Golven, Sterrenlijnen, Vuurwerk, Klapklok, Zonsondergang op zee. Kies er een in **Instellingen › Screensaver** of op je telefoon, en bepaal wanneer die start. Vanaf Android 14 wordt het de screensaver van de tv zelf.

<p align="center"><img src="../screensavers-6.0.jpg" alt="De tien screensavers" width="720"></p>

De gekozen screensaver wordt één keer gedownload en werkt daarna offline. Alleen die blijft op de tv staan, en **Van deze tv verwijderen** op de telefoonpagina wist alles. De koivijver, die standaard is ingesteld, volgt de echte lucht bij jou: zon, zonsondergang, mist, regen en nacht.

**Of maak je eigen:** op de telefoonpagina onder **Algemeen › Maak je eigen screensaver**. Schrijf wat je wilt zien, plak de prompt in een chat met een AI naar keuze, plak het antwoord terug en bekijk het op de tv. Zit er een fout in of loopt het niet soepel, dan geeft de pagina je de tekst om naar de AI terug te sturen. Je eigen screensaver blijft op de tv als je een andere kiest, en heeft geen toegang tot het netwerk. **Meer › Back-up** bewaart hem samen met je widgets in hetzelfde bestand.

<p align="center"><img src="../make-screensaver-6.0.jpg" alt="Maak je eigen screensaver" width="640"></p>

**Deze drie begonnen elk met één zin:** noorderlicht boven een besneeuwd meer, wensballonnen boven een oude stad, lichtgevende kwallen in de diepzee. Een AI schreef ze met de prompt van de app, en ze draaien op de tv.

<p align="center"><img src="../screensavers-own-6.0.jpg" alt="Drie screensavers geschreven door een AI: noorderlicht, wensballonnen en kwallen" width="640"></p>

### 🧹 Vooraf geïnstalleerde apps uitschakelen

Open op de telefoonpagina **Algemeen › ADB Shell › Vooraf geïnstalleerde apps uitschakelen**, vink de apps aan die je niet gebruikt en druk op **Toestaan** op de tv. Er wordt niets verwijderd: apps worden alleen uitgeschakeld en je kunt ze altijd één voor één of allemaal herstellen.

Druk op **Alles herstellen** voordat je Glass Pro Launcher verwijdert. Sommige apps mogen van het systeem van de tv niet worden uitgeschakeld. De lijsten komen uit [cleanyourtv](https://github.com/Gathin23/cleanyourtv) van Gathin23.

### 🌏 Twintig talen

English, 繁體中文, 简体中文, Bahasa Indonesia, Čeština, Deutsch, Español, Français, Italiano, Nederlands, Polski, Português (Brasil), Tiếng Việt, Türkçe, Русский, Українська, हिन्दी, ไทย, 日本語, 한국어, hoe de tv ook is ingesteld.

<p align="center"><img src="../language-5.2.jpg" alt="Het menu Taal" width="640"></p>

### En verder

- 🎵 **Speelt nu** in de bovenste balk (een lange titel schuift één keer langs zodat je hem helemaal kunt lezen), en met de terug- / vooruitspoelknoppen van de afstandsbediening wissel je van nummer op het startscherm.
- 📶 **Wifi, ethernet en Bluetooth** in één oogopslag.
- 🏠 **Home** opent altijd Glass Pro Launcher op de eerste app in het Dock, ook op Fire OS 6.
- 🆕 Toont na elke update **wat er nieuw is**, ook wat je hebt overgeslagen.
- ⬆️ **Werkt zichzelf bij** via GitHub.
- 🛡️ Valt terug op **een veilige weergave** als een instelling hem laat crashen.

## 🔐 Eerste keer openen: waar Glass Pro Launcher om vraagt

Bedankt voor je steun aan Glass Pro Launcher! Rond dit af en de Home-knop brengt je hier terug. Geen computer nodig.

### Stap 1: Zet Ontwikkelaarsopties aan (Developer options)

Druk op Home op de afstandsbediening om te vertrekken en open de instellingen van de tv:

- Fire TV: Instellingen (Settings) › My Fire TV (Device & Software op sommige tv's) › About. Druk 7 keer op OK op de apparaatnaam
- Google TV / Android TV: Instellingen › Systeem › Over. Druk 7 keer op OK op "OS-build van Android TV" (Android TV OS build)

### Stap 2: Kies één manier in Ontwikkelaarsopties

**Directe verbinding (Fire TV, of een Android TV met poort 5555 open)**

- Zet "ADB-foutopsporing" (ADB debugging) of "Netwerkfoutopsporing" aan
- Open Glass Pro Launcher opnieuw en kies "Directe verbinding"
- Verbindingsverzoek (VPN): druk op OK. Dit wordt maar één keer gebruikt om de eigen ADB van de tv te bereiken. Er gaat niets via een server en het sluit vanzelf als het klaar is
- "USB-foutopsporing toestaan?" (Allow USB debugging?): vink "Altijd toestaan" (Always allow) aan en druk op OK

**Koppelingscode (Google TV, of een tv met "Apparaat koppelen met koppelingscode")**

- Zet "Draadloze foutopsporing" (Wireless debugging) aan
- Open Glass Pro Launcher opnieuw en kies "Koppelingscode"
- Scan de QR-code met je telefoon, open het tabblad "Meer", druk op "Hulp" bij "Koppelingscode" en volg de stappen

Weet je niet welke? Open "Draadloze foutopsporing": zie je "Apparaat koppelen met koppelingscode" (Pair device with pairing code), kies dan Koppelingscode. Kies anders Directe verbinding.

### Rechten die worden aangezet

- Toegankelijkheidsservice: Home gaat terug naar Glass Pro Launcher en bij inactiviteit verschijnt de screensaver
- Toegang tot meldingen: Speelt nu toont het nummer en bedient het afspelen
- `WRITE_SECURE_SETTINGS`: houdt de service voor de Home-knop aan
- `ACCESS_FINE_LOCATION`: leest de naam van de wifi (je locatie wordt nooit gelezen)
- `READ_EXTERNAL_STORAGE` / `READ_MEDIA_IMAGES` (Android 13+): kiest foto's in Pictogram wijzigen
- `REQUEST_INSTALL_PACKAGES`: installeert updates direct vanuit de app
- `ACCESS_RESTRICTED_SETTINGS` (Android 13+): houdt de service voor de Home-knop aan bij installatie buiten de winkel om
- `BLUETOOTH_CONNECT` (Android 12+): toont of bluetooth aan staat
- `GET_USAGE_STATS`, `SYSTEM_ALERT_WINDOW`, `DUMP` (alleen Fire OS 6): vervangt de service voor de Home-knop en merkt inactiviteit op

### Groen lampje van ADB Shell

Na het instellen toont Instellingen › ADB Shell een groen lampje. Het wordt rood als toegankelijkheid of toegang tot meldingen wordt uitgezet, na een grote systeemupdate (Fire OS / Google TV) of na opnieuw installeren. Herstel het via Instellingen › ADB Shell › Rechten opnieuw instellen, of koppel opnieuw via de telefoonpagina. Geel betekent dat de service voor de Home-knop niet draait: kies daar ‘Service voor de Home-knop opnieuw starten’.

## Installeren

1. **Op de tv:** zet Ontwikkelaarsopties aan zoals in Stap 1 hierboven, en daarna **ADB-foutopsporing** en **Onbekende apps installeren** voor Downloader.
2. **Installeer de APK.** Haal **Downloader** uit de Appstore en voer de code **7175518** in, of dit adres:

   ```
   https://github.com/kennethlo321/glass-pro-launcher/releases/latest/download/GlassProLauncher.apk
   ```

3. **Open Glass Pro Launcher** en kies **Directe verbinding** of **Koppelingscode**, zoals hierboven. Klaar: druk op Home.

Latere versies installeer je via **Instellingen › Updates** op de tv. Updates worden één voor één geïnstalleerd, en het startscherm laat zien als er nog een bezig is. Zelf bouwen of rechten vanaf een computer geven staat in de [Engelse versie](../../README.md#get-it).

## ☕ Steun Glass Pro Launcher

Glass Pro Launcher is gratis, zonder reclame of tracking, en ik maak het in mijn vrije tijd. Vind je het fijn, dan helpt een kop koffie me om het te blijven verbeteren. Bedankt!

<a href="https://buymeacoffee.com/kennethlo1w"><img src="https://cdn.buymeacoffee.com/buttons/v2/default-yellow.png" alt="Buy Me a Coffee" height="50"></a>

## Meer van dezelfde maker

<table>
<tr>
<td width="112"><a href="https://github.com/kennethlo321/bv-pro"><img src="https://raw.githubusercontent.com/kennethlo321/suboverlay/main/docs/icons/bv-pro.png" alt="BV Pro" width="88"></a></td>
<td><a href="https://github.com/kennethlo321/bv-pro"><b>BV Pro</b></a> is een bilibili-client voor Android TV van dezelfde maker, in dezelfde glasstijl, met stabielere weergave en een dagelijkse controle op updates.</td>
</tr>
<tr>
<td width="112"><a href="https://github.com/kennethlo321/suboverlay"><img src="https://raw.githubusercontent.com/kennethlo321/suboverlay/main/docs/icons/suboverlay.png" alt="SubOverlay" width="88"></a></td>
<td><a href="https://github.com/kennethlo321/suboverlay"><b>SubOverlay</b></a><br>Dubbele zwevende ondertitels zonder vertraging voor Android-telefoons, -tablets en -tv's, inclusief Fire TV.</td>
</tr>
</table>

## Met dank aan

Glass Pro Launcher bouwt voort op deze opensourceprojecten (details in de [Engelse versie](../../README.md#credits-and-licences)):
[Glass TV](https://github.com/R4maa/glass-tv-launcher) (R4maa),
[Fire TV Glass](https://github.com/ivantrj/firetv-glass-launcher) (ivantrj),
[nagomi](https://github.com/msk1039/nagomi) (de vijver, alleen voor niet-commercieel gebruik),
[WebGL-Fluid-Simulation](https://github.com/PavelDoGreat/WebGL-Fluid-Simulation),
[pipes](https://github.com/1j01/pipes),
[matrix](https://github.com/Rezmason/matrix),
[vanta](https://github.com/tengbao/vanta),
[particles.js](https://github.com/VincentGarreau/particles.js),
[fireworks-js](https://github.com/crashmax-dev/fireworks-js),
[FlipClock](https://github.com/objectivehtml/FlipClock),
[three.js](https://github.com/mrdoob/three.js) (de andere negen screensavers),
[Stickman](https://github.com/MohamedNofal/stickman) (adb zonder computer).

Gemaakt door Kenneth samen met **[Claude Code](https://claude.com/claude-code)** van Anthropic.

<div align="center">
<br>
<sub>Niet verbonden aan Apple, Amazon of Google. Apple TV, Fire TV, Google TV en Android TV zijn handelsmerken van hun respectieve eigenaars.</sub>
</div>
