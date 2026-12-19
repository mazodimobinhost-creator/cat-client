# Changelog

All notable changes to Cat Client are documented here. The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/); versions follow the app `versionName`. Detailed Persian release notes live in [`docs/release-notes-*.md`](docs/).

## [Unreleased]

## [1.10.0-beta348] — 2026-12-19 (Panel 6.99.1)

Every app tab follows the Drive mock chrome: Warp wheel, gradient pills, 26px cards, shortcuts.

### Changed
- **ضدسانسور:** Cat Warp dial (MASQUE / WG / Gool / Psiphon / Tor) + «تست روی این خط».
- **سرورها:** gradient «تست همه»; selected rows use cyan outline.
- **خانه:** 2×2 tiles + میانبرها under the map/eye.
- **کلود / پنل:** accent buttons are the mock cyan gradient; KPI cards already navy.

## [1.10.0-beta347] — 2026-12-19 (Panel 6.99.0)

Force the Drive-mock look: navy panel, 2D map + almond cat-eye home. Saved light/Pixel prefs no longer hide it.

### Changed
- **Panel 6.99.0:** `:root` navy `#080F24` / `#38BDF8`; always fold `clean`/`daylight` (and stale `catTheme` cookies) to aurora; 2×2 KPI cards at 26px radius.
- **Cat home:** flat world map behind a 188×132 almond eye with gold rim; dark theme + Cat design applied once on upgrade.

## [1.10.0-beta346] — 2026-12-19 (Panel 6.98.9)

Drive-mock look on the live panel and Cat home — not a light restyle.

### Changed
- **Panel 6.98.9:** dark aurora default, jelly nav blob, 26px cards, 28px KPI numbers, 176px IP radar, colour-wave on skin change, 70px mobile dock. VPN/worker logic unchanged.
- **Cat home:** 3D globe behind the almond eye (132dp, pointer tracking), status + timer under the hero, always-on location card, equal-width labelled dock.

## [1.10.0-beta345] — 2026-12-19 (Panel 6.98.8)

Mock look: SVG flags, user avatars, cat-eye connect.

### Added
- **Panel SVG flags:** circular `.rflag` marks (IR uses the cat, not a sun-lion); scan/loc/VIP/users use them instead of emoji chips.
- **User avatars:** hashed-colour initials on user rows, cards, dashboard and the public user page.
- **Cat-eye home:** new App design «Cat eye» (default) — almond connect control from the Drive mock. Pixel / Portal / Old stay available.

### Changed
- **Panel 6.98.8:** glass nav icons (Kubai-style chips) and a small IP radar next to current location.

## [1.10.0-beta344] — 2026-12-19 (Panel 6.98.7)

Owner: see the Gmail that created each panel; tap Update on that card.

### Added
- **Gmail on each panel card:** the Cloudflare login used at create is stored and shown (backfilled from the saved token for older panels). The panel About/overview row shows the same address when `CF_ACCOUNT_EMAIL` is bound.
- **Manual update on each card:** full-width «آپدیت پنل» / Update panel, matching the Drive HTML cloud tab — still never asks for a Cloudflare token.

### Changed
- **Panel 6.98.7:** overview shows create-time Gmail when bound; ⚡ / app update still use the bound token.

## [1.10.0-beta343] — 2026-12-18 (Panel 6.98.6)

Owner: panel updates itself. Never ask for a Cloudflare token again.

### Changed
- **Panel 6.98.6 auto-update:** 12h cron + opening the panel apply GitHub Latest when `CF_API_TOKEN` is already bound. The ⚡ button no longer prompts for a token.
- **App:** on launch, silently updates known panels using the phone-stored create token (re-binds the Worker secret). No token dialog on failure — clipboard last resort only.

## [1.10.0-beta342] — 2026-12-18 (Panel 6.98.5)

Owner: see what actually connects on this line, then deliver one matching sub.

### Added
- **Panel 6.98.5 line → sub:** from the user portal and admin Tools, the browser measures TLS ports and a few edges on this line (VPN off). One subscription is built with the existing flags (`?dial=` `?fam=` `?op=` `?fw=` `ports=` `addr=`). Empty `fam` does not inject v6. The worker does not invent a SIM from `/api/self` / colo / scan-ops ASN. No extra CDN/carrier chooser.

## [1.10.0-beta341] — 2026-12-18 (Panel 6.98.4)

Owner: DialMode for pages.dev without a custom domain; dual-stack IPv4+IPv6 subs.

### Added
- **Panel 6.98.4 DialMode:** `?dial=1` emits TLS-only configs tagged `🎭 Dial` with SNI = Host. Cat Client sends a decoy ClientHello (`chatgpt.com`) then the real pages.dev handshake, so `*.pages.dev` works without a custom domain (not applied to Shadowsocks or plain ports).
- **Dual-stack IPv4+IPv6:** default mixed and `?fam=dual` inject IPv6 when missing and interleave families so v6 is not dropped by the entry limit. Builder has an IPv4+IPv6 dual button.

## [1.10.0-beta340] — 2026-12-19 (Panel 6.98.3)

Owner: Custom CDN (Fastly/Gcore/Akamai) with Host+SNI, separate MCI/Irancell IP pools, scanner WebSocket 101.

### Added
- **Panel 6.98.3 Custom CDN:** Settings → Fastly / Gcore / Akamai each take addresses + Host on that CDN + SNI with a valid cert. Configs and `?cdn=fastly|gcore|akamai` links use that Host/SNI, not only a whitelist edge id.
- **MCI / Irancell IP pools:** dedicated lists (and `?op=mci` / `?op=irancell` subscription groups). Scanner «Save as pool» tags the selected operator.
- **Scanner WebSocket:** after TLS/page-load, probe `Upgrade: websocket` and require HTTP 101 so page-OK IPs that cannot tunnel are dropped from panel push.

### Panel 6.98.2 (ships in this APK)
- **Custom domain attach:** panel card can put the hostname on this Worker (Cloudflare API token already bound at deploy) and save it as Host/SNI. workers.dev stays a fallback.
- **Scanner page-load:** IPs that only handshake or show speed.cloudflare.com upload/download no longer outrank IPs that actually serve the worker. Panel push skips them when any page-ok row exists.
- **MCI / Irancell:** scanner SNI prefers a custom domain over workers.dev; operator start ranges expanded.

## [1.10.0-beta339] — 2026-12-14 (Panel 6.98.1)

Owner: empty SNI scanner refused to start; Clean-IP × SNI needed a typed 🧬 list.

### Fixed
- **SNI scanner hunts like the IP scanner:** Start with an empty list fills Cloudflare-fronted hosts and tests them. No typing.
- **🔗 IP×SNI without extraSnis:** the combo switch uses the built-in SNI pool when the 🧬 list is still empty.
- **Builder `?limit=24`:** 🔗 IP×SNI rides the builder limit (only a real pin of 1–2 leaves it out). 🧬 still stays off limited links (SNI ≠ Host on the worker name).

## [1.10.0-beta338] — 2026-12-13 (Panel 6.98.0)

Owner: in-app app update never appeared; scanner country flags; optional Clean IP × SNI.

### Fixed
- **In-app app update:** `GitHubReleaseClient.latest()` used to trust the GitHub `/releases` list whenever it succeeded, so a newer `docs/latest-release.json` (beta337) was ignored while Latest was still beta336. The app now picks the **newer** of the list and the pointer.

### Added
- **Panel 6.98.0 scanner flags:** each scanned IP and SNI row shows the country flag and name (via `/api/geo`).
- **Opt-in 🔗 IP×SNI configs:** address = clean IP, SNI and Host = scanned domain. Off unless the owner turns the switch on. Named apart from 💦 Clean IP, 🎯 ProxyIP, and 🧬 SNI.

## [1.10.0-beta337] — 2026-12-13 (Panel 6.97.0)

Owner: users vanished after update; usage hidden without a quota; SNI scanner like the IP scanner.

### Fixed
- **Users survive panel/app update:** in-place update refuses to bind a new empty CAT_KV (that wiped `cat:v6:users`). Recovery no longer overwrites a good local user snapshot with `[]`, and restore writes the full user object (quota, protocols, IPs, exits) via `/api/backup`.
- **Usage always visible:** traffic is metered for every user, not only those with a quota. The panel list, dashboard, `/info` page, and `subscription-userinfo` on the sub link show real upload/download (unlimited still has `total=0`).

### Added
- **Panel 6.97.0 SNI scanner:** same UX as the clean-IP scanner (ping beside each host, tick, inject). Picks land in the sub as **🧬 SNI · host** — names distinct from 💦 Clean IP and 🎯 ProxyIP.

## [1.10.0-beta336] — 2026-12-13 (Panel 6.96.0)

Owner: «پیدا کن» for countries wanwu does not list (ES/RO/CZ/AE/…).

### Changed
- **Panel 6.96.0:** country Find always has candidates — `ProxyIP.{CC}.CMLiussss.net` plus miladjahani/Milizeroooo scanned pool (`CC|host:port`) and NiREvil’s daily table, not only wanwu `{CC}.txt` (that repo has 18 countries and no ES/RO/CZ/AE/TR). Hostnames are tested first. Cloudflare anycast IPs are still skipped.

## [1.10.0-beta335] — 2026-12-13 (Panel 6.95.0)

Owner: stay on the country you picked, grouped clean IPs, manual Cloudflare domain, 120 Hz.

### Changed
- **120 Hz:** the app asks the display for its highest refresh rate (120 Hz on phones that have it) so home and the in-app panel stop feeling capped at 60 Hz.
- **Panel 6.95.0:** picking Japan (or any country) **pins** it — subscriptions and ProxyIPs no longer drift to DE/US the next day. The fallback dropdown can still unlock auto-switch. Existing panels that already had a preferred country are migrated once to a pin.
- **Clean IPs:** the list is grouped by country (pinned country first, untagged last).
- **Cloudflare panel:** Settings has a **manual domain** field. Configs use that name as Host and SNI (usually better than `workers.dev`).

## [1.10.0-beta334] — 2026-12-13 (Panel 6.94.0)

Owner: countries that actually connect, giant panel scanner, healthy free subs.

### Changed
- **Cat Warp:** Aether 2.5 URI knobs (`handshake_via` any ISO country, `nat64` NL/GB/FI/US, several MASQUE SNI). Native core is still WhiteAesther 2.4.0; extra JSON is ignored until a reviewed core bump. h3 is forced for handshake-via; gool/WOM for a NAT64 country. WhiteAestherMobile 1.19.0 was reviewed (JNI names unchanged, PQ H2/H3) and is **not** pinned: it is not Aether 2.5 and this sandbox cannot rebuild the `.so`.
- **Cat Warp:** Psiphon country picker uses the full region list (HK/KR/MX/ZA/AE/UA/IL/NZ/…). Handshake-via and NAT64 pickers in the editor.
- **WARP hunt:** known Cloudflare UDP peers + Amnezia junk presets (Varvara-style), public peers only.
- **Proton:** if the account API is blocked, retry through local SOCKS (mihomo 2080, Aether 1819). Country labels for any ISO code, not only the free eight.
- **Free feeds:** eight more public subscription sources (Iran mix, HiN, OpenRay, …). Fetch/import TCP-probes share-links on this line and keeps the ones that accept a handshake (falls back to the untested list if the ISP blocks outbound TCP).
- **Panel 6.94.0:** country library is the full ISO list. Giant scan tests every country (feed-rich first) with proven `/cdn-cgi/trace` loc. Wanwu ProxyIP per CC + extra mirrors. Aether builder handshake-via / Psiphon country are full ISO selects. Cloudflare placement catalog expanded (including `azure:turkeycentral`).
- **VPS:** `vps/any-linux.sh` installs WireGuard on Debian/Ubuntu/Alpine. Not for free PaaS that bans VPN.

## [1.10.0-beta333] — 2026-11-30 (Panel 6.93.0)

Owner: one-tap remembers the engine that worked on this line; Proton only with saved configs.

### Changed
- **Connect:** one-tap stores which engine reached Started on this Wi-Fi or operator and tries that first next time. Two misses in a row go back to the default order.
- **Proton:** included in one-tap only when this phone already has Cat Proton configs. No sign-in, no OpenVPN.

## [1.10.0-beta332] — 2026-11-30 (Panel 6.93.0)

Owner: one-tap also tries Opera and VeePN.

### Changed
- **Connect:** one-tap order is WARP → Opera (SurfEasy HTTPS) → VeePN (Cat Free Proxy) → Psiphon → Tor. First TUN that comes up stays.
- **Opera:** anonymous SurfEasy device, server discovery, ordinary Cat `https://` CONNECT-over-TLS links (same path as Free Proxy).

## [1.10.0-beta331] — 2026-11-30 (Panel 6.93.0)

Owner: one-tap actually brings a TUN up.

### Changed
- **Connect:** one-tap waits until Started or a real failure (60 s WARP, 95 s Psiphon, 60 s Tor) instead of killing a still-starting engine at 20/35 s.
- **Psiphon:** Cat's own library is tried **direct** first (no WARP upstream, QUIC allowed). WARP → Psiphon remains the fallback. Iran no longer needs WARP before Psiphon can connect.

## [1.10.0-beta330] — 2026-11-30 (Panel 6.93.0)

Owner: Cloady panel users persist on a real volume; one-tap connect on Cat engines.

### Changed
- **Cloady:** GitHub deploys ship `docker-compose.yml` so Cloady creates a 1Gi volume at `/app/cat-data`. Extra panel users survive container recycle. Zip-only apps still need Settings → Resources at that path.
- **Connect:** anti-censorship tab has a separate one-button Auto: WARP, then Psiphon, then Tor if Orbot is up. First TUN that comes up stays.

## [1.10.0-beta329] — 2026-11-28 (Panel 6.93.0)

Owner: lower real RTT, ship Mihomo v1.19.34.

### Changed
- **Mihomo** `v1.19.30` → `v1.19.34` (TUN auto-route fix, TFO on current Go, HTTP CONNECT leftover bytes). FlClash AWG3/DPI patches ported onto the new lazy-init WireGuard. EasyTier stays off (`no_easytier`) — Cat has no EasyTier UI.
- **TUN stack:** `gvisor` → `mixed` so TCP uses the system stack (Clash Meta default). UDP still gvisor.
- **Sniffing** on by default (route-only) so Iran-direct/ads apply to apps that skip system DNS.
- **Panel remarks:** scanner RTT is appended when known (`· 45ms`). Line test still only *suggests* Fragment.

## [1.10.0-beta328] — 2026-11-28 (Panel 6.93.0)

Owner: connect like Aras / v2rayNG / V2Box / PatchNG — last saved node, TUN up, stay up.

### Changed
- **Connect:** uses the last imported subscription immediately (no wait for a stale refresh). Split-tunnel Off no longer scans every installed app before TUN.
- **Connect:** no HTTP 204 / delay test before the tunnel. Other apps pick the node and bring TUN up; ping runs in the background.
- **Stay connected:** a missed 204 no longer restarts or drops the VPN. Radio blips no longer flip the button back to Connecting.

## [1.10.0-beta327] — 2026-11-28 (Panel 6.93.0)

Owner: connect like other clients — TUN up without waiting for Google 204.

### Changed
- **Connect:** health/ping use Cloudflare first (`cp.cloudflare.com`), not Google. A missed HTTP 204 no longer aborts the tunnel (v2rayNG/Clash/Hiddify do not wait for a page before Connected). First health wait is 3 s, then the session stays up.
- **Automatic:** if no node returned 204, the first selectable node is still used instead of failing the whole connect.

## [1.10.0-beta326] — 2026-11-28 (Panel 6.93.0)

Owner: Irancell connect, ProxyIP countries, panel locations.

### Fixed
- **Connect:** Cloudflare 204/trace is probed first. A failed probe no longer waits on a 200 KB download, so Irancell DPI cannot stall 9 s then hop the tunnel off.
- **Panel ProxyIP:** the daily NiREvil table now keeps the real country of each IP (Brussels → BE, Dubai → AE, …). «Find» for a country can actually match the 66-country feed.
- **Panel locations:** the country picker is every named country, not a 25-country stub.

### Changed
- **Panel 6.93.0:** default clean IPs include Irancell edge `188.114.98.0`. F&F builder preset uses that address. Cloady region list includes Singapore (SIN1).

## [1.10.0-beta325] — 2026-11-28 (Panel 6.92.0)

Owner: free V2Ray feeds, Cloady host, Xray-core pin.

### Added
- **Free configs:** DigiHub + ConfigForge GitHub feeds next to the existing Cat Feed sources.
- **Cloud catalog:** NightLine, Zarp, and Foxhole as GitHub guides (not bundled engines).
- **Cloady:** free-tier Node host card (GitHub + Dockerfile, `*.cloady.io`, Germany / US East / US West).

### Changed
- **Xray-core** `v26.10.31` → `v26.11.9` (app engine pin and node Reality download). Mihomo stays `v1.19.30` (FlClash patches). Panel stays `6.92.0`.

## [1.10.0-beta324] — 2026-11-17 (Panel 6.92.0)

Owner: Cat design file — navy / sky-blue panel + app.

### Changed
- **App:** Dashdark navy/sky tokens (`#080F24` / `#38BDF8` dark, `#F0F7FF` / `#0284C7` light). Default accent is sky. Globe arc uses the same sky accent.
- **Panel:** `:root`, `clean`, `ocean`, and `daylight` skins follow the same palette. Other skins stay.

## [1.10.0-beta323] — 2026-11-16 (Panel 6.92.0)

Owner: finder connect while scanning; Amnezia → MASQUE; spoof wraps real config.

### Changed
- **Method finder:** Connect appears as soon as a method is green. Do not wait for the whole scan.
- **Amnezia:** when WireGuard UDP is closed, a MASQUE button is on that same result.
- **Spoof:** tiny TLS records on your vless/trojan/vmess; live progress; no silent Cat Warp fallback. Forwarder DNS stays off the tunnel.

## [1.10.0-beta322] — 2026-11-16 (Panel 6.92.0)

Owner: Amnezia ping numbers back (ICMP vs UDP); DNS scan live progress.

### Changed
- **Amnezia ping:** ICMP to the IP is shown again (`🟡 127 ms آی‌پی · UDP بسته`). Tunnel-open is still only UDP (`🟢`).
- **Cat DNS:** resolver scan logs each IP as it is tried instead of sitting on one frozen line.

## [1.10.0-beta321] — 2026-11-16 (Panel 6.92.0)

Owner: Amnezia ping was ICMP to Cloudflare, then delay-test 0/65.

### Changed
- **Amnezia ping:** UDP reply only. ICMP to `8.6.112.x` is not a tunnel ping (looked ~120 ms green, then WireGuard 0/65).
- **Amnezia connect:** do not sweep 65 WARP clones with the Mihomo delay test. If no UDP reply, say WireGuard is closed on this line instead of connecting duds.

## [1.10.0-beta320] — 2026-11-16 (Panel 6.92.0)

Owner: Cat Edge handshake progress + Amnezia live ping.

### Changed
- **Cat Edge:** the session dialog logs each host as it is tried (open/closed/ms) instead of freezing on «handshaking N hosts».
- **Amnezia:** `awg://` / WireGuard rows are timed with UDP (reply required) then ICMP — TCP connect on WARP ports always looked «closed».

## [1.10.0-beta319] — 2026-11-16 (Panel 6.92.0)

Owner: Cat Edge picker pool, method finder, share, v2rayNG-style editor.

### Changed
- **Cat Edge:** more signed-list hosts (Iran + Global — no invented countries) in a grouped picker. The paste dialog says Cat does not download a bridge; you paste a host you already have.
- **Method finder:** Hysteria2 with `obfs` and no password no longer aborts the whole delay test (`missing obfs password`).
- **Subscriptions:** copy / QR / share work for local lists, not only `https://` URLs.
- **Editor:** v2rayNG / V2Box-style sections (general, user, transport, TLS/Reality, Hysteria) instead of raw text only.

## [1.10.0-beta318] — 2026-11-16 (Panel 6.92.0)

Owner: Cat Edge every country on this line + per-config traffic. Panel 6.92.0 rides in the APK.

### Changed
- **Cat Edge:** every country in the signed list is tested on this line; only healthy places are shown and you pick which to connect. Config rows show download / upload measured on this phone.
- **Panel 6.92.0:** how-to card shows live IP / country / ProxyIP / SOCKS counts. Scan step says tick healthy IPs then «به آی‌پی‌های پنل». Menu label is «لیست آی‌پی». Public SOCKS hunt (proxifly / vakhov / `#ehGo` / live-fetch), Patterniha Serverless preset, and the skk.moe hero warning are off the owner path. Owner-pasted SOCKS only. No extra protocol. In-app «آپدیت پنل» installs this worker.
- **Panel 6.91.0:** dashboard how-to (scan → country → ProxyIP/SOCKS) sits at the top of Home, above marquee/PWA/stats. IP list is in the sidebar (opens Clean IP → panel IPs). MITM/patterniha card, Patterniha free-config preset, and SNI-spoof copy are off the normal owner path (`#swSniRot` stays in a closed details). No extra protocol.
- **Cloudflare Cat Panel:** Home how-to is scan clean IPs → pick an exit country if you want one → get ProxyIP and SOCKS (each button opens the real page). Copy-sub comes after those three. Login has no dead tab bar; first-run still `admin` / `admin`. Guarded by `scripts/panels/how-to-use.test.mjs`.
- **Names:** config remarks and user names show 🐈‍⬛ in front.
- **Panel 6.90.0:** subscription puts scanner-fast IPs first even when health-order is off; default clean list leads with QoS edges `188.114.97.6` / `188.114.96.6` / `162.159.36.1`. In-app Update panel needs this version (strictly newer than bundled 6.89.0). ~120 ms HTTP ping to Cloudflare from Iran LTE is the anycast floor — reordering cannot beat physics.

## [1.10.0-beta317] — 2026-11-15 (Panel 6.89.0)

Owner: in-app update when GitHub is blocked.

### Changed
- **Update:** finder «آپدیت برنامه», Download-in-browser always visible (kkgithub mirror), GitHub API fallback via `docs/latest-release.json` on jsDelivr. Draft field missing no longer skips every release.

## [1.10.0-beta316] — 2026-11-15 (Panel 6.89.0)

Owner: Cat Fox relay default secret is admin.

### Changed
- **Cat Fox relay:** a bare `https://….workers.dev/` uses `?secret=admin`. Copied Worker script ships `SECRET = "admin"`. Custom `?secret=` still wins. VPN traffic still not through the Worker.

## [1.10.0-beta315] — 2026-11-15 (Panel 6.89.0)

Owner: Cat Fox relay paste without `?secret=` said "invalid" and closed the dialog.

### Changed
- **Cat Fox relay:** a bare `https://….workers.dev/` is "رمز نیست" (add `?secret=`), not `invalid`. Test stays in the dialog and fills `?secret=` so the secret can be typed. 403 = wrong secret, 503 = SECRET empty in the Worker. VPN traffic still not through the Worker.

## [1.10.0-beta314] — 2026-10-09 (Panel 6.89.0)

Owner: Cat Fox Cloudflare relay on the Fox card, Free networks, and finder — not only hub item 8.

### Changed
- **Cat Fox relay** is a button on the Fox home card, a Free-networks row, and a finder entry. Same Worker URL (`?secret=`). Still not a UI clone.

## [1.10.0-beta313] — 2026-10-09 (Panel 6.89.0)

Owner: Cat Fox + Cloudflare Worker relay when Mozilla sign-in is 451/blocked. VPN traffic stays on Fastly.

### Changed
- **Cat Fox relay:** Worker script and wrap list include GitHub / jsDelivr (geo), same as the public control-plane relay. Paste `https://….workers.dev/?secret=…`. Health JSON with `ready: true` is enough. Hub row: combine with Cloudflare relay.
- Sign-in/Guardian only go through the Worker. The phone tunnel is still Mozilla Fastly. No extra-account farming, no temp-mail automation.

## [1.10.0-beta312] — 2026-10-09 (Panel 6.89.0)

Owner: Cat Edge — signed public list, real session, VMess on Cat's core. Bridges and domains paste in. Not a UI clone.

### Added
- **Cat Edge:** fetches the signed public-server envelope, opens a real session on each host, then connects `vmess://` (WS+TLS) that Cat already runs. One tap races the Iran-profile hosts. Paste a bridge or your own domain. Ports 80/1080 are refused. No skip-cert-verify.

### Notes
- **Mami** (anonymous register + signed six-method API) is not in Cat: that API is not in the public MLM tree.
- **Direct / Shroudly native** (packet desync VpnService) is not vendored. TLS-record split Cat already has (F&F / SNI lab) stays there.

## [1.10.0-beta311] — 2026-10-09 (Panel 6.89.0)

Owner: remaining MLM CONNECT methods Cat already runs, on the hub, each tap launches that engine.

### Added
- **Hub:** Cat Wind, Voidly, SSTP (VPN Gate), Cat GP, Telegram MTProto, Cat Warp (MASQUE/WG/Gool/Psiphon/Tor), FLUX/doctor, Cat Feed, 7 GitHub free-config lists, Psiphon, SNI lab. Dispatch is by id, not a fragile index.

### Notes
- Still not in Cat (need their own core): OpenVPN, Geph, Lantern 10 (`liblantern`), URnetwork SDK, GitHub Tunnel broker, Gereh chat, native NPV Tunnel files, Mami/Argo/L2TP.

## [1.10.0-beta310] — 2026-10-09 (Panel 6.89.0)

Owner: keep checking internet after connect; hop if it dies. Do not clone Ninety / UAC.

### Added
- **Quality watchdog:** after a successful connect, Cat keeps a real HTTPS 204 probe going (once a minute). Two light failures, then a full download check; if there is still no internet it hops to the next route — same Automatic / hop-limit rules as the first check. Not ping-only.

### Notes
- **Ninety** (Windows sing-box) and **UAC-SNI-Spoofer** are not cloned. NaiveProxy / TrustTunnel / AnyTLS sidecars, Windows DPI drivers, and WFP kill-switch are not in Cat. Kill switch, FakeDNS, IPv6, Scout, throughput tests, and routing were already here.

## [1.10.0-beta309] — 2026-10-09 (Panel 6.89.0)

Owner: add what Cat can actually run (IPv6, FakeDNS, Cat Scout). Do not fake OpenVPN / Mami / Argo / L2TP.

### Added
- **IPv6:** settings toggle (on by default). The TUN already captured IPv6; the core now handles it (`ipv6` + `dns.ipv6`) instead of blackholing it. FakeDNS on IPv6 uses `fake-ip-range6`. Applies immediately.

### Changed
- **Cat Scout:** hub item 9 and the feature finder open the real method finder (a request through each method, not a TCP ping). One-tap «🚀 فقط می‌خواهم وصل شوم» is unchanged.

### Notes
- **FakeDNS / routing / sniffing** were already settings. Unchanged.
- **OpenVPN, Mami, Argo, L2TP** (`ns1.rmft.tech/l2tp/sub`) are not in-app engines. OpenVPN is a VPS install script only. Mama VPN’s AmneziaWG / VLESS Reality already import as Cat configs. UAC-SNI-Spoofer overlaps Xray + Cat Warp + Cat SNI already in Cat.

## [1.10.0-beta308] — 2026-11-11 (Panel 6.89.0)

Owner: Cat's own methods must actually connect on this line.

### Fixed
- **Amnezia:** «بساز و بیاور» now takes live clean `IP:port` on this internet (exact port kept), ranks by ping, saves, and connects. If that row gives no internet, Cat tries the next itself.
- **Fanoos:** sing-box rows Cat can run are no longer skipped: Shadowsocks with `obfs` / `v2ray-plugin`, VLESS `xhttp`/`splithttp`, and WireGuard (now requested from the service too). After fetch it connects; if one fails it tries the next.
- **One tap:** «🚀 فقط می‌خواهم وصل شوم» connects on this line with no ranking dialog. A failed method is not the end — the service starts the next profile (and hops after connect when there is no internet).
- **Proton:** after sign-in, Cat turns the account’s WireGuard into AmneziaWG (junk only — Proton’s server stays vanilla) and connects; next row on fail. Plus is not faked.
- **Compile:** `connectFreeSubscription` keeps the country-pick lambda last so Fox still builds.
- **Easy connect:** after Cat builds a config it connects — Free Proxy, Voidly, Wind, SlipNet, Outline, Warp scan, 50 GB. Vanilla WireGuard becomes Amnezia junk-only first. One tap also uses configs already in the list; a failed row is not the end.

## [1.10.0-beta307] — 2026-11-11 (Panel 6.89.0)

Owner: keep the dump methods inside Cat, under Cat names.

### Added
- **Cat Fox relay:** if Mozilla sign-in is blocked, Fox can send those requests (not VPN traffic) through your own Cloudflare Worker. Paste the Worker URL with `?secret=`. workers.dev is not required.
- **Amnezia 1.5:** live clean WARP `IP:port` rows (exact port kept) plus init packets `i1`–`i5` / `itime`. Vanilla junk (`jc`) stays on the built-in rows; `s1`/`h1` are still only used when the file has them.
- **Cat Warp MASQUE:** scan tries HTTP/2 first (Hamrah), then HTTP/3, and extra `:443` edges when the H2 scan is empty.

## [1.10.0-beta306] — 2026-11-11 (Panel 6.89.0)

Owner: the map button must open the map.

### Fixed
- **Map:** the round map control on Home opens the world map again. The path diagram no longer steals that button or hides it. Tap the hop strip to reopen the diagram; ✕ still closes it.

## [1.10.0-beta305] — 2026-11-11 (Panel 6.89.0)

Owner: Home stays native; the Drive diagram only replaces the circle while connecting.

Chose **(الف)**: rewrite nothing of the dock/cards/nav. Only the hero circle swaps to `connection_path.html?app=1`. Full-page WebView (ب) would replace the native dock and was how the floating widget broke.

### Design vs `cat_home.html` (reference, not pixels)
- **Typeface:** HTML Vazirmatn — app keeps CatClient display/body/data.
- **Colour:** HTML `#0e1120` / `#6cc8ff` / `#8b8cf5` — app keeps Zed accent.
- **Hero:** HTML 216px 2D orb — app keeps Zed blob / Portal / Pixel core (3D).
- **Path card / IP / traffic / server / dock:** already native; numbers stay live, not the HTML samples.
- **Diagram:** isometric hops inside the circle only. Auto on connect; 2s ACTIVE then the circle; map FAB reopens; ✕ closes; error stays with a red node. قطع اتصال stays under the hops.

### Added
- **Circle swap:** `CatPath.load` / `setState` from the real VPN. No `addJavascriptInterface`. UUID/password/keys stay out of JSON.

## [1.10.0-beta304] — 2026-11-11 (Panel 6.89.0)

Owner: Home path must be readable and Disconnect must work.

### Fixed
- **Disconnect:** the globe is the switch again. A **قطع اتصال** button sits under the hops while connected.
- **Path:** native hops under the globe — phone → protocol → edge → exit (real IPs, never `127.0.0.1`). The WebView no longer covers the connect control.

## [1.10.0-beta303] — 2026-11-11 (Panel 6.89.0)

Owner: Connection Path in the Home globe, auto-plays when connected, no Play button.

### Changed
- **Home hero:** the Drive network diagram covers the circled blob while connecting/connected. No PLAY/STEP bar — `CatPath.setState` runs from the VPN. Cat GP uses the Google/CF front, never `127.0.0.1:10871`. Long-press disconnects.

## [1.10.0-beta302] — 2026-11-11 (Panel 6.89.0)

Owner: Connection Path on Home for the selected config, not only while the VPN is up.

### Fixed
- **Home connection path:** the Drive HTML stays on Home with `CatPath.load` of the selected config (READY). `connecting` / `connected` / `failed` follow the VPN. Disconnect or a config change reloads. Assets need file access so the page actually opens on API 26–29.

## [1.10.0-beta301] — 2026-11-11 (Panel 6.89.0)

Owner: put the Drive connection-path HTML on Home and drive it from the live VPN.

### Added
- **Home connection path (HTML):** `assets/connection_path.html` in a WebView under the location pill. After the page loads, `CatPath.load` gets real fields from the connected config (`toPathJson`) and `CatPath.setState` follows VPN (`connecting` / `connected` / `failed`). No `addJavascriptInterface`. UUID / password / keys stay out of the JSON.

## [1.10.0-beta300] — 2026-11-11 (Panel 6.89.0)

Owner: on home, when connected, show where the traffic goes — your IP, the protocol, the hops — as a short animation.

### Added
- **Home connection path:** while a config is up, a strip under the location pill draws Phone → protocol → server `IP:port` → exit. Packet moves along the hops. Uses the measured IPs (never `127.0.0.1`). Not a new home button; tap refreshes the IP like the pill.

## [1.10.0-beta299] — 2026-11-11 (Panel 6.89.0)

Owner: scan Cloudflare WARP endpoints on the phone (VPN off) and keep the working IP:port as WireGuard / Amnezia / MASQUE inside Cat Warp.

### Added
- **Cat Warp scan this line:** from the Cat Warp picker (not a new home button), walks WARP endpoints on the current network with the Cat Warp core, keeps the exact `IP:port` that answered, saves AmneziaWG `awg://auto@…` rows Cat connects, and one Cat Warp MASQUE-H2 or WireGuard config. Disconnect first. Exit is a Cloudflare IP, not a country.

## [1.10.0-beta298] — 2026-11-09 (Panel 6.89.0)

Owner: VPS scripts must actually do the work.

### Fixed
- **Cat VPS scripts:** install packages, persist `ip_forward` + iptables, open ufw if active, start Xray / `wg-quick` / OpenVPN. No more «install it yourself then run again». Iran DNAT for WG/OpenVPN is a separate `cat-iran-dnat.sh` to run on Iran, not mixed into the foreign script.

## [1.10.0-beta297] — 2026-11-09 (Panel 6.89.0)

Owner: which tunnels on VPS + this panel; OpenVPN and WireGuard.

### Added
- **Cat VPS WireGuard:** finder copies a distro `wireguard` script (keys on the VPS, prints a `.conf` Cat can paste). Optional Iran UDP/TCP DNAT so the phone dials the Iran IP. Not wg-easy. Not on the Worker.
- **Cat VPS OpenVPN TCP:** server script on the foreign VPS (static key, port 1194). Cat has no OpenVPN engine — use WireGuard in Cat.
- **Relay UDP:** iptables DNAT and Xray dokodemo now forward UDP as well as TCP (WireGuard through the Iran hop).

## [1.10.0-beta296] — 2026-11-09 (Panel 6.89.0)

Owner: Sanaei-like bits were for the VPS, not the Worker.

### Added
- **Cat VPS Xray:** finder workshop copies an Xray-core config with tagged **inbounds** (dokodemo-door), **outbounds** (freedom + direct/block) and **routing** inboundTag→outboundTag — same hops as the iptables relay. Official Xray-core only; does not install 3X-UI / RegionHop. Pick iptables **or** Xray on a port, not both.

## [1.10.0-beta295] — 2026-11-09 (Panel 6.89.0)

Owner: VPS Iran↔foreign relay + multi-location; quota/days were truncated on the subscription card.

### Added
- **Cat VPS (finder):** one script for Iran→foreign DNAT relay, extra country exits on extra ports. Not 3X-UI / RegionHop. Paste the same config in Cat with the Iran IP.

### Fixed
- **Subscription quota:** remaining GB and days left are a dedicated line (not cut off in the 2-line detail). Same `subscription-userinfo` the panel already sends.

## [1.10.0-beta294] — 2026-11-09 (Panel 6.89.0)

Owner: rows showed 127.0.0.1 + local SOCKS port; need a per-config pencil; DNSTT/SlipNet through Cloudflare as a resolver.

### Fixed
- **Connection rows:** show the public IP / location from the share link (`dnstt://` resolver, spoof `sni_fwd_target`, `@host:port`), not `SOCKS5 · 127.0.0.1 · 108xx`.

### Added
- **✏️ IP / port / SNI** on each config (row pencil + long-press), same idea as Cat GP — not a new home button.
- **Cat DNS via Cloudflare resolver:** `1.1.1.1:53` and DoH `https://1.1.1.1/dns-query` (`--dns` on the packaged SlipNet CLI). Not a dnstt server on Workers.

## [1.10.0-beta293] — 2026-11-09 (Panel 6.89.0)

Owner: connection test showed 28 SOCKS5 127.0.0.1 Local failed; DNS/spoof must actually run.

### Fixed
- **Cat DNS:** no longer saves 28 dead `127.0.0.1` SOCKS rows. Scans resolvers, starts the packaged dnstt engine, keeps only tunnels that carry HTTPS. If none work, says so — does not fill the list.
- **Connection test:** DNS-tunnel rows start the engine then SOCKS CONNECT (not a ping of loopback). Spoof rows start the splitter first. Labels show DNS / Spoof, not «Local».

## [1.10.0-beta292] — 2026-11-09 (Panel 6.89.0)

Owner: what else still works — DNS, Cloudflare, VPS, host, free VPNs.

### Added
- **Finder «DNS / کلودفلر / وی‌پی‌اس / هاست / رایگان»:** one list; tap runs Cat DNS, Psiphon, Cat Warp, Worker panel (not Pages), paste your VPS, Node host, Vercel xHTTP, Proton/Wind/SSTP/Outline, public Hysteria2/WG, Cat GP, or GitHub free configs. No extra home buttons. NaiveProxy is not a Cat engine.

## [1.10.0-beta291] — 2026-11-08 (Panel 6.89.0)

Owner: spoofing must actually apply; free Cat DNS with assigned resolvers; refresh 2026 methods.

