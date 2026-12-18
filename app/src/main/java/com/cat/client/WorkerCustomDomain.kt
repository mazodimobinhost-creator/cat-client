package com.cat.client

/**
 * Pure helpers for attaching a hostname as a Cloudflare Workers custom domain
 * and using it as Host/SNI. Network calls stay in [CloudflareWorker] / the panel;
 * this object is what the JVM tests exercise.
 */
internal object WorkerCustomDomain {
    fun normalizeHost(raw: String): String? {
        var s = raw.trim().lowercase()
        if (s.startsWith("https://") || s.startsWith("http://")) s = s.substringAfter("://")
        s = s.substringBefore('/').substringBefore(':').trim('.')
        if (s.length !in 4..253) return null
        if (isReservedPlatformHost(s)) return null
        if (!HOST_RE.matches(s)) return null
        val tld = s.substringAfterLast('.')
        if (tld.length < 2 || tld.any { !it.isLetter() }) return null
        return s
    }

    fun isReservedPlatformHost(host: String): Boolean {
        val h = host.trim().lowercase()
        return h.endsWith(".workers.dev") || h.endsWith(".pages.dev") || h.endsWith(".vercel.app")
    }

    /** Parent zones to query: vpn.example.com → vpn.example.com, example.com. */
    fun zoneCandidates(host: String): List<String> {
        val labels = host.trim().lowercase().split('.')
        if (labels.size < 2) return emptyList()
        return (0..labels.size - 2).map { labels.drop(it).joinToString(".") }
    }

    private val HOST_RE =
        Regex("^[a-z0-9]([a-z0-9-]*[a-z0-9])?(\\.[a-z0-9]([a-z0-9-]*[a-z0-9])?)+$")
}

/** Prefer a real custom domain over workers.dev / pages.dev (those SNIs are often blocked on MCI/Irancell). */
internal object PanelSniPick {
    fun preferred(hosts: Iterable<String>): String? {
        val clean = hosts.map { it.trim().lowercase() }.filter { it.contains('.') && '/' !in it }
        val custom = clean.firstOrNull { !WorkerCustomDomain.isReservedPlatformHost(it) }
        return custom
            ?: clean.firstOrNull { it.endsWith(".workers.dev") }
            ?: clean.firstOrNull()
    }

    /** Custom domains first; platform names last. */
    fun ranked(hosts: Iterable<String>): List<String> =
        hosts.map { it.trim().lowercase() }
            .filter { it.contains('.') && '/' !in it }
            .distinct()
            .sortedBy { if (WorkerCustomDomain.isReservedPlatformHost(it)) 1 else 0 }
}
