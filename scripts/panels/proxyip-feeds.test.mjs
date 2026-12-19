/**
 * ProxyIP feed formats: the daily-scanned validated pool + the space-separated country files.
 *
 * Research (2026-10): the ecosystem's freshest ProxyIP sources are NiREvil's — a DAILY-scanned
 * validated table (~76 countries, port 443 verified, per-IP risk score) shipped as markdown, and
 * per-country files where every line is SPACE-separated «ip port» (103.109.234.61 443). The panel's
 * txt parser died on both: markdown is not txt, and a space-separated line is not an address — so
 * owners who pasted those feeds got an empty pool with an «ok» status.
 * Pins:
 *   - md-daily: table rows parse to IPs; risk > 5 is dropped (the tail is CAPTCHA-spam exits);
 *     junk rows, high-risk rows and duplicate IPs never reach the pool;
 *   - txt: «ip port» lines pin their port exactly like «ip:port» (and both beat the 443 default);
 *   - end to end: refreshProxyRepos merges the new feed with the old ones, the healthy pool serves
 *     the parsed entries port-pinned, and DEFAULT_PROXY_REPOS carries the daily source (real URL).
 *
 * Usage: node scripts/panels/proxyip-feeds.test.mjs   (CAT_PANEL_WORKER=<file> to test an artifact)
 */
import { execFileSync } from 'node:child_process';
import { fileURLToPath, pathToFileURL } from 'node:url';
import path from 'node:path';

const here = path.dirname(fileURLToPath(import.meta.url));
const workerPath = process.env.CAT_PANEL_WORKER ||
  path.join(here, '../../app/src/main/assets/panels/catclient.worker.js');
execFileSync(process.execPath, ['--check', workerPath], { stdio: 'pipe' });
console.log('✓ syntax check passed');

globalThis.fetch = () => Promise.reject(new Error('net-stubbed-in-tests'));
const loadModule = async (tag) => import(pathToFileURL(workerPath).href + '?panel=' + tag);

let failures = 0;
const check = (name, cond, extra) => {
  if (cond) console.log('✓ ' + name);
  else { failures++; console.error('✗ ' + name + (extra ? ' — ' + String(extra).slice(0, 260) : '')); }
};

class FakeKV {
  constructor() { this.m = new Map(); }
  async get(k) { return this.m.has(k) ? this.m.get(k) : null; }
  async put(k, v) { this.m.set(k, v); }
  async delete(k) { this.m.delete(k); }
  async list() { return { keys: [] }; }
}
const UUID = '78d0b256-8174-444d-9553-84ec9d8f84ee';
const HOST = 'edge-pedre.catclient-0ltgml5i.workers.dev';

const mod = await loadModule('pxfeeds');
const T = mod._testing;

/* ── md-daily: NiREvil daily table ─────────────────────────────────────────── */
const MD_SAMPLE = [
  '<img src="https://img.shields.io/badge/validated_proxies-3-966600" />',
  '|   IP   |   ISP    |   Location   |  Risk Score  |',
  '|:-------|:---------|:------------:|:------------:|',
  '| <pre><code>35.210.99.51</code></pre> | Google LLC | Brussels Capital, Brussels | <img src="https://img.shields.io/badge/-0-C9A227" /> |',
  '| <pre><code>3.29.240.49</code></pre> | Amazon Data Services UAE | Dubai, Dubai | <img src="https://img.shields.io/badge/-2-C79F26" /> |',
  '| <pre><code>146.70.37.253</code></pre> | M247 Ltd | Dubai | <img src="https://img.shields.io/badge/-51-E74C3C" /> |',
  '| <pre><code>not-an-ip</code></pre> | Junk | Nowhere | <img src="https://img.shields.io/badge/-0-C9A227" /> |',
  '| <pre><code>35.210.99.51</code></pre> | Google LLC | duplicate row | <img src="https://img.shields.io/badge/-1-C9A227" /> |',
].join('\n');
{
  const list = T.parseProxyFeed('md-daily', MD_SAMPLE);
  const ips = list.map((x) => x.ip);
  check('md-daily parses validated rows', ips.includes('35.210.99.51') && ips.includes('3.29.240.49'), JSON.stringify(ips));
  check('md-daily drops risk > 5 (the CAPTCHA tail)', !ips.includes('146.70.37.253'), JSON.stringify(ips));
  check('md-daily drops junk cells', !ips.includes('not-an-ip'));
  check('md-daily on garbage → empty, no throw', T.parseProxyFeed('md-daily', 'no tables here').length === 0);
  check('md-daily tags Brussels as BE', list.some((x) => x.ip === '35.210.99.51' && x.cc === 'BE'), JSON.stringify(list));
  check('md-daily tags Dubai as AE', list.some((x) => x.ip === '3.29.240.49' && x.cc === 'AE'), JSON.stringify(list));
  check('pxLocToCc maps Hong Kong / Iowa / Mumbai', T.pxLocToCc('Unknown, Hong Kong') === 'HK' && T.pxLocToCc('Iowa, Council Bluffs') === 'US' && T.pxLocToCc('Maharashtra, Mumbai') === 'IN', [T.pxLocToCc('Unknown, Hong Kong'), T.pxLocToCc('Iowa, Council Bluffs'), T.pxLocToCc('Maharashtra, Mumbai')].join(','));
  check('pxLocToCc empty on junk', T.pxLocToCc('???') === '' && T.pxLocToCc('') === '');
  check('location picker is not a 25-country stub', T.LOC_CHOICES.length >= 50 && T.LOC_CHOICES.includes('TW') && T.LOC_CHOICES.includes('AU') && T.LOC_CHOICES.includes('BE'), String(T.LOC_CHOICES.length));
}