### Fixed
- **SNI spoof:** the local splitter binds a deterministic `127.0.0.1:19000–19899` port (same in UI and VPN). YAML rewrite finds `port` even when extra fields sit between it and `sni-fwd-target`. Default strategy is tiny TLS fragments (DPI reassembles a single SNI split). Cloudflare sample hosts are `188.114.98.224`, not the network address `.0`.
- **Cat DNS connect:** only real dnstt / NoizDNS / VayDNS URIs are saved (fake cottendns/stormdns/soar rows are dropped). VPN rewrite of `whitedns-uri` ports is the same broader match.

### Added
- **Free Cat DNS:** شبکه‌های رایگان → «🧵 Cat DNS». Scans open resolvers on this line (Shecan / 403 / Electro / Radar / TCI), attaches public dnstt domains, saves and connects. Finder: «اسلیپ نت» / «dnstt». MLM hub row 6 does the same.

### Notes
- Methods that still matter on Net Melli: AmneziaWG junk, MASQUE-H2, DNS tunnels, REALITY. Plain WG / OpenVPN / IKEv2 still fail DPI. Low-TTL SNI spoof was killed by national NAT (2026).

## [1.10.0-beta290] — 2026-11-08 (Panel 6.89.0)

Owner: Telegram AmneziaWG `.conf` must open in Cat; WARP rows need real hosts.

### Fixed
- **Telegram `.conf`:** Open with / Share from Telegram lands in the Amnezia import (no other VPN app). VIEW accepts `application/octet-stream`.
- **WARP Amnezia hosts:** built-in rows use `188.114.98.193:500` and extra ports, not the network address `.0`.

## [1.10.0-beta289] — 2026-11-08 (Panel 6.89.0)

Owner: tapping Amnezia must put configs in the list.

### Fixed
- **Amnezia lands:** Cat Warp Amnezia is saved at once (`awg://auto@`); the WARP key is made at connect, not as a gate. The Amnezia list matches those rows. Search «امیزا» opens the section. First action is «بساز و بیاور داخل اپ».

## [1.10.0-beta288] — 2026-11-08 (Panel 6.89.0)

Owner: pick a location in Cat and have the config built and brought in.

### Added
- **Voidly location list:** live regions from their public availability API; tap one, Cat opens the generator and brings the `.conf` in.
- **Cat Warp Amnezia auto:** registers a WARP key, live-pings AmneziaWG endpoints, adds working rows. Not another app.

## [1.10.0-beta287] — 2026-11-08 (Panel 6.89.0)

Owner: Voidly / Proton WireGuard — does Cat run `.conf` without the official WireGuard app?

### Added
- **Cat Voidly:** paste or open a Voidly `.conf`; Cat connects WireGuard itself. UDP-only warning. Proton OpenVPN is still not run.

## [1.10.0-beta286] — 2026-11-08 (Panel 6.89.0)

Owner: Cat GP still does not show from/to IP and country.

### Fixed
- **Cat GP home shows از / به + exit IP:** the IP websites see is read through Google Apps Script (`cdn-cgi/trace`), not the local MITM proxy. Phone origin is the physical NIC. No RTL arrow.

## [1.10.0-beta285] — 2026-11-08 (Panel 6.89.0)

Owner: Cat GP shows «Cloudflare edge · location unknown» — cannot tell exit IP or if Cloudflare is in the path.

### Fixed
- **Cat GP home line is the real path:** Google Script only, or Google → dedicated Worker host, plus the exit IP measured through `:10871`. Not the panel/WARP «Cloudflare edge» fallback.

## [1.10.0-beta284] — 2026-11-08 (Panel 6.89.0)

Owner: update screen stuck on «preparing download»; must work with VPN and without.

### Fixed
- **In-app APK download races github.com (VPN) with gh-proxy/kkgithub (no VPN)** and writes the part file as bytes arrive, so the UI shows progress instead of sitting on «preparing». Hung mirrors no longer block GitHub, and the reverse.

## [1.10.0-beta283] — 2026-11-08 (Panel 6.89.0)

Owner: Cat GP Worker is live (`raspy-sky-8be5.giciza3742.workers.dev`) but the connected tick stays empty.

### Fixed
- **Cat GP ticks now follow the workers.dev box**, not only a previously saved pref. Pasting `name.account.workers.dev` and testing the Google script marks Worker saved and Script+Cloudflare connected without tapping Save first.

## [1.10.0-beta282] — 2026-11-08 (Panel 6.89.0)

Owner: still cannot download the update (in-app or the ghproxy.net link).

### Fixed
- **In-app APK download walks gh-proxy.com / akams / kkgithub**, 10-minute body timeout, Chrome UA, and does not require SHA256SUMS to *start*. If the GET still fails, Cat opens the mirrored APK in the system browser. «دانلود با مرورگر» no longer opens github.com.

## [1.10.0-beta281] — 2026-11-08 (Panel 6.89.0)

Owner: cannot download the in-app update.

### Fixed
- **In-app update download no longer goes through Android DownloadManager onto github.com.** Cat fetches the APK itself, ghproxy first, and does not follow a proxy 302 back to GitHub. Listing also tries ghproxy before api.github.com.

## [1.10.0-beta280] — 2026-11-08 (Panel 6.89.0)

Owner: Cloudflare code only for Google Script (not the Cat panel), and a line that says they are connected.

### Added
- **Cat GP Cloudflare Worker is only for Google Script.** Separate from the Cat panel. Copy the Worker, deploy it, paste `…workers.dev`. The app and the Worker page say **Google Script and Cloudflare are connected** when both addresses are saved. Same CAT_KEY. Telegram/Instagram still will not open this way.

## [1.10.0-beta279] — 2026-11-08 (Panel 6.89.0)

Owner: liked a ping antenna on server rows.

### Added
- **Cat antenna on ping.** Four bars next to the real delay on server rows, the home pill, and the map. Empty when there is no ping. Cat's own drawing — not another app's UI.

## [1.10.0-beta278] — 2026-11-08 (Panel 6.89.0)

Owner: connect Cat GP to Cloudflare through the Google script so it works better.

### Fixed
- **Cat GP Google script talks to your Cloudflare panel.** The phone still only opens Google. The script, from Google's servers, calls `/gp` on your panel so sites see a Cloudflare IP. Cat no longer drops that hop just because Cloudflare is blocked on the phone. Paste the panel address (or Cat uses the panel it already built). Telegram/Instagram still will not open this way.

## [1.10.0-beta277] — 2026-11-08 (Panel 6.89.0)

Owner: Proton still showed OpenVPN Credentials and nothing happened (URL stayed /login).

### Fixed
- **Cat Proton treats the Credentials page as signed-in even when the URL still says login.** The account app is a SPA. Page text (OpenVPN / Credentials) starts the fetch. There is also **📥 Fetch configs**. Plus is not faked.

## [1.10.0-beta276] — 2026-11-08 (Panel 6.89.0)

Owner: Proton login reached OpenVPN Credentials and Cat still said “sign in”; no configs.

### Fixed
- **Cat Proton after login fetches configs even on the Credentials / OpenVPN page.** That page means you are in. Cat uses the page session (not only an `AUTH-` cookie) and adds every allowed WireGuard row. Plus is not faked. Human check stays yours.

## [1.10.0-beta275] — 2026-11-08 (Panel 6.89.0)

Owner: Cat GP IP/SNI was buried; long-press did nothing.

### Added
- **Pencil and long-press on Cat GP.** ✏️ next to Cat GP (free-networks list and the subscription card) opens Google edge IP + SNI. Hold the row, or hold a scan result, to add it. Save keeps the pin.

## [1.10.0-beta274] — 2026-11-08 (Panel 6.89.0)

Owner: Cat GP had no Google edge IP / SNI fields; the other app scanned them and saved them.

### Added
- **Cat GP takes Google edge IP and SNI.** Empty IP = auto-scan on this network. One address pins it. SNI must be a Google host. Scan runs a real TLS handshake, lists working IP · SNI · ms, and Save puts them on Cat GP. Shared key and certificate SHA-256 are shown. Telegram/Instagram still will not open this way.

## [1.10.0-beta273] — 2026-11-08 (Panel 6.89.0)

Owner: Cat Wind after login did nothing (WebView sign-in never became a session).

### Fixed
- **Cat Wind after login adds every allowed config by itself.** Sign-in / create-account stays on the official page (human check is yours). The session cookie then pulls the free city list + Stealth and WireGuard rows and Cat saves them. No country quiz, no protocol quiz, no password paste. Premium cities are not unlocked.

## [1.10.0-beta272] — 2026-11-08 (Panel 6.89.0)

Owner: Proton free account still needed a guide (downloads page, clipboard, Add files).

### Fixed
- **Cat Proton after login adds every allowed config by itself.** Sign-in / create-account stays on Proton's page (human check is yours). The session cookie then pulls `/vpn/logicals` + a WireGuard key and Cat saves the rows. No country quiz, no downloads-page button, no clipboard step. Plus is not faked.

## [1.10.0-beta271] — 2026-11-08 (Panel 6.89.0)

Owner: Chrome «The proxy http://127.0.0.1:10871 requires a username and password».

### Fixed
- **Cat GP no longer asks Chrome to log into the local proxy.** Connect sets a system HTTP proxy to `:10871` with no username (Android cannot send one). The listener still 407'd, so Chrome showed a Sign-in dialog. Auth is off on loopback; Chrome can load pages. Instagram/Telegram apps still will not (no UDP, they ignore this proxy).

## [1.10.0-beta270] — 2026-11-08 (Panel 6.89.0)

Owner: in-app update never appeared after 269.

### Fixed
- **In-app updater can list and download GitHub releases from Iran.** The check talked only to `api.github.com` (often blocked) and every beta was a GitHub pre-release, so `/releases/latest` 404'd. The client now walks ghproxy mirrors for the release list, SHA256SUMS, and the APK download. New GitHub releases are marked Latest, not pre-release.

## [1.10.0-beta269] — 2026-11-08 (Panel 6.89.0)

Owner: Cat GP failed connection test — «No config passed the health check at 127.0.0.1:2080».

### Fixed
- **🌐 Cat GP is not a Cat-core tunnel.** Google Apps Script is HTTP only (no UDP, no CONNECT). The tester used to start Mihomo and health-check mixed-port 2080, which always failed. Delay tests now probe `generate_204` through the owner's Code.gs; connect uses a dummy TUN + system HTTP proxy to `:10871`. Chrome after the CA; Telegram/Instagram still will not open this way.

## [1.10.0-beta268] — 2026-11-08 (Panel 6.89.0)

Owner: Code.gs Unexpected token `*` at line 64; 3D graphics on the app.

### Fixed
- **Cat GP Code.gs:** Apps Script treats `}/**` as a regex, which is `Unexpected token '*'`. The paste is `//` comments + `var` only (no block comments). Delete the default `myFunction` still, but a leftover brace no longer blows up the parser.

### Added
- **Home globe is 3D:** the dashboard map is an orthographic rotating sphere (land, grid, Iran → exit arc), not a flat map. Cat look unchanged — same panel, same colors.

## [1.10.0-beta267] — 2026-11-07 (Panel 6.89.0)

Owner: add all six Cat-branded gaps (honest Naive reject, TUIC/WG/Aether editor+connect, panel↔app pairing + live `/api/version`, WARP/MASQUE studio in the panel, browser line test next to worker health, Hiddify/Amnezia one-tap). Independent; no GPL copy; Cat look unchanged.

### Added
- **NaiveProxy:** Cat does not ship Chromium NaiveProxy. `naive+https` / `naive+quic` are no longer rewritten to HTTP; import fails with an honest Persian/English message.
- **TUIC / WireGuard / Cat Warp editors:** dedicated fields + Save and connect (clipboard of those URIs opens the editor).
- **Panel pairing:** owner makes a 6-character code in Tools; the app claims `POST /api/pair/claim`. After a panel update the app always re-reads live `/api/version` (`panel=cat-panel`) and does not call it success on a mismatch.
- **WARP / MASQUE studio in the panel:** separate keys; official 443 first (`162.159.193.1:443` WARP, `162.159.198.1:443` MASQUE).
- **Test from my line:** browser probe next to worker IP health.
- **Hiddify + Amnezia one-tap** on the same user drawer (`hiddify://import/` + encoded sub; Amnezia copies Clash or AmneziaWG from the studio).

## [1.10.0-beta266] — 2026-11-07 (Panel 6.88.0)

Owner: optimize the panel so Error 1102 stops and consumption stays low.

### Fixed
- **Cat Panel 6.88.0 Error 1102 / CPU:** 6.87.0 compiled the 550 KB dashboard at isolate startup, then threw that HTML away and built it again on every GET. The isolate now keeps one compiled shell per language/theme/platform and each GET only fills host + UUID (a split, not a rebuild). UUID, KV, users and secrets are not touched. Deploy this Worker (rollback first if the live one is already 1102).

## [1.10.0-beta265] — 2026-11-07 (Panel 6.87.0, unchanged)

Owner: check two YouTube methods and add the ones that work, like Fox.

### Added
- **🚀 Cat Warp in free networks:** Cloudflare-tunnel picker with **live TCP ping** of each listed `IP:port` (WireGuard IPv4 :2408 / IPv6 :2408, MASQUE-HTTP/2 :443, MASQUE in MASQUE :443). One tap connects. Exit is a Cloudflare IP (not a country-change VPN). Independent; Cat branding only. SSTP stays the separate VPN Gate item.
- **🌬️ Cat Wind WireGuard:** protocol picker — Stealth (HTTPS CONNECT :443) or WireGuard (UDP :443 via public `WgConfigs/init` + `connect`). Live ping still uses the listed :443 (never rewritten). Custom SNI is not emitted (would need skip-cert-verify). Registry wipe / extra-account farming is not added.

## [1.10.0-beta264] — 2026-11-07 (Panel 6.87.0)

Owner: worker panel returned Cloudflare Error 1102.

### Fixed
- **Cat Panel 6.87.0 Error 1102:** the dashboard template compiled lazily on the first GET. That compile is fine on a laptop and **Error 1102 (CPU/memory cap)** on a cold Cloudflare free isolate (10 ms request CPU). The isolate now compiles `panelPage` / `loginPage` during startup (400 ms budget) so opening the panel is a cheap string fill. UUID, KV, users and secrets are not touched.

## [1.10.0-beta263] — 2026-11-07 (Panel 6.86.0, unchanged)

Owner: add Windscribe like Firefox — with live pings, and it should connect.

### Added
- **🌬️ Cat Wind:** own free-networks item + finder entry. Public city list, **real TCP ping on this network** (listed `:443`, never rewritten). Connecting uses the user's own free 10 GB account (they create it; Cat does not fill the human check and does not fake a paid plan). Rows are ordinary `https://user:pass@host:443` CONNECT/TLS so the existing core can connect. Premium cities stay locked.

## [1.10.0-beta262] — 2026-11-07 (Panel 6.86.0)

Owner: «تغییر ریجن» still could not be found — it was on Countries (and the HTML lived in Backup). Make a separate hamburger page.

### Added
- **Cat Panel 6.86.0 تغییر ریجن:** own hamburger-drawer + sidebar item + `#v-region` page (Smart / Specific country / Default, GCP·AWS·Azure table). Apply re-deploys the same Worker (UUID, KV, users and secrets kept). Direct 🌐 configs use the Worker colo; ProxyIP and SOCKS keep their own exit. Not on Countries or Backup.

## [1.10.0-beta261] — 2026-11-07 (Panel 6.85.0)

Owner: Find for ProxyIP/SOCKS returned only `no-trace`; Zeus «تغییر ریجن» was not on the Countries tab.

