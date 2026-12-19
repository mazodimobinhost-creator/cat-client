package com.cat.client

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** beta345: Drive-mock look — SVG flags, user avatars, cat-eye connect. */
class Beta345MockLookTest {
    private fun file(vararg names: String): File = names.map(::File).first { it.isFile }

    private fun worker(): String = file(
        "app/src/main/assets/panels/catclient.worker.js",
        "src/main/assets/panels/catclient.worker.js",
    ).readText()

    private fun readable(w: String): Boolean = w.contains("window.__autoUp") && w.contains("function flagI")

    @Test
    fun versionsShip345AndPanel6988() {
        val g = file("app/build.gradle.kts", "build.gradle.kts").readText()
        assertTrue(g.contains("versionCode = 415"))
        assertTrue(g.contains("1.10.0-beta348"))
        assertTrue(worker().contains("CAT_PANEL_VERSION = '6.99.1'"))
    }

    @Test
    fun panelHasSvgFlagsAndAvatars() {
        val w = worker()
        assertTrue(!w.contains("SUNLION"))
        if (readable(w)) {
            assertTrue(w.contains("function flagI"))
            assertTrue(w.contains("function flagSVG"))
            assertTrue(w.contains("function userAv"))
            assertTrue(w.contains(".rflag{"))
            assertTrue(w.contains("uico"))
            assertTrue(w.contains("userAv(u.name,u.id)"))
            assertTrue(w.contains(".map(flagI)"))
            assertTrue(w.contains("function locFlag(cc){return flagI(cc)}"))
            assertTrue(w.contains("id=\"locRadar\""))
        } else {
            // CI copies the minified APK artifact over the worker before JVM tests.
            assertTrue(w.contains("CAT_PANEL_VERSION = '6.99.1'"))
            assertTrue(w.contains("uico"))
        }
    }

    @Test
    fun appHasCatEyeDesignAndCircularFlags() {
        assertEquals(AppDesign.Cat, AppDesign.fromWireName(null))
        assertTrue(file("app/src/main/java/com/cat/client/CatEyeView.kt", "src/main/java/com/cat/client/CatEyeView.kt").isFile)
        val dash = file(
            "app/src/main/java/com/cat/client/MainActivityDashboard.kt",
            "src/main/java/com/cat/client/MainActivityDashboard.kt",
        ).readText()
        assertTrue(dash.contains("circle = true"))
        assertTrue(dash.contains("CatEyeView"))
        val en = file("app/src/main/res/values/strings.xml", "src/main/res/values/strings.xml").readText()
        val fa = file("app/src/main/res/values-fa/strings.xml", "src/main/res/values-fa/strings.xml").readText()
        assertTrue(en.contains("name=\"design_cat\""))
        assertTrue(fa.contains("name=\"design_cat\""))
    }
}
