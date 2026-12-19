package com.cat.client

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.io.InputStreamReader
import java.net.Inet6Address
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket
import java.security.SecureRandom
import java.util.Base64
import javax.net.ssl.SNIHostName
import javax.net.ssl.SSLSocket
import javax.net.ssl.SSLSocketFactory

/**
 * IpScanner — clean-IP scanner that actually finishes on Iranian networks.
 *
 * v1 only ran a TLS handshake and threw the result away on any failure, so a
 * single blocked SNI wiped out every row. v2 probes in two stages:
 *
 *  1. **TCP connect** to `ip:port` — cheap, needs no DNS and no working SNI, so
 *     every reachable candidate produces a row.
 *  2. **TLS handshake with the configured SNI** plus an HTTP `GET /cdn-cgi/trace`
 *     over that socket — this is what proves the IP can actually serve the
 *     panel domain you are fronting. The trace body also tells us the colo.
 *
 * Results carry both numbers; the UI sorts by TCP and marks TLS failures, so the
 * user always sees the fastest reachable IPs even when the SNI is unavailable.
 */
object IpScanner {

    data class ScanOptions(
        val sni: String = "skk.moe",
        val port: Int = 443,
        val concurrency: Int = 24,
        val connectTimeoutMs: Int = 1500,
        val tlsTimeoutMs: Int = 2500,
        val verifyHttp: Boolean = true,
        val customSubnets: String = "",
        val includeBuiltin: Boolean = true,
        val includeIranLibrary: Boolean = true,
        /** How many hosts to draw from every CIDR range per run. */
        val perRange: Int = DEFAULT_PER_RANGE,
        /** Draw a random host from each slice of the range so repeated scans discover new IPs. */
        val randomSample: Boolean = true,
        /** Walk IPv6 ranges too. The UI sets this from [hasIpv6Connectivity] so v6
         * candidates are only spent when the carrier actually routes v6. */
        val includeIpv6: Boolean = false,
        /** TCP samples per candidate. One sample is a coin flip on a mobile
         * network: a single lost packet reads as a dead IP. The average of
         * several is the reported ping; their spread is the jitter. */
        val samples: Int = DEFAULT_SAMPLES,
        /** Ports to try, in order. A candidate is stored on the port that
         * actually answered (`ip:port`) — never on a port we assumed. */
        val ports: List<Int> = DEFAULT_SCAN_PORTS,
        /** When true, fragments the initial TLS ClientHello using Serverless-v52 / Multi-Chunk SNI split
         * so clean IPs behind Iranian DPI (MCI/Irancell) are discovered instead of timing out. */
        val antiDpiFragment: Boolean = false,
        /** Fragment profile when [antiDpiFragment] is enabled (`v52-fragA`, `v52-fragB`, or `sni-multi`). */
        val fragmentMode: String = "v52-fragA",
        /** Limited/lossy network mode (WhiteDNS v1.4.7+ style): skips separate TCP pre-sweep and retries TLS directly with jitter. */
        val limitedNetworkMode: Boolean = false,
    )

    const val DEFAULT_PER_RANGE = 24

    /** Ports Cloudflare answers on: the three TLS ones and the two plain ones. */
    val DEFAULT_SCAN_PORTS = listOf(443, 2053, 8443, 80, 8080)

    /** All 6 official Cloudflare HTTPS/TLS ports. */
    val CLOUDFLARE_TLS_6_PORTS = listOf(443, 2053, 2083, 2087, 2096, 8443)

    /** All 13 official Cloudflare ports (6 HTTPS/TLS + 7 HTTP). */
    val CLOUDFLARE_ALL_13_PORTS = listOf(443, 2053, 2083, 2087, 2096, 8443, 80, 8080, 8880, 2052, 2082, 2086, 2095)

    /** 5 samples keeps a scan of a few hundred IPs inside a couple of minutes. */
    const val DEFAULT_SAMPLES = 5

    /** Upload probe body cap: an upload test spends the user's own mobile data. */
    const val MAX_UPLOAD_BYTES = 2 * 1024 * 1024

    /** Any Cloudflare-hosted SNI works on any edge; the official speed endpoint rides along. */
    const val SPEED_TEST_SNI = "speed.cloudflare.com"

    /** Cloudflare's plain-HTTP ports; every other port (incl. custom picks) is probed with TLS. */
    val PLAIN_HTTP_PORTS = setOf(80, 8080, 8880, 2052, 2082, 2086, 2095)

    /**
     * XIU2-style download throughput probe: TLS to the edge IP with the speed-test
     * SNI, then GET /__down and count bytes for up to [timeoutMs]. Returns bytes
     * per second, or null when the edge did not deliver.
     */
    fun measureDownloadSpeed(
        ip: String,
        port: Int,
        timeoutMs: Int = 9_000,
        maxBytes: Int = 12_000_000,
    ): Long? {
        val tls = !PLAIN_HTTP_PORTS.contains(port)
        var socket: java.net.Socket? = null
        return try {
            val connected: java.net.Socket = if (tls) {
                val ssl = SSLSocketFactory.getDefault().createSocket() as SSLSocket
                ssl.apply {
                    soTimeout = timeoutMs
                    tcpNoDelay = true
                    protectOutboundSocket(this) // measure THIS network, not the running tunnel
                    connect(InetSocketAddress(ip, port), timeoutMs)
                    val params = sslParameters
                    params.serverNames = listOf(SNIHostName(SPEED_TEST_SNI))
                    params.endpointIdentificationAlgorithm = null
                    sslParameters = params
                    startHandshake()
                }
            } else {
                java.net.Socket().apply {
                    soTimeout = timeoutMs
                    tcpNoDelay = true
                    protectOutboundSocket(this) // measure THIS network, not the running tunnel
                    connect(InetSocketAddress(ip, port), timeoutMs)
                }
            }
            socket = connected
            val request = buildString {
                append("GET /__down?bytes=").append(maxBytes).append(" HTTP/1.1\r\n")
                append("Host: ").append(SPEED_TEST_SNI).append("\r\n")
                append("User-Agent: Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36\r\n")
                append("Accept: */*\r\n")
                append("Connection: close\r\n\r\n")
            }
            connected.getOutputStream().apply { write(request.toByteArray()); flush() }
            val input = connected.getInputStream()
            // Skip response headers.
            var crlf = 0
            var headerByteCount = 0
            while (headerByteCount < 32_000) {
                val b = input.read()
                if (b == -1) return null
                headerByteCount++
                crlf = if (b == '\n'.code || b == '\r'.code) crlf + 1 else 0
                if (crlf >= 4) break
            }
            if (crlf < 4) return null
            val startedAt = System.currentTimeMillis()
            var total = 0L
            val buffer = ByteArray(64 * 1024)
            while (total < maxBytes) {
                val n = try { input.read(buffer) } catch (e: Exception) { -1 }
                if (n <= 0) break
                total += n
                if (System.currentTimeMillis() - startedAt >= timeoutMs) break
            }
            val elapsed = System.currentTimeMillis() - startedAt
            if (elapsed < 300 || total < 256 * 1024) return null // too little data to trust
            total * 1000 / elapsed
        } catch (e: Exception) {
            null
        } finally {
            runCatching { socket?.close() }
        }
    }

    /**
     * Upload throughput probe against the same Cloudflare speed endpoint:
     * TLS to the edge IP with the speed-test SNI, then POST /__up with
     * [bytes] of body and wait for the edge to answer.
     *
     * Timing note: we stop the clock when the RESPONSE arrives, not when the
     * last byte leaves the socket. Writing to a socket only fills the kernel
     * buffer, so "time to write" measures the buffer, not the network; the
     * edge answers only after it has read the whole body, which is what makes
     * the number comparable to the download probe.
     *
     * Body size is deliberately small (1 MB by default): an upload probe spends
     * the user's own mobile data, unlike the download probe.
     */
    fun measureUploadSpeed(
        ip: String,
        port: Int,
        timeoutMs: Int = 9_000,
        bytes: Int = 1_000_000,
    ): Long? {
        val capped = bytes.coerceIn(64 * 1024, MAX_UPLOAD_BYTES)
        val tls = !PLAIN_HTTP_PORTS.contains(port)
        var socket: java.net.Socket? = null
        return try {
            val connected: java.net.Socket = if (tls) {
                val ssl = SSLSocketFactory.getDefault().createSocket() as SSLSocket
                ssl.apply {
                    soTimeout = timeoutMs
                    tcpNoDelay = true
                    protectOutboundSocket(this) // measure THIS network, not the running tunnel
                    connect(InetSocketAddress(ip, port), timeoutMs)
                    val params = sslParameters
                    params.serverNames = listOf(SNIHostName(SPEED_TEST_SNI))
                    params.endpointIdentificationAlgorithm = null
                    sslParameters = params
                    startHandshake()
                }
            } else {
                java.net.Socket().apply {
                    soTimeout = timeoutMs
                    tcpNoDelay = true
                    protectOutboundSocket(this) // measure THIS network, not the running tunnel
                    connect(InetSocketAddress(ip, port), timeoutMs)
                }
            }
            socket = connected
            val body = ByteArray(capped)
            val head = buildString {
                append("POST /__up HTTP/1.1\r\n")
                append("Host: ").append(SPEED_TEST_SNI).append("\r\n")
                append("User-Agent: Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36\r\n")
                append("Content-Type: application/octet-stream\r\n")
                append("Content-Length: ").append(body.size).append("\r\n")
                append("Connection: close\r\n\r\n")
            }.toByteArray(Charsets.ISO_8859_1)
            val out = connected.getOutputStream()
            val startedAt = System.currentTimeMillis()
            out.write(head)
            val chunk = ByteArray(64 * 1024)
            var sent = 0
            while (sent < body.size) {
                val n = minOf(chunk.size, body.size - sent)
                out.write(chunk, 0, n)
                sent += n
                if (System.currentTimeMillis() - startedAt >= timeoutMs) return null // too slow to bother
            }
            out.flush()
            // The clock stops when the edge confirms it read everything.
            val input = connected.getInputStream()
            var sawResponse = false
            while (System.currentTimeMillis() - startedAt < timeoutMs) {
                val b = try { input.read() } catch (e: Exception) { -1 }
                if (b == -1) break
                sawResponse = true
                break
            }
            if (!sawResponse) return null
            val elapsed = System.currentTimeMillis() - startedAt
            if (elapsed < 300) return null // too little time to trust
            body.size * 1000L / elapsed
        } catch (e: Exception) {
            null
        } finally {
            runCatching { socket?.close() }
        }
    }

