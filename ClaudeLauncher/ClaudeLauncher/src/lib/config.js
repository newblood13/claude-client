const { app, safeStorage } = require('electron');
const fs = require('fs');
const path = require('path');

let file;
let data;

function defaults() {
  return {
    ramGb: 4,
    hideWhilePlaying: true,
    fullscreen: false,
    jvmArgs: '',
    gameDir: path.join(app.getPath('appData'), '.claudeclient'),
    javaPath: '',
    account: null,
    mods: {}
  };
}

function load() {
  file = path.join(app.getPath('userData'), 'config.json');
  let saved = {};
  try {
    saved = JSON.parse(fs.readFileSync(file, 'utf8'));
  } catch (_) { /* première utilisation */ }
  data = { ...defaults(), ...saved };
  return data;
}

function get() {
  return data;
}

function save() {
  fs.mkdirSync(path.dirname(file), { recursive: true });
  fs.writeFileSync(file, JSON.stringify(data, null, 2));
}

function patch(p) {
  Object.assign(data, p);
  save();
  return data;
}

/** Le jeton de connexion Microsoft est chiffré avec les outils du système quand c'est possible. */
function encrypt(text) {
  try {
    if (safeStorage.isEncryptionAvailable()) {
      return 'enc:' + safeStorage.encryptString(text).toString('base64');
    }
  } catch (_) { /* on retombe sur le texte brut */ }
  return 'raw:' + text;
}

function decrypt(value) {
  if (!value) return '';
  if (value.startsWith('enc:')) {
    return safeStorage.decryptString(Buffer.from(value.slice(4), 'base64'));
  }
  return value.replace(/^raw:/, '');
}

module.exports = { load, get, save, patch, encrypt, decrypt };
