<div align="center">

# 🚫 La Papeterie - NoCraft

**Désactivez n'importe quelle recette de craft, ou un mod entier, depuis un écran en jeu : effet immédiat, sans redémarrage.**

![Minecraft](https://img.shields.io/badge/Minecraft-1.20.1-62B47A)
![Forge](https://img.shields.io/badge/Forge-47.x-E04E14)
![Java](https://img.shields.io/badge/Java-17-007396)
![Langue](https://img.shields.io/badge/langue-fran%C3%A7ais-1F3E8C)

</div>

---

## Sommaire

- [Fonctionnalités](#-fonctionnalités)
- [Installation](#-installation)
- [Prise en main](#-prise-en-main)
- [Commandes et configuration](#-commandes-et-configuration)
- [Fonctionnement technique](#-fonctionnement-technique)
- [Compiler depuis les sources](#-compiler-depuis-les-sources)
- [La suite La Papeterie](#-la-suite-la-papeterie)
- [Crédits et licence](#-crédits-et-licence)

## ✨ Fonctionnalités

### 🖥️ Écran de gestion
- Toutes les recettes de craft du serveur, **regroupées par mod** (nom du mod affiché, vanilla compris).
- **Sections repliables** : un clic sur l'en-tête d'un mod l'ouvre ou la ferme, avec les boutons **Tout ouvrir** / **Tout fermer**.
- **Une case par recette**, avec l'**icône de l'objet produit** et son nom : cochée = autorisée, décochée = désactivée (nom en rouge).
- **Interrupteur par mod** (vert « Mod activé » / rouge « Mod désactivé ») pour couper toutes ses recettes d'un coup, y compris celles qu'une future mise à jour du mod ajoutera.
- Compteur **« x/y désactivées »** sur chaque mod.
- **Recherche** par nom d'objet, identifiant de recette (`minecraft:oak_planks`) ou nom de mod. Pendant une recherche, les sections qui contiennent un résultat s'ouvrent d'elles-mêmes.

### ⚡ Effet immédiat
- Une recette désactivée **ne peut plus être fabriquée** : ni à l'établi, ni dans l'inventaire, ni par les machines de mods qui utilisent les recettes de craft vanilla.
- Elle disparaît aussi du **livre de recettes** et de **JEI**.
- Tous les joueurs connectés sont mis à jour **sur le moment**, sans `/reload` ni redémarrage.
- Si plusieurs admins ont l'écran ouvert, chacun voit les changements des autres en direct.

### 🔒 Réservé aux admins
- Seuls les opérateurs (permission 2) peuvent ouvrir l'écran.
- Chaque modification est **revérifiée côté serveur** : un joueur non admin ne peut rien changer, même avec un client modifié.

## 📦 Installation

1. Installer **Minecraft Forge 1.20.1** (47.x).
2. Placer `lapapeterie_nocraft-1.0.0.jar` dans le dossier `mods/` **du serveur et des clients** (l'écran est affiché côté client).
3. Lancer le jeu. Aucune configuration n'est nécessaire.

## 🎮 Prise en main

1. Un admin tape `/nocraft`.
2. Il ouvre la section d'un mod (ou cherche une recette dans la barre de recherche).
3. Il **décoche** les recettes à interdire, ou clique sur l'interrupteur vert pour **désactiver le mod entier**.
4. C'est tout : les joueurs ne peuvent plus fabriquer ces objets. Pour réautoriser une recette, il suffit de la recocher.

> Quand un mod entier est désactivé, ses recettes apparaissent en gris et ne peuvent pas être cochées une par une : il faut d'abord réactiver le mod.

## 💬 Commandes et configuration

| Commande | Permission | Effet |
|---|---|---|
| `/nocraft` | 2 (admin) | Ouvre l'écran de gestion des recettes. |

Aucun fichier de configuration : les recettes se désactivent et se réactivent directement dans l'écran `/nocraft`, sans redémarrage.

## 🔧 Fonctionnement technique

- Les choix sont sauvegardés dans le monde : `<monde>/data/lapapeterie_nocraft.dat` (recettes et mods désactivés).
- Au démarrage du serveur et après chaque `/reload`, le mod garde une copie de **toutes** les recettes chargées, puis retire du gestionnaire de recettes celles qui sont désactivées. La liste à jour est renvoyée aux clients (comme le fait `/reload`), ce qui met à jour le livre de recettes et JEI.
- Seules les recettes de type **craft** (établi / inventaire) sont concernées : fours, tailleur de pierre, forge, etc. ne sont pas touchés.
- Un « mod » correspond à l'espace de noms de l'identifiant de recette (`create:…`, `minecraft:…`). Les recettes ajoutées par un datapack ou KubeJS apparaissent donc sous leur propre espace de noms.

## 🛠️ Compiler depuis les sources

Prérequis : un JDK 17 ou plus récent (Gradle télécharge automatiquement un JDK 17 si besoin).

```bash
./gradlew build       # → build/libs/lapapeterie_nocraft-1.0.0.jar
./gradlew runClient   # lancer un client de test
```

## 🧩 La suite La Papeterie

La Papeterie est une suite de mods développée par **Bready**, en collaboration avec **Yahiito**. Les projets restent indépendants : leurs dépendances sont indiquées dans chaque dépôt.

| Mod | Auteur | Description |
|---|---|---|
| [La Papeterie - ArchitectureCraft](https://github.com/Bready214/LaPapeterie-ArchitectureCraft) | Bready | Portage 1.20.1 d'ArchitectureCraft : toits, colonnes, arches, fenêtres, escaliers… |
| [La Papeterie - Casino](https://github.com/Bready214/LaPapeterie-Casino) | Bready | Jetons de casino et caisse de change pour MineVegas Casino. |
| [La Papeterie - CinemaTV](https://github.com/Bready214/LaPapeterie-CinemaTV) | Bready | Écrans de cinéma et télévisions avec un OS intégré et un navigateur web. |
| [La Papeterie - ColonyLife](https://github.com/Bready214/LaPapeterie-ColonyLife) | Bready | Citoyens MineColonies vivants : discussions par IA, mémoire, affinité. |
| [La Papeterie - EarthHudFix](https://github.com/Bready214/LaPapeterie-EarthHudFix) | Bready | Masque les lignes de debug d'Earth Platform quand l'écran F3 est fermé. |
| [La Papeterie - Économie](https://github.com/Yahiito/LaPapeterie-Economie) | Yahiito | Euros, comptes bancaires, cartes bancaires avec code, distributeurs. |
| [La Papeterie - Electricity](https://github.com/Bready214/LaPapeterie-Electricity) | Bready | Électricité réaliste : volts, ampères, câbles, générateurs, batteries et machines. |
| [La Papeterie - EssentialsX](https://github.com/Yahiito/LaPapeterie-EssentialsX) | Yahiito | Commandes essentielles (téléportation, admin, chat, modération) avec rôles et permissions. |
| [La Papeterie - FlenixRoads](https://github.com/Bready214/LaPapeterie-FlenixRoads) | Bready | Portage 1.20.1 de FlenixRoads : routes à hauteur variable, peintures au sol, trottoirs. |
| [La Papeterie - MalisisDoors](https://github.com/Bready214/LaPapeterie-MalisisDoors) | Bready | Portage 1.20.1 de MalisisDoors : portes animées et coulissantes, rideaux, digicode… |
| [La Papeterie - MinePhone](https://github.com/Bready214/LaPapeterie-MinePhone) | Bready | Téléphones fonctionnels : carte SIM, appels, messages, photos, store d'applications, MineChats. |
| [La Papeterie - MTR](https://github.com/Yahiito/LaPapeterie-MTR) | Yahiito | Addon Minecraft Transit Railway : rails tout droit et rapides, styles de voie, rames, écrans et annonces de gare. |
| [La Papeterie - NoCraft](https://github.com/Yahiito/LaPapeterie-NoCraft) | Yahiito | Désactivation des recettes de craft en jeu, par recette ou par mod. |
| [La Papeterie - PersoManager](https://github.com/Bready214/LaPapeterie-PersoManager) | Bready | Création et personnalisation du personnage (taille, carrure, tête, couleur, nom RP). |
| [La Papeterie - Qualité](https://github.com/Yahiito/LaPapeterie-Qualite) | Yahiito | Un seul écran pour choisir la qualité des textures de chaque mod, de 16x16 à 512x512. |
| [La Papeterie - Véhicules](https://github.com/Yahiito/LaPapeterie-Vehicules) | Yahiito | Addon Immersive Vehicles : stations-service, radars, avis de contravention, cartes grises. |
| [La Papeterie - WorldGuard](https://github.com/Yahiito/LaPapeterie-WorldGuard) | Yahiito | Régions protégées avec flags, membres et règles pour chaque mod installé. |

## 📄 Crédits et licence

Mod développé par **Yahiito** pour la suite La Papeterie.

© Yahiito — Tous droits réservés.
