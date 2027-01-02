https://github.com/user-attachments/assets/ac499329-61bc-4525-8dd3-3938fce4cd9b

<div align="center">

<img src="../banner.png" alt="Icône de Glass Pro Launcher" width="360">

# Glass Pro Launcher

### L'esprit Apple TV, sur votre Android TV / Fire TV.

Un écran d'accueil épuré, dans le style d'Apple TV, pour Fire TV et Android TV.
Sans pubs, sans encombrement, sans ordinateur.

[English](../../README.md) · [繁體中文](README.zh-TW.md) · [简体中文](README.zh-CN.md) · [Bahasa Indonesia](README.id.md) · [Čeština](README.cs.md) · [Deutsch](README.de.md) · [Español](README.es.md) · **Français** · [Italiano](README.it.md) · [Nederlands](README.nl.md) · [Polski](README.pl.md) · [Português (Brasil)](README.pt-BR.md) · [Tiếng Việt](README.vi.md) · [Türkçe](README.tr.md) · [Русский](README.ru.md) · [Українська](README.uk.md) · [हिन्दी](README.hi.md) · [ไทย](README.th.md) · [日本語](README.ja.md) · [한국어](README.ko.md)

</div>

## Points forts

### 💻 Tout se configure sans ordinateur

Fonctionne d'**Android 7 aux derniers Android TV, Google TV et Fire TV**. Configurez les autorisations et exécutez des commandes ADB depuis la TV ou votre téléphone :

- **Connexion directe :** utilise le port 5555. Un VPN local s'ouvre un court instant, uniquement pour joindre la TV elle-même, puis se ferme tout seul.
- **Connexion par code :** 6 chiffres fournis par Débogage sans fil (Android 11+), via TLS chiffré, sans VPN.
- **Rien ne reste connecté :** Glass Pro Launcher n'utilise ADB que pour la configuration ou une commande que vous lancez, puis se déconnecte. Après la configuration, vous pouvez désactiver le débogage : le bouton Accueil continue de fonctionner.
- **Voyant vert :** dès que **Paramètres › ADB Shell** passe au vert 🟢, tout est prêt.
- **Bouton Accueil :** sous Android 13 et plus, une mise à jour peut le désactiver. Une TV configurée par code se répare toute seule, ou vous propose **Corriger maintenant**.

Si la configuration échoue, vous pouvez toujours [donner les autorisations depuis un ordinateur](../../README.md#get-it).

<p align="center"><img src="../setup-6.0.jpg" alt="Les cinq étapes de configuration sur la TV et le téléphone" width="720"></p>

1. <sub>Choisissez la langue</sub>
2. <sub>Choisissez le mode de connexion</sub>
3. <sub>Scannez le code QR</sub>
4. <sub>Configurez les autorisations sur le téléphone</sub>
5. <sub>Voyant vert : c'est terminé</sub>

### 🪶 Seulement 912 Ko

Plus légère que la plupart des photos de votre téléphone : vite téléchargée, elle laisse le stockage de la TV à vos apps. Open source, sans pistage ni pubs.

### 🧩 Créez vos widgets

Dites ce que vous voulez voir : votre arrêt de bus, un cours de bourse, la météo. N'importe quelle IA écrit le widget pour vous, et les chiffres de l'écran d'accueil restent à jour.

<p align="center"><img src="../widgets-6.0.jpg" alt="Des widgets au-dessus du dock : RAM libre, prochain jour férié, dollar américain et météo" width="640"></p>

1. Sur la page du téléphone, ouvrez **Plus › Créez vos widgets** et écrivez ce que vous voulez voir.
2. Touchez **Copier le prompt** et collez-le dans une conversation avec l'IA de votre choix. Aucune API KEY n'est nécessaire.
3. Collez sa réponse, vérifiez l'aperçu et ajoutez le widget à la TV.

<p align="center"><img src="../make-widget-6.0.jpg" alt="Créez vos widgets" width="640"></p>

**Et vous, qu'allez-vous y mettre ?** S'il existe une source publique, votre TV peut l'afficher. Dites-le avec vos mots :

- Les trois prochains lancements de fusées
- L'intensité des aurores boréales en ce moment, sur une jauge
- La vitesse de la station spatiale
- Le dollar américain en euros, avec la courbe du mois
- Le nombre de jours avant le prochain jour férié
- Combien de personnes jouent à mon jeu préféré
- Les derniers séismes dans le monde

<p align="center"><img src="../widgets-space-6.0.jpg" alt="Des widgets sur l'espace : lancements de fusées, station spatiale et aurores boréales" width="640"></p>

<p align="center"><img src="../widgets-world-6.0.jpg" alt="Des widgets au-dessus du dock : la température à Banff, les derniers séismes et le bitcoin sur un mois" width="640"></p>

Les widgets s'alignent juste au-dessus du dock, sur quatre places (trois avec l'horloge compacte et un petit dock) : un widget carré en prend une, un widget large deux. La forme, l'ordre et la hauteur se choisissent sur la page du téléphone ; dans un widget bas, le contenu se réorganise et rétrécit. Avec l'horloge compacte, la rangée commence du côté de l'horloge. Elle s'efface devant les menus et descend à la place du dock quand il disparaît. Avec des widgets, le nom de l'app sélectionnée ne s'affiche plus. Sur la page du téléphone, vous pouvez les faire disparaître avec le Dock ou ne les afficher que lorsque le Dock a disparu.

