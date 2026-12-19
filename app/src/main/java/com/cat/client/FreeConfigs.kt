package com.cat.client

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.InetSocketAddress
import java.net.Proxy
import java.net.Socket
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Base64
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/**
 * FreeConfigs — public, community-maintained config sources.
 *
 * Every source is HTTPS and serves either plain share-links or a base64 blob of
 * share-links. GitHub raw URLs are declared through [githubSource], which queues
 * several mirrors (raw → jsDelivr → ghproxy → gitmirror) because
 * raw.githubusercontent.com is regularly blocked inside Iran; the first mirror
 * that answers wins. The Freevlessnode source is a GitHub Pages site whose files
 * are named by date, so [dailyDatedSite] tries today and the previous few days.
 */
object FreeConfigs {

    /** Protocol prefixes we know how to turn into Route Profiles. */
    private val SHARE_PREFIXES = listOf(
        "vless://", "vmess://", "trojan://", "ss://", "ssr://",
        "hysteria2://", "hy2://", "hysteria://", "tuic://", "wireguard://", "wg://", "warp://",
    )

    data class FreeSource(
        val id: String,
        val nameEn: String,
        val nameFa: String,
        /** Candidate URLs, tried in order until one answers. */
        val urls: List<String>,
        /** Cap on links taken from this source (keeps big aggregators manageable). */
        val limit: Int = 250,
    )

    data class FreeEntry(
        val link: String,
        val tag: String,
        val sourceId: String,
        val sourceNameFa: String,
        val protocol: String,
        val host: String,
    )

    data class FetchReport(
        val entries: List<FreeEntry>,
        val sourcesOk: List<String>,
        val sourcesFailed: List<String>,
        val healthyCount: Int = -1,
        val testedCount: Int = 0,
    )

    /**
     * Raw GitHub plus the mirror chain that survives Iranian ISPs. raw.githubusercontent
     * is regularly blocked, so every jsDelivr edge, two GitHub proxies and two
     * git mirrors are queued; the first one that answers wins.
     */
    private fun githubSource(
        id: String,
        nameEn: String,
        nameFa: String,
        owner: String,
        repo: String,
        branch: String,
        path: String,
        limit: Int = 250,
    ): FreeSource {
        val raw = "https://raw.githubusercontent.com/$owner/$repo/$branch/$path"
        val mirrors = listOf(
            "https://cdn.jsdelivr.net/gh/$owner/$repo@$branch/$path",
            "https://fastly.jsdelivr.net/gh/$owner/$repo@$branch/$path",
            "https://gcore.jsdelivr.net/gh/$owner/$repo@$branch/$path",
            "https://testingcf.jsdelivr.net/gh/$owner/$repo@$branch/$path",
            "https://cdn.statically.io/gh/$owner/$repo/$branch/$path",
            "https://raw.githack.com/$owner/$repo/$branch/$path",
            "https://ghproxy.net/$raw",
            "https://gh-proxy.com/$raw",
            "https://ghfast.top/$raw",
            "https://raw.gitmirror.com/$owner/$repo/$branch/$path",
            "https://raw.githubusercontent.com".let { raw },
        )
        return FreeSource(id, nameEn, nameFa, mirrors.distinct(), limit)
    }

    /**
     * Freevlessnode (github.io) publishes `uploads/YYYY/MM/{0..4}-YYYYMMDD.txt`
     * every day. We ask for today and the previous [days] days.
     */
    private fun freevlessnodeSource(baseUrl: String, days: Int = 3, filesPerDay: Int = 5): FreeSource {
        val urls = mutableListOf<String>()
        val format = SimpleDateFormat("yyyyMMdd", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }
        val month = SimpleDateFormat("yyyy/MM", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }
        val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        repeat(days) { offset ->
            val date = calendar.time
            for (index in 0 until filesPerDay) {
                urls += "${baseUrl.trimEnd('/')}/uploads/${month.format(date)}/$index-${format.format(date)}.txt"
            }
            calendar.add(Calendar.DAY_OF_MONTH, -1)
        }
        return FreeSource(
            id = "freevlessnode",
            nameEn = "🐱 Cat Feed · Daily",
            nameFa = "🐱 Cat Feed · روزانه",
            urls = urls,
            limit = 400,
        )
    }

