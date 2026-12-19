package com.cat.client

/**
 * Varvara-style WARP hunt: try known Cloudflare anycast + Amnezia junk presets
 * and keep the exact `IP:port` that is a public peer. Does not claim a country
 * change — exit is still Cloudflare.
 */
internal object WarpEndpointHunt {
    val UDP_PORTS = listOf(2408, 500, 1701, 4500, 4443, 8443, 8095, 878, 2371, 854, 934)

    val SEED_HOSTS = listOf(
        "162.159.192.1", "162.159.192.2", "162.159.193.1", "162.159.193.2",
        "162.159.198.1", "162.159.198.2",
        "188.114.96.1", "188.114.97.1", "188.114.98.224", "188.114.99.224",
        "8.6.112.208", "8.6.112.10", "8.6.112.121",
    )

    data class JunkPreset(val id: String, val query: String)

    /** AmneziaWG junk that vanilla WARP ignores; DPI that fingerprints a bare handshake may not. */
    val JUNK = listOf(
        JunkPreset("jc5", "&jc=5&jmin=50&jmax=1000&wnoisecount=5&wpayloadsize=40-120"),
        JunkPreset("jc7", "&jc=7&jmin=10&jmax=50&wnoisecount=4&wpayloadsize=8-80"),
        JunkPreset("i1", AmneziaCleanEndpoints.initPacketQuery()),
    )

    fun seedPeers(): List<String> = buildList {
        for (host in SEED_HOSTS) {
            for (port in UDP_PORTS.take(6)) {
                CatWarpFreePlanner.keepExactPeer("$host:$port")?.let { add(it) }
            }
        }
        addAll(AmneziaCleanEndpoints.FALLBACK.mapNotNull(CatWarpFreePlanner::keepExactPeer))
    }.distinct()

    fun candidates(extra: Collection<String> = emptyList()): List<String> {
        val out = LinkedHashSet<String>()
        extra.forEach { CatWarpFreePlanner.keepExactPeer(it)?.let(out::add) }
        seedPeers().forEach(out::add)
        return out.toList()
    }

    fun awgUris(peers: Collection<String>, preset: JunkPreset = JUNK.first()): List<String> =
        peers.mapNotNull { peer ->
            val keep = CatWarpFreePlanner.keepExactPeer(peer) ?: return@mapNotNull null
            val base = CatWarpFreePlanner.awgUri(keep, "Cat Warp $keep") ?: return@mapNotNull null
            if (preset.query.isEmpty()) base
            else {
                val hash = base.indexOf('#')
                if (hash < 0) base + preset.query else base.substring(0, hash) + preset.query + base.substring(hash)
            }
        }.distinct()

    fun huntUris(extra: Collection<String> = emptyList()): List<String> {
        val peers = candidates(extra)
        return JUNK.flatMap { awgUris(peers.take(24), it) }.distinct()
    }
}
