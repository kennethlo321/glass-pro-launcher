<div align="center">

<img src="docs/banner.png" alt="Icône de Glass Pro Launcher" width="360">

# Glass Pro Launcher

### L'esprit Apple TV, sur votre Fire TV.

Un écran d'accueil épuré, dans le style d'Apple TV, pour Fire TV et Android TV.
Sans pubs, sans encombrement, sans ordinateur.

[English](README.md) · [繁體中文](README.zh-TW.md) · [简体中文](README.zh-CN.md) · [日本語](README.ja.md) · [한국어](README.ko.md) · **Français**

<br>

<img src="docs/home.jpg" alt="L'écran d'accueil de Glass Pro Launcher" width="900">

</div>

## Points forts

<table>
  <tr>
    <td width="50%" valign="top">
      <h3>✨ Style Apple TV, épuré</h3>
      De grandes tuiles en verre, un dock et une horloge. Pas de contenus sponsorisés, pas de pubs. Faites défiler vers le bas : toutes vos apps, bien rangées.
    </td>
    <td width="50%" valign="top"><img src="docs/all-apps.jpg" alt="Toutes les apps"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>💻 Ni ordinateur, ni adb</h3>
      Glass Pro Launcher configure lui-même ses autorisations sur la TV. Cochez <b>Toujours autoriser</b> une fois, et c'est fini :
      <b>Paramètres › ADB Shell</b> affiche un point vert, et vous pouvez lancer des commandes adb directement sur la TV.
      <br><br>
      🟢 <b>Vert :</b> tout est prêt (bouton Accueil, lecture en cours, autorisation des paramètres).<br>
      🔴 <b>Rouge :</b> il manque quelque chose, par exemple après une réinstallation. Ouvrez <b>ADB Shell › Refaire les autorisations</b>.<br>
      <sub>Le point est vérifié à chaque ouverture des Paramètres.</sub>
      <br><br>
      <sub>Pendant la configuration seulement, un VPN s'active (uniquement pour joindre l'adb de la TV elle-même, aucune donnée ne quitte la TV), puis se coupe aussitôt.</sub>
    </td>
    <td valign="top"><img src="docs/settings.jpg" alt="Le menu Paramètres avec un point vert à côté d'ADB Shell"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>🎵 Lecture en cours</h3>
      Le morceau en cours et sa pochette, dans la barre du haut. OK ouvre l'app, Menu met en lecture ou en pause. Rien en lecture ? Il s'efface.
    </td>
    <td valign="top"><img src="docs/now-playing.jpg" alt="Lecture en cours"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>📶 Réseau et Bluetooth d'un coup d'œil</h3>
      Restez une demi-seconde sur le bouton Wi-Fi ou Bluetooth. Le Wi-Fi affiche son nom, sa bande, sa norme et le signal (par ex. <i>5 GHz | Wi-Fi 6 | Signal 80 %</i>) ; Ethernet et hors ligne aussi. Le Bluetooth liste vos appareils associés : 🟢 connecté, 🔴 non. Passez à autre chose et il disparaît ; OK ouvre toujours les réglages de la TV.
    </td>
    <td valign="top"><img src="docs/status.jpg" alt="L'état Ethernet et Bluetooth sous les boutons de la barre du haut"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>🙈 Masquer n'importe quelle app</h3>
      Des apps préinstallées que vous n'ouvrez jamais ? Menu (ou appui long sur OK) puis <b>Masquer</b>. Paramètres › Apps masquées les fait revenir.
    </td>
    <td valign="top"><img src="docs/app-menu.jpg" alt="Le menu d'une app"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>↔️ Votre ordre</h3>
      <b>Déplacer</b> une app dans le dock ou dans la grille, avec les flèches.
    </td>
    <td valign="top"><img src="docs/move.jpg" alt="Déplacer une app"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>🎨 Vos noms, vos icônes</h3>
      <b>Renommez</b> n'importe quelle app et donnez-lui votre propre icône, depuis le dossier Téléchargements.
    </td>
    <td valign="top"><img src="docs/customize.jpg" alt="Renommer, changer l'icône"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>🔗 Raccourcis</h3>
      Les apps dont vous avez besoin de temps en temps, sans les vouloir sur l'accueil : ajoutez-les aux <b>raccourcis</b>, masquez leur tuile, et retrouvez-les derrière le bouton 🔗 de la barre du haut.
    </td>
    <td valign="top"><img src="docs/shortcuts.jpg" alt="Le menu Raccourcis"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>🌏 Onze langues</h3>
      Dont le français, à choisir dans Paramètres › Langue, quelle que soit la langue de la TV.
    </td>
    <td valign="top"><img src="docs/language.jpg" alt="Le menu Langue"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>🎏 Un étang aux koïs en économiseur d'écran</h3>
      Il suit le vrai ciel de chez vous : soleil, coucher de soleil, brume, pluie et nuit. Choisissez quand il démarre dans Paramètres › Économiseur d'écran.
    </td>
    <td valign="top"><img src="docs/pond.jpg" alt="L'étang aux koïs, la nuit"></td>
  </tr>
  <tr>
    <td colspan="2" valign="top">
      <h3>🎬 Votre photo ou vidéo derrière vos apps</h3>
      Choisissez une photo ou une courte vidéo sur votre téléphone et elle devient le fond de l'écran d'accueil. Les vidéos
      sont d'abord testées sur le téléviseur : seules celles qu'il lit sans à-coups sont utilisées. Activez <b>Disparaît
      sans activité</b> : après 10 secondes sans appui, le dock et les boutons du haut s'effacent et seule l'horloge reste ;
      l'appui suivant les fait simplement revenir.
      <br><br>
      <img src="docs/live-background.gif" alt="Une vidéo de chat en fond : le dock et les boutons s'effacent, l'horloge reste, puis ils reviennent" width="640">
    </td>
  </tr>
  <tr>
    <td valign="top">
      <h3>🪟 Verre transparent, dock plus petit</h3>
      Trois styles de verre : <b>Simple</b>, <b>Dépoli</b> (les panneaux floutent ce qui est derrière) et <b>Transparent</b>
      (des panneaux à peine visibles ; le texte et le cadre de sélection ont une ombre douce pour rester lisibles). Sur une vidéo, le verre dépoli la suit en direct sur les TV haut de gamme, et sur les milieu de gamme sous Android 12 ou plus récent (le GPU fait le flou). Réglez
      le dock de 60 % à 100 % pour montrer davantage votre fond ; dans la grille d'apps, il reprend sa taille normale.
    </td>
    <td valign="top"><img src="docs/clear-glass.jpg" alt="Verre transparent et dock réduit sur un fond vidéo"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>📱 Réglages avancés depuis votre téléphone</h3>
      Appuyez sur OK sur le bouton <b>QR</b> de la barre du haut et scannez-le. Une page s'ouvre sur votre téléphone
      (même réseau, rien ne sort de chez vous) : renommer les apps, recadrer vos icônes, choisir une photo ou une courte
      vidéo en fond, choisir le verre dépoli ou transparent et la lueur du dock, réduire le dock ou le faire disparaître sans activité, tout sauvegarder dans un fichier et le restaurer sur un
      autre téléviseur. L'onglet <b>Plus</b> propose aussi l'économiseur d'écran (avec un aperçu sur la TV), les mises à jour, un ADB Shell où vous tapez des commandes sur le téléphone et lisez leur résultat, et un lien vers cette page GitHub. Le téléviseur change à chaque appui. Glass Pro Launcher mesure la fluidité de l'affichage et réserve
      les effets lourds aux téléviseurs qui les supportent ; si un réglage le fait planter, il redémarre une fois en mode
      sans échec avec l'apparence de base.
    </td>
    <td valign="top"><img src="docs/phone-settings.jpg" alt="L'onglet Affichage de la page sur le téléphone : style de verre, curseur de taille du dock, disparition sans activité" width="400"></td>
  </tr>
  <tr>
    <td colspan="2" valign="top">
      <h3>🪶 Open source et léger</h3>
      Environ <b>1,5 Mo</b>, sans pisteurs ni pubs. Tout le code est ici, à lire, compiler et modifier.
    </td>
  </tr>
</table>

**Et aussi :** 🏠 le bouton Accueil ramène toujours à Glass Pro Launcher · ⬆️ mises à jour depuis GitHub

## Installation

1. **Sur la TV :** Paramètres › Ma Fire TV › À propos, cliquez 7 fois sur le nom. Dans les Options pour les développeurs,
   activez **Débogage ADB** et **Installer des applis inconnues** pour Downloader.
2. **Installez l'APK :** prenez **Downloader** dans l'Appstore et ouvrez-y cette adresse :

   ```
   https://github.com/kennethlo321/glass-pro-launcher/releases/latest/download/GlassProLauncher.apk
   ```

3. **Ouvrez Glass Pro Launcher**, acceptez la demande de VPN et cochez **Toujours autoriser**. C'est fini : appuyez sur Accueil.

Les versions suivantes s'installent depuis **Paramètres › Mises à jour** sur la TV. Pour compiler vous-même ou donner les autorisations depuis un ordinateur, voir la [version anglaise](README.md#get-it).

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