    /** Sources that were reachable at the time of writing (verified against the GitHub API). */
    fun sources(baseUrl: String = DEFAULT_FREEVLESSNODE_BASE): List<FreeSource> = buildList {
        add(freevlessnodeSource(baseUrl))
        for ((n, community) in CommunitySourceRegistry.sources.mapNotNull(CommunitySourceRegistry::validate).withIndex()) {
            add(
                FreeSource(
                    id = community.id,
                    // Only Cat names on screen; the source and its license stay recorded in CommunitySourceRegistry.
                    nameEn = "🐱 Cat Feed · Community ${n + 1}",
                    nameFa = "🐱 Cat Feed · جامعه ${n + 1}",
                    urls = listOf(community.url),
                    limit = 250,
                ),
            )
        }
        add(
            githubSource(
                "morpheusadam", "🐱 Cat Feed · Measured", "🐱 Cat Feed · تست‌شده",
                "morpheusadam", "v2ray-config", "main", "subs/bundles/mini.txt", limit = 200,
            ),
        )
        add(
            githubSource(
                "morpheusadam-iran", "🐱 Cat Feed · Iran", "🐱 Cat Feed · ویژهٔ ایران",
                "morpheusadam", "v2ray-config", "main", "subs/bundles/iran.txt", limit = 300,
            ),
        )
        add(
            githubSource(
                "radikal", "🐱 Cat Feed · VLESS", "🐱 Cat Feed · VLESS",
                "0xRadikal", "Free-v2ray-Configs", "main", "protocols/vless.txt", limit = 220,
            ),
        )
        add(
            githubSource(
                "epodonios", "🐱 Cat Feed · Collector", "🐱 Cat Feed · مجموعه",
                "Epodonios", "v2ray-configs", "main", "All_Configs_Sub.txt", limit = 220,
            ),
        )
        add(
            githubSource(
                "aliilapro", "🐱 Cat Feed · Mixed", "🐱 Cat Feed · ترکیبی",
                "ALIILAPRO", "v2rayNG-Config", "main", "server.txt", limit = 200,
            ),
        )
        add(
            githubSource(
                "mahdibland", "🐱 Cat Feed · Shadowsocks", "🐱 Cat Feed · شدوساکس",
                "mahdibland", "ShadowsocksAggregator", "master", "Eternity.txt", limit = 150,
            ),
        )
        add(
            githubSource(
                "aras-free-warp", "🐱 Cat Feed · WARP", "🐱 Cat Feed · وارپ رایگان",
                "ArasTey", "ArasClient", "main", "free-sub-list.txt", limit = 20,
            ),
        )
        add(
            githubSource(
                "radikal-top100", "🐱 Cat Feed · Top 100", "🐱 Cat Feed · ۱۰۰تای برتر",
                "0xRadikal", "Free-v2ray-Configs", "main", "top100.txt", limit = 120,
            ),
        )
        add(
            githubSource(
                "mahdibland-v2ray", "🐱 Cat Feed · V2Ray mix", "🐱 Cat Feed · میکس V2Ray",
                "mahdibland", "V2RayAggregator", "master", "Eternity", limit = 220,
            ),
        )
        add(
            githubSource(
                "barry-far", "🐱 Cat Feed · Sub1", "🐱 Cat Feed · ساب ۱",
                "barry-far", "V2ray-Config", "main", "Sub1.txt", limit = 220,
            ),
        )
        add(
            githubSource(
                "hiztin-1", "🐱 Cat Feed · PO 1", "🐱 Cat Feed · PO ۱",
                "hiztin", "VLESS-PO-GRIBI", "main", "deploy/subscriptions/1.txt", limit = 220,
            ),
        )
        add(
            githubSource(
                "hiztin-2", "🐱 Cat Feed · PO 2", "🐱 Cat Feed · PO ۲",
                "hiztin", "VLESS-PO-GRIBI", "main", "deploy/subscriptions/2.txt", limit = 220,
            ),
        )
        add(
            githubSource(
                "igareck-rus", "🐱 Cat Feed · RU mobile", "🐱 Cat Feed · موبایل روسیه",
                "igareck", "vpn-configs-for-russia", "main", "BLACK_VLESS_RUS_mobile.txt", limit = 200,
            ),
        )
        add(
            githubSource(
                "zieng2", "🐱 Cat Feed · Universal", "🐱 Cat Feed · یونیورسال",
                "zieng2", "wl", "main", "vless_universal.txt", limit = 220,
            ),
        )
        add(
            githubSource(
                "ripaojiedian", "🐱 Cat Feed · Freenode", "🐱 Cat Feed · فرینود",
                "ripaojiedian", "freenode", "main", "sub", limit = 220,
            ),
        )
        add(
            githubSource(
                "pawdroid", "🐱 Cat Feed · Free servers", "🐱 Cat Feed · سرور رایگان",
                "Pawdroid", "Free-servers", "main", "sub", limit = 200,
            ),
        )
        add(
            githubSource(
                "peasoft", "🐱 Cat Feed · NoMoreWalls", "🐱 Cat Feed · بدون دیوار",
                "peasoft", "NoMoreWalls", "master", "list.txt", limit = 220,
            ),
        )
        add(
            githubSource(
                "roosterkid", "🐱 Cat Feed · Open proxy", "🐱 Cat Feed · پراکسی باز",
                "roosterkid", "openproxylist", "main", "V2RAY_RAW.txt", limit = 220,
            ),
        )
        add(
            githubSource(
                "aviamastersgh", "🐱 Cat Feed · RU verified", "🐱 Cat Feed · روسیه تأییدشده",
                "aviamastersgh", "vpn-free-russia", "main", "verified_configs.txt", limit = 200,
            ),
        )
        add(httpsSource("free-nodes-io", "🐱 Cat Feed · Pages", "🐱 Cat Feed · پیجز", "https://735754647.github.io/Free-Nodes/v2ray.txt"))
        add(
            githubSource(
                "lalatinahub", "🐱 Cat Feed · Mineral", "🐱 Cat Feed · مینرال",
                "LalatinaHub", "Mineral", "master", "result/nodes", limit = 220,
            ),
        )
        add(
            githubSource(
                "alirewa", "🐱 Cat Feed · Sub pack", "🐱 Cat Feed · پک ساب",
                "Alirewa", "V2ray-Configs", "main", "sub1.txt", limit = 220,
            ),
        )
        add(httpsSource("radarhub", "🐱 Cat Feed · Radar", "🐱 Cat Feed · رادار", "https://radarhub.top/v2ray.txt"))
        add(
            githubSource(
                "configforge-all", "🐱 Cat Feed · ConfigForge", "🐱 Cat Feed · ConfigForge",
                "ShatakVPN", "ConfigForge-V2Ray", "main", "configs/all.txt", limit = 250,
            ),
        )
        add(
            githubSource(
                "configforge-vless", "🐱 Cat Feed · ConfigForge VLESS", "🐱 Cat Feed · ConfigForge VLESS",
                "ShatakVPN", "ConfigForge-V2Ray", "main", "configs/vless.txt", limit = 220,
            ),
        )
        add(
            githubSource(
                "v2raycollector-iran", "🐱 Cat Feed · Iran mix", "🐱 Cat Feed · میکس ایران",
                "youfoundamin", "V2rayCollector", "main", "mixed_iran.txt", limit = 220,
            ),
        )
        add(
            githubSource(
                "multiproxy-fetcher", "🐱 Cat Feed · Multi", "🐱 Cat Feed · چندمنبع",
                "4n0nymou3", "multi-proxy-config-fetcher", "main", "configs/proxy_configs.txt", limit = 220,
            ),
        )
        add(
            githubSource(
                "proxycollector", "🐱 Cat Feed · Collector 2", "🐱 Cat Feed · کالکتور ۲",
                "Mahdi0024", "ProxyCollector", "master", "sub/proxies.txt", limit = 200,
            ),
        )
        add(
            githubSource(
                "solispirit", "🐱 Cat Feed · All configs", "🐱 Cat Feed · همه کانفیگ‌ها",
                "SoliSpirit", "v2ray-configs", "main", "all_configs.txt", limit = 220,
            ),
        )
        add(
            githubSource(
                "hin-vpn", "🐱 Cat Feed · HiN", "🐱 Cat Feed · HiN",
                "DiDiten", "HiN-VPN", "main", "subscription/hiddify/mix", limit = 200,
            ),
        )
        add(
            githubSource(
                "ermaozi", "🐱 Cat Feed · Daily sub", "🐱 Cat Feed · ساب روزانه",
                "ermaozi", "get_subscribe", "main", "subscribe/v2ray.txt", limit = 200,
            ),
        )
        add(
            githubSource(
                "openray", "🐱 Cat Feed · OpenRay", "🐱 Cat Feed · OpenRay",
                "sakha1370", "OpenRay", "main", "output/all_valid_proxies.txt", limit = 200,
            ),
        )
        add(
            githubSource(
                "cidvpn", "🐱 Cat Feed · CID", "🐱 Cat Feed · CID",
                "CidVpn", "cid-vpn-config", "main", "general.txt", limit = 180,
            ),
        )
    }