    /** Recommended SNIs: the five curated defaults first — the suggestion chips,
     * `.first()` and the health-check retry budget keep behaving exactly as before —
     * then the Cloudflare-verified rotation pool the panel ships (v5.23.12) so the
     * app and the panel offer the same hosts. The user's own Cat Panel host is
     * always added by the UI. */
    val RECOMMENDED_SNIS: List<String> = listOf(
        "skk.moe",
        "www.speedtest.net",
        "cdnjs.cloudflare.com",
        "speed.cloudflare.com",
        "www.visa.com",
        "www.cloudflare.com",
        "time.is",
        "doi.org",
        "api.ip.sb",
        "cdn.discordapp.com",
        "gateway.discord.gg",
        "www.icook.tw",
        "nodejs.org",
        "gitlab.com",
        "about.gitlab.com",
        "openai.com",
        "chatgpt.com",
        "signal.org",
        "cdn.jsdelivr.net",
        "www.ecosia.org",
        "www.udemy.com",
        "www.okx.com",
        "www.coinbase.com",
        "kraken.com",
        "www.digitalocean.com",
        "www.w3.org",
        "www.iana.org",
        "www.rfc-editor.org",
        "www.pcmag.com",
        "a.hcaptcha.com",
        "accounts.hcaptcha.com",
        "acme-staging-v02.api.letsencrypt.org",
        "acme-v02.api.letsencrypt.org",
        "ajax.cloudflare.com",
        "alternativeto.net",
        "api.cloudflare.com",
        "api.hcaptcha.com",
        "api.openai.com",
        "assets.hcaptcha.com",
        "astro.build",
        "auth.vercel.com",
        "billing.hcaptcha.com",
        "brilliant.org",
        "bun.sh",
        "cached-queries.hcaptcha.com",
        "calendly.com",
        "cdnjs.com",
        "challenge-tasks.hcaptcha.com",
        "challenges.cloudflare.com",
        "charlie.hcaptcha.com",
        "check-host.net",
        "chunker.hcaptcha.com",
        "cloudflare-dns.com",
        "codepen.io",
        "dash.cloudflare.com",
        "dashboard.hcaptcha.com",
        "defillama.com",
        "demo.hcaptcha.com",
        "developers.cloudflare.com",
        "diagrams.net",
        "directus.io",
        "dnschecker.org",
        "email.hcaptcha.com",
        "etherscan.io",
        "exchange.hcaptcha.com",
        "exercism.org",
        "factored-cognition.hcaptcha.com",
        "fantasia-assets.hcaptcha.com",
        "fontawesome.com",
        "getbootstrap.com",
        "gitbook.com",
        "hcaptcha.com",
        "health-check.hcaptcha.com",
        "hmt-elegant-rosalind.hcaptcha.com",
        "hmt-eloquent-mclaren.hcaptcha.com",
        "hmt-lucid-neumann.hcaptcha.com",
        "hmt-pensive-torvalds.hcaptcha.com",
        "hono.dev",
        "i2.hcaptcha.com",
        "imgs.hcaptcha.com",
        "imgs2.hcaptcha.com",
        "imgs3.hcaptcha.com",
        "jobs.hcaptcha.com",
        "labeling-masters.hcaptcha.com",
        "loader.hcaptcha.com",
        "maxcdn.bootstrapcdn.com",
        "metamask.io",
        "mozilla.cloudflare-dns.com",
        "netdna.bootstrapcdn.com",
        "newassets.hcaptcha.com",
        "npmjs.com",
        "onesignal.com",
        "pages.cloudflare.com",
        "past-issuer.hcaptcha.com",
        "pat-internal.hcaptcha.com",
        "photopea.com",
        "phpbb.com",
        "postman.com",
        "pre.hcaptcha.com",
        "primary.hcaptcha.com",
        "prometheus.io",
        "proxy.hcaptcha.com",
        "pst-sample.hcaptcha.com",
        "radar.cloudflare.com",
        "registry.npmjs.org",
        "remove.bg",
        "replicate.com",
        "replit.com",
        "risk-prod-srv.hcaptcha.com",
        "security.vercel.com",
        "securitytrails.com",
        "sourceforge.net",
        "speedtest.org",
        "stackpath.bootstrapcdn.com",
        "static.cloudflareinsights.com",
        "styler.hcaptcha.com",
        "tailwindcss.com",
        "tandfonline.com",
        "temple-gates.hcaptcha.com",
        "tg.hcaptcha.com",
        "three-cust-imgs.hcaptcha.com",
        "three-cust.hcaptcha.com",
        "tp.hcaptcha.com",
        "tractionrec.hcaptcha.com",
        "u.hcaptcha.com",
        "unpkg.com",
        "uptimerobot.com",
        "whoer.net",
        "workers.cloudflare.com",
        "www-canary.hcaptcha.com",
        "www.alchemy.com",
        "www.bitwarden.com",
        "www.canva.com",
        "www.codecademy.com",
        "www.coingecko.com",
        "www.crunchbase.com",
        "www.crunchyroll.com",
        "www.discord.com",
        "www.fiverr.com",
        "www.freecodecamp.org",
        "www.garmin.com",
        "www.gitlab.com",
        "www.glassdoor.com",
        "www.greasyfork.org",
        "www.gumroad.com",
        "www.hackerone.com",
        "www.hcaptcha.com",
        "www.hubspot.com",
        "www.investing.com",
        "www.medium.com",
        "www.monday.com",
        "www.namecheap.com",
        "www.npmjs.com",
        "www.patreon.com",
        "www.perplexity.ai",
        "www.producthunt.com",
        "www.quora.com",
        "www.researchgate.net",
        "www.signal.org",
        "www.time.is",
        "www.toptal.com",
        "www.upwork.com",
        "www.vimeo.com",
        "www.ycombinator.com",
        "www.zendesk.com",
        "addtoany.com",
        "atera.com",
        "belkin.com",
        "blacktoon410.com",
        "blueapron.com",
        "braze.com",
        "buzzsprout.com",
        "coingecko.com",
        "discord.com",
        "discord.media",
        "doxygen.nl",
        "easybrain.com",
        "eatingwell.com",
        "ekantipur.com",
        "elementor.com",
        "expireddomains.com",
        "federalreserve.gov",
        "filmyzilla34.com",
        "filmyzilla36.com",
        "geediting.com",
        "gist.build",
        "gitlab.io",
        "gulfnews.com",
        "haberler.com",
        "handle.net",
        "homestead.com",
        "hostgator.com",
        "ico.org.uk",
        "ietf.org",
        "incognia.com",
        "ispconfig.org",
        "jamanetwork.com",
        "japantimes.co.jp",
        "khaleejtimes.com",
        "kit.com",
        "leetcode.com",
        "mp4moviez.date",
        "myfitnesspal.com",
        "mygaru.com",
        "name.com",
        "news24.com",
        "nextdns.io",
        "npmjs.org",
        "oaistatic.com",
        "pcmag.com",
        "pravda.com.ua",
        "preply.com",
        "producthunt.com",
        "prweb.com",
        "reverso.net",
        "rocketreach.co",
        "rome2rio.com",
        "sattamatkadpboss.co",
        "scmp.com",
        "sibforms.com",
        "snowflake.com",
        "southernliving.com",
        "takeaway.com",
        "tanium.com",
        "theiconic.com.au",
        "themeforest.net",
        "theregister.co.uk",
        "thesaurus.com",
        "transcend-cdn.com",
        "udemy.com",
        "useinsider.com",
        "verywellmind.com",
        "vidtronx.com",
        "vinted.com",
        "vivo.com.br",
        "wa.link",
        "warthunder.com",
        "winvidplay.com",
        "worldometers.info",
        "wpengine.com",
        "x.com",
        "xn--1-wxfc3gwbi.net",
        "xn--69-6tia3cb.com",
        "zedge.net",
        "zoominfo.com",
    )

    /**
     * Range-first defaults shown in the scanner field. These are the Cloudflare
     * anycast blocks that most Iranian ISPs still reach; the user edits them freely.
     */
    val DEFAULT_RANGES: List<String> = listOf(
        "104.16.0.0/13",
        "104.24.0.0/14",
        "172.64.0.0/13",
        "162.158.0.0/15",
        "162.159.0.0/16",
        "162.159.128.0/20",
        "162.159.192.0/24",
        "188.114.96.0/20",
        "141.101.64.0/18",
        "108.162.192.0/18",
        "198.41.128.0/17",
        "103.21.244.0/22",
        "103.22.200.0/22",
        "103.31.4.0/22",
        "131.0.72.0/22",
        "173.245.48.0/20",
        "190.93.240.0/20",
        "197.234.240.0/22",
        "199.27.128.0/21",
    )

    /** Cloudflare IPv6 blocks; scanned only when the device has working v6. */
    val IPV6_RANGES: List<String> = listOf("2606:4700::/32", "2a06:98c0::/29")

    /**
     * The v6 /48s where Cloudflare edges really answer.
     *
     * Sampling the whole `/32` used to be the strategy and it found nothing: the
     * block holds 2^96 addresses and only a handful of /48s inside it are
     * actually announced to the edges, so a random draw lands in the dark ~every
     * time. These are the slices we know answer (the first one is the v4-mapped
     * anycast block that [deriveIpv6Candidates] builds addresses in).
     */
    val IPV6_SUBNETS: List<String> = listOf(
        "2606:4700::/48",        // v4-mapped anycast: 104.16.132.229 → 2606:4700::6810:84e5
        "2a06:98c0::/48",        // same mapping, European anycast block
        "2606:4700:4700::/48",   // 1.1.1.1 / 1.0.0.1
        "2606:4700:d0::/48",
        "2606:4700:3033::/48",
    )

