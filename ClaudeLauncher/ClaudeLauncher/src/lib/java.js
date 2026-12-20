const { app } = require('electron');
const fs = require('fs');
const path = require('path');
const extract = require('extract-zip');
const { download } = require('./util');
const { JAVA_MAJOR } = require('./constants');

const BIN = process.platform === 'win32' ? 'javaw.exe' : 'java';

function runtimeDir() {
  return path.join(app.getPath('userData'), 'runtime');
}

function findJava(dir) {
  if (!fs.existsSync(dir)) return null;
  for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
    if (!entry.isDirectory()) continue;
    const candidate = path.join(dir, entry.name, 'bin', BIN);
    if (fs.existsSync(candidate)) return candidate;
  }
  return null;
}

/**
 * Renvoie le chemin d'un Java 21. Télécharge Temurin (Adoptium) si besoin.
 * Le téléchargement automatique est géré sur Windows ; ailleurs, indique ton Java dans les paramètres.
 */
async function ensureJava(cfg, onStatus, onProgress) {
  if (cfg.javaPath && fs.existsSync(cfg.javaPath)) return cfg.javaPath;

  const dir = runtimeDir();
  const existing = findJava(dir);
  if (existing) return existing;

  if (process.platform !== 'win32') {
    throw new Error(`Indique le chemin de Java ${JAVA_MAJOR} dans les paramètres (le téléchargement automatique n'est géré que sur Windows).`);
  }

  onStatus(`Téléchargement de Java ${JAVA_MAJOR}…`);
  const url = `https://api.adoptium.net/v3/binary/latest/${JAVA_MAJOR}/ga/windows/x64/jre/hotspot/normal/eclipse`;
  const zip = path.join(dir, 'java.zip');
  await download(url, zip, (r, t) => onProgress(`Téléchargement de Java ${JAVA_MAJOR}`, r, t));

  onStatus(`Installation de Java ${JAVA_MAJOR}…`);
  await extract(zip, { dir });
  fs.rmSync(zip, { force: true });

  const installed = findJava(dir);
  if (!installed) throw new Error("L'installation de Java a échoué.");
  return installed;
}

module.exports = { ensureJava };