    private fun httpsSource(
        id: String,
        nameEn: String,
        nameFa: String,
        url: String,
        limit: Int = 250,
    ): FreeSource = FreeSource(id, nameEn, nameFa, listOf(url), limit)

    const val DEFAULT_FREEVLESSNODE_BASE = "https://freevlessnode.github.io"

    /**
     * Fetches every source, de-duplicates by link and returns entries tagged with
     * source and protocol. [onProgress] receives (sourceNameFa, done, total).
     */
    suspend fun fetchAll(
        context: Context,
        baseUrl: String = DEFAULT_FREEVLESSNODE_BASE,
        useTunnel: Boolean = false,
        onProgress: ((String, Int, Int) -> Unit)? = null,
    ): FetchReport = withContext(Dispatchers.IO) {
        val list = sources(baseUrl)
        val communityById = CommunitySourceRegistry.sources.associateBy { it.id }
        val communityFetcher = CommunitySourceFetcher()
        val done = java.util.concurrent.atomic.AtomicInteger(0)
        onProgress?.invoke(list.firstOrNull()?.nameFa.orEmpty(), 0, list.size)
        // All sources in parallel; inside each source the mirrors race (first body wins).
        val results = list.map { source ->
            async {
                val communitySource = if (!useTunnel) communityById[source.id] else null
                val links = if (communitySource != null) {
                    val fetched = withTimeoutOrNull(SOURCE_BUDGET_MS) {
                        when (val res = communityFetcher.fetch(communitySource)) {
                            is CommunityFetchResult.Success -> res.links.take(source.limit)
                            is CommunityFetchResult.Failure -> null
                        }
                    }
                    fetched ?: withTimeoutOrNull(SOURCE_BUDGET_MS) { fetchFirstWorkingRaced(source.urls, useTunnel) }
                        ?.let { extractLinks(it).take(source.limit) }
                        .orEmpty()
                } else {
                    val text = withTimeoutOrNull(SOURCE_BUDGET_MS) { fetchFirstWorkingRaced(source.urls, useTunnel) }
                    text?.let { extractLinks(it).take(source.limit) }.orEmpty()
                }
                val finished = done.incrementAndGet()
                onProgress?.invoke(source.nameFa, finished, list.size)
                source to links
            }
        }.awaitAll()

        val all = linkedMapOf<String, FreeEntry>()
        val ok = mutableListOf<String>()
        val failed = mutableListOf<String>()
        results.forEach { (source, links) ->
            if (links.isEmpty()) {
                failed += source.nameFa
                return@forEach
            }
            ok += "${source.nameFa} (${links.size})"
            links.forEach { link ->
                if (all.containsKey(link)) return@forEach
                all[link] = FreeEntry(
                    link = link,
                    tag = "${hostOf(link)} · ${source.nameFa}",
                    sourceId = source.id,
                    sourceNameFa = source.nameFa,
                    protocol = protocolOf(link),
                    host = hostOf(link),
                )
            }
        }
        onProgress?.invoke("", list.size, list.size)
        FetchReport(all.values.toList(), ok, failed)
    }

