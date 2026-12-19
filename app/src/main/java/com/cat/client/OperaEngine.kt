package com.cat.client

import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.net.InetSocketAddress
import java.net.Socket
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import java.util.Locale
import javax.net.ssl.SNIHostName
import javax.net.ssl.SSLSocket
import javax.net.ssl.SSLSocketFactory

/**
 * Opera's free VPN (SurfEasy) as ordinary Cat `https://` CONNECT-over-TLS links (mihomo `http` + `tls`).
 * Application credentials are the ones every Opera browser ships; each run registers a throw-away device.
 * Independent Kotlin — not a copy of x-vpn.
 */
internal object OperaEngine {
    const val API_HOST = "api2.sec-tunnel.com"
    const val PROXY_SUFFIX = "sec-tunnel.com"
    const val SUB_NAME = "🟢 Cat Opera VPN"
    private const val API_USER = "se0316"
    private const val API_PASS = "SILrMEPBmJuhomxWkfm3JalqHX2Eheg1YhlEZiMh8II"
    private const val CLIENT_TYPE = "se0316"
    private const val CLIENT_VERSION = "Stable 114.0.5282.21"
    private const val DEVICE_NAME = "Opera-Browser-Client"
    private const val USER_AGENT =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Safari/537.36 OPR/114.0.0.0"

    data class Endpoint(val cc: String, val name: String, val ip: String, val port: Int)

    /** Built-in hosts when discovery returns nothing. */
    val FALLBACK: List<Endpoint> = listOf(
        Endpoint("EU", "eu5.sec-tunnel.com", "77.111.247.23", 443),
        Endpoint("EU", "eu7.sec-tunnel.com", "77.111.247.36", 443),
        Endpoint("EU", "eu8.sec-tunnel.com", "77.111.247.80", 443),
        Endpoint("AM", "am0.sec-tunnel.com", "77.111.246.21", 443),
        Endpoint("AM", "am1.sec-tunnel.com", "77.111.246.27", 443),
        Endpoint("AS", "as4.sec-tunnel.com", "77.111.245.14", 443),
    )

    fun subscriptionText(links: List<String>): String = "# $SUB_NAME\n" + links.joinToString("\n")

    fun link(user: String, pass: String, ep: Endpoint, fa: Boolean, index: Int): String {
        val label = "🟢 Cat Opera · ${ep.cc} #${index + 1}"
        val enc = { v: String -> URLEncoder.encode(v, "UTF-8").replace("+", "%20") }
        return "https://${enc(user)}:${enc(pass)}@${ep.ip}:${ep.port}?sni=${enc(ep.name)}#${enc(label)}"
    }

    /** Blocking. Empty list = could not register or discover. Call off the main thread. */
    fun fetchLinks(max: Int = 6, fa: Boolean = true): List<String> {
        val ips = resolveApi()
        if (ips.isEmpty()) return emptyList()
        var last = "no API"
        for (ip in ips.take(4)) {
            val session = runCatching { Session.open(ip) }.onFailure { last = it.message ?: it.javaClass.simpleName }.getOrNull()
                ?: continue
            var eps = session.discoverAll()
            if (eps.isEmpty()) eps = FALLBACK
            if (eps.isEmpty()) continue
            val (user, pass) = session.proxyCreds()
            if (user.isBlank() || pass.isBlank()) continue
            return eps.take(max).mapIndexed { i, ep -> link(user, pass, ep, fa, i) }
        }
        return emptyList()
    }

    internal fun resolveApi(): List<String> {
        val out = mutableListOf<String>()
        out += dohA("1.1.1.1", "/dns-query")
        if (out.isEmpty()) out += dohA("8.8.8.8", "/resolve")
        if (out.isEmpty()) {
            runCatching {
                java.net.InetAddress.getAllByName(API_HOST).mapNotNull { it.hostAddress }
            }.getOrDefault(emptyList()).forEach { out += it }
        }
        return out.filter(::isPublicV4).distinct()
    }

