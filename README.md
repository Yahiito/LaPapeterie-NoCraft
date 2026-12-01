# La Papeterie - NoCraft

Mod Forge **1.20.1** (Forge 47) de la suite *La Papeterie* : les admins désactivent des recettes de craft directement en jeu, sans redémarrer le serveur.

## Utilisation

1. Être admin (permission 2 / opérateur).
2. Taper `/nocraft` : l'écran de gestion s'ouvre.
3. Dans l'écran :
   - Les recettes sont **regroupées par mod**. Clique sur l'en-tête d'un mod pour **ouvrir / fermer** sa section (boutons *Tout ouvrir* / *Tout fermer* en haut).
   - Chaque recette a une **case** (icône de l'objet produit + nom) : **cochée = autorisée**, décochée = désactivée (nom en rouge).
   - Le bouton vert/rouge à droite de chaque en-tête **désactive le mod entier** (toutes ses recettes, y compris celles ajoutées plus tard par une mise à jour du mod).
   - La **barre de recherche** filtre par nom d'objet, identifiant de recette ou nom de mod.

Les changements sont **immédiats** pour tous les joueurs connectés : établi, inventaire, livre de recettes et **JEI** (les recettes désactivées disparaissent de JEI).

## Fonctionnement

- Les choix sont sauvegardés dans le monde : `world/data/lapapeterie_nocraft.dat`.
- Côté serveur, les recettes désactivées sont retirées du gestionnaire de recettes, puis la liste à jour est renvoyée aux clients. Elles ne peuvent donc plus être fabriquées nulle part (établi, inventaire, et les machines de mods qui utilisent les recettes de craft vanilla).
- Après un `/reload`, le filtre est réappliqué automatiquement.
- Seules les recettes de type **craft** (établi / inventaire) sont concernées ; fours, tailleur de pierre, etc. ne sont pas touchés.
- Le mod doit être installé **sur le serveur et sur les clients** (l'écran est côté client).
- La modification est revérifiée côté serveur : un joueur non admin ne peut ni ouvrir l'écran ni changer quoi que ce soit.

## Compilation

```
./gradlew build
```

Le jar se trouve dans `build/libs/`. Java 17 est téléchargé automatiquement si besoin.
