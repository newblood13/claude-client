# Claude Client

Un client Minecraft (mod Fabric, **1.21.1**) avec modules HUD, menu de configuration et éditeur de HUD.
Tout le code est original.

## Modules

| Module | Description |
|---|---|
| FPS | Images par seconde |
| CPS | Clics par seconde (gauche / droit) |
| Ping | Latence en ms |
| Coordonnees | X / Y / Z |
| Keystrokes | WASD + boutons de souris avec CPS |
| Armure | Armure équipée + durabilité |
| Zoom | Maintiens **C** pour zoomer (fluide) |
| Fullbright | Vision nocturne permanente |
| AutoSprint | Sprint automatique |

## Utilisation en jeu

- **Shift droit** : ouvre le menu Claude Client (activer/désactiver les modules)
- Bouton **Éditer le HUD** : glisse les modules où tu veux
- Les touches (menu, zoom) se changent dans Options > Contrôles > Claude Client
- La config est sauvegardée dans `.minecraft/config/claudeclient.json`

## Compiler

Prérequis : **Java 21** et **Gradle 8.10+** (ou le wrapper Gradle de l'[exemple de mod Fabric](https://github.com/FabricMC/fabric-example-mod), à copier dans ce dossier : `gradlew`, `gradlew.bat`, `gradle/`).

```
gradle build
```

Le mod est généré dans `build/libs/claude-client-1.0.0.jar`.
Mets-le dans `.minecraft/mods/` avec **Fabric Loader 0.16+** et **Fabric API** pour 1.21.1.

Pour tester directement depuis le projet : `gradle runClient`.

## Structure

```
src/main/java/com/claudeclient/
  ClaudeClient.java        point d'entrée, touches, boucle HUD
  ConfigManager.java       sauvegarde JSON
  module/                  système de modules (Module, TextModule, ModuleManager...)
  module/modules/          les modules
  gui/                     menu + éditeur de HUD
  mixin/                   zoom (FOV) + marque sur l'écran titre
```

## Ajouter un module

1. Crée une classe qui étend `Module` (ou `TextModule` pour une ligne de texte)
2. Ajoute-la dans `ModuleManager.init()`

Il apparaît automatiquement dans le menu et dans la config.