    /** Races the mirrors [MIRROR_PARALLELISM] at a time and returns the first non-empty body. */
    private suspend fun fetchFirstWorkingRaced(urls: List<String>, useTunnel: Boolean): String? {
        for (chunk in urls.chunked(MIRROR_PARALLELISM)) {
            val winner = coroutineScope {
                val results = Channel<String?>(chunk.size)
                val jobs = chunk.map { url ->
                    launch {
                        val body = runCatching { fetchUrl(url, useTunnel) }.getOrNull()?.takeIf { it.isNotBlank() }
                        results.send(body)
                    }
                }
                var found: String? = null
                repeat(chunk.size) {
                    if (found == null) {
                        val body = results.receive()
                        if (body != null) found = body
                    }
                }
                if (found != null) jobs.forEach { it.cancel() }
                found
            }
            if (winner != null) return winner
        }
        return null
    }

    private const val SOURCE_BUDGET_MS = 25_000L
    private const val MIRROR_PARALLELISM = 4
    private const val MAX_SOURCE_BYTES = 2 * 1024 * 1024

    private val cacheFile = "free-configs-cache.json"

    /** Remembers the last successful fetch so the tab has content offline. */
    fun loadCache(context: Context): FetchReport? {
        val file = java.io.File(context.filesDir, cacheFile)
        if (!file.isFile) return null
        return runCatching {
            val root = org.json.JSONObject(file.readText())
            val entries = root.optJSONArray("entries") ?: return null
            val list = ArrayList<FreeEntry>(entries.length())
            for (index in 0 until entries.length()) {
                val item = entries.getJSONObject(index)
                list += FreeEntry(
                    link = item.optString("link"),
                    tag = item.optString("tag"),
                    sourceId = item.optString("sourceId"),
                    sourceNameFa = item.optString("sourceNameFa"),
                    protocol = item.optString("protocol"),
                    host = item.optString("host"),
                )
            }
            FetchReport(list.filter { it.link.isNotBlank() && isSafePublicLink(it.link) }, emptyList(), emptyList())
        }.getOrNull()
    }

