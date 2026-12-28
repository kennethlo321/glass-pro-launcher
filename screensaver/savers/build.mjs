// Bundles the screensavers in this folder and packs each into ../ready/ (../pack.mjs), where Glass Pro Launcher downloads
// them from. After changing one, raise its "version" in savers.json; the output is committed.
//   npm install --prefix . three@0.134.0 esbuild@0.25.12, then: node build.mjs [id …]
import { readFileSync, writeFileSync, mkdirSync, mkdtempSync, rmSync } from 'node:fs';
import { execFileSync } from 'node:child_process';
import { join, dirname } from 'node:path';
import { tmpdir } from 'node:os';
import { fileURLToPath } from 'node:url';

const here = dirname(fileURLToPath(import.meta.url)), savers = JSON.parse(readFileSync(join(here, 'savers.json'), 'utf8'));
const modules = process.env.SAVERS_MODULES || join(here, 'node_modules');
const esbuild = process.platform === 'win32' ? join(modules, '@esbuild/win32-x64/esbuild.exe') : join(modules, 'esbuild/bin/esbuild');
const asked = process.argv.slice(2);
for (const [id, about] of Object.entries(savers)) {
  if (asked.length && !asked.includes(id)) continue;
  const out = mkdtempSync(join(tmpdir(), 'saver-'));
  try {
    mkdirSync(join(out, 'assets'));
    execFileSync(esbuild, [join(here, id, 'main.js'), '--bundle', '--minify', '--log-level=warning', '--format=esm', '--target=chrome61', '--legal-comments=none',
      '--loader:.png=dataurl', '--loader:.glsl=text', '--outfile=' + join(out, 'assets', 'main.js')],
    { stdio: ['ignore', 'inherit', 'inherit'], env: { ...process.env, NODE_PATH: modules } });
    let licence = readFileSync(join(here, id, 'LICENSE'), 'utf8');
    if (about.three && id !== 'ocean') licence += '\n\nthree.js (https://github.com/mrdoob/three.js):\n' + readFileSync(join(here, 'three.LICENSE'), 'utf8');
    if (id === 'rain') licence += '\n\n' + readFileSync(join(here, 'rain/lib/LICENSES'), 'utf8');
    writeFileSync(join(out, 'LICENSE'), licence);
    writeFileSync(join(out, 'about.json'), JSON.stringify({ ...about, by: about.by + ', adapted for TV by Glass Pro Launcher', licence: about.licence || 'MIT' }));
    execFileSync(process.execPath, [join(here, '../pack.mjs'), out, id, join(out, 'about.json')], { stdio: 'inherit' });
  } finally {
    rmSync(out, { recursive: true, force: true });
  }
}
