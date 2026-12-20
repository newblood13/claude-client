const { app } = require('electron');
const fs = require('fs');
const path = require('path');
const { execFile } = require('child_process');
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
    if (!entry.isDirectory() || entry.name.startsWith('_')) continue;
    const candidate = path.join(dir, entry.name, 'bin', BIN);
    if (fs.existsSync(candidate)) return candidate;
  }
  return null;
}

function isZip(file) {
  const fd = fs.openSync(file, 'r');
  try {
    const buf = Buffer.alloc(4);
    fs.readSync(fd, buf, 0, 4, 0);
    return buf[0] === 0x50 && buf[1] === 0x4b; // "PK"
  } finally {
    fs.closeSync(fd);
  }
}

/** Décompresse avec « tar » (intégré à Windows 10/11), sinon avec la bibliothèque JS. */
async function unzip(zip, dest) {
  fs.mkdirSync(dest, { recursive: true });
  try {
    await new Promise((resolve, reject) =>
      execFile('tar', ['-xf', zip, '-C', dest], { windowsHide: true }, (err) => (err ? reject(err) : resolve()))
    );
  } catch (_) {
    await extract(zip, { dir: dest });
  }
}

async function installJava(dir, onStatus, onProgress) {
  const url = `https://api.adoptium.net/v3/binary/latest/${JAVA_MAJOR}/ga/windows/x64/jre/hotspot/normal/eclipse`;
  const zip = path.join(dir, 'java.zip');
  const tmp = path.join(dir, '_extract');

  fs.rmSync(tmp, { recursive: true, force: true });
  fs.rmSync(zip, { force: true });

  onStatus(`Téléchargement de Java ${JAVA_MAJOR}…`);
  await download(url, zip, (r, t) => onProgress(`Téléchargement de Java ${JAVA_MAJOR}`, r, t));
  if (!isZip(zip)) throw new Error('Le fichier Java téléchargé est invalide.');

  onStatus(`Installation de Java ${JAVA_MAJOR}…`);
  await unzip(zip, tmp);

  // On déplace le dossier extrait seulement quand tout s'est bien passé.
  const folder = fs.readdirSync(tmp, { withFileTypes: true }).find((e) => e.isDirectory());
  if (!folder) throw new Error("L'archive Java est vide.");
  fs.renameSync(path.join(tmp, folder.name), path.join(dir, folder.name));

  fs.rmSync(tmp, { recursive: true, force: true });
  fs.rmSync(zip, { force: true });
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

  fs.mkdirSync(dir, { recursive: true });
  try {
    await installJava(dir, onStatus, onProgress);
  } catch (first) {
    onStatus('Nouvelle tentative pour Java…');
    try {
      await installJava(dir, onStatus, onProgress);
    } catch (second) {
      throw new Error(`Impossible d'installer Java : ${second.message}`);
    }
  }

  const installed = findJava(dir);
  if (!installed) throw new Error("L'installation de Java a échoué.");
  return installed;
}

module.exports = { ensureJava };
