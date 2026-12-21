# Claude Client

Un client Minecraft (mod Fabric, **1.21.1**) avec modules HUD, menu en jeu et éditeur de HUD.
Tout le code est original.

## Modules (30)

**HUD** : FPS, CPS, Ping, Coordonnées, Direction, Horloge, Mémoire, Vitesse, Jour, Serveur, Temps de jeu,
Faim, Reach, Combo, Biome, Lumière, Date, Joueurs, Keystrokes, Armure, Potions, Objet en main, Compteur d'objets.
**Visuel** : Zoom, Fullbright, Heure du jeu, Météo, Viseur, Liste Tab.
**Utilitaires** : Sprint auto.

Chaque module a ses options. La page **Options** (menu, en bas de la barre latérale) règle le thème (7 couleurs),
l'opacité des fonds, le branding de l'écran titre, etc.

## En jeu

- **Shift droit** : ouvre le menu Claude Client (aussi via le bouton en haut à droite de l'écran titre et du menu pause)
- Catégories à gauche, recherche en haut, **clic** sur une carte pour activer/désactiver, **Options >** pour les réglages
- **Editer le HUD** : glisse les modules, **molette** sur un module pour changer sa taille
- **C** : zoom. Les touches se changent dans Options > Contrôles > Claude Client
- Config : `config/claudeclient.json`

## Compiler

Avec GitHub Actions (voir `.github/workflows/build.yml`) ou en local : Java 21 + `gradle build`.
Le mod est généré dans `build/libs/`.

## Ajouter un module

1. Crée une classe qui étend `Module` (ou `TextModule` pour une ligne de texte)
2. Ajoute des options avec `addBool`, `addNumber`, `addChoice`
3. Ajoute-la dans `ModuleManager.init()`

Elle apparaît automatiquement dans le menu et dans la config.
