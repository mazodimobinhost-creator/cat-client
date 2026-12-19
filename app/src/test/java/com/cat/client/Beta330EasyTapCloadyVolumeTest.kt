package com.cat.client

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Cloady extra users persist only on a compose volume (not container SSD).
 * Cloady extra users persist only on a compose volume (not container SSD).
 */
class Beta330EasyTapCloadyVolumeTest {
    private fun src(name: String): String =
        listOf(File("src/main/java/com/cat/client/$name"), File("app/src/main/java/com/cat/client/$name"))
            .first { it.isFile }.readText()

    @Test
    fun cloadyComposeDeclaresSizedVolumeAtAppCatData() {
        val yml = GitHostProfiles.cloadyCompose()
        assertTrue(yml.contains("cat-data:/app/cat-data"))
        assertTrue(yml.contains("CAT_DATA_DIR: /app/cat-data"))
        assertTrue(yml.contains("CAT_NO_DISK: \"0\""))
        assertTrue(yml.contains("size: 1Gi"))
        assertTrue(yml.contains("cpus: 0.5"))
        assertTrue(yml.contains("memory: 1G"))
        assertTrue(yml.contains("- ${GitHostProfiles.PORT}") || yml.contains("- 8080"))
        val json = GitHostProfiles.cloadyJson()
        assertTrue(json.contains("\"CAT_DATA_DIR\""))
        assertTrue(json.contains("/app/cat-data"))
        val files = GitHostProfiles.of(NodeHostPanel.CLOADY)!!.extraFiles
        assertEquals(yml, files["docker-compose.yml"])
        assertEquals(json, files["cloady.json"])
        assertEquals(GitHostProfiles.dockerfile(), files["Dockerfile"])
        assertFalse(GitHostProfiles.of(NodeHostPanel.HOSTIM)!!.extraFiles.containsKey("docker-compose.yml"))
    }

    @Test
    fun cloadyConfigJsonPinsDataDir() {
        val json = NodeHostPanel.configJson("u", "p", noDisk = false, host = NodeHostPanel.CLOADY, dataDir = "/app/cat-data")
        assertTrue(json.contains("\"CAT_DATA_DIR\": \"/app/cat-data\""))
        assertTrue(json.contains("\"CAT_HOST\": \"cloady\""))
        assertFalse(NodeHostPanel.configJson("u", "p", noDisk = false).contains("CAT_DATA_DIR"))
        val ctl = src("NodeHostController.kt")
        assertTrue(ctl.contains("dataDir = if (kind == NodeHostPanel.CLOADY) \"/app/cat-data\" else \"\""))
        assertTrue(ctl.contains("docker-compose.yml"))
        assertFalse(ctl.contains("5 GB SSD: panel users survive"))
    }

    @Test
    fun easyTapOrderIsWarpThenPsiphonThenTor() {
        assertEquals(
            listOf(
                EasyTapConnectPlan.Engine.WARP,
                EasyTapConnectPlan.Engine.OPERA,
                EasyTapConnectPlan.Engine.VEEPN,
                EasyTapConnectPlan.Engine.PSIPHON,
                EasyTapConnectPlan.Engine.TOR,
            ),
            EasyTapConnectPlan.order(orbotReady = true),
        )
        assertEquals(
            listOf(
                EasyTapConnectPlan.Engine.WARP,
                EasyTapConnectPlan.Engine.OPERA,
                EasyTapConnectPlan.Engine.VEEPN,
                EasyTapConnectPlan.Engine.PSIPHON,
            ),
            EasyTapConnectPlan.order(orbotReady = false),
        )
        assertEquals("none", EasyTapConnectPlan.chainTarget(EasyTapConnectPlan.Engine.WARP))
        assertEquals("psiphon", EasyTapConnectPlan.chainTarget(EasyTapConnectPlan.Engine.PSIPHON))
        assertEquals("tor", EasyTapConnectPlan.chainTarget(EasyTapConnectPlan.Engine.TOR))
        val warp = EasyTapConnectPlan.apply(AetherSelection(mode = AetherMode.MasqueHttp2), EasyTapConnectPlan.Engine.WARP)
        assertEquals("none", warp.chainTarget)
        assertEquals(AetherMode.MasqueHttp2, warp.mode)
        val psi = EasyTapConnectPlan.apply(AetherSelection(mode = AetherMode.MasqueHttp2), EasyTapConnectPlan.Engine.PSIPHON)
        assertEquals("psiphon", psi.chainTarget)
        assertEquals("foreign", psi.exitLocation)
        assertEquals("", psi.psiphonRegion)
        assertEquals(60_000L, EasyTapConnectPlan.waitMs(EasyTapConnectPlan.Engine.WARP))
        assertEquals(95_000L, EasyTapConnectPlan.waitMs(EasyTapConnectPlan.Engine.PSIPHON))
        assertEquals(60_000L, EasyTapConnectPlan.waitMs(EasyTapConnectPlan.Engine.TOR))
        assertFalse(EasyTapConnectPlan.keepWaiting("Started", true))
        assertFalse(EasyTapConnectPlan.keepWaiting("Error", true))
        assertFalse(EasyTapConnectPlan.keepWaiting("Stopped", true))
        assertTrue(EasyTapConnectPlan.keepWaiting("Starting", true))
        assertTrue(EasyTapConnectPlan.keepWaiting("Stopped", false))
        val ui = src("MainActivityEasyTap.kt")
        assertTrue(ui.contains("buildEasyTapConnectCard"))
        assertTrue(ui.contains("runEasyTapConnect"))
        assertTrue(ui.contains("EasyTapConnectPlan.order"))
        assertTrue(ui.contains("EasyTapConnectPlan.keepWaiting"))
        assertTrue(ui.contains("VeePN"))
        assertTrue(ui.contains("Opera"))
        val plan = src("EasyTapConnectPlan.kt")
        assertTrue(plan.contains("Engine.WARP"))
        assertTrue(plan.contains("Engine.OPERA"))
        assertTrue(plan.contains("Engine.VEEPN"))
        assertTrue(plan.contains("Engine.PSIPHON"))
        assertTrue(plan.contains("Engine.TOR"))
        assertTrue(src("MainActivityCatWarp.kt").contains("buildEasyTapConnectCard()"))
        assertTrue(src("MainActivityGuides.kt").contains("runEasyTapConnect()"))
        assertFalse(Regex("(?m)^(private |internal )?va[lr] ").containsMatchIn(ui))
        assertTrue(src("MainActivity.kt").contains("internal var easyTapJob"))
    }
}
