package com.cat.client

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** beta332 — one-tap also tries Opera (SurfEasy) and VeePN (Cat Free Proxy). */
class Beta332EasyTapOperaVeepnTest {
    private fun src(name: String): String =
        listOf(File("src/main/java/com/cat/client/$name"), File("app/src/main/java/com/cat/client/$name"))
            .first { it.isFile }.readText()

    @Test
    fun versionIsBeta332() {
        val gradle = listOf(File("app/build.gradle.kts"), File("build.gradle.kts"))
            .first { it.isFile }.readText()
        assertTrue(gradle.contains("versionCode = 400"))
        assertTrue(gradle.contains("1.10.0-beta333"))
    }

    @Test
    fun easyTapOrderIncludesOperaAndVeepn() {
        assertEquals(
            listOf(
                EasyTapConnectPlan.Engine.WARP,
                EasyTapConnectPlan.Engine.OPERA,
                EasyTapConnectPlan.Engine.VEEPN,
                EasyTapConnectPlan.Engine.PSIPHON,
            ),
            EasyTapConnectPlan.order(orbotReady = false),
        )
        assertTrue(EasyTapConnectPlan.isAether(EasyTapConnectPlan.Engine.WARP))
        assertFalse(EasyTapConnectPlan.isAether(EasyTapConnectPlan.Engine.OPERA))
        assertFalse(EasyTapConnectPlan.isAether(EasyTapConnectPlan.Engine.VEEPN))
        assertEquals(50_000L, EasyTapConnectPlan.waitMs(EasyTapConnectPlan.Engine.OPERA))
        assertEquals(50_000L, EasyTapConnectPlan.waitMs(EasyTapConnectPlan.Engine.VEEPN))
        val ui = src("MainActivityEasyTap.kt")
        assertTrue(ui.contains("startEasyTapHttpsEngine"))
        assertTrue(ui.contains("OperaEngine.fetchLinks"))
        assertTrue(ui.contains("FreeNetworkBuilder.freeProxy"))
        assertTrue(ui.contains("VeePN"))
        assertFalse(Regex("(?m)^(private |internal )?va[lr] ").containsMatchIn(ui))
    }

    @Test
    fun operaEngineBuildsHttpsLinksAndDigest() {
        assertTrue(OperaEngine.FALLBACK.size >= 4)
        assertTrue(OperaEngine.isPublicV4("77.111.247.23"))
        assertFalse(OperaEngine.isPublicV4("10.0.0.1"))
        assertFalse(OperaEngine.isPublicV4("192.168.1.1"))
        val ep = OperaEngine.FALLBACK.first()
        val link = OperaEngine.link("user", "pass", ep, fa = true, index = 0)
        assertTrue(link.startsWith("https://"))
        assertTrue(link.contains("sni="))
        assertTrue(link.contains(ep.ip))
        val text = OperaEngine.subscriptionText(listOf(link))
        assertTrue(text.startsWith("#"))
        val digest = OperaEngine.digestHeader(
            "Digest realm=\"SE\", nonce=\"abc\", qop=\"auth\", algorithm=MD5",
            "POST",
            "/v4/register_subscriber",
        )
        assertTrue(digest != null && digest.startsWith("Digest username="))
        assertTrue(digest!!.contains("response="))
        assertFalse(src("OperaEngine.kt").contains("src/engine/opera"))
        assertTrue(src("OperaEngine.kt").contains("api2.sec-tunnel.com"))
        assertTrue(src("FreeNetworkEngines.kt").contains("/v3/launch/"))
    }
}
