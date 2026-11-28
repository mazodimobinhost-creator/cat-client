# Android failure report (7d1ce74)


## files with compile errors
## log tail
### panel-tests.log
  ✓ the JVM tests for the policy ship in the unit-test source set
  ✓ all 5 watchdog strings exist in English and Persian
  ✓ …with matching placeholders in both languages
  ✓ the policy tests cover the anti-flap rules (one failure is noise, one success resets)

orbot engine: 53 passed, 0 FAILED
(node:3415) [MODULE_TYPELESS_PACKAGE_JSON] Warning: Module type of file:///home/runner/work/cat-client/cat-client/app/src/main/assets/panels/catclient.worker.js is not specified and it doesn't parse as CommonJS.
Reparsing as ES module because module syntax was detected. This incurs a performance overhead.
To eliminate this warning, add "type": "module" to /home/runner/work/cat-client/cat-client/package.json.
(Use `node --trace-warnings ...` to show where the warning was created)
✓ admin/admin login still works (default kept)
✓ user created with firstUseDays=30 and no expiry yet
✓ pending user sub works (not expired)
✓ pending user sub has no expire= yet
✓ first connection is admitted
✓ first connection starts the 30-day clock (stored)
✓ later connections do not write KV again
✓ listed user now shows a real expiry
✓ per-user IPs kept with their exact ports
✓ user sub uses the user IP with its exact port 11111
✓ user sub never re-ports a pinned IP to 443/80
✓ per-user IP list capped at 20
✓ empty list clears per-user IPs (back to panel IPs)
✓ fw preset stored
✓ Irancell F&F user link uses 188.114.98.0 + fp=unsafe
✓ the same user's Clash link still works (preset skipped)
✓ unknown preset id is rejected to automatic
✓ manifest served as application/manifest+json
✓ manifest standalone with an icon
✓ icon is an SVG
✓ panel page links the manifest
✓ panel has ⚡ quick user, install button, first-use switch, preset and IP fields
✓ fa + en strings for the new fields
Not implemented: Window's scrollTo() method
✓ UI loads without JS errors
✓ ⚡ quick user: 30 days from first connection, both protocols
✓ ⚡ quick user opens its links drawer
✓ pending user shows «from first connection» in the list
✓ first-use switch is on for a pending user
✓ preset select lists automatic + the 5 operator profiles
✓ saving sends firstUseDays=45, days=0, preset and the exact IP:port list
✓ «5 fastest» fills the user field fastest-first, ports kept, dead skipped
✓ still no JS errors

