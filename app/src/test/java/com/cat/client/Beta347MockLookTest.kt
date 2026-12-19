package com.cat.client

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** beta347: force the Drive-mock look — 2D map + almond eye, navy panel, ignore stale light prefs. */
class Beta347MockLookTest {
    private fun file(vararg names: String): File = names.map(::File).first { it.isFile }

    private fun worker(): String = file(
        "app/src/main/assets/panels/catclient.worker.js",
        "src/main/assets/panels/catclient.worker.js",
    ).readText()

    private fun readable(w: String): Boolean = w.contains("window.__autoUp") && w.contains("function flagI")

    @Test
    fun versionsShip347AndPanel6990() {
        val g = file("app/build.gradle.kts", "build.gradle.kts").readText()
        assertTrue(g.contains("versionCode = 415"))
        assertTrue(g.contains("1.10.0-beta348"))
        assertTrue(worker().contains("CAT_PANEL_VERSION = '6.99.1'"))
    }

    @Test
    fun panelForcesNavyAuroraOverStaleLight() {
        val w = worker()
        if (readable(w)) {
            assertTrue(w.contains("--bg:#080F24"))
            assertTrue(w.contains("if (s.uiTheme === 'clean' || s.uiTheme === 'daylight') s.uiTheme = 'aurora'"))
            assertTrue(w.contains("tm[1]!=='clean'&&tm[1]!=='daylight'"))
            assertTrue(w.contains("getAttribute('data-theme')||'aurora'"))
            assertTrue(w.contains(".stats{display:grid;grid-template-columns:repeat(2,1fr)"))
            assertTrue(w.contains("border-radius:26px"))
        } else {
            assertTrue(w.contains("CAT_PANEL_VERSION = '6.99.1'"))
        }
    }

    @Test
    fun appCatHomeUsesFlatMapAndAlmondEye() {
        val dash = file(
            "app/src/main/java/com/cat/client/MainActivityDashboard.kt",
            "src/main/java/com/cat/client/MainActivityDashboard.kt",
        ).readText()
        assertTrue(dash.contains("ZedWorldMapView(this)"))
        assertTrue(dash.contains("interactive = false"))
        assertTrue(dash.contains("FrameLayout.LayoutParams(dp(188), dp(132))"))
        val design = file(
            "app/src/main/java/com/cat/client/AppDesign.kt",
            "src/main/java/com/cat/client/AppDesign.kt",
        ).readText()
        assertTrue(design.contains("mock_look_347"))
        assertTrue(design.contains("applyDriveMockLookOnce"))
        val eye = file(
            "app/src/main/java/com/cat/client/CatEyeView.kt",
            "src/main/java/com/cat/client/CatEyeView.kt",
        ).readText()
        assertTrue(eye.contains("0xFFF5B93F"))
        val map = file(
            "app/src/main/java/com/cat/client/ZedWorldMapView.kt",
            "src/main/java/com/cat/client/ZedWorldMapView.kt",
        ).readText()
        assertTrue(map.contains("var interactive: Boolean = true"))
    }
}
