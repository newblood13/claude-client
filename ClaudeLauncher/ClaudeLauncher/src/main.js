const { app, BrowserWindow, ipcMain, dialog, shell } = require('electron');
const path = require('path');
const fs = require('fs');
const os = require('os');
const crypto = require('crypto');
const { spawn, execFile } = require('child_process');
const { Client, Authenticator } = require('minecraft-launcher-core');
const { Auth } = require('msmc');

const config = require('./lib/config');
const mods = require('./lib/mods');
const { ensureJava } = require('./lib/java');
const { ensureFabric } = require('./lib/fabric');
const { friendly } = require('./lib/util');
const { GAME_VERSION, CURATED_MODS } = require('./lib/constants');

let win = null;
let busy = false;        // préparation, jeu ou installation de mod en cours
let gameState = 'idle';  // idle | preparing | running

/* ---------- Communication vers l'interface ---------- */

function emit(channel, payload) {
  if (win && !win.isDestroyed()) win.webContents.send(channel, payload);
}

// On masque le jeton d'accès si le lanceur l'écrit dans ses messages de debug.
const clean = (text) =>
  String(text).replace(/\r?\n$/, '').replace(/(--accessToken\s+)\S+/g, '$1***');

const log = (line) => emit('log', clean(line));
const status = (label) => emit('progress', { label, pct: null });
const progress = (label, received, total) =>
  emit('progress', { label, pct: total ? Math.min(100, Math.round((received / total) * 100)) : null });

function setState(state, extra = {}) {
  gameState = state;
  emit('game-state', { state, ...extra });
}

function publicState() {
  const c = config.get();
  return {
    version: app.getVersion(),
    gameVersion: GAME_VERSION,
    state: gameState,
    totalRamGb: Math.max(2, Math.floor(os.totalmem() / 1024 ** 3)),
    settings: {
      ramGb: c.ramGb,
      hideWhilePlaying: c.hideWhilePlaying,
      fullscreen: c.fullscreen,
      jvmArgs: c.jvmArgs,
      gameDir: c.gameDir,
      javaPath: c.javaPath
    },
    account: c.account
      ? { type: c.account.type, name: c.account.name, uuid: c.account.uuid || null }
      : null
  };
}

function modsContext() {
  return mods.makeContext(config.get(), GAME_VERSION, { status, progress, log, save: config.save });
}

/* ---------- Comptes ---------- */

function authError(err) {
  const msg = String((err && err.message) || err || '');
  if (/closed|cancel/i.test(msg)) return 'Connexion annulée.';
  return friendly(err);
}

async function resolveAuth() {
  const acc = config.get().account;
  if (!acc) throw new Error('Aucun compte connecté.');

  if (acc.type === 'offline') {
    return Authenticator.getAuth(acc.name);
  }

  const authManager = new Auth('select_account');
  const xbox = await authManager.refresh(config.decrypt(acc.refresh));
  const token = await xbox.getMinecraft();
  acc.refresh = config.encrypt(xbox.save());
  config.save();
  return token.mclc();
}

/* ---------- Lancement du jeu ---------- */

async function play() {
  if (busy) return { ok: false, error: 'Une opération est déjà en cours.' };

  const cfg = config.get();
  if (!cfg.account) return { ok: false, code: 'NO_ACCOUNT', error: 'Connecte-toi pour jouer.' };

  busy = true;
  setState('preparing');

  try {
    const root = cfg.gameDir;
    fs.mkdirSync(path.join(root, 'mods'), { recursive: true });

    status('Connexion à ton compte…');
    const authorization = await resolveAuth();

    const javaPath = await ensureJava(cfg, status, progress);
    const fabricId = await ensureFabric(root, GAME_VERSION, status);

    const ctx = modsContext();
    await mods.ensureFabricApi(ctx);
    await mods.ensureClientMod(ctx);

    status('Lancement de Minecraft…');

    const opts = {
      authorization,
      root,
      javaPath,
      version: { number: GAME_VERSION, type: 'release', custom: fabricId },
      memory: { max: `${cfg.ramGb}G`, min: `${Math.min(2, cfg.ramGb)}G` },
      overrides: { detached: false }
    };
    if (cfg.fullscreen) opts.window = { fullscreen: true };
    const extra = cfg.jvmArgs.trim();
    if (extra) opts.customArgs = extra.split(/\s+/);

    const launcher = new Client();
    let started = false;

    launcher.on('debug', (m) => log(m));
    launcher.on('data', (m) => {
      log(m);
      if (!started) {
        started = true;
        setState('running');
        if (cfg.hideWhilePlaying && win && !win.isDestroyed()) win.hide();
      }
    });
    launcher.on('progress', (e) => {
      if (e && e.total) progress(`Téléchargement (${e.type})`, e.task, e.total);
    });
    launcher.on('close', (code) => {
      busy = false;
      setState('idle', { exitCode: code });
      if (win && !win.isDestroyed()) {
        if (!win.isVisible()) win.show();
        if (code) win.focus();
      }
    });

    const proc = await launcher.launch(opts);
    if (!proc) throw new Error('Le lancement de Minecraft a échoué (voir le journal).');
    return { ok: true };
  } catch (err) {
    busy = false;
    setState('idle');
    log('ERREUR : ' + ((err && err.message) || err));
    return { ok: false, error: friendly(err) };
  }
}

