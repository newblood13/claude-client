# Claude Client Launcher

Launcher Windows (Electron) pour Claude Client.

- Connexion **Microsoft** (ou mode hors-ligne pour le solo)
- Télécharge **Java 21**, installe **Fabric** et **Fabric API** tout seul
- Met à jour le mod **Claude Client** à chaque lancement
- Onglet **Mods** : Sodium, Lithium, Iris, etc. en un clic (dépendances comprises)
- Onglet **Claude Code** : installation et ouverture dans un terminal
- Réglages : mémoire, plein écran, dossier du jeu, arguments JVM

## Compiler

Tout est automatique avec GitHub Actions (voir `.github/workflows/build.yml` à la racine du dépôt).
À chaque envoi de fichiers, GitHub produit `Claude-Client-Setup.exe` et `claude-client.jar`
dans la release « latest ».

En local (Node 20+) :

```
npm install
npm start        # lance le launcher
npm run dist     # construit l'installeur dans dist/
```

## Où changer le dépôt GitHub

`src/lib/constants.js` : `MOD_URL` pointe vers `newblood13/claude-client`.
