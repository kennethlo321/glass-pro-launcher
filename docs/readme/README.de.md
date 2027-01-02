https://github.com/user-attachments/assets/ac499329-61bc-4525-8dd3-3938fce4cd9b

<div align="center">

<img src="../banner.png" alt="Symbol von Glass Pro Launcher" width="360">

# Glass Pro Launcher

### Das Apple-TV-Gefühl auf deinem Android TV / Fire TV.

Ein ruhiger, minimalistischer Startbildschirm im Stil von Apple TV, für Fire TV und Android TV.
Keine Werbung, kein Durcheinander, kein Computer nötig.

[English](../../README.md) · [繁體中文](README.zh-TW.md) · [简体中文](README.zh-CN.md) · [Bahasa Indonesia](README.id.md) · [Čeština](README.cs.md) · **Deutsch** · [Español](README.es.md) · [Français](README.fr.md) · [Italiano](README.it.md) · [Nederlands](README.nl.md) · [Polski](README.pl.md) · [Português (Brasil)](README.pt-BR.md) · [Tiếng Việt](README.vi.md) · [Türkçe](README.tr.md) · [Русский](README.ru.md) · [Українська](README.uk.md) · [हिन्दी](README.hi.md) · [ไทย](README.th.md) · [日本語](README.ja.md) · [한국어](README.ko.md)

</div>

## Highlights

### 💻 Komplette Einrichtung ohne Computer

Läuft von **Android 7 bis zum neuesten Android TV, Google TV und Fire TV**. Berechtigungen einrichten und ADB-Befehle ausführen, direkt am Fernseher oder vom Handy:

- **Direktverbindung:** nutzt Port 5555. Ein lokales VPN öffnet sich nur kurz, allein um den Fernseher selbst zu erreichen, und schließt sich von selbst.
- **Kopplungscode-Verbindung:** 6 Ziffern aus „Debugging über WLAN“ (Android 11+), über verschlüsseltes TLS ganz ohne VPN.
- **Nichts bleibt verbunden:** Glass Pro Launcher nutzt ADB nur für die Einrichtung oder einen Befehl, den du ausführst, und trennt danach die Verbindung. Nach der Einrichtung kannst du das Debugging ausschalten, die Home-Taste funktioniert weiter.
- **Grünes Licht:** Leuchtet **Einstellungen › ADB Shell** grün 🟢, ist alles fertig.
- **Home-Taste:** Ab Android 13 kann ein Update sie abschalten. Ein per Kopplungscode eingerichteter Fernseher repariert das selbst oder bietet **Jetzt beheben** an.

