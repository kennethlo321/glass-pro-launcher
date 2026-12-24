<div align="center">

<img src="docs/banner.png" alt="Icône de Glass Pro Launcher" width="360">

# Glass Pro Launcher

### L'esprit Apple TV, sur votre Fire TV.

Un écran d'accueil épuré, dans le style d'Apple TV, pour Fire TV et Android TV.
Sans pubs, sans encombrement, sans ordinateur.

[English](README.md) · [繁體中文](README.zh-TW.md) · [简体中文](README.zh-CN.md) · [日本語](README.ja.md) · [한국어](README.ko.md) · **Français**

<br>

https://github.com/user-attachments/assets/b48f2536-5b4a-4bda-ad3d-6344dcc808ce

</div>

## Points forts

<table>
  <tr>
    <td colspan="2" valign="top">
      <h3>💻 Tout se configure sans ordinateur</h3>
      Fonctionne d'<b>Android 7 aux derniers Android TV, Google TV et Fire TV</b> : configurez les autorisations et exécutez des commandes ADB depuis la TV ou votre téléphone, via la connexion directe (port 5555) ou un code de couplage Débogage sans fil à 6 chiffres (Android 11+). Dès que <b>Réglages › ADB Shell</b> passe au vert 🟢, tout est prêt. Sous Android 13 et plus, une mise à jour peut désactiver le bouton Accueil : une TV configurée par code se répare toute seule, ou vous propose de le faire tout de suite.
      <br><br>
      <sub>La connexion directe n'active un VPN local que pendant la configuration (rien ne quitte la TV) ; le débogage sans fil passe directement par TLS chiffré sans VPN. En cas d'échec, <a href="README.md#get-it">donnez les autorisations depuis un ordinateur</a>.</sub>
      <br><br>
      <img src="docs/settings-5.2.jpg" alt="Menu Réglages avec un point vert à côté d'ADB Shell" width="560"> <img src="docs/phone-setup-5.2.jpg" alt="Connexion directe et code de couplage sur la page du téléphone" width="174">
    </td>
  </tr>
  <tr>
    <td colspan="2" valign="top">
      <h3>🪶 Seulement 839 Ko</h3>
      Plus légère que la plupart des photos de votre téléphone : vite téléchargée, elle laisse le stockage de la TV à vos applis. Open source, sans pistage ni pubs.
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <h3>✨ Épuré, comme Apple TV</h3>
      De grandes tuiles en verre, un dock discret et une horloge. Ni pubs, ni contenus sponsorisés. Appuyez vers le bas pour voir toutes vos applis bien rangées.
    </td>
    <td width="50%" valign="top"><img src="docs/home-5.2.jpg" alt="L'accueil : une grande horloge, des boutons ronds et un dock en verre"><br><br><img src="docs/all-apps-5.2.jpg" alt="Toutes les applis en grille sous le dock"></td>
  </tr>
  <tr>
    <td colspan="2" valign="top">
      <h3>🎬 Votre propre vidéo derrière vos applis</h3>
      Envoyez une photo ou une courte vidéo (jusqu'en 4K) depuis votre téléphone : elle devient le fond d'écran. Chaque vidéo est d'abord testée sur votre TV, et seules celles qui passent sans saccades sont utilisées. Posez la télécommande : le dock s'efface, il ne reste que l'horloge et votre vidéo. Un appui sur un bouton le fait revenir.
      <br><br>
      <img src="docs/live-background-5.2.gif" alt="Une vidéo en fond : le dock et les boutons s'effacent, l'horloge reste" width="640">
    </td>
  </tr>
  <tr>
    <td colspan="2" valign="top">
      <h3>🪟 Du vrai verre</h3>
      Le verre <b>dépoli</b> floute votre vidéo en direct ; le verre <b>clair</b> la laisse transparaître. Gardez la grande
      horloge, ou passez en <b>Compact</b> : l'heure tient dans une petite pastille de verre qui s'ouvre en boutons quand
      vous y montez, à gauche ou à droite, et s'allonge pour montrer le morceau en cours. Les menus et le cadre de sélection rebondissent quand vous bougez.
      <br><br>
      Verre basique, dépoli et clair, de haut en bas : le bord accroche la lumière, une ombre douce donne du relief, et les bords courbent ce qui est derrière comme du vrai verre. Mettez les effets sur Qualité pour tout voir.
      <br><br>
      <img src="docs/glass-5.2.jpg" alt="Le dock en verre basique, dépoli et clair" width="640">
      <br><br>
      <img src="docs/glass-menus-5.2.jpg" alt="Un menu d'appli et l'état du réseau en verre dépoli" width="640">
    </td>
  </tr>
  <tr>
    <td valign="top">
      <h3>📱 Réglages depuis votre téléphone</h3>
      Scannez le bouton <b>QR</b> sur la TV. Sur votre téléphone, vous pouvez :
      <ul>
        <li>changer le fond, le verre, le dock et les icônes</li>
        <li>réorganiser vos applis en les faisant glisser, dans le dock ou hors du dock</li>
        <li>sauvegarder vos réglages et les restaurer sur une autre TV</li>
      </ul>
      Tout reste sur votre réseau domestique.
    </td>
    <td valign="top"><img src="docs/phone-background-5.2.jpg" alt="Choix du fond sur la page du téléphone" width="180"> <img src="docs/phone-reorder-5.2.jpg" alt="Réorganisation des applis sur la page du téléphone" width="180"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>📦 Installer et mettre à jour des applis depuis le téléphone</h3>
      <b>Push APK</b> : choisissez un .apk, .apks ou .xapk sur votre téléphone et la TV l'installe. Ni Downloader, ni USB.
      <br><br>
      <b>Abonnements GitHub</b> : reliez une appli à sa page GitHub et elle reste à jour, même si elle ne sait pas se mettre à jour seule.
    </td>
    <td valign="top"><img src="docs/phone-more-5.2.jpg" alt="Push APK et Abonnements GitHub sur la page du téléphone" width="400"></td>
  </tr>
  <tr>
    <td colspan="2" valign="top">
      <h3>🎮 Vos entrées HDMI sur l'accueil</h3>
      Passez à une console ou à un boîtier branché sur la TV directement depuis l'accueil ; <b>Retour</b> ou <b>Accueil</b> vous ramène aussitôt. Sur la page du téléphone, <b>Plus › Entrées HDMI</b> les place sur le bouton Wi-Fi, Bluetooth ou Raccourcis, et permet de renommer ou de masquer chacune. Pour les TV dotées de ports HDMI qui laissent les autres applis les afficher ; les boîtiers et clés n'en ont pas.
      <br><br>
      <img src="docs/hdmi-5.2.jpg" alt="Le menu HDMI sur l'accueil, la première entrée nommée Nintendo Switch" width="560"> <img src="docs/phone-inputs-5.2.jpg" alt="Renommer ou masquer les entrées HDMI sur la page du téléphone" width="155">
    </td>
  </tr>
  <tr>
    <td valign="top">
      <h3>🎨 À votre goût</h3>
      Appuyez sur Menu sur une appli pour la <b>déplacer</b>, la <b>masquer</b>, la <b>renommer</b> ou lui donner votre propre <b>icône</b>. Les applis dont vous avez rarement besoin vont dans les <b>Raccourcis</b>, derrière le bouton 🔗.
    </td>
    <td valign="top"><img src="docs/app-menu-5.2.jpg" alt="Le menu d'une appli, juste à côté d'elle : infos, déplacer, masquer, renommer, et plus"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>🎏 Un étang de koïs en économiseur</h3>
      L'étang suit le vrai ciel de chez vous : soleil, coucher de soleil, brume, pluie et nuit.
    </td>
    <td valign="top"><img src="docs/pond-5.2.jpg" alt="L'étang de koïs une nuit de pluie"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>🌏 Onze langues</h3>
      English, 繁體中文, 简体中文, Français, 日本語, 한국어, Deutsch, Español, Português (Brasil), Italiano, Русский, quelle que soit la langue de la TV.
    </td>
    <td valign="top"><img src="docs/language-5.2.jpg" alt="Le menu Langue"></td>
  </tr>
</table>

**Et aussi :** 🎵 la lecture en cours en haut de l'écran (un titre trop long défile une fois pour être lu en entier), et les touches retour / avance rapide de la télécommande changent de morceau depuis l'accueil · 📶 Wi-Fi, Ethernet et Bluetooth d'un coup d'œil · 🏠 le bouton Accueil ramène toujours à Glass Pro Launcher, sur la première app du dock, même sous Fire OS 6 · 🆕 les nouveautés affichées après chaque mise à jour, avec un résumé des versions manquées · ⬆️ mises à jour depuis GitHub · 🛡️ un affichage sûr si un réglage le fait planter

## 🔐 Premier lancement : ce que demande Glass Pro Launcher

Merci de soutenir Glass Pro Launcher !

**Deux façons de configurer** (la fenêtre du premier lancement les explique pas à pas)

- **Connexion directe** (Fire TV, ou Android TV avec le port 5555 ouvert) : activez **Débogage ADB** et choisissez **Connexion directe**. Deux demandes s'affichent :
  1. **Demande de connexion (VPN) :** utilisée une seule fois, pour joindre l'ADB du téléviseur lui-même. Rien ne passe par un serveur, et elle se ferme d'elle-même une fois la configuration terminée.
  2. **« Autoriser le débogage USB ? » :** cochez **Toujours autoriser**, puis appuyez sur **OK**.
- **Connexion par code** (Google TV, ou TV avec « Associer l'appareil avec un code d'association ») : activez **Débogage sans fil**, choisissez **Connexion par code**, scannez le QR code avec votre téléphone et saisissez-y les 6 chiffres. Aucune demande de VPN.

**Autorisations activées** (tout se fait sur le téléviseur, sans ordinateur)

- `WRITE_SECURE_SETTINGS` : garde le service du bouton Accueil activé
- `ACCESS_FINE_LOCATION` : lit le nom du Wi-Fi (votre position n'est jamais lue)
- `READ_EXTERNAL_STORAGE` / `READ_MEDIA_IMAGES` (Android 13+) : choisit des photos dans **Changer l'icône**
- `REQUEST_INSTALL_PACKAGES` : installe les mises à jour directement depuis l'app
- Accès aux notifications : « En lecture » affiche le morceau et contrôle la lecture
- Service d'accessibilité : Accueil ramène à Glass Pro Launcher, et l'inactivité est détectée pour afficher le bassin de koïs
- `BLUETOOTH_CONNECT` (Android 12 et plus) : le bouton Bluetooth indique s'il est activé
- `ACCESS_RESTRICTED_SETTINGS` (Android 13 et plus) : permet de garder le service du bouton Accueil activé pour les apps installées hors Play Store (Google TV masque souvent l'option manuelle « Autoriser les paramètres restreints »)
- `GET_USAGE_STATS`, `SYSTEM_ALERT_WINDOW`, `DUMP` (Fire OS 6 uniquement) : Fire OS 6 ne prend pas en charge le service du bouton Accueil, ces autorisations le remplacent et détectent l'inactivité pour le bassin de koïs

**Le voyant vert d'ADB Shell**

Une fois la configuration terminée, Réglages › ADB Shell affiche un voyant vert. Il passe au rouge si le service d'accessibilité ou l'accès aux notifications est désactivé, après une mise à jour majeure de Fire OS, ou après une réinstallation de l'app ; Réglages › ADB Shell › **Refaire les autorisations** le rétablit.

## Installation

1. **Sur la TV :** Paramètres › Ma Fire TV › À propos, cliquez 7 fois sur le nom. Dans les Options pour les développeurs,
   activez **Débogage ADB** et **Installer des applis inconnues** pour Downloader.
   Google TV / Android TV : Paramètres › Système › À propos, appuyez 7 fois sur OK sur **Build Android TV**.
2. **Installez l'APK :** prenez **Downloader** dans l'Appstore et saisissez le code **7175518**, ou cette adresse :

   ```
   https://github.com/kennethlo321/glass-pro-launcher/releases/latest/download/GlassProLauncher.apk
   ```

3. **Ouvrez Glass Pro Launcher** et choisissez **Connexion directe** ou **Connexion par code**, comme ci-dessus. C'est fini : appuyez sur Accueil.

Les versions suivantes s'installent depuis **Paramètres › Mises à jour** sur la TV. Les mises à jour s'installent une par une, et l'écran d'accueil indique quand une installation est en cours. Pour compiler vous-même ou donner les autorisations depuis un ordinateur, voir la [version anglaise](README.md#get-it).

## ☕ Soutenir Glass Pro Launcher

Glass Pro Launcher est gratuit, sans pubs ni pistage, et je le développe sur mon temps libre. S'il vous plaît, un café m'aide à continuer à l'améliorer. Merci !

<a href="https://buymeacoffee.com/kennethlo1w"><img src="https://cdn.buymeacoffee.com/buttons/v2/default-yellow.png" alt="Buy Me a Coffee" height="50"></a>

## À essayer aussi : BV Pro

<a href="https://github.com/kennethlo321/bv-pro"><img src="https://raw.githubusercontent.com/kennethlo321/bv-pro/master/icon.png" alt="BV Pro" width="120"></a>

[BV Pro](https://github.com/kennethlo321/bv-pro) est un client bilibili pour Android TV du même auteur, avec la même interface en verre, une lecture plus
stable et une vérification quotidienne des mises à jour.

## Crédits

Glass Pro Launcher s'appuie sur ces projets open source (détails dans la [version anglaise](README.md#credits-and-licences)) :
[Glass TV](https://github.com/R4maa/glass-tv-launcher) (R4maa),
[Fire TV Glass](https://github.com/ivantrj/firetv-glass-launcher) (ivantrj),
[nagomi](https://github.com/msk1039/nagomi) (l'étang, usage non commercial uniquement),
[Stickman](https://github.com/MohamedNofal/stickman) (adb sans ordinateur).

Créé par Kenneth avec **[Claude Code](https://claude.com/claude-code)** d'Anthropic.

<div align="center">
<br>
<sub>Sans lien avec Apple, Amazon ou Google. Apple TV, Fire TV, Google TV et Android TV sont des marques de leurs propriétaires respectifs.</sub>
</div>