**À propos de la TV elle-même :** dix widgets montrent la RAM libre, le stockage libre et la durée depuis l'allumage, sous forme d'anneau, de jauge, de blocs, d'eau ou de simples chiffres. Ouvrez **État de la TV** sur la même page et touchez-en un. La liste ne vient de GitHub que lorsque vous l'ouvrez ; les valeurs ne quittent jamais la TV. Une IA peut en créer d'autres à partir de ces données.

<p align="center"><img src="../widgets-tv-6.0.jpg" alt="Stockage et RAM libres sous forme d'eau, de barre, de jauge et de blocs" width="640"></p>

La TV récupère elle-même les données, directement à la source publique ; l'IA ne sert qu'à créer le widget. Les données qui demandent une connexion à un compte ne peuvent pas être affichées.

### ✨ Épuré, comme Apple TV

De grandes tuiles en verre, un dock discret et une horloge. Ni pubs, ni contenus sponsorisés. Appuyez vers le bas pour voir toutes vos apps bien rangées.

<p align="center"><img src="../home-5.2.jpg" alt="L'accueil : une grande horloge, des boutons ronds et un dock en verre" width="368"> <img src="../all-apps-5.2.jpg" alt="Toutes les apps en grille sous le dock" width="368"></p>

### 🎬 Votre propre vidéo derrière vos apps