Klappt die Einrichtung nicht, kannst du die [Berechtigungen am Computer erteilen](../../README.md#get-it).

<p align="center"><img src="../setup-6.0.jpg" alt="Die fünf Einrichtungsschritte auf Fernseher und Handy" width="720"></p>

1. <sub>Sprache wählen</sub>
2. <sub>Verbindungsart wählen</sub>
3. <sub>QR-Code scannen</sub>
4. <sub>Berechtigungen auf dem Handy einrichten</sub>
5. <sub>Grünes Licht: fertig</sub>

### 🪶 Nur 912 KB

Kleiner als die meisten Fotos auf deinem Handy: schnell geladen, und der Speicher des Fernsehers bleibt für deine Apps frei. Open Source, keine Tracker, keine Werbung.

### 🧩 Eigene Widgets

Sag, was du sehen willst: deine Bushaltestelle, einen Aktienkurs, das Wetter. Eine beliebige KI schreibt das Widget für dich, und die Zahlen auf dem Startbildschirm bleiben aktuell.

<p align="center"><img src="../widgets-6.0.jpg" alt="Widgets über dem Dock: freier RAM, der nächste Feiertag, der US-Dollar und das Wetter" width="640"></p>

1. Öffne auf der Handy-Seite **Mehr › Eigene Widgets** und schreib, was du sehen willst.
2. Tippe auf **Prompt kopieren** und füge ihn in einen Chat mit einer beliebigen KI ein. Ein API KEY ist nicht nötig.
3. Füge die Antwort ein, prüfe die Vorschau und füge das Widget zum Fernseher hinzu.

<p align="center"><img src="../make-widget-6.0.jpg" alt="Eigene Widgets" width="640"></p>

**Was kommt bei dir hin?** Gibt es dafür eine öffentliche Quelle, kann dein Fernseher es zeigen. Sag es in deinen eigenen Worten:

- Die nächsten drei Raketenstarts
- Wie stark die Polarlichter gerade sind, als Anzeige mit Skala
- Wie schnell die Raumstation fliegt
- Der US-Dollar in Euro, mit einer Linie für den Monat
- Tage bis zum nächsten Feiertag
- Wie viele Leute gerade mein Lieblingsspiel spielen
- Die neuesten Erdbeben weltweit

<p align="center"><img src="../widgets-space-6.0.jpg" alt="Widgets über den Weltraum: Raketenstarts, Raumstation und Polarlichter" width="640"></p>

<p align="center"><img src="../widgets-world-6.0.jpg" alt="Widgets über dem Dock: die Temperatur in Banff, die neuesten Erdbeben und Bitcoin im letzten Monat" width="640"></p>

Die Widgets stehen in einer Reihe direkt über dem Dock. Sie hat vier Plätze (drei mit der kompakten Uhr und kleinem Dock): Ein quadratisches Widget braucht einen, ein breites zwei. Form, Reihenfolge und Höhe wählst du auf der Handy-Seite; bei geringer Höhe ordnet sich der Inhalt neu und wird kleiner. Mit der kompakten Uhr beginnt die Reihe auf der Seite der Uhr. Bei Menüs blendet sie sich aus, und wenn das Dock verschwindet, rückt sie an seine Stelle. Mit Widgets wird der Name der ausgewählten App nicht angezeigt. Auf der Handy-Seite kannst du sie zusammen mit dem Dock ausblenden oder nur anzeigen, wenn das Dock ausgeblendet ist.

**Über den Fernseher selbst:** Zehn Widgets zeigen freien RAM, freien Speicher und wie lange er schon läuft, als Ring, Anzeige, Blöcke, Wasser oder einfache Zahlen. Öffne **TV-Status** auf derselben Seite und tippe eines an. Die Liste kommt erst beim Öffnen von GitHub; die Werte verlassen den Fernseher nie. Eine KI kann daraus weitere bauen.

<p align="center"><img src="../widgets-tv-6.0.jpg" alt="Freier Speicher und freier RAM als Wasser, Balken, Skala und Blöcke" width="640"></p>

Der Fernseher holt die Daten selbst, direkt aus der öffentlichen Quelle; die KI wird nur zum Erstellen gebraucht. Daten, für die man sich anmelden muss, können nicht angezeigt werden.

### ✨ Aufgeräumt wie Apple TV

Große Glaskacheln, ein ruhiges Dock und eine Uhr. Keine gesponserten Reihen, keine Werbung. Drücke nach unten, um alle Apps in einem ordentlichen Raster zu sehen.

<p align="center"><img src="../home-5.2.jpg" alt="Der Startbildschirm: große Uhr, runde Tasten und ein Dock aus Glas" width="368"> <img src="../all-apps-5.2.jpg" alt="Alle Apps als Raster unter dem Dock" width="368"></p>

### 🎬 Dein eigenes Video hinter deinen Apps

Schick ein Foto oder kurzes Video (bis 4K) vom Handy, und es wird zum Hintergrund. Jedes Video wird zuerst auf deinem Fernseher getestet, verwendet werden nur solche, die flüssig laufen.

Leg die Fernbedienung weg, und das Dock blendet sich aus: Es bleiben nur die Uhr und dein Video. Jede Taste holt es zurück.

<p align="center"><img src="../live-background-5.4.webp" alt="Ein Video als Hintergrund: Dock und Tasten blenden aus, die Uhr bleibt" width="640"></p>

### 🪟 Echtes Glas

- **Milchglas** zeichnet dein Video live weich, **Klar** lässt es durchscheinen, und **Einfach** bleibt ganz schlicht.
- **Kompakt** setzt die Zeit in eine kleine Glaskapsel, links oder rechts. Sie öffnet sich beim Ansteuern in Tasten und streckt sich bei Musik, um den Titel zu zeigen.
- Menüs und Auswahlrahmen federn bei jeder Bewegung.

Einfach, Milchglas und Klar, von oben nach unten: Ein heller Rand fängt das Licht, ein weicher Schatten gibt Tiefe, und die Kanten brechen, was dahinter liegt. Stell **Effekte** auf Qualität, um alles zu sehen.

<p align="center"><img src="../glass-5.2.jpg" alt="Das Dock in einfachem Glas, Milchglas und klarem Glas" width="640"></p>

<p align="center"><img src="../glass-menus-5.2.jpg" alt="Ein App-Menü und der Netzwerkstatus in Milchglas" width="640"></p>

### 📱 Vom Handy aus einrichten

Scanne den **QR**-Code am Fernseher. Auf dem Handy kannst du:

- Hintergrund, Glas, Dock und Symbole ändern
- Apps per Ziehen sortieren, ins Dock und wieder heraus
- Berechtigungen einrichten, per Direktverbindung oder Kopplungscode
- HDMI-Eingänge benennen und ungenutzte ausblenden
- deine Einstellungen sichern und auf einem anderen Fernseher wiederherstellen

Alles bleibt in deinem Heimnetz.

**ADB Shell** · *Darf dieses Handy Befehle ausführen?* Der Fernseher fragt bei jeder Verbindung eines Handys einmal nach. Lass nur dein eigenes Handy zu.

<p align="center"><img src="../phone-tabs-6.0.jpg" alt="Alle Tabs der Handy-Seite" width="720"></p>

### 📦 Apps vom Handy installieren und aktualisieren

- **APK senden**: Wähle auf dem Handy eine .apk, .apks oder .xapk, und der Fernseher installiert sie. Kein Downloader, kein USB.
- **GitHub-Abos**: Verknüpfe eine App mit ihrer GitHub-Seite, und sie bleibt aktuell, auch wenn sie sich nicht selbst aktualisieren kann.

<p align="center"><img src="../phone-more-5.2.jpg" alt="APK senden und GitHub-Abos auf der Handy-Seite" width="320"></p>

### 🎮 Deine HDMI-Eingänge auf dem Startbildschirm

Wechsle direkt vom Startbildschirm zu einer Konsole oder Box am Fernseher; **Zurück** oder **Home** bringt dich sofort zurück.

Auf der Handy-Seite legt **Mehr › HDMI-Eingänge** sie auf die WLAN-, Bluetooth- oder Verknüpfungen-Taste, und du kannst jeden Eingang umbenennen oder ausblenden.

Für Fernseher mit HDMI-Anschlüssen, die andere Apps anzeigen dürfen; Boxen und Sticks haben keine.

<p align="center"><img src="../hdmi-5.2.jpg" alt="Das HDMI-Menü auf dem Startbildschirm, der erste Eingang heißt Nintendo Switch" width="480"> <img src="../phone-inputs-5.2.jpg" alt="HDMI-Eingänge auf der Handy-Seite benennen und ausblenden" width="160"></p>

### 🎨 Ganz nach deinem Geschmack

Drücke bei einer App auf Menü oder **halte OK gedrückt**, um sie zu **verschieben**, **auszublenden**, **umzubenennen** oder ihr ein eigenes **Symbol** zu geben. Apps, die du nur ab und zu brauchst, kommen in die **Verknüpfungen** hinter der 🔗-Taste.

<p align="center"><img src="../app-menu-5.2.jpg" alt="Das Menü einer App direkt daneben: Info, Verschieben, Ausblenden, Umbenennen und mehr" width="640"></p>

### 🎏 Zehn Bildschirmschoner

Koi-Teich, Fließende Farben, 3D-Rohre, Digitaler Regen, Vögel in der Dämmerung, Wellen, Sternenlinien, Feuerwerk, Klappzahlenuhr, Sonnenuntergang am Meer. Wähle einen unter **Einstellungen › Bildschirmschoner** oder auf dem Handy und leg fest, wann er startet. Ab Android 14 wird er zum Bildschirmschoner des Fernsehers selbst.

<p align="center"><img src="../screensavers-6.0.jpg" alt="Die zehn Bildschirmschoner" width="720"></p>

Der gewählte wird einmal heruntergeladen und läuft danach offline. Nur dieser eine bleibt auf dem Fernseher, und **Von diesem Fernseher entfernen** auf der Handy-Seite löscht ihn restlos. Der Koi-Teich, der standardmäßig eingestellt ist, folgt dem echten Himmel bei dir: Sonne, Abendrot, Nebel, Regen und Nacht.

**Oder mach deinen eigenen:** auf der Handy-Seite unter **Allgemein › Eigener Bildschirmschoner**. Schreib, was du sehen willst, füge den Prompt in einen Chat mit einer beliebigen KI ein, füge ihre Antwort wieder ein und sieh sie dir auf dem Fernseher an. Bei einem Fehler oder wenn es ruckelt, gibt dir die Seite den Text, den du an die KI zurückschickst. Dein eigener bleibt auf dem Fernseher, auch wenn du einen anderen wählst, und er hat keinen Zugriff auf das Netzwerk. **Mehr › Sicherung** speichert ihn und deine Widgets in derselben Datei.

<p align="center"><img src="../make-screensaver-6.0.jpg" alt="Eigener Bildschirmschoner" width="640"></p>

**Diese drei begannen mit je einem Satz:** Polarlichter über einem verschneiten See, Himmelslaternen über einer alten Stadt, leuchtende Quallen in der Tiefsee. Eine KI hat sie mit dem Prompt der App geschrieben, und sie laufen auf dem Fernseher.

<p align="center"><img src="../screensavers-own-6.0.jpg" alt="Drei von einer KI geschriebene Bildschirmschoner: Polarlichter, Himmelslaternen und Quallen" width="640"></p>

### 🧹 Vorinstallierte Apps deaktivieren

Öffne auf der Handy-Seite **Allgemein › ADB Shell › Vorinstallierte Apps deaktivieren**, wähle die Apps aus, die du nicht brauchst, und drücke auf dem Fernseher **Zulassen**. Nichts wird gelöscht: Apps werden nur deaktiviert. Du kannst jederzeit eine oder alle wiederherstellen.

Bevor du Glass Pro Launcher deinstallierst, drücke **Alle wiederherstellen**. Manche Apps lassen sich nicht deaktivieren, weil das System des Fernsehers es nicht erlaubt. Die Listen stammen aus [cleanyourtv](https://github.com/Gathin23/cleanyourtv) von Gathin23.

### 🌏 Zwanzig Sprachen

English, 繁體中文, 简体中文, Bahasa Indonesia, Čeština, Deutsch, Español, Français, Italiano, Nederlands, Polski, Português (Brasil), Tiếng Việt, Türkçe, Русский, Українська, हिन्दी, ไทย, 日本語, 한국어, egal, wie der Fernseher eingestellt ist.

<p align="center"><img src="../language-5.2.jpg" alt="Das Sprachmenü" width="640"></p>

### Außerdem

- 🎵 Die **aktuelle Wiedergabe** in der oberen Leiste (ein langer Titel läuft einmal durch, damit du ihn ganz lesen kannst), und die Spultasten der Fernbedienung wechseln den Song vom Startbildschirm aus.
- 📶 **WLAN, Ethernet und Bluetooth** auf einen Blick.
- 🏠 **Home** öffnet immer Glass Pro Launcher bei der ersten App im Dock, auch auf Fire OS 6.
- 🆕 Zeigt nach jedem Update, **was neu ist**, auch aus übersprungenen Versionen.
- ⬆️ **Aktualisiert sich selbst** über GitHub.
- 🛡️ Kehrt zu einer **sicheren Ansicht** zurück, falls eine Einstellung zum Absturz führt.

## 🔐 Erster Start: Was Glass Pro Launcher braucht

Vielen Dank für deine Unterstützung von Glass Pro Launcher! Nach dieser Einrichtung führt die Home-Taste hierher zurück. Ein Computer ist nicht nötig.

### Schritt 1: Entwickleroptionen einschalten

Drücke Home auf der Fernbedienung, um hier herauszugehen, und öffne die TV-Einstellungen:

- Fire TV: Einstellungen › Mein Fire TV (bei manchen TVs Device & Software) › Info. Auf dem Gerätenamen 7-mal OK drücken
- Google TV / Android TV: Einstellungen › System › Info. Auf „Android TV-Betriebssystem-Build“ 7-mal OK drücken

### Schritt 2: In den Entwickleroptionen einen Weg wählen

**Direktverbindung (Fire TV oder Android TV mit offenem Port 5555)**

- „ADB-Debugging“ oder „Netzwerk-Debugging“ einschalten
- Glass Pro Launcher wieder öffnen und „Direktverbindung“ wählen
- Verbindungsanfrage (VPN): OK drücken. Sie wird nur einmal gebraucht, um das ADB des TVs selbst zu erreichen. Nichts läuft über einen Server, und danach schließt sie sich von selbst
- „USB-Debugging zulassen?“ (Allow USB debugging?): „Immer zulassen“ (Always allow) anhaken und OK drücken

**Kopplungscode-Verbindung (Google TV oder TV mit „Gerät über einen Kopplungscode koppeln“)**

- „Debugging über WLAN“ einschalten
- Glass Pro Launcher wieder öffnen und „Kopplungscode-Verbindung“ wählen
- QR-Code mit dem Handy scannen, den Tab „Mehr“ öffnen, unter „Kopplungscode-Verbindung“ auf „Hilfe“ tippen und den Schritten folgen

Nicht sicher? Öffne „Debugging über WLAN“: Steht dort „Gerät über einen Kopplungscode koppeln“, wähle Kopplungscode-Verbindung, sonst Direktverbindung.

### Berechtigungen

- Barrierefreiheit: Home-Taste umleiten & Leerlaufzeit für den Bildschirmschoner
- Benachrichtigungszugriff: Aktuelle Wiedergabe anzeigen & steuern
- `WRITE_SECURE_SETTINGS`: hält den Home-Button-Dienst aktiv
- `ACCESS_FINE_LOCATION`: liest den WLAN-Namen (keinen Standort)
- `READ_EXTERNAL_STORAGE` / `READ_MEDIA_IMAGES` (Android 13+): Bilder für Symbol ändern auswählen
- `REQUEST_INSTALL_PACKAGES`: Updates direkt in der App installieren
- `ACCESS_RESTRICTED_SETTINGS` (Android 13+): hält den Sideload-Barrierefreiheitsdienst aktiv
- `BLUETOOTH_CONNECT` (Android 12+): Bluetooth-Status anzeigen
- `GET_USAGE_STATS`, `SYSTEM_ALERT_WINDOW`, `DUMP` (nur Fire OS 6): Ersatz für Home-Button-Dienst

### Grünes ADB-Shell-Licht

Nach der Einrichtung leuchtet Einstellungen › ADB Shell grün. Bei Deaktivierung, großem System-Update oder Neuinstallation wird es rot – dort einfach erneut einrichten oder auf der Handy-Seite per Code neu koppeln. Gelb heißt: Der Dienst für die Home-Taste läuft nicht – dort „Dienst für die Home-Taste neu starten“ wählen.

## Installation

1. **Am Fernseher:** Schalte die Entwickleroptionen wie in Schritt 1 oben ein, dann **ADB-Debugging** und für Downloader **Unbekannte Apps installieren**.
2. **APK installieren.** Hol dir **Downloader** aus dem Appstore und gib den Code **7175518** ein oder diese Adresse:

   ```
   https://github.com/kennethlo321/glass-pro-launcher/releases/latest/download/GlassProLauncher.apk
   ```

3. **Öffne Glass Pro Launcher** und wähle wie oben **Direktverbindung** oder **Kopplungscode-Verbindung**. Fertig: Drücke Home.

Spätere Versionen installierst du unter **Einstellungen › Updates** am Fernseher. Updates werden nacheinander installiert, und der Startbildschirm zeigt an, wenn noch eines läuft. Wie du die App selbst baust oder Berechtigungen am Computer erteilst, steht in der [englischen Version](../../README.md#get-it).

## ☕ Glass Pro Launcher unterstützen

Glass Pro Launcher ist kostenlos, ohne Werbung und Tracking, und entsteht in meiner Freizeit. Wenn er dir gefällt, hilft mir ein Kaffee, ihn weiter zu verbessern. Danke!

<a href="https://buymeacoffee.com/kennethlo1w"><img src="https://cdn.buymeacoffee.com/buttons/v2/default-yellow.png" alt="Buy Me a Coffee" height="50"></a>

## Weitere Apps vom selben Autor

<table>
<tr>
<td width="112"><a href="https://github.com/kennethlo321/bv-pro"><img src="https://raw.githubusercontent.com/kennethlo321/suboverlay/main/docs/icons/bv-pro.png" alt="BV Pro" width="88"></a></td>
<td><a href="https://github.com/kennethlo321/bv-pro"><b>BV Pro</b></a> ist ein bilibili-Client für Android TV vom selben Entwickler, im selben Glasdesign, mit stabilerer Wiedergabe und täglicher Update-Prüfung.</td>
</tr>
<tr>
<td width="112"><a href="https://github.com/kennethlo321/suboverlay"><img src="https://raw.githubusercontent.com/kennethlo321/suboverlay/main/docs/icons/suboverlay.png" alt="SubOverlay" width="88"></a></td>
<td><a href="https://github.com/kennethlo321/suboverlay"><b>SubOverlay</b></a><br>Verzögerungsfreie zweisprachige Untertitel für Android-Smartphones, -Tablets und -Fernseher, auch für Fire TV.</td>
</tr>
</table>

## Danksagung

Glass Pro Launcher baut auf diesen Open-Source-Projekten auf (Details in der [englischen Version](../../README.md#credits-and-licences)):
[Glass TV](https://github.com/R4maa/glass-tv-launcher) (R4maa),
[Fire TV Glass](https://github.com/ivantrj/firetv-glass-launcher) (ivantrj),
[nagomi](https://github.com/msk1039/nagomi) (der Teich, nur für nicht kommerzielle Nutzung),
[WebGL-Fluid-Simulation](https://github.com/PavelDoGreat/WebGL-Fluid-Simulation),
[pipes](https://github.com/1j01/pipes),
[matrix](https://github.com/Rezmason/matrix),
[vanta](https://github.com/tengbao/vanta),
[particles.js](https://github.com/VincentGarreau/particles.js),
[fireworks-js](https://github.com/crashmax-dev/fireworks-js),
[FlipClock](https://github.com/objectivehtml/FlipClock),
[three.js](https://github.com/mrdoob/three.js) (die anderen neun Bildschirmschoner),
[Stickman](https://github.com/MohamedNofal/stickman) (adb ohne Computer).

Entwickelt von Kenneth zusammen mit **[Claude Code](https://claude.com/claude-code)** von Anthropic.

<div align="center">
<br>
<sub>Keine Verbindung zu Apple, Amazon oder Google. Apple TV, Fire TV, Google TV und Android TV sind Marken ihrer jeweiligen Inhaber.</sub>
</div>