    internal fun isPublicV4(ip: String): Boolean {
        val p = ip.split('.')
        if (p.size != 4) return false
        val a = p[0].toIntOrNull() ?: return false
        val b = p[1].toIntOrNull() ?: return false
        if (a == 0 || a == 127 || a >= 224) return false
        if (a == 10 || a == 192 && b == 168 || a == 169 && b == 254) return false
        if (a == 172 && b in 16..31) return false
        return true
    }

    internal fun digestHeader(challenge: String, method: String, uri: String): String? {
        val p = parseAuthParams(challenge.substringAfter("Digest", "").substringAfter("digest", challenge))
        val realm = p["realm"].orEmpty()
        val nonce = p["nonce"] ?: return null
        val opaque = p["opaque"]
        val alg = p["algorithm"]?.uppercase(Locale.US) ?: "MD5"
        val qop = p["qop"].orEmpty().split(',').any { it.trim() == "auth" }
        val cnonce = hex(rand(8))
        val nc = "00000001"
        var ha1 = hash(alg, "$API_USER:$realm:$API_PASS")
        if (alg.endsWith("-SESS")) ha1 = hash(alg, "$ha1:$nonce:$cnonce")
        val ha2 = hash(alg, "$method:$uri")
        val response = if (qop) hash(alg, "$ha1:$nonce:$nc:$cnonce:auth:$ha2") else hash(alg, "$ha1:$nonce:$ha2")
        var h = "Digest username=\"$API_USER\", realm=\"$realm\", nonce=\"$nonce\", uri=\"$uri\", algorithm=$alg, response=\"$response\""
        if (qop) h += ", qop=auth, nc=$nc, cnonce=\"$cnonce\""
        if (!opaque.isNullOrBlank()) h += ", opaque=\"$opaque\""
        return h
    }

    private fun parseAuthParams(raw: String): Map<String, String> {
        val out = mutableMapOf<String, String>()
        val re = Regex("""([a-zA-Z]+)\s*=\s*(?:"((?:\\.|[^"\\])*)"|([^,]+))""")
        for (m in re.findAll(raw)) {
            val v = (m.groupValues[2].ifEmpty { m.groupValues[3] }).trim()
            out[m.groupValues[1].lowercase(Locale.US)] = v
        }
        return out
    }

    private fun hash(alg: String, s: String): String {
        val md = if (alg.startsWith("SHA-256")) MessageDigest.getInstance("SHA-256") else MessageDigest.getInstance("MD5")
        return hex(md.digest(s.toByteArray(Charsets.UTF_8)))
    }

    private fun hex(b: ByteArray) = b.joinToString("") { "%02x".format(it) }
    private fun sha1Upper(s: String) =
        hex(MessageDigest.getInstance("SHA-1").digest(s.toByteArray(Charsets.UTF_8))).uppercase(Locale.US)

    private fun rand(n: Int): ByteArray = ByteArray(n).also { SecureRandom().nextBytes(it) }

