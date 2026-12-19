import { JSDOM } from 'jsdom';
/**
 * 6.98.5 — probe this browser line, then deliver ONE matching sub using the
 * existing flags (?dial ?fam ?op ?fw ports= addr=). The worker must not invent
 * a SIM from /api/self / colo / scan-ops ASN.
 *
 * Usage: node scripts/panels/line-sub.test.mjs
 */
import { fileURLToPath } from 'node:url';
import path from 'node:path';
const here = path.dirname(fileURLToPath(import.meta.url));
const mod = await import(path.join(here, '../../app/src/main/assets/panels/catclient.worker.js'));
const worker = mod.default;
const T = mod._testing;
const KV = { m: new Map(), async get(k){return this.m.get(k)??null}, async put(k,v){this.m.set(k,v)}, async list(){return {keys:[]}} };
const UUID = '11111111-2222-4333-8444-555555555555';
const env = { CAT_KV: KV, UUID, OPEN_PANEL: 'true' };
const sleep = (ms) => new Promise(r => setTimeout(r, ms));
let failures = 0;
const check = (n, c, x) => { if (c) console.log('✓ ' + n); else { failures++; console.error('✗ ' + n + (x ? ' — ' + x : '')); } };

check('panel version is 6.99.0', T.CAT_PANEL_VERSION === '6.99.0', T.CAT_PANEL_VERSION);
check('lineSubClient is exported', typeof T.lineSubClient === 'function');
check('LINE_PROBE_ADDRS is dual-stack', T.LINE_PROBE_ADDRS.some((a) => a.includes(':')) && T.LINE_PROBE_ADDRS.some((a) => /^\d+\.\d+\.\d+\.\d+$/.test(a)));

{
  const empty = T.lineSubClient({});
  check('empty probe → empty query', empty.query === '' && empty.fam === '' && empty.dial === false, JSON.stringify(empty));
}
{
  const q = T.lineSubClient({ host: 'my.pages.dev', ports: { 443: { ok: true, ms: 80 } } });
  check('pages.dev + TLS 443 → dial=1&ports=443', q.dial === true && q.query === 'dial=1&ports=443', q.query);
  check('DialMode is not applied to a missing TLS port', T.lineSubClient({ host: 'my.pages.dev', ports: { 443: { ok: false } } }).dial === false);
}
{
  const q = T.lineSubClient({ host: 'x.workers.dev', ports: { 443: { ok: true, ms: 40 }, 8443: { ok: true, ms: 90 } } });
  check('workers.dev does not set dial', q.dial === false && q.query === 'ports=443,8443', q.query);
}
{
  const v4 = T.lineSubClient({ hits: [{ a: '104.16.1.1:443', ok: true, ms: 20 }] });
  check('only v4 hits → empty fam (no v6 inject)', v4.fam === '' && !/fam=/.test(v4.query), v4.query);
  const v6 = T.lineSubClient({ hits: [{ a: '2a06:98c1:3101::6812:202f', ok: true, ms: 30 }] });
  check('only v6 hits → fam=v6', v6.fam === 'v6' && /fam=v6/.test(v6.query), v6.query);
  const dual = T.lineSubClient({ hits: [{ a: '104.16.1.1', ok: true, ms: 10 }, { a: '2606:4700:3030::6815:30c9', ok: true, ms: 12 }] });
  check('v4+v6 hits → fam=dual', dual.fam === 'dual' && /fam=dual/.test(dual.query), dual.query);
}
{
  const skip = T.lineSubClient({ hits: [{ a: '104.16.1.1:8080', ok: true, ms: 5 }, { a: '104.16.1.1:443', ok: true, ms: 8 }] });
  check('plain 8080 is not an addr (TLS only)', skip.addr.join(',') === '104.16.1.1:443' && !/8080/.test(skip.query), skip.query);
}
{
  const asn = T.lineSubClient({ op: 'mci', hits: [{ a: '104.16.1.1:443', ok: true, ms: 9 }] });
  check('op without opFromScan is ignored (worker ASN is not the SIM)', asn.op === '' && !/op=/.test(asn.query) && !/fw=/.test(asn.query), asn.query);
  const mci = T.lineSubClient({ op: 'mtn', opFromScan: true });
  check('opFromScan mtn → op=irancell when no addr', mci.op === 'irancell' && mci.query === 'op=irancell', mci.query);
  const fw = T.lineSubClient({ op: 'mci', opFromScan: true, hits: [{ a: '2a06:98c1:3101::6812:202f', ok: true, ms: 15 }] });
  check('proven MCI + v6 preset → fw=mci-ipv6', fw.fw === 'mci-ipv6' && /fw=mci-ipv6/.test(fw.query), fw.query);
  const nofw = T.lineSubClient({ hits: [{ a: '188.114.98.0', ok: true, ms: 11 }] });
  check('F&F address without proven op does not set fw', nofw.fw === '' && !/fw=/.test(nofw.query), nofw.query);
}
{
  const q = T.lineSubClient({ host: 'x.pages.dev', ports: { 443: { ok: true, ms: 1 } }, hits: [{ a: '104.16.1.1:443', ok: true, ms: 2 }], base: '/sub/u' });
  check('no cdn= in the matching query', !/cdn=/.test(q.query), q.query);
  check('href reuses the existing sub path + flags', q.href.indexOf('/sub/u?') === 0 && q.href.indexOf('dial=1') > -1, q.href);
}