    /**
     * Cloudflare's dual-stack edge mapping: an IPv4 edge address is reachable as
     * `2606:4700::<hi>:<lo>` and `2a06:98c0::<hi>:<lo>` (104.16.132.229 →
     * 2606:4700::6810:84e5, because 104.16 = 0x6810 and 132.229 = 0x84e5).
     *
     * Deriving v6 candidates from v4 addresses we already believe in is worth far
     * more than another random draw: the hit rate is near 100% on networks with
     * working v6, and it costs two extra probes per v4 address.
     */
    fun deriveIpv6Candidates(v4: String): List<String> {
        val parts = v4.trim().split(".")
        if (parts.size != 4) return emptyList()
        val octets = parts.map { it.toIntOrNull() ?: return emptyList() }
        if (octets.any { it !in 0..255 }) return emptyList()
        val hi = "%02x%02x".format(octets[0], octets[1])
        val lo = "%02x%02x".format(octets[2], octets[3])
        return listOf("2606:4700::$hi:$lo", "2a06:98c0::$hi:$lo")
    }

    /**
     * Accepts everything the manual box should tolerate and returns
     * `(host, port?)`: `1.2.3.4`, `1.2.3.4:2053`, `[2606:4700::1]:443`,
     * `2606:4700::1` and `host.example.com`.
     *
     * The UI used to strip only the square brackets, so any `ip:port` input kept
     * its colon and the TCP connect failed with a bogus host name — the manual
     * add looked broken.
     */
    fun parseManualTarget(raw: String): Pair<String, Int?> {
        val value = raw.trim()
        if (value.isEmpty()) return "" to null
        // Bracketed form first: `[2606:4700::1]:443` — the brackets are what make
        // the port unambiguous, so they must survive until the split is done.
        if (value.startsWith("[")) {
            val end = value.indexOf(']')
            if (end > 1) {
                val host = value.substring(1, end)
                val port = value.substring(end + 1).removePrefix(":").trim().toIntOrNull()
                return host to port?.takeIf { it in 1..65535 }
            }
        }
        // A bare v6 literal has 2+ colons and can never carry a port unbracketed.
        if (value.count { it == ':' } > 1) return value.trim('[', ']') to null
        val idx = value.lastIndexOf(':')
        if (idx > 0) {
            val port = value.substring(idx + 1).trim().toIntOrNull()
            if (port != null && port in 1..65535) return value.substring(0, idx).trim('[', ']') to port
        }
        return value.trim('[', ']') to null
    }

    /**
     * True when the device can actually open a v6 TCP connection to Cloudflare —
     * a routable v6 address on an interface is not enough on many Iranian carriers.
     * Two ports per host: some carriers route v6 but filter 443, and vice versa.
     */
    fun hasIpv6Connectivity(timeoutMs: Int = 2000): Boolean {
        val hosts = listOf(
            "2606:4700:4700::1111",
            "2606:4700::6810:84e5",
            "2a06:98c1:3101::6812:202f",
            "2a06:98c0::6810:84e5",
            "2606:4700:d0::a29f:c001",
        )
        for (port in listOf(443, 80)) {
            for (host in hosts) if (tcpConnect(host, port, timeoutMs) != null) return true
        }
        return false
    }

    fun isIpv6(value: String): Boolean = value.contains(':')

    fun defaultRangesText(): String = DEFAULT_RANGES.joinToString(", ")

    private val CLOUDFLARE_V4 = listOf(
        "173.245.48.0/20", "103.21.244.0/22", "103.22.200.0/22", "103.31.4.0/22", "141.101.64.0/18", "108.162.192.0/18",
        "190.93.240.0/20", "188.114.96.0/20", "197.234.240.0/22", "198.41.128.0/17", "162.158.0.0/15", "104.16.0.0/13",
        "104.24.0.0/14", "172.64.0.0/13", "131.0.72.0/22",
    ).map { cidr ->
        val (ip, bits) = cidr.split('/')
        val base = ip.split('.').fold(0L) { acc, s -> (acc shl 8) or s.toLong() }
        val mask = 0xFFFFFFFFL shl (32 - bits.toInt())
        (base and mask) to mask
    }

    /** True for addresses inside Cloudflare's published IPv4/IPv6 edge ranges (a ProxyIP must NOT be one). */
    fun isCloudflareAddress(host: String): Boolean {
        val v4 = Regex("^\\d+\\.\\d+\\.\\d+\\.\\d+$")
        if (v4.matches(host)) {
            val value = host.split('.').fold(0L) { acc, s -> (acc shl 8) or (s.toLongOrNull() ?: 0L) }
            return CLOUDFLARE_V4.any { (base, mask) -> (value and mask) == base }
        }
        val h = host.removePrefix("[").removeSuffix("]").lowercase()
        return h.startsWith("2606:4700:") ||
            h.startsWith("2803:f800:") ||
            h.startsWith("2405:b500:") ||
            h.startsWith("2405:8100:") ||
            Regex("^2a06:98c[0-7]:.*").matches(h) ||
            h.startsWith("2c0f:f248:")
    }

    data class ScanResult(
        val ip: String,
        val pingMs: Long,
        val sni: String,
        val tlsMs: Long? = null,
        val colo: String? = null,
        val tlsOk: Boolean = false,
        val httpStatus: Int? = null,
        /** Port that was probed; retained so a result can be audited or rebuilt. */
        val port: Int = 443,
        /** Country of the responding edge, never guessed from the anycast IP itself. */
        val countryCode: String? = null,
        val countryName: String? = null,
        val sourceRange: String? = null,
        /** Download throughput measured against this edge (bytes/sec), null = not measured. */
        val speedBps: Long? = null,
        /** Upload throughput measured against this edge (bytes/sec), null = not measured. */
        val uploadBps: Long? = null,
        /** Share of the ping samples that never connected (0..100). */
        val lossPct: Float = 0f,
        /** Line jitter in ms: mean difference between consecutive TCP samples — how steady the path is. */
        val jitterMs: Long = 0L,
        /** How many samples the three numbers above are based on. */
        val sampleCount: Int = 0,
        /** True when a TLS/trace check was actually attempted on this row. */
        val verifyTls: Boolean = false,
        /** 🏠 «My line»: median bare TCP connect from this phone (one round trip, no TLS). */
        val lineMs: Long? = null,
        /** ☁️ «Worker»: median request → first byte on a warm TLS connection that carries
         *  the worker's SNI — the line PLUS Cloudflare running the worker. null = not measured. */
        val workerMs: Long? = null,
        val workerJitterMs: Long? = null,
        val workerLossPct: Float? = null,
        val workerColo: String? = null,
        /** [PingJitterMeter.WorkerState] name, null = not measured yet. */
        val workerState: String? = null,
        /** True when a real worker/page GET succeeded — TLS + speed.cloudflare.com is not enough. */
        val pageOk: Boolean = false,
        val pageStatus: Int? = null,
        /** True when TLS + `Upgrade: websocket` returned HTTP 101 on the tunnel path. */
        val wsOk: Boolean = false,
        val wsStatus: Int? = null,
    ) {
        val flag: String get() = countryCode?.toFlagEmoji() ?: "🌐"

        /** 0..100 composite of latency (50%), loss (30%) and jitter (20%). A
         *  candidate whose TLS/trace check failed can never score above 40 —
         *  reachable-but-unusable must not outrank a working edge. Handshake
         *  + upload/download without a page load is capped at 48. */
        val score: Int
            get() {
                val latency = ((600.0 - pingMs.coerceAtMost(600)) / (600.0 - 50.0) * 100.0).coerceIn(0.0, 100.0)
                val steady = ((150.0 - jitterMs.coerceAtMost(150)) / (150.0 - 10.0) * 100.0).coerceIn(0.0, 100.0)
                val reliable = (100.0 - lossPct.coerceAtMost(50f) * 2f).coerceIn(0.0, 100.0)
                val raw = latency * 0.5 + reliable * 0.3 + steady * 0.2
                val capped = when {
                    verifyTls && !tlsOk -> raw.coerceAtMost(40.0)
                    verifyTls && tlsOk && !pageOk && !wsOk -> raw.coerceAtMost(48.0)
                    verifyTls && tlsOk && pageOk && !wsOk -> raw.coerceAtMost(56.0)
                    else -> raw
                }
                return capped.toInt()
            }

        /** Canonical scanner identity. The measured port is never dropped. */
        val authority: String get() {
            val address = if (ip.contains(':')) "[${ip.removePrefix("[").removeSuffix("]")}]" else ip
            return "$address:$port"
        }

        /** `addr:port#CC` — Cat Panel pins the address to exactly the port this row verified. */
        val panelLine: String get() = if (countryCode != null) "$authority#$countryCode" else authority

        internal fun toCatalogEntry(checkedAtMs: Long): RelayCatalogEntry {
            val endpoint = VerifiedEndpointAdapters.fromCleanIpScan(this, checkedAtMs)
            return RelayCatalogEntry(
                endpoint = endpoint,
                countryCode = countryCode ?: "??",
                countryName = countryName ?: countryCode ?: "Unknown",
                datacenter = colo ?: "Unknown",
                asn = null,
                risk = RelayRisk.UNKNOWN,
            )
        }

        /** Colour band used by the UI: green < 300 ms, amber < 700 ms, red above. */
        val band: Int get() = when {
            pingMs < 300 -> 0
            pingMs < 700 -> 1
            else -> 2
        }
    }

