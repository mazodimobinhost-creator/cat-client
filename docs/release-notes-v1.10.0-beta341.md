# Cat Client v1.10.0-beta341 (Panel 6.98.4)

## DialMode — pages.dev without a custom domain

Zeus Panel exposes DialMode for ArasClient/PattNG. Cat implements the same idea with its own LocalSniSpoofProxy (no Zeus code).

- `?dial=1` — TLS-only configs tagged `🎭 Dial`, SNI = Host (Cloudflare 403s a mismatch).
- Cat Client, for `*.pages.dev` and `🎭 Dial` remarks, sends a decoy ClientHello (`chatgpt.com`) then the real pages.dev handshake.
- Not applied to Shadowsocks or plain (non-TLS) ports.

## Dual-stack IPv4 + IPv6

Some operators only have IPv6. The panel list was IPv4-first and the v6 tail was dropped by the entry limit.

- Default mixed and `?fam=dual` inject IPv6 when missing and interleave families.
- Config builder: IPv4+IPv6 dual button.
- MCI / Irancell pool placeholders accept IPv6.

App **408** / **1.10.0-beta341** · Panel **6.98.4**.
