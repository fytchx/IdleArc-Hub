import {readFile, stat} from 'node:fs/promises';
import {resolve, sep} from 'node:path';
import {createHash} from 'node:crypto';

const root = resolve(import.meta.dirname, '..');
const errors = [];
const verify = (condition, message) => { if (!condition) errors.push(message); };
async function readJSON(file) {
  try { return JSON.parse(await readFile(resolve(root, file), 'utf8')); }
  catch (e) { errors.push(file + ': invalid or unreadable JSON: ' + e.message); return null; }
}
function safePath(path, prefix) {
  if (typeof path !== 'string' || !path.startsWith(prefix) || path.includes('\\')) return false;
  const full = resolve(root, path);
  return full.startsWith(root + sep) && !path.split('/').includes('..');
}
async function checkFile(path) {
  try { const info = await stat(resolve(root, path)); return info.isFile(); }
  catch { return false; }
}
const catalog = await readJSON('data/manifests/datasets.json');
if (catalog) {
  verify(catalog.schema_version === 1 && Array.isArray(catalog.datasets), 'Invalid dataset manifest structure');
  const ids = new Set();
  for (const entry of catalog.datasets || []) {
    verify(typeof entry.id === 'string' && /^[a-z0-9]+(?:[.-][a-z0-9]+)*$/.test(entry.id), 'Invalid dataset ID');
    verify(!ids.has(entry.id), 'Duplicate dataset ID: ' + entry.id);
    ids.add(entry.id);
    verify(['verified','estimated','deprecated'].includes(entry.status), entry.id + ': bad status');
    verify(typeof entry.title === 'string' && entry.title.trim() !== '', entry.id + ': missing title');
    verify(typeof entry.category === 'string' && entry.category.trim() !== '', entry.id + ': missing category');
    verify(typeof entry.game_version === 'string' && entry.game_version.trim() !== '', entry.id + ': missing game version');
    verify(['official','datamine','observation','community','wiki','other'].includes(entry.source?.type) &&
      typeof entry.source?.reference === 'string' && entry.source.reference.trim() !== '', entry.id + ': missing evidence source');
    verify(typeof entry.updated_utc === 'string' && !Number.isNaN(Date.parse(entry.updated_utc)), entry.id + ': bad timestamp');
    const prefix = entry.status === 'verified' ? 'data/verified/' : entry.status === 'estimated' ? 'data/estimated/' : 'data/';
    const isSafe = safePath(entry.path, prefix) ||
      (entry.status === 'verified' && safePath(entry.path, 'docs/') && entry.path.endsWith('.md'));
    verify(isSafe, entry.id + ': unsafe or mismatched path');
    if (isSafe) {
      verify(await checkFile(entry.path), entry.id + ': referenced data file missing');
      if (entry.sha256) {
        const value = await readFile(resolve(root, entry.path)).catch(() => null);
        verify(!!value && createHash('sha256').update(value).digest('hex') === entry.sha256, entry.id + ': SHA-256 mismatch');
      }
    }
  }
}
for (const [path, key] of [['assets/manifest.json','assets'],['wiki/manifests/pages.json','pages']]) {
  const item = await readJSON(path);
  if (item) verify(item.schema_version === 1 && Array.isArray(item[key]), path + ': invalid structure');
}

// Intake registry: source pointers must remain searchable and truthful.
const intake = await readJSON('intake/source-registry.json');
if(intake){
 verify(intake.schema_version === 1 && Array.isArray(intake.sources), 'Invalid intake registry');
 const ids = new Set();
 for(const s of intake.sources || []){
  verify(typeof s.id==='string' && /^[a-z0-9]+(?:[.-][a-z0-9]+)*$/.test(s.id), 'Invalid intake source ID');
  verify(!ids.has(s.id), 'Duplicate intake source ID: '+s.id);
  ids.add(s.id);
  verify(typeof s.title==='string' && s.title.trim()!=='', s.id+': missing intake title');
  verify(['pending','reviewing','processed','archived'].includes(s.status), s.id+': unsupported intake status');
  verify(typeof s.original_filename==='string' && s.original_filename.trim()!=='', s.id+': original filename missing');
  verify(Array.isArray(s.tags) && s.tags.every(t=>typeof t==='string'&&t.trim()), s.id+': invalid search tags');
  verify(/^\d{4}-\d{2}-\d{2}$/.test(s.added_on||''), s.id+': bad intake date');
  verify(['google-drive','chatgpt-library','github','local','other'].includes(s.storage?.provider), s.id+': unsupported storage provider');
  verify(typeof s.storage?.url==='string' && /^https:\/\/[^\s]+$/.test(s.storage.url), s.id+': source must have HTTPS URL');
 }
}
if (errors.length) { console.error('Hub validation failed:\n' + errors.map(e => '- ' + e).join('\n')); process.exitCode = 1; }
else console.log('IdleArc Hub metadata validation passed: ' + (catalog?.datasets?.length || 0) + ' datasets indexed.');
