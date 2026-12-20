const fs = require('fs');
const path = require('path');
const { Readable } = require('stream');
const { pipeline } = require('stream/promises');
const { USER_AGENT } = require('./constants');

async function fetchJson(url) {
  const res = await fetch(url, { headers: { 'User-Agent': USER_AGENT, Accept: 'application/json' } });
  if (!res.ok) throw new Error(`HTTP ${res.status} sur ${url}`);
  return res.json();
}

/** Télécharge un fichier (avec reprise propre : écrit dans .part puis renomme). */
async function download(url, dest, onProgress) {
  fs.mkdirSync(path.dirname(dest), { recursive: true });
  const res = await fetch(url, { headers: { 'User-Agent': USER_AGENT }, redirect: 'follow' });
  if (!res.ok) throw new Error(`HTTP ${res.status} sur ${url}`);

  const total = Number(res.headers.get('content-length')) || 0;
  let received = 0;
  const tmp = dest + '.part';

  const body = Readable.fromWeb(res.body);
  body.on('data', (chunk) => {
    received += chunk.length;
    if (onProgress) onProgress(received, total);
  });
  await pipeline(body, fs.createWriteStream(tmp));
  fs.renameSync(tmp, dest);
}

/** Message lisible pour l'utilisateur à partir d'une erreur technique. */
function friendly(err) {
  const msg = String((err && err.message) || err || 'Erreur inconnue');
  if (/fetch failed|ENOTFOUND|ECONNRESET|ETIMEDOUT|EAI_AGAIN|network/i.test(msg)) {
    return "Impossible de joindre Internet. Vérifie ta connexion et réessaie.";
  }
  return msg;
}

module.exports = { fetchJson, download, friendly };
