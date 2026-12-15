### npm test failure excerpt
```
#   diff: 'simple'
# }
# Node.js v22.23.5
# Subtest: scripts/panels/paste-artifact.test.mjs
not ok 56 - scripts/panels/paste-artifact.test.mjs
  ---
  duration_ms: 110.685381
  type: 'test'
  location: '/home/runner/work/cat-client/cat-client/scripts/panels/paste-artifact.test.mjs:1:1'
  failureType: 'testCodeFailure'
  exitCode: 1
  signal: ~
  error: 'test failed'
  code: 'ERR_TEST_FAILURE'
  ...
# Not implemented: Window's scrollTo() method
# (node:3238) [MODULE_TYPELESS_PACKAGE_JSON] Warning: Module type of file:///home/runner/work/cat-client/cat-client/app/src/main/assets/panels/catclient.worker.js is not specified and it doesn't parse as CommonJS.
# Reparsing as ES module because module syntax was detected. This incurs a performance overhead.
# To eliminate this warning, add "type": "module" to /home/runner/work/cat-client/cat-client/package.json.
# (Use `node --trace-warnings ...` to show where the warning was created)
# ✓ page script runs without errors
```
PASS cat-panel
PASS ccq
PASS ech
PASS panel-dom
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
FAIL paste-artifact
```

Paste artifact — the file the clipboard is supposed to carry

  ✓ the APK asset exists
  ✓ …and is byte-identical to dist-panel/catpanel.min.js (CI regenerates both)
  ✓ …and the two copies are not accidentally the same file
  ✓ 3 lines (marker · paste instruction · the whole code)
  ✓ line 1 is the version marker
  ✓ the code ends with a closing statement, not mid-token
  ✓ the asset declares the same version as the worker source
  ✓ raw size is in the paste range (300–1048 KB)
  ✗ gzip stays under the 305 KB regression budget  → 305009
  ✓ UTF-8 round-trips without losing a character
  ✓ import("cloudflare:sockets") stays a literal string argument for workerd
  ✓ CloudflareWorker points the paste asset at panels/catpanel.min.js
  ✓ …and reads it with a size+marker gate before anything is copied
  ✓ the copy button uses the paste artifact
  ✓ …with the big bundle only as a fallback
  ✓ …and the fallback is announced, not silent
  ✓ …and that function was actually found in the source
  ✓ the in-app API deploy uses the normal minified Worker asset
  ✓ the Android build copies the freshly built min into the APK assets
  ✓ …and commits it with the other snapshots
  ✓ the packaged APK is checked: the asset must be there and whole
  ✓ …and the deploy asset replaces the APK worker after minification

paste artifact: 21 passed, 1 FAILED
node:internal/modules/run_main:123
    triggerUncaughtException(
    ^

AssertionError [ERR_ASSERTION]: 1 checks failed

1 !== 0

    at file:///home/runner/work/cat-client/cat-client/scripts/panels/paste-artifact.test.mjs:206:8
    at ModuleJob.run (node:internal/modules/esm/module_job:343:25)
    at async onImport.tracePromise.__proto__ (node:internal/modules/esm/loader:681:26)
    at async asyncRunEntryPointWithESMLoader (node:internal/modules/run_main:117:5) {
  generatedMessage: false,
  code: 'ERR_ASSERTION',
  actual: 1,
  expected: 0,
  operator: 'strictEqual',
  diff: 'simple'
}

Node.js v22.23.5
```
PASS secrets-tokens
PASS quicklink-version
PASS chain-tunnel
PASS sni-lab
PASS builder-link-repro
PASS devcop-parity
PASS bestping-custom
