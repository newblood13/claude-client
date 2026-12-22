const fs = require('fs');
const { spawn } = require('child_process');

function open(target) {
  return new Promise((resolve, reject) => {
    if (process.platform !== 'win32') {
      reject(new Error('Ce lanceur Bedrock nécessite Windows.'));
      return;
    }
    const child = spawn('explorer.exe', [target], { detached: true, stdio: 'ignore' });
    child.once('error', reject);
    child.once('spawn', () => {
      child.unref();
      resolve();
    });
  });
}

/** Importe un fichier .mcaddon ou .mcpack dans Minecraft. */
async function installAddon(file, onStatus) {
  if (!fs.existsSync(file)) throw new Error(`Add-on introuvable : ${file}`);
  onStatus('Importation de l’add-on…');
  await open(file);
}

/** Démarre Minecraft Bedrock. */
async function launchBedrock(onStatus) {
  onStatus('Lancement de Minecraft…');
  await open('minecraft://');
}

module.exports = { installAddon, launchBedrock };
