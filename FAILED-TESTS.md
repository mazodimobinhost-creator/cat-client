### npm test failure excerpt
```
# - panel version is 6.92.0
# - Irancell F&F preset pins 188.114.97.6 and Xray TLS options — vless://11111111-2222-4333-8444-555555555555@188.114.98.0:443?encryption=none&security=tls&type=ws&host=catpanel-demo.workers.dev&path=%2Fvl%2F73atqjr5mmk1yojdcOYueuH%3Fed%3D2560&sni=catpanel-demo.wor
# - Irancell F&F also emits a Trojan URI with the same exact TLS profile
# Subtest: scripts/panels/cat-panel.test.mjs
not ok 15 - scripts/panels/cat-panel.test.mjs
  ---
  duration_ms: 1703.488052
  type: 'test'
  location: '/home/runner/work/cat-client/cat-client/scripts/panels/cat-panel.test.mjs:1:1'
  failureType: 'testCodeFailure'
  exitCode: 1
  signal: ~
  error: 'test failed'
  code: 'ERR_TEST_FAILURE'
  ...
# ✓ syntax check passed
# ✓ merge keeps previous rows (table is never wiped)
# ✓ at most 8 countries sampled in one night
# ✓ at most 2 IPs probed per country (≤16 connects total)
# ✓ every sampled country has n ≤ 2
# ✓ country tags match the seeded list
--
# ✓ no JS errors overall
# ✓ login page has form
# 1 FAILED
# Subtest: scripts/panels/panel-dom.test.mjs
not ok 47 - scripts/panels/panel-dom.test.mjs
  ---
  duration_ms: 13013.344813
  type: 'test'
  location: '/home/runner/work/cat-client/cat-client/scripts/panels/panel-dom.test.mjs:1:1'
  failureType: 'testCodeFailure'
  exitCode: 1
  signal: ~
  error: 'test failed'
  code: 'ERR_TEST_FAILURE'
  ...
# ✓ worker source parses
# ✓ panel page carries exactly one inline script
# ✓ inline script is not empty
# ✓ inline panel script parses (a broken script kills every button)
# ✓ every <form> has exactly one submit handler (none = a dead Save, two = racing PUTs)
# ✓ every submit handler belongs to a real <form>
```
FAIL cat-panel
```
✓ panel: manual-add card wired
✓ panel: inline script still parses (manual add)
✓ panel path: settings PUT ok
✓ panel path: / redirects transparently
✓ panel path: /panel serves the real login
✓ panel path: unknown path is ordinary 404
✓ stealth: robots.txt quiet
✓ stealth: reset to legacy open
✓ manual: import ok
✓ manual: src=manual stored
✓ beta58: stealth on for routing tests
✓ beta58: /?ips= hops to the real panel path
✓ beta58: /?p= quick-login hops to /panel
✓ beta58: plain / redirects transparently
✓ beta58: panel entry nudges the repo pools
✓ beta58: sub hit nudges the repo pools
✓ beta58: stealth reset
✓ beta58: ?ips= never auto-imports
✓ beta59: Patterniha free-preset / MITM / Serverless preset are off the owner path
✓ beta59: ECH field note on the toggle
✓ beta59: inline script still parses
✓ dns cache: roundtrip
✓ dns cache: miss returns null
✓ cooldown: attempts listed before
✓ cooldown: relayAttempts still returns all (filtering happens at dial)
✓ cooldown: relayCool flags the failed one
✓ cooldown: direct dial never cools
✓ cooldown: socks relays cool too
✓ t.me socks: plain link parses
✓ t.me socks: auth link parses
✓ sub query tolerates &amp; links (Telegram copy)
✓ ext sub fetch sanitizes &amp;
✓ generated TLS configs put the worker host into the sni param (Cloudflare answers 403 on a mismatch)
✓ 30 addresses still yield plain-port entries (entry limit is shared between waves)
✓ wave rotation keeps address diversity (>= 12 distinct addresses)
✓ entry limit still respected with many addresses
✓ owner IPs lead a sub that also carries free library IPs
✓ free library IPs still appear, on :443, behind the owner
✓ ?norepo=1 still drops the library IPs
✓ edge-telemetry returns privacy-safe request.cf diagnostics
✓ sub response emits ETag header
✓ sub response returns 304 Not Modified on matching If-None-Match
✓ ?portal=1 renders browser subscription portal with ISP presets and iOS CoreForge
✓ /ios/dns.mobileconfig serves Apple DNS profile
✓ /ios/pac serves iOS LAN PAC script
✓ pair claim is public and rejects a junk code
✓ pair start without session is 401
✓ pair start returns a 6-char Cat code
✓ pair claim reports cat-panel + live version
✓ pair code is single-use
✓ studio GET without session is 401
✓ studio starts with no WARP and no MASQUE
✓ studio WARP uses official 443 first and does not echo the raw key field
✓ studio MASQUE is a separate 443 aether share, not the WARP conf
✓ helper keeps 443 first on both studios

3 FAILED
- panel version is 6.92.0
- Irancell F&F preset pins 188.114.97.6 and Xray TLS options — vless://11111111-2222-4333-8444-555555555555@188.114.98.0:443?encryption=none&security=tls&type=ws&host=catpanel-demo.workers.dev&path=%2Fvl%2F73atqjr5mmk1yojdcOYueuH%3Fed%3D2560&sni=catpanel-demo.wor
- Irancell F&F also emits a Trojan URI with the same exact TLS profile
```
PASS ccq
PASS ech
FAIL panel-dom
```
✓ تغییر ریجن opens #v-region (card on that page) and closes the drawer
Not implemented: Window's scrollTo() method
✓ menu item switches view + closes
✓ no bottom nav in DOM
Not implemented: Window's scrollTo() method
✓ settings = 10 topic cards
✓ card titles rendered (fa)
✓ chain card separate from deploy card
✓ chain card comes before telegram card
Not implemented: Window's scrollTo() method
✓ service-proof card present
✓ scan page has a tab bar (scanner / panel IPs / pools / sources / app)
✓ «nodes» link opens Clean IP → panel IPs tab
Not implemented: Window's scrollTo() method
✓ tab click switches cards
✓ loc page tabs exist and spoof cards moved into it
✓ tools page holds the survival pack + DNS lab as tabs
✓ builder: numbered steps + optional firewall section
✓ sidebar lists the IP list (nodes → panel IPs tab) and has no spoof page
Not implemented: Window's scrollTo() method
✓ dashboard marquee strip
✓ iOS motion CSS present
✓ manual add: 3 entries stored
✓ manual add: list grew by 3
✓ manual add: src=manual badge
✓ survival pack card + button are present
✓ survival button applies fallback settings
✓ survival button renders shareable ?survive=1 link
✓ survival has raw, base64, Clash, sing-box and Xray format links
Not implemented: Window's scrollTo() method
✓ builder shows status, content type + CF-Ray when subscription request fails
✓ builder does not expose the raw response body
✓ builder counts successful URI lines
✓ builder preview contains generated configs
✓ builder distinguishes a successful but empty HTTP response
✓ builder exposes four firewall presets and an editable entry IP
✗ Builder links the Irancell profile, its suggested IP and Xray endpoint per-link — https://p.workers.dev/sub/11111111-2222-4333-8444-555555555555?fw=irancell-ff&ech=0&addr=188.114.98.0&limit=24 | https://p.workers.dev/xray/11111111-2222-4333-8444-555555555555?fw=irancell-ff&ech=0&addr=188.114.98.0&limit=24
✓ Builder shows Xray import and hides incompatible Cat Client/Hiddify buttons
✓ Builder keeps the editable IP in the profile link
✓ Builder clears profile-only state when reset to default
✓ Builder firewall selection never persists into settings
✓ WhiteDNS Resolver & DNS Tunnel Lab card is present in scan view
✓ WhiteDNS Lab generates CottenMax, StormDNS, Soar, DNSTT and DoQ/DoH3 lines
Not implemented: Window's scrollTo() method
✓ 🔗 link page opens from the sidebar
✓ … lists «no linked panel yet» from GET /api/links
✓ «make code» shows a CATLINK1- code
✓ pasting the code in the same panel shows a clear refusal
✓ the plain-words guide is on the page
✓ repo picker: candidates listed with a result each
✓ repo picker: «add» appears once something answered
✓ repo picker: exactly the 3 that answered are added, each on :443 (instant refusal + timeout left out)
✓ ECH: fetched names and DNS fill the boxes
✓ ECH: combine = UDP for each DNS + DoH only where the resolver has an IP certificate, no tcp://
✓ ECH: «save» stores the list in the panel settings
✓ user modal has the auto-reset field
✓ Reality card hidden on a Cloudflare panel
✓ no JS errors overall
✓ login page has form
1 FAILED
```
PASS wizard
PASS multipart-upload
PASS chain-protocols
PASS android-guard
PASS link-shape
PASS panel-integrity
PASS kv-persistence
PASS panel-update-contract
PASS panel-selfupdate
PASS sni-host
PASS proxyip-sub
PASS proxyip-dataplane
PASS addr-port-query
PASS proxyip-feeds
PASS browser-probe
PASS ws-probe
PASS survival
PASS hostile-env
PASS content-type
PASS paste-artifact
PASS secrets-tokens
PASS quicklink-version
PASS chain-tunnel
PASS sni-lab
PASS builder-link-repro
PASS devcop-parity
PASS bestping-custom
