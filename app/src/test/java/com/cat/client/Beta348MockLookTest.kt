package com.cat.client

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** beta348: Warp wheel, gradient pills, mock cards on every app tab. */
class Beta348MockLookTest {
    private fun file(vararg names: String): File = names.map(::File).first { it.isFile }

    @Test
    fun versionsShip348AndPanel6991() {
        val g = file("app/build.gradle.kts", "build.gradle.kts").readText()
        assertTrue(g.contains("versionCode = 415"))
        assertTrue(g.contains("1.10.0-beta348"))
        val w = file(
            "app/src/main/assets/panels/catclient.worker.js",
            "src/main/assets/panels/catclient.worker.js",
        ).readText()
        assertTrue(w.contains("CAT_PANEL_VERSION = '6.99.1'"))
        assertTrue(w.contains("linear-gradient(160deg,#7dd3fc,#38bdf8 45%,#2563eb)"))
    }

    @Test
    fun warpWheelAndMockChromeExist() {
        assertTrue(file("app/src/main/java/com/cat/client/WarpWheelView.kt", "src/main/java/com/cat/client/WarpWheelView.kt").isFile)
        val chrome = file("app/src/main/java/com/cat/client/MockChrome.kt", "src/main/java/com/cat/client/MockChrome.kt").readText()
        assertTrue(chrome.contains("fun MainActivity.mockGradientButton"))
        assertTrue(chrome.contains("fun MainActivity.mockRow"))
        val aether = file(
            "app/src/main/java/com/cat/client/MainActivityCatWarp.kt",
            "src/main/java/com/cat/client/MainActivityCatWarp.kt",
        ).readText()
        assertTrue(aether.contains("WarpWheelView(this)"))
        assertTrue(aether.contains("تست روی این خط"))
        assertTrue(aether.contains("اسکن endpoint روی این خط"))
        val dash = file(
            "app/src/main/java/com/cat/client/MainActivityDashboard.kt",
            "src/main/java/com/cat/client/MainActivityDashboard.kt",
        ).readText()
        assertTrue(dash.contains("میانبرها"))
        assertTrue(dash.contains("سرعت زنده"))
        assertTrue(dash.contains("دانلود"))
        val subs = file(
            "app/src/main/java/com/cat/client/MainActivitySubscriptions.kt",
            "src/main/java/com/cat/client/MainActivitySubscriptions.kt",
        ).readText()
        assertTrue(subs.contains("تست همه"))
        assertTrue(subs.contains("افزودن لینک / QR"))
        val main = file(
            "app/src/main/java/com/cat/client/MainActivity.kt",
            "src/main/java/com/cat/client/MainActivity.kt",
        ).readText()
        assertTrue(main.contains("0xFF7DD3FC"))
        assertTrue(main.contains("cloudScannerSwitch"))
    }
}
