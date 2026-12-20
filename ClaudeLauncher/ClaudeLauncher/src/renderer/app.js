(() => {
  const $ = (id) => document.getElementById(id);
  const api = window.api;

  let state = null;
  let modsBusy = false;
  let toastTimer = null;

  /* ---------- Outils ---------- */

  function toast(message, ok = false) {
    const el = $('toast');
    el.textContent = message;
    el.className = 'toast' + (ok ? ' ok' : '');
    el.hidden = false;
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => { el.hidden = true; }, 6000);
  }

  function headUrl(account) {
    if (account && account.type === 'microsoft' && account.uuid) {
      return `https://mc-heads.net/avatar/${account.uuid}/64`;
    }
    return '';
  }

  function setAvatar(el, account) {
    const url = headUrl(account);
    el.style.backgroundImage = url ? `url("${url}")` : '';
    el.textContent = '';
    if (!url) {
      // Pas de skin : on affiche l'initiale du pseudo
      el.style.display = 'inline-grid';
      el.style.placeItems = 'center';
      el.style.fontWeight = '800';
      el.style.color = 'var(--accent)';
      el.textContent = account ? account.name.charAt(0).toUpperCase() : '?';
    }
  }

  /* ---------- Navigation ---------- */

  function showPage(name) {
    document.querySelectorAll('.page').forEach((p) => p.classList.toggle('active', p.id === 'page-' + name));
    document.querySelectorAll('.nav').forEach((n) => n.classList.toggle('active', n.dataset.page === name));
    if (name === 'mods') loadMods();
    if (name === 'code') loadCode();
  }
  document.querySelectorAll('.nav').forEach((n) => n.addEventListener('click', () => showPage(n.dataset.page)));

  /* ---------- Fenêtre ---------- */

  $('btn-min').onclick = () => api.win.minimize();
  $('btn-max').onclick = () => api.win.maximize();
  $('btn-close').onclick = () => api.win.close();

  /* ---------- Compte ---------- */

  function renderAccount() {
    const acc = state.account;
    $('side-name').textContent = acc ? acc.name : 'Connexion';
    setAvatar($('side-avatar'), acc);

    $('acc-logged').hidden = !acc;
    $('acc-login').hidden = !!acc;
    if (acc) {
      $('modal-name').textContent = acc.name;
      $('modal-type').textContent = acc.type === 'microsoft' ? 'Compte Microsoft' : 'Mode hors-ligne';
      setAvatar($('modal-avatar'), acc);
    }
  }

  function openModal() { $('modal').hidden = false; }
  function closeModal() { $('modal').hidden = true; }

  $('account-btn').onclick = openModal;
  $('modal-close').onclick = closeModal;
  $('modal').addEventListener('mousedown', (e) => { if (e.target === $('modal')) closeModal(); });

  $('login-ms').onclick = async () => {
    const btn = $('login-ms');
    btn.disabled = true;
    const res = await api.loginMicrosoft();
    btn.disabled = false;
    if (res.ok) {
      state = res.state;
      renderAccount();
      closeModal();
      toast(`Connecté : ${state.account.name}`, true);
    } else {
      toast(res.error);
    }
  };

  $('login-offline').onclick = async () => {
    const res = await api.loginOffline($('offline-name').value);
    if (res.ok) {
      state = res.state;
      renderAccount();
      closeModal();
      toast(`Mode hors-ligne : ${state.account.name}`, true);
    } else {
      toast(res.error);
    }
  };
  $('offline-name').addEventListener('keydown', (e) => { if (e.key === 'Enter') $('login-offline').click(); });

  $('logout').onclick = async () => {
    const res = await api.logout();
    state = res.state;
    renderAccount();
  };

  /* ---------- Jouer ---------- */

  function setPlayState(s) {
    const btn = $('play-btn');
    state.state = s;
    btn.disabled = s !== 'idle';
    btn.textContent = s === 'idle' ? 'JOUER' : s === 'preparing' ? 'PRÉPARATION…' : 'EN JEU';
    if (s === 'idle') setProgress('Prêt à jouer', null, false);
    if (s === 'running') setProgress('Minecraft est lancé', null, false);
  }

  function setProgress(label, pct, busy) {
    $('status-label').textContent = label;
    const fill = $('progress-fill');
    const hasPct = typeof pct === 'number';
    fill.classList.toggle('indeterminate', busy && !hasPct);
    fill.style.width = hasPct ? pct + '%' : busy ? '' : '0';
    $('status-pct').textContent = hasPct ? pct + ' %' : '';
  }

  $('play-btn').onclick = async () => {
    if (!state.account) { openModal(); return; }
    const res = await api.play();
    if (!res.ok) {
      if (res.code === 'NO_ACCOUNT') openModal();
      else toast(res.error);
    }
  };

  api.onGameState((p) => {
    setPlayState(p.state);
    if (p.state === 'idle' && p.exitCode) {
      toast(`Minecraft s'est fermé avec une erreur (code ${p.exitCode}). Ouvre « Journal du lanceur » sur l'accueil.`);
      $('page-home').querySelector('.journal').open = true;
    }
  });

  api.onProgress((p) => {
    if (p.idle) { if (state.state === 'idle') setProgress('Prêt à jouer', null, false); return; }
    setProgress(p.label, p.pct, state.state === 'preparing' || modsBusy);
  });

  const logEl = $('log');
  api.onLog((line) => {
    logEl.textContent += line + '\n';
    if (logEl.textContent.length > 60000) logEl.textContent = logEl.textContent.slice(-40000);
    logEl.scrollTop = logEl.scrollHeight;
  });

  /* ---------- Mods ---------- */

  function renderMods(list) {
    const grid = $('mods-grid');
    grid.textContent = '';
    for (const m of list) {
      const card = document.createElement('div');
      card.className = 'mod' + (m.installed ? ' on' : '');

      const top = document.createElement('div');
      top.className = 'mod-top';
      const name = document.createElement('span');
      name.className = 'mod-name';
      name.textContent = m.name;
      const tag = document.createElement('span');
      tag.className = 'tag';
      tag.textContent = m.tag;
      top.append(name, tag);

      const desc = document.createElement('p');
      desc.className = 'mod-desc';
      desc.textContent = m.desc;

      const btn = document.createElement('button');
      btn.className = 'btn ' + (m.installed ? 'installed' : 'install');
      btn.textContent = m.installed ? '✓ Installé · Retirer' : 'Installer';
      btn.onclick = () => toggleMod(m.slug, btn);

      card.append(top, desc, btn);
      grid.append(card);
    }
  }

  async function loadMods() {
    renderMods(await api.listMods());
  }

  async function toggleMod(slug, btn) {
    if (modsBusy || state.state !== 'idle') {
      toast('Attends la fin de l’opération en cours.');
      return;
    }
    modsBusy = true;
    document.querySelectorAll('.mods-grid .btn').forEach((b) => { b.disabled = true; });
    btn.textContent = 'Un instant…';
    $('mods-status').textContent = 'Installation en cours…';

    const res = await api.toggleMod(slug);
    modsBusy = false;
    $('mods-status').textContent = '';
    if (res.mods) renderMods(res.mods);
    if (!res.ok) toast(res.error);
  }

  /* ---------- Claude Code ---------- */

  async function loadCode() {
    const s = await api.code.status();
    $('code-dir').textContent = s.dir;
    const stateEl = $('code-state');
    stateEl.classList.toggle('ok', s.installed);
    stateEl.textContent = s.installed ? '✓ Claude Code est installé' : "Claude Code n'est pas installé";
    $('code-install').hidden = s.installed || !s.windows;
    $('code-open').hidden = !s.installed;
    $('code-note').textContent = !s.windows
      ? "L'installation en un clic n'est disponible que sur Windows."
      : s.installed
        ? 'Un terminal va s’ouvrir dans ton dossier de travail.'
        : 'Une fenêtre d’installation va s’ouvrir. Quand elle a fini, reviens ici et clique sur « Ouvrir ».';
  }

  $('code-install').onclick = async () => {
    const res = await api.code.install();
    if (!res.ok) toast(res.error);
    else toast("Installation lancée dans une nouvelle fenêtre. Reviens ici quand elle est terminée.", true);
  };
  $('code-open').onclick = async () => {
    const res = await api.code.open();
    if (!res.ok) toast(res.error);
  };
  $('code-choose').onclick = async () => {
    const res = await api.code.chooseFolder();
    $('code-dir').textContent = res.dir;
  };
  $('code-reveal').onclick = () => api.code.reveal();

  /* ---------- Réglages ---------- */

  function renderSettings() {
    const s = state.settings;
    const ram = $('ram');
    ram.max = String(state.totalRamGb);
    ram.value = String(s.ramGb);
    $('ram-val').textContent = s.ramGb + ' Go';
    $('hide').checked = s.hideWhilePlaying;
    $('fullscreen').checked = s.fullscreen;
    $('gamedir').textContent = s.gameDir;
    $('java').value = s.javaPath || '';
    $('jvm').value = s.jvmArgs || '';
    $('mc-version').textContent = state.gameVersion;
    $('app-version').textContent = 'v' + state.version;
  }

  async function save(patch) {
    const next = await api.setSettings(patch);
    state.settings = next.settings;
    $('gamedir').textContent = next.settings.gameDir;
  }

  $('ram').addEventListener('input', () => { $('ram-val').textContent = $('ram').value + ' Go'; });
  $('ram').addEventListener('change', () => save({ ramGb: Number($('ram').value) }));
  $('hide').addEventListener('change', () => save({ hideWhilePlaying: $('hide').checked }));
  $('fullscreen').addEventListener('change', () => save({ fullscreen: $('fullscreen').checked }));
  $('java').addEventListener('change', () => save({ javaPath: $('java').value }));
  $('jvm').addEventListener('change', () => save({ jvmArgs: $('jvm').value }));
  $('open-dir').onclick = () => api.openGameFolder();
  $('choose-dir').onclick = async () => {
    const next = await api.chooseGameFolder();
    state = next;
    renderSettings();
  };

  /* ---------- Démarrage ---------- */

  async function init() {
    state = await api.state();
    renderAccount();
    renderSettings();
    setPlayState(state.state);
    if (!state.account) setTimeout(openModal, 350);
  }
  init();
})();
