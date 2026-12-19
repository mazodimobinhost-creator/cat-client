package com.cat.client

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** beta344: show create-time Gmail on each panel card; full-width manual update. */
class Beta344GmailAndPanelUpdateTest {
    private fun file(vararg names: String): File = names.map(::File).first { it.isFile }

    @Test
    fun versionsShip344AndPanel6987() {
        val g = file("app/build.gradle.kts", "build.gradle.kts").readText()
        assertTrue(g.contains("versionCode = 415"))
        assertTrue(g.contains("1.10.0-beta348"))
        val w = file(
            "app/src/main/assets/panels/catclient.worker.js",
            "src/main/assets/panels/catclient.worker.js",
        ).readText()
        assertTrue(w.contains("CAT_PANEL_VERSION = '6.99.1'"))
        assertTrue(w.contains("CF_ACCOUNT_EMAIL"))
        if (w.contains("window.__autoUp")) assertTrue(w.contains("ov_mail"))
        val cloud = file(
            "app/src/main/java/com/cat/client/MainActivityCloud.kt",
            "src/main/java/com/cat/client/MainActivityCloud.kt",
        ).readText()
        assertTrue(cloud.contains("cloud_panel_gmail"))
        assertTrue(cloud.contains("showPanelUpdateDialog(deployment)"))
        assertTrue(cloud.contains("cloud_update_panel"))
        val store = file(
            "app/src/main/java/com/cat/client/CloudflareWorker.kt",
            "src/main/java/com/cat/client/CloudflareWorker.kt",
        ).readText()
        assertTrue(store.contains("createdEmail"))
        assertTrue(store.contains("fun rememberEmail"))
        assertTrue(store.contains("fun cfUserEmail"))
        assertTrue(store.contains("CF_ACCOUNT_EMAIL"))
        val en = file("app/src/main/res/values/strings.xml", "src/main/res/values/strings.xml").readText()
        val fa = file("app/src/main/res/values-fa/strings.xml", "src/main/res/values-fa/strings.xml").readText()
        assertTrue(en.contains("name=\"cloud_panel_gmail\""))
        assertTrue(fa.contains("name=\"cloud_panel_gmail\""))
        assertTrue(fa.contains("آپدیت پنل"))
    }
}
