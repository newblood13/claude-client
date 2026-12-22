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

/** Démarre Minecraft Bedrock (déjà installé sur le PC). */
async function launchBedrock(onStatus) {
  onStatus('Lancement de Minecraft…');
  await open('minecraft://');
}

module.exports = { launchBedrock };
