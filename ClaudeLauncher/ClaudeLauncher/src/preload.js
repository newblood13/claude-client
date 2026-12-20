const { contextBridge, ipcRenderer } = require('electron');

const invoke = (channel, ...args) => ipcRenderer.invoke(channel, ...args);
const on = (channel, cb) => {
  const handler = (_event, payload) => cb(payload);
  ipcRenderer.on(channel, handler);
  return () => ipcRenderer.removeListener(channel, handler);
};

contextBridge.exposeInMainWorld('api', {
  state: () => invoke('state:get'),
  play: () => invoke('play'),
  setSettings: (patch) => invoke('settings:set', patch),

  loginMicrosoft: () => invoke('account:microsoft'),
  loginOffline: (name) => invoke('account:offline', name),
  logout: () => invoke('account:logout'),

  listMods: () => invoke('mods:list'),
  toggleMod: (slug) => invoke('mods:toggle', slug),

  code: {
    status: () => invoke('code:status'),
    install: () => invoke('code:install'),
    open: () => invoke('code:open'),
    chooseFolder: () => invoke('code:folder'),
    reveal: () => invoke('code:reveal')
  },

  openGameFolder: () => invoke('folder:open'),
  chooseGameFolder: () => invoke('folder:choose'),

  win: {
    minimize: () => invoke('win:minimize'),
    maximize: () => invoke('win:maximize'),
    close: () => invoke('win:close')
  },

  onLog: (cb) => on('log', cb),
  onProgress: (cb) => on('progress', cb),
  onGameState: (cb) => on('game-state', cb)
});