/* ---------- Claude Code ---------- */

function claudeCommand() {
  // Cherche d'abord dans le PATH, puis à l'emplacement de l'installeur officiel.
  return new Promise((resolve) => {
    const finder = process.platform === 'win32' ? 'where' : 'which';
    execFile(finder, ['claude'], (err, stdout) => {
      if (!err && stdout.trim()) return resolve('claude');
      const exe = process.platform === 'win32' ? 'claude.exe' : 'claude';
      const local = path.join(os.homedir(), '.local', 'bin', exe);
      resolve(fs.existsSync(local) ? local : null);
    });
  });
}

function codeDir() {
  const c = config.get();
  if (!c.codeDir) config.patch({ codeDir: path.join(app.getPath('documents'), 'Claude Code') });
  fs.mkdirSync(config.get().codeDir, { recursive: true });
  return config.get().codeDir;
}

function openTerminal(title, args, cwd) {
  if (process.platform !== 'win32') {
    throw new Error("L'ouverture du terminal n'est gérée que sur Windows.");
  }
  const child = spawn('cmd.exe', ['/c', 'start', title, ...args], { cwd, detached: true, stdio: 'ignore' });
  child.on('error', (e) => log('Terminal : ' + e.message));
  child.unref();
}

/* ---------- Fenêtre ---------- */

function createWindow() {
  win = new BrowserWindow({
    width: 1100,
    height: 700,
    minWidth: 980,
    minHeight: 640,
    frame: false,
    backgroundColor: '#0f0e0d',
    title: 'Claude Client',
    icon: path.join(__dirname, 'renderer', 'assets', 'icon.png'),
    webPreferences: {
      preload: path.join(__dirname, 'preload.js'),
      contextIsolation: true,
      nodeIntegration: false,
      sandbox: true
    }
  });
  win.removeMenu();
  win.webContents.setWindowOpenHandler(() => ({ action: 'deny' }));
  win.loadFile(path.join(__dirname, 'renderer', 'index.html'));
}

/* ---------- IPC ---------- */

