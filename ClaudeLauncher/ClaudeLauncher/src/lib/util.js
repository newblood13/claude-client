const fs = require('fs');
const path = require('path');
const { once } = require('events');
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

  // Lecture manuelle du flux : on attend que le disque ait fini d'écrire avant de lire la suite.
  const out = fs.createWriteStream(tmp);
  const reader = res.body.getReader();
  try {
    for (;;) {
      const { done, value } = await reader.read();
      if (done) break;
      received += value.length;
      if (!out.write(value)) await once(out, 'drain');
      if (onProgress) onProgress(received, total);
    }
    await new Promise((resolve, reject) => {
      out.once('error', reject);
      out.end(resolve);
    });
    if (!out.closed) await once(out, 'close');
    if (total && received !== total) {
      throw new Error(`Téléchargement incomplet (${received} sur ${total} octets).`);
    }
  } catch (err) {
    out.destroy();
    fs.rmSync(tmp, { force: true });
    throw err;
  }
  fs.rmSync(dest, { force: true });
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
