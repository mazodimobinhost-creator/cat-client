package com.cat.client

/**
 * Aether 2.5.0 knobs (CluvexStudio, 2026-12-12). Cat's locked native core is still
 * WhiteAestherMobile 2.4.0: extra JSON keys are ignored there (no deny_unknown_fields).
 * Handshake-via / NAT64 only take effect after a reviewed 2.5 native rebuild.
 * Until then the URI still round-trips, h3 is forced for handshake-via, and gool is
 * forced for a NAT64 country — those mappings already work on 2.4.
 *
 * Handshake-via country is any ISO-3166 alpha-2 (2.5 CLI: `--handshake-via DE`).
 * NAT64 is only NL/GB/FI/US — that is Aether's own list, not a Cat invention.
 */
internal object Aether25 {
    val NAT64_COUNTRIES = setOf("NL", "GB", "FI", "US")

    fun nat64(raw: String?): String? {
        val v = raw.orEmpty().trim().uppercase()
        if (v in setOf("OFF", "0", "FALSE", "NO")) return "off"
        return v.takeIf { it in NAT64_COUNTRIES }
    }

    fun handshakeVia(raw: String?): String? {
        val v = raw.orEmpty().trim()
        if (v.isEmpty()) return null
        if (v.matches(Regex("socks5h?://127\\.0\\.0\\.1:[0-9]{2,5}"))) return v
        val cc = v.uppercase()
        if (!cc.matches(Regex("[A-Z]{2}")) || cc == "XX" || cc == "IR") return null
        return cc
    }

    fun masqueSniNames(raw: String): List<String> =
        raw.split(',', ' ', ';')
            .mapNotNull { AetherRuntimeConfig.safeTlsName(it) }
            .distinct()

    fun applyToSelection(sel: AetherSelection): AetherSelection {
        val hs = handshakeVia(sel.handshakeVia)
        val n64 = nat64(sel.nat64)?.takeUnless { it == "off" }
        var next = sel
        if (hs != null) {
            next = next.copy(
                handshakeVia = hs,
                masqueTransport = "h3",
                exitLocation = "foreign",
                mode = when (next.mode) {
                    AetherMode.WireGuard, AetherMode.WarpInWarp -> AetherMode.MasqueHttp2
                    else -> next.mode
                },
            )
        }
        if (n64 != null) {
            next = next.copy(
                nat64 = n64,
                exitLocation = "foreign",
                mode = when (next.mode) {
                    AetherMode.MasqueHttp2, AetherMode.MasqueInMasque -> AetherMode.WireGuardOverMasque
                    AetherMode.WireGuard -> AetherMode.WarpInWarp
                    else -> next.mode
                },
            )
        }
        return next
    }
}