    fun saveCache(context: Context, report: FetchReport) {
        runCatching {
            val entries = org.json.JSONArray()
            report.entries.take(600).forEach { entry ->
                entries.put(
                    org.json.JSONObject()
                        .put("link", entry.link)
                        .put("tag", entry.tag)
                        .put("sourceId", entry.sourceId)
                        .put("sourceNameFa", entry.sourceNameFa)
                        .put("protocol", entry.protocol)
                        .put("host", entry.host),
                )
            }
            val payload = org.json.JSONObject().put("savedAt", System.currentTimeMillis()).put("entries", entries)
            java.io.File(context.filesDir, cacheFile).writeText(payload.toString())
        }
    }

    private fun fetchFirstWorking(urls: List<String>, useTunnel: Boolean): String? {
        for (url in urls) {
            val body = runCatching { fetchUrl(url, useTunnel) }.getOrNull()
            if (!body.isNullOrBlank()) return body
        }
        return null
    }

    /** Plain links, base64 blobs and list files with prefixes are all supported. */
    internal fun extractLinks(text: String): List<String> {
        val raw = text.trim()
        if (raw.isEmpty()) return emptyList()
        val direct = linksIn(raw)
        if (direct.isNotEmpty()) return direct
        val decoded = runCatching {
            String(Base64.getDecoder().decode(raw.filter { !it.isWhitespace() }))
        }.getOrNull() ?: runCatching {
            String(Base64.getUrlDecoder().decode(raw.filter { !it.isWhitespace() }))
        }.getOrNull() ?: return emptyList()
        return linksIn(decoded)
    }