Envoyez une photo ou une courte vidéo (jusqu'en 4K) depuis votre téléphone : elle devient le fond d'écran. Chaque vidéo est d'abord testée sur votre TV, et seules celles qui passent sans saccades sont utilisées.

Posez la télécommande : le dock s'efface, il ne reste que l'horloge et votre vidéo. Un appui sur un bouton le fait revenir.

<p align="center"><img src="../live-background-5.4.webp" alt="Une vidéo en fond : le dock et les boutons s'effacent, l'horloge reste" width="640"></p>

### 🪟 Du vrai verre

- **Dépoli** floute votre vidéo en direct, **Transparent** la laisse apparaître et **Simple** reste le plus sobre.
- **Compact** place l'heure dans une petite pastille de verre, à gauche ou à droite. Elle s'ouvre en boutons quand vous y montez, et s'allonge pour montrer le morceau en cours.
- Les menus et le cadre de sélection rebondissent quand vous bougez.

Verre simple, dépoli et transparent, de haut en bas : le bord accroche la lumière, une ombre douce donne du relief, et les bords courbent ce qui est derrière comme du vrai verre. Mettez **Effets visuels** sur Qualité pour tout voir.

<p align="center"><img src="../glass-5.2.jpg" alt="Le dock en verre simple, dépoli et transparent" width="640"></p>

<p align="center"><img src="../glass-menus-5.2.jpg" alt="Un menu d'app et l'état du réseau en verre dépoli" width="640"></p>

### 📱 Réglages depuis votre téléphone

Scannez le bouton **QR** sur la TV. Sur votre téléphone, vous pouvez :

- changer le fond, le verre, le dock et les icônes
- réorganiser vos apps en les faisant glisser, dans le dock ou hors du dock
- configurer les autorisations, en connexion directe ou par code
- nommer vos entrées HDMI et masquer celles que vous n'utilisez pas
- sauvegarder vos réglages et les restaurer sur une autre TV

Tout reste sur votre réseau domestique.

**ADB Shell** · *Autoriser ce téléphone à exécuter des commandes ?* La TV le demande une fois à chaque connexion d'un téléphone. N'autorisez que votre propre téléphone.

<p align="center"><img src="../phone-tabs-6.0.jpg" alt="Tous les onglets de la page du téléphone" width="720"></p>

### 📦 Installer et mettre à jour des apps depuis le téléphone

- **Envoyer un APK** : choisissez un .apk, .apks ou .xapk sur votre téléphone et la TV l'installe. Ni Downloader, ni USB.
- **Abonnements GitHub** : reliez une app à sa page GitHub et elle reste à jour, même si elle ne sait pas se mettre à jour seule.

<p align="center"><img src="../phone-more-5.2.jpg" alt="Envoyer un APK et Abonnements GitHub sur la page du téléphone" width="320"></p>

### 🎮 Vos entrées HDMI sur l'accueil

Passez à une console ou à un boîtier branché sur la TV directement depuis l'accueil ; **Retour** ou **Accueil** vous ramène aussitôt.

Sur la page du téléphone, **Plus › Entrées HDMI** les place sur le bouton Wi-Fi, Bluetooth ou Raccourcis, et permet de renommer ou de masquer chacune.

Pour les TV dotées de ports HDMI qui laissent les autres apps les afficher ; les boîtiers et clés n'en ont pas.

<p align="center"><img src="../hdmi-5.2.jpg" alt="Le menu HDMI sur l'accueil, la première entrée nommée Nintendo Switch" width="480"> <img src="../phone-inputs-5.2.jpg" alt="Renommer ou masquer les entrées HDMI sur la page du téléphone" width="160"></p>

### 🎨 À votre goût

Appuyez sur Menu ou **maintenez OK** sur une app pour la **déplacer**, la **masquer**, la **renommer** ou lui donner votre propre **icône**. Les apps dont vous avez rarement besoin vont dans les **Raccourcis**, derrière le bouton 🔗.

<p align="center"><img src="../app-menu-5.2.jpg" alt="Le menu d'une app, juste à côté d'elle : infos, déplacer, masquer, renommer, et plus" width="640"></p>

### 🎏 Dix économiseurs d'écran

Étang aux koïs, Couleurs fluides, Tuyaux 3D, Pluie numérique, Oiseaux au crépuscule, Vagues, Lignes étoilées, Feux d'artifice, Horloge à volets, Coucher de soleil en mer. Choisissez-en un dans **Paramètres › Économiseur d'écran** ou sur votre téléphone, ainsi que le délai avant son démarrage. À partir d'Android 14, il devient l'économiseur de la TV elle-même.

<p align="center"><img src="../screensavers-6.0.jpg" alt="Les dix économiseurs d'écran" width="720"></p>

Celui que vous choisissez est téléchargé une seule fois, puis fonctionne hors ligne. Lui seul reste sur la TV, et **Supprimer de ce téléviseur** sur la page du téléphone ne laisse aucune trace. L'étang aux koïs, présent au départ, suit le vrai ciel de chez vous : soleil, coucher de soleil, brume, pluie et nuit.

**Ou créez le vôtre :** sur la page du téléphone, **Principal › Créez votre économiseur d’écran**. Écrivez ce que vous voulez voir, collez le prompt dans une conversation avec n'importe quelle IA, puis collez sa réponse et regardez le résultat sur la TV. En cas d'erreur ou de manque de fluidité, la page vous donne le texte à renvoyer à l'IA. Votre création reste sur la TV quand vous en choisissez un autre, et elle n'a pas accès au réseau. **Plus › Sauvegarde** la conserve avec vos widgets dans le même fichier.

<p align="center"><img src="../make-screensaver-6.0.jpg" alt="Créez votre économiseur d’écran" width="640"></p>

**Ces trois-là sont nés d'une seule phrase chacun :** des aurores boréales sur un lac enneigé, des lanternes volantes au-dessus d'une vieille ville, des méduses lumineuses au fond de la mer. Une IA les a écrits avec le prompt de l'application, et ils tournent sur la TV.

<p align="center"><img src="../screensavers-own-6.0.jpg" alt="Trois économiseurs d'écran écrits par une IA : aurores boréales, lanternes volantes et méduses" width="640"></p>

### 🧹 Désactivez les apps préinstallées

Sur la page du téléphone, ouvrez **Principal › ADB Shell › Désactiver les apps préinstallées**, cochez les apps que vous n'utilisez pas, puis appuyez sur **Autoriser** sur la TV. Rien n'est supprimé : les apps sont seulement désactivées, et vous pouvez en restaurer une ou toutes les restaurer à tout moment.

Avant de désinstaller Glass Pro Launcher, appuyez sur **Tout restaurer**. Le système de la TV empêche de désactiver certaines apps. Les listes viennent de [cleanyourtv](https://github.com/Gathin23/cleanyourtv), par Gathin23.

### 🌏 Vingt langues

English, 繁體中文, 简体中文, Bahasa Indonesia, Čeština, Deutsch, Español, Français, Italiano, Nederlands, Polski, Português (Brasil), Tiếng Việt, Türkçe, Русский, Українська, हिन्दी, ไทย, 日本語, 한국어, quelle que soit la langue de la TV.

<p align="center"><img src="../language-5.2.jpg" alt="Le menu Langue" width="640"></p>

### Et aussi

- 🎵 **La lecture en cours** en haut de l'écran (un titre trop long défile une fois pour être lu en entier), et les touches retour / avance rapide de la télécommande changent de morceau depuis l'accueil.
- 📶 **Wi-Fi, Ethernet et Bluetooth** d'un coup d'œil.
- 🏠 **Le bouton Accueil** ramène toujours à Glass Pro Launcher, sur la première app du dock, même sous Fire OS 6.
- 🆕 **Les nouveautés** affichées après chaque mise à jour, avec un résumé des versions manquées.
- ⬆️ **Mises à jour** depuis GitHub.
- 🛡️ **Un affichage sûr** si un réglage le fait planter.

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
- Service d'accessibilité : Accueil ramène à Glass Pro Launcher, et l'inactivité est détectée pour afficher l'économiseur d'écran
- `BLUETOOTH_CONNECT` (Android 12 et plus) : le bouton Bluetooth indique s'il est activé
- `ACCESS_RESTRICTED_SETTINGS` (Android 13 et plus) : permet de garder le service du bouton Accueil activé pour les apps installées hors Play Store (Google TV masque souvent l'option manuelle « Autoriser les paramètres restreints »)
- `GET_USAGE_STATS`, `SYSTEM_ALERT_WINDOW`, `DUMP` (Fire OS 6 uniquement) : Fire OS 6 ne prend pas en charge le service du bouton Accueil, ces autorisations le remplacent et détectent l'inactivité pour l'économiseur d'écran

**Le voyant vert d'ADB Shell**

Une fois prêt, Paramètres › ADB Shell affiche un voyant vert. Il passe au rouge après désactivation, mise à jour majeure ou réinstallation ; relancez la configuration depuis Paramètres › ADB Shell ou reconnectez-vous par code sur la page téléphone. S'il est jaune, le service du bouton Accueil ne fonctionne pas : choisissez « Relancer le service du bouton Accueil » au même endroit.

## Installation

1. **Sur la TV :** Paramètres › Ma Fire TV › À propos, cliquez 7 fois sur le nom. Dans les Options pour les développeurs,
   activez **Débogage ADB** et **Installer des apps inconnues** pour Downloader.
   Google TV / Android TV : Paramètres › Système › À propos, appuyez 7 fois sur OK sur **Build Android TV**.
2. **Installez l'APK :** prenez **Downloader** dans l'Appstore et saisissez le code **7175518**, ou cette adresse :

   ```
   https://github.com/kennethlo321/glass-pro-launcher/releases/latest/download/GlassProLauncher.apk
   ```

3. **Ouvrez Glass Pro Launcher** et choisissez **Connexion directe** ou **Connexion par code**, comme ci-dessus. C'est fini : appuyez sur Accueil.

Les versions suivantes s'installent depuis **Paramètres › Mises à jour** sur la TV. Les mises à jour s'installent une par une, et l'écran d'accueil indique quand une installation est en cours. Pour compiler vous-même ou donner les autorisations depuis un ordinateur, voir la [version anglaise](../../README.md#get-it).

## ☕ Soutenir Glass Pro Launcher

Glass Pro Launcher est gratuit, sans pubs ni pistage, et je le développe sur mon temps libre. S'il vous plaît, un café m'aide à continuer à l'améliorer. Merci !

<a href="https://buymeacoffee.com/kennethlo1w"><img src="https://cdn.buymeacoffee.com/buttons/v2/default-yellow.png" alt="Buy Me a Coffee" height="50"></a>

## Autres applications du même auteur

<table>
<tr>
<td width="112"><a href="https://github.com/kennethlo321/bv-pro"><img src="https://raw.githubusercontent.com/kennethlo321/suboverlay/main/docs/icons/bv-pro.png" alt="BV Pro" width="88"></a></td>
<td><a href="https://github.com/kennethlo321/bv-pro"><b>BV Pro</b></a> est un client bilibili pour Android TV du même auteur, avec la même interface en verre, une lecture plus stable et une vérification quotidienne des mises à jour.</td>
</tr>
<tr>
<td width="112"><a href="https://github.com/kennethlo321/suboverlay"><img src="https://raw.githubusercontent.com/kennethlo321/suboverlay/main/docs/icons/suboverlay.png" alt="SubOverlay" width="88"></a></td>
<td><a href="https://github.com/kennethlo321/suboverlay"><b>SubOverlay</b></a><br>Doubles sous-titres flottants sans latence pour téléphones, tablettes et téléviseurs Android, y compris Fire TV.</td>
</tr>
</table>

## Crédits

Glass Pro Launcher s'appuie sur ces projets open source (détails dans la [version anglaise](../../README.md#credits-and-licences)) :
[Glass TV](https://github.com/R4maa/glass-tv-launcher) (R4maa),
[Fire TV Glass](https://github.com/ivantrj/firetv-glass-launcher) (ivantrj),
[nagomi](https://github.com/msk1039/nagomi) (l'étang, usage non commercial uniquement),
[WebGL-Fluid-Simulation](https://github.com/PavelDoGreat/WebGL-Fluid-Simulation),
[pipes](https://github.com/1j01/pipes),
[matrix](https://github.com/Rezmason/matrix),
[vanta](https://github.com/tengbao/vanta),
[particles.js](https://github.com/VincentGarreau/particles.js),
[fireworks-js](https://github.com/crashmax-dev/fireworks-js),
[FlipClock](https://github.com/objectivehtml/FlipClock),
[three.js](https://github.com/mrdoob/three.js) (les neuf autres économiseurs),
[Stickman](https://github.com/MohamedNofal/stickman) (adb sans ordinateur).

Créé par Kenneth avec **[Claude Code](https://claude.com/claude-code)** d'Anthropic.

<div align="center">
<br>
<sub>Sans lien avec Apple, Amazon ou Google. Apple TV, Fire TV, Google TV et Android TV sont des marques de leurs propriétaires respectifs.</sub>
</div>