    /** Clean-IP library for Iranian networks (public Cloudflare anycast edges). */
    val IRAN_LIBRARY: List<String> = listOf(
        "104.16.0.1", "104.16.132.229", "104.17.0.1", "104.17.148.22", "104.18.0.1",
        "104.19.0.1", "104.20.0.1", "104.21.0.1", "104.22.0.1", "104.24.0.1",
        "104.25.0.1", "104.26.0.1", "104.27.0.1", "104.28.0.1", "104.31.0.1",
        "172.64.0.1", "172.64.80.1", "172.65.0.1", "172.66.0.1", "172.67.0.1",
        "172.68.0.1", "172.69.0.1", "172.70.0.1", "172.71.0.1",
        "162.158.0.1", "162.158.80.1", "162.159.0.1", "162.159.128.1", "162.159.192.1",
        "141.101.64.1", "141.101.90.1", "108.162.192.1", "108.162.220.1",
        "188.114.96.1", "190.93.240.1", "197.234.240.1", "198.41.128.1",
        "103.21.244.1", "103.22.200.1", "103.31.4.1", "131.0.72.1", "173.245.48.1",
    )

    // Keep the non-UI scanner path aligned with the complete curated list too.
    private val BUILTIN_RANGES: List<String> = DEFAULT_RANGES

    /**
     * Scans every candidate concurrently and streams progress as results arrive.
     * [onProgress] is invoked with (done, total, resultOrNull) from an IO thread
     * as soon as each candidate finishes, so the UI can show a live percentage
     * and append rows while the scan is still running.
     */
    suspend fun scan(
        context: Context,
        options: ScanOptions,
        onProgress: ((Int, Int, ScanResult?) -> Unit)? = null,
    ): List<ScanResult> = coroutineScope {
        val candidates = buildCandidateList(options)
        val total = candidates.size
        if (total == 0) return@coroutineScope emptyList()
        val gate = Semaphore(options.concurrency.coerceIn(1, 64))
        var done = 0
        val results = ArrayList<ScanResult>(total)
        val jobs = ArrayList<Job>(total)
        candidates.forEach { ip ->
            jobs += launch(Dispatchers.IO) {
                gate.withPermit {
                    val result = probe(ip, options)
                    synchronized(results) {
                        if (result != null) results += result
                        done += 1
                        onProgress?.invoke(done, total, result)
                    }
                }
            }
        }
        jobs.forEach { it.join() }
        results.sortedWith(compareBy({ it.pingMs }, { if (it.tlsOk) 0 else 1 }))
    }

    /** Jitter pass helper: one fresh probe of an already-verified IP (used by
     * the UI's second pass to estimate jitter). */
    fun reprobeOnce(
        ip: String,
        sni: String,
        port: Int,
        connectTimeoutMs: Int = 1500,
        tlsTimeoutMs: Int = 2500,
    ): ScanResult? =
        probePort(ip, port, ScanOptions(sni = sni, port = port, ports = listOf(port), includeBuiltin = false, includeIranLibrary = false, randomSample = false, connectTimeoutMs = connectTimeoutMs, tlsTimeoutMs = tlsTimeoutMs, verifyHttp = true))

    /** Result of [sampleTcp]: the average is the ping, the rest is its quality. */
    internal data class PingStats(val avgMs: Long, val lossPct: Float, val jitterMs: Long, val answered: Int, val medianMs: Long = avgMs)

    /** Gap between two TCP samples: back-to-back connects measure the phone's socket
     *  setup more than the path, and a burst hides the very variation jitter is about. */
    internal const val SAMPLE_GAP_MS = 25L

    /** [count] TCP connects to the same endpoint. Cheap (no DNS, no SNI) and the
     *  only latency a phone can measure without root — ICMP is unavailable.
     *  Jitter is the mean difference between CONSECUTIVE samples (the speed-test /
     *  RFC 3550 idea) — the old «distance from the average» hid a path that swings
     *  between two values on every packet. */
    internal fun sampleTcp(ip: String, port: Int, count: Int, timeoutMs: Int): PingStats? {
        val n = count.coerceIn(1, 20)
        val raw = ArrayList<Long?>(n)
        repeat(n) { i ->
            if (i > 0) runCatching { Thread.sleep(SAMPLE_GAP_MS) }
            raw += tcpConnect(ip, port, timeoutMs)
        }
        val stats = PingJitterMeter.Stats.of(raw)
        if (stats.answered == 0) return null
        return PingStats(
            avgMs = stats.samples.average().toLong(),
            lossPct = stats.lossPct,
            jitterMs = stats.jitterMs ?: 0L,
            answered = stats.answered,
            medianMs = stats.medianMs ?: 0L,
        )
    }

    /**
     * Port sweep, then a sampled probe of the winner.
     *
     * Ports are tried SEPARATELY and the candidate is only dropped when none of
     * them answers — a single-port scan used to discard IPs that simply did not
     * speak on 443. The port that answers fastest is the one stored as `ip:port`.
     */
    internal fun probe(ip: String, options: ScanOptions): ScanResult? {
        val ports = (if (options.ports.isNotEmpty()) options.ports else listOf(options.port)).distinct()
        if (options.limitedNetworkMode) {
            for (port in ports) {
                val res = probePort(ip, port, options)
                if (res != null) return res
            }
            return null
        }
        val answered = ArrayList<Pair<Int, Long>>()
        for (port in ports) {
            val ms = tcpConnect(ip, port, options.connectTimeoutMs) ?: continue
            answered += port to ms
        }
        if (answered.isEmpty()) return null
        val port = answered.minByOrNull { it.second }!!.first
        return probePort(ip, port, options)
    }

    /** Sampled ping + TLS/trace for ONE already-chosen port. */
    internal fun probePort(ip: String, port: Int, options: ScanOptions): ScanResult? {
        val sampleCount = if (options.limitedNetworkMode) options.samples.coerceAtMost(2) else options.samples
        val stats = sampleTcp(ip, port, sampleCount, options.connectTimeoutMs) ?: return null
        val sourceRange = if (isValidIpv4(ip)) {
            (parseRangeList(options.customSubnets) + DEFAULT_RANGES).firstOrNull { cidrContains(ip, it) }
        } else if (isValidHostname(ip)) {
            "domain"
        } else {
            "ipv6"
        }
        if (!options.verifyHttp && options.sni.isBlank()) {
            return ScanResult(
                ip = ip,
                pingMs = stats.avgMs,
                sni = options.sni,
                port = port,
                lossPct = stats.lossPct,
                jitterMs = stats.jitterMs,
                sampleCount = stats.answered,
                countryName = detectEdgeLabelForIp(ip, null),
                sourceRange = sourceRange,
                lineMs = stats.medianMs,
            )
        }
        val verifyTls = options.verifyHttp || options.sni.isNotBlank()
        var tls = tlsProbe(
            ip = ip,
            port = port,
            sni = options.sni,
            timeoutMs = options.tlsTimeoutMs,
            http = options.verifyHttp,
            antiDpiFragment = options.antiDpiFragment,
            fragmentMode = options.fragmentMode,
        )
        if (tls == null && options.limitedNetworkMode) {
            // Limited network retry with small jitter so a single dropped packet does not waste a clean IP
            runCatching { Thread.sleep(60L + (System.nanoTime() % 90L).coerceAtLeast(0L)) }
            tls = tlsProbe(
                ip = ip,
                port = port,
                sni = options.sni,
                timeoutMs = options.tlsTimeoutMs + 800,
                http = options.verifyHttp,
                antiDpiFragment = options.antiDpiFragment,
                fragmentMode = options.fragmentMode,
            )
        }
        val edge = EdgeLocationCatalog.fromColo(tls?.colo)
        var pageOk = false
        var pageStatus: Int? = null
        if (tls != null && isPanelLikeSni(options.sni) && !options.limitedNetworkMode) {
            val page = probePageLoad(ip, port, options.sni, options.tlsTimeoutMs)
            pageOk = page?.ok == true
            pageStatus = page?.status
        }
        var wsOk = false
        var wsStatus: Int? = null
        if (tls != null && isPanelLikeSni(options.sni) && !options.limitedNetworkMode && !PLAIN_HTTP_PORTS.contains(port)) {
            val ws = probeWsUpgrade(ip, port, options.sni, options.tlsTimeoutMs)
            wsOk = ws?.ok == true
            wsStatus = ws?.status
        }
        return ScanResult(
            ip = ip,
            // The trace round trip is the number a client actually feels; fall
            // back to the sampled TCP average when the handshake never finished.
            pingMs = tls?.ms ?: stats.avgMs,
            sni = options.sni,
            port = port,
            tlsMs = tls?.ms,
            colo = tls?.colo,
            tlsOk = tls != null,
            httpStatus = tls?.status,
            countryCode = edge?.countryCode ?: detectCountryCodeForWhitelistIp(ip),
            countryName = edge?.label ?: detectEdgeLabelForIp(ip, tls?.colo),
            sourceRange = sourceRange,
            lossPct = stats.lossPct,
            jitterMs = stats.jitterMs,
            sampleCount = stats.answered,
            verifyTls = verifyTls,
            lineMs = stats.medianMs,
            pageOk = pageOk,
            pageStatus = pageStatus,
            wsOk = wsOk,
            wsStatus = wsStatus,
        )
    }

    /**
     * SNI that names OUR panel (workers.dev / pages.dev / a custom domain), not a
     * generic Cloudflare marketing host. speed.cloudflare.com and the whitelist
     * SNIs prove the edge, not that the worker will serve pages.
     */
    fun isPanelLikeSni(sni: String): Boolean {
        val h = sni.trim().lowercase()
        if (h.length < 4 || '.' !in h) return false
        if (h == SPEED_TEST_SNI.lowercase()) return false
        if (h.all { it.isDigit() || it == '.' || it == ':' }) return false
        if (RECOMMENDED_SNIS.any { it.equals(h, ignoreCase = true) }) return false
        return h.any { it.isLetter() }
    }

    /** Rows that completed a WS 101 tunnel, else page-ok, else TLS-ok. */
    fun verifiedForPanel(rows: List<ScanResult>): List<ScanResult> {
        val ws = rows.filter { it.wsOk }
        if (ws.isNotEmpty()) return ws
        val pages = rows.filter { it.pageOk }
        return if (pages.isNotEmpty()) pages else rows.filter { it.tlsOk }
    }

