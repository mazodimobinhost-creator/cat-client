# Cat Client v1.10.0-beta342 (Panel 6.98.5)

## Test this line → matching sub

The panel already had port tests, a browser IP scan, and ping — but you still had to pick CDN/carrier links by hand. Now one tap measures **this browser’s line** and delivers **one** subscription built from those results.

- User portal and admin Tools: «Test line and build sub».
- Probe stays in the browser (VPN off). The worker cannot see the SIM (`/api/self` / colo / scan-ops ASN are not used as the answer).
- Matching sub reuses existing flags: `?dial=` `?fam=` `?op=` `?fw=` `ports=` `addr=`.
- `?dial=1` only when the host is `*.pages.dev` and a TLS port actually opened. Not applied to Shadowsocks or plain ports.
- Empty `fam` does not inject IPv6; `fam=dual` / `fam=v6` only when those families connected.

App **409** / **1.10.0-beta342** · Panel **6.98.5**.