    private fun dohA(ip: String, path: String): List<String> = runCatching {
        val url = if (path == "/resolve") {
            "https://$ip$path?name=$API_HOST&type=A"
        } else {
            "https://$ip$path?name=$API_HOST&type=A"
        }
        val conn = (URL(url).openConnection() as java.net.HttpURLConnection).apply {
            connectTimeout = 6_000
            readTimeout = 6_000
            setRequestProperty("Accept", "application/dns-json")
            instanceFollowRedirects = true
        }
        try {
            if (conn.responseCode != 200) return emptyList()
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val arr = JSONObject(body).optJSONArray("Answer") ?: return emptyList()
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                if (o.optInt("type") != 1) null else o.optString("data").takeIf(::isPublicV4)
            }
        } finally {
            conn.disconnect()
        }
    }.getOrDefault(emptyList())

    private class HttpResp(val code: Int, val headers: Map<String, String>, val body: String)

    private class Session(
        val apiIp: String,
        val cookies: MutableList<Pair<String, String>> = mutableListOf(),
        var assignedHash: String = "",
        var devicePassword: String = "",
    ) {
        fun proxyCreds() = assignedHash to devicePassword

        fun discoverAll(): List<Endpoint> {
            val geos = geoList().ifEmpty { listOf("EU", "AM", "AS") }.take(4)
            val out = mutableListOf<Endpoint>()
            for (g in geos) {
                for (e in runCatching { discover(g) }.getOrDefault(emptyList())) {
                    if (out.none { it.ip == e.ip && it.port == e.port }) out += e
                }
            }
            return out
        }

        private fun geoList(): List<String> {
            val v = call("/v4/geo_list", listOf("device_id" to assignedHash)) ?: return emptyList()
            val arr = v.optJSONObject("data")?.optJSONArray("geos") ?: return emptyList()
            return (0 until arr.length()).mapNotNull { arr.optJSONObject(it)?.optString("country_code")?.takeIf { c -> c.isNotBlank() } }
        }

        private fun discover(geo: String): List<Endpoint> {
            val v = call("/v4/discover", listOf("serial_no" to assignedHash, "requested_geo" to "\"$geo\",,")) ?: return emptyList()
            val arr = v.optJSONObject("data")?.optJSONArray("ips") ?: return emptyList()
            val out = mutableListOf<Endpoint>()
            for (i in 0 until arr.length()) {
                val e = arr.optJSONObject(i) ?: continue
                val ip = e.optString("ip")
                if (!isPublicV4(ip)) continue
                val port = e.optJSONArray("ports")?.optInt(0)?.takeIf { it in 1..65535 } ?: 443
                val cc = e.optJSONObject("geo")?.optString("country_code").orEmpty().ifBlank { geo }
                val host = e.optString("host").trim().lowercase(Locale.US)
                val name = if (host.endsWith(".$PROXY_SUFFIX")) host else "${cc.lowercase(Locale.US)}0.$PROXY_SUFFIX"
                out += Endpoint(cc, name, ip, port)
            }
            return out
        }

        fun call(path: String, params: List<Pair<String, String>>): JSONObject? {
            val body = params.joinToString("&") { (k, v) ->
                URLEncoder.encode(k, "UTF-8") + "=" + URLEncoder.encode(v, "UTF-8")
            }
            var auth: String? = null
            repeat(2) {
                val r = once(path, body, auth) ?: return null
                r.headers["set-cookie"]?.split(',')?.forEach { sc ->
                    val kv = sc.split(';').firstOrNull()?.split('=', limit = 2)
                    if (kv != null && kv.size == 2) {
                        val i = cookies.indexOfFirst { it.first == kv[0].trim() }
                        if (i >= 0) cookies[i] = kv[0].trim() to kv[1].trim() else cookies += kv[0].trim() to kv[1].trim()
                    }
                }
                if (r.code == 401 && auth == null) {
                    val ch = r.headers["www-authenticate"] ?: return null
                    auth = digestHeader(ch, "POST", path) ?: return null
                    return@repeat
                }
                if (r.code != 200) return null
                val v = runCatching { JSONObject(r.body) }.getOrNull() ?: return null
                val rc = v.optJSONObject("return_code") ?: return null
                val keys = rc.keys()
                if (!keys.hasNext()) return null
                return if (keys.next() == "0") v else null
            }
            return null
        }

        private fun once(path: String, body: String, auth: String?): HttpResp? {
            val raw = Socket()
            return try {
                raw.connect(InetSocketAddress(apiIp, 443), 8_000)
                raw.soTimeout = 15_000
                val ssl = (SSLSocketFactory.getDefault() as SSLSocketFactory)
                    .createSocket(raw, API_HOST, 443, true) as SSLSocket
                ssl.sslParameters = ssl.sslParameters.apply { serverNames = listOf(SNIHostName(API_HOST)) }
                ssl.startHandshake()
                val extra = buildString {
                    append("SE-Client-Version: $CLIENT_VERSION\r\n")
                    append("SE-Operating-System: Windows\r\n")
                    append("User-Agent: $USER_AGENT\r\n")
                    append("Content-Type: application/x-www-form-urlencoded\r\n")
                    append("Accept: application/json\r\n")
                    if (cookies.isNotEmpty()) {
                        append("Cookie: " + cookies.joinToString("; ") { "${it.first}=${it.second}" } + "\r\n")
                    }
                    if (auth != null) append("Authorization: $auth\r\n")
                }
                val bytes = body.toByteArray(Charsets.UTF_8)
                val req = "POST $path HTTP/1.1\r\nHost: $API_HOST\r\nContent-Length: ${bytes.size}\r\nConnection: close\r\n$extra\r\n"
                val out = ssl.outputStream
                out.write(req.toByteArray(Charsets.US_ASCII))
                out.write(bytes)
                out.flush()
                readHttp(ssl)
            } catch (_: Exception) {
                null
            } finally {
                runCatching { raw.close() }
            }
        }

        companion object {
            fun open(apiIp: String): Session {
                val local = Base64.getEncoder().encodeToString(rand(24)).filter { it.isLetterOrDigit() }.take(32)
                val email = "$local@$CLIENT_TYPE.best.vpn"
                val s = Session(apiIp)
                val password = sha1Upper(email)
                val deviceHash = hex(rand(20)).uppercase(Locale.US)
                s.call("/v4/register_subscriber", listOf("email" to email, "password" to password))
                    ?: throw IllegalStateException("Opera register_subscriber failed")
                val v = s.call(
                    "/v4/register_device",
                    listOf("client_type" to CLIENT_TYPE, "device_hash" to deviceHash, "device_name" to DEVICE_NAME),
                ) ?: throw IllegalStateException("Opera register_device failed")
                val d = v.optJSONObject("data") ?: throw IllegalStateException("no device data")
                val id = d.optString("device_id")
                val pw = d.optString("device_password")
                if (id.isBlank() || pw.isBlank()) throw IllegalStateException("no device_id")
                s.assignedHash = sha1Upper(id)
                s.devicePassword = pw
                return s
            }
        }
    }

    private fun readHttp(ssl: SSLSocket): HttpResp? {
        val input = ssl.inputStream
        val buf = ByteArrayOutputStream()
        val tmp = ByteArray(1024)
        while (buf.size() < 65_536) {
            val n = input.read(tmp)
            if (n <= 0) break
            buf.write(tmp, 0, n)
            val b = buf.toByteArray()
            val split = indexOfHeaderEnd(b) ?: continue
            val head = String(b, 0, split, Charsets.ISO_8859_1)
            val lines = head.split("\r\n")
            val code = lines.firstOrNull()?.split(' ')?.getOrNull(1)?.toIntOrNull() ?: return null
            val headers = mutableMapOf<String, String>()
            for (line in lines.drop(1)) {
                val i = line.indexOf(':')
                if (i > 0) headers[line.substring(0, i).trim().lowercase(Locale.US)] = line.substring(i + 1).trim()
            }
            val cl = headers["content-length"]?.toIntOrNull() ?: 0
            val bodyStart = split + 4
            while (buf.size() - bodyStart < cl && buf.size() < 65_536) {
                val m = input.read(tmp)
                if (m <= 0) break
                buf.write(tmp, 0, m)
            }
            val all = buf.toByteArray()
            val body = if (bodyStart <= all.size) String(all, bodyStart, (all.size - bodyStart).coerceAtMost(cl.coerceAtLeast(all.size - bodyStart)), Charsets.UTF_8) else ""
            return HttpResp(code, headers, body)
        }
        return null
    }

    private fun indexOfHeaderEnd(b: ByteArray): Int? {
        if (b.size < 4) return null
        for (i in 0..b.size - 4) {
            if (b[i] == '\r'.code.toByte() && b[i + 1] == '\n'.code.toByte() &&
                b[i + 2] == '\r'.code.toByte() && b[i + 3] == '\n'.code.toByte()
            ) return i
        }
        return null
    }
}