/* ── txt: the SPACE-separated country files ────────────────────────────────── */
{
  const list = T.parseProxyFeed('txt', '# header\n103.109.234.61 443\n103.121.48.87 8443\n198.51.100.7\nbad line here now\n');
  const by = Object.fromEntries(list.map((x) => [x.ip, x]));
  check('txt «ip port» lines keep their verified port', list.length === 3 && by['103.121.48.87'].ms === 9999, JSON.stringify(list));
  const pins = {};
  for (const x of list) pins[x.ip] = (x.port || null);
  check('txt space lines are port-pinned like ip:port', JSON.stringify(Object.keys(by)) === JSON.stringify(['103.109.234.61', '103.121.48.87', '198.51.100.7']), JSON.stringify(by));
  // the SPACE form must produce the SAME entries as the colon form
  const colon = T.parseProxyFeed('txt', '103.109.234.61:443\n103.121.48.87:8443\n198.51.100.7\n');
  check('txt space form == colon form', JSON.stringify(list.map((x) => x.ip)) === JSON.stringify(colon.map((x) => x.ip)), JSON.stringify({ list, colon }));
}

/* ── end to end: refresh merges the daily feed into the pool ───────────────── */
{
  const env = { CAT_KV: new FakeKV(), UUID, OPEN_PANEL: 'true' };
  await mod.default.fetch(new Request('https://' + HOST + '/api/ips', { method: 'POST', headers: { 'content-type': 'application/json' }, body: JSON.stringify({ ips: ['104.16.88.20'], source: 'manual' }) }), env, { waitUntil() {} });
  await mod.default.fetch(new Request('https://' + HOST + '/api/settings', { method: 'PUT', headers: { 'content-type': 'application/json' }, body: JSON.stringify({
    proxyRepos: [
      { id: 'daily', name: 'nirevil daily', url: 'https://example.invalid/ProxyIP-Daily.md', kind: 'md-daily', cc: '', enabled: true },
      { id: 'cc-de', name: 'nirevil DE', url: 'https://example.invalid/DE.txt', kind: 'txt', cc: 'DE', enabled: true },
    ],
  }) }), env, { waitUntil() {} });
  const feed = async (url) => {
    if (String(url).includes('Daily')) return { ok: true, status: 200, text: async () => MD_SAMPLE };
    return { ok: true, status: 200, text: async () => '103.109.234.61 443\n103.121.48.87 8443\n' };
  };
  const rep = await T.refreshProxyRepos(env, feed);
  check('refresh merges md-daily + space-txt feeds (dedup incl. duplicate table rows)', rep.ok && rep.total === 4, JSON.stringify(rep));
  const pool = await T.proxyRepoHealthyPool(env, 20);
  const pmap = Object.fromEntries(pool.map((p) => [p.ip, p.cc]));
  check('daily IPs reach the pool port-pinned 443', '35.210.99.51:443' in pmap && '3.29.240.49:443' in pmap, JSON.stringify(pmap));
  check('high-risk IP never reaches the pool', !('146.70.37.253:443' in pmap));
  check('space-txt IPs keep verified ports + repo country tag', pmap['103.121.48.87:8443'] === 'DE' && pmap['103.109.234.61:443'] === 'DE', JSON.stringify(pmap));

  const importRequest = () => mod.default.fetch(new Request('https://' + HOST + '/api/prepos', {
    method: 'POST', headers: { 'content-type': 'application/json' },
    body: JSON.stringify({ action: 'import', cc: 'DE', limit: 8 }),
  }), env, { waitUntil() {} });
  const firstImport = await (await importRequest()).json();
  check('country import writes the selected ProxyIPs into the active list', firstImport.ok && firstImport.persisted && firstImport.added === 2 && firstImport.total === 2, JSON.stringify(firstImport));
  const secondImport = await (await importRequest()).json();
  check('reselecting a country is actionable but reports zero real additions', secondImport.ok && secondImport.added === 0 && secondImport.total === 2, JSON.stringify(secondImport));
  const settings = await (await mod.default.fetch(new Request('https://' + HOST + '/api/settings'), env, { waitUntil() {} })).json();
  check('country import persists addresses and country metadata', settings.settings.proxyIps.length === 2 && settings.settings.proxyCountries['103.109.234.61:443'] === 'DE', JSON.stringify(settings.settings));
}

