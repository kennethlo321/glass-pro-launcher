// Packs a built screensaver into the one file a TV downloads, and writes it into ready/list.json.
//   node pack.mjs <folder with the built index.html and assets/> <id> <details.json>
// The file is a whole web page: its scripts are in it, it never asks the network for anything, and its licence is in it.
import { readFileSync, writeFileSync, readdirSync, unlinkSync, existsSync } from 'node:fs';
import { gzipSync } from 'node:zlib';
import { createHash } from 'node:crypto';
import { join, dirname } from 'node:path';
import { fileURLToPath } from 'node:url';

const [folder, id, details] = process.argv.slice(2);
const ready = join(dirname(fileURLToPath(import.meta.url)), 'ready');
const about = JSON.parse(readFileSync(details, 'utf8'));
const scripts = readdirSync(join(folder, 'assets')).filter(f => f.endsWith('.js'));
const main = scripts.length === 1 ? scripts[0] : scripts.find(f => f.startsWith(about.main));
const code = readFileSync(join(folder, 'assets', main), 'utf8');
if (/\bimport\.meta|\bfrom ?["'`]\.|\bimport ?\(/.test(code)) throw new Error(main + ' needs other files');
const licence = readFileSync(join(folder, 'LICENSE'), 'utf8').replace(/--+/g, '-');
const page = `<!doctype html>
<!-- ${about.name.en}: ${about.by}, ${about.source}
${licence.trim()}
-->
<html lang="en"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>${about.name.en}</title>
<script>if (typeof structuredClone !== 'function') window.structuredClone = v => v === undefined ? v : JSON.parse(JSON.stringify(v));</script>
</head><body><div id="root"></div>
<script type="module">${code.replace(/<\/script/gi, '<\\/script')}</script>
</body></html>
`;
const packed = gzipSync(page, { level: 9 });
packed[9] = 255; // the same file whatever computer packs it
const file = `${id}-${about.version}.html.gz`;
for (const old of readdirSync(ready)) if (old.startsWith(id + '-') && old.endsWith('.html.gz')) unlinkSync(join(ready, old));
writeFileSync(join(ready, file), packed);

const at = join(ready, 'list.json'), list = existsSync(at) ? JSON.parse(readFileSync(at, 'utf8')) : [];
const entry = { id, name: about.name, file, bytes: packed.length, sha256: createHash('sha256').update(packed).digest('hex'),
  by: about.by, source: about.source, licence: about.licence };
const i = list.findIndex(s => s.id === id);
if (i < 0) list.push(entry); else list[i] = entry;
writeFileSync(at, JSON.stringify(list, null, 1) + '\n');
console.log(file, packed.length, 'bytes,', page.length, 'unpacked');