    fun qualityComparator(): Comparator<ScanResult> =
        compareBy({ if (it.wsOk) 0 else 1 }, { if (it.pageOk) 0 else 1 }, { if (it.tlsOk) 0 else 1 }, { it.pingMs }, { it.ip })

    /** Returns the connect time in ms, or null when the socket never opened. */
    internal fun tcpConnect(ip: String, port: Int, timeoutMs: Int): Long? {
        val started = System.nanoTime()
        val socket = Socket()
        return try {
            socket.tcpNoDelay = true
            protectOutboundSocket(socket) // measure THIS network, not the running tunnel
            socket.connect(InetSocketAddress(ip, port), timeoutMs)
            (System.nanoTime() - started) / 1_000_000
        } catch (e: Exception) {
            null
        } finally {
            runCatching { socket.close() }
        }
    }

    internal data class TlsProbe(val ms: Long, val colo: String?, val status: Int?)

    /**
     * TLS handshake against [ip] with [sni] pinned via SSLParameters (the public
     * SSLSocket API has no setSNIHostName), then an optional HTTP trace request
     * that proves the edge really answers for this SNI.
     *
     * When [antiDpiFragment] is true, wraps the underlying TCP socket so the initial
     * TLS ClientHello record is split using [LocalSniSpoofProxy.splitClientHelloServerlessV52]
     * before hitting the wire.
     */
    internal fun tlsProbe(
        ip: String,
        port: Int,
        sni: String,
        timeoutMs: Int,
        http: Boolean,
        antiDpiFragment: Boolean = false,
        fragmentMode: String = "v52-fragA",
    ): TlsProbe? {
        val started = System.nanoTime()
        var socket: SSLSocket? = null
        var rawUnderlying: Socket? = null
        return try {
            val connectedSocket: SSLSocket = if (antiDpiFragment) {
                val base = Socket().apply {
                    soTimeout = timeoutMs
                    tcpNoDelay = true
                    protectOutboundSocket(this) // measure THIS network, not the running tunnel
                    connect(InetSocketAddress(ip, port), timeoutMs)
                }
                rawUnderlying = base
                val wrapped = AntiDpiFragmentSocketWrapper(base, fragmentMode)
                val factory = SSLSocketFactory.getDefault() as SSLSocketFactory
                (factory.createSocket(wrapped, sni.ifBlank { ip }, port, true) as SSLSocket).apply {
                    soTimeout = timeoutMs
                    if (sni.isNotBlank()) {
                        val params = sslParameters
                        params.serverNames = listOf(SNIHostName(sni))
                        params.endpointIdentificationAlgorithm = null
                        sslParameters = params
                    }
                    startHandshake()
                }
            } else {
                (SSLSocketFactory.getDefault().createSocket() as SSLSocket).apply {
                    soTimeout = timeoutMs
                    tcpNoDelay = true
                    protectOutboundSocket(this) // measure THIS network, not the running tunnel
                    connect(InetSocketAddress(ip, port), timeoutMs)
                    if (sni.isNotBlank()) {
                        val params = sslParameters
                        params.serverNames = listOf(SNIHostName(sni))
                        params.endpointIdentificationAlgorithm = null
                        sslParameters = params
                    }
                    startHandshake()
                }
            }
            socket = connectedSocket
            val ms = (System.nanoTime() - started) / 1_000_000
            if (!http) return TlsProbe(ms, null, null)
            val trace = readTrace(connectedSocket, sni, timeoutMs) ?: return null
            TlsProbe(ms, trace.first, trace.second)
        } catch (e: Exception) {
            null
        } finally {
            runCatching { socket?.close() }
            runCatching { rawUnderlying?.close() }
        }
    }

    /** `GET /cdn-cgi/trace` over the established TLS socket → (colo, status). */
    private fun readTrace(socket: Socket, host: String, timeoutMs: Int): Pair<String, Int>? {
        return try {
            val request = buildString {
                append("GET /cdn-cgi/trace HTTP/1.1\r\n")
                append("Host: ").append(host).append("\r\n")
                append("User-Agent: Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36\r\n")
                append("Accept: */*\r\n")
                append("Connection: close\r\n\r\n")
            }
            socket.getOutputStream().apply {
                write(request.toByteArray())
                flush()
            }
            val reader = BufferedReader(InputStreamReader(socket.getInputStream()))
            val statusLine = reader.readLine() ?: return null
            val status = statusLine.split(' ').getOrNull(1)?.toIntOrNull()
            val body = StringBuilder()
            var line: String?
            var inBody = false
            var guard = 0
            while (guard++ < 200) {
                line = reader.readLine() ?: break
                if (inBody) {
                    body.append(line).append('\n')
                    if (body.length > 4096) break
                } else if (line.isEmpty()) {
                    inBody = true
                }
            }
            val bodyText = body.toString()
            if (isHardRejectedBody(bodyText)) return null
            val colo = Regex("^colo=(\\S+)", RegexOption.MULTILINE).find(bodyText)?.groupValues?.get(1)
            Pair(colo.orEmpty(), status ?: 0)
        } catch (e: Exception) {
            null
        }
    }

    internal data class PageProbe(val ms: Long, val status: Int, val ok: Boolean)

    /**
     * GET /robots.txt with the panel Host/SNI. Proves this IP can serve the worker,
     * unlike TLS + speed.cloudflare.com which only proves the edge transfers bytes.
     */
    internal fun probePageLoad(
        ip: String,
        port: Int,
        host: String,
        timeoutMs: Int = 4000,
        path: String = "/robots.txt",
    ): PageProbe? {
        val h = host.trim()
        if (h.isEmpty() || !isPanelLikeSni(h)) return null
        val started = System.nanoTime()
        val tls = !PLAIN_HTTP_PORTS.contains(port)
        var socket: Socket? = null
        return try {
            val connected: Socket = if (tls) {
                (SSLSocketFactory.getDefault().createSocket() as SSLSocket).apply {
                    soTimeout = timeoutMs
                    tcpNoDelay = true
                    protectOutboundSocket(this)
                    connect(InetSocketAddress(ip, port), timeoutMs)
                    val params = sslParameters
                    params.serverNames = listOf(SNIHostName(h))
                    params.endpointIdentificationAlgorithm = null
                    sslParameters = params
                    startHandshake()
                }
            } else {
                Socket().apply {
                    soTimeout = timeoutMs
                    tcpNoDelay = true
                    protectOutboundSocket(this)
                    connect(InetSocketAddress(ip, port), timeoutMs)
                }
            }
            socket = connected
            val request = buildString {
                append("GET ").append(path).append(" HTTP/1.1\r\n")
                append("Host: ").append(h).append("\r\n")
                append("User-Agent: Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36\r\n")
                append("Accept: */*\r\n")
                append("Connection: close\r\n\r\n")
            }
            connected.getOutputStream().apply { write(request.toByteArray()); flush() }
            val reader = BufferedReader(InputStreamReader(connected.getInputStream()))
            val statusLine = reader.readLine() ?: return null
            val status = statusLine.split(' ').getOrNull(1)?.toIntOrNull() ?: 0
            val body = StringBuilder()
            var line: String?
            var inBody = false
            var guard = 0
            while (guard++ < 200) {
                line = reader.readLine() ?: break
                if (inBody) {
                    body.append(line).append('\n')
                    if (body.length > 4096) break
                } else if (line.isEmpty()) {
                    inBody = true
                }
            }
            val bodyText = body.toString()
            val ms = (System.nanoTime() - started) / 1_000_000
            if (isHardRejectedBody(bodyText)) return PageProbe(ms, status, false)
            if (Regex("error code:\\s*1\\d{3}", RegexOption.IGNORE_CASE).containsMatchIn(bodyText)) {
                return PageProbe(ms, status, false)
            }
            val ok = status in 200..499 && bodyText.isNotBlank()
            PageProbe(ms, status, ok)
        } catch (e: Exception) {
            null
        } finally {
            runCatching { socket?.close() }
        }
    }

    internal data class WsProbe(val ms: Long, val status: Int, val ok: Boolean)

    /**
     * TLS + `GET /ws` with `Upgrade: websocket`. HTTP 101 means this IP can actually
     * tunnel — a page-OK edge that refuses the upgrade is dropped from panel push.
     */
    internal fun probeWsUpgrade(
        ip: String,
        port: Int,
        host: String,
        timeoutMs: Int = 4000,
        path: String = "/ws",
    ): WsProbe? {
        val h = host.trim()
        if (h.isEmpty() || !isPanelLikeSni(h)) return null
        if (PLAIN_HTTP_PORTS.contains(port)) return null
        val started = System.nanoTime()
        var socket: Socket? = null
        return try {
            val connected = (SSLSocketFactory.getDefault().createSocket() as SSLSocket).apply {
                soTimeout = timeoutMs
                tcpNoDelay = true
                protectOutboundSocket(this)
                connect(InetSocketAddress(ip, port), timeoutMs)
                val params = sslParameters
                params.serverNames = listOf(SNIHostName(h))
                params.endpointIdentificationAlgorithm = null
                sslParameters = params
                startHandshake()
            }
            socket = connected
            val key = Base64.getEncoder().encodeToString(ByteArray(16).also { SecureRandom().nextBytes(it) })
            val p = if (path.startsWith("/")) path else "/$path"
            val request = "GET $p HTTP/1.1\r\nHost: $h\r\nUpgrade: websocket\r\nConnection: Upgrade\r\n" +
                "Sec-WebSocket-Key: $key\r\nSec-WebSocket-Version: 13\r\nUser-Agent: Mozilla/5.0\r\n\r\n"
            connected.outputStream.apply { write(request.toByteArray(Charsets.US_ASCII)); flush() }
            val head = readHttpHead(connected.getInputStream())
            val statusLine = head.lineSequence().firstOrNull().orEmpty()
            val status = statusLine.split(' ').getOrNull(1)?.toIntOrNull() ?: 0
            val ms = (System.nanoTime() - started) / 1_000_000
            WsProbe(ms, status, status == 101)
        } catch (e: Exception) {
            null
        } finally {
            runCatching { socket?.close() }
        }
    }

