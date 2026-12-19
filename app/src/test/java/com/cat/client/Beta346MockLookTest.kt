package com.cat.client

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** beta346: fold the Drive-mock look into the live panel + Cat home (globe, eye, jelly dock). */
class Beta346MockLookTest {
    private fun file(vararg names: String): File = names.map(::File).first { it.isFile }

    private fun worker(): String = file(
        "app/src/main/assets/panels/catclient.worker.js",
        "src/main/assets/panels/catclient.worker.js",
    ).readText()

    private fun readable(w: String): Boolean = w.contains("window.__autoUp") && w.contains("function flagI")

    @Test
    fun versionsShip346AndPanel6989() {
        val g = file("app/build.gradle.kts", "build.gradle.kts").readText()
        assertTrue(g.contains("versionCode = 413"))
        assertTrue(g.contains("1.10.0-beta346"))
        assertTrue(worker().contains("CAT_PANEL_VERSION = '6.98.9'"))
    }

    @Test
    fun panelMatchesMockChrome() {
        val w = worker()
        if (readable(w)) {
            assertTrue(w.contains("id=\"navBlob\""))
            assertTrue(w.contains("id=\"dockBlob\""))
            assertTrue(w.contains("function placeNavBlob"))
            assertTrue(w.contains("function colorWave"))
            assertTrue(w.contains(".navblob{"))
            assertTrue(w.contains(".dockblob{"))
            assertTrue(w.contains("#locRadar.radar{width:176px"))
            assertTrue(w.contains("DEFAULT_PANEL_THEME = 'aurora'"))
            assertTrue(w.contains("uiTheme: 'aurora'"))
            assertTrue(!w.contains("if (s.uiTheme === 'aurora') s.uiTheme = 'clean'"))
        } else {
            assertTrue(w.contains("CAT_PANEL_VERSION = '6.98.9'"))
        }
    }

    @Test
    fun appCatHomeUsesGlobeAndEyeTracking() {
        val dash = file(
            "app/src/main/java/com/cat/client/MainActivityDashboard.kt",
            "src/main/java/com/cat/client/MainActivityDashboard.kt",
        ).readText()
        assertTrue(dash.contains("connectionGlobe.setHeroMode(true)"))
        assertTrue(dash.contains("FrameLayout.LayoutParams(dp(132), dp(132))"))
        val eye = file(
            "app/src/main/java/com/cat/client/CatEyeView.kt",
            "src/main/java/com/cat/client/CatEyeView.kt",
        ).readText()
        assertTrue(eye.contains("fun lookAtScreen"))
        val globe = file(
            "app/src/main/java/com/cat/client/ConnectionGlobeView.kt",
            "src/main/java/com/cat/client/ConnectionGlobeView.kt",
        ).readText()
        assertTrue(globe.contains("fun setHeroMode"))
        val main = file(
            "app/src/main/java/com/cat/client/MainActivity.kt",
            "src/main/java/com/cat/client/MainActivity.kt",
        ).readText()
        assertTrue(main.contains("lookAtScreen(ev.rawX, ev.rawY)"))
        assertTrue(main.contains("appDesign == AppDesign.Cat"))
        assertTrue(main.contains("minimumHeight = dp(70)"))
    }
}
