const fs = require('fs');
const path = require('path');
const { fetchJson } = require('./util');

const META = 'https://meta.fabricmc.net/v2/versions/loader';

function findInstalled(root, mc) {
  const dir = path.join(root, 'versions');
  if (!fs.existsSync(dir)) return null;
  const found = fs.readdirSync(dir).filter((n) => n.startsWith('fabric-loader-') && n.endsWith('-' + mc));
  return found.length ? found[found.length - 1] : null;
}

/**
 * Prépare le profil Fabric Loader pour la version de Minecraft donnée.
 * Renvoie l'identifiant de version à passer au lanceur.
 */
async function ensureFabric(root, mc, onStatus) {
  onStatus('Vérification de Fabric…');

  let loaders;
  try {
    loaders = await fetchJson(`${META}/${mc}`);
  } catch (err) {
    const existing = findInstalled(root, mc);
    if (existing) return existing; // hors-ligne : on utilise ce qui est déjà installé
    throw err;
  }

  const entry = loaders.find((l) => l.loader && l.loader.stable) || loaders[0];
  if (!entry) throw new Error(`Aucun Fabric Loader disponible pour Minecraft ${mc}.`);

  const loaderVersion = entry.loader.version;
  const id = `fabric-loader-${loaderVersion}-${mc}`;
  const file = path.join(root, 'versions', id, `${id}.json`);

  if (!fs.existsSync(file)) {
    onStatus(`Installation de Fabric Loader ${loaderVersion}…`);
    const profile = await fetchJson(`${META}/${mc}/${loaderVersion}/profile/json`);
    fs.mkdirSync(path.dirname(file), { recursive: true });
    fs.writeFileSync(file, JSON.stringify(profile, null, 2));
  }
  return id;
}

module.exports = { ensureFabric };