all devcop-parity checks passed
(node:3428) [MODULE_TYPELESS_PACKAGE_JSON] Warning: Module type of file:///home/runner/work/cat-client/cat-client/app/src/main/assets/panels/catclient.worker.js is not specified and it doesn't parse as CommonJS.
Reparsing as ES module because module syntax was detected. This incurs a performance overhead.
To eliminate this warning, add "type": "module" to /home/runner/work/cat-client/cat-client/package.json.
(Use `node --trace-warnings ...` to show where the warning was created)
✓ admin/admin login still works
✓ Best Ping is appended LAST (config #1 keeps its meaning)
✓ Best Ping holds every other config as bp-N exits
✓ leastPing balancer over bp- with fallback
✓ observatory probes through the tunnel (generate_204, interval 30s)
✓ the catch-all routes to the balancer, not to a single proxy
✓ direct/block still present (iran bypass / ads rules keep working)
✓ exact ports kept inside Best Ping (2053 stays 2053, 8443 stays 8443)
✓ ?bp=0 removes Best Ping from one link
✓ one exit (VLESS+Trojan on one IP:port) never gets a Best Ping wrapper
✓ bestPing setting can be switched off, interval is clamped to ≥10
✓ setting off → no Best Ping; ?bp=1 forces it back for one link
✓ sing-box ws outbounds carry max_early_data=2560 + Sec-WebSocket-Protocol
✓ sing-box path is untouched (proxyip pins in the query keep working)
✓ custom config needs the owner login
✓ custom: exact port from the address wins (2053, not 443)
✓ custom: 2053 → TLS automatically, SNI = Host = worker
✓ custom: default path is the deployment path with ed=2560
✓ custom: Xray JSON is a full config with the same exit
✓ custom: sing-box outbound with early data + utls
✓ custom: Clash snippet present with ws-opts + servername
✓ custom: 8080 → no TLS automatically (Cloudflare plain port)
✓ custom: TLS forced on a plain port is warned about
✓ custom: IPv6 is bracketed in the link, trojan uses the trojan password
✓ custom: random BPB-style path /vl/<16-32>, no ed when switched off
✓ custom: random-case SNI still names the worker (case-insensitive)
✓ custom: fingerprint is honoured
✓ custom: the worker data plane accepts the random path (101 or a WebSocket answer)
✓ custom: a path the data plane would reject is refused up front
✓ custom: an accepted own path keeps its query and gains ed=2560
✓ custom: fragment → freedom fragment outbound + dialerProxy in Xray, tls_fragment in sing-box
✓ custom: ECH wins over fragment and the case trick (both switched off, warned)
✓ custom: SNI ≠ Host is warned about (Cloudflare 403)
✓ custom: invalid address / port / fragment are rejected with a reason
✓ custom: built for a panel user → that user’s own id in the link
✓ custom: unknown user → 404
✓ custom: an empty form still builds a working worker-domain config
✓ panel page has the 🧪 custom config card + builder button
✓ panel page has the Best Ping switch
Not implemented: Window's scrollTo() method
✓ UI: panel loads without JS errors
✓ UI: the card says what it is in plain words (title + hint translated)
✓ UI: the form sends exactly what was picked
✓ UI: link + Clash + sing-box + Xray boxes, each with a copy button
✓ UI: the «port from the address» warning is shown in words, not as a key
✓ UI: «custom path» reveals its field
✓ UI: a rejected path shows a plain error and no outputs
✓ UI: still no JS errors
all bestping-custom checks passed
✓ no KV → 503 with an honest reason
✓ non-Cat body is rejected (400)
✓ GET on the public endpoint → 405
✓ a Cat report is kept (one KV write)
✓ second report from the same IP within a minute → 429
✓ rate-limited report costs no KV write
✓ stored item keeps operator/engine/kind/status
✓ unknown fields (server, uuid) are dropped
✓ angle brackets are stripped from free text
✓ oversized report is refused
✓ owner view needs sign-in
(node:3442) [MODULE_TYPELESS_PACKAGE_JSON] Warning: Module type of file:///home/runner/work/cat-client/cat-client/app/src/main/assets/panels/catclient.worker.js is not specified and it doesn't parse as CommonJS.
Reparsing as ES module because module syntax was detected. This incurs a performance overhead.
To eliminate this warning, add "type": "module" to /home/runner/work/cat-client/cat-client/package.json.
(Use `node --trace-warnings ...` to show where the warning was created)
✓ owner view lists the report and per operator × engine stats
✓ owner can clear reports
✓ daily cap → 429 without a write
✓ panel page has the reports section + loader
✓ section text exists in Persian and English

app report: all passed
### step18.log
✓ health: proxyip probe uses relay template (trace via CF host)
✓ health: proxyip 403 → relay NOT healthy (http 403)
✓ health: silent endpoint → no-http-response
✓ health: px probed on its OWN port (8443)
✓ health: addr with :port suffix split defensively (port honored)
✓ health: hint explains entry-port vs relay-port
✓ socksRelayList parses socks5://user:pass@ip:port, skips CF relays
✓ dial plan: CF target → CF relays then socks
✓ dial plan: non-CF target → socks FIRST then direct then CF relays
✓ sub: 🧦 config emitted with an encoded relay reference (never the credentials)
✓ sub: the 🧦 path exposes no username or password
✓ health: socks probe ok (no auth)
✓ health: socks probe with user:pass auth
✓ health: socks method rejected → relay✗ with reason
✓ panel: socks placeholder mentions socks5:// form
✓ panel: IPCheck.ing exit-test link + hint
✓ panel inline script parses (no syntax errors)
✓ svc: gemini through 🧦 socks-first chain → open
✓ svc: gemini dialled the SOCKS relay (not direct/CF)
✓ svc: CF egress refused by Google → ⚠ 403 verdict
✓ panel: 🧪 service-test button + gemini hint + chips row
✓ svc: default host list covers Gemini/ChatGPT/X/YouTube
✓ fm/cs: TLS links carry cs= and fm= (two-stage fragment profile)
✓ fm/cs: fm payload is valid JSON with two fragment stages
✓ fm/cs: :80 plain links stay clean (no fm)
✓ fm/cs: toggle off → legacy links
✓ fm/cs: CIPHER_SUITES_DEFAULT is a colon-separated TLS list
✓ Irancell F&F preset pins 188.114.98.0 and Xray TLS options
✓ Irancell F&F uses BlueKnight finalMask + exact cipher suites
✓ Irancell F&F also emits a Trojan URI with the same exact TLS profile
✓ Xray JSON carries preset fingerprint, ALPN, cipher suites and finalmask
✓ F&F finalmask replaces (does not stack with) survival Fragment outbound
✓ MCI ECH preset emits its documented address, ECH resolver and no F&F
✓ MCI IPv6 + F&F preset pins IPv6 and omits the Irancell-only cipher list
✓ MCI IPv6 preset uses 2a06:98c1:3101::6812:202f + chrome and clears ECH/FM/CS
✓ Irancell F&F 188.114.98.0 + XHTTP sets h2,http/1.1 ALPN and F&F mask/ciphers
✓ Clash rejects an Xray-only firewall preset instead of silently dropping finalmask
✓ sing-box rejects an Xray-only firewall preset instead of silently dropping finalmask
✓ firewall presets are per-link and do not persist into panel settings
✓ v6: 2606:4700 endpoints are recognized CF IPs
✓ v6: defaults include IPv6 endpoints
✓ v6: sub emits bracketed IPv6 endpoint link
✓ svc: hosts cover ChatGPT, Claude, Gemini web + API and AI Studio
✓ svc: 404 on an API root counts as reachable (open)
✓ panel: v6 accepted hint + svc exit chip handler
✓ src: mixed (default) keeps the owner IPs and the host anchor
✓ src: qos drops non-Cloudflare IPs and bare domains
✓ src: qos never empties the sub (list left intact when nothing is a CF IP)
✓ src: host serves only the worker hostname
✓ src: custom serves only ?addr=
✓ panel: entry-source picker, note box and src= link param
✓ latency: per-country P50/P95 sorted, dead IPs excluded
✓ panel: latency card container + title + neighbor badge + svc note
✓ panel: best-ms summary wired
✓ panel: inline script still parses
✓ neighbor: import ok with neighborIps
✓ neighbor: flagged IP gets src=neighbor
✓ neighbor: regular scanner IP keeps src=scanner
✓ neighbor: crown badge wired in UI
✓ stealth: one-time latch defaults panelPath=panel
✓ stealth: explicit path respected
✓ stealth: opting out stays off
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

1 FAILED
- line test recommends Cat fragment from this browser’s jitter
