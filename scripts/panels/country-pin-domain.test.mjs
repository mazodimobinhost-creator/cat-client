/**
 * 6.95.0 — pin the chosen ProxyIP/clean-IP country, manual Cloudflare domain as Host/SNI.
 *
 * Usage: node scripts/panels/country-pin-domain.test.mjs
 */
import { execFileSync } from 'node:child_process';
import { fileURLToPath } from 'node:url';
import path from 'node:path';

const here = path.dirname(fileURLToPath(import.meta.url));
const workerPath = process.env.CAT_PANEL_WORKER ||
  path.join(here, '../../app/src/main/assets/panels/catclient.worker.js');
execFileSync(process.execPath, ['--check', workerPath], { stdio: 'pipe' });
console.log('✓ syntax check passed');

globalThis.fetch = () => Promise.reject(new Error('net-stubbed-in-tests'));
const mod = await import(workerPath);
const T = mod._testing;
const worker = mod.default;

let failures = 0;
function check(name, cond, extra) {
  if (cond) console.log('✓ ' + name);
  else { failures++; console.error('✗ ' + name + (extra ? ' — ' + String(extra).slice(0, 260) : '')); }
}

class FakeKV {
  constructor() { this.m = new Map(); }
  async get(k) { return this.m.has(k) ? this.m.get(k) : null; }
  async put(k, v) { this.m.set(k, v); }
  async delete(k) { this.m.delete(k); }
  async list() { return { keys: [] }; }
}
const UUID = '61111111-2222-4333-8444-555555555555';
const HOST = 'edge-pedre.catclient-0ltgml5i.workers.dev';
const ENV = { CAT_KV: new FakeKV(), UUID, OPEN_PANEL: 'true' };
const req = (p, { method = 'GET', headers = {}, body } = {}) => {
  const init = { method, headers: Object.assign({}, headers) };
  if (body !== undefined) { init.body = JSON.stringify(body); init.headers['content-type'] = 'application/json'; }
  return worker.fetch(new Request('https://' + HOST + p, init), ENV, { waitUntil() {} });
};

check('panel version is 6.98.3', T.CAT_PANEL_VERSION === '6.98.3');

{
  const st = T.normalizeSettings({
    country: 'JP', countryFallback: 'none',
    proxyIps: ['de.example:443', 'jp.example:443', 'us.example:443'],
    proxyCountries: { 'jp.example:443': 'JP', 'de.example:443': 'DE', 'us.example:443': 'US' },
  });
  check('proxyIpList lock emits only the pinned country', JSON.stringify(T.proxyIpList({}, st)) === JSON.stringify(['jp.example:443']));
  const auto = T.normalizeSettings({
    country: 'JP', countryFallback: 'auto', countryLockMigrated: true,
    proxyIps: ['de.example:443', 'jp.example:443'],
    proxyCountries: { 'jp.example:443': 'JP', 'de.example:443': 'DE' },
  });
  check('proxyIpList auto still puts JP first then others', JSON.stringify(T.proxyIpList({}, auto)) === JSON.stringify(['jp.example:443', 'de.example:443']));
}

{
  const mig = T.normalizeSettings({ country: 'JP', countryFallback: 'auto' });
  check('legacy preferred country is pinned (JP stays JP)', mig.country === 'JP' && mig.countryFallback === 'none' && mig.countryLockMigrated === true, JSON.stringify({ fb: mig.countryFallback, latch: mig.countryLockMigrated }));
  const after = T.normalizeSettings({ country: 'JP', countryFallback: 'auto', countryLockMigrated: true });
  check('dropdown auto still works after the one-time pin', after.countryFallback === 'auto');
  const none = T.normalizeSettings({ country: '', countryFallback: 'auto' });
  check('no preferred country stays auto', none.country === '' && none.countryFallback === 'auto');
}

{
  const st = T.normalizeSettings({ fallbackHost: 'vpn.example.com' });
  check('panelPublicHost uses the typed Cloudflare domain', T.panelPublicHost(HOST, {}, st) === 'vpn.example.com');
  check('empty manual domain keeps the request host', T.panelPublicHost(HOST, {}, T.normalizeSettings({})) === HOST);
  const ctx = T.linkContext(HOST, {}, st, UUID, null);
  check('linkContext Host and SNI follow the manual domain', ctx.host === 'vpn.example.com' && ctx.sni === 'vpn.example.com', JSON.stringify({ host: ctx.host, sni: ctx.sni }));
  const addrs = T.addressList(HOST, {}, st);
  check('addressList leads with the manual domain', addrs[0] === 'vpn.example.com', JSON.stringify(addrs.slice(0, 4)));
}

