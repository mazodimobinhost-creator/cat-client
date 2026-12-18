package com.cat.client

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** beta342: browser line probe → one matching sub (existing query flags). */
class Beta342LineSubTest {
    @Test
    fun versionsShip342AndPanel6985() {
        val gradle = java.io.File("app/build.gradle.kts").takeIf { it.isFile }
            ?: java.io.File("build.gradle.kts")
        val g = gradle.readText()
        assertTrue(g.contains("versionCode = 409"))
        assertTrue(g.contains("1.10.0-beta342"))
        val w = listOf(
            java.io.File("app/src/main/assets/panels/catclient.worker.js"),
            java.io.File("src/main/assets/panels/catclient.worker.js"),
        ).first { it.isFile }.readText()
        assertTrue(w.contains("CAT_PANEL_VERSION = '6.98.5'"))
        if (w.contains("lean single-file")) {
            assertTrue(w.contains("function lineSubClient"))
            assertTrue(w.contains("LINE_PROBE_ADDRS"))
            assertTrue(w.contains("id=\"tlLine\""))
            assertTrue(w.contains("id=\"btnLineSub\""))
            assertTrue(w.contains("id=\"lineSubCard\""))
            assertTrue(w.contains("if(B.dial)q.set('dial','1')"))
            assertFalse(w.contains("function lineSubClient") && w.contains("selfInfo(request)") && w.contains("lineSubClient(selfInfo"))
        }
    }
}