function registerIpc() {
  ipcMain.handle('state:get', () => publicState());
  ipcMain.handle('play', () => play());

  ipcMain.handle('settings:set', (_e, patch = {}) => {
    const clean = {};
    if (typeof patch.ramGb === 'number') {
      clean.ramGb = Math.max(1, Math.min(Math.floor(patch.ramGb), publicState().totalRamGb));
    }
    if (typeof patch.hideWhilePlaying === 'boolean') clean.hideWhilePlaying = patch.hideWhilePlaying;
    if (typeof patch.fullscreen === 'boolean') clean.fullscreen = patch.fullscreen;
    if (typeof patch.jvmArgs === 'string') clean.jvmArgs = patch.jvmArgs.slice(0, 500);
    if (typeof patch.javaPath === 'string') clean.javaPath = patch.javaPath.trim();
    config.patch(clean);
    return publicState();
  });

  /* Comptes */
  ipcMain.handle('account:microsoft', async () => {
    if (busy) return { ok: false, error: 'Une opération est en cours.' };
    try {
      const authManager = new Auth('select_account');
      const xbox = await authManager.launch('electron');
      const token = await xbox.getMinecraft();
      config.patch({
        account: {
          type: 'microsoft',
          name: token.profile.name,
          uuid: token.profile.id,
          refresh: config.encrypt(xbox.save())
        }
      });
      return { ok: true, state: publicState() };
    } catch (err) {
      return { ok: false, error: authError(err) };
    }
  });

  ipcMain.handle('account:offline', (_e, name) => {
    const pseudo = String(name || '').trim();
    if (!/^[A-Za-z0-9_]{3,16}$/.test(pseudo)) {
      return { ok: false, error: 'Pseudo invalide : 3 à 16 caractères (lettres, chiffres, _).' };
    }
    const uuid = crypto.createHash('md5').update('OfflinePlayer:' + pseudo).digest('hex');
    config.patch({ account: { type: 'offline', name: pseudo, uuid } });
    return { ok: true, state: publicState() };
  });

  ipcMain.handle('account:logout', () => {
    config.patch({ account: null });
    return { ok: true, state: publicState() };
  });

  /* Mods */
  ipcMain.handle('mods:list', () => mods.list(modsContext()));

  ipcMain.handle('mods:toggle', async (_e, slug) => {
    if (busy) return { ok: false, error: 'Une opération est déjà en cours.' };
    if (!CURATED_MODS.some((m) => m.slug === slug)) return { ok: false, error: 'Mod inconnu.' };

    busy = true;
    const ctx = modsContext();
    try {
      if (mods.isInstalled(ctx.cfg, slug)) mods.uninstall(ctx, slug);
      else await mods.install(ctx, slug);
      return { ok: true, mods: mods.list(ctx) };
    } catch (err) {
      mods.prune(ctx);
      return { ok: false, error: friendly(err), mods: mods.list(ctx) };
    } finally {
      busy = false;
      emit('progress', { label: '', pct: null, idle: true });
    }
  });

  /* Dossier du jeu */
  ipcMain.handle('folder:open', async () => {
    const dir = config.get().gameDir;
    fs.mkdirSync(dir, { recursive: true });
    await shell.openPath(dir);
    return true;
  });

  ipcMain.handle('folder:choose', async () => {
    const res = await dialog.showOpenDialog(win, { properties: ['openDirectory', 'createDirectory'] });
    if (!res.canceled && res.filePaths[0]) config.patch({ gameDir: res.filePaths[0] });
    return publicState();
  });

  /* Claude Code */
  ipcMain.handle('code:status', async () => ({
    installed: !!(await claudeCommand()),
    dir: codeDir(),
    windows: process.platform === 'win32'
  }));

  ipcMain.handle('code:install', () => {
    try {
      openTerminal('Installation de Claude Code', [
        'powershell.exe', '-NoExit', '-Command', 'irm https://claude.ai/install.ps1 | iex'
      ], codeDir());
      return { ok: true };
    } catch (err) {
      return { ok: false, error: friendly(err) };
    }
  });

  ipcMain.handle('code:open', async () => {
    const cmd = await claudeCommand();
    if (!cmd) return { ok: false, error: "Claude Code n'est pas encore installé." };
    try {
      openTerminal('Claude Code', ['cmd.exe', '/k', cmd], codeDir());
      return { ok: true };
    } catch (err) {
      return { ok: false, error: friendly(err) };
    }
  });

  ipcMain.handle('code:folder', async () => {
    const res = await dialog.showOpenDialog(win, { properties: ['openDirectory', 'createDirectory'] });
    if (!res.canceled && res.filePaths[0]) config.patch({ codeDir: res.filePaths[0] });
    return { dir: codeDir() };
  });

  ipcMain.handle('code:reveal', async () => {
    await shell.openPath(codeDir());
    return true;
  });

  /* Boutons de la fenêtre */
  ipcMain.handle('win:minimize', () => win && win.minimize());
  ipcMain.handle('win:maximize', () => {
    if (!win) return;
    if (win.isMaximized()) win.unmaximize(); else win.maximize();
  });
  ipcMain.handle('win:close', () => win && win.close());
}

/* ---------- Démarrage ---------- */

if (!app.requestSingleInstanceLock()) {
  app.quit();
} else {
  app.on('second-instance', () => {
    if (!win) return;
    if (win.isMinimized()) win.restore();
    win.show();
    win.focus();
  });

  app.whenReady().then(() => {
    config.load();
    registerIpc();
    createWindow();
  });

  app.on('window-all-closed', () => app.quit());
}