{
  const html = T.panelPage({}, T.defaultSettings(), HOST, UUID);
  check('settings form has the manual domain field', html.includes('name="fallbackHost"') && html.includes('s_cf_domain'));
  check('clean IPs render in country groups', html.includes('class="ipgroups"') && html.includes('function ipChip') && html.includes('class="ipg"'));
  check('picking a country chip sends countryFallback none', html.includes("countryFallback:cc?'none':'auto'"));
}

{
  T.kvCacheClear();
  const login = await req('/api/login', { method: 'POST', body: { username: 'admin', password: 'admin' } });
  const auth = { cookie: (login.headers.get('set-cookie') || '').split(';')[0] };
  check('login', login.status === 200);
  await req('/api/ips', { method: 'POST', headers: auth, body: { ips: ['1.1.1.1#JP', '8.8.8.8#US'], replace: true } });
  const set = await (await req('/api/countries', { method: 'PUT', headers: auth, body: { country: 'jp' } })).json();
  check('PUT country without fallback pins it', set.preferred === 'JP' && set.fallback === 'none', JSON.stringify(set));
  const sub = (await (await req('/sub/' + UUID + '?limit=20')).text()).trim().split('\n').filter(Boolean);
  check('pinned JP sub has no US address', sub.length > 0 && sub.every((l) => l.includes('@1.1.1.1:')), sub.slice(0, 3).join('\n'));
  await req('/api/settings', { method: 'PUT', headers: auth, body: { fallbackHost: 'vpn.example.com' } });
  const links = (await (await req('/sub/' + UUID + '?limit=8')).text()).trim().split('\n').filter((l) => /^(vless|trojan):\/\//.test(l));
  const dec = (v) => { try { return decodeURIComponent(v || ''); } catch { return String(v || ''); } };
  const sni = dec(((/[?&]sni=([^&#]*)/.exec(links[0] || '') || [])[1]));
  const host = dec(((/[?&]host=([^&#]*)/.exec(links[0] || '') || [])[1]));
  check('sub Host/SNI are the manual domain', sni === 'vpn.example.com' && host === 'vpn.example.com' && sni === host, JSON.stringify({ sni, host, line: links[0] && links[0].slice(0, 120) }));
}

check('normalizeAttachHost strips URL and rejects platform names', T.normalizeAttachHost('https://VPN.Example.com/x') === 'vpn.example.com' && T.normalizeAttachHost('a.workers.dev') === '' && T.normalizeAttachHost('x.pages.dev') === '');
check('zoneNameCandidates walks parents', T.zoneNameCandidates('vpn.example.com').join(',') === 'vpn.example.com,example.com');

{
  const html = T.panelPage({}, T.defaultSettings(), HOST, UUID);
  check('domain card has attach + use buttons', html.includes('id="btnDomAttach"') && html.includes('id="btnDomUse"') && html.includes('id="btnDomCheck"'));
}

{
  T.kvCacheClear();
  const login = await req('/api/login', { method: 'POST', body: { username: 'admin', password: 'admin' } });
  const auth = { cookie: (login.headers.get('set-cookie') || '').split(';')[0] };
  const badHost = await (await req('/api/domain-attach', { method: 'POST', headers: auth, body: { host: 'catpanel.workers.dev' } })).json();
  check('platform host rejected', badHost.ok === false && badHost.error === 'bad host', JSON.stringify(badHost));
  const noTok = await (await req('/api/domain-attach', { method: 'POST', headers: auth, body: { host: 'vpn.example.com', attach: true, use: true } })).json();
  check('attach without CF token still saves Host/SNI', noTok.error === 'cf-token-missing' && noTok.used === true && noTok.host === 'vpn.example.com', JSON.stringify(noTok));
  const st = await (await req('/api/settings', { headers: auth })).json();
  check('settings.fallbackHost is the attached name', st.settings.fallbackHost === 'vpn.example.com' || st.fallbackHost === 'vpn.example.com', JSON.stringify({ fb: st.settings && st.settings.fallbackHost, top: st.fallbackHost }).slice(0, 200));
  const useOnly = await (await req('/api/domain-attach', { method: 'POST', headers: auth, body: { host: 'cdn.example.com', attach: false, use: true } })).json();
  check('use-only writes Host/SNI without calling CF', useOnly.ok === true && useOnly.attached === false && useOnly.used === true && useOnly.host === 'cdn.example.com', JSON.stringify(useOnly));
}

if (failures) { console.error(failures + ' failed'); process.exit(1); }
console.log('country-pin-domain: all passed');
