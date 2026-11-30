package com.cat.client

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** beta331 — one-tap actually waits for TUN; Psiphon does not need WARP first. */
class Beta331EasyTapConnectTest {
    private fun src(name: String): String =
        listOf(File("src/main/java/com/cat/client/$name"), File("app/src/main/java/com/cat/client/$name"))
            .first { it.isFile }.readText()

    @Test
    fun versionIsBeta331() {
        val gradle = listOf(File("app/build.gradle.kts"), File("build.gradle.kts"))
            .first { it.isFile }.readText()
        assertTrue(gradle.contains("versionCode = 398"))
        assertTrue(gradle.contains("1.10.0-beta331"))
    }

    @Test
    fun easyTapWaitsUntilStartedOrTerminalAndTriesDirectPsiphon() {
        assertEquals(60_000L, EasyTapConnectPlan.waitMs(EasyTapConnectPlan.Engine.WARP))
        assertEquals(95_000L, EasyTapConnectPlan.waitMs(EasyTapConnectPlan.Engine.PSIPHON))
        assertEquals(60_000L, EasyTapConnectPlan.waitMs(EasyTapConnectPlan.Engine.TOR))
        assertFalse(EasyTapConnectPlan.keepWaiting("Started", sawStarting = true))
        assertFalse(EasyTapConnectPlan.keepWaiting("Error", sawStarting = true))
        assertTrue(EasyTapConnectPlan.keepWaiting("Starting", sawStarting = true))
        assertTrue(EasyTapConnectPlan.keepWaiting("Stopped", sawStarting = false))
        val fromDe = EasyTapConnectPlan.apply(
            AetherSelection(mode = AetherMode.MasqueHttp2, psiphonRegion = "DE"),
            EasyTapConnectPlan.Engine.PSIPHON,
        )
        assertEquals("", fromDe.psiphonRegion)
        assertEquals("psiphon", fromDe.chainTarget)
        val ui = src("MainActivityEasyTap.kt")
        assertTrue(ui.contains("EasyTapConnectPlan.keepWaiting"))
        assertTrue(ui.contains("buttonModel.state.wireName"))
        assertFalse(ui.contains("SurfEasy"))
        assertFalse(ui.contains("VeePN"))
        assertFalse(Regex("(?m)^(private |internal )?va[lr] ").containsMatchIn(ui))
        assertTrue(src("MainActivity.kt").contains("internal var easyTapJob"))
        val chain = src("AetherPsiphonChain.kt")
        val start = chain.substringAfter("suspend fun start(").substringBefore("private suspend fun measure")
        assertTrue(start.contains("Psiphon direct"))
        assertTrue(start.indexOf("Psiphon direct") < start.indexOf("onStep(\"WARP\")"))
        assertTrue(start.contains("psiphon.start(DIRECT_UPSTREAM_PORT"))
        assertTrue(start.contains("psiphon-direct"))
        assertTrue(src("PsiphonCarrierConfig.kt").contains("upstreamPort == 0 || upstreamPort in 1024..65535"))
        assertTrue(src("PsiphonCarrierClient.kt").contains("upstreamPort == 0 || upstreamPort in 1024..65535"))
        assertTrue(src("CatClientVpnServiceCatWarp.kt").contains("اتصال مستقیم سایفون"))
    }
}
