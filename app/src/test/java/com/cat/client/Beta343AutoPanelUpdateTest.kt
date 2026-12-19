package com.cat.client

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** beta343: panel auto-updates; Cloudflare token is never asked again. */
class Beta343AutoPanelUpdateTest {
    @Test
    fun versionsShip343AndPanel6986() {
        val gradle = java.io.File("app/build.gradle.kts").takeIf { it.isFile }
            ?: java.io.File("build.gradle.kts")
        val g = gradle.readText()
        assertTrue(g.contains("versionCode = 413"))
        assertTrue(g.contains("1.10.0-beta346"))
        val w = listOf(
            java.io.File("app/src/main/assets/panels/catclient.worker.js"),
            java.io.File("src/main/assets/panels/catclient.worker.js"),
        ).first { it.isFile }.readText()
        assertTrue(w.contains("CAT_PANEL_VERSION = '6.98.9'"))
        if (w.contains("lean single-file")) {
            assertTrue(w.contains("function cronPanelAutoUpdate"))
            assertTrue(w.contains("window.__autoUp"))
            assertTrue(w.contains("update_no_token_app"))
            assertTrue(w.contains("setUpProg(100,'✗ '+t('update_no_token_app'))"))
        }
        val cloud = listOf(
            java.io.File("app/src/main/java/com/cat/client/MainActivityCloud.kt"),
            java.io.File("src/main/java/com/cat/client/MainActivityCloud.kt"),
        ).first { it.isFile }.readText()
        assertTrue(cloud.contains("fun MainActivity.autoUpdateDeployedPanels"))
        assertFalse(cloud.contains("presentPanelTokenPrompt(deployment, deployed, newest)"))
    }
}
