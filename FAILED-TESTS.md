# Android failure report (11b0da6)


## files with compile errors
## log tail
### panel-tests.log
  ✓ the JVM tests for the policy ship in the unit-test source set
  ✓ all 5 watchdog strings exist in English and Persian
  ✓ …with matching placeholders in both languages
  ✓ the policy tests cover the anti-flap rules (one failure is noise, one success resets)

orbot engine: 53 passed, 0 FAILED
(node:3418) [MODULE_TYPELESS_PACKAGE_JSON] Warning: Module type of file:///home/runner/work/cat-client/cat-client/app/src/main/assets/panels/catclient.worker.js is not specified and it doesn't parse as CommonJS.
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
(node:3431) [MODULE_TYPELESS_PACKAGE_JSON] Warning: Module type of file:///home/runner/work/cat-client/cat-client/app/src/main/assets/panels/catclient.worker.js is not specified and it doesn't parse as CommonJS.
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
(node:3446) [MODULE_TYPELESS_PACKAGE_JSON] Warning: Module type of file:///home/runner/work/cat-client/cat-client/app/src/main/assets/panels/catclient.worker.js is not specified and it doesn't parse as CommonJS.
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
✓ /api/version reports needsUser=true for the default admin identity
(node:3643) [MODULE_TYPELESS_PACKAGE_JSON] Warning: Module type of file:///home/runner/work/cat-client/cat-client/app/src/main/assets/panels/catclient.worker.js is not specified and it doesn't parse as CommonJS.
Reparsing as ES module because module syntax was detected. This incurs a performance overhead.
To eliminate this warning, add "type": "module" to /home/runner/work/cat-client/cat-client/package.json.
(Use `node --trace-warnings ...` to show where the warning was created)
✓ no KV → another isolate does NOT see the added IP
✓ panel page carries the storage warning banner
✓ banner text exists in Persian and English
✓ empty-subscription explanation ships in both languages
✓ builder view carries the empty-subscription container
✓ KV bound → persisted:true
✓ KV bound → the IP is in the stored list
✓ KV bound → a fresh isolate sees the IP
✓ KV bound → the IP reaches the subscription
✓ KV bound → /api/version reports kv:true
✓ PANEL_USER set → /api/version reports needsUser:true
✓ password-only login is rejected on a username-protected panel (the app bug)
✓ username+password login succeeds
KV PERSISTENCE TESTS PASSED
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
(node:3662) [MODULE_TYPELESS_PACKAGE_JSON] Warning: Module type of file:///home/runner/work/cat-client/cat-client/app/src/main/assets/panels/catclient.worker.js is not specified and it doesn't parse as CommonJS.
Reparsing as ES module because module syntax was detected. This incurs a performance overhead.
To eliminate this warning, add "type": "module" to /home/runner/work/cat-client/cat-client/package.json.
(Use `node --trace-warnings ...` to show where the warning was created)
✓ owner view lists the report and per operator × engine stats
✓ owner can clear reports
✓ daily cap → 429 without a write
✓ panel page has the reports section + loader
✓ section text exists in Persian and English

app report: all passed
artifact: /home/runner/work/cat-client/cat-client/app/src/main/assets/panels/catclient.worker.js (972608 bytes)
  ✓ PanelUpdate.kt still defines PANEL_VERSION_MARKER
  ✓ deploy-bot still reads the marker with a regex literal
  ✓ wizard still builds its marker regex as «marker + \s*=\s*'([^']+)'»
  ✓ app (PanelUpdate.kt) finds a version in the shipped artifact
  ✓ deploy-bot finds a version in the shipped artifact
  ✓ wizard finds a version in the shipped artifact
  ✓ all consumers agree on one version
  ✓ /api/version of the artifact reports panel=cat-panel (what deployedVersion() requires)
  ✓ marker equals the version the running artifact reports
  ✓ the panel's own update-check reads the shipped artifact's version line
  ✓ marker is the very first line (survives a truncated download)
  ✓ artifact passes PanelUpdate's module check (contains «export default»)
  ✓ normal minified artifact stays below 1048 K characters
  ✓ PanelUpdate has isDowngrade()
  ✓ PanelUpdate gates the repository fallback (acceptRepositoryFallback)
  ✓ PanelUpdate no longer treats source readability as an Error 1101 detector
  ✓ CloudflareWorker.updateBuiltIn refuses a downgrade
  ✓ MainActivity has the shared blockPanelDowngrade() built on isDowngrade
  ✓ «Update panel» dialog blocks a downgrade before anything else
  ✓ «Manage panel» dialog blocks a downgrade before copying/uploading
  ✓ «Manage panel» no longer calls an OLDER source an update (was `newest.version != deployed`)
  ✓ Wrangler configured entrypoint is one of the two built deploy artifacts
  ✓ deploy workflow builds the current source into Wrangler’s actual entrypoint
  ✓ deploy workflow checks live /api/version against the source marker

