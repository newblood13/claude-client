const fs = require('fs');
const path = require('path');
const { fetchJson, download } = require('./util');
const { FABRIC_API_PROJECT_ID, MOD_URL, MOD_FILE, CURATED_MODS } = require('./constants');

const MODRINTH = 'https://api.modrinth.com/v2';

function makeContext(cfg, mc, hooks) {
  return {
    cfg,
    mc,
    modsDir: path.join(cfg.gameDir, 'mods'),
    status: hooks.status,
    progress: hooks.progress,
    log: hooks.log,
    save: hooks.save
  };
}

async function latestVersion(ref, mc) {
  const qs = new URLSearchParams({
    loaders: JSON.stringify(['fabric']),
    game_versions: JSON.stringify([mc])
  });
  const versions = await fetchJson(`${MODRINTH}/project/${ref}/version?${qs}`);
  return versions.find((v) => v.version_type === 'release') || versions[0] || null;
}

function primaryFile(version) {
  return version.files.find((f) => f.primary) || version.files[0];
}

/* ---------- Fabric API + mod Claude Client (toujours présents) ---------- */

async function ensureFabricApi(ctx) {
  ctx.status('Vérification de Fabric API…');
  fs.mkdirSync(ctx.modsDir, { recursive: true });
  const has = () => fs.readdirSync(ctx.modsDir).some((n) => /^fabric-api-.*\.jar$/.test(n));

  let version;
  try {
    version = await latestVersion('fabric-api', ctx.mc);
  } catch (err) {
    if (has()) return; // hors-ligne : on garde ce qui est installé
    throw err;
  }
  if (!version) throw new Error(`Fabric API n'est pas disponible pour Minecraft ${ctx.mc}.`);

  const file = primaryFile(version);
  const dest = path.join(ctx.modsDir, file.filename);

  for (const name of fs.readdirSync(ctx.modsDir)) {
    if (/^fabric-api-.*\.jar$/.test(name) && name !== file.filename) {
      fs.rmSync(path.join(ctx.modsDir, name), { force: true });
    }
  }
  if (!fs.existsSync(dest)) {
    ctx.status('Téléchargement de Fabric API…');
    await download(file.url, dest, (r, t) => ctx.progress('Téléchargement de Fabric API', r, t));
  }
}

async function ensureClientMod(ctx) {
  ctx.status('Mise à jour de Claude Client…');
  const dest = path.join(ctx.modsDir, MOD_FILE);
  try {
    await download(MOD_URL, dest, (r, t) => ctx.progress('Mise à jour de Claude Client', r, t));
  } catch (err) {
    if (fs.existsSync(dest)) {
      ctx.log('Mise à jour de Claude Client impossible, version locale utilisée.');
      return;
    }
    throw new Error(
      "Impossible de télécharger le mod Claude Client. Vérifie que la compilation GitHub est terminée " +
      "(release « latest » du dépôt)."
    );
  }
}

/* ---------- Mods optionnels (Modrinth) ---------- */

function isInstalled(cfg, slug) {
  return Object.values(cfg.mods).some((r) => r.slug === slug && r.explicit);
}

/** Retire les enregistrements dont le fichier a disparu. */
function prune(ctx) {
  let changed = false;
  for (const [id, rec] of Object.entries(ctx.cfg.mods)) {
    if (!rec.file || !fs.existsSync(path.join(ctx.modsDir, rec.file))) {
      delete ctx.cfg.mods[id];
      changed = true;
    }
  }
  if (changed) ctx.save();
}

async function installProject(ctx, ref, explicit, parentId, seen) {
  const version = await latestVersion(ref, ctx.mc);
  if (!version) throw new Error(`« ${ref} » n'est pas disponible pour Minecraft ${ctx.mc}.`);

  const pid = version.project_id;
  const rec = ctx.cfg.mods[pid] || (ctx.cfg.mods[pid] = { slug: null, file: null, explicit: false, requiredBy: [] });
  if (parentId && !rec.requiredBy.includes(parentId)) rec.requiredBy.push(parentId);
  if (explicit) {
    rec.explicit = true;
    rec.slug = ref;
  }
  if (seen.has(pid)) return;
  seen.add(pid);

  for (const dep of version.dependencies || []) {
    if (dep.dependency_type !== 'required' || !dep.project_id) continue;
    if (dep.project_id === FABRIC_API_PROJECT_ID) continue; // déjà installé
    await installProject(ctx, dep.project_id, false, pid, seen);
  }

  const file = primaryFile(version);
  const dest = path.join(ctx.modsDir, file.filename);
  if (rec.file && rec.file !== file.filename) {
    fs.rmSync(path.join(ctx.modsDir, rec.file), { force: true });
  }
  if (!fs.existsSync(dest)) {
    ctx.status(`Téléchargement de ${file.filename}…`);
    await download(file.url, dest, (r, t) => ctx.progress(`Téléchargement de ${file.filename}`, r, t));
  }
  rec.file = file.filename;
  ctx.save();
}

async function install(ctx, slug) {
  fs.mkdirSync(ctx.modsDir, { recursive: true });
  await installProject(ctx, slug, true, null, new Set());
}

function release(ctx, pid) {
  const rec = ctx.cfg.mods[pid];
  if (!rec) return;
  if (rec.explicit || rec.requiredBy.length > 0) return; // encore utilisé
  if (rec.file) fs.rmSync(path.join(ctx.modsDir, rec.file), { force: true });
  delete ctx.cfg.mods[pid];
  for (const [otherId, other] of Object.entries(ctx.cfg.mods)) {
    const i = other.requiredBy.indexOf(pid);
    if (i >= 0) {
      other.requiredBy.splice(i, 1);
      release(ctx, otherId);
    }
  }
}

function uninstall(ctx, slug) {
  const entry = Object.entries(ctx.cfg.mods).find(([, r]) => r.slug === slug);
  if (!entry) return;
  const [pid, rec] = entry;
  rec.explicit = false;
  release(ctx, pid);
  ctx.save();
}

function list(ctx) {
  prune(ctx);
  return CURATED_MODS.map((m) => ({ ...m, installed: isInstalled(ctx.cfg, m.slug) }));
}

module.exports = {
  makeContext,
  ensureFabricApi,
  ensureClientMod,
  install,
  uninstall,
  isInstalled,
  prune,
  list
};