/* ── cc-pipe: miladjahani/Milizeroooo «CC|host:port» pool ───────────────────── */
{
  const SAMPLE = [
    '// header',
    'const SCANNED_RAW = `',
    'AE|156.154.245.83:443',
    'AE|95.174.68.155:2083',
    'ES|91.149.242.134:443',
    'RO|not-an-address',
    'const x = 1;',
  ].join('\n');
  const all = T.parseProxyFeed('cc-pipe', SAMPLE);
  check('cc-pipe parses miladjahani CC|host:port lines', all.some((x) => x.ip === '156.154.245.83' && x.cc === 'AE' && x.port === 443) && all.some((x) => x.ip === '91.149.242.134' && x.cc === 'ES'), JSON.stringify(all));
  check('cc-pipe keeps non-443 ports', all.some((x) => x.ip === '95.174.68.155' && x.port === 2083));
  check('cc-pipe drops junk hosts', !all.some((x) => x.cc === 'RO'));
  const onlyEs = T.parseProxyFeed('cc-pipe', SAMPLE, 'ES');
  check('cc-pipe wantCc filters to that country', onlyEs.length === 1 && onlyEs[0].cc === 'ES', JSON.stringify(onlyEs));
}

/* ── locFetchCountryFeed: hostname seed + mili + wanwu + nirevil ───────────── */
{
  const prev = globalThis.fetch;
  globalThis.fetch = async (u) => {
    const s = String(u);
    if (s.includes('Milizeroooo') && s.includes('proxyPool')) {
      return new Response('ES|91.149.242.134:443\nAE|156.154.245.83:443\n');
    }
    if (s.includes('ProxyIP-Daily')) return new Response(MD_SAMPLE);
    if (s.includes('wanwushequ') && /\/ES\.txt/.test(s)) return new Response('198.51.100.10:2053\n');
    return new Response('', { status: 404 });
  };
  const es = await T.locFetchCountryFeed('ES');
  const esIps = es.map((x) => x.ip).join(' ');
  check('country feed always seeds ProxyIP.CC.CMLiussss.net', es.some((x) => /proxyip\.es\.cmliussss\.net:443/i.test(x.ip)), esIps);
  check('country feed reads miladjahani pool for ES', es.some((x) => x.ip.includes('91.149.242.134')), esIps);
  check('country feed still reads wanwu txt', es.some((x) => x.ip.includes('198.51.100.10')), esIps);
  const ae = await T.locFetchCountryFeed('AE');
  check('country feed takes NiREvil daily rows for AE', ae.some((x) => x.ip.includes('3.29.240.49')), ae.map((x) => x.ip).join(' '));
  const ro = await T.locFetchCountryFeed('ro');
  check('RO is listed even when wanwu/mili have no file', ro.length >= 1 && ro.some((x) => /cmliussss/i.test(x.ip)), ro.map((x) => x.ip).join(' '));
  globalThis.fetch = prev;
}

/* ── the default list ships the daily source ───────────────────────────────── */
{
  const defs = T.sanitizeProxyRepos(null);
  const daily = defs.find((r) => r.id === 'nirevil-daily');
  const mili = defs.find((r) => r.id === 'mili-pool');
  check('DEFAULT_PROXY_REPOS carries the daily source', !!daily && daily.kind === 'md-daily' && daily.url.includes('ProxyIP-Daily.md'), JSON.stringify(daily));
  check('DEFAULT_PROXY_REPOS carries miladjahani scanned pool', !!mili && mili.kind === 'cc-pipe' && /miladjahani\/Milizeroooo/.test(mili.url), JSON.stringify(mili));
  check('default repo list still fits the cap (≤10)', defs.length <= 10, String(defs.length));
}

if (failures) { console.error(failures + ' FAILURE(S)'); process.exit(1); }
console.log('PROXYIP FEED TESTS PASSED');