### Fixed
- **Cat Panel 6.85.0 Find:** production Workers omit SNI when `connect()` is given an IP (`workerd#6903`), so every feed ProxyIP came back `no-trace`. Find now proves the exit for real: `/meta` with `resolveOverride` (rejects a short-circuit that would stamp the Worker's own country on every IP), sockets `/cdn-cgi/trace` without pre-resolving hostnames, then a TLS 1.2 ClientHello that carries SNI plus geo of that IP only when the cert is Cloudflare. SOCKS Find reports why it failed and tries 16 candidates.
- **تغییر ریجن** is on the Countries tab (Cloudflare Workers placement) — same control as 6.83.0, no longer buried in Backup.

## [1.10.0-beta259] — 2026-11-07 (Panel 6.84.0, unchanged)

Owner: the other Fox client shipped a new release with new protocols and countries — add them all.

### Added
- **🦊 Cat Fox VPN protocols:** HTTP/2 (default), HTTP/1.1 (one TLS connection per site), automatic (HTTP/2 then HTTP/1.1). HTTP/3 is listed; this build has no QUIC stack so it uses HTTP/2. Hub item «پروتکل تونل».
- **🦊 Every Mozilla country** is offered (no more 🔒 «falls back to Recommended»). Live `vpn-serverlist` keeps every city/server and extra Fastly nodes of the same country are tried if the first fails. New country codes get Persian names.

### Tests
- `Beta259FoxTransportTest`, `Beta211FenixHttp2Test` (NL is not locked).

## [1.10.0-beta258] — 2026-11-07 (Panel 6.84.0, unchanged)

Owner: re-check free methods; add something that actually works in Iran; do not fake paid VPNs.

### Added
- **🎁 Free networks:** 🌀 **Psiphon** (one-tap Warp → Psiphon, no account — the free tool Iranians use most), 🌏 **SSTP / VPN Gate**, and 🔑 **Outline / Shadowsocks**. Each has a one-line «اینو بزنی». Psiphon stays on `wireguard` / `masque-h2` / existing Warp modes. No fake Plus / Nord / Privado.

### Tests
- `Beta254FreeVpnsTest` asserts the hub wires Psiphon / SSTP / Outline and does not mention paid brands.

### Fixed
- **🧭 Method finder compile:** `plainCoreError` lived on `ShareLinkRemark` by mistake (beta257 CI: unresolved `MethodFinderPlan.plainCoreError`). It is on `MethodFinderPlan` now.

## [1.10.0-beta257] — 2026-11-07 (Panel 6.84.0, unchanged)

Owner: some things do not work; say where the Amnezia key comes from; simplify the new Cat GP screens.

### Changed
- **🌐 Cat GP** is plain language: title «وقتی فقط گوگل باز است», short steps, no UUID / Code.gs / 6.84.0 in the user's face. Pasting the example address is caught in Persian («این آدرس نمونه است»).
- **🔐 Amnezia:** the hub now says Amnezia gives no free cloud key, and where to get one (your Amnezia server → Share, Proton WireGuard `.conf`, or a seller's `vpn://`). The `.conf` paste box is no longer a fake template. 🎁 Free networks opens the Amnezia section, not the converter.
- **🧭 Method finder:** a broken WireGuard public key is dropped instead of aborting the whole run with `proxy 37: decode peer public key`. Remaining methods still get a turn.

### Tests
- `Beta249CatGpTest` address examples, `Beta246MethodFinderTest.brokenWireGuardKeysAreDroppedNotFedToTheCore`.

## [1.10.0-beta256] — 2026-11-07 (Panel 6.84.0)

Owner: Aras-GP 2.3.1 (GAS↔Worker shared-secret) was not in the app.

### Added
- **🌐 Cat GP hop auth (panel 6.84.0).** `/gp/<uuid>/<key>` + POST `q.k` must match the path key (length ≥ 16). The first accepted key is stored in KV so a leaked UUID cannot fetch; inventing a different path key does not open a parallel hop. GET without a key looks empty. GAS `Code.gs` always forwards `k`. Stacked gzip is capped at 8 layers. Cat GP is in 🎁 free networks as well as the emergency tab.

### Changed
- Recopy Code.gs after this version if the Cloudflare hop is ticked. Independent Cat branding — nothing from another project's `panel/` is used.

### Tests
- `cat-gp-hop.test.mjs`, `cat-gp-codegs.test.mjs`, `Beta249CatGpTest` (keyed hop + gzip cap).

## [1.10.0-beta255] — 2026-11-07 (Panel 6.83.0, unchanged)

Owner: check Aether, Psiphon, the app and the panel; update anything new; look for bugs.

### Changed
- **Xray-core v26.10.21 → v26.10.31** (security: MPTCP off by default after the IPv4 MPTCP kernel bug). App engine pin, node Reality download, and SOCKS/Reality/SS inbounds set `tcpMptcp: false` explicitly. Inbounds stay on `127.0.0.1`.
- **Psiphon:** starting a new country now stops the previous tunnel instead of ignoring the request; a second `start()` on the same client unbinds first. Library is already the latest `psiphontunnel:2.0.42`. Chained protocols stay TCP-only (WARP carrier has no UDP).
- **Aether / Cat Warp:** still Aether 2.4.0 (WhiteAestherMobile v1.15.0). Their v1.15.1 is Worker + imported-proxy UI — Cat already has those on its own; the JNI core is unchanged.
- **Mihomo:** stays v1.19.30 (custom FlClash patches). Latest upstream is v1.19.33 — not rebased here.

## [1.10.0-beta254] — 2026-11-07 (Panel 6.83.0, unchanged)

Owner: Fanoos is free-Pro for Iran (tested in the official app); want Proton like Fox (create an account, show locations); Amnezia and other free VPNs.

### Added
- **🟢 Cat Proton** in 🎁 free networks: official signup/sign-in page in the app (human check stays the user's, like Fox). Cat picks up the WireGuard `.conf` files that page issues, groups them by country, and saves `wireguard://` rows. The free plan's published countries (NL, JP, US, CA, RO, PL, NO, SG) are the picker; Plus is not faked. Paste a `.conf` works too.
- **🔐 Cat Amnezia** in the same hub: Amnezia has no free cloud account — opens the existing vpn:// / `.conf` import.

### Changed
- **🏮 Fanoos** now talks to the service the way the official client does: `X-Lantern-Config-Client-IP` = the phone's public IP looked up on SIM/Wi-Fi (not the VPN exit), and the IANA timezone (`Asia/Tehran` is stronger evidence of Iran than the connecting IP). Requests prefer the physical network. The «🌍» report says timezone, the IP sent, and whether the request left over SIM/Wi-Fi.

## [1.10.0-beta253] — 2026-11-07 (Panel 6.83.0, unchanged)

Owner: «why not every country — it was made free for Iran».

### Changed
- **🏮 Fanoos «🌍» report says where the service saw you** (`🇩🇪 DE`, and whether the request went through the running VPN). If it was not
  Iran, it explains how to check whether Iran gets more (disconnect the VPN or exclude Cat in split tunnelling and try again). Lantern's
  own store listing (10.0.5) says the free plan is free, while server selection is a Pro feature.

## [1.10.0-beta252] — 2026-11-07 (Panel 6.83.0, unchanged)

Owner's screenshot: «🌍 every country» → «8 servers from 2 countries»; 20 requested locations, each answered with 🇩🇪 + 🇸🇬.

### Changed
- **🏮 Fanoos tells the truth quickly.** The free account gets a fixed set of countries and ignores the requested one. After 3 ignored
  requests the run stops («🔒 this free account only gets 🇩🇪 🇸🇬»), and the app remembers it for 24 h: the next tap offers
  «🔄 fresh servers of these countries» (one request) or «🌍 try every country again». A request that brings a new country turns
  the early stop off. Ignored locations are one line of flags instead of one line each; with ≤2 countries the report points to
  🦊 Cat Fox VPN / 🆓 Cat Free Proxy for more countries.
- **More servers when few countries come:** 1–2 countries keep up to 8 servers each (3 → 5, more → 4).
- **No duplicate servers:** the same server under another row name (`#1` vs `#3`, or vmess `ps`) counts once (`LanternPlanner.serverKey`).

### Tests
- `Beta252FanoosFixedSetTest` (6) replays the screenshot case.

## [1.10.0-beta251] — 2026-11-07 (Panel 6.83.0)

Owner: «Fanoos shows only 2–3 configs; bring the region change and the other improvements of the newest panels into ours; Fox brings one location — I want every location in one subscription».

### Added
- **🌍 Panel region (Cloudflare Workers placement), panel 6.83.0.** Backup tab → «ریجن پنل»: 📍 Default (next to the user), ⚡ Smart, or
  🌐 a hand-picked cloud region — 30 Google Cloud, 23 AWS and 24 Azure regions with flags and cities. «🚀 Apply» asks first, then re-uploads the
  newest panel source with `placement` in the upload metadata (UUID, KV, D1, bindings and secrets kept; a token is asked once only when none is
  bound). The card shows the saved setting, the data centre the Worker really runs in now (Cloudflare trace) and the `cf-placement` header.
  Every later self-update keeps the region; a region set in the Cloudflare dashboard is kept too. Only Cloudflare Workers show the card; Vercel
  and Node hosts get `409 cf-only`. Owner-only `GET/POST /api/placement`.
- **Clean domains in the address library.** Library feeds may list Cloudflare-fronted domains next to IPv4/IPv6 (lower-cased, `#CC` tag kept).

### Changed
- **🏮 Fanoos «🌍 every country» really asks for every country.** The free account's answer usually has no location list, so the country picker
  and «🌍» never appeared and only the default 2–3 servers came. The picker is now always shown; «🌍» asks automatically first, then the service's
  own locations, then a catalog of 20 common locations (≤24 requests), adds any location the service names on the way, keeps what really comes
  back under its real country (≤4 per country, cap 80) and reports «countries received» and «not given to a free account». A refused location
  (HTTP 4xx) no longer stops the run; only two network failures in a row do.

### Tests
- `scripts/panels/placement-dom.test.mjs` (20, real page + real routes, Cloudflare API mocked; also on the obfuscated/stealth artifacts),
  `panel-selfupdate` +13 placement checks, `cat-panel` +6, `Beta251FanoosCatalogTest` (5). Size budgets raised with justification
  (880 000 → 895 000 chars, gzip 284 000 → 290 000).

## [1.10.0-beta250] — 2026-11-06 (Panel 6.82.2, unchanged)

Owner: «Cat Fox VPN should not be added one by one like subscription links — one subscription like Fanoos, with every country and its ping; Fanoos the same, so the list does not get crowded».

### Changed
- **🦊 Cat Fox VPN = ONE subscription, every country a row.** Connecting writes every country (Mozilla's pick ⭐, the free countries, then the
  locked ones marked 🔒) into the single «🦊 Cat Fox VPN» subscription and connects the chosen country's row; older per-country entries
  («🦊 Cat Fox VPN (🇩🇪 DE)» …) are folded into it.
  - Real per-country routing: each row carries its country as the SOCKS5 user (`fenix://fox-DE:cat@127.0.0.1:10829/…`, RFC 1929); the local
    bridge reads it (or `Proxy-Authorization: Basic` on the HTTP side) and opens that connection on that country's Mozilla node.
    Before, every Fox row left through the one country the bridge was started with. A per-row country gets no silent fallback to the anycast
    node, so a locked country fails honestly instead of leaving under the wrong flag. Rows without a user (old links) keep the old behaviour.
  - Real per-country ping: the row test authenticates as the row's country, so every country is measured through its own node — also while
    connected (the live tunnel is no longer the only country that could be measured). The method finder's two Fox rows (⭐ + 🇩🇪) are now really different.
  - After connecting, every row of a multi-row subscription is pinged automatically (also Fanoos / Free Proxy), so pings appear next to each country.
- **🏮 Cat Fanoos «🌍 every country»:** the picker's first item asks the service for each offered location in turn (≤ 20, stops after two dead
  answers, ≤ 4 servers per country, cap 80) and merges them into the same one «🏮 Cat Fanoos» subscription with a per-country report
  (✅ / ↩️ not given, sent X instead / ❌ why).

### Tests
- `Beta250FoxOneSubscriptionTest` (6, incl. a real-socket RFC 1929 handshake as mihomo sends it); `WhiteDnsSmartScannerTest` now checks the Fox row's user/password.

## [1.10.0-beta249] — 2026-11-06 (Panel 6.82.2)

Owner: «Fanoos gave configs but their countries are not shown — shouldn't there be more countries?» and «look at Aras-GP and see how we can add it under our own name».

### Added
- **🌐 Cat GP — a working personal Google Apps Script relay** (replaces the old 🌐 GAS entry, whose `gasrelay://` link no engine could run).
  The app runs a local proxy (127.0.0.1:10871, secret-protected) that sends every browser request over TLS to a Google front IP
  (SNI www.google.com, `Host: script.google.com`) to the user's own Code.gs, which fetches the site with UrlFetchApp. The operator only sees Google.
  - Cat's own engine (`CatGpRelay.kt`, pure JVM): relay codec, Google fronting with redirect-following on the same connection, keep-alive pool,
    gzip/chunked, front-IP rotation; a local CA (hand-written DER X.509, EC P-256) that opens https per host (MITM, HTTP/1.1).
    The wire format is compatible with other GAS relays (MIT engine); no code copied, nothing from that project's proprietary panel.
  - Dialog: 📋 copy Code.gs (own script, random secret) → paste the …/exec address(es) → 🧪 real test through Google →
    🔐 install the certificate (direct on Android ≤ 10, Download/CatGP-CA.crt + Settings guide on 11+) → 🚀 save & connect. Real quota counter.
  - Optional Cloudflare exit: panel **6.82.2** adds `/gp/<uuid>` (owner / enabled user only; no bare IPs, no self-fetch, loop guard, 25 MB cap);
    the app finds the user's CF panel in saved subscriptions and checks it answers before writing it into Code.gs.
  - Honest limits in the UI: only browsers that accept user CAs (Chrome…) open https; Telegram/Instagram etc. will not. No UDP/WebSocket. ~20 000 requests/day per Google account.
- **🏮 Cat Fanoos countries:** every server is named by its country and city from the service's `outbound_locations` («🏮 Cat Fanoos 🇩🇪 Germany Frankfurt #1»);
  the offered `servers` list is remembered and the next tap offers a country picker (sent as `preferred_location`, copied from that list).
  Countries are merged (asking for 🇯🇵 keeps 🇩🇪/🇺🇸), and the report says honestly when a free account was not given the requested country.

### Tests
- `Beta249CatGpTest` (7, incl. end-to-end: CONNECT → MITM TLS trusted only via Cat's CA → fake Google front with 302 + gzip + chunked → keep-alive → 1 Google connection; TLS 1.2 checked too),
  `Beta249FanoosCountriesTest` (5), `cat-gp-hop.test.mjs` (19, real worker), `cat-gp-codegs.test.mjs` (14, Code.gs run against mocked Apps Script + the real worker hop).

## [1.10.0-beta248] — 2026-11-06 (Panel 6.82.1)

Owner report: «some things are not right» — Cat Fanoos fails with `config HTTP 403 <html>`, the panel's per-user exit finder finds nothing (0 of 40 tested), the Vercel token build still does not build, and «some things were not added».

### Fixed
- **🏮 Cat Fanoos 403**: the upstream client's own source says Google's edge answers Iranian clients on `df.iantem.io` with 403 while the same origin behind Cloudflare (`df.getiantem.org`) gets through. The config fetch now tries `df.getiantem.org` first, falls back to `df.iantem.io` only on a CDN block page, sends `backend: sing-box` like the real client, and reports each host's answer.
- **🌍 Exit finder (panel 6.82.1)**: Cloudflare-owned feed IPs (a Worker may not dial them) are skipped and counted instead of being "tested"; up to 24 tagged candidates within a 24 s budget (was a fixed 10); a TLS/HTTP failure on `speed.cloudflare.com` gets one retry on `www.cloudflare.com`; the panel's own ProxyIPs are candidates too (ports kept, stored under their proven country); when nothing passes, the result line shows **why** («علت: connection refused ×6 · http 403 ×4 …»). New `scripts/panels/loc-finder-why.test.mjs`.
- **Vercel token build**: the Cloudflare-panel route now also knows panels the app did not build — learned from saved subscriptions (`https://host/…/sub/<uuid>` and `vless://…host=*.workers.dev`); the panel relay accepts the master UUID or an enabled user's UUID. The failure report names every missing route (app not connected → no tunnel route; no panel found) and flags an old panel with the exact update steps.

### Added
- 🆓 Cat Free Proxy, 🏮 Cat Fanoos and 🎫 Cat Free 50GB now sit next to 🦊 Cat Fox in the 🌐 engines hub (entries 10–12, launched by id) and in the 🧰 tools menu (1a/1b/1c), not only in the 🎁 hub.

## [1.10.0-beta247] — 2026-11-06 (Panel 6.82.0)

Owner request: «Vercel panel cannot be deployed with a token at all», add Lantern like Fox, add the VeePN free network, consider Shroudly, and automate FreeSocks. UI names are Cat-branded («Cat Free Proxy», «Cat Fanoos»); third-party names stay in docs/comments.

### Fixed — Vercel deploy with a token
- Every Vercel API call (create project, upload, deploy, env, domains, «آپدیت») now tries **direct → through Cat's own running tunnel (127.0.0.1:2080) → through the user's Cloudflare Cat panels** (`/vrelay/`, workers.dev first, max 3) and sticks to the route that worked (`VercelApiRoutes.kt` pure planner, `VercelRelay.VercelApi` route loop). A POST is never replayed on another route after a read timeout. Failures list every route tried and why, with «📋 کپی گزارش».
- Token pasted with `Bearer `, quotes, spaces or a newline is cleaned before use.

### Added — panel 6.82.0
- `/vrelay/<masterUUID>/vN/<path>` — a narrow Vercel REST relay: only `api.vercel.com/v<1–2 digits>/…` paths, GET/POST/PATCH/DELETE, Bearer required, only authorization / content-type / x-vercel-digest forwarded, answers marked `x-cat-vrelay: 1` (an old panel's answer is not mistaken for Vercel's). Wrong UUID → 404.

### Added — app: 🎁 Free networks (anti-censorship tab → method-finder card, and the guide search)
- **🆓 Cat Free Proxy (7 countries, no account)** — a public free browser-extension proxy network: anonymous key → server list per country (NL, FR, GB, US-VA, US-OR, SG, RU — exactly the free list, nothing invented), saved as one subscription of HTTPS proxies with **certificate checks on** (`sni` = server name). TCP only (said in the UI). Credentials older than 6 h are renewed at connect time inside the VPN service with a hard 8 s budget (blocked API → old credentials kept, connect never stalls); only `username:`/`password:` values are swapped, same host → same region → any.
- **🎫 Free 50 GB / month account** — the non-profit's site opens inside the app; **the user solves the human check** (Cat never automates or bypasses it, never mass-creates accounts). Cat reads what the page shows (subscription link, share links, the 32-digit account number) and «open in app» deep links (v2rayng / hiddify / clash / karing / sing-box / sub:// / anywhere), shows the account number with a copy button, then adds the subscription and connects; if the subscription host is unreachable it hands the link to the normal add dialog.
- **🏮 Cat Fanoos (experimental)** — anonymous user + config request to Lantern's config service asking only for standard protocols; every sing-box outbound Cat's core can run (Shadowsocks without plugin, VLESS incl. Reality, Trojan with TLS, Hysteria2, TUIC, VMess; ws/grpc/http/httpupgrade) becomes a share link. Insecure-TLS, plugin and unknown-transport outbounds are counted and reported, never faked. Untested from the sandbox (its hosts are unreachable here); may break if the service changes.
- Free-proxy text starts with a comment line: a subscription whose text **starts with `https://`** is downloaded as a remote URL (found while wiring this), so the proxy lines never come first.

### Added — app: 🧪 fragmenting-method test (Shroudly idea, Cat's own ByeByeDPI)
- Settings → TLS fragment: «🧪 Which method works on my internet? (real test)». With the VPN off, each of the 7 presets is run and a **certificate-checked TLS handshake** to the user's own TLS servers (≤4 distinct names) is made through it, plus once directly. Result: not needed / best method (one tap switches it on, the chips follow) / none helped (→ the server IP is blocked, not the name). The proxy receives the resolved IP, not the name (verified with a logging SOCKS5 relay).
- Not added: a server-less «open sites without any server» mode. mihomo's `direct` outbound ignores `dialer-proxy` (checked in v1.19.30 source) and a SOCKS hand-off would let the carrier's poisoned DNS answer; shipping it would not work reliably.

### Tests
- `Beta247VercelRoutesTest` (7), `vercel-api-relay.test.mjs` (17), `Beta247FreeNetworksTest` (14: the 7 regions, server list → servers, TLS-verified links, inline subscription text, reserve domains, request bodies, credential swap only touching values, host→region mapping, Fanoos user/config/translation incl. Reality/insecure/plugin/quic, vmess JSON, deep links, page scan), `Beta247FreeNetworksImportTest` (2, CI: real importer → `http` + `tls` proxies; Fanoos links → ss/vless/hysteria2/vmess), `Beta247DpiPresetTest` (2).

## [1.10.0-beta246] — 2026-11-06 (Panel 6.81.4, unchanged)

Owner request (ideas from another client's recent releases; own code, nothing copied): «which method works on my internet», complete WireGuard/Hysteria2 with ready free servers, and a Lantern engine.

### Added — app
- **🧭 «Which method works on my internet?»**, top of the 🛡️ anti-censorship tab (also «🚀 I just want to connect» in the finder bar). One tap tries every method on this line: Cat Warp (MASQUE, WireGuard, WARP-in-WARP, MASQUE-in-MASQUE on the user's own Cat Warp settings), free Hysteria2, free WireGuard, the user's own configs (last ones that worked first, ≤10), Cat Fox VPN (only when signed in) and SSTP (VPN Gate). Every row goes through the service's **real** delay test (a request through the method itself), not a TCP connect. Order is «quick first» (one of every method, then the second…), results appear live, **⏹ Stop** keeps what finished, and at the end methods are ranked: ✅ best ms + how many worked / ❌ / ⏸ not reached. «⭐ Connect with the best method» and «🚀 Connect» per method connect in one tap (Cat Warp rows switch Cat Warp on). A live connection is only paused after the user agrees. The last run is remembered per network (Wi-Fi / each SIM) and shown on the card. Psiphon/Tor are listed as not tested, with the reason.
- **🆓 Free WireGuard / Hysteria2 servers** (button in the Amnezia/WireGuard section, the converter hub and the finder bar). Public lists that their owners refresh are fetched over HTTPS (jsDelivr → GitHub raw → jsDelivr Fastly, ≤9 s, ≤700 KB, a cut last row dropped), narrowed — one row per server, ≤2 per host, Hysteria2 that only works with certificate checks off is dropped (pinned `pinSHA256` rows stay), domain/obfuscated Hysteria2 first, real WireGuard servers before recycled WARP accounts, WARP rows on distinct ports — and really tested. Working servers stay in «🆓 سرورهای رایگان WireGuard و Hysteria2», fastest first. On today's lists: 4 724 rows parsed, 1 735 certificate-skipping Hysteria2 refused, 16 Hysteria2 + 6 WireGuard + 4 WARP picked.

### Changed
- The «🚀 1-click recommended» wizard and «scan & connect free AmneziaWG/Hysteria2» ranked by a TCP connect to the server (says nothing about internet through it); both now open the real finder. The Proton/WireGuard → AmneziaWG converter is unchanged; its section button is renamed to say what it does.
- `ConnectionDelayTestSession.delays` (in memory): the service adds each row's delay the moment it works (records are still flushed every 25 rows).

### Not done — Lantern
- Deferred, honestly: Lantern's client (radiance, GPL-3) has no Android-ready library mode for an app that already owns the VPN. Its proxy-only build does not protect its own sockets (Cat's traffic would loop through Cat's own tunnel), it needs a custom Go entry point plus Android DNS fixes, and every build here would be a blind CI round (no Go toolchain in the sandbox). Nothing claims Lantern works.

### Tests
- `Beta246MethodFinderTest` (9): real list rows (WARP key URL-encoded, pinned vs unpinned Hysteria2, IPv6, junk), picking caps/dedupe/order, quick-first order, «#n» survives the converter's « 2» suffix and a '#' in a source name, vmess `ps` rewrite, summary/ranking, per-network encode/decode, and the wiring (no TCP-only scout on screen, real delay test + cancel, consent before pausing, HTTPS only).

## [1.10.0-beta245] — 2026-11-05 (Panel 6.81.4)

Five owner requests from the KataBump «🌍 exit location» screen.

### Added — panel
- **🌍 Several exit countries per user** (up to 6, ≤12 exits). One country → its 4 fastest healthy ProxyIPs + 2 SOCKS (as before); several → 2 ProxyIPs + 1 SOCKS from each, fastest first, ports exactly as tested. The drawer's country grid is now a toggle (tap again = remove, «Panel default» = clear), and the finder list is a multi-select that searches the ticked countries one after another and adds a country to the user only when it really got healthy exits. The API stores `exitCcs`; `exitCc` stays the first one so older pages/apps keep working, and a legacy `exitCc` reads as `[cc]`. The users table shows a flag for every country.
- **➕ Library → panel list.** A ➕ on every healthy library row and «➕ all to the panel» per country. `POST /api/locations/to-panel` takes only entries that passed the real test, with the exact address and port, and merges them into the panel's ProxyIP/SOCKS list (cap 32) and its country list.
- **📶 Per-operator scanner memory.** The scanner tab detects the visitor's operator from the edge's ASN (MCI, Irancell, Rightel, TCI, other ISPs) and offers the IP:port pairs that passed on that operator, plus its starting ranges. After every scan the 40 best verified `ip:port` pairs are stored for that operator (≤60 each, 30 days). `GET/POST /api/scan-ops`.
- **🗄️ One-tap Vercel storage.** «Update» with a Vercel token now attaches storage when the project has none: it creates a private Blob store `cat-<project>` and connects it to production + preview. A failure is reported as `vercel-storage-failed`, never as a fake success. Users on Vercel are kept after this; before it, a panel without storage used memory KV and lost new users on the next cold start. There is also a separate `POST /api/vercel-storage` (confirm) plus a button in the update card.

### Added — app
- **🟢 Live dot in front of every panel** in the Cloudflare history, «My Vercel projects», the Vercel scanner's «My panels» picker, the Node-host picker and the Node panel page. ⚪ checking → 🟢 answered `/health` / 🟡 route not live yet / 🔴 no answer. It comes only from a real request made from the phone when the list opens. Plain `http://IP:port` Node panels (KataBump) go through the raw-socket path, because cleartext is disabled app-wide and the HTTPS probe would always have said 🔴.
- **📶 «Suggested IPs for my operator»** in the scanner. It fills the range box with IPs that already passed on this phone for the current network (chosen port first, fastest first), then the operator's starting ranges; «Start scan» re-tests all of them. After every scan the verified rows are remembered per network (`cat_operator_scan`). **Wi-Fi is its own bucket:** on Wi-Fi Android still reports the SIM operator, so the network type comes from `NetworkCapabilities`, never from the SIM.

### Tests
- `Beta245OperatorScanAndLiveDotTest` (6, pure: Wi-Fi never labelled with the SIM, merge keeps exact ports and drops expired rows, encode/decode rejects junk/port 0/CIDR, suggestion order, Node `/health` classification, dot colours).
- New `loc-multi-dom.test.mjs` (15): drives the real panel page in jsdom (taps, finder order, the POSTed body, the real worker save → flags in the table).
- `locations.test.mjs` (to-panel: only healthy, exact ports, cap; scan-ops: ASN → operator, ≤60, `ip:port` only; multi-country exits) and `vercel-self-update.test.mjs` 38 (storage attach / already attached / failure → 502).
- Size budgets raised, each with the reason in place: minified 860 000 → 880 000 characters (now 872 202), raw 930 000 → 950 000 B (928 929), gzip 278 000 → 284 000 (280 882), release guard 940 000 → 960 000.

## [1.10.0-beta244] — 2026-11-05 (Panel 6.81.3)

Review of four outside sources (a new Flutter companion app for BPB Panel, a single-port KataBump panel, two videos). Only ideas were taken (GPL-3 / no licence → own code); nothing was copied.

### Added — app
- **🌐 Sanction bypass via anti-sanction DNS** (Settings → routing, off by default). Ticked services (ChatGPT/OpenAI, Gemini/AI Studio, Claude, Copilot, Docker Hub, Android Developers/Firebase, NVIDIA, AMD, Intel, Oracle/Java, Adobe, Epic Games) go DIRECT on the user's line, resolved by an Iranian anti-sanction DNS (Shecan, Shecan 2, 403, Electro, Radar) through mihomo `nameserver-policy`. The DIRECT rules join the ONE existing `rules:` list after the measurement rules (ping / exit-IP probes still ride the tunnel), and an `IP-CIDR,<dns>/32,DIRECT` rule keeps the DNS queries themselves off the tunnel (`respect-rules` would otherwise send them abroad). A ticked service also leaves the runtime's «AI domains always ride the tunnel» list (those rules come first and would shadow DIRECT — caught by the CI runtime test); unticked services keep that protection.
- **🧪 Real per-service test** in the same dialog: A query to the chosen DNS on the user's line → direct TCP → TLS with a verified certificate and hostname → HTTP status + sanction markers in the body. Only services that pass are ticked. While connected the test refuses to run (it would measure the tunnel, not the direct path).

### Added — panel (Node direct host / KataBump)
- **🟣 Shadowsocks-2022 on the same port**, inside the Xray that the Reality switch already starts (one owner switch, still off by default with confirm). The mux sends TLS → Reality by SNI, HTTP methods → the panel/WebSocket, anything else → SS-2022 (`2022-blake3-aes-128-gcm`, multi-user; a user key = HMAC(server secret, UUID), nothing extra stored). Plain VLESS/Trojan over raw TCP were NOT added: without TLS the inner ClientHello (the blocked site's name) is visible to the filter.
- The `ss://` line enters a sub only after a **real round trip through the public port** (a short-lived Xray SS client → mux → SS inbound → `www.gstatic.com/generate_204` = 204), only for active users without a volume cap (like Reality), and leaves when the switch goes off. Config fields checked against the Xray v26.10.21 source (`buildShadowsocks2022`, `ParsePSKList`). UDP is not carried (Xray SS-2022 has no UDP-over-TCP); browsers fall back from QUIC to TCP.

### Not adopted (reasons in the report)
- Xray Browser Dialer (the source app itself calls it a test), the M-F user self-registration portal (open sign-up on a free host invites abuse), the KataBump auto-renew bot (captcha + AUP), and the AWS free-tier method from the video (fake identity).

### CI
- UI end-to-end workflow pins `playwright@1.64.1`: npm's `latest` (1.65.0) was published without its `playwright-core`, so every install failed (ETARGET).

### Tests
- `Beta244AntiSanctionRoutingTest` (7, pure: store format, YAML pieces, DNS packet incl. compression/NXDOMAIN/truncation, verdicts), `Beta244AntiSanctionRuntimeTest` (3, real engine YAML in all routing modes), `node-reality.test.mjs` +7 (keys, inbound shape, mux classification, end-to-end SS line through the public port, metered user, off).
- Minified panel is 859 992 / 860 000 characters — the size budget is used up; the next panel feature must free space first.

## [1.10.0-beta243] — 2026-11-05 (Panel 6.81.2)

Review round 2 (Grok: panel; Claude: app). Every finding was checked against the code; all confirmed ones are fixed.

### Fixed — panel
- **Cloudflare Pages template shipped `OPEN_PANEL` / `OPEN_SUB` = "true".** On a Pages deploy `/sub` without a key served the master links, and the panel opened without login until a password was set. Both are "false" now (as the deploy bot and the Worker install already forced); `pages-target.test.mjs` asserts it.
- **Chain fallback is visible (rest of chain bug 4).** With 🔗 chain «all» and the Strict switch off (default), a dead chain server still falls back to direct — that switch stays the owner's choice — but it was silent (production logging is a no-op). The panel now records it and `/api/settings` returns `exitDown`; opening the panel shows a red toast «⛓️✗ chain: …» (also for a down link exit). Cleared on the next working chain dial.

### Fixed — Cat Warp (app)
- **Scan wizard no longer saves an unanswered peer as «verified here».** When nothing answered, the fixed fallback peer (rtt 9999) was written into this network's memory and later dialled with the full verified budget. Only a peer that answered and was confirmed is remembered; the profile still keeps it as a hint.
- **One fallback chain for the tunnel and the Psiphon/Tor carriers** (`AetherFallbackStages`). The carrier had its own copy that still repeated discovery when the first attempt already was discovery, and its own alternate table.
- **A failed 60 s hint no longer shortens the real search:** the discovery and other-mode stages always get the full search budget. Chain carriers now also get the plan's budget.
- **WARP-in-WARP's alternate is WARP-over-MASQUE** (was WireGuard + foreign, which resolves to `wiw` again — the same UDP transport, a wasted retry; found by the new behaviour test). Both stay two-hop with a foreign exit.
- **Learned mode window no longer slides:** a later success with the same learned mode keeps the first timestamp, so after 7 days the requested mode (e.g. WireGuard) is tried again.
- **Failover session has its own watchdog:** after `aether.failover` the retry ran without exit record, network memory or migrate-on-failure. It now gets the same watchdog, which learns only after that session's own prepare finished.

### Tests
- `Beta243AetherReviewRound2Test`: behaviour tests on real `AetherRuntimeConfig` objects (stage budgets, no repeated discovery, each alternate is a different native transport with the same hop count, learned-mode window, IPv6 address classes via `InetAddress`, network ranking) instead of source greps. Pure helpers extracted: `AetherNetworkPlanner.nextWorkingModeRecord` / `parseWorkingModeRecord` / `isGlobalIpv6Address` / `underlyingNetworkScore`.

## [1.10.0-beta242] — 2026-11-05 (Panel 6.81.1)

Review round on beta241 (findings checked against the code; only confirmed ones changed).

### Fixed
- **Panel link «all sites» no longer leaves silently through another route (chain bug 4).** With 🔗 exit-through-linked-panel set to «all», a dead link used to fall through to direct / ProxyIP — a different exit IP and country without notice. It is now refused with a clear `link exit down (all sites)` error and `/api/links` reports `exitDown {at, err}`; «cf» mode keeps its fallback (there the link only replaces ProxyIP).
- **Cat Warp learned mode kept the exit.** A learned alternate for a two-hop config (WARP-in-WARP with the «auto» exit → WireGuard) resolved to single-hop `wg`, i.e. an Iranian exit instead of a foreign one. One shared rule now (`AetherNetworkPlanner.alternateMode` / `exitForAlternate`) used by the planner, `AetherSession` and `AetherProxyCarrier`: an alternate of a two-hop mode stays two-hop. Only that one alternate is accepted from memory.
- **Underlying network while the tunnel is up:** network key and IPv6 check now use one picker — the active non-VPN network, else validated first, Wi-Fi/Ethernet before mobile data — instead of whichever network Android listed first.
- **Scan wizard honesty:** a scan hit that did not pass the real connection check (or a TCP/UDP probe answer) is shown as «🟡 answered, full connection not confirmed» and ranked after confirmed ones; previously it was shown as «✅ connects».

### Checked, not changed
- Wi-Fi network identity is a hash of gateway + DNS — no SSID/BSSID, no location permission.
- IPv6 check already excludes link-local, ULA (fc00::/7), site-local and loopback; IPv6-only + 464XLAT lines count as IPv6 (correct).
- ProxyIPs `103.237.102.191:11111` / `184.75.221.82:3118` are seeds/examples only; the panel uses its settings + feeds, the Lite worker takes `?proxyip=` / `PROXYIP`.

## [1.10.0-beta241] — 2026-11-05 (Panel 6.81.0)

### Fixed — Cat Warp configs built on one line failed on every other line / phone
- **Cause:** a config from the scan wizard carries what worked on the line it was built on — the endpoint scanned there, the IP family (IPv6 where MCI gave the phone IPv6) and the mode (WireGuard where UDP passes). On another line the service dialled exactly that: an IPv6-only search on networks without IPv6, WireGuard on lines that drop UDP (MASQUE only after two full failed stages), every stage with the full 180 s budget (minutes of «connecting»), and the link's endpoint was written into the new network's memory before it was even tried.
- **New `AetherNetworkPlanner`** adapts each connect to the network it runs on, keeping the config's exit / chain / country: IPv6 → IPv4 when the network has no IPv6 (IPv6 endpoints dropped), an endpoint that really connected on THIS network first, the link's endpoint only as a 60 s hint, otherwise the core's own search; a mode that really worked here (e.g. WireGuard → MASQUE) is used directly next time.
- Endpoint and mode are remembered per network **only after the tunnel really works** (the peer the core actually used). Old per-network memories (possibly unverified) are no longer trusted (`netpool2_` / `netmem2_`).
- The duplicate «automatic discovery» stage (identical to the first attempt when no endpoint and both IP families) is skipped, so the other mode is tried sooner.

### Tests
- `panel-680.test.mjs` `/api/ech-pool`: was flaky (~11 % of runs) — the endpoint shuffles 24 candidates and checks 12 per press, the stub has 3 ECH names; the test now skips all but 5 non-ECH names so every candidate is checked (product behaviour unchanged).
- New `docs/REVIEW-BRIEF.md`: full-project review brief for Claude / Grok (status with evidence per part, panel transports, checklist, report format).
- New `Beta241AetherNetworkPlanTest` (IPv6 → IPv4, unknown IPv6 state unchanged, hint vs verified budgets, learned mode drops the other mode's endpoint, remember-after-success source guards).

## [1.10.0-beta240] — 2026-11-05 (Panel 6.81.0)

### Fixed — Cloudflare Worker panel «opens but nothing works»
- **Tunnels were switched off on every Cloudflare deploy.** No CF deploy path (app deployer, wizard, `wrangler.jsonc`, deploy bot, self-update) set `DATA_PLANE_ENABLED`, so the Worker served the panel and answered every VLESS/Trojan tunnel with 403. All paths now set it (self-update adds it when missing); the panel shows a red «tunnels are off» banner with a one-tap 🔌 fix (`/api/data-plane`, confirmation required; UUID/KV/users/secrets kept).
- **Every handshake failed with 1002 on new compatibility dates.** From 2026-03-17 Cloudflare delivers binary WebSocket frames as `Blob`; the reader treated them as bytes. `binaryType = 'arraybuffer'` is set before `accept()` and the reader is Blob-safe.
- **Sites hosted on Cloudflare (direct connect closes with 0 bytes) now retry through ProxyIP/SOCKS** instead of failing; the decision is cached per `host:port` for 30 minutes, and the pending client read is carried over, never dropped.
- **The IP test no longer marks good Cloudflare clean IPs dead.** A Worker cannot reach Cloudflare addresses, so those entries are now tested from the owner's browser; plain-HTTP ports stay «unchecked» instead of «dead».
- When the panel is opened through a VPN (viewer country ≠ IR), the IP test and the repository scan warn that the result measures the VPN, not the owner's line.

### Added — settings other clients have and Cat lacked (Settings → Routing / Config test)
- **Sniffing (detect site names)**: mihomo `sniffer` for TLS/HTTP/QUIC, route-only (`override-destination: false`), so routing rules and ad blocking also catch apps that connect by IP. Replaces the subscription's own `sniffer` instead of duplicating it. Off by default.
- **FakeDNS** switch: on (default, unchanged) = `fake-ip`; off = `redir-host` (real IPs) for apps that refuse `198.18.x.x`.
- **System HTTP proxy** (Android 10+): `VpnService.Builder.setHttpProxy(127.0.0.1:2080)` so browsers/apps that honour the system proxy use the core directly. Off by default.
- **Ping address**: Google (default) or Cloudflare `generate_204` (HTTPS only) for every config's real delay test.
- All four apply immediately (a running tunnel reconnects) and are cleared by «reset settings». «Mux» was deliberately not added: the core cannot speak the multiplexing Xray servers use, so the switch would break working configs.

### Tests
- New `scripts/panels/worker-realtraffic.test.mjs` (miniflare, real VLESS traffic through the Worker; fails on the beta239 Worker with `1002`), `panel-selfupdate` block 11 (DATA_PLANE binding), new `Beta240CoreOptionsTest`.

## [1.10.0-beta239] — 2026-11-05 (Panel 6.80.0)

### Fixed — Fox VPN: the persistent «406» after sign-in (rebuilt on FoxyVPN 2.0.1, MIT)
- **The bot check is now answered where it is raised, as the same client.** Mozilla's servers (sign-in and `vpn.mozilla.org`) sit behind Fastly's bot check, which answers `406` with a challenge page. The old code always solved it on the sign-in host, with a Chrome identity, and kept one global cookie list — so the cookie never matched the request being retried (above all the Guardian/VPN calls), and the 406 came back every time. Now the page that challenged us is solved on ITS host with the retried request's own User-Agent, cookies are kept per host (with `Domain` / `Max-Age` rules), and a solved cookie is copied to every Mozilla host the app talks to. Retries stop at 5 and stop at once when the challenge cannot be solved.
- One fixed identity: desktop Firefox **159** for sign-in and the check, and the official app identity `MozillaVPN/2.35.0 (sys:android <version>; iap:true)` for the VPN service calls (plus `Accept: application/json`, as the official client sends).
- After a successful answer the app checks that the cookie is really accepted from this line; when it is not (the exit IP changed), the error now says so in plain Persian instead of a bare «406», with the exact step that failed.
- New pure helper `FoxFastlyChallenge.kt` (challenge detection, `init([…])` parsing with strings/escapes, trusted origins only: `https` on 443 for the four Mozilla hosts) + `FoxCookieJar`.

### Added — Telegram proxy (MTProto) finder that really tests on your line
- Tools → «✈️ پروکسی تلگرام (MTProto)»: downloads a public, frequently re-verified MTProxy list (MIT-licensed data, through jsDelivr first because raw GitHub is often filtered) — or tests your own pasted `tg://proxy` / `t.me/proxy` links — and tests every proxy from your network on protected sockets (outside the VPN).
- FakeTLS proxies (`ee…` secrets, the kind that passes DPI best) get a **real FakeTLS handshake**: the ClientHello carries an HMAC of the proxy's secret, and only a genuine proxy can answer with the matching HMAC — ✅ means the proxy is alive AND your network let it through. Other secret types are honestly marked 🟡 (port open only). «✈️ Open the fastest in Telegram» hands the best one straight to Telegram; «Copy» gives `t.me/proxy` links.

### Added — protocols / subscription features other clients had and Cat lacked
- **Hysteria v1** (`hysteria://`): the manifest already opened Cat for these links but they were silently dropped. Now converted to mihomo `type: hysteria` (auth, peer/SNI, up/down with the required defaults, protocol, obfs, ALPN) and back to a share link.
- **Hysteria2**: `pinSHA256` (certificate pin — the secure way self-signed servers are shared), port hopping (`mport=` or `host:443,20000-30000` → mihomo `ports`) and ALPN are kept; they were dropped before, so such links could not connect. Certificate checking stays on for imported proxies (`insecure=1` is still not honoured — a pin is).
- **Subscription provider headers** (`profile-title`, `profile-update-interval`, `announce`, `support-url`, `profile-web-page-url`, plain or `base64:`): the card shows the provider's title and announcement, a «Support» action opens the support link, «Usage page» opens the provider's own page, the background refresh honours a longer refresh interval, and a NEW announcement raises one notification. Values are sanitised (control/bidi characters removed, length caps, links only `https://` or `tg://`). Cat Panel already sent title/interval/page — the app now uses them.

### Docs
- `docs/COLLABORATION.md` §10: optional developer tools for collaborators (skill scanner first, token-saving, memory/graph, research, free-model routing) — outside the repo, nothing copied into the app.

### Tests
- New `Beta239FoxFastlyTest` (init parsing with brackets in strings and `\u` escapes, challenge page/prefix, trusted origins, per-host cookie jar, copy to all hosts, one-identity source guards) and `Beta239ProtocolsTelegramTest` (Hysteria v1/v2 conversion + round trip, MTProxy link parsing and secret kinds, a real FakeTLS handshake against an in-process proxy incl. wrong-secret rejection, provider-header parsing/sanitising/interval).

## [1.10.0-beta238] — 2026-11-05 (Panel 6.80.0)

### Fixed — Fox VPN sign-in (Mozilla account), checked against FoxyVPN 1.0.8 (MIT) and Mozilla's own web sign-in
- **«406 Not Acceptable» / «account unconfirmed» after a correct password or 2FA code.** The sign-in page now talks to the app over Mozilla's official WebChannel (`account_updates`: `fxa_status`, `can_link_account`, `login`), the same channel Firefox desktop uses, and the app only continues with a session Mozilla marked **verified** (no pending e-mail code / TOTP). The OAuth token exchange runs inside the page (Hawk-signed `POST /v1/oauth/token`, grant `fxa-credentials`) — the request Mozilla's edge accepts — instead of from the app, which Fastly answered with 406.
- Polling WebView storage (the old path) is kept only as a fallback and only accepts verified sessions, so the dialog no longer closes early on an unverified session; a «sign-in without a session» no longer calls Guardian activate blindly.
- The page is opened at Mozilla's desktop sign-in entry (`context=fx_desktop_v3`, `service=sync`) with a Firefox-for-Android browser identity (no `; wv` marker); the «Done» button checks before closing instead of auto-dismissing.

### Added — three more free/trial hosts for the Node panel (each with its own profile)
- **Zerops** — the app writes `zerops.yml` (Node 22, port 8080, `httpSupport`) into the repository; guide: enable the Zerops subdomain (`…zerops.app`). $15 starting credit, 100 GB traffic per month.
- **Seenode** — Git web service; the guide tells you to change the Port field from 80 to **8080**; `*.seenode.app` with TLS and WebSockets.
- **Hostim.dev** — Git deploy needs a Dockerfile, so the app writes one (`node:22-alpine`, `EXPOSE 8080`); guide: HTTP Service «Public website», port 8080; `*.hostim.dev`. 5-day trial project.
- All three: no permanent disk → `CAT_NO_DISK` (the main UUID lives in `cat-config.json` and survives every deploy); the panel names the host (`CAT_HOST`). Slipway was not added: it is a self-hosted deploy panel (your own server, or $29/month hosted), not a free host.

### Added — encrypted DNS scan (DoH / DoT) with poisoning check (idea from WhiteDNS Clean IP Finder, written from scratch)
- Tools → «🔒 اسکن DNS رمزدار (DoH / DoT)»: tests 9 well-known DoH/DoT resolvers (Cloudflare, Google, Quad9, AdGuard) or your own list (`https://host/dns-query`, `tls://host`), on protected sockets with full certificate + host-name check. Each line shows latency, the answer for a test domain, and ☣️ when the answer is an Iranian poisoned address (10.10.34.x etc.); a resolver whose own name resolves to a poisoned address is reported as such. «Copy» gives only the clean resolvers.

### Added — working together (owner + Grok + ملاد)
- `docs/COLLABORATION.md` (Persian): roles, fixed rules, where everything is, work flow, task board with acceptance criteria, bug-report template, review checklist, definition of done. `.agents/HANDOFF.md` for hand-overs.
- `scripts/review-worktree.sh <commit|branch|PR#> [--base ref]` (idea from herdr-redline): checks the change out in its own detached git worktree, runs codemap / Kotlin syntax / node-panel copy / affected panel tests there and writes `REVIEW.md` + `REVIEW-PROMPT.md` for a human or AI reviewer. Works in shallow clones.

### Tests
- New `Beta238FoxWebChannelTest` (WebChannel messages and verified-session rule, in-page OAuth wiring, the three host profiles, DoH/DoT spec parsing and DNS answer parsing). `NodeHostTest` / `node-host.test.mjs` know the 9 host kinds.

## [1.10.0-beta237] — 2026-10-30 (Panel 6.80.0)

### Fixed — Cat Fox VPN, checked line by line against Firefox's own IP Protection code
- **«Works for a while, then nothing opens until I reconnect».** The Mozilla ProxyPass was renewed only inside a tunnel, in its last 60 seconds: every connection opened in that minute started its own renewal at once, all of them waited for vpn.mozilla.org, and when the renewal had to fall back to a normal request it went through the VPN — into the Fox bridge, which needed the very pass it was fetching. Now, as in Firefox (`ProxyPass.rotationTimePoint`), one background renewer replaces the pass 5 minutes before it ends while the old one still works (Firefox: 2 minutes); every tunnel uses the result of that one renewal, a tunnel never starts a second one, and a 401/407/429 from Mozilla's node triggers one shared renewal / account switch instead of one per connection. Only while the bridge is in use (no renewals with the VPN off).
- **Reconnecting after an hour hung the first pages.** An expired pass is now renewed when the bridge starts — before the VPN is up, on a protected socket — not inside the first tunnel.
- **Phones on Android 8–10: Fox pinged fine but never connected.** With «split ClientHello» on (the default) the node handshake went through a socket wrapper that the platform TLS on these versions bypasses (it writes to the wrapped socket's descriptor), so every tunnel failed while the ping (which never splits) looked healthy. A split handshake that fails at once is now retried unsplit and that node stays unsplit for the session; timeouts are not retried (that is the line, not the wrapper). The same retry runs for sign-in / Guardian requests on a protected socket before the unprotected fallback.
- **Guardian answers handled like Firefox (`GuardianClient.toError`):** 401 → get a fresh sign-in token and ask again; 403 → enroll (`/api/v1/fpn/activate`) and ask again; each once. (A 401 used to be answered with «activate», which cannot help a rejected token.) Enrollment uses `experiment=alpha`, Firefox's own value; `ip-protection` is not one the server knows.
- **Wi-Fi ⇄ mobile:** the pooled HTTP/2 connections to Mozilla are dropped as soon as the phone is on another network (a «no network» moment in between is skipped), instead of every new page waiting on a dead connection first.
- **Sign-in and Guardian requests now check the certificate's host name** (the layered TLS socket only checked the chain) — passwords, sign-in tokens and the pass travel there.
- **Plain-HTTP proxy requests** (`GET http://host/…` sent to the bridge as an HTTP proxy) are forwarded to port 80 in origin form; they were tunnelled to 443 and answered «200 Connection Established».
- The browser identity sent to Mozilla is Firefox 152 (was 138; the live server list already serves Firefox ≥ 151 a different US node).

### Tests
- New `Beta237FoxPassTest` (pass states and the 5-minute window, Guardian 401/403 steps, split-retry rule, network-switch rule incl. «none» in between, HTTP-proxy request parsing / origin form, engine wiring). `Beta211FenixHttp2Test` follows the renamed expiry lookup.

## [1.10.0-beta236] — 2026-10-30 (Panel 6.80.0)

### Changed — bottom dock (owner's screenshots)
- **The tapped dock tab always shows its name next to the icon**, in every design (before: only in Pixel/Portal, or in the Old design only while connected).
- **The active cell grows to fit «icon + name»** and the other cells shrink to icon-only (animated, small spring) — the five cells were equal, so longer names such as «ضدسانسور» / «تنظیمات» were cut to «…». Re-measured when the bar width changes (rotation, split screen).

## [1.10.0-beta235] — 2026-10-30 (Panel 6.80.0)

### Added — the four owner requests
- **🗃️ Clean-IP repository picker** (Clean IP → IP tab): tick IPv4 / IPv6 / domain (several = mixed), pick the operator (All / MCI / Irancell / TCI / Rightel) and how many. `GET /api/ip-repo` only *proposes* (healthy repo IPs + edge ranges for that operator; IPv6 in the edge's own shape; domains only if they resolve to Cloudflare right now); the owner's browser then tests each one on their own internet (an answer under 40 ms is a local refusal, a timeout is dead; IPv6 is skipped with a note when the device has no IPv6). Only the ones that answered are added, each on the port it answered on (`IP:443`, `[v6]:443`, `name:443`).
- **🔐 Advanced ECH** (Settings → SNI & fingerprint): fetch names that publish an ECH config *now* (live HTTPS-record check, `GET /api/ech-pool`) and DNS IPs, combine into `domain+udp://IP` and — only for resolvers with an IP certificate — `domain+https://IP/dns-query`, save as `echPool`. Every TLS config of the sub takes the next line (round-robin) while ECH is on with its default value; `tcp://` is never produced (Xray's `ech.go` has no such scheme — the config would fail). The ECH record lookup now accepts answer type 65 (HTTPS) as well as 64.
- **♻️ Automatic usage reset** per user («reset used traffic every N days», 0–365): checked whenever the user's usage is read and by the cron (≤ 60 users per run).
- **☁️ Today's Cloudflare requests** on the dashboard (Workers free plan: 100 000/day, resets 00:00 UTC): the account's real number through the deploy token when it may read analytics, else this panel's own count marked «approx»; one Telegram warning a day at 80 %. Hidden on Node/Vercel.
- **🔒 Optional Reality on KataBump** (direct-port hosts only, OFF until the owner turns it on with a confirmation): the adapter downloads the official Xray-core `v26.10.21` (SHA2-256 checked against the release `.dgst`), makes an X25519 key pair on the host, and runs one VLESS-Reality (Vision) inbound per operator profile on 127.0.0.1 (`www.speedtest.net` · `www.microsoft.com` · `www.cloudflare.com` · `cdn.jsdelivr.net`). The one public port carries both: a TLS ClientHello goes to the inbound of its SNI, everything else is the panel (HTTP / WebSocket) as before. The panel proves the path through the public port (the real site certificate for the SNI) before any Reality line reaches a sub; Reality traffic is not metered, so only the owner and users without a volume quota get it (and only they are in Xray's list). Private ranges are blackholed. `GET/POST /api/node/reality`.

### Tests
- New `scripts/panels/panel-680.test.mjs` (ECH list forms + round-robin, `/api/ech-pool`, `/api/ip-repo` by kind/operator, resetDays, `/api/cf-quota`, Reality line rules; also on the minified/obfuscated builds) and `scripts/panels/node-reality.test.mjs` (real launcher + adapter with a stand-in Xray and a test CA: off by default, confirm required, proof through the public port, 4 lines in the sub, TLS routed by SNI while HTTP and the WebSocket tunnel keep working on the same port, metered users excluded, off removes the lines; ClientHello parser on a real hello, unzip, X25519 pair, Xray JSON).
- `panel-dom.test.mjs`: repo picker adds exactly the answering candidates (instant refusal and timeout left out); ECH fetch → combine → save; reset field; Reality card hidden on Cloudflare.
- Budgets: paste raw 890 000 → 930 000 (release guard 900 000 → 940 000), gzip 266 000 → 278 000 — measured 907 451 / 273 462 B.

## [1.10.0-beta234] — 2026-10-30 (Panel 6.79.4)

### Changed — node hosts: «if I add 10 configs, all 10 must work»
- **Every typed IP on a Node host is tested by the panel itself before it reaches a sub.** The panel connects to `IP:port` on its own edge (TLS with SNI = the host name on HTTPS hosts, plain on a single-port host) and asks for a WebSocket upgrade on its tunnel path; only a real `101` counts. Passed IPs ride the sub (cached 30 min), failed ones stay out (re-tested after 10 min). On Railway any of its edge IPs passes (the edge routes by SNI); on a one-server host (SmarterASP, KataBump) only that server's IP passes — so a pasted IP that cannot reach the server never becomes a dead config.
- **Clean IP page on a node:** per-host capability list (✅ exits: 🧦 SOCKS for every site, 🎯 ProxyIP for Cloudflare-hosted sites; ✅/⚠️ extra IPs; ✖️ Cloudflare scanner and other ports — not behind Cloudflare; KataBump: a `kdns.fr` name on Cloudflare unlocks them), an «extra IPs» box with **💾 Save & test**, and each IP shown ✅ (ms) / ❌ (left out).
- `/api/node/ips` returns each typed IP with its test result; `?refresh=1` re-tests.

### Fixed
- **Panel page regexes lost their backslashes inside the page template** (`/[\s,]+/` became `/[s,]+/`): manual clean IPs, the SNI pool, SOCKS/ProxyIP lists and the user's SOCKS picker were split on the letter «s» instead of spaces/new lines (`speedtest.net` / `socks5://…` broke), the port match in the scanner (`:\d{1,5}`), the TOTP space strip and IPv6 bracket strip did not work. All 14 escapes fixed; a test guards the rendered page.

### Tests
- `node-server-ips.test.mjs`: untested IP not in the sub, 404/refused IPs left out, probe uses SNI = Host = name on the node port, cache, plain-edge probe, `/api/node/ips` results, page widgets, rendered regexes. Gzip budget 264 000 → 266 000.

## [1.10.0-beta233] — 2026-10-30 (Panel 6.79.3)

### Fixed — a panel on a Node host (owner's SmarterASP screenshots: the panel is up, v6.79.2)
- **The server's own IP is now in the configs automatically.** On a Node host the sub listed only the host name. The panel now resolves its own name (the host's resolver through the adapter, else DoH; cached 10 min, never a Cloudflare IP) and adds «🏠 Server IP» lines next to the name — same SNI/Host, same port — so a network that blocks or poisons the name still reaches the server. IPs the owner or a user typed are used too (Cloudflare IPs dropped: they cannot reach a host that is not behind Cloudflare).
- **«Clean IP» was a blank page on a Node host** (its Cloudflare-only views were hidden, nothing replaced them). It now shows «🏠 This server's IPs»: the name, the auto-found IPs and typed ones, with «🔄 Find again» (`GET /api/node/ips`).
- **Exit location works on a Node host.** The «Locations & exits» page was hidden and a user's exits were dropped with «ProxyIP/SOCKS are not used here». Now a user's (or the owner's) own 🧦 SOCKS exits move every site to that country, and 🎯 ProxyIP exits carry the Cloudflare-hosted sites: the data plane recognises Cloudflare-hosted NAMES by DNS (on Cloudflare the direct dial to them fails by itself). Never the built-in default ProxyIPs, no 🧬 SNI lines on a node. The note says plainly which kind moves what.
- Launcher: with read-only site files, a newer panel release goes to a temp folder (linked to ./node_modules); with no GitHub the panel that came in the zip keeps running.
- A node never lists the free clean-IP library (its «IP:443» feed entries slipped past the Cloudflare filter in CI, where the feeds load) nor panel-wide feed exits — only the owner's/user's typed IPs (bare, on the node's one port) and a pinned user's exits.
- New `scripts/panels/node-server-ips.test.mjs` (9 tests, also against the minified build); `node-host.test.mjs` accepts the server-IP lines; jsdom check: the Clean IP page shows the server-IP list on a node.

## [1.10.0-beta232] — 2026-10-30 (Panel 6.79.2)

### Fixed — SmarterASP Linux «Failed», exit code 1 (owner's screenshot)
- The runtime runs the app «from website files», which can be read-only for the app process; the launcher wrote its panel cache (./cat-code) on the first start, so that write could end the start with exit 1. The SmarterASP zip now carries **cat-code/ prebuilt** (the Worker patched exactly like the launcher does — Kotlin `NodeHostPanel.patchPanel`, byte-identical output checked), so the first start writes nothing and downloads nothing.
- Read-only folder with nothing prebuilt (older zips): the code goes to a temp folder whose `node_modules` links back to the site's (the adapter imports `ws`); users/settings fall back to a temp folder instead of «no storage».
- With a panel already cached, the GitHub release check waits 8 s at most (was 20 s) so a dead route cannot hold the start past the health check.
- `server.js` uses a namespace import, so an `index.js` left over from an earlier upload still loads; a failed start prints the first stack lines for «View Runtime Logs».
- The guide follows the runtime's own rule: Stop → extract the fresh zip over the old files → Save & Start; if Failed, «View Runtime Logs».
- `smarterasp-linux.test.mjs`: read-only folder (chmod a-w) + CommonJS runner + unreachable GitHub, both with the prebuilt cat-code and with an older cat-bundled zip → starts, /health 200, /sub gives configs.

## [1.10.0-beta231] — 2026-10-30 (Panel 6.79.2)

### Fixed — SmarterASP Linux «Unhealthy», 6 restarts, exit code 0 (owner's screenshot)
- The Linux runtime loads the Startup file from its own runner, so `process.argv[1]` is not `index.js`; the launcher only started when it was, so it loaded, did nothing and exited 0 — the host restarted it again and again. Reproduced (CommonJS runner `require(index.js)` → silent exit 0) and fixed: a deployed folder (a `cat-config.json` next to `index.js`) now starts anyway (`CAT_AUTOSTART=0` turns this off); the first log line says how it was started and which PORT it got. `server.js` no longer starts a second copy.
- The SmarterASP zip now carries the panel of the app's own version in `cat-bundled/` (the release's exact files + SHA-256 list). The first start uses it with no GitHub request at all; later starts update from GitHub as before and keep the cache if that fails.
- `smarterasp-linux.test.mjs`: a CommonJS runner loads `index.js` with GitHub unreachable → starts from `cat-bundled`, `/health` 200. New `Beta231SmarterAspRunnerTest.kt`.

## [1.10.0-beta230] — 2026-10-30 (Panel 6.79.2)

### Changed — SmarterASP Linux «Node.js App» page (owner's screenshot)
- The runtime's defaults are Startup file `server.js` and Health path `/`. The SmarterASP zip now carries a 3-line `server.js` that starts the same launcher, so the default works; the guide names the real fields (site1 → NodeJs → Configuration: Node.js 24 LTS, Framework Other, Application root `.`, Startup file `server.js`, Health path `/health`) and says State must become Running.
- `/health` answers 200 (the panel's root redirects, which a health check may count as down).
- `smarterasp-linux.test.mjs` now starts through `server.js` and checks `/health`.

## [1.10.0-beta229] — 2026-10-30 (Panel 6.79.2)

### Changed — SmarterASP guide from the real control panel (owner's screenshots)
- The country is the **«Server Location»** list of the «Create Linux Hosting Account» form (default «United States (Las Vegas)»), not the card code; the guide and «📍 Server country» say so.
- The guide walks the form: Website / Folder Name `site1`, the password rule (8–20 characters, letter + number + one of `[]()!@$^,.~|=-_{}#`), the tick, Create.
- FTP fallback names where the details are (Overview → Server Details: `LINUX….SITE4NOW.NET`, `<user>-001`, control-panel password).
- The warning quotes the form's own rule: «all bots and phishing sites will be deleted without notice».

## [1.10.0-beta228] — 2026-10-30 (Panel 6.79.2)

### Added — SmarterASP Linux trial
- SmarterASP's control panel now offers two 60-day trials: «60-Day Free Trial» (W60-US, Windows/IIS) and «60-Day Free Linux Trial» (W60LX-US: a real Node app with start command, variables and logs, 800 MB memory). The guide and the 🧭 wizard name both; Linux is recommended. The same zip runs on both — on Linux: start command `node index.js`, PORT from the host, the vendored `ws` needs no npm install (proved by `smarterasp-linux.test.mjs`, real launcher process from the exact zip layout: listen on $PORT, /api/version, /sub, WebSocket 101).
- The trial card codes end with the location (-US), so SmarterASP's country now defaults to 🇺🇸 USA; Europe only if a card with a Europe code is offered.
- After a panel answers, the app checks whether the host's web server hands out `cat-config.json` (UUID + Trojan password) — shared hosting may serve the folder — and warns with what to do.

### Fixed
- **Chain/link exit lost the end of a response** (Panel 6.79.2): when the last WebSocket data frame and the close frame arrived in one read, the data was dropped (e.g. the end of an HTTP reply through «exit via linked panel»). Regression test in `chain-protocols.test.mjs`; this also removes the occasional failure of `katabump-cf-link.test.mjs` under load.

## [1.10.0-beta227] — 2026-10-30 (Panel 6.79.1)

### Added — «📍 Server country» before every free-host install
- Every host now starts with a country question (⚡ automatic install and 🧭 from zero), and each host applies it the only way it really can:
  - **Railway** (Netherlands-Amsterdam, USA-Virginia, USA-California, Singapore): the app sets it itself; **«📍 Change the server country»** under «📋 My panels» moves an existing Railway panel (same service, domain and configs).
  - **Shiprr** (eu / us / asia / oc) and **SmarterASP** (Europe-Amsterdam / USA): the host gives the app no way to set it, so the pick is written into the guide — «Region = eu» in Shiprr's New-app form, «data center = Europe (Amsterdam)» on SmarterASP's sign-up form.
  - **KataBump** (France) and **Lucity** (EU): one country only — shown, with where to go for another country.
  - **Bot-Hosting**: the host decides; the dialog says so and the panel name gets the node's flag after install.
- Saved panel names carry the country flag. The Railway token dialog no longer has its own radio list (the country is asked first).
- `HostRegions.kt`: the per-host country table (pure Kotlin, JVM-tested).

### Tests
- `Beta227HostCountryTest.kt`.

## [1.10.0-beta226] — 2026-10-29 (Panel 6.79.1)

### Fixed — linked panels (KataBump ⇄ Cloudflare) and every VLESS/Trojan chain exit
- **The chain never reached a Node panel.** Three wire bugs, found with a new real-socket test (real launcher process + Cloudflare panel), meant «exit through the linked panel» and every VLESS/Trojan chain to a Node/Vercel/KataBump panel could not carry a byte:
  1. the WebSocket client key was 24 random characters instead of base64 of 16 bytes — Node's `ws` (all Node hosts) answered `400` to the upgrade;
  2. the VLESS request had no «addons length» byte, so a real VLESS server (Xray or our panel) read the command as the port and refused it;
  3. the dialer waited for the server's first answer before letting the phone send — but VLESS servers only answer with the first target data and Trojan servers never answer, so every chained connection hung until its timeout. It now returns at once and strips the 2-byte VLESS answer when it arrives.
- Proven end to end: phone → Cloudflare panel → (sockets) → KataBump launcher on one port → target, both the source and the minified artifact.

### Added — server country per host
- **Railway: «📍 Server country» picker** (Amsterdam — recommended for Iran, Virginia, California, Singapore). The app sets it through `serviceInstanceUpdate` / `multiRegionConfig` right after creating the service (step 4/8); if Railway refuses, the install continues on the account's preferred region with a clear note. The saved panel name carries the flag.
- **Bot-Hosting:** the country cannot be chosen (their rules); after install the app shows the real node and its country (fi / de / us / fr / eu).
- Guides now state each host's rule: KataBump France only (OVH Gravelines), Lucity EU only (PORT 8080 automatic, «Generate Domain» needed), Shiprr region eu / us / asia / oc at app creation (a preference, may fall back), SmarterASP Europe (Amsterdam) or USA at sign-up.

### Tests
- `katabump-cf-link.test.mjs` (13 checks, real processes and sockets) in `npm test` and the artifact step; `chain-protocols.test.mjs` asserts the real VLESS layout and parses it back; `Beta226LinkRegionTest.kt`.

## [1.10.0-beta225] — 2026-10-29 (Panel 6.79.0)

### Changed — free-host panels audited host by host
- **Each panel knows its host.** The app writes `CAT_HOST` (katabump / bothosting / railway / lucity / shiprr / smarterasp) into `cat-config.json` (Railway: a variable; Railway and IIS are also recognised by themselves). The panel note names the host and only offers what that host can do: KataBump «one port only, plain ws» + how to get TLS (kdns.fr on Cloudflare) or, without a domain, «🔗 Link panels» from the Cloudflare panel; HTTPS hosts «TLS 443 on the host's own name» + the 🟧 Cloudflare front; SmarterASP over http «open it with https:// for TLS configs».
- **Cloudflare-only sections are hidden where they cannot work.** On a direct Node host (KataBump IP:port, Railway/Bot-Hosting/Lucity/Shiprr/SmarterASP HTTPS) the clean-IP scanner, ProxyIP repositories, SNI spoof, exit-location / VIP / bridge / SOCKS cards are hidden (they never changed a Node config); on Vercel the ProxyIP/SOCKS location cards are hidden. They stay in the page (nothing removed), WARP-on-Xray and «🔗 Link panels» stay visible, and a Node host reached through Cloudflare keeps everything.
- **🟧 Cloudflare front for Node hosts with an HTTPS name.** The front Worker built for Vercel now also fronts Railway, Bot-Hosting, Lucity, Shiprr and SmarterASP (https): the app asks for a Cloudflare token, shows exactly what it will create, deploys `cf-front.js` pointed only at that host, saves the name in that host's Cat panel and adds the two «🟧» configs. The panel puts one VLESS + one Trojan «🟧» line first (front name as address/Host/SNI, TLS 443); sites still see the host's own IP. A request that arrives through the front is answered as the host's TLS edge even when Cloudflare added a `cf-ray` on the way out.

### Fixed
- **KataBump: forged forwarded headers.** KataBump has no proxy in front of the port, but a client could send `X-Forwarded-Proto: https` (+ `X-Forwarded-For`) and get a fresh login budget and TLS/«wrong host» lines. With `CAT_HOST=katabump` the panel believes `cf-ray` only from Cloudflare's published edge ranges and ignores `X-Forwarded-Host/Port/Proto/For` from clients.
- Renewal reminders said «KataBump» and opened KataBump's page for Bot-Hosting too; each host now has its own title, text and page. The «Ready» dialog no longer says «KataBump» for other hosts, and «✍️ I will type the address» after a failed check opens the form of the host that failed (it always opened KataBump's).
- **Linking a KataBump panel to a Cloudflare panel.** A Worker's `fetch()` refuses bare IPs and ignores ports other than 80/443, so pasting a KataBump code into a Cloudflare panel always failed with a vague «did not answer». The Cloudflare panel now says at once to make the code there and paste it in the KataBump panel (which calls the Worker); the KataBump note explains the same order. «Real check» still runs the real raw-socket tunnel probe when the peer's API cannot be fetched from Cloudflare.
- The SmarterASP 60-day trial reminder existed only as a constant; it is now scheduled 5 days before the end.
- «🔐 Logins and links» told Bot-Hosting, Railway and SmarterASP users to «log in with GitHub»; each host now says how you really log in.
- SmarterASP / IIS: the launcher wakes the site through its public address after 9 idle minutes (IIS stops idle sites and the next phone hit a cold start); `CAT_KEEPALIVE=0` turns it off.
- The launcher logs the host and the container's memory limit (KataBump free 308 MB, Bot-Hosting 256 MB) at start.

### Tests
- `node-host.test.mjs`: front lines on an HTTPS host / through the front / on the plain edge / cleared, `data-plat` + hiding CSS, Cloudflare edge keeps everything, a KataBump launcher started from `cat-config.json` refuses forged `X-Forwarded-*` / `cf-ray` (configs and login lockout), `hostOf` / `directHost` / `containerMemoryMb` / `keepWarm`. `Beta225FreeHostsTest` (config host, front eligibility, renewal pages, trial delay, wiring). Paste-artifact gzip budget 262 000 → 264 000 (measured 261 954 B before the raise).

## [1.10.0-beta224] — 2026-10-29 (Panel 6.78.0)

### Added — Cat panel on SmarterASP.NET (60-day free trial, Windows/IIS)
- New «🪟 SmarterASP.NET» card in the Cloud tab (start-from-zero steps, guide, «📦 Save the files», «✍️ Add my panel», my panels). No ⚡ automatic install and no 🔁 renew there: SmarterASP has no API for it, so the card only shows buttons that really work.
- The app's zip is ready for IIS, where nothing can run `npm install`: the launcher, `web.config` (Node through `httpPlatformHandler`, the port IIS gives in `PORT`, up to 2 min first start, log in `App_Data/cat-node*.log`), a writable `App_Data` (users in `App_Data/cat-data`, panel cache in `App_Data/cat-code`), the `ws` 8.22.0 library in `node_modules/ws` (MIT, unmodified) and this phone's `cat-config.json`. Releases also carry `cat-node-panel-smarterasp.zip` (without `cat-config.json`).
- Launcher IIS mode (`CAT_BEHIND_IIS=1`): it listens on `127.0.0.1` only; the `web.config` rewrite adds a `/__cat_edge/<on|off>/<client IP>` tag that the launcher turns back into the original URL + `X-Forwarded-Proto/For`, so the subscription gives TLS on the site:443 for https and site:80 without TLS for http — never IIS's private port — and the login lockout counts the real client IP (a forged `X-Forwarded-For` or a second tag cannot change it).
- Adding the panel waits up to 120 s (the first start downloads and SHA-256-checks the panel) and, when an https temp address does not answer, tries the same address once over http. The real test (panel, subscription, WebSocket 101) decides; shared-hosting limits are explained in the guide and in the failure text (Node enabled, files in the root, the log lines to look for).
- «📦 Fresh files to upload again» in a saved SmarterASP panel gives a zip **without** `cat-config.json`, so uploading it over the site keeps the panel's UUID and configs.

### Changed — Cat Fox VPN
- Only the web ports Mozilla's proxy carries (80, 443, 8080, 8443) are asked for; other ports are refused locally at once (SOCKS «not allowed» / HTTP 403, logged once per port as `fenix.port.refused`), so apps switch to their 443 fallback instead of waiting. `github.com:22` goes to `ssh.github.com:443`.
- A 400/502/504 for one destination is that site's problem: the node, its session and the remembered good node stay. Only when 3 different destinations fail like that within 30 s is the node suspected and the next one tried (ideas from an independent GPL-3 client; no code taken). 8080/8443 were wrongly treated as non-web before.
- The Fox card says in plain words that it is web-only (calls and games do not pass).

### Added — crash reports
- On Android 11+ CrashWatch reads Android's own exit records once per new entry: an ANR (with the first 120 lines of its thread dump), a native crash, excessive resource use or a start-up failure becomes the crash report (notification + diagnostics panel + Downloads copy) instead of «closed unexpectedly»; low-memory and user/system stops go to the diagnostics log only and no longer raise the «closed unexpectedly» notice. The first run only records history.

### Tests
- `Beta224HostFoxCrashTest` (port policy, target-failure window, Fox wiring, SmarterASP host/fallback/files/card, CrashWatch exit reasons); `node-host.test.mjs` runs the launcher exactly as IIS does (127.0.0.1, tagged https/http/untagged subscriptions, WebSocket through the tag, lockout by tagged IP, `iisEdge`/`codeDirOf`).

## [1.10.0-beta223] — 2026-10-29 (Panel 6.78.0)

### Added — app (Xray engine)
- **The real Xray-core is now inside the app, for the configs the Cat core cannot run as written.** The official XTLS/Xray-core (MPL-2.0, v26.10.21, pinned commit `1b1647c`) is compiled unmodified from source in CI (`scripts/build-xray-core.sh`) together with a small Cat runner (`scripts/xray-runner/main.go`) and shipped as `libxray.so` for arm64-v8a, armeabi-v7a, x86 and x86_64.
- Configs with `finalMask` (the Irancell «F&F» method, e.g. `fm=tlshello-0-len`) are carried by Xray automatically: each one gets its own `127.0.0.1` SOCKS inbound and the Cat core sees a local SOCKS entry with **the same name**, so groups, the location list, latency tests and route memory work unchanged. Xray dials the server with the original VLESS / Trojan / VMess settings (TLS or REALITY, ws / httpupgrade / xhttp / grpc / raw, SNI, ALPN, fingerprint incl. `unsafe`, `cipherSuites` passed through) **plus a real `finalmask`**: `tlshello-0-len` = split the TLS ClientHello into TLS records of 100–200 bytes written at once; `tlshello-<delay>-<length>`, packet ranges (`1-3` for REALITY), Xray JSON `{"tcp":[…]}` and the legacy `{"fragment":{…}}` form are understood too.
- Everything else stays on the Cat core. Proxies Xray cannot take as-is (`skip-cert-verify` — Xray removed `allowInsecure` —, ECH, certificate pins, chained `dialer-proxy`) keep the beta221 path (fragmenting proxy).
- **No VPN loop:** the runner registers an Xray dialer controller that hands every new socket to the VPN service for `protect()` over a private unix socket (app-private directory, same-UID check). The runner exits when the app process dies (stdin watch); leftovers are killed by PID on the next start.
- **Fallback:** if Xray is not packaged, switched off or does not start, the same connect attempt is repeated on the beta221 path (log `xray.fallback.byeDpi`). Xray starts before the Cat core so its first health checks already find the local ports.
- «🧬 Real engine status» shows the Xray state and has an on/off button (default on). The firewall guide now says that F&F configs run on the built-in Xray core and that `semi-python` is not a real cipher name (Xray ignores it too).

### Verified
- The runner was built locally against Xray-core v26.10.21: the generated config (VLESS+ws+TLS F&F, Trojan+xhttp, VLESS+REALITY+Vision, VMess+grpc) passes `xray -test`; a live run protected the outbound socket through the unix socket and the ClientHello left as 11 TLS records (at most 194 bytes each); closing stdin stopped the runner.

### Tests
- `Beta223XrayEngineTest`: eligibility, YAML swap keeps names/groups, the full F&F outbound, `finalMask` forms, Xray fingerprint names, inline Trojan/xhttp entries, leftovers still go through ByeByeDPI, service order/fallback/stop wiring, pinned build + protect contract.

## [1.10.0-beta222] — 2026-10-29 (Panel 6.78.0)

### Changed — code organisation (VPN service per engine)
- `CatClientVpnService.kt` shrank from 6 468 to ≈4 270 lines: engine/feature code moved into `CatClientVpnService<Area>.kt` — `ConnectionTests` (list ping/speed), `QuickSpeed` (fastest reconnect), `DpiBypass` (fragmenting proxy), `Sstp`, `CatWarp` (Aether + Psiphon/Tor chains), `NetworkChange`, `RealInternet`, `Notifications`. Mechanical extension-function move (`scripts/dev/split-vpn-service.py`); behaviour unchanged. Code that creates the VPN interface (`VpnService.Builder`) stays in the core file.
- Source-contract tests read the service through `VpnServiceSources` (JVM) / `vpn-service-source.mjs` (panel tests), like MainActivity; both views also show an extension's receiver label as the class label, so moving code between files cannot break a contract.
- `docs/CODEMAP.md` lists the new files and their guards; `CodeMapTest` keeps the service core ≤ 4 600 lines and the parts extension-only.

## [1.10.0-beta221] — 2026-10-29 (Panel 6.78.0)

### Fixed — app (Irancell «F&F» recipe)
- **`finalMask=tlshello-…` now really takes effect.** Checked against the Cat core's source (mihomo v1.19.30): its proxy options have no `final-mask` and no `cipher-suites` field and unknown keys are silently dropped, so the F&F recipe's TLS-ClientHello split never happened. Configs that carry `finalMask=tlshello…` are now dialled through the app's own fragmenting proxy (the existing ByeByeDPI engine with the operator preset) — automatically and only for those configs, even when the global «DPI bypass» switch is off. Other configs are untouched; when the global switch is on everything is fragmented as before. If the fragmenting proxy cannot start, the connection falls back to the normal path (logged as `dpiBypass.fallback.direct`).
- Honest help text: the firewall guide and the profile summary say that the split is done by the app, that `cipherSuites=semi-python` has no equivalent in the Cat core and that `fingerprint=unsafe` means plain (non-uTLS) TLS there; if it still does not connect, try WARP or MASQUE/H2.

### Changed — code organisation (phase 2)
- `MainActivity.kt` shrank from 12 364 to ≈3 660 lines: the remaining screens/dialogs moved into area files (existing ones plus new `MainActivityUiKit`, `MainActivityAntiFilterTools`, `MainActivityAmneziaSstp`, `MainActivityNetworkTools`, `MainActivityDiagnostics`). Code is unchanged apart from the mechanical extension-function rewrite (`scripts/dev/split-main-activity-2.py`); behaviour and UI are the same.
- `CodeMapTest` now fails when `MainActivity.kt` grows past 4 200 lines or any `MainActivity*.kt` past 4 500, so it cannot turn back into a monolith.

### Tests
- `Beta220FinalMaskTest`: `final-mask` survives import, only those proxies get the fragmenting dialer, the global switch is unchanged, the service wires it.

## [1.10.0-beta220] — 2026-10-29 (Panel 6.78.0)

### Added — app
- **Real internet test after connecting.** «Connected» only means the tunnel came up. About 2 s after every connect and every route switch the service now makes real HTTPS requests from the app's own socket, which rides the VPN like any other app: a `generate_204` check plus a ~200 KB download. A card under the config shows ✅ works (reply time and speed), 🐢 slow / stalls (the «connected but Instagram freezes» case) or ❌ no internet (checked twice before a route is blamed). With the DNS-tunnel engine the app bypasses the VPN by design, so the card says it cannot measure instead of guessing. Every figure is measured; failures show the real error in the log.
- **Automatic next route + memory per network.** In Automatic mode a route with no internet is replaced by the next one of the running core without disconnecting (at most 3 automatic hops per connection; the user's own selection is never overwritten). Results are remembered per network — mobile data per operator by its public MCC/MNC code (e.g. Hamrah-e Aval vs Irancell), Wi-Fi and Ethernet separately; no SSID or subscriber id. A route that failed is skipped on that network for 6 h (unless it is the only one left); routes that worked (3 days) are tried first on the next connect. A route the user picks is measured but never auto-replaced. The card's buttons: «⏭️ Try next route» (live switch, or reconnect without this route when the core has no other), «🔁 Again», «📨 Report».
- **One-button opt-in report to the panel.** «📨 Report» shows exactly what would be sent and where, and sends only after «Send»: app version, Android SDK, operator family + MCC/MNC, network kind, engine family, config *kind* (e.g. `vless/ws/tls`), the real test result and a redacted log excerpt (URLs, IPs, domains, UUIDs, key=value secrets and long tokens removed). It goes to the user's own deployed panel (or the selected subscription's own https origin; never GitHub/jsDelivr/other file hosts). When sending fails (old panel, rate limit, no KV) the text is copied to the clipboard and the reason is shown.
- The plain-language guide explains the new card and its three buttons.

### Added — panel 6.78.0
- `POST /api/app-report` (public, tiny): accepts only Cat Client reports (`app: "cat-client"`), keeps only the anonymised fields listed above, ≤8 KB, one per minute per IP, ≤150 per day, one KV write per accepted report, a ring of the last 200; without a KV binding it answers 503 honestly instead of pretending.
- Owner-only `GET`/`DELETE /api/app-reports` and a «📨 App reports» section in the security settings: success rate per operator × engine plus the latest reports.

### Changed — code organisation («a fix in one place must not break another»)
- `MainActivity.kt` (≈12 000 lines) is split into the core plus area files `MainActivity<Area>.kt` (Advanced, CatWarp, Cloud, ConnectionTesting, Dashboard, Engines, Fox, Guides, RealInternet, Scanner, Subscriptions); behaviour unchanged.
- `docs/CODEMAP.md` (generated by `scripts/codemap.py`, enforced by CI and `CodeMapTest`) lists which file owns which feature and which tests guard it; `scripts/affected-tests.py` runs the guards of the files you changed.
- Source-contract tests read MainActivity through `MainActivitySources` (JVM) / `main-activity-source.mjs` (panel tests), so moving a function between area files no longer breaks them.

### Tests
- `Beta220RealInternetTest` (classify only from real measurements, route-memory policy, next-route choice, report kind/redaction/payload/target), `Beta220RealInternetJsonTest`, `Beta220WiringTest` (service ↔ app ↔ panel), `CodeMapTest`; panel `app-report.test.mjs` (anonymised storage, rate limit, daily cap, no-KV 503, owner-only view).

## [1.10.0-beta219] — 2026-10-29 (Panel 6.77.3)

### Fixed — app («connected, but nothing loads / Instagram freezes»)
- **Cat Warp: pages and Instagram hung after connecting.** The VPN interface always advertised MTU 1280, also for the two-hop transports whose inner hop only carries 1200 bytes (WARP-in-WARP, WireGuard-over-MASQUE) or 1162 (MASQUE-in-MASQUE) — the default for every «foreign exit» profile. Small packets passed, so it showed «connected», but every full-size packet was silently dropped, so pages, images and videos never finished. The interface now uses the transport's real size (from the config the engine actually runs, including after an automatic fallback); below 1280 it is IPv4-only, because Android refuses IPv6 on smaller interfaces (the same as the engine's own app).
- **Cat Fox VPN: after a few minutes nothing new opened.** The local bridge allowed only 64 connections and hung up on any further one; idle connections (which apps keep open for minutes) were never closed, so a normal phone filled all slots and every new connection — a new Instagram image, a new page — was refused. The limit is now 192, and when it is reached the connection that has been silent the longest (≥15 s) is closed for the new one.
- **Cat Fox VPN: one lost packet froze every app.** All connections shared one HTTP/2 connection to Mozilla; on a lossy mobile network one lost packet stalled everything at once. Busy phones now spread over up to 4 connections (24 tunnels each before another one is opened; a busy connection is still used while the next one is being dialled or if dialling fails). A dead connection is noticed faster (ping after 12 s of silence, 10 s to answer).
- **Cat Fox VPN: QUIC and DNS.** Mozilla's proxy carries only TCP to ports 80/443, so QUIC (UDP 443) went around the tunnel, straight into the filter, and apps like Instagram waited on it before falling back. For Cat Fox VPN profiles QUIC is now refused so apps use TCP at once, and DNS uses foreign DoH on port 443 only (DoT on 853, UDP DNS and the Iranian resolvers cannot work through a foreign web-only proxy). Other configs are unchanged.

### Tests
- `Beta219TunnelTrafficTest` (MTU per transport and for «foreign exit» configs, IPv6 only at ≥1280; tunnel-slot eviction of the idle tunnel, no permit leak; Cat Fox VPN runtime refuses QUIC before `MATCH` and uses DoH only; mixed subscriptions unchanged).

## [1.10.0-beta218] — 2026-10-29 (Panel 6.77.3)

### Fixed — app (connect froze the screen)
- **Pressing «Connect» froze the app.** The VPN service runs its startup steps on the main thread, which it shares with the screen. With the WARP → Psiphon (or WARP → Tor, or the two-hop WARP fallback) route, the Cat Warp carrier ran its blocking native preparation — endpoint scan, WARP provisioning and a «busy engine» retry that sleeps — right on that thread, so the screen stopped responding for seconds to minutes and even «Disconnect» could not be pressed. Validation and preparation (including both fallbacks) now run on a background thread; «Disconnect» works during the whole start and cancels a running preparation, and a failed preparation frees the carrier for the next try.
- **Smaller blocking steps moved off the screen's thread too:** the first load of the Cat Warp native library, writing the saved WARP key into the identity file, writing the Psiphon/Tor carrier config file, and stopping Cat DNS helper engines before a new start (a short wait per engine).

### Tests
- `Beta218ConnectFreezeTest` (no native validate/prepare left in the carrier's `start()`, preparation on IO, every carrier config write on IO, the service's native-library check and key file write on IO).

## [1.10.0-beta217] — 2026-10-29 (Panel 6.77.3)

### Fixed — app (speed)
- **Typing lagged.** Several boxes redid heavy work on every key press: the «add subscription» box decoded every pasted config to show «✅ Detected N configs», the config inspector did the same, the split-tunnel app search filtered and redrew hundreds of apps, and the scanner subnet box rebuilt its source list. They now wait until typing pauses (150–300 ms), and decoding runs off the main thread (only the newest result is shown).
- **Selecting a config / opening the connection list froze.** Every open re-read the subscription file (up to a few MB) and re-parsed its whole YAML to find UDP support; the file text and the parsed proxy blocks are now kept while the file is unchanged (any edit or refresh is picked up). A config tap no longer redraws all settings panels twice.
- **Logging no longer blocks taps.** Diagnostics lines were sanitized and written to the log file on the caller's thread under a lock the VPN threads also used (including trimming a 512 KB log); they are now written on one background thread in order, and a copied report still contains everything (the crash handler waits for the queue).
- **Animations only while visible.** The home blob, world map, traffic wave and route connector ran 60 fps loops even behind other tabs or with no traffic; they now pause when hidden (and the wave when flat).
- **Slow connect with saved fronting IPs.** With fronting/clean IPs saved, each connect first tried up to five of them (core start + up to 20 s health check each) before using the config's own address. When they all fail on a network and the original works, the app now remembers it for that network and IP list (6 h) and tries the original first next time; the IPs are still tried if the original fails, and a fronting success, a different network or a changed list forgets it.

### Added — app
- **Freeze watchdog.** While the app is in front, it notices when the screen freezes ≥0.6 s and keeps the duration plus the app methods that were running (no user data) in the diagnostics report under «UI freezes», so any remaining slow spot can be fixed exactly.

### Tests
- `Beta217PerformanceTest` (fronting memory per network/IP list, expiry and reset; subscription text reuse and refresh after a rewrite).

## [1.10.0-beta216] — 2026-10-29 (Panel 6.77.3)

### Fixed — app (Cat Warp → Psiphon)
- **«failed to start Psiphon library … invalid tunnel protocol: FRONTED-MEEK-CDN-OSSH».** The Psiphon config of the WARP → Psiphon chain listed two tunnel protocols that do not exist in the bundled psiphon-tunnel-core 2.0.42 (`FRONTED-MEEK-CDN-OSSH`, `FRONTED-MEEK-CDN-HTTP-OSSH`), so the library rejected the whole config and every country (Germany, NL, US, …) fell straight to the two-hop WARP fallback — which exits in Iran, so the connection was (correctly) refused. The list now holds only the 9 TCP protocols the library knows (checked against its `protocol.go`), and the unused `FrontedMeekCDNScanUseBuiltInSpec` key was removed.
- After such a library error the chain no longer waits another 45 s retrying «any country» (it would fail the same way); the «exits in Iran» refusal is now also explained in Persian.

### Tests
- `PsiphonCarrierConfigTest.everyTunnelProtocolIsKnownToTheBundledLibraryAndTcpOnly`.

## [1.10.0-beta215] — 2026-10-29 (Panel 6.77.3)

### Fixed — app (Cat Warp)
- **«Connection failed: engine is already running».** The Cat Warp native core runs one engine per app process and keeps its run slot until the blocking native run call has returned — `stop()` only asks it to stop. Starting the next engine straight after a stop failed: the WARP → Psiphon chain (e.g. «Germany») falling back to two-hop WARP closed one carrier and started the next at once, and a reconnect / config switch while connected or a superseded connect attempt did the same. Now every native run is tracked (`AetherEngineSlot`); before a new engine prepares, a leftover one is stopped and the app waits (up to 12 s) until its run has really returned; a prepare that still hears «already running» is retried after stopping it; and an older start that is still preparing is marked superseded so it can never go on to open a second TUN. If the old engine really does not let go, the error now says so in plain words (new fault «هستهٔ Cat Warp هنوز اتصال قبلی را می‌بست» — wait a few seconds and connect again).

### Tests
- `Beta215AetherEngineSlotTest` (waits for a slow-unwinding run, idle slot untouched, honest give-up, prepare retry only on «already running», superseded generations, fault text) and `Beta215AetherEngineWiringTest` (no untracked `NativeAetherBridge.run` left in the session or the carrier).

## [1.10.0-beta214] — 2026-10-29 (Panel 6.77.3)

### Fixed — app (Cat Warp)
- **One config for the chosen country.** Every Cat Warp build (direct connect, «🤖 اسکن و ساخت خودکار», MASQUE-in-MASQUE build, «➕ افزودن», the quick country chips DE/NL/US/FI/GB) used to be merged in front of the old lines of «⚡ Cat Warp Configs» (up to 24), so the list filled with «United States · Warp», «Germany · Warp», … and Automatic could start any of them. Builders now leave exactly **one** config — the one just built; only a link pasted from elsewhere is still added next to the others.
- **Connect really uses the config just built.** The save into the list ran in the background while connect started at once, so the previously selected list (or an old picked row) could win. Connect now starts only after the config is written and its list selected. The wizard result is now also written into the list (it was kept only in the settings), and «ذخیره و اتصال» in the Cat Warp editor now really connects (it only saved) with the edited config first.
- **Rows that only point at another app's local proxy.** A row such as «Cat · Germany · Local · SOCKS5 127.0.0.1:10819» (a socks inbound copied out of another app's JSON config) has no server; with nothing listening on that port the Cat core failed with «Local Cat core proxy did not pass health check at 127.0.0.1:2080». Such rows are now explained in plain words (new fault «این ردیف سرور ندارد»), left out of the Automatic Cat Warp decision, get «ℹ️ چرا این ردیف وصل نمی‌شود؟» in their long-press menu, and are no longer created when such a JSON is imported (real servers in the same JSON are kept).

### Added — app
- **Endpoint scan on the row.** Long-press a Cat Warp row → «🔍 اسکن اندپوینت» (opens the Cat Warp editor and starts the scan on your line) or «✏️ ویرایش این کانفیگ Cat Warp». Rows of a remote list are copied into «⚡ Cat Warp Configs» first. The Cat Warp card got a direct «🔍 اسکن اندپوینت و ویرایش کانفیگ Cat Warp» button. Route / ProxyIP switching (which rewrites a server IP:port and does nothing for Cat Warp or local rows) is no longer offered on those rows.

### Tests
- `Beta214CatWarpListTest` (one-config list, merge of pasted links, line lookup, local-row detection, listening probe, fault text) and `Beta214CatWarpWiringTest`.

## [1.10.0-beta213] — 2026-10-29 (Panel 6.77.3)

### Fixed — app
- **Cat SSTP: «Android refused to protect the SSTP socket» on every server.** A fresh Android `Socket()` has no file descriptor until an option is set, it is bound or it connects, and `VpnService.protect()` on it returns false. The SSTP dialer protected the socket before touching it; it now sets `TCP_NODELAY`/keep-alive first (and binds as a last resort) and only then protects, as the other protected sockets in the app already do. The real SSTP ping got the same fix (a failed protect is now an error instead of a test silently running through the tunnel).

### Tests
- `Beta212SstpWiringTest.dialerCreatesTheDescriptorBeforeProtecting`.

## [1.10.0-beta212] — 2026-10-29 (Panel 6.77.3)

Cat SSTP — free SSTP servers (VPN Gate, user `vpn` / password `vpn`) built into the app.

### Added — app
- **Cat SSTP engine (`SstpClient.kt`, pure JVM, no new libraries).** A complete Microsoft SSTP client: TLS → `SSTP_DUPLEX_POST` → SSTP call (Connect-Request/Ack) → PPP LCP (PFC/ACFC refused, server MRU honoured, EAP answered with a NAK for MS-CHAPv2) → login with **MS-CHAPv2** (the server's `S=` authenticator is verified), CHAP-MD5 or PAP → **Call-Connected with the crypto binding** (HLAK from the MPPE master keys, SHA-256 or SHA-1 Compound MAC over the server certificate hash) → IPCP (IP address and DNS from the server, NAK/Reject handled). Then IPv4 packets go straight between the phone's TUN and the server; SSTP echo and LCP echo keep the call alive, a silent server (70 s) or LCP Terminate ends it cleanly. MD4 and the HLAK/CMAC derivation were written after Open SSTP Client (MIT, © 2019 KOBAYASHI Ittoku), credited in the source.
- **Direct tunnel in the VPN service.** The Cat core has no SSTP outbound, so picking an `sstp://` row (or Automatic on a subscription that is all SSTP) runs the SSTP call itself: protected socket, up to **6 servers tried in turn** (the picked one first, 8 s connect + 15 s handshake each), TUN with the server-assigned IPv4 /32, DNS from IPCP (fallback 1.1.1.1 / 8.8.8.8), MTU ≤ 1400, IPv6 routed into the TUN and dropped so it cannot leak, split tunnelling respected. Disconnect, failure and service destroy close the call; picking another row while connected restarts the tunnel on that row. The home screen shows the SSTP row that is really connected.
- **Real SSTP ping.** The delay test of an SSTP row is a full handshake up to the assigned IP address, then a hang-up — no socket «ping». SSTP rows can be tested while any tunnel is up (no temporary core needed).
- **«🌏 Cat SSTP» card** in the anti-censorship tab (and in the feature finder): gets a fresh server list from `sstp.wireconf.workers.dev` (the VPN Gate site itself is filtered in Iran) — JSON with country, IP and the server's own speed, or the plain host list if JSON fails — in the order you choose (recommended / fastest / most stable / newest), saves it as the «🌏 Cat SSTP» subscription (created or updated) and connects. Each row dials the listed IP with the exact listed port and keeps the host for SNI. «✍️ لینک دستی» accepts `sstp://user:pass@host:port` or a bare VPN Gate host (`vpn123.opengw.net:1270`). A plain-language guide explains every button and says honestly that these certificates are self-signed and the servers are run by volunteers.
- `sstp://` links and bare `*.opengw.net[:port]` lines are understood everywhere a config can be pasted; rows are named «🐱 Cat · Japan · SSTP 228 Mbps · 🇯🇵».

### Tests
- `Beta212SstpTest`: MD4 (RFC 1320), MS-CHAPv2 (RFC 2759 challenge, NT-response, authenticator) and MPPE (RFC 3079 master key and start key) vectors; link round-trip; a fake SSTP server driving a full call (PFC/ACFC reject, MS-CHAPv2, Compound-MAC check, IPV6CP protocol-reject, IPCP NAK/Reject, packets both ways, echo, LCP terminate); wrong password and silent-server timeouts. `Beta212SstpListTest`: mirror JSON/TXT parsing with exact ports. `Beta212SstpWiringTest`: service/converter/UI wiring.

## [1.10.0-beta211] — 2026-10-29 (Panel 6.77.3)

Cat Fox VPN rebuilt on HTTP/2 — the way Firefox itself talks to Mozilla's proxy.

### Fixed — app
- **Cat Fox VPN «pinged but never connected».** The app opened every tunnel with a plain HTTP/1.1 `CONNECT` to Mozilla's Fastly node. Firefox and every working Firefox-VPN client use **HTTP/2 `CONNECT`** (TLS ALPN `h2`), and the edge no longer serves the old form reliably. A new built-in HTTP/2 client (`FenixHttp2.kt`, HPACK with Huffman, flow control, keep-alive PING, no new libraries) now carries every tunnel as one stream over a pooled, verified TLS connection per node; up to 100 tunnels share one connection, so pages open without a new TLS handshake per request. HTTP/1.1 stays only as a fallback when a node does not offer `h2`.
- **A dead pooled connection (network change) is replaced on the spot,** and a rejected pass (401/407/429) is refreshed or rotated to the next account once — only if the new pass is really different.
- **Node DNS that survives a poisoned resolver.** If the line's DNS fails or answers with a private/blocked address for `*.m1.fastly-masque.net`, the app asks Cloudflare/Google DNS-over-HTTPS (by IP) instead. The country ping uses the same lookup.
- **Clear errors instead of «connection error».** Mozilla's real answer is shown: pass rejected (401/407), location locked (403 → automatic fallback to «Recommended»), quota used up (429, with `Retry-After`), region unavailable (451), Mozilla server trouble (5xx). Targets on ports other than 80/443 (which Mozilla's edge refuses) say so instead of blaming the node.
- **Phone clock an hour off no longer breaks the pass.** The pass expiry is anchored to this phone's clock with the JWT's own lifetime (as Firefox does), so it is neither refreshed on every tunnel nor sent after Mozilla considers it expired. `X-Quota-Reset` is read as ISO 8601 too.
- Stopping the VPN closes the pooled HTTP/2 connections, so the next session starts clean.

### Changed — app
- **Country picker:** free (unlocked) locations first with «✅ رایگان», locked ones marked «🔒 قفل برای حساب رایگان» (they fall back to «Recommended»). «⚡ Fastest» only races free locations. The live Mozilla list's `locked` flag is kept. Wording about «35 countries» removed.
- Fox VPN status shows the transport of the last working tunnel («✅ آخرین تونل سالم: HTTP/2 · …»).

### Tests
- `Beta211FenixHttp2Test`: RFC 7541 C.4/C.6 HPACK vectors, encode round-trip (pass header never indexed), a raw-frame HTTP/2 CONNECT server driving the real session (5 echo tunnels with half-close, 407 surfaced), error/quota/reset parsing.

## [1.10.0-beta210] — 2026-10-29 (Panel 6.77.3)

WireGuard gets its WARP key by itself — nothing to press.

### Added — app
- **Automatic WARP key for every WARP WireGuard config.** When you connect (and in delay tests), every WireGuard / AmneziaWG config that points at Cloudflare WARP — built-in rows, feed configs, pasted `wireguard://` links, subscriptions — runs with this phone's own registered key: private key, IPv4/IPv6 address and reserved bytes are replaced, server/port/MTU/Amnezia noise stay. Shared feed keys are usually dead or over quota; this is why they "pinged but never connected". Block-style and one-line `- {…}` YAML items are both handled; multi-peer configs and non-WARP WireGuard servers are never touched.
- **Background key fetch.** On app start (and right after adding the free AmneziaWG rows) the app quietly gets the key if you have WARP rows and no key yet — at most once every 3 hours. On connect a failed attempt is retried after 10 minutes instead of stalling every connect / test.
- **«🔑 کلیدهای WARP ما» → «🤖 خودکار» switch** (on by default). Turn it off only for a paid WARP+ config or your own personal key; turning it off asks for confirmation.

## [1.10.0-beta209] — 2026-10-29 (Panel 6.77.3)

Cat Warp editor with «Scan for an endpoint», our WARP keys made visible, working WARP WireGuard keys, and the Psiphon chain fixed.

### Fixed — app
- **Warp → Psiphon never started on a fresh install** («failed to create datastore directory … mkdir: no such file or directory»). psiphon-tunnel-core creates its folders with a plain `mkdir`; the app now creates the whole data tree first.
- **Cat Warp configs built in the app used a filtered SNI.** The editor pre-filled `consumer-masque.cloudflareclient.com` (the official WARP SNI, filtered by Iranian DPI). It now leaves the field empty, so the core's default `www.cloudflare.com` is used — the same as other Warp apps. Saved configs carrying the old pre-fill are treated as «not set».
- **Built-in WARP / AmneziaWG rows («Cloudflare edge · WireGuard») always failed.** Their key came only from one plain request to the WARP API, which is usually blocked, so the placeholder key stayed. Now the key is taken from: the key already saved → the Cat Warp core's WireGuard key (only while Cloudflare still holds it as a WireGuard key) → the WARP API → a registration through the Cat Warp core (fragmented, fingerprinted TLS).
- **A failed endpoint scan no longer fills in a made-up IP and says «ready to save».** It says nothing answered, offers an endpoint that worked on the same line before, or leaves the field empty so the core scans on connect. The two-hop scan also reports when nothing was found instead of stopping at 60 %.

### Added — app
- **Cat Warp editor per config.** «ویرایش» on a subscription that holds `aether://` links asks which config to edit and opens a simple editor: name, protocol, transport, IP version, Psiphon + country, Outer/Inner endpoint, **«🔍 اسکن اندپوینت»** on the current line, the equivalent `aether …` command, and a log box with Copy. Save, or Save & connect. The full-text editor is still there as the last option.
- **«🔑 کلیدهای WARP ما».** Shows every WARP key the app holds the way other Warp apps do («Outer hop key: device 64c41a30…, IPv4 …, IPv6 …»), says in plain words that the app creates it for free, and has a «create / fresh key» button. Reachable from the editor, the Amnezia section and the help below.
- **«چرا WireGuard وصل نشد؟»** When every WireGuard / AmneziaWG row fails on the test page, a short plain-language explanation opens once: key status, carrier blocking, what usually works (Cat Warp MASQUE over HTTP/2), and where a personal Amnezia config really comes from.

## [1.10.0-beta208] — 2026-10-28 (Panel 6.77.3)

Cat Warp «MIM-H2» profiles now really run over HTTP/2.

### Fixed — app
- **Cat Warp MASQUE-in-MASQUE over HTTP/2 (e.g. «…MIM-H2-DE» links) pinged but never connected.** The upstream Android bridge sets `AETHER_MASQUE_HTTP2=1` only for the `h2`/`wom` transports and *removes* it for `mim`, so these profiles silently went out as MIM over HTTP/3 (QUIC/UDP) — which Iranian networks block. The previous workaround re-set the variable from a helper thread a few milliseconds later, which loses the race when the core reads it first. The core build (`scripts/build-aether-core.sh`) now patches the bridge with an opt-in `masqueHttp2` field (same effect as `aether --protocol mim --h2`), and the app sends `masqueHttp2: true` for MIM over HTTP/2. This covers connect, the Psiphon/Tor carrier, endpoint scans and the real delay test. The patch is idempotent and stops the build if the upstream code moved.

## [1.10.0-beta207] — 2026-10-28 (Panel 6.77.3)

Only Cat's own names in configs and on screen.

### Changed — app
- **Config rows** always read «🐱 Cat · Country · Type · …». In-app engine rows (port 1819 / 10829 / 10809) no longer show the imported remark (e.g. a PattNG name) or «Socks5 · 1819», but «🐱 Cat · Germany · Warp MIM-H2 · 🇩🇪», «🐱 Cat · Germany · Fox VPN · 🇩🇪».
- **Engines and tools renamed:** Aether → **Cat Warp**, Firefox VPN / FENIX → **Cat Fox VPN**, WhiteDNS / SlipNet tools → **Cat DNS**, PattNG guide → **Cat guide**, MLM FLUX / Scout / Pool → **Cat FLUX / Scout / Pool**, community feeds → **🐱 Cat Feed · …**. Every «like MLM VPN», «MLM v1.2.x», MahsaNG, foxyvpn, Oblivion and DefyxVPN mention was removed.
- **Subscriptions saved by older builds** («⚡ Aether / PattNG Configs», «🦊 Firefox VPN (DE)», «⚡ MLM FLUX (V4)» …) show the new names automatically.
- A unit test fails the build if one of those names comes back in app code.
- Still named, because you need them by name: the Firefox **account** you sign in with, apps you import into or must install (v2rayNG, Hiddify, Streisand, Shadowrocket, V2Box, CoreForge, Orbot), link formats (VLESS, WireGuard, Amnezia, `slipnet://`, dnstt …), networks/services (Cloudflare, Vercel, WARP, Psiphon, Tor) and the optional third-party panel catalogue. License credits stay in source comments (GPL/AGPL require them).

### Changed — panel 6.77.3
- DNS-lab config remarks are `Cat-DNS-…` (were `WhiteDNS-…` / `SlipNet-…`); the Aether tab is «🧬 Cat Warp»; the added feeds are «🐱 Cat Feed · Serverless / Free»; the scanner text no longer mentions other panels.

## [1.10.0-beta206] — 2026-10-28 (Panel 6.77.2)

Aether (PattNG links) and Firefox VPN profiles that "pinged but never connected".

### Fixed — Aether / PattNG
- **Aether core updated to 2.4.0** (WhiteAestherMobile `2409297`): new WARP registration hosts and edge addresses, 297 gateways, BoringSSL 5.3, working MASQUE SNI.
- **TLS fingerprint now matches a real browser.** Cat sent its own ClientHello (key shares for every group, wrong group order) that a firewall could tell apart from Chrome. The Chrome / Chrome-120 / Firefox / semi-python / Go presets now carry the same browser-captured values PattNG uses; a blank fingerprint means Chrome everywhere.
- **PattNG links are dialled exactly as written.** An `aether://` link is now stored byte-for-byte (it used to be re-exported in Cat's format), and a link without `fragment=1` no longer turns TLS fragmentation on. ⚠️ Subscriptions imported before this build keep the old re-exported links: refresh (or remove and re-add) the subscription once.
- **Values Aether 2.4 rejects are filtered** (an IP or URL as SNI / API host, fragment sizes or delays out of range) instead of failing the whole connection.
- **Psiphon / Tor chains** now use the profile's own fingerprint, fragment and SNI on the WARP leg.
- **Amnezia configs:** «Syntax error in regexp pattern near index 52» (unescaped brace rejected by Android's regex engine) is fixed.

### Fixed — Firefox VPN (FENIX) and other in-app engines
- **Connected but no traffic:** while Cat is connected, the app's own DNS lookups get mihomo's fake 198.18.x.x answers; the Firefox VPN and paqet bridges then dialled that fake address outside the tunnel. They now resolve on the real network and never use a fake-ip answer.
- **Clear message without a Firefox account:** connecting a Firefox VPN profile with no signed-in account now says to sign in under «MLM VPN → Firefox VPN» instead of a bare connection error.

### Changed — connection test
- **Aether rows are tested with a real tunnel handshake** through the Aether core (the profile's mode, transport, fingerprint, fragment). The old test timed a bare TCP connect, or just *sending* one UDP packet (always ≈1 ms), so dead profiles looked healthy.
- **Firefox VPN rows are tested with a real request** through the local bridge and Mozilla's proxy; without a signed-in account they show as failed.
- **DNS-tunnel fallback ping** over UDP now waits for a real DNS answer.
- **Row names:** in-app engine rows show their own name and engine («PattNG-MIM-H2-DE», «Germany · Aether», «🦊 Firefox VPN (DE)») instead of «Cloudflare edge · Socks5 · 1819».

## [1.10.0-beta205] — 2026-10-28 (Panel 6.77.2)

Second audit pass over app + panel. Panel: every JSON API was fuzzed with malformed bodies (now part of `sub-audit.test.mjs`) and the whole panel UI was clicked through (≈420 buttons/tabs/selects, Cloudflare / Vercel / Node host, fa + en) with zero JS errors.

### Fixed — panel 6.77.2
- **«Countries» save could crash the panel** (`500 panel_crash`) when the request body was a bare JSON string; any non-object JSON body is now treated as empty on every API.

### Fixed — app
- **Crash in the scanner's «use this IP»** once five fronting IPs were already saved (the 5-address limit threw). Several other «apply IP» buttons silently dropped the new IP in the same situation. New IPs now go first and the oldest fall off; invalid entries are skipped.
- **«Inject scanned IPs into my configs»:**
  - a scanned plain port (80, 8080, …) is no longer glued onto a TLS config, nor a TLS port onto a plain config — those pairs were dead on arrival;
  - an endpoint without a port keeps the config's own port instead of a guessed 443;
  - rows whose TLS check FAILED are no longer used as a fallback;
  - without a real config of yours it no longer invents one with a placeholder UUID — it tells you to add your config / panel first (Trojan templates stay Trojan; ws links use ALPN http/1.1).
- **No more placeholder configs:** the ProxyIP row «⚙️ config» and the iPhone hub (VLESS / deep links / WireGuard / .mobileconfig) now ask for your own panel instead of handing out links with a dummy UUID / host.
- **Domain-fronting «apply clean IP»** used an untested fallback IP; now only the IP whose :443 really answered is applied (IPv6 bracketed).
- **More tests ran through the VPN instead of your line:** ISP protocol matrix, open-proxy scanner, Cloudflare zero-byte / MASQUE diagnosis, WhiteDNS smart-scanner probes, the Vercel edge scanner and the unpoisoned-DNS resolver are now protected like the other scanners.
- **Socket leaks:** SNI scanner, spoof probes, Firefox VPN probe, GitHub-over-SNI fetch and node-host checks left the socket open when the target was down (hundreds of descriptors in a long scan).
- **Local SNI-spoof proxy, HTTP-CONNECT path:** like the direct and SOCKS paths, it now splits only a complete first TLS record.

## [1.10.0-beta204] — 2026-10-28 (Panel 6.77.1)

Full audit of spoof, panel, subscriptions, Vercel, IP import, IP / SNI / ProxyIP / SOCKS5 scanners and the HTTP ping. New test `scripts/panels/sub-audit.test.mjs` renders every output (VLESS/Trojan lines, /u/ user subs, /64, Clash, sing-box, Xray JSON) for Cloudflare **and** Vercel panels across mixed settings (pinned `IP:port`, IPv6, `ip#CC`, hostnames, plain ports, ProxyIPs with their own ports, SOCKS5, per-user firewall profile + IPs) × 23 link variants (`?survive ?proto ?port ?addr ?sni ?ech ?fam ?rotate ?limit ?strict ?health ?type ?nofm ?fw=…`) and checks ~165 000 properties of the result.

### Fixed — panel 6.77.1
- **TLS configs on port 80.** Ports were stored as strings, so `PLAIN_PORTS.includes(port)` was always false: one scan-pinned `ip:80` (or any plain pinned port) opened an extra *TLS* wave on that plain port for **every** address — dead configs like `104.16.1.1:80 security=tls`. Ports are numbers again; a pinned `IP:port` still appears only on its own verified port.
- **sing-box refused the whole file.** `server_port` was a string (`"443"`), a `null` rule landed in `route.rules` when «block QUIC» was off, and the 🎯 ProxyIP / 🧦 relay / 🧬 SNI twins had the same tag for VLESS and Trojan (sing-box: duplicate tag; mihomo: duplicate proxy name). All three fixed; twins are now named «… · VL» / «… · TR».
- **Settings page drew every port button twice** (number vs string comparison) — fixed by the same change.
- **Xray JSON:** IPv6 addresses (e.g. the MCI IPv6 firewall profile) were written with brackets inside `address`; now bare, port always a number.

### Fixed — app
- **Scanner, SNI scanner, SOCKS5 / HTTP proxy finder, ProxyIP health and ping/jitter tested through the running VPN.** Their sockets were not protected (and `protect()` on a fresh socket silently failed because it has no descriptor yet), so with the tunnel on, results showed the VPN exit's view, not your network's. All probe sockets are now protected first.
- **Local SNI-spoof proxy:** the splitters re-cut the whole first read; a ClientHello that arrived in two reads (big post-quantum key share) or together with the next record was re-wrapped with a wrong length → handshake failure. The proxy now reads exactly one complete record before splitting and passes anything after it through raw.
- **HTTP ping on Home** no longer falls back to a direct (non-tunnel) request when the app itself is outside the VPN — that showed a healthy number for a dead config.
- **«Make panel main SNI»** now also switches the SNI pool rotation off, so every TLS config carries the SNI you just verified instead of rotating untested names.
- Firefox VPN delay test no longer crashes on an empty country list.

## [1.10.0-beta203] — 2026-10-28 (Panel 6.77.0)

### Added — panel 6.77.0
- **⏱️ Automatic IP rotation every N minutes — OFF by default, switched on only by a tick.** Settings → connection: tick «Automatic IP rotation every few minutes», pick 5–1440 minutes, press Save. The page says in plain words that the box must be ticked to turn it on. While ticked, every sub refresh inside the same N-minute window gets the same arrangement and the next window brings another one (own IP list and defaults are reshuffled inside their blocks, so your own IPs stay ahead of the defaults); scan-pinned `IP:port` entries keep exactly their tested port. The sub also sends `profile-update-interval` = ⌈N/60⌉ hours so clients that honour it refresh often enough; the hint reminds users to switch on auto-update in v2rayNG / Hiddify. Unticked, nothing changes (stable / every refresh / daily as before).
- **🛡️ DNS filter (block ads / adult content) — panel-wide default + per user.** Off · ads & trackers (AdGuard DNS) · adult + malware (Cloudflare Family) · family = ads + adult + safe search (AdGuard Family). Per user (Users → edit → Connection): panel default / off for this user / one of the filters. It filters DNS that the client sends through the tunnel (UDP 53 — the default in v2rayNG, Hiddify, Streisand); the UI says that an app with its own DoH bypasses it. A filtering resolver that is down falls back to the normal resolver, so the user’s internet keeps working. New test `scripts/panels/rotation-dnsfilter.test.mjs`.

### Added — app
- **Delta-Kronecker hub: «Proton WireGuard» feed** (public shared `wireguard://` configs, added as a subscription). The description warns that MCI / Irancell block plain WireGuard on most networks, so these are mainly for other ISPs / Wi-Fi.
- **Local SNI-spoof proxy: two new byte-safe methods (DeltaSpoof-style, own code).** «6) many tiny TLS records» re-frames the ClientHello into random 16–48-byte TLS records; «7) cut on the SNI, 2 bytes per TCP packet» sends the hostname in 2-byte TCP segments with a small pause. Both keep the handshake bytes identical (tested: reassembly == original). DeltaSpoof’s `mixed_case_sni`, `tls_padding` and `ccs_prefix` were **deliberately not added** to the in-path proxy: rewriting ClientHello bytes in the middle breaks the TLS transcript (the Finished check fails) and a CCS before ClientHello makes servers abort; random-case SNI already exists at config level in the panel builder.

## [1.10.0-beta202] — 2026-10-28 (Panel 6.76.0)

### Added — panel 6.76.0 «🔗 link panels» (Cloudflare ↔ Vercel ↔ Railway / Node)
- **New page «🔗 Link panels».** Press «🎟️ make a link code» on one panel, paste the code on the other panel, press «🔗 link» — done. The code is single-use, valid 30 minutes, carries only the panel address + a random secret; a panel cannot link to itself; at most 8 links. Both sides store one shared secret and a **separate link UUID** each, so either side can revoke («🗑️ unlink» removes the link on both panels).
- **Exit through the linked panel (real VLESS-WS chain).** Per link: *Off* / *Cloudflare sites only* / *All traffic*. «Cloudflare sites only» on a Cloudflare panel linked to Vercel/Railway opens Cloudflare-hosted sites through the other panel instead of a ProxyIP; «All traffic» gives every site the other panel’s IP (Vercel US / Railway fixed IP — e.g. for Gemini). A failed hop falls back to the normal route. Traffic that arrived over a link never leaves over a link again (no A→B→A loop). Cloudflare → Cloudflare exit is refused with an explanation (Workers cannot open sockets to Cloudflare addresses).
- **«🩺 Real check»**: the peer API answers with the shared secret (ms shown) **and** a tunnel through the peer reaches ip-api.com and reports the real exit IP + country. Nothing is assumed.
- **Combined subscription.** «➕ add this panel’s configs to my users’ subs»: every user’s sub link also carries the other panel’s configs (tagged 🔗, built by the other panel for its own host/ports, same user UUID). Users are mirrored there with only id + enabled + expiry (pushed on toggle, on «🔄 sync users», after every user change, and leased on each sub fetch for 45 days); a disabled or expired user stops working there too. Pinned/limited links (`?limit`, `?addr`) and Clash/sing-box/Xray-JSON outputs stay as they were.
- **Import from the linked panel**: «📥 ProxyIPs» / «📥 clean IPs» copy the other panel’s tested entries with **exactly** their ports (e.g. `103.237.102.191:11111`); SOCKS relays and credentials are never shared. Clean IPs move only between two Cloudflare-fronted panels.
- Peer endpoints (`/api/link/*`) need the shared secret (401 otherwise); owner endpoints (`/api/links*`) need the panel session. New test `scripts/panels/mesh.test.mjs` pairs a real Cloudflare and a real Vercel panel instance end-to-end.

## [1.10.0-beta201] — 2026-10-28 (Panel 6.75.0)

### Added — panel 6.75.0 «useful inbounds, tidy pages, Vercel self-update»
- **Inbounds page is now useful.** One card per protocol × port (VLESS/Trojan × every enabled TLS / plain port) with its config count, entry addresses and exits. «🔍 What’s inside» opens a detail dialog with the real connection settings (protocol, port, TLS, WebSocket path, SNI, Host, fingerprint, ALPN, ECH), the entry addresses grouped by kind (own clean IPs, default IPs, free feeds, panel domain), the exits (ProxyIP with its own port, SOCKS relays, extra SNI), a sub link for that single inbound in 5 formats + QR, and every config with copy / QR. Protocols and ports are switched on/off and saved right there. New owner-only `GET /api/inbounds` builds this from the same code the subscription uses.
- **Vercel panels update themselves** — «⚡ direct update» no longer asks for a Cloudflare token there. The panel makes a fresh production deployment of its own project (same layout the app deploys: adapter + patched panel + `vercel.json` + `package.json`); project env (UUID, TROJAN_PASS, Blob storage) is untouched, so users and settings survive. The token comes from `CAT_VERCEL_TOKEN`, which the app now stores (encrypted env, with `CAT_VERCEL_PROJECT` / `CAT_VERCEL_TEAM`) when it builds or updates a panel; older panels ask once for a **Vercel** token and keep it. The page waits for `/api/version` to report the new version, then reloads. Node-host panels point to the app's update instead of asking for any token.
- **Tidy pages (DevCop-style, own code).** Busy pages are split into tabs instead of one endless scroll: *Clean IP* (scanner · panel IPs · pools · auto sources · app scan & country), *Locations & exits* (countries · ProxyIP & SNI · SOCKS & VIP · exit tests · advanced), *Config builder* (custom sub · single config · Aether · client fragment), *Tools* (tests · survival pack · DNS/WhiteDNS). The separate «Nodes» and «ProxyIP & SNI» pages became tabs of Clean IP / Locations (old links and buttons still land on the right tab); the sidebar is shorter. The config builder is three numbered steps (your operator → what goes into the sub → build & copy) with firewall/ECH options folded into an optional section.

### Fixed
- An `ip#CC` / `ip:port#CC` that reached the settings directly (API, bot, old backup) stayed inside the address and produced a broken link (`@1.2.3.4#DE:443`); the tag now goes to the country map and the link is clean.
- A `?port=` subscription could still carry a scan-pinned address from another port; it now holds only the asked port (the pinned address stays on its own verified port, never moved).
- The single-config card and the country-filter card shared i18n keys, so one showed the other's title.
- Dead duplicate branch in the page switcher (Locations data now loads with the page).

## [1.10.0-beta200] — 2026-10-28 (Panel 6.74.0)

### Added — panel 6.74.0 «🌍 exit locations» (DevCop-style, own code)
- **The panel finds ProxyIP / SOCKS exits per country by itself.** «Location & exit» page → «🌍 exit-location library»: pick a country (25 choices with flag + Persian name), ProxyIP / SOCKS / both, «🔎 find». Candidates come from the country-tagged ProxyIP feed and the public SOCKS lists and are **really tested from the Worker**: a ProxyIP is kept only when Cloudflare's `/cdn-cgi/trace` fetched *through it* says `loc=<that country>` (exit IP, Cloudflare colo and ms are recorded); a SOCKS exit only when the ip-api echo through it is in that country. A working exit that turns out to be in another country is stored under its **real** country; dead ones are never stored. Every exit keeps exactly the port from its source (no 443 / 1080 guess). At most ~14 socket tests per tap.
- **Ping all / per-country ping / remove one / «🧹 remove dead»** — re-tests are real; failures are counted and marked ✗.
- **Per-user exit location**: new «📍 user exit location» box in the user modal → «IPs & location» tab. Chips for every country in the library (healthy count + best ms) plus «🌐 panel default»; choosing a country gives the user the best 4 ProxyIP + 2 SOCKS of that country (sorted by measured ms), «📶 ping all» refreshes them, and a missing country can be found right there. That user's subscription then uses **only** those exits (🎯 / 🧦 configs labelled with the flag and country); every other user keeps the panel default. SOCKS credentials stay on the server (`relay:<id>` reference). The users table shows the flag next to the name.
- **Quick user**: when there is no clean IP the «IPs & location» tab now shows a red notice with a **«📡 Go to Clean IP»** button that closes the modal and opens the scanner.

### Changed
- **Less clutter**: the location, SNI/ProxyIP and nodes pages use the same collapsible sections as Settings (first one open, state remembered, a section opens itself when something inside it gets focus or fails validation). The location library stays open.

### API (owner only)
- `GET /api/locations`, `POST /api/locations/fetch {cc,want,kind}`, `POST /api/locations/ping {cc?}`, `POST /api/locations/remove {addrs[]|cc|dead}`; users accept `exits[]` (≤6, exact ports) and `exitCc`.

### Tests
- `locations.test.mjs`: owner-only, proven-country filter (trace `loc=` / ip-api), real-country re-filing, exact ports, ping + remove dead, a pinned user's subscription carries only that country's exits while others keep the default, relay reference never leaks the SOCKS address, page controls.

## [1.10.0-beta199] — 2026-10-28 (Panel 6.73.0)

### Changed — panel 6.73.0 «Cat Clean» (DevCop-level look, own code, Cat branding)
- **New light default skin** with a right sidebar (logo, version, line icons, active pill; logout / skin / dark at the bottom), a page header with the gradient «+ new user», refresh and ⌘ command palette, white 16px cards, gradient primary and grey pill buttons. Existing panels move to it once; every dark skin is still one tap away. Mobile keeps the bottom dock.
- **Dashboard** tiles (users, traffic, online devices, expired, clean IPs, configs per sub), quick actions, service status and a top-users table. **Tools page** (ping, route, CF port test, DC tracker, domain check) with a «📖 how-to» on each.
- **User form = centered tabbed modal**: Basic · Quota (days, first-use start, volume, device cap) · Connection/anti-DPI (carrier profile + live summary of what the user’s configs will use) · IPs & location (own clean IPs with the exact port, «5 fastest from my last test», **fill from a pool**) · Links. A required field on a hidden tab switches to that tab instead of silently blocking save.
- **Links tab / 🔗 per-user button**: Base64, sing-box, Xray JSON and Clash Meta cards (copy · QR · open), the status page, Cat Client / v2rayNG / Hiddify buttons, and the **list of every config in that subscription with «copy all»**.
- **Users table**: checkboxes + **bulk bar** (enable, disable, +30 days, copy links, delete with confirmation). Quick user shows a red «add clean IPs» notice when neither the user nor the panel has one.
- **IP scanner**: new **range scanner from your own line** — Cloudflare range preset or your own CIDRs/IPs, port, count, random picks, parallelism, start/stop, «N tested · M healthy», select the best 5/10/100, then send them to the panel, one user or a **named pool**. Every IP is saved with exactly the port it was tested on. **IP pools card** (create from addresses, copy, delete); pools are stored in settings (`ipPools`, ≤20 × 100, cleaned server-side).
- **Settings**: collapsible sections (remembered), expand/collapse all, and a **sticky save / discard-changes bar** that lights up on unsaved edits; anything another page scrolls to opens its section.
- **`/status/<id>` page redesigned**: avatar, name, active/blocked pill, dark toggle; usage / validity / devices / protocols stats; the 4 subscription formats with copy + QR; carrier-specific links; app buttons; every single config with copy, QR and «copy all» (loaded by a relative path, so it works on any domain).

### Tests
- `clean-shell.test.mjs`: pool normalization (caps, junk, exact ports, persistence), every new control on the page, the `/status` page content, blocked user, 404.

## [1.10.0-beta198] — 2026-10-28 (Panel 6.72.0)

### Added — app
- **🤖 Bot-Hosting.net: fully automatic free panel.** Paste one API key (`bhk_…`, from bot-hosting.net → Developer); the app creates the deployment (Node 22), writes the launcher files, sets the start command, attaches the free `*.apps.bot-hosting.cloud` domain, starts it, reads the logs and verifies the panel answers — after one confirmation, with every step shown live. The free plan must be renewed by hand every 4 days in their dashboard; the app reminds you (3-day countdown) and opens the right page.
- **🚂 Railway** in the cloud tab: account token → project + service (`node:22-alpine`, launcher of this exact release tag) + start command + deploy + domain, with update = redeploy. Railway's acceptable-use policy forbids proxies, so a clear confirmation is mandatory before anything is created.
- **🔺 Delta-Kronecker sources** (free-configs card + finder): one tap adds a tested subscription (all / VLESS / Trojan / SS / VMess / Patterniha build / WARP), WARP for Aether (`aether://`), DNS tunnels (SlipNet `slipnet-enc://`, WhiteDNS `stormdns://`), hourly-tested Tor obfs4 / WebTunnel bridges that go straight into Aether → Tor «own bridges» (or copy for Orbot / Tor Browser), and the GitHub Downloader issue form for the national internet. Only links are used — nothing from those repositories is copied.
- The Moat bridge dialog can now put the bridges into Aether directly and falls back to the Delta-Kronecker hourly list.

### Added — panel 6.72.0
- **📍 Exit in a chosen country** (SOCKS5 card): the worker reads that country's public SOCKS5 list (proxifly, by URL), opens a real connection through each candidate and asks ip-api which IP/country the internet sees; only proxies whose REAL exit is in that country are added, on their own listed port, tagged with the country. Owner click only, nothing in the background.
- **🚪 Port test on my line** (scanner card): each Cloudflare TLS port (443, 8443, 2053, 2083, 2087, 2096) is tried 3× from your browser against the panel itself; ✅ + best ms means configs on that port work on your internet.
- `/status/<id>` = the user page (same as `/info/<id>`).

## [1.10.0-beta197] — 2026-10-28 (Panel 6.71.0)

### Added — app
- **⏱ Real ping AND jitter, two ways, per exact `IP:port`** (new engine `PingJitterMeter`):
  - **🏠 My line**: bare TCP round trips from the phone (a phone cannot send ICMP without root; one TCP handshake is exactly one round trip).
  - **☁️ Through the worker**: ONE TLS connection with the worker's SNI, then keep-alive requests to `/robots.txt`, each timed from the request to the first response byte — the TLS handshake is left out, so what remains is your line + Cloudflare running your worker. The Cloudflare colo is read from `cf-ray`. Without a known worker it measures Cloudflare's own edge (`/cdn-cgi/trace`) and says «edge», never «worker». A Vercel panel is reported as «cannot ride a Cloudflare IP» instead of failing.
  - Median, min, p90, loss, and jitter = mean difference between **consecutive** samples (speed-test / RFC 3550 style). The old scanner jitter was «max − min of 3 handshakes» and the sample jitter was «distance from the average», which hid a path that flips on every packet.
  - Plain-words verdict (excellent → games/video calls … poor → messengers only), and the worker overhead (+ms) per IP.
- **IP scanner**: after a scan the 12 best verified rows are measured both ways (4 at a time) and every row shows «🏠 line 38ms ±4 · ☁️ worker 61ms ±9 FRA (+23)». Columns: line / worker / jitter / speed are sortable (worker sorts measured rows first). The scanner's own TCP samples are now spaced 25 ms apart and use the same consecutive-jitter rule.
- **⏱ Precise ping & jitter page** (scanner tools button + the finder): one `IP:port` (prefilled with the ticked or best scanner row, exact port kept; no made-up values), worker domain (prefilled with your panel), 10/20/40 samples, side-by-side cards, verdict, copy; warns when the VPN is on.

### Added — panel 6.71.0 (ideas from BPB and Zeus, implemented independently)
- **🚀 Best Ping** Xray config: appended last to the Xray subscription when there are ≥2 different exits; every exit as `bp-N` behind a `leastPing` balancer with an observatory probing `generate_204` through the tunnel (interval setting, 10–600 s, default 30). Switch in settings; `?bp=0/1` per link. Exact ports are kept inside it.
- **sing-box early data**: ws transports carry `max_early_data` (from the path's `ed=`) + `Sec-WebSocket-Protocol`.
- **🧪 Custom single config** card + `POST /api/custom-config` (owner only): VLESS/Trojan, exact address (`IP:port` port wins, IPv6 bracketed), TLS auto by Cloudflare port family, Host/SNI, random-case SNI, panel or random `/vl/…` path or own path (validated against the data plane), early data, fingerprint, ALPN, fragment, ECH; for the owner or any user; outputs share link + Clash + sing-box + full Xray JSON, with plain warnings (SNI≠Host, TLS on a plain port, ECH vs fragment, Vercel 443…).

### Notes
- New tests: `scripts/panels/bestping-custom.test.mjs` (47 checks incl. the real UI in jsdom; source + artifacts), `PingJitterMeterTest` (12 JVM tests incl. keep-alive parsing and a real local listener). Paste budgets raised to 680 000 B raw / 202 000 B gzip (measured 666 362 / 199 166).

## [1.10.0-beta196] — 2026-10-28 (Panel 6.70.0)

### Added — panel features from the DevCop tutorial (independent implementation; DevCop's code is not public)
- **⏳ Validity from the first connection.** New user switch «start the clock at the first connection»: the user's N days only start when it really connects for the first time (one KV write, once); until then the list shows «⏳ N days — from first connection» and the subscription carries no `expire=`.
- **⚡ Quick user** (button next to ＋): one tap makes a user with 30 days from the first connection, unlimited data, VLESS + Trojan and — if a test was run — the 5 fastest clean IPs, then opens its links/QR.
- **Clean IPs per user.** A user can have its own list (max 20, one per line). Entries are kept exactly as tested — `IP:port` keeps its port (e.g. `103.237.102.191:11111`, `184.75.221.82:3118`), nothing is re-ported to 443/80; empty = the panel's IPs. «⚡ 5 fastest from the last test» fills it, and after «Test from browser» a «➕ N fastest for this user» row saves them to any user.
- **Operator profile per user** (MCI ECH / IPv6 / IPv6+F&F, Irancell F&F / F&F 188.114.98.0): that user's VLESS/Trojan/Xray links get the profile automatically; Clash / sing-box links of the same user stay unchanged (the profile needs Xray), unknown ids fall back to automatic.
- **📲 Install the panel as an app** (web-app manifest + icon; the button appears when the browser offers installation).

### Notes
- Default `admin/admin` login and `OPEN_SUB=false` are unchanged; no first-run password screen was added.
- A random Cloudflare-range scan from the browser was not copied: a browser cannot tell a blocked IP from a live one, so it would be a cosmetic ping. The real per-network test stays the app scanner (VPN off), whose exact `IP:port` results the panel and the per-user lists keep.
- New test `scripts/panels/devcop-parity.test.mjs` (32 checks, also driven through the real UI in jsdom) runs in CI on the source and on the shipped artifact. Paste budgets raised to 660 000 B raw / 196 000 B gzip (measured 642 301 / 192 100).

## [1.10.0-beta195] — 2026-10-28 (Panel 6.69.45)

### Added
- **🔐 Amnezia section** (Add menu → «🔐 Amnezia key», the anti-censorship tab, and the finder).
  - Reads AmneziaVPN `vpn://` keys directly (the Amnezia app is not needed): AmneziaWG / AWG 1.5 / WireGuard, and Xray VLESS-Reality / VMess / Trojan / Shadowsocks inside the key; also old field-only keys and IPv6 endpoints. The key MTU is kept.
  - Shows what is inside before saving (server, what runs here, what cannot run — OpenVPN, Cloak, IKEv2 — and why, e.g. Premium/Free subscription keys or admin keys), then «Add & connect» / «Add only».
  - «My Amnezia configs» (connect / delete); a plain help page (where keys come from, what works); copying a `vpn://` key and tapping «Add from clipboard» now goes straight to this preview; `vpn://` links open the app.
- **🧭 «What are you looking for?» finder** at the top of the Servers, Settings, Cloud, Scanner and anti-censorship tabs (not on Home): ~37 tools, each with one plain sentence («tap this → this happens»), Persian/English search that tolerates ی/ي, ک/ك and half-spaces, and one tap opens the tool.

### Changed
- The «Add» menu is shorter and in plain words: clipboard, type/paste a link, QR, from a file, Amnezia key; the two expert entries are labelled «⚙️ Advanced».
- Psiphon tunnel-core **2.0.41 → 2.0.42** (fixes hung in-proxy session waiters and missing-lock race conditions; API-compatible).
- Native core Go toolchain **1.26.8 → 1.26.10** (crypto/tls ECH validation, bundled HTTP/2 vulnerability fixes, `net/http` CONNECT pool fixes, x509 intermediate distrust). Mihomo stays on v1.19.30: v1.19.33 is out, but our WireGuard/AmneziaWG patch conflicts with its new lazy-init WireGuard code and needs a careful port, not a blind bump.

### Fixed
- **Freezes when opening some sections / switching tabs.** Subscription snapshots, the user-subscription list, catalogs and the ping cache were re-read and re-parsed from disk on the main thread on every render; they are now parsed once per file version (in-memory, invalidated on write) and pre-warmed in the background on resume. Clipboard checks, «config fusion», the dead-config cleaner and the Vercel panel-version read moved off the main thread.
- **AmneziaWG `.conf` files with I1–I5 / J1–J3 values were corrupted on import:** the spaces inside `<r 2><b 0x…>` were dropped, so the handshake signature was wrong and the server never answered. Spaces are now kept; J1–J3 and `itime` (AWG 1.5) are passed to the core.

## [1.10.0-beta194] — 2026-10-28 (Panel 6.69.45)

### Fixed
- **Aether gave an Iranian IP although a foreign country (e.g. Germany) was chosen.**
  - Psiphon only had 18–22 s (+12 s retry) to reach a server; when it was late the traffic silently fell back to single-hop WARP, whose exit from Iran is geolocated in Iran. Psiphon now gets 75 s for the chosen country, then 45 s on Auto, then two-hop WARP (exit outside Iran); if the exit is still Iranian the connection is stopped instead of pretending.
  - The country picked in the UI now wins over the country written inside an older `aether://` list link, and the Psiphon carrier really receives the exit country.
  - After connecting, the real exit (IP + country) is measured through the tunnel and shown as «Last exit»; ⚠️ is shown if it is Iran. The connect steps are shown live in Persian.
  - Tor path: uses Orbot when it is running, otherwise two-hop WARP instead of single-hop WARP.
- **Firefox VPN (FENIX) configs did not work at all.**
  - The built-in server list had invented `proxy-xx.fpn.mozilla.net:443` hosts that do not exist. It now has the 34 real Mozilla nodes (`<node>.m1.fastly-masque.net:2499`, from Mozilla's public `vpn-serverlist`), with «Recommended» first; old cached lists are cleaned automatically and the remote sync no longer re-adds fake entries.
  - Local bridge deadlock: the worker pool had 4 threads and a queue, while every tunnel needs 2 threads, so from the 3rd parallel connection pages hung forever. Now each tunnel gets its threads immediately (up to 64 tunnels).
  - Idle tunnels were cut after 20 s; SOCKS requests were read byte-by-byte without error replies and UDP was announced although only TCP works. Fixed (exact reads, proper SOCKS/HTTP error codes, `udp: false`).
  - The `country=` of the config is now used (fallback: Recommended, then Germany); the node certificate is verified before the account pass is sent; the CONNECT reply is parsed strictly.
  - Country ping now measures the real node of each country (it used generic Fastly IPs plus a made-up per-country delay). «Clean IP» scan now requires a verified TLS handshake with the Mozilla node on port 2499 and never saves a guessed IP (an old saved IP that fails is skipped automatically). The last tunnel error is shown on the FENIX screen; FENIX is only suggested when a Firefox account is signed in.

## [1.10.0-beta193] — 2026-10-27 (Panel 6.69.45)

### Added
- **«🔐 Logins and links» for every Node-host panel** (on the ✅ result screen and under «📋 My panels» → a panel): every value with 📋 copy, secrets hidden until 👁 show.
  - 🐱 Cat panel: address `/panel`, username `admin`, the password (default `admin` with a «change it in Settings» warning; «✏️ Save the new panel password» remembers the changed one on this phone — the panel itself and `OPEN_SUB=false` are untouched).
  - 🔗 Subscription link (for v2rayNG / Hiddify / Streisand), UUID and Trojan password.
  - 🟩 KataBump: explains the two separate logins (dashboard = the sign-up e-mail/password, renewal there; control panel = files/Console, its password from dashboard → See more → Access server); the account e-mail and control-panel username are read with the user's key (`/api/client/account`), the server ID, SFTP address + username `<user>.<server id>` (`sftp_details`); «💾 Save the control-panel login on this phone» (KataBump never gives that password to apps); buttons to the dashboard and straight to the server in the control panel.
  - 🟦 Lucity / Shiprr: log in with GitHub (no separate password) and the private repository link.
- «📋 My panels» is labelled «logins, links, renewal» so it is clear where these are.

## [1.10.0-beta192] — 2026-10-27 (Panel 6.69.45)

### Added
- **«🧭 Start from zero» — the first button on every host card (KataBump · Lucity · Shiprr):** a step-by-step wizard («Step n of 5», ◀ / ▶), one screen per step, each with a button that opens exactly the right page.
  - KataBump: create the account (`dashboard.katabump.com/auth/register`: first/last name, e-mail, password, the confirmation e-mail; one account per person/household) → «Create a server» → Node.js → Free → name (2–5 min) → control-panel login (dashboard → See more → Access server → Identifier + password → `control.katabump.com/auth/login`) → API key (Account → API Credentials, Allowed IPs empty, `ptlc_…` shown once) → ⚡ install.
  - Lucity / Shiprr: GitHub account (sign-up, e-mailed code) → token (pre-filled page, expiration, Generate token, `ghp_…` shown once) → ⚡ the app creates the private repository → host account (Lucity: Login with GitHub + install the GitHub App on that one repository; Shiprr: registration + e-mail confirmation + connect GitHub) → create the app → ✍️ add my panel.
- **«No server yet» is now real help instead of a dead end:** it says the key worked, then offers «🧭 Step by step: create the server», «⏳ Wait until my server is ready» (checks every 15 s for up to 6 minutes, then continues the install by itself), «🔄 Check again» and «Open the dashboard». The key and token dialogs also link to the wizard.

### Fixed
- **Domain + TLS:** a free `kdns.fr` domain *can* go on Cloudflare (My Domains → Get my first domain → Cloudflare Add a site → paste its two nameservers on the KataBump domain page) — the beta191 text said it could not. README updated.
- **Renewal:** KataBump only allows renewal in the last 2 days before expiry; the countdown now says «too early, Renew opens in X days» before that, and the steps name the real button (the «Renewal required» banner → Renew now).
- Tooling: `scripts/dev/node-host-check.sh` type-checks the Node-host screens against Android stubs and runs the tests against a real launcher (it caught a broken string literal before release).

## [1.10.0-beta191] — 2026-10-27 (Panel 6.69.45)

### Added
- **Cloud tab → «🆓 Cat panel on other hosts»: one card per host — 🟩 KataBump, 🟦 Lucity, 🟪 Shiprr — like the Vercel card, the same 6 buttons on each:** ⚡ automatic install · 📦 save the files · ✍️ add my panel · 🔁 renew / update · 📋 my panels · ❓ step-by-step guide (plain words, Persian + English). Replaces the single guide button from beta190.
- **KataBump ⚡ automatic install** with the user's own Pterodactyl client key (`ptlc_…`, stays on the phone; an admin `ptla_` key is explained and refused): lists the servers → asks for confirmation → writes `index.js`, `package.json`, `README.md`, `cat-config.json` → sets the start-file variable to `index.js` (a locked start file gets the launcher under its own name) → moves Node < 20 to the newest Node image offered → restarts → waits for `running` → tests the panel **from the phone** for up to 150 s → adds the configs. Every failure is explained (401/403 key or API off → use the zip; network → control.katabump.com filtered, connect a VPN; no server yet; panel silent → read the Console).
- **A required «I read the rules and accept the risk» tick** before any KataBump install or zip: KataBump's acceptable-use policy §2.4 forbids proxies/VPNs (§2.5: one free service per household).
- **🔁 KataBump renewal:** renewal has a captcha, so the app does not fake it — it keeps a 4-day countdown per server, sends a notification after 3 days (WorkManager; asks for the notification permission on Android 13+), opens the renew page, and «✅ I renewed» restarts the countdown.
- **Lucity / Shiprr ⚡ automatic build:** with a GitHub token (pre-filled token page, scope `repo`) the app creates a **private** repository `cat-node-panel-xxxxx` with the 4 files (`CAT_NO_DISK=1`, fixed UUID in `cat-config.json`), then shows the 3 remaining taps on the host. «🔁 Update» puts this app version's launcher into the same repository again (existing files replaced via their blob sha) so the host rebuilds; `cat-config.json` is kept.
- **📦 Save the files:** one zip (`cat-node-panel-<host>.zip`) in Download/ (MediaStore) plus a share sheet (FileProvider), with the next steps for that host.
- **✍️ Add my panel / 🔎 test:** `/api/version` → `/sub/<UUID>` → a **real WebSocket handshake** on the first config's path (101 = configs can connect; anything else is reported honestly — this is how Shiprr's undocumented WebSocket support is checked). `http://IP:port` panels are reached with a plain socket because the app forbids clear-text HttpURLConnection; configs are added from the fetched subscription content.
- **📋 My panels:** open the panel, get the configs again, copy the subscription link, renew/update, «🌐 Domain + TLS» (Cloudflare A record + Origin Rule port + SSL Flexible, with the server's IP and port filled in), remove from the list (the server itself is never touched).
- **Launcher `cat-config.json`:** whitelisted keys only (`UUID`, `TROJAN_PASS`, `PANEL_PASSWORD`, `CAT_DATA_DIR`, `CAT_NO_DISK`, `CAT_PANEL_TAG`, `KV_REST_API_URL`, `KV_REST_API_TOKEN`); host environment variables win. The app ships the launcher in `assets/node-panel/` (identical to `node-panel/`, checked by tests).

### Fixed
- Node image detection now reads «Node.js 22» as well as «Nodejs 22» / `nodejs_20` / `node:18` (found by actually running the tests).
- `node-panel/README.md`: KataBump is no longer called «the first choice»; the AUP warning, the in-app buttons, `cat-config.json`, and a correct kdns.fr note (a kdns.fr name adds no TLS by itself) were added.

### Tests
- `NodeHostTest.kt` (10 tests: addresses, private allocations, start-file variable, Node image pick, countdown, `cat-config.json` content, zip, release URL, subscription/HTTP parsing, app launcher == repo launcher). Locally the helpers were also run against a **real launcher**: plain-http `/api/version`, `/sub/<UUID>` (2 links) and a WebSocket 101 on the config path, 404 on a wrong path.
- `scripts/panels/node-host.test.mjs`: 34 checks (adds `cat-config.json`, env-over-file, unknown keys ignored).

## [1.10.0-beta190] — 2026-10-27 (Panel 6.69.45)

### Added
- **🆓 Cat panel on any Node.js host (KataBump free · Lucity · Shiprr · Railway · a VPS).** A 2-file launcher (`node-panel/index.js` + `package.json`, released as `cat-node-panel.zip`): on start it lists this repo's releases (prereleases included), downloads `catclient.worker.js` + `cat-panel-adapter.mjs`, **refuses anything that does not match `cat-node-panel.sha256`**, caches them in `./cat-code` (later starts and offline starts reuse the cache) and serves the panel on `SERVER_PORT` / `PORT`. Optional `CAT_PANEL_TAG`, `CAT_DATA_DIR`, `CAT_NO_DISK`, Upstash `KV_REST_API_URL`/`TOKEN`, `CAT_PANEL_SOURCE_DIR` (offline). Plain-words Persian/English steps per host in `node-panel/README.md`.
- **Panel 6.69.45 «node» platform:** the panel follows how the phone reached it, per request:
  - straight to the host port (KataBump `http://IP:port`) → exactly **1 VLESS + 1 Trojan** on that address and port, `security=none` — no clean IPs, no ProxyIP/SOCKS/SNI duplicates, no DNS→IP swap; `?addr=` / `?port=` cannot turn it into a Cloudflare line;
  - the host's HTTPS edge (Lucity `*.lucity.app`, Shiprr `*.shiprr.dev`) → 1 VLESS + 1 Trojan on `host:443` TLS with SNI = Host = the host;
  - through Cloudflare (`cf-ray`, e.g. a free `kdns.fr` subdomain on an orange cloud + an Origin Rule port + SSL Flexible) → the full Cloudflare set, as on a Worker.
  - A panel note explains each mode in plain words; without storage, user add (panel, API, bot) is refused with a clear «give it a disk or Upstash» message instead of losing users on restart.
- **Adapter:** file storage `fileKv` (in-memory map + atomic `cat-kv.json`, mode 0600, written ≤ 2 s after a change and on exit); real scheme/port in the request URL; on a direct connection the client IP is the socket address (a forged `X-Forwarded-For` cannot dodge the login lockout); `cf-connecting-ip` only when `cf-ray` is present. **Vercel behaviour is unchanged.**
- **App:** Cloud tab → Vercel card → «🆓 پنل Cat روی هاست‌های رایگان»: step-by-step guide, «⬇️ Download files (zip)» from this version's release, copy link, and buttons to open KataBump / Lucity / Shiprr.

### Fixed
- The session cookie drops `Secure` only when the request itself is plain `http:` (possible only on a Node host's own port) — browsers never kept the login on `http://IP:port`. Workers, Vercel and HTTPS edges keep `Secure`.

### Tests
- `scripts/panels/node-host.test.mjs` (27 checks, source + shipped artifact): runs the launcher like a host does; the three edge modes; VLESS and Trojan tunnels through it; settings survive a restart; SHA-256 refusal; cookie flags; lockout vs forged XFF. CI also builds and lists `cat-node-panel.zip`.

## [1.10.0-beta189] — 2026-10-27 (Panel 6.69.44)

### Changed
- **🟧 Cloudflare front is now visible:** a new button «🟧 کانفیگ Vercel پینگ نمی‌دهد؟ ساخت جلوی Cloudflare» sits right on the Cloud tab's Vercel card (it was 4 taps deep under «My projects» → panel). One linked panel → straight to the builder; several → pick one; none yet → plain-words explanation with «🔧 Link an existing panel» (updates it, keeps UUID/passwords, links it to the app) and «🐱 Build a panel».
- The «✅ panel ready» screen after building/updating a panel also offers «🟧 No ping? Build a Cloudflare front».

## [1.10.0-beta188] — 2026-10-27 (Panel 6.69.44)

### Added
- **🟧 Cloudflare front for a Vercel panel:** for lines where `*.vercel.app` is filtered but Cloudflare is open. A small Worker on the user's own Cloudflare account (`app/src/main/assets/vercel/cf-front.js`, written for Cat Client) passes the panel, the subscription and the VLESS/Trojan WebSocket tunnels (incl. early data via `Sec-WebSocket-Protocol`, echoed back) on to the Vercel project. It talks only to that one origin (refuses with 500 when none is set, 508 for a loop to itself, never an open proxy), keeps no logs or storage, rewrites redirects back to the front and answers `/__cat_front` with its origin so the panel and app can verify it.
  - **App:** Vercel → My projects → a panel → «🟧 Build a Cloudflare front». Paste a Cloudflare token («Edit Cloudflare Workers» template) → token check → a confirmation that says exactly what will happen → a new Worker `cat-front-xxxxxx` (an existing Worker is never overwritten), workers.dev turned on, health-checked until `/__cat_front` names this project → `CAT_CF_FRONT` set on the Vercel project and the panel redeployed with the same files (UUID, passwords and users unchanged) → two ready «🟧 Cloudflare front» configs to add or copy.
  - **Panel 6.69.44:** with `CAT_CF_FRONT` (env) or the new «🟧 Cloudflare front» field in the 🔬 Vercel card, the subscription starts with a `🟧 CF` group (1 VLESS + 1 Trojan: address = Host = SNI = the front, :443 TLS). `?sni=<front>` returns only those lines. The front's address is the domain only; the Cloudflare clean-IP scanner swaps in IPs with the exact port they were tested on. «📋 Copy the Cloudflare front script» (owner-only `GET /api/vercel-front.js`, origin pre-filled) for setting it up by hand. «Check on Vercel» checks the front first (OK only when it points at this project) and «Check my internet» opens it from the phone.

### Fixed
- `obfuscate.mjs` / `stealth.mjs` only rewrite real `export default {` / `export const _testing = {` statements at the start of a line (the embedded front script's own `export default` broke the obfuscated artifact).

### Tests
- New `vercel-cf-front.test.mjs`: the front script in the real Workers runtime (miniflare/workerd) in front of the real Vercel adapter + panel — health, `/api/version`, the panel page, the subscription, VLESS and Trojan over WebSocket with and without early data, the subprotocol echo, a 3 MB download checked by SHA-256, a wrong UUID, the no-origin / bad-origin / loop guards and the redirect rewrite. It caught a real bug: binary frames arriving as a `Blob` were forwarded as the text «[object Blob]»; the front now turns them into bytes and keeps the frame order.
- `vercel-platform.test.mjs` (CF group, `?sni=` pin, Clash export, settings sanitising, owner-only script, the doctor's front check with OK / wrong-origin / unreachable), `vercel-doctor-ui.test.mjs` (copy script, save front, my-internet check), `VercelPanelTest.kt` (script fill-in, health parse, worker names, front links).
- The paste-artifact gzip budget went from 186 000 to 192 000 B (measured 188 704 B).

## [1.10.0-beta187] — 2026-10-27 (Panel 6.69.43)

### Why Vercel configs do not ping from Iran (measured live from Vercel's edge, iad1)
- Vercel's edge only requires that **the certificate chosen by the SNI also covers the Host**. For a `*.vercel.app` project **any** vercel.app name works as SNI — even a made-up one (WebSocket 101) — and a custom domain works with its own name once Vercel has issued its certificate. `nextjs.org`, `react.dev`, `vercel.com`, `cursor.com` and every other foreign SNI get **421** for an ordinary project: the "react.dev / nextjs.org SNI" fronting trick from public configs only reaches Vercel's own and enterprise sites, never a personal panel. A custom domain without DNS/certificate also gets 421 with every SNI.
- So the blocks Iranian users hit are on the name: DPI on the vercel.app SNI, DNS poisoning of the project name, and (for some national-gateway IPs) Vercel's own DDoS shield answering 403 — which no config can bypass on a Hobby plan.

### Added
- **Vercel subscription groups (panel 6.69.43), most likely to pass first:** `Domain` (a custom domain attached to the project: Host = SNI = the domain; auto-detected from Vercel's production URL after a redeploy, or set in the panel / `CAT_VERCEL_DOMAIN`) → `✂️ Frag` (SNI vercel.app with an Xray finalmask that splits only the TLS ClientHello; clients without finalmask ignore the parameter) → `SNI vercel.app` → `SNI rnd` (a stable random `w….vercel.app` name that is on no blocklist and does not reveal the project name) → `SNI Aa` → the project name. Links, Clash/mihomo, sing-box and Xray JSON all carry the right Host per group; `?sni=<custom domain>` pins Host too.
- **🔬 Vercel scanner in the panel (scan tab, Vercel only):** "Check on Vercel" (`POST /api/vercel-doctor`, owner-only) dials a Vercel edge IP with every SNI group and a real WebSocket upgrade and shows Vercel's own answer with a plain-words reason (101 accepted / 421 Vercel refuses / 403 DDoS shield / 404 path); a `nextjs.org` control row shows why the fronting trick fails. "My internet (VPN off)" opens each name from the user's own line, so operator blocks become visible. The card recommends the SNI that passed both checks with a copyable `/sub/<uuid>?sni=…` link, and has a custom-domain field plus a step-by-step guide (Vercel → Settings → Domains, A record 76.76.21.21, redeploy).
- **App Vercel IP scanner:** stage 0 also tries two random `*.vercel.app` names; when nothing passes, the result says **why** in plain words (all vercel.app SNIs blocked → ✂️ Frag lines / custom domain; TLS cut mid-way; timeouts; Vercel 421 / 403 / 404; 101 but no answer through the tunnel) with the three most common raw errors (`VercelScanDiagnosis`, unit-tested). The app's fallback configs gain the random-SNI group; its sub check accepts random vercel.app SNIs and `Domain` lines.
- Vercel adapter: `connect()` honours an explicit `servername` (used by the scanner) and passes `VERCEL_PROJECT_PRODUCTION_URL` to the panel.

### Removed
- `vercel.com` as a default Vercel address: it only resolved to the same 76.76.21.x edge as `76.76.21.21` (10 duplicate lines). The sub is now 5 groups × (3 edge IPs + the project domain) × VLESS/Trojan = 40 lines (48 with a custom domain) instead of 30 lines with only 3 SNIs.

### Tests
- `vercel-platform.test.mjs` (51 checks: groups, frag mask, stable random SNI, custom domain in every format, settings sanitising, the doctor endpoint with a fake socket layer); new jsdom suite `vercel-doctor-ui.test.mjs` (card, both checks, recommendation, custom-domain save) on the source and the minified artifact; the last checks of `vercel-platform` were previously after the exit gate and now count. Gzip budget 180 000 → 186 000 B (measured 183 491 B).

## [1.10.0-beta186] — 2026-10-27 (Panel 6.69.42)

### Fixed
- **Panel 6.69.42 — downloads losing bytes inside the tunnel (every panel since 6.41.0, Cloudflare and Vercel):** the downstream "grain bundling" loop raced each `reader.read()` against a 1 ms silence timer and threw the read away whenever the timer won; the next chunk then landed in that orphaned read and was lost. Whenever the site's packets arrived more than 1 ms apart — most real traffic — bytes vanished mid-stream: broken TLS, pages that stall half-loaded, videos and speed tests that die, configs that look "connected but nothing opens". Short answers (the old tests and pings) still passed, which is why it hid so long. The loop now keeps one outstanding read across the race. New regression test `tunnel-grain.test.mjs` drives the real `pumpTunnel` (also on the minified artifact in CI): before the fix 281,402 of 420,002 bytes arrived (gapped) and 54,052 of 105,842 (slow trickle); after it, every byte arrives in order.

### Added
- **Backpressure for slow clients (Vercel / Node):** while more than 2 MB is waiting for a slow phone (`ws.bufferedAmount`), the panel stops reading the site instead of buffering the whole download in the function's memory (one big download on a slow line could fill the instance and drop every connection on it). Cloudflare Workers report no `bufferedAmount`, so nothing changes there. Tested.
- **Vercel adapter, ideas from public Vercel panels found on GitHub (Behnam1323/Vercelfinal v4.6, LabourHour/deploy-vercel), written independently:** TCP keepalive on outgoing tunnels, a 5-minute DNS cache for tunnel destinations, a WebSocket ping every 25 s so mobile carriers do not drop a quiet tunnel (no pong is required, so nothing is cut), and `bufferedAmount` exposed to the panel for the backpressure above. `perMessageDeflate:false`, `TCP_NODELAY` and the pre-bind send queue were already in place.

## [1.10.0-beta185] — 2026-10-27 (Panel 6.69.41, unchanged)

### Fixed
- **Map page empty («not known yet», whole world as a thin strip, no marker):** the map code itself had not changed; the page only knew the user's location from an earlier IP lookup made with no VPN up, and on Iranian lines those lookup services (ipify, ipwho.is, Cloudflare trace…) often never answer, so the origin was never recorded and the page — which read one snapshot and never refreshed — stayed empty for good. Now:
  - when no location is recorded yet, the map shows the country of the **mobile network / SIM** (offline, no permission, not changed by a VPN), labelled «You · from your mobile network» and never saved as the real origin (`MapOrigin`, unit-tested);
  - opening the page with no VPN up starts a **live lookup** («Finding your location…», up to 20 s); its answer is recorded as the origin and the map marker, the flag badge and the card update in place without reopening the page. The lookup stops when the page is closed or ignores its answer if a VPN came up meanwhile.

## [1.10.0-beta184] — 2026-10-27 (Panel 6.69.41)

### Fixed
- **Vercel configs all showing -1 on Iranian mobile networks:** every Vercel line used the project name (`<project>.vercel.app`) as SNI, the exact name some mobile operators choke. Live tests from inside Vercel (real VLESS **and** Trojan WebSocket tunnels to `example.com`, with and without early data, on 76.76.21.21 / 216.198.79.65 / 64.29.17.65) show the edge also accepts the bare **`vercel.app`** (its own valid certificate) and a **mixed-case** project name as SNI for a `*.vercel.app` project, while `vercel.com`, other domains and no SNI get HTTP 421. Panel 6.69.41 therefore serves each Vercel address three times — SNI `vercel.app` first, then mixed-case (`Aa`), then the project name — in links, Clash/mihomo and sing-box. `?sni=` still pins one SNI; `?limit=` still caps the list. The app's own fallback configs (`VercelPanelPlanner.fallbackLinks`) and its sub check (`linksFitVercel`) follow the same rule.

### Added
- **The Vercel IP scanner now finds the SNI that passes on your own line:** stage 0 tries each SNI (bare `vercel.app`, mixed-case, project name) on three main Vercel IPs and shows ✅/❌ per SNI; stage 1 tries every Vercel IP with the SNIs in that order; stage 2 runs the real tunnel with the SNI that passed. Each built config carries exactly the SNI and port that were tested. A custom domain keeps its own SNI.
- **Panel note on Vercel (dashboard + scanner tab):** says in plain words what the three SNIs are, that a blocked project name is why every config shows -1, and that the real per-line scanner is in the app (the panel's own scan runs from the server).

### Verified (live)
- XHTTP on Vercel without an outside server is not possible: request bodies are buffered until they end (no `stream-one` / `stream-up`), and `packet-up` requests land on different instances (2–5 of 12 POSTs reached the instance holding the download). The old SNI-XHTTP trick (`sni=vercel.com`, host = project) now gets HTTP 421 on h2 too. WebSocket stays the only Vercel transport.

## [1.10.0-beta183] — 2026-10-27 (Panel 6.69.40)

### Fixed
- **Panel 6.69.40 — first sign-in warning on Vercel:** a Vercel panel without permanent storage used to tell the user to bind a Cloudflare KV namespace (`CAT_KV`), which does not exist on Vercel. It now explains in plain words that Vercel Blob is not connected (panel-made users and settings vanish, the master subscription still works) and gives the two real fixes: Cat Client → Vercel → «My projects» → «🔧 Fix it now», or vercel.com → Storage → Blob → Connect → Redeploy. Cloudflare panels keep the KV steps. Covered by `vercel-platform.test.mjs`.

### Verified (live)
- The test panel `cat-panel-v7k2m.vercel.app` was redeployed and checked from outside: `/api/version` answers, the master subscription returns 10 ws/TLS:443 configs, and a real VLESS **and** Trojan WebSocket tunnel through it fetched `example.com` (HTTP 200, ~260 ms) from a separate Vercel function.

## [1.10.0-beta182] — 2026-10-27 (Panel 6.69.39)

### Added
- **Panel health in «My projects» (`VercelPanelPlanner.health`, `VercelPanelHealth`):** opening a Cat panel on Vercel now reads its live `/api/version` and says in plain words what state it is in — ✅ healthy (version + permanent storage), ⚠️ **no permanent storage** (the reason panel-made user links show “0 configs” in ZedSecure / v2rayNG), 🆕 older than the panel in this APK, or ❌ not answering (deleted / paused / network blocks Vercel). When an update is needed a highlighted «🔧 Fix it now» button opens the update flow (UUID and passwords kept). The in-app guide explains it. Unit-tested with the exact answer the live test panel gave (`6.69.38`, `kv:false`).

### Verified
- ZedSecure 3.1.6 subscription fetch (read from its AGPL source): it asks with `v2rayNG/…`, then `ZedSecure/…`, then `SFA/1.14.0`. The panel's master subscription answers all three with 10 configs (plain links / sing-box JSON), so “0” comes only from panel-made users on a panel without storage.

## [1.10.0-beta181] — 2026-10-27 (Panel 6.69.39)

### Fixed
- **HTTPUpgrade configs never connected (all servers, not only Vercel):** Mihomo has no `network: httpupgrade`; an unknown network silently falls back to plain TCP+TLS, so every imported `type=httpupgrade` link (share link, sing-box JSON, Xray JSON, app subscriptions) produced a proxy that could never work. Converted proxies now use Mihomo's real shape — `network: ws` + `ws-opts.v2ray-http-upgrade: true` (early data → `v2ray-http-upgrade-fast-open`) — through one normaliser (`SubConvConverter.normalizeMihomoTransport`) plus the sing-box / Xray paths in `UserSubscriptions`. Export back to a share link keeps `type=httpupgrade`. Checked against the Mihomo v1.19.30 source the app ships; new regression test in `MihomoShareLinkTest`.

### Added
- **Play Protect explained in the updater:** a plain-language note under the update panel says what «App scan recommended» means (it appears for every new APK Google hasn't seen; it is not an error) and what each button does («Scan app», «Install without scanning», «Don't install app»). The app cannot suppress that Android dialog.
- **`scripts/panels/vercel-transport.test.mjs`** (13 checks, in `npm test` and CI on the shipped panel): the real Vercel adapter + panel carry VLESS/Trojan over WebSocket end to end; the Vercel subscription (links, Clash, sing-box) stays WebSocket-only; an httpupgrade client is refused at once instead of hanging.

### Verified live (not shipped as a feature)
- **HTTPUpgrade cannot run on a Vercel Function:** a probe deployed on Vercel (iad1) showed that the edge answers `101` for a key-less httpupgrade request but then forwards **only valid WebSocket frames** — raw bytes after 101 never arrive in either direction (project domain and 216.198.79.65 alike), while real WebSocket echoed in 51–484 ms. So the Cat panel on Vercel keeps WebSocket only, and no httpupgrade twins are generated (they would import and never connect). The probe project was deleted.

## [1.10.0-beta180] — 2026-10-27 (Panel 6.69.39)

### Fixed
- **Vercel panel subscription returned 0 configs:** users created inside the panel lived only in the memory of one Vercel instance, so `/u/<token>` on another (or a woken) instance answered 404. The adapter now stores panel data in a **private Vercel Blob store** (`CAT_STORAGE=blob`, `@vercel/blob`), with hex object paths, one read retry (so a failed read can never overwrite the user list with an empty one), a 15 s / 15 min read cache and throttled counters (first write immediate) to stay inside Hobby's free operations. Upstash Redis is still supported. Proven with the real SDK against a Blob emulator: a user created on instance A is served by a cold instance B. New suite `scripts/panels/vercel-storage.test.mjs` (15 checks, in `npm test` and CI).
- **App panel builder:** an 8-step flow with live progress (token → files → project + env → **create & connect a private Blob store** → upload/deploy → wait → real tunnel test → configs). If storage cannot be created the panel still deploys and the result says plainly that panel-made users will not persist.

### Added
- **🔧 Update panel:** takes an existing project (name or URL) + token, keeps UUID / Trojan password / panel password untouched, attaches storage if missing, redeploys the current panel version and re-tests it.
- **🔎 Vercel IP scanner (`VercelIpScanner`, `VercelPanelProbe.tls/tunnel/trojanRequest`):** input is a Cat-on-Vercel config, a subscription URL, a saved panel or an app subscription. Candidates are Vercel's own live edge addresses (AS922), mapped from inside Vercel with TLS + Host = a real project: in the ten newer /24s only `.1–3 / .65–67 / .129–131 / .193–195` answer, plus 33 scattered hosts in 76.76.21.0/24 and 14 in 66.33.60.0/24 (143.13/16 and 155.121/16 answered 0/40 and are not used). Quick = 60, full = all 167. Stage 1 = TLS with the project SNI and a verified certificate (32 parallel); stage 2 = a real VLESS/Trojan-over-WebSocket request to example.com through each winner (8 parallel). Only stage-2 winners become configs: the original link with only the address and name swapped and the tested port unchanged. Add to app / copy / copy IPs / QR. Entry points: Cloud tab card, Vercel page, panel page, panel result, "My projects".

### Panel 6.69.39
- On Vercel, panel features that cannot work there are removed from the subscription: Cloudflare clean IPs, alternate ports, ProxyIP/SOCKS (🎯/🧦) and spoof (🧬) entries; owner IPs are kept only if they are inside Vercel networks. Creating users without permanent storage is refused with a clear message instead of silently producing a 404 subscription. `/api/version` reports `kv`.

## [1.10.0-beta179] — 2026-10-27 (Panel 6.69.38)

### Added
- **Cat Panel on Vercel — no server needed (`VercelPanel.kt`, `VercelRelayController.showPanel`, `assets/vercel/panel-adapter.mjs`):** with only a Vercel token the app creates a project in the user's own account, stores a fresh UUID / Trojan password (optional panel password; `admin/admin` stays the default) as encrypted project env vars, uploads the 600 KB panel through `/v2/files` by SHA-1, deploys `api/index.mjs` + `lib/catpanel.mjs` with `includeFiles`, picks the public `<project>.vercel.app` host, then really tests it from the phone: `/api/version`, the panel's own subscription and a VLESS-over-WSS tunnel to `example.com` (certificate name verified) through the project domain and 76.76.21.21. If the subscription is unreachable from the phone, ready configs are built directly (port 443, project SNI). Result: panel URL, subscription link (auto-updating), add configs, copy, QR; "My projects" can reopen, re-add or delete it. Region picker, a confirmation that lists every change, and a plain-language warning about Hobby limits.
- Entry points: Cloud tab card ("No server: full Cat panel + configs on Vercel"), Add-server sheet, 2026 hub option 20, and the top of the Vercel page.

### Panel 6.69.38
- **Vercel mode:** when `CAT_PLATFORM=vercel` the subscription only emits port-443 TLS links with SNI/Host = project host, `fp=chrome`, `alpn=http/1.1`, entry addresses = project host, 216.198.79.65, vercel.com, 64.29.17.65, 76.76.21.21 (Cloudflare clean IPs and alternate ports are skipped because they cannot reach Vercel). Live-tested on a real Vercel account: 32/32 tunnels (early-data + plain) and 16/16 with the exact app layout; login, subscription and wrong-UUID rejection verified.

## [1.10.0-beta178] — 2026-10-27 (Panel 6.69.37)

### Fixed (after a live test on a real Vercel Hobby account)
- **Vercel relay — first deploy:** projects are created with a framework preset and `vercel.json` sets `"framework": null`, so the first production deploy no longer stops at "projectSettings required" or fails with `NEXT_NO_VERSION`.
- **Vercel relay — host selection:** the project domain list is always queried and `<project>.vercel.app` is preferred; the team-scoped `<project>-<team>.vercel.app` alias (behind Vercel Authentication, redirects to vercel.com/login) and `-git-` aliases are skipped. The probe now recognises that login redirect.
- **Vercel relay — links:** Vercel answers SNI=`vercel.com` + Host=`<project>` with HTTP 421 (no domain fronting), so the first config now dials the `vercel.com` address with the project SNI. Verified live: guard page, 48 KB upload (SHA-256 match), streamed download over HTTP/1.1 and HTTP/2, and all of `vercel.com` / project domain / 76.76.21.21 / 64.29.17.65 / 216.198.79.65 for both Node and Edge runtimes.

## [1.10.0-beta177] — 2026-10-27 (Panel 6.69.37)

### Added
- **Config on Vercel (`VercelRelay.kt`, `VercelRelayController.kt`, `assets/vercel/relay-*.js`):** deploys an XHTTP relay into the user's own Vercel account (token, confirmation, project, files, production deploy, readiness polling, build-error events, real probe) and builds ready configs (vercel.com front, project domain, Vercel anycast IPs). Node runtime (IP + separate SNI/Host, self-signed allowed) or Edge runtime; path guard so the project is not an open proxy; "My projects" with re-add/delete; VPS helper that generates an Xray VLESS+XHTTP inbound. Entry points: Add server sheet, Cloud tab card, 2026 hub option 19.

## [1.10.0-beta154] — 2026-10-25 (Panel 6.69.31)

### Changed
- **Clean Home Screen Hero (`MainActivity.kt`, `ZedBlobView.kt`):** Removed the extra Home hero mode switcher pill (`🫧 حباب Zed` / `🌍 رادار نقشه` / `🛡️ سپر Aether`), shield overlay, and duplicate map badge from `locationPill`, keeping the original clean ZedSecure wave blob (`ZedBlobView`) and existing Map button (`showMapPage()`).

## [1.10.0-beta153] — 2026-10-25 (Panel 6.69.31)

### Added
- **ZedSecure UI, Skins & Hero Visual Upgrade (App `v1.10.0-beta153` + Panel `6.69.31`):**
  - Expanded Android `AppAccent` presets from 8 to **16 themes** (`Violet`, `Turquoise`, `Cyberpunk`, `RoyalGold`, `AmoledNeon`, `ArcticNord`, `CrimsonRuby`, `EmeraldMatrix`, `DraculaPro`, `Teal`, `Ocean`, `Emerald`, `Amber`, `Rose`, `Monochrome`, `Amoled`) with dedicated Light (`res/values/themes_presets.xml`) and Dark (`res/values-night/themes_presets.xml`) Material 3 overlays.
  - Added 3 selectable **Surface Skins (`AppSurfaceStyle`)**: `Frosted Glass` (Zed multi-layer glass), `True AMOLED` (`#000000` pitch-black OLED), and `Cyber Neon` (glowing accent border).
  - Added a 1-tap **3-Mode Home Hero Visual Switcher (`HeroVisualMode`)** on the Home screen and in Appearance settings (`🫧 Zed Wave Blob` with orbiting particles, `🌍 Live World Map Radar`, and `🛡️ Aether Quantum Shield` with hexagonal anti-DPI rings + quick mini-radar route button).
  - Upgraded **Cat Panel (`v6.69.31`)** from 6 to **12 skins** (`aurora`, `nebula`, `ocean`, `ember`, `forest`, `steel`, `turquoise`, `cyberpunk`, `gold`, `amoled`, `nord`, `daylight`) and added a floating mobile bottom navigation dock (`.mbdock`).

## [1.10.0-beta152] — 2026-10-25 (Panel 6.69.30)

### Fixed
- **Theme, Accent & Screen State Persistence (`MainActivity.kt`, `DashboardViews.kt`, `values-night/themes.xml`):**
  - `CatClientDesignTokens.forContext(context)` now resolves night mode directly through `AppTheme.resolveNightMode(AppThemePreferenceStore(context).read(), systemUiMode)` and `MainActivity.attachBaseContext` applies `applyOverrideConfiguration` so Light, Dark, and System themes and all 8 `AppAccent` presets apply deterministically across Android 8–16.
  - Fixed `values-night/themes.xml` parent to `Theme.Material3.Dark.NoActionBar` with `windowLightStatusBar=false` and `windowLightNavigationBar=false`.
  - Saved and restored `currentActiveScreen` (`SCREEN_HOME`, `SCREEN_SERVERS`, `SCREEN_AETHER`, `SCREEN_CLOUD`, `SCREEN_SCANNER`, `SCREEN_SETTINGS`) and active settings sub-page (`activeSettingsCategoryTitleRes`) across `recreate()`, keeping the user in the active settings page when switching theme, accent, or language.
  - Styled dialog message views (`android.R.id.message`) and attached an `OnHierarchyChangeListener` to dialog `ListView`s so scrolled rows in long lists (18 WhiteDNS tools, 29 Psiphon countries) match the active theme palette.

## [1.10.0-beta151] — 2026-10-25 (Panel 6.69.30)

### Changed
- **Dedicated 5th Bottom-Dock Tab (`DOCK_AETHER` / `SCREEN_AETHER`):** Moved the Anti-Censorship & Aether hub (`buildAntiCensorshipEnginesCard()` + quick hubs for WhiteDNS 18 tools, SOCKS5 Live Hub, iOS/iPhone Hub, Net Melli Detector, and 9 Anti-Filtering Presets) out of the Settings/Cloud tabs into its own dedicated 5th bottom-dock tab (`ضدسانسور` / `Aether`).

## [1.10.0-beta150] — 2026-10-25 (Panel 6.69.30)

### Added
- **Comprehensive iPhone / iOS Connection Hub (App + Panel `6.69.30`):**
  - Added full integration for **CoreForge / ForgeCore** (official WhiteDNS iOS/iPadOS client on TestFlight: `https://testflight.apple.com/join/DRkT6zny` and `https://whitedns.online/tools/coreforge/`), alongside Streisand, V2Box, Sing-box iOS, Shadowrocket, Loon, Stash, and WireGuard/AmneziaWG.
  - Added live LAN Wi-Fi/Hotspot Proxy Bridge (`HTTP` & `SOCKS5`) to share Android Aether/VPN connections with iPhones on the same Wi-Fi/Hotspot, plus `.mobileconfig` Apple Encrypted DNS profile (`DoH` / `DoT`) and PAC script generators in both the Android app and Cat Panel (`GET /sub/<key>?format=ios-pac`).

## [1.10.0-beta146..beta149] — 2026-10-25 (Panel 6.69.27..6.69.29)

### Added
- **WhiteDNS / WhiteAestherMobile 18-Tool Suite (`WhiteDnsSmartScanner.kt` & `MainActivity.kt`):**
  - MCI & Irancell firewall presets (`CDN/WORKER with IPv6`, `F&F Method`, `WARP with IPv6`, `MASQUE/H2`), `warp -> psiphon/tor` sanction-bypass chaining, `🇮🇷 Iran IP` vs. `🌍 Foreign IP` exit selector, 29 Psiphon countries, `aether://` URI import/export, and 1-click Auto-Detect & Build wizard.
  - `SOCKS5 Live Hub` in both Android app and Cat Panel (`/api/socks5-hub`), `Dr.Net v1.0.2` 6 tools (`WhiteDNS Clean IP & Resolver Finder v1.4.8` with `5/s` restricted-network mode, `CottenMax` QNAME capacity calculator, TLS Fragment lab), and 8 October 2026 anti-filtering capabilities (XHTTP+REALITY, AWG 2.0, Slipstream-Rust/NoizeDNS, Emergency Offline SMS/2FA Vault, Per-SIM Twin Profile, Smart Net Melli Detector, and 9 Anti-Filtering Presets).

### Added (Earlier 1.10.0 Betas)
- **App 1.10.0-beta112 — Smart Connection testing build.** Adds safe Direct/Orbot/profile recommendations and confirmed application, all-profile testing, clean-IP scanner and panel-recovery actions, bounded per-network route history, success rate, median/p95 latency, jitter, throughput aggregation, and failure streaks. Worker control-plane health and port-only evidence are intentionally not treated as tunnel success. Physical-device validation is requested for this beta.
- **App 1.10.0-beta111 — guarded Cloudflare 1101 recovery.** The standalone Deploy Bot now checks health before touching a healthy Worker, requires two consecutive failures by default (optionally three), preserves UUID/KV/D1/custom bindings and opaque secrets during redeploy, verifies the replacement, and rolls back when replacement health fails. `/save`, `/repair`/`/heal`, a ten-minute opt-out cron, `SAFE_REF`, and private Telegram results are included. The release now ships `cat-deploy-bot.worker.js` beside the APKs so the exact tested bot can be installed without copying an arbitrary branch snapshot. Mocked Cloudflare tests pass; a real-account destructive 1101 drill is still not claimed.
- **App 1.10.0-beta110 (4/4) — the multi-path watchdog: the path changes by itself, but never because of one bad minute.** With three paths in the app (our edge, Orbot/Tor, the emergency DNS-tunnel bridge) the remaining question is not «which one is best» but *when* to stop insisting on the normal one — and the obvious rule, «it failed, switch», is the wrong one: a single dead clean IP or a carrier hiccup would throw the owner onto a slow Tor path, and the first success would yank them back, so the connection would change shape every minute. Four rules were chosen instead of the naive trigger: **(1) a run, not an event** — the primary has to fail **twice in a row** before the fallback is used, and **one success resets the run to zero**, so a path that recovers is not punished for its past; **(2) the fallback is temporary** — after **10 minutes** the normal path gets one more try, and if it fails again the run rebuilds and Tor takes over again (that is what makes «stays connected» honest instead of «stuck on Tor forever»); **(3) a fallback that does not answer is not a fallback** — with Orbot closed the watchdog stays on the primary and says so, instead of routing into a dead local port; **(4) the outcome counted is the *primary* one** — an attempt that rode Orbot says nothing about whether the normal path works, and counting it would make the watchdog forget it had taken the fallback at all. The switch lives in the same settings row as the Orbot engine, in both languages, with a verdict line that states the run it is actually on («2 consecutive failures of 2» / «currently on Tor; in 10 minutes the normal path is tried once more» / off), and the state (armed, failure run, on-fallback, since when) survives a process restart because a watchdog that forgot it was on the fallback would crawl back to a path that is known to be dead. *(Verified, two halves and labelled: **behaviour** — `app/src/test/java/com/cat/client/PathWatchdogTest.kt`, 12 JVM tests run by the Android CI job against the real policy object: one failure is noise, the threshold switches, one success resets, the switch records when it started and clears the run, the retry window is respected to the millisecond and expires at its edge, a vanished fallback returns immediately, a return cannot be bounced back by the old failures, «no fallback» and «disarmed» are hard never-move rules, and the status line names the run; **wiring** — 18 more executed checks in `scripts/panels/orbot-engine.test.mjs` (the file is at **53/53** with them), which assert the probe-before-activate rule on the real service source: the probe result must be followed by `return null` (the normal path) before any hop, the outcome is recorded around the attempt itself, an Orbot attempt is excluded from the run, that probe is wrapped in `withContext(Dispatchers.IO)` and skipped entirely when neither half can act, both switches and all five strings exist in en + fa with matching placeholders (checked by reading them back out of the XML). NOT verified: no phone, no JDK and no real Orbot in this sandbox — the Kotlin half is compiled and run by CI — so the first proof that a real line falls over twice and comes back is the owner's field test.)*
- **App 1.10.0-beta110 (1/4) — the encrypted-DNS picker learned the two QUIC transports, because ECH is only as good as the lookup that fetches its key.** The DNS section could already pin DoH or DoT, and the connection-details line already reported ECH (`ECH enabled/disabled/not applicable/unknown`), but the half that decides whether ECH can work *at all* was missing: the ECH key rides in the zone's HTTPS/SVCB record, so the lookup is the whole game — if plaintext DNS is poisoned or the encrypted resolver is blocked, the key never arrives and `ech-opts` has nothing to use. Iran has repeatedly blocked external DoH/DoT resolvers (recorded with sources in [`docs/iran-2026-notes.md`](docs/iran-2026-notes.md)), while its middleboxes do not parse QUIC. So the picker gained **DoQ (`quic://`, port 853)** and **DoH3 (`h3://`)** as first-class modes, each with its own stored endpoint, its own hint/helper text in both languages, and a default that is a bare **IP** (`quic://1.1.1.1:853`, `h3://1.1.1.1/dns-query`) precisely so no plaintext lookup has to succeed first. Details that were decided rather than defaulted: the host[:port] grammar is delegated to `FrontingIpPolicy.parseEndpoint`, the app's single implementation of it, so a **bare IPv6** resolver is bracketed (`2606:4700:4700::1111` → `quic://[2606:4700:4700::1111]:853`) instead of being split by `java.net.URI` into a broken host plus the port `1111`; a pasted `https://…/dns-query` is **converted** to `h3://…` rather than silently staying on TCP, since the mode the owner picked is the transport that is actually used; and the endpoint box keeps `quic://`/`h3://` visible for these two modes (DoT still hides `tls://`) because the scheme *is* the transport choice. The chosen endpoint travels the existing path — store → `DnsRuntimeSettings` → the runtime YAML's `nameserver:` list (with the usual `#<group>` suffix when a routing mode is pinned), and the wire names `doq`/`doh3` are what SharedPreferences stores. *(Verified, labelled by half: **behaviour** — 10 JVM tests in `app/src/test/java/com/cat/client/DnsQuicModesTest.kt` compile and run in the Android CI job against the real normalizers and the real `FrontingIpPolicy`: the 853 default, an explicit port kept, bare **and** bracketed IPv6, the IP-based default, the `/dns-query` default path, port+path preserved, `https://` → `h3://`, the full set of refused inputs (port 0/70000/99999, user-info, fragment, query, wrong scheme, empty), and the five wire names pinned so a future rename cannot silently reset a stored choice; **wiring** — every `when` over `DnsPrivacyMode` has all five branches and 8 new strings exist in `values/` and `values-fa/` with matching names (checked by reading; the panel suites do not cover app Kotlin). Kotlin syntax gate: 117/121, the same four known grammar-only files as the baseline. NOT verified: the resolvers themselves — whether a given Iranian line passes UDP 443/853 at all is a property of that line, not of the app, and no phone and no JDK exist in this sandbox, so the Kotlin half is compiled and run by CI, not here.)*
- **App 1.10.0-beta110 (3/4) — the Orbot / Tor engine: a path that depends on nothing of ours.** Every other path in the app ends at *our* edge or at a subscription, so when that edge is blocked as a whole there is nothing left to dial. Orbot runs Tor on the phone itself and exposes a SOCKS5 listener on loopback, so the app can make the whole runtime go out through `127.0.0.1:9050` — and it does not need to know which pluggable transport Orbot used, which is the point: the owner can change that inside Orbot (WebTunnel today, dnstt tomorrow) without touching the app. Four decisions were made rather than defaulted: **(1) loopback only** — the normalizer refuses any address that is not `127.0.0.0/8` or `::1`, because a "127.0.0.1" that is not loopback would quietly hand the exit to a stranger; **(2) the outbound is a real proxy block** injected into the config the core reads (`socks5`, `udp: false` — Tor's SOCKS5 carries no UDP, and claiming UDP would make QUIC look tunneled while it is dropped), inserted into the existing `proxies:` list and *replacing* an entry of the same name so a runtime that is rebuilt on every reconnect cannot grow a second copy; **(3) the routing shape is forced, not suggested** — while the engine is on, the effective routing mode becomes the global-proxy shape, the subscription's own rules are dropped (a `DOMAIN,…,DIRECT` rule would be a hole in the tunnel) and the encrypted DNS resolvers are pinned to the same proxy (`#cat-orbot`), so no lookup leaks around Tor; **(4) the switch alone is never believed** — the service probes the loopback port once per attempt and only activates the hop when it answers, logging `orbot.engine.skipped` (or `orbot.engine.active host=… ms=… routing=global`) otherwise, because an ON switch over a closed Orbot would look exactly like a working tunnel while producing a connection that never leaves the phone; the settings row therefore carries four verdicts (off / not checked / Orbot answered on `host:port` at N ms / Orbot did not answer, with the reason) and its probe runs off the main thread with a 400 ms ceiling — as does the service's own probe, which was moved to `Dispatchers.IO` in the same pass: the connect path is entered from `Dispatchers.Main` (`scope.launch` on Main), so a blocking connect there would be jank the owner can see, and when neither the switch nor the watchdog can act at all, no socket is opened.) *(Verified, two halves and labelled: **behaviour** — `app/src/test/java/com/cat/client/OrbotEngineTest.kt`, 12 JVM tests run by the Android CI job on the real code: loopback-only normalization (incl. `127.1`, `127.0.0.256`, `::2`, a hostname), port bounds, the injected block's five fields, injection inside the existing list with every neighbour proxy intact and inside the proxies section boundary, idempotence, replacement of a stale same-named entry (old port gone, neighbour alive), a config without a `proxies:` section, the runtime YAML with the engine on (proxy present, `MATCH,cat-orbot`, the subscription's DIRECT rule gone, every encrypted resolver carrying `#cat-orbot`) **and** with it off (no `cat-orbot`, subscription rules in charge), plus a real `ServerSocket` probe that must report reachable with a latency, then unreachable once the listener is closed, and a probe that respects its timeout; **wiring** — `scripts/panels/orbot-engine.test.mjs`, 35 executed source-shape checks over the Kotlin that ties it together (the same file later grew to 53 when the watchdog added its own) (engine unit, effective-mode routing, DNS pinning, the probe-before-activate rule in the service, the 44 dp probe button, the off-main-thread probe, all four verdicts, and all 8 strings in en + fa with matching placeholders). NOT verified: no phone and no JDK in this sandbox — the Kotlin half is compiled and run by CI, not here — and no real Orbot was used, so «does traffic really leave through Tor» is the owner's first field test.)*
- **Panel 6.67.6 (2/4) — 🛟 «پلِ اضطراری»: the layer that is still standing when everything else is blocked.** A DNS tunnel rides inside ordinary lookups through a DoH/DoT resolver, so a line that still resolves names can still carry a tunnel — dnstt is the method that kept working through the February 2026 blackout (sources in [`docs/iran-2026-notes.md`](docs/iran-2026-notes.md)), at ~100 KB/s and with frequent drops, which is exactly why it is an *emergency* card and not the default path. Two halves, both copy-paste: **(1) Tor's own lines for Orbot** — the three official bridge lines verbatim, with the five Orbot steps (`Set Transport`/`Choose How to Connect` → `Custom Bridges` → paste → `Connect`), the `dns.google` caveat with the two alternatives (`dot=1.1.1.1:853`, `udp=8.8.8.8:53`) and the source link, because the working bridge set is a moving target; **(2) your own bridge** — a generated script that builds a **private Tor bridge + dnstt-server** on the owner's VPS and prints the bridge line with the owner's real key. Four decisions were made rather than defaulted: dnstt is installed with `go install` from the module path in its own README (`www.bamsoftware.com/git/dnstt.git`, public-domain source — *nothing* is fetched from a link the reader cannot check, the same rule the relay card follows); the tunnel terminates at the local **ORPort (`127.0.0.1:9001`)** of the bridge it serves, not at some third-party service; the one resolver input is translated to the exact key the client reads (`https://…` → `doh=`, `tls://host[:port]` → `dot=host:853`, `udp://host` / `host:53` → `udp=host:53`), and `pubkey`/fingerprint are read **from the server** by the script instead of being invented in the panel; and the first token of the bridge line is the server's own `IP:53` — because the official client never reads the SOCKS destination (verified in `dnstt-client/lib/client.go`: it reads `doh`/`dot`/`udp`, `pubkey` and `domain`), so that token is line shape, and the tunnel is built through the resolver. *(Verified: `scripts/panels/emergency-bridge.test.mjs`, **41 executed checks** — the three official lines pinned byte-for-byte (a single flipped hex digit in a pubkey is a bridge that never connects, and the page text IS the deliverable), the Orbot menu path and the blocked-`dns.google` caveat, the script's real commands (`go install` from the official source, `install -m 0755`, key with `chmod 400`, `BridgeRelay 1`/`PublishServerDescriptor 0`/`ExitRelay 0`, `ExecStart` to `127.0.0.1:9001`, `ufw allow 53/udp`, the three DNS records with the owner's own values, `PUB=$(sudo cat …)`, the fingerprint grep and the `${FP:?…}` guard that stops a broken line), the three resolver translations with default ports, and every refused input (empty/dotted-less domain, `http://`, host-with-port or out-of-range IP, `dns.google` without a scheme) — all of it through the **real generated page in jsdom** with a fetch mock, including both copy buttons and «no JS error on load»; `npm test` 77/77. NOT verified: no VPS and no phone were used, so the script has never been run end to end and no traffic has gone through a tunnel — that first run is the owner's. Cost: measured 152 333 B gzip on the paste artifact (was 147 090), so the warning line moved 150 000 → 155 000 with the reason recorded in `scripts/panels/paste-artifact.test.mjs`. Walkthrough: [`docs/panel-emergency-bridge.md`](docs/panel-emergency-bridge.md).)*
- **App 1.10.0-beta109 — the scanner finally shows its sources, and the v6 switch is a switch.** Two complaints from the owner about the same screen: «فک کنم منبع نداره اسکن کنه» and «داخل اسکنر ای‌پی‌های v6 نیست». **The source half:** the scanner always had four sources (the ranges box, the built-in Cloudflare library, the Iran/community collections, and the v6 blocks) and showed **none** of them, so a 500-candidate walk and an empty walk looked identical on screen. A new **«منابع اسکن»** card sits above the buttons: four chips, each a real switch, each carrying the number of addresses it will contribute — and those numbers come from `IpScanner.sourceReport()`, i.e. from the very per-source lists `buildCandidateList()` walks (one code path, pinned by a test, so the card cannot drift from reality). Editing the range box updates the counts live; if every source is empty or off, a red line says so and names the fix. **The v6 half — and an honest answer:** the v6 code was already there and complete (`deriveIpv6Candidates()` mapping a v4 edge to `2606:4700::<hi>:<lo>` / `2a06:98c0::<hi>:<lo>`, `IPV6_SUBNETS` limited to the /48s that actually answer because random sampling of the /32 found nothing, and `V6_LIBRARY`), but the only switch was a small chip that set `scannerForceV6` («skip the probe»), placed below the buttons and unlabelled as to state — so on a line where v6 works but the quick probe fails, the scan silently stayed v4-only. Now the IPv6 chip is one of the four sources with its own count, the gate is `(probe || force) && the IPv6 switch`, switching it off also clears the old force flag (otherwise the switch would lie), the old force path (for a line whose probe fails while v6 works) is still reachable but now as its own labelled 44 dp switch with a ✓ state — forcing it also switches the source on, so «forced but off» cannot exist — and the status line names four verdicts instead of three, adding **`scanner_ipv6_off`** so «you switched it off» can never be confused with «this network has no v6». **Refactor:** `buildCandidateList()` now derives from the new `sourceCandidates()` (per-source, same order and same content as before, including the rule that a typed CIDR suppresses the built-in Cloudflare library and the rule that a v6-off run drops v6 literals the user typed as well) and `buildCandidateList` is the flattened union — the walk and the card cannot disagree. *(Verified, two halves and labelled: **behaviour** — 9 JVM tests in `app/src/test/java/com/cat/client/IpScannerSourcesTest.kt` run the real Kotlin in the Android CI job (report order, union equality with the walked list, the typed-CIDR rule, `perRange` driving the counts, v6 fully in as parseable literals or fully out, and «a v6-off run walks no v6 literal»); **wiring** — `scripts/panels/scanner-sources.test.mjs`, 25 executed checks against the real sources (card exists, chips are 44 dp, a click persists the switch and redraws, counts come from `sourceReport`, the total only counts enabled sources, the empty case is a loud red line, the text watcher recomputes, both switch reads reach `ScanOptions`, the gate is switch-AND-probe, the force flag is cleared, all four verdicts exist and the switch outranks the probe, all 9 new strings in en + fa with matching placeholders). `npm test` 76/76. NOT verified: no phone and no JDK in this sandbox — the Kotlin half is compiled and run by CI, not here; and whether a specific Iranian carrier offers v6 at all is a property of that line, not of the app.)*
- **Panel 6.67.5 — «پروکسی‌های خروجی (VIP)»: the outbound relay list is now visible, measurable and pinnable.** The panel could already route traffic through a socks5/http relay (`settings.proxyIps`), but the owner could not see *which* relays exist, *how fast* each one is, or *which one* a connection will actually use — and the worker silently fell through to the next relay whenever one was dead. Four things changed, each one a real behaviour and not a label: **(1) ★ preferred relay** — new setting `proxyVip`, tried first on every fresh connection. A star is only stored when the address is really in the list (a stale star pointing at a removed relay is dropped on read, otherwise the worker would «prefer» something it cannot dial and fall through every time). **(2) «تعویض خودکار رلهٔ خراب» switch** — new setting `proxyAutoSwap`. It defaults to ON (the historical fallback), but OFF now means *exactly* one relay is dialled: with auto-swap off and a starred relay, `socksRelayList()` returns a one-element list, so a dead preferred relay fails loudly instead of being silently replaced — which was the whole reason to pin one. **(3) «📶 تست همه» — per-relay latency** (`POST /api/proxy-test`, owner-only, click-only because sockets cost CPU): the worker dials a real CONNECT through *each* relay to `www.cloudflare.com:443`, times it, and answers one row per relay with `ok`/`ms`/`err`, so a dead entry is visible next to the healthy ones instead of collapsing into one aggregate error. Country tags come from the same `settings.proxyCountries` cache `/api/proxy-geo` already fills — no extra geo lookup per click. A test run never writes settings. **(4) «🐚 دستور ساخت رله»** — a copy-paste command that builds the relay on a VPS the owner controls (`apt install -y microsocks`, a random port/user/password, a `ufw` line limiting the port to Cloudflare ranges, and the final `socks5://…` line to paste back into the list). It uses a normal distro package on purpose: no fetched binary, no GitHub release URL, nothing to trust. **Where the screenshot's ideas were NOT copied:** the rival card's four Chinese vendor names are not contacted, and nothing is dialled automatically on page load. *(Verified: `scripts/panels/proxy-vip.test.mjs`, 33 executed checks — server half against the real worker with a fake KV and an injected socket layer (401 anonymous, empty list is not an error, star in/out of list, auto-swap on/off semantics incl. «off + star = one relay only», refused relay reported per-row while the healthy rows still return, cached country tags ride along, ms is a real measurement, a run never writes settings), page half in jsdom with a fetch mock (one row per relay, flags, ★ on the starred row only, ☆ click writes `proxyVip`, switch click writes `proxyAutoSwap:false` and the worker really narrows to one relay, ms/✗ land in the rows, «2 از 3» summary, and the generated command carries your own port/user/password and the Cloudflare-only firewall line). `npm test` 75/75. NOT verified: a real socks5 relay and a real mobile line — no VPS was used, the socket layer and the fetch layer are both injected. Cost: measured 147 090 B gzip on the paste artifact (was 142 937), which is why the warning line moved 145 000 → 150 000 with the reason recorded in `scripts/panels/paste-artifact.test.mjs`. Walkthrough: [`docs/panel-relay-vip.md`](docs/panel-relay-vip.md).)*
- **Panel 6.67.4 — 🧪 SNI Lab: the fronting SNI pool is now measured, not guessed.** The question the pool field could never answer is «which of these actually works on MY line, right now?» — and the honest answer needs two verdicts, because they are visible from two different places. **🛰 Edge check (worker):** `sniEdgeVerdict()` fetches `https://<candidate>/cdn-cgi/trace` for each candidate — Cloudflare answers with `colo=`/`fl=` and `server: cloudflare`, a plain origin does not, and since Cloudflare 403s a TLS SNI that names a hostname it does not serve, a non-CF candidate is not a weaker choice but a dead one; the run is stored in KV (`cat_sni_lab_v1`) so the table survives a reload (`GET/POST /api/sni-lab`, owner-only, ≤12 candidates per run, garbage and the worker's own hostname dropped before any subrequest). **📶 Test from my network (browser):** a `no-cors` cross-origin fetch per candidate runs in the owner's own browser — the only vantage point that sees carrier DPI. No server-side probe can stand in for it: a 2026 measurement from a Cloudflare colo says nothing about whether an Iranian carrier resets the SNI. **💾 Save healthy** copies only the rows that passed *both* verdicts into the pool field and submits the settings form — so the lab itself never writes settings, and the same validation the manual field gets applies (valid hostname, worker host excluded, 16-entry cap). **Why this matters now:** the live research (recorded with sources in [`docs/iran-2026-notes.md`](docs/iran-2026-notes.md)) shows the working SNI set is a moving target — Iran began dropping fragmented TLS ClientHellos around 27 July 2026 (so `fragment: tlshello` is dead even with a clean SNI), non-whitelisted SNIs on allowed Cloudflare IPs were hard-capped at a **6-packet quota**, and the SNI-spoofing tricks that worked for four days died when Cloudflare put its IPs behind stateful NAT. A hand-kept list cannot track that; a measurement from the owner's line can. *(Verified: `scripts/panels/sni-lab.test.mjs` — 23 executed checks against the real worker with a fake KV: 401 anonymous, 400 empty, one row per unique candidate, CF detected from the header **and** from the trace body alone, a plain origin marked not-CF with its status, garbage/own-host never fetched, the 12-probe cap, KV round-trip, plus page checks (card markup, both languages, `no-cors`, both-verdicts save filter). `npm test` 74/74. NOT verified: the browser probe on a real Iranian carrier, and the edge check against the real Cloudflare edge — both need a live line/account. Cost: +2.9 KB gzip on the paste artifact, which is why the warning line moved 140 000 → 145 000 with the reason written down in `paste-artifact.test.mjs` (the platform cap is 3 MB, so only our own habit is being budgeted).)*
- **Persian walkthrough:** [`docs/panel-sni-lab.md`](docs/panel-sni-lab.md); the research and the IR→abroad bridge answer: [`docs/iran-2026-notes.md`](docs/iran-2026-notes.md).

### Fixed
- **App 1.10.0-beta108 / panel 6.67.3 — «when I create a link it gives this error», root-caused and fixed.** The panel built every MASTER link from the raw UUID (`subLinks(origin, masterUuid, …)`), while `/sub/<key>` has accepted the rotatable **subscription token** since 6.67.0 and deliberately rejects the UUID once one exists. The Config Builder's «⚡ build live sub» both *creates* that link and immediately `fetch`es it (`bGen`), so right after a token rotation the panel asked itself for a dead URL, got `404 not found`, and showed «the subscription is empty — no config was built» / «the response is not a config subscription: HTTP 404». **Fix:** the request handler resolves the master key once (`subKeyOf(settings, masterUuid)`) and every handed-out link uses it — `/api/settings` returns both `links` (all six formats) and `subKey` for the page's own link builder, the Telegram bot prints the live link, and `/u/<key>` + `/info/<key>` now accept only the **current** key, so a rotation really does kill every old link (before, `/u/<uuid>` kept working after a rotation and even leaked the fresh token through the info page). **Evidence, labelled:** `scripts/panels/builder-link-repro.mjs` reproduces the reported state against the real worker module (before: the rotated link 404s; after: 200 with `vless://` lines, and the old UUID link correctly stays 404); 7 new checks in `scripts/panels/secrets-tokens.test.mjs` (45 total) pin the rule — handed-out link carries the new token, that link really serves configs, all six formats follow the rotation, the info and `/u/` shapes refuse the dead UUID, and the bot never hands out the dead link; `app/src/test/java/com/cat/client/PanelSubKeyTest.kt` adds 7 JVM tests for the app half (`CloudflareWorker.subscriptionKeys` — UUID first, then a 32-hex stored credential only, never an owner password, deduped, trimmed); the browser e2e (`scripts/panels/ui-e2e.mjs`, real Chromium on workerd) clicks the real builder button and asserts the built link matches the key the panel reports and that no error note appears. **App side:** the panel smoke test and the address the app shows now try the UUID *and* the rotated token (`PanelVersionProbe.subKey` = the key that actually served configs), and the panel-status screen reads the link straight out of the panel's own `links.sub`. **NOT verified:** no live Cloudflare account and no phone were used — the rotation was reproduced locally against the worker module, and the exact error text the user saw is still unknown (no screenshot), so an install that never rotated a token may be hitting something else. Walkthrough: [`docs/panel-subkey-links.md`](docs/panel-subkey-links.md). *(Also: the paste artifact now sits at 139,986 of the 140,000 gzip warning line — the next panel feature must either shave bytes or the line must move.)*

### Added
- **App 1.10.0-beta107 — the location setting reaches the chain, and a wish that cannot be granted is said out loud, not swallowed.** The app's location picker worked on the normal path (the subscription was filtered by the country named in the tag/server) but the chain path **hardcoded `selectedCountryCode = null`**: the user chose Germany, the chain left from wherever was fastest, and the setting looked applied while doing nothing. Now: `ConnectionChainCandidate` carries a `countryCode` (read from the same text the rest of the app reads — tag/server, flags, ISO codes via `ConnectionLocationPolicy`), `ConnectionChainPlanner.plans(...)` takes `requestedExitCountryCode` and narrows **only the last configured slot** — the earlier hops are the road, not the destination, and a `Fixed` exit stays exactly as the user picked it. `ConnectionChainRuntimePlan` reports `requestedExitCountryCode`, `exitCountryCode` (where traffic really leaves) and `exitCountryMatched`, and the service logs `mihomo.chain.exit` (requested/actual/matched) plus `mihomo.chain.exit.unavailable` when the wish could not be granted. **A country wish never kills the connection** (a hard failure over a preference would be worse than the wrong exit), but it is never silent either: on a mismatch `selectedCountryCode` stays null so the live egress probe (`refreshEgressCountryInBackground`) replaces the flag with the country that is actually serving the session, and the picker — now built from `ConnectionChainPlanner.exitCountryCodes(...)` when a chain is active — warns with a toast when a code the chain cannot reach is picked (the stored choice always stays visible in the list). *(Verified: 4 new JVM tests in `ConnectionChainTunnelTest.kt` (12 total) that run the real planner — only the exit slot is narrowed, an impossible country still plans and admits the fallback, a Fixed exit outranks the wish, and `exitCountryCodes` lists only what the chain can reach; `scripts/panels/chain-exit-country.test.mjs` — 5 source-level guards on the service/activity wiring, including «the mismatch branch must not throw or bail out»; `npm test` 72/72. NOT verified on a phone: which country really serves a session is what the post-connect flag shows.)*
- **Persian walkthrough:** [`docs/chain-exit-country.md`](docs/chain-exit-country.md).

- **App 1.10.0-beta106 / panel 6.67.2 — the fragment preset is now chosen per carrier, from the phone and overridable from the panel.** The idea came out of the `UAC-SNI-Spoofer` study (its Android build carries a per-carrier profile: `mci` with a fake SNI and `unsafe` fingerprint, Irancell with `finalmaskMaxSplit=100`); nothing was copied — we already had the knob (`ByeDPI`/CIADPI with our own args), what was missing was the *decision*. `MobileCarrier.kt` reads the carrier from `TelephonyManager.networkOperator` (MCC 432 → MCI/Irancell/Rightel/TCI, anything else `other`, no signal `unknown`; `rawOperatorCode()` for logs, **no new permission** — operator codes, not subscriber identity). `DpiFragmentPreset.forCarrier()` is the built-in table and `resolve(stored, carrier, tune)` is the ladder: **manual pick → owner's panel recommendation → built-in carrier table → `default`**, with `auto` as the stored «decide for me» value. The settings card now shows «carrier: … → preset: …» above the chips (so an automatic choice is never invisible), offers a new **Automatic (carrier)** chip, and finally surfaces the **PattN** preset that has been in the enum since beta101 without ever being offered. Panel side: `GET /api/tune` (public — a fragment recommendation carries no secret, and the app asks before it has a session) returns the table as JSON for the page, `GET /api/tune?format=text` returns the same table as guarded plain text (`cat-panel-tune v1` magic line, `version=`, `carrier=preset`), and `PUT /api/tune` (owner-only) stores `sanitizeTune()`-ed choices from the new «Fragment preset recommendation for the app» card. Plain text instead of JSON is deliberate: `org.json` is a stub on the JVM, so a JSON path could not be unit-tested without a new dependency, and the magic line makes «this really is our table» provable — a login page, a captive-portal redirect or an older worker can never be mistaken for settings. Failure behaviour is designed, not accidental: a 404/HTML/timeout keeps the previous cache, an empty table never overwrites a good cache, and an unknown carrier or preset id is dropped on **both** sides so no value the app would ignore is ever stored. **Behaviour change for existing installs:** the stored default is now `auto` (was `default`), so a phone that never touched the chips follows the carrier table — tapping **Default** restores the old behaviour at any time, and `auto` never overrides a manual pick. *(Verified: `scripts/panels/tune.test.mjs` — 9 executed tests against the real worker with a fake KV (text/JSON parity, 401 for an anonymous writer, hostile values, id cross-check against the Kotlin enum); `app/src/test/java/com/cat/client/PanelTuneTest.kt` — 8 JVM tests for the parser, the ladder and the MCC/MNC map; `npm test` 67/67. NOT verified on a phone: which preset actually passes a given line is a field question — this feature makes that answer changeable without shipping an APK, it does not prove the preset.)*
- **Persian walkthrough of the same feature:** [`docs/panel-carrier-tune.md`](docs/panel-carrier-tune.md).

- **The tunnel now tells the truth about the address it dials.** A pinned hop address is what that leg is dialled at, so the connection details and the notification must report it — reporting the address inside the subscription while the socket goes to the pin is a lie that looks like a working tunnel. `connectWithConnectionChain` resolves the final hop's pin (`finalPin?.ip ?: finalCandidate.profile.server`, same for the port) and the `mihomo.chain.healthy` line now carries `pinned=<n>`, so «how many legs are pinned» is answerable from a log. Guarded by two more assertions in `scripts/panels/chain-tunnel.test.mjs`. *(JVM/CI-verified for the YAML and the planner; the readout itself is a phone observation.)*

- **The tunnel section: a scanned IP can now be a leg of a chain, and the entry slot exists.** Two things the owner asked for, both in the app (his two answers: app-side, and «keep the chain, the IP joins the tunnel»). (a) `ConnectionChainHop` gained `serverOverride` — `ip` or `ip:port` — the address that hop's *first* proxy is dialled at; the planner patches only `proxyIndex == 0`, because that is the one leg dialled from outside the hop (the device reaches hop 1's first proxy directly, every later hop's through the previous hop's last one) and patching the rest would strip the address a chained config needs for its own upstream. `MihomoProxyBlock.render` handles the `server:`/`port:` fields, the inline `- { … }` form, and **throws** rather than pretending it applied a pin. (b) The entry slot (`Before`) is alive again: `save()` used to force `before = off` and `read()` ignored it, so an entry hop could never exist; all three slots now persist, render, and accept the picker. (c) The ProxyIP scanner's «use as entry» now meets the chain instead of overwriting it: with an active chain the scanned IP is pinned onto the first configured hop and a toast names it; with the chain off the previous fronting behaviour is untouched. (d) UI: every hop row carries an `IP مسیر` chip (44 px, RTL) that opens an editor with the current address, a Clear button, validation (`IP`/`IP:port`, bracketed IPv6) and a stored-value sanity pass in `normalized()` so a corrupt pin cannot break connecting. *(Two layers of proof, labelled: `scripts/panels/chain-tunnel.test.mjs` — 7 source-level assertions that lock the wiring; and `app/src/test/java/com/cat/client/ConnectionChainTunnelTest.kt` — 8 JVM tests that run the actual Kotlin and assert the generated mihomo YAML: the pin lands on `server`/`port`, hop 2 dials through hop 1's exit, a config that carries its own `dialer-proxy` keeps the upstream address it needs, and an un-appliable pin throws. JVM/CI-verified; a phone is still the last word.)*

- **Panel 6.67.1 — the second face of Error 1101 is now caught.** A handler that finishes without returning a `Response` is a runtime error of its own («The script will never generate a response»), and the outer `try/catch` cannot see it: a catch catches throws, never `undefined`. A route branch that forgot its `return` therefore answered the raw 1101 page with no `crash_report` at all — the one case nobody can diagnose. The `fetch` wrapper now checks `res instanceof Response` and throws when it is not, so the SAME crash path answers with `panel_crash` (owner) or the neutral JSON (stranger), and `at:` names the path that misbehaved. Guarded by three assertions in `scripts/panels/cat-panel.test.mjs` (the guard exists, it runs before `return res`, and it throws inside the try block) — gated on the file's own header comment, because CI obfuscates that asset *in place* and re-runs the suite against it. Two more version pins broke the release build the same way and are now version-derived instead of hardcoded: `scripts/panels/ui-e2e.mjs` reads the panel version out of the artifact `workerd` is serving (it used to assert `/6\.67\.0/`, so every panel bump turned the browser run red with «the version is not in the page»), and the suite's own pin was updated to 6.67.1. Shipped artifacts regenerated: `dist-panel/catpanel.{min,obf,stealth}.js`, `app/src/main/assets/panels/catpanel.min.js`, `cat-panel.html`. *(workerd/unit-verified: `npm test` 50/50, plus the CI list of 14 panel suites; not re-verified on a real Cloudflare account.)*

- **Worker 6.67.0 — the owner's list: secrets that rotate, a backup that cannot leak, and two halves that admit their versions.** Nine items from the «final list», each labelled by *where* it was verified (workerd locally / CI / a real Cloudflare account / a phone):
  1. **A subscription token independent of the UUID** (`/api/sub-token`, rotate/revoke, stored as `cat:v6:settings.subToken`, 32 hex). Subscriptions then use `subKeyOf(settings, masterUuid)` = token, else the UUID; rotating kills every old link at once and revocation falls back to the UUID. *(workerd + CI: `scripts/panels/secrets-tokens.test.mjs`, 38 checks.)*
  2. **UUID rotation** (`/api/rotate-uuid`, stored as `cat:v6:uuid`, `resolveUuid` = `env.UUID` → KV → derived). Two guards refuse the rotation that would lock the owner out: `uuid_from_env` (the UUID comes from a var, so the panel cannot change it) and `set_password_first` (while the UUID *is* the password, rotating it would change the login). *(workerd + CI.)*
  3. **A JSON backup that is masked by default** (`GET /api/backup`): `chain`, `tgToken`, `ghPat`, `passwordHash`, `subToken`, the UUID, and credentials embedded in the proxy/IP lists become `***MASKED-BY-CAT-PANEL***`; the response lists what was masked and names the exact placeholder. Restore **skips** a field whose value is that placeholder, so restoring a masked backup can never wipe a live secret (`skippedMaskedFields` in the reply). `?includeSecrets=1` returns the raw values with a loud warning for a full clone. *(workerd + CI: masked-vs-raw restore both asserted in `cat-panel.test.mjs`.)*
  4. **A password is required on first sign-in, and a fresh install stops narrating its own faults.** After the first login the dashboard shows a `🔐 password` card (with the reason: the password is the UUID / comes from `PANEL_PASSWORD` / `OPEN_PANEL=true`) and a form that sets it. `diagAllowed()` no longer treats «no password set anywhere» as ownership: a passwordless install is a stranger to the crash reporter too, so the full report (message, stack, path, version) goes to nobody until a password exists or `PANEL_DIAG=1` is set explicitly. *(workerd: `hostile-env.test.mjs`, now 88 checks.)*
  5. **A diagnostics page inside the panel (owner only)** — the numbers curl would show, rendered: KV `read+write ok` / `NOT BOUND` / `FAILED: …`, the visible bindings, version, recent crash stacks, request usage, `uuidSource`, `passwordSource`, and (new) the app/panel handshake. *(workerd; the page itself is a plain fetch of `/api/diag`.)*
  6. **`?p=<password|uuid>` no longer survives in the URL.** The quick link the app opens (or an old bookmark) is turned into a session cookie and the parameter is **dropped on success and on failure** — before this, a *failed* attempt left the master UUID (or a typo'd password) in the address bar, in the browser history and in the `Referer` of everything the page loaded next. The failure case redirects once with `?stale=1`, a flag, and the login page renders a hint for it, then strips the flag from the URL. The root-level hop resolves the link before jumping to the stealth path, so the secret never travels one URL further. *(workerd: `quicklink-version.test.mjs`.)*
  7. **App ↔ panel version handshake.** The app opens the panel with `av=<its own version>` and `pv=<the panel version it ships>`; the panel only reads these for a proven owner, keeps them in `cat:v6:appseen` (write only when a version actually changes, version-shaped tokens only — junk cannot overwrite the last real report), and renders a banner with both numbers when they disagree, saying which side is older. `/api/diag` reports the same as data. *(workerd + CI: same suite.)*
  8. **A second look at raw secrets in KV and in the backup**: the backup masks what a socks5 URL hides in its user-info, the `?includeSecrets=1` reply says «this file contains passwords», the diagnostics page and the crash report both refuse to print a UUID, and the panel password banner names which source currently owns the password.
  9. `scripts/panels/secrets-tokens.test.mjs` (38 checks) and `scripts/panels/quicklink-version.test.mjs` (29 checks) join `npm test` (44 suite files) and the CI failure-report loop.

### Added
- **App 1.10.0-beta94 (item 1, app half) — the deploy/update result names the 1101 instead of guessing.** `PanelCatalog.probePanelVersion()` asks `/api/version`, the one URL that separates the two meanings of «Error 1101»: JSON back = the module loaded and ran (later failures are request failures the panel reports itself); any other answer = the code never ran (the 1101 with no report, i.e. a broken upload); no answer = not reachable yet. `waitForPanel()` retries it exactly like the old smoke test and adds `subOk` when the subscription answers too. Both result dialogs render one honest line: online + version, «the file never loaded (HTTP x)» + the edge's own first 120 characters + how to re-upload, or «no answer at all» — plus a skew warning when the live panel and the panel inside the APK differ (`bundledPanelVersion()` reads the artifact's marker line). *(Kotlin: compiled by the Android CI job; the probe logic itself is plain `HttpURLConnection` + regex.)*
- **The app's uploader cannot store a half module any more.** `cfUploadWorker` builds the multipart body as bytes and sends it with an exact `Content-Length`; it used to stream a 1.2 MB string through a writer of unknown length (chunked), so a short write could land as a Worker whose module is truncated — which answers 1101 for every request with no report of ours attached, one of the ways the two workers this flow created (`edge-*`) could fail.
- **Measured, not assumed: what the app uploads.** The APK asset is the obfuscated bundle (CI replaces `panels/catclient.worker.js` in place), ~1.25 MB at 6.67.0 (1,250,472 B measured locally, 1,247,216 B in the CI build — the obfuscator re-rolls), sent as `main_module=worker.js` + `compatibility_date 2025-03-04` + `nodejs_compat` with `UUID`/`PANEL_USER`/`PANEL_PASSWORD`/`CAT_KV` bindings. Replayed on the real Workers engine (workerd) with those exact settings it boots and answers `/api/version` 200 JSON, `/health` 200, `/panel` 200 — so the file is not the cause. The panel URL also carries `av=<app version>&pv=<bundled panel version>` so the panel can raise the same skew warning from its side. `checkPanelHealth` no longer asserts «suspended after an abuse report» as *the* meaning of 1101: it lists the possibilities while keeping the `BLOCKED` state that routes to the recovery flow.

### Fixed
- **Two 6.67.0-era edits broke the panel's own inline script, and the suite caught both.** The client JavaScript is served from inside a template literal, so (a) a stray `'` in the Persian i18n dictionary (`'n_dash:`) and (b) six `\n` escapes that the template literal collapsed into real newlines (`split('`, `join('`, the sub-token and UUID-rotation output) each produced a `SyntaxError` that `node --check` cannot see — the worker file parses, the *page* does not. `panel-integrity`, `panel-dom`, `panel-theme`, `panel-warning-render`, `cat-panel` and the jsdom button runs now fail loudly on any of them; `pw_body` gained its missing fa/en entries so `#passWarn` never renders a raw key name.

### Changed
- **Worker 6.66.9 — a stranger no longer sees the stack, and the promise is scoped honestly.** Two corrections the owner asked for, both verified:
  1. **Who gets the details is now enforced in every branch.** The full report (message + `stack` + `stackLines` + the crashed path) goes to the owner only — session cookie, `x-cat-key`, `?p=<uuid>`, or `PANEL_DIAG=1`. Everyone else gets `{"ok":false,"success":false,"error":"internal","message":"unhandled error"}`: no message, no stack, no path, no version, not even the `panel_crash` marker, and the same on the HTML routes (the neutral page). `crashReportMinimal()` — the branch where ownership cannot be determined at all — used to return a `panel_crash` body; it now answers that same generic body, and only `PANEL_DIAG=1` turns it into the full report. The one deliberate exception is a fresh install with no password anywhere (there is no owner to prove yet, and the panel path already shows the UUID to anyone who opens it) — documented and switchable with `PANEL_DIAG=0`.
  2. **The «1101 cannot happen» claim is gone.** 6.66.6+ turns *request-time exceptions* into JSON. A syntax error or truncated paste (the module never evaluates), a throw in global scope during module evaluation, a fatal runtime kill (out of memory / CPU limit → 1101/1102) and an upload Cloudflare refused all still produce the edge's page, because no code of ours runs. The README now says this in a table before anything else, and so does the comment above the catch block.
  `scripts/panels/hostile-env.test.mjs` grew to **86 checks**: owner vs stranger asserted request-by-request (including «no `stack` key at all», «no path», «no message», «no version», «not even the marker»), both `PANEL_DIAG` directions, and the minimal-report contract as a unit test.

### Added
- `wrangler.jsonc` documents that a deploy is **declarative**: the binding list of the uploaded version is exactly what the file lists, so a KV/var that exists only in the dashboard is *removed* by `wrangler deploy`. `CAT_KV` is declared there (it always was) and the new checks in `scripts/panels/wrangler-config.test.mjs` pin the binding surface: the KV name must match what the worker reads, no other binding kind (D1/R2/durable objects/…) may appear, and every declared var must be one the worker actually reads.
- README: the Workers Builds setup is now a phone-first, tap-by-tap list (☰ → Workers & Pages → the worker → Settings → Builds → Connect → GitHub → repository/branch → Deploy command → Save), with the «Desktop site» tip, the exact name-mismatch error and its one-line fix, and how to verify KV survival after a deploy (`/api/diag` → `"kv":"read+write ok"`).

### Added
- **Worker 6.66.8 — `/api/selfcheck?throw=1`: prove the 1101 handler works on YOUR Worker.** The owner asked for a version they can test rather than trust. A plain `GET /api/selfcheck` answers `{"ok":true,"version":…,"handler":"alive …"}`; `?throw=1` throws *on purpose* so the outer catch has to turn it into the JSON crash report. Verified on the real Workers engine (workerd 1.20261011.1): owner → `500` `application/json` `{error:"panel_crash", title:"Worker Exception Handled", message:"PANEL SELF-TEST: …", stack, stackLines, recent}`; a stranger asking for the same URL → `401` **before** the throw, so nobody can force a report out of someone else's panel. The route lives below the owner gate, next to `/api/diag`.

### Fixed
- **Worker 6.66.7 — the crash handler can no longer crash, and its JSON matches the shape a phone can read.** The 6.66.6 report answered a thrown `Error`, but a *hostile* thrown value (a bare string, `null`, a `Proxy` whose every property read throws, an object whose `message` getter or `toString` throws) still reached unguarded `String(err)` / `.message` reads inside the error path — i.e. the handler itself could throw and hand the edge the opaque «Error 1101» page. Every value that now reaches a log, a stack or a report goes through `safeText()` / `safeStack()` (no user `toString`, no unguarded getter, no `JSON.parse`), `maskCreds()` is throw-proof, and `request.url` is read through `safeRequestUrl()`. The owner check and the report builder are wrapped so the outcome is explicit: `true` → full report, `false` → the unchanged neutral answer, `null` (undeterminable) → `crashReportMinimal()`, which is JSON for everyone with the message/stack attached only under `PANEL_DIAG=1`. The report's shape is now `{ok:false, success:false, error:'panel_crash', title:'Worker Exception Handled', version, at, method, message, stack (string), stackLines (array), recent, hint}` with `content-type: application/json; charset=utf-8` and `cache-control: no-store`. `scripts/panels/hostile-env.test.mjs` grew to 65 checks: nine booby-trapped thrown values that must each answer a JSON 500 without anything escaping `fetch()`, plus the exact-shape contract and the no-leak assertions for a stranger. Verified on the real Workers engine (workerd) as well.

### Fixed
- **The app's «copy Worker code» button now hands over the official 3-line paste file (`catpanel.min.js`, ~474 KB) instead of the ~1.2 MB obfuscated API bundle.** The button exists for one purpose — paste it into the Cloudflare editor by hand — and a 1.2 MB string is one interrupted clipboard operation away from a truncated Worker, which answers «Error 1101» on every request (the failure mode documented in the README). The paste artifact now ships inside the APK, is read through `CloudflareWorker.builtInPasteScript()`, and passes a size+marker gate (`pasteScriptIsSane`) before anything reaches the clipboard; the big bundle stays as a *visibly announced* fallback for APKs built without the asset. The in-app API deploy deliberately keeps uploading the obfuscated bundle — the updater's own anti-1101 rule refuses the readable min, which contains plaintext `vless`/`trojan` signatures. CI copies `dist-panel/catpanel.min.js` into the APK assets right after `minify.mjs` and commits it with the other snapshots, the release-APK validation now unzips every built APK and fails if the asset is missing or under 300 KB, and `scripts/panels/paste-artifact.test.mjs` (21 checks) fails the build if the two copies ever drift apart, if the asset loses its shape (marker line, 3 lines, closing statement, version equal to the source), or if the Kotlin side stops preferring it.

### Added
- **Worker 6.66.6 — a request-time crash answers with a JSON report instead of the opaque «Error 1101» page (owner-only).** An exception inside `fetch()` used to be recorded in the isolate log and then answered with the neutral 404/login page, so the owner saw nothing at all. The outer `try/catch` now returns `500 application/json` `{ok:false, error:"panel_crash", version, at, method, message, stack[12], recent[3], hint}` — the message, the stack, the last three crashes and a hint that separates the two meanings of 1101. Who counts as the owner: a valid session cookie, `?p=<uuid>`/`x-cat-key`, the setup state (no password anywhere yet), or `PANEL_DIAG=1` for everyone (`PANEL_DIAG=0` hides it entirely). A stranger keeps the unchanged neutral answer, and the API fallback no longer echoes the raw error text to it. Tested on the real Workers engine (workerd 1.20261011.1): a deliberately thrown probe returns the report to the owner and a 404 to a stranger.
- **`/api/diag` — the owner's own health report.** Which bindings this isolate can see, whether KV really reads *and* writes right now (write → read → delete probe), `passwordSet`, the panel path, the effective `PANEL_DIAG` flag, and the recent crash stacks. It never returns the master UUID. A KV that refuses calls is reported as `FAILED: …` instead of being swallowed.

### Fixed
- The unhandled-error path for `/api/*` answered `{"error":"internal","message":"<raw exception>"}` to everyone; a stranger probing the endpoint now gets a neutral sentence (`PANEL_DIAG=1` restores the details). Guarded by `scripts/panels/hostile-env.test.mjs`.
- `env = env || {}` at the top of `fetch()`: a Worker deployed with no bindings at all (a bare paste) and a half-configured one must not throw on a missing namespace.

### Added
- **Stealth deploy artifact (`dist-panel/catpanel.stealth.js`) — the worker that sits on Cloudflare carries no plaintext panel fingerprint.** Built by `scripts/panels/stealth.mjs` on top of the obfuscator: acorn parses the source and rewrites (a) every regex literal to `new RegExp('…')`, (b) string literals / object keys / member properties / destructuring short-hands into concatenations, and (c) the `cloudflare:sockets` import specifier into `'cloudflare:' + 'sockets'`. javascript-obfuscator then rc4-encrypts the whole string table with neutral smuggled globals, and the version-marker line is deliberately absent. The first attempt still leaked `{'socks':…}`, `'clash'`, `'singbox'`, `'bypassIran'`, `'subscription-userinfo'`, `masterUuid`, `env.CAT_KV` and the marker regex — all of it is now rewritten (661 rewrite spots), and the build gate re-rolls (rc4 noise) or refuses to ship. Verified on the real Workers runtime (workerd 1.20261011.1): `/`, `/panel`, `/health`, `/api/version`, `/sub`, `/clash`, `/singbox`, `/qr.svg`, `/api/settings` 401 — plus a probe worker that calls the artifact's own `_testing.loadSockets()` and gets `connect=function`, i.e. the hidden specifier resolves. `wrangler deploy --dry-run --no-bundle`: 1198.58 KiB / gzip 618.36 KiB with `env.CAT_KV`, `env.OPEN_PANEL`, `env.OPEN_SUB`.
- `wrangler.jsonc` `main` now points at the stealth artifact; the readable `dist-panel/catpanel.min.js` is still built and committed (`deploy-worker.yml` builds both, `wrangler-config.test.mjs` asserts the pairing) so switching back is one line. `panel-update-contract.test.mjs` follows `main` to whichever builder it names.

### Notes
- The stealth artifact is **verified on workerd (the real Workers engine) and in the jsdom button-click run, not yet pasted into a live Cloudflare account**.

### Fixed
- **Worker 6.66.5 — the setup card also appears when KV exists but no password is set.** Workers Builds (and Wrangler's automatic provisioning) creates the `CAT_KV` namespace during the deploy, so the first deploy of a fresh Worker has KV *and* no password — which was exactly the state the 6.66.4 guard excluded. The owner landed back on a login form that never shows the UUID. The card (and the root redirect) is now keyed on «no password yet» alone, and it says whether KV is bound or still needs creating.
- `wrangler.jsonc` `name` must equal the dashboard Worker for Workers Builds, or the build fails with «The name in your Wrangler configuration file (X) must match the name of your Worker». Documented in the file.

### Added
- **Paste-and-go panel (Worker 6.66.4).** A file dropped into a brand-new Worker — no KV namespace, no environment variables — used to be a dead end: the panel path answered a login form saying «the default password is the panel UUID» without ever showing that UUID. The root URL meanwhile served the camouflage blog, so the person who had just pasted the file concluded it was broken. Now, while the install is unconfigured, the root redirects to the panel path and the login screen carries a setup card with the panel UUID, the subscription link, a one-tap sign-in link (`?p=<uuid>`, which the worker already supported), the KV binding steps, and a warning that nothing is stored and anyone can sign in. Binding a KV namespace as `CAT_KV` — or setting any password — closes the card and restores the previous camouflage/login behaviour byte for byte. Guarded by `scripts/panels/paste-and-go.test.mjs` (16 checks, both directions).

### Fixed
- `wrangler.jsonc` carried a field Wrangler does not define on a KV binding (`name`), which the deploy logged as «Unexpected fields found in kv_namespaces[0]». Removed; the binding is `CAT_KV` and the place where a real 32-hex namespace id goes is a commented line with the exact dashboard path to copy it from. A made-up id in an active `id` field cannot resolve and breaks the deploy, so the file documents that instead of shipping one.
- The deployed upload was 31% larger than the committed artifact: `wrangler deploy` runs the entrypoint through esbuild, which escapes every non-ASCII character (Persian text, emoji) into `\uXXXX` — 602 KiB / 139.40 KiB gzipped instead of 458 KiB / 127.39 KiB. Both deploy paths (repo workflow and Cloudflare Workers Builds) now pass `--no-bundle`, so the bytes Cloudflare stores are the bytes the tests ran against.

### Changed
- Cat Panel (Worker 6.66.3): SOCKS5 relay configs are named «🧦 n. Relay» instead of carrying the proxy `host:port`. A subscription is shared around, and the name was the last place the relay address still travelled as plaintext.
- Panel version advances to 6.66.3 so a deployed panel can discover the update.

### Fixed
- An unknown or deleted `relay:<id>` no longer falls back to connecting directly with no proxy (fail-open). The worker now closes the connection with code `1008 relay unavailable` and records a `relay` error, so a broken relay fails visibly instead of silently exposing the client's own IP to the destination.
- Deleting a saved proxy therefore disables the configs that pointed at it — they stop working instead of quietly becoming unproxied connections. Documented in the README and in the panel's SOCKS5 tab.

## [1.10.0-beta94] — 2026-10-13

### Added
- **A live test on a real Cloudflare account, and its raw output kept as documentation.** One throwaway Worker (`catpanel-test`) and its own KV namespace ran four deployments end to end — the minified file via `wrangler deploy --no-bundle` (17/17 checks, panel open), the same file through wrangler's own bundler (12/12, locked), the obfuscated artifact the app uploads (12/12), and the app's **own** upload path, a multipart `PUT /accounts/…/workers/scripts/<name>` with the same builder `CloudflareWorker.cfUploadWorker` uses (12/12) — with `wrangler tail` attached throughout. Every check that matters passed: `/health`, `/api/version` reporting `6.67.0`, KV `read+write ok`, `/api/selfcheck?throw=1` answering a JSON `panel_crash` with a stack for the owner and a bare 401 for a stranger, `/api/backup` masking `passwordHash`/`uuid`, and `/sub/<uuid>` serving real configs. **No edge 1101 page appeared in any response and none in the tail.** Both files were deleted again by the same run and the deletions verified through the API (`workers left: (none)`, `KV left: (none)`). Raw output: `docs/cf-live-test-6.67.0.md`, machine record: `cf-live-results.md`.
- **The numbers the app had been guessing at are now measured.** A brand-new `workers.dev` route kept serving the edge's own 404 page for **13 s** in one run and most of a minute in another before the Worker took over; the password written to KV took **~66 s** to close the panel on the edge serving the checks (one run even caught the same panel answering `open` from colo MCI while BNA had already closed — KV is eventually consistent across POPs, and each isolate caches its own read).

### Fixed
- **The app no longer tells you a fresh upload is broken while it is still coming up.** `waitForPanel()` gave up after 5 × 2.5 s and then rendered «our code never ran — the file did not load … paste the 3-line file by hand», which is the one message that must never be wrong: it sent users to fix an upload that was fine. `PanelVersionProbe` now keeps three states apart — `routeNotLiveYet` (the edge's own 404 page: the host resolves but no Worker answers on it yet; the panel always answers JSON, so an HTML body is never us), `scriptNeverLoaded` (any other non-JSON edge answer: the real 1101 that has no report, which the hand-paste advice was written for) and `unreachable` (nothing answered) — and the wait budget follows the measurement (9 × 4 s) while still returning the instant the panel answers, so a healthy panel never waits longer than before. Both locales carry the new pending message with the status code and the edge's own first 120 characters. `scripts/panels/route-pending.test.mjs` locks it in, including the ORDER of the two branches in `panelStatusLine`: swapping them makes the test fail with the sentence it protects.
- **Two silent-death bugs in the live test itself, worth recording because they cost the most time.** A helper read a `const` (the subdomain call's result) three lines before it was initialised, so stage C died with a `ReferenceError` that `node --check` cannot see while `continue-on-error` reported the step as **success**; and `if git push … | tail -5` tested the exit status of `tail`, so the publish step printed a cheerful «published» and exited 0 while nothing reached the branch. The publish is now a Contents API write first (readable refusals) with the worktree as fallback, and the whole transcript leaves the run as annotations — the raw job log and every artifact live behind a blob host that the owner's tooling cannot reach.
- **Push protection was rejecting every publish, for a shape, not a secret.** GitHub's secret scanning refused three pushes of the results file with «SECRET DETECTED IN CONTENT — Cloudflare User API Token» (409 on the Contents API too, naming the line), because a live panel response contained a random 43-character hex string that looks exactly like a Cloudflare token. Everything that leaves a run now goes through `scrub()`: the exact test credentials are replaced wherever they appear and any 40+ character base64url/base64 run becomes `<redacted N chars>`; status codes, byte counts, the check tables, UUIDs, md5s and the vless sample links are untouched. Verified by running the scrubber over the recorded output of the previous run: it redacted exactly the five occurrences of that one string and nothing else.

## [1.10.0-beta93] — 2026-10-10

### Added
- Aether builder adds a separate WireGuard-over-MASQUE (new Gool over HTTP/2) link while keeping classic Gool (WireGuard-in-WireGuard) available.
- Clean-IP import guidance now covers plain WhiteDNS Scanner exports; the panel already accepts raw IP lists and also preserves optional verified ports and country tags.
- The Builder offers four optional, per-link BlueKnight v5.2.7 firewall profiles (MCI ECH, MCI IPv6, MCI IPv6 + F&F, and Irancell F&F) with an editable entry IP; selections do not change saved panel settings.
- Clean-IP scanner results are now a sortable table: one column each for address, country, ping, jitter and download speed, and tapping a column header re-sorts the whole list (speed high-to-low, everything else low-to-high; rows missing that value sink to the bottom).
- Clean-IP scanner multi-select: every row carries a checkbox, with «all / verified / none» chips and a live «n of m selected» counter. «Copy selected» puts `ip:port#CC` lines on the clipboard for pasting into Panel → Tools → Import scan results, and «send selected to panel» pushes exactly the ticked rows instead of the automatic top 60 (still only TLS-verified ones).
- Cat Panel «Cat Glass» skins (Worker 6.65): six selectable looks — Aurora (default), Nebula, Ocean, Ember, Forest and Steel — switched live from a picker in the sidebar and the mobile drawer. Every skin is a handful of CSS variables, and the wallpapers are layered CSS gradients, so the panel stays a single self-contained file with no image assets, no web fonts and no extra request. The choice is applied immediately, stored in a cookie for KV-less panels and saved to panel settings when KV exists, so the next load is server-rendered with no colour flash. The skin is cosmetic only: links, configs and subscriptions are untouched, and an unknown id falls back to the default. Design notes and the no-copy licensing rationale live in `docs/panel-themes.md`.
- Cloud tab: an explicitly opt-in installer for the third-party Cloudflare Worker shown in the TechNamooz video, pinned to one immutable upstream commit and verified by exact size and SHA-256 before any Cloudflare resource is created. It generates a random UUID, subscription path and KV namespace, refuses to overwrite an existing Worker name, and shows an explicit warning that the minified external bundle is unlicensed and unaudited, that hash-pinning is not a safety audit, and that no anti-ban or AI-access guarantee is made. The catalogue row also points back to the built-in Cat Panel controls.

### Changed
- Aether HTTP/2 links use PattNG's supported lowercase `fingerprint` key and native Aether `fragment` parameters; the classic `protocol=gool` link remains explicit and separate.
- BlueKnight F&F profiles emit the exact Xray-compatible `fm`/`cs` and Xray JSON `streamSettings.finalmask` values, keep the old Fragment outbound from stacking, and reject incompatible Clash/sing-box exports instead of silently dropping the profile.
- BPB-style clean-IP feed injection now defaults ON for new panels: up to 8 free feed IPs are appended after the owner's saved IPs in generated subscriptions, without being saved into the manual list. Legacy saved-off defaults are migrated once to ON unless the latest recorded `repo-auto` action was an explicit OFF; feed IPs are not represented as tested on the owner's network.
- Scanner-result paste preserves country tags and scan-pinned ports. Cat Client now formats scanned IPv6 entries as `[address]:port#CC`, so the panel can keep the verified port and country.
- Scanner results list shows up to 40 rows (was 24) — with per-row selection the old cap hid most of a scan.
- Panel UI refresh, written from scratch: glass surfaces with backdrop blur, translucent table rows and inputs, pill-shaped buttons, gradient numerals and accent rails on the dashboard stat cards, a gradient-hairline hero card, a restyled nav rail with an active indicator, and a rounded «wallpaper window» slot on the sidebar's inner edge. Browsers without `backdrop-filter` get opaque surfaces, and `prefers-reduced-motion` stops every animation.
- Panel Worker version advances to 6.66.2 so deployed panels can discover the update.
- Panel «data-display» pass (Worker 6.66.0), shaped against a public UI-pattern library (page header + toolbar, stat card with a trend pill, data table with a toolbar, empty state): view headers got a hairline divider; stat cards got a pill-shaped trend line, tabular numerals and an accent rail that matches each card's own colour; tables got card-shaped rows with rounded ends, zebra banding, a stronger hover with a violet inset rail and quieter uppercase headers (larger letter-spacing, bottom rule); the empty state got a glass icon bubble and a readable caption (both lines used to inherit the 40px icon size) inside a dashed frame; and status chips got a matching coloured dot. CSS only — no fonts, images or extra requests.

### Fixed
- IPv6 results now actually appear. Candidates are derived from the IPv4 pool through Cloudflare's dual-stack mapping (104.16.132.229 → `2606:4700::6810:84e5`, same address in `2a06:98c0::`) and from the /48 blocks that really answer; the old walk drew random addresses out of the whole `2606:4700::/32`, a 2^96 space where nearly every draw is dark — which is why v6 rows were always empty. The reachability probe also tries 443 and 80 on four hosts before giving up.
- Manual «add a single IP» accepts `ip:port`, `[v6]:port`, a bare v6 literal and host names. It used to strip only the square brackets, so any `ip:port` input kept its colon and the TCP connect failed on a bogus host — the box looked broken.
- Manual add now reports why an address failed: TCP did not open on that port, or TCP opened but no valid TLS answer came back for the chosen SNI (the address is still listed as TCP-only, with a badge, and is never sent to the panel).
- **The free clean-IP library no longer overtakes the owner's own addresses.** Library (repo-feed) IPs are pinned to `:443`, and the «pinned entries first» pass hoisted them ahead of the saved list — so on any panel with a populated feed cache the eight library addresses led the subscription and the owner's own IPs fell behind them. Pinned library entries now skip that pass and are picked up by the 443 wave in their normal position: still on `:443` only, still behind the owner's list, and `?norepo=1` still drops them.
- **Plain-port configs (80 / 8080) are back for normal-sized panels.** The subscription walk gave every port its own wave but let the first wave (443) consume the whole entry limit, so from about eight addresses onward the non-TLS configs silently disappeared — only panels with a handful of IPs ever saw them. Each wave now gets a fair share of the limit, and each wave starts where the previous one stopped, so the limit spreads across *different* addresses instead of repeating the same few on every port; address diversity is unchanged (12+ distinct addresses in a 48-entry sub) and the owner's own IPs still lead.
- A scan with no IPv6 now says so: the status line adds a hint to switch on «🌐 Force IPv6» instead of silently skipping v6.
- The Cloudflare deploy workflow now builds the exact entrypoint configured in `wrangler.jsonc` and verifies the live `/api/version`. Previously it obfuscated the readable source in place while Wrangler deployed the separate committed snapshot, and a stale snapshot could pass the generic `/health` check.
- The 1101 help card now describes the documented runtime-exception meaning and directs owners to Worker logs; it no longer labels every 1101 a ban or suggests switching accounts/subdomains.

### Changed / Security
- **Cat Deploy Bot (breaking):** `/deploy` now requires a stable `PANEL_UUID` Worker Secret. The bot copies that value to the panel Worker as the compatible `UUID` binding on every deploy and never mints a random UUID at deploy time, so re-deploying the bot can no longer silently rotate the panel secret and break every existing `/sub/<uuid>` link. If the secret is missing or invalid, the bot stops with a specific setup checklist before any Cloudflare or Telegram call. Bot version advances to 2.2.0; see `docs/deploy-bot.md` for generating the UUID once.

### Diagnostics
- User-save and subscription-preview errors now include the response Content-Type and Cloudflare `CF-Ray` when available. Raw response bodies remain hidden; this adds evidence for troubleshooting but does not resolve an HTTP 500.

### Tests
- Cover feed auto-on defaults and explicit opt-out, country-tagged scanner paste, IPv6 scan entries, safe HTTP error diagnostics, 1101 help copy, and deploy artifact/version verification.
- Add deploy-bot coverage for the `PANEL_UUID` gate (missing/invalid blocks every Cloudflare call), stable UUID reuse across updates, and legacy panels migrated to the pinned secret with a one-time subscription-link warning.
- Add Kotlin unit coverage for the third-party installer's pin/hash verification, worker-name and password validation, and the normal Xray subscription URL.
- Add panel regressions for the ordering traps behind both: a seeded feed cache (no network) asserting that the owner's IPs lead, the library IPs still appear on `:443` behind them, and `?norepo=1` still excludes them; and
- Add a panel regression for the shared entry limit: a 30-address panel must still emit `:80` and `:8080` entries, keep at least 12 distinct addresses, and stay inside the limit — the case that used to produce a 443-only subscription. The «manual IP leads the sub» check now compares positions in the emitted *address* order instead of raw text offsets, because a single default address may legitimately fall outside the window (and raw text also matched SNI values).
- Add `IpScannerIpv6Test` (Kotlin unit): the v4 → v6 mapping on both Cloudflare blocks, zero-padded hextets, derived addresses that really parse as IPv6, every declared v6 subnet being /48 or tighter, and each shape the manual box must accept (`ip`, `ip:port`, `[v6]:port`, bare v6, host:port) or reject (blank, non-numeric port).
- Add `scripts/panels/panel-theme.test.mjs` (wired into `npm test`): the inline stylesheet parses, all six skins are declared, the picker applies a skin live, writes the `catTheme` cookie, `PUT`s `uiTheme` to `/api/settings`, closes on backdrop/Esc, and the saved skin is server-rendered on the next load; an unknown skin id falls back to the default.
- Add worker regression coverage for all four firewall presets, exact VLESS/Trojan URI and Xray JSON values, no Fragment stacking, incompatible Clash rejection, and no settings persistence; extend Builder DOM checks for preset/IP wiring and saved-setting isolation.

## [1.10.0-beta92] — 2026-10-10

### Fixed
- Subscriptions no longer come back blank when the owner has no saved addresses and both default/worker-host switches are off: built-in addresses and the worker hostname are used as a render-only fallback, without changing saved settings.
- The config builder now reports HTTP/request failures and empty or malformed subscription responses instead of misdiagnosing every failure as «no clean IPs».
- The empty-IP hint distinguishes built-in fallback from repository feeds: clean-IP feed auto-append remains opt-in and fetched entries are not silently persisted into the owner's IP list.
- New-user save failures now show the HTTP status and server error detail (with UUIDs and URLs redacted) rather than a generic «error» toast. If the create succeeds but the follow-up user-list refresh fails, the panel says the user was saved and reports the refresh error separately.

### Tests
- Add worker regression coverage for empty-list fallback/non-persistence and the screenshot's exact new-user values; extend DOM tests for POST failure, post-save refresh failure, and successful/empty/failed subscription previews.

See [docs/release-notes-v1.10.0-beta92.md](docs/release-notes-v1.10.0-beta92.md).

## [1.10.0-beta91] — 2026-10-09

### Added
- Scanner: test Google, YouTube, Play Store, Telegram, WhatsApp and Instagram over the device's current network/VPN tunnel; show HTTP status, latency and separate DNS/TLS/timeout/server/rate-limit outcomes.
- Optional, user-initiated sharing of a redacted diagnostic report. Results remain on-device unless the user shares them; the report excludes IPs, UUIDs, subscription links, configs and credentials.
- Preserve the existing ChatGPT, Claude, Gemini API/Web and AI Studio checks, with clearer wording that an HTTP response alone does not prove the service is fully usable.

### Limits
- An endpoint response is not proof that every page, login, API or app feature works. This is a connectivity diagnostic, not a new transport or a guarantee of access.

See [docs/release-notes-v1.10.0-beta91.md](docs/release-notes-v1.10.0-beta91.md).

## [1.10.0-beta2] — 2026-10-01

### Added
- Network Cognitive Engine (phase A): per-endpoint × network observation history (median/p95/jitter/success/trend/confidence), failure forensics classes, adaptive probing intervals, multi-objective ranking of the clean-IP pool, anomaly-driven zero-downtime failover (verify standby twice → promote → reconnect) with a "Self-healing" toggle, and engine observability in the Scanner tab.
- Public proxy scanner (Scanner tab): collects candidates from public lists (monosans, proxifly), pasted IPs/`IP:Port`/CIDR ranges × port set; real SOCKS5 / SOCKS4 / HTTP CONNECT handshake probes with thread + timeout budget; country flags, protocol/country filters, copy / TXT / JSON export; one-tap import of healthy SOCKS5 proxies as configs.
- Theme presets (Lavender, Aurora, Ember, Midnight, Lime, Pink, Amber, Mono) applied to the whole app, including Material widgets and dialogs via per-preset theme overlays.
- "Vibrate on connect" toggle (Settings → Appearance).
- Country-aware self-healing: failover and pool replacements stay in the active (or locked) country; pool grouped by location with country-lock chips.
- Repository hygiene: `SECURITY.md`, `CONTRIBUTING.md`, `CODE_OF_CONDUCT.md`, `.editorconfig`, Dependabot, panel test workflow, Dockerfile for reproducible builds.

### Changed
- Home screen rebuilt to match the ZedSecure layout (hero blob, state label, FAB cluster, traffic tiles, dock) in both connected and disconnected states; Map and Speed Test pages.
- Servers screen, add-server sheet and Settings restyled (ZedSecure-like).

### Fixed
- Second FAB (Speed Test) clipped on the Home screen.
- RTL issues: round button jumping, dock label truncation, location pill shown while disconnected.

See [docs/release-notes-v1.10.0-beta2.md](docs/release-notes-v1.10.0-beta2.md).

## [1.10.0-beta1] — 2026-09

### Added
- Panel **v6.4**: lean rewrite (no KV traffic metering, no server-side scan), Zeus-style dashboard, users with expiry, `/sub` `/clash` `/singbox` `/xray` links, fixed-exit **chain** (SOCKS5/HTTP), country tags + preferred exit country with fallback groups, routing toggles (bypass Iran / block ads), opt-in Fragment / ALPN / cipher suites, **Telegram bot** for management.
- In-app setup wizard: Cloudflare token → deploy Worker + KV → import subscription → scan clean IPs.
- Scanner: real IPv6 probing, dual-stack scan/apply, hostnames, send results to the panel with country tags.
- Deploy-to-Cloudflare button and `wrangler.jsonc`.

See [docs/release-notes-v1.10.0-beta1.md](docs/release-notes-v1.10.0-beta1.md).

## Older releases

1.1.0 → 1.9.51: see the per-version notes in [`docs/`](docs/).

[Unreleased]: https://github.com/mazodimobinhost-creator/cat-client/compare/v1.10.0-beta92...HEAD
[1.10.0-beta92]: https://github.com/mazodimobinhost-creator/cat-client/compare/v1.10.0-beta91...v1.10.0-beta92
[1.10.0-beta91]: https://github.com/mazodimobinhost-creator/cat-client/compare/v1.10.0-beta90...v1.10.0-beta91
[1.10.0-beta2]: https://github.com/mazodimobinhost-creator/cat-client/releases/tag/v1.10.0-beta2
[1.10.0-beta1]: https://github.com/mazodimobinhost-creator/cat-client/releases/tag/v1.10.0-beta1