    private fun readHttpHead(input: InputStream): String {
        val out = ByteArrayOutputStream()
        var last4 = 0
        while (out.size() < 16 * 1024) {
            val b = input.read()
            if (b < 0) break
            out.write(b)
            last4 = (last4 shl 8) or b
            if (last4 == 0x0d0a0d0a) break
        }
        return String(out.toByteArray(), Charsets.ISO_8859_1)
    }

    /**
     * Expands one CIDR into up to [limitPerSubnet] candidate hosts. The block is
     * split into equal slices and one host is taken from each; with [random] the
     * host is drawn at a random offset inside its slice, so two scans of the same
     * range test different addresses (range-first walking).
     * Network (`.0`) and broadcast-looking (`.255`) hosts are skipped.
     */
    fun expandSubnet(cidr: String, limitPerSubnet: Int = 80, random: Boolean = false): List<String> {
        val trimmed = cidr.trim()
        if (!trimmed.contains("/")) {
            return if (isValidIpv4(trimmed) || isValidIpv6(trimmed) || isValidHostname(trimmed)) listOf(trimmed) else emptyList()
        }
        if (trimmed.contains(':')) return expandIpv6Subnet(trimmed, limitPerSubnet, random)
        val (ipPart, prefixPart) = trimmed.split("/", limit = 2)
        val prefix = prefixPart.toIntOrNull() ?: return emptyList()
        val ipBytes = ipPart.split(".").map { it.toIntOrNull() ?: return emptyList() }
        if (ipBytes.size != 4 || ipBytes.any { it !in 0..255 } || prefix !in 8..32) return emptyList()
        val ipInt = ipBytes.fold(0L) { acc, b -> (acc shl 8) or (b.toLong() and 0xFF) }
        val hostBits = 32 - prefix
        if (hostBits == 0) return listOf(longToIp(ipInt))
        val netMask = (0xFFFFFFFFL shl hostBits) and 0xFFFFFFFFL
        val network = ipInt and netMask
        val blockSize = 1L shl hostBits.coerceAtMost(20)
        val want = limitPerSubnet.toLong().coerceIn(1L, (blockSize - 1).coerceAtLeast(1L))
        val slice = blockSize.toDouble() / want.toDouble()
        val out = LinkedHashSet<String>()
        for (i in 0 until want) {
            val jitter = if (random) Math.random() * slice else slice / 2.0
            var offset = (i * slice + jitter).toLong().coerceIn(1L, blockSize - 1)
            val last = offset and 0xFF
            if (last == 0L && offset + 1 <= blockSize - 1) offset += 1
            else if (last == 255L && offset - 1 >= 1) offset -= 1
            out.add(longToIp(network + offset))
        }
        return out.toList()
    }

    /**
     * IPv6 CIDR → up to [limitPerSubnet] random hosts inside the prefix. Cloudflare's
     * v6 blocks (2606:4700::/32, 2a06:98c0::/29) answer on every address, so random
     * sampling is as good as walking and finds fresh ones on each run.
     */
    internal fun expandIpv6Subnet(cidr: String, limitPerSubnet: Int, random: Boolean): List<String> {
        val (ipPart, prefixPart) = cidr.split("/", limit = 2)
        val prefix = prefixPart.toIntOrNull() ?: return emptyList()
        if (prefix !in 16..128) return emptyList()
        val base = runCatching { InetAddress.getByName(ipPart) as? Inet6Address }.getOrNull()?.address ?: return emptyList()
        if (prefix == 128) return listOf(InetAddress.getByAddress(base).hostAddress ?: return emptyList())
        val rnd = java.util.Random(if (random) System.nanoTime() else 0x6CA7L)
        val out = LinkedHashSet<String>()
        var guard = 0
        while (out.size < limitPerSubnet.coerceIn(1, 256) && guard++ < limitPerSubnet * 4) {
            val bytes = base.copyOf()
            for (bit in prefix until 128) {
                val byteIndex = bit / 8
                val mask = (0x80 ushr (bit % 8)).toByte()
                val set = rnd.nextBoolean()
                bytes[byteIndex] = if (set) (bytes[byteIndex].toInt() or mask.toInt()).toByte() else (bytes[byteIndex].toInt() and mask.toInt().inv()).toByte()
            }
            // Avoid the all-zero host part (subnet-router anycast) for short prefixes.
            if (prefix <= 64 && bytes.drop(8).all { it == 0.toByte() }) bytes[15] = 1
            InetAddress.getByAddress(bytes).hostAddress?.let { out += it }
        }
        return out.toList()
    }

    fun isValidIpv6(value: String): Boolean =
        value.contains(':') && !value.contains('/') &&
            runCatching { InetAddress.getByName(value) is Inet6Address }.getOrDefault(false)

    /** A bare host name such as `www.visa.com` (scanned by resolving it on the device). */
    fun isValidHostname(value: String): Boolean =
        value.length in 4..253 && !value.contains(':') && !value.contains('/') &&
            value.contains('.') && !value.endsWith('.') &&
            !isValidIpv4(value) &&
            value.split('.').all { label -> label.isNotEmpty() && label.length <= 63 && label.all { it.isLetterOrDigit() || it == '-' } && !label.startsWith('-') && !label.endsWith('-') } &&
            value.substringAfterLast('.').let { tld -> tld.length >= 2 && tld.all(Char::isLetter) }

    /** Splits a free-form "ip, cidr, host, 2606:4700::/32" string into the entries the scanner walks. */
    fun parseRangeList(text: String): List<String> =
        text.split(",", "\n", " ", ";", "\t")
            .map { it.trim().removePrefix("[").removeSuffix("]") }
            .filter { it.isNotEmpty() }
            .filter { part -> if (part.contains("/")) expandSubnet(part, 1).isNotEmpty() else isValidIpv4(part) || isValidIpv6(part) || isValidHostname(part) }

    /** Concrete, always-probed IPv6 edges (the «repo» for v6): well-known
     * Cloudflare anycast addresses that answer TLS on every port we scan.
     * Added to the walk whenever the network really has IPv6 connectivity. */
    val V6_LIBRARY: List<String> = listOf(
        "2a06:98c1:3101::6812:202f",
        "2a06:98c1:3121::7",
        "2606:4700:4700::1111",
        "2606:4700:4700::1001",
        "2606:4700::6810:84e5",
        "2606:4700:d0::a29f:c001",
        "2606:4700:d0::a29f:c002",
        "2606:4700:d0::1",
        "2606:4700:d1::1",
        "2606:4700::6812:1a2e",
        "2606:4700::6812:3ed",
        "2606:4700:3033::6810:84e5",
        "2a06:98c0::6810:84e5",
    )

    /**
     * One row of the «sources» card: which list a scan will actually walk, and how
     * much of it.
     *
     * WHY THIS EXISTS: the owner's report on the scanner was «فک کنم منبع نداره
     * اسکن کنه» (it looks like it has nothing to scan) and «داخل اسکنر ایپی‌های v6
     * نیست». Both are answerable only from the candidate list itself — the screen
     * showed no numbers, so a walk of ~500 addresses looked identical to a walk of
     * zero, and v6 (which IS in the code) is gated behind a connectivity probe, so
     * on a network without v6 the rows simply are not there. This report turns both
     * into visible numbers, and [ScanSource.key] is what the UI toggles.
     */
    data class ScanSource(
        /** Stable id used by the UI and the prefs: `mine` · `cloudflare` · `ipv6` · `iran`. */
        val key: String,
        /** How many distinct addresses this source contributes to the walk. */
        val count: Int,
        /** Whether the scan will walk it at all (off = the owner switched it off). */
        val enabled: Boolean,
        /** True for the v6 source, whose count is 0 unless the network/forced switch allows it. */
        val ipv6: Boolean = false,
    )

    /** The keys of [ScanSource] in walk order. */
    val SCAN_SOURCE_KEYS: List<String> = listOf("mine", "cloudflare", "ipv6", "iran")

    /**
     * The candidate list, kept per source instead of flattened.
     *
     * Same order and same content as the historical [buildCandidateList] — user
     * ranges first (range-first scanner), then the built-in Cloudflare ranges (only
     * when the owner typed no CIDR of their own), then v6, then the Iran/community
     * collections. v6 is derived from the v4 pool we already believe in, then the
     * /48s that really answer, then the static library, because sampling the whole
     * /32 (2^96 addresses) found nothing.
     */
    internal fun sourceCandidates(options: ScanOptions): LinkedHashMap<String, List<String>> {
        val perRange = options.perRange.coerceIn(1, 256)
        val out = LinkedHashMap<String, List<String>>()
        val custom = parseRangeList(options.customSubnets)
        val mine = linkedSetOf<String>()
        custom.forEach { part ->
            if (part.contains("/")) mine += expandSubnet(part, perRange, options.randomSample) else mine += part
        }
        val cloudflare = linkedSetOf<String>()
        if (options.includeBuiltin && custom.none { it.contains("/") }) {
            BUILTIN_RANGES.forEach { cidr -> cloudflare += expandSubnet(cidr, perRange, options.randomSample) }
        }
        val ipv6 = linkedSetOf<String>()
        if (options.includeIpv6) {
            val v4Pool = (mine + cloudflare).filter { isValidIpv4(it) }.take(120)
            v4Pool.forEach { v4 -> ipv6 += deriveIpv6Candidates(v4) }
            IPV6_SUBNETS.forEach { cidr -> ipv6 += expandSubnet(cidr, perRange, options.randomSample) }
            ipv6 += V6_LIBRARY
        }
        val iran = linkedSetOf<String>()
        if (options.includeIranLibrary) {
            iran += IRAN_LIBRARY
            iran += CommunityIpLibrary.ips
        }
        if (!options.includeIpv6) {
            // No usable v6 on this network → drop v6 literals/ranges the user typed too.
            mine.removeAll { isIpv6(it) }
            cloudflare.removeAll { isIpv6(it) }
            ipv6.clear()
            iran.removeAll { isIpv6(it) }
        }
        out["mine"] = mine.toList()
        out["cloudflare"] = cloudflare.toList()
        out["ipv6"] = ipv6.toList()
        out["iran"] = iran.toList()
        return out
    }

