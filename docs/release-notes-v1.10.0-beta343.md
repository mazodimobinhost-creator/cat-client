# Cat Client v1.10.0-beta343 (Panel 6.98.6)

## Panel updates itself — no token prompt

After the panel is created, Cloudflare token is never asked again.

- If `CF_API_TOKEN` is bound on the Worker (normal Cat Client install), the panel applies GitHub Latest on the 12h cron and when you open the panel.
- Opening the app updates every known panel in the background with the token saved on the phone (and re-binds it on the Worker).
- The in-panel ⚡ button no longer shows a token dialog.

App **410** / **1.10.0-beta343** · Panel **6.98.6**.
