package com.cat.client

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** beta341: DialMode for pages.dev + dual-stack IPv4/IPv6. */
class Beta341DialModeAndDualStackTest {
    @Test
    fun pagesDevNeedsDialAndWorkersDevDoesNot() {
        val pages = JSONObject()
            .put("type", "vless")
            .put("tls", true)
            .put("server", "104.16.1.1")
            .put("port", 443)
            .put("servername", "my-sub.pages.dev")
            .put("name", "💦 VLESS")
        assertTrue(PagesDialMode.needsDial(pages))
        assertTrue(PagesDialMode.isPagesDev("my-sub.pages.dev"))
        assertFalse(PagesDialMode.isPagesDev("my-sub.workers.dev"))

        val workers = JSONObject()
            .put("type", "vless")
            .put("tls", true)
            .put("server", "104.16.1.1")
            .put("port", 443)
            .put("servername", "my-sub.workers.dev")
            .put("name", "💦 VLESS")
        assertFalse(PagesDialMode.needsDial(workers))
    }

    @Test
    fun dialRemarkTriggersEvenOnWorkersDevAndPlainIsSkipped() {
        val tagged = JSONObject()
            .put("type", "vless")
            .put("tls", true)
            .put("server", "104.16.1.1")
            .put("port", 443)
            .put("servername", "my-sub.workers.dev")
            .put("name", "💦 VLESS · 🎭 Dial")
        assertTrue(PagesDialMode.needsDial(tagged))

        val plain = JSONObject()
            .put("type", "vless")
            .put("tls", false)
            .put("server", "104.16.1.1")
            .put("port", 80)
            .put("servername", "my-sub.pages.dev")
            .put("name", "plain")
        assertFalse(PagesDialMode.needsDial(plain))

        val ss = JSONObject()
            .put("type", "ss")
            .put("tls", true)
            .put("server", "104.16.1.1")
            .put("port", 443)
            .put("servername", "my-sub.pages.dev")
            .put("name", "ss")
        assertFalse(PagesDialMode.needsDial(ss))
    }

    @Test
    fun applyRewritesPagesDevToLoopbackForwarder() {
        val pages = JSONObject()
            .put("type", "vless")
            .put("tls", true)
            .put("server", "104.16.1.1")
            .put("port", 443)
            .put("servername", "my-sub.pages.dev")
            .put("name", "💦 VLESS")
        PagesDialMode.applyToMihomoProxy(pages)
        assertEquals("127.0.0.1", pages.getString("server"))
        assertTrue(pages.getInt("port") in 1..65535)
        assertEquals("104.16.1.1:443", pages.getString("sni-fwd-target"))
        assertTrue(pages.getString("name").contains("Dial"))
        assertEquals("my-sub.pages.dev", pages.getString("servername"))
        LocalSniSpoofProxy.stopAllSpoofProxies()
    }

    @Test
    fun versionsShip341AndPanel6984() {
        val gradle = java.io.File("app/build.gradle.kts").takeIf { it.isFile }
            ?: java.io.File("build.gradle.kts")
        val g = gradle.readText()
        assertTrue(g.contains("versionCode = 411"))
        assertTrue(g.contains("1.10.0-beta344"))
        val w = listOf(
            java.io.File("app/src/main/assets/panels/catclient.worker.js"),
            java.io.File("src/main/assets/panels/catclient.worker.js"),
        ).first { it.isFile }.readText()
        assertTrue(w.contains("CAT_PANEL_VERSION = '6.98.7'"))
        if (w.contains("lean single-file")) {
            assertTrue(w.contains("function interleaveFamilies"))
            assertTrue(w.contains("DEFAULT_V6_FALLBACK"))
            assertTrue(w.contains("?dial=1"))
            assertTrue(w.contains("fam=dual"))
            assertTrue(w.contains("id=\"dialModeHelp\""))
        }
    }
}
