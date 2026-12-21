// Réglages principaux du launcher. Change ici si ton dépôt GitHub change.
module.exports = {
  APP_NAME: 'Claude Client',
  GAME_VERSION: '1.21.1',
  JAVA_MAJOR: 21,

  // Le mod Claude Client est publié par GitHub Actions dans la release "latest" de ton dépôt.
  MOD_URL: 'https://github.com/newblood13/claude-client/releases/download/latest/claude-client.jar',
  MOD_FILE: 'claude-client.jar',

  FABRIC_API_PROJECT_ID: 'P7dR8mSH',
  USER_AGENT: 'ClaudeClientLauncher/1.0 (github.com/newblood13/claude-client)',

  // Mods optionnels proposés dans l'onglet "Mods" (slugs Modrinth).
  CURATED_MODS: [
    { slug: 'sodium', name: 'Sodium', tag: 'Performance', desc: "Moteur de rendu optimisé : beaucoup plus de FPS." },
    { slug: 'lithium', name: 'Lithium', tag: 'Performance', desc: "Optimise la logique du jeu (mobs, chunks, redstone)." },
    { slug: 'ferrite-core', name: 'FerriteCore', tag: 'Performance', desc: "Réduit fortement la mémoire utilisée par le jeu." },
    { slug: 'entityculling', name: 'Entity Culling', tag: 'Performance', desc: "Ne dessine pas ce que tu ne peux pas voir." },
    { slug: 'dynamic-fps', name: 'Dynamic FPS', tag: 'Performance', desc: "Baisse les FPS quand la fenêtre est en arrière-plan." },
    { slug: 'iris', name: 'Iris Shaders', tag: 'Visuel', desc: "Support des shaders (installe aussi Sodium)." },
    { slug: 'modmenu', name: 'Mod Menu', tag: 'Utilitaire', desc: "Liste et configure tes mods depuis le jeu." },
    { slug: 'moreculling', name: 'MoreCulling', tag: 'Performance', desc: "Ne dessine pas les faces et blocs invisibles : plus de FPS." },
    { slug: 'placeholder-api', name: 'Text Placeholder API', tag: 'Bibliothèque', desc: "Bibliothèque de texte dynamique utilisée par d'autres mods." },
    { slug: 'cloth-config', name: 'Cloth Config API', tag: 'Bibliothèque', desc: "Bibliothèque d'écrans de réglages (installée automatiquement si un mod en a besoin)." },
    { slug: 'appleskin', name: 'AppleSkin', tag: 'Utilitaire', desc: "Affiche la faim et la saturation sur la barre de vie." }
  ]
};
