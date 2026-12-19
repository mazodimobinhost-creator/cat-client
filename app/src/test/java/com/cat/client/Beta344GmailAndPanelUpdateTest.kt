package com.cat.client

import org.junit.Assert.assertTrue
import org.junit.Test

/** beta344: show create-time Gmail on each panel card; full-width manual update. */
class Beta344GmailAndPanelUpdateTest {
    @Test
    fun versionsShip344AndPanel6987() {
        val gradle = java.io.File("app/build.gradle.kts").takeIf { it.isFile }
            ?: java.io.File("build.gradle.kts")
        val g = gradle.readText()
        assertTrue(g.contains("versionCode = 412"))
        assertTrue(g.contains("1.10.0-beta345"))
        val w = listOf(
            java.io.File("app/src/main/assets/panels/catclient.worker.js"),
            java.io.File("src/main/assets/panels/catclient.worker.js"),
        ).first { it.isFile }.readText()
        assertTrue(w.contains("CAT_PANEL_VERSION = '6.98.8'"))
        assertTrue(w.contains("CF_ACCOUNT_EMAIL"))
        if (w.contains("window.__autoUp")) assertTrue(w.contains("ov_mail"))
        val cloud = listOf(
            java.io.File("app/src/main/java/com/cat/client/MainActivityCloud.kt"),
            java.io.File("src/main/java/com/cat/client/MainActivityCloud.kt"),
        ).first { it.isFile }.readText()
        assertTrue(cloud.contains("cloud_panel_gmail"))
        assertTrue(cloud.contains("showPanelUpdateDialog(deployment)"))
        assertTrue(cloud.contains("cloud_update_panel"))
        val store = listOf(
            java.io.File("app/src/main/java/com/cat/client/CloudflareWorker.kt"),
            java.io.File("src/main/java/com/cat/client/CloudflareWorker.kt"),
        ).first { it.isFile }.readText()
        assertTrue(store.contains("createdEmail"))
        assertTrue(store.contains("fun rememberEmail"))
        assertTrue(store.contains("fun cfUserEmail"))
        assertTrue(store.contains("CF_ACCOUNT_EMAIL"))
        val en = java.io.File("app/src/main/res/values/strings.xml").readText()
        val fa = java.io.File("app/src/main/res/values-fa/strings.xml").readText()
        assertTrue(en.contains("name=\"cloud_panel_gmail\""))
        assertTrue(fa.contains("name=\"cloud_panel_gmail\""))
        assertTrue(fa.contains("آپدیت پنل"))
    }
}