    private fun linksIn(text: String): List<String> =
        text.lineSequence()
            .map { it.trim().trimStart('\uFEFF') }
            .filter { line -> SHARE_PREFIXES.any { line.startsWith(it, ignoreCase = true) } }
            .filter { it.length in 12..4096 }
            .filter(::isSafePublicLink)
            .toList()

    internal fun isSafePublicLink(link: String): Boolean {
        var host = hostOf(link).trim().removePrefix("[").removeSuffix("]").lowercase(Locale.US)
        if (host.isBlank() || host == protocolOf(link) || host == "localhost" || host == "::" || host == "::1") return false
        if (host.startsWith("fc") || host.startsWith("fd") || Regex("^fe[89ab]").containsMatchIn(host)) return false
        val parts = host.split('.')
        if (parts.size == 4 && parts.all { it.toIntOrNull() in 0..255 }) {
            val a = parts[0].toInt(); val b = parts[1].toInt()
            if (a == 0 || a == 10 || a == 127 || a >= 224 || (a == 100 && b in 64..127) ||
                (a == 169 && b == 254) || (a == 172 && b in 16..31) || (a == 192 && b == 168) ||
                (a == 198 && b in 18..19)) return false
        }
        return true
    }

    internal fun protocolOf(link: String): String =
        link.substringBefore("://").lowercase(Locale.US)

    internal fun portOf(link: String): Int {
        if (link.startsWith("vmess://", ignoreCase = true)) {
            return runCatching {
                val json = String(Base64.getDecoder().decode(link.removePrefix("vmess://").trim()))
                org.json.JSONObject(json).optInt("port", 443)
            }.getOrDefault(443).takeIf { it in 1..65535 } ?: 443
        }
        val afterScheme = link.substringAfter("://", "")
        val authority = afterScheme.substringBefore('/').substringBefore('?').substringBefore('#')
        val hostPort = authority.substringAfter('@', authority)
        val port = if (hostPort.startsWith("[")) {
            hostPort.substringAfter("]:", "").substringBefore('/').toIntOrNull()
        } else {
            hostPort.substringAfter(':', "").substringBefore('/').toIntOrNull()
        }
        return port?.takeIf { it in 1..65535 } ?: 443
    }

    /**
     * TCP-open probe of share-link host:port. Keeps configs that accept a connection
     * on this line (or through the mixed SOCKS when a tunnel is up). If every probe
     * fails (typical when the ISP blocks outbound), the original list is returned
     * so we never show an empty "healthy" page as a fake result.
     */
    suspend fun keepHealthy(
        entries: List<FreeEntry>,
        useTunnel: Boolean = false,
        maxKeep: Int = 80,
        timeoutMs: Int = 2_400,
        onProgress: ((Int, Int) -> Unit)? = null,
    ): FetchReport = withContext(Dispatchers.IO) {
        if (entries.isEmpty()) return@withContext FetchReport(emptyList(), emptyList(), emptyList(), 0, 0)
        val sample = entries.take(400)
        val hits = arrayOfNulls<FreeEntry>(sample.size)
        val done = java.util.concurrent.atomic.AtomicInteger(0)
        coroutineScope {
            sample.indices.chunked(16).forEach { chunk ->
                chunk.map { index ->
                    async {
                        val entry = sample[index]
                        val ok = tcpOpen(hostOf(entry.link), portOf(entry.link), useTunnel, timeoutMs)
                        onProgress?.invoke(done.incrementAndGet(), sample.size)
                        if (ok) hits[index] = entry
                    }
                }.awaitAll()
            }
        }
        val healthy = hits.mapNotNull { it }
        FetchReport(
            entries = if (healthy.isNotEmpty()) healthy.take(maxKeep) else entries.take(maxKeep),
            sourcesOk = emptyList(),
            sourcesFailed = emptyList(),
            healthyCount = healthy.size,
            testedCount = sample.size,
        )
    }

