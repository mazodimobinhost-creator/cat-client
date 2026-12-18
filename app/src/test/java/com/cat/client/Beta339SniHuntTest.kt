package com.cat.client

import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** beta339 — SNI scanner hunts hosts like the IP scanner; combo works with an empty 🧬 list. */
class Beta339SniHuntTest {
    private fun src(name: String): String =
        listOf(File("src/main/java/com/cat/client/$name"), File("app/src/main/java/com/cat/client/$name"))
            .first { it.isFile }.readText()

    private fun worker(): String =
        listOf(
            File("src/main/assets/panels/catclient.worker.js"),
            File("app/src/main/assets/panels/catclient.worker.js"),
        ).first { it.isFile }.readText()

    private fun strings(path: String): String =
        listOf(File(path), File("app/$path")).first { it.isFile }.readText()

    @Test
    fun versionIsBeta339() {
        val gradle = listOf(File("app/build.gradle.kts"), File("build.gradle.kts"))
            .first { it.isFile }.readText()
        assertTrue(gradle.contains("versionCode = 409"))
        assertTrue(gradle.contains("1.10.0-beta342"))
    }

    @Test
    fun sniScannerHuntsWithoutTyping() {
        val scan = src("MainActivityScanner.kt")
        assertTrue(scan.contains("huntedScannerSnis()"))
        assertTrue(scan.contains("sniScannerFallbackTarget()"))
        assertTrue(scan.contains("if (snis.isEmpty())"))
        assertTrue(scan.contains(".take(40)"))
        val en = strings("src/main/res/values/strings.xml")
        assertTrue(en.contains("empty = auto pool") || en.contains("Leave empty"))
        val fa = strings("src/main/res/values-fa/strings.xml")
        assertTrue(fa.contains("استخر خودکار"))
    }

    @Test
    fun panelEmptySniAndComboFallback() {
        val w = worker()
        assertTrue(w.contains("CAT_PANEL_VERSION = '6.98.5'"))
        if (w.contains("lean single-file")) {
            assertTrue(w.contains("function ssPool()"))
            assertTrue(w.contains("if(!out.length){out=ssPool()"))
            assertTrue(w.contains("comboSnis = DEFAULT_SNI_POOL.filter"))
            assertTrue(w.contains("const skipSniSpoof = nodeEx || limited"))
            assertTrue(w.contains("const skipCombo = nodeEx || (limited && q.limit <= PIN_LIMIT)"))
            assertFalse(w.contains("اول دامنه بنویس"))
        }
    }
}