function stubFetch(window, worker, origin, { aliveHost, aliveIps, extra }) {
  const urls = [];
  window.fetch = async (url, init = {}) => {
    const s = String(url);
    urls.push(s);
    if (typeof extra === 'function') {
      const hit = extra(s, init);
      if (hit !== undefined) return hit;
    }
    if (s.startsWith('https://') && !s.startsWith(origin + '/') && !s.startsWith(origin + '?')) {
      const deadPort = /:(8443|2053|2083|2087|2096)\b/.test(s) && s.indexOf(aliveHost) > -1;
      const alive = (!deadPort && s.indexOf(aliveHost) > -1) || aliveIps.some((ip) => s.indexOf(ip) > -1);
      if (!alive) {
        return new Promise((_res, rej) => {
          if (init.signal) init.signal.addEventListener('abort', () => rej(new window.DOMException('aborted', 'AbortError')));
        });
      }
      return {};
    }
    const path = s.startsWith('http') ? s : (origin + (s.charAt(0) === '/' ? s : '/' + s));
    return worker.fetch(new Request(path, { method: init.method || 'GET', headers: init.headers || {}, body: init.body }), env, {});
  };
  return urls;
}

// ── panel Tools: workers.dev line ──────────────────────────────────────────
{
  const ORIGIN = 'https://p.workers.dev';
  const html = await (await worker.fetch(new Request(ORIGIN + '/panel'), env, {})).text();
  check('tools card #tlLine is on the panel', html.includes('id="tlLine"') && html.includes('id="btnLineSub"'));
  check('panel inlines lineSubClient', html.includes('function lineSubClient(probe)'));
  const errors = [];
  let urls = [];
  const dom = new JSDOM(html, { url: ORIGIN + '/', runScripts: 'dangerously', pretendToBeVisual: true,
    beforeParse(window) {
      urls = stubFetch(window, worker, ORIGIN, { aliveHost: 'p.workers.dev', aliveIps: T.LINE_PROBE_ADDRS.slice() });
      window.confirm = () => true;
      if (!window.URL.createObjectURL) window.URL.createObjectURL = () => 'blob:mock';
      if (!window.URL.revokeObjectURL) window.URL.revokeObjectURL = () => {};
      window.addEventListener('error', (e) => errors.push(e.error ? String(e.error.stack || e.error) : e.message));
      window.console.error = (...a) => errors.push(a.join(' '));
    } });
  const { window } = dom; const { document } = window;
  await sleep(400);
  for (let w = 0; w < 50 && !window.CFG; w++) await sleep(100);
  check('panel: no JS errors on load', errors.length === 0, errors.join('\n').slice(0, 400));
  const btn = document.querySelector('#btnLineSub');
  check('panel: #btnLineSub exists', !!btn);
  const errsBefore = errors.length;
  const n0 = urls.length;
  if (btn) btn.click();
  let flags = null;
  for (let w = 0; w < 60 && !flags; w++) { await sleep(250); flags = window.__lineSub || null; }
  check('panel: click did not throw', errors.length === errsBefore, errors.slice(errsBefore).join('\n').slice(0, 400));
  check('panel: line sub settled', !!flags, JSON.stringify(flags).slice(0, 240));
  check('panel: workers.dev matching sub has no dial', flags && flags.dial === false, flags && flags.query);
  check('panel: dual-stack from live v4+v6 edges', flags && flags.fam === 'dual', flags && flags.query);
  check('panel: ports include 443 only (others hung)', flags && flags.ports.join(',') === '443', flags && flags.ports);
  check('panel: no cdn/op/fw chooser flags', flags && !/cdn=/.test(flags.query) && !/op=/.test(flags.query) && !/fw=/.test(flags.query), flags && flags.query);
  check('panel: delivers one href with existing flags', flags && flags.href && flags.href.indexOf('fam=dual') > -1 && flags.href.indexOf('ports=443') > -1, flags && flags.href);
  const out = document.querySelector('#tlLineOut');
  check('panel: result is rendered', !!out && out.textContent.length > 4, out && out.textContent.slice(0, 160));
  const after = urls.slice(n0);
  check('panel: line-sub click did not call /api/self or /api/scan-ops', after.every((u) => u.indexOf('/api/self') < 0 && u.indexOf('/api/scan-ops') < 0), after.filter((u) => /\/api\//.test(u)).slice(0, 8).join(','));
  check('panel: bUrl learned dial/op fields', /if\(B\.dial\)q\.set\('dial','1'\)/.test(html) && /if\(B\.op\)q\.set\('op',B\.op\)/.test(html));
}

// ── user portal ────────────────────────────────────────────────────────────
{
  const ORIGIN = 'https://u.pages.dev';
  const html = await (await worker.fetch(new Request(ORIGIN + '/info/' + UUID), env, {})).text();
  check('user portal has #btnLineSub and #cfgs', html.includes('id="btnLineSub"') && html.includes('id="cfgs"') && html.includes('id="lineSubCard"'));
  check('user portal inlines lineSubClient', html.includes('function lineSubClient(probe)'));
  const errors = [];
  let urls = [];
  const dom = new JSDOM(html, { url: ORIGIN + '/info/' + UUID, runScripts: 'dangerously', pretendToBeVisual: true,
    beforeParse(window) {
      urls = stubFetch(window, worker, ORIGIN, {
        aliveHost: 'u.pages.dev',
        aliveIps: ['104.16.132.229', '188.114.97.6', '188.114.98.0'],
      });
      window.confirm = () => true;
      window.addEventListener('error', (e) => errors.push(e.error ? String(e.error.stack || e.error) : e.message));
      window.console.error = (...a) => errors.push(a.join(' '));
    } });
  const { window } = dom; const { document } = window;
  await sleep(300);
  check('user portal: no JS errors on load', errors.length === 0, errors.join('\n').slice(0, 400));
  const btn = document.querySelector('#btnLineSub');
  check('user portal: button exists', !!btn);
  if (btn) btn.click();
  let flags = null;
  for (let w = 0; w < 60 && !flags; w++) { await sleep(250); flags = window.__lineSub || null; }
  check('user portal: settled', !!flags, JSON.stringify(flags).slice(0, 240));
  check('user portal: pages.dev → dial=1', flags && flags.dial === true && /dial=1/.test(flags.query), flags && flags.query);
  check('user portal: no op/fw/cdn (no SIM, no chooser)', flags && !/op=/.test(flags.query) && !/fw=/.test(flags.query) && !/cdn=/.test(flags.query), flags && flags.query);
  check('user portal: did not call owner APIs', urls.every((u) => u.indexOf('/api/self') < 0 && u.indexOf('/api/scan-ops') < 0 && u.indexOf('/api/svc-test') < 0), urls.filter((u) => /\/api\//.test(u)).join(','));
  const out = document.querySelector('#lineSubOut');
  check('user portal: matching link shown', !!out && (out.querySelector('[data-copy]') || /dial=1/.test(out.textContent)), out && out.innerHTML.slice(0, 200));
}

process.exit(failures ? 1 : 0);