    private fun tcpOpen(host: String, port: Int, useTunnel: Boolean, timeoutMs: Int): Boolean {
        val h = host.trim().removePrefix("[").removeSuffix("]")
        if (h.isBlank() || port !in 1..65535) return false
        return runCatching {
            val sock = if (useTunnel) {
                Socket(Proxy(Proxy.Type.SOCKS, InetSocketAddress("127.0.0.1", MihomoRuntimeDefaults.MIXED_PORT)))
            } else {
                Socket()
            }
            sock.use { s ->
                s.soTimeout = timeoutMs
                s.connect(InetSocketAddress(h, port), timeoutMs)
                s.isConnected
            }
        }.getOrDefault(false)
    }

    /** Best-effort host extraction for the row label (vmess links carry JSON). */
    internal fun hostOf(link: String): String {
        if (link.startsWith("vmess://", ignoreCase = true)) {
            return runCatching {
                val json = String(Base64.getDecoder().decode(link.removePrefix("vmess://").trim()))
                val obj = org.json.JSONObject(json)
                obj.optString("add").ifBlank { "vmess" }
            }.getOrDefault("vmess")
        }
        val afterScheme = link.substringAfter("://", "")
        val authority = afterScheme.substringBefore('/').substringBefore('?').substringBefore('#')
        val hostPort = authority.substringAfter('@', authority)
        val host = if (hostPort.startsWith("[")) hostPort.substringBefore(']') + "]" else hostPort.substringBefore(':')
        return host.ifBlank { protocolOf(link) }
    }

    private fun fetchUrl(url: String, useTunnel: Boolean = false): String {
        if (runCatching { URL(url).protocol.lowercase(Locale.US) }.getOrNull() != "https") return ""
        val conn = if (useTunnel) {
            // Fetch through the running core: inside Iran the mirrors are often
            // blocked directly but reachable once any config is connected.
            URL(url).openConnection(
                Proxy(Proxy.Type.HTTP, InetSocketAddress("127.0.0.1", MihomoRuntimeDefaults.MIXED_PORT)),
            ) as HttpURLConnection
        } else {
            URL(url).openConnection() as HttpURLConnection
        }
        conn.connectTimeout = 6_000
        conn.readTimeout = 10_000
        conn.instanceFollowRedirects = true
        conn.setRequestProperty("User-Agent", "CatClient/1.1 (+android)")
        conn.setRequestProperty("Accept", "text/plain,*/*;q=0.1")
        conn.useCaches = false
        return try {
            if (conn.responseCode !in 200..299 || conn.url.protocol.lowercase(Locale.US) != "https") return ""
            if (conn.contentLengthLong > MAX_SOURCE_BYTES) return ""
            conn.inputStream.use { input ->
                val output = ByteArrayOutputStream()
                val buffer = ByteArray(16 * 1024)
                while (true) {
                    val count = input.read(buffer)
                    if (count == -1) break
                    if (output.size() + count > MAX_SOURCE_BYTES) return ""
                    output.write(buffer, 0, count)
                }
                output.toString(Charsets.UTF_8.name())
            }
        } finally {
            conn.disconnect()
        }
    }
}
