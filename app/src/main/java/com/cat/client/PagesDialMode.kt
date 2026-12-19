package com.cat.client

import org.json.JSONObject

/**
 * DialMode for Cloudflare Pages (`*.pages.dev`) without a custom domain.
 *
 * DPI often blocks the pages.dev SNI; Cloudflare 403s when TLS SNI ≠ HTTP Host.
 * The panel therefore keeps SNI = Host = the pages.dev name, and Cat Client
 * injects a decoy ClientHello (chatgpt.com) via [LocalSniSpoofProxy] before the
 * real handshake. Not applied to Shadowsocks or non-TLS ports.
 */
internal object PagesDialMode {
    const val DECOY_SNI = "chatgpt.com"

    fun isPagesDev(host: String): Boolean =
        host.trim().lowercase().removePrefix("[").removeSuffix("]").endsWith(".pages.dev")

    fun remarkWantsDial(remark: String): Boolean {
        val r = remark
        return r.contains("🎭") || r.contains("DialMode", ignoreCase = true) ||
            Regex("""(^|[^\w])Dial([^\w]|$)""", RegexOption.IGNORE_CASE).containsMatchIn(r)
    }

    fun hostHints(proxy: JSONObject): List<String> {
        val out = ArrayList<String>(6)
        fun add(v: String?) {
            val s = v?.trim().orEmpty()
            if (s.isNotEmpty()) out += s
        }
        add(proxy.optString("servername"))
        add(proxy.optString("server"))
        add(proxy.optString("name"))
        val ws = proxy.optJSONObject("ws-opts")
        if (ws != null) {
            add(ws.optString("host"))
            add(ws.optJSONObject("headers")?.optString("Host"))
            add(ws.optJSONObject("headers")?.optString("host"))
        }
        return out
    }

    fun needsDial(proxy: JSONObject): Boolean {
        val type = proxy.optString("type").lowercase()
        if (type != "vless" && type != "trojan") return false
        if (!proxy.optBoolean("tls", false)) return false
        if (proxy.optString("sni-fwd-target").isNotBlank()) return false
        val server = proxy.optString("server").trim().removePrefix("[").removeSuffix("]")
        if (server == "127.0.0.1" || server == "localhost" || server == "::1") return false
        val hints = hostHints(proxy)
        return hints.any { isPagesDev(it) } || remarkWantsDial(proxy.optString("name"))
    }

    fun applyToMihomoProxy(proxy: JSONObject): JSONObject {
        if (!needsDial(proxy)) return proxy
        val server = proxy.optString("server").trim().removePrefix("[").removeSuffix("]")
        val port = proxy.optInt("port", 443).takeIf { it in 1..65535 } ?: 443
        val fwd = LocalSniSpoofProxy.startDirectTcpSpoofForwarder(
            remoteHost = server,
            remotePort = port,
            strategy = LocalSniSpoofProxy.SpoofStrategy.LOW_TTL_DECOY,
            decoySni = DECOY_SNI,
        )
        if (fwd !in 1..65535) return proxy
        val target = if (server.contains(':')) "[$server]:$port" else "$server:$port"
        proxy.put("sni-fwd-target", target)
        proxy.put("server", "127.0.0.1")
        proxy.put("port", fwd)
        val name = proxy.optString("name")
        if (name.isNotBlank() && !remarkWantsDial(name)) {
            proxy.put("name", "$name · 🎭 Dial")
        }
        return proxy
    }
}

/** Safety-net YAML rewrite when a Clash import skipped [SubConvConverter]. */
internal object PagesDialModeYaml {
    fun rewrite(yaml: String): String {
        if (yaml.isBlank()) return yaml
        if (!yaml.contains(".pages.dev", ignoreCase = true) &&
            !yaml.contains("🎭") &&
            !yaml.contains("Dial")
        ) return yaml
        val lines = yaml.split('\n').toMutableList()
        var i = 0
        while (i < lines.size) {
            val trimmed = lines[i].trimStart()
            if (trimmed.startsWith("- name:")) {
                val start = i
                var end = i + 1
                while (end < lines.size) {
                    val t = lines[end].trimStart()
                    if (t.startsWith("- name:") || t.startsWith("proxy-groups:") || t.startsWith("rules:")) break
                    end++
                }
                applyBlock(lines, start, end)
                i = end
            } else {
                i++
            }
        }
        return lines.joinToString("\n")
    }

    private fun applyBlock(lines: MutableList<String>, start: Int, end: Int) {
        var serverIdx = -1
        var portIdx = -1
        var name = ""
        var server = ""
        var port = 443
        var tls = false
        var hasFwd = false
        val hints = ArrayList<String>()
        for (i in start until end) {
            val raw = lines[i]
            val t = raw.trim()
            when {
                t.startsWith("sni-fwd-target:") -> hasFwd = true
                t.startsWith("- name:") || t.startsWith("name:") -> {
                    name = t.substringAfter(':').trim().trim('\'', '"')
                    hints += name
                }
                t.startsWith("server:") -> {
                    serverIdx = i
                    server = t.substringAfter(':').trim().trim('\'', '"')
                    hints += server
                }
                t.startsWith("port:") -> {
                    portIdx = i
                    port = t.substringAfter(':').trim().toIntOrNull() ?: 443
                }
                t.startsWith("tls:") -> tls = t.substringAfter(':').trim().equals("true", ignoreCase = true)
                t.startsWith("servername:") || t.startsWith("server-name:") ->
                    hints += t.substringAfter(':').trim().trim('\'', '"')
                t.startsWith("host:") ->
                    hints += t.substringAfter(':').trim().trim('\'', '"')
            }
        }
        if (hasFwd || !tls || serverIdx < 0) return
        val loopback = server.removePrefix("[").removeSuffix("]") in setOf("127.0.0.1", "localhost", "::1")
        if (loopback) return
        val want = hints.any { PagesDialMode.isPagesDev(it) } || PagesDialMode.remarkWantsDial(name)
        if (!want) return
        val proxy = JSONObject()
            .put("type", "vless")
            .put("tls", true)
            .put("server", server)
            .put("port", port)
            .put("name", name)
            .put("servername", hints.firstOrNull { PagesDialMode.isPagesDev(it) } ?: "")
        PagesDialMode.applyToMihomoProxy(proxy)
        val newServer = proxy.optString("server")
        val newPort = proxy.optInt("port", port)
        if (newServer == server) return
        val indent = lines[serverIdx].takeWhile { it == ' ' || it == '\t' }
        lines[serverIdx] = "${indent}server: $newServer"
        if (portIdx >= 0) {
            val pIndent = lines[portIdx].takeWhile { it == ' ' || it == '\t' }
            lines[portIdx] = "${pIndent}port: $newPort"
        }
        val fwd = proxy.optString("sni-fwd-target")
        if (fwd.isNotBlank()) {
            lines.add(serverIdx + 1, "${indent}sni-fwd-target: '$fwd'")
        }
    }
}