PANEL UPDATE CONTRACT PASSED
✓ syntax check passed
✓ panel reports its own version
✓ newer release asset: update-check → latest is the newer version
✓ newer release asset: update-download serves it
✓ release down, older snapshot: never reported as an update (latest clamps to current)
✓ release down, older snapshot: update-download refuses to serve the older source (409)
✓ older release asset: latest clamps to current → UI shows «up to date»
✓ older release asset: download refused
✓ same version: latest === current
✓ same version: re-download allowed
✓ unmarked sources: update-check → 502 (cannot tell)
✓ unmarked sources: update-download → 502
✓ release unmarked, newer snapshot: snapshot used as the fallback
✓ release is blocked 6.69.12, valid snapshot: blocked 6.69.12 skipped, snapshot used
✓ first source is the release asset
✓ the committed OBFUSCATED snapshot is the fallback
✓ the READABLE worker path is never requested (anti-1101)
✓ no raw `main` / jsDelivr @latest worker fetch
✓ anonymous update-check → 401, no network
✓ anonymous update-download → 401, no network
✓ prerelease asset discovered when /releases/latest is older
✓ update-check reports directReady=true when CF_API_TOKEN is bound
✓ update-apply updates worker in-place without asking for token
✓ update-apply preserves UUID, CAT_KV, D1, CF_ACCOUNT_ID, CF_WORKER_NAME and keep_secrets
✓ self-update adds DATA_PLANE_ENABLED=true when the Worker never had it
✓ self-update keeps an owner-set DATA_PLANE_ENABLED=false (exactly one binding)
✓ confirmed «turn tunnels on» forces DATA_PLANE_ENABLED=true (exactly one binding)
✓ region GET: default «off», region lists, live colo from Cloudflare trace, cf-placement header parsed
✓ region POST without confirm → 400, nothing uploaded
✓ unknown region → 400, nothing uploaded
✓ region POST re-uploads with placement.region (bindings + secrets kept)
✓ region GET now reports the saved region
✓ a later self-update keeps the region
✓ Smart → placement.mode = smart
✓ Azure region accepted
✓ Default → no placement key at all
✓ …and the next self-update does not add one back
✓ a region set in the Cloudflare dashboard survives the self-update
✓ dashboard Smart survives the self-update
✓ region API is owner-only
(node:3690) [MODULE_TYPELESS_PACKAGE_JSON] Warning: Module type of file:///home/runner/work/cat-client/cat-client/app/src/main/assets/panels/catclient.worker.js is not specified and it doesn't parse as CommonJS.
Reparsing as ES module because module syntax was detected. This incurs a performance overhead.
To eliminate this warning, add "type": "module" to /home/runner/work/cat-client/cat-client/package.json.
(Use `node --trace-warnings ...` to show where the warning was created)
✓ update-apply click does not prompt for a Cloudflare token
✗ page-open auto-apply uses bound creds only
✗ cronPanelAutoUpdate is on the 12h schedule
✓ cron auto-update uploads when CF_API_TOKEN is bound and Latest is newer
✓ cron does not re-upload the same Latest version
✓ cron does not upload without a bound token

PANEL SELF-UPDATE TESTS FAILED (2)