    /**
     * What the next scan will walk, one row per source — the numbers the UI shows
     * before (and after) a run, so «منبع ندارد» becomes answerable on the device.
     * `enabled` is false for a source the owner switched off, and for v6 when the
     * connectivity gate (or the forced switch) keeps it out.
     */
    fun sourceReport(options: ScanOptions): List<ScanSource> {
        val byKey = sourceCandidates(options)
        val custom = parseRangeList(options.customSubnets)
        return SCAN_SOURCE_KEYS.map { key ->
            val list = byKey[key].orEmpty()
            ScanSource(
                key = key,
                count = list.size,
                enabled = when (key) {
                    "mine" -> custom.isNotEmpty()
                    "cloudflare" -> options.includeBuiltin && custom.none { it.contains("/") }
                    "ipv6" -> options.includeIpv6 && list.isNotEmpty()
                    else -> options.includeIranLibrary
                },
                ipv6 = key == "ipv6",
            )
        }
    }

    internal fun buildCandidateList(options: ScanOptions): List<String> {
        val ips = linkedSetOf<String>()
        sourceCandidates(options).values.forEach { ips += it }
        return ips.shuffled()
    }

    fun isValidIpv4(ip: String): Boolean =
        ip.split(".").let { p -> p.size == 4 && p.all { it.toIntOrNull() in 0..255 } }

    private fun cidrContains(ip: String, cidr: String): Boolean {
        val (baseText, prefixText) = cidr.split("/", limit = 2).let { parts ->
            if (parts.size != 2) return false
            parts[0] to parts[1]
        }
        val base = baseText.split('.').map { it.toLongOrNull() ?: return false }
        val value = ip.split('.').map { it.toLongOrNull() ?: return false }
        val prefix = prefixText.toIntOrNull() ?: return false
        if (base.size != 4 || value.size != 4 || prefix !in 0..32) return false
        val baseLong = base.fold(0L) { acc, octet -> (acc shl 8) or (octet and 0xFF) }
        val valueLong = value.fold(0L) { acc, octet -> (acc shl 8) or (octet and 0xFF) }
        val mask = if (prefix == 0) 0L else (0xFFFFFFFFL shl (32 - prefix)) and 0xFFFFFFFFL
        return (baseLong and mask) == (valueLong and mask)
    }

    private fun longToIp(v: Long): String =
        listOf(24, 16, 8, 0).joinToString(".") { "${((v shr it) and 0xFF)}" }

    private val HARD_REJECT_PATTERNS: List<String> = listOf(
        "error 1034",
        "error 1001",
        "error 1002",
        "error 1003",
        "error 1016",
        "error 1033",
        "edge ip restricted",
        "direct ip access not allowed",
        "peyvandha.ir",
        "internet.ir",
        "10.10.34.",
        "cra.ir",
    )

    /**
     * Returns true when an HTTP response body contains Iranian ISP censorship block-page
     * markers (`peyvandha.ir`, `10.10.34.*`) or Cloudflare edge restriction errors (`error 1034`, `1003`).
     */
    fun isHardRejectedBody(body: String): Boolean {
        if (body.isBlank()) return false
        val lower = body.lowercase()
        return HARD_REJECT_PATTERNS.any { lower.contains(it) }
    }

    /**
     * Identifies the CDN/Provider or domestic whitelist network for a scanned IP so
     * non-Cloudflare whitelist IPs display their real network badge in the scanner table.
     */
    fun detectEdgeLabelForIp(ip: String, colo: String?): String {
        val clean = ip.trim().removeSurrounding("[", "]")
        return when {
            clean.startsWith("185.143.23") || clean.startsWith("94.182.182.") || clean.startsWith("37.152.182.") ->
                "🇮🇷 ArvanCloud Whitelist"
            clean.startsWith("185.239.10") || clean.startsWith("5.144.130.") ->
                "🇮🇷 Derak Cloud Whitelist"
            clean.startsWith("185.141.21") ->
                "🇮🇷 ParsPack Whitelist"
            clean.startsWith("185.166.10") ->
                "🇮🇷 Sotoon Cloud Whitelist"
            clean.startsWith("151.101.") || clean.startsWith("146.75.") ->
                "🟪 Fastly Anycast Whitelist"
            clean.startsWith("185.199.10") || clean.startsWith("140.82.121.") ->
                "🟪 GitHub / Fastly Edge"
            clean.startsWith("23.215.") || clean.startsWith("23.212.") || clean.startsWith("92.123.") || clean.startsWith("2.22.") ->
                "🟦 Akamai Edge Whitelist"
            clean.startsWith("34.143.") || clean.startsWith("142.250.") || clean.startsWith("216.239.") ->
                "🟩 Google Cloud Edge"
            clean.startsWith("204.79.197.") || clean.startsWith("13.107.") ->
                "🟨 Microsoft Azure Edge"
            clean.startsWith("13.224.") || clean.startsWith("99.83.") || clean.startsWith("75.2.60.") ->
                "🟨 AWS CloudFront / Global Accelerator"
            clean.startsWith("92.223.") ->
                "🟨 Gcore CDN Edge"
            clean.startsWith("76.76.21.") ->
                "☁️ Vercel Edge"
            clean.startsWith("216.24.57.") ->
                "☁️ Render Edge"
            clean.startsWith("66.241.12") ->
                "☁️ Fly.io Edge"
            !colo.isNullOrBlank() -> "Cloudflare ($colo)"
            else -> "Cloudflare edge"
        }
    }

    fun detectCountryCodeForWhitelistIp(ip: String): String? {
        val clean = ip.trim().removeSurrounding("[", "]")
        return when {
            clean.startsWith("185.143.23") || clean.startsWith("94.182.182.") ||
                clean.startsWith("37.152.182.") || clean.startsWith("185.239.10") ||
                clean.startsWith("5.144.130.") || clean.startsWith("185.141.21") ||
                clean.startsWith("185.166.10") -> "IR"
            clean.startsWith("92.123.") || clean.startsWith("92.223.") -> "DE"
            clean.startsWith("151.101.") || clean.startsWith("146.75.") ||
                clean.startsWith("185.199.10") || clean.startsWith("140.82.121.") ||
                clean.startsWith("23.215.") || clean.startsWith("23.212.") ||
                clean.startsWith("34.143.") || clean.startsWith("142.250.") ||
                clean.startsWith("204.79.197.") || clean.startsWith("76.76.21.") ||
                clean.startsWith("216.24.57.") || clean.startsWith("66.241.12") -> "US"
            else -> null
        }
    }

    /**
     * Curated Whitelist & Multi-CDN target preset for 1-tap scanner configuration.
     */
    data class WhitelistRangePreset(
        val id: String,
        val badge: String,
        val titleFa: String,
        val titleEn: String,
        val summaryFa: String,
        val summaryEn: String,
        val cidrs: List<String>,
        val recommendedSni: String,
        val fallbackSnis: List<String>,
        val recommendedPorts: List<Int> = listOf(443),
    ) {
        val rangesText: String get() = cidrs.joinToString(", ")
    }

    val WHITELIST_AND_CDN_RANGE_PRESETS: List<WhitelistRangePreset> = listOf(
        WhitelistRangePreset(
            id = "iran-whitelist",
            badge = "🇮🇷 سفید ایران / نت ملی",
            titleFa = "🇮🇷 آی‌پی‌ها و رنج‌های سفید داخل ایران (آروان / دراک / پارس‌پک / ستون)",
            titleEn = "🇮🇷 Iran Domestic Whitelist Ranges (Arvan / Derak / ParsPack / Sotoon)",
            summaryFa = "مخصوص شرایط نت ملی و قطعی بین‌الملل: اسکن رنج‌های CDN داخلی و درگاه‌های سفید برای ریورس تانل، پل داخلی و اسپوفینگ.",
            summaryEn = "For Net Melli & international blackouts: scans domestic CDN & gateway ranges for reverse bridges and spoofing.",
            cidrs = listOf(
                "185.143.232.0/22",
                "94.182.182.0/24",
                "37.152.182.0/24",
                "185.239.104.0/22",
                "5.144.130.0/24",
                "185.141.212.0/22",
                "185.166.104.0/22",
                "185.143.232.1",
                "185.239.104.1",
            ),
            recommendedSni = "ebanksepah.ir",
            fallbackSnis = listOf(
                "ebanksepah.ir",
                "shaparak.ir",
                "bale.ai",
                "rubika.ir",
                "aparat.com",
                "digikala.com",
                "edge01.82.ir.cdn.ir",
                "derak.cloud",
            ),
            recommendedPorts = listOf(443, 8443, 2053),
        ),
        WhitelistRangePreset(
            id = "fastly-github-whitelist",
            badge = "🟪 فستلی و گیت‌هاب سفید",
            titleFa = "🟪 رنج‌های سفید فستلی و گیت‌هاب (PyPI / jsDelivr / GitHub CDN)",
            titleEn = "🟪 Fastly & GitHub Whitelist Ranges (PyPI / jsDelivr / GitHub CDN)",
            summaryFa = "رنج‌های باز توسعه‌دهندگان که حتی در زمان اختلال شدید کلادفلر برای فرانتینگ، رددیت و دانلود کانفیگ باز می‌مانند.",
            summaryEn = "Developer-whitelisted Fastly & GitHub ranges that stay open when Cloudflare is throttled.",
            cidrs = listOf(
                "151.101.1.0/24",
                "151.101.65.0/24",
                "151.101.129.0/24",
                "151.101.193.0/24",
                "146.75.32.0/24",
                "185.199.108.0/22",
                "140.82.121.0/24",
                "151.101.1.195",
                "151.101.65.195",
                "185.199.108.154",
                "185.199.108.133",
                "140.82.121.6",
            ),
            recommendedSni = "pypi.org",
            fallbackSnis = listOf(
                "pypi.org",
                "github.githubassets.com",
                "fastly.jsdelivr.net",
                "www.python.org",
                "raw.githubusercontent.com",
            ),
            recommendedPorts = listOf(443),
        ),
        WhitelistRangePreset(
            id = "akamai-google-azure",
            badge = "🟦 آکامای / گوگل / آژور / Gcore",
            titleFa = "🟦 لبه‌های سفید غیرکلادفلر (Akamai / Google / Azure / CloudFront / Gcore)",
            titleEn = "🟦 Non-Cloudflare Whitelist Edges (Akamai / Google / Azure / CloudFront / Gcore)",
            summaryFa = "اسکن لبه‌های اپل، ادوبی، گوگل API، مایکروسافت آژور و Gcore برای عبور از مسدودی AS13335 کلادفلر.",
            summaryEn = "Scans Apple/Adobe Akamai, Google APIs, Azure, and Gcore edges to bypass Cloudflare AS13335 blocks.",
            cidrs = listOf(
                "23.215.0.0/24",
                "23.212.250.0/24",
                "92.123.102.0/24",
                "2.22.250.0/24",
                "34.143.72.0/24",
                "142.250.185.0/24",
                "204.79.197.0/24",
                "13.224.163.0/24",
                "92.223.84.0/24",
                "23.215.0.206",
                "34.143.72.2",
                "142.250.185.206",
                "204.79.197.200",
                "92.223.84.84",
            ),
            recommendedSni = "www.googleapis.com",
            fallbackSnis = listOf(
                "www.googleapis.com",
                "a248.e.akamai.net",
                "www.apple.com",
                "www.microsoft.com",
                "gcore.com",
                "d1.cloudfront.net",
            ),
            recommendedPorts = listOf(443),
        ),
        WhitelistRangePreset(
            id = "paas-serverless",
            badge = "☁️ پلتفرم‌های ابری PaaS",
            titleFa = "☁️ پلتفرم‌های ابری و Serverless (Vercel / Render / Fly.io / Railway / Netlify)",
            titleEn = "☁️ Serverless & PaaS Platforms (Vercel / Render / Fly.io / Railway / Netlify)",
            summaryFa = "کشف آی‌پی‌های ورودی پلتفرم‌های ابری که گواهی Wildcard معتبر برای اپ‌ها و ورکرها ارائه می‌کنند.",
            summaryEn = "Finds front IPs of PaaS platforms serving valid wildcard certificates for hosted apps.",
            cidrs = listOf(
                "76.76.21.0/24",
                "216.24.57.0/24",
                "66.241.124.0/24",
                "66.241.125.0/24",
                "75.2.60.0/24",
                "99.83.190.0/24",
                "104.18.2.0/24",
            ),
            recommendedSni = "vercel.app",
            fallbackSnis = listOf(
                "vercel.app",
                "onrender.com",
                "fly.dev",
                "up.railway.app",
                "netlify.app",
                "koyeb.app",
                "workers.dev",
                "pages.dev",
            ),
            recommendedPorts = listOf(443),
        ),
        WhitelistRangePreset(
            id = "cf-golden-ff-v6",
            badge = "🔥 طلایی F&F + IPv6",
            titleFa = "🔥 لبه‌های طلایی کلادفلر (ایرانسل F&F + همراه اول IPv6)",
            titleEn = "🔥 Golden Cloudflare Edges (Irancell F&F + MCI IPv6)",
            summaryFa = "رنج‌های طلایی و کم‌حساسیت کلادفلر مخصوص فایروال ایرانسل (188.114.96.0/20 و 162.159.192.0/24) و IPv6 همراه اول.",
            summaryEn = "Golden low-DPI Cloudflare subnets tuned for Irancell F&F and MCI IPv6 firewalls.",
            cidrs = listOf(
                "188.114.96.0/20",
                "162.159.192.0/24",
                "162.159.128.0/20",
                "172.67.73.0/24",
                "104.18.2.0/24",
                "188.114.98.0",
                "162.159.192.1",
                "172.67.73.163",
                "104.18.2.161",
            ),
            recommendedSni = "speed.cloudflare.com",
            fallbackSnis = listOf(
                "speed.cloudflare.com",
                "challenges.cloudflare.com",
                "radar.cloudflare.com",
                "www.cloudflare.com",
                "skk.moe",
            ),
            recommendedPorts = CLOUDFLARE_TLS_6_PORTS,
        ),
        WhitelistRangePreset(
            id = "cf-full-anycast",
            badge = "🌐 کل کلادفلر (۱۹ رنج)",
            titleFa = "🌐 همه ۱۹ رنج اصلی کلادفلر Anycast",
            titleEn = "🌐 All 19 Standard Cloudflare Anycast Ranges",
            summaryFa = "بازگردانی به ۱۹ رنج کامل کلادفلر برای اسکن عمومی روی تمام پورت‌ها.",
            summaryEn = "Restores all 19 official Cloudflare IPv4 anycast blocks.",
            cidrs = DEFAULT_RANGES,
            recommendedSni = "skk.moe",
            fallbackSnis = listOf(
                "skk.moe",
                "speed.cloudflare.com",
                "www.speedtest.net",
                "cdnjs.cloudflare.com",
            ),
            recommendedPorts = DEFAULT_SCAN_PORTS,
        ),
    )

    /**
     * Expands ±[radius] neighbor hosts in the same `/24` (IPv4) or `/64` (IPv6) around
     * verified golden/whitelist IPs so users can harvest dozens of clean sibling IPs in seconds.
     */
    fun expandAroundGoldenHits(seeds: List<String>, radius: Int = 24): List<String> {
        val safeRadius = radius.coerceIn(2, 120)
        val out = LinkedHashSet<String>()
        for (raw in seeds) {
            val ip = raw.trim().removeSurrounding("[", "]").substringBefore(':')
            if (isValidIpv4(ip)) {
                val parts = ip.split(".")
                val prefix3 = parts.take(3).joinToString(".")
                val last = parts[3].toIntOrNull() ?: continue
                for (delta in -safeRadius..safeRadius) {
                    if (delta == 0) continue
                    val cand = last + delta
                    if (cand in 1..254) {
                        out += "$prefix3.$cand"
                    }
                }
            } else if (isIpv6(raw)) {
                val cleanV6 = raw.trim().removeSurrounding("[", "]")
                val head = if (cleanV6.contains("::")) cleanV6.substringBefore("::") + "::"
                else cleanV6.split(":").take(4).joinToString(":") + "::"
                for (k in 1..safeRadius.coerceAtMost(32)) {
                    val candidate = head + Integer.toHexString(k)
                    if (isValidIpv6(candidate)) out += candidate
                }
            }
        }
        return out.toList()
    }

    /**
     * Socket wrapper that intercepts the first TLS ClientHello (`0x16 0x03 ...`) written by
     * `SSLSocket.startHandshake()` and splits it via [LocalSniSpoofProxy.splitClientHelloServerlessV52]
     * so DPI boxes cannot reassemble the SNI during clean-IP / whitelist scanning.
     */
    private class AntiDpiFragmentSocketWrapper(
        private val delegate: Socket,
        private val fragmentMode: String,
    ) : Socket() {
        private var firstHandshakeSplitDone = false

        override fun isConnected(): Boolean = delegate.isConnected
        override fun isClosed(): Boolean = delegate.isClosed
        override fun isBound(): Boolean = delegate.isBound
        override fun getInetAddress(): InetAddress? = delegate.inetAddress
        override fun getLocalAddress(): InetAddress = delegate.localAddress
        override fun getPort(): Int = delegate.port
        override fun getLocalPort(): Int = delegate.localPort
        override fun getRemoteSocketAddress() = delegate.remoteSocketAddress
        override fun getLocalSocketAddress() = delegate.localSocketAddress
        override fun setSoTimeout(timeout: Int) { delegate.soTimeout = timeout }
        override fun getSoTimeout(): Int = delegate.soTimeout
        override fun setTcpNoDelay(on: Boolean) { delegate.tcpNoDelay = on }
        override fun getTcpNoDelay(): Boolean = delegate.tcpNoDelay
        override fun getInputStream() = delegate.getInputStream()

        override fun getOutputStream(): java.io.OutputStream {
            val rawOut = delegate.getOutputStream()
            return object : java.io.FilterOutputStream(rawOut) {
                override fun write(b: ByteArray, off: Int, len: Int) {
                    if (!firstHandshakeSplitDone && len >= 6 &&
                        (b[off].toInt() and 0xFF) == 0x16 &&
                        (b[off + 1].toInt() and 0xFF) == 0x03
                    ) {
                        firstHandshakeSplitDone = true
                        val packet = b.copyOfRange(off, off + len)
                        val chunks: List<ByteArray> = if (fragmentMode.equals("sni-multi", ignoreCase = true)) {
                            LocalSniSpoofProxy.splitClientHelloMultiChunkAtSni(packet)
                        } else {
                            val cleanVar = if (fragmentMode.contains("fragB", ignoreCase = true)) "fragB" else "fragA"
                            LocalSniSpoofProxy.splitClientHelloServerlessV52(packet, fragVariant = cleanVar)
                        }
                        for ((idx, bytes) in chunks.withIndex()) {
                            if (bytes.isEmpty()) continue
                            rawOut.write(bytes)
                            rawOut.flush()
                            if (idx < chunks.lastIndex) {
                                runCatching { Thread.sleep(1L) }
                            }
                        }
                    } else {
                        rawOut.write(b, off, len)
                    }
                }
            }
        }

        override fun close() {
            delegate.close()
        }
    }
}

/** Executes [block] on the IO dispatcher, used by the scanner UI helper below. */
internal suspend fun <T> onIo(block: () -> T): T = withContext(Dispatchers.IO) { block() }

fun String.toFlagEmoji(): String {
    if (length != 2) return "🌐"
    return uppercase().map { 0x1F1E6 + (it - 'A') }.joinToString("") { String(Character.toChars(it)) }
}
